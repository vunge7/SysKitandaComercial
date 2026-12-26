package visao.venda;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import visao.PainelLotesVenda;
import visao.design.BotaoModerno;
import visao.design.Caixa;
import visao.design.ControloSegmentado;
import visao.design.FundoJanela;
import visao.design.IconeLinha;
import visao.design.OrdemTab;
import visao.design.PainelResponsivo;
import visao.design.PainelRolavel;
import visao.design.PainelTabela;
import visao.design.RolagemModerna;
import visao.design.Rodape;
import visao.design.Tema;
import static visao.design.Formularios.descrever;
import static visao.design.Formularios.gbc;
import static visao.design.Formularios.nota;
import static visao.design.Formularios.rotulo;
import static visao.design.Formularios.rotuloObrigatorio;
import static visao.design.Formularios.seguirVisibilidade;
import static visao.design.Formularios.suavizar;
import static visao.design.Formularios.transparente;

/**
 * Disposição da janela de vendas para terminais POS (ecrãs de 1024x768 ou
 * menores), no padrão dos POS do mercado (XD, Primavera):
 * <ul>
 * <li>à esquerda, a linha de leitura do produto e as linhas do talão (a
 * tabela fica com toda a altura livre);</li>
 * <li>à direita, numa coluna estreita, o <b>visor</b> do total (sempre
 * visível), o tipo de documento e um painel com as <b>teclas de
 * função</b>, o cliente e as opções do documento, escolhido num selector
 * Funções | Cliente | Documento.</li>
 * </ul>
 * Componentes, eventos e lógica são os mesmos da tela LATEST
 * ({@link VendaLayout}); só muda a disposição e a altura dos campos.
 */
final class VendaLayoutPOS implements DisposicaoVenda {

    /** Abaixo desta largura da área de conteúdo a coluna da direita estreita. */
    private static final int QUEBRA_CORPO = 900;
    /** Abaixo desta largura da coluna esquerda o produto passa a mais linhas. */
    private static final int QUEBRA_PRODUTO = 640;
    private static final int QUEBRA_RODAPE = 600;
    private static final int LARGURA_MINIMA = 740;
    private static final int LATERAL_LARGA = 300;
    private static final int LATERAL_ESTREITA = 262;
    private static final int ALTURA_MIN_TABELA = 160;

    /** Altura compacta dos campos e dos botões de função. */
    private static final int ALTURA = 32;
    private static final int ALTURA_FUNCAO = 46;
    private static final int ALTURA_ACCAO = 54;
    private static final int ALTURA_RODAPE = 34;
    private static final int ESPACO = 8;

    // cores do visor (como o mostrador de cliente de um POS)
    private static final Color VISOR_FUNDO = new Color(15, 23, 42);
    private static final Color VISOR_FUNDO_FIM = new Color(30, 41, 59);
    private static final Color VISOR_TOTAL = new Color(74, 222, 128);
    private static final Color VISOR_TEXTO = new Color(226, 232, 240);
    private static final Color VISOR_SUAVE = new Color(148, 163, 184);

    private static final String FUNCOES = "Funções";
    private static final String CLIENTE = "Cliente";
    private static final String DOCUMENTO = "Documento";

    private final VendaModernaVisao j;

    private JPanel produto;
    private JPanel itens;
    private JPanel visor;
    private JPanel tipoDocumento;
    private JPanel seletor;
    private JPanel suportePainel;
    private JPanel funcoes;
    private JPanel cliente;
    private JPanel documento;
    private JPanel lotes;
    private JPanel suporteCorpo;
    private JToggleButton tgFuncoes;
    private JToggleButton tgCliente;
    private JToggleButton tgDocumento;
    private JLabel lbClienteVisor;
    private BotaoModerno btnPesquisar;
    private BotaoModerno btnCliente;
    private BotaoModerno btnDocumento;
    private Timer relogio;

    VendaLayoutPOS(VendaModernaVisao janela) {
        this.j = janela;
    }

    @Override
    public void montar() {
        compactarComponentes();
        produto = criarProduto();
        itens = criarItens();
        visor = criarVisor();
        tipoDocumento = criarTipoDocumento();
        funcoes = criarFuncoes();
        cliente = criarCliente();
        documento = criarDocumento();
        seletor = criarSeletor();
        suportePainel = transparente(new BorderLayout());
        mostrarPainel(FUNCOES);

        FundoJanela raiz = new FundoJanela();
        raiz.add(criarBarraTopo(), BorderLayout.NORTH);
        raiz.add(criarAreaConteudo(), BorderLayout.CENTER);
        raiz.add(criarRodape(), BorderLayout.SOUTH);
        j.setContentPane(raiz);
        instalarOrdemTab();
        j.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                // a venda começa sempre pela leitura do código de barras
                j.txtCodigoBarra.requestFocusInWindow();
            }

            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                if (relogio != null) {
                    relogio.stop();
                }
            }
        });

        Rectangle ecra = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        j.setSize(Math.min(1024, ecra.width), Math.min(768, ecra.height));
        j.setMinimumSize(new Dimension(Math.min(800, ecra.width), Math.min(560, ecra.height)));
        j.setLocationRelativeTo(null);
    }

    /** Painel de lotes (só farmácia): fica no fim da coluna da direita. */
    @Override
    public void mostrarLotes(PainelLotesVenda painel) {
        painel.setBorder(BorderFactory.createEmptyBorder());
        lotes = caixa("LOTES");
        lotes.setLayout(new BorderLayout());
        lotes.add(painel, BorderLayout.CENTER);
        lotes.setPreferredSize(new Dimension(10, 260));
        reconstruirCorpo();
    }

    // ------------------------------------------------------------------
    // Alturas compactas
    // ------------------------------------------------------------------
    private void compactarComponentes() {
        for (JComponent c : new JComponent[]{
            j.txtCodigoBarra, j.txtCodigoProduto, j.txtCodigoManual, j.txtBuscaRef,
            j.cmbSubFamilia, j.cmbProduto, j.cmbArmazem, j.txtQuantidadeStock, j.txtQuatindade, j.txtPreco,
            j.jButton4, j.btn_adicionar,
            j.txtIniciaisCliente, j.txtNomeConsumidorFinal, j.txtNifClientePesquisa, j.txtCodClientePesquisa,
            j.cmbCliente, j.jButton5, j.jButton3,
            j.cmbTipoDocumento, j.dc_data_documento, j.dc_data_vencimento, j.cmbAnoEconomico, j.spnCopia,
            j.sp_desconto_financeiro}) {
            altura(c, ALTURA);
        }
        // preço e stock só mostram valores: mais estreitos no POS
        j.txtPreco.setPreferredSize(new Dimension(100, ALTURA));
        j.txtQuantidadeStock.setPreferredSize(new Dimension(80, ALTURA));
        j.txtQuantidadeStock.setMinimumSize(new Dimension(60, ALTURA));
        j.txtQuatindade.setPreferredSize(new Dimension(72, ALTURA));
        j.txtQuatindade.setMinimumSize(new Dimension(56, ALTURA));
        for (JComponent c : new JComponent[]{j.btn_abertura_dia_venda, j.btn_fecho_dia_venda, j.jButton6, j.btnCancelar}) {
            altura(c, ALTURA_RODAPE);
        }
    }

    /**
     * Fixa a altura mantendo a largura preferida; a largura mínima fica
     * pequena para a grelha poder encolher o campo em ecrãs estreitos.
     */
    private static void altura(JComponent c, int altura) {
        Dimension p = c.getPreferredSize();
        c.setPreferredSize(new Dimension(p.width, altura));
        c.setMinimumSize(new Dimension(Math.min(p.width, 40), altura));
    }

    // ------------------------------------------------------------------
    // Barra do topo (fina, para poupar altura)
    // ------------------------------------------------------------------
    private JPanel criarBarraTopo() {
        JPanel barra = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Tema.CABECALHO_INICIO, getWidth(), 0, Tema.CABECALHO_FIM));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        barra.setOpaque(true);
        barra.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 10));

        JLabel titulo = new JLabel("POS  ·  Ponto de Venda");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(Color.WHITE);
        JLabel atalhos = new JLabel("F4 pesquisar  ·  F5 pagamento  ·  F7 pendentes");
        atalhos.setFont(Tema.SUBTITULO_JANELA);
        atalhos.setForeground(Tema.CABECALHO_SUBTITULO);
        JPanel esquerda = transparente(new FlowLayout(FlowLayout.LEFT, 14, 4));
        esquerda.add(titulo);
        esquerda.add(atalhos);
        seguirLargura(barra, atalhos, 980);

        final JLabel hora = new JLabel();
        hora.setFont(new Font("Segoe UI", Font.BOLD, 13));
        hora.setForeground(Color.WHITE);
        final SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy  HH:mm");
        hora.setText(formato.format(new Date()));
        relogio = new Timer(15000, e -> hora.setText(formato.format(new Date())));
        relogio.start();

        JPanel direita = transparente(new FlowLayout(FlowLayout.RIGHT, 12, 2));
        direita.add(j.lb_nome_usuario);
        direita.add(j.jlEmpresa);
        direita.add(hora);
        direita.add(util.ajuda.AjudaTopicos.botao(() -> util.ajuda.AjudaTopicos.vendas(j)));
        seguirLargura(barra, j.jlEmpresa, 900);

        barra.add(esquerda, BorderLayout.WEST);
        barra.add(direita, BorderLayout.EAST);
        return barra;
    }

    /** Esconde {@code filho} quando {@code pai} fica mais estreito que {@code minimo}. */
    private static void seguirLargura(final JComponent pai, final JComponent filho, final int minimo) {
        pai.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                boolean mostrar = pai.getWidth() >= minimo;
                if (filho.isVisible() != mostrar) {
                    filho.setVisible(mostrar);
                }
            }
        });
    }

    // ------------------------------------------------------------------
    // Conteúdo: talão à esquerda, visor + funções à direita
    // ------------------------------------------------------------------
    private JComponent criarAreaConteudo() {
        suporteCorpo = transparente(new BorderLayout());
        reconstruirCorpo();

        PainelRolavel conteudo = new PainelRolavel(new BorderLayout(), LARGURA_MINIMA);
        conteudo.setBorder(BorderFactory.createEmptyBorder(ESPACO, 10, ESPACO, 10));
        conteudo.add(suporteCorpo, BorderLayout.CENTER);
        return new RolagemModerna(conteudo);
    }

    private void reconstruirCorpo() {
        suporteCorpo.removeAll();
        suporteCorpo.add(new PainelResponsivo(new int[]{QUEBRA_CORPO}, (p, modo) -> {
            int lateral = modo == 0 ? LATERAL_ESTREITA : LATERAL_LARGA;
            p.add(pilha(produto, itens),
                    gbc(0, 0, 1, 1, 1, 1, GridBagConstraints.BOTH, new Insets(0, 0, 0, ESPACO)));
            p.add(lateral(pilha(visor, tipoDocumento, seletor, suportePainel, lotes), lateral),
                    gbc(1, 0, 1, 1, 0, 1, GridBagConstraints.BOTH, semMargem()));
        }), BorderLayout.CENTER);
        suporteCorpo.revalidate();
        suporteCorpo.repaint();
    }

    /** Coluna de largura fixa com rolagem própria (não obriga a janela a rolar). */
    private static JComponent lateral(JPanel coluna, final int largura) {
        PainelRolavel conteudo = new PainelRolavel(new BorderLayout(), 0);
        conteudo.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 2));
        conteudo.add(coluna, BorderLayout.NORTH);
        RolagemModerna rolagem = new RolagemModerna(conteudo) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(largura, 200);
            }

            @Override
            public Dimension getMinimumSize() {
                return new Dimension(largura, 120);
            }
        };
        rolagem.setHorizontalScrollBarPolicy(RolagemModerna.HORIZONTAL_SCROLLBAR_NEVER);
        rolagem.getVerticalScrollBar().setUnitIncrement(16);
        return rolagem;
    }

    /** Empilha painéis (ignora os nulos); a tabela, se lá estiver, estica. */
    private JPanel pilha(JPanel... paineis) {
        List<JPanel> lista = new ArrayList<>();
        for (JPanel c : paineis) {
            if (c != null) {
                lista.add(c);
            }
        }
        JPanel coluna = transparente(new GridBagLayout());
        for (int i = 0; i < lista.size(); i++) {
            JPanel c = lista.get(i);
            boolean ultimo = i == lista.size() - 1;
            coluna.add(c, gbc(0, i, 1, 1, 1, c == itens ? 1 : 0, GridBagConstraints.BOTH,
                    new Insets(0, 0, ultimo ? 0 : ESPACO, 0)));
        }
        return coluna;
    }

    // ------------------------------------------------------------------
    // Produto (leitura)
    // ------------------------------------------------------------------
    private JPanel criarProduto() {
        JPanel caixa = caixa(null);
        caixa.setLayout(new BorderLayout());

        final JComponent barra = celula(j.lbCodigoProduto4, j.txtCodigoBarra);
        final JComponent qtd = celula(j.lbQuantidade, j.txtQuatindade);
        final JComponent preco = celula(j.lbCodigoProduto3, j.txtPreco);
        final JComponent lupa = celula(null, j.jButton4);
        final JComponent adicionar = celula(null, j.btn_adicionar);
        final JComponent subFamilia = celula(rotulo("Sub-família"), j.cmbSubFamilia);
        final JComponent artigo = celula(rotulo("Produto"), j.cmbProduto);
        final JComponent stock = celula(j.lbQuantidadeStock, j.txtQuantidadeStock);
        seguirVisibilidade(j.txtQuantidadeStock, stock);
        final JComponent interno = celula(j.lbCodigoProduto, j.txtCodigoProduto);
        final JComponent manual = celula(j.lbCodigoProduto2, j.txtCodigoManual);
        final JComponent ref = celula(j.jLabel1, j.txtBuscaRef);
        final JComponent armazem = celula(rotulo("Armazém"), j.cmbArmazem);

        caixa.add(new PainelResponsivo(new int[]{QUEBRA_PRODUTO}, (p, modo) -> {
            if (modo == 0) {
                // estreito (800x600): continua em 3 linhas para a tabela ter altura
                adicionarLinha(p, 0, linha(barra, 1, qtd, 0, lupa, 0, adicionar, 0));
                adicionarLinha(p, 1, linha(subFamilia, 1, artigo, 1.6, preco, 0, stock, 0));
                adicionarUltima(p, 2, linha(interno, 1, manual, 1, ref, 1, armazem, 1.3));
            } else {
                adicionarLinha(p, 0, linha(barra, 2.4, qtd, 0, preco, 0, lupa, 0, adicionar, 0));
                adicionarLinha(p, 1, linha(subFamilia, 1, artigo, 2.2, stock, 0));
                adicionarUltima(p, 2, linha(interno, 1, manual, 1, ref, 1, armazem, 1.3));
            }
        }), BorderLayout.NORTH);
        return caixa;
    }

    private JPanel criarItens() {
        JPanel caixa = caixa(null);
        caixa.setLayout(new BorderLayout());
        caixa.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        PainelTabela moldura = new PainelTabela(j.jScrollPane1);
        moldura.setPreferredSize(new Dimension(200, ALTURA_MIN_TABELA));
        moldura.setMinimumSize(new Dimension(200, ALTURA_MIN_TABELA));
        caixa.add(moldura, BorderLayout.CENTER);
        return caixa;
    }

    // ------------------------------------------------------------------
    // Visor do total
    // ------------------------------------------------------------------
    private JPanel criarVisor() {
        JPanel painel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = suavizar(g);
                g2.setPaint(new GradientPaint(0, 0, VISOR_FUNDO, 0, getHeight(), VISOR_FUNDO_FIM));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(new Color(255, 255, 255, 30));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };
        painel.setOpaque(false);
        painel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JLabel rotuloTotal = new JLabel("TOTAL A PAGAR");
        rotuloTotal.setFont(Tema.TITULO_CAIXA);
        rotuloTotal.setForeground(VISOR_SUAVE);

        j.txtTotalPagar.setFont(new Font("Segoe UI", Font.BOLD, 30));
        j.txtTotalPagar.setForeground(VISOR_TOTAL);
        j.txtTotalPagar.setDisabledTextColor(VISOR_TOTAL);
        j.txtTotalPagar.setCaretColor(VISOR_TOTAL);

        j.lbCodigoProduto5.setForeground(VISOR_SUAVE);
        j.txtTotalPagarGeral.setFont(new Font("Segoe UI", Font.BOLD, 14));
        j.txtTotalPagarGeral.setForeground(VISOR_TEXTO);
        j.txtTotalPagarGeral.setDisabledTextColor(VISOR_TEXTO);
        JPanel geral = transparente(new BorderLayout(8, 0));
        geral.add(j.lbCodigoProduto5, BorderLayout.WEST);
        geral.add(j.txtTotalPagarGeral, BorderLayout.CENTER);

        j.lbValorPorExtenco.setForeground(VISOR_SUAVE);

        lbClienteVisor = new JLabel(" ");
        lbClienteVisor.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbClienteVisor.setForeground(VISOR_TEXTO);
        lbClienteVisor.setIcon(new IconeLinha(IconeLinha.Tipo.CLIENTE_NOVO, 14));
        lbClienteVisor.setHorizontalAlignment(SwingConstants.LEFT);
        lbClienteVisor.setMinimumSize(new Dimension(10, 18));
        lbClienteVisor.setPreferredSize(new Dimension(10, 18));
        j.cmbCliente.addItemListener(e -> actualizarClienteVisor());
        j.cmbCliente.addActionListener(e -> actualizarClienteVisor());
        actualizarClienteVisor();

        int y = 0;
        painel.add(rotuloTotal, gbc(0, y++, 1, 1, 1, 0, GridBagConstraints.HORIZONTAL, semMargem()));
        painel.add(j.txtTotalPagar, gbc(0, y++, 1, 1, 1, 0, GridBagConstraints.HORIZONTAL, new Insets(0, 0, 4, 0)));
        painel.add(geral, gbc(0, y++, 1, 1, 1, 0, GridBagConstraints.HORIZONTAL, new Insets(0, 0, 2, 0)));
        painel.add(j.lbValorPorExtenco, gbc(0, y++, 1, 1, 1, 0, GridBagConstraints.HORIZONTAL, new Insets(0, 0, 6, 0)));
        painel.add(lbClienteVisor, gbc(0, y, 1, 1, 1, 0, GridBagConstraints.HORIZONTAL, semMargem()));
        return painel;
    }

    private void actualizarClienteVisor() {
        Object c = j.cmbCliente.getSelectedItem();
        String nome = c == null ? "" : String.valueOf(c).trim();
        lbClienteVisor.setText(nome.isEmpty() ? "Sem cliente" : nome);
        lbClienteVisor.setToolTipText(nome.isEmpty() ? null : "Cliente: " + nome);
    }

    private JPanel criarTipoDocumento() {
        JPanel caixa = caixa(null);
        caixa.setLayout(new BorderLayout());
        caixa.add(celula(rotulo("Tipo de documento"), j.cmbTipoDocumento), BorderLayout.CENTER);
        return caixa;
    }

    // ------------------------------------------------------------------
    // Selector Funções | Cliente | Documento
    // ------------------------------------------------------------------
    private JPanel criarSeletor() {
        tgFuncoes = new JToggleButton(FUNCOES);
        tgCliente = new JToggleButton(CLIENTE);
        tgDocumento = new JToggleButton(DOCUMENTO);
        ButtonGroup grupo = new ButtonGroup();
        for (JToggleButton t : new JToggleButton[]{tgFuncoes, tgCliente, tgDocumento}) {
            grupo.add(t);
            final String nome = t.getText();
            t.addActionListener(e -> mostrarPainel(nome));
            t.getAccessibleContext().setAccessibleName("Mostrar " + nome);
        }
        tgFuncoes.setSelected(true);
        ControloSegmentado controlo = new ControloSegmentado(tgFuncoes, tgCliente, tgDocumento);
        for (JToggleButton t : new JToggleButton[]{tgFuncoes, tgCliente, tgDocumento}) {
            t.setBorder(BorderFactory.createEmptyBorder(6, 2, 6, 2));
            t.setFont(new Font("Segoe UI", Font.BOLD, 12));
        }
        JPanel p = transparente(new BorderLayout());
        p.add(controlo, BorderLayout.CENTER);
        return p;
    }

    /** Troca o painel por baixo do selector (a coluna fica com a altura dele). */
    private void mostrarPainel(String nome) {
        JPanel alvo = CLIENTE.equals(nome) ? cliente : DOCUMENTO.equals(nome) ? documento : funcoes;
        JToggleButton botao = CLIENTE.equals(nome) ? tgCliente : DOCUMENTO.equals(nome) ? tgDocumento : tgFuncoes;
        if (!botao.isSelected()) {
            botao.setSelected(true);
        }
        suportePainel.removeAll();
        suportePainel.add(alvo, BorderLayout.CENTER);
        suportePainel.revalidate();
        suportePainel.repaint();
    }

    // ------------------------------------------------------------------
    // Teclas de função
    // ------------------------------------------------------------------
    private JPanel criarFuncoes() {
        JPanel caixa = caixa(null);
        caixa.setLayout(new GridBagLayout());
        caixa.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Pagamento e Processar nunca estão visíveis ao mesmo tempo (dependem
        // do tipo de documento): ocupam a mesma faixa larga, e o GridBag
        // ignora o que estiver oculto.
        j.btnFormaPagamento.setText("Pagamento  F5");
        j.btnFormaPagamento.setFont(new Font("Segoe UI", Font.BOLD, 16));
        j.btnProcessar.setText("Processar documento");
        j.btnProcessar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        accao(j.btnFormaPagamento, ALTURA_ACCAO);
        accao(j.btnProcessar, ALTURA_ACCAO);

        btnPesquisar = new BotaoModerno("Pesquisar  F4", Tema.PRIMARIA, true);
        btnPesquisar.setIcon(new IconeLinha(IconeLinha.Tipo.PESQUISAR));
        descrever(btnPesquisar, "Pesquisar produto", "F4");
        btnPesquisar.addActionListener(e -> j.jButton4.doClick());

        j.btn_remover.setText("Anular linha");
        j.jButton2.setText("Pendentes  F7");

        btnCliente = new BotaoModerno(CLIENTE, Tema.INFO, true);
        btnCliente.setIcon(new IconeLinha(IconeLinha.Tipo.CLIENTE_NOVO));
        descrever(btnCliente, "Escolher o cliente da venda", null);
        btnCliente.addActionListener(e -> mostrarPainel(CLIENTE));

        btnDocumento = new BotaoModerno(DOCUMENTO, Tema.INFO, true);
        btnDocumento.setIcon(new IconeLinha(IconeLinha.Tipo.FINALIZAR));
        descrever(btnDocumento, "Datas, vias, formato de impressão e desconto", null);
        btnDocumento.addActionListener(e -> mostrarPainel(DOCUMENTO));

        AbstractButton[][] grelha = {
            {btnPesquisar, j.btn_remover},
            {j.jButton1, j.jButton2},
            {btnCliente, btnDocumento}
        };

        int y = 0;
        caixa.add(j.btnFormaPagamento, gbc(0, y++, 2, 1, 1, 0, GridBagConstraints.HORIZONTAL, new Insets(0, 0, ESPACO, 0)));
        caixa.add(j.btnProcessar, gbc(0, y++, 2, 1, 1, 0, GridBagConstraints.HORIZONTAL, new Insets(0, 0, ESPACO, 0)));
        for (AbstractButton[] par : grelha) {
            boolean ultimo = par == grelha[grelha.length - 1];
            for (int x = 0; x < par.length; x++) {
                accao(par[x], ALTURA_FUNCAO);
                par[x].setFont(new Font("Segoe UI", Font.BOLD, 12));
                par[x].setIconTextGap(6);
                par[x].setBorder(BorderFactory.createEmptyBorder(6, 6, 8, 6));
                caixa.add(par[x], gbc(x, y, 1, 1, 1, 0, GridBagConstraints.HORIZONTAL,
                        new Insets(0, x == 0 ? 0 : ESPACO / 2, ultimo ? 0 : ESPACO, x == 0 ? ESPACO / 2 : 0)));
            }
            y++;
        }
        return caixa;
    }

    /** Botão de função: largura livre (estica na grelha), altura fixa. */
    private static void accao(AbstractButton b, int altura) {
        b.setPreferredSize(new Dimension(40, altura));
        b.setMinimumSize(new Dimension(40, altura));
    }

    // ------------------------------------------------------------------
    // Cliente
    // ------------------------------------------------------------------
    private JPanel criarCliente() {
        JPanel caixa = caixa(null);
        caixa.setLayout(new GridBagLayout());

        JComponent nome = celula(j.lbCliente1, j.txtNomeConsumidorFinal);
        seguirVisibilidade(j.txtNomeConsumidorFinal, nome);

        int y = 0;
        adicionarLinha(caixa, y++, linha(celula(rotuloObrigatorio("Cliente"), j.cmbCliente), 1));
        adicionarLinha(caixa, y++, linha(
                celula(j.lbCliente, j.txtIniciaisCliente), 1,
                celula(j.lbClienteConsumidorFinal, j.txtNifClientePesquisa), 1));
        adicionarLinha(caixa, y++, linha(nome, 1));
        adicionarUltima(caixa, y, linha(
                celula(j.jLabel2, j.txtCodClientePesquisa), 1,
                celula(null, j.jButton5), 0,
                celula(null, j.jButton3), 0));
        return caixa;
    }

    // ------------------------------------------------------------------
    // Documento
    // ------------------------------------------------------------------
    private JPanel criarDocumento() {
        JPanel caixa = caixa(null);
        caixa.setLayout(new GridBagLayout());

        int y = 0;
        adicionarLinha(caixa, y++, linha(celula(rotulo("Data"), j.dc_data_documento), 1));
        adicionarLinha(caixa, y++, linha(celula(j.jLabel9, j.dc_data_vencimento), 1));

        JComponent ano = celula(rotulo("Ano económico"), j.cmbAnoEconomico);
        seguirVisibilidade(j.cmbAnoEconomico, ano);
        JComponent vias = celula(rotulo("Vias"), j.spnCopia);
        seguirVisibilidade(j.spnCopia, vias);
        JPanel anoVias = linha(ano, 1, vias, 0);
        esconderSeVazia(anoVias, ano, vias);
        adicionarLinha(caixa, y++, anoVias);

        JPanel formatos = transparente(new GridBagLayout());
        AbstractButton[][] pares = {
            {j.ck_A4, j.ck_Duplicada},
            {j.ck_simplificada, j.ck_simplificada_A7},
            {j.ck_ComVirgula, j.ck_S_A6},
            {j.ck_simplificada_O, j.ck_simplificada_O_S}
        };
        for (int i = 0; i < pares.length; i++) {
            ControloSegmentado c = new ControloSegmentado(pares[i]);
            for (AbstractButton b : pares[i]) {
                b.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
            }
            formatos.add(c, gbc(0, i, 1, 1, 1, 0, GridBagConstraints.HORIZONTAL,
                    new Insets(0, 0, i == pares.length - 1 ? 0 : 4, 0)));
        }
        adicionarLinha(caixa, y++, linha(celula(rotulo("Formato de impressão"), formatos), 1));

        JComponent desconto = celula(j.lbDescontoFinanceiro, ModoDesconto.de(j.sp_desconto_financeiro).comCampo());
        seguirVisibilidade(j.sp_desconto_financeiro, desconto);
        adicionarUltima(caixa, y, linha(desconto, 1));
        return caixa;
    }

    // ------------------------------------------------------------------
    // Rodapé
    // ------------------------------------------------------------------
    private JPanel criarRodape() {
        JPanel esquerda = transparente(new FlowLayout(FlowLayout.LEFT, 8, 0));
        esquerda.add(j.btn_abertura_dia_venda);
        esquerda.add(j.btn_fecho_dia_venda);
        esquerda.add(j.jButton6);

        JPanel direita = transparente(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        direita.add(nota("* obrigatório"));
        direita.add(j.btnCancelar);

        Rodape rodape = new Rodape(esquerda, direita, QUEBRA_RODAPE);
        rodape.setBorder(BorderFactory.createEmptyBorder(8, 12, 6, 12));
        return rodape;
    }

    // ------------------------------------------------------------------
    // Ordem do Tab
    // ------------------------------------------------------------------
    private void instalarOrdemTab() {
        OrdemTab ordem = new OrdemTab(
                // leitura do produto
                j.txtCodigoBarra, j.txtQuatindade, j.jButton4, j.btn_adicionar,
                j.cmbSubFamilia, j.cmbProduto,
                j.txtCodigoProduto, j.txtCodigoManual, j.txtBuscaRef, j.cmbArmazem,
                j.table,
                // documento + funções
                j.cmbTipoDocumento, tgFuncoes, tgCliente, tgDocumento,
                j.btnFormaPagamento, j.btnProcessar, btnPesquisar, j.btn_remover,
                j.jButton1, j.jButton2, btnCliente, btnDocumento,
                // cliente
                j.cmbCliente, j.txtIniciaisCliente, j.txtNomeConsumidorFinal, j.txtNifClientePesquisa,
                j.txtCodClientePesquisa, j.jButton5, j.jButton3,
                // documento
                j.dc_data_documento, j.dc_data_vencimento, j.cmbAnoEconomico, j.spnCopia,
                j.ck_A4, j.ck_Duplicada, j.ck_simplificada, j.ck_simplificada_A7,
                j.ck_ComVirgula, j.ck_S_A6, j.ck_simplificada_O, j.ck_simplificada_O_S,
                j.sp_desconto_financeiro,
                ModoDesconto.de(j.sp_desconto_financeiro).kwanzas, ModoDesconto.de(j.sp_desconto_financeiro).percentagem,
                // rodapé
                j.btn_abertura_dia_venda, j.btn_fecho_dia_venda, j.jButton6, j.btnCancelar);
        ordem.definirInicial(j.txtCodigoBarra);
        j.setFocusTraversalPolicy(ordem);
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------
    /** Caixa branca compacta (os cartões do LATEST têm margens grandes demais para o POS). */
    private static JPanel caixa(String titulo) {
        Caixa c = new Caixa(titulo, Color.WHITE, Tema.BORDA);
        c.setBorder(BorderFactory.createEmptyBorder(titulo == null ? 8 : 30, 10, 10, 10));
        return c;
    }

    /** Rótulo em cima, campo em baixo. Sem rótulo, reserva a mesma altura. */
    private static JComponent celula(JComponent rotulo, JComponent campo) {
        JPanel p = transparente(new BorderLayout(0, 3));
        p.add(rotulo != null ? rotulo : rotulo(" "), BorderLayout.NORTH);
        p.add(campo, BorderLayout.CENTER);
        return p;
    }

    /** Células lado a lado, em pares (célula, peso); peso 0 = largura preferida. */
    private static JPanel linha(Object... pares) {
        JPanel p = transparente(new GridBagLayout());
        for (int i = 0; i < pares.length; i += 2) {
            JComponent c = (JComponent) pares[i];
            double peso = ((Number) pares[i + 1]).doubleValue();
            p.add(c, gbc(i / 2, 0, 1, 1, peso, 0,
                    peso > 0 ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE,
                    new Insets(0, i == 0 ? 0 : ESPACO, 0, 0)));
        }
        return p;
    }

    private static void adicionarLinha(JPanel painel, int y, JComponent linha) {
        painel.add(linha, gbc(0, y, 1, 1, 1, 0, GridBagConstraints.HORIZONTAL, new Insets(0, 0, ESPACO, 0)));
    }

    private static void adicionarUltima(JPanel painel, int y, JComponent linha) {
        painel.add(linha, gbc(0, y, 1, 1, 1, 0, GridBagConstraints.HORIZONTAL, semMargem()));
    }

    /** A linha some quando todas as suas células estão ocultas. */
    private static void esconderSeVazia(final JComponent linha, final JComponent... celulas) {
        ComponentAdapter ouvinte = new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                actualizar();
            }

            @Override
            public void componentHidden(ComponentEvent e) {
                actualizar();
            }

            private void actualizar() {
                boolean alguma = false;
                for (Component c : celulas) {
                    alguma |= c.isVisible();
                }
                linha.setVisible(alguma);
            }
        };
        for (JComponent c : celulas) {
            c.addComponentListener(ouvinte);
        }
    }

    private static Insets semMargem() {
        return new Insets(0, 0, 0, 0);
    }
}
