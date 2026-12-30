/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

 /*
 * DadosInstituicaoVisao.java
 *
 * Created on 24/12/2013, 10:30:23
 */
package visao;


import java.sql.Connection;
import dao.DadosInstituicaoDao;
import entity.TbDadosInstituicao;
import java.util.Date;
import javax.persistence.EntityManagerFactory;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import kitanda.util.CfMethodsSwing;
import util.JPAEntityMannagerFactoryUtil;
import util.MetodosUtil;

/**
 *
 * @author Domingos Dala Vunge
 */
public class ConfiguracoesVisao extends javax.swing.JDialog
{

    private EntityManagerFactory emf = JPAEntityMannagerFactoryUtil.em;
    private DadosInstituicaoDao dadoIntituicaoDao = new DadosInstituicaoDao( emf );
    private TbDadosInstituicao dadoIntituicao;
    private final java.util.List<Integer> codigosArmazem = new java.util.ArrayList<>();
    private final javax.swing.JComboBox<String> cmbCozinha = new javax.swing.JComboBox<>();
    private final javax.swing.JRadioButton rbAvisarFalta = new javax.swing.JRadioButton();
    private final javax.swing.JRadioButton rbBloquearFalta = new javax.swing.JRadioButton();

    public ConfiguracoesVisao( java.awt.Frame parent, boolean modal )
    {
        super( parent, modal );
        initComponents();
        setLocationRelativeTo( null );

        lbHoraComecoVendas.setVisible( false );
        lbHoraAbertura.setVisible( false );
        cmbHoraComeco.setVisible( false );
        cmbMinutoComeco.setVisible( false );
        lbSeparadorAbertura.setVisible( false );
        montarOpcoesTabelaVendas();

        try
        {
            mostrar_dados();
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
        // impressoras: escolher da lista das instaladas (talão da cozinha / bar)
        util.ui.EscolhaImpressora.ligar( txtImpressoraCozinha, txtImpressoraSala, txtImpressoraCaixa );
        // aspecto web e responsivo, sobre o initComponents (os campos e a lógica não mudam)
        util.ui.LayoutSeguro.aplicar( this, "Configurações", this::montarLayoutResponsivo );
    }

    /**
     * As duas secções ("Configurações" e "Outras Configurações") ficam lado a
     * lado em ecrãs largos e uma por baixo da outra em ecrãs estreitos; o
     * conteúdo desliza na vertical e os botões ficam sempre visíveis em baixo.
     * A janela é redimensionável e ajusta-se à área útil do ecrã.
     */
    private void montarLayoutResponsivo()
    {
        // acabamento: sem as linhas "-------" do .form e com a letra do resto do sistema
        uniformizarAspecto( jPanel3 );
        uniformizarAspecto( jPanel4 );
        for ( javax.swing.JPanel p : new javax.swing.JPanel[]
        {
            jPanel3, jPanel4
        } )
        {
            // o título passa para o cartão (ao entrar no cartão o painel sai do jPanel1)
            p.setBorder( javax.swing.BorderFactory.createEmptyBorder() );
            p.setOpaque( false );
        }
        int largura3 = jPanel3.getPreferredSize().width + 32;
        int largura4 = jPanel4.getPreferredSize().width + 32;
        util.ui.ComponentesWeb.Cartao gerais = util.ui.FormularioWeb.cartao( "Configurações",
                util.ui.ComponentesWeb.AZUL_VIVO, jPanel3 );
        configurarLotes();
        javax.swing.JPanel outrasConteudo = util.ui.ComponentesWeb.transparente( new java.awt.BorderLayout( 0, 8 ) );
        outrasConteudo.add( jPanel4, java.awt.BorderLayout.CENTER );
        outrasConteudo.add( ckUsaLotes, java.awt.BorderLayout.SOUTH );
        util.ui.ComponentesWeb.Cartao outras = util.ui.FormularioWeb.cartao( "Outras Configurações",
                util.ui.ComponentesWeb.VERDE, outrasConteudo );
        javax.swing.JPanel colunas = util.ui.ComponentesWeb.transparente( new util.ui.ComponentesWeb.ColunasResponsivas(
                new double[]
                {
                    largura3, largura4
                }, new int[]
                {
                    largura3, largura4
                }, 10 ) );
        colunas.add( gerais );
        colunas.add( outras );

        okButton.setText( "Actualizar" );
        util.ui.FormularioWeb.botaoSalvar( okButton, "Gravar as configurações" );
        cancelButton.setText( "Sair" );
        util.ui.FormularioWeb.botaoSair( cancelButton, "Fechar sem gravar (Esc)" );

        util.ui.FormularioWeb.montar( this,
                util.ui.FormularioWeb.cabecalho( "Configurações",
                        "Documentos, regras de venda e permissões da tabela de vendas", null ),
                colunas,
                util.ui.FormularioWeb.barraAccoes(
                        util.ui.FormularioWeb.dica( "As alterações ficam gravadas ao carregar em Actualizar" ),
                        okButton, cancelButton ),
                "Configurações" );
        getRootPane().registerKeyboardAction( e -> cancelButton.doClick(),
                javax.swing.KeyStroke.getKeyStroke( java.awt.event.KeyEvent.VK_ESCAPE, 0 ),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW );
        util.ui.FormularioWeb.ajustar( this, largura3 + largura4 + 60, 780,
                Math.min( largura3, largura4 ) + 40, 480 );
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
        buttonGroup4 = new javax.swing.ButtonGroup();
        buttonGroup5 = new javax.swing.ButtonGroup();
        buttonGroup6 = new javax.swing.ButtonGroup();
        buttonGroup7 = new javax.swing.ButtonGroup();
        buttonGroup8 = new javax.swing.ButtonGroup();
        buttonGroup9 = new javax.swing.ButtonGroup();
        buttonGroup10 = new javax.swing.ButtonGroup();
        buttonGroup11 = new javax.swing.ButtonGroup();
        buttonGroup12 = new javax.swing.ButtonGroup();
        buttonGroup13 = new javax.swing.ButtonGroup();
        buttonGroup14 = new javax.swing.ButtonGroup();
        buttonGroup15 = new javax.swing.ButtonGroup();
        buttonGroup16 = new javax.swing.ButtonGroup();
        buttonGroup17 = new javax.swing.ButtonGroup();
        jPanel1 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        spnCopia = new javax.swing.JSpinner();
        jLabel3 = new javax.swing.JLabel();
        rbA6 = new javax.swing.JRadioButton();
        rbA4 = new javax.swing.JRadioButton();
        rbCI = new javax.swing.JRadioButton();
        rbCB = new javax.swing.JRadioButton();
        jLabel16 = new javax.swing.JLabel();
        rbFacturaRecibo = new javax.swing.JRadioButton();
        rbFactura = new javax.swing.JRadioButton();
        rbFacturaProforma = new javax.swing.JRadioButton();
        jLabel17 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        rbSim = new javax.swing.JRadioButton();
        rbNao = new javax.swing.JRadioButton();
        lbClienteConsumidorFinal1 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        lbClienteConsumidorFinal2 = new javax.swing.JLabel();
        rbActivar = new javax.swing.JRadioButton();
        rbDesactivar = new javax.swing.JRadioButton();
        rbA7 = new javax.swing.JRadioButton();
        rbA5 = new javax.swing.JRadioButton();
        rbS_A6 = new javax.swing.JRadioButton();
        rbA6V = new javax.swing.JRadioButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        TxtAObsFT = new javax.swing.JTextArea();
        lbClienteConsumidorFinal9 = new javax.swing.JLabel();
        rbSimDoisPrecos = new javax.swing.JRadioButton();
        rbNaoUmPreco = new javax.swing.JRadioButton();
        jLabel36 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        txtPrazoFT = new javax.swing.JTextField();
        rbGuiaTransporte = new javax.swing.JRadioButton();
        rbA6_O = new javax.swing.JRadioButton();
        rbS_A6_O = new javax.swing.JRadioButton();
        jLabel32 = new javax.swing.JLabel();
        txtPrazoProforma = new javax.swing.JTextField();
        lbClienteConsumidorFinal6 = new javax.swing.JLabel();
        rbNao_lugar = new javax.swing.JRadioButton();
        rbSim_lugar = new javax.swing.JRadioButton();
        rbCM = new javax.swing.JRadioButton();
        jPanel4 = new javax.swing.JPanel();
        lbClienteConsumidorFinal3 = new javax.swing.JLabel();
        rbMostrar = new javax.swing.JRadioButton();
        rbOcultar = new javax.swing.JRadioButton();
        rbVizualisarStock = new javax.swing.JRadioButton();
        rbNaoVizualisarStock = new javax.swing.JRadioButton();
        lbHoraComecoVendas = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        lbClienteConsumidorFinal5 = new javax.swing.JLabel();
        rbActivo = new javax.swing.JRadioButton();
        rbDesactivo = new javax.swing.JRadioButton();
        jLabel26 = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        txtProveniencia = new javax.swing.JTextField();
        rbMultiArmazens = new javax.swing.JRadioButton();
        rbUniArmazem = new javax.swing.JRadioButton();
        lbClienteConsumidorFinal8 = new javax.swing.JLabel();
        txtImpressoraCozinha = new javax.swing.JTextField();
        lbClienteConsumidorFinal10 = new javax.swing.JLabel();
        lbClienteConsumidorFinal11 = new javax.swing.JLabel();
        txtChaveMestre = new javax.swing.JTextField();
        jLabel23 = new javax.swing.JLabel();
        lbClienteConsumidorFinal7 = new javax.swing.JLabel();
        rbNormal = new javax.swing.JRadioButton();
        rbToutch = new javax.swing.JRadioButton();
        lbClienteConsumidorFinal12 = new javax.swing.JLabel();
        txtImpressoraSala = new javax.swing.JTextField();
        lbClienteConsumidorFinal13 = new javax.swing.JLabel();
        lbHoraAbertura = new javax.swing.JLabel();
        cmbHoraComeco = new javax.swing.JComboBox<>();
        lbSeparadorAbertura = new javax.swing.JLabel();
        cmbMinutoComeco = new javax.swing.JComboBox<>();
        lbClienteConsumidorFinal14 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        cmbHoraTermino = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        cmbMinitoTermino = new javax.swing.JComboBox<>();
        lbClienteConsumidorFinal15 = new javax.swing.JLabel();
        rbFechoCaixaNormal = new javax.swing.JRadioButton();
        rbFechoCaixaSimplificado = new javax.swing.JRadioButton();
        lbClienteConsumidorFinal16 = new javax.swing.JLabel();
        rbSimEnviarEmail = new javax.swing.JRadioButton();
        rbNaoEnviarEmail = new javax.swing.JRadioButton();
        painelFichaTecnica = new javax.swing.JPanel();
        lbClienteConsumidorFinal17 = new javax.swing.JLabel();
        rbFichaB = new javax.swing.JRadioButton();
        rbFichaA = new javax.swing.JRadioButton();
        rbFichaNenhum = new javax.swing.JRadioButton();
        jPanel7 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        cancelButton = new javax.swing.JButton();
        okButton = new javax.swing.JButton();

        setTitle("Configurações");
        addWindowListener(new java.awt.event.WindowAdapter()
        {
            public void windowClosing(java.awt.event.WindowEvent evt)
            {
                closeDialog(evt);
            }
        });

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(""));

        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Configurações", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Lucida Grande", 1, 13))); // NOI18N

        jLabel2.setFont(new java.awt.Font("Lucida Grande", 1, 16)); // NOI18N
        jLabel2.setText("Impressão");

        jLabel3.setText("Valor padrão:");

        buttonGroup1.add(rbA6);
        rbA6.setFont(new java.awt.Font("Arial", 1, 10)); // NOI18N
        rbA6.setText("A6");

        buttonGroup1.add(rbA4);
        rbA4.setFont(new java.awt.Font("Arial", 1, 10)); // NOI18N
        rbA4.setText("A4");

        buttonGroup2.add(rbCI);
        rbCI.setSelected(true);
        rbCI.setText("Codigo Interno");
        rbCI.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                rbCIActionPerformed(evt);
            }
        });

        buttonGroup2.add(rbCB);
        rbCB.setText("Codigo de Barra");

        jLabel16.setFont(new java.awt.Font("Lucida Grande", 1, 16)); // NOI18N
        jLabel16.setText("C.Padrão:");

        buttonGroup3.add(rbFacturaRecibo);
        rbFacturaRecibo.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbFacturaRecibo.setSelected(true);
        rbFacturaRecibo.setText("Factura/Recibo");

        buttonGroup3.add(rbFactura);
        rbFactura.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbFactura.setText("Factura");

        buttonGroup3.add(rbFacturaProforma);
        rbFacturaProforma.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbFacturaProforma.setText("Factura-Proforma");

        jLabel17.setFont(new java.awt.Font("Lucida Grande", 1, 16)); // NOI18N
        jLabel17.setText("Doc.Padrão:");

        jLabel20.setText("--------------------------------------------------------------------------");

        jLabel21.setText("--------------------------------------------------------------------------");

        buttonGroup4.add(rbSim);
        rbSim.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbSim.setSelected(true);
        rbSim.setText("Sim");
        rbSim.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                rbSimActionPerformed(evt);
            }
        });

        buttonGroup4.add(rbNao);
        rbNao.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbNao.setText("Nao");

        lbClienteConsumidorFinal1.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbClienteConsumidorFinal1.setText("Activar Vias");

        jLabel22.setText("--------------------------------------------------------------------------");

        lbClienteConsumidorFinal2.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbClienteConsumidorFinal2.setText("Desc. Financeiro:");

        buttonGroup5.add(rbActivar);
        rbActivar.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbActivar.setSelected(true);
        rbActivar.setText("Activar");

        buttonGroup5.add(rbDesactivar);
        rbDesactivar.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbDesactivar.setText("Desactivar");

        buttonGroup1.add(rbA7);
        rbA7.setFont(new java.awt.Font("Arial", 1, 10)); // NOI18N
        rbA7.setSelected(true);
        rbA7.setText("A7");

        buttonGroup1.add(rbA5);
        rbA5.setFont(new java.awt.Font("Arial", 1, 10)); // NOI18N
        rbA5.setText("A5");

        buttonGroup1.add(rbS_A6);
        rbS_A6.setFont(new java.awt.Font("Arial", 1, 10)); // NOI18N
        rbS_A6.setText("S_A6");

        buttonGroup1.add(rbA6V);
        rbA6V.setFont(new java.awt.Font("Arial", 1, 10)); // NOI18N
        rbA6V.setText("A6V");

        TxtAObsFT.setColumns(20);
        TxtAObsFT.setFont(new java.awt.Font("Monospaced", 0, 11)); // NOI18N
        TxtAObsFT.setRows(5);
        TxtAObsFT.setBorder(javax.swing.BorderFactory.createTitledBorder("OBS da FT"));
        jScrollPane1.setViewportView(TxtAObsFT);

        lbClienteConsumidorFinal9.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbClienteConsumidorFinal9.setText("Usar Dois Precos");

        buttonGroup12.add(rbSimDoisPrecos);
        rbSimDoisPrecos.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbSimDoisPrecos.setText("sim");
        rbSimDoisPrecos.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                rbSimDoisPrecosActionPerformed(evt);
            }
        });

        buttonGroup12.add(rbNaoUmPreco);
        rbNaoUmPreco.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbNaoUmPreco.setSelected(true);
        rbNaoUmPreco.setText("nao");

        jLabel36.setText("--------------------------------------------------------------------------");

        jLabel30.setText("Prazo FT:");

        txtPrazoFT.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N

        buttonGroup3.add(rbGuiaTransporte);
        rbGuiaTransporte.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbGuiaTransporte.setText("Guia de Transporte");

        buttonGroup1.add(rbA6_O);
        rbA6_O.setFont(new java.awt.Font("Arial", 1, 10)); // NOI18N
        rbA6_O.setText("A6_O");

        buttonGroup1.add(rbS_A6_O);
        rbS_A6_O.setFont(new java.awt.Font("Arial", 1, 10)); // NOI18N
        rbS_A6_O.setText("S_A6_O");

        jLabel32.setText("Prazo Proforma:");

        txtPrazoProforma.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N

        lbClienteConsumidorFinal6.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbClienteConsumidorFinal6.setText("Desactivar Lugares");

        buttonGroup14.add(rbNao_lugar);
        rbNao_lugar.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbNao_lugar.setText("Nao");

        buttonGroup14.add(rbSim_lugar);
        rbSim_lugar.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbSim_lugar.setSelected(true);
        rbSim_lugar.setText("Sim");
        rbSim_lugar.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                rbSim_lugarActionPerformed(evt);
            }
        });

        buttonGroup2.add(rbCM);
        rbCM.setText("Codigo Manual");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel16)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(rbCI, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbCB, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbCM, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(lbClienteConsumidorFinal2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbActivar)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbDesactivar))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel3Layout.createSequentialGroup()
                                        .addComponent(lbClienteConsumidorFinal9, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(rbSimDoisPrecos)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(rbNaoUmPreco)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabel30, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(txtPrazoFT, javax.swing.GroupLayout.DEFAULT_SIZE, 104, Short.MAX_VALUE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtPrazoProforma)
                                    .addComponent(jLabel32, javax.swing.GroupLayout.DEFAULT_SIZE, 98, Short.MAX_VALUE))))
                        .addGap(24, 24, Short.MAX_VALUE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel20, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel22, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel21, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel2)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addGap(0, 48, Short.MAX_VALUE)
                                        .addComponent(rbA4)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(rbA6)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(rbA6_O)))
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addGap(77, 77, 77)
                                        .addComponent(jLabel3))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addGap(18, 18, 18)
                                        .addComponent(rbA6V)
                                        .addGap(18, 18, 18)
                                        .addComponent(rbA7)
                                        .addGap(18, 18, 18)
                                        .addComponent(rbA5)))
                                .addGap(18, 18, 18)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(spnCopia, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(rbS_A6)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(rbS_A6_O))))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel36)
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addContainerGap())
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(rbFacturaProforma)
                                    .addComponent(rbFacturaRecibo))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addGap(2, 2, 2)
                                        .addComponent(rbGuiaTransporte, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(rbFactura)))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(lbClienteConsumidorFinal1)
                                        .addGap(75, 75, 75)
                                        .addComponent(rbSim))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(lbClienteConsumidorFinal6, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(rbSim_lugar)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(rbNao_lugar)
                                    .addComponent(rbNao))))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(jLabel2))
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(spnCopia, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(rbA6)
                                .addComponent(rbA4)
                                .addComponent(rbA5)
                                .addComponent(rbA7)
                                .addComponent(rbS_A6)
                                .addComponent(rbA6V)
                                .addComponent(rbA6_O)
                                .addComponent(rbS_A6_O))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(27, 27, 27)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(rbCI)
                                    .addComponent(rbCB)
                                    .addComponent(rbCM))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel20)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 17, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(rbFacturaRecibo)
                            .addComponent(rbFactura))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(rbFacturaProforma, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(rbGuiaTransporte, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel21)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbClienteConsumidorFinal1)
                            .addComponent(rbSim)
                            .addComponent(rbNao))
                        .addGap(28, 28, 28))
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(rbSim_lugar)
                        .addComponent(rbNao_lugar)
                        .addComponent(lbClienteConsumidorFinal6)))
                .addComponent(jLabel22)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbClienteConsumidorFinal2)
                    .addComponent(rbActivar)
                    .addComponent(rbDesactivar))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel36)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rbSimDoisPrecos)
                    .addComponent(rbNaoUmPreco)
                    .addComponent(lbClienteConsumidorFinal9, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel30)
                    .addComponent(jLabel32))
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtPrazoFT, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtPrazoProforma, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Outras Configurações", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Lucida Grande", 1, 13))); // NOI18N

        lbClienteConsumidorFinal3.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbClienteConsumidorFinal3.setText("Ano Economico:");

        buttonGroup6.add(rbMostrar);
        rbMostrar.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbMostrar.setText("Ocultar");

        buttonGroup6.add(rbOcultar);
        rbOcultar.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbOcultar.setSelected(true);
        rbOcultar.setText("Mostrar");

        buttonGroup7.add(rbVizualisarStock);
        rbVizualisarStock.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbVizualisarStock.setSelected(true);
        rbVizualisarStock.setText("Vizualisar");
        rbVizualisarStock.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                rbVizualisarStockActionPerformed(evt);
            }
        });

        buttonGroup7.add(rbNaoVizualisarStock);
        rbNaoVizualisarStock.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbNaoVizualisarStock.setText("Nao Vizualisar");

        lbHoraComecoVendas.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbHoraComecoVendas.setText("Hora de Começo das Vendas");

        jLabel24.setText("----------------------------------------------------------");

        jLabel25.setText("----------------------------------------------------------");

        lbClienteConsumidorFinal5.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbClienteConsumidorFinal5.setText("Aceita Qtd.Negativa");

        buttonGroup8.add(rbActivo);
        rbActivo.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbActivo.setText("Activo");

        buttonGroup8.add(rbDesactivo);
        rbDesactivo.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbDesactivo.setText("Desactivo");

        jLabel26.setText("----------------------------------------------------------");

        jLabel31.setText("Proveniência Produto:");

        buttonGroup10.add(rbMultiArmazens);
        rbMultiArmazens.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbMultiArmazens.setSelected(true);
        rbMultiArmazens.setText("Multi Armazens");
        rbMultiArmazens.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                rbMultiArmazensActionPerformed(evt);
            }
        });

        buttonGroup10.add(rbUniArmazem);
        rbUniArmazem.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbUniArmazem.setText("Um Armazem");

        lbClienteConsumidorFinal8.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbClienteConsumidorFinal8.setText("Conf.Armazéns");

        lbClienteConsumidorFinal10.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbClienteConsumidorFinal10.setText("Impressora Cozinha:");

        lbClienteConsumidorFinal11.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbClienteConsumidorFinal11.setText("Key:");

        jLabel23.setText("---------------------------------------------------------");

        lbClienteConsumidorFinal7.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbClienteConsumidorFinal7.setText("Teclado");

        buttonGroup11.add(rbNormal);
        rbNormal.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbNormal.setSelected(true);
        rbNormal.setText("Normal");
        rbNormal.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                rbNormalActionPerformed(evt);
            }
        });

        buttonGroup11.add(rbToutch);
        rbToutch.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbToutch.setText("Toutch");

        lbClienteConsumidorFinal12.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbClienteConsumidorFinal12.setText("Impressora 2:");

        lbClienteConsumidorFinal13.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbClienteConsumidorFinal13.setText("Qtd Stock");

        lbHoraAbertura.setText("Hora");

        cmbHoraComeco.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24" }));

        lbSeparadorAbertura.setText(":");

        cmbMinutoComeco.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));

        lbClienteConsumidorFinal14.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbClienteConsumidorFinal14.setText("Hora do Fecho Automático");

        jLabel5.setText("Hora");

        cmbHoraTermino.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24" }));

        jLabel6.setText(":");

        cmbMinitoTermino.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));

        lbClienteConsumidorFinal15.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbClienteConsumidorFinal15.setText("Fecho de Caixa");

        buttonGroup15.add(rbFechoCaixaNormal);
        rbFechoCaixaNormal.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbFechoCaixaNormal.setSelected(true);
        rbFechoCaixaNormal.setText("Normal");
        rbFechoCaixaNormal.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                rbFechoCaixaNormalActionPerformed(evt);
            }
        });

        buttonGroup15.add(rbFechoCaixaSimplificado);
        rbFechoCaixaSimplificado.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbFechoCaixaSimplificado.setText("Simplificado");

        lbClienteConsumidorFinal16.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbClienteConsumidorFinal16.setText("Enviar Email");

        buttonGroup16.add(rbSimEnviarEmail);
        rbSimEnviarEmail.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbSimEnviarEmail.setText("Sim");
        rbSimEnviarEmail.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                rbSimEnviarEmailActionPerformed(evt);
            }
        });

        buttonGroup16.add(rbNaoEnviarEmail);
        rbNaoEnviarEmail.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 12)); // NOI18N
        rbNaoEnviarEmail.setSelected(true);
        rbNaoEnviarEmail.setText("Nao");

        lbClienteConsumidorFinal17.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbClienteConsumidorFinal17.setText("Tipo de Ficha Técnica");

        buttonGroup9.add(rbFichaB);
        rbFichaB.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 10)); // NOI18N
        rbFichaB.setText("B ( As refeições são Serviços) - os ingredientes são descontados no stock");
        rbFichaB.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                rbFichaBActionPerformed(evt);
            }
        });

        buttonGroup9.add(rbFichaA);
        rbFichaA.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 10)); // NOI18N
        rbFichaA.setSelected(true);
        rbFichaA.setText("A ( As refeições são Stocáveis) - os ingrediente são descontados no stock quando haver entrada de pratos");
        rbFichaA.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                rbFichaAActionPerformed(evt);
            }
        });

        buttonGroup9.add(rbFichaNenhum);
        rbFichaNenhum.setFont(new java.awt.Font("Lucida Sans Typewriter", 0, 10)); // NOI18N
        rbFichaNenhum.setText("Nenhum");
        rbFichaNenhum.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                rbFichaNenhumActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout painelFichaTecnicaLayout = new javax.swing.GroupLayout(painelFichaTecnica);
        painelFichaTecnica.setLayout(painelFichaTecnicaLayout);
        painelFichaTecnicaLayout.setHorizontalGroup(
            painelFichaTecnicaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(painelFichaTecnicaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(painelFichaTecnicaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbClienteConsumidorFinal17)
                    .addComponent(rbFichaA)
                    .addComponent(rbFichaB)
                    .addComponent(rbFichaNenhum))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        painelFichaTecnicaLayout.setVerticalGroup(
            painelFichaTecnicaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(painelFichaTecnicaLayout.createSequentialGroup()
                .addComponent(lbClienteConsumidorFinal17)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rbFichaA)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rbFichaB, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rbFichaNenhum, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(lbClienteConsumidorFinal13, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbVizualisarStock)
                                .addGap(18, 18, 18)
                                .addComponent(rbNaoVizualisarStock))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(lbClienteConsumidorFinal3, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(35, 35, 35)
                                .addComponent(rbMostrar)
                                .addGap(18, 18, 18)
                                .addComponent(rbOcultar))
                            .addComponent(jLabel24, javax.swing.GroupLayout.PREFERRED_SIZE, 374, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbHoraComecoVendas)
                            .addComponent(lbClienteConsumidorFinal14)
                            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(jPanel4Layout.createSequentialGroup()
                                    .addComponent(jLabel5)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addComponent(cmbHoraTermino, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel6)
                                    .addGap(29, 29, 29)
                                    .addComponent(cmbMinitoTermino, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel4Layout.createSequentialGroup()
                                    .addComponent(lbHoraAbertura)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addComponent(cmbHoraComeco, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(32, 32, 32)
                                    .addComponent(lbSeparadorAbertura)
                                    .addGap(29, 29, 29)
                                    .addComponent(cmbMinutoComeco, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 362, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))))
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 356, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(lbClienteConsumidorFinal8, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbMultiArmazens)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbUniArmazem))
                            .addComponent(jLabel26, javax.swing.GroupLayout.PREFERRED_SIZE, 362, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(painelFichaTecnica, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel4Layout.createSequentialGroup()
                                        .addComponent(rbActivo)
                                        .addGap(18, 18, 18)
                                        .addComponent(rbDesactivo))
                                    .addComponent(lbClienteConsumidorFinal5, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel4Layout.createSequentialGroup()
                                        .addComponent(lbClienteConsumidorFinal16, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(rbSimEnviarEmail)
                                        .addGap(33, 33, 33)
                                        .addComponent(rbNaoEnviarEmail))
                                    .addGroup(jPanel4Layout.createSequentialGroup()
                                        .addComponent(lbClienteConsumidorFinal7, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(rbNormal)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(rbToutch))
                                    .addGroup(jPanel4Layout.createSequentialGroup()
                                        .addComponent(lbClienteConsumidorFinal15, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(rbFechoCaixaNormal)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(rbFechoCaixaSimplificado)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel4Layout.createSequentialGroup()
                                        .addComponent(jLabel31, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtProveniencia, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel4Layout.createSequentialGroup()
                                        .addComponent(lbClienteConsumidorFinal11, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtChaveMestre, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel4Layout.createSequentialGroup()
                                        .addComponent(lbClienteConsumidorFinal10, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtImpressoraCozinha, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel4Layout.createSequentialGroup()
                                        .addComponent(lbClienteConsumidorFinal12, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtImpressoraSala, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE)))))))
                .addGap(0, 11, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(rbMostrar)
                        .addComponent(rbOcultar))
                    .addComponent(lbClienteConsumidorFinal3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel24)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rbVizualisarStock)
                    .addComponent(rbNaoVizualisarStock)
                    .addComponent(lbClienteConsumidorFinal13, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lbHoraComecoVendas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbHoraAbertura)
                    .addComponent(cmbHoraComeco, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbSeparadorAbertura)
                    .addComponent(cmbMinutoComeco, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lbClienteConsumidorFinal14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cmbHoraTermino, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6)
                    .addComponent(cmbMinitoTermino, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel25)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(painelFichaTecnica, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lbClienteConsumidorFinal5, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rbActivo)
                    .addComponent(rbDesactivo))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel26)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbClienteConsumidorFinal8, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(rbMultiArmazens)
                    .addComponent(rbUniArmazem))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel23)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(rbNormal)
                            .addComponent(rbToutch)
                            .addComponent(lbClienteConsumidorFinal7, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(rbFechoCaixaNormal)
                            .addComponent(rbFechoCaixaSimplificado)
                            .addComponent(lbClienteConsumidorFinal15, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(rbSimEnviarEmail)
                            .addComponent(rbNaoEnviarEmail)
                            .addComponent(lbClienteConsumidorFinal16, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel31)
                            .addComponent(txtProveniencia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbClienteConsumidorFinal10, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtImpressoraCozinha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbClienteConsumidorFinal12, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtImpressoraSala, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbClienteConsumidorFinal11, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtChaveMestre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        jPanel7.setBackground(new java.awt.Color(0, 51, 102));
        jPanel7.setForeground(new java.awt.Color(255, 255, 255));

        jLabel19.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(255, 255, 255));
        jLabel19.setText("CONFIGURAÇÕES");

        cancelButton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/Logout 32x32.png"))); // NOI18N
        cancelButton.setText("Sair");
        cancelButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                cancelButtonActionPerformed(evt);
            }
        });

        okButton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/confirmacao.png"))); // NOI18N
        okButton.setText("Actualizar");
        okButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                okButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 475, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(okButton, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addComponent(cancelButton, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(128, 128, 128))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel19)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cancelButton, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(okButton, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(12, 12, 12))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /** Farmácia / Bens Alimentares: trabalhar ou não com lotes e validades (tb_dados_instituicao.usa_lotes). */
    private final javax.swing.JCheckBox ckUsaLotes = new javax.swing.JCheckBox( "Trabalhar com lotes e validades" );

    private void configurarLotes()
    {
        util.ui.Tema.Negocio n = util.ui.Tema.actual();
        String negocio = n == util.ui.Tema.Negocio.FARMACIA ? "Farmacia"
                : n == util.ui.Tema.Negocio.BENS_ALIMENTARES ? "Bens Alimentares" : "";
        boolean permite = comercial.controller.LoteProdutoUtil.negocioPermiteLotes( negocio );
        ckUsaLotes.setVisible( permite );
        ckUsaLotes.setOpaque( false );
        ckUsaLotes.setFont( new java.awt.Font( "Segoe UI", java.awt.Font.BOLD, 13 ) );
        ckUsaLotes.setToolTipText( "Sim: compras e vendas com número de lote e validade (FEFO). Não: o stock é só por quantidade." );
        if ( permite )
        {
            ckUsaLotes.setSelected( comercial.controller.LoteProdutoUtil.lotesActivos() );
        }
    }

    private void gravarLotes()
    {
        if ( !ckUsaLotes.isVisible() )
        {
            return;
        }
        try
        {
            comercial.controller.LoteProdutoUtil.definirLotesActivos( ckUsaLotes.isSelected() );
        }
        catch ( Exception e )
        {
            e.printStackTrace();
            util.ui.Mensagem.showMessageDialog( this, "Não foi possível gravar a opção dos lotes: " + e.getMessage() );
        }
    }

    private void okButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_okButtonActionPerformed
        gravarLotes();
        actulizar_dados();
    }//GEN-LAST:event_okButtonActionPerformed

    private void cancelButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelButtonActionPerformed
        dispose();
    }//GEN-LAST:event_cancelButtonActionPerformed

    /**
     * Closes the dialog
     */
    private void closeDialog(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_closeDialog

    }//GEN-LAST:event_closeDialog

    private void rbCIActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rbCIActionPerformed
    {//GEN-HEADEREND:event_rbCIActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbCIActionPerformed

    private void rbVizualisarStockActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rbVizualisarStockActionPerformed
    {//GEN-HEADEREND:event_rbVizualisarStockActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbVizualisarStockActionPerformed

    private void rbNormalActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rbNormalActionPerformed
    {//GEN-HEADEREND:event_rbNormalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbNormalActionPerformed

    private void rbMultiArmazensActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rbMultiArmazensActionPerformed
    {//GEN-HEADEREND:event_rbMultiArmazensActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbMultiArmazensActionPerformed

    private void rbSimDoisPrecosActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rbSimDoisPrecosActionPerformed
    {//GEN-HEADEREND:event_rbSimDoisPrecosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbSimDoisPrecosActionPerformed

    private void rbSimActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rbSimActionPerformed
    {//GEN-HEADEREND:event_rbSimActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbSimActionPerformed

    private void rbSim_lugarActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rbSim_lugarActionPerformed
    {//GEN-HEADEREND:event_rbSim_lugarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbSim_lugarActionPerformed

    private void rbFechoCaixaNormalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbFechoCaixaNormalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbFechoCaixaNormalActionPerformed

    private void rbSimEnviarEmailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbSimEnviarEmailActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbSimEnviarEmailActionPerformed

    private void rbFichaAActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rbFichaAActionPerformed
    {//GEN-HEADEREND:event_rbFichaAActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbFichaAActionPerformed

    private void rbFichaBActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rbFichaBActionPerformed
    {//GEN-HEADEREND:event_rbFichaBActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbFichaBActionPerformed

    private void rbFichaNenhumActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rbFichaNenhumActionPerformed
    {//GEN-HEADEREND:event_rbFichaNenhumActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbFichaNenhumActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main( String args[] )
    {
        java.awt.EventQueue.invokeLater( new Runnable()
        {
            public void run()
            {
                ConfiguracoesVisao dialog = new ConfiguracoesVisao( new javax.swing.JFrame(), true );
                dialog.addWindowListener( new java.awt.event.WindowAdapter()
                {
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
    private javax.swing.JTextArea TxtAObsFT;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup buttonGroup10;
    private javax.swing.ButtonGroup buttonGroup11;
    private javax.swing.ButtonGroup buttonGroup12;
    private javax.swing.ButtonGroup buttonGroup13;
    private javax.swing.ButtonGroup buttonGroup14;
    private javax.swing.ButtonGroup buttonGroup15;
    private javax.swing.ButtonGroup buttonGroup16;
    private javax.swing.ButtonGroup buttonGroup17;
    private javax.swing.ButtonGroup buttonGroup2;
    private javax.swing.ButtonGroup buttonGroup3;
    private javax.swing.ButtonGroup buttonGroup4;
    private javax.swing.ButtonGroup buttonGroup5;
    private javax.swing.ButtonGroup buttonGroup6;
    private javax.swing.ButtonGroup buttonGroup7;
    private javax.swing.ButtonGroup buttonGroup8;
    private javax.swing.ButtonGroup buttonGroup9;
    private javax.swing.JButton cancelButton;
    private javax.swing.JComboBox<String> cmbHoraComeco;
    private javax.swing.JComboBox<String> cmbHoraTermino;
    private javax.swing.JComboBox<String> cmbMinitoTermino;
    private javax.swing.JComboBox<String> cmbMinutoComeco;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lbClienteConsumidorFinal1;
    private javax.swing.JLabel lbClienteConsumidorFinal10;
    private javax.swing.JLabel lbClienteConsumidorFinal11;
    private javax.swing.JLabel lbClienteConsumidorFinal12;
    private javax.swing.JLabel lbClienteConsumidorFinal13;
    private javax.swing.JLabel lbClienteConsumidorFinal14;
    private javax.swing.JLabel lbClienteConsumidorFinal15;
    private javax.swing.JLabel lbClienteConsumidorFinal16;
    private javax.swing.JLabel lbClienteConsumidorFinal17;
    private javax.swing.JLabel lbClienteConsumidorFinal2;
    private javax.swing.JLabel lbClienteConsumidorFinal3;
    private javax.swing.JLabel lbClienteConsumidorFinal5;
    private javax.swing.JLabel lbClienteConsumidorFinal6;
    private javax.swing.JLabel lbClienteConsumidorFinal7;
    private javax.swing.JLabel lbClienteConsumidorFinal8;
    private javax.swing.JLabel lbClienteConsumidorFinal9;
    private javax.swing.JLabel lbHoraAbertura;
    private javax.swing.JLabel lbHoraComecoVendas;
    private javax.swing.JLabel lbSeparadorAbertura;
    private javax.swing.JButton okButton;
    private javax.swing.JPanel painelFichaTecnica;
    private javax.swing.JRadioButton rbA4;
    private javax.swing.JRadioButton rbA5;
    private javax.swing.JRadioButton rbA6;
    public static javax.swing.JRadioButton rbA6V;
    private javax.swing.JRadioButton rbA6_O;
    private javax.swing.JRadioButton rbA7;
    public static javax.swing.JRadioButton rbActivar;
    public static javax.swing.JRadioButton rbActivo;
    private javax.swing.JRadioButton rbCB;
    private javax.swing.JRadioButton rbCI;
    private javax.swing.JRadioButton rbCM;
    public static javax.swing.JRadioButton rbDesactivar;
    public static javax.swing.JRadioButton rbDesactivo;
    public static javax.swing.JRadioButton rbFactura;
    public static javax.swing.JRadioButton rbFacturaProforma;
    public static javax.swing.JRadioButton rbFacturaRecibo;
    public static javax.swing.JRadioButton rbFechoCaixaNormal;
    public static javax.swing.JRadioButton rbFechoCaixaSimplificado;
    public static javax.swing.JRadioButton rbFichaA;
    public static javax.swing.JRadioButton rbFichaB;
    public static javax.swing.JRadioButton rbFichaNenhum;
    public static javax.swing.JRadioButton rbGuiaTransporte;
    public static javax.swing.JRadioButton rbMostrar;
    public static javax.swing.JRadioButton rbMultiArmazens;
    public static javax.swing.JRadioButton rbNao;
    public static javax.swing.JRadioButton rbNaoEnviarEmail;
    public static javax.swing.JRadioButton rbNaoUmPreco;
    public static javax.swing.JRadioButton rbNaoVizualisarStock;
    public static javax.swing.JRadioButton rbNao_lugar;
    public static javax.swing.JRadioButton rbNormal;
    public static javax.swing.JRadioButton rbOcultar;
    private javax.swing.JRadioButton rbS_A6;
    private javax.swing.JRadioButton rbS_A6_O;
    public static javax.swing.JRadioButton rbSim;
    public static javax.swing.JRadioButton rbSimDoisPrecos;
    public static javax.swing.JRadioButton rbSimEnviarEmail;
    public static javax.swing.JRadioButton rbSim_lugar;
    public static javax.swing.JRadioButton rbToutch;
    public static javax.swing.JRadioButton rbUniArmazem;
    public static javax.swing.JRadioButton rbVizualisarStock;
    private javax.swing.JSpinner spnCopia;
    private javax.swing.JTextField txtChaveMestre;
    private javax.swing.JTextField txtImpressoraCozinha;
    private javax.swing.JTextField txtImpressoraSala;
    private javax.swing.JTextField txtPrazoFT;
    private javax.swing.JTextField txtPrazoProforma;
    private javax.swing.JTextField txtProveniencia;
    // End of variables declaration//GEN-END:variables

    private void mostrar_dados()
    {
        dadoIntituicao = dadoIntituicaoDao.findTbDadosInstituicao( 1 );

//        txtNome.setText( dadoIntituicao.getNome() );
//        txtTelefone.setText( dadoIntituicao.getTelefone() );
//        txtNIF.setText( dadoIntituicao.getNif() );
//        txtEmail.setText( dadoIntituicao.getEmail() );
//        txtEndereco.setText( dadoIntituicao.getEnderecos() );
//        txtConta1.setText( dadoIntituicao.getContaBancaria1() );
//        txtConta2.setText( dadoIntituicao.getContaBancaria2() );
//        txtConta3.setText( dadoIntituicao.getContaBancaria3() );
//        txtIban1.setText( dadoIntituicao.getContaBancaria4() );
//        txtIban2.setText( dadoIntituicao.getContaBancaria5() );
//        txtIban3.setText( dadoIntituicao.getContaBancaria6() );
//        txt_director_geral.setText( dadoIntituicao.getDirectorGeral() );
        txtPrazoFT.setText( dadoIntituicao.getPrazoFt() );
        txtPrazoProforma.setText( String.valueOf( dadoIntituicao.getPrazoProforma() ) );
        TxtAObsFT.setText( dadoIntituicao.getObsFt() );
//        txtConta4.setText( dadoIntituicao.getContaBancaria7() );
//        txtIban4.setText( dadoIntituicao.getContaBancaria8() );
        txtProveniencia.setText( dadoIntituicao.getLocalCarregamento() );
        txtImpressoraCozinha.setText( dadoIntituicao.getImpressoraCozinha() );
        txtImpressoraSala.setText( dadoIntituicao.getImpressoraSala() );
        txtChaveMestre.setText( dadoIntituicao.getChaveMestre() );
//        txt_obs.setText( dadoIntituicao.getObsDevolucao() );
//        txtSlogan.setText( dadoIntituicao.getSlogan() );
//        cmb_regime.setSelectedItem( dadoIntituicao.getRegime() );

        setFolhaImpressora( dadoIntituicao.getImpressora() );
        setFocusTextField( dadoIntituicao.getFoco() );
        setDocPadrao( dadoIntituicao.getDocpadrao() );
        setActivarVias( dadoIntituicao.getDesactivarvias() );
        setDesactivarLugares( dadoIntituicao.getDesactivarLugares() );
//        setEditarPrecos(dadoIntituicao.getEditarPreco() );
        setTranstorno( dadoIntituicao.getTranstorno() );
        setActivarDesconto( dadoIntituicao.getDescontoFinanceiro() );
        setAnoEconomico( dadoIntituicao.getAnoEconomico() );
        setPermissao( dadoIntituicao.getAlterarPreco(), rbPermitirPreco, rbBloquearPreco );
        setPermissao( dadoIntituicao.getAlterarIva(), rbPermitirIva, rbBloquearIva );
        setPermissao( dadoIntituicao.getAlterarDescricao(), rbPermitirDescricao, rbBloquearDescricao );
        setPermissao( dadoIntituicao.getAlterarDesconto(), rbPermitirDesconto, rbBloquearDesconto );
        if ( "Abrir".equalsIgnoreCase( dadoIntituicao.getSegundoMonitor() == null ? "" : dadoIntituicao.getSegundoMonitor().trim() ) )
        {
            rbAbrirMonitor.setSelected( true );
        }
        else
        {
            rbEsconderMonitor.setSelected( true );
        }
        txtImpressoraCaixa.setText( dadoIntituicao.getImpressoraCaixa() == null ? "" : dadoIntituicao.getImpressoraCaixa() );
        setVizualisarStock( dadoIntituicao.getVizualisarStock() );
        setTipoFechoCaixa( dadoIntituicao.getTipoFechoCaixa() );
        setEnviarEmail( dadoIntituicao.getEnviarEmail() );
//        setActivarNegocio( dadoIntituicao.getNegocio() );
        setActivarTeclado( dadoIntituicao.getTeclado() );
        setArmazem( dadoIntituicao.getConfigArmazens() );
        setUsarDoisPrecos( dadoIntituicao.getUsarDoisPrecos() );

        int numero_copia = ( dadoIntituicao.getNumeroVias() == null ) ? 0 : dadoIntituicao.getNumeroVias();
        spnCopia.setModel( CfMethodsSwing.criarSpinnerDoubleModel( 1, 3, numero_copia ) );

        setHoras( dadoIntituicao );

        if ( dadoIntituicao.getNegocio().equals( "Restaurante" ) )
        {
            painelFichaTecnica.setVisible( true );
        }
        else
        {
            painelFichaTecnica.setVisible( false );
        }
        montarFichaTecnica();

    }

    private void actulizar_dados()
    {

        dadoIntituicao = dadoIntituicaoDao.findTbDadosInstituicao( 1 );

//        dadoIntituicao.setNome( txtNome.getText() );
//        dadoIntituicao.setTelefone( txtTelefone.getText() );
//        dadoIntituicao.setNif( txtNIF.getText() );
//        dadoIntituicao.setEmail( txtEmail.getText() );
//        dadoIntituicao.setEnderecos( txtEndereco.getText() );
//
//        dadoIntituicao.setContaBancaria1( txtConta1.getText() );
//        dadoIntituicao.setContaBancaria4( txtIban1.getText() );
//        dadoIntituicao.setContaBancaria2( txtConta2.getText() );
//        dadoIntituicao.setContaBancaria5( txtIban2.getText() );
//        dadoIntituicao.setContaBancaria3( txtConta3.getText() );
//        dadoIntituicao.setContaBancaria6( txtIban3.getText() );
//        dadoIntituicao.setContaBancaria7( txtConta4.getText() );
//        dadoIntituicao.setContaBancaria8( txtIban4.getText() );
//        dadoIntituicao.setObsDevolucao( txt_obs.getText() );
//        dadoIntituicao.setSlogan( txtSlogan.getText() );
        dadoIntituicao.setImpressoraCozinha( txtImpressoraCozinha.getText() );
        dadoIntituicao.setImpressoraSala( txtImpressoraSala.getText() );
        dadoIntituicao.setChaveMestre( txtChaveMestre.getText() );
//        dadoIntituicao.setRegime( cmb_regime.getSelectedItem().toString() );
//
//        dadoIntituicao.setDirectorGeral( txt_director_geral.getText() );
        dadoIntituicao.setPrazoFt( txtPrazoFT.getText() );
        dadoIntituicao.setPrazoProforma( (int) Integer.parseInt( txtPrazoProforma.getText() ) );
        dadoIntituicao.setObsFt( TxtAObsFT.getText() );
        dadoIntituicao.setImpressora( getFolhaImpressora() );
        dadoIntituicao.setFoco( getFocusTextField() );
        dadoIntituicao.setDocpadrao( getDocPadrao() );
        dadoIntituicao.setDesactivarvias( getDesactivarvias() );
        dadoIntituicao.setDesactivarLugares( getDesactivarLugares() );
//        dadoIntituicao.setEditarPreco(getEditarPrecos() );
        dadoIntituicao.setDescontoFinanceiro( getDescontoFinanceiro() );
        dadoIntituicao.setAnoEconomico( getAnoEconomico() );
        dadoIntituicao.setVizualisarStock( getAVizualisarStock() );
        dadoIntituicao.setTipoFechoCaixa( getTipoFechoCaixa() );
        dadoIntituicao.setEnviarEmail( getEnviarEmail() );
        dadoIntituicao.setTranstorno( getTranstornos() );
//        dadoIntituicao.setNegocio( getNegocio() );
        dadoIntituicao.setTeclado( getTeclado() );
        dadoIntituicao.setConfigArmazens( getArmazem() );
        dadoIntituicao.setUsarDoisPrecos( getUsarDoisPrecos() );
        dadoIntituicao.setNumeroVias( (int) Double.parseDouble( spnCopia.getValue().toString() ) );
        dadoIntituicao.setLocalCarregamento( txtProveniencia.getText() );
        dadoIntituicao.setAlterarPreco( getPermissao( rbBloquearPreco ) );
        dadoIntituicao.setAlterarIva( getPermissao( rbBloquearIva ) );
        dadoIntituicao.setAlterarDescricao( getPermissao( rbBloquearDescricao ) );
        dadoIntituicao.setAlterarDesconto( getPermissao( rbBloquearDesconto ) );
        dadoIntituicao.setSegundoMonitor( rbAbrirMonitor.isSelected() ? "Abrir" : "Esconder" );
        dadoIntituicao.setImpressoraCaixa( txtImpressoraCaixa.getText().trim() );

        if ( dadoIntituicao.getNegocio().equals( "Lavandaria" ) )
        {
            if ( validarHora( cmbHoraComeco, cmbHoraTermino ) )
            {
                dadoIntituicao.setHoraComecoVenda( getData( cmbHoraComeco, cmbMinutoComeco ) );
                dadoIntituicao.setHoraTerminoVenda( getData( cmbHoraTermino, cmbMinitoTermino ) );
            }
            else
            {
                return;
            }
        }
        try
        {
            dadoIntituicaoDao.edit( dadoIntituicao );
            if ( painelFichaTecnica.isVisible() && cmbCozinha.getSelectedIndex() >= 0 )
            {
                comercial.restaurante.FichaConsumo.gravarConfiguracao( util.BDConexao.getInstancia().getConnectionAtiva(),
                        codigosArmazem.get( cmbCozinha.getSelectedIndex() ), rbBloquearFalta.isSelected() );
            }
            util.ui.Mensagem.showMessageDialog( null, "Dados configurados com sucesso!...." );
        }
        catch ( Exception e )
        {
            util.ui.Mensagem.showMessageDialog( null, "Falha ao tentar configurar os dados", "AVISO", JOptionPane.WARNING_MESSAGE );
        }

    }

    private String getFolhaImpressora()
    {
        return rbA6.isSelected() ? "A6"
                : rbA6_O.isSelected() ? "A6_O"
                : rbS_A6_O.isSelected() ? "S_A6_O"
                : rbS_A6.isSelected() ? "S_A6"
                : rbA5.isSelected() ? "A5"
                : rbA6V.isSelected() ? "A6V"
                : rbA4.isSelected() ? "A4" : "A7";

    }

    private String getFocusTextField()
    {
        return rbCI.isSelected() ? "Codigo Interno" : "Codigo de Barra";
    }

    //AQUI
    private String getDocPadrao()
    {
        return rbFacturaRecibo.isSelected() ? "Factura/Recibo"
                : rbFactura.isSelected() ? "Factura"
                : rbFacturaProforma.isSelected() ? "Factura-Proforma" : "Guia de Transporte";
    }
//    private String getDocPadrao()
//    {
//        return rbFacturaRecibo.isSelected() ? "Factura/Recibo" : "Factura";
//    }

    private String getDesactivarvias()
    {
        return rbSim.isSelected() ? "Sim" : "Nao";
    }

    private String getDesactivarLugares()
    {
        return rbSim_lugar.isSelected() ? "Sim" : "Nao";
    }

//    private String getEditarPrecos()
//    {
//        return jRadioButtonNaoEditar.isSelected() ? "Nao" : "Sim";
//    }
    private String getTranstornos()
    {
        return rbActivo.isSelected() ? "Activo" : "Desactivo";
    }

    private String getDescontoFinanceiro()
    {
        return rbActivar.isSelected() ? "Activar" : "Desactivar";
    }

    private String getAnoEconomico()
    {
        return rbOcultar.isSelected() ? "Ocultar" : "Mostrar";
    }

    private String getAVizualisarStock()
    {
        return rbVizualisarStock.isSelected() ? "Vizualisar Stock" : "Nao Vizualisar Stock";
    }

    private String getTipoFechoCaixa()
    {
        return rbFechoCaixaNormal.isSelected() ? "Normal" : "Simplificado";
    }

    private String getEnviarEmail()
    {
        return rbNaoEnviarEmail.isSelected() ? "Nao" : "Sim";
    }

//    private String getNegocio()
//    {
//        return rbComercial.isSelected() ? "Comercial" : "Oficina";
//    }
    private String getTeclado()
    {
        return rbNormal.isSelected() ? "Normal" : "Toutch";
    }

    private String getArmazem()
    {
        return rbMultiArmazens.isSelected() ? "Multi_armazem" : "Uni_armazem";
    }

    private String getUsarDoisPrecos()
    {
        return rbNaoUmPreco.isSelected() ? "nao" : "sim";
    }

//    private String getInteiro()
//    {
//        return rbA6V.isSelected() ? "Sem Virgula" : "Com Virgula";
//    }
//
//    private void getDocPadrao( String documento )
//    {
//        if ( documento.equalsIgnoreCase( "Factura/Recibo" ) )
//        {
//            rbFacturaRecibo.setSelected( true );
//            rbFactura.setSelected( false );
//            rbFacturaProforma.setSelected( false );
//        }
//        else if ( documento.equalsIgnoreCase( "Factura" ) )
//        {
//            rbFactura.setSelected( true );
//            rbFacturaRecibo.setSelected( false );
//            rbFacturaProforma.setSelected( false );
//        }
//        else
//        {
//            rbFacturaProforma.setSelected( true );
//            rbFacturaRecibo.setSelected( false );
//            rbFactura.setSelected( false );
//        }
//    }
    private void setFolhaImpressora( String folha )
    {
        if ( folha.equalsIgnoreCase( "A6" ) )
        {
            rbA6.setSelected( true );
            rbA4.setSelected( false );
            rbA5.setSelected( false );
            rbA7.setSelected( false );
            rbS_A6.setSelected( false );
            rbA6V.setSelected( false );
            rbA6_O.setSelected( false );
            rbS_A6_O.setSelected( false );
        }
        else if ( folha.equalsIgnoreCase( "A6_O" ) )
        {
            rbA6_O.setSelected( true );
            rbA6.setSelected( false );
            rbA4.setSelected( false );
            rbA5.setSelected( false );
            rbA7.setSelected( false );
            rbS_A6.setSelected( false );
            rbA6V.setSelected( false );
            rbS_A6_O.setSelected( false );
        }
        else if ( folha.equalsIgnoreCase( "S_A6_O" ) )
        {
            rbS_A6_O.setSelected( true );
            rbA6_O.setSelected( false );
            rbA6.setSelected( false );
            rbA4.setSelected( false );
            rbA5.setSelected( false );
            rbA7.setSelected( false );
            rbS_A6.setSelected( false );
            rbA6V.setSelected( false );
        }
        else if ( folha.equalsIgnoreCase( "S_A6" ) )
        {
            rbS_A6.setSelected( true );
            rbA6.setSelected( false );
            rbA4.setSelected( false );
            rbA5.setSelected( false );
            rbA7.setSelected( false );
            rbA6V.setSelected( false );
            rbA6_O.setSelected( false );
            rbS_A6_O.setSelected( false );
        }
        else if ( folha.equalsIgnoreCase( "A7" ) )
        {
            rbA7.setSelected( true );
            rbA4.setSelected( false );
            rbA5.setSelected( false );
            rbA6.setSelected( false );
            rbS_A6.setSelected( false );
            rbA6V.setSelected( false );
            rbA6_O.setSelected( false );
            rbS_A6_O.setSelected( false );
        }
        else if ( folha.equalsIgnoreCase( "A5" ) )
        {
            rbA5.setSelected( true );
            rbA4.setSelected( false );
            rbA7.setSelected( false );
            rbA6.setSelected( false );
            rbS_A6.setSelected( false );
            rbA6V.setSelected( false );
            rbA6_O.setSelected( false );
            rbS_A6_O.setSelected( false );
        }
        else if ( folha.equalsIgnoreCase( "A6V" ) )
        {
            rbA6V.setSelected( true );
            rbA5.setSelected( false );
            rbA4.setSelected( false );
            rbA7.setSelected( false );
            rbA6.setSelected( false );
            rbS_A6.setSelected( false );
            rbA6_O.setSelected( false );
            rbS_A6_O.setSelected( false );
        }
        else
        {
            rbA4.setSelected( true );
            rbA6.setSelected( false );
            rbA5.setSelected( false );
            rbA7.setSelected( false );
            rbS_A6.setSelected( false );
            rbA6V.setSelected( false );
            rbA6_O.setSelected( false );
            rbS_A6_O.setSelected( false );
        }
    }

    private void setFocusTextField( String focus )
    {
        if ( focus.equalsIgnoreCase( "Codigo Interno" ) )
        {
            rbCI.setSelected( true );
            rbCB.setSelected( false );
            rbCM.setSelected( false );
//            ProdutoVisao.bloquearCampoCodBarra();
        }
        else if ( focus.equalsIgnoreCase( "Codigo de Barra" ) )
        {
            rbCI.setSelected( false );
            rbCB.setSelected( true );
            rbCM.setSelected( false );
//            ProdutoVisao.bloquearCampoCodBarra();
        }
        else
        {
            rbCM.setSelected( true );
            rbCB.setSelected( false );
            rbCI.setSelected( false );
        }
    }

    private void setDocPadrao( String documento )
    {
        if ( documento.equalsIgnoreCase( "Factura/Recibo" ) )
        {
            rbFacturaRecibo.setSelected( true );
            rbFactura.setSelected( false );
            rbFacturaProforma.setSelected( false );
            rbGuiaTransporte.setSelected( false );
        }
        else if ( documento.equalsIgnoreCase( "Factura" ) )
        {
            rbFactura.setSelected( true );
            rbFacturaRecibo.setSelected( false );
            rbFacturaProforma.setSelected( false );
            rbGuiaTransporte.setSelected( false );
        }
        else if ( documento.equalsIgnoreCase( "Factura-Proforma" ) )
        {
            rbFacturaProforma.setSelected( true );
            rbFacturaRecibo.setSelected( false );
            rbFactura.setSelected( false );
            rbGuiaTransporte.setSelected( false );
        }
        else
        {
            rbGuiaTransporte.setSelected( true );
            rbFacturaProforma.setSelected( false );
            rbFacturaRecibo.setSelected( false );
            rbFactura.setSelected( false );
        }
    }

    private void setActivarVias( String activarvias )
    {
        if ( activarvias.equalsIgnoreCase( "Sim" ) )
        {
            rbSim.setSelected( true );
            rbNao.setSelected( false );
        }
        else
        {
            rbNao.setSelected( true );
            rbSim.setSelected( false );
        }
    }

    private void setDesactivarLugares( String desactivarLugares )
    {
        if ( desactivarLugares.equalsIgnoreCase( "Sim" ) )
        {
            rbSim_lugar.setSelected( true );
            rbNao_lugar.setSelected( false );
        }
        else
        {
            rbNao_lugar.setSelected( true );
            rbSim_lugar.setSelected( false );
        }
    }

//    private void setEditarPrecos( String editarPrecos )
//    {
//        if ( editarPrecos.equalsIgnoreCase( "true" ) )
//        {
//            jRadioButtonSimEditar.setSelected( true );
//
//        }
//    }
    private void setTranstorno( String transtorno )
    {
        if ( transtorno.equalsIgnoreCase( "Activo" ) )
        {
            rbActivo.setSelected( true );
            rbDesactivo.setSelected( false );
        }
        else
        {
            rbDesactivo.setSelected( true );
            rbActivo.setSelected( false );
        }
    }

    /**
     * O tipo A/B passou para cada ficha técnica (feito na hora ou em lote). Aqui
     * fica só o que é igual para todas: de que armazém saem os ingredientes e o
     * que fazer quando faltam.
     */
    private void montarFichaTecnica()
    {
        lbClienteConsumidorFinal17.setText( "Ficha técnica" );
        rbAvisarFalta.setText( "Avisar e deixar vender" );
        rbBloquearFalta.setText( "Não deixar vender" );
        rbAvisarFalta.setFont( rbFichaA.getFont() );
        rbBloquearFalta.setFont( rbFichaA.getFont() );
        javax.swing.ButtonGroup g = new javax.swing.ButtonGroup();
        g.add( rbAvisarFalta );
        g.add( rbBloquearFalta );
        rbAvisarFalta.setSelected( true );
        try
        {
            java.sql.Connection cn = util.BDConexao.getInstancia().getConnectionAtiva();
            int actual = comercial.restaurante.FichaConsumo.armazemCozinha( cn );
            try ( java.sql.Statement st = cn.createStatement();
                    java.sql.ResultSet rs = st.executeQuery( "SELECT codigo, designacao FROM tb_armazem ORDER BY codigo" ) )
            {
                while ( rs.next() )
                {
                    codigosArmazem.add( rs.getInt( 1 ) );
                    cmbCozinha.addItem( rs.getString( 2 ) );
                }
            }
            cmbCozinha.setSelectedIndex( codigosArmazem.indexOf( actual ) );
            rbBloquearFalta.setSelected( comercial.restaurante.FichaConsumo.bloqueiaSemStock( cn ) );
        }
        catch ( java.sql.SQLException e )
        {
            e.printStackTrace();
        }
        painelFichaTecnica.removeAll();
        painelFichaTecnica.setLayout( new java.awt.GridLayout( 0, 1, 0, 3 ) );
        painelFichaTecnica.add( lbClienteConsumidorFinal17 );
        painelFichaTecnica.add( new javax.swing.JLabel( "Armazém da cozinha (de onde saem os ingredientes)" ) );
        painelFichaTecnica.add( cmbCozinha );
        painelFichaTecnica.add( new javax.swing.JLabel( "Quando faltam ingredientes" ) );
        painelFichaTecnica.add( rbAvisarFalta );
        painelFichaTecnica.add( rbBloquearFalta );
    }

    private void setActivarDesconto( String desconto_financeiro )
    {
        if ( desconto_financeiro.equalsIgnoreCase( "Activar" ) )
        {
            rbActivar.setSelected( true );
            rbDesactivar.setSelected( false );
        }
        else
        {
            rbDesactivar.setSelected( true );
            rbActivar.setSelected( false );
        }
    }

    private void setVizualisarStock( String stock )
    {
        if ( stock.equalsIgnoreCase( "Vizualisar Stock" ) )
        {
            rbVizualisarStock.setSelected( true );
            rbNaoVizualisarStock.setSelected( false );
        }
        else
        {
            rbNaoVizualisarStock.setSelected( true );
            rbVizualisarStock.setSelected( false );
        }
    }

    private void setTipoFechoCaixa( String tipoFechoCaixa )
    {
        if ( tipoFechoCaixa.equalsIgnoreCase( "Normal" ) )
        {
            rbFechoCaixaNormal.setSelected( true );
            rbFechoCaixaSimplificado.setSelected( false );
        }
        else
        {
            rbFechoCaixaSimplificado.setSelected( true );
            rbFechoCaixaNormal.setSelected( false );
        }
    }

    private void setEnviarEmail( String enviarEmail )
    {
        if ( enviarEmail.equalsIgnoreCase( "Nao" ) )
        {
            rbNaoEnviarEmail.setSelected( true );
            rbSimEnviarEmail.setSelected( false );
        }
        else
        {
            rbSimEnviarEmail.setSelected( true );
            rbNaoEnviarEmail.setSelected( false );
        }
    }

    // ------------------------------------------------------------------
    // Permissões da tabela de vendas (tb_dados_instituicao):
    // alterar_preco, alterar_iva e alterar_descricao -> 'Permitir' / 'Bloquear'
    // ------------------------------------------------------------------
    private final javax.swing.JRadioButton rbPermitirPreco = new javax.swing.JRadioButton( "Permitir" );
    private final javax.swing.JRadioButton rbBloquearPreco = new javax.swing.JRadioButton( "Bloquear" );
    private final javax.swing.JRadioButton rbPermitirIva = new javax.swing.JRadioButton( "Permitir" );
    private final javax.swing.JRadioButton rbBloquearIva = new javax.swing.JRadioButton( "Bloquear" );
    private final javax.swing.JRadioButton rbPermitirDescricao = new javax.swing.JRadioButton( "Permitir" );
    private final javax.swing.JRadioButton rbBloquearDescricao = new javax.swing.JRadioButton( "Bloquear" );
    private final javax.swing.JRadioButton rbPermitirDesconto = new javax.swing.JRadioButton( "Permitir" );
    private final javax.swing.JRadioButton rbBloquearDesconto = new javax.swing.JRadioButton( "Bloquear" );
    // restaurante: ecrã do cliente no segundo monitor e impressora da gaveta
    private final javax.swing.JRadioButton rbAbrirMonitor = new javax.swing.JRadioButton( "Abrir" );
    private final javax.swing.JRadioButton rbEsconderMonitor = new javax.swing.JRadioButton( "Esconder" );
    private final javax.swing.JTextField txtImpressoraCaixa = new javax.swing.JTextField();

    /**
     * Acrescenta as linhas "Alterar Preço / IVA / Descrição / Desconto:
     * Permitir / Bloquear" no painel "Outras Configurações", no lugar da
     * etiqueta lbHoraComecoVendas (sempre escondida). Feito aqui e não no
     * initComponents para não mexer no código gerado pelo editor visual.
     */
    private void montarOpcoesTabelaVendas()
    {
        javax.swing.JPanel painel = new javax.swing.JPanel( new java.awt.GridLayout( 0, 1, 0, 2 ) );
        painel.setOpaque( false );
        painel.add( criarLinhaPermissao( "Alterar Preço:", rbPermitirPreco, rbBloquearPreco ) );
        painel.add( criarLinhaPermissao( "Alterar IVA:", rbPermitirIva, rbBloquearIva ) );
        painel.add( criarLinhaPermissao( "Alterar Descrição:", rbPermitirDescricao, rbBloquearDescricao ) );
        painel.add( criarLinhaPermissao( "Alterar Desconto:", rbPermitirDesconto, rbBloquearDesconto ) );
        painel.add( criarLinhaPermissao( "Segundo monitor:", rbAbrirMonitor, rbEsconderMonitor ) );
        rbEsconderMonitor.setSelected( true );
        rbAbrirMonitor.setToolTipText( "Gestão de mesas: mostra ao cliente os pratos e o total num segundo monitor" );
        painel.add( criarLinhaCampo( "Impressora caixa:", txtImpressoraCaixa,
                "Impressora de talões ligada à gaveta do dinheiro (vazio: a predefinida do Windows)" ) );

        ( (javax.swing.GroupLayout) jPanel4.getLayout() ).replace( lbHoraComecoVendas, painel );
        // o tamanho da janela é dado por montarLayoutResponsivo (FormularioWeb.ajustar)
    }

    /**
     * Esconde os separadores feitos de traços e põe opções, títulos e caixas de
     * escolha com a mesma letra (o .form misturava Lucida, Tahoma e letra de
     * máquina). Os componentes, eventos e regras não mudam.
     */
    private static void uniformizarAspecto( java.awt.Container raiz )
    {
        for ( java.awt.Component c : raiz.getComponents() )
        {
            if ( c instanceof javax.swing.JLabel )
            {
                javax.swing.JLabel l = ( javax.swing.JLabel ) c;
                String t = l.getText() == null ? "" : l.getText().trim();
                if ( !t.isEmpty() && t.matches( "[-_=\\s]+" ) )
                {
                    l.setVisible( false );
                }
                else if ( !t.isEmpty() )
                {
                    l.setFont( util.ui.EstiloUI.FONTE_NEGRITO.deriveFont( 12.5f ) );
                    l.setForeground( util.ui.ComponentesWeb.TEXTO );
                }
            }
            else if ( c instanceof javax.swing.JRadioButton || c instanceof javax.swing.JCheckBox )
            {
                c.setFont( util.ui.EstiloUI.FONTE.deriveFont( 12.5f ) );
                ( ( javax.swing.JComponent ) c ).setOpaque( false );
            }
            else if ( c instanceof javax.swing.JComboBox )
            {
                c.setFont( util.ui.EstiloUI.FONTE.deriveFont( 12.5f ) );
            }
            if ( c instanceof java.awt.Container && !( c instanceof javax.swing.JComboBox )
                    && !( c instanceof javax.swing.JSpinner ) )
            {
                uniformizarAspecto( ( java.awt.Container ) c );
            }
        }
    }

    private javax.swing.JPanel criarLinhaCampo( String titulo, javax.swing.JTextField campo, String dica )
    {
        javax.swing.JLabel etiqueta = new javax.swing.JLabel( titulo );
        etiqueta.setFont( lbClienteConsumidorFinal3.getFont() );
        etiqueta.setPreferredSize( new java.awt.Dimension( 158, etiqueta.getPreferredSize().height ) );
        campo.setFont( txtImpressoraSala.getFont() );
        campo.setPreferredSize( new java.awt.Dimension( 177, txtImpressoraSala.getPreferredSize().height ) );
        campo.setToolTipText( dica );
        javax.swing.JPanel linha = new javax.swing.JPanel( new java.awt.FlowLayout( java.awt.FlowLayout.LEFT, 0, 0 ) );
        linha.setOpaque( false );
        linha.add( etiqueta );
        linha.add( campo );
        return linha;
    }

    private javax.swing.JPanel criarLinhaPermissao( String titulo,
            javax.swing.JRadioButton rbPermitir, javax.swing.JRadioButton rbBloquear )
    {
        javax.swing.ButtonGroup grupo = new javax.swing.ButtonGroup();
        grupo.add( rbPermitir );
        grupo.add( rbBloquear );
        java.awt.Font fonteOpcao = rbOcultar.getFont();
        rbPermitir.setFont( fonteOpcao );
        rbBloquear.setFont( fonteOpcao );
        rbPermitir.setSelected( true );

        javax.swing.JLabel etiqueta = new javax.swing.JLabel( titulo );
        etiqueta.setFont( lbClienteConsumidorFinal3.getFont() );
        etiqueta.setPreferredSize( new java.awt.Dimension( 158, etiqueta.getPreferredSize().height ) );

        javax.swing.JPanel linha = new javax.swing.JPanel( new java.awt.FlowLayout( java.awt.FlowLayout.LEFT, 0, 0 ) );
        linha.setOpaque( false );
        linha.add( etiqueta );
        linha.add( rbPermitir );
        linha.add( javax.swing.Box.createHorizontalStrut( 18 ) );
        linha.add( rbBloquear );
        return linha;
    }

    private static String getPermissao( javax.swing.JRadioButton rbBloquear )
    {
        return rbBloquear.isSelected() ? "Bloquear" : "Permitir";
    }

    /** Só "Bloquear" tranca; NULL/vazio (base antiga) fica "Permitir". */
    private static void setPermissao( String valor,
            javax.swing.JRadioButton rbPermitir, javax.swing.JRadioButton rbBloquear )
    {
        if ( "Bloquear".equalsIgnoreCase( valor == null ? "" : valor.trim() ) )
        {
            rbBloquear.setSelected( true );
        }
        else
        {
            rbPermitir.setSelected( true );
        }
    }

    private void setAnoEconomico( String ano_economico )
    {
        if ( ano_economico.equalsIgnoreCase( "Ocultar" ) )
        {
            rbOcultar.setSelected( true );
            rbMostrar.setSelected( false );
        }
        else
        {
            rbMostrar.setSelected( true );
            rbOcultar.setSelected( false );
        }
    }

//    private void setActivarNegocio( String negocio )
//    {
//        if ( negocio.equalsIgnoreCase( "Comercial" ) )
//        {
//            rbComercial.setSelected( true );
//            rbOficina.setSelected( false );
//        }
//        else
//        {
//            rbOficina.setSelected( true );
//            rbComercial.setSelected( false );
////            MenuPrincipalVisao.jmGestaoMesas.setEnabled(false);
//        }
//    }
    private void setActivarTeclado( String teclado )
    {
        if ( teclado.equalsIgnoreCase( "Normal" ) )
        {
            rbNormal.setSelected( true );
            rbToutch.setSelected( false );
        }
        else
        {
            rbToutch.setSelected( true );
            rbNormal.setSelected( false );

        }
    }

    private void setArmazem( String armazem )
    {
        if ( armazem.equalsIgnoreCase( "Multi_armazem" ) )
        {
            rbMultiArmazens.setSelected( true );
            rbUniArmazem.setSelected( false );
        }
        else
        {
            rbUniArmazem.setSelected( true );
            rbMultiArmazens.setSelected( false );
        }
    }

    private void setUsarDoisPrecos( String usar_dois_precos )
    {
        if ( usar_dois_precos.equalsIgnoreCase( "sim" ) )
        {
            rbSimDoisPrecos.setSelected( true );
            rbNaoUmPreco.setSelected( false );
        }
        else
        {
            rbNaoUmPreco.setSelected( true );
            rbSimDoisPrecos.setSelected( false );
        }
    }

    private Date getData( JComboBox cmbHora, JComboBox cmbMinuto )
    {
        Date data = new Date();
        int hora = Integer.parseInt( cmbHora.getSelectedItem().toString() );
        int minuto = Integer.parseInt( cmbMinuto.getSelectedItem().toString() );
        data.setHours( hora );
        data.setMinutes( minuto );
        data.setSeconds( 0 );
        return data;

    }

    private boolean validarHora( JComboBox cmbHoraComeco, JComboBox cmbTermino )
    {

        int horaComeco = Integer.parseInt( cmbHoraComeco.getSelectedItem().toString() );
        int horaTermino = Integer.parseInt( cmbTermino.getSelectedItem().toString() );

        if ( horaComeco >= horaTermino )
        {
            util.ui.Mensagem.showMessageDialog( null, "A hora do começo não pode ser maior ou igual que a hora do término." );
            return false;
        }

        return true;

    }

    private void setHoras( TbDadosInstituicao dadoIntituicao )
    {

        try
        {
            Date dataComeco = dadoIntituicao.getHoraComecoVenda();
            Date dataTermino = dadoIntituicao.getHoraTerminoVenda();

//        System.out.println( MetodosUtil.getHoraBanco( dataComeco ) );
//        System.out.println( MetodosUtil.getHoraBanco( dataTermino ) );
            String horaComeco = MetodosUtil.getNumeroFormatado( dataComeco.getHours() );
            String minutoComeco = MetodosUtil.getNumeroFormatado( dataComeco.getMinutes() );

            String horaTermino = MetodosUtil.getNumeroFormatado( dataTermino.getHours() );
            String minutoTermino = MetodosUtil.getNumeroFormatado( dataTermino.getMinutes() );

            System.out.println( "Hora Começo: " + horaComeco );
            System.out.println( "Hora Término: " + horaTermino );

            cmbHoraComeco.setSelectedItem( horaComeco );
            cmbMinutoComeco.setSelectedItem( minutoComeco );

            cmbHoraTermino.setSelectedItem( horaTermino );
            cmbMinitoTermino.setSelectedItem( minutoTermino );
        }
        catch ( Exception e )
        {
        }

    }

}
