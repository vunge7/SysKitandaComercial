package comercial.relatorios;

import com.toedter.calendar.JDateChooser;
import comercial.controller.DadosInstituicaoController;
import comercial.relatorios.VendasGeraisDados.Doc;
import comercial.relatorios.VendasGeraisDados.Filtro;
import comercial.relatorios.VendasGeraisDados.Totais;
import entity.TbDadosInstituicao;
import entity.TbVenda;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import javax.persistence.EntityManager;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import lista.ListaNotasDebito;
import lista.ListaVenda2;
import lista.ListaVendaGeral;
import lista.ListarRelatorioVenda;
import net.sf.jasperreports.engine.JasperPrint;
import util.BDConexao;
import util.DVML;
import util.JPAEntityMannagerFactoryUtil;
import util.MetodosUtil;
import util.relatorio.RelatorioTabelaWeb;
import util.relatorio.RelatorioTabelaWeb.Coluna;
import util.relatorio.RelatorioTabelaWeb.Resumo;
import util.ui.ComponentesWeb;
import util.ui.ComponentesWeb.CartaoKpi;
import util.ui.EstiloUI;
import util.ui.Mensagem;

import static comercial.relatorios.VendasGeraisDados.ANULADO;
import static comercial.relatorios.VendasGeraisDados.DOC_FR;
import static comercial.relatorios.VendasGeraisDados.DOC_FT;
import static comercial.relatorios.VendasGeraisDados.DOC_NC;
import static comercial.relatorios.VendasGeraisDados.DOC_PP;
import static comercial.relatorios.VendasGeraisDados.DOC_RC;
import static comercial.relatorios.VendasGeraisDados.PAGO;
import static comercial.relatorios.VendasGeraisDados.PARCIAL;
import static comercial.relatorios.VendasGeraisDados.POR_PAGAR;
import static comercial.relatorios.VendasGeraisDados.arred;
import static comercial.relatorios.VendasGeraisDados.formatar;

/**
 * Vendas por Intervalo de Datas (organização do ecrã de Vendas Gerais do
 * sistema de hotel, com as regras do comercial em {@link VendasGeraisDados}).
 * <p>
 * Todos os documentos (FR, FT, RC, NC, PP) numa só tabela, dos armazéns a que
 * o utilizador tem acesso. O campo "Nº do documento" ignora as datas e os
 * outros filtros e traz o documento e os que se ligam a ele. Duplo clique
 * reimprime. O ecrã anterior continua no botão "Vista antiga".
 */
public class VendasGeraisVisao extends JFrame {

    private static final String TITULO = "Vendas por Intervalo de Datas";
    private static final Locale PT = new Locale("pt", "PT");
    private static final DecimalFormat MOEDA = new DecimalFormat("#,##0.00", new DecimalFormatSymbols(PT));
    private static final String DATA = "dd/MM/yyyy", DATA_HORA = "dd/MM/yyyy HH:mm";

    private static final Color COR_PAGO = new Color(21, 128, 61);
    private static final Color COR_DIVIDA = new Color(185, 28, 28);
    private static final Color COR_PARCIAL = new Color(194, 65, 12);
    private static final Color COR_ANULADO = new Color(124, 58, 237);
    private static final Color COR_NEUTRO = new Color(120, 128, 140);

    /** Filtro da situação que não é um grupo de cor. */
    private static final int SO_VENCIDAS = -1;

    private static final class Opcao {

        final String texto;
        final Object valor;

        Opcao(String texto, Object valor) {
            this.texto = texto;
            this.valor = valor;
        }

        int inteiro() {
            return valor instanceof Integer ? (Integer) valor : 0;
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    // ---------------------------------------------------------------------
    private final BDConexao conexao;
    private final int idUsuario;
    private final List<Doc> docs = new ArrayList<>();
    private final ModeloDocs modelo = new ModeloDocs();
    private final JTable tabela = new JTable(modelo);
    /** Armazéns a que o utilizador tem acesso. */
    private final List<Integer> armazens = new ArrayList<>();
    /** Filtro da última pesquisa: os relatórios saem dele, não do que estiver escrito a seguir. */
    private Filtro filtro = new Filtro();
    private String descricaoFiltro = "";
    /** Só período, armazém, cliente e operador (relatório Geral). */
    private String descricaoBase = "";
    private boolean aPreencher;

    private final JTextField txtNumero = new JTextField();
    private final JDateChooser dcInicio = new JDateChooser(new Date(), DATA);
    private final JDateChooser dcFim = new JDateChooser(new Date(), DATA);
    private final javax.swing.ButtonGroup grupoPeriodo = new javax.swing.ButtonGroup();
    private final Map<Integer, JToggleButton> botoesTipo = new LinkedHashMap<>();
    private final JTextField txtCliente = new JTextField();
    private final JComboBox<Opcao> cmbArmazem = new JComboBox<>();
    private final JComboBox<Opcao> cmbForma = new JComboBox<>();
    private final JComboBox<Opcao> cmbOperador = new JComboBox<>();
    private final JComboBox<Opcao> cmbSituacao = new JComboBox<>();
    private final JComboBox<Opcao> cmbFormato = new JComboBox<>();

    private final CartaoKpi kpiVendas = new CartaoKpi("Kz", "Vendas líquidas", ComponentesWeb.AZUL).compacto();
    private final CartaoKpi kpiFacturado = new CartaoKpi("F", "Facturado FR+FT", ComponentesWeb.AZUL_VIVO).compacto();
    private final CartaoKpi kpiRecebido = new CartaoKpi(CartaoKpi.VISTO, "Recebido FR+RC", ComponentesWeb.VERDE).compacto();
    private final CartaoKpi kpiFR = new CartaoKpi("FR", "Facturas/Recibo", ComponentesWeb.CIANO).compacto();
    private final CartaoKpi kpiFT = new CartaoKpi("FT", "Facturas", ComponentesWeb.AZUL_MEDIO).compacto();
    private final CartaoKpi kpiRC = new CartaoKpi("RC", "Recibos", COR_PAGO).compacto();
    private final CartaoKpi kpiNotas = new CartaoKpi("NC", "Notas de crédito", ComponentesWeb.ROXO).compacto();
    private final CartaoKpi kpiDivida = new CartaoKpi("!", "Por receber (FT)", ComponentesWeb.VERMELHO).compacto();
    private final CartaoKpi kpiLucro = new CartaoKpi("%", "Lucro", ComponentesWeb.LARANJA).compacto();
    private final JButton btDocs = new JButton("0 documentos");
    private final JLabel lbResumo = new JLabel(" ");

    public VendasGeraisVisao(BDConexao conexao, int idUsuario) {
        super(TITULO);
        this.conexao = conexao;
        this.idUsuario = idUsuario;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        montarLayout();
        carregarCombos();
        java.awt.Rectangle ecra = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1500, ecra.width - 20), Math.min(840, ecra.height - 20));
        setMinimumSize(new Dimension(Math.min(1000, ecra.width - 20), Math.min(560, ecra.height - 20)));
        setLocationRelativeTo(null);
        pesquisar();
    }

    // =====================================================================
    // LAYOUT
    // =====================================================================
    private void montarLayout() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(ComponentesWeb.FUNDO_PAGINA);
        setContentPane(raiz);

        JPanel cab = new ComponentesWeb.PainelGradiente(new BorderLayout(12, 2), ComponentesWeb.AZUL, ComponentesWeb.AZUL_MEDIO);
        cab.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JLabel titulo = new JLabel(TITULO);
        titulo.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(20f));
        titulo.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Todos os documentos emitidos · filtre por período, cliente, armazém, operador…"
                + " ou procure pelo nº do documento · duplo clique para reimprimir");
        sub.setFont(EstiloUI.FONTE);
        sub.setForeground(new Color(220, 232, 247));
        JPanel textos = ComponentesWeb.transparente(new BorderLayout(0, 2));
        textos.add(titulo, BorderLayout.NORTH);
        textos.add(sub, BorderLayout.SOUTH);
        cab.add(textos, BorderLayout.CENTER);
        JButton btAntiga = new JButton("Vista antiga");
        ComponentesWeb.botao(btAntiga, ComponentesWeb.Variante.SECUNDARIO, null,
                "Abre o ecrã anterior (separadores por documento, relatório ordenado, produtos mais vendidos)");
        btAntiga.addActionListener(e -> new ListarRelatorioVenda(conexao, idUsuario).setVisible(true));
        JPanel dirCab = ComponentesWeb.transparente(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        dirCab.add(btAntiga);
        cab.add(dirCab, BorderLayout.EAST);
        raiz.add(cab, BorderLayout.NORTH);

        JPanel pagina = ComponentesWeb.transparente(new BorderLayout(0, 10));
        pagina.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        raiz.add(pagina, BorderLayout.CENTER);

        // ---- filtros
        ComponentesWeb.Cartao cartaoFiltros = new ComponentesWeb.Cartao("Filtros", ComponentesWeb.AZUL_VIVO, new GridBagLayout());
        JPanel f = cartaoFiltros.getCorpo();
        txtNumero.setToolTipText("Com o nº preenchido, as datas e os outros filtros são ignorados (Enter para pesquisar)");
        txtNumero.addActionListener(e -> pesquisar());
        txtCliente.setToolTipText("Parte do nome ou do NIF (Enter para pesquisar)");
        txtCliente.addActionListener(e -> pesquisar());
        for (JComponent c : new JComponent[]{txtNumero, txtCliente, dcInicio, dcFim, cmbArmazem, cmbForma, cmbOperador, cmbSituacao}) {
            c.setPreferredSize(new Dimension(120, 30));
            c.setMinimumSize(new Dimension(c instanceof JDateChooser ? 118 : 90, 30));
            c.setFont(EstiloUI.FONTE);
        }
        for (JComboBox<?> c : new JComboBox<?>[]{cmbArmazem, cmbForma, cmbOperador, cmbSituacao}) {
            c.setMaximumRowCount(20);
            c.addActionListener(e -> {
                if (!aPreencher) {
                    pesquisar();
                }
            });
        }
        JPanel painelTipos = ComponentesWeb.transparente(new FlowLayout(FlowLayout.LEFT, 4, 2));
        String[] nomes = {"Factura/Recibo", "Factura", "Recibo", "Nota de crédito", "Factura-Proforma"};
        for (int i = 0; i < nomes.length; i++) {
            int tipo = VendasGeraisDados.TIPOS[i];
            JToggleButton b = new JToggleButton(sigla(tipo), true);
            ComponentesWeb.pilulaCompacta(b);
            b.setToolTipText(nomes[i] + " (" + sigla(tipo) + ") · ligue/desligue; todos desligados = todos os tipos");
            b.addActionListener(e -> pesquisar());
            botoesTipo.put(tipo, b);
            painelTipos.add(b);
        }
        JButton btGeral = new JButton("Geral (vendas − NC)");
        ComponentesWeb.botao(btGeral, ComponentesWeb.Variante.SECUNDARIO, null,
                "Todas as vendas subtraídas das notas de crédito (FR + FT − NC)");
        btGeral.addActionListener(e -> filtrarPor(new int[]{DOC_FR, DOC_FT, DOC_NC}, 0));
        JPanel periodos = ComponentesWeb.transparente(new FlowLayout(FlowLayout.LEFT, 4, 2));
        String[] rapidos = {"Hoje", "Ontem", "7 dias", "Este mês", "Mês passado"};
        for (int i = 0; i < rapidos.length; i++) {
            final int qual = i;
            JToggleButton b = new JToggleButton(rapidos[i], i == 0);
            ComponentesWeb.pilulaCompacta(b);
            b.addActionListener(e -> periodo(qual));
            grupoPeriodo.add(b);
            periodos.add(b);
        }
        // datas escolhidas à mão: nenhum período rápido fica ligado
        java.beans.PropertyChangeListener aMao = e -> {
            if (!aPreencher) {
                grupoPeriodo.clearSelection();
            }
        };
        dcInicio.addPropertyChangeListener("date", aMao);
        dcFim.addPropertyChangeListener("date", aMao);
        // em janelas estreitas encolhem o nº e o cliente, não as datas nem os botões
        painelTipos.setMinimumSize(painelTipos.getPreferredSize());
        periodos.setMinimumSize(periodos.getPreferredSize());
        cmbOperador.setMinimumSize(new Dimension(Math.max(90, periodos.getPreferredSize().width - painelTipos.getPreferredSize().width), 30));
        cmbOperador.setPreferredSize(new Dimension(Math.max(120, cmbOperador.getMinimumSize().width), 30));
        JLabel lbNumero = new JLabel("Nº do documento (ignora datas e filtros)");
        lbNumero.setForeground(COR_ANULADO);
        ComponentesWeb.botao(btDocs, ComponentesWeb.Variante.SECUNDARIO, null, "Mostrar todos os tipos de documento e situações");
        btDocs.addActionListener(e -> filtrarPor(new int[0], 0));
        f.add(ComponentesWeb.campo(lbNumero, txtNumero), gbc(0, 0, 1, 1.4));
        f.add(ComponentesWeb.campo("De", dcInicio), gbc(1, 0, 1, 0.7));
        f.add(ComponentesWeb.campo("Até", dcFim), gbc(2, 0, 1, 0.7));
        f.add(ComponentesWeb.campo("Período", periodos), gbc(3, 0, 2, 1.6));
        f.add(ComponentesWeb.campo("Documentos", btDocs), gbc(5, 0, 1, 0.9));
        f.add(ComponentesWeb.campo("Cliente", txtCliente), gbc(0, 1, 1, 1.4));
        f.add(ComponentesWeb.campo("Armazém", cmbArmazem), gbc(1, 1, 1, 0.7));
        f.add(ComponentesWeb.campo("Forma de pagamento", cmbForma), gbc(2, 1, 1, 0.7));
        f.add(ComponentesWeb.campo("Operador", cmbOperador), gbc(3, 1, 1, 0.7));
        f.add(ComponentesWeb.campo("Tipos de documento (combine à vontade)", painelTipos), gbc(4, 1, 1, 0.9));
        f.add(ComponentesWeb.campo("Situação", cmbSituacao), gbc(5, 1, 1, 0.9));

        JButton btPesquisar = new JButton("Pesquisar");
        ComponentesWeb.botao(btPesquisar, ComponentesWeb.Variante.PRIMARIO, null, "Aplicar os filtros (F5)");
        btPesquisar.addActionListener(e -> pesquisar());
        JButton btLimpar = new JButton("Limpar");
        ComponentesWeb.botao(btLimpar, ComponentesWeb.Variante.SECUNDARIO, null, "Limpar os filtros (hoje, todos)");
        btLimpar.addActionListener(e -> limparFiltros());
        cartaoFiltros.adicionarAccao(btGeral);
        cartaoFiltros.adicionarAccao(btLimpar);
        cartaoFiltros.adicionarAccao(btPesquisar);

        // ---- indicadores: clicar num cartão filtra por esse tipo
        JPanel kpis = ComponentesWeb.transparente(new java.awt.GridLayout(1, 0, 8, 8));
        cartao(kpis, kpiVendas, "Vendas líquidas: FR + FT − NC. O recibo não soma: é o pagamento de uma FT", 0, DOC_FR, DOC_FT, DOC_NC);
        cartao(kpis, kpiLucro, "Vendas sem IVA menos o preço de compra; as notas de crédito retiram o lucro da venda que abatem", 0, DOC_FR, DOC_FT, DOC_NC);
        cartao(kpis, kpiFacturado, "Só facturação: FR + FT válidas, já sem o que as notas de crédito abateram", 0, DOC_FR, DOC_FT);
        cartao(kpis, kpiRecebido, "Só recebimentos: FR (a pronto) + recibos", 0, DOC_FR, DOC_RC);
        cartao(kpis, kpiFR, "Só Facturas/Recibo (FR)", 0, DOC_FR);
        cartao(kpis, kpiFT, "Só Facturas (FT)", 0, DOC_FT);
        cartao(kpis, kpiRC, "Só Recibos (RC)", 0, DOC_RC);
        cartao(kpis, kpiNotas, "Só Notas de crédito (NC)", 0, DOC_NC);
        cartao(kpis, kpiDivida, "Só Facturas que ainda têm valor por receber", 1, DOC_FT);

        JPanel topo = ComponentesWeb.transparente(new BorderLayout(0, 8));
        topo.add(cartaoFiltros, BorderLayout.NORTH);
        topo.add(kpis, BorderLayout.CENTER);
        pagina.add(topo, BorderLayout.NORTH);

        // ---- tabela
        ComponentesWeb.Cartao cartaoTabela = new ComponentesWeb.Cartao("Documentos", ComponentesWeb.VERDE, new BorderLayout());
        EstiloUI.estilizarTabela(tabela, true);
        tabela.setAutoCreateRowSorter(true);
        Renderer r = new Renderer();
        tabela.setDefaultRenderer(Object.class, r);
        tabela.setDefaultRenderer(Double.class, r);
        tabela.setDefaultRenderer(Date.class, r);
        int[] larguras = {110, 44, 136, 190, 84, 114, 92, 84, 104, 100, 96, 92, 210, 120};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabela.rowAtPoint(e.getPoint()) >= 0) {
                    reimprimir();
                }
            }
        });
        cartaoTabela.getCorpo().add(new JScrollPane(tabela), BorderLayout.CENTER);
        pagina.add(cartaoTabela, BorderLayout.CENTER);

        // ---- rodapé
        JPanel rodape = ComponentesWeb.transparente(new BorderLayout(10, 0));
        rodape.setBorder(BorderFactory.createEmptyBorder(0, 14, 10, 14));
        lbResumo.setFont(EstiloUI.FONTE_NEGRITO);
        lbResumo.setForeground(ComponentesWeb.TEXTO);
        rodape.add(lbResumo, BorderLayout.CENTER);
        JLabel lbFormato = new JLabel("Formato FR/PP:");
        lbFormato.setFont(EstiloUI.FONTE);
        cmbFormato.setFont(EstiloUI.FONTE);
        cmbFormato.setPreferredSize(new Dimension(130, 32));
        cmbFormato.setToolTipText("Folha para reimprimir Facturas/Recibo e Proformas (vem das Configurações)");
        JButton btReimprimir = new JButton("Reimprimir documento");
        ComponentesWeb.botao(btReimprimir, ComponentesWeb.Variante.SUCESSO, null, "Reimprimir o documento seleccionado");
        btReimprimir.addActionListener(e -> reimprimir());
        JButton btImprimir = new JButton("Imprimir relatório");
        ComponentesWeb.botao(btImprimir, ComponentesWeb.Variante.PRIMARIO, null, "Relatórios da lista actual");
        btImprimir.addActionListener(e -> menuRelatorios(btImprimir));
        JButton btFechar = new JButton("Fechar");
        ComponentesWeb.botao(btFechar, ComponentesWeb.Variante.SECUNDARIO, null, "Fechar (Esc)");
        btFechar.addActionListener(e -> dispose());
        JPanel botoes = ComponentesWeb.transparente(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.add(btFechar);
        botoes.add(btImprimir);
        botoes.add(lbFormato);
        botoes.add(cmbFormato);
        botoes.add(btReimprimir);
        rodape.add(botoes, BorderLayout.EAST);
        raiz.add(rodape, BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> pesquisar(), KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void cartao(JPanel kpis, CartaoKpi k, String dica, int situacao, int... tipos) {
        k.setToolTipText(dica);
        k.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        k.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                filtrarPor(tipos, situacao);
            }
        });
        kpis.add(k);
    }

    private void filtrarPor(int[] tipos, int situacao) {
        seleccionarTipos(tipos);
        aPreencher = true;
        cmbSituacao.setSelectedIndex(situacao);
        aPreencher = false;
        pesquisar();
    }

    private static GridBagConstraints gbc(int x, int y, int largura, double peso) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = x;
        g.gridy = y;
        g.gridwidth = largura;
        g.weightx = peso;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(2, 4, 6, 4);
        return g;
    }

    private void carregarCombos() {
        aPreencher = true;
        cmbSituacao.addItem(new Opcao("Todas", null));
        cmbSituacao.addItem(new Opcao("Por receber (tudo o que falta)", POR_PAGAR));
        cmbSituacao.addItem(new Opcao("Vencidas", SO_VENCIDAS));
        cmbSituacao.addItem(new Opcao("Pagas em parte", PARCIAL));
        cmbSituacao.addItem(new Opcao("Pagos", PAGO));
        cmbSituacao.addItem(new Opcao("Anulados e notas de crédito", ANULADO));
        cmbForma.addItem(new Opcao("Todas", null));
        cmbOperador.addItem(new Opcao("Todos", null));
        try (Connection cn = BDConexao.novaLigacao()) {
            List<Opcao> meus = new ArrayList<>();
            opcoes(cn, "SELECT DISTINCT a.codigo, a.designacao FROM accesso_armazem ac JOIN tb_armazem a ON a.codigo = ac.fk_armazem"
                    + " WHERE ac.fk_usuario = " + idUsuario + " ORDER BY a.designacao", meus);
            if (meus.size() != 1) {
                cmbArmazem.addItem(new Opcao("Todos", null));
            }
            for (Opcao o : meus) {
                armazens.add(o.inteiro());
                cmbArmazem.addItem(o);
            }
            List<Opcao> l = new ArrayList<>();
            opcoes(cn, "SELECT pk_forma_pagamento, designacao FROM forma_pagamento ORDER BY designacao", l);
            l.forEach(cmbForma::addItem);
            l.clear();
            opcoes(cn, "SELECT codigo, nome FROM tb_usuario ORDER BY nome", l);
            l.forEach(cmbOperador::addItem);
        } catch (SQLException e) {
            e.printStackTrace();
            Mensagem.showMessageDialog(this, "Não foi possível ler os armazéns e os operadores:\n" + e.getMessage(), TITULO,
                    JOptionPane.ERROR_MESSAGE);
        }
        Object[][] formatos = {{"A4", DVML.Abreviacao.FR_A4, "A4"}, {"A5 (duplicado)", DVML.Abreviacao.FR_A4_Duplicado, "A5"},
            {"A6", DVML.Abreviacao.FR_A6, "A6"}, {"A6_O", DVML.Abreviacao.FR_A6_O, "A6_O"},
            {"S_A6", DVML.Abreviacao.FR_S_A6, "S_A6"}, {"S_A6_O", DVML.Abreviacao.FR_S_A6_O, "S_A6_O"},
            {"A6 com vírgula", DVML.Abreviacao.FR_A6_Com_Virgula, "A6V"}, {"A7", DVML.Abreviacao.FR_SA7, "A7"}};
        String folha = "";
        try {
            folha = ((TbDadosInstituicao) new DadosInstituicaoController(conexao).findById(1)).getImpressora();
        } catch (Exception e) {
            // sem configuração: fica o A4
        }
        for (Object[] x : formatos) {
            Opcao o = new Opcao((String) x[0], x[1]);
            cmbFormato.addItem(o);
            if (((String) x[2]).equalsIgnoreCase(folha)) {
                cmbFormato.setSelectedItem(o);
            }
        }
        aPreencher = false;
    }

    private static void opcoes(Connection cn, String sql, List<Opcao> para) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                para.add(new Opcao(VendasGeraisDados.texto(rs.getString(2)), rs.getInt(1)));
            }
        }
    }

    private void periodo(int qual) {
        Calendar de = Calendar.getInstance(), ate = Calendar.getInstance();
        switch (qual) {
            case 1:
                de.add(Calendar.DAY_OF_MONTH, -1);
                ate.add(Calendar.DAY_OF_MONTH, -1);
                break;
            case 2:
                de.add(Calendar.DAY_OF_MONTH, -6);
                break;
            case 3:
                de.set(Calendar.DAY_OF_MONTH, 1);
                break;
            case 4:
                de.set(Calendar.DAY_OF_MONTH, 1);
                ate.setTime(de.getTime());
                de.add(Calendar.MONTH, -1);
                ate.add(Calendar.DAY_OF_MONTH, -1);
                break;
            default:
                break;
        }
        aPreencher = true;
        txtNumero.setText("");
        dcInicio.setDate(de.getTime());
        dcFim.setDate(ate.getTime());
        aPreencher = false;
        pesquisar();
    }

    /** Tipos ligados; nenhum ligado conta como todos. */
    private Set<Integer> tiposSeleccionados() {
        Set<Integer> s = new LinkedHashSet<>();
        for (Map.Entry<Integer, JToggleButton> e : botoesTipo.entrySet()) {
            if (e.getValue().isSelected()) {
                s.add(e.getKey());
            }
        }
        if (s.isEmpty()) {
            s.addAll(botoesTipo.keySet());
        }
        return s;
    }

    /** Liga só os tipos indicados (vazio = todos). */
    private void seleccionarTipos(int[] tipos) {
        for (Map.Entry<Integer, JToggleButton> e : botoesTipo.entrySet()) {
            boolean ligar = tipos.length == 0;
            for (int t : tipos) {
                ligar |= e.getKey() == t;
            }
            e.getValue().setSelected(ligar);
        }
    }

    private static String sigla(int tipo) {
        switch (tipo) {
            case DOC_FR: return "FR";
            case DOC_FT: return "FT";
            case DOC_RC: return "RC";
            case DOC_NC: return "NC";
            default: return "PP";
        }
    }

    private void limparFiltros() {
        aPreencher = true;
        txtNumero.setText("");
        txtCliente.setText("");
        dcInicio.setDate(new Date());
        dcFim.setDate(new Date());
        grupoPeriodo.getElements().nextElement().setSelected(true);
        seleccionarTipos(new int[0]);
        for (JComboBox<?> c : new JComboBox<?>[]{cmbArmazem, cmbForma, cmbOperador, cmbSituacao}) {
            if (c.getItemCount() > 0) {
                c.setSelectedIndex(0);
            }
        }
        aPreencher = false;
        pesquisar();
    }

    // =====================================================================
    // PESQUISA
    // =====================================================================
    private void pesquisar() {
        if (armazens.isEmpty()) {
            lbResumo.setText("Este utilizador não tem acesso a nenhum armazém: não há documentos para mostrar.");
            return;
        }
        Cursor antes = getCursor();
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            Filtro f = lerFiltro();
            List<Doc> novos;
            try (Connection cn = BDConexao.novaLigacao()) {
                novos = VendasGeraisDados.consultar(cn, f);
            }
            Opcao sit = (Opcao) cmbSituacao.getSelectedItem();
            if (sit.valor != null && f.numero.isEmpty()) {
                int s = sit.inteiro();
                novos.removeIf(d -> s == SO_VENCIDAS ? d.divida <= 0 || d.diasVencida <= 0
                        : s == POR_PAGAR ? d.divida <= 0 : d.cor != s);
            }
            filtro = f;
            docs.clear();
            docs.addAll(novos);
            modelo.fireTableDataChanged();
            actualizarTotais();
        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.showMessageDialog(this, "Não foi possível pesquisar:\n" + e.getMessage(), TITULO, JOptionPane.ERROR_MESSAGE);
        } finally {
            setCursor(antes);
        }
    }

    private Filtro lerFiltro() {
        Filtro f = new Filtro();
        Opcao armazem = (Opcao) cmbArmazem.getSelectedItem();
        f.numero = txtNumero.getText().trim();
        if (!f.numero.isEmpty()) {
            f.armazens = new ArrayList<>(armazens);
            f.tipos = new LinkedHashSet<>(botoesTipo.keySet());
            descricaoFiltro = "Pesquisa pelo nº \"" + f.numero + "\" (datas e filtros ignorados)";
            return f;
        }
        f.de = dcInicio.getDate() == null ? new Date() : dcInicio.getDate();
        f.ate = dcFim.getDate() == null ? new Date() : dcFim.getDate();
        if (f.ate.before(f.de)) {
            Date t = f.de;
            f.de = f.ate;
            f.ate = t;
        }
        f.tipos = tiposSeleccionados();
        f.armazens = new ArrayList<>(armazens);
        StringBuilder desc = new StringBuilder("Período de " + formatar(f.de, DATA) + " a " + formatar(f.ate, DATA));
        if (f.tipos.size() < botoesTipo.size()) {
            desc.append(" · ").append(siglas(f.tipos));
        }
        if (armazem != null && armazem.valor != null) {
            f.armazens.clear();
            f.armazens.add(armazem.inteiro());
            desc.append(" · Armazém ").append(armazem.texto);
        }
        f.cliente = txtCliente.getText().trim();
        if (!f.cliente.isEmpty()) {
            desc.append(" · Cliente \"").append(f.cliente).append("\"");
        }
        Opcao forma = (Opcao) cmbForma.getSelectedItem(), op = (Opcao) cmbOperador.getSelectedItem(),
                sit = (Opcao) cmbSituacao.getSelectedItem();
        if (forma.valor != null) {
            f.formaPagamento = forma.inteiro();
            desc.append(" · Pagamento em ").append(forma.texto);
        }
        if (op.valor != null) {
            f.operador = op.inteiro();
            desc.append(" · Operador ").append(op.texto);
        }
        if (sit.valor != null) {
            desc.append(" · ").append(sit.texto);
        }
        descricaoFiltro = desc.toString();
        descricaoBase = "Período de " + formatar(f.de, DATA) + " a " + formatar(f.ate, DATA)
                + (armazem != null && armazem.valor != null ? " · Armazém " + armazem.texto : "")
                + (f.cliente.isEmpty() ? "" : " · Cliente \"" + f.cliente + "\"")
                + (op.valor != null ? " · Operador " + op.texto : "");
        return f;
    }

    private static String siglas(java.util.Collection<Integer> tipos) {
        StringBuilder sb = new StringBuilder();
        for (Integer t : tipos) {
            // a nota de crédito abate: aparece com "−"
            sb.append(sb.length() == 0 ? (t == DOC_NC ? "− " : "") : (t == DOC_NC ? " − " : " + ")).append(sigla(t));
        }
        return sb.toString();
    }

    private void actualizarTotais() {
        Totais t = VendasGeraisDados.totais(docs);
        btDocs.setText(t.n + (t.n == 1 ? " documento" : " documentos"));
        kpiVendas.setValor(m(t.vendas), "FR + FT − NC");
        kpiLucro.setValor(m(t.lucro), "margem " + pct(t.lucro, t.vendas - t.iva));
        kpiFacturado.setValor(m(t.facturado), t.nFacturado + " documento(s)");
        kpiRecebido.setValor(m(t.recebido), t.nRecebido + " documento(s)");
        kpiFR.setValor(m(t.fr), t.nFR + " factura(s)/recibo");
        kpiFT.setValor(m(t.ft), t.nFT + " factura(s)");
        kpiRC.setValor(m(t.rc), t.nRC + " recibo(s)");
        kpiNotas.setValor(m(t.nc), t.nNC + " nota(s)");
        kpiDivida.setValor(m(t.divida), t.nDivida + " em aberto" + (t.nVencidas > 0 ? ", " + t.nVencidas + " venc." : ""));
        String resumo = t.n + " documento(s) · " + descricaoFiltro + (t.nAnulados > 0 ? " · " + t.nAnulados + " anulado(s)" : "")
                + (t.nAMais > 0 ? " · " + t.nAMais + " FT com recibos a mais (" + m(t.aMais) + ")" : "");
        lbResumo.setText(resumo);
        lbResumo.setToolTipText(resumo);
    }

    // =====================================================================
    // REIMPRESSÃO
    // =====================================================================
    private void reimprimir() {
        int r = tabela.getSelectedRow();
        if (r < 0) {
            Mensagem.showMessageDialog(this, "Seleccione o documento a reimprimir.");
            return;
        }
        Doc d = docs.get(tabela.convertRowIndexToModel(r));
        Cursor antes = getCursor();
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            // os mesmos formatos do ecrã antigo
            String motivos = motivosIsencao(d.codigo);
            String via = DVML.SEGUNDA_VIA_CONFORMIDADE_COM_ORIGINAL;
            switch (d.fkDocumento) {
                case DOC_FR:
                case DOC_PP:
                    new ListaVenda2(d.codigo, (DVML.Abreviacao) ((Opcao) cmbFormato.getSelectedItem()).valor, false, false, via, motivos);
                    break;
                case DOC_FT:
                    new ListaVenda2(d.codigo, DVML.Abreviacao.FA, false, false, via, motivos);
                    break;
                case DOC_RC:
                    new ListaVenda2(d.codigo, DVML.Abreviacao.RC, false, false, via, motivos);
                    break;
                case DOC_NC:
                    new ListaNotasDebito(d.codigo, DVML.Abreviacao.NC, false, true, new HashMap(), motivos);
                    break;
                default:
                    new ListaVendaGeral(d.codigo, DVML.getAbreviacao(d.fkDocumento), false, false, via, motivos);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.showMessageDialog(this, "Não foi possível reimprimir " + d.codFact + ":\n" + e.getMessage(),
                    "Reimprimir", JOptionPane.ERROR_MESSAGE);
        } finally {
            setCursor(antes);
        }
    }

    private static String motivosIsencao(int codigoVenda) {
        EntityManager em = JPAEntityMannagerFactoryUtil.em.createEntityManager();
        try {
            TbVenda v = em.find(TbVenda.class, codigoVenda);
            return v == null ? "" : MetodosUtil.getMotivoIsensaoProdutos(MetodosUtil.getProdutosIsentos(v.getTbItemVendaList()));
        } finally {
            em.close();
        }
    }

    // =====================================================================
    // RELATÓRIOS (iReport): todos usam os documentos da lista
    // =====================================================================
    private static final String[][] RELATORIOS = {
        {"Lista de documentos (horizontal)", "Todos os documentos da lista, com a situação de cada um · A4 deitada"},
        {"Mapa do IVA", "Incidência e IVA por documento e por taxa (FR + FT − notas de crédito)"},
        {"Recebimentos por forma de pagamento", "FR e recibos, por forma de pagamento e por operador"},
        {"Resumo diário", "Um dia por linha: vendas, IVA, recebido, notas de crédito e por receber"},
        {"Extrato do cliente", "Débitos, créditos e saldo do cliente indicado no filtro"},
        {"Lista de documentos (vertical)", "A mesma lista em A4 ao alto"},
        {"Geral: vendas menos notas de crédito (horizontal)", "Todas as FR e FT do período, subtraídas das notas de crédito · A4 deitada"},
        {"Geral: vendas menos notas de crédito (vertical)", "O mesmo relatório em A4 ao alto"}};
    private static final int LISTA_V = 5, GERAL = 6, GERAL_V = 7;
    /** Ordem no menu (os números são as posições em RELATORIOS). */
    private static final int[] ORDEM = {GERAL, GERAL_V, 0, LISTA_V, 1, 2, 3, 4};

    private void menuRelatorios(Component origem) {
        JPopupMenu menu = new JPopupMenu();
        for (int i : ORDEM) {
            final int tipo = i;
            JMenuItem it = new JMenuItem("<html><b>" + RELATORIOS[i][0] + "</b><br><font color='#64748b'>" + RELATORIOS[i][1] + "</font></html>");
            it.setFont(EstiloUI.FONTE);
            it.addActionListener(e -> imprimirRelatorio(tipo));
            menu.add(it);
        }
        menu.show(origem, 0, -menu.getPreferredSize().height);
    }

    private void imprimirRelatorio(int tipo) {
        if (docs.isEmpty() && tipo != GERAL && tipo != GERAL_V) {
            Mensagem.showMessageDialog(this, "Não há documentos na lista.");
            return;
        }
        if (tipo == 4 && !umSoCliente()) {
            Mensagem.showMessageDialog(this, "O extracto é de um só cliente.\nEscreva o nome ou o NIF no filtro \"Cliente\", pesquise,\n"
                    + "e confirme que a lista só tem documentos desse cliente.", RELATORIOS[4][0], JOptionPane.INFORMATION_MESSAGE);
            txtCliente.requestFocus();
            return;
        }
        Cursor antes = getCursor();
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            JasperPrint jp = relatorio(tipo);
            if (jp == null) {
                setCursor(antes);
                Mensagem.showMessageDialog(this, "Não há vendas nem notas de crédito com estes filtros.");
                return;
            }
            JDialog dlg = new JDialog(this, RELATORIOS[tipo][0], java.awt.Dialog.ModalityType.DOCUMENT_MODAL);
            dlg.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            dlg.getContentPane().add(new net.sf.jasperreports.view.JRViewer(jp));
            java.awt.Rectangle ecra = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            dlg.setSize(Math.min(1100, ecra.width - 20), ecra.height * 9 / 10);
            dlg.setLocationRelativeTo(this);
            setCursor(antes);
            dlg.setVisible(true);
        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.showMessageDialog(this, "Não foi possível gerar o relatório:\n" + e.getMessage(), RELATORIOS[tipo][0],
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            setCursor(antes);
        }
    }

    JasperPrint relatorio(int tipo) throws Exception {
        switch (tipo) {
            case 1: return mapaIva();
            case 2: return recebimentos();
            case 3: return resumoDiario();
            case 4: return extratoCliente();
            case LISTA_V: return listaDocumentos(true);
            case GERAL: return geral(false);
            case GERAL_V: return geral(true);
            default: return listaDocumentos(false);
        }
    }

    private boolean umSoCliente() {
        Set<Integer> c = new java.util.HashSet<>();
        for (Doc d : docs) {
            c.add(d.codigoCliente);
        }
        return !filtro.cliente.isEmpty() && c.size() == 1;
    }

    private RelatorioTabelaWeb novoRelatorio(String titulo) {
        RelatorioTabelaWeb r = new RelatorioTabelaWeb(titulo).filtro(descricaoFiltro);
        try {
            TbDadosInstituicao d = (TbDadosInstituicao) new DadosInstituicaoController(conexao).findById(1);
            r.parametro("EMPRESA_NOME", VendasGeraisDados.texto(d.getNome()));
            r.parametro("EMPRESA_NIF", VendasGeraisDados.texto(d.getNif()));
            r.parametro("EMPRESA_ENDERECO", VendasGeraisDados.texto(d.getEnderecos()));
            r.parametro("EMPRESA_TELEFONE", VendasGeraisDados.texto(d.getTelefone()));
            r.parametro("EMPRESA_EMAIL", VendasGeraisDados.texto(d.getEmail()));
        } catch (Exception e) {
            // sem dados da empresa: o relatório sai na mesma
            e.printStackTrace();
        }
        return r;
    }

    private String tituloLista() {
        if (!filtro.numero.isEmpty()) {
            return "Documento e documentos ligados";
        }
        java.util.Collection<Integer> t = filtro.tipos;
        if (t.size() == botoesTipo.size()) {
            return TITULO;
        }
        if (t.size() == 1) {
            switch (t.iterator().next()) {
                case DOC_FR: return "Facturas/Recibo (FR)";
                case DOC_FT: return "Facturas (FT)";
                case DOC_RC: return "Recibos (RC)";
                case DOC_NC: return "Notas de Crédito (NC)";
                default: return "Proformas (PP)";
            }
        }
        return "Vendas (" + siglas(t) + ")";
    }

    private static Coluna forte(String titulo, String campo, int largura, String cor) {
        return new Coluna(titulo, campo, largura, true, true, cor);
    }

    /** Ao alto não cabem o armazém e o vencimento em colunas: vão na segunda linha. */
    JasperPrint listaDocumentos(boolean vertical) throws Exception {
        RelatorioTabelaWeb r = novoRelatorio(tituloLista()).vertical(vertical)
                .coluna(new Coluna("Documento", "doc", vertical ? 65 : 76, false, true, null))
                .coluna(Coluna.texto("Tipo", "tipo", 26))
                .coluna(Coluna.texto("Data", "data", vertical ? 66 : 74))
                .coluna(Coluna.texto("Cliente", "cliente", vertical ? 104 : 160));
        if (!vertical) {
            r.coluna(Coluna.texto("Armazém", "armazem", 74)).coluna(Coluna.texto("Vencimento", "vencimento", 54));
        }
        r.coluna(Coluna.numero("IVA", "iva", vertical ? 54 : 62))
                .coluna(forte("Total", "total", vertical ? 63 : 74, null))
                .coluna(new Coluna("Pago", "pago", vertical ? 63 : 74, true, false, "#15803D"))
                .coluna(forte("Em dívida", "divida", vertical ? 60 : 72, "#B91C1C"))
                .coluna(new Coluna("Lucro", "lucro", vertical ? 59 : 68, true, false, "#B45309"))
                .segundaLinha("situacao", 3, "cor", "info", 5);
        Totais t = VendasGeraisDados.totais(docs);
        java.util.Collection<Integer> s = filtro.tipos;
        List<String[]> k = new ArrayList<>();
        if (s.contains(DOC_FR) && s.contains(DOC_FT) && s.contains(DOC_NC)) {
            k.add(new String[]{"Vendas líquidas", m(t.vendas), "FR + FT − NC", "#0F2E5A"});
        }
        if (s.contains(DOC_FR) || s.contains(DOC_FT)) {
            k.add(new String[]{"Lucro", m(t.lucro), "margem " + pct(t.lucro, t.vendas - t.iva) + " (sem IVA)", "#B45309"});
        }
        if (s.contains(DOC_FR) && s.contains(DOC_FT)) {
            k.add(new String[]{"Facturado (FR + FT)", m(t.facturado), t.nFacturado + " documento(s) válidos", "#2584EB"});
        }
        if (s.contains(DOC_FR) && s.contains(DOC_RC)) {
            k.add(new String[]{"Recebido (FR + RC)", m(t.recebido), t.nRecebido + " documento(s)", "#16A34A"});
        }
        if (s.contains(DOC_FT)) {
            k.add(new String[]{"Por receber (FT)", m(t.divida), t.nDivida + " em aberto · vencido " + m(t.vencido), "#DC2626"});
        }
        if (s.contains(DOC_NC)) {
            k.add(new String[]{"Notas de crédito (NC)", m(t.nc), t.nNC + " nota(s)", "#7C3AED"});
        }
        if (s.contains(DOC_FR)) {
            k.add(new String[]{"Facturas/Recibo (FR)", m(t.fr), t.nFR + " documento(s) · a pronto", "#0891B2"});
        }
        if (s.contains(DOC_FT)) {
            k.add(new String[]{"Facturas (FT)", m(t.ft), t.nFT + " documento(s)", "#0062B2"});
        }
        if (s.contains(DOC_RC)) {
            k.add(new String[]{"Recibos (RC)", m(t.rc), t.nRC + " recibo(s)", "#15803D"});
        }
        if (s.contains(DOC_PP)) {
            k.add(new String[]{"Proformas (PP)", m(t.pp), t.nPP + " · não são vendas", "#64748B"});
        }
        for (int i = 0; i < Math.min(6, k.size()); i++) {
            r.kpi(k.get(i)[0], k.get(i)[1], k.get(i)[2], k.get(i)[3]);
        }
        Map<String, double[]> porTipo = new LinkedHashMap<>(), porSituacao = new LinkedHashMap<>();
        String[] nomes = {"Proformas", "Pagos / recibos", "Por pagar", "Pagos em parte", "Anulados e notas de crédito"};
        for (Doc d : docs) {
            String info = (d.origem.isEmpty() ? "" : d.origem + "   ·   ") + "Operador: " + d.operador
                    + (vertical && d.vencimento != null ? "   ·   Vence: " + formatar(d.vencimento, DATA) : "")
                    + (vertical && armazens.size() > 1 ? "   ·   " + d.armazem : "")
                    + (d.aMais > 0 ? "   ·   recibos a mais: " + m(d.aMais) : "");
            r.linha(linha("doc", d.codFact, "tipo", d.tipo, "data", formatar(d.data, DATA_HORA), "cliente", d.cliente,
                    "armazem", d.armazem, "vencimento", formatar(d.vencimento, DATA), "iva", d.fkDocumento == DOC_RC ? null : d.iva,
                    "total", d.fkDocumento == DOC_RC ? null : d.total, "pago", d.pago == 0 ? null : d.pago,
                    "divida", d.divida == 0 ? null : d.divida, "situacao", d.situacao + (d.fkDocumento == DOC_PP ? " " + m(d.total) : ""),
                    "cor", d.cor, "info", info, "lucro", temLucro(d) ? d.lucro : null));
            acumular(porTipo, d.tipo, d.total);
            acumular(porSituacao, nomes[d.cor], d.total);
        }
        r.totais(textos("cliente", "TOTAL (FR + FT − NC)", "iva", m(t.iva), "total", m(t.vendas), "pago", m(t.recebido), "divida", m(t.divida), "lucro", m(t.lucro)));
        if (filtro.numero.isEmpty() && s.contains(DOC_FR) && s.contains(DOC_FT) && s.contains(DOC_RC) && s.contains(DOC_NC)) {
            conferencia(r, t);
        }
        r.resumo(quadro("Totais por tipo de documento", "Tipo", porTipo, 0));
        r.resumo(quadro("Totais por situação", "Situação", porSituacao, 0));
        r.legenda("<style forecolor=\"#15803D\" isBold=\"true\">Pago</style> — Factura/Recibo (a pronto) ou Factura liquidada por recibo; o recibo mostra o valor na coluna Pago.   "
                + "<style forecolor=\"#C2410C\" isBold=\"true\">Pago em parte</style> — os recibos ainda não cobrem o total.   "
                + "<style forecolor=\"#B91C1C\" isBold=\"true\">Por pagar</style> — Factura sem recibo.\n"
                + "<style forecolor=\"#7C3AED\" isBold=\"true\">Anulado</style> — abatido por nota de crédito do mesmo valor. "
                + "<b>Rectificado</b> — a nota de crédito é só de uma parte: o resto continua a contar. As proformas não são vendas.\n"
                + "Total da coluna Pago = FR + recibos: o que as FT mostram como pago não se soma outra vez, porque já está nos recibos. " + legendaLucro(t.nSemCusto));
        return r.gerar();
    }

    /**
     * Geral: todas as vendas (FR + FT) subtraídas das notas de crédito. Usa o
     * período, o armazém, o cliente e o operador do ecrã; os tipos, a situação
     * e a forma de pagamento não contam, para o resultado ser sempre o das
     * vendas líquidas. Devolve null se não houver nada.
     */
    JasperPrint geral(boolean vertical) throws Exception {
        List<Doc> lista = docs;
        if (filtro.numero.isEmpty()) {
            Filtro f = new Filtro();
            f.de = filtro.de;
            f.ate = filtro.ate;
            f.armazens = filtro.armazens;
            f.cliente = filtro.cliente;
            f.operador = filtro.operador;
            f.tipos = java.util.Arrays.asList(DOC_FR, DOC_FT, DOC_NC);
            try (Connection cn = BDConexao.novaLigacao()) {
                lista = VendasGeraisDados.consultar(cn, f);
            }
        }
        RelatorioTabelaWeb r = novoRelatorio("Geral de Vendas").vertical(vertical)
                .filtro(filtro.numero.isEmpty() ? descricaoBase : descricaoFiltro)
                .coluna(new Coluna("Documento", "doc", vertical ? 66 : 78, false, true, null))
                .coluna(Coluna.texto("Tipo", "tipo", 26))
                .coluna(Coluna.texto("Data", "data", vertical ? 66 : 76))
                .coluna(Coluna.texto("Cliente", "cliente", vertical ? 92 : 170));
        if (!vertical) {
            r.coluna(Coluna.texto("Operador", "operador", 100));
        }
        r.coluna(Coluna.numero("IVA", "iva", vertical ? 54 : 66))
                .coluna(new Coluna("Vendas", "vendas", vertical ? 65 : 74, true, false, null))
                .coluna(new Coluna("Nota de crédito", "nota", vertical ? 62 : 70, true, false, "#7C3AED"))
                .coluna(forte("Líquido", "liquido", vertical ? 65 : 74, "#0F2E5A"))
                .coluna(new Coluna("Lucro", "lucro", vertical ? 61 : 70, true, true, "#B45309"));
        double vendas = 0, notas = 0, iva = 0, lucro = 0;
        int nVendas = 0, nNotas = 0, semCusto = 0;
        Map<String, double[]> porTipo = new LinkedHashMap<>(), porOperador = new TreeMap<>();
        for (Doc d : lista) {
            if (!d.contaNasVendas) {
                continue;
            }
            boolean nota = d.fkDocumento == DOC_NC;
            if (nota) {
                notas += d.total;
                nNotas++;
            } else {
                vendas += d.total;
                nVendas++;
            }
            iva += d.iva;
            lucro += d.lucro;
            semCusto += d.semCusto;
            acumular(porTipo, nota ? "Notas de crédito (NC)" : d.fkDocumento == DOC_FR ? "Facturas/Recibo (FR)" : "Facturas (FT)", d.total);
            acumular(porOperador, d.operador.isEmpty() ? "—" : d.operador, d.total);
            r.linha(linha("doc", d.codFact, "tipo", d.tipo, "data", formatar(d.data, DATA_HORA),
                    "cliente", d.cliente + (nota && !d.origem.isEmpty() ? " (" + d.origem + ")" : ""), "operador", d.operador,
                    "iva", d.iva, "vendas", nota ? null : d.total, "nota", nota ? d.total : null, "liquido", d.total, "lucro", d.lucro));
        }
        if (nVendas + nNotas == 0) {
            return null;
        }
        r.kpi("Vendas (FR + FT)", m(vendas), nVendas + " documento(s)", "#2584EB")
                .kpi("Notas de crédito (NC)", m(notas), nNotas + " nota(s) a subtrair", "#7C3AED")
                .kpi("Geral: vendas − NC", m(vendas + notas), "IVA incluído: " + m(iva), "#0F2E5A")
                .kpi("Lucro", m(lucro), "margem " + pct(lucro, vendas + notas - iva) + " das vendas sem IVA", "#B45309");
        r.totais(textos("cliente", "TOTAL GERAL", "iva", m(iva), "vendas", m(vendas), "nota", m(notas), "liquido", m(vendas + notas), "lucro", m(lucro)));
        r.resumo(quadro("Por tipo de documento", "Tipo", porTipo, 0));
        r.resumo(quadro("Líquido por operador", "Operador", porOperador, 0));
        r.legenda("<b>Geral</b> = todas as Facturas/Recibo e Facturas do período, subtraídas das <style forecolor=\"#7C3AED\" isBold=\"true\">notas de crédito</style>"
                + " do mesmo período. Os recibos não entram, porque são o pagamento de Facturas já contadas; as proformas não são vendas."
                + " Facturas anuladas sem nota de crédito ficam de fora.\n" + legendaLucro(semCusto));
        return r.gerar();
    }

    /** Vendas líquidas = recebido + por receber, com cada diferença explicada (as parcelas somam exactamente). */
    private void conferencia(RelatorioTabelaWeb r, Totais t) {
        double pagoFT = 0, abatido = 0, notasVendas = 0;
        for (Doc d : docs) {
            if (d.fkDocumento == DOC_FT && !d.anulado) {
                pagoFT += d.pago;
            }
            if (d.venda() && d.contaNasVendas) {
                abatido += d.total - d.facturado();
            }
            if (d.fkDocumento == DOC_NC && d.contaNasVendas) {
                notasVendas += d.total;
            }
        }
        double soma = t.recebido + t.divida, dif = arred(t.vendas - soma);
        double notasForaDoPeriodo = arred(abatido + notasVendas), recibos = arred(pagoFT - t.rc);
        List<String[]> l = new ArrayList<>();
        l.add(new String[]{"Vendas líquidas (FR + FT − NC), igual ao TOTAL acima", m(t.vendas), "", "#0F2E5A"});
        l.add(new String[]{"Recebido (FR + RC)", m(t.recebido), "s"});
        l.add(new String[]{"+ Por receber (FT)", m(t.divida), "s"});
        l.add(new String[]{"= Recebido + por receber", m(soma), "t"});
        l.add(new String[]{Math.abs(dif) < 0.05 ? "Diferença: nenhuma, confere" : "Diferença", m(dif), "t",
            Math.abs(dif) < 0.05 ? "#15803D" : "#B91C1C"});
        if (Math.abs(recibos) >= 0.05) {
            l.add(new String[]{"Pago nas FT da lista menos os recibos da lista", m(recibos), "s"});
        }
        if (Math.abs(notasForaDoPeriodo) >= 0.05) {
            l.add(new String[]{"Notas de crédito com o documento de origem noutro período (ou o contrário)", m(notasForaDoPeriodo), "s"});
        }
        r.conferencia("Conferência", l, "A diferença dos recibos aparece quando uma FT desta lista foi paga noutro período, quando um recibo desta lista"
                + " paga uma FT de outro período, ou quando os recibos passam do valor da FT.");
    }

    /** FR + FT − NC. Anulados sem nota de crédito não entram. */
    JasperPrint mapaIva() throws Exception {
        Map<Integer, String> motivos = new HashMap<>();
        Map<Integer, List<double[]>> taxas;
        try (Connection cn = BDConexao.novaLigacao()) {
            taxas = VendasGeraisDados.taxas(cn, docs, motivos);
        }
        RelatorioTabelaWeb r = novoRelatorio("Mapa do IVA")
                .coluna(Coluna.texto("Documento", "doc", 100)).coluna(Coluna.texto("Tipo", "tipo", 30))
                .coluna(Coluna.texto("Data", "data", 80)).coluna(Coluna.texto("Cliente", "cliente", 250))
                .coluna(Coluna.texto("Taxa", "taxa", 80)).coluna(Coluna.numero("Incidência", "incidencia", 90))
                .coluna(forte("IVA", "iva", 80, "#1D4ED8")).coluna(forte("Total", "total", 92, null));
        double inc = 0, liquidado = 0, regularizado = 0, tot = 0;
        int n = 0;
        Map<Double, double[]> porTaxa = new TreeMap<>(); // taxa -> [linhas, incidência, iva, total]
        Map<String, double[]> isencoes = new LinkedHashMap<>();
        for (Doc d : docs) {
            if (!d.contaNasVendas) {
                continue;
            }
            double sinal = d.fkDocumento == DOC_NC ? -1 : 1;
            List<double[]> itens = taxas.getOrDefault(d.codigo, new ArrayList<>());
            StringBuilder nomes = new StringBuilder();
            double iva = 0;
            for (double[] it : itens) {
                double incidencia = it[1] / (1 + it[0] / 100d);
                iva += it[1] - incidencia;
                nomes.append(nomes.length() > 0 ? " + " : "").append(taxa(it[0]));
                double[] v = porTaxa.computeIfAbsent(it[0], k -> new double[4]);
                v[0]++;
                v[1] += sinal * incidencia;
                v[2] += sinal * (it[1] - incidencia);
                v[3] += sinal * it[1];
                if (it[0] == 0) {
                    acumular(isencoes, motivos.getOrDefault(d.codigo, "Sem motivo indicado"), sinal * it[1]);
                }
            }
            iva *= sinal;
            n++;
            tot += d.total;
            inc += d.total - iva;
            if (sinal > 0) {
                liquidado += iva;
            } else {
                regularizado -= iva;
            }
            r.linha(linha("doc", d.codFact, "tipo", d.tipo, "data", formatar(d.data, DATA_HORA), "cliente", d.cliente,
                    "taxa", nomes.toString(), "incidencia", d.total - iva, "iva", iva, "total", d.total));
        }
        r.kpi("Incidência (base tributável)", m(inc), n + " documento(s)", "#2584EB")
                .kpi("IVA liquidado (FR + FT)", m(liquidado), "nas facturas", "#1D4ED8")
                .kpi("IVA regularizado (NC)", m(regularizado), "notas de crédito", "#7C3AED")
                .kpi("IVA a entregar", m(liquidado - regularizado), "liquidado − regularizado", "#DC2626")
                .kpi("Total com IVA", m(tot), "FR + FT − NC", "#16A34A");
        r.totais(textos("cliente", "TOTAL", "incidencia", m(inc), "iva", m(liquidado - regularizado), "total", m(tot)));
        Resumo rt = new Resumo("Por taxa de IVA", new String[]{"Taxa", "Documentos", "Incidência", "IVA", "Total"},
                new int[]{70, 60, 90, 80, 90}, new boolean[]{false, true, true, true, true});
        for (Map.Entry<Double, double[]> e : porTaxa.entrySet()) {
            double[] v = e.getValue();
            rt.linha(taxa(e.getKey()), String.valueOf((int) v[0]), m(v[1]), m(v[2]), m(v[3]));
        }
        r.resumo(rt);
        r.resumo(quadro("Isenções (taxa 0%)", "Motivo de isenção", isencoes, 0));
        r.legenda("O IVA é calculado pelas linhas de cada documento. As facturas anuladas aparecem, e a sua <style forecolor=\"#7C3AED\" isBold=\"true\">nota de crédito</style>"
                + " abate-as com valores negativos. Recibos e proformas não entram.");
        return r.gerar();
    }

    private static String taxa(double t) {
        return t == 0 ? "Isento" : new DecimalFormat("0.##", new DecimalFormatSymbols(PT)).format(t) + "%";
    }

    /** Dinheiro que entrou: FR válidas e recibos, por forma de pagamento e por operador. */
    JasperPrint recebimentos() throws Exception {
        Map<Integer, Map<String, Double>> formas;
        try (Connection cn = BDConexao.novaLigacao()) {
            formas = VendasGeraisDados.formas(cn, docs);
        }
        RelatorioTabelaWeb r = novoRelatorio("Recebimentos por Forma de Pagamento")
                .coluna(Coluna.texto("Documento", "doc", 100)).coluna(Coluna.texto("Tipo", "tipo", 30))
                .coluna(Coluna.texto("Data", "data", 80)).coluna(Coluna.texto("Cliente", "cliente", 210))
                .coluna(Coluna.texto("Forma(s) de pagamento", "formas", 170)).coluna(Coluna.texto("Operador", "operador", 120))
                .coluna(forte("Recebido", "valor", 92, "#15803D"));
        double total = 0;
        int n = 0;
        Map<String, double[]> porForma = new LinkedHashMap<>(), porOperador = new TreeMap<>();
        for (Doc d : docs) {
            double valor = d.recebido();
            if (valor == 0) {
                continue;
            }
            n++;
            total += valor;
            Map<String, Double> f = formas.get(d.codigo);
            double soma = 0;
            if (f != null) {
                for (double v : f.values()) {
                    soma += v;
                }
            }
            // as formas somam sempre o valor recebido: o que faltar ou sobrar fica à vista
            if (f == null) {
                acumular(porForma, "Não indicada", valor);
            } else {
                for (Map.Entry<String, Double> e : f.entrySet()) {
                    acumular(porForma, e.getKey(), e.getValue());
                }
                if (Math.abs(valor - soma) >= 0.05) {
                    acumular(porForma, "Diferença para o documento", valor - soma);
                }
            }
            acumular(porOperador, d.operador.isEmpty() ? "—" : d.operador, valor);
            r.linha(linha("doc", d.codFact, "tipo", d.tipo, "data", formatar(d.data, DATA_HORA), "cliente", d.cliente,
                    "formas", f == null ? "Não indicada" : String.join(" + ", f.keySet()), "operador", d.operador, "valor", valor));
        }
        Map<String, double[]> ordenadas = ordenar(porForma);
        r.kpi("Total recebido", m(total), n + " recebimento(s)", "#16A34A");
        String[] cores = {"#2584EB", "#0891B2", "#F59E0B"};
        int i = 0;
        for (Map.Entry<String, double[]> e : ordenadas.entrySet()) {
            if (i < cores.length) {
                r.kpi(e.getKey(), m(e.getValue()[1]), pct(e.getValue()[1], total) + " · " + (int) e.getValue()[0] + " pagamento(s)", cores[i++]);
            }
        }
        r.totais(textos("cliente", "TOTAL", "valor", m(total)));
        r.resumo(quadro("Por forma de pagamento", "Forma", ordenadas, total));
        r.resumo(quadro("Por operador", "Operador", porOperador, total));
        r.legenda("Recebido = <b>Facturas/Recibo</b> válidas + <b>Recibos</b>. As Facturas (FT) só contam quando o recibo é emitido."
                + " A forma de pagamento vem do registo de cada documento, já sem o troco.");
        return r.gerar();
    }

    JasperPrint resumoDiario() throws Exception {
        int semCusto = 0;
        Map<String, double[]> dias = new LinkedHashMap<>(); // [docs, vendas, iva, recebido, notas, dívida, lucro]
        Map<String, double[]> porArmazem = new TreeMap<>(), porOperador = new TreeMap<>();
        for (Doc d : docs) {
            if (d.fkDocumento == DOC_PP) {
                continue;
            }
            double[] v = dias.computeIfAbsent(d.data == null ? "—" : formatar(d.data, DATA), k -> new double[7]);
            v[0]++;
            if (d.contaNasVendas) {
                v[1] += d.total;
                v[2] += d.iva;
                v[6] += d.lucro;
                semCusto += d.semCusto;
                acumular(porArmazem, d.armazem.isEmpty() ? "—" : d.armazem, d.total);
                acumular(porOperador, d.operador.isEmpty() ? "—" : d.operador, d.total);
            }
            v[3] += d.recebido();
            v[4] += d.fkDocumento == DOC_NC ? d.total : 0;
            v[5] += d.divida;
        }
        RelatorioTabelaWeb r = novoRelatorio("Resumo Diário de Vendas")
                .coluna(new Coluna("Dia", "dia", 110, false, true, null)).coluna(Coluna.inteiro("Documentos", "docs", 80))
                .coluna(forte("Vendas (FR + FT − NC)", "vendas", 130, "#1D4ED8")).coluna(Coluna.numero("IVA", "iva", 100))
                .coluna(new Coluna("Lucro", "lucro", 110, true, true, "#B45309"))
                .coluna(new Coluna("Recebido (FR + RC)", "recebido", 130, true, false, "#15803D"))
                .coluna(new Coluna("Notas de crédito", "notas", 120, true, false, "#7C3AED"))
                .coluna(new Coluna("Por receber (FT)", "divida", 120, true, false, "#B91C1C"));
        double[] t = new double[7];
        for (Map.Entry<String, double[]> e : dias.entrySet()) {
            double[] v = e.getValue();
            for (int i = 0; i < t.length; i++) {
                t[i] += v[i];
            }
            r.linha(linha("dia", e.getKey(), "docs", v[0], "vendas", v[1], "iva", v[2], "recebido", v[3], "notas", v[4], "divida", v[5], "lucro", v[6]));
        }
        r.kpi("Dias com movimento", String.valueOf(dias.size()), (int) t[0] + " documento(s)", "#2584EB")
                .kpi("Vendas líquidas", m(t[1]), "média " + m(dias.isEmpty() ? 0 : t[1] / dias.size()) + " / dia", "#1D4ED8")
                .kpi("Lucro", m(t[6]), "margem " + pct(t[6], t[1] - t[2]), "#B45309")
                .kpi("Recebido", m(t[3]), "FR + recibos", "#16A34A")
                .kpi("Notas de crédito", m(t[4]), "já descontadas nas vendas", "#7C3AED")
                .kpi("Por receber (FT)", m(t[5]), "o que falta hoje", "#DC2626");
        r.totais(textos("dia", "TOTAL", "docs", String.valueOf((int) t[0]), "vendas", m(t[1]), "iva", m(t[2]), "recebido", m(t[3]),
                "notas", m(t[4]), "divida", m(t[5]), "lucro", m(t[6])));
        r.resumo(quadro("Vendas por armazém", "Armazém", porArmazem, t[1]));
        r.resumo(quadro("Vendas por operador", "Operador", porOperador, t[1]));
        r.legenda("<b>Vendas</b> = FR + FT − notas de crédito do dia. <b>Recebido</b> = FR + recibos do dia."
                + " <b>Por receber</b> = o que ainda falta receber das FT emitidas nesse dia. " + legendaLucro(semCusto));
        return r.gerar();
    }

    /** Conta corrente de um só cliente, com o saldo anterior ao período. */
    JasperPrint extratoCliente() throws Exception {
        // o extracto precisa de todos os movimentos do cliente: não herda tipos, situação, operador nem forma de pagamento
        Filtro f = new Filtro();
        f.armazens = new ArrayList<>(armazens);
        f.tipos = java.util.Arrays.asList(DOC_FR, DOC_FT, DOC_RC, DOC_NC);
        f.cliente = filtro.cliente;
        f.codigoCliente = docs.get(0).codigoCliente;
        f.de = filtro.de;
        f.ate = filtro.ate;
        List<Doc> movimentos;
        double anterior = 0;
        try (Connection cn = BDConexao.novaLigacao()) {
            movimentos = VendasGeraisDados.consultar(cn, f);
            Calendar c = Calendar.getInstance();
            c.setTime(filtro.de);
            c.add(Calendar.DAY_OF_MONTH, -1);
            f.de = null;
            f.ate = c.getTime();
            for (Doc d : VendasGeraisDados.consultar(cn, f)) {
                double[] v = VendasGeraisDados.conta(d);
                anterior += v[0] - v[1];
            }
        }
        anterior = arred(anterior);
        RelatorioTabelaWeb r = novoRelatorio("Extrato do Cliente")
                .filtro(docs.get(0).cliente + " · " + formatar(filtro.de, DATA) + " a " + formatar(filtro.ate, DATA))
                .coluna(Coluna.texto("Data", "data", 80)).coluna(new Coluna("Documento", "doc", 100, false, true, null))
                .coluna(Coluna.texto("Tipo", "tipo", 30)).coluna(Coluna.texto("Descrição", "descricao", 270))
                .coluna(Coluna.texto("Vencimento", "vencimento", 60))
                .coluna(new Coluna("Débito", "debito", 85, true, false, "#B91C1C"))
                .coluna(new Coluna("Crédito", "credito", 85, true, false, "#15803D"))
                .coluna(forte("Saldo", "saldo", 92, "#0F2E5A"));
        double saldo = anterior, deb = 0, cred = 0;
        r.linha(linha("data", formatar(filtro.de, DATA), "doc", "", "tipo", "", "descricao", "Saldo anterior ao período",
                "vencimento", "", "saldo", anterior));
        int n = 0;
        for (Doc d : movimentos) {
            double[] v = VendasGeraisDados.conta(d);
            if (v[0] == 0 && v[1] == 0) {
                continue;
            }
            n++;
            deb += v[0];
            cred += v[1];
            saldo += v[0] - v[1];
            String desc = d.fkDocumento == DOC_FR ? "Factura/Recibo, paga no acto" : d.fkDocumento == DOC_FT ? "Factura"
                    : d.fkDocumento == DOC_RC ? "Recibo" : d.tipoOrigem == DOC_FR ? "Nota de crédito, valor devolvido" : "Nota de crédito";
            r.linha(linha("data", formatar(d.data, DATA_HORA), "doc", d.codFact, "tipo", d.tipo,
                    "descricao", desc + (d.origem.isEmpty() ? "" : " · " + d.origem), "vencimento", formatar(d.vencimento, DATA),
                    "debito", v[0] == 0 ? null : v[0], "credito", v[1] == 0 ? null : v[1], "saldo", arred(saldo)));
        }
        r.kpi("Saldo anterior", m(anterior), "antes de " + formatar(filtro.de, DATA), "#64748B")
                .kpi("Débitos", m(deb), "facturas no período", "#DC2626")
                .kpi("Créditos", m(cred), "pagamentos e notas de crédito", "#16A34A")
                .kpi("Saldo", m(saldo), saldo < -0.05 ? "a favor do cliente" : "a pagar · " + n + " movimento(s)", "#0F2E5A");
        r.totais(textos("descricao", "TOTAIS", "debito", m(deb), "credito", m(cred), "saldo", m(saldo)));
        r.legenda("<style forecolor=\"#B91C1C\" isBold=\"true\">Débito</style> — facturas emitidas (FR e FT). "
                + "<style forecolor=\"#15803D\" isBold=\"true\">Crédito</style> — FR (paga no acto), recibos e notas de crédito. "
                + "Uma FR aparece nos dois lados (o saldo não muda); uma FT só no débito, até ao recibo. Saldo negativo: o cliente pagou a mais.");
        return r.gerar();
    }

    // ---------------------------------------------------------------------
    private static boolean temLucro(Doc d) {
        return (d.venda() || d.fkDocumento == DOC_NC) && d.contaNasVendas;
    }

    private static String legendaLucro(int semCusto) {
        return "<style forecolor=\"#B45309\" isBold=\"true\">Lucro</style> = vendas sem IVA menos o preço de compra dos produtos; a nota de crédito retira o lucro da venda que abate."
                + (semCusto > 0 ? " <b>Atenção:</b> " + semCusto + " linha(s) sem preço de compra contam como lucro inteiro." : "");
    }

    private static String m(double v) {
        return MOEDA.format(Math.abs(v) < 0.005 ? 0 : v);
    }

    private static String pct(double parte, double total) {
        return total == 0 ? "0%" : String.format(PT, "%.1f%%", parte * 100 / total);
    }

    private static void acumular(Map<String, double[]> mapa, String chave, double valor) {
        double[] v = mapa.computeIfAbsent(chave, k -> new double[2]);
        v[0]++;
        v[1] += valor;
    }

    private static Map<String, double[]> ordenar(Map<String, double[]> mapa) {
        List<Map.Entry<String, double[]>> l = new ArrayList<>(mapa.entrySet());
        l.sort((a, b) -> Double.compare(b.getValue()[1], a.getValue()[1]));
        Map<String, double[]> r = new LinkedHashMap<>();
        l.forEach(e -> r.put(e.getKey(), e.getValue()));
        return r;
    }

    /** Quadro {nome, documentos, valor[, %]}; a percentagem só aparece com total. */
    private static Resumo quadro(String titulo, String nome, Map<String, double[]> mapa, double total) {
        boolean comPct = total != 0;
        Resumo q = comPct
                ? new Resumo(titulo, new String[]{nome, "Documentos", "Valor", "%"}, new int[]{150, 70, 100, 60}, new boolean[]{false, true, true, true})
                : new Resumo(titulo, new String[]{nome, "Documentos", "Valor"}, new int[]{190, 80, 120}, new boolean[]{false, true, true});
        for (Map.Entry<String, double[]> e : mapa.entrySet()) {
            String docs = String.valueOf((int) e.getValue()[0]), valor = m(e.getValue()[1]);
            if (comPct) {
                q.linha(e.getKey(), docs, valor, pct(e.getValue()[1], total));
            } else {
                q.linha(e.getKey(), docs, valor);
            }
        }
        if (mapa.isEmpty()) {
            q.linha("Sem valores", "", "", "");
        }
        return q;
    }

    private static Map<String, Object> linha(Object... kv) {
        Map<String, Object> l = new HashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            l.put((String) kv[i], kv[i + 1]);
        }
        return l;
    }

    private static Map<String, String> textos(String... kv) {
        Map<String, String> l = new HashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            l.put(kv[i], kv[i + 1]);
        }
        return l;
    }

    // =====================================================================
    // TABELA
    // =====================================================================
    private static final String[] COLUNAS = {"Documento", "Tipo", "Data", "Cliente", "Armazém", "Operador", "Vencimento",
        "IVA", "Total", "Pago", "Em dívida", "Lucro", "Situação", "Origem / ligação"};
    private static final int C_DATA = 2, C_VENC = 6, C_IVA = 7, C_TOTAL = 8, C_PAGO = 9, C_DIVIDA = 10, C_LUCRO = 11, C_SITUACAO = 12;

    private final class ModeloDocs extends AbstractTableModel {

        @Override
        public int getRowCount() {
            return docs.size();
        }

        @Override
        public int getColumnCount() {
            return COLUNAS.length;
        }

        @Override
        public String getColumnName(int c) {
            return COLUNAS[c];
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return c == C_DATA || c == C_VENC ? Date.class : c >= C_IVA && c <= C_LUCRO ? Double.class : String.class;
        }

        @Override
        public Object getValueAt(int r, int c) {
            Doc d = docs.get(r);
            switch (c) {
                case 0: return d.codFact;
                case 1: return d.tipo;
                case C_DATA: return d.data;
                case 3: return d.cliente;
                case 4: return d.armazem;
                case 5: return d.operador;
                case C_VENC: return d.vencimento;
                case C_IVA: return d.iva;
                case C_TOTAL: return d.total;
                case C_PAGO: return d.pago;
                case C_DIVIDA: return d.divida;
                case C_LUCRO: return d.lucro;
                case C_SITUACAO: return d.situacao + (d.aMais > 0 ? " · recibos a mais: " + m(d.aMais) : "");
                default: return d.origem;
            }
        }
    }

    private final class Renderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int r, int coluna) {
            int c = t.convertColumnIndexToModel(coluna);
            Doc d = docs.get(t.convertRowIndexToModel(r));
            String s = v == null ? "" : v instanceof Date ? formatar((Date) v, c == C_DATA ? DATA_HORA : DATA)
                    : v instanceof Double ? ((Double) v == 0d && c != C_TOTAL ? "" : MOEDA.format(v)) : v.toString();
            super.getTableCellRendererComponent(t, s, sel, false, r, coluna);
            setHorizontalAlignment(v instanceof Double ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
            setFont(c == 0 || c == C_TOTAL || c == C_SITUACAO ? EstiloUI.FONTE_NEGRITO : EstiloUI.FONTE);
            // recibos e proformas: o Total aparece a cinzento porque não soma nas vendas líquidas
            boolean naoSoma = c == C_TOTAL && (d.fkDocumento == DOC_RC || d.fkDocumento == DOC_PP || !d.contaNasVendas);
            if (naoSoma) {
                setFont(EstiloUI.FONTE.deriveFont(Font.ITALIC));
            }
            setToolTipText(s.isEmpty() ? null : naoSoma ? s + " · não soma nas vendas líquidas" : s);
            if (sel) {
                return this;
            }
            setBackground(r % 2 == 0 ? Color.WHITE : EstiloUI.LINHA_IMPAR);
            Color cor = ComponentesWeb.TEXTO;
            if (naoSoma) {
                cor = COR_NEUTRO;
            } else if (c == C_SITUACAO) {
                cor = corSituacao(d.cor);
            } else if (c == C_LUCRO && d.lucro < 0 && d.fkDocumento != DOC_NC) {
                cor = COR_DIVIDA; // vendido abaixo do preço de compra
            } else if (c == C_DIVIDA || c == C_VENC && d.divida > 0 && d.diasVencida > 0) {
                cor = COR_DIVIDA;
            } else if (c == C_PAGO) {
                cor = COR_PAGO;
            } else if (d.anulado || d.fkDocumento == DOC_NC) {
                cor = COR_ANULADO;
            }
            setForeground(cor);
            return this;
        }
    }

    private static Color corSituacao(int c) {
        switch (c) {
            case PAGO: return COR_PAGO;
            case POR_PAGAR: return COR_DIVIDA;
            case PARCIAL: return COR_PARCIAL;
            case ANULADO: return COR_ANULADO;
            default: return COR_NEUTRO;
        }
    }
}
