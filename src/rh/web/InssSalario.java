package rh.web;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Base e taxa do INSS (Decreto Presidencial 227/18). Paga-se sobre a
 * remuneração ilíquida; ficam de fora os itens marcados como "não paga INSS"
 * (subsídio de férias, abono de família e outras prestações sociais).
 */
public final class InssSalario {

    public static final double TAXA = 0.03, TAXA_REFORMADO = 0.08;
    private static final int REMUNERACOES = 1, ABONOS = 3;
    private static final String MARCA = "inss_itens_iniciados";

    private InssSalario() {
    }

    /** Subsídio, remuneração ou abono que pode entrar no recibo. */
    public static final class Item {

        /** 0 = subsídio (tb_subsidios); 1 ou 3 = remuneração ou abono (master_table). */
        public int grupo;
        public int id;
        public String nome = "";
        public boolean pagaInss = true;
        /** Só nos subsídios: as faltas injustificadas reduzem o valor. */
        public boolean reduzFaltas;

        public String tipo() {
            return grupo == 0 ? "Subsídio" : grupo == REMUNERACOES ? "Remuneração" : "Abono";
        }

        /** Alimentação e transporte: o IRT reconhece-os pelo código. */
        public boolean nomeFixo() {
            return grupo == 0 && (id == util.DVML.ID_SUBSIDIO_ALIMENTACAO || id == util.DVML.ID_SUBSIDIO_TRANSPORTE);
        }
    }

    static void garantirEstrutura(Connection cn, Statement st) throws SQLException {
        if (!DadosRH.temColuna(cn, "tb_subsidios", "incidencia_inss")) {
            st.execute("ALTER TABLE tb_subsidios ADD COLUMN incidencia_inss TINYINT(4) DEFAULT 1");
        }
        if (!DadosRH.temColuna(cn, "master_table", "paga_inss")) {
            st.execute("ALTER TABLE master_table ADD COLUMN paga_inss TINYINT(1) NOT NULL DEFAULT 1");
        }
        if (!DadosRH.temColuna(cn, "tb_funcionario", "reformado")) {
            st.execute("ALTER TABLE tb_funcionario ADD COLUMN reformado TINYINT(1) NOT NULL DEFAULT 0");
        }
        if (!DadosRH.temColuna(cn, "recibo_rh", "base_inss")) {
            st.execute("ALTER TABLE recibo_rh ADD COLUMN base_inss DOUBLE NULL");
            // recibos já processados: a base com que os 3% foram calculados (sem abonos)
            st.executeUpdate("UPDATE recibo_rh r SET r.base_inss = (SELECT SUM(i.remuneracao) - SUM(IF(i.descricao LIKE 'Falt%', i.desconto, 0))"
                    + " FROM item_recibo_rh i WHERE i.fk_recibo_rh = r.pk_recibo_rh AND i.descricao <> 'Abono Familiar'"
                    + " AND i.descricao NOT IN (SELECT m.designcao FROM master_table m WHERE m.fk_master_table = 3 AND m.designcao IS NOT NULL))");
        }
        // uma só vez: o que já existir com nome de férias ou de família não paga (o MySQL iguala "feria" a "féria")
        if (st.executeUpdate("INSERT IGNORE INTO rh_config (chave, valor) VALUES ('" + MARCA + "', '1')") > 0) {
            st.executeUpdate("UPDATE tb_subsidios SET incidencia_inss = 0 WHERE descricao LIKE '%feria%' OR descricao LIKE '%famil%'");
            st.executeUpdate("UPDATE master_table SET paga_inss = 0 WHERE fk_master_table IN (1, 3)"
                    + " AND (designcao LIKE '%feria%' OR designcao LIKE '%famil%')");
        }
    }

    // ------------------------------------------------------------- cálculo
    /** 3%, 8% se for reformado, 0 se a ficha disser que não desconta. */
    public static double taxa(entity.TbFuncionario f) {
        if (!"Sim".equals(f.getDescontoSegurancaSocial())) {
            return 0;
        }
        try (Connection cn = DadosRH.ligacao(); PreparedStatement ps = cn.prepareStatement(
                "SELECT reformado FROM tb_funcionario WHERE idFuncionario = ?")) {
            ps.setInt(1, f.getIdFuncionario());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) == 1 ? TAXA_REFORMADO : TAXA;
            }
        } catch (Exception e) {
            throw new IllegalStateException("Não foi possível ler a taxa do INSS.", e);
        }
    }

    public static String descricao(double taxa) {
        return "INSS (" + Math.round(taxa * 100) + "%)";
    }

    /** Códigos dos subsídios que não pagam INSS. */
    public static Set<Integer> subsidiosIsentos() {
        Set<Integer> s = new HashSet<>();
        try (Connection cn = DadosRH.ligacao(); Statement st = cn.createStatement();
                ResultSet rs = st.executeQuery("SELECT idSubsidios FROM tb_subsidios WHERE incidencia_inss = 0")) {
            while (rs.next()) {
                s.add(rs.getInt(1));
            }
        } catch (Exception e) {
            throw new IllegalStateException("Não foi possível ler os subsídios.", e);
        }
        return s;
    }

    /** Remunerações e abonos do período que pagam INSS. */
    public static double extras(int idFuncionario, java.util.Date de, java.util.Date ate) {
        try (Connection cn = DadosRH.ligacao(); PreparedStatement ps = cn.prepareStatement("SELECT COALESCE(SUM(i.valor), 0) FROM item_salario_extra i"
                + " JOIN master_table m ON m.pk_master_table = i.fk_master_table WHERE DATE(i.data_hora) BETWEEN ? AND ?"
                + " AND i.fk_tb_funcionario = ? AND m.fk_master_table IN (1, 3) AND m.paga_inss = 1")) {
            ps.setDate(1, new Date(de.getTime()));
            ps.setDate(2, new Date(ate.getTime()));
            ps.setInt(3, idFuncionario);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getDouble(1);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Não foi possível ler as remunerações e abonos.", e);
        }
    }

    /** Guarda no recibo a base usada: os mapas não mudam se as opções mudarem depois. */
    public static void guardarBase(int idRecibo, double base) {
        try (Connection cn = DadosRH.ligacao(); PreparedStatement ps = cn.prepareStatement("UPDATE recibo_rh SET base_inss = ? WHERE pk_recibo_rh = ?")) {
            ps.setDouble(1, Math.round(base * 100) / 100d);
            ps.setInt(2, idRecibo);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new IllegalStateException("Não foi possível guardar a base do INSS.", e);
        }
    }

    // ------------------------------------------------------------- itens
    public static List<Item> itens(Connection cn) throws SQLException {
        List<Item> l = new ArrayList<>();
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(
                "SELECT 0 g, idSubsidios id, CONVERT(descricao USING utf8) nome, COALESCE(incidencia_inss, 1) inss, COALESCE(incidencia, 0) faltas FROM tb_subsidios"
                + " UNION ALL SELECT fk_master_table, pk_master_table, CONVERT(designcao USING utf8), paga_inss, 0 FROM master_table WHERE fk_master_table IN (1, 3)"
                + " ORDER BY 1, 2")) {
            while (rs.next()) {
                Item i = new Item();
                i.grupo = rs.getInt(1);
                i.id = rs.getInt(2);
                i.nome = DadosRH.t(rs.getString(3));
                i.pagaInss = rs.getInt(4) != 0;
                i.reduzFaltas = rs.getInt(5) != 0;
                l.add(i);
            }
        }
        return l;
    }

    /** Pelo nome, é das prestações que a lei deixa de fora? */
    public static boolean isentoPeloNome(String nome) {
        String n = UiRH.normalizar(nome);
        return n.contains("feria") || n.contains("famil");
    }

    /** O que impede de gravar, ou null. Os recibos e mapas reconhecem os itens pelo nome. */
    public static String erro(List<Item> l) {
        Set<String> nomes = new HashSet<>();
        for (Item i : l) {
            String n = UiRH.normalizar(i.nome);
            if (n.isEmpty()) {
                return "Há um item sem nome.";
            }
            if (i.nome.length() > 45) {
                return "\"" + i.nome + "\" tem mais de 45 letras.";
            }
            if (n.equals("vencimento") || n.equals("abono familiar") || n.startsWith("falt") || n.startsWith("ins")
                    || n.startsWith("irt") || n.startsWith("irps") || n.startsWith("desconto")) {
                return "\"" + i.nome + "\" é um nome reservado do recibo. Escolha outro.";
            }
            if (!nomes.add(n)) {
                return "\"" + i.nome + "\" está repetido.";
            }
        }
        return null;
    }

    public static void gravar(Connection cn, List<Item> l) throws SQLException {
        boolean auto = cn.getAutoCommit();
        cn.setAutoCommit(false);
        try {
            for (Item i : l) {
                String sql = i.grupo == 0
                        ? i.id == 0 ? "INSERT INTO tb_subsidios (descricao, incidencia_inss, incidencia) VALUES (?, ?, ?)"
                                : "UPDATE tb_subsidios SET descricao = ?, incidencia_inss = ?, incidencia = ? WHERE idSubsidios = ?"
                        : i.id == 0 ? "INSERT INTO master_table (designcao, paga_inss, fk_master_table) VALUES (?, ?, ?)"
                                : "UPDATE master_table SET designcao = ?, paga_inss = ?, fk_master_table = ? WHERE pk_master_table = ?";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, i.nome);
                    ps.setInt(2, i.pagaInss ? 1 : 0);
                    ps.setInt(3, i.grupo == 0 ? (i.reduzFaltas ? 1 : 0) : i.grupo);
                    if (i.id != 0) {
                        ps.setInt(4, i.id);
                    }
                    ps.executeUpdate();
                }
            }
            cn.commit();
        } catch (SQLException | RuntimeException e) {
            cn.rollback();
            throw e;
        } finally {
            cn.setAutoCommit(auto);
        }
    }
}
