package util.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.KeyboardFocusManager;
import java.awt.RadialGradientPaint;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.geom.Path2D;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Mensagens gráficas no estilo da mensagem de sucesso da Recolha
 * ({@link MensagemSucesso}): ícone grande, título, texto e botões largos.
 *
 * Substitui o JOptionPane sem mudar as chamadas: basta trocar
 * {@code JOptionPane.showMessageDialog(} por {@code Mensagem.showMessageDialog(}
 * e {@code JOptionPane.showConfirmDialog(} por {@code Mensagem.showConfirmDialog(}.
 * Uma mensagem com "sucesso" sai com o visto verde da Recolha.
 */
public final class Mensagem {

    public enum Tipo {
        INFO(new Color(37, 99, 235), new Color(239, 246, 255), "Informação"),
        AVISO(new Color(217, 119, 6), new Color(255, 251, 235), "Atenção"),
        ERRO(new Color(220, 38, 38), new Color(254, 242, 242), "Erro"),
        PERGUNTA(new Color(37, 99, 235), new Color(239, 246, 255), "Confirmar");

        final Color cor, fundo;
        final String titulo;

        Tipo(Color cor, Color fundo, String titulo) {
            this.cor = cor;
            this.fundo = fundo;
            this.titulo = titulo;
        }
    }

    private Mensagem() {
    }

    // ------------------------------------------------------------------
    // Assinaturas iguais às do JOptionPane
    // ------------------------------------------------------------------
    public static void showMessageDialog(Component pai, Object mensagem) {
        showMessageDialog(pai, mensagem, null, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showMessageDialog(Component pai, Object mensagem, String titulo, int tipoJOptionPane) {
        String texto = String.valueOf(mensagem);
        String t = texto.toLowerCase();
        if (tipoJOptionPane != JOptionPane.ERROR_MESSAGE && tipoJOptionPane != JOptionPane.WARNING_MESSAGE
                && t.contains("sucesso")) {
            MensagemSucesso.mostrar(dono(pai), texto.trim());
            return;
        }
        Tipo tipo;
        if (tipoJOptionPane == JOptionPane.ERROR_MESSAGE || t.startsWith("falha") || t.contains("erro")) {
            tipo = Tipo.ERRO;
        } else if (tipoJOptionPane == JOptionPane.WARNING_MESSAGE || t.contains("atenção") || t.contains("já existe")
                || t.contains("não pode") || t.contains("por favor") || t.contains("pf.") || t.contains("insira")) {
            tipo = Tipo.AVISO;
        } else {
            tipo = Tipo.INFO;
        }
        mostrar(pai, tipo, tituloUtil(titulo, tipo), texto);
    }

    public static int showConfirmDialog(Component pai, Object mensagem) {
        return showConfirmDialog(pai, mensagem, null, JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
    }

    public static int showConfirmDialog(Component pai, Object mensagem, String titulo, int opcoes) {
        return showConfirmDialog(pai, mensagem, titulo, opcoes, JOptionPane.QUESTION_MESSAGE);
    }

    public static int showConfirmDialog(Component pai, Object mensagem, String titulo, int opcoes, int tipoJOptionPane) {
        Tipo tipo = tipoJOptionPane == JOptionPane.WARNING_MESSAGE ? Tipo.AVISO
                : tipoJOptionPane == JOptionPane.ERROR_MESSAGE ? Tipo.ERRO : Tipo.PERGUNTA;
        boolean sim = confirmar(pai, tipo, tituloUtil(titulo, tipo), String.valueOf(mensagem), "Sim", "Não");
        return sim ? JOptionPane.YES_OPTION : JOptionPane.NO_OPTION;
    }

    // ------------------------------------------------------------------
    // Forma directa
    // ------------------------------------------------------------------
    public static void mostrar(Component pai, Tipo tipo, String titulo, String texto) {
        dialogo(pai, tipo, titulo, texto, "OK", null);
    }

    /** true se o utilizador escolher o botão "sim". */
    public static boolean confirmar(Component pai, Tipo tipo, String titulo, String texto, String sim, String nao) {
        return dialogo(pai, tipo, titulo, texto, sim, nao);
    }

    private static String tituloUtil(String titulo, Tipo tipo) {
        // os títulos antigos eram o nome da empresa (DVML_COMERCIAL) ou "Falha"/"Aviso": usa-se o do tipo
        if (titulo == null || titulo.trim().isEmpty() || titulo.toUpperCase().contains("DVML") || titulo.toUpperCase().contains("KITANDA")) {
            return tipo.titulo;
        }
        return titulo;
    }

    private static Window dono(Component pai) {
        if (pai != null) {
            return pai instanceof Window ? (Window) pai : SwingUtilities.getWindowAncestor(pai);
        }
        return KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
    }

    private static boolean dialogo(Component pai, Tipo tipo, String titulo, String texto, String textoSim, String textoNao) {
        Window dono = dono(pai);
        final JDialog d = new JDialog(dono, titulo, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        final boolean[] resposta = {false};

        JPanel corpo = new JPanel(new BorderLayout(0, 14));
        corpo.setBackground(Color.WHITE);
        corpo.setBorder(BorderFactory.createEmptyBorder(22, 30, 20, 30));

        JPanel topo = ComponentesWeb.transparente(new FlowLayout(FlowLayout.CENTER, 0, 0));
        topo.add(new Icone(tipo));

        JLabel lbTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lbTitulo.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(19f));
        lbTitulo.setForeground(tipo.cor.darker());

        JLabel lbTexto = new JLabel("<html><div style='text-align:center;width:360px'>" + html(texto) + "</div></html>", SwingConstants.CENTER);
        lbTexto.setFont(EstiloUI.FONTE.deriveFont(14.5f));
        lbTexto.setForeground(ComponentesWeb.TEXTO);
        JPanel caixa = new ComponentesWeb.CaixaSuave(new BorderLayout(), tipo.fundo, mistura(tipo.cor, 0.35));
        caixa.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        caixa.add(lbTexto, BorderLayout.CENTER);

        JPanel meio = ComponentesWeb.transparente(new BorderLayout(0, 10));
        meio.add(lbTitulo, BorderLayout.NORTH);
        meio.add(caixa, BorderLayout.CENTER);

        JButton btSim = new JButton(textoSim);
        ComponentesWeb.botao(btSim, tipo == Tipo.ERRO ? ComponentesWeb.Variante.PERIGO
                : tipo == Tipo.AVISO && textoNao == null ? ComponentesWeb.Variante.AVISO : ComponentesWeb.Variante.PRIMARIO, null, "Enter");
        btSim.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(15f));
        btSim.setBorder(BorderFactory.createEmptyBorder(10, 44, 10, 44));
        btSim.addActionListener(e -> {
            resposta[0] = true;
            d.dispose();
        });
        JPanel baixo = ComponentesWeb.transparente(new FlowLayout(FlowLayout.CENTER, 12, 0));
        if (textoNao != null) {
            JButton btNao = new JButton(textoNao);
            ComponentesWeb.botao(btNao, ComponentesWeb.Variante.SECUNDARIO, null, "Esc");
            btNao.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(15f));
            btNao.setBorder(BorderFactory.createEmptyBorder(10, 44, 10, 44));
            btNao.addActionListener(e -> d.dispose());
            baixo.add(btNao);
        }
        baixo.add(btSim);

        corpo.add(topo, BorderLayout.NORTH);
        corpo.add(meio, BorderLayout.CENTER);
        corpo.add(baixo, BorderLayout.SOUTH);
        d.setContentPane(corpo);
        d.getRootPane().setDefaultButton(btSim);
        d.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "fechar");
        d.getRootPane().getActionMap().put("fechar", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                d.dispose();
            }
        });
        d.pack();
        d.setSize(Math.max(440, d.getWidth()), d.getHeight());
        d.setResizable(false);
        d.setLocationRelativeTo(dono);
        SwingUtilities.invokeLater(btSim::requestFocusInWindow);
        d.setVisible(true);
        return resposta[0];
    }

    private static String html(String s) {
        String t = s == null ? "" : s.trim();
        return t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }

    private static Color mistura(Color c, double f) {
        return new Color((int) (255 - (255 - c.getRed()) * f), (int) (255 - (255 - c.getGreen()) * f), (int) (255 - (255 - c.getBlue()) * f));
    }

    /** Círculo grande com "i", "!", "×" ou "?", como o visto da mensagem de sucesso. */
    private static final class Icone extends JComponent {

        private final Tipo tipo;

        Icone(Tipo tipo) {
            this.tipo = tipo;
            setPreferredSize(new Dimension(88, 88));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = ComponentesWeb.suave(g);
            int s = Math.min(getWidth(), getHeight());
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            Color c = tipo.cor;
            g2.setPaint(new RadialGradientPaint(cx, cy, s / 2f, new float[]{0.6f, 1f},
                    new Color[]{new Color(c.getRed(), c.getGreen(), c.getBlue(), 70), new Color(c.getRed(), c.getGreen(), c.getBlue(), 0)}));
            g2.fillOval(0, 0, s, s);
            int d = (int) (s * 0.72);
            int x = (int) (cx - d / 2f), y = (int) (cy - d / 2f);
            g2.setColor(tipo.fundo);
            g2.fillOval(x, y, d, d);
            g2.setColor(c);
            g2.setStroke(new BasicStroke(d * 0.07f));
            g2.drawOval(x + 2, y + 2, d - 4, d - 4);
            g2.setStroke(new BasicStroke(d * 0.10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (tipo) {
                case ERRO: {
                    Path2D p = new Path2D.Double();
                    p.moveTo(x + d * 0.34, y + d * 0.34);
                    p.lineTo(x + d * 0.66, y + d * 0.66);
                    p.moveTo(x + d * 0.66, y + d * 0.34);
                    p.lineTo(x + d * 0.34, y + d * 0.66);
                    g2.draw(p);
                    break;
                }
                case AVISO:
                    g2.drawLine((int) cx, (int) (y + d * 0.26), (int) cx, (int) (y + d * 0.56));
                    g2.fillOval((int) (cx - d * 0.06), (int) (y + d * 0.66), (int) (d * 0.12), (int) (d * 0.12));
                    break;
                case PERGUNTA: {
                    g2.setFont(EstiloUI.FONTE_NEGRITO.deriveFont((float) (d * 0.6)));
                    java.awt.FontMetrics fm = g2.getFontMetrics();
                    g2.drawString("?", cx - fm.stringWidth("?") / 2f, cy + (fm.getAscent() - fm.getDescent()) / 2f);
                    break;
                }
                default: // INFO
                    g2.fillOval((int) (cx - d * 0.06), (int) (y + d * 0.22), (int) (d * 0.12), (int) (d * 0.12));
                    g2.drawLine((int) cx, (int) (y + d * 0.44), (int) cx, (int) (y + d * 0.74));
            }
            g2.dispose();
        }
    }
}
