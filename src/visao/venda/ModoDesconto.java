package visao.venda;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.ButtonGroup;
import javax.swing.GroupLayout;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SwingUtilities;
import visao.design.Formularios;
import visao.design.SpinnerModerno;

/**
 * As duas opções ao lado do desconto financeiro (2026-12-24): o que se escreve
 * é um valor em kwanzas ou uma percentagem do total. O que se grava e imprime
 * é sempre o valor em kwanzas.
 */
public final class ModoDesconto {

    private static final String CHAVE = "modoDesconto";

    public final JCheckBox kwanzas = new JCheckBox("Kz", true);
    public final JCheckBox percentagem = new JCheckBox("%");
    /** O campo com as duas opções à direita. */
    public final JPanel painel = new JPanel(new BorderLayout(4, 0));
    private final JSpinner spinner;

    private ModoDesconto(JSpinner spinner) {
        this.spinner = spinner;
        ButtonGroup so = new ButtonGroup(); // marcar uma desmarca a outra
        so.add(kwanzas);
        so.add(percentagem);
        kwanzas.setToolTipText("O desconto é um valor em kwanzas");
        percentagem.setToolTipText("O desconto é uma percentagem do total");
        JPanel opcoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 3));
        opcoes.setOpaque(false);
        for (JCheckBox c : new JCheckBox[]{kwanzas, percentagem}) {
            if (spinner instanceof SpinnerModerno) {
                Formularios.estiloOpcao(c);
            } else {
                c.setOpaque(false);
                c.setMargin(new java.awt.Insets(0, 0, 0, 0));
            }
            opcoes.add(c);
        }
        painel.setOpaque(false);
        painel.add(opcoes, BorderLayout.EAST);
    }

    public static ModoDesconto de(JSpinner spinner) {
        ModoDesconto m = (ModoDesconto) spinner.getClientProperty(CHAVE);
        if (m == null) {
            m = new ModoDesconto(spinner);
            spinner.putClientProperty(CHAVE, m);
        }
        return m;
    }

    /** O painel já com o campo dentro, para os ecrãs que montam a disposição à mão. */
    public JPanel comCampo() {
        painel.add(spinner, BorderLayout.CENTER);
        return painel;
    }

    /** Põe o painel no lugar do campo; restricao só é precisa no AbsoluteLayout. */
    public ModoDesconto noLugarDoCampo(Object restricao) {
        Container pai = spinner.getParent();
        if (pai.getLayout() instanceof GroupLayout) {
            ((GroupLayout) pai.getLayout()).replace(spinner, painel);
        } else {
            pai.remove(spinner);
            pai.add(painel, restricao);
        }
        comCampo();
        painel.setVisible(spinner.isVisible()); // sem permissão nada aparece
        spinner.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                painel.setVisible(true);
            }

            @Override
            public void componentHidden(ComponentEvent e) {
                painel.setVisible(false);
            }
        });
        return this;
    }

    /** @param recalcular o que o ecrã faz quando o desconto muda */
    public void aoMudar(Runnable recalcular) {
        percentagem.addItemListener(e -> {
            DescontoAoEscrever.confirmar(spinner);
            if (percentagem.isSelected() && numero(spinner) > 100) {
                spinner.setValue(0d); // era um valor em kwanzas: não serve de percentagem
            }
            recalcular.run();
            JSpinner.DefaultEditor ed = (JSpinner.DefaultEditor) spinner.getEditor();
            if (spinner.isShowing()) {
                ed.getTextField().requestFocusInWindow();
                SwingUtilities.invokeLater(ed.getTextField()::selectAll);
            }
        });
    }

    private static double numero(JSpinner spinner) {
        return ((Number) spinner.getValue()).doubleValue();
    }

    /** O desconto em kwanzas, qualquer que seja a opção marcada. */
    public static double emKwanzas(JSpinner spinner, double total) {
        double v = numero(spinner);
        ModoDesconto m = (ModoDesconto) spinner.getClientProperty(CHAVE);
        return m == null || !m.percentagem.isSelected() ? v : Math.round(total * v) / 100.0;
    }
}
