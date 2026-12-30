package comercial.restaurante;

import java.awt.Component;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import util.DVML;

/**
 * Consumo dos ingredientes pelas fichas técnicas. É o único sítio que abate ou
 * devolve ingredientes: balcão, mesas, produção em lote, notas de crédito e
 * facturas que a AGT invalida passam todos por aqui.
 *
 * <ul>
 * <li>Só conta a ficha activa do artigo.</li>
 * <li>HORA: os ingredientes saem quando o prato é vendido.</li>
 * <li>LOTE: saem na Entrada de Pratos; a venda abate só o prato pronto.</li>
 * <li>Consulta de mesa: abate logo (a comida já saiu). Quando é facturada, o
 * que ela abateu é anulado e fica só o consumo da factura.</li>
 * <li>Cada movimento fica em consumo_ingrediente, com o custo do momento; as
 * devoluções fazem-se a partir daí e não da ficha, que pode ter mudado.</li>
 * </ul>
 *
 * Nunca fecha a ligação: a da BDConexao é partilhada por todo o sistema. Dentro
 * da transacção de quem chama usa um savepoint: a factura já foi à AGT e não
 * pode cair por causa do stock. A falha fica por avisar ({@link #mostrarAvisos}).
 */
public final class FichaConsumo {

    public static final String HORA = "HORA";
    public static final String LOTE = "LOTE";

    private static final double ZERO = 1e-9;
    private static final StringBuffer AVISOS = new StringBuffer();
    /** Artigos cuja falta já foi avisada nesta sessão: num serviço cheio não se repete a cada pedido. */
    private static final Set<Integer> JA_AVISADOS = new HashSet<>();

    private FichaConsumo() {
    }

    private interface Trabalho {

        void fazer() throws SQLException;
    }

    /** Uma linha da ficha já convertida: quantidade em unidades de stock, por dose. */
    public static final class Necessidade {

        public int ficha, ingrediente;
        public String designacao, unidade;
        public double porDose, custoUnitario;
        /** false = serviço ou artigo apagado: conta para o custo, mas não tem stock. */
        public boolean temStock;
    }

    // ------------------------------------------------------------------ venda
    /**
     * Abate os ingredientes de uma factura ou consulta de mesa já gravada com os
     * seus itens. Chamar outra vez para a mesma venda não faz nada.
     *
     * @param produtosAbatidos true nos ecrãs que, na consulta de mesa, também
     * abatem o próprio produto (bebidas): fica registado para se anular quando a
     * consulta for facturada, senão a factura abate-o segunda vez
     */
    public static boolean consumirVenda(Connection cn, int idVenda, boolean produtosAbatidos) {
        return executar(cn, "ingredientes da venda " + idVenda, () -> {
            int doc, armazem, usuario;
            String numero;
            try (PreparedStatement ps = cn.prepareStatement("SELECT * FROM tb_venda WHERE codigo = ?")) {
                ps.setInt(1, idVenda);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || "I".equalsIgnoreCase(estado(rs))) {
                        return; // inválida na AGT: não abate
                    }
                    doc = rs.getInt("fk_documento");
                    armazem = rs.getInt("idArmazemFK");
                    usuario = rs.getInt("codigo_usuario");
                    numero = rs.getString("cod_fact");
                }
            }
            boolean consulta = doc == DVML.DOC_FACTURA_CONSULTA_MESA;
            if (doc != DVML.DOC_FACTURA_RECIBO_FR && doc != DVML.DOC_FACTURA_FT && !consulta) {
                return;
            }
            if (jaConsumida(cn, idVenda)) {
                return;
            }
            int cozinha = armazemCozinha(cn);
            for (Map.Entry<Integer, double[]> e : itens(cn, idVenda).entrySet()) {
                int produto = e.getKey();
                double doses = e.getValue()[0];
                if (e.getValue()[1] > 0) { // produto com stock: o ecrã de venda é que o abate
                    // sem linha de stock neste armazém o ecrã também não abateu nada
                    if (consulta && produtosAbatidos && temLinhaStock(cn, produto, armazem)) {
                        Movimento m = new Movimento(idVenda, idVenda, "VENDA", armazem, usuario);
                        m.produto = produto;
                        m.ingrediente = produto;
                        m.doses = doses;
                        m.quantidade = doses;
                        m.temStock = true;
                        m.gravar(cn);
                    }
                    continue;
                }
                abater(cn, necessidades(cn, produto, HORA), produto, doses, cozinha, usuario,
                        "VENDA", idVenda, idVenda, numero);
            }
        });
    }

    /** A consulta de mesa passou a factura: anula o que ela tinha abatido (a factura abate o seu). */
    public static boolean anularConsulta(Connection cn, String numeroConsulta) {
        return executar(cn, "consulta de mesa " + numeroConsulta, () -> {
            List<Integer> ids = new ArrayList<>();
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT codigo FROM tb_venda WHERE cod_fact = ? AND fk_documento = " + DVML.DOC_FACTURA_CONSULTA_MESA)) {
                ps.setString(1, numeroConsulta);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ids.add(rs.getInt(1));
                    }
                }
            }
            for (int id : ids) {
                devolver(cn, id, id, "ESTORNO", null, true);
            }
        });
    }

    /** A AGT invalidou uma factura que já tinha abatido stock (emitida offline). */
    public static boolean anularVenda(Connection cn, int idVenda) {
        return executar(cn, "anulação do consumo da venda " + idVenda,
                () -> devolver(cn, idVenda, idVenda, "ESTORNO", null, true));
    }

    /**
     * Nota de crédito.
     *
     * @param total true = anula a factura inteira; false = só os itens da nota
     * @param repor true = os ingredientes voltam ao stock (o prato não chegou a
     * ser feito); false = ficam registados como perda
     */
    public static boolean notaCredito(Connection cn, int idNota, int idVenda, boolean total, boolean repor) {
        return executar(cn, "ingredientes da nota de crédito " + idNota, () -> {
            Map<Integer, Double> partes = null;
            if (!total) {
                partes = new LinkedHashMap<>();
                Map<Integer, double[]> vendidos = itens(cn, idVenda);
                for (Map.Entry<Integer, double[]> e : itens(cn, idNota).entrySet()) {
                    double[] v = vendidos.get(e.getKey());
                    if (v != null && v[0] > 0) {
                        partes.put(e.getKey(), Math.min(1, e.getValue()[0] / v[0]));
                    }
                }
            }
            devolver(cn, idVenda, idNota, "DEVOLUCAO", partes, repor);
        });
    }

    /** Pergunta se a comida chegou a ser feita e trata os ingredientes. Sem pratos na factura não pergunta nada. */
    public static void perguntarNotaCredito(Component pai, Connection cn, int idNota, int idVenda, boolean total) {
        try {
            if (!temConsumo(cn, idVenda)) {
                return;
            }
        } catch (SQLException e) {
            System.err.println("[FichaConsumo] nota de crédito " + idNota + ": " + e.getMessage());
            return;
        }
        boolean feitos = util.ui.Mensagem.confirmar(pai, util.ui.Mensagem.Tipo.PERGUNTA, "Ingredientes",
                "Esta factura tem pratos com ficha técnica.\n\nOs pratos chegaram a ser confeccionados?\n\n"
                + "Sim: os ingredientes ficam registados como perda.\nNão: os ingredientes voltam ao stock.",
                "Sim, foram feitos", "Não, repor stock");
        notaCredito(cn, idNota, idVenda, total, !feitos);
        mostrarAvisos();
    }

    // --------------------------------------------------------------- produção
    /**
     * Entrada de Pratos: abate os ingredientes das doses produzidas e dá entrada
     * do prato pronto. Rebenta se falhar: aí ainda se pode desistir de tudo.
     */
    public static void produzir(Connection cn, int idEntrada, int produto, double doses, int armazemPratos, int usuario) throws SQLException {
        List<Necessidade> lista = necessidades(cn, produto, LOTE);
        if (lista.isEmpty()) {
            throw new SQLException("o artigo " + produto + " não tem ficha técnica activa de produção em lote");
        }
        String documento = "Produção " + idEntrada;
        abater(cn, lista, produto, doses, armazemCozinha(cn), usuario, "PRODUCAO", 0, idEntrada, documento);
        double custo = 0;
        for (Necessidade n : lista) {
            custo += n.porDose * n.custoUnitario;
        }
        mexerStock(cn, produto, armazemPratos, doses, custo, usuario, documento);
    }

    // ----------------------------------------------------------------- faltas
    /** Ingredientes que não chegam para estas doses (artigo → doses). tipo: HORA na venda, LOTE na produção. */
    public static List<String> faltas(Connection cn, Map<Integer, Double> pratos, String tipo) throws SQLException {
        int cozinha = armazemCozinha(cn);
        Map<Integer, Double> precisa = new LinkedHashMap<>();
        Map<Integer, String> nomes = new LinkedHashMap<>();
        for (Map.Entry<Integer, Double> p : pratos.entrySet()) {
            for (Necessidade n : necessidades(cn, p.getKey(), tipo)) {
                if (n.temStock) {
                    precisa.merge(n.ingrediente, n.porDose * p.getValue(), Double::sum);
                    nomes.put(n.ingrediente, n.designacao);
                }
            }
        }
        List<String> faltam = new ArrayList<>();
        for (Map.Entry<Integer, Double> e : precisa.entrySet()) {
            double existe = existencia(cn, e.getKey(), cozinha);
            if (existe + ZERO < e.getValue()) {
                faltam.add(nomes.get(e.getKey()) + " (existe " + numero(existe) + ", precisa " + numero(e.getValue()) + ")");
            }
        }
        return faltam;
    }

    /**
     * Antes de vender: com ingredientes em falta avisa e deixa continuar, ou
     * bloqueia, conforme as Configurações. Um erro na verificação nunca impede a venda.
     */
    public static boolean podeVender(Component pai, Connection cn, Map<Integer, Double> pratos) {
        try {
            List<String> faltam = faltas(cn, pratos, HORA);
            if (faltam.isEmpty()) {
                JA_AVISADOS.removeAll(pratos.keySet());
                return true;
            }
            String texto = "Ingredientes sem stock suficiente na cozinha:\n\n• " + String.join("\n• ", faltam);
            if (bloqueiaSemStock(cn)) {
                util.ui.Mensagem.aviso(pai, texto + "\n\nO artigo não pode ser vendido.");
                return false;
            }
            if (JA_AVISADOS.addAll(pratos.keySet())) {
                util.ui.Mensagem.aviso(pai, texto + "\n\nPode continuar: o stock fica negativo até ser acertado.");
            }
        } catch (SQLException e) {
            System.err.println("[FichaConsumo] verificação de ingredientes: " + e.getMessage());
        }
        return true;
    }

    public static boolean podeVender(Component pai, Connection cn, int produto, double doses) {
        Map<Integer, Double> m = new LinkedHashMap<>();
        m.put(produto, doses);
        return podeVender(pai, cn, m);
    }

    /** Mostra o que falhou no abate. Chamar só depois do commit. */
    public static void mostrarAvisos() {
        String texto;
        synchronized (AVISOS) {
            texto = AVISOS.toString();
            AVISOS.setLength(0);
        }
        if (!texto.isEmpty()) {
            util.ui.Mensagem.aviso(null, "O documento ficou gravado, mas o stock dos ingredientes não foi actualizado:\n\n"
                    + texto + "\nAcerte o stock destes ingredientes manualmente.");
        }
    }

    // ---------------------------------------------------------- configurações
    /** Armazém de onde saem os ingredientes; sem configuração é o 1, como sempre foi. */
    public static int armazemCozinha(Connection cn) throws SQLException {
        try (Statement st = cn.createStatement();
                ResultSet rs = st.executeQuery("SELECT armazem_cozinha FROM tb_dados_instituicao LIMIT 1")) {
            int a = rs.next() ? rs.getInt(1) : 0;
            return a > 0 ? a : DVML.ARMAZEM_DEFAUTL;
        }
    }

    public static boolean bloqueiaSemStock(Connection cn) throws SQLException {
        try (Statement st = cn.createStatement();
                ResultSet rs = st.executeQuery("SELECT falta_ingredientes FROM tb_dados_instituicao LIMIT 1")) {
            return rs.next() && "Bloquear".equalsIgnoreCase(rs.getString(1));
        }
    }

    public static void gravarConfiguracao(Connection cn, int armazem, boolean bloquear) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "UPDATE tb_dados_instituicao SET armazem_cozinha = ?, falta_ingredientes = ?")) {
            ps.setInt(1, armazem);
            ps.setString(2, bloquear ? "Bloquear" : "Avisar");
            ps.executeUpdate();
        }
    }

    // ---------------------------------------------------------------- interno
    /** Ingredientes por dose da ficha activa. tipo null = qualquer. */
    public static List<Necessidade> necessidades(Connection cn, int produto, String tipo) throws SQLException {
        List<Necessidade> lista = new ArrayList<>();
        String sql = "SELECT f.id, f.qtd_composto, f.tipo_consumo, l.igrendiente_id, l.igrendiente_designacao, l.qtd_bruto,"
                + " l.factor_stock, l.unidade_compra, l.preco_unitario, l.unidade, p.stocavel,"
                + " (SELECT pr.preco_compra FROM tb_preco pr WHERE pr.fk_produto = l.igrendiente_id"
                + "  ORDER BY pr.pk_preco DESC LIMIT 1) AS preco_actual"
                + " FROM ficha_tecnica f JOIN linha_ficha_tecnica l ON l.ficha_tecnica_id = f.id"
                + " LEFT JOIN tb_produto p ON p.codigo = l.igrendiente_id"
                + " WHERE f.activa = 1 AND f.produto_id = ? ORDER BY l.id";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, produto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (tipo != null && !tipo.equals(rs.getString("tipo_consumo"))) {
                        continue;
                    }
                    double rendimento = rs.getDouble("qtd_composto");
                    double factor = rs.getDouble("factor_stock");
                    if (factor <= 0) { // ficha antiga: a mesma conversão que ela já usava no custo
                        double compra = rs.getDouble("unidade_compra");
                        factor = compra > 0 ? 1 / compra : 1;
                    }
                    Necessidade n = new Necessidade();
                    n.ficha = rs.getInt("id");
                    n.ingrediente = rs.getInt("igrendiente_id");
                    n.designacao = rs.getString("igrendiente_designacao");
                    n.unidade = rs.getString("unidade");
                    n.porDose = rs.getDouble("qtd_bruto") * factor / (rendimento > 0 ? rendimento : 1);
                    double preco = rs.getDouble("preco_actual");
                    n.custoUnitario = preco > 0 ? preco : rs.getDouble("preco_unitario");
                    n.temStock = "true".equalsIgnoreCase(rs.getString("stocavel"));
                    lista.add(n);
                }
            }
        }
        return lista;
    }

    private static void abater(Connection cn, List<Necessidade> lista, int produto, double doses, int armazem,
            int usuario, String tipo, int idVenda, int idDocumento, String numero) throws SQLException {
        for (Necessidade n : lista) {
            Movimento m = new Movimento(idVenda, idDocumento, tipo, armazem, usuario);
            m.produto = produto;
            m.ficha = n.ficha;
            m.ingrediente = n.ingrediente;
            m.doses = doses;
            m.quantidade = n.porDose * doses;
            m.custoUnitario = n.custoUnitario;
            m.temStock = n.temStock;
            m.gravar(cn);
            if (n.temStock) {
                mexerStock(cn, n.ingrediente, armazem, -m.quantidade, n.custoUnitario, usuario, numero);
            }
        }
    }

    /** partes null = tudo; senão, artigo vendido → fracção a devolver. Nunca devolve mais do que ainda falta devolver. */
    private static void devolver(Connection cn, int idVenda, int idDocumento, String tipo, Map<Integer, Double> partes,
            boolean repor) throws SQLException {
        String sql = "SELECT produto_id, ficha_id, ingrediente_id, armazem_id, tem_stock, MAX(custo_unitario) custo,"
                + " MAX(usuario_id) usuario, SUM(IF(tipo = 'VENDA', quantidade, 0)) saiu,"
                + " SUM(quantidade) - SUM(perda) resta, SUM(IF(tipo = 'VENDA', doses, 0)) doses"
                + " FROM consumo_ingrediente WHERE id_venda = ?"
                + " GROUP BY produto_id, ficha_id, ingrediente_id, armazem_id, tem_stock";
        List<Movimento> lista = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idVenda);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Double parte = partes == null ? Double.valueOf(1) : partes.get(rs.getInt("produto_id"));
                    double q = parte == null ? 0 : Math.min(rs.getDouble("saiu") * parte, rs.getDouble("resta"));
                    if (q <= ZERO) {
                        continue;
                    }
                    Movimento m = new Movimento(idVenda, idDocumento, repor ? tipo : "PERDA",
                            rs.getInt("armazem_id"), rs.getInt("usuario"));
                    m.produto = rs.getInt("produto_id");
                    m.ficha = rs.getInt("ficha_id");
                    m.ingrediente = rs.getInt("ingrediente_id");
                    m.temStock = rs.getInt("tem_stock") == 1;
                    m.custoUnitario = rs.getDouble("custo");
                    m.doses = -rs.getDouble("doses") * parte;
                    m.quantidade = repor ? -q : 0;
                    m.perda = repor ? 0 : q;
                    lista.add(m);
                }
            }
        }
        for (Movimento m : lista) {
            m.gravar(cn);
            if (repor && m.temStock) {
                mexerStock(cn, m.ingrediente, m.armazem, -m.quantidade, m.custoUnitario, m.usuario, tipo + " " + idDocumento);
            }
        }
    }

    /** Soma (ou tira) directamente na linha do stock, sem ler antes: dois postos ao mesmo tempo não se atropelam. */
    private static void mexerStock(Connection cn, int produto, int armazem, double delta, double custo, int usuario,
            String documento) throws SQLException {
        int linhas;
        try (PreparedStatement ps = cn.prepareStatement("UPDATE tb_stock SET quantidade_existente ="
                + " IFNULL(quantidade_existente, 0) + ? WHERE cod_produto_codigo = ? AND cod_armazem = ?")) {
            ps.setDouble(1, delta);
            ps.setInt(2, produto);
            ps.setInt(3, armazem);
            linhas = ps.executeUpdate();
        }
        if (linhas == 0) { // nunca entrou neste armazém: fica negativo, para se ver que falta dar entrada
            try (PreparedStatement ps = cn.prepareStatement("INSERT INTO tb_stock (cod_produto_codigo, dataEntrada,"
                    + " quantidade_existente, status, preco_venda, quant_critica, quant_baixa, quantidade_antiga,"
                    + " cod_armazem, preco_venda_grosso, qtd_grosso) VALUES (?, NOW(), ?, 'true', 0, 0, 0, 0, ?, 0, 0)")) {
                ps.setInt(1, produto);
                ps.setDouble(2, delta);
                ps.setInt(3, armazem);
                ps.executeUpdate();
            }
        }
        double depois = existencia(cn, produto, armazem);
        // mapa de movimentos de stock: informativo, bases antigas podem não ter a tabela
        try (PreparedStatement ps = cn.prepareStatement("INSERT INTO movimentacao (produto_id, data_mov, tipo, documento,"
                + " quantidade_anterior, quantidade, quantidade_actual, valor_unitario, valor_total, usuario_id, armazem_id)"
                + " VALUES (?, NOW(), ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            ps.setInt(1, produto);
            ps.setString(2, delta < 0 ? "SAIDA" : "ENTRADA");
            ps.setString(3, documento);
            ps.setDouble(4, depois - delta);
            ps.setDouble(5, Math.abs(delta));
            ps.setDouble(6, depois);
            ps.setDouble(7, custo);
            ps.setDouble(8, custo * Math.abs(delta));
            ps.setInt(9, usuario);
            ps.setInt(10, armazem);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[FichaConsumo] movimentacao: " + e.getMessage());
        }
    }

    public static double existencia(Connection cn, int produto, int armazem) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT quantidade_existente FROM tb_stock WHERE cod_produto_codigo = ? AND cod_armazem = ?")) {
            ps.setInt(1, produto);
            ps.setInt(2, armazem);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    private static boolean temLinhaStock(Connection cn, int produto, int armazem) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT 1 FROM tb_stock WHERE cod_produto_codigo = ? AND cod_armazem = ? LIMIT 1")) {
            ps.setInt(1, produto);
            ps.setInt(2, armazem);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** artigo → { quantidade, 1 se tem stock próprio }. */
    private static Map<Integer, double[]> itens(Connection cn, int idVenda) throws SQLException {
        Map<Integer, double[]> m = new LinkedHashMap<>();
        try (PreparedStatement ps = cn.prepareStatement("SELECT i.codigo_produto, SUM(i.quantidade), p.stocavel"
                + " FROM tb_item_venda i JOIN tb_produto p ON p.codigo = i.codigo_produto"
                + " WHERE i.codigo_venda = ? GROUP BY i.codigo_produto, p.stocavel")) {
            ps.setInt(1, idVenda);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    m.put(rs.getInt(1), new double[]{rs.getDouble(2), "true".equalsIgnoreCase(rs.getString(3)) ? 1 : 0});
                }
            }
        }
        return m;
    }

    private static boolean jaConsumida(Connection cn, int idVenda) throws SQLException {
        return existe(cn, "SELECT 1 FROM consumo_ingrediente WHERE id_venda = ? AND tipo = 'VENDA' LIMIT 1", idVenda);
    }

    private static boolean temConsumo(Connection cn, int idVenda) throws SQLException {
        return existe(cn, "SELECT 1 FROM consumo_ingrediente WHERE id_venda = ?"
                + " HAVING SUM(quantidade) - SUM(perda) > 0.000001", idVenda);
    }

    private static boolean existe(Connection cn, String sql, int id) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static String estado(ResultSet rs) {
        try {
            return rs.getString("estado");
        } catch (SQLException e) {
            return null; // base sem facturação electrónica
        }
    }

    private static String numero(double v) {
        return new java.text.DecimalFormat("#,##0.###").format(v);
    }

    private static boolean executar(Connection cn, String oQue, Trabalho t) {
        boolean propria = false;
        Savepoint ponto = null;
        try {
            propria = cn.getAutoCommit();
            if (propria) {
                cn.setAutoCommit(false);
            } else {
                ponto = cn.setSavepoint("ficha_consumo");
            }
            t.fazer();
            if (propria) {
                cn.commit();
            } else {
                cn.releaseSavepoint(ponto);
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            AVISOS.append("• ").append(oQue).append(": ").append(e.getMessage()).append('\n');
            try {
                if (propria) {
                    cn.rollback();
                } else if (ponto != null) {
                    cn.rollback(ponto);
                }
            } catch (SQLException x) {
                System.err.println("[FichaConsumo] rollback: " + x.getMessage());
            }
            return false;
        } finally {
            if (propria) {
                try {
                    cn.setAutoCommit(true);
                } catch (SQLException x) {
                    System.err.println("[FichaConsumo] autocommit: " + x.getMessage());
                }
            }
        }
    }

    /** Linha de consumo_ingrediente. quantidade > 0 sai do stock; < 0 volta. */
    private static final class Movimento {

        final int idVenda, idDocumento, armazem, usuario;
        final String tipo;
        int produto, ficha, ingrediente;
        double doses, quantidade, perda, custoUnitario;
        boolean temStock;

        Movimento(int idVenda, int idDocumento, String tipo, int armazem, int usuario) {
            this.idVenda = idVenda;
            this.idDocumento = idDocumento;
            this.tipo = tipo;
            this.armazem = armazem;
            this.usuario = usuario;
        }

        void gravar(Connection cn) throws SQLException {
            try (PreparedStatement ps = cn.prepareStatement("INSERT INTO consumo_ingrediente (data_mov, tipo, id_venda,"
                    + " id_documento, produto_id, ficha_id, ingrediente_id, doses, quantidade, perda, custo_unitario,"
                    + " custo_total, tem_stock, armazem_id, usuario_id)"
                    + " VALUES (NOW(), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                ps.setString(1, tipo);
                ps.setInt(2, idVenda);
                ps.setInt(3, idDocumento);
                ps.setInt(4, produto);
                ps.setInt(5, ficha);
                ps.setInt(6, ingrediente);
                ps.setDouble(7, doses);
                ps.setDouble(8, quantidade);
                ps.setDouble(9, perda);
                ps.setDouble(10, custoUnitario);
                ps.setDouble(11, custoUnitario * quantidade);
                ps.setInt(12, temStock ? 1 : 0);
                ps.setInt(13, armazem);
                ps.setInt(14, usuario);
                ps.executeUpdate();
            }
        }
    }
}
