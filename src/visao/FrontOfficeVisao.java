/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package visao;


import comercial.controller.CaixasController;
import comercial.controller.ItemCaixaController;
import comercial.controller.LugaresController;
import comercial.controller.MesasController;
import comercial.controller.UsuariosController;
import dao.AccessoArmazemDao;
import dao.ArmazemDao;
import dao.UsuarioDao;
import entity.TbLugares;
import entity.TbMesas;
import entity.TbUsuario;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;
import java.util.Vector;
import javax.persistence.EntityManagerFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import static kitanda.util.CfConstantes.YYYYMMDD_HHMMSS;
import util.BDConexao;
import util.DVML;
import util.JPAEntityMannagerFactoryUtil;
import util.MetodosUtil;
import static util.MetodosUtil.fechar_todas_janelas;
import static util.MetodosUtil.rodarComandoWindows;

/**
 *
 * @author Domingos Dala Vunge
 */
public class FrontOfficeVisao extends javax.swing.JFrame
{

    private static EntityManagerFactory emf = JPAEntityMannagerFactoryUtil.em;
    private AccessoArmazemDao accessoArmazemDao = new AccessoArmazemDao(emf );
    private static ArmazemDao armazemDao = new ArmazemDao( emf );
    private MesasController mesasController;
    private LugaresController lugaresController;
    private static CaixasController caixa_controller;
    private static ItemCaixaController item_caixa_controller;
    private UsuariosController usuariosController;
    private UsuarioDao usuarioDao = new UsuarioDao( emf );
    private static int id_usuario = 0;
    private static int id_armazem = 0;
    private static BDConexao conexao;

    public FrontOfficeVisao( int id_usuario, BDConexao conexao )
    {
        initComponents();
        this.setExtendedState( VendaPOSVisao.MAXIMIZED_BOTH );
        this.id_usuario = id_usuario;
        this.conexao = conexao;
        mesasController = new MesasController( conexao );
        lugaresController = new LugaresController( conexao );
        caixa_controller = new CaixasController( conexao );
        item_caixa_controller = new ItemCaixaController( conexao );
        usuariosController = new UsuariosController( conexao );
        caixa_controller = new CaixasController( conexao );
//        jButton3.setVisible( false);
        adicionar_radio_button();
        setWindowsListener();
        // aspecto dos menus (PaginaMenuWeb), sobre o initComponents
        util.ui.LayoutSeguro.aplicar( this, "Front Office", this::montarLayoutWeb );

    }

    // =====================================================================
    // LAYOUT WEB (padrão dos menus do SysKitandaHotel: barra lateral azul +
    // página com cartões). Montado sobre o initComponents: os botões e os
    // eventos são os mesmos; o .form fica com o desenho antigo.
    // =====================================================================
    private final java.util.List<javax.swing.JToggleButton> pilulasArmazem = new java.util.ArrayList<>();
    private final util.ui.ComponentesWeb.Etiqueta etiquetaArmazem
            = new util.ui.ComponentesWeb.Etiqueta( "Nenhum armazém escolhido", util.ui.ComponentesWeb.LARANJA );

    private void montarLayoutWeb()
    {
        String nome = "Utilizador", perfil = null;
        try
        {
            TbUsuario u = usuarioDao.findTbUsuario( id_usuario );
            nome = u.getNome();
            perfil = u.getIdTipoUsuario() == null ? null : u.getIdTipoUsuario().getDescricao();
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
        util.ui.PaginaMenuWeb pagina = new util.ui.PaginaMenuWeb( "Front Office",
                "Escolha o armazém e depois a operação.", new javax.swing.JLabel( nome ), perfil );

        // ---- barra lateral: atalhos para as operações
        pagina.grupo( "Operações" );
        javax.swing.JButton atalhoPos = new javax.swing.JButton( "Venda POS" );
        atalhoPos.addActionListener( e -> btnVendasPontuais.doClick() );
        pagina.item( atalhoPos, "Venda POS" );
        javax.swing.JButton atalhoMesas = new javax.swing.JButton( "Gestão de Mesas" );
        atalhoMesas.addActionListener( e -> btnGestaoMesas.doClick() );
        pagina.item( atalhoMesas, "Gestão de Mesas" );
        javax.swing.JButton atalhoExpresso = new javax.swing.JButton( "Venda Expresso" );
        atalhoExpresso.addActionListener( e -> btnVendasExpresso.doClick() );
        pagina.item( atalhoExpresso, "Venda Expresso" );

        // ---- 1. armazém: pílulas (carregam nos botões originais, mesma regra)
        javax.swing.ButtonGroup grupo = new javax.swing.ButtonGroup();
        javax.swing.JPanel pilulas = util.ui.ComponentesWeb.transparente(
                new util.ui.EstiloUI.WrapLayout( java.awt.FlowLayout.LEFT, 8, 6 ) );
        for ( java.awt.Component c : painel_armazem.getComponents() )
        {
            if ( !( c instanceof javax.swing.JButton ) )
            {
                continue;
            }
            final javax.swing.JButton original = ( javax.swing.JButton ) c;
            javax.swing.JToggleButton t = new javax.swing.JToggleButton( original.getText() );
            util.ui.ComponentesWeb.pilula( t, false );
            t.setFont( util.ui.EstiloUI.FONTE_NEGRITO.deriveFont( 14f ) );
            t.setBorder( javax.swing.BorderFactory.createEmptyBorder( 9, 16, 9, 20 ) );
            t.setToolTipText( "Trabalhar com o armazém " + original.getText() );
            t.addActionListener( e ->
            {
                original.doClick(); // Evento: lb_armazem_selecionado + actualizar_armazem
                etiquetaArmazem.setText( "Armazém: " + original.getText() );
                etiquetaArmazem.setCor( util.ui.ComponentesWeb.VERDE );
            } );
            grupo.add( t );
            pilulas.add( t );
            pilulasArmazem.add( t );
        }
        if ( pilulasArmazem.isEmpty() )
        {
            etiquetaArmazem.setText( "Sem armazéns atribuídos a este utilizador" );
            etiquetaArmazem.setCor( util.ui.ComponentesWeb.VERMELHO );
        }
        javax.swing.JPanel linhaArmazem = util.ui.ComponentesWeb.transparente( new java.awt.BorderLayout( 0, 6 ) );
        linhaArmazem.add( pilulas, java.awt.BorderLayout.CENTER );
        javax.swing.JPanel etiq = util.ui.ComponentesWeb.transparente( new java.awt.FlowLayout( java.awt.FlowLayout.LEFT, 0, 0 ) );
        etiq.add( etiquetaArmazem );
        linhaArmazem.add( etiq, java.awt.BorderLayout.SOUTH );

        // ---- 2. operação: cartões grandes, como nos menus
        util.ui.MenuWeb.cartaoModulo( btnVendasPontuais, util.ui.MenuWeb.Simbolo.CARTEIRA, "Venda POS",
                "Venda directa ao balcão", 270, 170 );
        util.ui.MenuWeb.cartaoModulo( btnGestaoMesas, util.ui.MenuWeb.Simbolo.TALHERES, "Gestão de Mesas",
                "Plano da sala, pedidos por lugar, contas e divisão", 270, 170 );
        util.ui.MenuWeb.cartaoModulo( btnVendasExpresso, util.ui.MenuWeb.Simbolo.PRANCHETA, "Venda Expresso",
                "Venda rápida ao balcão", 270, 170 );
        javax.swing.JPanel cartoes = util.ui.FormularioWeb.grelha( 270, 3, btnVendasPontuais, btnGestaoMesas, btnVendasExpresso );

        // ---- caixa do utilizador: abrir antes de vender, fechar no fim do turno
        comercial.caixa.BarraCaixa barraCaixa = new comercial.caixa.BarraCaixa( id_usuario, "Front Office", false, false );
        barraCaixa.seguirJanela( this );
        javax.swing.JPanel linhaCaixa = util.ui.ComponentesWeb.transparente( new java.awt.FlowLayout( java.awt.FlowLayout.LEFT, 0, 0 ) );
        linhaCaixa.add( barraCaixa );

        javax.swing.JPanel conteudo = util.ui.FormularioWeb.pilha( 10,
                util.ui.MenuWeb.rotuloGrupo( "1 · Armazém", util.ui.MenuWeb.DOURADO.darker() ),
                linhaArmazem,
                javax.swing.Box.createVerticalStrut( 6 ),
                util.ui.MenuWeb.rotuloGrupo( "2 · Caixa", util.ui.MenuWeb.DOURADO.darker() ),
                linhaCaixa,
                javax.swing.Box.createVerticalStrut( 6 ),
                util.ui.MenuWeb.rotuloGrupo( "3 · Operação", util.ui.MenuWeb.DOURADO.darker() ),
                cartoes );
        pagina.conteudo( conteudo );
        pagina.sair( jButton5, "Voltar ao menu principal ou ao início de sessão" );
        pagina.montar( this, "SysKitanda Comercial  ·  Front Office", 4 );
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.new
     *
     */
    @SuppressWarnings( "unchecked" )
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        jPanel1 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        lb_armazem_selecionado = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        painel_armazem = new javax.swing.JPanel();
        btnVendasPontuais = new javax.swing.JButton();
        btnGestaoMesas = new javax.swing.JButton();
        btnVendasExpresso = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setPreferredSize(new java.awt.Dimension(835, 120));
        jPanel1.setLayout(new java.awt.GridLayout(1, 2));

        jLabel3.setFont(new java.awt.Font("Lucida Grande", 0, 48)); // NOI18N
        jLabel3.setText("FRONT OFFICE");
        jPanel1.add(jLabel3);

        lb_armazem_selecionado.setFont(new java.awt.Font("Lucida Grande", 0, 18)); // NOI18N
        lb_armazem_selecionado.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lb_armazem_selecionado.setText(".");
        jPanel1.add(lb_armazem_selecionado);

        getContentPane().add(jPanel1, java.awt.BorderLayout.PAGE_START);

        jPanel2.setLayout(new java.awt.GridLayout(3, 2));

        jLabel2.setFont(new java.awt.Font("Lucida Grande", 0, 24)); // NOI18N
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel2.setText("SELECCIONE O ARMAZEM:   ");
        jPanel2.add(jLabel2);

        painel_armazem.setLayout(new java.awt.GridLayout(2, 2));
        jPanel2.add(painel_armazem);

        btnVendasPontuais.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/bonus/icons8_cash_in_hand_128px.png"))); // NOI18N
        btnVendasPontuais.setText("VENDA POS");
        btnVendasPontuais.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btnVendasPontuaisActionPerformed(evt);
            }
        });
        jPanel2.add(btnVendasPontuais);

        btnGestaoMesas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens_mesas/mesa8.png"))); // NOI18N
        btnGestaoMesas.setText("Gestao de Mesas");
        btnGestaoMesas.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btnGestaoMesasActionPerformed(evt);
            }
        });
        jPanel2.add(btnGestaoMesas);

        btnVendasExpresso.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens_mesas/icone.png"))); // NOI18N
        btnVendasExpresso.setText("VENDA EXPRESSO");
        btnVendasExpresso.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btnVendasExpressoActionPerformed(evt);
            }
        });
        jPanel2.add(btnVendasExpresso);

        jButton5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/LOGOUT - VERMELHO/Logout 256x256.png"))); // NOI18N
        jButton5.setText("Sair");
        jButton5.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                jButton5ActionPerformed(evt);
            }
        });
        jPanel2.add(jButton5);

        getContentPane().add(jPanel2, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnVendasPontuaisActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_btnVendasPontuaisActionPerformed
    {//GEN-HEADEREND:event_btnVendasPontuaisActionPerformed
        // TODO add your handling code here:
        if ( id_armazem > 0 )
        {
            new VendaPOSVisao( conexao, id_armazem, id_usuario ).setVisible( true );
//            fazerBackupAgora();
        }
        else
        {
            util.ui.Mensagem.showMessageDialog( null, "Caro usuario seleccione o armazem." );
        }
    }//GEN-LAST:event_btnVendasPontuaisActionPerformed

    private void btnGestaoMesasActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_btnGestaoMesasActionPerformed
    {//GEN-HEADEREND:event_btnGestaoMesasActionPerformed

        if ( id_armazem > 0 )
        {
            new PrincipalPedidosVisao( id_usuario, "", id_armazem, BDConexao.getInstancia()).setVisible(true);
        }
        else
        {
            util.ui.Mensagem.showMessageDialog(null, "Caro usuario seleccione o armazem." );
        }

    }//GEN-LAST:event_btnGestaoMesasActionPerformed

    private void btnVendasExpressoActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_btnVendasExpressoActionPerformed
    {//GEN-HEADEREND:event_btnVendasExpressoActionPerformed
        if ( id_armazem > 0 )
        {
//            new VendaPOSVisao( conexao, id_armazem, id_usuario ).setVisible( true );
//            fazerBackupAgora();
            new VendasPraticasVisao( getMesa(), getLugar(), this.id_usuario, id_armazem, BDConexao.getInstancia()).setVisible(true);
//            new RecolhaPedidosVisao(getMesa(), getLugar(), idUser, DVML.ARMAZEM_LOJA, BDConexao.getInstancia()).setVisible(true);
        }
        else
        {
            util.ui.Mensagem.showMessageDialog(null, "Caro usuario seleccione o armazem." );
        }
    }//GEN-LAST:event_btnVendasExpressoActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jButton5ActionPerformed
    {//GEN-HEADEREND:event_jButton5ActionPerformed
        // fecho de caixa obrigatório antes de sair (como no hotel)
        if (!comercial.caixa.CaixaObrigatoria.podeSairSeNaoAdministrador(this, 0)) {
            return;
        }
        fechar_todas_janelas();
        retorno();
    }//GEN-LAST:event_jButton5ActionPerformed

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
            java.util.logging.Logger.getLogger( FrontOfficeVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( InstantiationException ex )
        {
            java.util.logging.Logger.getLogger( FrontOfficeVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( IllegalAccessException ex )
        {
            java.util.logging.Logger.getLogger( FrontOfficeVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( javax.swing.UnsupportedLookAndFeelException ex )
        {
            java.util.logging.Logger.getLogger( FrontOfficeVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater( new Runnable()
        {
            public void run()
            {
                new FrontOfficeVisao( 15, BDConexao.getInstancia() ).setVisible( true );
            }
        } );
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGestaoMesas;
    private javax.swing.JButton btnVendasExpresso;
    private javax.swing.JButton btnVendasPontuais;
    private javax.swing.JButton jButton5;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    public static javax.swing.JLabel lb_armazem_selecionado;
    private javax.swing.JPanel painel_armazem;
    // End of variables declaration//GEN-END:variables

    private void adicionar_radio_button()
    {

//        Vector<String> allArmazemByIdUSuario = accessoArmazemDao.getAllArmazemByIdUSuario( id_usuario );
        Vector<String> allArmazemByIdUSuario = accessoArmazemDao.getAllArmazemExceptoEconomatoByIdUSuario( id_usuario );
        ButtonGroup buttonGroup = new ButtonGroup();
        if ( !Objects.isNull( allArmazemByIdUSuario ) )
        {
            for ( String valor : allArmazemByIdUSuario )
            {
                JButton button = new JButton( valor );
                buttonGroup.add( button );
                button.addActionListener( new Evento( button, valor ) );
                painel_armazem.add( button );
            }
        }

    }

    private void retorno()
    {

        TbUsuario usuario = usuarioDao.findTbUsuario( id_usuario );
        if ( usuario.getIdTipoUsuario().getIdTipoUsuario() == 1 )
        {
            new RootVisao( id_usuario, 1, true, BDConexao.getInstancia()).setVisible(true);
//            new MenuPrincipalVisao(id_usuario, 1, true, BDConexao.getInstancia()).setVisible(true);
        }
        else
        {
            new LoginVisao(BDConexao.getInstancia()).setVisible(true);

        }
    }

    private class Evento implements ActionListener
    {

        private String designacao = "";
        private JButton button = null;

        public Evento( JButton button, String designacao )
        {
            this.button = button;
            this.designacao = designacao;
        }

        @Override
        public void actionPerformed( ActionEvent e )
        {
            lb_armazem_selecionado.setText( designacao );
            actualizar_armazem( designacao );
        }

    }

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

    public static void actualizar_armazem( String valor )
    {
        id_armazem = armazemDao.getArmazemByDescricao( valor ).getCodigo();
    }

    /**
     * MetodosUtil.verificarCaixa( caixa_controller, id_usuario,
     * RootVisao.btn_abertura_dia_root, RootVisao.btn_abertura_dia_root
     * btnVendasPontuais, btnGestaoMesas
     */
    private void setWindowsListener()
    {
        this.addWindowListener( new WindowAdapter()
        {
            @Override
            public void windowActivated( WindowEvent e )
            {
                // já não se desligam a Venda POS e a Gestão de Mesas com o caixa fechado:
                // o caixa abre-se aqui (secção "Caixa") ou dentro de cada ecrã, e cada
                // ecrã de venda bloqueia o cobrar enquanto o caixa estiver fechado
            }

        } );

    }

    private String getMesa()
    {
        TbMesas mesa = (TbMesas) mesasController.findById( DVML.MESA_BALCAO );
        return mesa.getDesignacao();
    }

    private String getLugar()
    {
        TbLugares lugares = (TbLugares) lugaresController.findById( DVML.LUGAR_BALCAO );
        return lugares.getDesignacao();
    }

}
