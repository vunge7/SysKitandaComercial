package visao;

import comercial.restaurante.FichaConsumo;
import comercial.restaurante.FichaDados;
import comercial.restaurante.FichaDados.Artigo;
import comercial.restaurante.FichaDados.Ficha;
import comercial.restaurante.FichaDados.Linha;
import comercial.restaurante.UnidadeMedida;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import util.BDConexao;
import util.ui.ComponentesWeb;
import util.ui.EstiloUI;
import util.ui.FormularioWeb;
import util.ui.Mensagem;

/**
 * Fichas técnicas: a receita de cada prato, o custo e a margem por dose. Em cada
 * artigo escolhe-se se é feito na hora (a venda abate os ingredientes) ou em
 * lote (abate-os a Entrada de Pratos). Gravar cria uma versão nova.
 */
public class FichaTecnicaVisao extends JFrame {

    private static FichaTecnicaVisao aberta;

    private final BDConexao conexao;
    private final int usuario;
    private List<Artigo> artigos = new ArrayList<>();
    private Artigo artigo;
    private Ficha ficha = new Ficha();
    private boolean alterada, aCarregar;
    /** Linha que está a ser corrigida; -1 = ingrediente novo. */
    private int emEdicao = -1;

    private final DefaultListModel<Artigo> modeloArtigos = new DefaultListModel<>();
    private final JList<Artigo> lista = new JList<>(modeloArtigos);
    private final JTextField txtPesquisa = new JTextField();
    private final JCheckBox ckComFicha = new JCheckBox("Só artigos com ficha activa");

    private final JLabel lbPrato = new JLabel("Escolha um artigo na lista");
    private final JLabel lbEstado = new JLabel(" ");
    private final JToggleButton btHora = new JToggleButton("Feito na hora");
    private final JToggleButton btLote = new JToggleButton("Produzido em lote");
    private final JLabel lbTipo = FormularioWeb.dica(" ");
    private final JTextField txtRendimento = new JTextField("1");

    private final JTextField txtProcura = new JTextField();
    private final JComboBox<Artigo> cmbIngrediente = new JComboBox<>();
    private final JTextField txtBruto = new JTextField();
    private final JTextField txtLiquido = new JTextField();
    private final JComboBox<UnidadeMedida> cmbUnidade = new JComboBox<>(UnidadeMedida.values());
    private final JTextField txtConteudo = new JTextField();
    private final JLabel lbConteudo = new JLabel("Conteúdo");
    private final JButton btAdicionar = new JButton("Adicionar");
    private final JButton btRemover = new JButton("Remover");

    private final ModeloLinhas modelo = new ModeloLinhas();
    private final JTable tabela = new JTable(modelo);
    private final JLabel lbCusto = valor(), lbDose = valor(), lbVenda = valor(), lbMargem = valor(), lbPeso = valor();

    private final JButton btGravar = new JButton("Gravar ficha");
    private final JButton btDesactivar = new JButton("Desactivar ficha");
    private final JButton btSair = new JButton("Fechar");

    public FichaTecnicaVisao(int cod_usuario, BDConexao conexao) {
        super("Fichas Técnicas");
        this.conexao = conexao;
        this.usuario = cod_usuario;
        aberta = this;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                fechar();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                if (aberta == FichaTecnicaVisao.this) {
                    aberta = null;
                }
            }
        });
        montar();
        lerArtigos();
        mostrar(null);
        FormularioWeb.ajustar(this, 1240, 780, 1000, 660);
    }

    // =====================================================================
    // LAYOUT
    // =====================================================================
    private void montar() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(ComponentesWeb.FUNDO_PAGINA);
        setContentPane(raiz);
        setIconImages(util.ui.MenuWeb.iconesAplicacao());
        raiz.add(FormularioWeb.cabecalho("Fichas Técnicas",
                "Receita, custo e margem de cada prato", null), BorderLayout.NORTH);

        FormularioWeb.campoTexto(txtPesquisa, txtRendimento, txtProcura, txtBruto, txtLiquido, txtConteudo);

        JPanel direita = ComponentesWeb.transparente(new BorderLayout(0, 10));
        direita.add(cartaoPrato(), BorderLayout.NORTH);
        direita.add(cartaoIngredientes(), BorderLayout.CENTER);

        JPanel centro = ComponentesWeb.transparente(new BorderLayout(12, 0));
        centro.setBorder(BorderFactory.createEmptyBorder(12, 14, 8, 14));
        centro.add(cartaoArtigos(), BorderLayout.WEST);
        centro.add(direita, BorderLayout.CENTER);
        raiz.add(centro, BorderLayout.CENTER);

        FormularioWeb.botaoSalvar(btGravar, "Grava uma versão nova; a anterior fica guardada (F2)");
        FormularioWeb.botaoEliminar(btDesactivar, "O artigo deixa de consumir ingredientes; a ficha continua guardada");
        FormularioWeb.botaoSair(btSair, "Fechar (Esc)");
        btGravar.addActionListener(e -> gravar());
        btDesactivar.addActionListener(e -> desactivar());
        btSair.addActionListener(e -> fechar());
        raiz.add(FormularioWeb.barraAccoes(FormularioWeb.dica("Os preços de compra e de venda vêm do cadastro de produtos"),
                btDesactivar, btGravar, btSair), BorderLayout.SOUTH);
        getRootPane().registerKeyboardAction(e -> fechar(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> btGravar.doClick(), KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private JComponent cartaoArtigos() {
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane sp = new JScrollPane(lista);
        sp.setBorder(BorderFactory.createLineBorder(ComponentesWeb.LINHA));
        aoEscrever(txtPesquisa, this::filtrarArtigos);
        ckComFicha.setFont(EstiloUI.FONTE.deriveFont(12.5f));
        ckComFicha.addActionListener(e -> filtrarArtigos());
        lista.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !aCarregar) {
                escolher(lista.getSelectedValue());
            }
        });
        JComponent c = FormularioWeb.cartaoLista("Artigos", txtPesquisa, lista, sp, ckComFicha);
        lista.setCellRenderer(new ComponentesWeb.RendererLista(null) {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                JLabel r = (JLabel) super.getListCellRendererComponent(l, v, i, s, f);
                r.setIcon(new ComponentesWeb.IconeCor(v instanceof Artigo && ((Artigo) v).temFicha
                        ? ComponentesWeb.VERDE : ComponentesWeb.LINHA, 10));
                return r;
            }
        });
        c.setPreferredSize(new Dimension(300, 300));
        return c;
    }

    private JComponent cartaoPrato() {
        lbPrato.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(18f));
        lbPrato.setForeground(ComponentesWeb.TEXTO);
        lbEstado.setFont(EstiloUI.FONTE.deriveFont(12.5f));
        lbEstado.setForeground(ComponentesWeb.TEXTO_SUAVE);
        ButtonGroup g = new ButtonGroup();
        g.add(btHora);
        g.add(btLote);
        btHora.addActionListener(e -> mudou());
        btLote.addActionListener(e -> mudou());
        aoEscrever(txtRendimento, this::mudou);

        JPanel nome = ComponentesWeb.transparente(new BorderLayout());
        nome.add(lbPrato, BorderLayout.NORTH);
        nome.add(lbEstado, BorderLayout.CENTER);
        JPanel tipo = ComponentesWeb.transparente(new BorderLayout(0, 2));
        tipo.add(FormularioWeb.pilulas(btHora, btLote), BorderLayout.NORTH);
        tipo.add(lbTipo, BorderLayout.CENTER);
        JPanel doses = ComponentesWeb.transparente(new BorderLayout());
        doses.add(ComponentesWeb.campo("A receita dá para (doses)", txtRendimento), BorderLayout.NORTH);
        doses.setPreferredSize(new Dimension(170, 52));

        JPanel linha = ComponentesWeb.transparente(new BorderLayout(16, 0));
        linha.add(tipo, BorderLayout.CENTER);
        linha.add(doses, BorderLayout.EAST);
        JPanel corpo = ComponentesWeb.transparente(new BorderLayout(0, 8));
        corpo.add(nome, BorderLayout.NORTH);
        corpo.add(linha, BorderLayout.CENTER);
        return FormularioWeb.cartao("Prato", ComponentesWeb.AZUL_VIVO, corpo);
    }

    private JComponent cartaoIngredientes() {
        cmbIngrediente.setFont(EstiloUI.FONTE.deriveFont(13.5f));
        cmbUnidade.setFont(EstiloUI.FONTE.deriveFont(13.5f));
        for (JComponent c : new JComponent[]{cmbIngrediente, cmbUnidade}) {
            c.setPreferredSize(new Dimension(120, FormularioWeb.ALTURA_CAMPO));
        }
        aoEscrever(txtProcura, this::filtrarIngredientes);
        cmbIngrediente.addActionListener(e -> {
            if (!aCarregar) {
                sugerirUnidade();
            }
        });
        cmbUnidade.addActionListener(e -> actualizarConteudo());
        ComponentesWeb.botao(btAdicionar, ComponentesWeb.Variante.PRIMARIO, null, "Junta o ingrediente à receita (Enter)");
        ComponentesWeb.botao(btRemover, ComponentesWeb.Variante.SECUNDARIO, null, "Tira da receita o ingrediente seleccionado (Delete)");
        btAdicionar.addActionListener(e -> adicionar());
        btRemover.addActionListener(e -> remover());
        for (JTextField t : new JTextField[]{txtBruto, txtLiquido, txtConteudo}) {
            t.addActionListener(e -> adicionar());
        }

        JPanel campos = FormularioWeb.grelha(150, 6,
                ComponentesWeb.campo("Procurar ingrediente", txtProcura),
                ComponentesWeb.campo("Ingrediente", cmbIngrediente),
                ComponentesWeb.campo("Quantidade", txtBruto),
                ComponentesWeb.campo("Unidade da receita", cmbUnidade),
                ComponentesWeb.campo("Limpo (opcional)", txtLiquido),
                ComponentesWeb.campo(lbConteudo, txtConteudo));
        JPanel botoes = ComponentesWeb.transparente(new GridLayout(2, 1, 0, 6));
        botoes.add(btAdicionar);
        botoes.add(btRemover);
        JPanel lado = ComponentesWeb.transparente(new BorderLayout());
        lado.add(botoes, BorderLayout.NORTH);
        lado.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        JPanel topo = ComponentesWeb.transparente(new BorderLayout(10, 0));
        topo.add(campos, BorderLayout.CENTER);
        topo.add(lado, BorderLayout.EAST);

        EstiloUI.estilizarTabela(tabela, true);
        int[] larguras = {300, 100, 90, 70, 130, 110, 120};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    corrigir();
                }
            }
        });
        tabela.registerKeyboardAction(e -> remover(), KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0),
                JComponent.WHEN_FOCUSED);
        JScrollPane sp = new JScrollPane(tabela);
        sp.setBorder(BorderFactory.createLineBorder(ComponentesWeb.LINHA));

        JPanel totais = ComponentesWeb.transparente(new GridLayout(1, 5, 8, 0));
        totais.add(total("Custo da receita", lbCusto));
        totais.add(total("Custo por dose", lbDose));
        totais.add(total("Preço de venda", lbVenda));
        totais.add(total("Ganho por dose", lbMargem));
        totais.add(total("Custo / preço", lbPeso));
        JPanel fundo = ComponentesWeb.transparente(new BorderLayout(0, 6));
        fundo.add(FormularioWeb.dica("Duplo clique numa linha para a corrigir"), BorderLayout.NORTH);
        fundo.add(totais, BorderLayout.CENTER);

        JPanel corpo = ComponentesWeb.transparente(new BorderLayout(0, 8));
        corpo.add(topo, BorderLayout.NORTH);
        corpo.add(sp, BorderLayout.CENTER);
        corpo.add(fundo, BorderLayout.SOUTH);
        return FormularioWeb.cartao("Ingredientes", ComponentesWeb.VERDE, corpo);
    }

    private static JLabel valor() {
        JLabel l = new JLabel("0,00");
        l.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(15f));
        l.setForeground(ComponentesWeb.TEXTO);
        return l;
    }

    private static JComponent total(String titulo, JLabel valor) {
        JPanel p = new ComponentesWeb.CaixaSuave(new BorderLayout(), new Color(247, 249, 252), ComponentesWeb.LINHA);
        JLabel t = new JLabel(titulo);
        ComponentesWeb.rotulo(t);
        p.add(t, BorderLayout.NORTH);
        p.add(valor, BorderLayout.CENTER);
        return p;
    }

    // =====================================================================
    // ARTIGOS
    // =====================================================================
    private void lerArtigos() {
        try {
            artigos = FichaDados.artigos(conexao.getConnectionAtiva());
        } catch (SQLException e) {
            e.printStackTrace();
            Mensagem.erro(this, "Não foi possível ler os artigos:\n" + e.getMessage());
        }
        filtrarArtigos();
        filtrarIngredientes();
    }

    private void filtrarArtigos() {
        String t = simples(txtPesquisa.getText());
        aCarregar = true;
        modeloArtigos.clear();
        for (Artigo a : artigos) {
            if (simples(a.designacao).contains(t) && (a.temFicha || !ckComFicha.isSelected())) {
                modeloArtigos.addElement(a);
            }
        }
        lista.setSelectedValue(artigo, false);
        aCarregar = false;
        lista.repaint();
    }

    private void filtrarIngredientes() {
        String t = simples(txtProcura.getText());
        aCarregar = true;
        DefaultComboBoxModel<Artigo> m = new DefaultComboBoxModel<>();
        for (Artigo a : artigos) {
            // só o que tem stock pode ser abatido
            if (a.stocavel && a != artigo && simples(a.designacao).contains(t)) {
                m.addElement(a);
            }
        }
        cmbIngrediente.setModel(m);
        aCarregar = false;
        sugerirUnidade();
    }

    private void escolher(Artigo novo) {
        if (novo == null || novo == artigo) {
            return;
        }
        if (!podeLargar()) {
            aCarregar = true;
            lista.setSelectedValue(artigo, true);
            aCarregar = false;
            return;
        }
        mostrar(novo);
    }

    private void mostrar(Artigo novo) {
        artigo = novo;
        ficha = new Ficha();
        boolean guardada = false;
        if (novo != null) {
            try {
                Ficha f = FichaDados.ler(conexao.getConnectionAtiva(), novo.codigo);
                guardada = f != null;
                if (guardada) {
                    ficha = f;
                } else {
                    ficha.tipo = novo.stocavel ? FichaConsumo.LOTE : FichaConsumo.HORA;
                }
            } catch (SQLException e) {
                e.printStackTrace();
                Mensagem.erro(this, "Não foi possível ler a ficha:\n" + e.getMessage());
            }
        }
        aCarregar = true;
        lbPrato.setText(novo == null ? "Escolha um artigo na lista" : novo.designacao);
        lbEstado.setText(novo == null ? "O prato tem de estar no cadastro de produtos"
                : ficha.activa ? "Ficha activa, versão " + ficha.versao
                        : guardada ? "Ficha guardada mas inactiva. Confira os ingredientes e grave para a activar"
                                : "Ainda sem ficha técnica");
        btHora.setSelected(FichaConsumo.HORA.equals(ficha.tipo));
        btLote.setSelected(FichaConsumo.LOTE.equals(ficha.tipo));
        txtRendimento.setText(quantidade(ficha.rendimento));
        aCarregar = false;
        limparIngrediente();
        filtrarIngredientes();
        boolean ha = novo != null;
        for (JComponent c : new JComponent[]{btHora, btLote, txtRendimento, txtProcura, cmbIngrediente, txtBruto,
            txtLiquido, cmbUnidade, btAdicionar, btRemover, btGravar}) {
            c.setEnabled(ha);
        }
        btDesactivar.setEnabled(ha && ficha.activa);
        modelo.fireTableDataChanged();
        alterada = false;
        totalizar();
    }

    // =====================================================================
    // INGREDIENTES
    // =====================================================================
    private void sugerirUnidade() {
        Artigo a = (Artigo) cmbIngrediente.getSelectedItem();
        if (a != null) {
            cmbUnidade.setSelectedItem(UnidadeMedida.de(a.unidade));
        }
        actualizarConteudo();
    }

    /** Só é preciso dizer o conteúdo quando a receita e o stock medem coisas diferentes (gramas de um pacote). */
    private void actualizarConteudo() {
        Artigo a = (Artigo) cmbIngrediente.getSelectedItem();
        UnidadeMedida u = (UnidadeMedida) cmbUnidade.getSelectedItem();
        boolean precisa = a != null && u != null && artigo != null && !u.mesmaGrandeza(UnidadeMedida.de(a.unidade));
        txtConteudo.setEnabled(precisa);
        lbConteudo.setText(precisa ? "1 " + a.unidade + " de stock tem (" + u.abreviatura + ")" : "Conteúdo");
        txtConteudo.setText(precisa && a.conteudo > 1 ? quantidade(a.conteudo) : "");
    }

    private void adicionar() {
        Artigo a = (Artigo) cmbIngrediente.getSelectedItem();
        if (artigo == null || a == null) {
            Mensagem.aviso(this, "Escolha o ingrediente.");
            return;
        }
        Linha l = new Linha();
        l.ingrediente = a.codigo;
        l.designacao = a.designacao;
        l.unidadeStock = a.unidade;
        l.unidade = (UnidadeMedida) cmbUnidade.getSelectedItem();
        l.precoCompra = a.precoCompra;
        l.bruto = ler(txtBruto, "a quantidade", true);
        if (l.bruto <= 0) {
            return;
        }
        l.liquido = ler(txtLiquido, "a quantidade limpa", false);
        if (l.liquido < 0) {
            return;
        }
        if (l.liquido == 0) {
            l.liquido = l.bruto;
        } else if (l.liquido > l.bruto) {
            Mensagem.aviso(this, "A quantidade limpa não pode ser maior do que a quantidade.");
            txtLiquido.requestFocus();
            return;
        }
        UnidadeMedida stock = UnidadeMedida.de(a.unidade);
        if (l.unidade.mesmaGrandeza(stock)) {
            l.factor = l.unidade.factorPara(stock);
        } else {
            double conteudo = ler(txtConteudo, "quanto tem 1 " + a.unidade + " de stock, em " + l.unidade.nome.toLowerCase(), true);
            if (conteudo <= 0) {
                return;
            }
            l.factor = 1 / conteudo;
        }
        for (int i = 0; i < ficha.linhas.size(); i++) {
            if (i != emEdicao && ficha.linhas.get(i).ingrediente == l.ingrediente) {
                Mensagem.aviso(this, "Este ingrediente já está na receita. Faça duplo clique na linha para o corrigir.");
                return;
            }
        }
        if (emEdicao >= 0) {
            ficha.linhas.set(emEdicao, l);
        } else {
            ficha.linhas.add(l);
        }
        modelo.fireTableDataChanged();
        limparIngrediente();
        mudou();
        txtProcura.requestFocus();
    }

    private void corrigir() {
        int i = tabela.getSelectedRow();
        if (i < 0) {
            return;
        }
        Linha l = ficha.linhas.get(i);
        txtProcura.setText("");
        Artigo a = null;
        for (Artigo x : artigos) {
            if (x.codigo == l.ingrediente && x.stocavel) {
                a = x;
            }
        }
        if (a == null) {
            Mensagem.aviso(this, "O artigo \"" + l.designacao + "\" já não existe ou não tem stock. Remova-o da receita.");
            return;
        }
        cmbIngrediente.setSelectedItem(a);
        cmbUnidade.setSelectedItem(l.unidade);
        actualizarConteudo();
        txtBruto.setText(quantidade(l.bruto));
        txtLiquido.setText(l.liquido > 0 && l.liquido < l.bruto ? quantidade(l.liquido) : "");
        if (txtConteudo.isEnabled()) {
            txtConteudo.setText(quantidade(1 / l.factor));
        }
        emEdicao = i;
        btAdicionar.setText("Guardar linha");
        txtBruto.requestFocus();
    }

    private void remover() {
        int i = tabela.getSelectedRow();
        if (i < 0) {
            Mensagem.aviso(this, "Seleccione na tabela o ingrediente a remover.");
            return;
        }
        ficha.linhas.remove(i);
        modelo.fireTableDataChanged();
        limparIngrediente();
        mudou();
    }

    private void limparIngrediente() {
        emEdicao = -1;
        btAdicionar.setText("Adicionar");
        txtProcura.setText("");
        txtBruto.setText("");
        txtLiquido.setText("");
        actualizarConteudo();
    }

    /** -1 = inválido (já avisou). */
    private double ler(JTextField t, String oQue, boolean obrigatorio) {
        try {
            double v = FichaDados.numero(t.getText());
            if (v > 0 || (v == 0 && !obrigatorio)) {
                return v;
            }
        } catch (NumberFormatException e) {
            // avisa em baixo
        }
        Mensagem.aviso(this, "Indique " + oQue + " (por exemplo 0,250).");
        t.requestFocus();
        return -1;
    }

    private void mudou() {
        if (!aCarregar) {
            alterada = true;
            ficha.tipo = btLote.isSelected() ? FichaConsumo.LOTE : FichaConsumo.HORA;
            totalizar();
        }
    }

    private void totalizar() {
        lbTipo.setText(btLote.isSelected()
                ? "Os ingredientes saem na Entrada de Pratos. A venda abate o prato já pronto."
                : "Os ingredientes saem do stock da cozinha quando o prato é vendido.");
        try {
            ficha.rendimento = FichaDados.numero(txtRendimento.getText());
        } catch (NumberFormatException e) {
            ficha.rendimento = 0;
        }
        double dose = ficha.custoDose(), venda = artigo == null ? 0 : artigo.precoVenda;
        lbCusto.setText(dinheiro(ficha.custoTotal()));
        lbDose.setText(dinheiro(dose));
        lbVenda.setText(dinheiro(venda));
        lbMargem.setText(dinheiro(venda - dose));
        lbMargem.setForeground(artigo != null && venda < dose ? ComponentesWeb.VERMELHO : ComponentesWeb.TEXTO);
        lbPeso.setText(venda > 0 ? new DecimalFormat("0.0").format(dose * 100 / venda) + " %" : "-");
    }

    // =====================================================================
    // GRAVAR
    // =====================================================================
    private boolean gravar() {
        if (artigo == null) {
            return false;
        }
        if (ler(txtRendimento, "para quantas doses dá a receita", true) <= 0) {
            return false;
        }
        totalizar();
        if (ficha.linhas.isEmpty()) {
            Mensagem.aviso(this, "Adicione os ingredientes da receita.");
            return false;
        }
        List<String> semPreco = new ArrayList<>();
        for (Linha l : ficha.linhas) {
            if (l.precoCompra <= 0) {
                semPreco.add(l.designacao);
            }
        }
        if (!semPreco.isEmpty() && !Mensagem.confirmar(this, "Sem preço de compra no cadastro:\n\n• "
                + String.join("\n• ", semPreco) + "\n\nO custo do prato fica abaixo do real. Gravar mesmo assim?")) {
            return false;
        }
        boolean lote = FichaConsumo.LOTE.equals(ficha.tipo);
        if (lote != artigo.stocavel && !Mensagem.confirmar(this, lote
                ? "\"" + artigo.designacao + "\" passa a ter stock próprio: só se vende o que entrar pela Entrada de Pratos.\n\nContinuar?"
                : "\"" + artigo.designacao + "\" deixa de ter stock próprio: a venda passa a abater os ingredientes.\n\nContinuar?")) {
            return false;
        }
        try {
            FichaDados.gravar(conexao.getConnectionAtiva(), artigo, ficha, usuario);
        } catch (SQLException e) {
            e.printStackTrace();
            Mensagem.erro(this, "A ficha não foi gravada:\n" + e.getMessage());
            return false;
        }
        Mensagem.sucesso(this, "Ficha gravada (versão " + ficha.versao + ").");
        mostrar(artigo);
        filtrarArtigos();
        return true;
    }

    private void desactivar() {
        if (artigo == null || !Mensagem.confirmar(this, "\"" + artigo.designacao
                + "\" deixa de consumir ingredientes. A ficha continua guardada.\n\nDesactivar?")) {
            return;
        }
        try {
            FichaDados.desactivar(conexao.getConnectionAtiva(), artigo.codigo, usuario);
            artigo.temFicha = false;
        } catch (SQLException e) {
            e.printStackTrace();
            Mensagem.erro(this, "Não foi possível desactivar a ficha:\n" + e.getMessage());
        }
        mostrar(artigo);
        filtrarArtigos();
    }

    private boolean podeLargar() {
        return !alterada || Mensagem.confirmar(this, Mensagem.Tipo.AVISO, "Ficha por gravar",
                "As alterações a \"" + artigo.designacao + "\" ainda não foram gravadas.", "Sair sem gravar", "Voltar à ficha");
    }

    private void fechar() {
        if (podeLargar()) {
            dispose();
        }
    }

    // =====================================================================
    // PESQUISAS EXTERNAS (BuscaProduto...)
    // =====================================================================
    /** Prato escolhido numa das janelas de pesquisa. */
    public static void busca_produto_by_cod_interno_refeicao(int codProduto) {
        if (aberta != null) {
            for (Artigo a : aberta.artigos) {
                if (a.codigo == codProduto) {
                    aberta.escolher(a);
                    aberta.filtrarArtigos();
                }
            }
        }
    }

    /** Ingrediente escolhido numa das janelas de pesquisa. */
    public static void busca_produto_by_cod_interno(int codProduto) {
        if (aberta != null) {
            aberta.txtProcura.setText("");
            for (Artigo a : aberta.artigos) {
                if (a.codigo == codProduto) {
                    aberta.cmbIngrediente.setSelectedItem(a);
                }
            }
        }
    }

    // =====================================================================
    private static void aoEscrever(JTextField t, Runnable r) {
        t.getDocument().addDocumentListener(new DocumentListener() {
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
        });
    }

    private static String simples(String t) {
        return Normalizer.normalize(t == null ? "" : t, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT).trim();
    }

    /** Sem separador de milhares: volta a ser lido do campo. */
    private static String quantidade(double v) {
        return new DecimalFormat("0.######", new java.text.DecimalFormatSymbols(new Locale("pt", "PT"))).format(v);
    }

    private static String dinheiro(double v) {
        return new DecimalFormat("#,##0.00", new java.text.DecimalFormatSymbols(new Locale("pt", "AO"))).format(v);
    }

    private final class ModeloLinhas extends AbstractTableModel {

        private final String[] colunas = {"Ingrediente", "Quantidade", "Limpo", "Perda", "Sai do stock",
            "Preço compra", "Custo"};

        @Override
        public int getRowCount() {
            return ficha.linhas.size();
        }

        @Override
        public int getColumnCount() {
            return colunas.length;
        }

        @Override
        public String getColumnName(int c) {
            return colunas[c];
        }

        @Override
        public Object getValueAt(int i, int c) {
            Linha l = ficha.linhas.get(i);
            switch (c) {
                case 0:
                    return l.designacao;
                case 1:
                    return quantidade(l.bruto) + " " + l.unidade.abreviatura;
                case 2:
                    return quantidade(l.liquido) + " " + l.unidade.abreviatura;
                case 3:
                    return new DecimalFormat("0.#").format(l.perda()) + " %";
                case 4:
                    return quantidade(l.bruto * l.factor) + " " + l.unidadeStock;
                case 5:
                    return dinheiro(l.precoCompra);
                default:
                    return dinheiro(l.custo());
            }
        }
    }
}
