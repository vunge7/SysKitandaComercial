package util.ajuda;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;

/**
 * "Funcionalidades do Formulário": a lista de perguntas de um formulário, cada
 * uma um link que abre o vídeo curto (≈10 s) que mostra como se faz.
 *
 * Os vídeos ficam em ajuda/&lt;formulario&gt;/ dentro da pasta do Kitanda.
 */
public class AjudaFormulario extends JDialog {

    /** Uma pergunta e o vídeo que a responde (nome do ficheiro em ajuda/&lt;pasta&gt;/). */
    public static final class Topico {

        final String pergunta, ficheiro;

        public Topico(String pergunta, String ficheiro) {
            this.pergunta = pergunta;
            this.ficheiro = ficheiro;
        }
    }

    private static final Color AZUL = new Color(37, 99, 235);
    private static final Color TEXTO = new Color(15, 23, 42);

    /** Pasta dos vídeos de um formulário: &lt;pasta do Kitanda&gt;/ajuda/&lt;pasta&gt; */
    public static File pasta(String pastaFormulario) {
        return new File(raiz(), pastaFormulario);
    }

    private static volatile File raiz;

    /**
     * A pasta "ajuda": na pasta de onde o programa corre (como "relatorios"),
     * senão ao lado do .jar (dist/ajuda) ou na pasta acima dele. O atalho do
     * cliente nem sempre "inicia em" a pasta do programa.
     */
    public static File raiz() {
        File r = raiz;
        if (r != null) {
            return r;
        }
        java.util.List<File> candidatas = new java.util.ArrayList<>();
        candidatas.add(new File(System.getProperty("user.dir"), "ajuda"));
        try {
            File jar = new File(AjudaFormulario.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File dir = jar.isFile() ? jar.getParentFile() : jar;
            if (dir != null) {
                candidatas.add(new File(dir, "ajuda"));
                if (dir.getParentFile() != null) {
                    candidatas.add(new File(dir.getParentFile(), "ajuda"));
                }
            }
        } catch (Exception e) {
            // sem localização do jar: fica a pasta de trabalho
        }
        r = candidatas.get(0);
        for (File c : candidatas) {
            if (c.isDirectory()) {
                r = c;
                break;
            }
        }
        raiz = r;
        return r;
    }

    public static void abrir(Window dono, String formulario, String pastaFormulario, Topico... topicos) {
        new AjudaFormulario(dono, formulario, pastaFormulario, topicos).setVisible(true);
    }

    public AjudaFormulario(Window dono, String formulario, final String pastaFormulario, Topico... topicos) {
        super(dono, "Funcionalidades do Formulário", ModalityType.APPLICATION_MODAL);

        JPanel cabecalho = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, new Color(15, 23, 72), getWidth(), getHeight(), new Color(29, 78, 216)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        cabecalho.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JLabel titulo = new JLabel("Funcionalidades do Formulário");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titulo.setForeground(Color.WHITE);
        JLabel sub = new JLabel(formulario + "  ·  clique numa pergunta para ver um vídeo curto");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(191, 219, 254));
        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        textos.add(titulo);
        textos.add(sub);
        cabecalho.add(textos, BorderLayout.CENTER);

        JPanel lista = new JPanel();
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        lista.setBackground(Color.WHITE);
        lista.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        for (final Topico t : topicos) {
            lista.add(new Link(t, pastaFormulario));
        }
        JScrollPane rolagem = new JScrollPane(lista);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.getVerticalScrollBar().setUnitIncrement(16);

        JButton fechar = new JButton("Fechar");
        fechar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        fechar.addActionListener(e -> dispose());
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        rodape.setBackground(new Color(241, 245, 249));
        rodape.add(fechar);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(cabecalho, BorderLayout.NORTH);
        raiz.add(rolagem, BorderLayout.CENTER);
        raiz.add(rodape, BorderLayout.SOUTH);
        setContentPane(raiz);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setSize(Math.max(560, getWidth()), Math.min(620, getHeight() + 10));
        setLocationRelativeTo(dono);
    }

    /** Linha com o ícone de "play" e a pergunta sublinhada ao passar o rato. */
    private final class Link extends JPanel {

        private boolean sobre;

        Link(final Topico t, final String pastaFormulario) {
            super(new BorderLayout(12, 0));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(9, 8, 9, 8));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(LEFT_ALIGNMENT);
            final JLabel texto = new JLabel(t.pergunta);
            texto.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            texto.setForeground(AZUL);
            JComponent icone = new JComponent() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(sobre ? AZUL : new Color(219, 234, 254));
                    g2.fillOval(0, 0, 26, 26);
                    g2.setColor(sobre ? Color.WHITE : AZUL);
                    g2.fillPolygon(new int[]{10, 10, 19}, new int[]{7, 19, 13}, 3);
                    g2.dispose();
                }
            };
            icone.setPreferredSize(new Dimension(26, 26));
            add(icone, BorderLayout.WEST);
            add(texto, BorderLayout.CENTER);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    sobre = true;
                    texto.setText("<html><u>" + t.pergunta + "</u></html>");
                    texto.setForeground(TEXTO);
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    sobre = false;
                    texto.setText(t.pergunta);
                    texto.setForeground(AZUL);
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    LeitorVideoAjuda.abrir(AjudaFormulario.this, new File(pasta(pastaFormulario), t.ficheiro), t.pergunta);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (sobre) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(239, 246, 255));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
