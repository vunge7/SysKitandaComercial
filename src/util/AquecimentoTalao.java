package util;

import java.io.File;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRResultSetDataSource;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;

/**
 * Prepara o talão em segundo plano, depois de o início de sessão aparecer: a
 * primeira factura do dia demorava segundos porque só aí o JasperReports, as
 * fontes e o QR eram carregados.
 *
 * <p>
 * Preenche em memória o talão da folha configurada, com os dados da última
 * venda, e deita-o fora: nada é gravado, mostrado ou impresso. Usa uma ligação
 * própria. CODIGO_VENDA vai a 0 de propósito: com um código real, o QRFactura
 * lia pela ligação partilhada, que pode estar a meio de uma venda.
 * Se falhar, o talão carrega na primeira venda, como antes.
 */
public final class AquecimentoTalao {

    private static boolean iniciado = false;

    private AquecimentoTalao() {
    }

    /** Arranca a preparação uma só vez; não espera por ela. */
    public static synchronized void iniciar() {
        if (iniciado) {
            return;
        }
        iniciado = true;
        Thread t = new Thread(AquecimentoTalao::executar, "kitanda-aquecer-talao");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY); // o login e os menus têm prioridade
        t.start();
    }

    static void executar() {
        executar(null);
    }

    /** @param folhaPedida null = a folha configurada na instituição */
    static void executar(String folhaPedida) {
        long inicio = System.currentTimeMillis();
        try (Connection cn = BDConexao.novaLigacao(); Statement st = cn.createStatement()) {
            String folha = folhaPedida;
            try (ResultSet rs = st.executeQuery("SELECT impressora FROM tb_dados_instituicao LIMIT 1")) {
                if (folha == null && rs.next()) {
                    folha = rs.getString(1);
                }
            }
            // preenche-se pelo caminho do ficheiro, como na venda: é ele que situa os sub-relatórios
            String talao = new File(DVML.CAMINHO_REPORT + modelo(folha)).getAbsolutePath();

            int venda = 0;
            try (ResultSet rs = st.executeQuery("SELECT MAX(codigo_venda) FROM tb_item_venda")) {
                if (rs.next()) {
                    venda = rs.getInt(1);
                }
            }

            Map<String, Object> p = new HashMap<>();
            p.put("CODIGO_VENDA", 0);
            p.put("REPORT_CONNECTION", cn); // para os sub-relatórios
            if (venda > 0) {
                String sql = ((JasperReport) JRLoader.loadObject(new File(talao))).getQuery().getText()
                        .replace("$P{CODIGO_VENDA}", String.valueOf(venda));
                try (Statement dados = cn.createStatement(); ResultSet rs = dados.executeQuery(sql)) {
                    JasperFillManager.fillReport(talao, p, new JRResultSetDataSource(rs));
                }
            } else {
                JasperFillManager.fillReport(talao, p, new JREmptyDataSource(1)); // base ainda sem vendas
            }
            QRFactura.imagem("Kitanda");
            javax.print.PrintServiceLookup.lookupDefaultPrintService(); // a 1.ª procura de impressoras é lenta
            System.out.println("[Arranque] talão preparado em " + (System.currentTimeMillis() - inicio) + " ms");
        } catch (Throwable e) { // também Error: uma fonte em falta não pode incomodar o arranque
            System.err.println("[Arranque] talão não preparado: " + e);
        }
    }

    /** Modelo da folha configurada (os mesmos ficheiros de ListaVenda1.getCaminho). */
    private static String modelo(String folha) {
        switch (folha == null ? "" : folha.toUpperCase(Locale.ROOT)) {
            case "A6":
            case "S_A6":
                return "facturaA6.jasper";
            case "A6_O":
            case "S_A6_O":
                return "facturaA6_O.jasper";
            case "A6V":
                return "facturaA6V.jasper";
            case "A7":
                return "facturaA7.jasper";
            case "A5":
                return "facturaA4_normal_duplicado.jasper";
            default:
                return "facturaA4.jasper";
        }
    }
}
