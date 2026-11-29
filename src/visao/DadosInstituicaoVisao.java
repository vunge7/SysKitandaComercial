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


import comercial.controller.DadosInstituicaoController;
import java.sql.Connection;
import dao.DadosInstituicaoDao;
import entity.TbDadosInstituicao;
import javax.persistence.EntityManagerFactory;
import javax.swing.JOptionPane;
import kitanda.util.CfMethodsSwing;
import util.BDConexao;
import util.JPAEntityMannagerFactoryUtil;
import util.ui.ComponentesWeb;
import util.ui.FormularioWeb;
import util.ui.SeletorNegocio;
import util.ui.Tema;

/**
 *
 * @author Domingos Dala Vunge
 */
public class DadosInstituicaoVisao extends javax.swing.JDialog
{

     private static DadosInstituicaoController dadosInstituicaoController;
    private TbDadosInstituicao dadoIntituicao;
    private static BDConexao conexao;

    public DadosInstituicaoVisao( java.awt.Frame parent, boolean modal, BDConexao conexao )
    {
        super( parent, modal );
        initComponents();
        setLocationRelativeTo( null );
        rbJanelaServico.setVisible( false );
        this.conexao = conexao;
        
        dadosInstituicaoController = new DadosInstituicaoController( this.conexao);
        dadoIntituicao = (TbDadosInstituicao) dadosInstituicaoController.findById(1);
        
        // aspecto web (cartões, grelhas responsivas, escolha visual do negócio), sobre o initComponents
        util.ui.LayoutSeguro.aplicar( this, "Dados da Empresa", this::montarLayoutWeb );

        try
        {
            mostrar_dados();
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
    }

    // =====================================================================
    // DESIGN WEB (2026-11-21)
    // =====================================================================
    /** Cartões do tipo de negócio, com a pré-visualização das cores e desenhos. */
    private SeletorNegocio seletorNegocio;
    /** Etiqueta do cabeçalho com o negócio escolhido. */
    private ComponentesWeb.Etiqueta etiquetaNegocio;
    /** Negócio gravado quando a janela abriu (para avisar que o menu muda). */
    private String negocioInicial;

    private void montarLayoutWeb()
    {
        seletorNegocio = new SeletorNegocio( SeletorNegocio.opcoesPadrao() );
        seletorNegocio.aoMudar( o ->
        {
            sincronizarRadios( o.valor );
            actualizarEtiquetaNegocio();
        } );

        // ---- cabeçalho: negócio actual à direita
        etiquetaNegocio = new ComponentesWeb.Etiqueta( " ", java.awt.Color.WHITE );
        javax.swing.JPanel direita = ComponentesWeb.transparente( new java.awt.FlowLayout( java.awt.FlowLayout.RIGHT, 0, 10 ) );
        direita.add( etiquetaNegocio );
        javax.swing.JPanel cabecalho = FormularioWeb.cabecalho( "Dados da Empresa",
                "Identificação, contactos, coordenadas bancárias e tipo de negócio", direita );

        // ---- campos
        FormularioWeb.campoTexto( txtNome, txtNIF, txtTelefone, txtEmail, txtEndereco, txtSlogan,
                txt_director_geral, txtPosto, txtConta1, txtConta2, txtConta3, txtConta4,
                txtIban1, txtIban2, txtIban3, txtIban4 );
        FormularioWeb.combo( cmb_regime );
        txtNome.setFont( txtNome.getFont().deriveFont( java.awt.Font.BOLD, 15f ) );
        dicas();

        javax.swing.JPanel identificacao = FormularioWeb.pilha( 10,
                ComponentesWeb.campo( "Nome da empresa *", txtNome ),
                FormularioWeb.grelha( 220, 3,
                        ComponentesWeb.campo( "NIF *", txtNIF ),
                        ComponentesWeb.campo( "Regime fiscal (AGT)", cmb_regime ),
                        ComponentesWeb.campo( "Posto / Estabelecimento", txtPosto ) ),
                ComponentesWeb.campo( "Endereço", txtEndereco ),
                ComponentesWeb.campo( "Slogan", txtSlogan ) );

        javax.swing.JPanel contactos = FormularioWeb.grelha( 220, 3,
                ComponentesWeb.campo( "Telefone", txtTelefone ),
                ComponentesWeb.campo( "E-mail", txtEmail ),
                ComponentesWeb.campo( "Director geral / Gerente", txt_director_geral ) );

        javax.swing.JPanel bancos = FormularioWeb.grelha( 260, 2,
                ComponentesWeb.campo( "Banco / Conta 1", txtConta1 ), ComponentesWeb.campo( "IBAN 1", txtIban1 ),
                ComponentesWeb.campo( "Banco / Conta 2", txtConta2 ), ComponentesWeb.campo( "IBAN 2", txtIban2 ),
                ComponentesWeb.campo( "Banco / Conta 3", txtConta3 ), ComponentesWeb.campo( "IBAN 3", txtIban3 ),
                ComponentesWeb.campo( "Banco / Conta 4", txtConta4 ), ComponentesWeb.campo( "IBAN 4", txtIban4 ) );

        txt_obs.setFont( util.ui.EstiloUI.FONTE.deriveFont( 13.5f ) );
        txt_obs.setLineWrap( true );
        txt_obs.setWrapStyleWord( true );
        txt_obs.setBorder( javax.swing.BorderFactory.createEmptyBorder( 6, 8, 6, 8 ) );
        jScrollPane2.setBorder( new javax.swing.border.LineBorder( ComponentesWeb.LINHA, 1, true ) );
        jScrollPane2.setPreferredSize( new java.awt.Dimension( 300, 86 ) );
        javax.swing.JPanel observacoes = FormularioWeb.pilha( 6,
                FormularioWeb.dica( "Texto impresso no rodapé das facturas (ex.: \"Não aceitamos devoluções\" ou \"Trocas até 7 dias\")." ),
                jScrollPane2 );

        // ---- tipo de negócio
        ComponentesWeb.TextoQuebrado ajudaNegocio = new ComponentesWeb.TextoQuebrado();
        ajudaNegocio.setText( "Escolha a actividade da empresa: o menu principal, a venda e os formulários mais usados "
                + "passam a ter as cores e os desenhos do negócio. A mudança vale por completo na próxima entrada no sistema." );
        ajudaNegocio.setFont( util.ui.EstiloUI.FONTE.deriveFont( 12f ) );
        ajudaNegocio.setForeground( ComponentesWeb.TEXTO_SUAVE );
        javax.swing.JPanel negocio = FormularioWeb.pilha( 10, ajudaNegocio, seletorNegocio );

        // ---- duas colunas em ecrãs largos (dados à esquerda, bancos e observações à direita); uma em ecrãs estreitos
        javax.swing.JPanel colunaEsquerda = FormularioWeb.pilha( 12,
                FormularioWeb.cartao( "Identificação", ComponentesWeb.AZUL_VIVO, identificacao ),
                FormularioWeb.cartao( "Contactos", ComponentesWeb.CIANO, contactos ) );
        javax.swing.JPanel colunaDireita = FormularioWeb.pilha( 12,
                FormularioWeb.cartao( "Coordenadas bancárias", ComponentesWeb.VERDE, bancos ),
                FormularioWeb.cartao( "Observações nas facturas", ComponentesWeb.LARANJA, observacoes ) );
        javax.swing.JPanel colunas = ComponentesWeb.transparente( new ComponentesWeb.ColunasResponsivas(
                new double[]{ 0.5, 0.5 }, new int[]{ 460, 460 }, 12 ) );
        colunas.add( colunaEsquerda );
        colunas.add( colunaDireita );

        javax.swing.JPanel conteudo = FormularioWeb.pilha( 12,
                colunas,
                FormularioWeb.cartao( "Tipo de negócio", ComponentesWeb.ROXO, negocio ) );
        conteudo.setBorder( javax.swing.BorderFactory.createEmptyBorder( 4, 4, 8, 4 ) );

        // ---- acções
        okButton.setText( "Gravar alterações" );
        cancelButton.setText( "Sair" );
        FormularioWeb.botaoSalvar( okButton, "Gravar os dados da empresa (Ctrl+S)" );
        FormularioWeb.botaoSair( cancelButton, "Fechar sem gravar (Esc)" );
        javax.swing.JPanel accoes = FormularioWeb.barraAccoes(
                FormularioWeb.dica( "* Campos obrigatórios  ·  Ctrl+S grava  ·  Esc fecha" ), cancelButton, okButton );

        FormularioWeb.montar( this, cabecalho, conteudo, accoes, "Dados da Empresa" );
        FormularioWeb.ajustar( this, 1240, 900, 620, 480 );
        getRootPane().setDefaultButton( null );
        atalhos();
    }

    private void dicas()
    {
        txtNome.setToolTipText( "Nome que aparece nas facturas, relatórios e no menu principal" );
        txtNIF.setToolTipText( "Número de Identificação Fiscal da empresa" );
        txtPosto.setToolTipText( "Nome do posto ou estabelecimento (lojas com mais de um ponto de venda)" );
        txtSlogan.setToolTipText( "Frase curta impressa no cabeçalho das facturas" );
        txtEmail.setToolTipText( "E-mail impresso nas facturas" );
    }

    /** Ctrl+S grava, Esc fecha. */
    private void atalhos()
    {
        javax.swing.JRootPane raiz = getRootPane();
        javax.swing.InputMap mapa = raiz.getInputMap( javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW );
        mapa.put( javax.swing.KeyStroke.getKeyStroke( java.awt.event.KeyEvent.VK_S, java.awt.event.InputEvent.CTRL_DOWN_MASK ), "gravar" );
        mapa.put( javax.swing.KeyStroke.getKeyStroke( java.awt.event.KeyEvent.VK_ESCAPE, 0 ), "sair" );
        raiz.getActionMap().put( "gravar", new javax.swing.AbstractAction()
        {
            @Override
            public void actionPerformed( java.awt.event.ActionEvent e )
            {
                okButton.doClick();
            }
        } );
        raiz.getActionMap().put( "sair", new javax.swing.AbstractAction()
        {
            @Override
            public void actionPerformed( java.awt.event.ActionEvent e )
            {
                dispose();
            }
        } );
    }

    private void actualizarEtiquetaNegocio()
    {
        if ( etiquetaNegocio == null || seletorNegocio == null || seletorNegocio.getSeleccionada() == null )
        {
            return;
        }
        SeletorNegocio.Opcao o = seletorNegocio.getSeleccionada();
        etiquetaNegocio.setText( "Negócio: " + o.titulo );
        // a cor clara do negócio, legível sobre o cabeçalho escuro
        java.awt.Color c = Tema.amostra( o.tema )[ 2 ];
        etiquetaNegocio.setCor( ComponentesWeb.mistura( c, java.awt.Color.WHITE, 0.55 ) );
        etiquetaNegocio.setForeground( java.awt.Color.WHITE );
    }

    /** Mantém os botões de opção antigos de acordo com o cartão escolhido (Prestação de Serviço fixa a janela de serviço). */
    private void sincronizarRadios( String valor )
    {
        javax.swing.JRadioButton[] radios = { rbComercial, rbOficina, rbTransportes, rbRestaurante, rbFarmacia,
            rbLavandaria, rbLayout, rbPrestacaoServico };
        String[] valores = { "Comercial", "Oficina", "Transportes", "Restaurante", "Farmacia", "Lavandaria", "Layout",
            "Prestação de Serviço" };
        buttonGroup9.clearSelection();
        for ( int i = 0; i < radios.length; i++ )
        {
            if ( valores[ i ].equalsIgnoreCase( valor ) )
            {
                radios[ i ].setSelected( true );
            }
        }
        selecionar_radioJanelaServico();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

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
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtNome = new javax.swing.JTextField();
        txtEndereco = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        txtNIF = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        txtTelefone = new javax.swing.JTextField();
        txt_director_geral = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        okButton = new javax.swing.JButton();
        cancelButton = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        txtConta1 = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        txtConta3 = new javax.swing.JTextField();
        txtIban2 = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtConta2 = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        txtIban1 = new javax.swing.JTextField();
        jLabel15 = new javax.swing.JLabel();
        txtIban3 = new javax.swing.JTextField();
        jLabel29 = new javax.swing.JLabel();
        txtConta4 = new javax.swing.JTextField();
        jLabel32 = new javax.swing.JLabel();
        txtIban4 = new javax.swing.JTextField();
        jLabel33 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        txt_obs = new javax.swing.JTextArea();
        txtSlogan = new javax.swing.JTextField();
        jLabel34 = new javax.swing.JLabel();
        jLabel35 = new javax.swing.JLabel();
        cmb_regime = new javax.swing.JComboBox<>();
        rbJanelaServico = new javax.swing.JRadioButton();
        jPanel3 = new javax.swing.JPanel();
        rbComercial = new javax.swing.JRadioButton();
        jLabel3 = new javax.swing.JLabel();
        rbFarmacia = new javax.swing.JRadioButton();
        rbPrestacaoServico = new javax.swing.JRadioButton();
        rbTransportes = new javax.swing.JRadioButton();
        jLabel9 = new javax.swing.JLabel();
        rbRestaurante = new javax.swing.JRadioButton();
        jLabel2 = new javax.swing.JLabel();
        rbLavandaria = new javax.swing.JRadioButton();
        rbLayout = new javax.swing.JRadioButton();
        rbOficina = new javax.swing.JRadioButton();
        txtPosto = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();

        setTitle("Dados da Empresa");
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                closeDialog(evt);
            }
        });

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(""));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel1.setText("NOME EMPRESA:");

        jLabel4.setText("ENDERECO:");

        txtNome.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        txtEndereco.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        jLabel10.setText("NIF:");

        txtNIF.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        jLabel13.setText("EMAIL:");

        txtEmail.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        jLabel14.setText("SLOGAN");

        txtTelefone.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        txt_director_geral.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        jLabel5.setText("DIRECTOR GERAL / GERENTE:");

        okButton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/confirmacao.png"))); // NOI18N
        okButton.setText("Actualizar");
        okButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                okButtonActionPerformed(evt);
            }
        });

        cancelButton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/Logout 32x32.png"))); // NOI18N
        cancelButton.setText("Sair");
        cancelButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cancelButtonActionPerformed(evt);
            }
        });

        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder("Coordenadas Bancárias"));

        jLabel6.setText("Conta 1");

        txtConta1.setFont(new java.awt.Font("Tahoma", 0, 13)); // NOI18N

        jLabel11.setText("Conta 3");

        txtConta3.setFont(new java.awt.Font("Tahoma", 0, 13)); // NOI18N

        txtIban2.setFont(new java.awt.Font("Tahoma", 0, 13)); // NOI18N

        jLabel12.setText("Iban 2");

        jLabel7.setText("Conta 2");

        txtConta2.setFont(new java.awt.Font("Tahoma", 0, 13)); // NOI18N

        jLabel8.setText("Iban 1");

        txtIban1.setFont(new java.awt.Font("Tahoma", 0, 13)); // NOI18N

        jLabel15.setText("Iban 3");

        txtIban3.setFont(new java.awt.Font("Tahoma", 0, 13)); // NOI18N

        jLabel29.setText("Conta 4");

        txtConta4.setFont(new java.awt.Font("Tahoma", 0, 13)); // NOI18N

        jLabel32.setText("Iban 4");

        txtIban4.setFont(new java.awt.Font("Tahoma", 0, 13)); // NOI18N

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel15, javax.swing.GroupLayout.DEFAULT_SIZE, 227, Short.MAX_VALUE)
                        .addGap(425, 425, 425))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, 54, Short.MAX_VALUE)
                            .addComponent(jLabel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(12, 12, 12)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtIban2)
                            .addComponent(txtIban1)
                            .addComponent(txtIban3)
                            .addComponent(txtIban4)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel29, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtConta1, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
                                    .addComponent(txtConta2)
                                    .addComponent(txtConta3)
                                    .addComponent(txtConta4)))
                            .addComponent(jLabel32))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtConta1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtConta2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7))
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtConta3))
                .addGap(8, 8, 8)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel29, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtConta4))
                .addGap(5, 5, 5)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addComponent(txtIban1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(txtIban2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15)
                    .addComponent(txtIban3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel32)
                    .addComponent(txtIban4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        jLabel33.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel33.setText("OBS: Aceitamos Devolução/Não Aceitamos Devolução/Troca");

        txt_obs.setColumns(20);
        txt_obs.setRows(5);
        jScrollPane2.setViewportView(txt_obs);

        txtSlogan.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        jLabel34.setText("TEL:");

        jLabel35.setText("AGT - TIPO REGIME:");

        cmb_regime.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        cmb_regime.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Regime de Exclusão", "Regime Simplificado", "Regime Geral" }));

        rbJanelaServico.setEnabled(false);

        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder("Configurar tipos de Negócio"));
        jPanel3.setToolTipText("Selecione o tipo de Negócio");

        buttonGroup9.add(rbComercial);
        rbComercial.setFont(new java.awt.Font("Lucida Sans Typewriter", 1, 10)); // NOI18N
        rbComercial.setSelected(true);
        rbComercial.setText("Comercial:");
        rbComercial.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbComercialActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setText("(Lojas, Boutiques, Armazéns, Garrafeiras, Salões de Beleza, e Outros).");

        buttonGroup9.add(rbFarmacia);
        rbFarmacia.setFont(new java.awt.Font("Lucida Sans Typewriter", 1, 10)); // NOI18N
        rbFarmacia.setText("Farmacia");
        rbFarmacia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbFarmaciaActionPerformed(evt);
            }
        });

        buttonGroup9.add(rbPrestacaoServico);
        rbPrestacaoServico.setFont(new java.awt.Font("Lucida Sans Typewriter", 1, 10)); // NOI18N
        rbPrestacaoServico.setText("Prestação de Serviço");
        rbPrestacaoServico.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbPrestacaoServicoActionPerformed(evt);
            }
        });

        buttonGroup9.add(rbTransportes);
        rbTransportes.setFont(new java.awt.Font("Lucida Sans Typewriter", 1, 10)); // NOI18N
        rbTransportes.setText("Transportes");
        rbTransportes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbTransportesActionPerformed(evt);
            }
        });

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel9.setText("(Logisticas, Fábricas, Estações de Serviço).");

        buttonGroup9.add(rbRestaurante);
        rbRestaurante.setFont(new java.awt.Font("Lucida Sans Typewriter", 1, 10)); // NOI18N
        rbRestaurante.setText("Restaurante:");
        rbRestaurante.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbRestauranteActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("(Restaurantes, Bares).");

        buttonGroup9.add(rbLavandaria);
        rbLavandaria.setFont(new java.awt.Font("Lucida Sans Typewriter", 1, 10)); // NOI18N
        rbLavandaria.setText("Lavandaria");
        rbLavandaria.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbLavandariaActionPerformed(evt);
            }
        });

        buttonGroup9.add(rbLayout);
        rbLayout.setFont(new java.awt.Font("Lucida Sans Typewriter", 1, 10)); // NOI18N
        rbLayout.setText("Layout:");
        rbLayout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbLayoutActionPerformed(evt);
            }
        });

        buttonGroup9.add(rbOficina);
        rbOficina.setFont(new java.awt.Font("Lucida Sans Typewriter", 1, 10)); // NOI18N
        rbOficina.setText("Oficina");
        rbOficina.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbOficinaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(rbFarmacia, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(rbComercial, javax.swing.GroupLayout.DEFAULT_SIZE, 104, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(rbLavandaria, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(rbTransportes, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(rbOficina, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 438, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(rbRestaurante, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(27, 27, 27)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(rbLayout, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(rbPrestacaoServico, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(rbComercial)
                        .addComponent(jLabel3))
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(rbPrestacaoServico)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(rbRestaurante)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(rbFarmacia)
                        .addComponent(rbTransportes)
                        .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(rbLavandaria)
                        .addComponent(rbOficina))
                    .addComponent(rbLayout))
                .addContainerGap(17, Short.MAX_VALUE))
        );

        txtPosto.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        jLabel16.setText("POSTO:");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 284, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNome, javax.swing.GroupLayout.PREFERRED_SIZE, 634, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(rbJanelaServico)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmb_regime, javax.swing.GroupLayout.PREFERRED_SIZE, 223, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addComponent(jLabel35, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(15, 15, 15))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(174, 174, 174)
                        .addComponent(okButton, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(263, 263, 263)
                        .addComponent(cancelButton, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel33, javax.swing.GroupLayout.PREFERRED_SIZE, 353, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane2)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel34, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(51, 51, 51)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(txtNIF, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtPosto, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(txtTelefone))
                        .addGap(30, 30, 30)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtSlogan)
                            .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 394, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txt_director_geral))
                            .addComponent(txtEndereco))))
                .addContainerGap())
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(186, 186, 186)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel35))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmb_regime, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(rbJanelaServico)
                    .addComponent(txtNome, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtNIF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel10))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtTelefone, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel34))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel4)
                            .addComponent(txtEndereco, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txt_director_geral, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel33))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(txtPosto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel16))
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(txtSlogan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel14)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel13)
                            .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(okButton, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cancelButton))
                .addGap(26, 26, 26))
        );

        jPanel7.setBackground(new java.awt.Color(0, 51, 102));
        jPanel7.setForeground(new java.awt.Color(255, 255, 255));

        jLabel19.setFont(new java.awt.Font("Tahoma", 1, 20)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(255, 255, 255));
        jLabel19.setText("FORMULÁRIO - DADOS DA INSTITUIÇÃO");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(45, 45, 45)
                .addComponent(jLabel19)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel19, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 58, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap())
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(8, 8, 8))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void okButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_okButtonActionPerformed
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

    private void rbComercialActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rbComercialActionPerformed
    {//GEN-HEADEREND:event_rbComercialActionPerformed
        selecionar_radioJanelaServico();
    }//GEN-LAST:event_rbComercialActionPerformed

    private void rbPrestacaoServicoActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rbPrestacaoServicoActionPerformed
    {//GEN-HEADEREND:event_rbPrestacaoServicoActionPerformed
        selecionar_radioJanelaServico();
    }//GEN-LAST:event_rbPrestacaoServicoActionPerformed

    private void rbTransportesActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rbTransportesActionPerformed
    {//GEN-HEADEREND:event_rbTransportesActionPerformed
        selecionar_radioJanelaServico();
    }//GEN-LAST:event_rbTransportesActionPerformed

    private void rbRestauranteActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rbRestauranteActionPerformed
    {//GEN-HEADEREND:event_rbRestauranteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbRestauranteActionPerformed

    private void rbFarmaciaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rbFarmaciaActionPerformed
    {//GEN-HEADEREND:event_rbFarmaciaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbFarmaciaActionPerformed

    private void rbLavandariaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rbLavandariaActionPerformed
    {//GEN-HEADEREND:event_rbLavandariaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbLavandariaActionPerformed

    private void rbLayoutActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rbLayoutActionPerformed
    {//GEN-HEADEREND:event_rbLayoutActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbLayoutActionPerformed

    private void rbOficinaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_rbOficinaActionPerformed
    {//GEN-HEADEREND:event_rbOficinaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbOficinaActionPerformed

    private void selecionar_radioJanelaServico()
    {
        if ( rbPrestacaoServico.isSelected() )
        {
            rbJanelaServico.setSelected( true );
        }
        else
        {
            rbJanelaServico.setSelected( false );
        }

    }

    /**
     * @param args the command line arguments
     */
    public static void main( String args[] )
    {
        java.awt.EventQueue.invokeLater( new Runnable()
        {
            public void run()
            {
                DadosInstituicaoVisao dialog = new DadosInstituicaoVisao( new javax.swing.JFrame(), true, new BDConexao() );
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
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup buttonGroup10;
    private javax.swing.ButtonGroup buttonGroup11;
    private javax.swing.ButtonGroup buttonGroup12;
    private javax.swing.ButtonGroup buttonGroup2;
    private javax.swing.ButtonGroup buttonGroup3;
    private javax.swing.ButtonGroup buttonGroup4;
    private javax.swing.ButtonGroup buttonGroup5;
    private javax.swing.ButtonGroup buttonGroup6;
    private javax.swing.ButtonGroup buttonGroup7;
    private javax.swing.ButtonGroup buttonGroup8;
    private javax.swing.ButtonGroup buttonGroup9;
    private javax.swing.JButton cancelButton;
    private javax.swing.JComboBox<String> cmb_regime;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JButton okButton;
    public static javax.swing.JRadioButton rbComercial;
    public static javax.swing.JRadioButton rbFarmacia;
    private javax.swing.JRadioButton rbJanelaServico;
    public static javax.swing.JRadioButton rbLavandaria;
    public static javax.swing.JRadioButton rbLayout;
    public static javax.swing.JRadioButton rbOficina;
    public static javax.swing.JRadioButton rbPrestacaoServico;
    public static javax.swing.JRadioButton rbRestaurante;
    public static javax.swing.JRadioButton rbTransportes;
    private javax.swing.JTextField txtConta1;
    private javax.swing.JTextField txtConta2;
    private javax.swing.JTextField txtConta3;
    private javax.swing.JTextField txtConta4;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtEndereco;
    private javax.swing.JTextField txtIban1;
    private javax.swing.JTextField txtIban2;
    private javax.swing.JTextField txtIban3;
    private javax.swing.JTextField txtIban4;
    private javax.swing.JTextField txtNIF;
    private javax.swing.JTextField txtNome;
    private javax.swing.JTextField txtPosto;
    private javax.swing.JTextField txtSlogan;
    private javax.swing.JTextField txtTelefone;
    private javax.swing.JTextField txt_director_geral;
    private javax.swing.JTextArea txt_obs;
    // End of variables declaration//GEN-END:variables

    private void mostrar_dados()
    {
//        dadoIntituicao = dadosInstituicaoController.findByCodigo(1 );

        txtNome.setText( dadoIntituicao.getNome() );
        txtTelefone.setText( dadoIntituicao.getTelefone() );
        txtNIF.setText( dadoIntituicao.getNif() );
        txtEmail.setText( dadoIntituicao.getEmail() );
        txtEndereco.setText( dadoIntituicao.getEnderecos() );
        txtConta1.setText( dadoIntituicao.getContaBancaria1() );
        txtConta2.setText( dadoIntituicao.getContaBancaria2() );
        txtConta3.setText( dadoIntituicao.getContaBancaria3() );
        txtIban1.setText( dadoIntituicao.getContaBancaria4() );
        txtIban2.setText( dadoIntituicao.getContaBancaria5() );
        txtIban3.setText( dadoIntituicao.getContaBancaria6() );
        txt_director_geral.setText( dadoIntituicao.getDirectorGeral() );
//        txtPrazoFT.setText( dadoIntituicao.getPrazoFt() );
//        TxtAObsFT.setText( dadoIntituicao.getObsFt() );
        txtConta4.setText( dadoIntituicao.getContaBancaria7() );
        txtIban4.setText( dadoIntituicao.getContaBancaria8() );
//        txtProveniencia.setText( dadoIntituicao.getLocalCarregamento() );
//        txtImpressoraCozinha.setText( dadoIntituicao.getImpressoraCozinha() );
        txt_obs.setText( dadoIntituicao.getObsDevolucao() );
        txtSlogan.setText( dadoIntituicao.getSlogan() );
        cmb_regime.setSelectedItem( dadoIntituicao.getRegime() );

//        setFolhaImpressora( dadoIntituicao.getImpressora() );
//        setFocusTextField( dadoIntituicao.getFoco() );
//        setDocPadrao( dadoIntituicao.getDocpadrao() );
//        setActivarVias( dadoIntituicao.getDesactivarvias() );
//        setTranstorno( dadoIntituicao.getTranstorno() );
//        setActivarDesconto( dadoIntituicao.getDescontoFinanceiro() );
//        setAnoEconomico( dadoIntituicao.getAnoEconomico() );
//        setVizualisarStock( dadoIntituicao.getVizualisarStock() );
        setActivarNegocio( dadoIntituicao.getNegocio() );
        setActivarJanelaServico( dadoIntituicao.getJanelaServico() );
        txtPosto.setText( dadoIntituicao.getPosto());
//        setActivarTeclado( dadoIntituicao.getTeclado() );
//        setArmazem( dadoIntituicao.getConfigArmazens() );
//        setUsarDoisPrecos(dadoIntituicao.getUsarDoisPrecos() );
        int numero_copia = ( dadoIntituicao.getNumeroVias() == null ) ? 0 : dadoIntituicao.getNumeroVias();
//        spnCopia.setModel( CfMethodsSwing.criarSpinnerDoubleModel( 1, 3, numero_copia ) );

    }

    private void actulizar_dados()
    {
        if ( txtNome.getText().trim().isEmpty() )
        {
            util.ui.Mensagem.showMessageDialog( this, "Indique o nome da empresa.", "Dados da Empresa", JOptionPane.WARNING_MESSAGE );
            txtNome.requestFocusInWindow();
            return;
        }

        // o ENUM negocio tem de aceitar o valor (Ginásio e Centro Infantil entraram em 2026-11-21):
        // sem isto o MySQL gravava '' em silêncio
        String negocio = getNegocio();
        java.util.List<String> aceites;
        try ( Connection cn = BDConexao.novaLigacao() )
        {
            aceites = Tema.garantirValoresNegocio( cn );
        }
        catch ( Exception e )
        {
            e.printStackTrace();
            aceites = new java.util.ArrayList<>();
        }
        String valorBD = aceites.isEmpty() ? negocio : Tema.valorAceite( aceites, negocio );
        if ( valorBD == null )
        {
            util.ui.Mensagem.showMessageDialog( this, "A base de dados ainda não aceita o negócio \"" + negocio + "\".\n"
                    + "Peça ao administrador da base de dados para actualizar a coluna tb_dados_instituicao.negocio.",
                    "Dados da Empresa", JOptionPane.WARNING_MESSAGE );
            return;
        }

//        dadoIntituicao = dadosInstituicaoController.findByCodigo(1 );

        dadoIntituicao.setNome( txtNome.getText() );
        dadoIntituicao.setTelefone( txtTelefone.getText() );
        dadoIntituicao.setNif( txtNIF.getText() );
        dadoIntituicao.setEmail( txtEmail.getText() );
        dadoIntituicao.setEnderecos( txtEndereco.getText() );

        dadoIntituicao.setContaBancaria1( txtConta1.getText() );
        dadoIntituicao.setContaBancaria4( txtIban1.getText() );
        dadoIntituicao.setContaBancaria2( txtConta2.getText() );
        dadoIntituicao.setContaBancaria5( txtIban2.getText() );
        dadoIntituicao.setContaBancaria3( txtConta3.getText() );
        dadoIntituicao.setContaBancaria6( txtIban3.getText() );
        dadoIntituicao.setContaBancaria7( txtConta4.getText() );
        dadoIntituicao.setContaBancaria8( txtIban4.getText() );
        dadoIntituicao.setObsDevolucao( txt_obs.getText() );
        dadoIntituicao.setSlogan( txtSlogan.getText() );
//        dadoIntituicao.setImpressoraCozinha( txtImpressoraCozinha.getText() );
        dadoIntituicao.setRegime( cmb_regime.getSelectedItem().toString() );

        dadoIntituicao.setDirectorGeral( txt_director_geral.getText() );
//        dadoIntituicao.setPrazoFt( txtPrazoFT.getText() );
//        dadoIntituicao.setObsFt( TxtAObsFT.getText() );
//        dadoIntituicao.setImpressora( getFolhaImpressora() );
//        dadoIntituicao.setFoco( getFocusTextField() );
//        dadoIntituicao.setDocpadrao( getDocPadrao() );
//        dadoIntituicao.setDesactivarvias( getDesactivarvias() );
//        dadoIntituicao.setDescontoFinanceiro( getDescontoFinanceiro() );
//        dadoIntituicao.setAnoEconomico( getAnoEconomico() );
//        dadoIntituicao.setVizualisarStock( getAVizualisarStock() );
//        dadoIntituicao.setTranstorno( getTranstornos() );
        dadoIntituicao.setNegocio( valorBD );
        dadoIntituicao.setJanelaServico( getJanelaServico() );
        dadoIntituicao.setPosto(txtPosto.getText());
//        dadoIntituicao.setTeclado( getTeclado() );
//        dadoIntituicao.setConfigArmazens(getArmazem() );
//        dadoIntituicao.setUsarDoisPrecos(getUsarDoisPrecos() );
////        dadoIntituicao.setNumeroVias( ( int ) Double.parseDouble( spnCopia.getValue().toString() ) );
//        dadoIntituicao.setLocalCarregamento( txtProveniencia.getText() );

        try
        {
            if ( !dadosInstituicaoController.actualizar( dadoIntituicao ) )
            {
                throw new IllegalStateException( "actualizar devolveu false" );
            }
            boolean mudouNegocio = negocioInicial != null && !negocioInicial.equalsIgnoreCase( valorBD );
            // cores e desenhos do negócio já nas janelas que se abrirem a seguir
            Tema.aplicar( valorBD );
            negocioInicial = valorBD;
            util.ui.Mensagem.showMessageDialog( this, mudouNegocio
                    ? "Dados actualizados com sucesso.\n\nO negócio passou a \"" + valorBD + "\": as novas cores e ícones "
                    + "aplicam-se às janelas que abrir a partir de agora;\no menu principal do negócio aparece na próxima entrada no sistema."
                    : "Dados actualizados com sucesso." , "Dados da Empresa", JOptionPane.INFORMATION_MESSAGE );
        }
        catch ( Exception e )
        {
            e.printStackTrace();
            util.ui.Mensagem.showMessageDialog( null, "Falha ao tentar actualizar os dados", "AVISO", JOptionPane.WARNING_MESSAGE );

        }

    }

//
//    private String getFocusTextField()
//    {
//        return rbCI.isSelected() ? "Codigo Interno" : "Codigo de Barra";
//    }
//
//    //AQUI
//    private String getDocPadrao()
//    {
//        return rbFacturaRecibo.isSelected() ? "Factura/Recibo" : "Factura";
//    }
//
//    private String getDesactivarvias()
//    {
//        return rbSim.isSelected() ? "Sim" : "Nao";
//    }
//
//    private String getTranstornos()
//    {
//        return rbActivo.isSelected() ? "Activo" : "Desactivo";
//    }
//
//    private String getDescontoFinanceiro()
//    {
//        return rbActivar.isSelected() ? "Activar" : "Desactivar";
//    }
//
//    private String getAnoEconomico()
//    {
//        return rbOcultar.isSelected() ? "Ocultar" : "Mostrar";
//    }
//
//    private String getAVizualisarStock()
//    {
//        return rbVizualisarStock.isSelected() ? "Vizualisar Stock" : "Nao Vizualisar Stock";
//    }
//    private String getFolhaImpressora()
//    {
//        return rbA6.isSelected() ? "A6"
//                : rbS_A6.isSelected() ? "S_A6"
//                : rbA5.isSelected() ? "A5"
//                : rbA6V.isSelected() ? "A6V"
//                : rbA4.isSelected() ? "A4" : "A7";
//
//    }
    private String getNegocio()
    {
        if ( seletorNegocio != null && seletorNegocio.getValor() != null )
        {
            return seletorNegocio.getValor();
        }
        return rbComercial.isSelected() ? "Comercial"
                : rbOficina.isSelected() ? "Oficina"
                : rbTransportes.isSelected() ? "Transportes"
                : rbRestaurante.isSelected() ? "Restaurante"
                : rbFarmacia.isSelected() ? "Farmacia"
                : rbLavandaria.isSelected() ? "Lavandaria"
                : rbLayout.isSelected() ? "Layout"
                : "Prestação de Serviço";

    }
//

    private String getJanelaServico()
    {
        return rbJanelaServico.isSelected() ? "Manter fixa" : "Não Manter fixa";
    }
//    
//    private String getArmazem()
//    {
//        return rbMultiArmazens.isSelected() ? "Multi_armazem" : "Uni_armazem";
//    }
//    
//    private String getUsarDoisPrecos()
//    {
//        return rbNaoUmPreco.isSelected() ? "nao" : "sim";
//    }
//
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
//
//    private void setFolhaImpressora( String folha )
//    {
//        if ( folha.equalsIgnoreCase( "A6" ) )
//        {
//            rbA6.setSelected( true );
//            rbA4.setSelected( false );
//            rbA5.setSelected( false );
//            rbA7.setSelected( false );
//            rbS_A6.setSelected( false );
//            rbA6V.setSelected( false );
//        }
//
//        else if ( folha.equalsIgnoreCase( "S_A6" ) )
//        {
//            rbS_A6.setSelected( true );
//            rbA6.setSelected( false );
//            rbA4.setSelected( false );
//            rbA5.setSelected( false );
//            rbA7.setSelected( false );
//            rbA6V.setSelected( false );
//        }
//        else if ( folha.equalsIgnoreCase( "A7" ) )
//        {
//            rbA7.setSelected( true );
//            rbA4.setSelected( false );
//            rbA5.setSelected( false );
//            rbA6.setSelected( false );
//            rbS_A6.setSelected( false );
//            rbA6V.setSelected( false );
//        }
//        else if ( folha.equalsIgnoreCase( "A5" ) )
//        {
//            rbA5.setSelected( true );
//            rbA4.setSelected( false );
//            rbA7.setSelected( false );
//            rbA6.setSelected( false );
//            rbS_A6.setSelected( false );
//            rbA6V.setSelected( false );
//        }
//        else if ( folha.equalsIgnoreCase( "A6V" ) )
//        {
//            rbA6V.setSelected( true );
//            rbA5.setSelected( false );
//            rbA4.setSelected( false );
//            rbA7.setSelected( false );
//            rbA6.setSelected( false );
//            rbS_A6.setSelected( false );
//        }
//        else
//        {
//            rbA4.setSelected( true );
//            rbA6.setSelected( false );
//            rbA5.setSelected( false );
//            rbA7.setSelected( false );
//            rbS_A6.setSelected( false );
//            rbA6V.setSelected( false );
//        }
//    }
//
//    private void setFocusTextField( String focus )
//    {
//        if ( focus.equalsIgnoreCase( "Codigo Interno" ) )
//        {
//            rbCI.setSelected( true );
//            rbCB.setSelected( false );
////            ProdutoVisao.bloquearCampoCodBarra();
//        }
//        else
//        {
//            rbCB.setSelected( true );
//            rbCI.setSelected( false );
//        }
//    }
//
//    private void setDocPadrao( String documento )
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
//
//    private void setActivarVias( String activarvias )
//    {
//        if ( activarvias.equalsIgnoreCase( "Sim" ) )
//        {
//            rbSim.setSelected( true );
//            rbNao.setSelected( false );
//        }
//        else
//        {
//            rbNao.setSelected( true );
//            rbSim.setSelected( false );
//        }
//    }
//
//    private void setTranstorno( String transtorno )
//    {
//        if ( transtorno.equalsIgnoreCase( "Activo" ) )
//        {
//            rbActivo.setSelected( true );
//            rbDesactivo.setSelected( false );
//        }
//        else
//        {
//            rbDesactivo.setSelected( true );
//            rbActivo.setSelected( false );
//        }
//    }
//
//    private void setActivarDesconto( String desconto_financeiro )
//    {
//        if ( desconto_financeiro.equalsIgnoreCase( "Activar" ) )
//        {
//            rbActivar.setSelected( true );
//            rbDesactivar.setSelected( false );
//        }
//        else
//        {
//            rbDesactivar.setSelected( true );
//            rbActivar.setSelected( false );
//        }
//    }
//
//    private void setVizualisarStock( String stock )
//    {
//        if ( stock.equalsIgnoreCase( "Vizualisar Stock" ) )
//        {
//            rbVizualisarStock.setSelected( true );
//            rbNaoVizualisarStock.setSelected( false );
//        }
//        else
//        {
//            rbNaoVizualisarStock.setSelected( true );
//            rbVizualisarStock.setSelected( false );
//        }
//    }
//
//    private void setAnoEconomico( String ano_economico )
//    {
//        if ( ano_economico.equalsIgnoreCase( "Ocultar" ) )
//        {
//            rbOcultar.setSelected( true );
//            rbMostrar.setSelected( false );
//        }
//        else
//        {
//            rbMostrar.setSelected( true );
//            rbOcultar.setSelected( false );
//        }
//    }
//

    private void setActivarNegocio( String negocio )
    {
        negocioInicial = negocio;
        if ( seletorNegocio != null )
        {
            seletorNegocio.setValor( negocio );
            sincronizarRadios( seletorNegocio.getValor() );
            actualizarEtiquetaNegocio();
            return;
        }
        if ( negocio == null )
        {
            negocio = "Comercial";
        }
        if ( negocio.equalsIgnoreCase( "Comercial" ) )
        {
            rbComercial.setSelected( true );
            rbTransportes.setSelected( false );
            rbRestaurante.setSelected( false );
            rbFarmacia.setSelected( false );
            rbLavandaria.setSelected( false );
            rbPrestacaoServico.setSelected( false );
            rbLayout.setSelected( false );
            rbOficina.setSelected( false );
        }
        else if ( negocio.equalsIgnoreCase( "Oficina" ) )
        {
            rbOficina.setSelected( true );
            rbTransportes.setSelected( false );
            rbComercial.setSelected( false );
            rbPrestacaoServico.setSelected( false );
            rbRestaurante.setSelected( false );
            rbFarmacia.setSelected( false );
            rbLavandaria.setSelected( false );
            rbLayout.setSelected( false );
        }
        else if ( negocio.equalsIgnoreCase( "Transportes" ) )
        {
            rbTransportes.setSelected( true );
            rbComercial.setSelected( false );
            rbPrestacaoServico.setSelected( false );
            rbRestaurante.setSelected( false );
            rbFarmacia.setSelected( false );
            rbLavandaria.setSelected( false );
            rbLayout.setSelected( false );
            rbOficina.setSelected( false );
        }
        else if ( negocio.equalsIgnoreCase( "Restaurante" ) )
        {
            rbRestaurante.setSelected( true );
            rbTransportes.setSelected( false );
            rbComercial.setSelected( false );
            rbPrestacaoServico.setSelected( false );
            rbFarmacia.setSelected( false );
            rbLavandaria.setSelected( false );
            rbLayout.setSelected( false );
            rbOficina.setSelected( false );
        }
        else if ( negocio.equalsIgnoreCase( "Farmacia" ) )
        {
            rbFarmacia.setSelected( true );
            rbLavandaria.setSelected( false );
            rbTransportes.setSelected( false );
            rbComercial.setSelected( false );
            rbPrestacaoServico.setSelected( false );
            rbRestaurante.setSelected( false );
            rbLayout.setSelected( false );
            rbOficina.setSelected( false );
        }
        else if ( negocio.equalsIgnoreCase( "Lavandaria" ) )
        {
            rbLavandaria.setSelected( true );
            rbTransportes.setSelected( false );
            rbComercial.setSelected( false );
            rbPrestacaoServico.setSelected( false );
            rbFarmacia.setSelected( false );
            rbRestaurante.setSelected( false );
            rbLayout.setSelected( false );
            rbOficina.setSelected( false );
        }
        else if ( negocio.equalsIgnoreCase( "Layout" ) )
        {
            rbLayout.setSelected( true );
            rbLavandaria.setSelected( false );
            rbTransportes.setSelected( false );
            rbComercial.setSelected( false );
            rbPrestacaoServico.setSelected( false );
            rbFarmacia.setSelected( false );
            rbRestaurante.setSelected( false );
            rbOficina.setSelected( false );
        }
        else
        {
            rbPrestacaoServico.setSelected( true );
            rbLayout.setSelected( false );
            rbTransportes.setSelected( false );
            rbComercial.setSelected( false );
            rbLavandaria.setSelected( false );
            rbFarmacia.setSelected( false );
            rbLavandaria.setSelected( false );
            rbOficina.setSelected( false );
        }
    }

    private void setActivarJanelaServico( String janela_servico )
    {
        if ( janela_servico.equalsIgnoreCase( "Manter fixa" ) )
        {
            rbJanelaServico.setSelected( true );

        }
        else
        {
            rbJanelaServico.setSelected( false );
        }

    }
//
//    private void setActivarTeclado( String teclado )
//    {
//        if ( teclado.equalsIgnoreCase( "Normal" ) )
//        {
//            rbNormal.setSelected( true );
//            rbToutch.setSelected( false );
//        }
//        else
//        {
//            rbToutch.setSelected( true );
//            rbNormal.setSelected( false );
//
//        }
//    }
//
//    private void setArmazem( String armazem )
//    {
//        if ( armazem.equalsIgnoreCase( "Multi_armazem" ) )
//        {
//            rbMultiArmazens.setSelected( true );
//            rbUniArmazem.setSelected( false );
//        }
//        else
//        {
//            rbUniArmazem.setSelected( true );
//            rbMultiArmazens.setSelected( false );
//        }
//    }
//    
//    private void setUsarDoisPrecos( String usar_dois_precos )
//    {
//        if ( usar_dois_precos.equalsIgnoreCase( "sim" ) )
//        {
//            rbSimDoisPrecos.setSelected( true );
//            rbNaoUmPreco.setSelected( false );
//        }
//        else
//        {
//            rbNaoUmPreco.setSelected( true );
//            rbSimDoisPrecos.setSelected( false );
//        }
//    }

}
