package util.acerto;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reajuste BD (pedido de 2026-12-14): leva a base de um cliente com uma versão
 * antiga do sistema para a estrutura da última versão, correndo o script
 * acerto_bd.sql (gerado por bd/gerar_acerto_bd.py).
 *
 * <p>
 * O script traz a estrutura completa. As linhas "-- @..." antes de cada passo
 * dizem o que verificar, para nunca estragar dados: uma coluna só se cria se
 * faltar, um tipo só muda para alargar (os ENUM juntam os valores antigos aos
 * novos) e índices e chaves estrangeiras só se criam se não existirem. Pode
 * correr-se mais de uma vez.
 */
public final class AcertoBD {

    private AcertoBD() {
    }

    /** Onde o formulário vai escrevendo o que se passa. */
    public interface Registo {

        void linha(String texto);

        void progresso(int feito, int total);
    }

    /** Um passo do script: a verificação (pode ser null) e o SQL. */
    public static final class Passo {

        final String verificacao;
        final String sql;

        Passo(String verificacao, String sql) {
            this.verificacao = verificacao;
            this.sql = sql;
        }
    }

    public static final class Resultado {

        public int executados;
        public int jaEstavam;
        public final List<String> avisos = new ArrayList<>();
        public final List<String> falhas = new ArrayList<>();
        /** "tabela.coluna" acrescentadas e tabelas criadas neste acerto (não contam para os órfãos). */
        final Set<String> novas = new HashSet<>();
    }

    // =====================================================================
    // SCRIPT
    // =====================================================================
    /**
     * O script pelo nome (com ou sem .sql): primeiro a pasta bd do programa
     * (para se poder trocar sem nova versão), senão o que vem no programa.
     */
    public static String lerScript(String nome) throws IOException {
        String n = nome.trim();
        if (!n.toLowerCase(Locale.ROOT).endsWith(".sql")) {
            n += ".sql";
        }
        File f = new File(System.getProperty("user.dir"), "bd" + File.separator + n);
        if (f.isFile()) {
            return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
        }
        try (InputStream in = AcertoBD.class.getResourceAsStream("/util/acerto/" + n)) {
            if (in == null) {
                throw new IOException("Não encontrei o script \"" + n + "\" (nem em " + f.getParent() + " nem no programa).");
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] b = new byte[65536];
            int lidos;
            while ((lidos = in.read(b)) > 0) {
                out.write(b, 0, lidos);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    /** Parte o script em passos (com DELIMITER para as funções, procedimentos e triggers). */
    public static List<Passo> partir(String script) {
        List<Passo> passos = new ArrayList<>();
        String delim = ";";
        String verificacao = null;
        StringBuilder sql = null;
        for (String linha : script.replace("\r", "").split("\n", -1)) {
            String t = linha.trim();
            if (sql == null) {
                if (t.isEmpty()) {
                    continue;
                }
                if (t.startsWith("-- @")) {
                    verificacao = t.substring(4);
                    continue;
                }
                if (t.startsWith("--")) {
                    continue;
                }
                if (t.toUpperCase(Locale.ROOT).startsWith("DELIMITER ")) {
                    delim = t.substring(10).trim();
                    continue;
                }
                sql = new StringBuilder();
            }
            sql.append(linha).append('\n');
            if (t.endsWith(delim)) {
                String s = sql.toString().trim();
                s = s.substring(0, s.length() - delim.length()).trim();
                passos.add(new Passo(verificacao, s));
                verificacao = null;
                sql = null;
            }
        }
        return passos;
    }

    // =====================================================================
    // CÓPIA DE SEGURANÇA
    // =====================================================================
    /** mysqldump completo da base antes do acerto, na pasta Before\bd\antes_acerto do programa. */
    public static File copiaDeSeguranca(String bd) throws Exception {
        String[] srv = util.BDConexao.servidor();
        File dir = new File(System.getProperty("user.dir"), "Before" + File.separator + "bd" + File.separator + "antes_acerto");
        dir.mkdirs();
        File destino = new File(dir, bd + "_" + new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date()) + ".sql");
        ProcessBuilder pb = new ProcessBuilder(mysqldump(), "-uroot", "-h", srv[0], "-P", srv[1],
                "--single-transaction", "--routines", "--triggers", "--default-character-set=utf8",
                "--result-file=" + destino.getAbsolutePath(), "--databases", bd);
        pb.environment().put("MYSQL_PWD", "DoV90x?#");
        pb.redirectErrorStream(true);
        Process p = pb.start();
        ByteArrayOutputStream erros = new ByteArrayOutputStream();
        try (InputStream in = p.getInputStream()) {
            byte[] b = new byte[4096];
            int n;
            while ((n = in.read(b)) > 0) {
                erros.write(b, 0, n);
            }
        }
        if (p.waitFor() != 0 || !destino.isFile() || destino.length() == 0) {
            throw new IOException("O mysqldump falhou: " + erros.toString("UTF-8").trim());
        }
        return destino;
    }

    private static String mysqldump() {
        String[] caminhos = {
            "C:\\Program Files (x86)\\MySQL\\MySQL Server 5.1\\bin\\mysqldump.exe",
            "C:\\Program Files\\MySQL\\MySQL Server 5.1\\bin\\mysqldump.exe",
            "C:\\Program Files\\MySQL\\MySQL Server 5.5\\bin\\mysqldump.exe",
            "C:\\Program Files (x86)\\MySQL\\MySQL Server 5.5\\bin\\mysqldump.exe"};
        for (String c : caminhos) {
            if (new File(c).isFile()) {
                return c;
            }
        }
        return "mysqldump"; // no PATH
    }

    // =====================================================================
    // ACERTO
    // =====================================================================
    /** Corre o script na base (a ligação tem de estar nessa base). */
    public static Resultado correr(Connection cn, List<Passo> passos, Registo registo) throws SQLException {
        Estrutura e = new Estrutura(cn);
        Resultado r = new Resultado();
        int feito = 0;
        int secao = 0;
        try (Statement st = cn.createStatement()) {
            for (Passo p : passos) {
                registo.progresso(feito++, passos.size());
                String sql = p.sql;
                String inicio = sql.length() > 40 ? sql.substring(0, 40).toUpperCase(Locale.ROOT) : sql.toUpperCase(Locale.ROOT);
                if (inicio.startsWith("SET NAMES")) {
                    continue; // a ligação já fala UTF-8
                }
                int s = secao(p, inicio);
                if (s > 0 && s != secao) {
                    secao = s;
                    registo.linha(TITULOS[s]);
                }
                try {
                    if (p.verificacao == null) {
                        executar(st, e, sql, r, registo);
                    } else {
                        verificarECorrer(st, e, p.verificacao, sql, r, registo);
                    }
                } catch (SQLException ex) {
                    String msg = descrever(sql) + ": " + ex.getMessage();
                    r.falhas.add(msg);
                    registo.linha("   ✗ " + msg);
                }
            }
            try {
                arquivarOrfaos(st, e.bd, r, registo);
            } catch (SQLException ex) {
                String msg = "registos órfãos: " + ex.getMessage();
                r.falhas.add(msg);
                registo.linha("   ✗ " + msg);
            }
            registo.progresso(passos.size(), passos.size());
        }
        return r;
    }

    /**
     * 9. Registos órfãos (pedido de 2026-12-14). Há bases antigas restauradas
     * só em parte: a tb_venda de uma cópia de 2022 e os itens e pagamentos até
     * 2026, a apontar para vendas que não existem. Cada venda nova recebia um
     * desses números e mostrava itens e pagamentos que não eram dela.
     *
     * <p>
     * Mudar o AUTO_INCREMENT não chega (o MySQL 5.1 volta a calculá-lo pelo
     * maior número ao reiniciar). Por isso, em cada chave estrangeira para uma
     * tabela com numeração automática, as linhas que apontam ACIMA do último
     * número existente passam para a tabela "&lt;tabela&gt;_orfaos" (arquivadas,
     * não perdidas) e saem da tabela de trabalho.
     */
    private static void arquivarOrfaos(Statement st, String bd, Resultado r, Registo registo) throws SQLException {
        List<String[]> ligacoes = new ArrayList<>();
        try (ResultSet rs = st.executeQuery("SELECT k.table_name, k.column_name, k.referenced_table_name, k.referenced_column_name"
                + " FROM information_schema.key_column_usage k"
                + " JOIN information_schema.columns c ON c.table_schema = k.table_schema AND c.table_name = k.referenced_table_name"
                + "  AND c.column_name = k.referenced_column_name AND c.extra LIKE '%auto_increment%'"
                + " WHERE k.table_schema = '" + bd.replace("'", "''") + "' AND k.referenced_table_name IS NOT NULL"
                + "  AND k.table_name <> k.referenced_table_name AND k.table_name NOT LIKE '%\\_orfaos'"
                + " ORDER BY k.referenced_table_name, k.table_name")) {
            while (rs.next()) {
                ligacoes.add(new String[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)});
            }
        }
        boolean titulo = false;
        st.execute("SET FOREIGN_KEY_CHECKS = 0");
        try {
          // repete: arquivar os itens pode deixar órfãos os registos que dependiam deles
          for (int volta = 0, movidas = 1; volta < 5 && movidas > 0; volta++) {
            movidas = 0;
            for (String[] l : ligacoes) {
                String filha = l[0], col = l[1], mae = l[2], pk = l[3];
                String fl = filha.toLowerCase(Locale.ROOT), ml = mae.toLowerCase(Locale.ROOT);
                if (r.novas.contains(fl) || r.novas.contains(ml) || r.novas.contains(fl + "." + col.toLowerCase(Locale.ROOT))) {
                    continue; // tabela ou coluna nova deste acerto: o valor por omissão não é um registo órfão
                }
                long maximo;
                try (ResultSet rs = st.executeQuery("SELECT IFNULL(MAX(`" + pk + "`), 0) FROM `" + mae + "`")) {
                    rs.next();
                    maximo = rs.getLong(1);
                }
                if (maximo == 0) {
                    continue; // tabela principal vazia: não há numeração a proteger
                }
                String onde = " WHERE `" + col + "` > " + maximo;
                long n;
                try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM `" + filha + "`" + onde)) {
                    rs.next();
                    n = rs.getLong(1);
                }
                if (n == 0) {
                    continue;
                }
                if (!titulo) {
                    registo.linha("9. Registos órfãos (apontam para números que ainda não existem)");
                    titulo = true;
                }
                String arquivo = filha + "_orfaos";
                st.execute("CREATE TABLE IF NOT EXISTS `" + arquivo + "` LIKE `" + filha + "`");
                st.execute("INSERT IGNORE INTO `" + arquivo + "` SELECT * FROM `" + filha + "`" + onde);
                int apagadas = st.executeUpdate("DELETE FROM `" + filha + "`" + onde);
                r.executados++;
                aviso(r, registo, apagadas + " linhas de " + filha + " apontavam para " + mae + " acima do nº " + maximo
                        + ": arquivadas em " + arquivo);
                movidas += apagadas;
            }
          }
        } finally {
            st.execute("SET FOREIGN_KEY_CHECKS = 1");
        }
    }

    private static final String[] TITULOS = {"", "1. Colunas em falta", "2. Tipos e ENUM", "3. Tabelas novas",
        "4. Índices", "5. Chaves estrangeiras", "6. Vistas", "7. Funções, procedimentos e triggers", "8. Permissões (tb_permissao)"};

    private static int secao(Passo p, String inicio) {
        if (p.verificacao != null) {
            return p.verificacao.startsWith("coluna ") ? 1 : p.verificacao.startsWith("tipo ") ? 2
                    : p.verificacao.startsWith("indice ") ? 4 : 5;
        }
        if (inicio.startsWith("CREATE TABLE")) {
            return 3;
        }
        if (inicio.contains("VIEW") || inicio.startsWith("DROP TABLE")) {
            return 6;
        }
        if (inicio.startsWith("INSERT INTO `TB_PERMISSAO`") || inicio.startsWith("UPDATE `TB_PERMISSAO`")) {
            return 8;
        }
        if (inicio.startsWith("SET ")) {
            return -1;
        }
        return 7;
    }

    private static void executar(Statement st, Estrutura e, String sql, Resultado r, Registo registo) throws SQLException {
        String up = sql.toUpperCase(Locale.ROOT);
        if (up.startsWith("CREATE TABLE IF NOT EXISTS")) {
            String t = nomeEntreCrases(sql);
            if (e.existeTabela(t)) {
                r.jaEstavam++;
                return;
            }
            try {
                st.execute(sql);
            } catch (SQLException ex) {
                if (ex.getErrorCode() != 1005) {
                    throw ex;
                }
                // a chave estrangeira não casa com a tabela antiga: a tabela cria-se na mesma, sem ela
                st.execute(sql.replaceAll(",\\s*CONSTRAINT [^\\n]*?(?=,\\s*\\n|\\s*\\n\\))", ""));
                aviso(r, registo, "tabela " + t + " criada sem as chaves estrangeiras (" + ex.getMessage() + ")");
            }
            e.recarregar();
            r.executados++;
            r.novas.add(t);
            registo.linha("   + tabela " + t);
            return;
        }
        if (up.startsWith("SET ") || up.startsWith("DROP ")) {
            st.execute(sql);
            return;
        }
        if (up.startsWith("INSERT INTO `TB_PERMISSAO`") || up.startsWith("UPDATE `TB_PERMISSAO`")) {
            int n = st.executeUpdate(sql);
            if (n > 0) {
                r.executados++;
                registo.linha("   + permissão: " + textoPermissao(sql));
            }
            return;
        }
        try {
            st.execute(sql);
            r.executados++;
            if (up.startsWith("CREATE")) {
                registo.linha("   + " + descrever(sql));
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1235 && up.contains("TRIGGER")) {
                // já há outro trigger no mesmo momento da mesma tabela (de uma versão antiga)
                aviso(r, registo, descrever(sql) + " não criado: " + ex.getMessage());
                return;
            }
            throw ex;
        }
    }

    private static void verificarECorrer(Statement st, Estrutura e, String v, String sql, Resultado r, Registo registo) throws SQLException {
        String[] a = v.substring(v.indexOf(' ') + 1).split("\\|", -1);
        if (v.startsWith("rotina ") || v.startsWith("vista ")) {
            objecto(st, e, v.startsWith("vista ") ? "VIEW" : a[0], v.startsWith("vista ") ? a[0] : a[1], sql, r, registo);
            return;
        }
        String tabela = a[0].toLowerCase(Locale.ROOT);
        if (!e.existeTabela(tabela)) {
            return; // tabela nova: é criada completa mais abaixo
        }
        if (v.startsWith("coluna ")) {
            if (e.coluna(tabela, a[1]) != null) {
                r.jaEstavam++;
                return;
            }
            try {
                st.execute(sql);
            } catch (SQLException ex) {
                if (ex.getErrorCode() != 1054) {
                    throw ex;
                }
                // a coluna de referência (AFTER) não existe nesta versão antiga: vai para o fim
                st.execute(sql.replaceAll("\\s+(AFTER `[^`]+`|FIRST)$", ""));
            }
            e.recarregar(tabela);
            r.executados++;
            r.novas.add(tabela + "." + a[1].toLowerCase(Locale.ROOT));
            registo.linha("   + coluna " + tabela + "." + a[1]);
        } else if (v.startsWith("tipo ")) {
            alterarTipo(st, e, tabela, a[1], a[2], "YES".equals(a[3]), "\\N".equals(a[4]) ? null : a[4], sql, r, registo);
        } else if (v.startsWith("indice ")) {
            if (e.temIndice(tabela, a[1], a[2])) {
                r.jaEstavam++;
                return;
            }
            try {
                st.execute(sql);
                e.recarregar(tabela);
                r.executados++;
                registo.linha("   + índice " + tabela + "." + a[1]);
            } catch (SQLException ex) {
                aviso(r, registo, "índice " + tabela + "." + a[1] + " não criado: " + ex.getMessage());
            }
        } else if (v.startsWith("fk ")) {
            if (e.temFk(tabela, a[1], a[2], a[3])) {
                r.jaEstavam++;
                return;
            }
            try {
                st.execute(sql);
                e.recarregar(tabela);
                r.executados++;
                registo.linha("   + chave estrangeira " + tabela + "." + a[1]);
            } catch (SQLException ex) {
                aviso(r, registo, "chave estrangeira " + tabela + "." + a[1] + " não criada: " + ex.getMessage());
            }
        }
    }

    /**
     * Função, procedimento, trigger ou vista: cria-se se faltar e, se existir,
     * é substituída pela da última versão (CREATE OR REPLACE na vista).
     */
    private static void objecto(Statement st, Estrutura e, String tipo, String nome, String sql, Resultado r, Registo registo) throws SQLException {
        // funções, procedimentos e triggers: ficam sempre os da última versão (pedido de 2026-12-14)
        String o = tipo.equals("FUNCTION") ? "função" : tipo.equals("PROCEDURE") ? "procedimento" : tipo.equals("TRIGGER") ? "trigger" : "vista";
        // se a nova não se deixar criar, a antiga é reposta: só se acrescenta o que faltava
        String atual = e.definicao(tipo, nome);
        if (tipo.equals("VIEW") && atual == null && e.existeTabela(nome)) {
            // cópia de segurança antiga restaurada sem vistas: ficou uma tabela no lugar da vista
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM `" + nome + "`")) {
                rs.next();
                if (rs.getLong(1) > 0) {
                    aviso(r, registo, "vista " + nome + " não criada: no lugar dela está uma tabela com dados");
                    return;
                }
            }
            st.execute("DROP TABLE `" + nome + "`");
            e.recarregar();
        }
        String antiga = null;
        if (atual != null && !tipo.equals("VIEW")) {
            antiga = e.criacao(tipo, nome);
            st.execute("DROP " + tipo + " IF EXISTS `" + nome + "`");
        }
        try {
            st.execute(sql);
        } catch (SQLException ex) {
            if (antiga != null) {
                try {
                    st.execute(antiga);
                    aviso(r, registo, o + " " + nome + ": a nova versão falhou (" + ex.getMessage() + "); ficou a que já existia");
                    return;
                } catch (SQLException ex2) {
                    throw new SQLException(o + " " + nome + ": a nova falhou (" + ex.getMessage() + ") e a antiga não foi reposta ("
                            + ex2.getMessage() + ")", ex);
                }
            }
            if (ex.getErrorCode() == 1235 && tipo.equals("TRIGGER")) {
                // já há outro trigger no mesmo momento da mesma tabela (de uma versão antiga)
                aviso(r, registo, "trigger " + nome + " não criado: " + ex.getMessage());
                return;
            }
            throw ex;
        }
        r.executados++;
        registo.linha("   " + (atual == null ? "+ " : "~ ") + o + " " + nome + (atual == null ? "" : " (actualizado)"));
    }

    /** Alarga o tipo, junta os valores do ENUM, aceita NULL e acerta o valor por omissão; nunca estreita. */
    private static void alterarTipo(Statement st, Estrutura e, String tabela, String coluna, String alvo, boolean alvoNulo,
            String alvoOmissao, String sql, Resultado r, Registo registo) throws SQLException {
        Coluna c = e.coluna(tabela, coluna);
        if (c == null) {
            return;
        }
        String novoTipo;
        if (normal(c.tipo).equals(normal(alvo))) {
            novoTipo = alvo;
        } else if (c.tipo.startsWith("enum(") && alvo.startsWith("enum(")) {
            LinkedHashSet<String> uniao = new LinkedHashSet<>(valoresEnum(alvo));
            List<String> antigos = valoresEnum(c.tipo);
            uniao.addAll(antigos);
            if (new HashSet<>(antigos).containsAll(uniao)) {
                novoTipo = alvo; // nada de novo nos valores: só a ordem difere
                if (!new HashSet<>(antigos).equals(new HashSet<>(valoresEnum(alvo)))) {
                    novoTipo = "enum(" + juntar(uniao) + ")";
                }
            } else {
                novoTipo = "enum(" + juntar(uniao) + ")";
            }
        } else if (alvo.startsWith("enum(") && (c.tipo.startsWith("varchar(") || c.tipo.startsWith("char("))) {
            Set<String> permitidos = new HashSet<>();
            for (String x : valoresEnum(alvo)) {
                permitidos.add(x.toLowerCase(Locale.ROOT));
            }
            List<String> fora = new ArrayList<>();
            try (ResultSet rs = st.executeQuery("SELECT DISTINCT `" + coluna + "` FROM `" + tabela + "` WHERE `" + coluna + "` IS NOT NULL")) {
                while (rs.next()) {
                    if (!permitidos.contains(rs.getString(1).toLowerCase(Locale.ROOT))) {
                        fora.add(rs.getString(1));
                    }
                }
            }
            if (!fora.isEmpty()) {
                aviso(r, registo, tabela + "." + coluna + " fica " + c.tipo + ": tem valores fora do ENUM novo " + fora);
                return;
            }
            novoTipo = alvo;
        } else if (alarga(c.tipo, alvo)) {
            novoTipo = alvo;
        } else {
            // a versão antiga tem um tipo mais largo (ou diferente): fica como está, para não perder dados
            r.jaEstavam++;
            return;
        }
        boolean nulo = (alvoNulo || c.nulo) && !c.chavePrimaria;
        boolean mudaTipo = !c.tipo.equals(novoTipo) && !normal(c.tipo).equals(normal(novoTipo));
        boolean mudaNulo = nulo != c.nulo;
        boolean mudaOmissao = !igual(c.omissao, alvoOmissao) && !(c.omissao == null && c.nulo && alvoOmissao == null);
        if (!mudaTipo && !mudaNulo && !mudaOmissao) {
            r.jaEstavam++;
            return;
        }
        String def = sql.substring(sql.indexOf("MODIFY COLUMN ") + 14);
        int i = def.toLowerCase(Locale.ROOT).indexOf(alvo.toLowerCase(Locale.ROOT));
        if (i < 0) {
            aviso(r, registo, tabela + "." + coluna + ": não encontrei o tipo na definição");
            return;
        }
        def = def.substring(0, i) + novoTipo + def.substring(i + alvo.length());
        if (nulo) {
            def = def.replace(" NOT NULL", " NULL");
        }
        st.execute("ALTER TABLE `" + tabela + "` MODIFY COLUMN " + def);
        e.recarregar(tabela);
        r.executados++;
        registo.linha("   ~ " + tabela + "." + coluna + ": " + (mudaTipo ? c.tipo + " → " + novoTipo : "")
                + (mudaNulo ? " aceita NULL" : "") + (mudaOmissao ? " omissão " + c.omissao + " → " + alvoOmissao : ""));
    }

    /** Tipos iguais apesar da largura de apresentação dos inteiros (int(10) = int(11)). */
    static String normal(String tipo) {
        return tipo.toLowerCase(Locale.ROOT).replaceAll("\\b(tinyint|smallint|mediumint|int|bigint)\\(\\d+\\)", "$1").trim();
    }

    private static final Pattern TIPO = Pattern.compile("([a-z]+)(?:\\(([^)]*)\\))?( unsigned)?.*");
    private static final List<String> INTEIROS = java.util.Arrays.asList("tinyint", "smallint", "mediumint", "int", "bigint");
    private static final int[] DIGITOS = {3, 5, 8, 10, 20};
    private static final List<String> TEXTOS = java.util.Arrays.asList("tinytext", "text", "mediumtext", "longtext");

    /** true se passar de "atual" para "alvo" não perde dados. */
    static boolean alarga(String atual, String alvo) {
        Matcher a = TIPO.matcher(atual.toLowerCase(Locale.ROOT));
        Matcher b = TIPO.matcher(alvo.toLowerCase(Locale.ROOT));
        if (!a.matches() || !b.matches()) {
            return false;
        }
        String ta = a.group(1), tb = b.group(1);
        boolean ua = a.group(3) != null, ub = b.group(3) != null;
        if ((ta.equals("varchar") || ta.equals("char")) && tb.equals("varchar")) {
            return Integer.parseInt(b.group(2).trim()) >= Integer.parseInt(a.group(2).trim());
        }
        if ((ta.equals("varchar") || ta.equals("char") || TEXTOS.contains(ta)) && TEXTOS.contains(tb)) {
            return !TEXTOS.contains(ta) || TEXTOS.indexOf(tb) >= TEXTOS.indexOf(ta);
        }
        int ia = INTEIROS.indexOf(ta), ib = INTEIROS.indexOf(tb);
        if (ia >= 0 && ib >= 0) {
            return ib > ia ? (!ua || true) && !(ub && !ua) : false;
        }
        if (ia >= 0 && tb.equals("double")) {
            return !ub || ua;
        }
        if (ia >= 0 && tb.equals("decimal")) {
            int[] ps = precisao(b.group(2));
            return ps[0] - ps[1] >= DIGITOS[ia] && (!ub || ua);
        }
        if (ta.equals("float") && tb.equals("double")) {
            return !ub || ua;
        }
        if ((ta.equals("float") || ta.equals("double")) && tb.equals("decimal")) {
            return !ub || ua; // valores em dinheiro: a última versão guarda-os em decimal
        }
        if (ta.equals("decimal") && tb.equals("decimal")) {
            int[] pa = precisao(a.group(2)), pb = precisao(b.group(2));
            // mais casas decimais; a parte inteira pode encolher se ainda couber qualquer valor (20 dígitos)
            return pb[0] - pb[1] >= Math.min(pa[0] - pa[1], 20) && pb[1] >= pa[1] && (!ub || ua);
        }
        if (ta.equals("date") && (tb.equals("datetime") || tb.equals("timestamp"))) {
            return true;
        }
        if (ta.equals("timestamp") && tb.equals("datetime")) {
            return true;
        }
        if (ta.equals("datetime") && tb.equals("time")) {
            return true; // horas do dia (hora_comeco_venda...): a versão nova só guarda a hora
        }
        return false;
    }

    private static int[] precisao(String s) {
        if (s == null || s.trim().isEmpty()) {
            return new int[]{10, 0};
        }
        String[] p = s.split(",");
        return new int[]{Integer.parseInt(p[0].trim()), p.length > 1 ? Integer.parseInt(p[1].trim()) : 0};
    }

    static List<String> valoresEnum(String tipo) {
        List<String> v = new ArrayList<>();
        Matcher m = Pattern.compile("'((?:[^']|'')*)'").matcher(tipo.substring(tipo.indexOf('(')));
        while (m.find()) {
            v.add(m.group(1).replace("''", "'"));
        }
        return v;
    }

    private static String juntar(Set<String> valores) {
        StringBuilder b = new StringBuilder();
        for (String x : valores) {
            if (b.length() > 0) {
                b.append(',');
            }
            b.append('\'').append(x.replace("'", "''")).append('\'');
        }
        return b.toString();
    }

    private static boolean igual(String a, String b) {
        return a == null ? b == null : a.equals(b);
    }

    private static void aviso(Resultado r, Registo registo, String texto) {
        r.avisos.add(texto);
        registo.linha("   ! " + texto);
    }

    private static String nomeEntreCrases(String sql) {
        int i = sql.indexOf('`');
        return i < 0 ? "?" : sql.substring(i + 1, sql.indexOf('`', i + 1)).toLowerCase(Locale.ROOT);
    }

    private static String descrever(String sql) {
        Matcher m = Pattern.compile("(?i)^(CREATE( OR REPLACE)?|DROP|ALTER TABLE|INSERT INTO|UPDATE)\\s+(FUNCTION|PROCEDURE|TRIGGER|VIEW|TABLE( IF (NOT )?EXISTS)?)?\\s*`([^`]+)`").matcher(sql);
        if (m.find()) {
            String o = m.group(3) == null ? "" : m.group(3).toLowerCase(Locale.ROOT)
                    .replace("function", "função").replace("procedure", "procedimento").replace("view", "vista")
                    .replace("table if not exists", "tabela").replace("table", "tabela") + " ";
            return o + m.group(6);
        }
        return sql.length() > 60 ? sql.substring(0, 60) + "…" : sql;
    }

    private static String textoPermissao(String sql) {
        Matcher m = Pattern.compile("(SELECT \\d+, |SET `descricao` = )'((?:[^']|'')*)'").matcher(sql);
        return m.find() ? m.group(2).replace("''", "'") : "";
    }

    // =====================================================================
    // ESTRUTURA ACTUAL DA BASE (lida uma vez e actualizada a cada passo)
    // =====================================================================
    static final class Coluna {

        String tipo;
        boolean nulo;
        String omissao;
        boolean chavePrimaria;
    }

    private static final class Estrutura {

        private final Connection cn;
        final String bd;
        private final Set<String> tabelas = new HashSet<>();
        private final Map<String, Map<String, Coluna>> colunas = new HashMap<>();
        private final Map<String, Map<String, String>> indices = new HashMap<>(); // tabela -> nome -> colunas
        private final Map<String, Map<String, String>> fks = new HashMap<>();     // tabela -> nome -> coluna|referida

        Estrutura(Connection cn) throws SQLException {
            this.cn = cn;
            this.bd = cn.getCatalog();
            recarregar();
        }

        void recarregar() throws SQLException {
            tabelas.clear();
            colunas.clear();
            indices.clear();
            fks.clear();
            ler(null);
        }

        void recarregar(String tabela) throws SQLException {
            colunas.remove(tabela);
            indices.remove(tabela);
            fks.remove(tabela);
            ler(tabela);
        }

        private void ler(String tabela) throws SQLException {
            String filtro = tabela == null ? "" : " AND LOWER(table_name) = ?";
            try (PreparedStatement ps = cn.prepareStatement("SELECT LOWER(table_name) FROM information_schema.tables WHERE table_schema = ?"
                    + filtro)) {
                ps.setString(1, bd);
                if (tabela != null) {
                    ps.setString(2, tabela);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        tabelas.add(rs.getString(1));
                    }
                }
            }
            try (PreparedStatement ps = cn.prepareStatement("SELECT LOWER(table_name), LOWER(column_name), column_type, is_nullable, column_default, column_key"
                    + " FROM information_schema.columns WHERE table_schema = ?" + filtro)) {
                ps.setString(1, bd);
                if (tabela != null) {
                    ps.setString(2, tabela);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Coluna c = new Coluna();
                        c.tipo = rs.getString(3);
                        c.nulo = "YES".equals(rs.getString(4));
                        c.omissao = rs.getString(5);
                        c.chavePrimaria = "PRI".equals(rs.getString(6));
                        colunas.computeIfAbsent(rs.getString(1), k -> new HashMap<>()).put(rs.getString(2), c);
                    }
                }
            }
            try (PreparedStatement ps = cn.prepareStatement("SELECT LOWER(table_name), index_name, GROUP_CONCAT(LOWER(column_name) ORDER BY seq_in_index)"
                    + " FROM information_schema.statistics WHERE table_schema = ?" + filtro + " GROUP BY table_name, index_name")) {
                ps.setString(1, bd);
                if (tabela != null) {
                    ps.setString(2, tabela);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        indices.computeIfAbsent(rs.getString(1), k -> new HashMap<>()).put(rs.getString(2).toLowerCase(Locale.ROOT), rs.getString(3));
                    }
                }
            }
            try (PreparedStatement ps = cn.prepareStatement("SELECT LOWER(table_name), constraint_name, LOWER(column_name), LOWER(referenced_table_name)"
                    + " FROM information_schema.key_column_usage WHERE table_schema = ? AND referenced_table_name IS NOT NULL" + filtro)) {
                ps.setString(1, bd);
                if (tabela != null) {
                    ps.setString(2, tabela);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        fks.computeIfAbsent(rs.getString(1), k -> new HashMap<>()).put(rs.getString(2).toLowerCase(Locale.ROOT),
                                rs.getString(3) + "|" + rs.getString(4));
                    }
                }
            }
        }

        /** O CREATE completo do objecto que já existe (SHOW CREATE), para o repor se a nova versão falhar. */
        String criacao(String tipo, String nome) throws SQLException {
            try (Statement st = cn.createStatement();
                    ResultSet rs = st.executeQuery("SHOW CREATE " + tipo + " `" + nome + "`")) {
                return rs.next() ? rs.getString(3) : null;
            }
        }

        /** O corpo actual na base, ou null se não existir. */
        String definicao(String tipo, String nome) throws SQLException {
            String q = tipo.equals("VIEW") ? "SELECT view_definition FROM information_schema.views WHERE table_schema = ? AND table_name = ?"
                    : tipo.equals("TRIGGER") ? "SELECT action_statement FROM information_schema.triggers WHERE trigger_schema = ? AND trigger_name = ?"
                    : "SELECT routine_definition FROM information_schema.routines WHERE routine_schema = ? AND routine_name = ? AND routine_type = '" + tipo + "'";
            try (PreparedStatement ps = cn.prepareStatement(q)) {
                ps.setString(1, bd);
                ps.setString(2, nome);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? (rs.getString(1) == null ? "" : rs.getString(1)) : null;
                }
            }
        }

        boolean existeTabela(String t) {
            return tabelas.contains(t.toLowerCase(Locale.ROOT));
        }

        Coluna coluna(String t, String c) {
            Map<String, Coluna> m = colunas.get(t.toLowerCase(Locale.ROOT));
            return m == null ? null : m.get(c.toLowerCase(Locale.ROOT));
        }

        boolean temIndice(String t, String nome, String cols) {
            Map<String, String> m = indices.get(t.toLowerCase(Locale.ROOT));
            return m != null && (m.containsKey(nome.toLowerCase(Locale.ROOT)) || m.containsValue(cols.toLowerCase(Locale.ROOT)));
        }

        boolean temFk(String t, String nome, String col, String ref) {
            Map<String, String> m = fks.get(t.toLowerCase(Locale.ROOT));
            return m != null && (m.containsKey(nome.toLowerCase(Locale.ROOT))
                    || m.containsValue(col.toLowerCase(Locale.ROOT) + "|" + ref.toLowerCase(Locale.ROOT)));
        }
    }

    /** Uso fora do programa (testes): java util.acerto.AcertoBD base [script] */
    public static void main(String[] a) throws Exception {
        try (Connection cn = util.BDConexao.novaLigacaoBD(a[0])) {
            Resultado r = correr(cn, partir(lerScript(a.length > 1 ? a[1] : "acerto_bd")), new Registo() {
                @Override
                public void linha(String texto) {
                    System.out.println(texto);
                }

                @Override
                public void progresso(int feito, int total) {
                }
            });
            System.out.println("executados=" + r.executados + " jaEstavam=" + r.jaEstavam + " avisos=" + r.avisos.size() + " falhas=" + r.falhas.size());
            for (String f : r.falhas) {
                System.out.println("FALHA " + f);
            }
        }
    }
}
