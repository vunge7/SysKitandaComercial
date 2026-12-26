package util;

import java.awt.AWTEvent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.RootPaneContainer;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Segurança: ao fim de 8 minutos sem rato nem teclado no sistema, a sessão
 * termina e volta o início de sessão (pedido de 2026-12-24). No último minuto
 * aparece um aviso com a contagem; qualquer movimento do rato ou tecla anula-o.
 *
 * Um só controlo para toda a aplicação: liga-se ao entrar
 * (LoginVisao.entrar_sistema) e desliga-se quando aparece um login. Substitui o
 * temporizador de 60 minutos que cada LoginVisao criava e nunca retirava.
 *
 * Enquanto o sistema está ocupado (a gravar, a imprimir, a preparar um
 * relatório) o tempo não conta. O fecho de caixa não é exigido nesta saída: a
 * caixa fica aberta e o utilizador continua quando voltar a entrar.
 */
public final class SessaoInactiva {

    /** Tempo sem operação até voltar ao login. */
    private static long limiteMs = 8 * 60 * 1000L;
    /** Quanto tempo antes aparece o aviso. */
    private static long avisoMs = 60 * 1000L;

    private static volatile boolean activa;
    private static volatile long ultima = System.nanoTime();
    private static ScheduledExecutorService relogio;
    /** Voltas do relógio sem resposta da interface (ocupada). */
    private static volatile int semResposta;
    private static Point rato;
    private static JDialog aviso;
    private static JLabel contagem;

    private SessaoInactiva() {
    }

    /** O utilizador entrou: começa a contar. */
    public static synchronized void iniciar() {
        ultima = System.nanoTime();
        activa = true;
        if (relogio != null) {
            return;
        }
        Toolkit.getDefaultToolkit().addAWTEventListener(SessaoInactiva::actividade,
                AWTEvent.KEY_EVENT_MASK | AWTEvent.MOUSE_EVENT_MASK
                | AWTEvent.MOUSE_MOTION_EVENT_MASK | AWTEvent.MOUSE_WHEEL_EVENT_MASK);
        relogio = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "kitanda-sessao-inactiva");
            t.setDaemon(true);
            return t;
        });
        relogio.scheduleWithFixedDelay(SessaoInactiva::bater, 1, 1, TimeUnit.SECONDS);
    }

    /** Há um login à vista: não há sessão para vigiar. */
    public static void parar() {
        activa = false;
    }

    private static long parado() {
        return (System.nanoTime() - ultima) / 1000000L;
    }

    private static void actividade(AWTEvent e) {
        if (e instanceof MouseEvent) {
            int id = e.getID();
            if (id == MouseEvent.MOUSE_ENTERED || id == MouseEvent.MOUSE_EXITED) {
                return; // também acontecem sozinhos, quando uma janela abre ou fecha
            }
            if (id == MouseEvent.MOUSE_MOVED) {
                // o Windows repete a posição quando uma janela aparece por baixo do rato parado
                Point p = ((MouseEvent) e).getLocationOnScreen();
                if (p.equals(rato)) {
                    return;
                }
                rato = p;
            }
        } else if (!(e instanceof KeyEvent)) {
            return;
        }
        ultima = System.nanoTime();
        if (aviso != null && activa) {
            fecharAviso();
        }
    }

    /** Uma vez por segundo, fora da interface. */
    private static void bater() {
        if (!activa) {
            semResposta = 0;
            return;
        }
        if (semResposta > 0) {
            // o pedido anterior ainda não foi atendido: a interface está ocupada. Se o
            // limite já tinha passado (ex.: o PC esteve suspenso), não se perdoa o tempo.
            if (++semResposta > 3 && parado() < limiteMs) {
                ultima = System.nanoTime();
            }
            return;
        }
        semResposta = 1;
        SwingUtilities.invokeLater(() -> {
            semResposta = 0;
            try {
                verificar();
            } catch (RuntimeException ex) {
                ex.printStackTrace();
            }
        });
    }

    private static void verificar() {
        if (!activa) {
            fecharAviso();
            return;
        }
        long falta = limiteMs - parado();
        if (falta <= 0) {
            terminar();
        } else if (falta <= avisoMs) {
            mostrarAviso((falta + 999) / 1000);
        } else {
            fecharAviso();
        }
    }

    // =====================================================================
    // VOLTAR AO LOGIN
    // =====================================================================
    private static void terminar() {
        activa = false;
        final java.util.List<VendaPendurada> vendas = VendaPendurada.abertas();
        if (aviso == null) {
            mostrarAviso(0);
        }
        // fica à vista até o login abrir: sem nenhuma janela, o Java encerrava a aplicação
        contagem.setText("A voltar ao início de sessão…");
        try {
            if (SessaoUtil.getCodUsuario() != null) {
                LogActividadeUtil.registar(LogActividadeUtil.MODULO_SISTEMA, LogActividadeUtil.LOGOUT,
                        "tb_usuario", SessaoUtil.getCodUsuario(),
                        "Sessão terminada por inactividade (" + limiteMs / 60000 + " minutos sem operação)");
            }
        } catch (RuntimeException ex) {
            ex.printStackTrace();
        }
        // Fechar um diálogo faz continuar o código que esperava por ele, que pode abrir
        // outra janela ou mensagem: repete-se até não haver nenhuma.
        final int[] voltas = {0};
        fecharJanelas();
        Timer t = new Timer(200, null);
        t.addActionListener(e -> {
            boolean havia = fecharJanelas();
            if (++voltas[0] < 2 || (havia && voltas[0] < 25)) {
                return;
            }
            t.stop();
            abrirLogin(VendaPendurada.guardar(vendas)); // só agora: ver VendaPendurada.guardar
        });
        t.start();
    }

    private static void abrirLogin(java.util.Set<String> penduradas) {
        SessaoUtil.terminar();
        try {
            visao.LoginVisao login = new visao.LoginVisao(BDConexao.getInstancia());
            login.setVisible(true);
            login.avisarSessaoTerminada("A sessão terminou ao fim de " + limiteMs / 60000
                    + " minutos sem operação. "
                    + (penduradas.isEmpty() ? "Entre novamente."
                            : penduradas.size() > 1 ? "A " + String.join(" e a ", penduradas) + " ficaram penduradas: voltam ao abrir os mesmos ecrãs."
                            : "A " + String.join("", penduradas) + " ficou pendurada: volta ao abrir as " + String.join("", penduradas) + "s."));
        } finally {
            fecharAviso();
        }
    }

    /** Fecha todas as janelas da sessão; devolve se havia alguma à vista. */
    private static boolean fecharJanelas() {
        boolean havia = false;
        for (Window w : Window.getWindows()) {
            // o talão do fecho de caixa continua à vista, como em MetodosUtil.fechar_todas_janelas
            if (w == aviso || w instanceof RootPaneContainer
                    && Boolean.TRUE.equals(((RootPaneContainer) w).getRootPane()
                            .getClientProperty(comercial.caixa.FechoCaixaWeb.MANTER_AO_SAIR))) {
                continue;
            }
            havia |= w.isShowing();
            try {
                w.dispose();
            } catch (RuntimeException ex) {
                ex.printStackTrace(); // uma janela com erro não impede as outras de fechar
            }
        }
        return havia;
    }

    // =====================================================================
    // AVISO
    // =====================================================================
    private static void mostrarAviso(long segundos) {
        if (aviso == null) {
            criarAviso();
        }
        contagem.setText("A sessão termina em " + segundos + (segundos == 1 ? " segundo" : " segundos"));
        if (!aviso.isVisible()) {
            aviso.setLocationRelativeTo(null);
            aviso.setVisible(true);
        }
    }

    private static void criarAviso() {
        // sem dono: (Window) null, e não a janela oculta partilhada, que é fechada com as outras
        aviso = new JDialog((Window) null, "Sessão sem operação", Dialog.ModalityType.MODELESS);
        aviso.setUndecorated(true);
        aviso.setAlwaysOnTop(true);
        aviso.setFocusableWindowState(false); // não tira o cursor do campo onde se estava
        aviso.setModalExclusionType(Dialog.ModalExclusionType.APPLICATION_EXCLUDE);

        java.util.Set<String> porGravar = VendaPendurada.nomesPorGravar();
        contagem = new JLabel(" ", SwingConstants.CENTER);
        contagem.setFont(new Font("Segoe UI", Font.BOLD, 22));
        contagem.setForeground(new Color(185, 28, 28));
        JLabel texto = new JLabel("<html><div style='text-align:center'>O sistema está há algum tempo sem operação.<br>"
                + "Mexa o rato ou prima uma tecla para continuar.<br>"
                + (porGravar.isEmpty() ? "O que não foi gravado perde-se."
                        : porGravar.size() > 1 ? "A " + String.join(" e a ", porGravar) + " abertas ficam penduradas até voltar a entrar."
                        : "A " + String.join("", porGravar) + " aberta fica pendurada até voltar a entrar.") + "</div></html>",
                SwingConstants.CENTER);
        texto.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        texto.setForeground(new Color(51, 65, 85));
        JButton continuar = new JButton("Continuar a trabalhar");
        util.ui.ComponentesWeb.botao(continuar, util.ui.ComponentesWeb.Variante.PRIMARIO,
                null, "Manter a sessão aberta");
        // o próprio clique é actividade: ver actividade()

        JPanel sul = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        sul.setOpaque(false);
        sul.add(continuar);
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(6, 1, 1, 1, new Color(185, 28, 28)),
                BorderFactory.createEmptyBorder(22, 34, 22, 34)));
        p.add(contagem, BorderLayout.NORTH);
        p.add(texto, BorderLayout.CENTER);
        p.add(sul, BorderLayout.SOUTH);
        aviso.setContentPane(p);
        aviso.pack();
        aviso.setSize(Math.max(480, aviso.getWidth()), aviso.getHeight());
    }

    private static void fecharAviso() {
        if (aviso != null) {
            aviso.dispose();
            aviso = null;
        }
    }
}
