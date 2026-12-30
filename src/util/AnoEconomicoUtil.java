package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Passagem de ano sem intervenção: quando o ano muda, o próprio sistema lança o
 * novo registo em ano_economico. Ao administrador fica só pedir as séries da
 * facturação electrónica desse ano (é avisado ao entrar enquanto faltarem).
 *
 * <p>
 * O ano só é lançado depois de começar, nunca antes: as janelas usam sempre o
 * último registo da tabela como ano corrente.
 *
 * <p>
 * Um ano lançado por engano (relógio adiantado) bloqueia a entrada no sistema
 * quando a data for corrigida (MetodosUtil.acesso_sistema). Por isso, se a data
 * não parecer certa, só se lança com a confirmação do administrador.
 */
public final class AnoEconomicoUtil {

    public enum Estado {
        /** O ano corrente já existe (ou foi lançado agora). */
        EM_DIA,
        /** Falta o ano corrente, mas a data do computador ou do servidor não parece certa. */
        DATA_DUVIDOSA,
        /** Não foi possível verificar (sem ligação, por exemplo). */
        ERRO
    }

    /** Dias sem documentos a partir dos quais se desconfia do relógio. */
    static final int DIAS_SEM_VENDAS = 45;

    private AnoEconomicoUtil() {
    }

    /** Lança o ano corrente, se faltar e se a data parecer certa. Não mostra nada. */
    public static Estado garantir() {
        return garantir(false);
    }

    private static Estado garantir(boolean dataConfirmada) {
        try (Connection cn = BDConexao.novaLigacao()) {
            return garantir(cn, LocalDate.now().getYear(), dataConfirmada);
        } catch (Exception e) {
            System.err.println("[AnoEconomico] não foi possível verificar: " + e.getMessage());
            return Estado.ERRO;
        }
    }

    static Estado garantir(Connection cn, int anoComputador, boolean dataConfirmada) throws SQLException {
        int ano = inteiro(cn, "SELECT YEAR(NOW())");
        int ultimo = inteiro(cn, "SELECT COALESCE(MAX(CAST(designacao AS UNSIGNED)), 0) FROM ano_economico");
        if (ano <= ultimo) {
            return Estado.EM_DIA;
        }
        if (ano != anoComputador) {
            return Estado.DATA_DUVIDOSA;
        }
        if (!dataConfirmada) {
            int dias = inteiro(cn, "SELECT COALESCE(DATEDIFF(NOW(), MAX(dataVenda)), 0) FROM tb_venda");
            if (dias > DIAS_SEM_VENDAS || (ultimo > 0 && ano > ultimo + 1)) {
                return Estado.DATA_DUVIDOSA;
            }
        }
        // dois postos a entrar ao mesmo tempo: só um lança (o MySQL liberta a reserva com a ligação)
        String reserva = "kitanda.ano." + cn.getCatalog();
        if (inteiro(cn, "SELECT COALESCE(GET_LOCK('" + reserva + "', 10), 0)") != 1) {
            return Estado.ERRO;
        }
        try (PreparedStatement existe = cn.prepareStatement(
                "SELECT COUNT(*) FROM ano_economico WHERE designacao = ? OR serie = ?");
                PreparedStatement ps = cn.prepareStatement("INSERT INTO ano_economico"
                        + " (designacao, serie, data_inicio, data_fim) VALUES (?, ?, ?, ?)")) {
            // por ordem, para o ano corrente ficar com o maior código
            for (int a = ultimo > 0 ? ultimo + 1 : ano; a <= ano; a++) {
                String texto = String.valueOf(a);
                existe.setString(1, texto);
                existe.setString(2, texto);
                try (ResultSet rs = existe.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        continue;
                    }
                }
                ps.setString(1, texto);
                ps.setString(2, texto);
                ps.setString(3, a + "-01-01");
                ps.setString(4, a + "-12-31");
                ps.executeUpdate();
                System.out.println("[AnoEconomico] " + a + " lançado");
            }
        }
        return Estado.EM_DIA;
    }

    /**
     * Ao entrar no sistema, antes de abrir as janelas. A aplicação pode ter
     * ficado aberta na passagem de ano, por isso verifica-se de novo aqui.
     */
    public static void aoEntrar(boolean administrador) {
        if (garantir() != Estado.DATA_DUVIDOSA) {
            return;
        }
        String hoje = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
        if (!administrador) {
            util.ui.Mensagem.aviso(null, "O ano económico corrente ainda não foi aberto e a data do computador ("
                    + hoje + ") pode não estar certa.\nPeça ao administrador que entre no sistema para confirmar.");
            return;
        }
        if (!util.ui.Mensagem.confirmar(null, "Falta abrir o ano económico corrente.\n"
                + "Antes de o abrir, confirme a data deste computador: " + hoje + ".\n\nA data está certa?")) {
            return;
        }
        if (garantir(true) != Estado.EM_DIA) {
            util.ui.Mensagem.aviso(null, "O ano económico não foi aberto.\n"
                    + "Verifique se a data deste computador e a do servidor são iguais e volte a entrar.");
        }
    }

    /** { código, designação } do ano económico corrente, ou null se ainda não foi aberto. */
    public static String[] actual(Connection cn) throws SQLException {
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(
                "SELECT pk_ano_economico, designacao FROM ano_economico"
                + " WHERE designacao = YEAR(NOW()) ORDER BY pk_ano_economico DESC LIMIT 1")) {
            return rs.next() ? new String[]{rs.getString(1), rs.getString(2)} : null;
        }
    }

    /**
     * Documentos que tinham série no ano anterior e ainda não têm neste
     * ("FR - Factura/Recibo"). Vazio em quem não usa facturação electrónica.
     */
    public static List<String> seriesEmFalta(Connection cn) throws SQLException {
        List<String> faltam = new ArrayList<>();
        String[] ano = actual(cn);
        if (ano == null) {
            return faltam;
        }
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT DISTINCT d.pk_documento, d.abreviacao, d.designacao FROM series s"
                + " JOIN ano_economico a ON a.pk_ano_economico = s.fk_ano_economico"
                + " JOIN documento d ON d.pk_documento = s.fk_documento"
                + " WHERE a.designacao = ? AND NOT EXISTS (SELECT 1 FROM series n"
                + " WHERE n.fk_documento = s.fk_documento AND n.fk_ano_economico = ?)"
                + " ORDER BY d.pk_documento")) {
            ps.setString(1, String.valueOf(Integer.parseInt(ano[1].trim()) - 1));
            ps.setInt(2, Integer.parseInt(ano[0]));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    faltam.add(rs.getString(2) + " - " + rs.getString(3));
                }
            }
        }
        return faltam;
    }

    /** Depois de abrir o menu: lembra o administrador das séries do novo ano. */
    public static void avisarSeries() {
        SwingUtilities.invokeLater(() -> {
            List<String> faltam;
            String ano;
            try (Connection cn = BDConexao.novaLigacao()) {
                faltam = seriesEmFalta(cn);
                if (faltam.isEmpty()) {
                    return;
                }
                ano = actual(cn)[1];
            } catch (Exception e) {
                System.err.println("[AnoEconomico] séries: " + e.getMessage());
                return;
            }
            if (util.ui.Mensagem.confirmar(null, "O ano económico " + ano + " está aberto.\n"
                    + "Falta solicitar à AGT as séries de " + ano + " para:\n\n" + String.join("\n", faltam)
                    + "\n\nSem elas não é possível emitir estes documentos. Solicitar agora?")) {
                JFrame janela = new util.fe.FormularioSeries(BDConexao.getInstancia());
                janela.setVisible(true);
                janela.toFront();
            }
        });
    }

    private static int inteiro(Connection cn, String sql) throws SQLException {
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
