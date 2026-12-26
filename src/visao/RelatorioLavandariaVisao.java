/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package visao;


import java.sql.Connection;
import dao.AccessoArmazemDao;
import dao.ArmazemDao;
import dao.DadosInstituicaoDao;
import dao.FornecedorDao;
import dao.ProdutoDao;
import dao.StockDao;
import dao.TipoProdutoDao;
import entity.TbDadosInstituicao;
import entity.TbStock;
import entity.TbTipoProduto;
import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManagerFactory;
import javax.swing.DefaultListModel;
import javax.swing.JOptionPane;
import lista.ListarRelatorioVenda;
import lista.ListarVendasByUsuarios;
import lista.Produtos;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;
import util.BDConexao;
import util.JPAEntityMannagerFactoryUtil;
import util.ProdutosUtil;

public class RelatorioLavandariaVisao extends javax.swing.JFrame
{

    private EntityManagerFactory emf = JPAEntityMannagerFactoryUtil.em;

    private ProdutoDao produtoDao = new ProdutoDao(emf );
    private ArmazemDao armazemDao = new ArmazemDao( emf );
    private StockDao stockDao = new StockDao( emf );
    private TipoProdutoDao tipoProdutoDao = new TipoProdutoDao( emf );
    private FornecedorDao fornecedorDao = new FornecedorDao( emf );

    private DefaultListModel lista_tipo_servicos_local = new DefaultListModel();
    private DefaultListModel lista_servicos_local = new DefaultListModel();
    private int id_user = 0;
    private BDConexao conexao;
    private AccessoArmazemDao accessoArmazemDao = new AccessoArmazemDao( emf );
    private static DadosInstituicaoDao dadosInstituicaoDao;
    public static TbDadosInstituicao dadosInstituicao;

    public RelatorioLavandariaVisao( int id_user, BDConexao conexao )
    {

        initComponents();
        dadosInstituicaoDao = new DadosInstituicaoDao( emf );
        dadosInstituicao = dadosInstituicaoDao.findTbDadosInstituicao( 1 );

        setLocationRelativeTo( null );
        setResizable( false );
        this.conexao = conexao;
        this.id_user = id_user;
        dcDataInicio.setDate( new Date() );
        dcDataFim.setDate( new Date() );
//       cmbArmazem.setSelectedItem(DVML.select_armazem);
        adicionar_tipo_de_servicos();
        // aspecto Kitanda; se falhar, abre o desenho antigo
        util.ui.LayoutSeguro.aplicar( this, "Relatórios da Lavandaria", this::montarLayoutWeb );
    }

    // =====================================================================
    // LAYOUT WEB: o período em cima e os relatórios em cartões (os mesmos
    // botões e eventos), que se reorganizam com a largura da janela.
    // =====================================================================
    private void montarLayoutWeb()
    {
        util.ui.FormularioWeb.data( dcDataInicio );
        util.ui.FormularioWeb.data( dcDataFim );
        int L = 250, A = 140;
        util.ui.MenuWeb.cartaoModulo( btnRelatorioRecolhas, util.ui.MenuWeb.Simbolo.LAVANDARIA, "Recolhas",
                "Recolhas do período escolhido", L, A );
        util.ui.MenuWeb.cartaoModulo( jButton1, util.ui.MenuWeb.Simbolo.CAMISA, "Entregas",
                "Entregas do período escolhido", L, A );
        util.ui.MenuWeb.cartaoModulo( jButton4, util.ui.MenuWeb.Simbolo.PESSOAS, "Entregas por cliente",
                "Por cliente: o que foi entregue e o que falta", L, A );
        util.ui.MenuWeb.cartaoModulo( jButton6, util.ui.MenuWeb.Simbolo.GRAFICO, "Vendas por período",
                "Facturação entre duas datas", L, A );
        util.ui.MenuWeb.cartaoModulo( jButton5, util.ui.MenuWeb.Simbolo.RECIBO, "Vendas por utilizador",
                "Quem facturou o quê e quando", L, A );
        util.ui.MenuWeb.cartaoModulo( jButton7, util.ui.MenuWeb.Simbolo.FERRO, "Serviços e preços",
                "Tabela de preços dos serviços", L, A );
        jButton2.setText( "Sair" );
        util.ui.FormularioWeb.botaoSair( jButton2, "Fechar os relatórios" );

        javax.swing.JPanel periodo = util.ui.FormularioWeb.cartao( "Período (recolhas e entregas)", util.ui.ComponentesWeb.AZUL_VIVO,
                util.ui.FormularioWeb.grelha( 170, 2,
                        util.ui.ComponentesWeb.campo( "De", dcDataInicio ),
                        util.ui.ComponentesWeb.campo( "Até", dcDataFim ) ) );
        javax.swing.JPanel conteudo = util.ui.FormularioWeb.pilha( 12,
                periodo,
                util.ui.MenuWeb.rotuloGrupo( "Relatórios", util.ui.MenuWeb.DOURADO.darker() ),
                util.ui.FormularioWeb.grelha( L, 3, btnRelatorioRecolhas, jButton1, jButton4, jButton6, jButton5, jButton7 ) );
        util.ui.FormularioWeb.montar( this,
                util.ui.FormularioWeb.cabecalho( "Relatórios da Lavandaria", "Escolha o período e o relatório", null ),
                conteudo,
                util.ui.FormularioWeb.barraAccoes( util.ui.FormularioWeb.dica( "O período vale para as recolhas e as entregas" ), jButton2 ),
                "Lavandaria  ·  Relatórios" );
        setResizable( true );
        util.ui.FormularioWeb.ajustar( this, 980, 680, 600, 480 );
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        jScrollPane3 = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jButton2 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        lbData = new javax.swing.JLabel();
        lbData1 = new javax.swing.JLabel();
        dcDataInicio = new com.toedter.calendar.JDateChooser();
        dcDataFim = new com.toedter.calendar.JDateChooser();
        lbData2 = new javax.swing.JLabel();
        btnRelatorioRecolhas = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();

        jTextArea1.setColumns(20);
        jTextArea1.setRows(5);
        jScrollPane3.setViewportView(jTextArea1);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("....:::::: KITANDA - LISTAGENS DE TODOS OS PRODUTOS NO STOCK ::::::....");

        jPanel1.setBackground(new java.awt.Color(0, 51, 102));
        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(""));

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("MENU RELATÓRIO");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(120, 120, 120)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 677, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(332, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(20, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jButton2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/LOGOUT - VERMELHO/Logout 32x32.png"))); // NOI18N
        jButton2.setToolTipText("Sair");
        jButton2.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                jButton2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, 92, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jButton4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/alterar_32x32.png"))); // NOI18N
        jButton4.setText("Relatório Detalhado de Entregas");
        jButton4.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                jButton4ActionPerformed(evt);
            }
        });

        jButton5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/alterar_32x32.png"))); // NOI18N
        jButton5.setText("Relatorio de Vendas Por Usuario e Data");
        jButton5.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                jButton5ActionPerformed(evt);
            }
        });

        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/alterar_32x32.png"))); // NOI18N
        jButton1.setText("Relatório de Entregas");
        jButton1.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                jButton1ActionPerformed(evt);
            }
        });

        lbData.setFont(new java.awt.Font("Tw Cen MT Condensed Extra Bold", 0, 16)); // NOI18N
        lbData.setText("Data Pesquisa:");

        lbData1.setFont(new java.awt.Font("Tw Cen MT Condensed Extra Bold", 0, 16)); // NOI18N
        lbData1.setText("De");

        lbData2.setFont(new java.awt.Font("Tw Cen MT Condensed Extra Bold", 0, 16)); // NOI18N
        lbData2.setText("À");

        btnRelatorioRecolhas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/alterar_32x32.png"))); // NOI18N
        btnRelatorioRecolhas.setText("Relatório de Recolhas");
        btnRelatorioRecolhas.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btnRelatorioRecolhasActionPerformed(evt);
            }
        });

        jButton6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/alterar_32x32.png"))); // NOI18N
        jButton6.setText("Relatorio de Vendas Por Intervalo de Datas");
        jButton6.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                jButton6ActionPerformed(evt);
            }
        });

        jButton7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/alterar_32x32.png"))); // NOI18N
        jButton7.setText("Lista de Serviços / Tabela de Preços");
        jButton7.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                jButton7ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lbData, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lbData1, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(dcDataInicio, javax.swing.GroupLayout.DEFAULT_SIZE, 143, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lbData2, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(dcDataFim, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnRelatorioRecolhas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(3, 3, 3)
                                .addComponent(lbData, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(dcDataInicio, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(dcDataFim, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(lbData1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lbData2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addGap(18, 18, 18)
                        .addComponent(btnRelatorioRecolhas, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 81, Short.MAX_VALUE))
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jButton4ActionPerformed
    {//GEN-HEADEREND:event_jButton4ActionPerformed
        // TODO add your handling code here:
        new RelatorioLavandariaEntregaVisao( id_user, BDConexao.getInstancia()).setVisible(true);
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jButton5ActionPerformed
    {//GEN-HEADEREND:event_jButton5ActionPerformed
        new ListarVendasByUsuarios(id_user, BDConexao.getInstancia()).setVisible(true);
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jButton1ActionPerformed
    {//GEN-HEADEREND:event_jButton1ActionPerformed
        try
        {
            // TODO add your handling code here:

            mostrarEntregas();
        }
        catch ( SQLException ex )
        {
            Logger.getLogger( RelatorioLavandariaVisao.class.getName() ).log( Level.SEVERE, null, ex );
        }
    }//GEN-LAST:event_jButton1ActionPerformed

    private void btnRelatorioRecolhasActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_btnRelatorioRecolhasActionPerformed
    {//GEN-HEADEREND:event_btnRelatorioRecolhasActionPerformed
        try
        {
            // TODO add your handling code here:

            mostrarRecolhas();
        }
        catch ( SQLException ex )
        {
            Logger.getLogger( RelatorioLavandariaVisao.class.getName() ).log( Level.SEVERE, null, ex );
        }
    }//GEN-LAST:event_btnRelatorioRecolhasActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jButton6ActionPerformed
    {//GEN-HEADEREND:event_jButton6ActionPerformed
        try
        {
            new comercial.relatorios.VendasGeraisVisao( this.conexao, id_user ).setVisible(true);
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }

    }//GEN-LAST:event_jButton6ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jButton7ActionPerformed
    {//GEN-HEADEREND:event_jButton7ActionPerformed
        new ListarServicosVisao(id_user, BDConexao.getInstancia()).setVisible(true);
    }//GEN-LAST:event_jButton7ActionPerformed

    public void mostrarRecolhas() throws SQLException
    {

        java.sql.Connection connection = conexao.getConnectionAtiva();
        HashMap hashMap = new HashMap();

        hashMap.put( "PARM_DATA_1", dcDataInicio.getDate() );
        hashMap.put( "PARM_DATA_2", dcDataFim.getDate() );

        String relatorio = getCaminhoRecolhas();

        File file = new File( relatorio ).getAbsoluteFile();

        String obterCaminho = file.getAbsolutePath();

        try
        {

            JasperFillManager.fillReport( obterCaminho, hashMap, connection );

            JasperPrint jasperPrint = JasperFillManager.fillReport( obterCaminho, hashMap, connection );

            if ( jasperPrint.getPages().size() >= 1 )
            {

                JasperViewer jasperViewer = new JasperViewer( jasperPrint, false );
                jasperViewer.setVisible( true );

            }
            else
            {
                util.ui.Mensagem.showMessageDialog( null, "Atenção: Não existem recolhas para esta data!..." );
            }
        }
        catch ( JRException jex )
        {
            jex.printStackTrace();
            util.ui.Mensagem.showMessageDialog( null, "FALHA AO TENTAR MOSTRAR A RECOLHA!..." );
        }
        catch ( Exception ex )
        {
            ex.printStackTrace();
            util.ui.Mensagem.showMessageDialog( null, "ERRO AO TENTAR MOSTRAR A RECOLHA!..." );
        }
    }

    public void mostrarEntregas() throws SQLException
    {

        java.sql.Connection connection = conexao.getConnectionAtiva();
        HashMap hashMap = new HashMap();

        hashMap.put( "PARM_DATA_1", dcDataInicio.getDate() );
        hashMap.put( "PARM_DATA_2", dcDataFim.getDate() );

        String relatorio = getCaminhoEntregas();

        File file = new File( relatorio ).getAbsoluteFile();

        String obterCaminho = file.getAbsolutePath();

        try
        {

            JasperFillManager.fillReport( obterCaminho, hashMap, connection );

            JasperPrint jasperPrint = JasperFillManager.fillReport( obterCaminho, hashMap, connection );

            if ( jasperPrint.getPages().size() >= 1 )
            {

                JasperViewer jasperViewer = new JasperViewer( jasperPrint, false );
                jasperViewer.setVisible( true );

            }
            else
            {
                util.ui.Mensagem.showMessageDialog( null, "Atenção: Não existem recolhas para esta data!..." );
            }
        }
        catch ( JRException jex )
        {
            jex.printStackTrace();
            util.ui.Mensagem.showMessageDialog( null, "FALHA AO TENTAR MOSTRAR A RECOLHA!..." );
        }
        catch ( Exception ex )
        {
            ex.printStackTrace();
            util.ui.Mensagem.showMessageDialog( null, "ERRO AO TENTAR MOSTRAR A RECOLHA!..." );
        }
    }

    public String getCaminhoRecolhas()
    {

        return "relatorios/lista_recolhas.jasper";

    }

    public String getCaminhoEntregas()
    {

        return "relatorios/lista_entregas.jasper";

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
                if ( "Windows".equals( info.getName() ) )
                {
                    javax.swing.UIManager.setLookAndFeel( info.getClassName() );
                    break;
                }
            }
        }
        catch ( ClassNotFoundException ex )
        {
            java.util.logging.Logger.getLogger( RelatorioLavandariaVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( InstantiationException ex )
        {
            java.util.logging.Logger.getLogger( RelatorioLavandariaVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( IllegalAccessException ex )
        {
            java.util.logging.Logger.getLogger( RelatorioLavandariaVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( javax.swing.UnsupportedLookAndFeelException ex )
        {
            java.util.logging.Logger.getLogger( RelatorioLavandariaVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater( new Runnable()
        {
            public void run()
            {
                new RelatorioLavandariaVisao( 15, BDConexao.getInstancia() ).setVisible( true );
            }
        } );
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnRelatorioRecolhas;
    private com.toedter.calendar.JDateChooser dcDataFim;
    private com.toedter.calendar.JDateChooser dcDataInicio;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JLabel lbData;
    private javax.swing.JLabel lbData1;
    private javax.swing.JLabel lbData2;
    // End of variables declaration//GEN-END:variables

    private void adicionar_tipo_de_servicos()
    {
        try
        {

            List<TbTipoProduto> tipo_servicos = tipoProdutoDao.buscaTodasCategoriasProdutos();
            lista_tipo_servicos_local.clear();
            for ( int i = 0; i < tipo_servicos.size(); i++ )
            {
                lista_tipo_servicos_local.addElement( tipo_servicos.get( i ).getDesignacao() );
            }

        }
        catch ( Exception e )
        {
        }

    }

    public void mostrar_servicos()
    {

        BDConexao conexao = BDConexao.getInstancia();

        java.sql.Connection connection = conexao.getConnectionAtiva();
        HashMap hashMap = new HashMap();
        String relatorio = "";
        relatorio = "relatorios/Produto_Stock.jasper";

        File file = new File( relatorio ).getAbsoluteFile();
        String obterCaminho = file.getAbsolutePath();

        try
        {

            JasperFillManager.fillReport( obterCaminho, hashMap, connection );

            JasperPrint jasperPrint = JasperFillManager.fillReport( obterCaminho, hashMap, connection );

            if ( jasperPrint.getPages().size() >= 1 )
            {
                JasperViewer jasperViewer = new JasperViewer( jasperPrint, false );

                jasperViewer.setVisible( true );
            }
            else
            {
                util.ui.Mensagem.showMessageDialog( null, "Nao Existem Usuarios Para essa Listagen!..." );
            }
        }
        catch ( JRException jex )
        {
            jex.printStackTrace();
            //System.out.println("aqui");
            util.ui.Mensagem.showMessageDialog( null, "FALHA AO TENTAR MOSTRAR OS USUARIOS!..." );
        }
        catch ( Exception ex )
        {
            ex.printStackTrace();
            util.ui.Mensagem.showMessageDialog( null, "ERRO AO TENTAR OS USUARIOS!..." );
        }

    }

    private void procedimento_imprimir()
    {

        List<ProdutosUtil> lista_local = new ArrayList<>();
        ProdutosUtil produtosUtil;
        List<TbTipoProduto> lista_tipo_produto = new TipoProdutoDao( emf ).buscaTodasCategoriasProdutos();

        for ( int i = 0; i < lista_tipo_produto.size(); i++ )
        {

            List<TbStock> stock = new StockDao( emf ).getProdutosByTipo( lista_tipo_produto.get( i ).getDesignacao() );

            if ( !stock.isEmpty() )
            {

                produtosUtil = new ProdutosUtil();
                produtosUtil.setDesignacao( lista_tipo_produto.get( i ).getDesignacao().toUpperCase() );
                produtosUtil.setCusto( "" );
                produtosUtil.setQtd( "" );
                produtosUtil.setMoeda( "" );
                lista_local.add( produtosUtil );

                for ( int j = 0; j < stock.size(); j++ )
                {
                    produtosUtil = new ProdutosUtil();
                    produtosUtil.setCod_servico( String.valueOf( stock.get( j ).getCodProdutoCodigo().getCodigo() ) );
                    produtosUtil.setDesignacao( stock.get( j ).getCodProdutoCodigo().getDesignacao() );
                    produtosUtil.setCusto( String.valueOf( stock.get( j ).getPrecoVenda() ) );
                    produtosUtil.setQtd( String.valueOf( stock.get( j ).getQuantidadeExistente() ) );
                    produtosUtil.setMoeda( "AKZ" );
                    lista_local.add( produtosUtil );
                }

                produtosUtil = new ProdutosUtil();
                produtosUtil.setCod_servico( "" );
                produtosUtil.setCusto( "" );
                produtosUtil.setQtd( "" );
                produtosUtil.setDesignacao( "" );
                produtosUtil.setMoeda( "" );
                lista_local.add( produtosUtil );

            }
        }

        new Produtos( lista_local, "" );

    }

}
