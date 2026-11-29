/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

 /*
 * ProvinciaVisao.java
 *
 * Created on 27/12/2013, 12:24:14
 */
package tesouraria.visao;


import java.sql.Connection;
import visao.*;
//import dao.BancoDao;
import dao.DepositoBancariaDao;
import dao.LevantamentoBancarioDao;
import dao.TransferenciaBancariaDao;
import dao.UsuarioDao;
//import entity.TbBanco;
import entity.DepositoBancario;
import entity.LevantamentoBancario;
import entity.TransferenciaBancaria;
import java.util.Date;
import java.util.Vector;
import javax.persistence.EntityManagerFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;

import util.BDConexao;
import util.JPAEntityMannagerFactoryUtil;
import util.MetodosUtil;
import util.OperacaoSistemaUtil;
import util.PermitirNumeros;

/**
 *
 * @author Domingos Dala Vunge
 */
public class LevantamentoBancarioVisao extends javax.swing.JFrame
{

    /**
     * Creates new form ProvinciaVisao
     */
    private EntityManagerFactory emf = JPAEntityMannagerFactoryUtil.em;
    private LevantamentoBancario levantamentoBancario;
//    private TbBanco banco;
//    private BancoDao  bancoDao = new BancoDao(emf);
    private LevantamentoBancarioDao levantamentoBancarioDao = new LevantamentoBancarioDao( emf );
    private UsuarioDao usuarioDao = new UsuarioDao( emf );
    private final static String DVML_COMERCIAL_LDA = " DVML-COMERCIAL, Lda";
//  private TransferenciaBancariaDao tranferenciaBancariaDao = new TransferenciaBancariaDao(emf);
    private Integer idUser = 0;
    private BDConexao conexao;
    private OperacaoSistemaUtil osu = new OperacaoSistemaUtil();

    public LevantamentoBancarioVisao( Integer idUser )
    {

        initComponents();
        this.idUser = idUser;
        setLocationRelativeTo( null );
        conexao = BDConexao.getInstancia();
        txtValorLevantamento.setDocument( new PermitirNumeros() );
        actualizar();
        txtValorLevantamento.setText( "0" );

    }

    private void actualizar()
    {
//       cmbBanco.setModel(   new DefaultComboBoxModel( (Vector) bancoDao.buscaTodosExceptoCaixaLocal1() ) );
    }

    public boolean vazioValorLevantar()
    {
        return txtValorLevantamento.getText().equals( "" );
    }

    public boolean selecione()
    {

        if ( cmbBanco.getSelectedItem().equals( "--Seleccione--" ) )
        {
            util.ui.Mensagem.showMessageDialog( null, "Atenção\nSeleccione o Banco!" );
            return false;
        }
        return true;

    }

    private void limpar()
    {

        txtNumeroBorderaux.setText( "" );
        txtValorLevantamento.setText( "0" );

    }

    public void enviar()
    {

        if ( selecione() )
        {

            if ( validar_numero_menor() )
            {

                if ( validar_borderaux() )
                {

                    if ( validar_descricao() )
                    {

                        if ( validar_valor_saldo() )
                        {

                            try
                            {
                                levantamentoBancario = new LevantamentoBancario();
                                setDadosDepositoBancario();
                                levantamentoBancarioDao.create( levantamentoBancario );

//                                MetodosUtil.subtrair_saldo_banco( levantamentoBancario.getValor(), levantamentoBancario.getFkBanco().getIdBanco(), conexao );
                                //new MetodosUtil().adicionar_bancos(depositoBancario.getValor(), depositoBancario.getFkBanco().getIdBanco()  );
                                // limpar();
                                util.ui.Mensagem.showMessageDialog( null, "Valor levantado com sucesso!..." );
                                setDados();
                                actualizar();
                                limpar();
                            }
                            catch ( Exception e )
                            {
                                util.ui.Mensagem.showMessageDialog( null, "Erro ao levantar valores ", "ERRO", JOptionPane.ERROR_MESSAGE );
                            }

                        }

                    }

                }

            }

        }

    }

    public void setDadosDepositoBancario()
    {

        levantamentoBancario = new LevantamentoBancario();
        levantamentoBancario.setData( new Date() );
        levantamentoBancario.setHora( new Date() );
        levantamentoBancario.setNborderaux( txtNumeroBorderaux.getText() );
        levantamentoBancario.setValor( Double.parseDouble( txtValorLevantamento.getText() ) );
        levantamentoBancario.setObs( txtareaOBS.getText() );
//        levantamentoBancario.setFkBanco( bancoDao.findTbBanco( getIdBancoDestino() ) );
        levantamentoBancario.setFkUsuario( usuarioDao.findTbUsuario( idUser ) );

    }

    private void setTransferencia()
    {
//            banco = bancoDao.findTbBanco( getIdBanco() );
//            
//            txtDescricao.setText(   banco.getDescrisao() );
//            txtContaNumero.setText(   banco.getNumero()   );

    }

//    public void alterar()
//    {
//       
//        if( bancoDao.exist_banco(  String.valueOf(  cmbBancoOrigem.getSelectedItem() ) ) )
//        {
//                try {
//                    
//                            banco = bancoDao.findTbBanco( getIdBanco() );
//                            setDadosBanco();
//                            bancoDao.edit(banco);
//                            actualizar();
//                            limpar();
//                            util.ui.Mensagem.showMessageDialog(null, "Dados alterados com sucesso!...");  
//                            
//                } catch (Exception e) {
//                    util.ui.Mensagem.showMessageDialog(null, "Erro ao alterar o tipo de pagamento ", "ERRO", JOptionPane.ERROR_MESSAGE);
//                }
//        
//        }else  util.ui.Mensagem.showMessageDialog(null, "Este tipo de pagamento não ja existe ", "AVISO", JOptionPane.WARNING_MESSAGE);
//    
//    }
//     public void limpar() {
//            txtDescricao.setText("");
//            txtContaNumero.setText("");
//     }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        cmbBanco = new javax.swing.JComboBox();
        jLabel5 = new javax.swing.JLabel();
        txtValorLevantamento = new javax.swing.JTextField();
        txtNumeroBorderaux = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        lbValorBanco = new javax.swing.JLabel();
        lb10 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtareaOBS = new javax.swing.JTextArea();
        jPanel2 = new javax.swing.JPanel();
        btnCancelar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnAlterar = new javax.swing.JButton();
        btn_levantar = new javax.swing.JButton();
        jPanel7 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        status_mensagem_primaria = new javax.swing.JLabel();
        status_mensagem_secundaria = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Levantamentos");

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(""));

        jLabel3.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        jLabel3.setText("Banco");

        cmbBanco.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbBancoActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        jLabel5.setText("Valor a Depositar :");

        txtValorLevantamento.setFont(new java.awt.Font("Lucida Grande", 1, 24)); // NOI18N

        jLabel6.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        jLabel6.setText("Nº. do Borderaux :");

        lbValorBanco.setFont(new java.awt.Font("Lucida Grande", 1, 24)); // NOI18N
        lbValorBanco.setForeground(new java.awt.Color(0, 102, 102));

        lb10.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N

        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder("Observação"));

        txtareaOBS.setColumns(20);
        txtareaOBS.setRows(5);
        jScrollPane1.setViewportView(txtareaOBS);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 405, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jScrollPane1)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtNumeroBorderaux, javax.swing.GroupLayout.DEFAULT_SIZE, 117, Short.MAX_VALUE)
                            .addComponent(txtValorLevantamento)))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(cmbBanco, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbValorBanco, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lb10, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addGap(7, 7, 7)
                        .addComponent(cmbBanco, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(lb10, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lbValorBanco, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 90, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNumeroBorderaux, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtValorLevantamento, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(36, 36, 36))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(7, 7, 7)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(""));

        btnCancelar.setBackground(new java.awt.Color(255, 0, 51));
        btnCancelar.setText("Saír");
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });

        btnEliminar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/eliminar_16x16.png"))); // NOI18N
        btnEliminar.setText("Eliminar");
        btnEliminar.setEnabled(false);
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });

        btnAlterar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/alterar_16x16.png"))); // NOI18N
        btnAlterar.setText("Alterar");
        btnAlterar.setEnabled(false);
        btnAlterar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAlterarActionPerformed(evt);
            }
        });

        btn_levantar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/salvar_16x16.png"))); // NOI18N
        btn_levantar.setText("Levantar");
        btn_levantar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_levantarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(158, 158, 158)
                .addComponent(btn_levantar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnAlterar)
                .addGap(18, 18, 18)
                .addComponent(btnEliminar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnCancelar)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(16, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnAlterar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnCancelar, javax.swing.GroupLayout.DEFAULT_SIZE, 40, Short.MAX_VALUE)
                    .addComponent(btn_levantar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnEliminar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        jPanel7.setBackground(new java.awt.Color(0, 102, 102));

        jLabel19.setFont(new java.awt.Font("Tahoma", 1, 20)); // NOI18N
        jLabel19.setText("LEVANTAMENTOS  BANCÁRIOS");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(184, 184, 184)
                .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel19, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        status_mensagem_primaria.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        status_mensagem_primaria.setForeground(new java.awt.Color(204, 153, 0));
        status_mensagem_primaria.setText("sahdbvhsdva");

        status_mensagem_secundaria.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        status_mensagem_secundaria.setText("...");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(status_mensagem_secundaria, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(status_mensagem_primaria, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(status_mensagem_primaria)
                .addGap(12, 12, 12)
                .addComponent(status_mensagem_secundaria)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public boolean validar_numero_menor()
    {
        //        if(txtValorTranferencia.getText() != null){
        if ( Double.parseDouble( txtValorLevantamento.getText().trim() ) == 0 )
        {
            util.ui.Mensagem.showMessageDialog( null, "Atenção\nInsira o valor a levantar na Conta!" );
            txtValorLevantamento.requestFocus();
            return false;
        }
        return true;

    }

    public boolean validar_descricao()
    {
        //        if(txtValorTranferencia.getText() != null){
        if ( txtareaOBS.getText().equals( "" ) )
        {
            util.ui.Mensagem.showMessageDialog( null, "Atenção\nDigite a descrição do levantamento do Valor!" );
            txtareaOBS.requestFocus();
            return false;
        }
        return true;

    }

    public boolean validar_borderaux()
    {
        //        if(txtValorTranferencia.getText() != null){
        if ( txtNumeroBorderaux.getText().equals( "" ) )
        {
            util.ui.Mensagem.showMessageDialog( null, "Atenção\nDigite o número do borderaux!" );
            txtNumeroBorderaux.requestFocus();
            return false;
        }
        return true;

    }

    public boolean validar_valor_saldo()
    {

//        TbBanco banco = bancoDao.findTbBanco( getIdBancoDestino() );

//           valor = banco.getSaldoBanco() - valor;
//        if ( ( Double.parseDouble( txtValorLevantamento.getText() ) ) > banco.getSaldoBanco() )
//        {
//            util.ui.Mensagem.showMessageDialog( null, "Atenção\nO valor a levantar não pode ser superior ao saldo do Banco!" );
//            txtValorLevantamento.requestFocus();
//            return false;
//        }
        return true;
    }


    private void cmbBancoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbBancoActionPerformed
        // TODO add your handling code here:
        setDados();

    }//GEN-LAST:event_cmbBancoActionPerformed
//    banco = bancoDao.findTbBanco( getIdBanco() );

    private void setDados()
    {

//        banco = bancoDao.findTbBanco( getIdBancoDestino() );
//        lbValorBanco.setText( banco.getSaldoBanco().toString() );
//        lb10.setText( "Saldo Actual" );

    }

    private void btn_levantarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_levantarActionPerformed
        // TODO add your handling code here:
        enviar();
    }//GEN-LAST:event_btn_levantarActionPerformed

    private void btnAlterarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAlterarActionPerformed
        // TODO add your handling code here:
//        alterar();

    }//GEN-LAST:event_btnAlterarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main( String args[] )
    {
        java.awt.EventQueue.invokeLater( new Runnable()
        {
            public void run()
            {
                new LevantamentoBancarioVisao( 1 ).setVisible( true );
            }
        } );
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAlterar;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnEliminar;
    public static javax.swing.JButton btn_levantar;
    private javax.swing.JComboBox cmbBanco;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lb10;
    private javax.swing.JLabel lbValorBanco;
    public static javax.swing.JLabel status_mensagem_primaria;
    public static javax.swing.JLabel status_mensagem_secundaria;
    private javax.swing.JTextField txtNumeroBorderaux;
    private javax.swing.JTextField txtValorLevantamento;
    private javax.swing.JTextArea txtareaOBS;
    // End of variables declaration//GEN-END:variables

   
}
