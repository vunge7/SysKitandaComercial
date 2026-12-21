package comercial.descontos;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.RowFilter;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import util.BDConexao;
import util.ui.ComponentesWeb;
import util.ui.EstiloUI;
import util.ui.FormularioWeb;

/**
 * Descontos por quantidade em massa: num clique, todos os clientes e todos os
 * serviços/produtos (ou só os escolhidos) com "X % a partir de N peças".
 * Aplicado na Recolha (ver {@link DescontosQuantidade}). Aberto do menu
 * Sistema, ao lado de "Percentagem de Desconto" e com a mesma permissão.
 * 2026-12-06.
 */
public class DescontosQuantidadeVisao extends JDialog {

    /** Texto do item de menu (PermissoesMenu liga-o à permissão "Percentagem de Desconto"). */
    public static final String TEXTO_MENU = "Descontos por Quantidade";
    private static final Color LARANJA_ESCURO = new Color(194, 65, 12);

    private final int idUsuario;

    // ---- regras gravadas
    private final DefaultTableModel mRegras = semEdicao(new Object[]{"Regra", "Clientes", "Serviços", "Mínimo", "%", "Estado"});
    private final JTable tRegras = new JTable(mRegras);
    private final List<DescontosQuantidade.Regra> regras = new ArrayList<>();
    private final JButton btActivar = new JButton("Desactivar");
    private final JButton btEliminar = new JButton("Eliminar");

    // ---- regra em edição
    private DescontosQuantidade.Regra emEdicao;
    private final JLabel lbModo = new JLabel();
    private final JTextField txtDesignacao = new JTextField();
    private final JSpinner spPecas = new JSpinner(new SpinnerNumberModel(10, 1, 100000, 1));
    private final JSpinner spPercentagem = new JSpinner(new SpinnerNumberModel(10.0, 0.5, 100.0, 0.5));
    private final JLabel lbExemplo = new JLabel(" ");

    private final Seleccao clientes = new Seleccao("Clientes", "Todos os clientes", "Escolher clientes",
            new Object[]{"", "Nome", "Telefone", "NIF"}, new int[]{34, 260, 110, 110}, ComponentesWeb.AZUL_VIVO);
    private final Seleccao produtos = new Seleccao("Serviços e produtos", "Todos os serviços e produtos", "Escolher serviços",
            new Object[]{"", "Designação", "Categoria"}, new int[]{34, 280, 160}, ComponentesWeb.ROXO);
    private final JComboBox<String> cmbCategoria = new JComboBox<>();

    private boolean alterado;
    private boolean aCarregar;

    // =====================================================================
    // MENU
    // =====================================================================
    /**
     * Acrescenta "Descontos por Quantidade" logo a seguir a "Percentagem de
     * Desconto" (mesmo menu, mesmo estado activo/inactivo que ele).
     */
    public static void adicionarAoMenu(JMenu menu, JMenuItem percentagemDesconto, Window dono, int idUsuario) {
        if (menu == null) {
            return;
        }
        JMenuItem item = new JMenuItem(TEXTO_MENU);
        item.addActionListener(e -> abrir(dono, idUsuario));
        int pos = -1;
        for (int i = 0; i < menu.getMenuComponentCount(); i++) {
            if (menu.getMenuComponent(i) == percentagemDesconto) {
                pos = i + 1;
            }
        }
        if (pos < 0) {
            menu.add(item);
        } else {
            menu.insert(item, pos);
        }
        if (percentagemDesconto != null) {
            item.setEnabled(percentagemDesconto.isEnabled());
            percentagemDesconto.addPropertyChangeListener("enabled", e -> item.setEnabled(percentagemDesconto.isEnabled()));
        }
    }

    public static void abrir(Window dono, int idUsuario) {
        DescontosQuantidade.garantir();
        new DescontosQuantidadeVisao(dono, idUsuario).setVisible(true);
    }

    private DescontosQuantidadeVisao(Window dono, int idUsuario) {
        super(dono, ModalityType.APPLICATION_MODAL);
        this.idUsuario = idUsuario;
        setTitle("Descontos por quantidade");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                fechar();
            }
        });
        montar();
        carregarListas();
        carregarRegras(0);
        novaRegra();
        FormularioWeb.ajustar(this, 1280, 820, 900, 560);
    }

    // =====================================================================
    // ECRÃ
    // =====================================================================
    private void montar() {
        // ---- regras gravadas (coluna esquerda)
        EstiloUI.estilizarTabela(tRegras, true);
        tRegras.setRowHeight(30);
        int[] larguras = {150, 62, 62, 70, 48, 58};
        for (int i = 0; i < larguras.length; i++) {
            tRegras.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
        DefaultTableCellRenderer alinharDireita = new DefaultTableCellRenderer();
        alinharDireita.setHorizontalAlignment(SwingConstants.RIGHT);
        tRegras.getColumnModel().getColumn(3).setCellRenderer(alinharDireita);
        tRegras.getColumnModel().getColumn(4).setCellRenderer(new RendererDesconto());
        tRegras.getColumnModel().getColumn(5).setCellRenderer(new RendererEstado());
        tRegras.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !aCarregar) {
                abrirSeleccionada();
            }
        });
        JScrollPane rolRegras = new JScrollPane(tRegras);
        rolRegras.setBorder(BorderFactory.createLineBorder(ComponentesWeb.LINHA));
        rolRegras.getViewport().setBackground(Color.WHITE);
        rolRegras.setPreferredSize(new Dimension(380, 300));
        JButton btNova = new JButton("Nova regra");
        ComponentesWeb.botao(btNova, ComponentesWeb.Variante.PRIMARIO, null, "Começar uma regra nova");
        ComponentesWeb.botao(btActivar, ComponentesWeb.Variante.SECUNDARIO, null, "Suspende ou volta a aplicar a regra seleccionada");
        ComponentesWeb.botao(btEliminar, ComponentesWeb.Variante.PERIGO, null, "Apaga a regra seleccionada");
        btNova.addActionListener(e -> {
            if (podeSair("começar uma regra nova")) {
                tRegras.clearSelection();
                novaRegra();
            }
        });
        btActivar.addActionListener(e -> activarSeleccionada());
        btEliminar.addActionListener(e -> eliminarSeleccionada());
        JPanel botoesRegras = ComponentesWeb.transparente(new EstiloUI.WrapLayout(FlowLayout.LEFT, 6, 0));
        botoesRegras.add(btNova);
        botoesRegras.add(btActivar);
        botoesRegras.add(btEliminar);
        JPanel corpoRegras = ComponentesWeb.transparente(new BorderLayout(0, 8));
        corpoRegras.add(rolRegras, BorderLayout.CENTER);
        corpoRegras.add(FormularioWeb.pilha(6, botoesRegras,
                FormularioWeb.dica("<html>As regras <b>inactivas</b> ficam guardadas mas não se aplicam.</html>")), BorderLayout.SOUTH);
        ComponentesWeb.Cartao cartaoRegras = FormularioWeb.cartao("Regras gravadas", ComponentesWeb.VERDE, corpoRegras);

        // ---- regra em edição
        FormularioWeb.campoTexto(txtDesignacao);
        FormularioWeb.spinner(spPecas);
        FormularioWeb.spinner(spPercentagem);
        txtDesignacao.setToolTipText("Opcional: sem nome, a regra fica \"10 % a partir de 12 peças\"");
        lbModo.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(12f));
        javax.swing.event.ChangeListener mudou = e -> {
            marcarAlterado();
            exemplo();
        };
        spPecas.addChangeListener(mudou);
        spPercentagem.addChangeListener(mudou);
        txtDesignacao.getDocument().addDocumentListener(new Ouvinte(this::marcarAlterado));
        lbExemplo.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(12.5f));
        lbExemplo.setForeground(LARANJA_ESCURO);
        JPanel valores = FormularioWeb.grelha(170, 3,
                ComponentesWeb.campo("A partir de (total de peças da recolha)", spPecas),
                ComponentesWeb.campo("Desconto (%)", spPercentagem),
                ComponentesWeb.campo("Nome da regra (opcional)", txtDesignacao));
        ComponentesWeb.CaixaSuave caixaExemplo = new ComponentesWeb.CaixaSuave(new BorderLayout(), new Color(255, 247, 237), new Color(253, 186, 116));
        caixaExemplo.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        caixaExemplo.add(lbExemplo, BorderLayout.CENTER);
        ComponentesWeb.Cartao cartaoRegra = FormularioWeb.cartao("Desconto", ComponentesWeb.LARANJA,
                FormularioWeb.pilha(8, valores, caixaExemplo));
        cartaoRegra.adicionarAccao(lbModo);

        // categorias no cartão dos serviços
        FormularioWeb.combo(cmbCategoria);
        cmbCategoria.addActionListener(e -> produtos.filtrar());
        produtos.extraFiltro = cmbCategoria;

        JPanel seleccoes = FormularioWeb.grelha(380, 2, clientes.cartao, produtos.cartao);
        JPanel direita = FormularioWeb.pilha(10, cartaoRegra, seleccoes);

        JPanel colunas = ComponentesWeb.transparente(new ComponentesWeb.ColunasResponsivas(
                new double[]{0.30, 0.70}, new int[]{320, 600}, 10));
        colunas.add(cartaoRegras);
        colunas.add(direita);

        JButton btGravar = new JButton("Gravar regra");
        JButton btFechar = new JButton("Fechar");
        FormularioWeb.botaoSalvar(btGravar, "Grava a regra (Ctrl+S)");
        FormularioWeb.botaoSair(btFechar, "Fechar (Esc)");
        btGravar.addActionListener(e -> gravar());
        btFechar.addActionListener(e -> fechar());
        JLabel dica = FormularioWeb.dica("<html>Na <b>Recolha</b>: conta o total de peças (as taxas Urgente/Expresso não contam) "
                + "e, em cada serviço, vale o <b>maior</b> desconto (esta regra, o desconto específico do cliente ou o da ficha).</html>");
        FormularioWeb.montar(this, FormularioWeb.cabecalho("Descontos por quantidade",
                "Todos os clientes e todos os serviços num clique — ou só os que escolher", null),
                colunas, FormularioWeb.barraAccoes(dica, btFechar, btGravar), "Descontos por quantidade");
        getRootPane().registerKeyboardAction(e -> fechar(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> gravar(), KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    // =====================================================================
    // DADOS
    // =====================================================================
    private void carregarListas() {
        TreeSet<String> categorias = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        try (Connection cn = BDConexao.novaLigacao(); Statement st = cn.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT codigo, nome, COALESCE(telefone, ''), COALESCE(nif, '') FROM tb_cliente ORDER BY nome")) {
                while (rs.next()) {
                    clientes.modelo.addRow(new Object[]{false, rs.getString(2), rs.getString(3), rs.getString(4)});
                    clientes.ids.add(rs.getInt(1));
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT p.codigo, p.designacao, COALESCE(t.designacao, '') FROM tb_produto p"
                    + " LEFT JOIN tb_tipo_produto t ON t.codigo = p.cod_Tipo_Produto"
                    + " WHERE COALESCE(p.status, '') <> '" + util.ProdutoEstado.DESACTIVO + "' ORDER BY p.designacao")) {
                while (rs.next()) {
                    if (comercial.lavandaria.TaxasLavandaria.eTaxa(rs.getString(2))) {
                        continue; // as taxas Urgente / Expresso nunca levam desconto
                    }
                    produtos.modelo.addRow(new Object[]{false, rs.getString(2), rs.getString(3)});
                    produtos.ids.add(rs.getInt(1));
                    if (!rs.getString(3).trim().isEmpty()) {
                        categorias.add(rs.getString(3).trim());
                    }
                }
            }
        } catch (SQLException e) {
            util.ui.Mensagem.erro(this, "Erro ao ler clientes e serviços: " + e.getMessage());
        }
        List<String> cats = new ArrayList<>();
        cats.add("Todas as categorias");
        cats.addAll(categorias);
        cmbCategoria.setModel(new javax.swing.DefaultComboBoxModel<>(cats.toArray(new String[0])));
        clientes.contar();
        produtos.contar();
    }

    private void carregarRegras(int seleccionar) {
        aCarregar = true;
        try (Connection cn = BDConexao.novaLigacao()) {
            regras.clear();
            regras.addAll(DescontosQuantidade.listar(cn));
        } catch (SQLException e) {
            util.ui.Mensagem.erro(this, "Erro ao ler as regras: " + e.getMessage());
        }
        mRegras.setRowCount(0);
        int linha = -1;
        for (DescontosQuantidade.Regra r : regras) {
            if (r.id == seleccionar) {
                linha = mRegras.getRowCount();
            }
            mRegras.addRow(new Object[]{nome(r),
                r.todosClientes ? "Todos" : r.clientes.size() + (r.clientes.size() == 1 ? " cliente" : " clientes"),
                r.todosProdutos ? "Todos" : r.produtos.size() + (r.produtos.size() == 1 ? " serviço" : " serviços"),
                DescontosQuantidade.numero(r.quantidadeMinima) + (r.quantidadeMinima == 1 ? " peça" : " peças"),
                DescontosQuantidade.numero(r.percentagem) + " %", r.activo ? "Activa" : "Inactiva"});
        }
        if (linha >= 0) {
            tRegras.setRowSelectionInterval(linha, linha);
        }
        aCarregar = false;
        actualizarBotoesRegras();
    }

    private static String nome(DescontosQuantidade.Regra r) {
        return r.designacao == null || r.designacao.trim().isEmpty() ? DescontosQuantidade.resumo(r) : r.designacao.trim();
    }

    // =====================================================================
    // EDITAR
    // =====================================================================
    private void novaRegra() {
        emEdicao = new DescontosQuantidade.Regra();
        emEdicao.quantidadeMinima = 1; // por omissão: qualquer recolha (subir para "a partir de N peças")
        mostrar(emEdicao);
    }

    private void abrirSeleccionada() {
        int v = tRegras.getSelectedRow();
        actualizarBotoesRegras();
        if (v < 0) {
            return;
        }
        DescontosQuantidade.Regra r = regras.get(tRegras.convertRowIndexToModel(v));
        if (emEdicao != null && r.id == emEdicao.id) {
            return;
        }
        if (!podeSair("abrir outra regra")) {
            aCarregar = true;
            tRegras.clearSelection();
            aCarregar = false;
            return;
        }
        emEdicao = r;
        mostrar(r);
    }

    private void mostrar(DescontosQuantidade.Regra r) {
        aCarregar = true;
        txtDesignacao.setText(r.designacao == null ? "" : r.designacao);
        spPecas.setValue((int) Math.max(1, Math.round(r.quantidadeMinima)));
        spPercentagem.setValue(r.id == 0 ? 10.0 : Math.max(0.5, Math.min(100, r.percentagem)));
        clientes.mostrar(r.todosClientes, r.clientes);
        produtos.mostrar(r.todosProdutos, r.produtos);
        aCarregar = false;
        alterado = false;
        actualizarModo();
        exemplo();
    }

    private void marcarAlterado() {
        if (!aCarregar) {
            alterado = true;
            actualizarModo();
        }
    }

    private void actualizarModo() {
        boolean nova = emEdicao == null || emEdicao.id == 0;
        lbModo.setText((nova ? "Nova regra" : "A alterar: " + nome(emEdicao)) + (alterado ? "  ·  por gravar" : ""));
        lbModo.setForeground(alterado ? LARANJA_ESCURO : ComponentesWeb.TEXTO_SUAVE);
    }

    private void exemplo() {
        int pecas = ((Number) spPecas.getValue()).intValue();
        double pct = ((Number) spPercentagem.getValue()).doubleValue();
        double total = pecas * 1000.0;
        if (pecas <= 1) {
            lbExemplo.setText("<html>Aplica-se a <b>qualquer recolha</b>: " + DescontosQuantidade.numero(pct)
                    + " % de desconto (ex.: 1 peça de 1.000 Kz → desconto de " + kitanda.util.CfMethods.formatarComoMoeda(1000 * pct / 100)
                    + "). Para exigir um mínimo de peças, aumente \"A partir de\".</html>");
            return;
        }
        lbExemplo.setText("<html>Ex.: uma recolha com <b>" + pecas + (pecas == 1 ? " peça" : " peças") + "</b> de 1.000 Kz = "
                + kitanda.util.CfMethods.formatarComoMoeda(total) + " → desconto de <b>"
                + kitanda.util.CfMethods.formatarComoMoeda(total * pct / 100) + "</b> (" + DescontosQuantidade.numero(pct)
                + " %). Com " + (pecas - 1) + (pecas - 1 == 1 ? " peça" : " peças") + " não há desconto.</html>");
    }

    private void actualizarBotoesRegras() {
        int v = tRegras.getSelectedRow();
        btActivar.setEnabled(v >= 0);
        btEliminar.setEnabled(v >= 0);
        if (v >= 0) {
            btActivar.setText(regras.get(tRegras.convertRowIndexToModel(v)).activo ? "Desactivar" : "Activar");
        }
    }

    private boolean podeSair(String accao) {
        if (!alterado) {
            return true;
        }
        int op = util.ui.Mensagem.showConfirmDialog(this, "A regra em edição tem alterações por gravar.\n\nGravar antes de " + accao + "?",
                "Descontos por quantidade", JOptionPane.YES_NO_CANCEL_OPTION);
        if (op == JOptionPane.YES_OPTION) {
            return gravar();
        }
        return op == JOptionPane.NO_OPTION;
    }

    // =====================================================================
    // GRAVAR
    // =====================================================================
    private boolean gravar() {
        DescontosQuantidade.Regra r = new DescontosQuantidade.Regra();
        r.id = emEdicao == null ? 0 : emEdicao.id;
        r.activo = emEdicao == null || emEdicao.activo;
        r.designacao = txtDesignacao.getText().trim();
        r.quantidadeMinima = ((Number) spPecas.getValue()).intValue();
        r.percentagem = ((Number) spPercentagem.getValue()).doubleValue();
        r.todosClientes = clientes.todos();
        r.todosProdutos = produtos.todos();
        r.clientes.addAll(clientes.marcados());
        r.produtos.addAll(produtos.marcados());

        if (r.percentagem <= 0 || r.percentagem > 100) {
            util.ui.Mensagem.aviso(this, "O desconto tem de estar entre 0,5 % e 100 %.");
            return false;
        }
        if (!r.todosClientes && r.clientes.isEmpty()) {
            util.ui.Mensagem.aviso(this, "Marque pelo menos um cliente, ou escolha \"Todos os clientes\".");
            return false;
        }
        if (!r.todosProdutos && r.produtos.isEmpty()) {
            util.ui.Mensagem.aviso(this, "Marque pelo menos um serviço, ou escolha \"Todos os serviços e produtos\".");
            return false;
        }
        if (r.percentagem >= 50) {
            int op = util.ui.Mensagem.showConfirmDialog(this, "Desconto de " + DescontosQuantidade.numero(r.percentagem)
                    + " % — é mesmo isso?\n\n" + alcance(r) + ".", "Confirmar desconto", JOptionPane.YES_NO_OPTION);
            if (op != JOptionPane.YES_OPTION) {
                return false;
            }
        }
        try (Connection cn = BDConexao.novaLigacao()) {
            DescontosQuantidade.gravar(cn, r, idUsuario);
        } catch (SQLException e) {
            util.ui.Mensagem.erro(this, "Não foi possível gravar a regra: " + e.getMessage());
            return false;
        }
        registar("GRAVAR", r.id, "Gravou \"" + nome(r) + "\": " + DescontosQuantidade.resumo(r) + " (" + alcance(r) + ")");
        alterado = false;
        emEdicao = r;
        carregarRegras(r.id);
        actualizarModo();
        util.ui.Mensagem.sucesso(this, "Regra gravada.\n\n" + DescontosQuantidade.resumo(r) + "\n" + alcance(r) + ".");
        return true;
    }

    private static void registar(String accao, int id, String descricao) {
        try {
            util.LogActividadeUtil.registar("Descontos por quantidade", accao, "tb_desconto_regra", id, descricao);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String alcance(DescontosQuantidade.Regra r) {
        return (r.todosClientes ? "Todos os clientes" : r.clientes.size() + (r.clientes.size() == 1 ? " cliente" : " clientes"))
                + ", " + (r.todosProdutos ? "todos os serviços e produtos" : r.produtos.size() + (r.produtos.size() == 1 ? " serviço" : " serviços"));
    }

    private void activarSeleccionada() {
        int v = tRegras.getSelectedRow();
        if (v < 0) {
            return;
        }
        DescontosQuantidade.Regra r = regras.get(tRegras.convertRowIndexToModel(v));
        try (Connection cn = BDConexao.novaLigacao()) {
            DescontosQuantidade.activar(cn, r.id, !r.activo);
        } catch (SQLException e) {
            util.ui.Mensagem.erro(this, "Erro: " + e.getMessage());
            return;
        }
        registar(r.activo ? "DESACTIVAR" : "ACTIVAR", r.id, (r.activo ? "Desactivou" : "Activou") + " \"" + nome(r) + "\"");
        if (emEdicao != null && emEdicao.id == r.id) {
            emEdicao.activo = !r.activo;
        }
        carregarRegras(r.id);
    }

    private void eliminarSeleccionada() {
        int v = tRegras.getSelectedRow();
        if (v < 0) {
            return;
        }
        DescontosQuantidade.Regra r = regras.get(tRegras.convertRowIndexToModel(v));
        int op = util.ui.Mensagem.showConfirmDialog(this, "Eliminar a regra \"" + nome(r) + "\"?\n\n"
                + "As recolhas já facturadas não mudam.", "Eliminar regra", JOptionPane.YES_NO_OPTION);
        if (op != JOptionPane.YES_OPTION) {
            return;
        }
        try (Connection cn = BDConexao.novaLigacao()) {
            DescontosQuantidade.eliminar(cn, r.id);
        } catch (SQLException e) {
            util.ui.Mensagem.erro(this, "Erro ao eliminar: " + e.getMessage());
            return;
        }
        registar("ELIMINAR", r.id, "Eliminou \"" + nome(r) + "\"");
        if (emEdicao != null && emEdicao.id == r.id) {
            alterado = false;
            novaRegra();
        }
        carregarRegras(0);
    }

    private void fechar() {
        if (podeSair("fechar")) {
            dispose();
        }
    }

    // =====================================================================
    // SELECÇÃO (todos num clique, ou escolher com pesquisa)
    // =====================================================================
    private final class Seleccao {

        final DefaultTableModel modelo;
        final JTable tabela;
        final List<Integer> ids = new ArrayList<>();
        final JToggleButton btTodos, btEscolher;
        final JTextField pesquisa = new JTextField();
        final JLabel contador = new JLabel();
        final ComponentesWeb.Cartao cartao;
        final TableRowSorter<DefaultTableModel> ordenador;
        final JPanel painelEscolha;
        final JLabel aviso = new JLabel();
        JComboBox<String> extraFiltro;

        Seleccao(String titulo, String textoTodos, String textoEscolher, Object[] colunas, int[] larguras, Color cor) {
            modelo = new DefaultTableModel(colunas, 0) {
                @Override
                public Class<?> getColumnClass(int c) {
                    return c == 0 ? Boolean.class : String.class;
                }

                @Override
                public boolean isCellEditable(int l, int c) {
                    return c == 0;
                }
            };
            tabela = new JTable(modelo);
            EstiloUI.estilizarTabela(tabela, true);
            tabela.setRowHeight(28);
            for (int i = 0; i < larguras.length; i++) {
                tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
            }
            tabela.getColumnModel().getColumn(0).setMaxWidth(40);
            ordenador = new TableRowSorter<>(modelo);
            tabela.setRowSorter(ordenador);
            // clicar na linha marca/desmarca (não só na caixa)
            tabela.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    int v = tabela.rowAtPoint(e.getPoint());
                    if (v >= 0 && tabela.columnAtPoint(e.getPoint()) != 0) {
                        int m = tabela.convertRowIndexToModel(v);
                        modelo.setValueAt(!Boolean.TRUE.equals(modelo.getValueAt(m, 0)), m, 0);
                    }
                }
            });
            modelo.addTableModelListener(e -> {
                contar();
                marcarAlterado();
            });

            btTodos = new JToggleButton(textoTodos, true);
            btEscolher = new JToggleButton(textoEscolher);
            ButtonGroup g = new ButtonGroup();
            g.add(btTodos);
            g.add(btEscolher);
            btTodos.addActionListener(e -> {
                modo();
                marcarAlterado();
            });
            btEscolher.addActionListener(e -> {
                modo();
                marcarAlterado();
                pesquisa.requestFocusInWindow();
            });

            FormularioWeb.campoTexto(pesquisa);
            pesquisa.setToolTipText("Escreva parte do nome para filtrar");
            pesquisa.getDocument().addDocumentListener(new Ouvinte(this::filtrar));
            JButton marcarVisiveis = new JButton("Marcar todos os da lista");
            JButton desmarcar = new JButton("Desmarcar todos");
            ComponentesWeb.botao(marcarVisiveis, ComponentesWeb.Variante.SECUNDARIO, null, "Marca os que estão na lista (depois do filtro)");
            ComponentesWeb.botao(desmarcar, ComponentesWeb.Variante.SECUNDARIO, null, "Tira a marca a todos");
            marcarVisiveis.addActionListener(e -> marcarVisiveis(true));
            desmarcar.addActionListener(e -> {
                for (int i = 0; i < modelo.getRowCount(); i++) {
                    modelo.setValueAt(false, i, 0);
                }
            });
            JScrollPane rol = new JScrollPane(tabela);
            rol.setBorder(BorderFactory.createLineBorder(ComponentesWeb.LINHA));
            rol.getViewport().setBackground(Color.WHITE);
            rol.setPreferredSize(new Dimension(360, 190));
            JPanel botoes = ComponentesWeb.transparente(new EstiloUI.WrapLayout(FlowLayout.LEFT, 6, 0));
            botoes.add(marcarVisiveis);
            botoes.add(desmarcar);
            painelEscolha = ComponentesWeb.transparente(new BorderLayout(0, 6));
            painelEscolha.add(ComponentesWeb.campo("Pesquisar", pesquisa), BorderLayout.NORTH);
            painelEscolha.add(rol, BorderLayout.CENTER);
            painelEscolha.add(botoes, BorderLayout.SOUTH);

            aviso.setFont(EstiloUI.FONTE.deriveFont(12.5f));
            aviso.setForeground(ComponentesWeb.TEXTO_SUAVE);
            aviso.setHorizontalAlignment(SwingConstants.CENTER);
            aviso.setBorder(BorderFactory.createEmptyBorder(18, 8, 18, 8));

            contador.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(12f));
            JPanel corpo = ComponentesWeb.transparente(new BorderLayout(0, 8));
            corpo.add(FormularioWeb.pilulas(btTodos, btEscolher), BorderLayout.NORTH);
            corpo.add(painelEscolha, BorderLayout.CENTER);
            this.corpo = corpo;
            cartao = FormularioWeb.cartao(titulo, cor, corpo);
            cartao.adicionarAccao(contador);
        }

        /** Corpo do cartão: no centro fica a lista de escolha ou o aviso "todos". */
        private final JPanel corpo;

        /** Monta o filtro extra (categoria) por cima da pesquisa, quando houver. */
        private boolean filtroMontado;

        void modo() {
            if (extraFiltro != null && !filtroMontado) {
                filtroMontado = true;
                JPanel topo = ComponentesWeb.transparente(new java.awt.GridLayout(1, 2, 8, 0));
                topo.add(ComponentesWeb.campo("Pesquisar", pesquisa));
                topo.add(ComponentesWeb.campo("Categoria", extraFiltro));
                painelEscolha.remove(((BorderLayout) painelEscolha.getLayout()).getLayoutComponent(BorderLayout.NORTH));
                painelEscolha.add(topo, BorderLayout.NORTH);
            }
            boolean escolher = btEscolher.isSelected();
            {
                Component centro = ((BorderLayout) corpo.getLayout()).getLayoutComponent(BorderLayout.CENTER);
                if (centro != null) {
                    corpo.remove(centro);
                }
                if (escolher) {
                    corpo.add(painelEscolha, BorderLayout.CENTER);
                } else {
                    aviso.setText("<html><div style='text-align:center'>A regra vale para <b>" + btTodos.getText().toLowerCase()
                            + "</b>, incluindo os que forem criados depois.<br>Para escolher só alguns, carregue em \""
                            + btEscolher.getText() + "\".</div></html>");
                    corpo.add(aviso, BorderLayout.CENTER);
                }
                corpo.revalidate();
                corpo.repaint();
            }
            contar();
        }

        void mostrar(boolean todos, java.util.Set<Integer> marcados) {
            for (int i = 0; i < modelo.getRowCount(); i++) {
                modelo.setValueAt(!todos && marcados.contains(ids.get(i)), i, 0);
            }
            pesquisa.setText("");
            if (extraFiltro != null && extraFiltro.getItemCount() > 0) {
                extraFiltro.setSelectedIndex(0);
            }
            (todos ? btTodos : btEscolher).setSelected(true);
            modo();
        }

        boolean todos() {
            return btTodos.isSelected();
        }

        List<Integer> marcados() {
            List<Integer> l = new ArrayList<>();
            if (todos()) {
                return l;
            }
            for (int i = 0; i < modelo.getRowCount(); i++) {
                if (Boolean.TRUE.equals(modelo.getValueAt(i, 0))) {
                    l.add(ids.get(i));
                }
            }
            return l;
        }

        void marcarVisiveis(boolean valor) {
            for (int v = 0; v < tabela.getRowCount(); v++) {
                modelo.setValueAt(valor, tabela.convertRowIndexToModel(v), 0);
            }
        }

        void filtrar() {
            final String t = pesquisa.getText().trim().toLowerCase();
            final String cat = extraFiltro == null || extraFiltro.getSelectedIndex() <= 0 ? null : (String) extraFiltro.getSelectedItem();
            ordenador.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
                @Override
                public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> e) {
                    if (cat != null && !cat.equalsIgnoreCase(String.valueOf(e.getValue(2)).trim())) {
                        return false;
                    }
                    if (t.isEmpty()) {
                        return true;
                    }
                    for (int c = 1; c < e.getValueCount(); c++) {
                        if (String.valueOf(e.getValue(c)).toLowerCase().contains(t)) {
                            return true;
                        }
                    }
                    return false;
                }
            });
        }

        void contar() {
            if (todos()) {
                contador.setText("Todos (" + modelo.getRowCount() + ")");
                contador.setForeground(ComponentesWeb.VERDE);
                return;
            }
            int n = 0;
            for (int i = 0; i < modelo.getRowCount(); i++) {
                if (Boolean.TRUE.equals(modelo.getValueAt(i, 0))) {
                    n++;
                }
            }
            contador.setText(n + " de " + modelo.getRowCount() + " marcados");
            contador.setForeground(n == 0 ? ComponentesWeb.VERMELHO : ComponentesWeb.TEXTO);
        }
    }

    // =====================================================================
    // AUXILIARES
    // =====================================================================
    private static DefaultTableModel semEdicao(Object[] colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int l, int c) {
                return false;
            }
        };
    }

    private static final class Ouvinte implements DocumentListener {

        private final Runnable r;

        Ouvinte(Runnable r) {
            this.r = r;
        }

        @Override
        public void insertUpdate(DocumentEvent e) {
            r.run();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            r.run();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            r.run();
        }
    }

    /** Percentagem em laranja e negrito. */
    private static final class RendererDesconto extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int l, int c) {
            super.getTableCellRendererComponent(t, v, sel, foco, l, c);
            setHorizontalAlignment(SwingConstants.RIGHT);
            setFont(EstiloUI.FONTE_NEGRITO.deriveFont(12.5f));
            if (!sel) {
                setForeground(LARANJA_ESCURO);
            }
            return this;
        }
    }

    /** Activa a verde, inactiva a cinzento. */
    private static final class RendererEstado extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int l, int c) {
            super.getTableCellRendererComponent(t, v, sel, foco, l, c);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(EstiloUI.FONTE_NEGRITO.deriveFont(12f));
            if (!sel) {
                setForeground("Activa".equals(v) ? ComponentesWeb.VERDE : ComponentesWeb.CINZA);
            }
            return this;
        }
    }
}
