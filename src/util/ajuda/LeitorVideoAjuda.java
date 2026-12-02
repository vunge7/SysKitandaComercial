package util.ajuda;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

/**
 * Leitor dos vídeos de ajuda (.kvid): reproduzir / pausa, ver de novo e barra
 * de progresso (clicar na barra salta para esse ponto). Espaço = pausa.
 */
public class LeitorVideoAjuda extends JDialog {

    private static final Color FUNDO = new Color(15, 23, 42);
    private static final Color AZUL = new Color(37, 99, 235);

    private final VideoAjuda video;
    private final BufferedImage tela;
    private int quadro = -1;
    private final Timer relogio;
    private final Ecra ecra = new Ecra();
    private final Barra barra = new Barra();
    private final JButton btPausa = botao("Pausa");
    private final JLabel lbTempo = new JLabel();

    /** Abre o vídeo; se o ficheiro não existir, avisa. */
    public static void abrir(Window dono, File ficheiro, String pergunta) {
        if (ficheiro == null || !ficheiro.isFile()) {
            util.ui.Mensagem.showMessageDialog(dono, "O vídeo desta ajuda não foi encontrado:\n"
                    + (ficheiro == null ? "" : ficheiro.getPath())
                    + "\n\nCopie a pasta «ajuda» para a pasta do programa (onde está a pasta «relatorios»).",
                    "Ajuda", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            new LeitorVideoAjuda(dono, VideoAjuda.ler(ficheiro), pergunta).setVisible(true);
        } catch (Exception e) {
            e.printStackTrace();
            util.ui.Mensagem.showMessageDialog(dono, "Não foi possível abrir o vídeo: " + e.getMessage(), "Ajuda", JOptionPane.WARNING_MESSAGE);
        }
    }

    public LeitorVideoAjuda(Window dono, VideoAjuda video, String pergunta) {
        super(dono, pergunta == null || pergunta.isEmpty() ? video.titulo : pergunta, ModalityType.APPLICATION_MODAL);
        this.video = video;
        this.tela = new BufferedImage(video.largura, video.altura, BufferedImage.TYPE_INT_RGB);
        relogio = new Timer(1000 / Math.max(1, video.fps), e -> avancar());

        JLabel titulo = new JLabel(getTitle());
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(Color.WHITE);
        titulo.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JButton btDeNovo = botao("Ver de novo");
        JButton btFechar = botao("Fechar");
        btPausa.addActionListener(e -> alternarPausa());
        btDeNovo.addActionListener(e -> recomecar());
        btFechar.addActionListener(e -> dispose());
        lbTempo.setForeground(new Color(203, 213, 225));
        lbTempo.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JPanel controlos = new JPanel(new BorderLayout(10, 0));
        controlos.setBackground(FUNDO);
        controlos.setBorder(BorderFactory.createEmptyBorder(6, 12, 10, 12));
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botoes.setOpaque(false);
        botoes.add(btPausa);
        botoes.add(btDeNovo);
        botoes.add(lbTempo);
        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        direita.setOpaque(false);
        direita.add(btFechar);
        controlos.add(barra, BorderLayout.NORTH);
        controlos.add(botoes, BorderLayout.WEST);
        controlos.add(direita, BorderLayout.EAST);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(FUNDO);
        raiz.add(titulo, BorderLayout.NORTH);
        raiz.add(ecra, BorderLayout.CENTER);
        raiz.add(controlos, BorderLayout.SOUTH);
        setContentPane(raiz);

        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> alternarPausa(), KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        Rectangle ecraDisp = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        double escala = Math.min(1.0, Math.min((ecraDisp.width - 80) / (double) video.largura, (ecraDisp.height - 160) / (double) video.altura));
        ecra.setPreferredSize(new Dimension((int) (video.largura * escala), (int) (video.altura * escala)));
        pack();
        setLocationRelativeTo(dono);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                relogio.start();
            }

            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                relogio.stop();
            }
        });
        irPara(0);
    }

    // ------------------------------------------------------------------
    private void avancar() {
        if (quadro >= video.total - 1) {
            relogio.stop();
            btPausa.setText("Reproduzir");
            ecra.repaint();
            return;
        }
        irPara(quadro + 1);
    }

    /** Mostra o quadro i (para trás recomeça do primeiro quadro). */
    private void irPara(int i) {
        i = Math.max(0, Math.min(video.total - 1, i));
        try {
            if (i < quadro) {
                quadro = -1;
            }
            while (quadro < i) {
                quadro++;
                video.aplicar(quadro, tela);
            }
        } catch (Exception e) {
            e.printStackTrace();
            relogio.stop();
        }
        lbTempo.setText(tempo(quadro + 1) + " / " + tempo(video.total));
        barra.repaint();
        ecra.repaint();
    }

    private String tempo(int quadros) {
        int s = (int) Math.round(quadros / (double) video.fps);
        return String.format("%d:%02d", s / 60, s % 60);
    }

    private void alternarPausa() {
        if (relogio.isRunning()) {
            relogio.stop();
            btPausa.setText("Reproduzir");
        } else {
            if (quadro >= video.total - 1) {
                irPara(0);
            }
            relogio.start();
            btPausa.setText("Pausa");
        }
        ecra.repaint();
    }

    private void recomecar() {
        irPara(0);
        relogio.restart();
        btPausa.setText("Pausa");
    }

    private static JButton botao(String texto) {
        JButton b = new JButton(texto);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setForeground(Color.WHITE);
        b.setBackground(AZUL);
        b.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ------------------------------------------------------------------
    private final class Ecra extends JComponent {

        Ecra() {
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    alternarPausa();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(FUNDO);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            double esc = Math.min(getWidth() / (double) video.largura, getHeight() / (double) video.altura);
            int w = (int) (video.largura * esc), h = (int) (video.altura * esc);
            int x = (getWidth() - w) / 2, y = (getHeight() - h) / 2;
            g2.drawImage(tela, x, y, w, h, null);
            if (!relogio.isRunning()) { // símbolo de "reproduzir" quando parado
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int r = 34, cx = getWidth() / 2, cy = getHeight() / 2;
                g2.setColor(new Color(15, 23, 42, 170));
                g2.fillOval(cx - r, cy - r, 2 * r, 2 * r);
                g2.setColor(Color.WHITE);
                g2.fillPolygon(new int[]{cx - 10, cx - 10, cx + 16}, new int[]{cy - 16, cy + 16, cy}, 3);
            }
            g2.dispose();
        }
    }

    private final class Barra extends JComponent {

        Barra() {
            setPreferredSize(new Dimension(10, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            MouseAdapter m = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    saltar(e.getX());
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    saltar(e.getX());
                }
            };
            addMouseListener(m);
            addMouseMotionListener(m);
        }

        private void saltar(int x) {
            irPara((int) Math.round((x / (double) Math.max(1, getWidth())) * (video.total - 1)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int y = getHeight() / 2 - 3;
            g2.setColor(new Color(51, 65, 85));
            g2.fillRoundRect(0, y, getWidth(), 6, 6, 6);
            int w = (int) (getWidth() * (quadro + 1) / (double) Math.max(1, video.total));
            g2.setColor(AZUL);
            g2.fillRoundRect(0, y, w, 6, 6, 6);
            g2.setColor(Color.WHITE);
            g2.fillOval(Math.max(0, w - 7), y - 4, 14, 14);
            g2.dispose();
        }
    }
}
