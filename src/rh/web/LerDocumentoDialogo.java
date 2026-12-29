package rh.web;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Window;
import java.awt.datatransfer.DataFlavor;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.TransferHandler;
import javax.swing.table.DefaultTableModel;
import util.ui.ComponentesWeb;
import util.ui.FormularioWeb;

/** Escolher a foto ou o PDF do documento, ler, e conferir antes de passar à ficha. */
final class LerDocumentoDialogo {

    /** Uma linha da conferência. */
    static final class Proposta {

        final String campo, lido, actual;
        final Runnable aplicar;

        Proposta(String campo, String lido, String actual, Runnable aplicar) {
            this.campo = campo;
            this.lido = lido;
            this.actual = actual == null ? "" : actual;
            this.aplicar = aplicar;
        }
    }

    private final JDialog janela;
    private final BiConsumer<LeitorDocumento.Documento, List<File>> aoLer;
    private final JLabel estado = FormularioWeb.dica(" ");
    private final JTextArea texto = UiRH.areaTexto(3);
    private final JButton escolher = UiRH.botao("Escolher foto ou PDF", ComponentesWeb.Variante.PRIMARIO, "Pode escolher a frente e o verso ao mesmo tempo", this::escolher);
    private final JButton usarTexto = UiRH.botao("Ler este texto", ComponentesWeb.Variante.SECUNDARIO, null, this::lerTexto);
    private boolean ocupado;

    static void abrir(Window dono, BiConsumer<LeitorDocumento.Documento, List<File>> aoLer) {
        new LerDocumentoDialogo(dono, aoLer).janela.setVisible(true);
    }

    private LerDocumentoDialogo(Window dono, BiConsumer<LeitorDocumento.Documento, List<File>> aoLer) {
        this.aoLer = aoLer;
        JPanel ficheiro = FormularioWeb.cartao("Foto ou PDF do documento", UiRH.COR_RH, FormularioWeb.pilha(8,
                FormularioWeb.dica("BI: a frente, o verso, ou os dois. Digitalização ou foto nítida. Também pode largar aqui os ficheiros."),
                UiRH.linha(escolher), estado));
        JPanel escrito = FormularioWeb.cartao("Leitor de QR ou linhas do passaporte", ComponentesWeb.AZUL_VIVO, FormularioWeb.pilha(8,
                FormularioWeb.dica("Aponte o leitor ao QR do BI, ou copie as duas linhas do fundo do passaporte (P<AGO...)."),
                UiRH.rolagem(texto), UiRH.linha(usarTexto)));
        janela = UiRH.dialogo(dono, "Ler BI ou Passaporte", ficheiro, escrito, 640, 470,
                UiRH.botao("Leitura por IA", ComponentesWeb.Variante.SECUNDARIO, "Serviço opcional, para documentos que não se consigam ler aqui", this::configurar),
                UiRH.botao("Fechar", ComponentesWeb.Variante.PERIGO, null, this::fechar));
        TransferHandler largar = new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport s) {
                return !ocupado && s.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }

            @Override
            @SuppressWarnings("unchecked")
            public boolean importData(TransferSupport s) {
                try {
                    ler((List<File>) s.getTransferable().getTransferData(DataFlavor.javaFileListFlavor));
                    return true;
                } catch (Exception e) {
                    return false;
                }
            }
        };
        ficheiro.setTransferHandler(largar);
    }

    private void fechar() {
        janela.dispose();
    }

    private void escolher() {
        JFileChooser fc = new JFileChooser();
        fc.setMultiSelectionEnabled(true);
        fc.setAcceptAllFileFilterUsed(false);
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Foto (JPG, PNG) ou PDF", "jpg", "jpeg", "png", "pdf"));
        if (fc.showOpenDialog(janela) == JFileChooser.APPROVE_OPTION) {
            ler(Arrays.asList(fc.getSelectedFiles()));
        }
    }

    private void lerTexto() {
        LeitorDocumento.Documento d;
        try {
            d = LeitorDocumento.interpretar(texto.getText());
        } catch (IllegalArgumentException e) {
            UiRH.aviso(janela, e.getMessage());
            return;
        }
        if (d.vazio()) {
            UiRH.aviso(janela, "Não reconheço este texto como sendo de um BI ou de um passaporte.");
            return;
        }
        entregar(d, Collections.emptyList());
    }

    /** Primeiro o QR, depois as letras da frente, sempre neste computador; só se nada servir é que se propõe a IA. */
    void ler(List<File> fs) {
        for (File f : fs) {
            if (!f.getName().toLowerCase(UiRH.PT).matches(".*\\.(jpe?g|png|pdf)")) {
                UiRH.aviso(janela, "Escolha fotos (JPG ou PNG) ou PDF.");
                return;
            }
        }
        correr("A ler o documento... alguns segundos.", () -> {
            for (File f : fs) {
                String s = LeitorDocumento.qr(f);
                LeitorDocumento.Documento d = s == null ? null : LeitorDocumento.interpretar(s);
                if (d != null && !d.vazio()) {
                    return d;
                }
            }
            for (File f : fs) {
                LeitorDocumento.Documento d = LeitorDocumento.frente(f);
                if (d != null) {
                    return d;
                }
            }
            return null;
        }, d -> {
            if (d != null) {
                entregar(d, fs);
            } else {
                semQr(fs, "Não consegui ler este documento. Digitalize a frente a 300 dpi, ou tire a foto de perto, com boa luz.");
            }
        });
    }

    private void semQr(List<File> fs, String porque) {
        estado.setText(porque);
        estado.setForeground(ComponentesWeb.VERMELHO);
        String[] servico;
        try {
            servico = LeitorDocumento.servico();
        } catch (Exception e) {
            UiRH.erro(janela, e);
            return;
        }
        if (servico[0].isEmpty()) {
            return;
        }
        String servidor = servico[0].replaceAll("^https?://|/.*$", "");
        if (util.ui.Mensagem.showConfirmDialog(janela, porque + "\n\nLer com inteligência artificial?\nA imagem do documento sai deste computador: vai para " + servidor
                + ",\nque a envia a um serviço de IA na internet.", "Leitura por IA", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }
        // com frente e verso escolhidos, a primeira que trouxer dados chega
        correr("A ler o documento... pode demorar um minuto.", () -> {
            Exception ultimo = null;
            for (File f : fs) {
                try {
                    return LeitorDocumento.porIA(f, servico);
                } catch (java.io.IOException e) {
                    ultimo = e;
                }
            }
            throw ultimo;
        }, d -> entregar(d, fs));
    }

    private void entregar(LeitorDocumento.Documento d, List<File> fs) {
        janela.dispose();
        aoLer.accept(d, fs);
    }

    private void correr(String oQue, java.util.concurrent.Callable<LeitorDocumento.Documento> c, java.util.function.Consumer<LeitorDocumento.Documento> fim) {
        ocupado(true);
        estado.setForeground(ComponentesWeb.TEXTO_SUAVE);
        estado.setText(oQue);
        new SwingWorker<LeitorDocumento.Documento, Void>() {
            @Override
            protected LeitorDocumento.Documento doInBackground() throws Exception {
                return c.call();
            }

            @Override
            protected void done() {
                ocupado(false);
                estado.setText(" ");
                if (!janela.isDisplayable()) {
                    return; // desistiu entretanto
                }
                try {
                    fim.accept(get());
                } catch (Exception e) {
                    UiRH.erro(janela, e instanceof java.util.concurrent.ExecutionException ? e.getCause() : e);
                }
            }
        }.execute();
    }

    private void ocupado(boolean b) {
        ocupado = b;
        escolher.setEnabled(!b);
        usarTexto.setEnabled(!b);
        janela.setCursor(Cursor.getPredefinedCursor(b ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    private void configurar() {
        String[] s;
        try {
            s = LeitorDocumento.servico();
        } catch (Exception e) {
            throw UiRH.falha(e);
        }
        JTextField url = new JTextField(s[0]);
        JPasswordField token = new JPasswordField(s[1]);
        FormularioWeb.campoTexto(url, token);
        JPanel p = FormularioWeb.pilha(8, FormularioWeb.dica("<html>O mesmo serviço do SysKitanda Escolar (bi-extractor). Lê a frente do BI.<br>Deixe vazio para nunca enviar documentos para fora.</html>"),
                ComponentesWeb.campo("Endereço (ex.: https://servidor/bi-extractor/api/v1)", url), ComponentesWeb.campo("Token", token));
        p.setPreferredSize(new Dimension(460, 160));
        if (util.ui.Mensagem.showConfirmDialog(janela, p, "Leitura por IA", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        String u = url.getText().trim();
        if (!u.isEmpty() && !u.matches("https?://[^\\s/]+.*")) {
            UiRH.aviso(janela, "O endereço começa por http:// ou https://");
            return;
        }
        try {
            LeitorDocumento.gravarServico(u, new String(token.getPassword()));
        } catch (Exception e) {
            throw UiRH.falha(e);
        }
    }

    // =====================================================================
    // CONFERÊNCIA
    // =====================================================================
    /** Mostra lado a lado o que foi lido e o que está na ficha. guardar = null sem cópia para guardar; devolve se aplicou. */
    static boolean conferir(Window dono, List<Proposta> ps, List<String> avisos, JCheckBox guardar) {
        DefaultTableModel m = new DefaultTableModel(new String[]{"Usar", "Campo", "No documento", "Na ficha"}, 0) {
            @Override
            public Class<?> getColumnClass(int c) {
                return c == 0 ? Boolean.class : String.class;
            }

            @Override
            public boolean isCellEditable(int l, int c) {
                return c == 0;
            }
        };
        for (Proposta p : ps) {
            m.addRow(new Object[]{true, p.campo, p.lido, p.actual});
        }
        JTable t = UiRH.tabela(m, 50, 150, 230, 200);
        t.getColumnModel().getColumn(0).setCellRenderer(t.getDefaultRenderer(Boolean.class));
        t.getColumnModel().getColumn(0).setMaxWidth(60);
        List<java.awt.Component> topo = new ArrayList<>();
        for (String a : avisos) {
            JLabel l = FormularioWeb.dica(a);
            l.setForeground(ComponentesWeb.VERMELHO);
            topo.add(l);
        }
        topo.add(FormularioWeb.dica("Confira com o documento. Tire o visto ao que não quer passar à ficha."));
        if (guardar != null) {
            guardar.setOpaque(false);
            topo.add(guardar);
        }
        boolean[] ok = new boolean[1];
        JDialog[] d = new JDialog[1];
        d[0] = UiRH.dialogo(dono, "Conferir os dados lidos", FormularioWeb.pilha(4, topo.toArray(new javax.swing.JComponent[0])), UiRH.rolagem(t), 680, 470,
                UiRH.botao("Passar à ficha", ComponentesWeb.Variante.SUCESSO, null, () -> {
                    if (t.isEditing()) {
                        t.getCellEditor().stopCellEditing();
                    }
                    for (int i = 0; i < ps.size(); i++) {
                        if (Boolean.TRUE.equals(m.getValueAt(i, 0))) {
                            ps.get(i).aplicar.run();
                        }
                    }
                    ok[0] = true;
                    d[0].dispose();
                }), UiRH.botao("Desistir", ComponentesWeb.Variante.PERIGO, null, () -> d[0].dispose()));
        d[0].setVisible(true);
        return ok[0];
    }
}
