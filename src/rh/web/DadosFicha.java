package rh.web;

import java.math.BigInteger;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Dados da Ficha do Funcionário. Tudo o que a ficha grava (funcionário,
 * salário, subsídios, conta e agregado) vai numa só transacção: ou fica tudo
 * ou não fica nada. A alteração é sempre pelo id, nunca pelo número escrito.
 */
public final class DadosFicha {

    private DadosFicha() {
    }

    /** Linha de uma tabela auxiliar (função, departamento, regime...). */
    public static final class Opcao {

        public final int id;
        public final String nome;

        Opcao(int id, String nome) {
            this.id = id;
            this.nome = nome;
        }

        @Override
        public String toString() {
            return nome;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Opcao && ((Opcao) o).id == id;
        }

        @Override
        public int hashCode() {
            return id;
        }
    }

    /** Tabelas auxiliares da ficha: tabela, chave, designação. */
    public enum Tabela {
        FUNCAO("tb_funcao", "pk_funcao", "designacao"),
        DEPARTAMENTO("tb_departamento", "pk_departamento", "designacao"),
        GRAU("tb_grau_academico", "pk_grau_academico", "designacao"),
        ESPECIALIDADE("tb_especialidade", "pk_especialidade", "designacao"),
        REGIME("modalidade", "pk_modalidade", "designacao"),
        ESTADO_CIVIL("tb_estado_civil", "pk_estado_civil", "designacao"),
        SUBSIDIO("tb_subsidios", "idSubsidios", "descricao");

        final String tabela, chave, nome;

        Tabela(String tabela, String chave, String nome) {
            this.tabela = tabela;
            this.chave = chave;
            this.nome = nome;
        }
    }

    public static final class Subsidio {

        public Opcao tipo;
        public double valor;
    }

    public static final class Familiar {

        public String nome = "";
        public LocalDate nascimento;
        public double valor;
    }

    public static final class Anexo {

        public int id;
        public String ficheiro = "", tipo = "";
        /** 0 = documento antigo, só na pasta do computador onde foi adicionado. */
        public long tamanho;
        public java.time.LocalDateTime data;
    }

    public static final class Ficha {

        public int id;
        public String numero = "", nome = "", sexo = "", morada = "", telefone1 = "", telefone2 = "";
        public LocalDate nascimento;
        public int estadoCivil, grau, especialidade, funcao, departamento, regime;
        public String documento = "", numeroDocumento = "";
        public LocalDate emissaoDocumento, validadeDocumento;
        public String nif = "", numeroInss = "";
        public boolean descontaInss = true, reformado, activo = true, contaFechada;
        /** Admissão na empresa (não muda nas renovações) e início do contrato em vigor. */
        public LocalDate admissao, inicioContrato, fimContrato;
        public String tipoContrato = "", duracao = "";
        public double salario;
        public String formaPagamento = "Transferência", numeroConta = "", iban = "";
        public final List<Subsidio> subsidios = new ArrayList<>();
        public final List<Familiar> agregado = new ArrayList<>();
    }

    // =====================================================================
    // TABELAS AUXILIARES
    // =====================================================================
    public static List<Opcao> opcoes(Connection cn, Tabela t) throws SQLException {
        List<Opcao> l = new ArrayList<>();
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(
                "SELECT " + t.chave + ", " + t.nome + " FROM " + t.tabela + " ORDER BY " + t.nome)) {
            while (rs.next()) {
                l.add(new Opcao(rs.getInt(1), DadosRH.t(rs.getString(2))));
            }
        }
        return l;
    }

    /** Acrescenta uma designação (ou devolve a que já existe com o mesmo nome). */
    public static Opcao novaOpcao(Connection cn, Tabela t, String nome) throws SQLException {
        for (Opcao o : opcoes(cn, t)) {
            if (UiRH.normalizar(o.nome).equals(UiRH.normalizar(nome))) {
                return o;
            }
        }
        try (PreparedStatement ps = cn.prepareStatement("INSERT INTO " + t.tabela + " (" + t.nome + ") VALUES (?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nome);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return new Opcao(rs.getInt(1), nome);
            }
        }
    }

    /** Número a propor para um funcionário novo: o maior número já usado, mais um. */
    public static String proximoNumero(Connection cn) throws SQLException {
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(CAST(numero_funcionario AS UNSIGNED)), 0) + 1"
                + " FROM tb_funcionario WHERE numero_funcionario REGEXP '^[0-9]{1,9}$'")) {
            rs.next();
            return rs.getString(1);
        }
    }

    // =====================================================================
    // LER
    // =====================================================================
    public static Ficha ler(Connection cn, int id) throws SQLException {
        Ficha f = new Ficha();
        try (PreparedStatement ps = cn.prepareStatement("SELECT * FROM tb_funcionario WHERE idFuncionario = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("O funcionário já não existe.");
                }
                f.id = id;
                f.numero = DadosRH.t(rs.getString("numero_funcionario"));
                f.nome = DadosRH.t(rs.getString("nome"));
                f.sexo = DadosRH.t(rs.getString("sexo"));
                f.morada = DadosRH.t(rs.getString("morada"));
                f.telefone1 = telefone(rs.getString("telefone_1"));
                f.telefone2 = telefone(rs.getString("telefone_2"));
                if (f.telefone1.isEmpty() && f.telefone2.isEmpty()) {
                    f.telefone1 = telefone(DadosRH.t(rs.getString("telefone")).split("/")[0]);
                }
                f.nascimento = DadosRH.data(rs.getDate("data_nascimento"));
                f.estadoCivil = rs.getInt("fk_estado_civil");
                f.grau = rs.getInt("fk_grau_academico");
                f.especialidade = rs.getInt("fk_especialidade");
                f.funcao = rs.getInt("fk_funcao");
                f.departamento = rs.getInt("fk_departamento");
                f.regime = rs.getInt("fk_modalidade");
                f.documento = DadosRH.t(rs.getString("docID"));
                f.numeroDocumento = semNA(rs.getString("ndocID"));
                f.emissaoDocumento = DadosRH.data(rs.getDate("data_emissao_docID"));
                f.validadeDocumento = DadosRH.data(rs.getDate("data_validade_docID"));
                f.nif = semNA(rs.getString("nif"));
                f.numeroInss = semNA(rs.getString("n_seguranca_social"));
                f.descontaInss = "Sim".equals(rs.getString("desconto_seguranca_social"));
                f.reformado = rs.getInt("reformado") == 1;
                int activo = rs.getInt("activo");
                boolean semActivo = rs.wasNull();
                f.contaFechada = rs.getInt("conta_fechada") == 1;
                f.activo = (semActivo || activo == 1) && rs.getInt("idStatusFK") != 2 && !f.contaFechada;
                f.inicioContrato = DadosRH.data(rs.getDate("data_inicio_contrato"));
                f.admissao = DadosRH.data(rs.getDate("data_contrato"));
                if (f.admissao == null) {
                    f.admissao = f.inicioContrato;
                }
                f.fimContrato = DadosRH.data(rs.getDate("data_fim_contrato"));
                f.tipoContrato = DadosRH.t(rs.getString("tipo_contrato"));
                f.duracao = DadosRH.t(rs.getString("duracao_contrato"));
                f.formaPagamento = DadosRH.t(rs.getString("forma_pagamento"));
            }
        }
        f.salario = salario(cn, id);
        try (PreparedStatement ps = cn.prepareStatement("SELECT numero_conta, iban FROM tb_conta WHERE idFuncionarioFK = ? ORDER BY idContaPK LIMIT 1")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    f.numeroConta = DadosRH.t(rs.getString(1));
                    f.iban = DadosRH.t(rs.getString(2));
                }
            }
        }
        f.subsidios.addAll(subsidios(cn, id));
        f.agregado.addAll(agregado(cn, id));
        return f;
    }

    /** O salário em vigor é o último registado (os anteriores ficam como histórico). */
    private static double salario(Connection cn, int id) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT valor_tempo FROM tb_salario WHERE idFuncionarioFK = ? ORDER BY idSalarioFK DESC LIMIT 1")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    private static List<Subsidio> subsidios(Connection cn, int id) throws SQLException {
        List<Subsidio> l = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement("SELECT s.idSubsidios, s.descricao, i.valor_subsidio FROM tb_item_subsidios_funcionario i"
                + " JOIN tb_subsidios s ON s.idSubsidios = i.idSubsidioFK WHERE i.idFuncionarioFK = ? ORDER BY i.idItemSubsidiosFuncionario")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Subsidio s = new Subsidio();
                    s.tipo = new Opcao(rs.getInt(1), DadosRH.t(rs.getString(2)));
                    s.valor = rs.getDouble(3);
                    l.add(s);
                }
            }
        }
        return l;
    }

    private static List<Familiar> agregado(Connection cn, int id) throws SQLException {
        List<Familiar> l = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement("SELECT nome_filho, data_nascimento, valor FROM agregado_familiar"
                + " WHERE fk_funcionario = ? ORDER BY pk_agregado_familiar")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Familiar a = new Familiar();
                    a.nome = DadosRH.t(rs.getString(1));
                    a.nascimento = DadosRH.data(rs.getDate(2));
                    a.valor = rs.getDouble(3);
                    l.add(a);
                }
            }
        }
        return l;
    }

    // =====================================================================
    // GRAVAR
    // =====================================================================
    /** O número já é de outro funcionário? Devolve o nome dele (null se estiver livre). */
    public static String donoDoNumero(Connection cn, String numero, int excepto) throws SQLException {
        return outro(cn, "numero_funcionario", numero, excepto);
    }

    public static String outroComNome(Connection cn, String nome, int excepto) throws SQLException {
        return outro(cn, "nome", nome, excepto);
    }

    static String donoDoDocumento(Connection cn, String numero, int excepto) throws SQLException {
        return outro(cn, "ndocID", numero, excepto);
    }

    private static String outro(Connection cn, String coluna, String valor, int excepto) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("SELECT nome FROM tb_funcionario WHERE " + coluna + " = ? AND idFuncionario <> ? LIMIT 1")) {
            ps.setString(1, valor);
            ps.setInt(2, excepto);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? DadosRH.t(rs.getString(1)) : null;
            }
        }
    }

    private static final String[] COLUNAS = {"numero_funcionario", "nome", "sexo", "morada", "telefone_1", "telefone_2", "telefone",
        "data_nascimento", "fk_estado_civil", "fk_grau_academico", "fk_especialidade", "fk_funcao", "fk_departamento", "fk_modalidade",
        "docID", "ndocID", "data_emissao_docID", "data_validade_docID", "nif", "n_seguranca_social", "desconto_seguranca_social", "reformado",
        "data_contrato", "data_inicio_contrato", "data_fim_contrato", "tipo_contrato", "duracao_contrato", "forma_pagamento", "activo"};

    /** Grava a ficha toda numa transacção e devolve o id do funcionário. */
    public static int gravar(Connection cn, Ficha f, int idUsuario, int idEmpresa) throws SQLException {
        boolean auto = cn.getAutoCommit();
        cn.setAutoCommit(false);
        try {
            String dono = donoDoNumero(cn, f.numero, f.id);
            if (dono != null) {
                throw new SQLException("O número " + f.numero + " já é de " + dono + ".");
            }
            int id = f.id > 0 ? alterar(cn, f) : inserir(cn, f, idUsuario, idEmpresa);
            // salário: um registo novo só quando o valor muda (o anterior fica no histórico)
            double salarioAntes = f.id == 0 ? 0 : salario(cn, id);
            if (f.id == 0 || Math.abs(salarioAntes - f.salario) > 0.004) {
                if (Math.abs(salarioAntes - f.salario) > 0.004) {
                    DadosRH.registarAlteracao(cn, id, "Salário base", salarioAntes, f.salario, f.id == 0 ? "Ficha nova" : "Alterado na ficha", idUsuario);
                }
                try (PreparedStatement ps = cn.prepareStatement("INSERT INTO tb_salario (valor_tempo, idFuncionarioFK) VALUES (?, ?)")) {
                    ps.setDouble(1, f.salario);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }
            }
            gravarConta(cn, f, id);
            List<Subsidio> subsidiosAntes = subsidios(cn, id);
            if (!textoSubsidios(subsidiosAntes).equals(textoSubsidios(f.subsidios))) {
                registarSubsidios(cn, id, subsidiosAntes, f.subsidios, f.id == 0 ? "Ficha nova" : "Alterado na ficha", idUsuario);
                apagar(cn, "tb_item_subsidios_funcionario", "idFuncionarioFK", id);
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO tb_item_subsidios_funcionario (valor_subsidio, idSubsidioFK, idFuncionarioFK) VALUES (?, ?, ?)")) {
                    for (Subsidio s : f.subsidios) {
                        ps.setDouble(1, s.valor);
                        ps.setInt(2, s.tipo.id);
                        ps.setInt(3, id);
                        ps.executeUpdate();
                    }
                }
            }
            if (!textoAgregado(agregado(cn, id)).equals(textoAgregado(f.agregado))) {
                apagar(cn, "agregado_familiar", "fk_funcionario", id);
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO agregado_familiar (nome_filho, data_nascimento, valor, fk_funcionario) VALUES (?, ?, ?, ?)")) {
                    for (Familiar a : f.agregado) {
                        ps.setString(1, a.nome);
                        ps.setObject(2, sql(a.nascimento), Types.DATE);
                        ps.setDouble(3, a.valor);
                        ps.setInt(4, id);
                        ps.executeUpdate();
                    }
                }
            }
            cn.commit();
            return id;
        } catch (SQLException | RuntimeException e) {
            cn.rollback();
            throw e;
        } finally {
            cn.setAutoCommit(auto);
        }
    }

    private static void registarSubsidios(Connection cn, int id, List<Subsidio> antes, List<Subsidio> depois, String motivo, int idUsuario) throws SQLException {
        java.util.Map<Opcao, double[]> m = new java.util.LinkedHashMap<>();
        for (Subsidio s : antes) {
            m.computeIfAbsent(s.tipo, k -> new double[2])[0] += s.valor;
        }
        for (Subsidio s : depois) {
            m.computeIfAbsent(s.tipo, k -> new double[2])[1] += s.valor;
        }
        for (java.util.Map.Entry<Opcao, double[]> e : m.entrySet()) {
            if (Math.abs(e.getValue()[0] - e.getValue()[1]) > 0.004) {
                DadosRH.registarAlteracao(cn, id, e.getKey().nome, e.getValue()[0], e.getValue()[1], motivo, idUsuario);
            }
        }
    }

    private static int inserir(Connection cn, Ficha f, int idUsuario, int idEmpresa) throws SQLException {
        StringBuilder marcas = new StringBuilder();
        for (int i = 0; i < COLUNAS.length + 2; i++) {
            marcas.append(i == 0 ? "?" : ", ?");
        }
        try (PreparedStatement ps = cn.prepareStatement("INSERT INTO tb_funcionario (" + String.join(", ", COLUNAS)
                + ", fkUsuario, fk_empresa, idStatusFK, conta_fechada) VALUES (" + marcas + ", 1, 0)", Statement.RETURN_GENERATED_KEYS)) {
            int n = valores(ps, f);
            ps.setInt(n++, idUsuario);
            ps.setInt(n, idEmpresa);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static int alterar(Connection cn, Ficha f) throws SQLException {
        // reactivar reabre a conta; desactivar só mexe em "activo" (o fecho de contrato tem ecrã próprio)
        String estado = f.activo ? ", idStatusFK = 1, conta_fechada = 0, motivo_fecho = NULL" : "";
        try (PreparedStatement ps = cn.prepareStatement("UPDATE tb_funcionario SET " + String.join(" = ?, ", COLUNAS) + " = ?" + estado
                + " WHERE idFuncionario = ?")) {
            ps.setInt(valores(ps, f), f.id);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("O funcionário já não existe.");
            }
        }
        return f.id;
    }

    /** Preenche os valores pela ordem de COLUNAS; devolve o índice seguinte. */
    private static int valores(PreparedStatement ps, Ficha f) throws SQLException {
        boolean determinado = "Determinado".equals(f.tipoContrato);
        Object[] v = {f.numero, f.nome, f.sexo, f.morada, f.telefone1, f.telefone2,
            f.telefone1 + (f.telefone2.isEmpty() ? "" : "/" + f.telefone2),
            sql(f.nascimento), chave(f.estadoCivil), chave(f.grau), chave(f.especialidade), chave(f.funcao), chave(f.departamento), chave(f.regime),
            f.documento.isEmpty() ? null : f.documento, f.numeroDocumento, sql(f.emissaoDocumento), sql(f.validadeDocumento),
            f.nif, f.numeroInss.isEmpty() ? "N/A" : f.numeroInss, f.descontaInss ? "Sim" : "Não", f.reformado ? 1 : 0,
            sql(f.admissao), sql(f.inicioContrato), determinado ? sql(f.fimContrato) : null, f.tipoContrato,
            determinado ? f.duracao : "Indeterminado", f.formaPagamento, f.activo ? 1 : 2};
        for (int i = 0; i < v.length; i++) {
            ps.setObject(i + 1, v[i]);
        }
        return v.length + 1;
    }

    private static void gravarConta(Connection cn, Ficha f, int id) throws SQLException {
        Integer conta = null;
        try (PreparedStatement ps = cn.prepareStatement("SELECT idContaPK FROM tb_conta WHERE idFuncionarioFK = ? ORDER BY idContaPK LIMIT 1")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    conta = rs.getInt(1);
                }
            }
        }
        if (conta == null && f.numeroConta.isEmpty() && f.iban.isEmpty()) {
            return;
        }
        try (PreparedStatement ps = cn.prepareStatement(conta == null
                ? "INSERT INTO tb_conta (numero_conta, iban, idFuncionarioFK, idBancoFK) VALUES (?, ?, ?, (SELECT MIN(idBanco) FROM tb_banco))"
                : "UPDATE tb_conta SET numero_conta = ?, iban = ? WHERE idContaPK = ?")) {
            ps.setString(1, f.numeroConta);
            ps.setString(2, f.iban);
            ps.setInt(3, conta == null ? id : conta);
            ps.executeUpdate();
        }
    }

    private static void apagar(Connection cn, String tabela, String coluna, int id) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("DELETE FROM " + tabela + " WHERE " + coluna + " = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    static String textoSubsidios(List<Subsidio> l) {
        StringBuilder b = new StringBuilder();
        for (Subsidio s : l) {
            b.append(s.tipo.id).append('=').append(s.valor).append(';');
        }
        return b.toString();
    }

    static String textoAgregado(List<Familiar> l) {
        StringBuilder b = new StringBuilder();
        for (Familiar a : l) {
            b.append(a.nome).append('|').append(a.nascimento).append('|').append(a.valor).append(';');
        }
        return b.toString();
    }

    // =====================================================================
    // DOCUMENTOS (guardados na base: abrem em qualquer posto e vão na cópia de segurança)
    // =====================================================================
    public static final int MAX_ANEXO = 5 * 1024 * 1024;
    private static final int PARTE = 256 * 1024;

    public static List<Anexo> anexos(Connection cn, int idFuncionario) throws SQLException {
        List<Anexo> l = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement("SELECT a.pk_anexos, a.nome_ficheiro, a.data_hora, a.descricao,"
                + " (SELECT SUM(LENGTH(p.dados)) FROM rh_anexo_parte p WHERE p.fk_anexo = a.pk_anexos)"
                + " FROM anexos a WHERE a.fk_funcionario = ? ORDER BY a.pk_anexos")) {
            ps.setInt(1, idFuncionario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Anexo a = new Anexo();
                    a.id = rs.getInt(1);
                    a.ficheiro = DadosRH.t(rs.getString(2));
                    a.data = DadosRH.dataHora(rs.getTimestamp(3));
                    a.tipo = DadosRH.t(rs.getString(4));
                    a.tamanho = rs.getLong(5);
                    l.add(a);
                }
            }
        }
        return l;
    }

    /** Grava o documento e o seu conteúdo: ou fica tudo ou não fica nada. */
    public static void gravarAnexo(Connection cn, int idFuncionario, String tipo, String ficheiro, byte[] dados, int idUsuario) throws SQLException {
        emTransaccao(cn, () -> {
            int id;
            try (PreparedStatement ps = cn.prepareStatement("INSERT INTO anexos (data_hora, nome_ficheiro, descricao, fk_funcionario, fk_usuario)"
                    + " VALUES (NOW(), ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, ficheiro);
                ps.setString(2, tipo);
                ps.setInt(3, idFuncionario);
                ps.setInt(4, idUsuario);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    id = rs.getInt(1);
                }
            }
            gravarPartes(cn, id, dados);
        });
    }

    /** Documento antigo, que só existia na pasta deste computador: passa para a base. */
    public static void guardarConteudo(Connection cn, int idAnexo, byte[] dados) throws SQLException {
        emTransaccao(cn, () -> {
            apagar(cn, "rh_anexo_parte", "fk_anexo", idAnexo);
            gravarPartes(cn, idAnexo, dados);
        });
    }

    private static void gravarPartes(Connection cn, int idAnexo, byte[] dados) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("INSERT INTO rh_anexo_parte (fk_anexo, parte, dados) VALUES (?, ?, ?)")) {
            for (int i = 0, n = 0; i < dados.length; i += PARTE, n++) {
                ps.setInt(1, idAnexo);
                ps.setInt(2, n);
                ps.setBytes(3, java.util.Arrays.copyOfRange(dados, i, Math.min(dados.length, i + PARTE)));
                ps.executeUpdate();
            }
        }
    }

    public static byte[] conteudo(Connection cn, int idAnexo) throws SQLException {
        java.io.ByteArrayOutputStream b = new java.io.ByteArrayOutputStream();
        try (PreparedStatement ps = cn.prepareStatement("SELECT dados FROM rh_anexo_parte WHERE fk_anexo = ? ORDER BY parte")) {
            ps.setInt(1, idAnexo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    byte[] d = rs.getBytes(1);
                    b.write(d, 0, d.length);
                }
            }
        }
        return b.toByteArray();
    }

    public static void eliminarAnexo(Connection cn, int id) throws SQLException {
        emTransaccao(cn, () -> {
            apagar(cn, "rh_anexo_parte", "fk_anexo", id);
            apagar(cn, "anexos", "pk_anexos", id);
        });
    }

    private interface Passos {

        void correr() throws SQLException;
    }

    private static void emTransaccao(Connection cn, Passos p) throws SQLException {
        boolean auto = cn.getAutoCommit();
        cn.setAutoCommit(false);
        try {
            p.correr();
            cn.commit();
        } catch (SQLException | RuntimeException e) {
            cn.rollback();
            throw e;
        } finally {
            cn.setAutoCommit(auto);
        }
    }

    // =====================================================================
    // REGRAS E FORMATOS
    // =====================================================================
    /** Último dia de um contrato: 12 meses a contar de 01/10/2026 acabam em 30/09/2027. Null sem duração em meses. */
    public static LocalDate fimDoContrato(LocalDate inicio, String duracao) {
        String meses = duracao == null ? "" : duracao.replaceAll("\\D", "");
        return inicio == null || meses.isEmpty() ? null : inicio.plusMonths(Integer.parseInt(meses)).minusDays(1);
    }

    /** "(+244) 923-456-789" a partir de qualquer forma de escrever; os números estrangeiros ficam como estão. */
    public static String telefone(String s) {
        String x = DadosRH.t(s);
        String d = x.replaceAll("\\D", "");
        if (d.length() == 12 && d.startsWith("244")) {
            d = d.substring(3);
        }
        if (d.length() == 9) {
            return "(+244) " + d.substring(0, 3) + "-" + d.substring(3, 6) + "-" + d.substring(6);
        }
        return d.isEmpty() || "244".equals(d) ? "" : x;
    }

    /** IBAN sem espaços nem pontos. */
    public static String ibanLimpo(String s) {
        return DadosRH.t(s).replaceAll("[^A-Za-z0-9]", "").toUpperCase();
    }

    /** Como os mapas o mostram: AO06.0000.0000.0000.0000.0000.0 */
    public static String ibanFormatado(String s) {
        return ibanLimpo(s).replaceAll("(.{4})(?=.)", "$1.");
    }

    /** Erro do IBAN angolano (AO + 23 algarismos, dígitos de controlo), ou null se estiver certo. */
    public static String erroIban(String s) {
        String x = ibanLimpo(s);
        if (!x.matches("AO\\d{23}")) {
            return "O IBAN tem de ter 25 caracteres: AO06 e mais 21 algarismos (tem " + x.length() + ").";
        }
        StringBuilder n = new StringBuilder();
        for (char c : (x.substring(4) + x.substring(0, 4)).toCharArray()) {
            n.append(Character.getNumericValue(c));
        }
        return new BigInteger(n.toString()).mod(BigInteger.valueOf(97)).intValue() == 1 ? null
                : "Os dígitos de controlo do IBAN não batem certo: há um algarismo errado.";
    }

    private static String semNA(String s) {
        String x = DadosRH.t(s);
        return "N/A".equalsIgnoreCase(x) ? "" : x;
    }

    private static Date sql(LocalDate d) {
        return d == null ? null : Date.valueOf(d);
    }

    private static Integer chave(int id) {
        return id == 0 ? null : id;
    }
}
