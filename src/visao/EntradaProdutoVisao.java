/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package visao;


import java.sql.Connection;
import comercial.controller.ArmazensController;
import comercial.controller.DocumentosController;
import comercial.controller.EntradasController;
import comercial.controller.FornecedoresController;
import comercial.controller.ItemEntradasController;
import comercial.controller.MovimentacaoController;
import comercial.controller.ProdutosController;
import comercial.controller.StoksController;
import comercial.controller.TipoProdutosController;
import controller.TipoProdutoController;
import dao.ArmazemDao;
import dao.EntradaDao;
import dao.ProdutoDao;
import dao.StockDao;
import dao.TipoProdutoDao;
import dao.UsuarioDao;
import entity.TbArmazem;
import entity.TbEntrada;
import entity.TbFornecedor;
import entity.TbItemEntradas;
import entity.TbProduto;
import entity.TbStock;
import entity.TbTipoProduto;
import entity.TbUsuario;
import exemplos.PermitirNumeros;
import java.awt.Frame;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManagerFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import lista.ListaEntradaProdutos;
import util.BDConexao;
import util.DVML;
import util.JPAEntityMannagerFactoryUtil;
import util.MetodosUtil;

public class EntradaProdutoVisao extends javax.swing.JFrame
{

    private static EntityManagerFactory emf = JPAEntityMannagerFactoryUtil.em;
    private static ProdutoDao produtoDao = new ProdutoDao(emf );

    private EntradaDao entradaDao = new EntradaDao( emf );
    private static StockDao stockDao = new StockDao( emf );
    private TipoProdutoDao tipoProdutoDao = new TipoProdutoDao( emf );
    private static ArmazemDao armazemDao = new ArmazemDao( emf );
    private UsuarioDao usuarioDao = new UsuarioDao( emf );
    private TbEntrada entrada;
    private String armazem = "";
    private static int codigo = 0;
    private Frame parent;
    private boolean stocavel = true;
    private static int idUser;
    private static int id_armzem = 1;
    private int linha_actual = -1;
    private String cod_barra, cod_produto;
    private static ProdutosController produtosController;
    private static FornecedoresController fornecedoresController;
//    private static ArmazensController armazensController;
    private static TipoProdutosController tipoProdutoController;
    private static StoksController stoksController;
    private static TbProduto produtoGlobal;
    private static ItemEntradasController itemEntradasController;
    private static EntradasController entradasController;
    private static BDConexao conexaoTransaction;
    private static BDConexao conexao;
    private static DocumentosController documentosController;
    private static ArmazensController armazensController;
    // private OperacaoSistemaUtil osu =  new OperacaoSistemaUtil();

    // =====================================================================
    // LAYOUT WEB (padrão dos formulários do SysKitandaHotel, responsivo)
    // Artigo (códigos, categoria, produto e quantidades), tabela dos artigos
    // a dar entrada e barra de acções. Componentes e eventos são os mesmos.
    // =====================================================================
    private void montarLayoutWeb()
    {
        lbCodigoProduto.setText( "Código interno" );
        lbCategoria2.setText( "Código de barras" );
        lbCategoria3.setText( "Código manual" );
        lbCategoria.setText( "Categoria" );
        lbProduto.setText( "Produto" );
        lbQuantidadeExistente.setText( "Existente" );
        lbQuantidadeEntrar.setText( "Qtd a entrar *" );
        for ( javax.swing.JLabel l : new javax.swing.JLabel[]
        {
            lbCodigoProduto, lbCategoria2, lbCategoria3, lbCategoria, lbProduto, lbQuantidadeExistente, lbQuantidadeEntrar
        } )
        {
            l.setHorizontalAlignment( javax.swing.SwingConstants.LEFT );
        }
        util.ui.FormularioWeb.campoTexto( txtCodigoProduto, txtCodigoBarra, txtCodigoManual, txtQuatidadeExistente, txtQuatindade );
        util.ui.FormularioWeb.combo( cmbArmazem, cmbSubFamilia, cmbProduto );
        for ( javax.swing.JTextField t : new javax.swing.JTextField[]
        {
            txtQuatidadeExistente, txtQuatindade
        } )
        {
            t.setFont( util.ui.EstiloUI.FONTE_NEGRITO.deriveFont( 14f ) );
            t.setHorizontalAlignment( javax.swing.JTextField.CENTER );
        }
        txtCodigoProduto.setToolTipText( "Código interno do artigo; Enter procura-o" );
        txtCodigoBarra.setToolTipText( "Código de barras; Enter procura o artigo" );

        jButton4.setText( "" );
        btn_adicionar.setText( "Adicionar" );
        util.ui.ComponentesWeb.botao( btn_adicionar, util.ui.ComponentesWeb.Variante.SUCESSO, null,
                "Lançar o artigo com a quantidade indicada" );
        btn_remover.setText( "Remover" );
        util.ui.ComponentesWeb.botao( btn_remover, util.ui.ComponentesWeb.Variante.AVISO, null,
                "Remover a linha seleccionada na tabela" );
        javax.swing.JPanel botoes = util.ui.ComponentesWeb.transparente( new java.awt.FlowLayout( java.awt.FlowLayout.RIGHT, 8, 0 ) );
        botoes.add( btn_adicionar );
        botoes.add( btn_remover );

        util.ui.ComponentesWeb.Cartao artigo = util.ui.FormularioWeb.cartao( "Artigo", util.ui.ComponentesWeb.VERDE,
                util.ui.FormularioWeb.pilha( 8,
                        util.ui.FormularioWeb.grelha( 180, 3,
                                util.ui.ComponentesWeb.campo( lbCodigoProduto,
                                        util.ui.FormularioWeb.comBotao( txtCodigoProduto, jButton4, "Pesquisar o artigo pelo nome (F1)" ) ),
                                util.ui.ComponentesWeb.campo( lbCategoria2, txtCodigoBarra ),
                                util.ui.ComponentesWeb.campo( lbCategoria3, txtCodigoManual ) ),
                        util.ui.FormularioWeb.grelha( 160, 4,
                                util.ui.ComponentesWeb.campo( lbCategoria, cmbSubFamilia ),
                                util.ui.ComponentesWeb.campo( lbProduto, cmbProduto ),
                                util.ui.ComponentesWeb.campo( lbQuantidadeExistente, txtQuatidadeExistente ),
                                util.ui.ComponentesWeb.campo( lbQuantidadeEntrar, txtQuatindade ) ),
                        botoes ) );

        util.ui.EstiloUI.estilizarTabela( table, true );
        table.setRowHeight( 30 );
        jScrollPane1.setBorder( new javax.swing.border.LineBorder( util.ui.ComponentesWeb.LINHA, 1, true ) );
        jScrollPane1.getViewport().setBackground( java.awt.Color.WHITE );
        jScrollPane1.setPreferredSize( new java.awt.Dimension( 600, 240 ) );
        jScrollPane1.setMinimumSize( new java.awt.Dimension( 300, 140 ) );
        util.ui.ComponentesWeb.Cartao itens = util.ui.FormularioWeb.cartao( "Artigos a dar entrada", util.ui.ComponentesWeb.AZUL_VIVO, jScrollPane1 );
        itens.adicionarAccao( etiquetaLinhasWeb( table ) );

        lbFornecedor.setFont( util.ui.EstiloUI.FONTE_NEGRITO.deriveFont( 13f ) );
        lbFornecedor.setForeground( java.awt.Color.WHITE );
        lbArmazem.setText( "Armazém" );
        cmbArmazem.setPreferredSize( new java.awt.Dimension( 200, 30 ) );
        javax.swing.JPanel direita = util.ui.ComponentesWeb.transparente( new util.ui.EstiloUI.WrapLayout( java.awt.FlowLayout.RIGHT, 12, 0 ) );
        direita.add( lbFornecedor );
        direita.add( util.ui.FormularioWeb.campoCabecalho( lbArmazem, cmbArmazem ) );

        btn_salvar.setText( "Efectuar entrada" );
        util.ui.FormularioWeb.botaoSalvar( btn_salvar, "Gravar a entrada dos artigos no stock" );
        btnCancelar.setText( "Sair" );
        util.ui.FormularioWeb.botaoSair( btnCancelar, "Fechar esta janela" );

        util.ui.FormularioWeb.montar( this,
                util.ui.FormularioWeb.cabecalho( "Entrada de Produtos", "Entrada de artigos no stock do armazém", direita ),
                util.ui.FormularioWeb.pilha( 10, artigo, itens ),
                util.ui.FormularioWeb.barraAccoes( util.ui.FormularioWeb.dica( "F1 pesquisa o artigo  ·  Enter nos códigos procura" ),
                        btn_salvar, btnCancelar ),
                "Kitanda  ·  Entrada de Produtos" );
        util.ui.FormularioWeb.ajustar( this, 1100, 740, 800, 540 );
    }

    /** Etiqueta com o número de linhas da tabela (acompanha a troca de modelo). */
    private static util.ui.ComponentesWeb.Etiqueta etiquetaLinhasWeb( final javax.swing.JTable t )
    {
        final util.ui.ComponentesWeb.Etiqueta e = new util.ui.ComponentesWeb.Etiqueta( "0 linhas", util.ui.ComponentesWeb.AZUL_VIVO );
        final Runnable contar = () ->
        {
            int n = t.getRowCount();
            e.setText( n + ( n == 1 ? " linha" : " linhas" ) );
        };
        t.getModel().addTableModelListener( ev -> contar.run() );
        t.addPropertyChangeListener( "model", ev ->
        {
            t.getModel().addTableModelListener( x -> contar.run() );
            contar.run();
        } );
        contar.run();
        return e;
    }

    public EntradaProdutoVisao( java.awt.Frame parent, boolean modal, int idUser, String cod_barra, BDConexao conexao ) throws SQLException
    {

        //super(parent, modal);
        initComponents();
        setLocationRelativeTo( null );
        this.conexao = conexao;
        this.idUser = idUser;
        produtosController = new ProdutosController( EntradaProdutoVisao.conexao );
        documentosController = new DocumentosController( EntradaProdutoVisao.conexao );
        tipoProdutoController = new TipoProdutosController( EntradaProdutoVisao.conexao );
        entradasController = new EntradasController( EntradaProdutoVisao.conexao );
        itemEntradasController = new ItemEntradasController( EntradaProdutoVisao.conexao );
        stoksController = new StoksController( EntradaProdutoVisao.conexao );
        armazensController = new ArmazensController( EntradaProdutoVisao.conexao );
        fornecedoresController = new FornecedoresController( EntradaProdutoVisao.conexao );
        cmbArmazem.setModel( new DefaultComboBoxModel( armazemDao.buscaTodos1() ) );
//        DVML.activar_cmb_armazem(cmbArmazem);
        cmbSubFamilia.setModel( new DefaultComboBoxModel( tipoProdutoDao.getAllCategoria() ) );
        cmbProduto.setModel( new DefaultComboBoxModel( produtoDao.getAllDesingnacaoProduto() ) );
        txtCodigoProduto.setDocument( new PermitirNumeros() );
        txtQuatindade.setDocument( new PermitirNumeros() );
        txtCodigoBarra.setText( cod_barra );
        accao_combo_categoria();
        lbFornecedor.setVisible( false );
        txtQuatidadeExistente.setText( String.valueOf( conexao.getQtdExistenteStock( getCodigoProduto(), getIdArmazem() ) ) );
        MetodosUtil.FUNCAO_F1( this, modal, getCodigoArmazem(), DVML.JANELA_ENTRADA );
        MetodosUtil.setArmazemByCampoConfigArmazem( cmbArmazem, conexao, idUser );
        // aspecto dos formulários do SysKitandaHotel, sobre o initComponents
        util.ui.LayoutSeguro.aplicar( this, "Entrada de produtos", this::montarLayoutWeb );
    }

    public EntradaProdutoVisao( java.awt.Frame parent, boolean modal, int idUser, String codigo, BDConexao conexao, String armazem, int chamada )
    {

        //super(parent, modal);
        initComponents();
        setLocationRelativeTo( null );
        this.conexao = conexao;
        this.idUser = idUser;
        this.cod_produto = codigo;

        cmbSubFamilia.setModel( new DefaultComboBoxModel( tipoProdutoDao.getAllCategoria() ) );
        cmbProduto.setModel( new DefaultComboBoxModel( produtoDao.getAllDesingnacaoProduto() ) );
        if ( chamada == 1 )
        {
            txtCodigoBarra.setText( codigo );
            cmbSubFamilia.setSelectedItem( produtoDao.getProdutoByCodigoBarra( codigo ).getCodTipoProduto().getDesignacao() );
            cmbProduto.setSelectedItem( produtoDao.getProdutoByCodigoBarra( codigo ).getDesignacao() );
            accao_enter_cod_barra();
            txtQuatindade.requestFocus();
        }
        else
        {
            System.out.println( "CHEGUEI AQUI 1111111" );
            //System.out.println("CODIGO: ++++++++ = " +cod_produto);
            //txtCodigoProduto.setText("22222");
            cmbSubFamilia.setSelectedItem( produtoDao.getProdutoByCodigoProduto( Integer.parseInt( codigo ) ).getCodTipoProduto().getDesignacao() );
            cmbProduto.setSelectedItem( produtoDao.getProdutoByCodigoProduto( Integer.parseInt( codigo ) ).getDesignacao() );

            txtQuatindade.requestFocus();

        }
        cmbArmazem.setModel( new DefaultComboBoxModel( armazemDao.buscaTodos1() ) );

        txtQuatidadeExistente.setText( String.valueOf( conexao.getQtdExistenteStock( getCodigoProduto(), getIdArmazem() ) ) );
        txtCodigoProduto.setDocument( new PermitirNumeros() );
        txtQuatindade.setDocument( new PermitirNumeros() );

        MetodosUtil.FUNCAO_F1( this, modal, getCodigoArmazem(), DVML.JANELA_ENTRADA );
        MetodosUtil.setArmazemByCampoConfigArmazem( cmbArmazem, conexao, idUser );

        // aspecto dos formulários do SysKitandaHotel, sobre o initComponents
        util.ui.LayoutSeguro.aplicar( this, "Entrada de produtos", this::montarLayoutWeb );
    }

    public void confiLabel()
    {

        lbArmazem.setHorizontalAlignment( JLabel.RIGHT );
        lbCodigoProduto.setHorizontalAlignment( JLabel.RIGHT );
        lbCategoria.setHorizontalAlignment( JLabel.RIGHT );
        lbQuantidadeExistente.setHorizontalAlignment( JLabel.RIGHT );
        lbProduto.setHorizontalAlignment( JLabel.RIGHT );
        lbQuantidadeEntrar.setHorizontalAlignment( JLabel.RIGHT );

    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings( "unchecked" )
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        jPanel3 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        btn_salvar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        lbArmazem = new javax.swing.JLabel();
        lbCodigoProduto = new javax.swing.JLabel();
        lbCategoria = new javax.swing.JLabel();
        lbProduto = new javax.swing.JLabel();
        cmbArmazem = new javax.swing.JComboBox();
        txtCodigoProduto = new javax.swing.JTextField();
        cmbSubFamilia = new javax.swing.JComboBox();
        cmbProduto = new javax.swing.JComboBox();
        txtQuatidadeExistente = new javax.swing.JTextField();
        lbQuantidadeExistente = new javax.swing.JLabel();
        lbQuantidadeEntrar = new javax.swing.JLabel();
        txtQuatindade = new javax.swing.JTextField();
        btn_adicionar = new javax.swing.JButton();
        btn_remover = new javax.swing.JButton();
        txtCodigoBarra = new javax.swing.JTextField();
        lbCategoria2 = new javax.swing.JLabel();
        txtCodigoManual = new javax.swing.JTextField();
        lbCategoria3 = new javax.swing.JLabel();
        lbFornecedor = new javax.swing.JLabel();
        jButton4 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("...::::: DVML- ENTRADA_PRODUTO ::::...");

        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(""));

        btn_salvar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/salvar_16x16.png"))); // NOI18N
        btn_salvar.setText("Efectuar Entrada");
        btn_salvar.setAlignmentX(0.5F);
        btn_salvar.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btn_salvarActionPerformed(evt);
            }
        });

        btnCancelar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/LOGOUT - VERMELHO/Logout 32x32.png"))); // NOI18N
        btnCancelar.setAlignmentX(0.5F);
        btnCancelar.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btnCancelarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btn_salvar, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(39, 39, 39))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_salvar, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 12), new java.awt.Color(51, 153, 0))); // NOI18N
        jPanel1.setFont(new java.awt.Font("Showcard Gothic", 0, 24)); // NOI18N

        lbArmazem.setFont(new java.awt.Font("Tw Cen MT Condensed Extra Bold", 0, 16)); // NOI18N
        lbArmazem.setText("Escolha o Ármazem");

        lbCodigoProduto.setFont(new java.awt.Font("Tw Cen MT Condensed Extra Bold", 0, 16)); // NOI18N
        lbCodigoProduto.setText("Codigo Produto");

        lbCategoria.setFont(new java.awt.Font("Tw Cen MT Condensed Extra Bold", 0, 16)); // NOI18N
        lbCategoria.setText("Categoria:");
        lbCategoria.setEnabled(false);

        lbProduto.setFont(new java.awt.Font("Tw Cen MT Condensed Extra Bold", 0, 16)); // NOI18N
        lbProduto.setText("Designação:");

        cmbArmazem.setBackground(new java.awt.Color(51, 153, 0));
        cmbArmazem.setFont(new java.awt.Font("Tw Cen MT Condensed Extra Bold", 0, 14)); // NOI18N
        cmbArmazem.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Todos", "Activo", "Desactivo" }));
        cmbArmazem.setEnabled(false);
        cmbArmazem.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                cmbArmazemActionPerformed(evt);
            }
        });

        txtCodigoProduto.setBackground(new java.awt.Color(51, 153, 0));
        txtCodigoProduto.setForeground(new java.awt.Color(255, 255, 255));
        txtCodigoProduto.setCaretColor(new java.awt.Color(255, 255, 255));
        txtCodigoProduto.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                txtCodigoProdutoActionPerformed(evt);
            }
        });

        cmbSubFamilia.setBackground(new java.awt.Color(51, 153, 0));
        cmbSubFamilia.setFont(new java.awt.Font("Tw Cen MT Condensed Extra Bold", 0, 14)); // NOI18N
        cmbSubFamilia.setEnabled(false);
        cmbSubFamilia.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                cmbSubFamiliaActionPerformed(evt);
            }
        });

        cmbProduto.setBackground(new java.awt.Color(51, 153, 0));
        cmbProduto.setFont(new java.awt.Font("Tw Cen MT Condensed Extra Bold", 0, 14)); // NOI18N
        cmbProduto.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                cmbProdutoActionPerformed(evt);
            }
        });

        txtQuatidadeExistente.setEditable(false);
        txtQuatidadeExistente.setBackground(new java.awt.Color(51, 153, 0));
        txtQuatidadeExistente.setForeground(new java.awt.Color(255, 255, 255));
        txtQuatidadeExistente.setCaretColor(new java.awt.Color(255, 255, 255));

        lbQuantidadeExistente.setFont(new java.awt.Font("Tw Cen MT Condensed Extra Bold", 0, 16)); // NOI18N
        lbQuantidadeExistente.setText("Qtd. Existente");

        lbQuantidadeEntrar.setFont(new java.awt.Font("Tw Cen MT Condensed Extra Bold", 0, 16)); // NOI18N
        lbQuantidadeEntrar.setText("Qtd. a entrar");

        txtQuatindade.setBackground(new java.awt.Color(51, 153, 0));
        txtQuatindade.setForeground(new java.awt.Color(255, 255, 255));
        txtQuatindade.setCaretColor(new java.awt.Color(255, 255, 255));
        txtQuatindade.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                txtQuatindadeActionPerformed(evt);
            }
        });

        btn_adicionar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/Button-Add-icon.png"))); // NOI18N
        btn_adicionar.setToolTipText("click para adicionar no carrinho");
        btn_adicionar.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btn_adicionarActionPerformed(evt);
            }
        });

        btn_remover.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/2934_32x32.png"))); // NOI18N
        btn_remover.setToolTipText("click para remover produtos do carrinho");
        btn_remover.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btn_removerActionPerformed(evt);
            }
        });

        txtCodigoBarra.setBackground(new java.awt.Color(51, 153, 0));
        txtCodigoBarra.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        txtCodigoBarra.setForeground(new java.awt.Color(255, 255, 255));
        txtCodigoBarra.setCaretColor(new java.awt.Color(255, 255, 255));
        txtCodigoBarra.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                txtCodigoBarraActionPerformed(evt);
            }
        });

        lbCategoria2.setFont(new java.awt.Font("Tw Cen MT Condensed Extra Bold", 0, 16)); // NOI18N
        lbCategoria2.setText("Cód. Barra:");

        txtCodigoManual.setBackground(new java.awt.Color(51, 153, 0));
        txtCodigoManual.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        txtCodigoManual.setForeground(new java.awt.Color(255, 255, 255));
        txtCodigoManual.setCaretColor(new java.awt.Color(255, 255, 255));
        txtCodigoManual.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                txtCodigoManualActionPerformed(evt);
            }
        });

        lbCategoria3.setFont(new java.awt.Font("Tw Cen MT Condensed Extra Bold", 0, 16)); // NOI18N
        lbCategoria3.setText("Código Manual");

        lbFornecedor.setFont(new java.awt.Font("Tw Cen MT Condensed Extra Bold", 2, 16)); // NOI18N
        lbFornecedor.setText("FORNECEDOR: XXXXXXX");

        jButton4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/proucura.png"))); // NOI18N
        jButton4.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                jButton4ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(cmbArmazem, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(txtQuatidadeExistente, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lbCodigoProduto)
                                    .addComponent(txtCodigoProduto, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGap(37, 814, Short.MAX_VALUE)
                                        .addComponent(lbQuantidadeExistente, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(21, 21, 21)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addComponent(txtCodigoManual, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(lbCategoria3, javax.swing.GroupLayout.PREFERRED_SIZE, 231, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(18, 18, 18)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addGap(6, 6, 6)
                                                .addComponent(lbCategoria2, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addComponent(txtCodigoBarra, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(18, 18, 18)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(lbQuantidadeEntrar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(txtQuatindade, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(btn_adicionar, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(btn_remover, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(1, 1, 1)))))
                        .addGap(18, 18, 18))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbCategoria, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbProduto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lbArmazem, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cmbSubFamilia, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbProduto, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addComponent(lbFornecedor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap())))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(lbArmazem, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbArmazem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(cmbSubFamilia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lbCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(cmbProduto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lbProduto, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(2, 2, 2)
                                .addComponent(lbFornecedor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(lbQuantidadeExistente)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtQuatidadeExistente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(11, 11, 11)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(lbCodigoProduto, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtCodigoProduto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(lbQuantidadeEntrar)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtQuatindade, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(lbCategoria2)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtCodigoBarra, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(lbCategoria3)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtCodigoManual, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btn_adicionar, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btn_remover, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        table.setFont(new java.awt.Font("Times New Roman", 0, 12)); // NOI18N
        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][]
            {

            },
            new String []
            {
                "Cod Prod", "Designacao", "Qtd. Existente", "Qtd. Entrar", "Armazém", "Qtd. Actualizada"
            }
        )
        {
            Class[] types = new Class []
            {
                java.lang.Integer.class, java.lang.String.class, java.lang.Float.class, java.lang.Integer.class, java.lang.Object.class, java.lang.Double.class
            };
            boolean[] canEdit = new boolean []
            {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex)
            {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex)
            {
                return canEdit [columnIndex];
            }
        });
        table.setCellSelectionEnabled(true);
        table.setGridColor(new java.awt.Color(51, 153, 0));
        jScrollPane1.setViewportView(table);
        table.getColumnModel().getSelectionModel().setSelectionMode(javax.swing.ListSelectionModel.SINGLE_INTERVAL_SELECTION);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_salvarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_salvarActionPerformed

//        procedimento_salvar();
        try
        {
            salvar_entradas();
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
    }//GEN-LAST:event_btn_salvarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void cmbSubFamiliaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSubFamiliaActionPerformed

;

    }//GEN-LAST:event_cmbSubFamiliaActionPerformed

    private void cmbProdutoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbProdutoActionPerformed

        produtoGlobal = produtosController.findByDesignacao( cmbProduto.getSelectedItem().toString() );
        accao_codigo_produto();
        //accao_key_pressed_codigo_produto();
    }//GEN-LAST:event_cmbProdutoActionPerformed

    private void cmbArmazemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbArmazemActionPerformed
    }//GEN-LAST:event_cmbArmazemActionPerformed

    private void btn_adicionarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_adicionarActionPerformed
        //verifca se existe o produto no stock caso nao registra.
        if ( !stoksController.existe_stock( produtoGlobal.getCodigo(), getIdArmazem() ) )
        {
            boolean registrar_stock = registrar_stock( produtoGlobal, 0, 0, 0, stoksController );
        }
        adicionar_produto();
    }//GEN-LAST:event_btn_adicionarActionPerformed

    private void btn_removerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_removerActionPerformed
        try
        {

            remover_item_carrinho();

        }
        catch ( Exception ex )
        {
            //Logger.getLogger(VendaUsuarioVisao.class.getName()).log(Level.SEVERE, null, ex);
            util.ui.Mensagem.showMessageDialog( null, "Possivelmente não selecionaste \n nenhuma linha ou não existe dados na tabela", "AVISO", JOptionPane.WARNING_MESSAGE );
        }


    }//GEN-LAST:event_btn_removerActionPerformed

    private void txtCodigoBarraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoBarraActionPerformed
        // TODO add your handling code here:
        accao_enter_cod_barra();

    }//GEN-LAST:event_txtCodigoBarraActionPerformed

    private void txtQuatindadeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtQuatindadeActionPerformed
        //verifca se existe o produto no stock caso nao registra.
        System.out.println( "COD PRODUTO: " + produtoGlobal.getCodigo() );
        System.out.println( "ID ARMAZEM: " + getIdArmazem() );
        if ( !stoksController.existe_stock( produtoGlobal.getCodigo(), getIdArmazem() ) )
        {
            boolean registrar_stock = registrar_stock( produtoGlobal, 0, 0, 0, stoksController );
        }
        adicionar_produto();
    }//GEN-LAST:event_txtQuatindadeActionPerformed

    private void txtCodigoProdutoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoProdutoActionPerformed
        // TODO add your handling code here:
//        accao_key_pressed_codigo_produto();
        busca_produto_by_cod_interno();
    }//GEN-LAST:event_txtCodigoProdutoActionPerformed

    private void txtCodigoManualActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoManualActionPerformed
        // TODO add your handling code here:
        accao_enter_cod_manual();
    }//GEN-LAST:event_txtCodigoManualActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
//        new BuscaProdutoVisao( this, rootPaneCheckingEnabled, getCodigoArmazem(), DVML.JANELA_ENTRADA, BDConexao.getInstancia()).setVisible(true);
        try
        {

            System.out.println("Codigo do Armazem em questão: " + getCodigoArmazem() );
            new BuscaProdutoVisao( this, rootPaneCheckingEnabled, getCodigoArmazem(), DVML.JANELA_ENTRADA_STOCK, BDConexao.getInstancia()).setVisible(true);
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
    }//GEN-LAST:event_jButton4ActionPerformed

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
                if ( "Windows".equals( info.getName() ) )
                {
                    javax.swing.UIManager.setLookAndFeel( info.getClassName() );
                    break;
                }
            }
        }
        catch ( ClassNotFoundException ex )
        {
            java.util.logging.Logger.getLogger(EntradaProdutoVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( InstantiationException ex )
        {
            java.util.logging.Logger.getLogger(EntradaProdutoVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( IllegalAccessException ex )
        {
            java.util.logging.Logger.getLogger(EntradaProdutoVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( javax.swing.UnsupportedLookAndFeelException ex )
        {
            java.util.logging.Logger.getLogger(EntradaProdutoVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable()
        {
            public void run()
            {
                try
                {
                    EntradaProdutoVisao dialog = new EntradaProdutoVisao( new javax.swing.JFrame(), true, 15, "", BDConexao.getInstancia() );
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
                catch ( SQLException ex )
                {
                    Logger.getLogger(EntradaProdutoVisao.class.getName() ).log( Level.SEVERE, null, ex );
                }
            }
        } );
    }

    /* CRIACAO DOS GETS  */
    public String getNome()
    {
        return "";
    }

    public String getProduto()
    {
        return "";
    }

    public String getCodBarra()
    {
        //return txtCodigoBarra.getText();
        return "";
    }

    public int getCodigoTipoProduto() throws SQLException
    {
        return BDConexao.getCodigo( "tb_tipo_produto", String.valueOf( cmbSubFamilia.getSelectedItem() ) );
    }

    public int getCodigoFornecedor() throws SQLException
    {
        // return BDConexao.getCodigoByName("tb_fornecedor", "nome", String.valueOf(  cmbFornecedor.getSelectedItem()));
        return 0;
    }

    public static int getCodigoProduto()
    {
        return produtoDao.getProdutoByDescricao( cmbProduto.getSelectedItem().toString() ).getCodigo();
    }

    private boolean tabela_cheia()
    {
        DefaultTableModel modelo = (DefaultTableModel) table.getModel();
        return modelo.getRowCount() == 0;
    }

    //CLASSE EVENTO TECLADO     
    //----------- evento do teclado ---------------------------------------
    class TratarEventoTeclado implements KeyListener
    {

        String prefixo = "";

        public void keyPressed( KeyEvent evt )
        {
            if ( evt.getKeyCode() != KeyEvent.VK_BACK_SPACE && evt.getKeyCode() == KeyEvent.VK_ENTER )
            {
                char key = evt.getKeyChar();
                prefixo = txtCodigoProduto.getText().trim() + key;

            }

        }

        public void keyReleased( KeyEvent evt )
        {
        }

        public void keyTyped( KeyEvent evt )
        {
        }
    }

    public void ver_dados_produtos( int codigo )
    {

    }

    private String getDesignacaoTipoProutoByCodigo( int codigo )
    {
        try
        {
            return new TipoProdutoController( conexao ).getTipoProdutoModelo( codigo ).getDesignacao();
        }
        catch ( Exception e )
        {
        }
        return "";

    }

    public static int getCodigoArmazem()
    {
        return armazemDao.getArmazemByDescricao( cmbArmazem.getSelectedItem().toString() ).getCodigo();
    }

    public void adicionar_produto()
    {
        DefaultTableModel modelo = (DefaultTableModel) table.getModel();
        TbStock stock = stoksController.getStockByIdProdutoAndIdArmazem(
                getCodigoProduto(),
                getCodigoArmazem()
        );

        double qtdExistente = stoksController.getQuantidadeProduto(
                produtoGlobal.getCodigo(),
                getCodigoArmazem()
        );

        double qtdEntrar = Double.parseDouble( txtQuatindade.getText() );

        if ( Objects.nonNull( stock ) )
        {
            try
            {
                if ( !exist_produto( produtoGlobal.getCodigo(), getCodigoArmazem() ) )
                {
                    modelo.addRow( new Object[]
                    {
                        produtoGlobal.getCodigo(),
                        produtoGlobal.getDesignacao(),
                        qtdExistente,
                        txtQuatindade.getText(),
                        cmbArmazem.getSelectedItem().toString(),
                        ( qtdExistente + qtdEntrar ),

                    } );
                }
                else
                {
                    actuazlizar_quantidade( txtQuatindade.getText() );
                }

                txtQuatindade.setText( "" );
                txtCodigoProduto.setText( "" );

            }
            catch ( Exception e )
            {
            }

        }
        else
        {
            util.ui.Mensagem.showMessageDialog( null, "O Produto selecionado  nao se encontra no  " + cmbArmazem.getSelectedItem().toString() + " convém cadastrar", DVML.DVML_COMERCIAL, JOptionPane.WARNING_MESSAGE );
        }

    }

    private boolean exist_produto( int codigo, int codigo_armazem )
    {
        DefaultTableModel modelo = (DefaultTableModel) table.getModel();
        for ( int i = 0; i < modelo.getRowCount(); i++ )
        {
            if ( Integer.parseInt( String.valueOf( table.getValueAt( i, 0 ) ) ) == codigo && armazemDao.getArmazemByDescricao( modelo.getValueAt( i, 4 ).toString() ).getCodigo() == codigo_armazem )
            {
                this.linha_actual = i;
                return true;
            }
        }
        return false;
    }

    private void actuazlizar_quantidade( String quantidade )
    {
        DefaultTableModel modelo = (DefaultTableModel) table.getModel();

        int qtd_existente = Integer.parseInt( String.valueOf( modelo.getValueAt( linha_actual, 2 ) ) );
        int qtd_entrar = Integer.parseInt( quantidade );
        int qtd_actualizada = qtd_existente + qtd_entrar;

        modelo.setValueAt( quantidade, linha_actual, 3 );
        modelo.setValueAt( qtd_actualizada, linha_actual, 5 );

        this.linha_actual = -1;

    }

    private void procedimento_salvar()
    {

        DefaultTableModel modelo = (DefaultTableModel) table.getModel();
        int qtd = 0;
        boolean certeza = true;
        int id_armazem_local = 0;
        TbStock stock;

        if ( !tabela_cheia() )
        {

            for ( int i = 0; i < modelo.getRowCount(); i++ )
            {
                try
                {

                    this.codigo = Integer.parseInt( String.valueOf( modelo.getValueAt( i, 0 ) ) );
                    qtd = Integer.parseInt( String.valueOf( modelo.getValueAt( i, 3 ) ) );
                    id_armazem_local = armazemDao.getArmazemByDescricao( modelo.getValueAt( i, 4 ).toString() ).getCodigo();

                    this.entrada = new TbEntrada();
                    set_dados_entrada( codigo, qtd, id_armazem_local );
                    entradaDao.create( this.entrada );

                    //1. se existe produto no stock
                    if ( stockDao.exist_produto_stock( codigo, id_armazem_local ) )
                    {

                        //stockDao.repor_qtd(qtd, stockDao.get_stock_by_id_produto_and_id_armazem(codigo, id_armazem_local));
                        actualizar_quantidade( codigo, qtd, id_armazem_local );

                    }//else util.ui.Mensagem.showMessageDialog(null, "Possivelmente este produto não esta cadastrado neste armazém", "AVISO", JOptionPane.WARNING_MESSAGE);

                }
                catch ( Exception ex )
                {
                    certeza = false;
                }
            }

        }
        else
        {
            certeza = false;
            util.ui.Mensagem.showMessageDialog( null, "Impossivel dar entrada porque a tabela esta vazia!\nConvém dar entrada de produtos", DVML.DVML_COMERCIAL, JOptionPane.WARNING_MESSAGE );
        }

        if ( certeza )
        {
            remover_all_item_carrinho();
            procedimento_actualizar_quantidade();
            util.ui.Mensagem.showMessageDialog( null, "Entrada efectuada com sucesso!...", DVML.DVML_COMERCIAL, JOptionPane.INFORMATION_MESSAGE );
        }

    }

    private void remover_all_item_carrinho()
    {
        DefaultTableModel modelo = (DefaultTableModel) table.getModel();
        modelo.setRowCount( 0 );
    }

    private void remover_item_carrinho()
    {

        DefaultTableModel modelo = (DefaultTableModel) table.getModel();
        modelo.removeRow( table.getSelectedRow() );

    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    public static javax.swing.JButton btn_adicionar;
    public static javax.swing.JButton btn_remover;
    public static javax.swing.JButton btn_salvar;
    public static javax.swing.JComboBox cmbArmazem;
    public static javax.swing.JComboBox cmbProduto;
    public static javax.swing.JComboBox cmbSubFamilia;
    private javax.swing.JButton jButton4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lbArmazem;
    private javax.swing.JLabel lbCategoria;
    private javax.swing.JLabel lbCategoria2;
    private javax.swing.JLabel lbCategoria3;
    private javax.swing.JLabel lbCodigoProduto;
    public static javax.swing.JLabel lbFornecedor;
    private javax.swing.JLabel lbProduto;
    private javax.swing.JLabel lbQuantidadeEntrar;
    private javax.swing.JLabel lbQuantidadeExistente;
    private static javax.swing.JTable table;
    public static javax.swing.JTextField txtCodigoBarra;
    public static javax.swing.JTextField txtCodigoManual;
    public static javax.swing.JTextField txtCodigoProduto;
    public static javax.swing.JTextField txtQuatidadeExistente;
    public static javax.swing.JTextField txtQuatindade;
    // End of variables declaration//GEN-END:variables

    private static int getIdArmazem()
    {

        return armazemDao.getArmazemByDescricao( cmbArmazem.getSelectedItem().toString() ).getCodigo();

    }

    private int getIdCodigoProduto()
    {
        try
        {
            return produtosController.getIdProduto( cmbProduto.getSelectedItem().toString() );
        }
        catch ( Exception e )
        {
            return 0;
        }

    }

    private void accao_combo()
    {

    }

    private static void procedimento_actualizar_quantidade()
    {
//        TbStock stock = stockDao.get_stock_by_id_produto_and_id_armazem(getIdCodigoProduto(), getIdArmazem());
//        txtQuatidadeExistente.setText(stock.getQuantidadeExistente().toString());
        System.out.println( "  " + produtoGlobal.getCodigo() + " - " + getCodigoArmazem() );
        System.out.println( "CHEGUEI AQUI ENG." );
        txtQuatidadeExistente.setText( String.valueOf( stoksController.getQuantidadeProduto( produtoGlobal.getCodigo(), getCodigoArmazem() ) ) );

    }

    private static void accao_codigo_produto()
    {

        try
        {
            // artigo desactivado: não entra em stock (avisa e limpa)
            if ( util.ProdutoEstado.bloquear( null, produtoGlobal ) )
            {
                produtoGlobal = null;
                return;
            }

            id_armzem = getIdArmazem();
            System.err.println( "ACCAO CODIGO PRODUTO ID ARMAZEM : " + id_armzem );
            System.err.println( "ACCAO CODIGO PRODUTO FORA" );

            System.err.println( "ACCAO CODIGO PRODUTO DENTRO" );

            TbTipoProduto subFamilia = (TbTipoProduto) tipoProdutoController.findById( produtoGlobal.getCodTipoProduto().getCodigo() );
            cmbSubFamilia.setSelectedItem( subFamilia.getDesignacao() );
            accao_combo_categoria();
            cmbProduto.setSelectedItem( produtoGlobal.getDesignacao() );
            txtCodigoProduto.setText( String.valueOf( produtoGlobal.getCodigo() ) );
            //txtQuatidadeExistente.setText(String.valueOf(stock.getQuantidadeExistente()));

            mostrarFornecedor();
            procedimento_actualizar_quantidade();

            txtCodigoBarra.setText( String.valueOf( produtoGlobal.getCodBarra() ) );
            txtCodigoProduto.setText( String.valueOf( produtoGlobal.getCodigo() ) );
            txtCodigoManual.setText( String.valueOf( produtoGlobal.getCodigoManual() ) );
            txtQuatindade.requestFocus();

        }
        catch ( Exception ex )
        {
            txtQuatidadeExistente.setText( "" );
        }

    }

    private void accao_enter_cod_barra()
    {
        try
        {
            String codigo_barra = txtCodigoBarra.getText().trim();
            produtoGlobal = produtosController.getProdutoByBarra( codigo_barra );
            accao_codigo_produto();
        }
        catch ( Exception ex )
        {
        }
    }

    private void accao_enter_cod_manual()
    {
        try
        {
            String codigo_manual = txtCodigoManual.getText();
//            TbStock stock_local = stockDao.getStockByCodManual( codigo_manual, getIdArmazem() );
            produtoGlobal = produtosController.findByCodManual( codigo_manual );
            if ( produtoGlobal == null && util.ProdutoEstado.avisarSeDesactivado( null, codigo_manual ) )
            {
                return;
            }
            accao_codigo_produto();
        }
        catch ( Exception ex )
        {
        }
    }

    private void accao_combo_produto()
    {
        id_armzem = getIdArmazem();

        if ( stockDao.exist_produto_stock( codigo, id_armzem ) )
        {
            TbStock stock = stockDao.get_stock_by_id_produto_and_id_armazem( codigo, id_armzem );
            cmbProduto.setSelectedItem( stock.getCodProdutoCodigo().getDesignacao() );
            txtQuatindade.requestFocus();

        }
        else
        {
            util.ui.Mensagem.showMessageDialog( null, "O Produto selecionado ainda nao se encontra no stock \n convém dar a entrada!...", DVML.DVML_COMERCIAL, JOptionPane.WARNING_MESSAGE );
        }

    }

    private static void accao_combo_categoria()
    {
        try
        {
            cmbProduto.setModel( new DefaultComboBoxModel( produtosController.getVectorByIdTipoProduto( getIdTipoProduto() ) ) );
        }
        catch ( Exception ex )
        {
            txtCodigoProduto.setText( "" );
        }

    }

    public static void accao_key_pressed_codigo_produto( int codigo )
    {

        if ( codigo != 0 )
        {
            produtoGlobal = produtosController.findByCod( codigo );
            accao_codigo_produto();
        }
    }

    private void set_dados_entrada( int pk_codigo, int qtd, int pk_armazem )
    {
        this.entrada.setDataEntrada( new Date() );
        this.entrada.setIdProduto( produtoDao.findTbProduto( pk_codigo ) );
        this.entrada.setQuantidade( qtd );
        this.entrada.setIdArmazemFK( armazemDao.findTbArmazem( pk_armazem ) );
        this.entrada.setStatusEliminado( "false" );
        this.entrada.setIdUsuario( usuarioDao.findTbUsuario( this.idUser ) );
    }

    public void actualizar_quantidade( int cod, int quantidade, int idArmazem )
    {
        String sql = "UPDATE tb_stock SET quantidade_existente =  " + ( getQuantidadeProduto( cod ) + quantidade ) + " WHERE cod_produto_codigo = " + cod + " AND cod_armazem = " + idArmazem;
        this.conexao.executeUpdate( sql );

    }

    public int getQuantidadeProduto( int cod_produto )
    {

        String sql = "SELECT quantidade_existente FROM  tb_stock WHERE  cod_produto_codigo = " + cod_produto + " AND cod_armazem = " + getCodigoArmazem();
        ResultSet rs = BDConexao.getInstancia().executeQuery( sql );

        try
        {
            if ( rs.next() )
            {
                return rs.getInt( "quantidade_existente" );
            }
        }
        catch ( SQLException ex )
        {
            ex.printStackTrace();
            return 0;
        }

        return 0;
    }

    public static void accao_codigo_interno_enter_busca_exterior( int codigo )
    {

        try
        {
            System.out.println( "ID PRODUTO EXTERIOR: " + codigo );
            TbProduto produtoLocal = (TbProduto) produtosController.findById( codigo );
            procedimento_actualizar_quantidade();
            procedimentoAdicionarTabela( produtoLocal );
        }
        catch ( Exception ex )
        {
            ex.printStackTrace();
            Logger.getLogger(EntradaProdutoVisao.class.getName() ).log( Level.SEVERE, null, ex );
            util.ui.Mensagem.showMessageDialog( null, "Este produto não existe no armazém " + cmbArmazem.getSelectedItem(), DVML.DVML_COMERCIAL, JOptionPane.ERROR_MESSAGE );
        }

    }

    private static void procedimentoAdicionarTabela( TbProduto produto )
    {
        try
        {
            if ( txtQuatindade.getText().isEmpty() )
            {
                txtQuatindade.requestFocus();
            }
            else if ( !Objects.isNull( produto ) )
            {
                Integer codTipoProduto = produto.getCodTipoProduto().getCodigo();
                TbTipoProduto tipoProduto = (TbTipoProduto) tipoProdutoController.findById( codTipoProduto );
                cmbSubFamilia.setSelectedItem( tipoProduto.getDesignacao() );
                cmbProduto.setModel( new DefaultComboBoxModel( produtosController.getVector() ) );
                cmbProduto.setSelectedItem( produto.getDesignacao() );
                busca_produto_by_cod_interno();
                txtCodigoProduto.setText( "" );
                txtCodigoBarra.setText( "" );
                txtCodigoManual.setText( "" );
                txtQuatindade.requestFocus();

            }
            else
            {
                util.ui.Mensagem.showMessageDialog( null, "Não existe produto relacionado a esta referência" );
            }

        }
        catch ( Exception e )
        {
            e.printStackTrace();

        }

    }

    private static void busca_produto_by_cod_interno()
    {

        int codInterno = Integer.parseInt( txtCodigoProduto.getText() );
        produtoGlobal = produtosController.findByCod( codInterno );
        accao_codigo_produto();
    }

    private static void mostrar_dados_stock( TbProduto produto_parm )
    {
//        TbStock stockByCodBarra = stockDao.getStockByCodBarra(produto_parm.getCodBarra(), getIdArmazem());
        TbStock stockByCodBarra = stoksController.getStockByCodBarraAndIdArmazem( produto_parm.getCodBarra(), getIdArmazem() );
        if ( !Objects.isNull( stockByCodBarra ) )
        {
            txtQuatidadeExistente.setText( String.valueOf( stockByCodBarra.getQuantidadeExistente() ) );
        }
        else
        {

            txtQuatidadeExistente.setText( "0" );
        }
    }

    public static void busca_produto_by_cod_interno_entrada( int codProduto )
    {
        produtoGlobal = (TbProduto) produtosController.findById( codProduto );
        if ( Objects.nonNull( produtoGlobal ) )
        {
            TbTipoProduto subFamilia = (TbTipoProduto) tipoProdutoController.findById( produtoGlobal.getCodTipoProduto().getCodigo() );
            cmbSubFamilia.setSelectedItem( subFamilia.getDesignacao() );
            accao_combo_categoria();
            cmbProduto.setSelectedItem( produtoGlobal.getDesignacao() );
            txtCodigoBarra.setText( produtoGlobal.getCodBarra() );
            txtCodigoProduto.setText( String.valueOf( produtoGlobal.getCodigo() ) );
            txtCodigoManual.setText( produtoGlobal.getCodigoManual() );
        }
        else
        {

            txtCodigoBarra.setText( "" );
            txtCodigoProduto.setText( "" );
            txtCodigoManual.setText( "" );
        }
        mostrar_dados_stock( produtoGlobal );

    }

    private static boolean registrar_stock( TbProduto produto_local, double qtd, double qtdCritica, double qtdbaixa, StoksController stocksControllerLocal )
    {

        TbStock stockLocal = new TbStock();

        stockLocal.setDataEntrada( new Date() );
//        stockLocal.setQuantidadeExistente( 0d );
        stockLocal.setQuantidadeExistente( qtd );
        stockLocal.setStatus( "true" );
        stockLocal.setPrecoVenda( new BigDecimal( MetodosUtil.convertToDouble( "0.0" ) ) );
        stockLocal.setPrecoVendaGrosso( new BigDecimal( stockLocal.getPrecoVenda().doubleValue() ) );
        stockLocal.setQtdGrosso( DVML.QTD_DEFAULT );
        stockLocal.setQuantCritica( (int) qtdCritica );
        stockLocal.setQuantBaixa( (int) qtdbaixa );
        stockLocal.setQuantidadeAntiga( 0d );
        stockLocal.setCodArmazem( new TbArmazem( getIdArmazem() ) );
        stockLocal.setCodProdutoCodigo( new TbProduto( produto_local.getCodigo() ) );
        System.out.println( "Produto Registrado no Stock." );
        return stocksControllerLocal.salvar( stockLocal );

    }

    public static boolean salvar_entradas()
    {
        conexaoTransaction = BDConexao.getInstancia();
        DocumentosController.start( conexaoTransaction );

        Date data_entrada = new Date();
        TbEntrada entradalocal = new TbEntrada();
        entradalocal.setDataEntrada( data_entrada );
        entradalocal.setIdUsuario( new TbUsuario( idUser ) );
        entradalocal.setIdArmazemFK( (TbArmazem) armazensController.findById( getCodigoArmazem() ) );
        entradalocal.setStatusEliminado( "false" );

        try
        {
            if ( entradasController.salvar( entradalocal ) )
            {
                Integer last_entrada = entradasController.getLastEntrada().getIdEntrada();

                if ( Objects.isNull( last_entrada ) || last_entrada == 0 )
                {
                    DocumentosController.rollback( conexaoTransaction );
                    return false;
                }

                boolean sucessoItens = salvar_item_entrada( last_entrada );

                if ( sucessoItens )
                {
                    DocumentosController.commit( conexaoTransaction );
                    util.ui.Mensagem.showMessageDialog( null, "Entrada efectuada com sucesso!.." );
                    new ListaEntradaProdutos( last_entrada, conexaoTransaction );
                    return true;
                }
                else
                {
                    DocumentosController.rollback( conexaoTransaction );
                    return false;
                }

            }
            else
            {
                System.out.println( "ERROR: Já existe entrada relacionada." );
                DocumentosController.rollback( conexaoTransaction );
                return false;
            }

        }
        catch ( Exception e )
        {
            e.printStackTrace();
            util.ui.Mensagem.showMessageDialog( null, "Falha ao Processar a Entrada", "FALHA", JOptionPane.ERROR_MESSAGE );
            DocumentosController.rollback( conexaoTransaction );
            return false;
        }
        finally
        {
            conexaoTransaction.close();
        }
    }

    private static boolean salvar_item_entrada( Integer cod_entrada )
    {
        System.out.println( "Cod entrada no Item: " + cod_entrada );

        if ( MetodosUtil.tabela_vazia( table ) )
        {
            util.ui.Mensagem.showMessageDialog( null, "Adiciona itens na tabela caro usuário", "AVISO", JOptionPane.WARNING_MESSAGE );
            return false;
        }

        ItemEntradasController itemEntradasControllerLocal = new ItemEntradasController( conexaoTransaction );

        for ( int i = 0; i < table.getRowCount(); i++ )
        {
            try
            {
                double qtd = Double.parseDouble( String.valueOf( table.getModel().getValueAt( i, 3 ) ) );
                TbProduto produto_local = (TbProduto) produtosController.findById(
                        Integer.parseInt( String.valueOf( table.getModel().getValueAt( i, 0 ) ) )
                );

                TbItemEntradas itemEntradas = new TbItemEntradas();
                itemEntradas.setIdProduto( produto_local );
                itemEntradas.setQuantidade( qtd );
                itemEntradas.setFkEntradas( new TbEntrada( cod_entrada ) );

                // Registrar movimentação
                boolean movOk = MovimentacaoController.registrarMovimento(
                        produto_local.getCodigo(),
                        getCodigoArmazem(),
                        idUser,
                        new BigDecimal( qtd ),
                        "ENTRADA " + cod_entrada,
                        "ENTRADA",
                        conexaoTransaction
                );

                if ( !movOk )
                {
                    return false; // rollback será feito no método pai
                }

                // Salvar item entrada
                if ( !itemEntradasControllerLocal.salvar( itemEntradas ) )
                {
                    return false; // rollback será feito no método pai
                }

                // Atualizar estoque
                StoksController.adicionar_quantidades( produto_local.getCodigo(), qtd, getIdArmazem(), conexaoTransaction );

            }
            catch ( Exception e )
            {
                e.printStackTrace();
                util.ui.Mensagem.showMessageDialog( null, "Falha ao registrar a entrada", "Falha", JOptionPane.ERROR_MESSAGE );
                return false; // rollback será feito no método pai
            }
        }

        // Se todos os itens passaram
        esvaziar_tabela();

        return true;
    }

    private static void esvaziar_tabela()
    {
        DefaultTableModel modelo = (DefaultTableModel) table.getModel();
        modelo.setRowCount( 0 );

    }

//    public static boolean tabela_vazia( JTable tabela )
//    {
//        DefaultTableModel modelo = preparar_tabela( tabela );
//        return modelo.getRowCount() == 0;
//    }
    private static int getIdTipoProduto()
    {
        String subFamilia = cmbSubFamilia.getSelectedItem().toString();
        try
        {
            return tipoProdutoController.getTipoFamiliaByDesignacao( subFamilia ).getCodigo();
        }
        catch ( Exception e )
        {
            return 0;
        }
    }

    private static void mostrarFornecedor()
    {

        TbFornecedor fornecedor = fornecedoresController.findByCod( produtoGlobal.getCodFornecedores().getCodigo() );
        if ( Objects.nonNull( fornecedor ) )
        {
            lbFornecedor.setText( fornecedor.getNome() );

        }
        else
        {
            lbFornecedor.setText( "" );
        }
    }
}
