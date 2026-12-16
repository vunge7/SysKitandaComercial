package util.ui;

import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import util.BDConexao;

/**
 * Campo do nº de documento como na Nota de Crédito do SysKitandaHotel
 * (util.ui.NumeroDocumentoAutomatico de lá), para os formulários que procuram
 * um documento pelo número:
 * <ul>
 * <li>maiúsculas ao escrever;</li>
 * <li>ao escrever só a sigla ("FR", "FT"...) o campo completa com a série mais
 * recente desse documento: "FR FR3726S8749N/" (FE) ou "FR 2026/" (SAFT);</li>
 * <li>quando o número fica completo (série/número) e o documento existe, a
 * pesquisa corre sozinha passado um instante; o Enter continua a funcionar.</li>
 * </ul>
 * Serve às duas linhas (FE e SAFT): a série vem da tabela series e, se não
 * houver, do último documento emitido; tb_venda.estado só é usado se existir.
 */
public final class NumeroDocumentoAutomatico {

    private static final String PROPRIEDADE = "web.numeroDocumentoAutomatico";
    private static final Map<String, String> SERIES = new ConcurrentHashMap<>();
    private static volatile long seriesLidas;
    /** null = ainda não se sabe se tb_venda tem a coluna estado (SAFT não tem). */
    private static volatile Boolean temEstado;

    private NumeroDocumentoAutomatico() {
    }

    /**
     * @param campo     o campo do nº do documento
     * @param pesquisar o que corre quando o número fica completo (null = só a série)
     * @param siglas    siglas aceites (ex.: "FR", "FT"); nenhuma = todas as que têm série
     */
    public static void instalar(JTextField campo, Runnable pesquisar, String... siglas) {
        if (campo == null || campo.getClientProperty(PROPRIEDADE) != null) {
            return;
        }
        campo.putClientProperty(PROPRIEDADE, Boolean.TRUE);
        Set<String> aceites = new HashSet<>(Arrays.asList(siglas));
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr) throws BadLocationException {
                replace(fb, offset, 0, text, attr);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                String novo = text == null ? "" : text.toUpperCase();
                String actual = fb.getDocument().getText(0, fb.getDocument().getLength());
                String textoFinal = actual.substring(0, offset) + novo + actual.substring(offset + length);
                String sigla = textoFinal.trim();
                // só ao escrever: ao apagar, "FR" tem de poder ficar como está
                String serie = novo.isEmpty() || (!aceites.isEmpty() && !aceites.contains(sigla)) ? null : serie(sigla);
                if (serie != null) {
                    fb.replace(0, actual.length(), sigla + " " + serie + "/", attrs);
                } else {
                    fb.replace(offset, length, novo, attrs);
                }
            }
        });
        if (pesquisar == null) {
            return;
        }
        // chave da última pesquisa (Enter, botão ou automática): a mesma não se repete,
        // nem quando o formulário reescreve o campo com o nº como está gravado
        final String[] ultima = {null};
        Timer espera = new Timer(900, e -> {
            String t = campo.getText().trim();
            // só com um nº que existe: a meio do número (ex.: ".../4" de ".../48") não
            // pode aparecer o aviso de documento inexistente do formulário
            if (!chave(t).equals(ultima[0]) && completo(t) && existe(t)) {
                ultima[0] = chave(t);
                pesquisar.run();
            }
        });
        espera.setRepeats(false);
        // o Enter (ou postActionEvent) já pesquisou: a espera não volta a pesquisar
        ActionListener enter = e -> {
            espera.stop();
            ultima[0] = chave(campo.getText());
        };
        campo.addActionListener(enter);
        // depois de cada alteração (um setText são duas): outro nº volta a poder ser pesquisado
        Runnable esquecer = () -> javax.swing.SwingUtilities.invokeLater(() -> {
            if (ultima[0] != null && !ultima[0].equals(chave(campo.getText()))) {
                ultima[0] = null;
            }
        });
        campo.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                esquecer.run();
                espera.restart();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                esquecer.run();
                espera.restart();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
            }
        });
    }

    /**
     * "FR FR3726S8749N/9", "FR3726S8749N/9" ou "FR 2026/15859": tem série e número.
     */
    public static boolean completo(String texto) {
        return texto != null && texto.trim().matches("(?i)([A-Z]{2,4} )?[A-Z0-9]{2,}/[0-9]+");
    }

    /** O documento existe (com ou sem a sigla repetida à frente) e não está inválido. */
    public static boolean existe(String texto) {
        String n = texto.trim().toUpperCase().replace(" ", "");
        String comSigla = chave(texto);
        try {
            Connection cn = BDConexao.getConexao();
            String base = "SELECT 1 FROM tb_venda WHERE REPLACE(cod_fact, ' ', '') IN (?, ?)";
            if (!Boolean.FALSE.equals(temEstado)) {
                try {
                    // FE: os inválidos ('I') são como se não existissem
                    boolean r = consulta(cn, base + " AND (estado IS NULL OR estado <> 'I') LIMIT 1", n, comSigla);
                    temEstado = Boolean.TRUE;
                    return r;
                } catch (SQLException semColuna) {
                    temEstado = Boolean.FALSE; // SAFT: tb_venda sem estado
                }
            }
            return consulta(cn, base + " LIMIT 1", n, comSigla);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * O nº tal como está gravado em tb_venda.cod_fact ("fr3726s8749n/9" ou
     * "FR3726S8749N/9" → "FR FR3726S8749N/9"); o próprio texto se não existir.
     */
    public static String codFactGravado(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return texto;
        }
        String n = texto.trim().toUpperCase().replace(" ", "");
        String comSigla = chave(texto);
        try (PreparedStatement ps = BDConexao.getConexao().prepareStatement(
                "SELECT cod_fact FROM tb_venda WHERE REPLACE(cod_fact, ' ', '') IN (?, ?) ORDER BY codigo DESC LIMIT 1")) {
            ps.setString(1, n);
            ps.setString(2, comSigla);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getString(1) != null) {
                    return rs.getString(1);
                }
            }
        } catch (Exception e) {
            // sem ligação: fica o que foi escrito
        }
        return texto.trim();
    }

    /** "FR FR3726S8749N/9", "fr3726s8749n/9" → "FRFR3726S8749N/9" (sem espaços, sigla repetida à frente). */
    static String chave(String texto) {
        if (texto == null) {
            return "";
        }
        String n = texto.trim().toUpperCase().replace(" ", "");
        return n.length() > 2 && !n.matches("^([A-Z]{2,4})\\1.*") ? n.replaceAll("^([A-Z]{2,4}).*", "$1") + n : n;
    }

    private static boolean consulta(Connection cn, String sql, String a, String b) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, a);
            ps.setString(2, b);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Série mais recente da sigla: tabela series (FE) ou, se não houver, a do
     * último documento emitido com essa sigla ("FR 2026/15859" → "2026"). null se nenhuma.
     */
    public static String serie(String sigla) {
        if (sigla == null || !sigla.matches("[A-Z]{2,4}")) {
            return null;
        }
        if (System.currentTimeMillis() - seriesLidas > 10 * 60000L) {
            SERIES.clear();
            seriesLidas = System.currentTimeMillis();
        }
        String s = SERIES.get(sigla);
        if (s != null) {
            return s.isEmpty() ? null : s;
        }
        String designacao = "";
        try {
            Connection cn = BDConexao.getConexao();
            try (PreparedStatement ps = cn.prepareStatement("SELECT s.designacao FROM series s"
                    + " JOIN documento d ON d.pk_documento = s.fk_documento WHERE d.abreviacao = ?"
                    + " ORDER BY s.fk_ano_economico DESC, s.id DESC LIMIT 1")) {
                ps.setString(1, sigla);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getString(1) != null) {
                        designacao = rs.getString(1).trim();
                    }
                }
            } catch (SQLException semSeries) {
                // base sem a tabela series (SAFT antigo): segue para o último documento
            }
            if (designacao.isEmpty()) {
                try (PreparedStatement ps = cn.prepareStatement("SELECT v.cod_fact FROM tb_venda v"
                        + " JOIN documento d ON d.pk_documento = v.fk_documento WHERE d.abreviacao = ?"
                        + " AND v.cod_fact LIKE '%/%' ORDER BY v.codigo DESC LIMIT 1")) {
                    ps.setString(1, sigla);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getString(1) != null) {
                            designacao = serieDe(rs.getString(1), sigla);
                        }
                    }
                }
            }
        } catch (Exception e) {
            return null; // sem cache: tenta outra vez na próxima
        }
        SERIES.put(sigla, designacao);
        return designacao.isEmpty() ? null : designacao;
    }

    /** "FR 2026/15859" → "2026"; "FR FR3726S8749N/9" → "FR3726S8749N". */
    static String serieDe(String codFact, String sigla) {
        String t = codFact.trim();
        int barra = t.lastIndexOf('/');
        if (barra <= 0) {
            return "";
        }
        t = t.substring(0, barra).trim();
        if (t.toUpperCase().startsWith(sigla + " ")) {
            t = t.substring(sigla.length()).trim();
        }
        return t;
    }
}
