package visao.design;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * Selector em "pílula" (estilo iOS/Windows 11) para opções mutuamente
 * exclusivas. Os botões recebidos (rádios ou checkboxes num ButtonGroup)
 * mantêm o seu modelo e eventos; só muda a forma como são desenhados.
 */
public class ControloSegmentado extends JPanel {

    private final AbstractButton[] opcoes;

    public ControloSegmentado(AbstractButton... opcoes) {
        super(null); // disposição própria: só as opções visíveis repartem a largura
        this.opcoes = opcoes.clone();
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
        for (AbstractButton opcao : this.opcoes) {
            opcao.setUI(new BasicButtonUI());
            opcao.setIcon(null);
            opcao.setOpaque(false);
            opcao.setContentAreaFilled(false);
            opcao.setBorderPainted(false);
            opcao.setFocusPainted(false);
            opcao.setRolloverEnabled(true);
            opcao.setHorizontalAlignment(SwingConstants.CENTER);
            opcao.setBorder(BorderFactory.createEmptyBorder(5, 14, 5, 14));
            opcao.setFont(Tema.OPCAO_FORTE);
            opcao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            opcao.addItemListener(e -> actualizarCores());
            opcao.getModel().addChangeListener(e -> repaint());
            opcao.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
            add(opcao);
        }
        actualizarCores();
    }

    /** Só as opções visíveis ocupam espaço (ex.: lavandaria sem "Produto"). */
    @Override
    public void doLayout() {
        java.awt.Insets in = getInsets();
        int n = 0;
        for (AbstractButton o : opcoes) {
            if (o.isVisible()) {
                n++;
            }
        }
        if (n == 0) {
            return;
        }
        int gap = 4;
        int w = getWidth() - in.left - in.right - gap * (n - 1);
        int h = getHeight() - in.top - in.bottom;
        int x = in.left, i = 0;
        for (AbstractButton o : opcoes) {
            if (!o.isVisible()) {
                o.setBounds(0, 0, 0, 0);
                continue;
            }
            int largura = (i == n - 1) ? (getWidth() - in.right - x) : w / n;
            o.setBounds(x, in.top, largura, h);
            x += largura + gap;
            i++;
        }
    }

    @Override
    public java.awt.Dimension getPreferredSize() {
        java.awt.Insets in = getInsets();
        int n = 0, maxW = 0, maxH = 0;
        for (AbstractButton o : opcoes) {
            if (o.isVisible()) {
                java.awt.Dimension d = o.getPreferredSize();
                maxW = Math.max(maxW, d.width);
                maxH = Math.max(maxH, d.height);
                n++;
            }
        }
        return new java.awt.Dimension(in.left + in.right + n * maxW + Math.max(0, n - 1) * 4, in.top + in.bottom + maxH);
    }

    private void actualizarCores() {
        for (AbstractButton opcao : opcoes) {
            opcao.setForeground(opcao.isSelected() ? Tema.PRIMARIA : Tema.ROTULO);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Formularios.suavizar(g);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(Tema.DIVISOR);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
        g2.setColor(Tema.BORDA);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
        for (AbstractButton opcao : opcoes) {
            if (!opcao.isVisible()) {
                continue;
            }
            Rectangle r = opcao.getBounds();
            if (opcao.isSelected()) {
                g2.setColor(new Color(15, 23, 42, 22));
                g2.fillRoundRect(r.x, r.y + 1, r.width, r.height, 9, 9);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(r.x, r.y, r.width, r.height - 1, 9, 9);
            } else if (opcao.getModel().isRollover()) {
                g2.setColor(new Color(226, 232, 240));
                g2.fillRoundRect(r.x, r.y, r.width, r.height - 1, 9, 9);
            }
            if (opcao.hasFocus()) {
                g2.setColor(Tema.comAlfa(Tema.PRIMARIA, 90));
                g2.drawRoundRect(r.x, r.y, r.width - 1, r.height - 2, 9, 9);
            }
        }
        g2.dispose();
    }
}
