package comercial.restaurante.menuqr;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import util.ui.ComponentesWeb;
import util.ui.EstiloUI;

/**
 * Aviso de pedidos novos do menu QR: uma janela pequena no canto inferior
 * direito do ecrã, sempre à frente, com som. Fica visível enquanto houver
 * pedidos à espera (ou até se carregar em "Mais tarde"); "Ver pedidos" abre o
 * ecrã de confirmação. Verifica a base de dados de 5 em 5 segundos, por isso
 * também funciona nos PCs dos empregados que não têm o servidor.
 */
public final class AvisoMenuQR {

    private static final int INTERVALO_MS = 5000;

    private static Timer temporizador;
    private static JWindow janela;
    private static JLabel texto;
    private static int idUsuario;
    private static int ultimoVisto;
    private static int adiadoAte;
    private static volatile boolean aLer;

    private AvisoMenuQR() {
    }

    /** Começa a vigiar (uma vez por sessão; as chamadas seguintes só mudam o utilizador). */
    public static void iniciar(int usuario) {
        SwingUtilities.invokeLater(() -> {
            idUsuario = usuario;
            if (temporizador != null) {
                return;
            }
            temporizador = new Timer(INTERVALO_MS, e -> verificar());
            temporizador.setInitialDelay(1500);
            temporizador.start();
        });
    }

    public static void parar() {
        SwingUtilities.invokeLater(() -> {
            if (temporizador != null) {
                temporizador.stop();
                temporizador = null;
            }
            esconder();
        });
    }

    public static boolean activo() {
        return temporizador != null;
    }

    /** O servidor deste PC acabou de receber um pedido: avisa já, sem esperar pelos 5 s. */
    static void novoPedido() {
        SwingUtilities.invokeLater(AvisoMenuQR::verificar);
    }

    /** O ecrã de pedidos tratou dos pendentes: esconde o aviso. */
    static void actualizar() {
        SwingUtilities.invokeLater(AvisoMenuQR::verificar);
    }

    private static void verificar() {
        if (temporizador == null || aLer) {
            return;
        }
        aLer = true;
        new SwingWorker<int[], Void>() {
            @Override
            protected int[] doInBackground() throws Exception {
                return new int[]{MenuQR.contarPendentes(), MenuQR.ultimoPendente()};
            }

            @Override
            protected void done() {
                aLer = false;
                int[] r;
                try {
                    r = get();
                } catch (Exception e) {
                    return; // base de dados ocupada ou em baixo: tenta na próxima volta
                }
                int pendentes = r[0], ultimo = r[1];
                if (pendentes == 0) {
                    esconder();
                    adiadoAte = 0;
                    return;
                }
                boolean novo = ultimo > ultimoVisto;
                ultimoVisto = Math.max(ultimoVisto, ultimo);
                if (novo) {
                    Toolkit.getDefaultToolkit().beep();
                    adiadoAte = 0;
                }
                if (ultimo <= adiadoAte || PedidosMenuQRVisao.aberto()) {
                    esconder();
                    return;
                }
                mostrar(pendentes);
            }
        }.execute();
    }

    private static void mostrar(int pendentes) {
        if (janela == null) {
            criar();
        }
        texto.setText("<html><b>" + (pendentes == 1 ? "1 pedido" : pendentes + " pedidos") + " do menu QR</b>"
                + "<br><span style='color:#64748b'>À espera de confirmação</span></html>");
        janela.pack();
        Rectangle ecra = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        janela.setLocation(ecra.x + ecra.width - janela.getWidth() - 18, ecra.y + ecra.height - janela.getHeight() - 18);
        if (!janela.isVisible()) {
            janela.setVisible(true);
        }
        janela.toFront();
    }

    private static void esconder() {
        if (janela != null && janela.isVisible()) {
            janela.setVisible(false);
        }
    }

    private static void criar() {
        janela = new JWindow();
        janela.setAlwaysOnTop(true);
        janela.setFocusableWindowState(false);
        JPanel p = new JPanel(new BorderLayout(12, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, new Color(234, 88, 12)),
                BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(ComponentesWeb.LINHA),
                        BorderFactory.createEmptyBorder(12, 14, 12, 14))));
        JLabel sino = new JLabel(new javax.swing.Icon() {
            public void paintIcon(java.awt.Component c, java.awt.Graphics g, int x, int y) {
                java.awt.Graphics2D g2 = ComponentesWeb.suave(g);
                g2.setColor(new Color(255, 237, 213));
                g2.fillOval(x, y, 40, 40);
                util.ui.MenuWeb.desenharSimbolo(g2, util.ui.MenuWeb.Simbolo.SINO, x + 8, y + 8, 24, new Color(234, 88, 12));
                g2.dispose();
            }

            public int getIconWidth() {
                return 40;
            }

            public int getIconHeight() {
                return 40;
            }
        });
        p.add(sino, BorderLayout.WEST);
        texto = new JLabel();
        texto.setFont(EstiloUI.FONTE.deriveFont(14f));
        p.add(texto, BorderLayout.CENTER);
        JButton ver = new JButton("Ver pedidos");
        ComponentesWeb.botao(ver, ComponentesWeb.Variante.PRIMARIO, null, "Abre os pedidos para aceitar ou recusar");
        ver.addActionListener(e -> abrirEcra());
        JButton depois = new JButton("Mais tarde");
        ComponentesWeb.botao(depois, ComponentesWeb.Variante.SECUNDARIO, null, "Esconde até chegar outro pedido");
        depois.addActionListener(e -> {
            adiadoAte = ultimoVisto;
            esconder();
        });
        JPanel botoes = ComponentesWeb.transparente(new java.awt.GridLayout(1, 2, 8, 0));
        botoes.add(depois);
        botoes.add(ver);
        p.add(botoes, BorderLayout.SOUTH);
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                abrirEcra();
            }
        });
        p.setPreferredSize(new Dimension(340, p.getPreferredSize().height));
        janela.setContentPane(p);
    }

    private static void abrirEcra() {
        esconder();
        PedidosMenuQRVisao.abrir(null, idUsuario);
    }
}
