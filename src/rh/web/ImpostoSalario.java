package rh.web;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Tabelas do imposto sobre o salário (IRT, e IRPS a partir de 2027), cada uma
 * com a data em que entra em vigor. O recibo usa a tabela do mês que está a
 * ser processado; uma tabela nova regista-se no ecrã, sem mexer no programa.
 */
public final class ImpostoSalario {

    private ImpostoSalario() {
    }

    /** Imposto = parcela + (matéria colectável - acima) x taxa, para o que passa de "acima". */
    public static final class Escalao {

        public final double acima, parcela, taxa;

        public Escalao(double acima, double parcela, double taxa) {
            this.acima = acima;
            this.parcela = parcela;
            this.taxa = taxa;
        }
    }

    public static final class Tabela {

        public int id;
        public String nome = "IRT";
        public LocalDate inicio;
        /** Parte isenta do subsídio de alimentação e do de transporte, cada um. */
        public double isencaoSubsidio;
        public final List<Escalao> escaloes = new ArrayList<>();

        public Escalao escalao(double materia) {
            Escalao certo = escaloes.get(0);
            for (Escalao e : escaloes) {
                if (materia > e.acima) {
                    certo = e;
                }
            }
            return certo;
        }

        public double imposto(double materia) {
            Escalao e = escalao(materia);
            return Math.max(0, e.parcela + (materia - e.acima) * e.taxa / 100);
        }

        @Override
        public String toString() {
            return nome + "  ·  desde " + UiRH.data(inicio);
        }
    }

    /** Lei 14/25 (OGE 2026), Anexo I: em vigor desde 01/01/2026. */
    private static final double[][] IRT_2026 = {
        {0, 0, 0}, {150000, 12500, 16}, {200000, 31250, 18}, {300000, 49250, 19}, {500000, 87250, 20}, {1000000, 187250, 21},
        {1500000, 292250, 22}, {2000000, 402250, 23}, {2500000, 517250, 24}, {5000000, 1117250, 24.5}, {10000000, 2342250, 25}};
    /** A tabela que o sistema usava, só para reprocessar meses anteriores a 2026. */
    private static final double[][] IRT_ANTERIOR = {
        {0, 0, 0}, {70000, 3000, 10}, {100000, 6000, 13}, {150000, 12500, 16}, {200000, 31250, 18}, {300000, 49250, 19}, {500000, 87250, 20},
        {1000000, 187250, 21}, {1500000, 292250, 22}, {2000000, 402250, 23}, {2500000, 517250, 24}, {5000000, 1117250, 24.5}, {10000000, 2342250, 25}};

    static void garantirEstrutura(Connection cn, Statement st) throws SQLException {
        st.execute("CREATE TABLE IF NOT EXISTS rh_imposto (pk INT NOT NULL AUTO_INCREMENT PRIMARY KEY, nome VARCHAR(20) NOT NULL,"
                + " inicio DATE NOT NULL, isencao_subsidio DOUBLE NOT NULL, UNIQUE KEY (inicio)) ENGINE=InnoDB DEFAULT CHARSET=utf8");
        st.execute("CREATE TABLE IF NOT EXISTS rh_imposto_escalao (fk_imposto INT NOT NULL, acima DOUBLE NOT NULL,"
                + " parcela DOUBLE NOT NULL, taxa DOUBLE NOT NULL, PRIMARY KEY (fk_imposto, acima)) ENGINE=InnoDB DEFAULT CHARSET=utf8");
        try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM rh_imposto")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }
        gravar(cn, inicial(LocalDate.of(2000, 1, 1), IRT_ANTERIOR));
        gravar(cn, inicial(LocalDate.of(2026, 1, 1), IRT_2026));
    }

    private static Tabela inicial(LocalDate inicio, double[][] linhas) {
        Tabela t = new Tabela();
        t.inicio = inicio;
        t.isencaoSubsidio = 30000;
        for (double[] l : linhas) {
            t.escaloes.add(new Escalao(l[0], l[1], l[2]));
        }
        return t;
    }

    /** Todas, a mais recente primeiro. */
    public static List<Tabela> tabelas(Connection cn) throws SQLException {
        List<Tabela> l = new ArrayList<>();
        try (Statement st = cn.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT pk, nome, inicio, isencao_subsidio FROM rh_imposto ORDER BY inicio DESC")) {
                while (rs.next()) {
                    Tabela t = new Tabela();
                    t.id = rs.getInt(1);
                    t.nome = rs.getString(2);
                    t.inicio = rs.getDate(3).toLocalDate();
                    t.isencaoSubsidio = rs.getDouble(4);
                    l.add(t);
                }
            }
            for (Tabela t : l) {
                try (ResultSet rs = st.executeQuery("SELECT acima, parcela, taxa FROM rh_imposto_escalao WHERE fk_imposto = " + t.id + " ORDER BY acima")) {
                    while (rs.next()) {
                        t.escaloes.add(new Escalao(rs.getDouble(1), rs.getDouble(2), rs.getDouble(3)));
                    }
                }
            }
        }
        return l;
    }

    /** A tabela em vigor no primeiro dia do mês do salário. */
    public static Tabela emVigor(LocalDate mes) {
        try (Connection cn = DadosRH.ligacao()) {
            for (Tabela t : tabelas(cn)) {
                if (!t.inicio.isAfter(mes) && !t.escaloes.isEmpty()) {
                    return t;
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível ler a tabela do imposto: " + e.getMessage(), e);
        }
        throw new IllegalStateException("Não há tabela de imposto para " + UiRH.data(mes));
    }

    /** O que está errado na tabela, ou null. */
    public static String erro(Tabela t) {
        if (t.nome.trim().isEmpty() || t.inicio == null) {
            return "Indique o nome do imposto e a data em que entra em vigor.";
        }
        if (t.inicio.getDayOfMonth() != 1) {
            return "A tabela tem de começar no dia 1 de um mês.";
        }
        if (t.escaloes.isEmpty() || t.escaloes.get(0).acima != 0) {
            return "O primeiro escalão tem de começar em 0.";
        }
        for (int i = 0; i < t.escaloes.size(); i++) {
            Escalao e = t.escaloes.get(i);
            if (i > 0 && e.acima <= t.escaloes.get(i - 1).acima) {
                return "Os escalões têm de estar por ordem crescente (linha " + (i + 1) + ").";
            }
            if (e.taxa < 0 || e.taxa > 100 || e.parcela < 0) {
                return "Taxa ou parcela inválida na linha " + (i + 1) + ".";
            }
        }
        return null;
    }

    public static void gravar(Connection cn, Tabela t) throws SQLException {
        boolean auto = cn.getAutoCommit();
        cn.setAutoCommit(false);
        try {
            try (PreparedStatement ps = cn.prepareStatement(t.id == 0 ? "INSERT INTO rh_imposto (nome, inicio, isencao_subsidio) VALUES (?, ?, ?)"
                    : "UPDATE rh_imposto SET nome = ?, inicio = ?, isencao_subsidio = ? WHERE pk = " + t.id, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, t.nome.trim());
                ps.setDate(2, Date.valueOf(t.inicio));
                ps.setDouble(3, t.isencaoSubsidio);
                ps.executeUpdate();
                if (t.id == 0) {
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        t.id = rs.getInt(1);
                    }
                }
            }
            try (Statement st = cn.createStatement()) {
                st.executeUpdate("DELETE FROM rh_imposto_escalao WHERE fk_imposto = " + t.id);
            }
            try (PreparedStatement ps = cn.prepareStatement("INSERT INTO rh_imposto_escalao (fk_imposto, acima, parcela, taxa) VALUES (?, ?, ?, ?)")) {
                for (Escalao e : t.escaloes) {
                    ps.setInt(1, t.id);
                    ps.setDouble(2, e.acima);
                    ps.setDouble(3, e.parcela);
                    ps.setDouble(4, e.taxa);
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

    /** "1.500.000,50", "1500000.5" ou "24,5"; null se não for número. */
    static Double numero(Object o) {
        String s = o == null ? "" : o.toString().replaceAll("[\\s%]", "");
        s = s.contains(",") ? s.replace(".", "").replace(',', '.') : s.matches("\\d+\\.\\d{1,2}") ? s : s.replace(".", "");
        try {
            return Double.valueOf(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
