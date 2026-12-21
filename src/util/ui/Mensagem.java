package util.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.KeyboardFocusManager;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.geom.Path2D;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * O modelo único de avisos do Kitanda (Comercial, Clínica, Hotel...): ícone
 * grande, título, texto numa caixa suave e botões largos. Sucesso sai com o
 * visto verde; erro a vermelho; atenção a laranja; perguntas a azul.
 * <p>
 * Substitui o JOptionPane sem mudar as chamadas: as assinaturas e os valores
 * devolvidos são os mesmos (YES/NO/CANCEL/OK/CLOSED_OPTION). Basta trocar
 * {@code JOptionPane.showMessageDialog(} por {@code util.ui.Mensagem.showMessageDialog(}
 * e {@code JOptionPane.showConfirmDialog(} por {@code util.ui.Mensagem.showConfirmDialog(}.
 * <p>
 * Ficheiro autónomo (só usa o Swing): é igual em todos os projectos e branches.
 */
public final class Mensagem {

    public enum Tipo {
        INFO(new Color(37, 99, 235), new Color(239, 246, 255), "Informação"),
        SUCESSO(new Color(22, 163, 74), new Color(240, 253, 244), "Sucesso"),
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

    private static final String FAMILIA = "Segoe UI";
    private static final Color TEXTO = new Color(30, 41, 59);
    private static final Color AZUL = new Color(37, 99, 235);

    private Mensagem() {
    }

    // ------------------------------------------------------------------
    // Assinaturas iguais às do JOptionPane
    // ------------------------------------------------------------------
    public static void showMessageDialog(Component pai, Object mensagem) {
        showMessageDialog(pai, mensagem, null, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showMessageDialog(Component pai, Object mensagem, String titulo, int tipoJOptionPane) {
        Tipo tipo = tipoDaMensagem(mensagem, tipoJOptionPane);
        janela(pai, tipo, tituloUtil(titulo, tipo), mensagem, new String[]{"OK"}, new int[]{JOptionPane.OK_OPTION});
    }

    public static void showMessageDialog(Component pai, Object mensagem, String titulo, int tipoJOptionPane, Icon icone) {
        showMessageDialog(pai, mensagem, titulo, tipoJOptionPane);
    }

    public static int showConfirmDialog(Component pai, Object mensagem) {
        return showConfirmDialog(pai, mensagem, null, JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
    }

    public static int showConfirmDialog(Component pai, Object mensagem, String titulo, int opcoes) {
        return showConfirmDialog(pai, mensagem, titulo, opcoes, JOptionPane.QUESTION_MESSAGE);
    }

    public static int showConfirmDialog(Component pai, Object mensagem, String titulo, int opcoes, int tipoJOptionPane) {
        Tipo tipo = tipoJOptionPane == JOptionPane.WARNING_MESSAGE ? Tipo.AVISO
                : tipoJOptionPane == JOptionPane.ERROR_MESSAGE ? Tipo.ERRO
                : tipoJOptionPane == JOptionPane.INFORMATION_MESSAGE ? Tipo.INFO : Tipo.PERGUNTA;
        String[] textos;
        int[] valores;
        switch (opcoes) {
            case JOptionPane.YES_NO_CANCEL_OPTION:
                textos = new String[]{"Cancelar", "Não", "Sim"};
                valores = new int[]{JOptionPane.CANCEL_OPTION, JOptionPane.NO_OPTION, JOptionPane.YES_OPTION};
                break;
            case JOptionPane.OK_CANCEL_OPTION:
                textos = new String[]{"Cancelar", "OK"};
                valores = new int[]{JOptionPane.CANCEL_OPTION, JOptionPane.OK_OPTION};
                break;
            case JOptionPane.DEFAULT_OPTION:
                textos = new String[]{"OK"};
                valores = new int[]{JOptionPane.OK_OPTION};
                break;
            default: // YES_NO_OPTION
                textos = new String[]{"Não", "Sim"};
                valores = new int[]{JOptionPane.NO_OPTION, JOptionPane.YES_OPTION};
        }
        return janela(pai, tipo, tituloUtil(titulo, tipo), mensagem, textos, valores);
    }

    public static int showConfirmDialog(Component pai, Object mensagem, String titulo, int opcoes, int tipoJOptionPane, Icon icone) {
        return showConfirmDialog(pai, mensagem, titulo, opcoes, tipoJOptionPane);
    }

    // ------------------------------------------------------------------
    // Forma directa
    // ------------------------------------------------------------------
    public static void mostrar(Component pai, Tipo tipo, String titulo, String texto) {
        janela(pai, tipo, titulo, texto, new String[]{"OK"}, new int[]{JOptionPane.OK_OPTION});
    }

    public static void sucesso(Component pai, String texto) {
        mostrar(pai, Tipo.SUCESSO, Tipo.SUCESSO.titulo, texto);
    }

    public static void erro(Component pai, String texto) {
        mostrar(pai, Tipo.ERRO, Tipo.ERRO.titulo, texto);
    }

    public static void aviso(Component pai, String texto) {
        mostrar(pai, Tipo.AVISO, Tipo.AVISO.titulo, texto);
    }

    /** true se o utilizador escolher o botão "sim". */
    public static boolean confirmar(Component pai, Tipo tipo, String titulo, String texto, String sim, String nao) {
        return janela(pai, tipo, titulo, texto, new String[]{nao, sim}, new int[]{JOptionPane.NO_OPTION, JOptionPane.YES_OPTION})
                == JOptionPane.YES_OPTION;
    }

    /**
     * Várias opções; a primeira é a principal (fica à direita, destacada).
     *
     * @return o índice da opção escolhida (0 = a primeira), ou -1 se fechar a janela
     */
    public static int escolher(Component pai, Tipo tipo, String titulo, Object texto, String... opcoes) {
        int n = opcoes.length;
        String[] textos = new String[n];
        int[] valores = new int[n];
        for (int i = 0; i < n; i++) {
            textos[i] = opcoes[n - 1 - i];
            valores[i] = n - 1 - i;
        }
        int r = janela(pai, tipo, titulo, texto, textos, valores);
        return r >= 0 && r < n ? r : -1;
    }

    /**
     * Como {@link #escolher}, mas SEM fugir: a janela não tem X, o Esc e o
     * Alt+F4 não a fecham, fica sempre por cima e, se a janela por baixo for
     * minimizada, volta a ser mostrada. Só sai escolhendo uma das opções
     * (2026-12-14: abertura de caixa no login).
     *
     * @return o índice da opção escolhida (0 = a primeira)
     */
    public static int escolherObrigatoria(Component pai, Tipo tipo, String titulo, Object texto, String... opcoes) {
        int n = opcoes.length;
        String[] textos = new String[n];
        int[] valores = new int[n];
        for (int i = 0; i < n; i++) {
            textos[i] = opcoes[n - 1 - i];
            valores[i] = n - 1 - i;
        }
        int r;
        do {
            r = janela(pai, tipo, titulo, texto, textos, valores, true);
        } while (r < 0 || r >= n);
        return r;
    }

    /** Pergunta Sim/Não com o título «Confirmar». */
    public static boolean confirmar(Component pai, String texto) {
        return confirmar(pai, Tipo.PERGUNTA, Tipo.PERGUNTA.titulo, texto, "Sim", "Não");
    }

    // ------------------------------------------------------------------
    private static Tipo tipoDaMensagem(Object mensagem, int tipoJOptionPane) {
        String t = mensagem instanceof String ? ((String) mensagem).toLowerCase() : "";
        if (tipoJOptionPane == JOptionPane.ERROR_MESSAGE) {
            return Tipo.ERRO;
        }
        if (tipoJOptionPane == JOptionPane.WARNING_MESSAGE) {
            return Tipo.AVISO;
        }
        if (t.contains("sucesso") && !t.contains("sem sucesso") && !t.contains("não foi")) {
            return Tipo.SUCESSO;
        }
        if (t.startsWith("falha") || t.contains("erro") || t.contains("falhou") || t.contains("exception")) {
            return Tipo.ERRO;
        }
        if (t.contains("atenção") || t.contains("atencao") || t.contains("já existe") || t.contains("não pode")
                || t.contains("por favor") || t.contains("pf.") || t.contains("insira") || t.contains("seleccione")
                || t.contains("selecione") || t.contains("preencha") || t.contains("inválid") || t.contains("invalid")
                || t.contains("obrigatóri") || t.contains("não existe") || t.contains("insuficiente")) {
            return Tipo.AVISO;
        }
        if (tipoJOptionPane == JOptionPane.QUESTION_MESSAGE) {
            return Tipo.PERGUNTA;
        }
        return Tipo.INFO;
    }

    private static String tituloUtil(String titulo, Tipo tipo) {
        // os títulos antigos eram o nome da empresa (DVML_COMERCIAL...), "Message" ou "Aviso": usa-se o do tipo
        if (titulo == null || titulo.trim().isEmpty()) {
            return tipo.titulo;
        }
        String u = titulo.toUpperCase();
        if (u.contains("DVML") || u.contains("KITANDA") || u.equals("MESSAGE") || u.equals("MENSAGEM") || u.equals("AVISO")
                || u.equals("ALERTA") || u.startsWith("SELECT AN OPTION") || u.contains("::")) {
            return tipo.titulo;
        }
        return titulo.trim();
    }

    private static Window dono(Component pai) {
        if (pai != null) {
            return pai instanceof Window ? (Window) pai : SwingUtilities.getWindowAncestor(pai);
        }
        return KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
    }

    static Font fonte(int estilo, float tamanho) {
        return new Font(FAMILIA, estilo, 13).deriveFont(estilo, tamanho);
    }

    /** O conteúdo: texto (ou HTML), um componente ou uma lista deles. */
    private static JComponent conteudo(Object m, Tipo tipo) {
        if (m instanceof Object[]) {
            JPanel p = new JPanel();
            p.setOpaque(false);
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
            for (Object o : (Object[]) m) {
                JComponent c = conteudo(o, tipo);
                c.setAlignmentX(Component.LEFT_ALIGNMENT);
                p.add(c);
                p.add(javax.swing.Box.createVerticalStrut(6));
            }
            return p;
        }
        if (m instanceof JComponent) {
            return (JComponent) m;
        }
        if (m instanceof Component) {
            JPanel p = new JPanel(new BorderLayout());
            p.setOpaque(false);
            p.add((Component) m);
            return p;
        }
        if (m instanceof Icon) {
            return new JLabel((Icon) m);
        }
        String texto = m == null ? "" : String.valueOf(m).trim();
        String corpo;
        if (texto.regionMatches(true, 0, "<html>", 0, 6)) {
            corpo = texto.replaceAll("(?i)</?html>", "").replaceAll("(?i)</?body>", "");
        } else {
            corpo = texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\r", "").replace("\n", "<br>")
                    .replace("\t", "&nbsp;&nbsp;&nbsp;&nbsp;");
        }
        JLabel lb = new JLabel("<html><div style='text-align:center;width:360px'>" + corpo + "</div></html>", SwingConstants.CENTER);
        lb.setFont(fonte(Font.PLAIN, 14.5f));
        lb.setForeground(TEXTO);
        JPanel caixa = new Caixa(tipo.fundo, mistura(tipo.cor, 0.35));
        caixa.setLayout(new BorderLayout());
        caixa.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        caixa.add(lb, BorderLayout.CENTER);
        if (texto.length() > 700) { // mensagens muito longas (ex.: erros técnicos): com barra de rolagem
            JScrollPane sp = new JScrollPane(caixa);
            sp.setBorder(BorderFactory.createEmptyBorder());
            sp.setPreferredSize(new Dimension(440, 320));
            sp.getVerticalScrollBar().setUnitIncrement(16);
            return sp;
        }
        return caixa;
    }

    /** Mostra a janela e devolve o valor do botão escolhido (CLOSED_OPTION se fechar com Esc ou no X). */
    private static int janela(Component pai, final Tipo tipo, String titulo, Object mensagem, String[] textos, final int[] valores) {
        return janela(pai, tipo, titulo, mensagem, textos, valores, false);
    }

    private static int janela(Component pai, final Tipo tipo, String titulo, Object mensagem, String[] textos, final int[] valores,
            final boolean obrigatoria) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("[" + titulo + "] " + mensagem);
            return valores[valores.length - 1];
        }
        if (!SwingUtilities.isEventDispatchThread()) {
            final int[] r = {JOptionPane.CLOSED_OPTION};
            try {
                SwingUtilities.invokeAndWait(() -> r[0] = janela(pai, tipo, titulo, mensagem, textos, valores, obrigatoria));
            } catch (Exception e) {
                e.printStackTrace();
            }
            return r[0];
        }
        Window dono = dono(pai);
        final JDialog d = new JDialog(dono, titulo, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        final int[] resposta = {JOptionPane.CLOSED_OPTION};

        JPanel corpo = new JPanel(new BorderLayout(0, 14));
        corpo.setBackground(Color.WHITE);
        corpo.setBorder(BorderFactory.createEmptyBorder(22, 30, 20, 30));

        // sucesso curto: igual ao da Recolha/Produtos (MensagemSucesso) — o próprio texto é o título, sem caixa
        String textoSucesso = tipo == Tipo.SUCESSO && mensagem instanceof String
                && ((String) mensagem).trim().length() <= 90 && !((String) mensagem).trim().contains("\n")
                && !((String) mensagem).trim().regionMatches(true, 0, "<html>", 0, 6) ? ((String) mensagem).trim() : null;
        if (textoSucesso != null) {
            d.setTitle("Sucesso");
            corpo.setBorder(BorderFactory.createEmptyBorder(24, 32, 20, 32));
        }

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        topo.setOpaque(false);
        Icone icone = new Icone(tipo);
        if (textoSucesso != null) {
            icone.setPreferredSize(new Dimension(96, 96));
        }
        topo.add(icone);

        JLabel lbTitulo = new JLabel(textoSucesso != null ? textoSucesso : titulo, SwingConstants.CENTER);
        lbTitulo.setFont(fonte(Font.BOLD, textoSucesso != null ? 20f : 19f));
        lbTitulo.setForeground(tipo.cor.darker());

        JPanel meio = new JPanel(new BorderLayout(0, 10));
        meio.setOpaque(false);
        meio.add(lbTitulo, BorderLayout.NORTH);
        if (textoSucesso == null) {
            meio.add(conteudo(mensagem, tipo), BorderLayout.CENTER);
        }

        JPanel baixo = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        baixo.setOpaque(false);
        JButton principal = null;
        for (int i = 0; i < textos.length; i++) {
            final int valor = valores[i];
            boolean ePrincipal = i == textos.length - 1;
            Color cor = !ePrincipal ? null : tipo == Tipo.ERRO ? Tipo.ERRO.cor : tipo == Tipo.SUCESSO ? Tipo.SUCESSO.cor
                    : tipo == Tipo.AVISO && textos.length == 1 ? Tipo.AVISO.cor : AZUL;
            JButton b = new Botao(textos[i], cor);
            b.addActionListener(e -> {
                resposta[0] = valor;
                d.dispose();
            });
            baixo.add(b);
            if (ePrincipal) {
                principal = b;
            }
        }

        corpo.add(topo, BorderLayout.NORTH);
        corpo.add(meio, BorderLayout.CENTER);
        corpo.add(baixo, BorderLayout.SOUTH);
        d.setContentPane(corpo);
        d.getRootPane().setDefaultButton(principal);
        java.awt.event.WindowStateListener repor = null;
        if (obrigatoria) {
            // sem X (sem barra do Windows), Esc e Alt+F4 sem efeito, sempre por cima
            d.setUndecorated(true);
            d.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
            d.setAlwaysOnTop(true);
            corpo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(tipo.cor, 2),
                    BorderFactory.createEmptyBorder(22, 30, 20, 30)));
            // minimizar a janela por baixo também esconderia a pergunta: volta logo a aparecer
            if (dono instanceof java.awt.Frame) {
                final java.awt.Frame f = (java.awt.Frame) dono;
                repor = e -> {
                    if ((e.getNewState() & java.awt.Frame.ICONIFIED) != 0 && d.isDisplayable()) {
                        SwingUtilities.invokeLater(() -> {
                            f.setExtendedState(e.getOldState() & ~java.awt.Frame.ICONIFIED);
                            d.toFront();
                        });
                    }
                };
                f.addWindowStateListener(repor);
            }
        } else {
            d.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "fechar");
            d.getRootPane().getActionMap().put("fechar", new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    d.dispose();
                }
            });
        }
        d.pack();
        d.setSize(Math.max(440, d.getWidth()), d.getHeight());
        d.setResizable(false);
        d.setLocationRelativeTo(dono);
        final JButton foco = principal;
        if (!(mensagem instanceof Component) && !(mensagem instanceof Object[])) {
            SwingUtilities.invokeLater(foco::requestFocusInWindow);
        }
        d.setVisible(true);
        if (repor != null) {
            ((java.awt.Frame) dono).removeWindowStateListener(repor);
        }
        return resposta[0];
    }

    private static Color mistura(Color c, double f) {
        return new Color((int) (255 - (255 - c.getRed()) * f), (int) (255 - (255 - c.getGreen()) * f), (int) (255 - (255 - c.getBlue()) * f));
    }

    private static Graphics2D suave(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    /** Caixa de cantos redondos com fundo e linha suaves. */
    private static final class Caixa extends JPanel {

        private final Color fundo, linha;

        Caixa(Color fundo, Color linha) {
            this.fundo = fundo;
            this.linha = linha;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = suave(g);
            g2.setColor(fundo);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.setColor(linha);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.dispose();
        }
    }

    /** Botão largo e redondo: cheio (principal) ou com contorno (secundário). */
    private static final class Botao extends JButton {

        private final Color cor;

        Botao(String texto, Color cor) {
            super(texto);
            this.cor = cor;
            setFont(fonte(Font.BOLD, 15f));
            setForeground(cor == null ? AZUL : Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(cor == null ? "Esc" : "Enter");
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = suave(g);
            boolean sobre = getModel().isRollover(), carregado = getModel().isPressed();
            if (cor != null) {
                Color c = carregado ? cor.darker().darker() : sobre ? cor.darker() : cor;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            } else {
                g2.setColor(sobre ? new Color(239, 246, 255) : Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(new Color(191, 219, 254));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
            if (isFocusOwner()) {
                g2.setColor(new Color(255, 255, 255, cor != null ? 150 : 0));
                g2.drawRoundRect(3, 3, getWidth() - 7, getHeight() - 7, 9, 9);
            }
            FontMetrics fm = g2.getFontMetrics(getFont());
            g2.setFont(getFont());
            g2.setColor(getForeground());
            g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    /** Círculo grande com "i", "!", "×", "?" ou o visto verde. */
    private static final class Icone extends JComponent {

        private final Tipo tipo;

        Icone(Tipo tipo) {
            this.tipo = tipo;
            setPreferredSize(new Dimension(88, 88));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = suave(g);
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
                case SUCESSO: {
                    Path2D v = new Path2D.Double();
                    v.moveTo(x + d * 0.28, y + d * 0.52);
                    v.lineTo(x + d * 0.44, y + d * 0.67);
                    v.lineTo(x + d * 0.73, y + d * 0.36);
                    g2.draw(v);
                    break;
                }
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
                    g2.setFont(fonte(Font.BOLD, (float) (d * 0.6)));
                    FontMetrics fm = g2.getFontMetrics();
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
