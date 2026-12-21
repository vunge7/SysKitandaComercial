package util.acerto;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import util.ui.Mensagem;

/**
 * Reajuste BD: o formulário do botão do login (só o utilizador nº 15). Mostra
 * a base de dados instalada (kitanda_db; se for outra, troca-se no campo) e o
 * script (acerto_bd), e "Acertar agora" faz a cópia de segurança e acerta a
 * estrutura para a da última versão.
 */
public final class AcertoBDVisao extends JDialog {

    /** Nome da base de dados instalada nos clientes. */
    public static final String BD_CLIENTE = "kitanda_db";
    public static final String SCRIPT = "acerto_bd";

    private final JTextField txtBD = new JTextField(BD_CLIENTE);
    private final JTextField txtScript = new JTextField(SCRIPT);
    private final JCheckBox ckCopia = new JCheckBox("Fazer cópia de segurança da base antes do acerto (recomendado)", true);
    private final JButton btAcertar = new JButton("Acertar agora");
    private final JButton btFechar = new JButton("Fechar");
    private final JProgressBar barra = new JProgressBar();
    private final JTextArea txtRegisto = new JTextArea();
    private boolean aCorrer;

    public static void abrir(Window dono) {
        AcertoBDVisao f = new AcertoBDVisao(dono);
        f.setVisible(true);
    }

    private AcertoBDVisao(Window dono) {
        super(dono, "Reajuste BD", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (!aCorrer) {
                    dispose();
                }
            }
        });

        JPanel corpo = new JPanel(new BorderLayout(0, 12));
        corpo.setBackground(Color.WHITE);
        corpo.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));

        JLabel titulo = new JLabel("<html><b style='font-size:14pt;color:#1e3a8a'>Reajuste da base de dados</b><br>"
                + "Acerta a base de um cliente com uma versão antiga para a estrutura da última versão: tabelas, campos, ENUM, "
                + "índices, funções, procedimentos e triggers. Só se acrescenta o que falta; os registos ficam como estão "
                + "(só a tb_permissao é completada e os registos órfãos, que apontam para vendas ou outros números que ainda "
                + "não existem, são arquivados em tabelas _orfaos).</html>");
        titulo.setPreferredSize(new Dimension(620, 88));
        corpo.add(titulo, BorderLayout.NORTH);

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 0, 4, 10);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;
        g.gridy = 0;
        campos.add(rotulo("Base de dados:"), g);
        g.gridx = 1;
        g.weightx = 1;
        campos.add(txtBD, g);
        g.gridx = 0;
        g.gridy = 1;
        g.weightx = 0;
        campos.add(rotulo("Script:"), g);
        g.gridx = 1;
        g.weightx = 1;
        campos.add(txtScript, g);
        g.gridx = 1;
        g.gridy = 2;
        ckCopia.setOpaque(false);
        campos.add(ckCopia, g);
        for (JTextField t : new JTextField[]{txtBD, txtScript}) {
            t.setFont(t.getFont().deriveFont(14f));
            t.setPreferredSize(new Dimension(300, 32));
        }

        txtRegisto.setEditable(false);
        txtRegisto.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane rolar = new JScrollPane(txtRegisto);
        rolar.setPreferredSize(new Dimension(620, 280));
        barra.setStringPainted(true);
        barra.setString("");

        JPanel meio = new JPanel(new BorderLayout(0, 8));
        meio.setOpaque(false);
        meio.add(campos, BorderLayout.NORTH);
        meio.add(rolar, BorderLayout.CENTER);
        meio.add(barra, BorderLayout.SOUTH);
        corpo.add(meio, BorderLayout.CENTER);

        util.ui.ComponentesWeb.botao(btAcertar, util.ui.ComponentesWeb.Variante.PRIMARIO, null, "Acertar a base de dados agora");
        util.ui.ComponentesWeb.botao(btFechar, util.ui.ComponentesWeb.Variante.SECUNDARIO, null, "Fechar");
        btAcertar.setPreferredSize(new Dimension(170, 40));
        btFechar.setPreferredSize(new Dimension(110, 40));
        JPanel botoes = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        botoes.setOpaque(false);
        botoes.add(btFechar);
        botoes.add(btAcertar);
        corpo.add(botoes, BorderLayout.SOUTH);

        btAcertar.addActionListener(e -> acertar());
        btFechar.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btAcertar);

        setContentPane(corpo);
        pack();
        setLocationRelativeTo(dono);
    }

    private static JLabel rotulo(String t) {
        JLabel l = new JLabel(t);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 13f));
        return l;
    }

    private void escrever(String linha) {
        txtRegisto.append(linha + "\n");
        txtRegisto.setCaretPosition(txtRegisto.getDocument().getLength());
    }

    private void acertar() {
        final String bd = txtBD.getText().trim();
        final String script = txtScript.getText().trim();
        if (bd.isEmpty() || !bd.matches("[A-Za-z0-9_$]+")) {
            Mensagem.showMessageDialog(this, "Escreva o nome da base de dados (só letras, números e _).", "Reajuste BD",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (script.isEmpty()) {
            Mensagem.showMessageDialog(this, "Escreva o nome do script (por exemplo acerto_bd).", "Reajuste BD",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        final List<AcertoBD.Passo> passos;
        try {
            passos = AcertoBD.partir(AcertoBD.lerScript(script));
            if (!existeBD(bd)) {
                Mensagem.showMessageDialog(this, "A base de dados \"" + bd + "\" não existe neste servidor.\nConfirme o nome no campo.",
                        "Reajuste BD", javax.swing.JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (Exception ex) {
            Mensagem.showMessageDialog(this, ex.getMessage(), "Reajuste BD", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!Mensagem.confirmar(this, Mensagem.Tipo.PERGUNTA, "Acertar a base de dados",
                "Acertar a base \"" + bd + "\" com o script \"" + script + "\"?\n\n"
                + "Os outros computadores devem estar fora do sistema durante o acerto.", "Acertar agora", "Cancelar")) {
            return;
        }
        final boolean copia = ckCopia.isSelected();
        aCorrer = true;
        btAcertar.setEnabled(false);
        btFechar.setEnabled(false);
        txtBD.setEditable(false);
        txtScript.setEditable(false);
        txtRegisto.setText("");
        barra.setValue(0);

        new SwingWorker<AcertoBD.Resultado, String>() {
            private File ficheiroCopia;

            @Override
            protected AcertoBD.Resultado doInBackground() throws Exception {
                if (copia) {
                    publish("A fazer a cópia de segurança de " + bd + "…");
                    ficheiroCopia = AcertoBD.copiaDeSeguranca(bd);
                    publish("   cópia gravada em " + ficheiroCopia.getAbsolutePath());
                }
                publish("A acertar " + bd + " com " + script + " (" + passos.size() + " passos)…");
                try (Connection cn = util.BDConexao.novaLigacaoBD(bd)) {
                    return AcertoBD.correr(cn, passos, new AcertoBD.Registo() {
                        @Override
                        public void linha(String texto) {
                            publish(texto);
                        }

                        @Override
                        public void progresso(int feito, int total) {
                            int p = total == 0 ? 100 : feito * 100 / total;
                            SwingUtilities.invokeLater(() -> {
                                barra.setValue(p);
                                barra.setString(p + "%");
                            });
                        }
                    });
                }
            }

            @Override
            protected void process(List<String> linhas) {
                for (String l : linhas) {
                    escrever(l);
                }
            }

            @Override
            protected void done() {
                aCorrer = false;
                btFechar.setEnabled(true);
                btAcertar.setEnabled(true);
                txtBD.setEditable(true);
                txtScript.setEditable(true);
                try {
                    AcertoBD.Resultado r = get();
                    escrever("");
                    escrever("Concluído: " + r.executados + " alterações, " + r.jaEstavam + " já estavam certas, "
                            + r.avisos.size() + " avisos, " + r.falhas.size() + " falhas.");
                    if (r.falhas.isEmpty()) {
                        Mensagem.showMessageDialog(AcertoBDVisao.this, "Base de dados \"" + bd + "\" acertada com sucesso.\n\n"
                                + r.executados + " alterações feitas" + (r.avisos.isEmpty() ? "." : "; " + r.avisos.size()
                                + " avisos no registo.") + "\n\nFeche o programa e volte a abri-lo: o cliente já pode usar a nova versão.",
                                "Reajuste BD", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        Mensagem.showMessageDialog(AcertoBDVisao.this, "O acerto terminou com " + r.falhas.size()
                                + " falhas (ver o registo).\n" + (ficheiroCopia != null ? "A cópia de segurança está em:\n"
                                + ficheiroCopia.getAbsolutePath() : ""), "Reajuste BD", javax.swing.JOptionPane.WARNING_MESSAGE);
                    }
                } catch (Exception ex) {
                    Throwable c = ex.getCause() != null ? ex.getCause() : ex;
                    escrever("ERRO: " + c.getMessage());
                    Mensagem.showMessageDialog(AcertoBDVisao.this, "O acerto parou:\n" + c.getMessage(), "Reajuste BD",
                            javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private static boolean existeBD(String bd) throws Exception {
        try (Connection cn = util.BDConexao.novaLigacaoBD("information_schema");
                PreparedStatement ps = cn.prepareStatement("SELECT 1 FROM SCHEMATA WHERE SCHEMA_NAME = ?")) {
            ps.setString(1, bd);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // =====================================================================
    // BOTÃO DO LOGIN
    // =====================================================================
    /** Número do utilizador que vê o botão "Reajuste BD" no login. */
    public static final int UTILIZADOR = 15;

    /** O nome de utilizador (userName) do utilizador nº 15, ou null. JDBC simples: serve numa base antiga. */
    public static String nomeDoUtilizador(Connection cn) {
        if (cn == null) {
            return null;
        }
        try (PreparedStatement ps = cn.prepareStatement("SELECT userName FROM tb_usuario WHERE codigo = ?")) {
            ps.setInt(1, UTILIZADOR);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * O nome de utilizador escrito é o do utilizador nº 15? Lê com JDBC simples
     * (numa base antiga o JPA da versão nova pode falhar).
     */
    public static boolean eUtilizadorDoAcerto(Connection cn, String userName) {
        if (cn == null || userName == null || userName.trim().isEmpty()) {
            return false;
        }
        try (PreparedStatement ps = cn.prepareStatement("SELECT 1 FROM tb_usuario WHERE codigo = ? AND userName = ?")) {
            ps.setInt(1, UTILIZADOR);
            ps.setString(2, userName.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            return false;
        }
    }

    /** A senha do utilizador nº 15 (PASSWORD(), igual à encript_pass, que uma base antiga pode não ter). */
    public static boolean senhaCerta(Connection cn, String senha) {
        try (PreparedStatement ps = cn.prepareStatement("SELECT 1 FROM tb_usuario WHERE codigo = ? AND senha = PASSWORD(?)")) {
            ps.setInt(1, UTILIZADOR);
            ps.setString(2, senha);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
