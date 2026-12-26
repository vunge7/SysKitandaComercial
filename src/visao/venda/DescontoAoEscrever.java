package visao.venda;

import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.text.DecimalFormat;
import java.text.ParseException;
import javax.swing.JFormattedTextField;
import javax.swing.JSpinner;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultFormatter;
import javax.swing.text.DefaultFormatterFactory;
import javax.swing.text.DocumentFilter;
import kitanda.util.CfMethods;

/**
 * O valor escrito no desconto financeiro conta logo, sem sair do campo nem
 * carregar no Enter (2026-12-24): meio segundo depois da última tecla o total a
 * pagar já mostra o desconto.
 */
public final class DescontoAoEscrever {

    private static final int PAUSA_MS = 500;

    private DescontoAoEscrever() {
    }

    public static void instalar(JSpinner spinner) {
        ligar(spinner);
        // o editor é outro sempre que o modelo muda (reset_desconto_global)
        spinner.addPropertyChangeListener("editor", e -> ligar(spinner));
        // depois das setas o cursor também ia para antes do número
        spinner.addChangeListener(e -> SwingUtilities.invokeLater(() -> {
            JFormattedTextField campo = campo(spinner);
            if (campo != null && campo.isFocusOwner() && campo.getCaretPosition() == 0 && campo.getSelectedText() == null) {
                campo.setCaretPosition(campo.getText().length());
            }
        }));
    }

    private static JFormattedTextField campo(JSpinner spinner) {
        return spinner.getEditor() instanceof JSpinner.DefaultEditor
                ? ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField() : null;
    }

    private static void ligar(JSpinner spinner) {
        JFormattedTextField campo = campo(spinner);
        if (campo == null) {
            return;
        }
        campo.setFormatterFactory(new DefaultFormatterFactory(new Formato()));
        // ao entrar, o Swing põe o cursor antes do número e o Backspace não apagava
        // nada: fica tudo seleccionado, pronto a apagar ou a escrever por cima
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                SwingUtilities.invokeLater(campo::selectAll);
            }
        });
        boolean[] aRepor = {false};
        Timer pausa = new Timer(PAUSA_MS, e -> {
            String t = campo.getText().trim();
            // "10," ainda vai a meio: não se corta a vírgula
            if (campo.isFocusOwner() && campo == campo(spinner) && !t.endsWith(",") && !t.endsWith(".")) {
                String escrito = campo.getText();
                if (spinner.getValue().equals(valor(escrito))) {
                    return; // já conta: não se mexe no ecrã
                }
                int cursor = campo.getCaretPosition();
                confirmar(spinner);
                // ainda se está a escrever: "10,0" não pode passar a "10" a meio de "10,05"
                if (campo == campo(spinner) && spinner.getValue().equals(valor(escrito))) {
                    aRepor[0] = true;
                    if (!campo.getText().equals(escrito)) {
                        campo.setText(escrito);
                    }
                    campo.setCaretPosition(Math.min(cursor, escrito.length()));
                    aRepor[0] = false;
                }
            }
        });
        pausa.setRepeats(false);
        campo.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                if (!aRepor[0]) {
                    pausa.restart();
                }
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                if (!aRepor[0]) {
                    pausa.restart();
                }
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
            }
        });
    }

    /** Assume já o que está escrito (chamar antes de abrir o pagamento ou de gravar). */
    public static void confirmar(JSpinner spinner) {
        try {
            spinner.commitEdit();
        } catch (ParseException ex) {
            // não é um número: fica o valor anterior
        }
    }

    /** O valor do texto (vazio = 0), ou null se não for um número. */
    private static Double valor(String texto) {
        if (texto != null && texto.trim().isEmpty()) {
            return 0d; // campo apagado: sem desconto
        }
        return texto == null || !texto.matches("\\s*[0-9][0-9.,\\s]*") ? null
                : CfMethods.parseMoedaFormatadaNovo(texto);
    }

    /**
     * Vírgula e ponto valem ambos como decimal: com o formato normal, "1000.5"
     * (ponto do teclado numérico) era lido como 10005.
     */
    private static final class Formato extends DefaultFormatter {

        /** Só algarismos, vírgula e ponto; apagado tudo fica 0, e o que se escreve a seguir toma o lugar do 0. */
        private final DocumentFilter filtro = new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int onde, String texto, AttributeSet a) throws BadLocationException {
                replace(fb, onde, 0, texto, a);
            }

            @Override
            public void remove(FilterBypass fb, int onde, int quantos) throws BadLocationException {
                replace(fb, onde, quantos, "", null);
            }

            @Override
            public void replace(FilterBypass fb, int onde, int quantos, String texto, AttributeSet a) throws BadLocationException {
                String antes = fb.getDocument().getText(0, fb.getDocument().getLength());
                String novo = texto == null ? "" : texto.replaceAll("\\s", "");
                if (!novo.matches("[0-9.,]*")) {
                    return;
                }
                if (antes.equals("0") && quantos == 0) {
                    onde = 1; // cursor antes do 0: "7" dá 7 e não 70
                }
                String resto = antes.substring(onde + quantos);
                String tudo = antes.substring(0, onde) + novo + resto;
                String certo = tudo.replaceFirst("^0+(?=[0-9])", "");
                if (certo.isEmpty() || certo.startsWith(",") || certo.startsWith(".")) {
                    certo = "0" + certo;
                }
                if (certo.equals(tudo)) {
                    fb.replace(onde, quantos, novo, a);
                } else {
                    fb.replace(0, antes.length(), certo, a);
                    getFormattedTextField().setCaretPosition(Math.max(0, certo.length() - resto.length()));
                }
            }
        };

        Formato() {
            setOverwriteMode(false);
            setCommitsOnValidEdit(false);
        }

        @Override
        protected DocumentFilter getDocumentFilter() {
            return filtro;
        }

        @Override
        public Object stringToValue(String texto) throws ParseException {
            Double v = valor(texto);
            if (v == null) {
                throw new ParseException(String.valueOf(texto), 0);
            }
            return v;
        }

        @Override
        public String valueToString(Object v) {
            DecimalFormat f = new DecimalFormat("0.##"); // sem milhares, para se poder continuar a escrever
            return v instanceof Number ? f.format(v) : "";
        }
    }
}
