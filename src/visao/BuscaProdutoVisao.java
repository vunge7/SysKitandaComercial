/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package visao;

import comercial.controller.ProdutosImpostoController;
import comercial.controller.StoksController;
import enties.util.BuscaModeloProduto;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.Iterator;
import java.util.Objects;
import java.util.Vector;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import util.BDConexao;
import util.DVML;
import util.Definicoes;
import util.tabela_manual.render.RenderBusca;
import static visao.VendaUsuarioVisao.table;

/**
 *
 * @author Domingos Dala Vunge
 */
public class BuscaProdutoVisao extends javax.swing.JDialog
{

    private Vector<BuscaModeloProduto> fonte_dados = null;
    private StoksController stoksController;
    private static ProdutosImpostoController produtosImpostoController;

    private int cod_armazem = 0, cod_janela = 0;

    /** Quem abriu a pesquisa recebe o código do produto escolhido (em vez do despacho por janela). */
    private java.util.function.IntConsumer aoEscolher;

    public BuscaProdutoVisao( java.awt.Frame parent, boolean modal, int cod_armazem, int cod_janela, BDConexao conexao )
    {
        super( parent, modal );
        preparar( cod_armazem, cod_janela, conexao );
    }

    /**
     * Pesquisa aberta a partir de um diálogo (ex.: pedidos do ginásio): modal
     * sobre ele e o produto escolhido vai para {@code aoEscolher}.
     */
    public BuscaProdutoVisao( java.awt.Window parent, int cod_armazem, BDConexao conexao, java.util.function.IntConsumer aoEscolher )
    {
        super( parent, java.awt.Dialog.ModalityType.APPLICATION_MODAL );
        this.aoEscolher = aoEscolher;
        preparar( cod_armazem, DVML.JANELA_VENDA, conexao );
        setLocationRelativeTo( parent );
    }

    private void preparar( int cod_armazem, int cod_janela, BDConexao conexao )
    {
        initComponents();
        setLocationRelativeTo( null );

        this.cod_armazem = cod_armazem;
        this.cod_janela = cod_janela;

        stoksController = new StoksController( conexao );
        produtosImpostoController = new ProdutosImpostoController( conexao );
        fonte_dados = stoksController.getFonte( cod_armazem, cod_janela );

        tabela_busca.setDefaultRenderer( Object.class, new RenderBusca( cod_armazem, conexao ) );
        tabela_busca.setSelectionMode( ListSelectionModel.SINGLE_SELECTION );
        tabela_busca.setRowSelectionAllowed( true );
        tabela_busca.setFillsViewportHeight( true );

        txtDesignacao.requestFocus();
        txtDesignacao.addKeyListener( new TratarEvento() );

        setBackGroundLegenda();

        try
        {
            adicionar_tabela();
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }

        // Selecionar a primeira linha ao abrir
        if ( tabela_busca.getRowCount() > 0 )
        {
            tabela_busca.setRowSelectionInterval( 0, 0 );
        }

        // Atalho F4 e ENTER para tratar seleção
        InputMap im = tabela_busca.getInputMap( JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT );
        ActionMap am = tabela_busca.getActionMap();

// F4
        im.put( KeyStroke.getKeyStroke( "F4" ), "acaoF4" );
// ENTER
        im.put( KeyStroke.getKeyStroke( "ENTER" ), "acaoEnter" );

// Mesma ação para F4 e ENTER
        AbstractAction acaoSelecionar = new AbstractAction()
        {
            @Override
            public void actionPerformed( ActionEvent e )
            {
                int linha = tabela_busca.getSelectedRow();
                if ( linha >= 0 )
                {
                    tratarSelecaoTabela( linha );
                }
            }
        };

        am.put( "acaoF4", acaoSelecionar );
        am.put( "acaoEnter", acaoSelecionar );

        // Atalho DOWN no próprio JTable
        tabela_busca.getInputMap( JComponent.WHEN_FOCUSED )
                .put( KeyStroke.getKeyStroke( "DOWN" ), "moveDown" );
        tabela_busca.getActionMap().put( "moveDown", new AbstractAction()
        {
            @Override
            public void actionPerformed( ActionEvent e )
            {
                int selectedRow = tabela_busca.getSelectedRow();
                int rowCount = tabela_busca.getRowCount();
                if ( selectedRow < rowCount - 1 )
                {
                    int next = selectedRow + 1;
                    tabela_busca.setRowSelectionInterval( next, next );
                    tabela_busca.scrollRectToVisible( tabela_busca.getCellRect( next, 0, true ) );
                }
            }
        } );

        // Atalho DOWN também quando o foco está no txtDesignacao
        txtDesignacao.addKeyListener( new java.awt.event.KeyAdapter()
        {
            @Override
            public void keyPressed( java.awt.event.KeyEvent e )
            {
                if ( e.getKeyCode() == java.awt.event.KeyEvent.VK_DOWN )
                {
                    tabela_busca.requestFocus();
                    int selectedRow = tabela_busca.getSelectedRow();
                    int rowCount = tabela_busca.getRowCount();
                    if ( selectedRow < rowCount - 1 )
                    {
                        int next = selectedRow + 1;
                        tabela_busca.setRowSelectionInterval( next, next );
                        tabela_busca.scrollRectToVisible( tabela_busca.getCellRect( next, 0, true ) );
                    }
                }
            }
        } );

        // aspecto do SysKitandaHotel (Forma de Pagamento: azul-noite, dourado e marfim)
        util.ui.LayoutSeguro.aplicar( this, "Busca de produto", () -> montarLayout( conexao ) );
    }

    private util.ui.EstatisticaExistencia estatistica;

    /**
     * Aspecto da Forma de Pagamento (azul-noite, dourado e marfim) sobre os
     * componentes do initComponents, com o mesmo tamanho e sem moldura. Os
     * valores das colunas 3 (Qtd) e 5 (Crítico) continuam a ser os do modelo:
     * a escolha (duplo clique) lê a coluna 0. À direita, a estatística da
     * existência do produto seleccionado.
     */
    private void montarLayout( BDConexao conexao )
    {
        java.awt.Dimension habitual = getSize();

        // ---- cabeçalho (arrastável: a janela não tem moldura)
        javax.swing.JPanel cabecalho = new util.ui.ComponentesWeb.PainelGradiente( new java.awt.BorderLayout( 12, 0 ),
                util.ui.MenuWeb.AZUL_NOITE, util.ui.MenuWeb.AZUL_MARINHO );
        cabecalho.setBorder( javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder( 0, 0, 2, 0, util.ui.MenuWeb.DOURADO ),
                javax.swing.BorderFactory.createEmptyBorder( 8, 16, 8, 16 ) ) );
        jLabel1.setText( "Busca de Produto" );
        jLabel1.setFont( new java.awt.Font( "Georgia", java.awt.Font.BOLD, 20 ) );
        jLabel1.setForeground( Color.WHITE );
        javax.swing.JLabel sub = new javax.swing.JLabel( "Escreva parte do nome  ·  duplo clique ou Enter para escolher  ·  Esc para sair" );
        sub.setFont( util.ui.EstiloUI.FONTE.deriveFont( 12.5f ) );
        sub.setForeground( util.ui.MenuWeb.DOURADO_CLARO );
        javax.swing.JPanel textos = util.ui.ComponentesWeb.transparente( new java.awt.GridLayout( 2, 1 ) );
        textos.add( jLabel1 );
        textos.add( sub );
        jLabel2.setText( "produtos" );
        jLabel2.setFont( util.ui.EstiloUI.FONTE.deriveFont( 12f ) );
        jLabel2.setForeground( new Color( 190, 205, 225 ) );
        jLabel2.setHorizontalAlignment( javax.swing.SwingConstants.RIGHT );
        lbTamnho.setFont( util.ui.EstiloUI.FONTE_NEGRITO.deriveFont( 22f ) );
        lbTamnho.setForeground( Color.WHITE );
        lbTamnho.setHorizontalAlignment( javax.swing.SwingConstants.RIGHT );
        javax.swing.JPanel total = util.ui.ComponentesWeb.transparente( new java.awt.BorderLayout( 6, 0 ) );
        total.add( lbTamnho, java.awt.BorderLayout.CENTER );
        total.add( jLabel2, java.awt.BorderLayout.EAST );
        cabecalho.add( textos, java.awt.BorderLayout.CENTER );
        cabecalho.add( total, java.awt.BorderLayout.EAST );
        java.awt.event.MouseAdapter arrastar = new java.awt.event.MouseAdapter()
        {
            private java.awt.Point inicio;

            @Override
            public void mousePressed( java.awt.event.MouseEvent e )
            {
                inicio = e.getPoint();
            }

            @Override
            public void mouseDragged( java.awt.event.MouseEvent e )
            {
                java.awt.Point p = getLocation();
                setLocation( p.x + e.getX() - inicio.x, p.y + e.getY() - inicio.y );
            }
        };
        cabecalho.addMouseListener( arrastar );
        cabecalho.addMouseMotionListener( arrastar );

        // ---- pesquisa e legenda com os totais
        txtDesignacao.setFont( util.ui.EstiloUI.FONTE.deriveFont( 14f ) );
        txtDesignacao.setToolTipText( "Escreva parte do nome (sem acentos também serve)" );
        txtDesignacao.setPreferredSize( new java.awt.Dimension( 260, 34 ) );
        txtDesignacao.setBorder( javax.swing.BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder( util.ui.MenuWeb.DOURADO, 1, true ),
                javax.swing.BorderFactory.createEmptyBorder( 3, 8, 3, 8 ) ) );
        javax.swing.JPanel pesquisa = util.ui.ComponentesWeb.campo( "Pesquisar produto", txtDesignacao );

        javax.swing.JPanel legenda = util.ui.ComponentesWeb.transparente( new java.awt.GridLayout( 1, 4, 6, 0 ) );
        legenda.add( chipLegenda( jLabel6, "Normal", jPanelStockNormal, lbTotalStockNormal ) );
        legenda.add( chipLegenda( jLabel5, "Crítico", jPanelStockCritico, lbTotalStockCritico ) );
        legenda.add( chipLegenda( jLabel4, "Vazio", jPanelStockVazio, lbTotalStockVazio ) );
        legenda.add( chipLegenda( lbTiTulo, "Serviço", jPanelServico, lbTotalServico ) );

        javax.swing.JPanel linhaTopo = util.ui.ComponentesWeb.transparente( new java.awt.BorderLayout( 12, 0 ) );
        linhaTopo.add( pesquisa, java.awt.BorderLayout.WEST );
        javax.swing.JPanel legendaBaixo = util.ui.ComponentesWeb.transparente( new java.awt.BorderLayout() );
        legendaBaixo.add( legenda, java.awt.BorderLayout.SOUTH );
        linhaTopo.add( legendaBaixo, java.awt.BorderLayout.CENTER );

        // ---- tabela
        util.ui.EstiloUI.estilizarTabela( tabela_busca, false );
        tabela_busca.setFont( util.ui.EstiloUI.FONTE.deriveFont( 13f ) );
        tabela_busca.setRowHeight( 28 );
        tabela_busca.setShowVerticalLines( false );
        tabela_busca.setDefaultRenderer( Object.class, new RenderExistencia() );
        tabela_busca.setDefaultRenderer( String.class, new RenderExistencia() );
        tabela_busca.setDefaultRenderer( Double.class, new RenderExistencia() );
        String[] titulos = { "Cód.", "Designação", "Categoria", "Qtd", "Preço", "Crítico" };
        int[] larguras = { 46, 220, 150, 56, 84, 56 };
        javax.swing.table.TableColumnModel colunas = tabela_busca.getColumnModel();
        for ( int i = 0; i < titulos.length; i++ )
        {
            colunas.getColumn( i ).setHeaderValue( titulos[ i ] );
            colunas.getColumn( i ).setMaxWidth( Integer.MAX_VALUE );
            colunas.getColumn( i ).setPreferredWidth( larguras[ i ] );
        }
        colunas.getColumn( 0 ).setMaxWidth( 60 );
        colunas.getColumn( 5 ).setMaxWidth( 64 );
        jScrollPane1.setBorder( javax.swing.BorderFactory.createLineBorder( util.ui.MenuWeb.LINHA_QUENTE ) );
        jScrollPane1.getViewport().setBackground( Color.WHITE );

        // ---- estatística do produto seleccionado
        estatistica = new util.ui.EstatisticaExistencia( conexao, cod_armazem );
        estatistica.setPreferredSize( new java.awt.Dimension( 262, 300 ) );
        javax.swing.Timer atraso = new javax.swing.Timer( 180, e -> actualizarEstatistica() );
        atraso.setRepeats( false );
        tabela_busca.getSelectionModel().addListSelectionListener( e ->
        {
            if ( !e.getValueIsAdjusting() )
            {
                atraso.restart();
            }
        } );

        javax.swing.JPanel centro = util.ui.ComponentesWeb.transparente( new java.awt.BorderLayout( 10, 0 ) );
        centro.add( jScrollPane1, java.awt.BorderLayout.CENTER );
        centro.add( estatistica, java.awt.BorderLayout.EAST );

        javax.swing.JPanel corpo = util.ui.ComponentesWeb.transparente( new java.awt.BorderLayout( 0, 10 ) );
        corpo.setBorder( javax.swing.BorderFactory.createEmptyBorder( 10, 14, 10, 14 ) );
        corpo.add( linhaTopo, java.awt.BorderLayout.NORTH );
        corpo.add( centro, java.awt.BorderLayout.CENTER );

        // ---- acções (como na Forma de Pagamento)
        javax.swing.JButton btnEscolher = new javax.swing.JButton( "Escolher" );
        util.ui.ComponentesWeb.botao( btnEscolher, util.ui.ComponentesWeb.Variante.SUCESSO, "/imagens/confirmacao.png",
                "Usar o produto seleccionado (o mesmo que o duplo clique)" );
        btnEscolher.addActionListener( e -> escolherSeleccionado() );
        jButton1.setText( "Sair" );
        util.ui.ComponentesWeb.botao( jButton1, util.ui.ComponentesWeb.Variante.PERIGO, null, "Fechar sem escolher" );
        jButton1.setIcon( new util.ui.ComponentesWeb.IconeSair( 16, Color.WHITE ) );
        javax.swing.JPanel barra = new javax.swing.JPanel( new java.awt.BorderLayout() );
        barra.setBackground( Color.WHITE );
        barra.setBorder( javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder( 1, 0, 0, 0, util.ui.MenuWeb.LINHA_QUENTE ),
                javax.swing.BorderFactory.createEmptyBorder( 0, 14, 0, 6 ) ) );
        javax.swing.JLabel dica = new javax.swing.JLabel( "Estatística dos últimos 30 dias neste armazém: vendas FR/FT não anuladas e transferências" );
        dica.setFont( util.ui.EstiloUI.FONTE.deriveFont( 11.5f ) );
        dica.setForeground( util.ui.MenuWeb.TEXTO_SUAVE );
        javax.swing.JPanel botoes = new javax.swing.JPanel( new java.awt.FlowLayout( java.awt.FlowLayout.RIGHT, 8, 8 ) );
        botoes.setOpaque( false );
        botoes.add( btnEscolher );
        botoes.add( jButton1 );
        barra.add( dica, java.awt.BorderLayout.WEST );
        barra.add( botoes, java.awt.BorderLayout.EAST );

        javax.swing.JPanel raiz = new javax.swing.JPanel( new java.awt.BorderLayout() );
        raiz.setBackground( util.ui.MenuWeb.MARFIM );
        raiz.setBorder( javax.swing.BorderFactory.createLineBorder( util.ui.MenuWeb.AZUL_NOITE, 1 ) );
        raiz.add( cabecalho, java.awt.BorderLayout.NORTH );
        raiz.add( corpo, java.awt.BorderLayout.CENTER );
        raiz.add( barra, java.awt.BorderLayout.SOUTH );
        setContentPane( raiz );
        setIconImages( util.ui.MenuWeb.iconesAplicacao() );

        // ---- teclado: Esc sai; ↓ na pesquisa passa à lista; Enter na lista escolhe
        javax.swing.JRootPane rp = getRootPane();
        rp.registerKeyboardAction( e -> dispose(), javax.swing.KeyStroke.getKeyStroke( KeyEvent.VK_ESCAPE, 0 ),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW );
        // (Enter, F4 e a seta para baixo já são tratados no construtor)

        setSize( habitual );
        setLocationRelativeTo( null );
        txtDesignacao.requestFocusInWindow();
    }

    /** Mosaico da legenda: cor, nome e total (os rótulos são os do initComponents). */
    private javax.swing.JComponent chipLegenda( javax.swing.JLabel nome, String texto, javax.swing.JPanel cor, javax.swing.JLabel total )
    {
        javax.swing.JPanel m = new util.ui.ComponentesWeb.CaixaSuave( new java.awt.BorderLayout( 6, 0 ), Color.WHITE, util.ui.MenuWeb.LINHA_QUENTE );
        m.setBorder( javax.swing.BorderFactory.createEmptyBorder( 5, 8, 5, 10 ) );
        cor.setBorder( javax.swing.BorderFactory.createLineBorder( new Color( 180, 180, 180 ) ) );
        cor.setPreferredSize( new java.awt.Dimension( 14, 14 ) );
        javax.swing.JPanel caixaCor = util.ui.ComponentesWeb.transparente( new java.awt.GridBagLayout() );
        caixaCor.add( cor );
        nome.setText( texto );
        nome.setHorizontalAlignment( javax.swing.SwingConstants.LEFT );
        nome.setFont( util.ui.EstiloUI.FONTE_NEGRITO.deriveFont( 11.5f ) );
        nome.setForeground( util.ui.MenuWeb.TEXTO_SUAVE );
        total.setFont( util.ui.EstiloUI.FONTE_NEGRITO.deriveFont( 15f ) );
        total.setForeground( util.ui.MenuWeb.AZUL_NOITE );
        total.setHorizontalAlignment( javax.swing.SwingConstants.RIGHT );
        m.add( caixaCor, java.awt.BorderLayout.WEST );
        m.add( nome, java.awt.BorderLayout.CENTER );
        m.add( total, java.awt.BorderLayout.EAST );
        return m;
    }

    private void actualizarEstatistica()
    {
        int linha = tabela_busca.getSelectedRow();
        if ( linha < 0 )
        {
            estatistica.limpar();
            return;
        }
        DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
        int l = tabela_busca.convertRowIndexToModel( linha );
        try
        {
            estatistica.mostrar( Integer.parseInt( String.valueOf( modelo.getValueAt( l, 0 ) ) ),
                    String.valueOf( modelo.getValueAt( l, 1 ) ),
                    String.valueOf( modelo.getValueAt( l, 2 ) ),
                    String.valueOf( modelo.getValueAt( l, 3 ) ) );
        }
        catch ( NumberFormatException e )
        {
            estatistica.limpar();
        }
    }

    /** O mesmo que o duplo clique na linha seleccionada (ou na primeira). */
    private void escolherSeleccionado()
    {
        if ( tabela_busca.getRowCount() == 0 )
        {
            return;
        }
        if ( tabela_busca.getSelectedRow() < 0 )
        {
            tabela_busca.setRowSelectionInterval( 0, 0 );
        }
        tratarSelecaoTabela( tabela_busca.getSelectedRow() );
    }

    /**
     * Cores da legenda (Definicoes) por linha, como o RenderBusca, mas com a
     * linha seleccionada visível e os números alinhados à direita.
     */
    private class RenderExistencia extends javax.swing.table.DefaultTableCellRenderer
    {

        private final java.text.DecimalFormat preco = new java.text.DecimalFormat( "#,##0.00" );

        @Override
        public java.awt.Component getTableCellRendererComponent( javax.swing.JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column )
        {
            Object mostrar = value;
            if ( column == 4 && value instanceof Number )
            {
                mostrar = preco.format( ( ( Number ) value ).doubleValue() );
            }
            else if ( column == 5 )
            {
                mostrar = "true".equals( String.valueOf( value ) ) ? "Sim" : ( "false".equals( String.valueOf( value ) ) ? "Não" : "—" );
            }
            super.getTableCellRendererComponent( table, mostrar, isSelected, false, row, column );
            String critico = String.valueOf( table.getValueAt( row, 5 ) );
            String qtd = String.valueOf( table.getValueAt( row, 3 ) );
            int[] rgb = "true".equals( critico ) ? Definicoes.PRODUTO_CRITICO
                    : "0".equals( qtd ) ? Definicoes.STOCK_VAZIO
                    : "-".equals( qtd ) ? Definicoes.SERVICOS
                    : Definicoes.PRODUTO;
            if ( isSelected )
            {
                setBackground( util.ui.MenuWeb.AZUL_MARINHO );
                setForeground( Color.WHITE );
            }
            else
            {
                setBackground( new Color( rgb[ 0 ], rgb[ 1 ], rgb[ 2 ] ) );
                setForeground( util.ui.MenuWeb.TEXTO );
            }
            setFont( column == 1 ? util.ui.EstiloUI.FONTE_NEGRITO.deriveFont( 13f ) : util.ui.EstiloUI.FONTE.deriveFont( 13f ) );
            setHorizontalAlignment( column >= 3 && column <= 4 ? javax.swing.SwingConstants.RIGHT
                    : column == 5 || column == 0 ? javax.swing.SwingConstants.CENTER : javax.swing.SwingConstants.LEFT );
            setBorder( javax.swing.BorderFactory.createEmptyBorder( 0, 6, 0, 6 ) );
            return this;
        }
    }

//    public BuscaProdutoVisao( java.awt.Frame parent, boolean modal, int cod_armazem, int cod_janela, BDConexao conexao )
//    {
//        super( parent, modal );
//        initComponents();
//        setLocationRelativeTo( null );
//        this.cod_armazem = cod_armazem;
//        this.cod_janela = cod_janela;
//        txtDesignacao.requestFocus();
//        stoksController = new StoksController( conexao );
//        produtosImpostoController = new ProdutosImpostoController( conexao );
//        fonte_dados = stoksController.getFonte( cod_armazem, cod_janela );
//
//        tabela_busca.setDefaultRenderer( Object.class, new RenderBusca( cod_armazem, conexao ) );
//        txtDesignacao.requestFocus();
//
//        txtDesignacao.addKeyListener( new TratarEvento() );
//
//        setBackGroundLegenda();
////        updatePrecoIvaTabela();
//
//        try
//        {
//            adicionar_tabela();
//        }
//        catch ( Exception e )
//        {
//            e.printStackTrace();
//        }
//
//        // Adicione no construtor ou método initComponents()
//        tabela_busca.getInputMap( JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT )
//                .put( KeyStroke.getKeyStroke( "F4" ), "acaoF4" );
//
//        tabela_busca.getActionMap().put( "acaoF4", new AbstractAction()
//        {
//            @Override
//            public void actionPerformed( ActionEvent e )
//            {
//                // Simula o duplo clique chamando o mesmo método
//                int linha = tabela_busca.getSelectedRow();
//                if ( linha >= 0 )
//                {
//                    tratarSelecaoTabela( linha );
//                }
//            }
//        } );
//
//        tabela_busca.setSelectionMode( ListSelectionModel.SINGLE_SELECTION );
//
//        // Pintar a linha selecionada
//        tabela_busca.setRowSelectionAllowed( true );
//        tabela_busca.setFillsViewportHeight( true );
//
//        // Adicionar Key Binding para a tecla DOWN
//        InputMap im = tabela_busca.getInputMap( JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT );
//        ActionMap am = tabela_busca.getActionMap();
//
//        im.put( KeyStroke.getKeyStroke( "DOWN" ), "moveDown" );
//        am.put( "moveDown", new AbstractAction()
//        {
//            @Override
//            public void actionPerformed( ActionEvent e )
//            {
//                int selectedRow = tabela_busca.getSelectedRow();
//                int rowCount = tabela_busca.getRowCount();
//
//                if ( selectedRow < rowCount - 1 )
//                {
//                    tabela_busca.setRowSelectionInterval( selectedRow + 1, selectedRow + 1 );
//                    tabela_busca.scrollRectToVisible( tabela_busca.getCellRect( selectedRow + 1, 0, true ) );
//                }
//            }
//        } );
//
//    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings( "unchecked" )
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        jPanel1 = new javax.swing.JPanel();
        txtDesignacao = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabela_busca = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jPanelStockVazio = new javax.swing.JPanel();
        jPanelStockCritico = new javax.swing.JPanel();
        jPanelStockNormal = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jPanelServico = new javax.swing.JPanel();
        lbTiTulo = new javax.swing.JLabel();
        lbTotalServico = new javax.swing.JLabel();
        lbTotalStockVazio = new javax.swing.JLabel();
        lbTotalStockCritico = new javax.swing.JLabel();
        lbTotalStockNormal = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        lbTamnho = new javax.swing.JLabel();

        setDefaultCloseOperation( javax.swing.WindowConstants.DISPOSE_ON_CLOSE );
        setUndecorated( true );

        jPanel1.setBorder( javax.swing.BorderFactory.createTitledBorder( "" ) );

        tabela_busca.setFont( new java.awt.Font( "Segoe UI", 1, 16 ) ); // NOI18N
        tabela_busca.setModel( new javax.swing.table.DefaultTableModel(
                new Object[][]
                {

                },
                new String[]
                {
                    "Cod.", "Designacao", "Categoria", "Qtd", "Preço Venda", "Critico"
                }
        )
        {
            Class[] types = new Class[]
            {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.String.class, java.lang.Double.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean[]
            {
                false, false, false, false, false, false
            };

            public Class getColumnClass( int columnIndex )
            {
                return types[ columnIndex ];
            }

            public boolean isCellEditable( int rowIndex, int columnIndex )
            {
                return canEdit[ columnIndex ];
            }
        } );
        tabela_busca.addMouseListener( new java.awt.event.MouseAdapter()
        {
            public void mouseClicked( java.awt.event.MouseEvent evt )
            {
                tabela_buscaMouseClicked( evt );
            }
        } );
        jScrollPane1.setViewportView( tabela_busca );
        if ( tabela_busca.getColumnModel().getColumnCount() > 0 )
        {
            tabela_busca.getColumnModel().getColumn( 0 ).setPreferredWidth( 35 );
            tabela_busca.getColumnModel().getColumn( 1 ).setPreferredWidth( 400 );
            tabela_busca.getColumnModel().getColumn( 2 ).setPreferredWidth( 120 );
            tabela_busca.getColumnModel().getColumn( 3 ).setPreferredWidth( 10 );
            tabela_busca.getColumnModel().getColumn( 4 ).setPreferredWidth( 80 );
            tabela_busca.getColumnModel().getColumn( 5 ).setPreferredWidth( 1 );
        }

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout( jPanel1 );
        jPanel1.setLayout( jPanel1Layout );
        jPanel1Layout.setHorizontalGroup(
                jPanel1Layout.createParallelGroup( javax.swing.GroupLayout.Alignment.LEADING )
                        .addGroup( jPanel1Layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup( jPanel1Layout.createParallelGroup( javax.swing.GroupLayout.Alignment.LEADING )
                                        .addGroup( jPanel1Layout.createSequentialGroup()
                                                .addComponent( txtDesignacao, javax.swing.GroupLayout.PREFERRED_SIZE, 294, javax.swing.GroupLayout.PREFERRED_SIZE )
                                                .addGap( 0, 0, Short.MAX_VALUE ) )
                                        .addComponent( jScrollPane1 ) )
                                .addContainerGap() )
        );
        jPanel1Layout.setVerticalGroup(
                jPanel1Layout.createParallelGroup( javax.swing.GroupLayout.Alignment.LEADING )
                        .addGroup( jPanel1Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent( txtDesignacao, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE )
                                .addPreferredGap( javax.swing.LayoutStyle.ComponentPlacement.RELATED )
                                .addComponent( jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 399, javax.swing.GroupLayout.PREFERRED_SIZE )
                                .addContainerGap( javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) )
        );

        jButton1.setIcon( new javax.swing.ImageIcon( getClass().getResource( "/imagens/LOGOUT - VERMELHO/Logout 32x32.png" ) ) ); // NOI18N
        jButton1.addActionListener( new java.awt.event.ActionListener()
        {
            public void actionPerformed( java.awt.event.ActionEvent evt )
            {
                jButton1ActionPerformed( evt );
            }
        } );

        jLabel1.setFont( new java.awt.Font( "Lucida Grande", 1, 36 ) ); // NOI18N
        jLabel1.setText( "BUSCA DE PRODUTO" );

        jPanel3.setBackground( new java.awt.Color( 231, 248, 235 ) );
        jPanel3.setBorder( javax.swing.BorderFactory.createTitledBorder( null, "Legenda/Total", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font( "Lucida Grande", 1, 13 ) ) ); // NOI18N
        jPanel3.setLayout( new org.netbeans.lib.awtextra.AbsoluteLayout() );

        jPanelStockVazio.setBackground( new java.awt.Color( 255, 180, 180 ) );
        jPanelStockVazio.setBorder( javax.swing.BorderFactory.createTitledBorder( "" ) );

        javax.swing.GroupLayout jPanelStockVazioLayout = new javax.swing.GroupLayout( jPanelStockVazio );
        jPanelStockVazio.setLayout( jPanelStockVazioLayout );
        jPanelStockVazioLayout.setHorizontalGroup(
                jPanelStockVazioLayout.createParallelGroup( javax.swing.GroupLayout.Alignment.LEADING )
                        .addGap( 0, 0, Short.MAX_VALUE )
        );
        jPanelStockVazioLayout.setVerticalGroup(
                jPanelStockVazioLayout.createParallelGroup( javax.swing.GroupLayout.Alignment.LEADING )
                        .addGap( 0, 0, Short.MAX_VALUE )
        );

        jPanel3.add( jPanelStockVazio, new org.netbeans.lib.awtextra.AbsoluteConstraints( 110, 20, 41, 16 ) );

        jPanelStockCritico.setBackground( new java.awt.Color( 255, 239, 154 ) );
        jPanelStockCritico.setBorder( javax.swing.BorderFactory.createTitledBorder( "" ) );

        javax.swing.GroupLayout jPanelStockCriticoLayout = new javax.swing.GroupLayout( jPanelStockCritico );
        jPanelStockCritico.setLayout( jPanelStockCriticoLayout );
        jPanelStockCriticoLayout.setHorizontalGroup(
                jPanelStockCriticoLayout.createParallelGroup( javax.swing.GroupLayout.Alignment.LEADING )
                        .addGap( 0, 0, Short.MAX_VALUE )
        );
        jPanelStockCriticoLayout.setVerticalGroup(
                jPanelStockCriticoLayout.createParallelGroup( javax.swing.GroupLayout.Alignment.LEADING )
                        .addGap( 0, 0, Short.MAX_VALUE )
        );

        jPanel3.add( jPanelStockCritico, new org.netbeans.lib.awtextra.AbsoluteConstraints( 110, 40, 41, 16 ) );

        jPanelStockNormal.setBackground( new java.awt.Color( 255, 255, 255 ) );
        jPanelStockNormal.setBorder( javax.swing.BorderFactory.createTitledBorder( "" ) );

        javax.swing.GroupLayout jPanelStockNormalLayout = new javax.swing.GroupLayout( jPanelStockNormal );
        jPanelStockNormal.setLayout( jPanelStockNormalLayout );
        jPanelStockNormalLayout.setHorizontalGroup(
                jPanelStockNormalLayout.createParallelGroup( javax.swing.GroupLayout.Alignment.LEADING )
                        .addGap( 0, 0, Short.MAX_VALUE )
        );
        jPanelStockNormalLayout.setVerticalGroup(
                jPanelStockNormalLayout.createParallelGroup( javax.swing.GroupLayout.Alignment.LEADING )
                        .addGap( 0, 12, Short.MAX_VALUE )
        );

        jPanel3.add( jPanelStockNormal, new org.netbeans.lib.awtextra.AbsoluteConstraints( 110, 60, 41, -1 ) );

        jLabel4.setHorizontalAlignment( javax.swing.SwingConstants.RIGHT );
        jLabel4.setText( "stock vazio" );
        jPanel3.add( jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints( 10, 20, 90, 20 ) );

        jLabel5.setHorizontalAlignment( javax.swing.SwingConstants.RIGHT );
        jLabel5.setText( "stock critico" );
        jPanel3.add( jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints( 20, 40, 80, -1 ) );

        jLabel6.setHorizontalAlignment( javax.swing.SwingConstants.RIGHT );
        jLabel6.setText( "stock normal" );
        jPanel3.add( jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints( 10, 60, 90, -1 ) );

        jPanelServico.setBackground( new java.awt.Color( 144, 238, 144 ) );
        jPanelServico.setBorder( javax.swing.BorderFactory.createTitledBorder( "" ) );

        javax.swing.GroupLayout jPanelServicoLayout = new javax.swing.GroupLayout( jPanelServico );
        jPanelServico.setLayout( jPanelServicoLayout );
        jPanelServicoLayout.setHorizontalGroup(
                jPanelServicoLayout.createParallelGroup( javax.swing.GroupLayout.Alignment.LEADING )
                        .addGap( 0, 37, Short.MAX_VALUE )
        );
        jPanelServicoLayout.setVerticalGroup(
                jPanelServicoLayout.createParallelGroup( javax.swing.GroupLayout.Alignment.LEADING )
                        .addGap( 0, 12, Short.MAX_VALUE )
        );

        jPanel3.add( jPanelServico, new org.netbeans.lib.awtextra.AbsoluteConstraints( 110, 80, -1, -1 ) );

        lbTiTulo.setHorizontalAlignment( javax.swing.SwingConstants.RIGHT );
        lbTiTulo.setText( "servico" );
        jPanel3.add( lbTiTulo, new org.netbeans.lib.awtextra.AbsoluteConstraints( 10, 80, 90, -1 ) );

        lbTotalServico.setFont( new java.awt.Font( "Lucida Grande", 1, 13 ) ); // NOI18N
        lbTotalServico.setText( "0" );
        jPanel3.add( lbTotalServico, new org.netbeans.lib.awtextra.AbsoluteConstraints( 160, 80, 40, -1 ) );

        lbTotalStockVazio.setFont( new java.awt.Font( "Lucida Grande", 1, 13 ) ); // NOI18N
        lbTotalStockVazio.setText( "0" );
        jPanel3.add( lbTotalStockVazio, new org.netbeans.lib.awtextra.AbsoluteConstraints( 160, 20, 40, -1 ) );

        lbTotalStockCritico.setFont( new java.awt.Font( "Lucida Grande", 1, 13 ) ); // NOI18N
        lbTotalStockCritico.setText( "0" );
        jPanel3.add( lbTotalStockCritico, new org.netbeans.lib.awtextra.AbsoluteConstraints( 160, 40, 40, -1 ) );

        lbTotalStockNormal.setFont( new java.awt.Font( "Lucida Grande", 1, 13 ) ); // NOI18N
        lbTotalStockNormal.setText( "0" );
        jPanel3.add( lbTotalStockNormal, new org.netbeans.lib.awtextra.AbsoluteConstraints( 160, 60, 40, -1 ) );

        jLabel2.setText( "Total" );
        jPanel3.add( jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints( 220, 10, -1, 90 ) );

        lbTamnho.setFont( new java.awt.Font( "Lucida Grande", 1, 40 ) ); // NOI18N
        lbTamnho.setHorizontalAlignment( javax.swing.SwingConstants.LEFT );
        lbTamnho.setText( "0" );
        jPanel3.add( lbTamnho, new org.netbeans.lib.awtextra.AbsoluteConstraints( 260, 10, 120, 90 ) );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout( getContentPane() );
        getContentPane().setLayout( layout );
        layout.setHorizontalGroup(
                layout.createParallelGroup( javax.swing.GroupLayout.Alignment.LEADING )
                        .addGroup( layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup( layout.createParallelGroup( javax.swing.GroupLayout.Alignment.LEADING )
                                        .addComponent( jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE )
                                        .addGroup( layout.createSequentialGroup()
                                                .addComponent( jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 399, javax.swing.GroupLayout.PREFERRED_SIZE )
                                                .addPreferredGap( javax.swing.LayoutStyle.ComponentPlacement.RELATED, 53, Short.MAX_VALUE )
                                                .addComponent( jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE )
                                                .addPreferredGap( javax.swing.LayoutStyle.ComponentPlacement.RELATED )
                                                .addComponent( jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE ) ) )
                                .addContainerGap() )
        );
        layout.setVerticalGroup(
                layout.createParallelGroup( javax.swing.GroupLayout.Alignment.LEADING )
                        .addGroup( javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addContainerGap( javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE )
                                .addGroup( layout.createParallelGroup( javax.swing.GroupLayout.Alignment.LEADING, false )
                                        .addComponent( jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, 108, Short.MAX_VALUE )
                                        .addComponent( jLabel1 )
                                        .addComponent( jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) )
                                .addPreferredGap( javax.swing.LayoutStyle.ComponentPlacement.RELATED )
                                .addComponent( jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE )
                                .addContainerGap() )
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void tabela_buscaMouseClicked( java.awt.event.MouseEvent evt )
    {//GEN-FIRST:event_tabela_buscaMouseClicked
        // TODO add your handling code here:

        // Simula o duplo clique chamando o mesmo método
        int linha = tabela_busca.getSelectedRow();
        if ( linha >= 0 )
        {
            tratarSelecaoTabela( linha );
        }

//        if ( evt.getClickCount() == 2 )
//        {
//            if ( DVML.JANELA_ENTRADA == cod_janela )
//            {
//
//                DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
//                int linha = tabela_busca.getSelectedRow();
//                Integer codigo = Integer.parseInt( modelo.getValueAt( linha, 0 ).toString() );
//                EntradaPratosCompostosVisao.accao_codigo_interno_enter_busca_exterior( codigo );
//                dispose();
//
//            }
//            else if ( DVML.JANELA_ENTRADA_STOCK == cod_janela )
//            {
//
//                DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
//                int linha = tabela_busca.getSelectedRow();
//                Integer codigo = Integer.parseInt( modelo.getValueAt( linha, 0 ).toString() );
//                EntradaProdutoVisao.busca_produto_by_cod_interno_entrada(codigo );
//                dispose();
//
//            }
//            else if ( DVML.JANELA_VENDA == cod_janela )
//            {
//
//                DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
//                int linha = tabela_busca.getSelectedRow();
//                Integer codigo = Integer.parseInt( modelo.getValueAt( linha, 0 ).toString() );
//                VendaUsuarioVisao.accao_codigo_interno_enter_busca_exterior( codigo );
//                dispose();
//
//            }
//            else if ( DVML.JANELA_CARDEX == cod_janela )
//            {
//
//                DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
//                int linha = tabela_busca.getSelectedRow();
//                Integer codigo = Integer.parseInt( modelo.getValueAt( linha, 0 ).toString() );
////                CardexVisao.procedimentoBuscaLupa();
//                CardexVisao.procedimentoBusca( codigo );
//                dispose();
//
//            }
//            else if ( DVML.JANELA_SAIDA == cod_janela )
//            {
//
//                DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
//                int linha = tabela_busca.getSelectedRow();
//                Integer codigo = Integer.parseInt( modelo.getValueAt( linha, 0 ).toString() );
//                SaidaProdutoVisao.accao_codigo_interno_enter_busca_exterior( codigo );
//                dispose();
//
//            }
//            else if ( DVML.JANELA_VENDA_POS == cod_janela )
//            {
//
//                DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
//                int linha = tabela_busca.getSelectedRow();
//                Integer codigo = Integer.parseInt( modelo.getValueAt( linha, 0 ).toString() );
//                VendaPOSVisao.accao_codigo_interno_enter_busca_exterior( codigo );
//                dispose();
//
//            }
//            
//            else if ( DVML.JANELA_VENDA_OFICINA == cod_janela )
//            {
//
//                DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
//                int linha = tabela_busca.getSelectedRow();
//                Integer codigo = Integer.parseInt( modelo.getValueAt( linha, 0 ).toString() );
//                VendaOficinaUsuarioVisao.accao_codigo_interno_enter_busca_exterior( codigo );
//                dispose();
//
//            }
//            
//            else if ( DVML.JANELA_FICHA_TECNICA == cod_janela )
//            {
//
//                DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
//                int linha = tabela_busca.getSelectedRow();
//                Integer codigo = Integer.parseInt( modelo.getValueAt( linha, 0 ).toString() );
//                FichaTecnicaVisao.busca_produto_by_cod_interno( codigo );
//                dispose();
//
//            }
//            
//            else if ( DVML.JANELA_COMPRA == cod_janela )
//            {
//
//                DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
//                int linha = tabela_busca.getSelectedRow();
//                Integer codigo = Integer.parseInt( modelo.getValueAt( linha, 0 ).toString() );
//                try
//                {
//
//                    NovaEncomendaVisao.busca_produto_by_cod_interno( codigo );
//
//                }
//                catch ( Exception e )
//                {
//                }
//
//                try
//                {
//                    CompraInformalVisao.busca_produto_by_cod_interno_compra( codigo );
//                }
//                catch ( Exception e )
//                {
//                }
//
//                try
//                {
//                    TranferenciaArmazemVisao.accao_codigo_interno_enter_busca_exterior( codigo );
//                }
//                catch ( Exception e )
//                {
//                }
//
//                try
//                {
//                    AcertoStockVisao.accao_codigo_interno_enter_busca_exterior(codigo );
//                }
//                catch ( Exception e )
//                {
//                }
//
//                dispose();
//
//            }
//
//            else if ( DVML.JANELA_ESTORNO == cod_janela )
//            {
//
//                DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
//                int linha = tabela_busca.getSelectedRow();
//                Integer codigo = Integer.parseInt( modelo.getValueAt( linha, 0 ).toString() );
//                EstornoVisao.accao_codigo_interno_enter_busca_exterior( codigo );
//                dispose();
//
//            }
//            else if ( DVML.JANELA_PRODUTO == cod_janela )
//            {
//
//                DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
//                int linha = tabela_busca.getSelectedRow();
//                Integer codigo = Integer.parseInt( modelo.getValueAt( linha, 0 ).toString() );
//                ProdutosVisao.ver_dados( codigo );
//                dispose();
//
//            }
//            else if ( ( Objects.nonNull( NovaGestaoPedidosVisao.rbNao_lugar ) && NovaGestaoPedidosVisao.rbNao_lugar.isSelected() ) 
//                    && DVML.JANELA_RETAURANTE == cod_janela )
//            {
//
//                DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
//                int linha = tabela_busca.getSelectedRow();
//                Integer codigo = Integer.parseInt( modelo.getValueAt( linha, 0 ).toString() );
//                NovaGestaoPedidosVisao.accao_codigo_interno_enter_busca_exterior( codigo );
//                dispose();
//
//            }
//            else if ( DVML.JANELA_VENDA_EXPRESSO == cod_janela )
//            {
//
//                DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
//                int linha = tabela_busca.getSelectedRow();
//                Integer codigo = Integer.parseInt( modelo.getValueAt( linha, 0 ).toString() );
//                VendasPraticasVisao.accao_codigo_interno_enter_busca_exterior( codigo );
//                dispose();
//
//            }
//            else if ( DVML.JANELA_RECOLHA == cod_janela )
//            {
//
//                DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
//                int linha = tabela_busca.getSelectedRow();
//                Integer codigo = Integer.parseInt( modelo.getValueAt( linha, 0 ).toString() );
//                RecolhaPedidosVisao.accao_codigo_interno_enter_busca_exterior( codigo );
//                dispose();
//
//            }
//            else if ( DVML.JANELA_ASSOCIACAO == cod_janela )
//            {
//
//                DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
//                int linha = tabela_busca.getSelectedRow();
//                Integer codigo = Integer.parseInt( modelo.getValueAt( linha, 0 ).toString() );
//                AssociacaoServicoVisao.adcionarItem( codigo );
//                dispose();
//
//            }
//        }
    }//GEN-LAST:event_tabela_buscaMouseClicked

    private void tratarSelecaoTabela( int linha )
    {
        DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
        Integer codigo = Integer.parseInt( modelo.getValueAt( linha, 0 ).toString() );

        if ( aoEscolher != null )
        {
            dispose();
            aoEscolher.accept( codigo );
            return;
        }

        if ( DVML.JANELA_ENTRADA == cod_janela )
        {

            EntradaPratosCompostosVisao.accao_codigo_interno_enter_busca_exterior( codigo );
            dispose();

        }
        else if ( DVML.JANELA_ENTRADA_STOCK == cod_janela )
        {

            EntradaProdutoVisao.busca_produto_by_cod_interno_entrada( codigo );
            dispose();

        }
        else if ( DVML.JANELA_VENDA == cod_janela )
        {

//            try
//            {
//                VendaUsuarioVisao.accao_codigo_interno_enter_busca_exterior( codigo );
//
//            }
//            catch ( Exception e )
//            {
//                e.printStackTrace();
//            }
            try
            {
              
                FormVendaResponsivaVisaoTop.accao_codigo_interno_enter_busca_exterior( codigo );

            }
            catch ( Exception e )
            {
                e.printStackTrace();
            }
            dispose();

        }
        else if ( DVML.JANELA_CARDEX == cod_janela )
        {

            CardexVisao.procedimentoBusca( codigo );
            dispose();

        }
        else if ( DVML.JANELA_SAIDA == cod_janela )
        {

            SaidaProdutoVisao.accao_codigo_interno_enter_busca_exterior( codigo );
            dispose();

        }
        else if ( DVML.JANELA_VENDA_POS == cod_janela )
        {

            VendaPOSVisao.accao_codigo_interno_enter_busca_exterior( codigo );
            dispose();

        }

        else if ( DVML.JANELA_VENDA_OFICINA == cod_janela )
        {

            VendaOficinaUsuarioVisao.accao_codigo_interno_enter_busca_exterior( codigo );
            dispose();

        }

        else if ( DVML.JANELA_FICHA_TECNICA == cod_janela )
        {

            FichaTecnicaVisao.busca_produto_by_cod_interno( codigo );
            dispose();

        }

        else if ( DVML.JANELA_COMPRA == cod_janela )
        {

            try
            {

                NovaEncomendaVisao.busca_produto_by_cod_interno( codigo );

            }
            catch ( Exception e )
            {
            }

            try
            {
                CompraInformalVisao.busca_produto_by_cod_interno_compra( codigo );
            }
            catch ( Exception e )
            {
            }

            try
            {
                TranferenciaArmazemVisao.accao_codigo_interno_enter_busca_exterior( codigo );
            }
            catch ( Exception e )
            {
            }

            try
            {
                AcertoStockVisao.accao_codigo_interno_enter_busca_exterior( codigo );
            }
            catch ( Exception e )
            {
            }

            dispose();

        }

        else if ( DVML.JANELA_ESTORNO == cod_janela )
        {

            EstornoVisao.accao_codigo_interno_enter_busca_exterior( codigo );
            dispose();

        }
        else if ( DVML.JANELA_PRODUTO == cod_janela )
        {

            ProdutosVisao.ver_dados( codigo );
            dispose();

        }
        else if ( DVML.JANELA_RETAURANTE == cod_janela )
//        else if ( ( Objects.nonNull( NovaGestaoPedidosVisao.rbNao_lugar ) && NovaGestaoPedidosVisao.rbNao_lugar.isSelected() )
//                && DVML.JANELA_RETAURANTE == cod_janela )
        {

            NovaGestaoPedidosVisao.accao_codigo_interno_enter_busca_exterior( codigo );
            dispose();

        }
        else if ( DVML.JANELA_VENDA_EXPRESSO == cod_janela )
        {

            VendasPraticasVisao.accao_codigo_interno_enter_busca_exterior( codigo );
            dispose();

        }
        else if ( DVML.JANELA_RECOLHA == cod_janela )
        {

            RecolhaPedidosVisao.accao_codigo_interno_enter_busca_exterior( codigo );
            dispose();

        }
        else if ( DVML.JANELA_ASSOCIACAO == cod_janela )
        {

            AssociacaoServicoVisao.adcionarItem( codigo );
            dispose();

        }

    }

    private void jButton1ActionPerformed( java.awt.event.ActionEvent evt )
    {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_jButton1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main( String args[] )
    {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try
        {
            for ( javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels() )
            {
                if ( "Nimbus".equals( info.getName() ) )
                {
                    javax.swing.UIManager.setLookAndFeel( info.getClassName() );
                    break;
                }
            }
        }
        catch ( ClassNotFoundException ex )
        {
            java.util.logging.Logger.getLogger( BuscaProdutoVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( InstantiationException ex )
        {
            java.util.logging.Logger.getLogger( BuscaProdutoVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( IllegalAccessException ex )
        {
            java.util.logging.Logger.getLogger( BuscaProdutoVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( javax.swing.UnsupportedLookAndFeelException ex )
        {
            java.util.logging.Logger.getLogger( BuscaProdutoVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater( new Runnable()
        {
            public void run()
            {
                BuscaProdutoVisao dialog = new BuscaProdutoVisao( new javax.swing.JFrame(), true, 1, 0, BDConexao.getInstancia() );
                dialog.addWindowListener( new java.awt.event.WindowAdapter()
                {
                    @Override
                    public void windowClosing( java.awt.event.WindowEvent e )
                    {
                        System.exit( 0 );
                    }
                } );
                dialog.setVisible( true );
            }
        } );
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanelServico;
    private javax.swing.JPanel jPanelStockCritico;
    private javax.swing.JPanel jPanelStockNormal;
    private javax.swing.JPanel jPanelStockVazio;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lbTamnho;
    private javax.swing.JLabel lbTiTulo;
    private javax.swing.JLabel lbTotalServico;
    private javax.swing.JLabel lbTotalStockCritico;
    private javax.swing.JLabel lbTotalStockNormal;
    private javax.swing.JLabel lbTotalStockVazio;
    private javax.swing.JTable tabela_busca;
    private javax.swing.JTextField txtDesignacao;
    // End of variables declaration//GEN-END:variables

//    class TratarEvento implements KeyListener
//    {
//
//        String prefixo = "";
//
//        public void keyPressed( KeyEvent evt )
//        {
//
//            if ( evt.getKeyCode() != KeyEvent.VK_BACK_SPACE && evt.getKeyCode() != KeyEvent.VK_ENTER )
//            {
//                char key = evt.getKeyChar();
//                prefixo = txtDesignacao.getText().trim() + key;
//                //adicionar( stockDao.getStockLIKE_Nome( prefixo ) );
//                adicionar( prefixo );
//
//            }
//            else if ( evt.getKeyCode() == KeyEvent.VK_BACK_SPACE )
//            {
//                try
//                {
//
//                    prefixo = prefixo.toString().trim().substring( 0, prefixo.length() - 1 );
//                    // adicionar( stockDao.getStockLIKE_Nome( prefixo ) );
//                    adicionar( prefixo );
//
//                }
//                catch ( Exception e )
//                {
//
//                }
//
//            }
//        }
//
//        public void keyReleased( KeyEvent evt )
//        {
//        }
//
//        public void keyTyped( KeyEvent evt )
//        {
//        }
//
//    }
//
//    private void adicionar( String designacao )
//    {
//        int contTotal = 0, contTotalStockVazio = 0, contTotalStockCritco = 0, contTotalStockNormal = 0, contTotalServico = 0;
//        Iterator<BuscaModeloProduto> iterator = fonte_dados.iterator();
//        DefaultTableModel modelo = (DefaultTableModel) tabela_busca.getModel();
//        modelo.setRowCount( 0 );
//
//        while ( iterator.hasNext() )
//        {
//
//            BuscaModeloProduto next = iterator.next();
//            if ( next.getDesignacao().toLowerCase().contains( designacao.toLowerCase() ) )
//            {
//                contTotal++;
//
//                if ( next.getQtd().equals( "0" ) )
//                {
//                    contTotalStockVazio++;
//                }
//
//                if ( next.getEstadoCritico().equals( "true" ) )
//                {
//                    contTotalStockCritco++;
//                }
//
//                if ( next.getQtd().equals( "-" ) )
//                {
//                    contTotalServico++;
//                }
//
//                else if ( Double.parseDouble( next.getQtd() ) != 0 && next.getEstadoCritico().equals( "false" ) )
//                {
//                    contTotalStockNormal++;
//                }
//
//                modelo.addRow(
//                        new Object[]
//                        {
//                            next.getCodigo(),
//                            next.getDesignacao(),
//                            next.getCategoria(),
//                            next.getQtd(),
//                            next.getPrecoVenda(),
//                            next.getEstadoCritico()
//
//                        }
//                );
//
//            }
//
//        }
//
//        lbTotalStockVazio.setText( String.valueOf( contTotalStockVazio ) );
//
//        lbTotalServico.setText( String.valueOf( contTotalServico ) );
//        lbTotalStockCritico.setText( String.valueOf( contTotalStockCritco ) );
//        lbTotalStockNormal.setText( String.valueOf( contTotalStockNormal ) );
//        lbTamnho.setText( String.valueOf( contTotal ) );
//    }
    class TratarEvento implements KeyListener
    {

        String prefixo = "";

        @Override
        public void keyPressed( KeyEvent evt )
        {
            int keyCode = evt.getKeyCode();

            // Teclas de navegação
            if ( keyCode == KeyEvent.VK_DOWN )
            {
                if ( tabela_busca.getRowCount() > 0 )
                {
                    int selected = tabela_busca.getSelectedRow();
                    int next = ( selected < 0 ) ? 0 : Math.min( selected + 1, tabela_busca.getRowCount() - 1 );
                    tabela_busca.requestFocus();
                    tabela_busca.setRowSelectionInterval( next, next );
                    tabela_busca.scrollRectToVisible( tabela_busca.getCellRect( next, 0, true ) );
                }
                return; // interrompe processamento normal
            }
            else if ( keyCode == KeyEvent.VK_UP )
            {
                if ( tabela_busca.getRowCount() > 0 )
                {
                    int selected = tabela_busca.getSelectedRow();
                    int prev = ( selected > 0 ) ? selected - 1 : 0;
                    tabela_busca.requestFocus();
                    tabela_busca.setRowSelectionInterval( prev, prev );
                    tabela_busca.scrollRectToVisible( tabela_busca.getCellRect( prev, 0, true ) );
                }
                return;
            }

            // Teclas de busca
            if ( keyCode != KeyEvent.VK_BACK_SPACE && keyCode != KeyEvent.VK_ENTER )
            {
                char key = evt.getKeyChar();
                prefixo = txtDesignacao.getText().trim() + key;
                adicionar( prefixo );
            }
            else if ( keyCode == KeyEvent.VK_BACK_SPACE )
            {
                try
                {
                    prefixo = prefixo.trim().substring( 0, Math.max( 0, prefixo.length() - 1 ) );
                    adicionar( prefixo );
                }
                catch ( Exception e )
                {
                    // ignorar
                }
            }
        }

        @Override
        public void keyReleased( KeyEvent evt )
        {
        }

        @Override
        public void keyTyped( KeyEvent evt )
        {
        }
    }

    private void adicionar( String designacao )
    {
        DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
        modelo.setRowCount( 0 );

        int contTotal = 0, contTotalStockVazio = 0, contTotalStockCritco = 0, contTotalStockNormal = 0, contTotalServico = 0;

        for ( BuscaModeloProduto next : fonte_dados )
        {
            if ( next.getDesignacao().toLowerCase().contains( designacao.toLowerCase() ) )
            {
                contTotal++;

                if ( next.getQtd().equals( "0" ) )
                {
                    contTotalStockVazio++;
                }
                if ( next.getEstadoCritico().equals( "true" ) )
                {
                    contTotalStockCritco++;
                }
                if ( next.getQtd().equals( "-" ) )
                {
                    contTotalServico++;
                }
                else if ( !next.getQtd().equals( "0" ) && next.getEstadoCritico().equals( "false" ) )
                {
                    contTotalStockNormal++;
                }

                modelo.addRow( new Object[]
                {
                    next.getCodigo(),
                    next.getDesignacao(),
                    next.getCategoria(),
                    next.getQtd(),
                    next.getPrecoVenda(),
                    next.getEstadoCritico()
                } );
            }
        }

        lbTotalStockVazio.setText( String.valueOf( contTotalStockVazio ) );
        lbTotalServico.setText( String.valueOf( contTotalServico ) );
        lbTotalStockCritico.setText( String.valueOf( contTotalStockCritco ) );
        lbTotalStockNormal.setText( String.valueOf( contTotalStockNormal ) );
        lbTamnho.setText( String.valueOf( contTotal ) );

        // Selecionar a primeira linha após atualização
        if ( tabela_busca.getRowCount() > 0 )
        {
            tabela_busca.setRowSelectionInterval( 0, 0 );
        }
    }

    private void adicionar_tabela()
    {

        int contTotal = 0, contTotalStockVazio = 0, contTotalStockCritco = 0, contTotalStockNormal = 0, contTotalServico = 0;
        DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
        modelo.setRowCount( 0 );
        Iterator<BuscaModeloProduto> iterator = fonte_dados.iterator();
        System.err.println( "SIZE-ITERATOR: " + fonte_dados.size() );
        while ( iterator.hasNext() )
        {
            contTotal++;

            BuscaModeloProduto next = iterator.next();

            if ( next.getQtd().equals( "0" ) )
            {
                contTotalStockVazio++;
            }

            if ( next.getEstadoCritico().equals( "true" ) )
            {
                contTotalStockCritco++;
            }

            if ( next.getQtd().equals( "-" ) )
            {
                contTotalServico++;
            }
            else if ( Double.parseDouble( next.getQtd() ) != 0 && next.getEstadoCritico().equals( "false" ) )
            {
                contTotalStockNormal++;
            }

            modelo.addRow(
                    new Object[]
                    {
                        next.getCodigo(),
                        next.getDesignacao(),
                        next.getCategoria(),
                        next.getQtd(),
                        next.getPrecoVenda(),
                        next.getEstadoCritico()

                    }
            );

        }
        lbTotalStockVazio.setText( String.valueOf( contTotalStockVazio ) );
        lbTotalServico.setText( String.valueOf( contTotalServico ) );
        lbTotalStockCritico.setText( String.valueOf( contTotalStockCritco ) );
        lbTotalStockNormal.setText( String.valueOf( contTotalStockNormal ) );
        lbTamnho.setText( String.valueOf( contTotal ) );

    }
//    private void adicionar_tabela()
//    {
//
//        int contTotal = 0, contTotalStockVazio = 0, contTotalStockCritco = 0, contTotalStockNormal = 0, contTotalServico = 0;
//        DefaultTableModel modelo = ( DefaultTableModel ) tabela_busca.getModel();
//        modelo.setRowCount( 0 );
//        Iterator<BuscaModeloProduto> iterator = fonte_dados.iterator();
//        System.err.println( "SIZE-ITERATOR: " +iterator.le );
//        while ( iterator.hasNext() )
//        {
//            contTotal++;
//
//            BuscaModeloProduto next = iterator.next();
//
//            if ( next.getQtd().equals( "0" ) )
//            {
//                contTotalStockVazio++;
//            }
//
//            if ( next.getEstadoCritico().equals( "true" ) )
//            {
//                contTotalStockCritco++;
//            }
//
//            if ( next.getQtd().equals( "-" ) )
//            {
//                contTotalServico++;
//            }
//            else if ( Double.parseDouble( next.getQtd() ) != 0 && next.getEstadoCritico().equals( "false" ) )
//            {
//                contTotalStockNormal++;
//            }
//
//            modelo.addRow(
//                    new Object[]
//                    {
//                        next.getCodigo(),
//                        next.getDesignacao(),
//                        next.getCategoria(),
//                        next.getQtd(),
//                        next.getPrecoVenda(),
//                        next.getEstadoCritico()
//
//                    }
//            );
//
//        }
//        lbTotalStockVazio.setText( String.valueOf( contTotalStockVazio ) );
//        lbTotalServico.setText( String.valueOf( contTotalServico ) );
//        lbTotalStockCritico.setText( String.valueOf( contTotalStockCritco ) );
//        lbTotalStockNormal.setText( String.valueOf( contTotalStockNormal ) );
//        lbTamnho.setText( String.valueOf( contTotal ) );
//
//    }

    private void setBackGroundLegenda()
    {
        jPanelStockCritico.setBackground( new Color( Definicoes.PRODUTO_CRITICO[ 0 ],
                Definicoes.PRODUTO_CRITICO[ 1 ], Definicoes.PRODUTO_CRITICO[ 2 ] ) );
        jPanelStockNormal.setBackground( new Color( Definicoes.PRODUTO[ 0 ],
                Definicoes.PRODUTO[ 1 ], Definicoes.PRODUTO[ 2 ] ) );
        jPanelStockVazio.setBackground( new Color( Definicoes.STOCK_VAZIO[ 0 ],
                Definicoes.STOCK_VAZIO[ 1 ], Definicoes.STOCK_VAZIO[ 2 ] ) );
        jPanelServico.setBackground( new Color( Definicoes.SERVICOS[ 0 ],
                Definicoes.SERVICOS[ 1 ], Definicoes.SERVICOS[ 2 ] ) );
    }

}
