package comercial.restaurante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Leitura e gravação das fichas técnicas. Gravar cria sempre uma versão nova e
 * desactiva a anterior, na mesma transacção: a receita antiga nunca se perde.
 */
public final class FichaDados {

    private FichaDados() {
    }

    public static final class Artigo {

        public int codigo;
        public String designacao, unidade;
        public boolean stocavel, temFicha;
        /** Preço de venda (artigo) e de compra (ingrediente). */
        public double precoVenda, precoCompra, conteudo;

        @Override
        public String toString() {
            return designacao;
        }
    }

    public static final class Linha {

        public int ingrediente;
        public String designacao, unidadeStock;
        public UnidadeMedida unidade = UnidadeMedida.UNIDADE;
        public double bruto, liquido, precoCompra;
        /** Quantidade da receita x factor = quantidade na unidade do stock. */
        public double factor = 1;

        public double custo() {
            return bruto * factor * precoCompra;
        }

        /** Percentagem que se perde ao limpar e preparar. */
        public double perda() {
            return bruto > 0 && liquido > 0 ? (1 - liquido / bruto) * 100 : 0;
        }
    }

    public static final class Ficha {

        public int id, versao = 1;
        public boolean activa;
        public String tipo = FichaConsumo.HORA;
        public double rendimento = 1;
        public final List<Linha> linhas = new ArrayList<>();

        public double custoTotal() {
            double t = 0;
            for (Linha l : linhas) {
                t += l.custo();
            }
            return t;
        }

        public double custoDose() {
            return rendimento > 0 ? custoTotal() / rendimento : 0;
        }
    }

    /**
     * Lê o que o utilizador escreve, com ponto ou vírgula nos decimais: 0.250,
     * 0,250 e 1.500,75. Com os dois sinais, o último é o decimal.
     */
    public static double numero(String texto) {
        String t = texto == null ? "" : texto.trim().replace(" ", "").replace("\u00A0", "");
        if (t.isEmpty()) {
            return 0;
        }
        int ponto = t.lastIndexOf('.'), virgula = t.lastIndexOf(',');
        if (ponto >= 0 && virgula >= 0) {
            t = ponto > virgula ? t.replace(",", "") : t.replace(".", "").replace(',', '.');
        } else {
            t = t.replace(',', '.');
        }
        return Double.parseDouble(t);
    }

    public static List<Artigo> artigos(Connection cn) throws SQLException {
        List<Artigo> lista = new ArrayList<>();
        String sql = "SELECT p.codigo, p.designacao, p.stocavel, p.factor_conversao, u.descricao AS unidade,"
                + " EXISTS (SELECT 1 FROM ficha_tecnica f WHERE f.produto_id = p.codigo AND f.activa = 1) AS tem,"
                + " (SELECT x.preco_venda FROM tb_preco x WHERE x.fk_produto = p.codigo AND x.qtd_baixo = 0"
                + "  ORDER BY x.pk_preco DESC LIMIT 1) AS venda,"
                + " (SELECT x.preco_compra FROM tb_preco x WHERE x.fk_produto = p.codigo"
                + "  ORDER BY x.pk_preco DESC LIMIT 1) AS compra"
                + " FROM tb_produto p LEFT JOIN unidade u ON u.pk_unidade = p.cod_unidade"
                + " WHERE p.status <> 'Desactivo' ORDER BY p.designacao";
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Artigo a = new Artigo();
                a.codigo = rs.getInt("codigo");
                a.designacao = rs.getString("designacao") == null ? "" : rs.getString("designacao").trim();
                a.stocavel = "true".equalsIgnoreCase(rs.getString("stocavel"));
                a.unidade = rs.getString("unidade") == null ? "Unidade" : rs.getString("unidade");
                a.temFicha = rs.getInt("tem") == 1;
                a.precoVenda = rs.getDouble("venda");
                a.precoCompra = rs.getDouble("compra");
                a.conteudo = rs.getDouble("factor_conversao");
                lista.add(a);
            }
        }
        return lista;
    }

    /**
     * Ficha activa do artigo; se não houver, a última guardada com o nome actual
     * do artigo, por activar. null = nunca teve.
     */
    public static Ficha ler(Connection cn, int produto) throws SQLException {
        Ficha f = null;
        try (PreparedStatement ps = cn.prepareStatement("SELECT f.* FROM ficha_tecnica f"
                + " JOIN tb_produto p ON p.codigo = f.produto_id WHERE f.produto_id = ?"
                + " AND (f.activa = 1 OR TRIM(f.prato) = LEFT(TRIM(p.designacao), 100))"
                + " AND EXISTS (SELECT 1 FROM linha_ficha_tecnica l WHERE l.ficha_tecnica_id = f.id)"
                + " ORDER BY f.activa DESC, f.id DESC LIMIT 1")) {
            ps.setInt(1, produto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    f = new Ficha();
                    f.id = rs.getInt("id");
                    f.versao = Math.max(1, rs.getInt("versao"));
                    f.activa = rs.getInt("activa") == 1;
                    f.tipo = rs.getString("tipo_consumo") == null ? FichaConsumo.HORA : rs.getString("tipo_consumo");
                    f.rendimento = rs.getDouble("qtd_composto") > 0 ? rs.getDouble("qtd_composto") : 1;
                }
            }
        }
        if (f == null) {
            return null;
        }
        try (PreparedStatement ps = cn.prepareStatement("SELECT l.*, u.descricao AS unidade_stock,"
                + " (SELECT x.preco_compra FROM tb_preco x WHERE x.fk_produto = l.igrendiente_id"
                + "  ORDER BY x.pk_preco DESC LIMIT 1) AS compra"
                + " FROM linha_ficha_tecnica l LEFT JOIN tb_produto p ON p.codigo = l.igrendiente_id"
                + " LEFT JOIN unidade u ON u.pk_unidade = p.cod_unidade WHERE l.ficha_tecnica_id = ? ORDER BY l.id")) {
            ps.setInt(1, f.id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Linha l = new Linha();
                    l.ingrediente = rs.getInt("igrendiente_id");
                    l.designacao = rs.getString("igrendiente_designacao");
                    l.unidadeStock = rs.getString("unidade_stock") == null ? "Unidade" : rs.getString("unidade_stock");
                    String receita = rs.getString("unidade_receita");
                    l.unidade = UnidadeMedida.de(receita == null ? rs.getString("unidade") : receita);
                    l.bruto = rs.getDouble("qtd_bruto");
                    l.liquido = rs.getDouble("qtd_liquido");
                    l.factor = rs.getDouble("factor_stock");
                    if (l.factor <= 0) {
                        double compra = rs.getDouble("unidade_compra");
                        l.factor = compra > 0 ? 1 / compra : 1;
                    }
                    double compra = rs.getDouble("compra");
                    l.precoCompra = compra > 0 ? compra : rs.getDouble("preco_unitario");
                    f.linhas.add(l);
                }
            }
        }
        return f;
    }

    /**
     * Grava uma versão nova e deixa-a activa. O artigo passa a serviço (feito na
     * hora) ou a produto com stock (em lote): é isso que decide o que a venda abate.
     */
    public static void gravar(Connection cn, Artigo a, Ficha f, int usuario) throws SQLException {
        if (f.linhas.isEmpty()) {
            throw new SQLException("a ficha não tem ingredientes");
        }
        boolean auto = cn.getAutoCommit();
        cn.setAutoCommit(false);
        try {
            int versao = 1;
            // tranca o artigo: dois postos a gravar ao mesmo tempo não deixam duas fichas activas
            try (PreparedStatement ps = cn.prepareStatement("SELECT codigo FROM tb_produto WHERE codigo = ? FOR UPDATE")) {
                ps.setInt(1, a.codigo);
                ps.executeQuery().close();
            }
            try (PreparedStatement ps = cn.prepareStatement("SELECT MAX(versao) FROM ficha_tecnica WHERE produto_id = ?")) {
                ps.setInt(1, a.codigo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        versao = rs.getInt(1) + 1;
                    }
                }
            }
            desactivar(cn, a.codigo, usuario);
            double dose = f.custoDose();
            int id;
            try (PreparedStatement ps = cn.prepareStatement("INSERT INTO ficha_tecnica (produto_id, data_criacao,"
                    + " usuario_id_criacao, data_actualizacao, usuario_id_actualizacao, custo_produto, percentagem_ganho,"
                    + " custo_venda, qtd_composto, prato, activa, versao, tipo_consumo)"
                    + " VALUES (?, NOW(), ?, NOW(), ?, ?, ?, ?, ?, ?, 1, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, a.codigo);
                ps.setInt(2, usuario);
                ps.setInt(3, usuario);
                ps.setDouble(4, dose);
                ps.setDouble(5, dose > 0 ? (a.precoVenda - dose) * 100 / dose : 0);
                ps.setDouble(6, a.precoVenda);
                ps.setDouble(7, f.rendimento);
                ps.setString(8, cortar(a.designacao, 100));
                ps.setInt(9, versao);
                ps.setString(10, f.tipo);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    id = rs.getInt(1);
                }
            }
            try (PreparedStatement ps = cn.prepareStatement("INSERT INTO linha_ficha_tecnica (igrendiente_id,"
                    + " igrendiente_designacao, unidade, preco_unitario, qtd_bruto, qtd_liquido, factor_correcao,"
                    + " custo_total, unidade_compra, ficha_tecnica_id, unidade_receita, factor_stock)"
                    + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                for (Linha l : f.linhas) {
                    ps.setInt(1, l.ingrediente);
                    ps.setString(2, cortar(l.designacao, 115));
                    ps.setString(3, cortar(l.unidadeStock, 45));
                    ps.setDouble(4, l.precoCompra);
                    ps.setDouble(5, l.bruto);
                    ps.setDouble(6, l.liquido);
                    ps.setDouble(7, l.liquido > 0 ? l.bruto / l.liquido : 1);
                    ps.setDouble(8, l.custo());
                    ps.setDouble(9, 1 / l.factor);
                    ps.setInt(10, id);
                    ps.setString(11, l.unidade.nome);
                    ps.setDouble(12, l.factor);
                    ps.executeUpdate();
                }
            }
            boolean stock = FichaConsumo.LOTE.equals(f.tipo);
            try (PreparedStatement ps = cn.prepareStatement("UPDATE tb_produto SET stocavel = ? WHERE codigo = ?")) {
                ps.setString(1, stock ? "true" : "false");
                ps.setInt(2, a.codigo);
                ps.executeUpdate();
            }
            cn.commit();
            a.stocavel = stock;
            a.temFicha = true;
            f.id = id;
            f.versao = versao;
            f.activa = true;
        } catch (SQLException | RuntimeException e) {
            cn.rollback();
            throw e;
        } finally {
            cn.setAutoCommit(auto);
        }
    }

    /** O artigo deixa de consumir ingredientes; a ficha continua guardada. */
    public static void desactivar(Connection cn, int produto, int usuario) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("UPDATE ficha_tecnica SET activa = 0, data_actualizacao = NOW(),"
                + " usuario_id_actualizacao = ? WHERE produto_id = ? AND activa = 1")) {
            ps.setInt(1, usuario);
            ps.setInt(2, produto);
            ps.executeUpdate();
        }
    }

    private static String cortar(String t, int max) {
        return t == null ? "" : t.length() > max ? t.substring(0, max) : t;
    }
}
