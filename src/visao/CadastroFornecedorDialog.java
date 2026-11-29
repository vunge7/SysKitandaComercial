package visao;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableRowSorter;
import util.BDConexao;
import util.ui.Mensagem;
import visao.design.BotaoModerno;
import visao.design.Cabecalho;
import visao.design.CampoPesquisa;
import visao.design.Cartao;
import visao.design.ComboModerno;
import visao.design.FundoJanela;
import visao.design.Rodape;
import visao.design.RolagemModerna;
import visao.design.TabelaModerna;
import visao.design.Tema;
import static visao.design.Formularios.adicionarCampo;
import static visao.design.Formularios.campoTexto;
import static visao.design.Formularios.estiloCombo;
import static visao.design.Formularios.fecharGrade;
import static visao.design.Formularios.rotulo;
import static visao.design.Formularios.rotuloObrigatorio;
import static visao.design.Formularios.transparente;

/**
 * Cadastro de fornecedores (novo e alterar), aberto a partir das Compras.
 * À esquerda a lista com pesquisa (um clique carrega o fornecedor para
 * alterar); à direita a ficha. Devolve o nome do fornecedor gravado para a
 * Compra o seleccionar.
 */
public class CadastroFornecedorDialog extends JDialog {

    private final Modelo modelo = new Modelo();
    private final TabelaModerna tabela = new TabelaModerna(modelo);
    private final TableRowSorter<Modelo> ordenador = new TableRowSorter<>(modelo);
    private final CampoPesquisa pesquisa = new CampoPesquisa("Pesquisar fornecedor (nome, NIF ou telefone)");

    private final JTextField txtNome = campoTexto(Tema.CAMPO);
    private final JTextField txtNif = campoTexto(Tema.CAMPO);
    private final JTextField txtTelefone = campoTexto(Tema.CAMPO);
    private final JTextField txtEmail = campoTexto(Tema.CAMPO);
    private final JTextField txtEndereco = campoTexto(Tema.CAMPO);
    private final JTextField txtSite = campoTexto(Tema.CAMPO);
    private final ComboModerno<String> cmbRegime = new ComboModerno<>();
    private final JLabel lbModo = new JLabel();
    private final BotaoModerno btSalvar = new BotaoModerno("Salvar", Tema.SUCESSO, false);

    private int codigoEmEdicao = 0; // 0 = fornecedor novo
    private String gravado;

    /** Abre o cadastro; devolve o nome do fornecedor gravado (ou null se nada foi gravado). */
    public static String abrir(Window dono, String fornecedorActual) {
        CadastroFornecedorDialog d = new CadastroFornecedorDialog(dono);
        d.seleccionar(fornecedorActual);
        d.setVisible(true);
        return d.gravado;
    }

    public CadastroFornecedorDialog(Window dono) {
        super(dono, "Fornecedores", ModalityType.APPLICATION_MODAL);
        montar();
        carregar();
        novo();
    }

    // ------------------------------------------------------------------
    private void montar() {
        FundoJanela raiz = new FundoJanela();
        raiz.add(new Cabecalho("F", "Fornecedores", "Cadastrar um fornecedor novo ou alterar os dados de um existente"), BorderLayout.NORTH);

        // lista
        tabela.setRowSorter(ordenador);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(220);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(110);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(110);
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int v = tabela.getSelectedRow();
                if (v >= 0) {
                    mostrar(modelo.linhas.get(tabela.convertRowIndexToModel(v)));
                }
            }
        });
        pesquisa.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                filtrar();
            }

            public void removeUpdate(DocumentEvent e) {
                filtrar();
            }

            public void changedUpdate(DocumentEvent e) {
            }
        });
        Cartao lista = new Cartao("Fornecedores registados", "clique num para alterar", Tema.PRIMARIA);
        lista.setLayout(new BorderLayout(0, 10));
        pesquisa.setPreferredSize(new Dimension(300, Tema.ALTURA_CAMPO + 4));
        JPanel topoLista = transparente(new BorderLayout());
        topoLista.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        topoLista.add(pesquisa, BorderLayout.CENTER);
        lista.add(topoLista, BorderLayout.NORTH);
        lista.add(new RolagemModerna(tabela), BorderLayout.CENTER);

        // ficha
        Cartao ficha = new Cartao("Ficha do fornecedor", "novo ou alterar", Tema.SUCESSO);
        ficha.setLayout(new GridBagLayout());
        estiloCombo(cmbRegime);
        cmbRegime.setModel(new DefaultComboBoxModel<>(regimes()));
        lbModo.setFont(Tema.ROTULO_FONTE);
        lbModo.setForeground(Tema.SUCESSO_TEXTO);
        JPanel modo = transparente(new BorderLayout());
        modo.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        modo.add(lbModo, BorderLayout.WEST);
        ficha.add(modo, visao.design.Formularios.gbc(0, 0, 2, 1, 1, 0, java.awt.GridBagConstraints.HORIZONTAL, new java.awt.Insets(0, 0, 0, 0)));
        adicionarCampo(ficha, 0, 1, 2, rotuloObrigatorio("Nome"), txtNome);
        adicionarCampo(ficha, 0, 2, 1, rotulo("NIF"), txtNif);
        adicionarCampo(ficha, 1, 2, 1, rotulo("Telefone"), txtTelefone);
        adicionarCampo(ficha, 0, 3, 1, rotulo("E-mail"), txtEmail);
        adicionarCampo(ficha, 1, 3, 1, rotulo("Site"), txtSite);
        adicionarCampo(ficha, 0, 4, 2, rotulo("Endereço"), txtEndereco);
        adicionarCampo(ficha, 0, 5, 2, rotulo("Regime do IVA"), cmbRegime);
        fecharGrade(ficha, 12, 2);

        JPanel corpo = transparente(new java.awt.GridLayout(1, 2, Tema.ESPACO, 0));
        corpo.setBorder(BorderFactory.createEmptyBorder(Tema.ESPACO, Tema.ESPACO * 2, Tema.ESPACO, Tema.ESPACO * 2));
        corpo.add(lista);
        corpo.add(ficha);
        raiz.add(corpo, BorderLayout.CENTER);

        BotaoModerno btNovo = new BotaoModerno("Novo", Tema.PRIMARIA, true);
        BotaoModerno btFechar = new BotaoModerno("Fechar", Tema.NEUTRA, false);
        btNovo.addActionListener(e -> novo());
        btSalvar.addActionListener(e -> salvar());
        btFechar.addActionListener(e -> dispose());
        JPanel esquerda = transparente(new FlowLayout(FlowLayout.LEFT, 10, 0));
        esquerda.add(btNovo);
        JPanel direita = transparente(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        direita.add(btSalvar);
        direita.add(btFechar);
        raiz.add(new Rodape(esquerda, direita, 700), BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().setDefaultButton(btSalvar);
        setContentPane(raiz);
        Rectangle ecra = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1100, ecra.width - 60), Math.min(680, ecra.height - 60));
        setMinimumSize(new Dimension(Math.min(760, ecra.width), Math.min(520, ecra.height)));
        setLocationRelativeTo(getOwner());
    }

    // ------------------------------------------------------------------
    static final class Fornecedor {

        int codigo, regime;
        String nome, nif, telefone, email, endereco, site;
    }

    private void carregar() {
        List<Fornecedor> l = new ArrayList<>();
        try (Connection c = BDConexao.novaLigacao();
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("SELECT codigo, nome, nif, telefone, email, endereco, site, fk_regime FROM tb_fornecedor ORDER BY nome")) {
            while (rs.next()) {
                Fornecedor f = new Fornecedor();
                f.codigo = rs.getInt(1);
                f.nome = nulo(rs.getString(2));
                f.nif = nulo(rs.getString(3));
                f.telefone = nulo(rs.getString(4));
                f.email = nulo(rs.getString(5));
                f.endereco = nulo(rs.getString(6));
                f.site = nulo(rs.getString(7));
                f.regime = rs.getInt(8);
                l.add(f);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.showMessageDialog(this, "Não foi possível ler os fornecedores: " + e.getMessage(), "Fornecedores",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        modelo.linhas = l;
        modelo.fireTableDataChanged();
        filtrar();
    }

    private static String nulo(String s) {
        return s == null || "null".equalsIgnoreCase(s.trim()) ? "" : s.trim(); // registos antigos gravaram o texto "null"
    }

    private String[] regimes() {
        List<String> l = new ArrayList<>();
        try (Connection c = BDConexao.novaLigacao();
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("SELECT designacao FROM regime ORDER BY pk_regime")) {
            while (rs.next()) {
                l.add(rs.getString(1));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return l.toArray(new String[0]);
    }

    private int idRegime() {
        try (Connection c = BDConexao.novaLigacao();
                PreparedStatement ps = c.prepareStatement("SELECT pk_regime FROM regime WHERE designacao = ?")) {
            ps.setString(1, String.valueOf(cmbRegime.getSelectedItem()));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 1;
            }
        } catch (Exception e) {
            return 1;
        }
    }

    private void filtrar() {
        final String t = pesquisa.getText().trim().toLowerCase(Locale.ROOT);
        ordenador.setRowFilter(new javax.swing.RowFilter<Modelo, Integer>() {
            @Override
            public boolean include(Entry<? extends Modelo, ? extends Integer> e) {
                if (t.isEmpty()) {
                    return true;
                }
                Fornecedor f = modelo.linhas.get(e.getIdentifier());
                return f.nome.toLowerCase(Locale.ROOT).contains(t) || f.nif.toLowerCase(Locale.ROOT).contains(t)
                        || f.telefone.toLowerCase(Locale.ROOT).contains(t);
            }
        });
    }

    private void seleccionar(String nome) {
        if (nome == null) {
            return;
        }
        for (int i = 0; i < modelo.linhas.size(); i++) {
            if (modelo.linhas.get(i).nome.equalsIgnoreCase(nome.trim())) {
                int v = tabela.convertRowIndexToView(i);
                if (v >= 0) {
                    tabela.setRowSelectionInterval(v, v);
                    tabela.scrollRectToVisible(tabela.getCellRect(v, 0, true));
                }
                return;
            }
        }
    }

    private void novo() {
        codigoEmEdicao = 0;
        for (JTextField t : new JTextField[]{txtNome, txtNif, txtTelefone, txtEmail, txtEndereco, txtSite}) {
            t.setText("");
        }
        if (cmbRegime.getItemCount() > 0) {
            cmbRegime.setSelectedIndex(0);
        }
        tabela.clearSelection();
        lbModo.setText("Novo fornecedor");
        btSalvar.setText("Salvar");
        txtNome.requestFocusInWindow();
    }

    private void mostrar(Fornecedor f) {
        codigoEmEdicao = f.codigo;
        txtNome.setText(f.nome);
        txtNif.setText(f.nif);
        txtTelefone.setText(f.telefone);
        txtEmail.setText(f.email);
        txtEndereco.setText(f.endereco);
        txtSite.setText(f.site);
        for (int i = 0; i < cmbRegime.getItemCount(); i++) {
            if (i + 1 == f.regime) {
                cmbRegime.setSelectedIndex(i);
            }
        }
        lbModo.setText("A alterar: " + f.nome + "  (código " + f.codigo + ")");
        btSalvar.setText("Alterar");
    }

    private void salvar() {
        String nome = txtNome.getText().trim().replaceAll("\\s+", " ");
        String nif = txtNif.getText().trim();
        String email = txtEmail.getText().trim();
        if (nome.isEmpty()) {
            Mensagem.showMessageDialog(this, "Escreva o nome do fornecedor.", "Fornecedores", javax.swing.JOptionPane.WARNING_MESSAGE);
            txtNome.requestFocusInWindow();
            return;
        }
        if (!email.isEmpty() && !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            Mensagem.showMessageDialog(this, "O e-mail não parece válido.", "Fornecedores", javax.swing.JOptionPane.WARNING_MESSAGE);
            txtEmail.requestFocusInWindow();
            return;
        }
        for (Fornecedor f : modelo.linhas) {
            if (f.codigo == codigoEmEdicao) {
                continue;
            }
            if (f.nome.equalsIgnoreCase(nome)) {
                Mensagem.showMessageDialog(this, "Já existe um fornecedor com o nome \"" + f.nome + "\" (código " + f.codigo + ").",
                        "Fornecedores", javax.swing.JOptionPane.WARNING_MESSAGE);
                txtNome.requestFocusInWindow();
                return;
            }
            if (!nif.isEmpty() && nif.equalsIgnoreCase(f.nif)) {
                Mensagem.showMessageDialog(this, "O NIF " + nif + " já pertence ao fornecedor \"" + f.nome + "\".",
                        "Fornecedores", javax.swing.JOptionPane.WARNING_MESSAGE);
                txtNif.requestFocusInWindow();
                return;
            }
        }
        String sql = codigoEmEdicao == 0
                ? "INSERT INTO tb_fornecedor (nome, nif, telefone, email, endereco, site, fk_regime) VALUES (?, ?, ?, ?, ?, ?, ?)"
                : "UPDATE tb_fornecedor SET nome = ?, nif = ?, telefone = ?, email = ?, endereco = ?, site = ?, fk_regime = ? WHERE codigo = ?";
        try (Connection c = BDConexao.novaLigacao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nome);
            ps.setString(2, nif);
            ps.setString(3, txtTelefone.getText().trim());
            ps.setString(4, email);
            ps.setString(5, txtEndereco.getText().trim());
            ps.setString(6, txtSite.getText().trim());
            ps.setInt(7, idRegime());
            if (codigoEmEdicao != 0) {
                ps.setInt(8, codigoEmEdicao);
            }
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.showMessageDialog(this, "Não foi possível gravar o fornecedor: " + e.getMessage(), "Fornecedores",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        boolean eraNovo = codigoEmEdicao == 0;
        gravado = nome;
        carregar();
        seleccionar(nome);
        for (Fornecedor f : modelo.linhas) {
            if (f.nome.equalsIgnoreCase(nome)) {
                mostrar(f);
            }
        }
        Mensagem.showMessageDialog(this, eraNovo ? "Fornecedor cadastrado com sucesso!" : "Fornecedor alterado com sucesso!");
    }

    // ------------------------------------------------------------------
    private static final class Modelo extends AbstractTableModel {

        private static final String[] COLUNAS = {"Nome", "NIF", "Telefone"};
        List<Fornecedor> linhas = new ArrayList<>();

        public int getRowCount() {
            return linhas.size();
        }

        public int getColumnCount() {
            return COLUNAS.length;
        }

        @Override
        public String getColumnName(int c) {
            return COLUNAS[c];
        }

        public Object getValueAt(int r, int c) {
            Fornecedor f = linhas.get(r);
            return c == 0 ? f.nome : c == 1 ? f.nif : f.telefone;
        }
    }
}
