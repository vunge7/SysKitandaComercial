/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package visao;


import java.sql.Connection;
import com.lowagie.text.xml.xmp.DublinCoreSchema;
import dao.AccessoArmazemDao;
import dao.AnoEconomicoDao;
import dao.ArmazemDao;
import dao.BancoDao;
import dao.CaixaDao;
import dao.CambioDao;
import dao.ClienteDao;
import dao.DadosInstituicaoDao;
import dao.DocumentoDao;
import dao.FormaPagamentoItemDao;
import dao.ItemPedidosDao;
import dao.ItemVendaDao;
import dao.LugarDao;
import dao.MesasDao;
import dao.PedidoDao;
import dao.PrecoDao;
import dao.ProdutoDao;
import dao.StockDao;
import dao.TipoProdutoDao;
import dao.UsuarioDao;
import dao.VasilhameDao;
import dao.VendaDao;
import entity.*;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManagerFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import static kitanda.util.CfConstantes.YYYYMMDD_HHMMSS;
import kitanda.util.CfMethods;
import kitanda.util.CfMethodsSwing;
import lista.Cozinha;
import lista.ImprimirCozinha;
import lista.ListaPedidos;
import lista.ListaVenda;
import modelo.ProdutoModelo;
import org.netbeans.lib.awtextra.AbsoluteLayout;
import util.BDConexao;
import util.DVML;
import util.JPAEntityMannagerFactoryUtil;
import util.MetodosUtil;
import static util.DVML.*;
import util.FinanceUtils;
import static util.MetodosUtil.rodarComandoWindows;

/**
 *
 * @author Domingos Dala Vunge & Martinho Luís
 */
public class GestaoPedidosVisao extends javax.swing.JFrame
{

    private static EntityManagerFactory emf = JPAEntityMannagerFactoryUtil.em;
    private TbItemPedidos itemPedidos;
    private static AccessoArmazemDao accessoArmazemDao;
    private static MesasDao mesasDao = new MesasDao(emf );
    private static PrecoDao precoDao = new PrecoDao( emf );
    private static CaixaDao caixaDao;
    private static PedidoDao pedidoDao = new PedidoDao( emf );
    private static ProdutoDao produtoDao = new ProdutoDao( emf );
    private static ItemPedidosDao itemPedidosDao = new ItemPedidosDao( emf );
    private static ItemVendaDao itemVendaDao = new ItemVendaDao( emf );
    private VasilhameDao vasilhameDao = new VasilhameDao( emf );
    private static StockDao stockDao = new StockDao( emf );
    private static BancoDao bancoDao = new BancoDao( emf );
    private TipoProdutoDao tipoProdutoDao = new TipoProdutoDao( emf );
    private static DocumentoDao documentoDao = new DocumentoDao( emf );
    private static String prox_doc;
    private static Documento documento;
    private static ArmazemDao armazemDao = new ArmazemDao( emf );
    private static UsuarioDao usuarioDao = new UsuarioDao( emf );
    private static CambioDao cambioDao = new CambioDao( emf );
    private static AnoEconomicoDao anoEconomicoDao = new AnoEconomicoDao( emf );
//    private static int id_armzem = 1;
    private static LugarDao lugarDao = new LugarDao( emf );
    private DefaultListModel lista_lugares = new DefaultListModel();
    private static ClienteDao clienteDao = new ClienteDao( emf );
    private static VendaDao vendaDao = new VendaDao( emf );
    private static TbPedido pedido;
    private DadosInstituicaoDao dadosInstituicaoDao;
    private static int linha_acutal = 0;
    private AnoEconomico anoEconomico;
    private static BDConexao conexao;
    private ProdutoModelo produtoModelo;
    private static String mesa = "";
    private static String lugar = "";
    private static int lugares = 0;
    private int pk_mesa = 0;
    private int idpedido = 0;
    private int linha_actual = -1;
    private ArrayList<JButton> botoes_produtos = new ArrayList<>();
    private ArrayList<JButton> botoes_categorias = new ArrayList<>();
    private int TAMANHO_ESQUERDO = 10;
    private int TAMANHO_CENTRO = 100;
    private final int idCategoria = 0;
    private JPanel painel_central = new JPanel();
    private GridLayout gl;
    private ImageIcon imageIcon;
    private int codigo = 0;
    private static int idUser = 0;
    private int doc_prox_cod;
    public static Abreviacao abreviacao;
    private static TbStock stock_local;
    private boolean aviso_continuar_documento = false;
    private static int id_armzem;

    /**
     * Creates new form GestaoItemPedidosVisao
     */
    public GestaoPedidosVisao( String mesa, String lugar, int idUser, int id_armazem, BDConexao conexao )
    {

        initComponents();
        setLocationRelativeTo( null );
        //this.setExtendedState(   this.getExtendedState()|GestaoPedidosVisao.MAXIMIZED_BOTH  );   
        this.conexao = conexao;

        this.idUser = idUser;
        this.id_armzem = id_armazem;
        this.mesa = "Mesa " + mesa.trim();
        this.lugar = "Lugar " + lugar.trim();
        accessoArmazemDao = new AccessoArmazemDao( emf );
        dadosInstituicaoDao = new DadosInstituicaoDao( emf );
        caixaDao = new CaixaDao( emf );
        txtMesa.setText( this.mesa );
        try
        {
            setFolhaImpressora( dadosInstituicaoDao.findTbDadosInstituicao( 1 ).getImpressora() );
//            setDesactivarvias( dadosInstituicaoDao.findTbDadosInstituicao( 1 ).getDesactivarvias() );
            int numero_copia = dadosInstituicaoDao.findTbDadosInstituicao( 1 ).getNumeroVias();
//            spnCopia.setModel( CfMethodsSwing.criarSpinnerDoubleModel( 1, 3, numero_copia ) );
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }

//        cmbArmazem.setModel(new DefaultComboBoxModel(accessoArmazemDao.getAllArmazemExceptoEconomatoByIdUSuario(idUser)));
        cmbAnoEconomico.setModel( new DefaultComboBoxModel( ( Vector ) anoEconomicoDao.buscaTodos() ) );
//        cmbCliente.setModel( new DefaultComboBoxModel( ( Vector ) clienteDao.getAllCliente() ) );
//        cmbCliente.setSelectedItem( _CLIENTE_CONSUMIDOR_FINAL );
        cmbCliente.setModel( new DefaultComboBoxModel( conexao.getElementos( "tb_cliente", "nome", false ) ) );
        cmbCliente.setSelectedItem( DVML._CLIENTE_CONSUMIDOR_FINAL );
//        cmbFormaPagamento.setModel( new DefaultComboBoxModel( ( Vector ) bancoDao.buscaTodos() ) );
        //cmbFormaPagamento.setSelectedItem( FORMA_PAGAMENTO_DEFAULT );
        jPanel1.setLayout( new AbsoluteLayout() );
        adicionar_esquerdo_botao();
        construir_painel_central();
        setSalvarPedidos();
        actualizar();
        adicionar_lugares();
        dc_data_documento.setDate( new Date() );
//        txtValorEntregue.addKeyListener( new TratarEventoValorEntregue() );
//        txtValorEntregue.addKeyListener( new TratarTroco() );
        jPanel6.setVisible( true );
        jPanel4.setVisible( true );
//        mostrar_proximo_codigo_documento ();
        verificarCaixa();
        setWindowsListener();
//        mostrar_armazem();
//
//        try {
//            configurar_armazens();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }

        try
        {
            configurar_armazens();
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
        setArmazem( dadosInstituicaoDao.findTbDadosInstituicao( 1 ).getConfigArmazens() );
    }

    private void setArmazem( String armazem )
    {
        if ( armazem.equalsIgnoreCase( "Multi_armazem" ) )
        {
            rbArmazem.setSelected( true );

        }
        else
        {
            rbArmazem1.setSelected( true );

        }
    }

    public void configurar_armazens()
    {
        setArmazem( dadosInstituicaoDao.findTbDadosInstituicao( 1 ).getConfigArmazens() );
        try
        {
            if ( !rbArmazem.isSelected() )
            {
                //                Caso for MultiArmazens
                cmbArmazem.setModel( new DefaultComboBoxModel( armazemDao.buscaTodos2() ) );
//                cmbArmazem.setModel( new DefaultComboBoxModel( accessoArmazemDao.getAllArmazemByIdUSuario( cod_usuario ) ) );

            }
            else if ( rbArmazem.isSelected() )
            {
                //                Caso for apenas Um Armazem
                cmbArmazem.setModel( new DefaultComboBoxModel( accessoArmazemDao.getAllArmazemExceptoEconomatoByIdUSuario( idUser ) ) );

            }
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }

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

        buttonGroup1 = new javax.swing.ButtonGroup();
        buttonGroup2 = new javax.swing.ButtonGroup();
        buttonGroup3 = new javax.swing.ButtonGroup();
        txtMesa = new javax.swing.JTextField();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        painel_esquerdo = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        btn_01 = new javax.swing.JButton();
        btn_06 = new javax.swing.JButton();
        btn_07 = new javax.swing.JButton();
        btn_02 = new javax.swing.JButton();
        btn_08 = new javax.swing.JButton();
        btn_03 = new javax.swing.JButton();
        btn_09 = new javax.swing.JButton();
        btn_04 = new javax.swing.JButton();
        btn_05 = new javax.swing.JButton();
        btn_10 = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtTotalApagar = new javax.swing.JTextField();
        cmbCliente = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        txtNomeConsumidorFinal = new javax.swing.JTextField();
        lbClienteConsumidorFinal = new javax.swing.JLabel();
        ck_simplificada = new javax.swing.JCheckBox();
        ck_ComVirgula = new javax.swing.JCheckBox();
        ck_S_A6 = new javax.swing.JCheckBox();
        rbArmazem1 = new javax.swing.JRadioButton();
        rbArmazem = new javax.swing.JRadioButton();
        jPanel5 = new javax.swing.JPanel();
        BT_Pedidos = new javax.swing.JButton();
        BT_Conversao = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        lbQuantidadeExistente = new javax.swing.JLabel();
        txtQuatidadeExistente = new javax.swing.JTextField();
        status_mensagem_secundaria = new javax.swing.JLabel();
        status_mensagem_primaria = new javax.swing.JLabel();
        cmbAnoEconomico = new javax.swing.JComboBox<>();
        lb_proximo_documento = new javax.swing.JLabel();
        dc_data_documento = new com.toedter.calendar.JDateChooser();
        cmbArmazem = new javax.swing.JComboBox<>();
        lbVias = new javax.swing.JLabel();
        spnCopia = new javax.swing.JSpinner();
        jButton4 = new javax.swing.JButton();
        txtQuatindade = new javax.swing.JTextField();
        txtPreco = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Pedidos - MESA");

        txtMesa.setEditable(false);
        txtMesa.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        txtMesa.setForeground(new java.awt.Color(204, 0, 0));
        txtMesa.setText("MESA X");
        txtMesa.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                txtMesaActionPerformed(evt);
            }
        });

        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder(""));
        jPanel4.setEnabled(false);

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jScrollPane3.setViewportView(jPanel1);

        painel_esquerdo.setLayout(new java.awt.GridLayout(1, 0));
        jScrollPane4.setViewportView(painel_esquerdo);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 436, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 548, Short.MAX_VALUE)
                    .addComponent(jScrollPane4))
                .addGap(30, 30, 30))
        );

        jPanel6.setBorder(javax.swing.BorderFactory.createTitledBorder(""));

        btn_01.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        btn_01.setText("Lugar 01");
        btn_01.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btn_01ActionPerformed(evt);
            }
        });

        btn_06.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        btn_06.setText("Lugar 06");
        btn_06.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btn_06ActionPerformed(evt);
            }
        });

        btn_07.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        btn_07.setText("Lugar 07");
        btn_07.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btn_07ActionPerformed(evt);
            }
        });

        btn_02.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        btn_02.setText("Lugar 02");
        btn_02.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btn_02ActionPerformed(evt);
            }
        });

        btn_08.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        btn_08.setText("Lugar 08");
        btn_08.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btn_08ActionPerformed(evt);
            }
        });

        btn_03.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        btn_03.setText("Lugar 03");
        btn_03.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btn_03ActionPerformed(evt);
            }
        });

        btn_09.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        btn_09.setText("Lugar 09");
        btn_09.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btn_09ActionPerformed(evt);
            }
        });

        btn_04.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        btn_04.setText("Lugar 04");
        btn_04.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btn_04ActionPerformed(evt);
            }
        });

        btn_05.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        btn_05.setText("Lugar 05");
        btn_05.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btn_05ActionPerformed(evt);
            }
        });

        btn_10.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        btn_10.setText("Lugar 10");
        btn_10.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btn_10ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btn_01, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_06, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btn_07, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE)
                    .addComponent(btn_02, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btn_08, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE)
                    .addComponent(btn_03, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btn_09, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(btn_04, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btn_05, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(btn_10, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btn_01, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btn_02, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btn_03, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(btn_04, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btn_09, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(btn_06, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btn_07, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btn_08, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(btn_10, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(btn_05, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        jLabel1.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        jLabel1.setText("Valor a Pagar");

        txtTotalApagar.setEditable(false);
        txtTotalApagar.setFont(new java.awt.Font("Arial", 1, 24)); // NOI18N
        txtTotalApagar.setForeground(new java.awt.Color(255, 51, 51));
        txtTotalApagar.setText("0");

        cmbCliente.setFont(new java.awt.Font("Lucida Grande", 1, 15)); // NOI18N
        cmbCliente.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbCliente.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                cmbClienteActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Lucida Grande", 1, 13)); // NOI18N
        jLabel2.setText("Cliente :");

        txtNomeConsumidorFinal.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                txtNomeConsumidorFinalActionPerformed(evt);
            }
        });
        txtNomeConsumidorFinal.addKeyListener(new java.awt.event.KeyAdapter()
        {
            public void keyPressed(java.awt.event.KeyEvent evt)
            {
                txtNomeConsumidorFinalKeyPressed(evt);
            }
        });

        lbClienteConsumidorFinal.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbClienteConsumidorFinal.setText("Nome:");

        buttonGroup3.add(ck_simplificada);
        ck_simplificada.setFont(new java.awt.Font("Lucida Grande", 0, 10)); // NOI18N
        ck_simplificada.setText("A6");
        ck_simplificada.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                ck_simplificadaActionPerformed(evt);
            }
        });

        buttonGroup3.add(ck_ComVirgula);
        ck_ComVirgula.setFont(new java.awt.Font("Lucida Grande", 0, 10)); // NOI18N
        ck_ComVirgula.setText("A6V");
        ck_ComVirgula.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                ck_ComVirgulaActionPerformed(evt);
            }
        });

        buttonGroup3.add(ck_S_A6);
        ck_S_A6.setFont(new java.awt.Font("Lucida Grande", 0, 10)); // NOI18N
        ck_S_A6.setText("S_A6");
        ck_S_A6.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                ck_S_A6ActionPerformed(evt);
            }
        });

        buttonGroup2.add(rbArmazem1);
        rbArmazem1.setEnabled(false);
        rbArmazem1.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                rbArmazem1ActionPerformed(evt);
            }
        });

        buttonGroup2.add(rbArmazem);
        rbArmazem.setSelected(true);
        rbArmazem.setEnabled(false);
        rbArmazem.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                rbArmazemActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbClienteConsumidorFinal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(txtNomeConsumidorFinal, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(ck_simplificada)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(ck_ComVirgula, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(ck_S_A6))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(txtTotalApagar, javax.swing.GroupLayout.PREFERRED_SIZE, 191, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(rbArmazem1)
                        .addGap(18, 18, 18)
                        .addComponent(rbArmazem)))
                .addGap(18, 18, 18))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(ck_simplificada)
                        .addComponent(ck_ComVirgula)
                        .addComponent(ck_S_A6))
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtNomeConsumidorFinal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lbClienteConsumidorFinal, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txtTotalApagar, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(rbArmazem, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(rbArmazem1, javax.swing.GroupLayout.Alignment.TRAILING)))
                .addGap(15, 15, 15))
        );

        BT_Pedidos.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        BT_Pedidos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/alterar_32x32.png"))); // NOI18N
        BT_Pedidos.setText("Ver Conta");
        BT_Pedidos.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                BT_PedidosActionPerformed(evt);
            }
        });

        BT_Conversao.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        BT_Conversao.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/1323444801_currency_dollar red.png"))); // NOI18N
        BT_Conversao.setText("Forma Pagamento");
        BT_Conversao.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                BT_ConversaoActionPerformed(evt);
            }
        });

        jButton2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/LOGOUT - VERMELHO/Logout 32x32.png"))); // NOI18N
        jButton2.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                jButton2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(BT_Pedidos, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(BT_Conversao, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, 66, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, 49, Short.MAX_VALUE)
                    .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(BT_Pedidos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(BT_Conversao, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );

        jPanel5Layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {BT_Conversao, BT_Pedidos, jButton2});

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][]
            {

            },
            new String []
            {
                "ID", "Lugar", "Consumo", "QTD", "Total"
            }
        )
        {
            boolean[] canEdit = new boolean []
            {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex)
            {
                return canEdit [columnIndex];
            }
        });
        jTable1.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mouseClicked(java.awt.event.MouseEvent evt)
            {
                jTable1MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt)
            {
                jTable1MouseEntered(evt);
            }
        });
        jScrollPane2.setViewportView(jTable1);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 395, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addContainerGap())
        );

        lbQuantidadeExistente.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lbQuantidadeExistente.setText("QTD Stock :");

        txtQuatidadeExistente.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        txtQuatidadeExistente.setEnabled(false);

        status_mensagem_secundaria.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        status_mensagem_secundaria.setText("...");

        status_mensagem_primaria.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        status_mensagem_primaria.setForeground(new java.awt.Color(204, 153, 0));
        status_mensagem_primaria.setText("sahdbvhsdva");

        cmbAnoEconomico.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbAnoEconomico.setEnabled(false);
        cmbAnoEconomico.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                cmbAnoEconomicoActionPerformed(evt);
            }
        });

        lb_proximo_documento.setFont(new java.awt.Font("Lucida Grande", 1, 13)); // NOI18N
        lb_proximo_documento.setText("PRÓX. DOC. : XX PP/A1");

        dc_data_documento.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N

        cmbArmazem.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbArmazem.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                cmbArmazemActionPerformed(evt);
            }
        });

        lbVias.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbVias.setText("Via(s):");

        jButton4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/proucura.png"))); // NOI18N
        jButton4.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                jButton4ActionPerformed(evt);
            }
        });

        txtQuatindade.setText("1");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(txtMesa, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(lb_proximo_documento, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lbQuantidadeExistente)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtQuatidadeExistente, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(status_mensagem_secundaria, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(85, 85, 85)
                                        .addComponent(txtQuatindade, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(status_mensagem_primaria)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(dc_data_documento, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(txtPreco, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(51, 51, 51)
                                        .addComponent(cmbAnoEconomico, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(2, 2, 2)
                                        .addComponent(lbVias)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(spnCopia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cmbArmazem, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(0, 0, Short.MAX_VALUE))))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addContainerGap())
                    .addGroup(layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtMesa, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(txtQuatidadeExistente, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(lbQuantidadeExistente, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lb_proximo_documento, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(layout.createSequentialGroup()
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(layout.createSequentialGroup()
                                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(status_mensagem_primaria)
                                                .addComponent(dc_data_documento, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(status_mensagem_secundaria))
                                        .addComponent(cmbAnoEconomico, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(txtPreco, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jButton4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(txtQuatindade, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                    .addGap(0, 55, Short.MAX_VALUE)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                            .addComponent(spnCopia, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(cmbArmazem, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addComponent(lbVias)))))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, 582, Short.MAX_VALUE))
                .addContainerGap(24, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static int getCodigoProduto() throws SQLException
    {
        //return produtoDao.getIdByDescricao(   cmbProduto.getSelectedItem().toString() );
        return 0;
    }

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        dispose();
        util.BackupUsb.iniciarEmSegundoPlano(); // cópia de segurança sem prender a interface
    }//GEN-LAST:event_jButton2ActionPerformed

    private void BT_PedidosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BT_PedidosActionPerformed
//        ListaPedido listaPedido = new ListaPedido(cod_pedido);

        if ( verifica_ano_documento_igual_economico() )
        {
            if ( data_documento_superior_ou_igual_ao_ultimo_doc() )
            {

                if ( true )
                {
                    procedimento_processar_pedidos();

                }
                else
                {
                    util.ui.Mensagem.showMessageDialog( null, "O documento não pode ser processado porque possui uma data inferior ao úlimo documento efectuado", "AVISO", JOptionPane.WARNING_MESSAGE );
                }
            }
        }
        else
        {
            util.ui.Mensagem.showMessageDialog( null, "A data do documento a ser emitido deve estar no intervalo do ano economico", "Aviso", JOptionPane.WARNING_MESSAGE );
        }

    }//GEN-LAST:event_BT_PedidosActionPerformed


    private void BT_ConversaoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BT_ConversaoActionPerformed

        if ( true )
        {

            procedimento_processar_facturacao();

        }

//       

    }//GEN-LAST:event_BT_ConversaoActionPerformed

    private void procedimento_processar_facturacao()
    {

        if ( verifica_ano_documento_igual_economico() )
        {
            if ( data_documento_superior_ou_igual_ao_ultimo_doc() )
            {
                if ( true )
                {
                    int opcao = util.ui.Mensagem.showConfirmDialog( null, "Por Favor\nDeseja pagar a Mesa Completa?" );

                    if ( opcao == JOptionPane.YES_OPTION )
                    {

                        dispose();

                        new FormaPagamentoVisao( this, rootPaneCheckingEnabled, emf, DVML.VENDA_RESTAURANTE, BDConexao.getInstancia()).setVisible(true);

                    }
                    else if (opcao == JOptionPane.NO_OPTION )
                    {
//                        dispose();

                        try
                        {

                            int lugar = Integer.parseInt( JOptionPane.showInputDialog( null, "Por favor\nQual lugar deseja facturar?" ) );

                            System.out.println( "LUGAR ACTUAL1 :" + lugar );

                            System.out.println( "LUGAR ACTUAL2 :" + lugar );
                            if ( exite_pedido_lugar( lugar ) )
                            {

//                                setTotalPagarByLugar( lugar );
//                                TbVenda salvar_venda = salvar_venda( lugar );
                                new FormaPagamentoLugarVisao( this, rootPaneCheckingEnabled, emf, DVML.VENDA_RESTAURANTE, conexao, lugar, getTotalAOALiquido( lugar ) ).setVisible( true );

                            }
                            else
                            {

                                util.ui.Mensagem.showMessageDialog( null, "Nao existe pedido neste lugar" );
                            }

                        }
                        catch ( Exception e )
                        {
                        }
                    }
                    else
                    {
                        util.ui.Mensagem.showMessageDialog( null, "Operacao cancelada" );
                    }

                }
                else
                {
                    util.ui.Mensagem.showMessageDialog( null, "O documento não pode ser processado porque possui uma data inferior ao úlimo documento efectuado", "AVISO", JOptionPane.WARNING_MESSAGE );
                }
            }
        }
        else
        {
            util.ui.Mensagem.showMessageDialog( null, "A data do documento a ser emitido deve estar no intervalo do ano economico", "Aviso", JOptionPane.WARNING_MESSAGE );
        }

    }

    public static void procedimento_converter_factura()
    {

//        if ( !campos_invalido_imprimir() )
        if ( true )
        {
            TbVenda salvar_venda = salvar_venda();

            if ( salvar_venda != null )
            {
                registrar_forma_pagamento( salvar_venda.getCodigo() );
                salvarItemvenda( salvar_venda );
                remover_dados_tabela();

            }
            else
            {
                System.err.println( "  erro ao salvar venda!!!" );
            }
        }

    }

    private void jTable1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable1MouseClicked
        // TODO add your handling code here:

        if ( evt.getClickCount() >= 1 )
        {

            procedimento_eliminar_item_pedido();
        }

    }//GEN-LAST:event_jTable1MouseClicked

    private void cmbClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbClienteActionPerformed
        mostra_consumidor_final();
    }//GEN-LAST:event_cmbClienteActionPerformed

    private void jTable1MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable1MouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_jTable1MouseEntered

    private void cmbAnoEconomicoActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_cmbAnoEconomicoActionPerformed
    {//GEN-HEADEREND:event_cmbAnoEconomicoActionPerformed
        // TODO add your handling code here:
        mostrar_proximo_codigo_documento();
        actualizar_abreviacao();
    }//GEN-LAST:event_cmbAnoEconomicoActionPerformed

    private void txtNomeConsumidorFinalActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_txtNomeConsumidorFinalActionPerformed
    {//GEN-HEADEREND:event_txtNomeConsumidorFinalActionPerformed
//        txtValorEntregue.requestFocus();
//        txtValorEntregue.setText( "" );

    }//GEN-LAST:event_txtNomeConsumidorFinalActionPerformed

    private void txtNomeConsumidorFinalKeyPressed(java.awt.event.KeyEvent evt)//GEN-FIRST:event_txtNomeConsumidorFinalKeyPressed
    {//GEN-HEADEREND:event_txtNomeConsumidorFinalKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNomeConsumidorFinalKeyPressed

    private void txtMesaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_txtMesaActionPerformed
    {//GEN-HEADEREND:event_txtMesaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMesaActionPerformed

    private void btn_10ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_btn_10ActionPerformed
    {//GEN-HEADEREND:event_btn_10ActionPerformed
        // TODO add your handling code here:
        activar_button_lugar( true, true, true, true, true, true, true, true, true, false );
    }//GEN-LAST:event_btn_10ActionPerformed

    private void btn_05ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_btn_05ActionPerformed
    {//GEN-HEADEREND:event_btn_05ActionPerformed
        // TODO add your handling code here:
        activar_button_lugar( true, true, true, true, false, true, true, true, true, true );
    }//GEN-LAST:event_btn_05ActionPerformed

    private void btn_04ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_btn_04ActionPerformed
    {//GEN-HEADEREND:event_btn_04ActionPerformed
        // TODO add your handling code here:
        activar_button_lugar( true, true, true, false, true, true, true, true, true, true );
    }//GEN-LAST:event_btn_04ActionPerformed

    private void btn_09ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_btn_09ActionPerformed
    {//GEN-HEADEREND:event_btn_09ActionPerformed
        // TODO add your handling code here:
        activar_button_lugar( true, true, true, true, true, true, true, true, false, true );
    }//GEN-LAST:event_btn_09ActionPerformed

    private void btn_03ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_btn_03ActionPerformed
    {//GEN-HEADEREND:event_btn_03ActionPerformed
        // TODO add your handling code here:
        activar_button_lugar( true, true, false, true, true, true, true, true, true, true );
    }//GEN-LAST:event_btn_03ActionPerformed

    private void btn_08ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_btn_08ActionPerformed
    {//GEN-HEADEREND:event_btn_08ActionPerformed
        // TODO add your handling code here:
        activar_button_lugar( true, true, true, true, true, true, true, false, true, true );
    }//GEN-LAST:event_btn_08ActionPerformed

    private void btn_02ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_btn_02ActionPerformed
    {//GEN-HEADEREND:event_btn_02ActionPerformed
        // TODO add your handling code here:
        activar_button_lugar( true, false, true, true, true, true, true, true, true, true );
    }//GEN-LAST:event_btn_02ActionPerformed

    private void btn_07ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_btn_07ActionPerformed
    {//GEN-HEADEREND:event_btn_07ActionPerformed
        // TODO add your handling code here:
        activar_button_lugar( true, true, true, true, true, true, false, true, true, true );
    }//GEN-LAST:event_btn_07ActionPerformed

    private void btn_06ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_btn_06ActionPerformed
    {//GEN-HEADEREND:event_btn_06ActionPerformed
        // TODO add your handling code here:
        activar_button_lugar( true, true, true, true, true, false, true, true, true, true );
    }//GEN-LAST:event_btn_06ActionPerformed

    private void btn_01ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_btn_01ActionPerformed
    {//GEN-HEADEREND:event_btn_01ActionPerformed
        // TODO add your handling code here:
        activar_button_lugar( false, true, true, true, true, true, true, true, true, true );
    }//GEN-LAST:event_btn_01ActionPerformed

    private void cmbArmazemActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_cmbArmazemActionPerformed
    {//GEN-HEADEREND:event_cmbArmazemActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbArmazemActionPerformed

    private void rbArmazem1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbArmazem1ActionPerformed
        try
        {
            configurar_armazens();
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
    }//GEN-LAST:event_rbArmazem1ActionPerformed

    private void rbArmazemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbArmazemActionPerformed
        try
        {
            configurar_armazens();
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
    }//GEN-LAST:event_rbArmazemActionPerformed

    private void ck_simplificadaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_ck_simplificadaActionPerformed
    {//GEN-HEADEREND:event_ck_simplificadaActionPerformed
        // TODO add your handling code here:
        actualizar_abreviacao();
    }//GEN-LAST:event_ck_simplificadaActionPerformed

    private void ck_ComVirgulaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_ck_ComVirgulaActionPerformed
    {//GEN-HEADEREND:event_ck_ComVirgulaActionPerformed
        actualizar_abreviacao();
    }//GEN-LAST:event_ck_ComVirgulaActionPerformed

    private void ck_S_A6ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_ck_S_A6ActionPerformed
    {//GEN-HEADEREND:event_ck_S_A6ActionPerformed
        actualizar_abreviacao();
    }//GEN-LAST:event_ck_S_A6ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jButton4ActionPerformed
    {//GEN-HEADEREND:event_jButton4ActionPerformed

        try
        {
//            if ( activo_um_lugar() )
//            {
            new BuscaProdutoVisao( this, rootPaneCheckingEnabled, getCodigoArmazem(), DVML.JANELA_RETAURANTE, BDConexao.getInstancia()).setVisible(true);
//            }
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
    }//GEN-LAST:event_jButton4ActionPerformed

    private void actualizar_abreviacao()
    {

        switch ( getIdDocumento() )
        {
            case DVML.DOC_FACTURA_RECIBO_FR:
//                if ( ck_A4.isSelected() )
//                {
//                    this.abreviacao = Abreviacao.FR_A4;
//                }
//                else
//                {
//                this.abreviacao = Abreviacao.FR_A6;
//                }
                if ( ck_simplificada.isSelected() )
                {
                    this.abreviacao = Abreviacao.FR_A6;
                }
                else if ( ck_S_A6.isSelected() )
                {
                    this.abreviacao = Abreviacao.FR_S_A6;
                }
                else if ( ck_ComVirgula.isSelected() )
                {
                    this.abreviacao = Abreviacao.FR_A6_Com_Virgula;
                }
                break;
            case DVML.DOC_FACTURA_FT:
                this.abreviacao = Abreviacao.FA;
                break;
            case DVML.DOC_FACTURA_PROFORMA_PP:
                this.abreviacao = Abreviacao.PP;
                break;
            default:
                break;
        }

    }

    public int getCodigoTipoProduto() throws SQLException
    {
        // return conexao.getCodigoPublico("tb_tipo_produto", String.valueOf(  cmbCategoria.getSelectedItem()));   
        return 0;
    }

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
                if ( "Skin".equals( info.getName() ) )
                {
                    javax.swing.UIManager.setLookAndFeel( info.getClassName() );
                    break;
                }
            }
        }
        catch ( ClassNotFoundException ex )
        {
            java.util.logging.Logger.getLogger( GestaoPedidosVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( InstantiationException ex )
        {
            java.util.logging.Logger.getLogger( GestaoPedidosVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( IllegalAccessException ex )
        {
            java.util.logging.Logger.getLogger( GestaoPedidosVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( javax.swing.UnsupportedLookAndFeelException ex )
        {
            java.util.logging.Logger.getLogger( GestaoPedidosVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater( new Runnable()
        {
            public void run()
            {
                new GestaoPedidosVisao( "Mesa 2", "Lugar 2", 1, 1, BDConexao.getInstancia() ).setVisible( true );
            }
        } );
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private static javax.swing.JButton BT_Conversao;
    private static javax.swing.JButton BT_Pedidos;
    private static javax.swing.JButton btn_01;
    private static javax.swing.JButton btn_02;
    private static javax.swing.JButton btn_03;
    private static javax.swing.JButton btn_04;
    private static javax.swing.JButton btn_05;
    private static javax.swing.JButton btn_06;
    private static javax.swing.JButton btn_07;
    private static javax.swing.JButton btn_08;
    private static javax.swing.JButton btn_09;
    private static javax.swing.JButton btn_10;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup buttonGroup2;
    private javax.swing.ButtonGroup buttonGroup3;
    public static javax.swing.JCheckBox ck_ComVirgula;
    public static javax.swing.JCheckBox ck_S_A6;
    public static javax.swing.JCheckBox ck_simplificada;
    private javax.swing.JComboBox<String> cmbAnoEconomico;
    private static javax.swing.JComboBox<String> cmbArmazem;
    private static javax.swing.JComboBox<String> cmbCliente;
    private static com.toedter.calendar.JDateChooser dc_data_documento;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private static javax.swing.JTable jTable1;
    private javax.swing.JLabel lbClienteConsumidorFinal;
    private static javax.swing.JLabel lbQuantidadeExistente;
    private javax.swing.JLabel lbVias;
    private javax.swing.JLabel lb_proximo_documento;
    private javax.swing.JPanel painel_esquerdo;
    private static javax.swing.JRadioButton rbArmazem;
    private static javax.swing.JRadioButton rbArmazem1;
    private static javax.swing.JSpinner spnCopia;
    public static javax.swing.JLabel status_mensagem_primaria;
    public static javax.swing.JLabel status_mensagem_secundaria;
    private javax.swing.JTextField txtMesa;
    private static javax.swing.JTextField txtNomeConsumidorFinal;
    private static javax.swing.JTextField txtPreco;
    private static javax.swing.JTextField txtQuatidadeExistente;
    private static javax.swing.JTextField txtQuatindade;
    public static javax.swing.JTextField txtTotalApagar;
    // End of variables declaration//GEN-END:variables

    private void adicionar_lugares()
    {

        try
        {
            List<TbLugares> itens = lugarDao.buscaTodosLugares();
            lista_lugares.clear();
            for ( int i = 0; i < itens.size(); i++ )
            {
                lista_lugares.addElement( itens.get( i ).getDesignacao() );
            }
        }
        catch ( Exception e )
        {
        }
    }

    public static void procedimento_salvar_pedidos_iten_pedidos( String designacao_produto )
    {

//        if ( stock_local.getCodigo() != 0  )
//        {
        try
        {

            /* MOSTRA A QUANTIDADE NO STOCK */
            int codigo_produto = produtoDao.getIdByDescricao( designacao_produto );

            TbProduto produto_local = produtoDao.findTbProduto( codigo_produto );
//            TbStock stock = stockDao.getStockByDescricao( codigo_produto, id_armzem );

//            if ( stock.getCodigo() != 0)
//            {
            // txtQuatidadeExistente.setText( String.valueOf(  stock.getQuantidadeExistente() ) );           
//            if ( stock.getCodProdutoCodigo().getStocavel().equals( "true" ) )
            if ( produto_local.getStocavel().equals( "true" ) && produto_local.getCodTipoProduto().getFkFamilia().getPkFamilia() == DVML.COD_PRODUTO )
            {
                lbQuantidadeExistente.setVisible( true );
                txtQuatidadeExistente.setVisible( true );

//            txtQuatidadeExistente.setText( String.valueOf( stockDao.get_stock_by_id_produto_and_id_armazem( getCodigoProduto(), getCodigoArmazem() ).getQuantidadeExistente() ) );
                txtQuatidadeExistente.setText( String.valueOf( conexao.getQtdExistenteStock( codigo_produto, getCodigoArmazem() ) ) );
            }
            else
            {
                lbQuantidadeExistente.setVisible( false );
                txtQuatidadeExistente.setVisible( false );
                txtQuatidadeExistente.setText( "" );
            }

            TbItemPedidos itemPedidosLocal = new TbItemPedidos();
            int cod_pedido = ( pedidoDao.getLastPedidoByDefignacaoMesaFALSE( mesa ) );
            pedido = pedidoDao.findTbPedido( cod_pedido );
            itemPedidosLocal.setFkLugares( lugarDao.findTbLugares( lugarDao.getIdByDescricao( getDescricaoLugar() ) ) );
            itemPedidosLocal.setFkProdutos( produtoDao.findTbProduto( produtoDao.getIdByDescricao( designacao_produto ) ) );
            itemPedidosLocal.setQtd( 1 );
            itemPedidosLocal.setStatusConvertido( false );
            /*Envia para a área da cozinha*/
            //para enviar  da cozinha
            itemPedidosLocal.setStatusEnviado( true );
            //para saber se o prato ja foi feito 
            itemPedidosLocal.setStatusEfectuado( false );

            double total = itemPedidosLocal.getQtd() * precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( itemPedidosLocal.getFkProdutos().getCodigo() ) ).getPrecoVenda().doubleValue();
            itemPedidosLocal.setTotalItem( total );
            itemPedidosLocal.setFkPedidos( pedido );

            try
            {
                if ( possivel_quantidade( itemPedidosLocal.getFkProdutos().getCodigo() ) )
                {

                    // if( (conexao.getQtdSolicitados(  itemPedidos.getFkProdutos().getCodigo() ) + 1 ) <=  conexao.getQtdExistenteStock(codigo_produto, 1)  ){
                    if ( produto_local.getCodTipoProduto().getFkFamilia().getPkFamilia() == DVML.COD_PRODUTO )
                    {
                        if ( estado_critico( itemPedidosLocal.getFkProdutos().getCodigo() ) )
                        {
                            util.ui.Mensagem.showMessageDialog( null, "O produto: " + designacao_produto + " precisa de ser actualizado no stock", "AVISO", JOptionPane.WARNING_MESSAGE );
                        }

                    }

//#ped2
//                    Integer idLastPedido = itemPedidosDao.criarComProcedimento( itemPedidosLocal, conexao );
//
//                    if ( idLastPedido != null )
//                    {
//                        PrincipalPedidosVisao.mesas_livres( getLabelMesaByMesa() );
//                        PrincipalPedidosVisao.pintar_mesas( getLabelMesaByMesa(), this.mesa );
//                        //adiciona os produtos na tabela
//                        actualizar();
//
//                        //imprimir para a cozinha
//                        if ( itemPedidosLocal.getFkProdutos().getCodTipoProduto().getFkFamilia().getPkFamilia() == DVML.COD_SERVICO )
//                        {
////                            new ImprimirCozinha( itemPedidosLocal.getFkPedidos().getPkPedido(), itemPedidosLocal.getFkProdutos().getCodigo() );
//                            new Cozinha( itemPedidosLocal.getFkPedidos().getPkPedido(), itemPedidosLocal.getFkProdutos().getCodigo() );
//                        }
//                    }
                    Integer idLastItemPedido = itemPedidosDao.criarComProcedimento( itemPedidosLocal, conexao );

                    if ( idLastItemPedido != null )
                    {
                        PrincipalPedidosVisao.mesas_livres( getLabelMesaByMesa() );
                        PrincipalPedidosVisao.pintar_mesas( getLabelMesaByMesa(), mesa );
                        //adiciona os produtos na tabela
                        actualizar();
                        //imprimir para a cozinha
                        if ( itemPedidosLocal.getFkProdutos().getCodTipoProduto().getFkFamilia().getPkFamilia() == DVML.COD_SERVICO )
                        {
                            System.err.println( "PK_ITEM_PEDIDO_LOCAL" + idLastItemPedido );
//                      new ImprimirCozinha( itemPedidosLocal.getFkPedidos().getPkPedido(), itemPedidosLocal.getFkProdutos().getCodigo() );
                            new Cozinha( idLastItemPedido );
                        }
                    }

                    else
                    {
                        System.err.println( "ERRO AO INSERIR O ITEM ..." );
                    }

                    //  }else util.ui.Mensagem.showMessageDialog(null, "Este produto já não esta disponível.", "AVISO", JOptionPane.WARNING_MESSAGE  );
                }
                else
                {
                    util.ui.Mensagem.showMessageDialog( null, "O Produto " + designacao_produto + " não pode ser vendido para esta quantidade.", "AVISO", JOptionPane.WARNING_MESSAGE );
                }

            }
            catch ( Exception e )
            {
                e.printStackTrace();
            }

        }
        catch ( Exception e )
        {
        }
//        }

    }

    public static boolean possivel_quantidade( int codigo_produto )
    {

        TbProduto produto = produtoDao.findTbProduto( codigo_produto );

        if ( produto.getCodTipoProduto().getFkFamilia().getPkFamilia() == DVML.COD_SERVICO )
        {
            return true;
        }

        System.err.println( conexao.getQuantidade_Existente_Publico( codigo_produto, id_armzem ) );
        // TbStock stock =  stockDao.getStockByDescricao(codigo_produto, 1 );
        System.err.println( "ID ARMAZEM : " + id_armzem );
        System.err.println( "ID ARMAZEM : " + getCodigoArmazem() );
        double quant_possivel = 0d;
        try
        {
//            quant_possivel = ( conexao.getQuantidade_Existente_Publico( codigo_produto, 1 ) - conexao.getQuantidade_minima_publico( codigo_produto, 1 ) );
            quant_possivel = ( conexao.getQuantidade_Existente_Publico( codigo_produto, id_armzem ) - conexao.getQuantidade_minima_publico( codigo_produto, id_armzem ) );
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }

        // int quant_possivel = stock.getQuantidadeExistente() -  stock.getQuantBaixa();
        System.out.println( "Quantidade Possivel: " + quant_possivel );
        System.out.println( "Quantidade Itens Pedidos: " + MetodosUtil.getQtdInItemPedidos( conexao, codigo_produto ) );
        return quant_possivel >= ( 1 + MetodosUtil.getQtdInItemPedidos( conexao, codigo_produto ) );

    }

    public static double getQuantidade()
    {
        System.err.println( "QUANTIDADE DIGTADA:" + txtQuatindade.getText().trim() );
        return Double.parseDouble( txtQuatindade.getText() );
    }

    public static boolean possivel_quantidade() throws SQLException
    {

        double quant_possivel = conexao.getQuantidade_Existente_Publico( getCodigoProduto(), getCodigoArmazem() ) - conexao.getQuantidade_minima_publico( getCodigoProduto(), getCodigoArmazem() );
        //int quant_possivel = stock.getQuantidadeExistente() -  stock.getQuantBaixa();

        return quant_possivel >= getQuantidade();

    }
//    public boolean possivel_quantidade( int codigo_produto )
//    {
//
//        System.err.println( conexao.getQuantidade_Existente_Publico( codigo_produto, id_armzem ) );
//        // TbStock stock =  stockDao.getStockByDescricao(codigo_produto, 1 );
//        System.err.println( "ID ARMAZEM : " + id_armzem );
//        System.err.println( "ID ARMAZEM : " + getCodigoArmazem() );
//        double quant_possivel = 0d;
//        try
//        {
////            quant_possivel = ( conexao.getQuantidade_Existente_Publico( codigo_produto, 1 ) - conexao.getQuantidade_minima_publico( codigo_produto, 1 ) );
//            quant_possivel = ( conexao.getQuantidade_Existente_Publico( codigo_produto, 1 ) - conexao.getQuantidade_minima_publico( codigo_produto, 1 ) );
//        }
//        catch ( Exception e )
//        {
//            e.printStackTrace();
//        }
//
//        // int quant_possivel = stock.getQuantidadeExistente() -  stock.getQuantBaixa();
//        System.out.println( "Quantidade Possivel: " + quant_possivel );
//        System.out.println( "Quantidade Itens Pedidos: " + MetodosUtil.getQtdInItemPedidos( conexao, codigo_produto ) );
//        return quant_possivel >= ( 1 + MetodosUtil.getQtdInItemPedidos( conexao, codigo_produto ) );
//
//    }

//    public static boolean possivel_quantidade( int codigo_produto )
//    {
//
//        System.err.println( conexao.getQuantidade_Existente_Publico( codigo_produto, 1 ) );
//        // TbStock stock =  stockDao.getStockByDescricao(codigo_produto, 1 );
//        System.err.println( "ID ARMAZEM : " + id_armzem );
//        double quant_possivel = 0d;
//        try
//        {
//            quant_possivel = ( conexao.getQuantidade_Existente_Publico( codigo_produto, id_armzem ) - conexao.getQuantidade_minima_publico( codigo_produto, id_armzem ) );
//        }
//        catch ( Exception e )
//        {
//            e.printStackTrace();
//        }
//
//        // int quant_possivel = stock.getQuantidadeExistente() -  stock.getQuantBaixa();
//        System.out.println( "Quantidade Possivel: " + quant_possivel );
//        System.out.println( "Quantidade Itens Pedidos: " + MetodosUtil.getQtdInItemPedidos( conexao, codigo_produto ) );
//        return quant_possivel >= ( 1 + MetodosUtil.getQtdInItemPedidos( conexao, codigo_produto ) );
//
//    }
//    public void procedimento_salvar_pedidos_iten_pedidos( String designacao_produto )
//    {
//
//
//        /* MOSTRA A QUANTIDADE NO STOCK */
//        int codigo_produto = produtoDao.getIdByDescricao( designacao_produto );
////        TbStock stock = stockDao.getStockByDescricao( codigo_produto, 1 );
//        TbStock stock = stockDao.getStockByDescricao( codigo_produto, getCodigoArmazem() );
//
//        // txtQuatidadeExistente.setText( String.valueOf(  stock.getQuantidadeExistente() ) );           
//        if ( stock.getCodProdutoCodigo().getStocavel().equals( "true" ) )
//        {
//            lbQuantidadeExistente.setVisible( true );
//            txtQuatidadeExistente.setVisible( true );
////            txtQuatidadeExistente.setText( String.valueOf( conexao.getQtdExistenteStock( codigo_produto, 1 ) ) );
//            txtQuatidadeExistente.setText( String.valueOf( stockDao.get_stock_by_id_produto_and_id_armazem( codigo_produto, getCodigoArmazem() ).getQuantidadeExistente() ) );
//        }
//        else
//        {
//            lbQuantidadeExistente.setVisible( false );
//            txtQuatidadeExistente.setVisible( false );
//            txtQuatidadeExistente.setText( "" );
//        }
//
//        TbItemPedidos itemPedidos = new TbItemPedidos();
//        int cod_pedido = ( pedidoDao.getLastPedidoByDefignacaoMesaFALSE( mesa ) );
//        this.pedido = pedidoDao.findTbPedido( cod_pedido );
//        itemPedidos.setFkLugares( lugarDao.findTbLugares( lugarDao.getIdByDescricao( getDescricaoLugar() ) ) );
//        itemPedidos.setFkProdutos( produtoDao.findTbProduto( produtoDao.getIdByDescricao( designacao_produto ) ) );
//        itemPedidos.setQtd( 1 );
//        itemPedidos.setStatusConvertido( false );
//        /*Envia para a área da cozinha*/
//        //para enviar  da cozinha
//        itemPedidos.setStatusEnviado( true );
//        //para saber se o prato ja foi feito 
//        itemPedidos.setStatusEfectuado( false );
//
//        double total = itemPedidos.getQtd() * precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( itemPedidos.getFkProdutos().getCodigo() ) ).getPrecoVenda().doubleValue();
//        itemPedidos.setTotalItem( total );
//        itemPedidos.setFkPedidos( this.pedido );
//
//        try
//        {
//            if ( possivel_quantidade( itemPedidos.getFkProdutos().getCodigo() ) )
//            {
//
//                // if( (conexao.getQtdSolicitados(  itemPedidos.getFkProdutos().getCodigo() ) + 1 ) <=  conexao.getQtdExistenteStock(codigo_produto, 1)  ){
//                if ( estado_critico( itemPedidos.getFkProdutos().getCodigo() ) )
//                {
//                    util.ui.Mensagem.showMessageDialog( null, "O produto: " + designacao_produto + " precisa de ser actualizado no stock", "AVISO", JOptionPane.WARNING_MESSAGE );
//                }
////#ped2
//                Integer idLastPedido = itemPedidosDao.criarComProcedimento( itemPedidos, conexao );
//
//                if ( idLastPedido != null )
//                {
//                    PrincipalPedidosVisao.mesas_livres( getLabelMesaByMesa() );
//                    PrincipalPedidosVisao.pintar_mesas( getLabelMesaByMesa(), this.mesa );
//                    //adiciona os produtos na tabela
//                    actualizar();
//                }
//                else
//                {
//                    System.err.println( "ERRO AO INSERIR O ITEM ..." );
//                }
//
//                //  }else util.ui.Mensagem.showMessageDialog(null, "Este produto já não esta disponível.", "AVISO", JOptionPane.WARNING_MESSAGE  );
//            }
//            else
//            {
//                util.ui.Mensagem.showMessageDialog( null, "O TbProduto " + designacao_produto + " não pode ser vendido para esta quantidade.", "AVISO", JOptionPane.WARNING_MESSAGE );
//            }
//
//        }
//        catch ( Exception e )
//        {
//            e.printStackTrace();
//        }
//
//    }
    public void setSalvarPedidos()
    {

        System.out.println( "ID PEDIDO : " + pedidoDao.getLastPedidoByDefignacaoMesaSemStatus( mesa ) );
        TbPedido pedido_local;
        //busca o último pedido de uma determinada mesa, senão existe instancia um pedido como 
        if ( pedidoDao.getLastPedidoByDefignacaoMesaSemStatus( mesa ) == 0 )
        {

            pedido_local = new TbPedido();
            pedido_local.setStatusPedido( true );

        }
        else
        {
            pedido_local = pedidoDao.findTbPedido( pedidoDao.getLastPedidoByDefignacaoMesaSemStatus( mesa ) );
        }

        if ( pedido_local.getStatusPedido() )
        {
            try
            {

                TbPedido pedido_2 = new TbPedido();
                pedido_2.setDataPedido( new Date() );
                pedido_2.setHoraPedido( new Date() );
                pedido_2.setStatusPedido( false );
                pedido_2.setFkMesas( mesasDao.findTbMesas( mesasDao.getIdByDescricao( this.mesa ) ) );
//#ped1                
                Integer idLastPedido = pedidoDao.criarComProcedimentos( pedido_2, conexao );

                if ( idLastPedido != null )
                {
                    PrincipalPedidosVisao.mesas_livres( getLabelMesaByMesa() );
                    PrincipalPedidosVisao.pintar_mesas( getLabelMesaByMesa(), this.mesa );
                }
                else
                {
                    System.err.println( "ERRO AO SALVAR O PEDIDO...." );
                }

            }
            catch ( Exception e )
            {
                e.printStackTrace();
            }

        }
        else
        {
            //util.ui.Mensagem.showMessageDialog(null, "Não Houve Feicho");
        }

    }

    public void setSalvarItemPedidos()
    {

        try
        {

            TbItemPedidos itemPedidos = new TbItemPedidos();
            int cod_pedido = pedidoDao.getLastPedidoByDefignacaoMesaFALSE( mesa );

            this.pedido = pedidoDao.findTbPedido( cod_pedido );
            itemPedidos.setFkLugares( lugarDao.findTbLugares( lugarDao.getIdByDescricao( getDescricaoLugar() ) ) );

            itemPedidos.setFkProdutos( produtoDao.findTbProduto( produtoDao.getIdByDescricao( getDescricaoProduto() ) ) );

        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }

    }

    private String getDescricaoMesa()
    {
        return String.valueOf( txtMesa.getText() );
    }

    private static String getDescricaoLugar()
    {

        if ( !btn_01.isEnabled() )
        {
            return "LUGAR 1";
        }
        else if ( !btn_02.isEnabled() )
        {
            return "LUGAR 2";
        }
        else if ( !btn_03.isEnabled() )
        {
            return "LUGAR 3";
        }
        else if ( !btn_04.isEnabled() )
        {
            return "LUGAR 4";
        }
        else if ( !btn_05.isEnabled() )
        {
            return "LUGAR 5";
        }
        else if ( !btn_06.isEnabled() )
        {
            return "LUGAR 6";
        }
        else if ( !btn_07.isEnabled() )
        {
            return "LUGAR 7";
        }
        else if ( !btn_08.isEnabled() )
        {
            return "LUGAR 8";
        }
        else if ( !btn_09.isEnabled() )
        {
            return "LUGAR 9";
        }
        else if ( !btn_10.isEnabled() )
        {
            return "LUGAR 10";
        }

        return "";
    }

    private String getDescricaoProduto()
    {
        //return String.valueOf( cmbProduto.getSelectedItem());    
        return "";
    }

    public static void actualizar()
    {
        try
        {

            adicionar_tabela( itemPedidosDao.buscaTodosItemPedidos( pedidoDao.getLastPedidoByDefignacaoMesaFALSE( mesa ) ) );
            scrolltable();
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }

    }

    public static void actualizar_lugar( int lugar )
    {
        try
        {

            adicionar_tabela_lugar( itemPedidosDao.buscaTodosItemPedidos2( pedidoDao.getLastPedidoByDefignacaoMesaLugarFALSE( lugar ) ) );
            scrolltable();
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }

    }

    public static void adicionar_tabela( List<TbItemPedidos> itemPedidos_list )
    {
        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        Double preco = 0d, desconto = 0d, taxa = 0d;
        double qtd = 0;

//        if ( validar_zero() )
//        {
        //limpa dados na jTabel1
//            stock_local = stockDao.get_stock_by_id_produto_and_id_armazem( this.itemPedidos.getFkProdutos().getCodigo(), getCodigoArmazem() );
        //so retirar caso existir mesmo no armazém em questão.
//        if ( stock_local.getCodigo() != 0 && itemPedidos.getFkProdutos().getStocavel().equals( "true" ) )
        modelo.setRowCount( 0 );

        if ( itemPedidos_list != null )
        {

            //define a altura das linhas
            jTable1.setRowHeight( 50 );
            try
            {
                for ( int i = 0; i < itemPedidos_list.size(); i++ )
                {

                    qtd = itemPedidos_list.get( i ).getQtd();

                    preco = precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( itemPedidos_list.get( i ).getFkProdutos().getCodigo(), qtd ) ).getPrecoVenda().doubleValue();
                    System.err.println( "QTD ADD: " + qtd );
                    System.err.println( "PU  ADD: " + preco );

                    taxa = MetodosUtil.getTaxaPercantagem( itemPedidos_list.get( i ).getFkProdutos().getCodigo() );
                    modelo.addRow( new Object[]
                    {
                        itemPedidos_list.get( i ).getPkItemPedidos(),
                        itemPedidos_list.get( i ).getFkLugares().getDesignacao(),
                        itemPedidos_list.get( i ).getFkProdutos().getDesignacao(),
                        qtd,
                        //                        CfMethods.formatarComoMoeda(FinanceUtils.getValorComIVA( qtd, taxa, preco, desconto ))
                        //                        FinanceUtils.getValorComIVA( qtd, taxa, preco, desconto )
                        CfMethods.formatarComoMoeda( FinanceUtils.getValorComIVA( qtd, taxa, preco, desconto ) )
                    //itemPedidos.get( i ).getQtd() * precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( itemPedidos.get( i ).getFkProdutos().getCodigo() ) ).getPrecoVenda()
                    } );
                }
            }
            catch ( Exception e )
            {
                e.printStackTrace();
            }

            setTotalPagar();
            valor_por_extenco();
        }
//        }
//        else
//        {
//            util.ui.Mensagem.showMessageDialog( null, "Atenção\nA quantidade a sair não pode ser igual a zero!" );
//        }

    }

    public static void adicionar_tabela_lugar( List<TbItemPedidos> itemPedidos_list )
    {
        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        Double preco = 0d, desconto = 0d, taxa = 0d;
        double qtd = 0;

//        if ( validar_zero() )
//        {
        //limpa dados na jTabel1
//            stock_local = stockDao.get_stock_by_id_produto_and_id_armazem( this.itemPedidos.getFkProdutos().getCodigo(), getCodigoArmazem() );
        //so retirar caso existir mesmo no armazém em questão.
//        if ( stock_local.getCodigo() != 0 && itemPedidos.getFkProdutos().getStocavel().equals( "true" ) )
        modelo.setRowCount( 0 );

        if ( itemPedidos_list != null )
        {

            //define a altura das linhas
            jTable1.setRowHeight( 50 );
            try
            {
                for ( int i = 0; i < itemPedidos_list.size(); i++ )
                {

                    qtd = itemPedidos_list.get( i ).getQtd();

                    preco = precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( itemPedidos_list.get( i ).getFkProdutos().getCodigo(), qtd ) ).getPrecoVenda().doubleValue();
                    System.err.println( "QTD ADD: " + qtd );
                    System.err.println( "PU  ADD: " + preco );

                    taxa = MetodosUtil.getTaxaPercantagem( itemPedidos_list.get( i ).getFkProdutos().getCodigo() );
                    modelo.addRow( new Object[]
                    {
                        itemPedidos_list.get( i ).getPkItemPedidos(),
                        itemPedidos_list.get( i ).getFkLugares().getDesignacao(),
                        itemPedidos_list.get( i ).getFkProdutos().getDesignacao(),
                        qtd,
                        //                        CfMethods.formatarComoMoeda(FinanceUtils.getValorComIVA( qtd, taxa, preco, desconto ))
                        //                        FinanceUtils.getValorComIVA( qtd, taxa, preco, desconto )
                        CfMethods.formatarComoMoeda( FinanceUtils.getValorComIVA( qtd, taxa, preco, desconto ) )
                    //itemPedidos.get( i ).getQtd() * precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( itemPedidos.get( i ).getFkProdutos().getCodigo() ) ).getPrecoVenda()
                    } );
                }
            }
            catch ( Exception e )
            {
                e.printStackTrace();
            }

            setTotalPagar();
            valor_por_extenco();
        }
//        }
//        else
//        {
//            util.ui.Mensagem.showMessageDialog( null, "Atenção\nA quantidade a sair não pode ser igual a zero!" );
//        }

    }

    public boolean validar_zero()
    {
        if ( Double.parseDouble( txtQuatidadeExistente.getText() ) == 0.0 )
        {
            util.ui.Mensagem.showMessageDialog( null, "Atenção\nA quantidade a sair não pode ser igual a zero!" );

            return false;
        }
        return true;
    }

    private Date getDataPedido()
    {
        return new Date( Integer.parseInt( String.valueOf( new Date().getYear() ) ) - 1900, new Date().getMonth(), new Date().getDay() );
    }

    public int getLastCodigo( String tabela )
    {

        String sql = "SELECT max(pk_pedido) FROM " + tabela;
        ResultSet rs = conexao.executeQuery( sql );
        try
        {
            if ( rs.next() )
            {
                return rs.getInt( 1 );
            }
        }
        catch ( SQLException ex )
        {
            ex.printStackTrace();
        }
        return 0;

    }

    public void imprimirPedidos()
    {

        try
        {
            TbPedido pedido = pedidoDao.findTbPedido( pedidoDao.getLastPedidoByDefignacaoMesaFALSE( mesa ) );
            //pedido.setStatusPedido(true);
            //pedidoDao.edit(pedido);

            ListaPedidos listaPedidos = new ListaPedidos( pedido.getPkPedido() );
            //eliminar_toda_tabela(jTable1);
            //eliminar_toda_tabela(jTable1);

        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }

    }

    public void imprimirPedidosPorLugar( int opcao )
    {

        try
        {
            TbPedido pedido = pedidoDao.findTbPedido( pedidoDao.getLastPedidoByDefignacaoMesaFALSE( mesa ) );
            //TbPedido pedido = pedidoDao.findTbPedido(   pedidoDao.getLastPedidoByDefignacaoMesaFALSE(mesa)     );
            //pedido.setStatusPedido(true);
            pedidoDao.edit( pedido );
            ListaPedidos listaPedidos = new ListaPedidos( pedido.getPkPedido(), opcao );
            //eliminar_toda_tabela(jTable1);
            //eliminar_toda_tabela(jTable1);

        }
        catch ( Exception e )
        {
        }
    }

//    //----------- evento do teclado ---------------------------------------
//    public class TratarTroco implements KeyListener
//    {
//
//        String prefixo = "";
//
//        public void keyPressed( KeyEvent evt )
//        {
//
//            String prefixo = "";
//
//            if ( evt.getKeyCode() != KeyEvent.VK_BACK_SPACE )
//            {
//                char key = evt.getKeyChar();
//                prefixo = txtValorEntregue.getText().trim() + key;
//                double troco = 0;
//                double valor_entregue = Double.parseDouble( prefixo );
//                double total_pagar = Double.parseDouble( txtTotalApagar.getText().trim() );
//                troco = valor_entregue - total_pagar;
//                txtTroco.setText( String.valueOf( troco ) );
//
//            }
//            else if ( evt.getKeyCode() == KeyEvent.VK_BACK_SPACE )
//            {
//                char key = evt.getKeyChar();
//
//                prefixo = txtValorEntregue.getText() + key;
//
//                double valor_entregue = 0;
//                double troco = 0;
//                double total_pagar = Double.parseDouble( txtTotalApagar.getText().trim() );
//
//                try
//                {
//                    valor_entregue = Double.parseDouble( prefixo.trim().substring( 0, prefixo.length() - 2 ) );
//                    total_pagar = Double.parseDouble( txtTotalApagar.getText().trim() );
//                    troco = valor_entregue - total_pagar;
//                }
//                catch ( Exception e )
//                {
//                    valor_entregue = 0;
//                }
//
//                troco = valor_entregue - total_pagar;
//                txtTroco.setText( String.valueOf( troco ) );
//
//            }
//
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
    private void eliminar()
    {

        int opcao = util.ui.Mensagem.showConfirmDialog( null, "Tens a certeza que queres mesmo eliminar esse pedido\n Uma vez eliminado todas as tabelas relacionadas com o mesmo deixaram de existir", "AVISO", JOptionPane.WARNING_MESSAGE );

        System.out.println( "OPCAO " + opcao );
        if ( opcao == 0 )
        {

            try
            {

                itemPedidos = itemPedidosDao.findTbItemPedidos( idpedido );
                this.itemPedidos.getFkPedidos().setStatusPedido( false );
                itemPedidosDao.destroy( idpedido );
                // limpar();
                adicionar_tabela( itemPedidosDao.getAllPedidosNovos() );
                util.ui.Mensagem.showMessageDialog( null, "Item eliminado com sucesso!..." );

            }
            catch ( Exception e )
            {
                e.printStackTrace();
                util.ui.Mensagem.showMessageDialog( null, "Erro ao eliminar o Item", "ERRO", JOptionPane.ERROR_MESSAGE );
            }

        }
        else
        {
            util.ui.Mensagem.showMessageDialog( null, "O Item não foi eliminado" );
        }

    }

    public static void eliminar_item( JTable tabela )
    {

        DefaultTableModel modelo = ( DefaultTableModel ) tabela.getModel();
        int id_item_pedido = Integer.parseInt( modelo.getValueAt( tabela.getSelectedRow(), 0 ).toString() );

        try
        {
            itemPedidosDao.destroy( id_item_pedido );
            actualizar();
        }
        catch ( Exception e )
        {
            e.printStackTrace();
            util.ui.Mensagem.showMessageDialog( null, "Erro:\n Não foi eliminado o Item" );
        }

    }

    private void eliminar_toda_tabela( JTable tabela )
    {

        try
        {
            DefaultTableModel modelo = ( DefaultTableModel ) tabela.getModel();
            int filas = tabela.getRowCount();

            for ( int i = 0; filas > i; i++ )
            {

                modelo.removeRow( 0 );
                actualizar();
            }
        }
        catch ( Exception e )
        {
            e.printStackTrace();
            util.ui.Mensagem.showMessageDialog( null, "Erro:\n Não foi eliminado o Item" );
        }

    }

    public int getCodigoCliente()
    {
        return 1;
    }

    public static TbVenda salvar_venda()
    {

//        Date data_documento = new Date ();
        Date data_documento = dc_data_documento.getDate();
        TbVenda venda_local = new TbVenda();
        venda_local.setDataVenda( data_documento );
        Calendar calendar = Calendar.getInstance();
        calendar.setTime( data_documento );
        //adicionar 15 dias na data do documento.
        calendar.add( Calendar.DATE, 15 );
        venda_local.setDataVencimento( calendar.getTime() );
        venda_local.setHora( data_documento );

        venda_local.setNomeCliente( getNomeCliente() );
        venda_local.setClienteNif( getClienteNif() );
//        venda_local.setNomeConsumidorFinal( getNomeCliente() );
//        venda_local.setNomeConsumidorFinal ( txtNomeConsumidorFinal.getText () );

        TbCliente clienteSelecionado = clienteDao.getClienteByNome( ( String ) cmbCliente.getSelectedItem() );

        if ( !Objects.isNull( clienteSelecionado ) )
        {
            venda_local.setNomeCliente( clienteSelecionado.getNome() );
            venda_local.setClienteNif( clienteSelecionado.getNif() );
            venda_local.setCodigoCliente( clienteSelecionado );
        }
        else
        {
//            venda_local.setNomeCliente ( _CLIENTE_CONSUMIDOR_FINAL );
            venda_local.setNomeCliente( _CLIENTE_CONSUMIDOR_FINAL );

            venda_local.setNomeConsumidorFinal( txtNomeConsumidorFinal.getText() );
            venda_local.setCodigoCliente( clienteDao.findTbCliente( getIdCliente() ) );
            venda_local.setClienteNif( NUMBER_NIF_GENERICO );
        }
        //Total Ilíquido
        venda_local.setTotalGeral( new BigDecimal(getTotalIliquido() ));
        //desconto por linha
        venda_local.setDescontoComercial( new BigDecimal(getDescontoComercial() ));
        //imposto
        //calculaTotalIVA();
        venda_local.setTotalIva( new BigDecimal(getTotalImposto() ));
        //desconto global
        venda_local.setDescontoFinanceiro( new BigDecimal(getDescontoFinanceiro() ));
        //Total(AOA) <=> Total Líquido
        venda_local.setTotalVenda( new BigDecimal( getTotalAOALiquido() ) );
        venda_local.setValorEntregue( new BigDecimal(getValor_entregue() ));
        venda_local.setTroco( new BigDecimal(getTroco() ));
        venda_local.setTotalIncidencia( new BigDecimal(getTotalIncidencia() ));
        venda_local.setTotalIncidenciaIsento( new BigDecimal(getTotalIncidenciaIsento() ));
        venda_local.setTotalRetencao( new BigDecimal(getTotalRetencao() ));

        /*outros campos*/
//        venda_local.setDescontoTotal( getDescontoComercial() + getDescontoFinanceiro() );
//        venda_local.setIdBanco( bancoDao.findTbBanco( getIdBanco() ) );
        venda_local.setIdArmazemFK( armazemDao.findTbArmazem( id_armzem ) );
        venda_local.setCodigoUsuario( usuarioDao.findTbUsuario( idUser ) );
//        venda_local.setTroco( getTroco() );
        venda_local.setFkAnoEconomico( anoEconomicoDao.getLastObject() );
        venda_local.setFkDocumento( documento );
        venda_local.setCodFact( prox_doc );
//        venda_local.setCodFact ( getCodDocActualizador() );
        //venda_local.setHashCod( MetodosUtil.criptografia_hash( venda_local, getGrossTotal(), conexao ) );
        venda_local.setHashCod( MetodosUtil.criptografia_hash( prox_doc ) );
        venda_local.setTotalPorExtenso( MetodosUtil.iniciais_extenso( DOC_FACTURA_RECIBO_FR, documentoDao ) + MetodosUtil.valorPorExtenso( venda_local.getTotalVenda().doubleValue(), "Kwanza" ) );
        System.out.println( "STATUS:hash cod processado." );
        venda_local.setAssinatura( MetodosUtil.assinatura_doc( venda_local.getHashCod() ) );
//        venda_local.setRefDataFact( CfMethods.fullDateToText( venda_local.getDataVenda() ) );

        //System.out.println( "STATUS:documento assinado com sucesso." );
        venda_local.setFkCambio( cambioDao.findCambio( ID_CAMBIO_NACIONAL ) );


        /*status documento*/
        venda_local.setStatusEliminado( "false" );
        venda_local.setPerformance( "false" );
        venda_local.setCredito( "false" );

        Integer last_venda = 0;
        try
        {
//            vendaDao.criarVendaComProcedu ( venda_local, conexao );
//            vendaDao.create ( venda_local );
//            Integer last_venda = VendaDao.criarVendaComProcedu( venda_local, conexao );
            last_venda = VendaDao.criarVendaComProcedu( venda_local, conexao );
            System.out.println( "STATUS:factura criada com sucesso." );
            //salvarItemvenda();
//            MetodosUtil.adicionar_saldo_banco( venda_local.getTotalVenda(), venda_local.getIdBanco().getIdBanco(), conexao );

            System.out.println( "STATUS:itens adicionado na facrtura com sucesso." );
        }
        catch ( Exception e )
        {
            System.err.println( "STATUS: falha ao actualizar a factura" );
            util.ui.Mensagem.showMessageDialog( null, "Falha ao Processar a Factura", "FALHA", JOptionPane.ERROR_MESSAGE );
        }

//        return vendaDao.findTbVenda( last_venda );
        return new TbVenda( last_venda );

    }

    public static int getIdCliente()
    {
        try
        {
            return clienteDao.getClienteByNome( cmbCliente.getSelectedItem().toString() ).getCodigo();
        }
        catch ( Exception e )
        {
            return 0;
        }

    }

    private static double getTotalRetencao()
    {
//        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        double imposto = 0d;
        return imposto;
    }

    public static TbVenda salvar_venda( int lugar )
    {

//        Date data_documento = new Date ();
        Date data_documento = dc_data_documento.getDate();
        TbVenda venda_local = new TbVenda();
        venda_local.setDataVenda( data_documento );
        Calendar calendar = Calendar.getInstance();
        calendar.setTime( data_documento );
        //adicionar 15 dias na data do documento.
        calendar.add( Calendar.DATE, 15 );
        venda_local.setDataVencimento( calendar.getTime() );
        venda_local.setHora( data_documento );
//        venda_local.setNomeCliente ( _CLIENTE_CONSUMIDOR_FINAL );
        venda_local.setNomeCliente( getNomeCliente() );
        venda_local.setClienteNif( getClienteNif() );
        venda_local.setNomeConsumidorFinal( getNomeCliente() );
//        venda_local.setNomeConsumidorFinal ( txtNomeConsumidorFinal.getText () );

        TbCliente clienteSelecionado = clienteDao.getClienteByNome( ( String ) cmbCliente.getSelectedItem() );

        if ( !Objects.isNull( clienteSelecionado ) )
        {
            venda_local.setNomeCliente( clienteSelecionado.getNome() );
            venda_local.setClienteNif( clienteSelecionado.getNif() );
            venda_local.setCodigoCliente( clienteSelecionado );
        }
        else
        {
//            venda_local.setNomeCliente ( _CLIENTE_CONSUMIDOR_FINAL );
            venda_local.setNomeCliente( _CLIENTE_CONSUMIDOR_FINAL );
            venda_local.setNomeConsumidorFinal( txtNomeConsumidorFinal.getText() );
            venda_local.setCodigoCliente( clienteDao.findTbCliente( getIdCliente() ) );
            venda_local.setClienteNif( NUMBER_NIF_GENERICO );
        }

        //Total Ilíquido
//        venda_local.setTotalGeral( getTotalIliquido( lugar ) );
//        //desconto por linha
//        venda_local.setDescontoComercial( getDescontoComercial( lugar ) );
//        //imposto
//        //calculaTotalIVA();
//        venda_local.setTotalIva( getTotalImposto( lugar ) );
//        venda_local.setTotalRetencao( getTotalRetencao() );
//        //desconto global
//        venda_local.setDescontoFinanceiro( getDescontoFinanceiro( lugar ) );
//        //Total(AOA) <=> Total Líquido
//        venda_local.setTotalVenda( new BigDecimal( getTotalAOALiquido( lugar ) ) );
//        venda_local.setValorEntregue( getValor_entregue() );
//        venda_local.setTroco( getTrocoLugar() );
//        venda_local.setTotalIncidencia( getTotalIncidencia( lugar ) );
//        venda_local.setTotalIncidenciaIsento( getTotalIncidenciaIsento( lugar ) );
//        venda_local.setReferencia( "" );
//        /*outros campos*/
//        venda_local.setDescontoTotal( getDescontoComercial( lugar ) + getDescontoFinanceiro( lugar ) );
//        venda_local.setIdBanco( bancoDao.findTbBanco( getIdBanco() ) );
        venda_local.setIdArmazemFK( armazemDao.findTbArmazem( id_armzem ) );
        venda_local.setCodigoUsuario( usuarioDao.findTbUsuario( idUser ) );
        venda_local.setCodigoCliente( clienteDao.getClienteByNome( _CLIENTE_CONSUMIDOR_FINAL ) );
        venda_local.setFkAnoEconomico( anoEconomicoDao.getLastObject() );
        venda_local.setFkDocumento( documento );
        venda_local.setCodFact( prox_doc );
        venda_local.setHashCod( MetodosUtil.criptografia_hash( venda_local, getGrossTotal( lugar ), conexao ) );
        //venda_local.setHashCod(MetodosUtil.criptografia_hash(prox_doc));
        venda_local.setTotalPorExtenso( MetodosUtil.iniciais_extenso( DOC_FACTURA_RECIBO_FR, documentoDao ) + MetodosUtil.valorPorExtenso( venda_local.getTotalVenda().doubleValue(), "Kwanza" ) );
        System.out.println( "STATUS:hash cod processado." );
        venda_local.setAssinatura( MetodosUtil.assinatura_doc( venda_local.getHashCod() ) );
//        venda_local.setRefDataFact( CfMethods.fullDateToText( venda_local.getDataVenda() ) );

        //System.out.println( "STATUS:documento assinado com sucesso." );
        venda_local.setFkCambio( cambioDao.findCambio( ID_CAMBIO_NACIONAL ) );


        /*status documento*/
        venda_local.setStatusEliminado( "false" );
        venda_local.setPerformance( "false" );
        venda_local.setCredito( "false" );

        Integer last_venda = 0;
        try
        {
//            vendaDao.create ( venda_local );
            last_venda = VendaDao.criarVendaComProcedu( venda_local, conexao );
            System.out.println( "STATUS:factura criada com sucesso." );
            //salvarItemvenda();
//            MetodosUtil.adicionar_saldo_banco( venda_local.getTotalVenda(), venda_local.getIdBanco().getIdBanco(), conexao );

            System.out.println( "STATUS:itens adicionado na facrtura com sucesso." );
        }
        catch ( Exception e )
        {
            System.err.println( "STATUS: falha ao actualizar a factura" );
            e.printStackTrace();
            util.ui.Mensagem.showMessageDialog( null, "Falha ao Processar a Factura", "FALHA", JOptionPane.ERROR_MESSAGE );
        }
//        return vendaDao.findTbVenda( last_venda );
        return new TbVenda( last_venda );

    }

    private static String getNomeCliente()
    {
        return cmbCliente.getSelectedItem().toString();
    }

    private static String getClienteNif()
    {
        try
        {
            return clienteDao.findTbCliente( getIdCliente() ).getNif();
        }
        catch ( Exception e )
        {
            return "";
        }
    }

    public static void salvarItemvenda( TbVenda venda )
    {

        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        boolean efectuada = true;
        int idProduto = 0;
        double qtd = 0d;
        String lugar = "1";
        TbItemVenda itemVenda = null;
        TbProduto produto;
        TbStock stock_local;
        double sub_total_iliquido = 0, preco_unitario = 0d, taxa = 0d, desconto = 0d, valor_iva = 0d;

        for ( int i = 0; i < jTable1.getRowCount(); i++ )
        {
            try
            {

                itemVenda = new TbItemVenda();

                lugar = modelo.getValueAt( i, 1 ).toString();
                idProduto = produtoDao.getProdutoByDescricao( modelo.getValueAt( i, 2 ).toString() ).getCodigo();
                qtd = Double.parseDouble( modelo.getValueAt( i, 3 ).toString() );
                preco_unitario = precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( idProduto, qtd ) ).getPrecoVenda().doubleValue();
                sub_total_iliquido = FinanceUtils.getValorComIVA( qtd, taxa, preco_unitario, desconto );
                taxa = MetodosUtil.getTaxaPercantagem( idProduto );

                itemVenda.setCodigoProduto( produtoDao.findTbProduto( idProduto ) );
                itemVenda.setCodigoVenda( venda );
                itemVenda.setQuantidade( qtd );
                itemVenda.setDesconto( desconto );
                itemVenda.setValorIva( taxa );
                itemVenda.setMotivoIsensao( MetodosUtil.getMotivoIsensao( idProduto ) );
                itemVenda.setCodigoIsensao( MetodosUtil.getCodigoRegime( idProduto ) );
                itemVenda.setTotal( new BigDecimal( sub_total_iliquido ) );
                itemVenda.setFkPreco( precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( itemVenda.getCodigoProduto().getCodigo(), itemVenda.getQuantidade() ) ) );
                itemVenda.setValorRetencao( 0d );
                itemVenda.setDataServico( new Date() );
                /*setando a mesa e lugar para cunprir a formalidade só aplica-se somente para resstauração*/
                itemVenda.setFkLugares( lugarDao.findTbLugares( lugarDao.getIdByDescricao( lugar ) ) );
                itemVenda.setFkMesas( mesasDao.getMesasByDescricao( mesa ) );

                //cria o item venda
//                itemVendaDao.create ( itemVenda );
                itemVendaDao.criarComProcedimentos( itemVenda, conexao );
//                stock_local = stockDao.get_stock_by_id_produto_and_id_armazem( idProduto, id_armazem );
                stock_local = stockDao.get_stock_by_id_produto_and_id_armazem( itemVenda.getCodigoProduto().getCodigo(), id_armzem );

//                if ( stock_local.getCodigo() != 0 && itemVenda.getCodigoProduto().getStocavel().equals( "true" ) )
//                {
//                    System.out.println( "chamei o actualizar quantidade" );
//                    MetodosUtil.subtrai_quantidade( idProduto, qtd, id_armazem, conexao );
//                }
                if ( !Objects.isNull( stock_local ) )
                {
                    if ( getIdDocumento() == DOC_FACTURA_RECIBO_FR || getIdDocumento() == DOC_FACTURA_FT )
                    {
                        System.out.println( "passei quando é FR ou FT" );
                        //so retirar caso existir mesmo no armazém em questão.
                        if ( stock_local.getCodigo() != 0 && itemVenda.getCodigoProduto().getStocavel().equals( "true" ) )
                        {
                            actualizar_quantidade( itemVenda.getCodigoProduto().getCodigo(), itemVenda.getQuantidade() );
                        }
                    }

                }

            }
            catch ( Exception e )
            {
                e.printStackTrace();
                efectuada = false;
                util.ui.Mensagem.showMessageDialog( null, "Falha ao registrar o produto: " + itemVenda.getCodigoProduto().getCodigo() + " na Factura" );
                break;
            }
        }

        if ( efectuada )
        {
//          registrar_forma_pagamento( last_cod );
//          act actualizar_cod_doc ( venda.getDataVenda () );
            util.ui.Mensagem.showMessageDialog( null, "Factura efectuada com sucesso!.." );

//            alterar_status_pedido_all_lugar();
            TbPedido pedido = pedidoDao.findTbPedido( pedidoDao.getLastPedidoByDefignacaoMesaFALSE( mesa ) );
            PedidoDao.eliminarPedido( pedido, conexao ); // Elimina o pedido

//            try
//            {
//                pedido.setStatusPedido( true );
//                pedidoDao.edit( pedido );
//                
//                //eliminar o pedido
//            }
//            catch ( Exception e )
//            {
//            }
//            dispose();
            //Chama a factura e imprime directamente para a imprissora que estiver definida no sistema operativo
//            ListaVenda listaVenda = new ListaVenda ( venda.getCodigo (), false, true );
//            ListaVenda listaVenda1 = new ListaVenda(venda.getCodigo(), false, true);
            System.err.println( "Codigo Venda: " + venda.getCodigo() );
            System.err.println( "Venda: " + venda.getCodFact() );

            int numeroVias = 1;
            for ( int i = 1; i <= numeroVias; i++ )
            {

                switch ( i )
                {
                    case 1:
                        ListaVenda listaVenda1 = new ListaVenda( venda.getCodigo(), abreviacao, false, true, "Duplicado" );
                        break;
                    case 2:
                        ListaVenda listaVenda2 = new ListaVenda( venda.getCodigo(), abreviacao, false, true, "Original" );
                        break;
                    case 3:
                        ListaVenda listaVenda3 = new ListaVenda( venda.getCodigo(), abreviacao, false, true, "Triplicado" );
                        break;
                }

            }
//            ListaVenda listaVenda = new ListaVenda( venda.getCodigo(), false, true );
//            ListaVenda listaVenda1 = new ListaVenda( venda.getCodigo(), false, true );
//            ListaVenda listaVenda = new ListaVenda ( venda.getCodigo(), false, true, "Original" );
//            ListaVenda listaVenda1 = new ListaVenda ( venda.getCodigo(), false, true, "Duplicado" );

            PrincipalPedidosVisao.mesas_livres( getLabelMesaByMesa() );
            PrincipalPedidosVisao.pintar_mesas( getLabelMesaByMesa(), mesa );
//            util.ui.Mensagem.showMessageDialog( null, "Factura Convertida com sucesso!.." );

        }

    }

    public static void actualizar_quantidade( int cod, double quantidade )
    {

        System.err.println( "Entrei no actualizar quantidade" );
        String sql = "UPDATE tb_stock SET quantidade_existente =  " + ( getQuantidadeProduto( cod ) - quantidade ) + " WHERE cod_produto_codigo = " + cod + " AND  cod_armazem = " + id_armzem;
        System.out.println( "Quantidade   : " + quantidade );
        conexao.executeUpdate( sql );

    }

//    public static double getValor_entregue()
//    {
//        return FormaPagamentoVisao.get_total_valor().doubleValue();
//    }
//
////    public static double getTroco()
////    {
////        return 0d;
////    }
//    public static double getTroco()
//    {
//        return CfMethods.parseMoedaFormatada( FormaPagamentoVisao.lb_troco.getText() );
//    }
    public static double getValor_entregue()
    {
        return 0d;
    }

//    public static double getTroco()
//    {
//        return 0d;
//    }
    public static double getTroco()
    {

        try
        {
            return CfMethods.parseMoedaFormatada( FormaPagamentoVisao.lb_troco.getText() );
        }
        catch ( Exception e )
        {
        }

        return 0d;

    }

    public static double getTrocoLugar()
    {

        try
        {
            return CfMethods.parseMoedaFormatada( FormaPagamentoLugarVisao.lb_troco.getText() );
        }
        catch ( Exception e )
        {
        }

        return 0d;

    }

    private boolean actualizar_vasilhame( TbVasilhame vasilhame, Double qtd )
    {

        double qtd_actualizada = vasilhame.getQtdExistente() + qtd;
        vasilhame.setQtdExistente( qtd_actualizada );
        try
        {
            vasilhameDao.edit( vasilhame );
            return true;
        }
        catch ( Exception e )
        {
            return false;
        }

    }

    public static void setTotalGeral()
    {
        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        double total_geral = 0;
        for ( int i = 0; i <= modelo.getRowCount() - 1; i++ )
        {
            total_geral += Double.parseDouble( modelo.getValueAt( i, 4 ).toString() );
        }
        txtTotalApagar.setText( CfMethods.formatarComoMoeda( total_geral ) );
    }

    public boolean campos_invalido_imprimir()
    {

        if ( getValor_entregue() < Double.parseDouble( txtTotalApagar.getText() ) )
        {
            util.ui.Mensagem.showMessageDialog( null, "O valor entregue tem quer ser maior ou igual ao Total a Pagar", "AVISO", JOptionPane.WARNING_MESSAGE );
//            txtValorEntregue.requestFocus();
            return true;
        }
        return false;
    }

//    public static boolean registrar_forma_pagamento( int id_venda )
//    {
//
//        DefaultTableModel modelo = ( DefaultTableModel ) FormaPagamentoVisao.tabela_forma_pagamento.getModel();
//
//        FormaPagamentoItem formaPagamentoItem;
//        for ( int i = 0; i < modelo.getRowCount(); i++ )
//        {
//            formaPagamentoItem = new FormaPagamentoItem();
//            Integer id_banco = Integer.parseInt( modelo.getValueAt( i, 0 ).toString() );
//            String referencia = ( modelo.getValueAt( i, 2 ) != null ) ? modelo.getValueAt( i, 2 ).toString() : "n/a";
//            String valor = ( modelo.getValueAt( i, 3 ) != null ) ? modelo.getValueAt( i, 3 ).toString() : "0";
//
//            formaPagamentoItem.setValor( new BigDecimal( valor ) );
//            formaPagamentoItem.setReferencia( referencia );
//            formaPagamentoItem.setFkFormaPagamento( new FormaPagamento( id_banco ) );
//            formaPagamentoItem.setFkVenda( new TbVenda( id_venda ) );
//
//            try
//            {
//                if ( !valor.equals( "0" ) )
//                {
//                    FormaPagamentoItemDao.insert( formaPagamentoItem, conexao );
//                }
//            }
//            catch ( Exception e )
//            {
//                return false;
//            }
//
//        }
//
//        return true;
//
//    }
    public static boolean registrar_forma_pagamento( int id_venda )
    {

        DefaultTableModel modelo = ( DefaultTableModel ) FormaPagamentoVisao.tabela_forma_pagamento.getModel();

        FormaPagamentoItem formaPagamentoItem;

        for ( int i = 0; i < modelo.getRowCount(); i++ )
        {

            formaPagamentoItem = new FormaPagamentoItem();
            Integer id_forma_pagamento = Integer.parseInt( modelo.getValueAt( i, 0 ).toString() );
            String referencia = ( modelo.getValueAt( i, 2 ) != null ) ? modelo.getValueAt( i, 2 ).toString() : "n/a";
            String valor = ( modelo.getValueAt( i, 3 ) != null ) ? modelo.getValueAt( i, 3 ).toString() : "0";

            formaPagamentoItem.setValor( new BigDecimal( valor ) );
            formaPagamentoItem.setReferencia( referencia );
            formaPagamentoItem.setFkVenda( new TbVenda( id_venda ) );
            formaPagamentoItem.setFkFormaPagamento( new FormaPagamento( id_forma_pagamento ) );

            try
            {

                if ( !valor.equals( "0" ) )
                {
                    FormaPagamentoItemDao.insert( formaPagamentoItem, conexao );
                }

            }
            catch ( Exception e )
            {
                return false;
            }
        }

        return true;
    }

    public static boolean registrar_forma_pagamento_lugar( int id_venda, int lugar )
    {

        DefaultTableModel modelo = ( DefaultTableModel ) FormaPagamentoLugarVisao.tabela_forma_pagamento.getModel();

        FormaPagamentoItem formaPagamentoItem;

        for ( int i = 0; i < modelo.getRowCount(); i++ )
        {

            formaPagamentoItem = new FormaPagamentoItem();
            Integer id_forma_pagamento = Integer.parseInt( modelo.getValueAt( i, 0 ).toString() );
            String referencia = ( modelo.getValueAt( i, 2 ) != null ) ? modelo.getValueAt( i, 2 ).toString() : "n/a";
            String valor = ( modelo.getValueAt( i, 3 ) != null ) ? modelo.getValueAt( i, 3 ).toString() : "0";

            formaPagamentoItem.setValor( new BigDecimal( valor ) );
            formaPagamentoItem.setReferencia( referencia );
            formaPagamentoItem.setFkVenda( new TbVenda( id_venda ) );
            formaPagamentoItem.setFkFormaPagamento( new FormaPagamento( id_forma_pagamento ) );

            try
            {

                if ( !valor.equals( "0" ) )
                {
                    FormaPagamentoItemDao.insert( formaPagamentoItem, conexao );
                }

            }
            catch ( Exception e )
            {
                return false;
            }
        }

        return true;
    }

    public static void setTotalPagar()
    {

        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        double total_pagar = 0;
        for ( int i = 0; i < modelo.getRowCount(); i++ )
        {
            total_pagar += CfMethods.parseMoedaFormatada( modelo.getValueAt( i, 4 ).toString() );
        }
        txtTotalApagar.setText( CfMethods.formatarComoMoeda( total_pagar ) );

    }

    public void setTotalPagarByLugar( int lugar )
    {

        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();

        double total_pagar = 0;

        for ( int i = 0; i < modelo.getRowCount(); i++ )
        {

            if ( lugarDao.getIdByDescricao( jTable1.getModel().getValueAt( i, 1 ).toString() ) == lugar )
            {
                total_pagar += Double.parseDouble( String.valueOf( modelo.getValueAt( i, 4 ) ) );
            }

        }

        txtTotalApagar.setText( String.valueOf( total_pagar ) );
//        txtValorEntregue.setText( txtTotalApagar.getText() );
        valor_por_extenco();

    }

//    last_venda
//    private void procedimento_converter_factura()
//    {
//
//        if ( !campos_invalido_imprimir() )
//        {
//            TbVenda salvar_venda = salvar_venda();
//
//            if ( salvar_venda != null )
//            {
//                salvarItemvenda( salvar_venda );
//                remover_dados_tabela();
//            }
//            else
//            {
//                System.err.println( "  erro ao salvar venda!!!" );
//            }
//        }
//
//    }
//    public void setTotalPagar()
//    {
//
//        DefaultTableModel modelo = (DefaultTableModel) jTable1.getModel();
//        double total_pagar = 0;
//        for ( int i = 0; i < modelo.getRowCount(); i++ )
//        {
////            total_pagar += Double.parseDouble( String.valueOf( modelo.getValueAt( i, 4 ) ) );
//            total_pagar += CfMethods.parseMoedaFormatada( modelo.getValueAt( i, 4 ).toString() );
//        }
////        txtTotalApagar.setText( String.valueOf( total_pagar ) );
//            txtTotalApagar.setText( CfMethods.formatarComoMoeda( total_pagar ) );
//        try
//        {
//            calcularTroco();
//
//        }
//        catch ( Exception e )
//        {
//        }
//
//    }
//z
//    public void setTotalPagar()
//    {
//
//        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
//        double total_pagar = 0;
//        for ( int i = 0; i < modelo.getRowCount(); i++ )
//        {
//            total_pagar += Double.parseDouble( String.valueOf( modelo.getValueAt( i, 4 ) ) );
//        }
//        txtTotalApagar.setText( String.valueOf( total_pagar ) );
//        try
//        {
//            getTroco();
//
//        }
//        catch ( Exception e )
//        {
//        }
//
//    }
    //----------- evento do teclado ---------------------------------------
    class TratarEventoValorEntregue implements KeyListener
    {

        String prefixo = "";
        int codigo = 0, codigo_categoria = 0, quatidade_produto = 0;

        public void keyPressed( KeyEvent evt )
        {

            if ( evt.getKeyCode() == KeyEvent.VK_ENTER )
            {

                try
                {

                }
                catch ( Exception ex )
                {
                    Logger.getLogger( VendaUsuarioVisao.class.getName() ).log( Level.SEVERE, null, ex );
                }

            }
        }

        public void keyReleased( KeyEvent evt )
        {
        }

        public void keyTyped( KeyEvent evt )
        {
        }
    }

    private static void valor_por_extenco()
    {
        //lbValorPorExtenco.setText(    "São: "   +  MetodosUtil .valorPorExtenso(     Double.parseDouble(   txtTotalApagar.getText() )   ) );
    }

    private static void remover_dados_tabela()
    {
        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        modelo.setRowCount( 0 );
    }

    public static boolean isStocavel( String status )
    {
        try
        {
            if ( status.equals( "true" ) )
            {
                return true;
            }
            else
            {
                return false;
            }
        }
        catch ( Exception e )
        {
            return true;
        }

    }

    private void procedimento_processar_factura()
    {
        if ( verifica_ano_documento_igual_economico() )
        {

            if ( data_documento_superior_ou_igual_ao_ultimo_doc() )
            {

                int opcao = util.ui.Mensagem.showConfirmDialog( null, "Por Favor\nDeseja Pagar a Mesa Completa?" );

                if ( opcao == JOptionPane.YES_OPTION ) //Mostra A Factura Geral de Todos lugares na Mesa
                {
                    procedimento_converter_factura();
                }
                else if ( opcao == JOptionPane.NO_OPTION )
                {

                    try
                    {

                        int lugar = Integer.parseInt( JOptionPane.showInputDialog( null, "Por Favor\nQual lugar Deseja Pagar?" ) );

                        if ( exite_pedido_lugar( lugar ) )
                        {
                            //if (verificar_disponiblidade(opcao) )
                            setTotalPagarByLugar( lugar );
                            TbVenda salvar_venda = salvar_venda( lugar );

                            if ( salvar_venda != null )
                            {
                                salvarItemvendaLugar( lugar );
                                actualizar_lugar( lugar );
                            }
                            else
                            {
                                System.err.println( "  erro ao salvar venda!!!" );
                            }
                        }
                        else
                        {
                            util.ui.Mensagem.showMessageDialog( null, "Não existe pedido neste lugar" );
                        }

                    }
                    catch ( Exception e )
                    {
                        e.printStackTrace();
                        util.ui.Mensagem.showMessageDialog( null, "Erro: tem que ser um número." );
                    }

                }
                else
                {
                    util.ui.Mensagem.showMessageDialog( null, "Operação cancelada" );
                }

            }
            else
            {
                util.ui.Mensagem.showMessageDialog( null, "O documento não pode ser processado porque possui uma data inferior ao úlimo documento efectuado", "AVISO", JOptionPane.WARNING_MESSAGE );
            }

        }
        else
        {
            util.ui.Mensagem.showMessageDialog( null, "A data do documento a ser emitido deve estar no intervalo do ano economico", "Aviso", JOptionPane.WARNING_MESSAGE );
        }

    }

    private void procedimento_processar_pedidos()
    {

        int opcao = util.ui.Mensagem.showConfirmDialog( null, "Por Favor\nDeseja ver a Conta da Mesa Completa?" );
        //Mostra Pedidos Gerais ou seja Pedidos de todos lugares de uma Mesa
        if ( opcao == JOptionPane.YES_OPTION )
        {
            imprimirPedidos();
        }
        else if ( opcao == JOptionPane.NO_OPTION )
        {

            try
            {

                opcao = Integer.parseInt( JOptionPane.showInputDialog( null, "Por Favor\nQual lugar Deseja ver a Conta?" ) );
                if ( exite_pedido_lugar( opcao ) )
                {
                    //Mostra Pedidos Por TbLugares ou seja TbPedido de um lugar na Mesa
                    imprimirPedidosPorLugar( opcao );
                }
                else
                {
                    util.ui.Mensagem.showMessageDialog( null, "Não existe pedido neste lugar!", "AVISO", JOptionPane.WARNING_MESSAGE );
                }

            }
            catch ( Exception e )
            {
                e.printStackTrace();
                util.ui.Mensagem.showMessageDialog( null, "Erro: tem que ser um número." );
            }

        }
        else
        {
            util.ui.Mensagem.showMessageDialog( null, "Operação cancelada" );
        }

    }

    //Lugar
    public static void salvarItemvendaLugar( int lugar )
    {
        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();

        int cod_venda = vendaDao.getLastVenda();
        int cod_mesa = mesasDao.getIdByDescricao( mesa );
        boolean efectuada = true;
        TbVenda venda_local = vendaDao.findTbVenda( cod_venda );
        TbItemVenda itemVenda = null;
        TbProduto produto;
        TbStock stock_local;
        double total = 0;
        int valor_lugar_tabela = 0;

        for ( int i = 0; i < jTable1.getRowCount(); i++ )
        {
            try
            {
                valor_lugar_tabela = getLugarSelecionado( i );
                if ( valor_lugar_tabela == lugar )
                {

                    itemVenda = new TbItemVenda();

                    int idProduto = produtoDao.getProdutoByDescricao( modelo.getValueAt( i, 2 ).toString() ).getCodigo();
                    double qtd = Double.parseDouble( modelo.getValueAt( i, 3 ).toString() );
                    double preco_unitario = precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( idProduto, qtd ) ).getPrecoVenda().doubleValue();
                    double taxa = MetodosUtil.getTaxaPercantagem( idProduto );
                    double desconto = 0d;
                    double sub_total_iliquido = FinanceUtils.getValorComIVA( qtd, taxa, preco_unitario, desconto );

                    itemVenda.setCodigoProduto( produtoDao.findTbProduto( idProduto ) );
                    itemVenda.setCodigoVenda( venda_local );
                    itemVenda.setQuantidade( qtd );
                    itemVenda.setDesconto( desconto );
                    itemVenda.setValorIva( taxa );
                    itemVenda.setValorRetencao( 0d );
                    itemVenda.setDataServico( new Date() );
                    itemVenda.setMotivoIsensao( MetodosUtil.getMotivoIsensao( idProduto ) );
                    itemVenda.setCodigoIsensao( MetodosUtil.getCodigoRegime( idProduto ) );
                    itemVenda.setTotal( new BigDecimal( sub_total_iliquido ) );
                    itemVenda.setFkPreco( precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( itemVenda.getCodigoProduto().getCodigo(), itemVenda.getQuantidade() ) ) );

                    /*setando a mesa e lugar para cunprir a formalidade só aplica-se somente para resstauração*/
                    itemVenda.setFkLugares( lugarDao.findTbLugares( lugar ) );
                    itemVenda.setFkMesas( mesasDao.getMesasByDescricao( mesa ) );

                    //cria o item venda
//                    itemVendaDao.create ( itemVenda );
                    itemVendaDao.criarComProcedimentos( itemVenda, conexao );
                    stock_local = stockDao.get_stock_by_id_produto_and_id_armazem( idProduto, id_armzem );

                    if ( stock_local.getCodigo() != 0 && itemVenda.getCodigoProduto().getStocavel().equals( "true" ) )
                    {
                        System.out.println( "chamei o actualizar quantidade" );
                        MetodosUtil.subtrai_quantidade( idProduto, qtd, id_armzem, conexao );
                    }
                }

            }
            catch ( Exception e )
            {
                e.printStackTrace();
                efectuada = false;
                util.ui.Mensagem.showMessageDialog( null, "Falha ao registrar o produto: " + itemVenda.getCodigoProduto().getCodigo() + " na Factura" );
                break;
            }
        }

        if ( efectuada )
        {
//          act actualizar_cod_doc ( venda_local.getDataVenda () );
            alterar_status_pedido_lugar( lugar );
            util.ui.Mensagem.showMessageDialog( null, "Factura Convertida com sucesso!.." );
            actualizar_lugar( lugar );

//            ListaVenda1 original = new ListaVenda1( last_cod, this.abreviacao, false, ck_simplificada.isSelected(), "Original", motivos_isentos )
            ListaVenda listaVenda1 = new ListaVenda( cod_venda, abreviacao, false, true, "Duplicado" );
            ListaVenda listaVenda2 = new ListaVenda( cod_venda, abreviacao, false, true, "Original" );

//            ListaVenda listaVenda = new ListaVenda(cod_venda, cod_mesa, lugar, false, true, "Original");
//            ListaVenda listaVenda1 = new ListaVenda(cod_venda, cod_mesa, lugar, false, true, "Duplicado");
            //ListaVenda listaVenda1 = new ListaVenda(cod_venda, cod_mesa, lugar, false, true);
        }

    }

    public static double getTotal_por_lugar( int lugar )
    {

        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        double total_local = 0d;
        for ( int i = 0; i < jTable1.getRowCount(); i++ )
        {

            int lugar_local = Integer.parseInt( modelo.getValueAt( i, 1 ).toString() );
            if ( lugar_local == lugar )
            {

                total_local += Double.parseDouble( modelo.getValueAt( i, 4 ).toString() );
            }

        }

        return total_local;
    }

//        public static void dispose() {
//        doDispose();
//    }
    public static void alterar_status_pedido_lugar( int lugar )
    {

        int cod_pedido = pedidoDao.getLastPedidoByDefignacaoMesaFALSE( mesa );
        List<TbItemPedidos> list = itemPedidosDao.buscaTodosItemPedidos( cod_pedido, lugar );

        for ( int i = 0; i < list.size(); i++ )
        {

            TbItemPedidos itemPedidos = list.get( i );
            itemPedidos.setStatusConvertido( true );

            try
            {
                itemPedidosDao.edit( itemPedidos );
                System.out.println( "1:linha do pedido convertido" );
            }
            catch ( Exception e )
            {
                System.out.println( "0:falha ao actualizar a linha do pedido" );
                e.printStackTrace();
            }

        }

    }

    private static void alterar_status_pedido_all_lugar()
    {

        int cod_pedido = pedidoDao.getLastPedidoByDefignacaoMesaFALSE( mesa );
        List<TbItemPedidos> list = itemPedidosDao.buscaTodosItemPedidos( cod_pedido );
        for ( int i = 0; i < list.size(); i++ )
        {

            TbItemPedidos itemPedidos = list.get( i );
            itemPedidos.setStatusConvertido( true );

            try
            {
                itemPedidosDao.edit( itemPedidos );
            }
            catch ( Exception e )
            {
            }
        }
    }

    public static boolean exite_pedido_lugar( int lugar )
    {

        boolean efectuada = false;
        for ( int i = 0; i < jTable1.getRowCount(); i++ )
        {
            if ( lugarDao.getIdByDescricao( jTable1.getModel().getValueAt( i, 1 ).toString() ) == lugar )
            {
                efectuada = true;
                break;
            }
        }
        return efectuada;
    }

//    public void setTotalPagarByLugar( int lugar )
//    {
//
//        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
//
//        double total_pagar = 0;
//
//        for ( int i = 0; i < modelo.getRowCount(); i++ )
//        {
//
//            if ( lugarDao.getIdByDescricao( jTable1.getModel().getValueAt( i, 1 ).toString() ) == lugar )
//            {
//                total_pagar += Double.parseDouble( String.valueOf( modelo.getValueAt( i, 4 ) ) );
//            }
//
//        }
//
//        txtTotalApagar.setText( String.valueOf( total_pagar ) );
////        txtValorEntregue.setText( txtTotalApagar.getText() );
//        valor_por_extenco();
//
//        try
//        {
//
//            getTroco();
//
//        }
//        catch ( Exception e )
//        {
//            //e.printStackTrace();
//        }
//
//    }
    private void actualizar_campo( int qtd )
    {

        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        TbItemPedidos itemPedidos = itemPedidosDao.findTbItemPedidos( Integer.parseInt( jTable1.getValueAt( this.linha_actual, 0 ).toString() ) );
        itemPedidos.setQtd( qtd );

        try
        {
            itemPedidosDao.edit( itemPedidos );
            actualizar();
        }
        catch ( Exception e )
        {
        }

    }

    private void adicionar_butons()
    {

    }

    private void adicionar_esquerdo_botao()
    {

        List<TbTipoProduto> lista_categoria = tipoProdutoDao.getAll();
        this.TAMANHO_ESQUERDO = lista_categoria.size();

        this.gl = new GridLayout( TAMANHO_ESQUERDO, 1 );
        painel_esquerdo.setLayout( gl );

        for ( int i = 0; i < TAMANHO_ESQUERDO; i++ )
        {

            JButton jButton = new JButton( lista_categoria.get( i ).getDesignacao() );
            jButton.addActionListener( new ButtonHandler1() );
            botoes_categorias.add( jButton );
            painel_esquerdo.add( jButton );

        }

    }

    private void adicionar_centro_botao( int idTipoPorduto )
    {
        try
        {
            TbTipoProduto tipoProduto = tipoProdutoDao.findTbTipoProduto( idTipoPorduto );

            List<TbProduto> lista_prdutos = ( tipoProduto.getFkFamilia().getPkFamilia() != DVML.COD_SERVICO ) ? stockDao.get_all_produtos_and_id_armazem( idTipoPorduto, id_armzem ) : produtoDao.getServicosByTipos( idTipoPorduto );
//        List<TbProduto> lista_servicos = produtoDao.getServicosByTipos(idTipoPorduto);
            //construir_painel_central();

            painel_central.removeAll();
            jScrollPane3.setViewportView( painel_central );
            // jScrollPane3.removeAll();

            botoes_produtos.clear();

//            if ( isStocavel( produtoDao.findTbProduto( getCodigoProduto() ).getStocavel() ) )
//            {
            if ( !Objects.isNull( lista_prdutos ) )
            {
                boolean adcionar_imagem = true;
                this.TAMANHO_CENTRO = lista_prdutos.size();
                painel_central.setLayout( new java.awt.GridLayout( 5, 2 ) );
                jScrollPane3.setViewportView( painel_central );
                double preco = 0;
                TbPreco preco_object;
                for ( int i = 0; i < this.TAMANHO_CENTRO; i++ )
                {

//                preco_object = precoDao.getLastPrecoByIdProduto( lista_stock.get( i ).getCodProdutoCodigo().getCodigo() );
                    preco_object = precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( lista_prdutos.get( i ).getCodigo() ) );
                    preco = ( preco_object != null ? preco_object.getPrecoVenda().doubleValue() : 0.0 );

                    try
                    {
                        adcionar_imagem = true;
                        imageIcon = new ImageIcon( lista_prdutos.get( i ).getPhoto() );
                        imageIcon.setImage( imageIcon.getImage().getScaledInstance( 112, 109, 100 ) );
                    }
                    catch ( Exception e )
                    {
                        adcionar_imagem = false;
                        e.printStackTrace();
                    }

                    JButton jButton = new JButton( lista_prdutos.get( i ).getDesignacao()
                            + "-" + String.valueOf( preco )
                            + "AKz"
                    );
                    botoes_produtos.add( jButton );

                    if ( adcionar_imagem )
                    {
                        try
                        {
                            jButton.setIcon( imageIcon );
                        }
                        catch ( Exception e )
                        {
                            e.printStackTrace();
                            jButton.setIcon( null );
                        }
                    }

                    jButton.addActionListener( new ButtonHandler() );
                    painel_central.add( jButton );

                }

            }

//            }
        }
        catch ( Exception e )
        {
            e.printStackTrace();
            painel_central.removeAll();
            botoes_produtos.clear();

        }

    }

//    private void adicionar_centro_botao( int idTipoPorduto )
//    {
//        try
//        {
//
//            List<TbStock> lista_stock = stockDao.get_all_stock_by_id_tipo_produto_and_id_armazem( idTipoPorduto, id_armzem );
////        List<TbProduto> lista_servicos = produtoDao.getServicosByTipos(idTipoPorduto);
//            //construir_painel_central();
//
//            painel_central.removeAll();
//            jScrollPane3.setViewportView( painel_central );
//            // jScrollPane3.removeAll();
//
//            botoes_produtos.clear();
//
////            if ( isStocavel( produtoDao.findTbProduto( getCodigoProduto() ).getStocavel() ) )
////            {
//
//                boolean adcionar_imagem = true;
//                this.TAMANHO_CENTRO = lista_stock.size();
//                painel_central.setLayout( new java.awt.GridLayout( 5, 2 ) );
//                jScrollPane3.setViewportView( painel_central );
//                double preco = 0;
//                TbPreco preco_object;
//                for ( int i = 0; i < this.TAMANHO_CENTRO; i++ )
//                {
//
////                preco_object = precoDao.getLastPrecoByIdProduto( lista_stock.get( i ).getCodProdutoCodigo().getCodigo() );
//                    preco_object = precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( lista_stock.get( i ).getCodProdutoCodigo().getCodigo() ) );
//                    preco = ( preco_object != null ? preco_object.getPrecoVenda().doubleValue() : 0.0 );
//
//                    try
//                    {
//                        adcionar_imagem = true;
//                        imageIcon = new ImageIcon( lista_stock.get( i ).getCodProdutoCodigo().getPhoto() );
//                        imageIcon.setImage( imageIcon.getImage().getScaledInstance( 112, 109, 100 ) );
//                    }
//                    catch ( Exception e )
//                    {
//                        adcionar_imagem = false;
//                        e.printStackTrace();
//                    }
//
//                    JButton jButton = new JButton( lista_stock.get( i ).getCodProdutoCodigo().getDesignacao()
//                            + "-" + String.valueOf( preco )
//                            + "AKz"
//                    );
//                    botoes_produtos.add( jButton );
//
//                    if ( adcionar_imagem )
//                    {
//                        try
//                        {
//                            jButton.setIcon( imageIcon );
//                        }
//                        catch ( Exception e )
//                        {
//                            e.printStackTrace();
//                            jButton.setIcon( null );
//                        }
//                    }
//
//                    jButton.addActionListener( new ButtonHandler() );
//                    painel_central.add( jButton );
//
//                }
//                
//                
//                
//
////            }
//            
//            
//            
//
//        }
//        catch ( Exception e )
//        {
//            e.printStackTrace();
//            painel_central.removeAll();
//            botoes_produtos.clear();
//
//        }
//
//    }
    public class ButtonHandler implements ActionListener
    {

        @Override
        public void actionPerformed( ActionEvent evento )
        {

            for ( int i = 0; i < TAMANHO_CENTRO; i++ )
            {

                if ( evento.getSource() == botoes_produtos.get( i ) )
                {

                    String designacao = botoes_produtos.get( i ).getText();

                    String[] parts = designacao.split( "-" );
                    designacao = parts[ 0 ];

                    if ( activo_um_lugar() )
                    {

                        if ( qtd_possivel( designacao ) )
                        {
                            try
                            {

                                procedimento_salvar_pedidos_iten_pedidos( designacao );
                                status_button_lugar( true );
                            }
                            catch ( Exception e )
                            {
                                util.ui.Mensagem.showMessageDialog( null, "Fallha ao adicionar o pedido", DVML.DVML_COMERCIAL, JOptionPane.ERROR_MESSAGE );
                                e.printStackTrace();
                            }
                        }
                        else
                        {
                            util.ui.Mensagem.showMessageDialog( null, "Nao existe quantidade no stock.", "Aviso", JOptionPane.WARNING_MESSAGE );
                        }

                    }

                }

            }

        }

        private boolean qtd_possivel( String designacao )
        {
//            TbDadosInstituicao dadosInstituicao = dadosInstituicaoDao.findTbDadosInstituicao( 1 );
            int idProduto = produtoDao.getIdByDescricao( designacao );
            TbProduto produto = produtoDao.findTbProduto( idProduto );

            if ( produto.getCodTipoProduto().getFkFamilia().getPkFamilia() == DVML.COD_SERVICO )
            {
                return true;
            }

            boolean isStocavel = produto.getStocavel().equals( "true" );

            if ( isStocavel )
            {
                double qtdExistentesNoutrosPedidos = ItemPedidosDao.getQtdItensByIdPedidoTradicional( idProduto, conexao );
                qtdExistentesNoutrosPedidos++;// Mais Um porque causa do novo pedido actual
                double qtdExistente = conexao.getQuantidade_Existente_Publico( idProduto, getCodigoArmazem() );

                return qtdExistente >= qtdExistentesNoutrosPedidos;

            }

            return true;

        }

    }

    public class ButtonHandler1 implements ActionListener
    {

        public void actionPerformed( ActionEvent evento )
        {

            for ( int i = 0; i < TAMANHO_ESQUERDO; i++ )
            {

                if ( evento.getSource() == botoes_categorias.get( i ) )
                {

                    System.out.println( "BOTOES :" + botoes_categorias.get( i ).getText() );

                    System.out.println( "ID : " + tipoProdutoDao.getCategoriaByDescricao( botoes_categorias.get( i ).getText() ).getCodigo() );

                    int cod_categoria = tipoProdutoDao.getCategoriaByDescricao( botoes_categorias.get( i ).getText() ).getCodigo();

                    adicionar_centro_botao( cod_categoria );
                    break;

                }

            }

        }

    }

    private void construir_painel_central()
    {
        painel_central.setLayout( new java.awt.GridLayout( 10, 1 ) );
        jScrollPane3.setViewportView( painel_central );
    }

    private void activar_button_lugar( boolean bt1, boolean bt2, boolean bt3, boolean bt4, boolean bt5, boolean bt6, boolean bt7, boolean bt8, boolean bt9, boolean bt10 )
    {

        status_button_lugar( true );
        btn_01.setEnabled( bt1 );
        btn_02.setEnabled( bt2 );
        btn_03.setEnabled( bt3 );
        btn_04.setEnabled( bt4 );
        btn_05.setEnabled( bt5 );
        btn_06.setEnabled( bt6 );
        btn_07.setEnabled( bt7 );
        btn_08.setEnabled( bt8 );
        btn_09.setEnabled( bt9 );
        btn_10.setEnabled( bt10 );

    }

    private void status_button_lugar( boolean status )
    {
        btn_01.setEnabled( status );
        btn_02.setEnabled( status );
        btn_03.setEnabled( status );
        btn_04.setEnabled( status );
        btn_05.setEnabled( status );
        btn_06.setEnabled( status );
        btn_07.setEnabled( status );
        btn_08.setEnabled( status );
        btn_09.setEnabled( status );
        btn_10.setEnabled( status );

    }

//    private void procedimento_eliminar_item_pedido()
//    {
//
//        if ( validar1() )
//        {
//            eliminar_item( jTable1 );
//            PrincipalPedidosVisao.mesas_livres( getLabelMesaByMesa() );
//            PrincipalPedidosVisao.pintar_mesas( getLabelMesaByMesa(), this.mesa );
//        }
//
//    }
    public void procedimento_eliminar_item_pedido()
    {
        linha_acutal = jTable1.getSelectedRow();
        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
//        int id_item_consumo_alojamento = Integer.parseInt( modelo.getValueAt( linha_acutal, 0 ).toString() );

        try
        {

            new SenhaMestreVisao( this, rootPaneCheckingEnabled, null ).setVisible( true );
//                if ( validar1() )
//                {
//                    eliminar_item( jTable1 );
//                    PrincipalPedidosVisao.mesas_livres( getLabelMesaByMesa() );
//                    PrincipalPedidosVisao.pintar_mesas( getLabelMesaByMesa(), mesa );
//                }

//                ItemAlojamentoConsumo item = itemAlojamentoDao.findItemAlojamentoConsumo( id_item_consumo_alojamento );
//                //chamar o
//                itemAlojamentoDao.destroy( id_item_consumo_alojamento );
//                if ( item.getFkProduto().getStocavel().equals( "true" ) )
//                {
//                    MetodosUtil.adiciona_quantidade( item.getFkProduto().getCodigo(), item.getQtd(), DVML.ARMAZEM_DEFAUTL, conexao );
//                }
//                adicionar_consumos_tabela();
//                util.ui.Mensagem.showMessageDialog( null, "Produto removido com sucesso!...", DVML.DVML_COMERCIAL, JOptionPane.INFORMATION_MESSAGE );
        }
        catch ( Exception e )
        {
        }

    }

    public static void procedimento_eliminar_item_pedido( String chave_mestre )
    {
        linha_acutal = jTable1.getSelectedRow();
        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
//        int id_item_consumo_alojamento = Integer.parseInt( modelo.getValueAt( linha_acutal, 0 ).toString() );

        if ( chave_mestre.equals( DVML.CHAVE_MESTRE ) )
        {
            try
            {
                if ( validar1() )
                {
                    eliminar_item( jTable1 );
                    PrincipalPedidosVisao.mesas_livres( getLabelMesaByMesa() );
                    PrincipalPedidosVisao.pintar_mesas( getLabelMesaByMesa(), mesa );
                }
//                ItemAlojamentoConsumo item = itemAlojamentoDao.findItemAlojamentoConsumo( id_item_consumo_alojamento );
//                //chamar o
//                itemAlojamentoDao.destroy( id_item_consumo_alojamento );

//                if ( item.getFkProduto().getStocavel().equals( "true" ) )
//                {
//                    MetodosUtil.adiciona_quantidade( item.getFkProduto().getCodigo(), item.getQtd(), DVML.ARMAZEM_DEFAUTL, conexao );
//                }
//                adicionar_consumos_tabela();
//                util.ui.Mensagem.showMessageDialog( null, "Produto removido com sucesso!...", DVML.DVML_COMERCIAL, JOptionPane.INFORMATION_MESSAGE );
            }
            catch ( Exception e )
            {
            }
        }
        else
        {
            util.ui.Mensagem.showMessageDialog( null, "Accesso negado." );
        }

    }

    private boolean activo_um_lugar()
    {

        if ( !btn_01.isEnabled() )
        {
            return true;
        }
        else if ( !btn_02.isEnabled() )
        {
            return true;
        }
        else if ( !btn_03.isEnabled() )
        {
            return true;
        }
        else if ( !btn_04.isEnabled() )
        {
            return true;
        }
        else if ( !btn_05.isEnabled() )
        {
            return true;
        }
        else if ( !btn_06.isEnabled() )
        {
            return true;
        }
        else if ( !btn_07.isEnabled() )
        {
            return true;
        }
        else if ( !btn_08.isEnabled() )
        {
            return true;
        }
        else if ( !btn_09.isEnabled() )
        {
            return true;
        }
        else if ( !btn_10.isEnabled() )
        {
            return true;
        }

        util.ui.Mensagem.showMessageDialog( rootPane, "Caro usuário seleccione pelo menos um lugar da " + mesa, DVML.DVML_COMERCIAL, JOptionPane.WARNING_MESSAGE );

        return false;

    }

    public static int getQuantidadeProduto( int cod_produto )
    {

        String sql = "SELECT quantidade_existente FROM  tb_stock WHERE  cod_produto_codigo = " + cod_produto + " AND cod_armazem = " + id_armzem;

        ResultSet rs = conexao.executeQuery( sql );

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
//    public int getQuantidadeProduto( int cod_produto )
//    {
//
////        String sql = "SELECT quantidade_existente FROM  tb_stock WHERE  cod_produto_codigo = "  +cod_produto +" AND cod_armazem = " +getCodigoArmazem(); 
//        String sql = "SELECT quantidade_existente FROM  tb_stock WHERE  cod_produto_codigo = " + cod_produto;
//
//        ResultSet rs = conexao.executeQuery( sql );
//
//        try
//        {
//            if ( rs.next() )
//            {
//                return rs.getInt( "quantidade_existente" );
//            }
//        }
//        catch ( SQLException ex )
//        {
//            ex.printStackTrace();
//            return 0;
//        }
//
//        return 0;
//    }

    public void actualizar_quantidade( int cod, int quantidade, int idArmazem )
    {
//        public  void actualizar_quantidade(int cod, int quantidade) {

        String sql = "UPDATE tb_stock SET quantidade_existente =  " + ( getQuantidadeProduto( cod ) - quantidade ) + " WHERE cod_produto_codigo = " + cod + " AND cod_armazem = " + idArmazem;
//        String sql = "UPDATE tb_stock SET quantidade_existente =  "  + ( getQuantidadeProduto(cod) - quantidade)     +" WHERE cod_produto_codigo = "   +cod;

        conexao.executeUpdate( sql );

    }

//    public static boolean possivel_quantidade( int codigo_produto )
//    {
//
//        System.err.println( conexao.getQuantidade_Existente_Publico( codigo_produto, 1 ) );
//        // TbStock stock =  stockDao.getStockByDescricao(codigo_produto, 1 );
//        System.err.println( "ID ARMAZEM : " + id_armzem );
//        double quant_possivel = 0d;
//        try
//        {
//            quant_possivel = ( conexao.getQuantidade_Existente_Publico( codigo_produto, getCodigoArmazem() ) - conexao.getQuantidade_minima_publico( codigo_produto, getCodigoArmazem() ) );
//        }
//        catch ( Exception e )
//        {
//            e.printStackTrace();
//        }
//
//        // int quant_possivel = stock.getQuantidadeExistente() -  stock.getQuantBaixa();
//        System.out.println( "Quantidade Possivel: " + quant_possivel );
//        System.out.println( "Quantidade Itens Pedidos: " + MetodosUtil.getQtdInItemPedidos( conexao, codigo_produto ) );
//        return quant_possivel >= ( 1 + MetodosUtil.getQtdInItemPedidos( conexao, codigo_produto ) );
//
//    }
    public static boolean estado_critico( int codigo_produto ) throws SQLException
    {
        TbStock stock = stockDao.getStockByDescricao( codigo_produto, id_armzem );
        double qtd_minima = stock.getQuantBaixa(),
                qtd_existente = stock.getQuantidadeExistente(),
                qtd_critica = stock.getQuantCritica();

        return qtd_minima < qtd_existente
                && qtd_existente <= qtd_critica;

    }

    //AQUI
//    private boolean verificar_disponiblidade ( int lugar )
//    {
//
//        int codigo_produto = 0, opcao = 0, diferenca = 0;
//
//        for ( int i = 0; i < jTable1.getRowCount (); i ++ )
//        {
//
//            if ( lugarDao.getIdByDescricao ( jTable1.getModel ().getValueAt ( i, 1 ).toString () ) == lugar )
//            {
//                codigo_produto = Integer.parseInt ( String.valueOf ( jTable1.getModel ().getValueAt ( i, 0 ) ) );
//
//                if (  ! possivel_quantidade ( getQtdPedidosTabela ( codigo_produto ) ) )
//                {
//
//                    diferenca = ( MetodosUtil.getQtdInItemPedidos ( conexao, codigo_produto ) - qtd_diferenca_existente_baixa ( codigo_produto ) );
//                    remover_item_all_pedidos_amais_tabela ( codigo_produto, diferenca );
//                    opcao = util.ui.Mensagem.showConfirmDialog( null, "De momento encontra-se apenas disponível a quantidade "
//                            + qtd_possivel_quantidade ( codigo_produto ) + " do produto " + produtoDao.findTbProduto ( codigo_produto ).getDesignacao () );
//                    return false;
//                }
//            }
//
//        }
//        return true;
//
//    }
    public int getQtdPedidosTabela( int cod_produto )
    {

        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        int soma = 0;
        int cod_produto_local = 0;

        for ( int i = 0; i < modelo.getRowCount(); i++ )
        {
            cod_produto_local = Integer.parseInt( modelo.getValueAt( i, 0 ).toString() );
            if ( cod_produto_local == cod_produto )
            {
                soma += Integer.parseInt( modelo.getValueAt( i, 3 ).toString() );
            }
        }

        return soma;

    }

    public void remover_item_all_pedidos_tabela( int cod_produto )
    {

        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        int soma = 0;
        int cod_produto_local = 0;

        for ( int i = 0; i < modelo.getRowCount(); i++ )
        {
            cod_produto_local = Integer.parseInt( modelo.getValueAt( i, 0 ).toString() );
            if ( cod_produto_local == cod_produto )
            {
                modelo.removeRow( i );
            }
        }

    }

    public double qtd_possivel_quantidade( int codigo_produto )
    {

        TbStock stock = stockDao.getStockByDescricao( codigo_produto, 1 );
        double quant_possivel = stock.getQuantidadeExistente() - stock.getQuantBaixa();

        return quant_possivel + ( 1 + MetodosUtil.getQtdInItemPedidos( conexao, codigo_produto ) );

    }

    public void remover_item_all_pedidos_amais_tabela( int cod_produto, int qtd )
    {

        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        int cont = 1;
        int cod_produto_local = 0;

        for ( int i = 0; i < modelo.getRowCount(); i++ )
        {
            cod_produto_local = Integer.parseInt( modelo.getValueAt( i, 0 ).toString() );
            if ( cod_produto_local == cod_produto && cont <= qtd )
            {
                modelo.removeRow( i );
                cont++;
            }
            else
            {
                break;
            }
        }

    }

    private double qtd_diferenca_existente_baixa( int codigo_produto )
    {
        TbStock stock = stockDao.getStockByDescricao( codigo_produto, 1 );
        return ( stock.getQuantidadeExistente() - stock.getQuantBaixa() );

    }

    private static JLabel getLabelMesaByMesa()
    {

        if ( mesa.equals( "MESA 1" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_01;
        }
        else if ( mesa.equals( "MESA 2" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_02;
        }
        else if ( mesa.equals( "MESA 3" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_03;
        }
        else if ( mesa.equals( "MESA 4" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_04;
        }
        else if ( mesa.equals( "MESA 5" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_05;
        }
        else if ( mesa.equals( "MESA 6" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_06;
        }
        else if ( mesa.equals( "MESA 7" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_07;
        }
        else if ( mesa.equals( "MESA 8" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_08;
        }
        else if ( mesa.equals( "MESA 9" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_09;
        }
        else if ( mesa.equals( "MESA 10" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_10;
        }
        else if ( mesa.equals( "MESA 11" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_11;
        }
        else if ( mesa.equals( "MESA 12" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_12;
        }
        else if ( mesa.equals( "MESA 13" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_13;
        }
        else if ( mesa.equals( "MESA 14" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_14;
        }
        else if ( mesa.equals( "MESA 15" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_15;
        }
        else if ( mesa.equals( "MESA 16" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_16;
        }
        else if ( mesa.equals( "MESA 17" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_17;
        }
        else if ( mesa.equals( "MESA 18" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_18;
        }
        else if ( mesa.equals( "MESA 19" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_19;
        }
        else if ( mesa.equals( "MESA 20" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_20;
        }
        else if ( mesa.equals( "MESA 21" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_21;
        }
        else if ( mesa.equals( "MESA 22" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_22;
        }
        else if ( mesa.equals( "MESA 23" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_23;
        }
        else if ( mesa.equals( "MESA 24" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_24;
        }
        else if ( mesa.equals( "MESA 25" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_25;
        }
        else if ( mesa.equals( "MESA 26" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_26;
        }
        else if ( mesa.equals( "MESA 27" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_27;
        }
        else if ( mesa.equals( "MESA 28" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_28;
        }
        else if ( mesa.equals( "MESA 29" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_29;
        }
        else if ( mesa.equals( "MESA 30" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_30;
        }
        else if ( mesa.equals( "MESA 31" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_31;
        }
        else if ( mesa.equals( "MESA 32" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_32;
        }
        else if ( mesa.equals( "MESA 33" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_33;
        }
        else if ( mesa.equals( "MESA 34" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_34;
        }
        else if ( mesa.equals( "MESA 35" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_35;
        }
        else if ( mesa.equals( "MESA 36" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_36;
        }
        else if ( mesa.equals( "MESA 37" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_37;
        }
        else if ( mesa.equals( "MESA 38" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_38;
        }
        else if ( mesa.equals( "MESA 39" ) )
        {
            return PrincipalPedidosVisao.lb_mesa_39;
        }
        else
        {
            return PrincipalPedidosVisao.lb_mesa_40;
        }

    }

    public static boolean validar1()
    {

        if ( jTable1.getModel().getRowCount() < 0 )
        {
            util.ui.Mensagem.showMessageDialog( null, "Atenção\nNão existe itens na tabela!" );
            return false;
        }
        return true;
    }

    private boolean validar_cliente()
    {
        if ( cmbCliente.getSelectedIndex() == 0 )
        {
            util.ui.Mensagem.showMessageDialog( null, "Atenção\nSeleccione a Entidade ou o Cliente!..." );
            return true;
        }
        else
        {
            return true;
        }

    }

//    private boolean validar_forma_pagamento()
//    {
//        if ( cmbFormaPagamento.getSelectedIndex() == 0 )
//        {
//            util.ui.Mensagem.showMessageDialog( null, "Atenção\nSeleccione a Forma de Pagamento!..." );
//            return true;
//        }
//        else
//        {
//            return true;
//        }
//
//    }
//    private Integer getIdBanco()
//    {
//        return bancoDao.getIdByDescricao( String.valueOf( cmbFormaPagamento.getSelectedItem() ) );
//    }
//    private void mostrar_proximo_codigo_documento ()
//    {
//        try
//        {
//            this.anoEconomico = anoEconomicoDao.getLastObject ();
//            this.documento = documentoDao.findDocumento ( DOC_FACTURA_RECIBO_FR );
//            this.doc_prox_cod = documento.getCodUltimoDoc () + 1;
//            prox_doc = documento.getAbreviacao ();
//            //FA Série / codigo
//            prox_doc += " " + this.anoEconomico.getSerie () + "/" + this.doc_prox_cod;
//            //lb_proximo_documento.setText( "PRÓXIMO DOC. :" + prox_doc );
//        }
//        catch ( Exception e )
//        {
//            e.printStackTrace ();
//            this.documento = null;
//            //lb_proximo_documento.setText( "" );
//        }
//    }
    private void mostrar_proximo_codigo_documento()
    {
        try
        {
            this.documento = documentoDao.findDocumento( getIdDocumento() );
            this.anoEconomico = anoEconomicoDao.findAnoEconomico( getIdAnoEconomico() );
            // this.doc_prox_cod = documento.getCodUltimoDoc() + 1;
            this.doc_prox_cod = vendaDao.getUltimaContagemByIdDocumentoAndAnoEconomico( getIdDocumento(), getIdAnoEconomico(), conexao ) + 1;
            prox_doc = documento.getAbreviacao();
            //FA Série / codigo
            prox_doc += " " + this.anoEconomico.getSerie() + "/" + this.doc_prox_cod;
            lb_proximo_documento.setText( "PRÓX.DOC. :" + prox_doc );
        }
        catch ( Exception e )
        {
            this.documento = null;
            lb_proximo_documento.setText( "" );
        }
    }

    public static int getIdDocumento()
    {
        try
        {
            return DVML.DOC_FACTURA_RECIBO_FR;
        }
        catch ( Exception e )
        {
            return 0;
        }
    }

    public int getIdAnoEconomico()
    {
        try
        {
            return anoEconomicoDao.getIdByDescricao( cmbAnoEconomico.getSelectedItem().toString() );
        }
        catch ( Exception e )
        {
            return 0;
        }
    }

    private static double getTotalIliquido()
    {
        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        int qtd = 0, idProduto = 0;
        double total_iliquido = 0, preco_unitario = 0;

        for ( int i = 0; i < modelo.getRowCount(); i++ )
        {
            idProduto = produtoDao.getProdutoByDescricao( modelo.getValueAt( i, 2 ).toString() ).getCodigo();
            qtd = Integer.parseInt( modelo.getValueAt( i, 3 ).toString() );
            preco_unitario = precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( idProduto, qtd ) ).getPrecoVenda().doubleValue();
            System.err.println( "PU: " + preco_unitario );
            System.err.println( "QTD: " + qtd );
            total_iliquido += ( preco_unitario * qtd );

        }

        return total_iliquido;
    }

    private static double getTotalIliquido( int lugar )
    {
        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        int qtd = 0, idProduto = 0;
        double total_iliquido = 0, preco_unitario = 0;

        for ( int i = 0; i < modelo.getRowCount(); i++ )
        {

            int valor_lugar_tabela = getLugarSelecionado( i );
            if ( valor_lugar_tabela == lugar )
            {

                idProduto = produtoDao.getProdutoByDescricao( modelo.getValueAt( i, 2 ).toString() ).getCodigo();
                qtd = Integer.parseInt( modelo.getValueAt( i, 3 ).toString() );
                preco_unitario = precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( idProduto, qtd ) ).getPrecoVenda().doubleValue();
                System.err.println( "PU: " + preco_unitario );
                System.err.println( "QTD: " + qtd );
                total_iliquido += ( preco_unitario * qtd );
            }
        }

        return total_iliquido;
    }

    private static double getDescontoComercial()
    {
        return 0d;
    }

    private static double getDescontoComercial( int lugar )
    {
        return 0d;
    }

    private static double getDescontoFinanceiro()
    {
        return 0d;
    }

    private static double getDescontoFinanceiro( int lugar )
    {
        return 0d;
    }

    private static double getTotalImposto()
    {
        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        int qtd = 0, idProduto = 0;
        double imposto = 0d, preco_unitario = 0d, desconto_valor_linha = 0;

        for ( int i = 0; i < modelo.getRowCount(); i++ )
        {
            idProduto = produtoDao.getProdutoByDescricao( modelo.getValueAt( i, 2 ).toString() ).getCodigo();
            qtd = Integer.parseInt( modelo.getValueAt( i, 3 ).toString() );
            preco_unitario = precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( idProduto, qtd ) ).getPrecoVenda().doubleValue();
            double valor_percentagem = 0d;
            double taxa = MetodosUtil.getTaxaPercantagem( idProduto );
            // a incidência só é aplicável ao produtos sujeitos a iva 
            if ( taxa != 0 )
            {
                double valor_unitario = ( preco_unitario * qtd );
                desconto_valor_linha = valor_unitario * ( ( valor_percentagem ) / 100 );
                imposto += ( ( valor_unitario - desconto_valor_linha ) * ( taxa / 100 ) );

            }

        }

        return imposto;
    }

    private static double getTotalImposto( int lugar )
    {
        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        int qtd = 0, idProduto = 0;
        double imposto = 0d, preco_unitario = 0d, desconto_valor_linha = 0;

        for ( int i = 0; i < modelo.getRowCount(); i++ )
        {
            int valor_lugar_tabela = getLugarSelecionado( i );
            if ( valor_lugar_tabela == lugar )
            {

                idProduto = produtoDao.getProdutoByDescricao( modelo.getValueAt( i, 2 ).toString() ).getCodigo();
                qtd = Integer.parseInt( modelo.getValueAt( i, 3 ).toString() );
                preco_unitario = precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( idProduto, qtd ) ).getPrecoVenda().doubleValue();
                double valor_percentagem = 0d;
                double taxa = MetodosUtil.getTaxaPercantagem( idProduto );
                // a incidência só é aplicável ao produtos sujeitos a iva 
                if ( taxa != 0 )
                {
                    double valor_unitario = ( preco_unitario * qtd );
                    desconto_valor_linha = valor_unitario * ( ( valor_percentagem ) / 100 );
                    imposto += ( ( valor_unitario - desconto_valor_linha ) * ( taxa / 100 ) );

                }
            }

        }

        return imposto;
    }

    private static double getTotalAOALiquido()
    {
        double valores = ( getTotalIliquido() + getTotalImposto() );
        double descontos = ( getDescontoComercial() + getDescontoFinanceiro() );
        System.out.println( "TotalIliquido: " + getTotalIliquido() );
        System.out.println( "TotalImposto: " + getTotalImposto() );
        System.out.println( "TotalDescontoComercial: " + getDescontoComercial() );
        System.out.println( "TotalDescontoFinanceiro: " + getDescontoFinanceiro() );
        System.out.println( "Total Liquido: " + ( valores - descontos ) );
        return ( valores - descontos );
    }

    private static double getTotalAOALiquido( int lugar )
    {
        double valores = ( getTotalIliquido( lugar ) + getTotalImposto( lugar ) );
        double descontos = ( getDescontoComercial( lugar ) + getDescontoFinanceiro( lugar ) );
        System.out.println( "TotalIliquido: " + getTotalIliquido( lugar ) );
        System.out.println( "TotalImposto: " + getTotalImposto( lugar ) );
        System.out.println( "TotalDescontoComercial: " + getDescontoComercial( lugar ) );
        System.out.println( "TotalDescontoFinanceiro: " + getDescontoFinanceiro( lugar ) );
        System.out.println( "Total Liquido: " + ( valores - descontos ) );
        return ( valores - descontos );
    }

    private static double getTotalIncidencia()
    {
        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        int qtd = 0, idProduto = 0;
        double incidencia = 0d, preco_unitario = 0d, desconto_valor_linha = 0, taxa = 0d;

        for ( int i = 0; i < modelo.getRowCount(); i++ )
        {

            idProduto = produtoDao.getProdutoByDescricao( modelo.getValueAt( i, 2 ).toString() ).getCodigo();
            qtd = Integer.parseInt( modelo.getValueAt( i, 3 ).toString() );
            preco_unitario = precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( idProduto, qtd ) ).getPrecoVenda().doubleValue();

            double valor_percentagem = 0d;
            taxa = MetodosUtil.getTaxaPercantagem( idProduto );
            // a incidência só é aplicável ao produtos sujeitos a iva 
            if ( taxa != 0 )
            {
                desconto_valor_linha = ( ( valor_percentagem ) / 100 );
                double valor_unitario = ( preco_unitario * qtd );
                incidencia += ( ( valor_unitario ) - ( valor_unitario * desconto_valor_linha ) );

            }

        }

        return incidencia;
    }

    private static double getTotalIncidencia( int lugar )
    {
        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        int qtd = 0, idProduto = 0;
        double incidencia = 0d, preco_unitario = 0d, desconto_valor_linha = 0, taxa = 0d;

        for ( int i = 0; i < modelo.getRowCount(); i++ )
        {

            int valor_lugar_tabela = getLugarSelecionado( i );
            if ( valor_lugar_tabela == lugar )
            {
                idProduto = produtoDao.getProdutoByDescricao( modelo.getValueAt( i, 2 ).toString() ).getCodigo();
                qtd = Integer.parseInt( modelo.getValueAt( i, 3 ).toString() );
                preco_unitario = precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( idProduto, qtd ) ).getPrecoVenda().doubleValue();

                double valor_percentagem = 0d;
                taxa = MetodosUtil.getTaxaPercantagem( idProduto );
                // a incidência só é aplicável ao produtos sujeitos a iva 
                if ( taxa != 0 )
                {
                    desconto_valor_linha = ( ( valor_percentagem ) / 100 );
                    double valor_unitario = ( preco_unitario * qtd );
                    incidencia += ( ( valor_unitario ) - ( valor_unitario * desconto_valor_linha ) );

                }
            }

        }

        return incidencia;
    }

    private static double getTotalIncidenciaIsento()
    {
        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        int qtd = 0, idProduto = 0;
        double incidencia_isento = 0d, preco_unitario = 0d, desconto_valor_linha = 0, taxa = 0;

        for ( int i = 0; i < modelo.getRowCount(); i++ )
        {
            idProduto = produtoDao.getProdutoByDescricao( modelo.getValueAt( i, 2 ).toString() ).getCodigo();
            qtd = Integer.parseInt( modelo.getValueAt( i, 3 ).toString() );
            preco_unitario = precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( idProduto, qtd ) ).getPrecoVenda().doubleValue();

            double valor_percentagem = 0d;
            taxa = MetodosUtil.getTaxaPercantagem( idProduto );
            // a incidência também é aplicável à produtos isentos do iva 
            if ( taxa == 0 )
            {
                desconto_valor_linha = ( ( valor_percentagem ) / 100 );
                double valor_unitario = ( preco_unitario * qtd );
                incidencia_isento += ( ( valor_unitario ) - ( valor_unitario * desconto_valor_linha ) );

            }

        }

        return incidencia_isento;
    }

    private static double getTotalIncidenciaIsento( int lugar )
    {
        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        int qtd = 0, idProduto = 0;
        double incidencia_isento = 0d, preco_unitario = 0d, desconto_valor_linha = 0, taxa = 0;

        for ( int i = 0; i < modelo.getRowCount(); i++ )
        {
            int valor_lugar_tabela = getLugarSelecionado( i );
            if ( valor_lugar_tabela == lugar )
            {
                idProduto = produtoDao.getProdutoByDescricao( modelo.getValueAt( i, 2 ).toString() ).getCodigo();
                qtd = Integer.parseInt( modelo.getValueAt( i, 3 ).toString() );
                preco_unitario = precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( idProduto, qtd ) ).getPrecoVenda().doubleValue();

                double valor_percentagem = 0d;
                taxa = MetodosUtil.getTaxaPercantagem( idProduto );
                // a incidência também é aplicável à produtos isentos do iva 
                if ( taxa == 0 )
                {
                    desconto_valor_linha = ( ( valor_percentagem ) / 100 );
                    double valor_unitario = ( preco_unitario * qtd );
                    incidencia_isento += ( ( valor_unitario ) - ( valor_unitario * desconto_valor_linha ) );

                }
            }

        }

        return incidencia_isento;
    }

    private static double getGrossTotal()
    {
        System.out.println( "TOTALILIQUIDO: " + getTotalVendaIVASemIncluirDesconto() );
        System.out.println( "TOTALVENDAIVASEMDESCONTO: " + getTotalVendaIVASemIncluirDesconto() );
        return getTotalIliquido() + getTotalVendaIVASemIncluirDesconto();
    }

    private static double getGrossTotal( int lugar )
    {
        System.out.println( "TOTALILIQUIDO: " + getTotalVendaIVASemIncluirDesconto( lugar ) );
        System.out.println( "TOTALVENDAIVASEMDESCONTO: " + getTotalVendaIVASemIncluirDesconto( lugar ) );
        return getTotalIliquido( lugar ) + getTotalVendaIVASemIncluirDesconto( lugar );
    }

    private static double getTotalVendaIVASemIncluirDesconto()
    {
        double taxa = 0, total_iva_local = 0, preco_unitario = 0, sub_total_iliquido = 0;
        int qtd = 0, idProduto = 0;

        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        for ( int i = 0; i < modelo.getRowCount(); i++ )
        {
            idProduto = produtoDao.getProdutoByDescricao( modelo.getValueAt( i, 2 ).toString() ).getCodigo();
            qtd = Integer.parseInt( modelo.getValueAt( i, 3 ).toString() );
            preco_unitario = precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( idProduto, qtd ) ).getPrecoVenda().doubleValue();
            sub_total_iliquido = ( preco_unitario * qtd );
            taxa = MetodosUtil.getTaxaPercantagem( idProduto );
            total_iva_local += ( ( ( sub_total_iliquido ) * ( taxa / 100 ) ) );
        }

        return total_iva_local;
    }

    private static double getTotalVendaIVASemIncluirDesconto( int lugar )
    {
        double taxa = 0, total_iva_local = 0, preco_unitario = 0, sub_total_iliquido = 0;
        int qtd = 0, idProduto = 0;

        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        for ( int i = 0; i < modelo.getRowCount(); i++ )
        {
            int valor_lugar_tabela = getLugarSelecionado( i );
            if ( valor_lugar_tabela == lugar )
            {
                idProduto = produtoDao.getProdutoByDescricao( modelo.getValueAt( i, 2 ).toString() ).getCodigo();
                qtd = Integer.parseInt( modelo.getValueAt( i, 3 ).toString() );
                preco_unitario = precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( idProduto, qtd ) ).getPrecoVenda().doubleValue();
                sub_total_iliquido = ( preco_unitario * qtd );
                taxa = MetodosUtil.getTaxaPercantagem( idProduto );
                total_iva_local += ( ( ( sub_total_iliquido ) * ( taxa / 100 ) ) );
            }
        }

        return total_iva_local;
    }

    private void actualizar_cod_doc( Date data_documento )
    {
        this.documento.setCodUltimoDoc( this.doc_prox_cod );
        this.documento.setDescricaoUltimoDoc( this.prox_doc );
        this.documento.setUltimaData( data_documento );
        try
        {
            documentoDao.edit( documento );
        }
        catch ( Exception e )
        {
            System.err.println( "Falha ao actualizar o documento" );
        }
    }

    public static int getLugarSelecionado( int linha )
    {
        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        String lugar_valor_tabela = modelo.getValueAt( linha, 1 ).toString();
        return lugarDao.getIdByDescricao( lugar_valor_tabela );

    }

    public static void verificarCaixa()
    {

        if ( !caixaDao.existeCaixas() )
        {
            BT_Pedidos.setEnabled( false );
            BT_Conversao.setEnabled( false );
            status_mensagem_primaria.setText( "" );
        }
        else if ( caixaDao.existe_abertura() && caixaDao.existe_fecho() )
        {
            BT_Conversao.setEnabled( false );
            BT_Conversao.setEnabled( false );
            status_mensagem_primaria.setText( "Deves abrir o caixa" );

        }
        else
        {
            BT_Conversao.setEnabled( true );
            BT_Conversao.setEnabled( true );
            status_mensagem_primaria.setText( "" );
        }
    }

    private void setWindowsListener()
    {

        this.addWindowListener( new WindowAdapter()
        {
            @Override
            public void windowActivated( WindowEvent e )
            {
                mostrar_proximo_codigo_documento();
            }

        } );

    }

    private void mostra_consumidor_final()
    {

        if ( cmbCliente.getSelectedItem().equals( "Consumidor Final" ) )
        {
            lbClienteConsumidorFinal.setVisible( true );
            txtNomeConsumidorFinal.setVisible( true );
        }
        else
        {
            lbClienteConsumidorFinal.setVisible( false );
            txtNomeConsumidorFinal.setVisible( false );

        }

    }

    private boolean data_documento_superior_ou_igual_ao_ultimo_doc()
    {
        //buscando o id do documento.
        int pk_documento = getIdDocumento();
        //buscando o id do ano ecoonomico.
        int pk_ano_economico = getIdAnoEconomico();

        //busca o último documento da série em questão.
        // Integer cod_ultima_venda = vendaDao.getLastVenda( pk_documento );
        Integer cod_ultima_venda = vendaDao.getLastVenda( pk_documento, pk_ano_economico );
        if ( cod_ultima_venda != 0 )
        {

            //busca o objecto para retirar apenas a data do seu procesamento
            TbVenda venda_local = vendaDao.findTbVenda( cod_ultima_venda );
            //retirando a data do documebto
            Date data_ultimo_documento = venda_local.getDataVenda();
            //pegando a data do documento (data actual do sistema)
            Date data_actual = dc_data_documento.getDate();
            return MetodosUtil.maior_data_1_data_2( data_actual, data_ultimo_documento )
                    || MetodosUtil.igual_data_1_data_2( data_actual, data_ultimo_documento );

        }
        else
        {
            return true;
        }

    }

    private void data_documento_superior_data_actual()
    {

        //retirando a data do documento
        Date data_documento = dc_data_documento.getDate();
        //pegando a data actual do sistema 
        Date data_sistema = new Date();
        //comparar as datas
        if ( MetodosUtil.maior_data_1_data_2( data_documento, data_sistema ) )
        {
            util.ui.Mensagem.showMessageDialog( null, "Após essa emissão, não poderá ser emitido um novo documento\n "
                    + "com a data actual ou anterior, dentro da mesma série.",
                    "AVISO", JOptionPane.WARNING_MESSAGE );

            this.aviso_continuar_documento = util.ui.Mensagem.showConfirmDialog( null, "Ainda assim deseja continuar com a operação ?" )
                    == JOptionPane.YES_OPTION;

        }
        else
        {
            this.aviso_continuar_documento = true;
        }

    }

    private boolean verifica_ano_documento_igual_economico()
    {
        int ano_economico = Integer.parseInt( anoEconomicoDao.findAnoEconomico( getIdAnoEconomico() ).getDesignacao() );
        int ano_documento = dc_data_documento.getDate().getYear() + 1900;
        return ano_documento == ano_economico;

    }

    private void mostrar_armazem()
    {
        TbArmazem armazem = armazemDao.findTbArmazem( id_armzem );

        if ( !Objects.isNull( armazem ) )
        {
            cmbArmazem.setSelectedItem( armazem.getDesignacao() );
        }
    }

    public static int getCodigoArmazem()
    {
        //return conexao.getCodigoPublico("tb_armazem", String.valueOf(  cmbArmazem.getSelectedItem() ) );   
        return armazemDao.getArmazemByDescricao( cmbArmazem.getSelectedItem().toString() ).getCodigo();
    }

    private void setDesactivarvias( String desactivarvias )
    {
        if ( desactivarvias.equalsIgnoreCase( "Sim" ) )
        {
            spnCopia.setVisible( true );
            lbVias.setVisible( true );

        }
        else
        {
            spnCopia.setVisible( false );
            lbVias.setVisible( false );

        }
    }

//    private void setArmazem(String armazem) {
//        if (armazem.equalsIgnoreCase("Multi_armazem")) {
//            rbArmazem.setSelected(true);
//
//        } else {
//            rbArmazem1.setSelected(true);
//
//        }
//    }
//
//    public void configurar_armazens() {
//        setArmazem(dadosInstituicaoDao.findTbDadosInstituicao(1).getConfigArmazens());
//        try {
//            if (!rbArmazem.isSelected()) {
//                //                Caso for MultiArmazens
//                cmbArmazem.setModel(new DefaultComboBoxModel(armazemDao.buscaTodos2()));
////                cmbArmazem.setModel( new DefaultComboBoxModel( accessoArmazemDao.getAllArmazemByIdUSuario( cod_usuario ) ) );
//
//            } else if (rbArmazem.isSelected()) {
//                //                Caso for apenas Um Armazem
//                cmbArmazem.setModel(new DefaultComboBoxModel(accessoArmazemDao.getAllArmazemExceptoEconomatoByIdUSuario(idUser)));
//
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//    public static void setTotalGeral()
//    {
//        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
//        double total_geral = 0;
//        for ( int i = 0; i <= modelo.getRowCount() - 1; i++ )
//        {
//            total_geral += Double.parseDouble( modelo.getValueAt( i, 4 ).toString() );
//        }
//        lb_total_geral.setText( CfMethods.formatarComoMoeda( total_geral ) );
//    }
//    private String getCodDocActualizador()
//    {
//        try
//        {
//            this.documento = documentoDao.findDocumento( getIdDocumento() );
//            this.anoEconomico = anoEconomicoDao.findAnoEconomico( getIdAnoEconomico() );
//            // this.doc_prox_cod = documento.getCodUltimoDoc() + 1;
//            this.doc_prox_cod = vendaDao.getUltimaContagemByIdDocumentoAndAnoEconomico( getIdDocumento(), getIdAnoEconomico(), conexao ) + 1;
//            prox_doc = documento.getAbreviacao();
//            //FA Série / codigo
//            prox_doc += " " + this.anoEconomico.getSerie() + "/" + this.doc_prox_cod;
//            return prox_doc;
//        }
//        catch ( Exception e )
//        {
//            return "";
//        }
//    }
    public static void fazerBackupAgora()
    {
        String data = new SimpleDateFormat( YYYYMMDD_HHMMSS ).format( new Date() );
//        String rodar_camando = "cmd /c mysqldump -uroot -pDoV90x?# --dump-date --triggers --tables --routines --skip-quote-names --compact --skip-opt --skip-set-charset --hex-blob kitanda_db > \"..\\BD_BACKUP\\_database_backup_" + data + ".sql\"";
        String rodar_camando = "cmd /c mysqldump --single-transaction -uroot -pDoV90x?# --dump-date --triggers --add-drop-database --routines --skip-quote-names --skip-set-charset --add-locks --disable-keys --databases kitanda_db > \"..\\BD_BACKUP\\_database_backup_" + data + ".sql\"";
//String rodar_camando = "cmd /c mysqldump --single-transaction=TRUE -uroot -pDoV90x?# --dump-date --triggers --add-drop-database  --routines --skip-quote-names --compact --skip-opt --skip-set-charset --hex-blob --add-locks --disable-keys --lock-tables  --databases kitanda_db > \"..\\BD_BACKUP\\_database_backup_" + data + ".sql\"";
        Process rodarComandoWindows = rodarComandoWindows( rodar_camando, true );

//        util.ui.Mensagem.showMessageDialog( null, "Backup realizado com sucesso! ", "Notificação", JOptionPane.INFORMATION_MESSAGE );
        System.err.println( "Backup realizado com sucesso! " );

    }

    private void setFolhaImpressora( String folha )
    {
        if ( folha.equalsIgnoreCase( "A6" ) )
        {
            ck_simplificada.setSelected( true );
            ck_S_A6.setSelected( false );
            ck_ComVirgula.setSelected( false );
            this.abreviacao = Abreviacao.FR_A6;
        }
        else if ( folha.equalsIgnoreCase( "S_A6" ) )
        {
            ck_S_A6.setSelected( true );
            ck_simplificada.setSelected( false );
            ck_ComVirgula.setSelected( false );
            this.abreviacao = Abreviacao.FR_S_A6;
        }
        else
        {
            ck_ComVirgula.setSelected( true );
            ck_simplificada.setSelected( false );
            ck_S_A6.setSelected( false );
            this.abreviacao = Abreviacao.FR_A6_Com_Virgula;
        }

    }
//    
//    public static void busca_produto_by_cod_interno_compra( int codProduto )
//    {
//
//        produto = produtoDao.getProdutoByCodigoProduto( codProduto );
//        TbPreco preco = precoDao.getLastPrecoByIdProduto( codProduto );
//
//        if ( produto.getCodigo() != 0 )
//        {
//            spPrecoCompra.setValue( preco.getPrecoCompra() );
//            lb_produto.setText( produto.getDesignacao() );
//            txtCodBarra.setText( produto.getCodBarra() );
//            txtCodigoInterno.setText( String.valueOf( produto.getCodigo() ) );
//        }
//        else
//        {
//
//            txtCodBarra.setText( "" );
//            txtCodigoInterno.setText( "" );
//            txtCodBarra.requestFocus();
//        }
////        spPrecoCompra.setValue( preco.getPrecoCompra() );
//        mostrar_dados_stock( produto );
////        mostrar_cod_dados_stock_origem( produto );
////        mostrar_cod_dados_stock_destino( produto );
//
//    }

    public static void accao_codigo_interno_enter_busca_exterior( int codigo )
    {

        try
        {
//            int codigo = produtoDao.getIdByDescricao( designacao );

            String designacao1 = produtoDao.getDescricaoById( codigo );

            //int   codigo = Integer.parseInt(txtCodigoProduto.getText() );
            TbProduto produto = produtoDao.findTbProduto( codigo );
//            cmbFamilia.setSelectedItem( produto.getCodTipoProduto().getFkFamilia().getDesignacao() );
//            cmbSubFamilia.setSelectedItem( produto.getCodTipoProduto().getDesignacao() );
//            cmbProduto.setSelectedItem( produto.getDesignacao() );
            adicionar_preco_quantidade_anitgo();
//            if ( rbTranstorno.isSelected() )
//            {
//                procedimento_adicionar_sem_transtorno();
//            }
//            else
//            {
            procedimento_adicionar( designacao1 );
//            }
//            txtCodigoProduto.setText( "" );
            txtQuatindade.setText( "1" );
            txtQuatindade.requestFocus();

        }
        catch ( Exception ex )
        {
            Logger.getLogger( GestaoPedidosVisao.class.getName() ).log( Level.SEVERE, null, ex );
            util.ui.Mensagem.showMessageDialog( null, "Este produto não existe no armazém " + cmbArmazem.getSelectedItem(), DVML.DVML_COMERCIAL, JOptionPane.ERROR_MESSAGE );
        }

    }

    public static void adicionar_preco_quantidade_anitgo()
    {

        try
        {
            if ( txtQuatindade.getText().isEmpty() )
            {
                util.ui.Mensagem.showMessageDialog( null, "Não informou a quantidade, por favor informe a quantidade!" );
            }
            else
            {
                // TODO add your handling code here
//Mano
                //if(BDConexao.getCodigoByCodigo("tb_stock", "quantidade_existente", "cod_produto_codigo", getCodigoProduto())<=5)
                //if (conexao.getQtdExistenteStock(getCodigoProduto(), getCodigoArmazem()) <= conexao.getQtdCriticaStock(getCodigoProduto(), getCodigoArmazem())) {
                TbStock stock = stockDao.get_stock_by_id_produto_and_id_armazem( getCodigoProduto(), getCodigoArmazem() );

                if ( stock != ( null ) )
                {

                    txtQuatidadeExistente.setText( String.valueOf( conexao.getQtdExistenteStock( getCodigoProduto(), getCodigoArmazem() ) ) );

                    System.err.println( "Codigo Produto:  " + getCodigoProduto() );
                    System.err.println( "Qtd:  " + txtQuatindade.getText() );
                    //txtPreco.setText(String.valueOf(MetodosUtil.retirar_dizimas(precoDao.findTbPreco(precoDao.getUltimoIdPrecoByIdProduto(getCodigoProduto(), Integer.parseInt(txtQuatindade.getText()))).getPrecoVenda())));
                    txtPreco.setText( String.valueOf( MetodosUtil.retirar_dizimas( precoDao.findTbPreco( precoDao.getUltimoIdPrecoByIdProduto( getCodigoProduto(), Double.parseDouble( txtQuatindade.getText() ) ) ).getPrecoVenda().doubleValue() ) ) );
                }

            }
        }
        catch ( Exception ex )
        {
            ex.printStackTrace();
            Logger.getLogger( VendaUsuarioVisao.class.getName() ).log( Level.SEVERE, null, ex );
        }

    }

//        private void accao_codigo_manual_enter()
//    {
//        try
//        {
//            String codigo_manual = txtCodigoManual.getText();
//            TbProduto produtoLocal = produtosController.findByCodManual( codigo_manual );
//            procedimentoAdicionarTabela( produtoLocal );
//        }
//        catch ( Exception ex )
//        {
//            ex.printStackTrace();
//            Logger.getLogger( VendaUsuarioVisao.class.getName() ).log( Level.SEVERE, null, ex );
//            util.ui.Mensagem.showMessageDialog( null, "Não existe produto com este código de barra.", DVML.DVML_COMERCIAL, JOptionPane.ERROR_MESSAGE );
//        }
//
//    }
    public static void procedimento_adicionar( String designacao )
    {

        try
        {
            int codigo_produto = produtoDao.getIdByDescricao( designacao );

            String designacao1 = produtoDao.getDescricaoById( codigo_produto );

            TbProduto produto_local = produtoDao.findTbProduto( codigo_produto );

            if ( !campos_invalidos() )
            {
                if ( !isProdutoExpirado( getCodigoProduto() ) )
                {
                    if ( isStocavel( produtoDao.findTbProduto( getCodigoProduto() ).getStocavel() ) )
                    {
                        System.out.println( "&&&&&&&&&&#### ENTREI AQUI." );
                        if ( possivel_quantidade() )
                        {

                            if ( estado_critico() )
                            {
                                util.ui.Mensagem.showMessageDialog( null, "O produto: " + produtoDao.findTbProduto( getCodigoProduto() ).getDesignacao() + " precisa de ser actualizado no stock", DVML.DVML_COMERCIAL, JOptionPane.WARNING_MESSAGE );
                            }
//                            adicionar_produto();
                            procedimento_salvar_pedidos_iten_pedidos( designacao1 );
                        }
                        else
                        {
                            util.ui.Mensagem.showMessageDialog( null, "O produto: " + produtoDao.findTbProduto( getCodigoProduto() ).getDesignacao() + " nao pode ser vendido pra esta quantidade", DVML.DVML_COMERCIAL, JOptionPane.ERROR_MESSAGE );
                        }

                    }
                    else
                    {
//                        adicionar_produto();
                        procedimento_salvar_pedidos_iten_pedidos( designacao1 );
                    }
                }
                else
                {
                    util.ui.Mensagem.showMessageDialog( null, "Impossivel adicionar o produto porque já foi expirado.", "Aviso", JOptionPane.WARNING_MESSAGE );
                }

            }
            else
            {
                util.ui.Mensagem.showMessageDialog( null, "Por Favor Digite a Quantidade" );
            }

        }
        catch ( SQLException ex )
        {

        }

    }

    public static boolean campos_invalidos()
    {
        return txtQuatindade.getText().equals( "" );
    }

    private static boolean isProdutoExpirado( int codigoProduto )
    {
        // return produtoDao.produtoExpirado( codigoProduto );
        return false;
    }

    public static boolean estado_critico() throws SQLException
    {
        TbStock stock = stockDao.getStockByDescricao( getCodigoProduto(), getCodigoArmazem() );
        double qtd_minima = stock.getQuantBaixa(),
                qtd_existente = stock.getQuantidadeExistente(),
                qtd_critica = stock.getQuantCritica();

        return conexao.getQuantidade_minima_publico( getCodigoProduto(), getCodigoArmazem() )
                < conexao.getQuantidade_Existente_Publico( getCodigoProduto(), getCodigoArmazem() )
                && conexao.getQuantidade_Existente_Publico( getCodigoProduto(), getCodigoArmazem() )
                <= conexao.getQuantidade_critica_public( getCodigoProduto(), getCodigoArmazem() );
//   
//        return qtd_minima < qtd_existente
//                && qtd_existente <= qtd_critica;

    }

    public static void scrolltable()
    {

        jTable1.scrollRectToVisible( jTable1.getCellRect( jTable1.getRowCount() - 1, jTable1.getColumnCount(), true ) );

    }
}
