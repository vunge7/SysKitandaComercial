package util.ajuda;

import java.awt.AWTEvent;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.KeyStroke;
import javax.swing.RootPaneContainer;
import javax.swing.SwingUtilities;
import util.ajuda.AjudaFormulario.Topico;

/**
 * Ajuda em todos os formulários sem mexer em cada um: quando abre uma janela
 * cuja classe tem vídeos em ajuda/forms/&lt;NomeDaClasse&gt;/, aparece o botão
 * «Ajuda» no canto superior direito e a tecla F1 abre a lista de perguntas.
 * <p>
 * Cada pasta tem um topicos.txt (UTF-8): 1.ª linha = título do formulário;
 * depois uma linha por vídeo: «Pergunta | ficheiro.kvid». Linhas com # são
 * comentários. Os formulários que já têm botão próprio (Vendas, Recolha,
 * Compras, Produtos) não têm pasta aqui, por isso não ficam com dois botões.
 */
public final class AjudaGlobal {

    private static final String MARCA = "ajuda.global";
    private static boolean instalado;

    private AjudaGlobal() {
    }

    /** Chamar uma vez no arranque. */
    public static synchronized void instalar() {
        if (instalado) {
            return;
        }
        instalado = true;
        Toolkit.getDefaultToolkit().addAWTEventListener(e -> {
            if (e.getID() == WindowEvent.WINDOW_OPENED && e.getSource() instanceof Window) {
                final Window w = (Window) e.getSource();
                SwingUtilities.invokeLater(() -> preparar(w));
            }
        }, AWTEvent.WINDOW_EVENT_MASK);
    }

    public static File pasta(Class<?> formulario) {
        return AjudaFormulario.pasta("forms/" + formulario.getSimpleName());
    }

    public static boolean temAjuda(Class<?> formulario) {
        return new File(pasta(formulario), "topicos.txt").isFile();
    }

    /** Abre a lista de perguntas do formulário (se houver vídeos). */
    public static void abrir(Window w) {
        File p = pasta(w.getClass());
        List<Topico> lista = new ArrayList<>();
        String titulo = w.getClass().getSimpleName();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(new File(p, "topicos.txt")), StandardCharsets.UTF_8))) {
            String l;
            boolean primeira = true;
            while ((l = r.readLine()) != null) {
                l = l.replace("﻿", "").trim();
                if (l.isEmpty() || l.startsWith("#")) {
                    continue;
                }
                if (primeira) {
                    titulo = l;
                    primeira = false;
                    continue;
                }
                int i = l.lastIndexOf('|');
                if (i > 0 && new File(p, l.substring(i + 1).trim()).isFile()) {
                    lista.add(new Topico(l.substring(0, i).trim(), l.substring(i + 1).trim()));
                }
            }
        } catch (Exception ex) {
            return;
        }
        if (!lista.isEmpty()) {
            AjudaFormulario.abrir(w, titulo, "forms/" + w.getClass().getSimpleName(), lista.toArray(new Topico[0]));
        }
    }

    private static void preparar(final Window w) {
        if (!(w instanceof RootPaneContainer) || w instanceof AjudaFormulario || !temAjuda(w.getClass())) {
            return;
        }
        final JComponent raiz = ((RootPaneContainer) w).getRootPane();
        if (raiz.getClientProperty(MARCA) != null) {
            return;
        }
        raiz.putClientProperty(MARCA, Boolean.TRUE);
        raiz.registerKeyboardAction(ev -> abrir(w), KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        final JButton b = AjudaTopicos.botao(() -> abrir(w));
        b.setToolTipText("Vídeos curtos: como trabalhar com este formulário (F1)");
        final JLayeredPane camada = ((RootPaneContainer) w).getLayeredPane();
        camada.add(b, JLayeredPane.PALETTE_LAYER);
        // canto superior direito do conteúdo (por baixo da barra de título, que o tema desenha no layered pane)
        final java.awt.Container conteudo = ((RootPaneContainer) w).getContentPane();
        final Runnable posicionar = () -> {
            java.awt.Dimension d = b.getPreferredSize();
            java.awt.Rectangle c = SwingUtilities.convertRectangle(conteudo.getParent(), conteudo.getBounds(), camada);
            b.setBounds(c.x + c.width - d.width - 12, c.y + 8, d.width, d.height);
        };
        posicionar.run();
        camada.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                posicionar.run();
            }
        });
    }
}
