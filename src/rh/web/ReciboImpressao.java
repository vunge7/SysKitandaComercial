package rh.web;

import java.io.File;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;

/**
 * Recibo de vencimento (relatorios/recibo_vencimento.jrxml): uma folha A4 por
 * funcionário, com original e duplicado lado a lado. O mesmo desenho serve
 * para um funcionário e para o mês todo.
 */
public final class ReciboImpressao {

    private ReciboImpressao() {
    }

    /** idFuncionario = 0 traz todos os recibos do mês, por ordem de nome. */
    public static JasperPrint preparar(int ano, String mes, int idFuncionario, boolean segundaVia) throws Exception {
        Map<String, Object> p = new HashMap<>();
        p.put("ANO", ano);
        p.put("PERIODO", mes);
        p.put("ID_FUNCIONARIO", idFuncionario);
        p.put("SEGUNDA_VIA", segundaVia ? "2" : null);
        p.put("LOGO", new File(util.DVML.CAMINHO_REPORT + "logo_dvml.png").getAbsolutePath());
        p.put(JRParameter.REPORT_LOCALE, UiRH.PT);
        try (Connection cn = DadosRH.ligacao()) {
            p.put("EXTENSO", extenso(cn, ano, mes, idFuncionario));
            return JasperFillManager.fillReport(new File(util.DVML.CAMINHO_REPORT + "recibo_vencimento.jasper").getAbsolutePath(), p, cn);
        }
    }

    public static void mostrar(int ano, String mes, int idFuncionario, boolean segundaVia) {
        try {
            JasperPrint jp = preparar(ano, mes, idFuncionario, segundaVia);
            if (jp.getPages().isEmpty()) {
                UiRH.aviso(null, "Não há recibos processados em " + mes + " de " + ano + ".");
                return;
            }
            JasperViewer v = new JasperViewer(jp, false);
            v.setTitle("Recibo de vencimento — " + mes + " de " + ano);
            v.setVisible(true);
        } catch (Exception e) {
            UiRH.erro(null, e);
        }
    }

    /** Líquido por extenso de cada recibo (pk → texto). */
    private static Map<Integer, String> extenso(Connection cn, int ano, String mes, int idFuncionario) throws Exception {
        Map<Integer, String> m = new HashMap<>();
        try (PreparedStatement ps = cn.prepareStatement("SELECT r.pk_recibo_rh, r.total_pago FROM recibo_rh r JOIN fecho_periodo p ON p.pk_fecho_periodo = r.fk_fecho_periodo"
                + " JOIN tb_mes_rh m ON m.pk_mes_rh = p.fk_periodo JOIN tb_ano a ON a.idAno = p.fk_ano"
                + " WHERE a.descrisao = ? AND m.descricao = ? AND (? = 0 OR r.fk_funcionario = ?)")) {
            ps.setInt(1, ano);
            ps.setString(2, mes);
            ps.setInt(3, idFuncionario);
            ps.setInt(4, idFuncionario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double v = rs.getDouble(2);
                    String s = util.MetodosUtil.valorPorExtensoBigDecima(BigDecimal.valueOf(Math.abs(v)), "Kwanza")
                            .trim().replaceAll("\\s+", " ").toLowerCase(UiRH.PT).replace("kwanza(s)", "kwanzas").replace("centimos", "cêntimos");
                    m.put(rs.getInt(1), s.isEmpty() ? "" : (v < 0 ? "Menos " + s : Character.toUpperCase(s.charAt(0)) + s.substring(1)) + ".");
                }
            }
        }
        return m;
    }
}
