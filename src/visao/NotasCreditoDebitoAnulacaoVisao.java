/*

 2259 - ImprimirNota
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package visao;

import java.sql.Connection;
import comercial.controller.MovimentacaoController;
import comercial.controller.ItemVendasController;
import comercial.controller.LoteController;
import comercial.controller.PagamentoMensalidadeController;
import comercial.controller.ProdutosController;
import comercial.controller.TipoProdutosController;
import controller.ItemVendaController;
import controller.StockController;
import controller.TipoClienteController;
import controller.VendaController;
import dao.*;
import entity.*;
//import hotel.controller.ExtratoContaClienteController;
import java.awt.Component;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.persistence.EntityManagerFactory;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import kitanda.util.CfMethods;
import lista.ListaNotaDebito;
import modelo.ClienteModelo;
import modelo.ItemVendaModelo;
import modelo.ProdutoModelo;
import modelo.StockModelo;
import modelo.TipoClienteModelo;
import modelo.VendaModelo;
import util.BDConexao;
import static util.DVML.*;
import util.DVML;
import util.DVML.Abreviacao;
import static util.DVML.ESTADO_NOTA.ANULADO;
import util.JPAEntityMannagerFactoryUtil;
import util.MetodosUtil;
import static util.MetodosUtil.esvaziar_tabela;
import static util.MetodosUtil.showMessageUtil;
import static visao.NotaLevantamentoVisao.txtRefDoc;
import static visao.NotasCreditoDebitoVisao.*;

/**
 *
 * @author Domingos Dala Vunge
 */
public class NotasCreditoDebitoAnulacaoVisao extends javax.swing.JFrame implements Runnable {

    private static EntityManagerFactory emf = JPAEntityMannagerFactoryUtil.em;
    private static ProdutosController produtosController;
    private static TipoProdutosController tipoProdutosController;
    private static ItemVendasController itemVendasController;
    private static LoteController loteController;
    private ItemVendaDao itemVendaDao;
    private VasilhameDao vasilhameDao;
    private static DescontoDao descontoDao;
    private static PrecoDao precoDao;
    private static VendaDao vendaDao;
//    private BancoDao bancoDao;
    private NotasItem notasItem;
    private TbStock stock_local;
    private Notas notas;
    public static ProdutoDao produtoDao;
    private static StockDao stockDao;
    private UsuarioDao usuarioDao;
    private DocumentoDao documentoDao;
    private static ClienteDao clienteDao;
    private MoedaDao moedaDao;
    private AnoEconomicoDao anoEconomicoDao;
    private static ArmazemDao armazemDao;
    private NotasItemDao notasItemDao;
    private TbVasilhame vasilhame;
    private Moeda moeda;
    private AnoEconomico anoEconomico;
    private static BDConexao conexao;
    private StockModelo stockModelo;
    private TipoClienteController tipoClienteController;
    private VendaController vendaController;
    private ItemVendaController itemVendaController;
    private ItemVendaModelo itemVendaModelo;
    private VendaModelo vendaModelo;
    private ClienteModelo clienteModelo;
    private CambioDao cambioDao;
    private Documento documento;
    private static ProdutoImpostoDao produtoImpostoDao;
    private Cambio cambio;
    private TipoProdutoDao tipoProdutoDao;
    private int cod_usuario;
    private TipoClienteModelo tipoClienteModelo;
    private StockController stockController;
    private int linha = 0, coordenada = 1, doc_prox_cod = 0;
    private double soma_total = 0, total_iva = 0;
    private ProdutoModelo produtoModelo;
    private static ProdutoIsentoDao produtoIsentoDao;
    private static int linha_actual = -1;
    private Abreviacao abreviacao;
    private String prox_doc;
    private static String codFactura = "";
    private Thread t;

    public NotasCreditoDebitoAnulacaoVisao(int cod_usuario, BDConexao conexao) throws SQLException {
        initComponents();

//        ((AbstractDocument) txtRefDoc.getDocument()).setDocumentFilter(new DocumentFilter() {
//            @Override
//            public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
//                    throws BadLocationException {
//                if (text != null) {
//                    super.insertString(fb, offset, text.toUpperCase(), attr);
//                }
//            }
//
//            @Override
//            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
//                    throws BadLocationException {
//                if (text != null) {
//                    text = text.toUpperCase();
//                }
//                super.replace(fb, offset, length, text, attrs);
//            }
//        });
        ((AbstractDocument) txtRefDoc.getDocument()).setDocumentFilter(new DocumentFilter() {

            private boolean atualizando = false;

            @Override
            public void insertString(FilterBypass fb, int offset, String text,
                    AttributeSet attr) throws BadLocationException {

                if (text == null || atualizando) {
                    return;
                }

                replace(fb, offset, 0, text, attr);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text,
                    AttributeSet attrs) throws BadLocationException {

                if (atualizando) {
                    return;
                }

                if (text == null) {
                    text = "";
                }

                // Converter para maiúsculas
                text = text.toUpperCase();

                String textoAtual = fb.getDocument().getText(
                        0, fb.getDocument().getLength()
                );

                String textoFinal = textoAtual.substring(0, offset)
                        + text
                        + textoAtual.substring(offset + length);

                // Inserir o ano económico quando for digitado FR ou FT
                if (textoFinal.equals("FR") || textoFinal.equals("FT")) {

                    String anoEconomico = lb_ano_academico.getText().trim();

                    if (!anoEconomico.isEmpty()) {
                        textoFinal += " " + anoEconomico + "/";
                    }
                }

                atualizando = true;

                try {
                    fb.replace(
                            0,
                            fb.getDocument().getLength(),
                            textoFinal,
                            attrs
                    );

                    // Colocar o cursor imediatamente depois da barra
                    // quando o prefixo e o ano forem inseridos
                    final String textoInserido = textoFinal;

                    javax.swing.SwingUtilities.invokeLater(() -> {
                        if (textoInserido.endsWith("/")
                                && (textoInserido.startsWith("FR ")
                                || textoInserido.startsWith("FT "))) {

                            txtRefDoc.setCaretPosition(
                                    txtRefDoc.getDocument().getLength()
                            );
                        }
                    });

                } finally {
                    atualizando = false;
                }
            }
        });

        setLocationRelativeTo(null);
        setResizable(false);

        this.cod_usuario = cod_usuario;
        this.conexao = conexao;
        produtosController = new ProdutosController(NotasCreditoDebitoAnulacaoVisao.conexao);
        tipoProdutosController = new TipoProdutosController(NotasCreditoDebitoAnulacaoVisao.conexao);
        loteController = new LoteController(conexao);
        setWindowsListener();
        init();
    }

//    public NotasCreditoDebitoAnulacaoVisao( int cod_usuario, int codVenda, Hospedaria hospedaria, BDConexao conexao )
//    {
//        initComponents();
//        setLocationRelativeTo( null );
//        setResizable( false );
//        this.cod_usuario = cod_usuario;
//        this.conexao = conexao;
//        setWindowsListener();
//        init();
//
//        if ( codVenda > 0 )
//        {
//            VendasController vendasController = new VendasController( conexao );
//            TbVenda venda = ( TbVenda ) vendasController.findById( codVenda );
//            mostrar( venda.getCodFact() );
//
//            System.out.println( "CHEGUEI AQUI....." );
//
//        }
//
//    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jMenuItem1 = new javax.swing.JMenuItem();
        buttonGroup2 = new javax.swing.ButtonGroup();
        jPanel5 = new javax.swing.JPanel();
        lbPreco4 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        motivoJTextArea = new javax.swing.JTextArea();
        txtRefDoc = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        lbValorEnregue = new javax.swing.JLabel();
        lbTroco = new javax.swing.JLabel();
        lbDesconto = new javax.swing.JLabel();
        lbTotalPagar = new javax.swing.JLabel();
        lbData = new javax.swing.JLabel();
        lbUsuario = new javax.swing.JLabel();
        lbCliente = new javax.swing.JLabel();
        lb_ano_academico = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        btnCancelar = new javax.swing.JButton();
        anularJButton = new javax.swing.JButton();
        lb_proximo_documento = new javax.swing.JLabel();
        lb_ano_academico1 = new javax.swing.JLabel();

        jMenuItem1.setText("jMenuItem1");

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("...:::::  KITANDA - Anulação de Vendas ::::...");

        jPanel5.setBorder(javax.swing.BorderFactory.createTitledBorder(""));

        lbPreco4.setFont(new java.awt.Font("Lucida Grande", 1, 14)); // NOI18N
        lbPreco4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbPreco4.setText("Ref. Documento");
        lbPreco4.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        jScrollPane2.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Motivo da Alteração ou Rectificação", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.TOP, new java.awt.Font("SansSerif", 1, 14))); // NOI18N

        motivoJTextArea.setColumns(20);
        motivoJTextArea.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        motivoJTextArea.setRows(5);
        jScrollPane2.setViewportView(motivoJTextArea);

        txtRefDoc.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                txtRefDocActionPerformed(evt);
            }
        });

        table.setFont(new java.awt.Font("Times New Roman", 0, 12)); // NOI18N
        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][]
            {

            },
            new String []
            {
                "Cod.Art", "Descrição", "Preço", "Qtd.", "Desconto(%)", "IVA", "Valor", "Valor(IVA)"
            }
        )
        {
            Class[] types = new Class []
            {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean []
            {
                false, false, false, true, false, false, false, false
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
        table.addPropertyChangeListener(new java.beans.PropertyChangeListener()
        {
            public void propertyChange(java.beans.PropertyChangeEvent evt)
            {
                tablePropertyChange(evt);
            }
        });
        jScrollPane1.setViewportView(table);
        table.getColumnModel().getSelectionModel().setSelectionMode(javax.swing.ListSelectionModel.SINGLE_INTERVAL_SELECTION);

        lbValorEnregue.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        lbValorEnregue.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbValorEnregue.setText("Valor Entregue :");

        lbTroco.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        lbTroco.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbTroco.setText("Troco:");

        lbDesconto.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        lbDesconto.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbDesconto.setText("Desconto :");

        lbTotalPagar.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        lbTotalPagar.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbTotalPagar.setText("Total a Pagar :");

        lbData.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        lbData.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbData.setText("Data:");

        lbUsuario.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        lbUsuario.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbUsuario.setText("Usuário:");

        lbCliente.setFont(new java.awt.Font("Lucida Grande", 1, 12)); // NOI18N
        lbCliente.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lbCliente.setText("Cliente:");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addComponent(lbPreco4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(70, 70, 70)
                                .addComponent(lbCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 334, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lbData, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lbDesconto, javax.swing.GroupLayout.PREFERRED_SIZE, 317, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lbTotalPagar, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(lbValorEnregue, javax.swing.GroupLayout.DEFAULT_SIZE, 212, Short.MAX_VALUE)
                                    .addComponent(lbTroco, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING)))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(txtRefDoc, javax.swing.GroupLayout.PREFERRED_SIZE, 232, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lbUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 233, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(lbPreco4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtRefDoc, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbData, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lbUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 151, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbTotalPagar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbValorEnregue, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbTroco, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbDesconto, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        lb_ano_academico.setFont(new java.awt.Font("Lucida Grande", 3, 16)); // NOI18N
        lb_ano_academico.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lb_ano_academico.setText("2020");
        lb_ano_academico.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        jPanel6.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Operações", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("SansSerif", 1, 14))); // NOI18N

        btnCancelar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/LOGOUT - VERMELHO/Logout 32x32.png"))); // NOI18N
        btnCancelar.setText("FECHAR ESTA JANELA");
        btnCancelar.setAlignmentX(0.5F);
        btnCancelar.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                btnCancelarActionPerformed(evt);
            }
        });

        anularJButton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/img32x32/_cancel.png"))); // NOI18N
        anularJButton.setText("EFECTUAR A ANULAÇÃO");
        anularJButton.setToolTipText("Emitir nota de credito de anulamento");
        anularJButton.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                anularJButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(btnCancelar, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(anularJButton)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(69, 69, 69)
                .addComponent(anularJButton)
                .addGap(18, 18, 18)
                .addComponent(btnCancelar, javax.swing.GroupLayout.DEFAULT_SIZE, 64, Short.MAX_VALUE)
                .addGap(46, 46, 46))
        );

        lb_proximo_documento.setFont(new java.awt.Font("Lucida Grande", 1, 16)); // NOI18N
        lb_proximo_documento.setText("PRÓXIMO DOC. : XX PP/A1");

        lb_ano_academico1.setFont(new java.awt.Font("Lucida Grande", 3, 16)); // NOI18N
        lb_ano_academico1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_ano_academico1.setText("ANO ECONÔMICO");
        lb_ano_academico1.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(lb_proximo_documento, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lb_ano_academico1, javax.swing.GroupLayout.PREFERRED_SIZE, 189, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lb_ano_academico, javax.swing.GroupLayout.PREFERRED_SIZE, 189, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_ano_academico)
                    .addComponent(lb_ano_academico1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lb_proximo_documento, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))))
        );

        getAccessibleContext().setAccessibleName("...:::::  KITANDA - FACTURAÃO ::::...");

        pack();
    }// </editor-fold>//GEN-END:initComponents


    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void anularJButtonActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_anularJButtonActionPerformed
    {//GEN-HEADEREND:event_anularJButtonActionPerformed

        procedimento_anular_nota();

    }//GEN-LAST:event_anularJButtonActionPerformed

    private void txtRefDocActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_txtRefDocActionPerformed
    {//GEN-HEADEREND:event_txtRefDocActionPerformed
        // TODO add your handling code here:
        procedimento_busca();

    }//GEN-LAST:event_txtRefDocActionPerformed

    private void tablePropertyChange(java.beans.PropertyChangeEvent evt)//GEN-FIRST:event_tablePropertyChange
    {//GEN-HEADEREND:event_tablePropertyChange
        if (table.getSelectedColumn() == 3) {
//            actualizarPreco();
            System.out.println("Qtd......");
            actualizarQtdTable();
        }
    }//GEN-LAST:event_tablePropertyChange


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton anularJButton;
    private javax.swing.JButton btnCancelar;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup buttonGroup2;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lbCliente;
    private javax.swing.JLabel lbData;
    private javax.swing.JLabel lbDesconto;
    private javax.swing.JLabel lbPreco4;
    private javax.swing.JLabel lbTotalPagar;
    private javax.swing.JLabel lbTroco;
    private javax.swing.JLabel lbUsuario;
    private javax.swing.JLabel lbValorEnregue;
    private javax.swing.JLabel lb_ano_academico;
    private javax.swing.JLabel lb_ano_academico1;
    private javax.swing.JLabel lb_proximo_documento;
    private javax.swing.JTextArea motivoJTextArea;
    public static javax.swing.JTable table;
    private static javax.swing.JTextField txtRefDoc;
    // End of variables declaration//GEN-END:variables

    @Override
    public void run() {

    }

    public void actualizar_quantidade(double quantidade, TbStock stock) {

        double qtd = (stock.getQuantidadeExistente() - quantidade);
        stock.setQuantidadeExistente((double) qtd);
        try {
            stockDao.edit(stock);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Falha ao actualizar a quantidade do produto no stock");
        }

        //MetodosUtil.subtrai_quantidade( i, quantidade, id_armzem, conexao );
    }

    public void limpar() {

        soma_total = 0;
        lbTotalPagar.setText("");
        lbDesconto.setText("");
        lbValorEnregue.setText("");
        lbTroco.setText("");
        lbUsuario.setText("");
        lbData.setText("");
        lbCliente.setText("");
        motivoJTextArea.setText("");

    }

    public boolean campos_invalido_imprimir() {

        if (cambio == null) {
            util.ui.Mensagem.showMessageDialog(null, "Por favor seleccione a moeda", "AVISO", JOptionPane.WARNING_MESSAGE);
            return true;
        }

        return false;

    }

    public boolean possivel_quantidade(int cod_produto, double qtd) {

        //System.err.println(conexao.getQuantidade_Existente_Publico(getFkProduto(), getCodigoArmazem()));  
        //  TbStock stock =  stockDao.getStockByDescricao(getFkProduto(), getCodigoArmazem() );
        double quant_possivel = conexao.getQuantidade_Existente_Publico(cod_produto, getVenda().getIdArmazemFK().getCodigo()) - conexao.getQuantidade_minima_publico(cod_produto, getVenda().getIdArmazemFK().getCodigo());
        //int quant_possivel = stock.getQuantidadeExistente() -  stock.getQuantBaixa();

        return quant_possivel >= qtd;

    }


    /* CRIACAO DO GETS  */
    public static int getIdCliente() {
        try {
//            return clienteDao.getClienteByNome ( cmbCliente.getSelectedItem ().toString () ).getCodigo ();
            return 1;
        } catch (Exception e) {
            return 0;
        }

    }

    public int getIdDocumento() {
        try {
            return DOC_NOTA_CREDITO_NC;
        } catch (Exception e) {
            return 0;
        }
    }

    public static String getDescricao_Produto() {
        return produtoDao.findTbProduto(getFkProduto()).getDesignacao();
    }

    private void atualizarCMBVendas() {
        VendaDao tbVendaDao = new VendaDao(emf);

        Object[] listarVendaDoDocumento = tbVendaDao.listarDocumentoRetificaveisComOsSeguintesPKs(1, 2);

        if (listarVendaDoDocumento != null) {
//            cmbFactura.setModel( new DefaultComboBoxModel( listarVendaDoDocumento ) );
//            cmbFactura.setSelectedIndex( -1 );
        } else {

        }

    }

    public String getDataActual() {
        Calendar calendario = Calendar.getInstance();

        //buscar data
        int dia = calendario.get(Calendar.DAY_OF_MONTH);
        int mes = calendario.get(Calendar.MONTH);
        int ano = calendario.get(Calendar.YEAR);

        int hora = calendario.get(Calendar.HOUR_OF_DAY);
        int minuto = calendario.get(Calendar.MINUTE);
        int segundo = calendario.get(Calendar.SECOND);
        String data = ano + "-" + (mes + 1) + "-" + dia + " " + hora + ":" + minuto + ":" + segundo;

        return data;

    }

    public double getDescontoActual() throws SQLException {

        ResultSet resultado = conexao.executeQuery("SELECT valor FROM tb_desconto WHERE idDesconto = 1");
        double valor = 0;
        if (resultado.next()) {
            valor = resultado.getDouble("valor");
        }
        return valor;

    }

    public void actualizar_quantidade(int cod, int quantidade) {

        String sql = "UPDATE tb_stock SET quantidade_existente =  " + (getQuantidadeProduto(cod) - quantidade) + " WHERE cod_produto_codigo = " + cod + " AND  cod_armazem = " + getVenda().getIdArmazemFK().getCodigo();
        System.out.println("Quantidade   : " + quantidade);
        conexao.executeUpdate(sql);

    }

    public int getQuantidadeProduto(int cod_produto) {

        String sql = "SELECT quantidade_existente FROM  tb_stock WHERE  cod_produto_codigo = " + cod_produto + " AND cod_armazem = " + getVenda().getIdArmazemFK().getCodigo();

        ResultSet rs = BDConexao.getInstancia().executeQuery(sql);

        try {
            if (rs.next()) {
                return rs.getInt("quantidade_existente");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return 0;
        }

        return 0;
    }

    public int getLastCodigo(String tabela) {

        String sql = "SELECT max(codigo) FROM " + tabela;

        ResultSet rs = BDConexao.getInstancia().executeQuery(sql);

        try {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return 0;
        }

        return 0;
    }

    public static TbVenda getVenda() {
        codFactura = txtRefDoc.getText();
        //String codFactura = (String) cmbFactura.getSelectedItem();
        return new VendaDao(emf).findByCodFact(codFactura);
    }

    public static void main(String[] args) throws SQLException {
        new NotasCreditoDebitoAnulacaoVisao(15, BDConexao.getInstancia()).show(true);
    }

    public static boolean estado_critico() throws SQLException {
        TbStock stock = stockDao.getStockByDescricao(getFkProduto(), getVenda().getIdArmazemFK().getCodigo());
        double qtd_minima = stock.getQuantBaixa(),
                qtd_existente = stock.getQuantidadeExistente(),
                qtd_critica = stock.getQuantCritica();

//           return conexao.getQuantidade_minima_publico(getFkProduto(), getCodigoArmazem() ) < conexao.getQuantidade_Existente_Publico( getFkProduto(), getCodigoArmazem()  ) 
//                   && conexao.getQuantidade_Existente_Publico( getFkProduto(), getCodigoArmazem()  )  <= conexao.getQuantidade_critica_public( getFkProduto(), getCodigoArmazem() );
//   
        return qtd_minima < qtd_existente
                && qtd_existente <= qtd_critica;

    }

    public static boolean possivel_quantidade() throws SQLException {

//        int quant_possivel = conexao.getQuantidade_Existente_Publico ( getFkProduto (), getVenda().getIdArmazemFK ().getCodigo () ) - conexao.getQuantidade_minima_publico ( getFkProduto (), getVenda().getIdArmazemFK ().getCodigo () );
//        //int quant_possivel = stock.getQuantidadeExistente() -  stock.getQuantBaixa();
//
//        return quant_possivel >= getQuantidade ();
        return true;
    }

    public static boolean isStocavel(String status) {
        try {
            if (status.equals("true")) {
                return true;
            } else {
                return false;
            }
        } catch (Exception e) {
            return true;
        }

    }

    //devolve o codigo_barra de uma determinada tabela
    public double getPrecoProduto(int codProduto, boolean stocavel) {

        String sql = "";

        if (stocavel) {
            sql = "SELECT preco_venda FROM tb_stock WHERE( cod_produto_codigo = " + codProduto + " AND cod_armazem = " + getVenda().getIdArmazemFK().getCodigo() + ")";
        } else {
            sql = "SELECT preco FROM tb_produto WHERE( codigo = " + codProduto + ")";
            util.ui.Mensagem.showMessageDialog(null, "O produto provavelmente nap estocavel!...");
        }
        ResultSet rs = conexao.executeQuery(sql);

        try {
            if (rs.next()) {
                if (stocavel) {
                    return rs.getDouble("preco_venda");
                } else {
                    return rs.getDouble("preco");
                }
            }
        } catch (SQLException ex) {
            return 0;
        }

        return 0;
    }

    public boolean setCredito() {
        //return rbCredito.isSelected();
        return false;
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">    
    private void init() {
        vasilhameDao = new VasilhameDao(emf);
        descontoDao = new DescontoDao(emf);
        precoDao = new PrecoDao(emf);
        produtoDao = new ProdutoDao(emf);
        vendaDao = new VendaDao(emf);
        stockDao = new StockDao(emf);
        usuarioDao = new UsuarioDao(emf);
        clienteDao = new ClienteDao(emf);
        armazemDao = new ArmazemDao(emf);
        notasItemDao = new NotasItemDao(emf);
        itemVendaDao = new ItemVendaDao(emf);
        tipoProdutoDao = new TipoProdutoDao(emf);
//        bancoDao = new BancoDao( emf );
        anoEconomicoDao = new AnoEconomicoDao(emf);
        documentoDao = new DocumentoDao(emf);
        moedaDao = new MoedaDao(emf);
        cambioDao = new CambioDao(emf);
        produtoImpostoDao = new ProdutoImpostoDao(emf);
        produtoIsentoDao = new ProdutoIsentoDao(emf);

        mostrar_ano_economico_serie();
        lb_proximo_documento.setText("");

        atualizarCMBVendas();
        anularJButton.setVisible(false);
        motivoJTextArea.getDocument().addDocumentListener(new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                atualizarBtnSalvar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                atualizarBtnSalvar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
            }
        });

    }// </editor-fold>   

    private void mostrar_ano_economico_serie() {
        this.anoEconomico = anoEconomicoDao.getLastObject();
        lb_ano_academico.setText(this.anoEconomico.getSerie());
    }

    private void mostrar_proximo_codigo_documento() {
        lb_proximo_documento.setText(pegarProxDoc(DVML.DOC_NOTA_CREDITO_NC));
    }

    private void actualizar_cod_doc() {
        Documento documento = documentoDao.findDocumento(DVML.DOC_NOTA_CREDITO_NC);

        documento.setCodUltimoDoc(doc_prox_cod);
        documento.setDescricaoUltimoDoc(pegarProxDoc(DVML.DOC_NOTA_CREDITO_NC));
        documento.setUltimaData(new Date());

        try {
            documentoDao.edit(documento);
        } catch (Exception e) {
            System.err.println("Falha ao actualizar o documento");
        }
    }

    private void setWindowsListener() {
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                mostrar_proximo_codigo_documento();
            }
        });

    }

    private void actualizar_abreviacao() {

        if (DVML.DOC_FACTURA_RECIBO_FR == getIdDocumento()) {

            this.abreviacao = Abreviacao.FR_A4;

        } else if (DVML.DOC_FACTURA_FT == getIdDocumento()) {
            this.abreviacao = Abreviacao.FA;
        } else if (DVML.DOC_FACTURA_PROFORMA_PP == getIdDocumento()) {
            this.abreviacao = Abreviacao.PP;
        } else if (DVML.DOC_NOTA_CREDITO_NC == getIdDocumento()) {
            this.abreviacao = Abreviacao.NC;
        } else if (DVML.DOC_NOTA_DEBITO_ND == getIdDocumento()) {
            this.abreviacao = Abreviacao.ND;
        }

    }

    private void procedimento_anular_nota() {
        TbVenda venda = getVenda();

        if (venda != null) {
            if (venda.getStatusEliminado().equals("false")) {
                Date data_actual = new Date();
                Date documento_ref_data = venda.getDataVenda();
                if (documento_ref_data != null) {
                    if (MetodosUtil.menor_data_1_data_2(data_actual, documento_ref_data)) {
                        util.ui.Mensagem.showMessageDialog(null, "Caro usário verifique a data do sistema", "AVISO", JOptionPane.WARNING_MESSAGE);
                    } else {
                        anularFaturaNota();
                    }
                }
            } else {
                showMessageUtil("Este documento já foi eliminado.", TIPO_MENSAGEM_INFOR);
            }
        } else {
            util.ui.Mensagem.showMessageDialog(null, "Não existe documento com esta referência ou já foi eliminado.", "Aviso", JOptionPane.WARNING_MESSAGE);
        }

    }

//    public void anularFaturaNota()
//    {
//        boolean anular = exibirMensagemConfirmacao( this, "Mensagem de confirmação", "Deseja mesmo anular esta factura?" ) == 0;
//
//        if ( anular )
//        {
//            TbVenda venda_local = getVenda();
//            Date data_actual = new Date();
//
//            Calendar calendarHoje = Calendar.getInstance();
//            Calendar calendarVenda = Calendar.getInstance();
//            calendarVenda.setTime( venda_local.getDataVenda() );
//            System.err.println( "Venda : " + new SimpleDateFormat( "dd/MMM/yyyy" ).format( venda_local.getDataVenda() ) );
//            System.err.println( "Hoje : " + new SimpleDateFormat( "dd/MMM/yyyy" ).format( new Date() ) );
//            System.err.println( "calendarHoje.after ( calendarVenda ): " + calendarVenda.after( calendarHoje ) );
//
//            boolean dataDeHojePosteriorADataDaVenda = calendarHoje.after( calendarVenda );
//
//            if ( dataDeHojePosteriorADataDaVenda )
//            {
//
//                TbVenda nota_local = new TbVenda();
//
//                nota_local.setCodigoUsuario( usuarioDao.findTbUsuario( cod_usuario ) );
//                nota_local.setTotalVenda( venda_local.getTotalVenda() );
//                nota_local.setPerformance( "false" );
//                nota_local.setCredito( "false" );
//                nota_local.setValorEntregue( venda_local.getValorEntregue() );
//                nota_local.setTroco( venda_local.getTroco() );
//                nota_local.setIdArmazemFK( venda_local.getIdArmazemFK() );
//                nota_local.setDataVenda( new Date() );
//                nota_local.setHora( new Date() );
//                nota_local.setDataVencimento( venda_local.getDataVencimento() );
//                //Dados do cliente
//                nota_local.setNomeCliente( venda_local.getNomeCliente() );
//                nota_local.setClienteNif( venda_local.getClienteNif() );
//                nota_local.setCodigoCliente( venda_local.getCodigoCliente() );
//
//                nota_local.setDescontoTotal( venda_local.getDescontoTotal() );
//                nota_local.setTotalGeral( venda_local.getTotalGeral() );
    ////                notas.setIdBanco( venda_local.getIdBanco() );
//                nota_local.setStatusEliminado( "true" );
//                nota_local.setFkAnoEconomico( this.anoEconomico );
//                nota_local.setFkCambio( venda_local.getFkCambio() );
//                // notas.setFkDocumento( getDocumento() );
//                nota_local.setFkDocumento( getDocumento() );
//
////                nota_local.setMotivo( motivoJTextArea.getText() );
//                System.err.println( "#1 prox_doc: " + pegarProxDoc( DVML.DOC_NOTA_CREDITO_NC ) );
//                nota_local.setCodFact( pegarProxDoc( DVML.DOC_NOTA_CREDITO_NC ) );
//                nota_local.setRefCodFact( venda_local.getCodFact() );
//                nota_local.setTotalIva( venda_local.getTotalIva() );
////#HASH_TESTE                notas.setHashCod ( MetodosUtil.criptografia_hash ( notas.getCodNota () ) );
//
////                notas.setHashCod( MetodosUtil.criptografia_hash( prox_doc ) );
//                nota_local.setHashCod( MetodosUtil.criptografia_hash( nota_local, getGrossTotal( venda_local ), conexao ) );
//
//                nota_local.setTotalPorExtenso( "0" );
//                System.out.println( "STATUS:hash cod processado." );
//                nota_local.setAssinatura( MetodosUtil.assinatura_doc( nota_local.getHashCod() ) );
//                //notas.setDataNota( new Date() );
//                nota_local.setRefDataFact( venda_local.getDataVenda() );
//                System.out.println( "STATUS:documento assinado com sucesso." );
//                nota_local.setDescontoComercial( venda_local.getDescontoComercial() );
//                nota_local.setDescontoFinanceiro( venda_local.getDescontoFinanceiro() );
//                nota_local.setTotalIncidencia( venda_local.getTotalIncidencia() );
//                nota_local.setTotalIncidenciaIsento( venda_local.getTotalIncidenciaIsento() );
//
//                nota_local.setStatusEliminado( ANULADO.toString() );
////                nota_local.setAreaVenda( venda_local.getAreaVenda() );
//                nota_local.setObs( motivoJTextArea.getText() );
//                nota_local.setGorjeta( venda_local.getGorjeta() );
//
//                try
//                {
//                    Integer last_nota = VendaDao.criarVendaComProcedu( nota_local, conexao );
//
//                    System.out.println( "STATUS:factura criada com sucesso." );
//                    boolean documentosalvoComSucesso = salvarItemNotaAnulamento( last_nota, venda_local );
//
//                    if ( documentosalvoComSucesso )
//                    {
//
//                        if ( venda_local.getFkDocumento().getPkDocumento().equals( DVML.DOC_FACTURA_FT ) || venda_local.getFkDocumento().getPkDocumento().equals( DVML.DOC_RECIBO_RC ) )
//                        {
//                            ExtratoContaClienteController.registro_movimento_conta_cliente( nota_local, conexao );
//                        }
//
//                        alterarStatusVenda( venda_local );
//
//                        if ( venda_local.getFkDocumento().getPkDocumento() == DVML.DOC_RECIBO_RC )
//                        {
//                            //eliminar as armotizações da referência do documento
//                            if ( !Objects.isNull( VendaDao.findByCodFact( venda_local.getRefCodFact() ) ) )
//                            {
//                                eliminar_amortizacoes( VendaDao.findByCodFact( venda_local.getRefCodFact() ).getCodigo() );
//                            }
//
//                        }
//
//                        actualizar_cod_doc();
//                        HashMap hashMap = new HashMap();
//                        String telefone = venda_local.getCodigoCliente().getTelefone();
//                        String morada = venda_local.getCodigoCliente().getMorada();
//                        String email = venda_local.getCodigoCliente().getEmail();
//
//                        List<TbProduto> lista_produto_isentos = new ArrayList<>();
//                        lista_produto_isentos = getProdutosIsentos( venda_local );
//                        String motivos_isentos = MetodosUtil.getMotivoIsensaoProdutos( lista_produto_isentos );
//                        System.err.println( "MOTIVOS: " + motivos_isentos );
//
////                    boolean clienteConsumidorFinal = venda.getCodigoCliente ().getNome ().equalsIgnoreCase ( "Consumidor Final" );
//                        boolean clienteNaoInformouOTelefone = telefone == null || telefone.isEmpty();
//                        boolean clienteNaoInformouAMorada = morada == null || morada.isEmpty();
//                        boolean clienteNaoInformouOEmail = email == null || email.isEmpty();
////                    hashMap.put ( "_CLIENTE_NOME", DVML._NAO_INCLUIR );
////                    hashMap.put ( "_CLIENTE_NIF", DVML._NAO_INCLUIR );
//
//                        if ( clienteNaoInformouOEmail )
//                        {
//                            hashMap.put( "_CLIENTE_EMAIL", DVML._NAO_INCLUIR );
//                        }
//                        if ( clienteNaoInformouOTelefone )
//                        {
//                            hashMap.put( "_CLIENTE_TELEFONE", DVML._NAO_INCLUIR );
//                        }
//                        if ( clienteNaoInformouAMorada )
//                        {
//                            hashMap.put( "_CLIENTE_MORADA", DVML._NAO_INCLUIR );
//                        }
//                        procedimento_limpar_dados();
//
//                        PagamentoMensalidadeController pagamentoMensalidadeController = new PagamentoMensalidadeController( conexao.getConnectionAtiva() );
//                        itemVendasController = new ItemVendasController( conexao );
//
//                        System.out.println( "#Codigo Venda#: " + venda_local.getCodigo() );
//                        pagamentoMensalidadeController.removerItem(
//                                venda_local.getCodigo(),
//                                itemVendasController.listarTodosByIdVenda( venda_local.getCodigo() )
//                        );
//
//                        //Chama a factura e imprime directamente para a imprissora que estiver definidade no sistema operativo
//                        ListaNotaDebito listaNotaDebito = new ListaNotaDebito( last_nota, Abreviacao.NC, false, false, hashMap, motivos_isentos );
////                        ListaVenda1 original = new ListaVenda1( last_nota, abreviacao, false, false, "Original", motivos_isentos );
//
//                    }
//
//                    System.out.println( "STATUS:itens adicionado na facrtura com sucesso." );
//                }
//                catch ( Exception e )
//                {
//                    System.err.println( "STATUS: falha ao actualizar a factura" );
//                    e.printStackTrace();
//                    util.ui.Mensagem.showMessageDialog( null, "Falha ao Processar a Factura", "FALHA", JOptionPane.ERROR_MESSAGE );
//                }
//
//                atualizarFormulario();
//            }
//            else
//            {
//                util.ui.Mensagem.showMessageDialog( null, "Erro: Não é permitido processar um documento com data anterior a factura.", "FALHA", JOptionPane.ERROR_MESSAGE );
//            }
//
//        }
//    }

   public void anularFaturaNota() {
        boolean anular = exibirMensagemConfirmacao(this, "Mensagem de confirmação", "Deseja mesmo anular esta factura?") == 0;

        if (!anular) {
            return;
        }

        TbVenda venda_local = getVenda();

        Calendar calendarHoje = Calendar.getInstance();
        Calendar calendarVenda = Calendar.getInstance();
        calendarVenda.setTime(venda_local.getDataVenda());
        System.err.println("Venda : " + new SimpleDateFormat("dd/MMM/yyyy").format(venda_local.getDataVenda()));
        System.err.println("Hoje : " + new SimpleDateFormat("dd/MMM/yyyy").format(new Date()));
        System.err.println("calendarHoje.after ( calendarVenda ): " + calendarVenda.after(calendarHoje));

        boolean dataDeHojePosteriorADataDaVenda = calendarHoje.after(calendarVenda);

        if (!dataDeHojePosteriorADataDaVenda) {
            util.ui.Mensagem.showMessageDialog(null, "Erro: Não é permitido processar um documento com data anterior a factura.", "FALHA", JOptionPane.ERROR_MESSAGE);
            return;
        }

        TbVenda nota_local = new TbVenda();

        nota_local.setCodigoUsuario(usuarioDao.findTbUsuario(cod_usuario));
        nota_local.setTotalVenda(venda_local.getTotalVenda());
        nota_local.setPerformance("false");
        nota_local.setCredito("false");
        nota_local.setValorEntregue(venda_local.getValorEntregue());
        nota_local.setTroco(venda_local.getTroco());
        nota_local.setIdArmazemFK(venda_local.getIdArmazemFK());
        nota_local.setDataVenda(new Date());
        nota_local.setHora(new Date());
        nota_local.setDataVencimento(venda_local.getDataVencimento());
        //Dados do cliente
        nota_local.setNomeCliente(venda_local.getNomeCliente());
        nota_local.setClienteNif(venda_local.getClienteNif());
        nota_local.setCodigoCliente(venda_local.getCodigoCliente());

        nota_local.setDescontoTotal(venda_local.getDescontoTotal());
        nota_local.setTotalGeral(venda_local.getTotalGeral());
        nota_local.setStatusEliminado("true");
        nota_local.setFkAnoEconomico(this.anoEconomico);
        nota_local.setFkCambio(venda_local.getFkCambio());
        nota_local.setFkDocumento(getDocumento());

        System.err.println("#1 prox_doc: " + pegarProxDoc(DVML.DOC_NOTA_CREDITO_NC));
        nota_local.setCodFact(pegarProxDoc(DVML.DOC_NOTA_CREDITO_NC));
        nota_local.setRefCodFact(venda_local.getCodFact());
        nota_local.setTotalIva(venda_local.getTotalIva());

        nota_local.setHashCod(MetodosUtil.criptografia_hash(nota_local, getGrossTotal(venda_local), conexao));
        nota_local.setTotalPorExtenso("0");
        System.out.println("STATUS:hash cod processado.");
        nota_local.setAssinatura(MetodosUtil.assinatura_doc(nota_local.getHashCod()));
        nota_local.setRefDataFact(venda_local.getDataVenda());
        System.out.println("STATUS:documento assinado com sucesso.");
        nota_local.setDescontoComercial(venda_local.getDescontoComercial());
        nota_local.setDescontoFinanceiro(venda_local.getDescontoFinanceiro());
        nota_local.setTotalIncidencia(venda_local.getTotalIncidencia());
        nota_local.setTotalIncidenciaIsento(venda_local.getTotalIncidenciaIsento());

        nota_local.setStatusEliminado(ANULADO.toString());
        nota_local.setObs(motivoJTextArea.getText());
        nota_local.setGorjeta(venda_local.getGorjeta());

        // ---- Bloco transacional: cabeçalho + itens + efeitos colaterais são atómicos ----
        Connection conn = null;
        boolean autoCommitOriginal = true;

        try {
            conn = conexao.getConnectionAtiva();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            Integer last_nota = VendaDao.criarVendaComProcedu(nota_local, conexao);
            if (last_nota == null) {
                throw new Exception("Não foi possível criar o cabeçalho da nota (procedimento VENDA_CRIAR não retornou ID).");
            }
            System.out.println("STATUS:factura criada com sucesso.");

            // Lança exceção se algum item falhar — não engole erro nem continua sem o item
            salvarItemNotaAnulamento(last_nota, venda_local);

            // NOTA: registro_movimento_conta_cliente já é feito dentro de criarVendaComProcedu
            // para FT/RC, por isso não é repetido aqui (evita duplicidade no extrato do cliente).
            alterarStatusVenda(venda_local);

            if (venda_local.getFkDocumento().getPkDocumento() == DVML.DOC_RECIBO_RC) {
                //eliminar as armotizações da referência do documento
                TbVenda vendaRef = VendaDao.findByCodFact(venda_local.getRefCodFact());
                if (!Objects.isNull(vendaRef)) {
                    eliminar_amortizacoes(vendaRef.getCodigo());
                }
            }

//            actualizar_cod_doc();
            HashMap hashMap = new HashMap();
            String telefone = venda_local.getCodigoCliente().getTelefone();
            String morada = venda_local.getCodigoCliente().getMorada();
            String email = venda_local.getCodigoCliente().getEmail();

            List<TbProduto> lista_produto_isentos = getProdutosIsentos(venda_local);
            String motivos_isentos = MetodosUtil.getMotivoIsensaoProdutos(lista_produto_isentos);
            System.err.println("MOTIVOS: " + motivos_isentos);

            if (telefone == null || telefone.isEmpty()) {
                hashMap.put("_CLIENTE_TELEFONE", DVML._NAO_INCLUIR);
            }
            if (morada == null || morada.isEmpty()) {
                hashMap.put("_CLIENTE_MORADA", DVML._NAO_INCLUIR);
            }
            if (email == null || email.isEmpty()) {
                hashMap.put("_CLIENTE_EMAIL", DVML._NAO_INCLUIR);
            }

            procedimento_limpar_dados();

            PagamentoMensalidadeController pagamentoMensalidadeController = new PagamentoMensalidadeController(conexao.getConnectionAtiva());
            itemVendasController = new ItemVendasController(conexao);

            System.out.println("#Codigo Venda#: " + venda_local.getCodigo());
            pagamentoMensalidadeController.removerItem(
                    venda_local.getCodigo(),
                    itemVendasController.listarTodosByIdVenda(venda_local.getCodigo())
            );

            // Confirma tudo (cabeçalho + itens + efeitos colaterais) de uma só vez
            conn.commit();

            // Chama a factura e imprime directamente para a imprissora que estiver definida no sistema operativo
            ListaNotaDebito listaNotaDebito = new ListaNotaDebito(last_nota, Abreviacao.NC, false, false, hashMap, motivos_isentos);

            System.out.println("STATUS:itens adicionado na facrtura com sucesso.");

            atualizarFormulario();
        } catch (Exception e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }

            System.err.println("STATUS: falha ao actualizar a factura");
            e.printStackTrace();
            util.ui.Mensagem.showMessageDialog(null,
                    "Falha ao processar a factura: " + e.getMessage(),
                    "FALHA", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(autoCommitOriginal);
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

//    public boolean salvarItemNotaAnulamento(int last_cod, TbVenda documentoParm) {
//
    ////        Date data_documento = lbData.getDate();
//        List<TbItemVenda> itensDocumento = documentoParm.getTbItemVendaList();
//        boolean sucesso = true;
//        for (TbItemVenda itemDocumentos : itensDocumento) {
//            TbItemVenda itemVendaLocal = new TbItemVenda();
//            itemVendaLocal.setCodigoProduto(itemDocumentos.getCodigoProduto());
//            itemVendaLocal.setCodigoVenda(new TbVenda(last_cod));
//            itemVendaLocal.setQuantidade((int) itemDocumentos.getQuantidade());
//            itemVendaLocal.setDesconto(itemDocumentos.getDesconto());
//            itemVendaLocal.setValorIva(itemDocumentos.getValorIva());
//            itemVendaLocal.setMotivoIsensao(itemDocumentos.getMotivoIsensao());
//            itemVendaLocal.setDataServico(itemDocumentos.getDataServico());
//            itemVendaLocal.setTotal(itemDocumentos.getTotal());
//            itemVendaLocal.setFkLugares(itemDocumentos.getFkLugares());
//            itemVendaLocal.setFkMesas(itemDocumentos.getFkMesas());
//
//            itemVendaLocal.setFkPreco(itemDocumentos.getFkPreco());
//
//            try {
//                //cria o item notas
//                itemVendaDao.criarComProcedimentos(itemVendaLocal, conexao);
//                this.stock_local = stockDao.get_stock_by_id_produto_and_id_armazem(
//                        itemVendaLocal.getCodigoProduto().getCodigo(),
//                        documentoParm.getIdArmazemFK().getCodigo());
//
//                if (documentoParm.getFkDocumento().getPkDocumento() == DOC_FACTURA_RECIBO_FR
//                        || documentoParm.getFkDocumento().getPkDocumento() == DOC_FACTURA_FT) {
//                    //so adiciona caso existir o produto no armazém em questão.
////                    if ( stock_local.getCodigo() != 0 )
//                    if (Objects.nonNull(stock_local)) {
//                        MovimentacaoController.registrarMovimento(
//                                itemVendaLocal.getCodigoProduto().getCodigo(),
//                                documentoParm.getIdArmazemFK().getCodigo(),
//                                cod_usuario,
//                                new BigDecimal(itemVendaLocal.getQuantidade()),
//                                prox_doc,
//                                "ENTRADA",
//                                conexao
//                        );
//                        MetodosUtil.adiciona_quantidade(itemVendaLocal.getCodigoProduto().getCodigo(),
//                                itemDocumentos.getQuantidade(), getVenda().getIdArmazemFK().getCodigo(), conexao);
//                    }
//                }
//
//            } catch (Exception e) {
//                sucesso = false;
//                e.printStackTrace();
//            }
//
//        }
//        if (sucesso) {
//            abreviacao = Abreviacao.ND;
//            actualizar_cod_doc();
//        }
//
//        return sucesso;
//    }

    
   public void salvarItemNotaAnulamento(int last_cod, TbVenda documentoParm) throws Exception {
        List<TbItemVenda> itensDocumento = documentoParm.getTbItemVendaList();

        if (itensDocumento == null || itensDocumento.isEmpty()) {
            throw new Exception("A venda de origem não tem itens associados — nada para transferir para a nota.");
        }

        for (TbItemVenda itemDocumentos : itensDocumento) {
            String produtoDescricao = itemDocumentos.getCodigoProduto() != null
                    ? String.valueOf(itemDocumentos.getCodigoProduto().getCodigo())
                    : "desconhecido";

            // Validação prévia — evita NullPointerException silencioso dentro do DAO
            if (itemDocumentos.getFkPreco() == null) {
                throw new Exception("Item do produto " + produtoDescricao + " está sem preço (fkPreco) definido.");
            }
            if (itemDocumentos.getFkLugares() == null) {
                throw new Exception("Item do produto " + produtoDescricao + " está sem 'lugar' (fkLugares) definido.");
            }
            if (itemDocumentos.getFkMesas() == null) {
                throw new Exception("Item do produto " + produtoDescricao + " está sem 'mesa' (fkMesas) definida.");
            }

            TbItemVenda itemVendaLocal = new TbItemVenda();
            itemVendaLocal.setCodigoProduto(itemDocumentos.getCodigoProduto());
            itemVendaLocal.setCodigoVenda(new TbVenda(last_cod));
            // sem cast para int: produtos vendidos a peso/fracção (ex.: 0.5) ficavam com 0
            itemVendaLocal.setQuantidade(itemDocumentos.getQuantidade());
            itemVendaLocal.setDesconto(itemDocumentos.getDesconto());
            itemVendaLocal.setValorIva(itemDocumentos.getValorIva());
            itemVendaLocal.setMotivoIsensao(itemDocumentos.getMotivoIsensao());
            itemVendaLocal.setDataServico(itemDocumentos.getDataServico());
            itemVendaLocal.setTotal(itemDocumentos.getTotal());
            itemVendaLocal.setFkLugares(itemDocumentos.getFkLugares());
            itemVendaLocal.setFkMesas(itemDocumentos.getFkMesas());
            itemVendaLocal.setFkPreco(itemDocumentos.getFkPreco());
            // campos que antes ficavam nulos e iam como "null" literal para o SQL:
            itemVendaLocal.setCodigoIsensao(itemDocumentos.getCodigoIsensao());
            itemVendaLocal.setValorRetencao(itemDocumentos.getValorRetencao());
            itemVendaLocal.setDesignacaoItem(itemDocumentos.getDesignacaoItem());

            // Sem try/catch aqui: se falhar, a exceção propaga e a transação
            // no chamador (anularFaturaNota) faz rollback de tudo.
            itemVendaDao.criarComProcedimentos(itemVendaLocal, conexao);

            this.stock_local = stockDao.get_stock_by_id_produto_and_id_armazem(
                    itemVendaLocal.getCodigoProduto().getCodigo(),
                    documentoParm.getIdArmazemFK().getCodigo());

            if (documentoParm.getFkDocumento().getPkDocumento() == DOC_FACTURA_RECIBO_FR
                    || documentoParm.getFkDocumento().getPkDocumento() == DOC_FACTURA_FT) {
                // só adiciona caso existir o produto no armazém em questão.
                if (Objects.nonNull(stock_local)) {

                    //#LOTE
                    if (loteController.existeLotes(itemDocumentos.getCodigoProduto().getCodigo())) {
                        loteController.devolverStock(
                                documentoParm.getCodigo(),
                                itemDocumentos.getCodigoProduto().getCodigo(),
                                itemDocumentos.getQuantidade()
                        );
                    }

                    boolean movimentoOk = MovimentacaoController.registrarMovimento(
                            itemVendaLocal.getCodigoProduto().getCodigo(),
                            documentoParm.getIdArmazemFK().getCodigo(),
                            cod_usuario,
                            BigDecimal.valueOf(itemVendaLocal.getQuantidade()),
                            prox_doc,
                            "ENTRADA",
                            conexao
                    );
                    if (!movimentoOk) {
                        throw new Exception("Falha ao registar a movimentação de entrada do produto " + produtoDescricao + ".");
                    }
                    // Antes: MetodosUtil.adiciona_quantidade engolia o erro do UPDATE, pelo que
                    // a nota e a movimentação ficavam gravadas sem o stock ser reposto.
                    reporStock(itemVendaLocal.getCodigoProduto().getCodigo(),
                            documentoParm.getIdArmazemFK().getCodigo(),
                            itemDocumentos.getQuantidade());
                }
            }
        }

        abreviacao = Abreviacao.ND;
//        actualizar_cod_doc();
    }

    /**
     * Repõe a quantidade no stock dentro da transacção da nota. O incremento é
     * atómico na BD (evita perder vendas feitas noutro terminal entre a leitura e
     * a escrita) e qualquer falha lança excepção para que anularFaturaNota faça
     * rollback de tudo.
     */
    private void reporStock(int codProduto, int idArmazem, double quantidade) throws SQLException {
        String sql = "UPDATE tb_stock SET quantidade_existente = quantidade_existente + ? "
                + "WHERE cod_produto_codigo = ? AND cod_armazem = ?";
        try (java.sql.PreparedStatement ps = conexao.getConnectionAtiva().prepareStatement(sql)) {
            ps.setDouble(1, quantidade);
            ps.setInt(2, codProduto);
            ps.setInt(3, idArmazem);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Produto " + codProduto + " não existe no stock do armazém " + idArmazem + ".");
            }
        }
    }

    public static void exibirMensagemErro(Component rootPane, String tituloJanela, String menssagem) {
        util.ui.Mensagem.showMessageDialog(rootPane, menssagem, tituloJanela, JOptionPane.ERROR_MESSAGE);
    }

    public static int exibirMensagemConfirmacao(Component rootPane, String tituloJanela, String menssagem) {
        return JOptionPane.showOptionDialog(rootPane, menssagem, tituloJanela, JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null, new Object[]{
            "Sim", "Não"
        }, "Não");
    }

    //DVML.DOC_NOTA_CREDITO_NC
    public String pegarProxDoc(int idDocumento) {
//        Documento documento = documentoDao.findDocumento( idDocumento );
//
//        if ( documento != null )
//        {
//            System.err.println( "documento: " + documento );
//            this.doc_prox_cod = documento.getCodUltimoDoc() + 1;
//            System.err.println( "#3 " + doc_prox_cod );
//            System.err.println( "#4 " + String.format( "%s %s/%S", documento.getAbreviacao(), this.anoEconomico.getSerie(), documento.getCodUltimoDoc() + 1 ) );
//            return String.format( "%s %s/%S", documento.getAbreviacao(), this.anoEconomico.getSerie(), documento.getCodUltimoDoc() + 1 );
//        }
//
//        return "";

        try {
            this.documento = documentoDao.findDocumento(getIdDocumento());
            this.anoEconomico = anoEconomicoDao.findAnoEconomico(getIdAnoEconomico());
            // this.doc_prox_cod = documento.getCodUltimoDoc() + 1;
            this.doc_prox_cod = vendaDao.getUltimaContagemByIdDocumentoAndAnoEconomico(getIdDocumento(), getIdAnoEconomico(), conexao) + 1;
            prox_doc = documento.getAbreviacao();
            //FA Série / codigo
            prox_doc += " " + this.anoEconomico.getSerie() + "/" + this.doc_prox_cod;
            lb_proximo_documento.setText("PRÓX.DOC. :" + prox_doc);
            return prox_doc;
        } catch (Exception e) {
            this.documento = null;
            lb_proximo_documento.setText("");
        }
        return "";
    }

    //DVML.DOC_NOTA_CREDITO_NC
    public String pegarDocAnterior(int idDocumento) {
        Documento documento = documentoDao.findDocumento(idDocumento);

        if (documento != null) {
            System.err.println("documento: " + documento);
            this.doc_prox_cod = documento.getCodUltimoDoc() + 1;

            return String.format("%s %s/%S", documento.getAbreviacao(), this.anoEconomico.getSerie(), documento.getCodUltimoDoc() + 1);
        }

        return "";
    }

    private Documento getDocumento() {
        return documentoDao.findDocumento(DVML.DOC_NOTA_CREDITO_NC);
    }

    private void atualizarFormulario() {
        System.err.println("");
        atualizarCMBVendas();
    }

    private static double getTotalIliquido() {
        DefaultTableModel modelo = (DefaultTableModel) tabelaItensNotas.getModel();
        int qtd = 0;
        double total_iliquido = 0, preco_unitario = 0;

        for (int i = 0; i < modelo.getRowCount(); i++) {
            preco_unitario = Double.parseDouble(modelo.getValueAt(i, 2).toString());
            qtd = Integer.parseInt(modelo.getValueAt(i, 3).toString());
            total_iliquido += (preco_unitario * qtd);

        }

        return total_iliquido;
    }
//    
//        private static double getDescontoFinanceiro()
//    {
//        double desconto_economico = 0d;
//        desconto_economico = Double.parseDouble( sp_valor_desconto_financeiro.getValue().toString() );
//        return desconto_economico;
//    }

    private static double getTotalAOALiquido() {
        double valores = (getTotalIliquido() + getTotalImposto());
        double descontos = (getDescontoComercial());
        System.out.println("TotalIliquido: " + getTotalIliquido());
        System.out.println("TotalImposto: " + getTotalImposto());
        System.out.println("TotalDescontoComercial: " + getDescontoComercial());
        System.out.println("Total Liquido: " + (valores - descontos));
        return (valores - descontos);
    }

    private static double getDescontoComercial() {
        DefaultTableModel modelo = (DefaultTableModel) tabelaItensNotas.getModel();
        int qtd = 0;
        double desconto_comercial = 0d, preco_unitario = 0d, desconto_valor_linha = 0d;

        for (int i = 0; i < modelo.getRowCount(); i++) {
            preco_unitario = Double.parseDouble(modelo.getValueAt(i, 2).toString());
            qtd = Integer.parseInt(modelo.getValueAt(i, 3).toString());
            double valor_percentagem = Double.parseDouble(modelo.getValueAt(i, 4).toString());
            desconto_valor_linha = ((valor_percentagem) / 100);
            double valor_unitario = (preco_unitario * qtd);
            desconto_comercial += (valor_unitario * desconto_valor_linha);

        }

        return desconto_comercial;
    }

    private static double getTotalIncidencia() {
        DefaultTableModel modelo = (DefaultTableModel) tabelaItensNotas.getModel();
        int qtd = 0;
        double incidencia = 0d, preco_unitario = 0d, desconto_valor_linha = 0;

        for (int i = 0; i < modelo.getRowCount(); i++) {
            preco_unitario = Double.parseDouble(modelo.getValueAt(i, 2).toString());
            qtd = Integer.parseInt(modelo.getValueAt(i, 3).toString());
            double valor_percentagem = Double.parseDouble(modelo.getValueAt(i, 4).toString());
            double taxa = Double.parseDouble(modelo.getValueAt(i, 5).toString());
            // a incidência só é aplicável ao produtos sujeitos a iva 
            if (taxa != 0) {
                desconto_valor_linha = ((valor_percentagem) / 100);
                double valor_unitario = (preco_unitario * qtd);
                incidencia += ((valor_unitario) - (valor_unitario * desconto_valor_linha));

            }

        }

        return incidencia;
    }

    private static double getTotalImposto() {
        DefaultTableModel modelo = (DefaultTableModel) tabelaItensNotas.getModel();
        int qtd = 0;
        double imposto = 0d, preco_unitario = 0d, desconto_valor_linha = 0;

        for (int i = 0; i < modelo.getRowCount(); i++) {
            preco_unitario = Double.parseDouble(modelo.getValueAt(i, 2).toString());
            qtd = Integer.parseInt(modelo.getValueAt(i, 3).toString());
            double valor_percentagem = Double.parseDouble(modelo.getValueAt(i, 4).toString());
            double taxa = Double.parseDouble(modelo.getValueAt(i, 5).toString());
            // a incidência só é aplicável ao produtos sujeitos a iva 
            if (taxa != 0) {
                double valor_unitario = (preco_unitario * qtd);
                desconto_valor_linha = valor_unitario * ((valor_percentagem) / 100);
                imposto += ((valor_unitario - desconto_valor_linha) * (taxa / 100));

            }

        }

        return imposto;
    }

    private void atualizarBtnSalvar() {
        boolean selecionouFactura = !motivoJTextArea.getText().isEmpty();
        boolean digitouOMotivo = !txtRefDoc.getText().isEmpty();

        anularJButton.setVisible(selecionouFactura && digitouOMotivo);
    }

    private static double getTotalNotaIVASemIncluirDesconto(TbVenda documentoOrigem) {
        return MetodosUtil.getTotalVendaIVASemIncluirDesconto(documentoOrigem.getTbItemVendaList()).doubleValue();
    }

    private double getGrossTotal(TbVenda documentoOrigem) {
        return documentoOrigem.getTotalGeral().doubleValue() + getTotalNotaIVASemIncluirDesconto(documentoOrigem);
    }

    private List<TbProduto> getProdutosIsentos() {
        DefaultTableModel modelo = (DefaultTableModel) tabelaItensNotas.getModel();
        double taxa = 0.0;
        int codigo_produto = 0;
        List<TbProduto> lista_produtos_isentos = new ArrayList<>();
        for (int i = 0; i < modelo.getRowCount(); i++) {
            codigo_produto = Integer.parseInt(modelo.getValueAt(i, 0).toString());
            taxa = Double.parseDouble(modelo.getValueAt(i, 5).toString());
            if (taxa == 0.0) {
                lista_produtos_isentos.add(produtoDao.findTbProduto(codigo_produto));
            }
        }

        return lista_produtos_isentos;

    }

    private List<TbProduto> getProdutosIsentos(TbVenda notas) {
//        List<NotasItem> list_item = notas.getNotasItemList();
        List<TbProduto> lista_produtos_isentos = new ArrayList<>();
//        for ( NotasItem linha_nota : list_item )
//        {
//            if ( linha_nota.getValorIva() == 0d )
//            {
//                lista_produtos_isentos.add( linha_nota.getFkProduto() );
//            }
//
//        }

//        DefaultTableModel modelo = ( DefaultTableModel ) tabelaItensNotas.getModel();
//        double taxa = 0.0;
//        int codigo_produto = 0;
//        List<TbProduto> lista_produtos_isentos = new ArrayList<>();
//        for ( int i = 0; i < modelo.getRowCount(); i++ )
//        {
//            codigo_produto = Integer.parseInt( modelo.getValueAt( i, 0 ).toString() );
//            taxa = Double.parseDouble( modelo.getValueAt( i, 5 ).toString() );
//            if ( taxa == 0.0 )
//            {
//                lista_produtos_isentos.add( produtoDao.findTbProduto( codigo_produto ) );
//            }
//        }
        return lista_produtos_isentos;

    }

    private void alterarStatusVenda(TbVenda venda) {

        try {
            venda.setStatusEliminado("true");
            new VendaDao(emf).edit(venda);

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Falha ao alterar o status da factura." + e.getMessage());
//            e.printStackTrace();
        }

    }

    public int getIdAnoEconomico() {
        try {
            System.out.println("LB ANO: " + lb_ano_academico.getText());
            return anoEconomicoDao.getIdByDescricao(lb_ano_academico.getText());
        } catch (Exception e) {
            return 0;
        }
    }

    private void procedimento_busca() {
        String ref_doc = txtRefDoc.getText();
        mostrar(ref_doc);
    }

    private void mostrar(String ref_doc) {
        //@1. Inserir a referência
        if (!ref_doc.equals("")) {
            //verifica se já existe recibo 
            if (!vendaDao.existe_codFact(ref_doc)) {
                //@2. buscar a venda relacionada com esta referência desde que o documento seja do tipo pro-forma;
//                TbVenda venda_local = vendaDao.findByCodFact( ref_doc, DVML.DOC_FACTURA_RECIBO_FR );
                TbVenda venda_local = vendaDao.findByCodFact(ref_doc);
                if (venda_local != null) {

//                    if ( venda_local.getDataVenda().getYear() == new Date().getYear()
//                            && venda_local.getDataVenda().getMonth() == new Date().getMonth() )
                    if (MetodosUtil.mesmoMesData(venda_local.getDataVenda(), new Date())) {
                        if (venda_local.getStatusEliminado().equals("false")) {
                            //3.1 preencher a tabela com os itens
                            List<TbItemVenda> linhas = venda_local.getTbItemVendaList();
                            DefaultTableModel modelo = (DefaultTableModel) table.getModel();
                            //3.1.1 limpa a tabela
                            modelo.setRowCount(0);
                            for (TbItemVenda object : linhas) {
                                modelo.addRow(new Object[]{
                                    object.getCodigoProduto().getCodigo(),
                                    object.getCodigoProduto().getDesignacao(),
                                    CfMethods.formatarComoMoeda(object.getFkPreco().getPrecoVenda()),
                                    object.getQuantidade(),
                                    object.getDesconto(),
                                    object.getValorIva(),
                                    CfMethods.formatarComoMoeda(
                                    object.getFkPreco().getPrecoVenda().doubleValue()
                                    * object.getQuantidade()
                                    - object.getDesconto()),
                                    CfMethods.formatarComoMoeda(object.getTotal())

                                });
                            }

                            //@4.setar o total
                            lbTotalPagar.setText("Total Iliquido: " + CfMethods.formatarComoMoeda(venda_local.getTotalVenda()));
                            lbDesconto.setText("Desconto: " + CfMethods.formatarComoMoeda(venda_local.getDescontoTotal()));
                            lbValorEnregue.setText("Valor Entregue: " + CfMethods.formatarComoMoeda(venda_local.getValorEntregue()));
                            lbTroco.setText("Troco: " + CfMethods.formatarComoMoeda(venda_local.getTroco()));

                            lbUsuario.setText("Usuário: " + venda_local.getCodigoUsuario().getNome());
                            lbData.setText("Data: " + MetodosUtil.getDataBanco(venda_local.getDataVenda()));

                            lbCliente.setText("Cliente: " + getNomeCliente(venda_local));
                        } else {
                            procedimento_limpar_dados();
                            MetodosUtil.showMessageUtil("Atenção: esta factura já foi anulada por ordem.", TIPO_MENSAGEM_AVISO);
                        }

                    } else {
                        util.ui.Mensagem.showMessageDialog(null, "Atenção:\nO documento a ser anulado, deve estar no mesmo período do mês em curso.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    }

                } else {
                    procedimento_limpar_dados();
                    util.ui.Mensagem.showMessageDialog(null, "Não existe factura com esta referência", "AVISO", JOptionPane.WARNING_MESSAGE);
                }

            } else {
                //lb_ref_data_fact.setText( ref_data_fact );
                txtRefDoc.setText("");
                txtRefDoc.requestFocus();
                procedimento_limpar_dados();
                util.ui.Mensagem.showMessageDialog(null, "Atenção: não existe factura relacionada a esta referência.", "AVISO", JOptionPane.WARNING_MESSAGE);
            }

        } else {
            util.ui.Mensagem.showMessageDialog(null, "Por favor insira a refrência da factura ", "AVISO", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void procedimento_limpar_dados() {
        limpar();
        esvaziar_tabela(table);
    }

    private void actualizarQtdTable() {

        linha_actual = table.getSelectedRow();

        if (linha_actual > -1) {

            int codProduto = Integer.parseInt(table.getValueAt(linha_actual, 0).toString());
            double desconto = Double.parseDouble(table.getValueAt(linha_actual, 4).toString());

            TbProduto produtoLocal = (TbProduto) produtosController.findById(codProduto);
            TbTipoProduto tipoProduto = (TbTipoProduto) tipoProdutosController.findById(produtoLocal.getCodTipoProduto().getCodigo());

            double qtd;

            try {
                qtd = Double.parseDouble(table.getValueAt(linha_actual, 3).toString());
            } catch (NumberFormatException e) {
                resetValue("Erro de formatação da quantidade.\nAtenção: Tem que ser número.", 3);
                return;
            }

//            if ( qtd <= 0 )
//            {
//                qtd = 1;
//                resetValue( "Quantidade não pode ser zero(0) ou número négativo", 4 );
//            }
            if (possivel_quantidade(codProduto, qtd) || tipoProduto.getFkFamilia().getPkFamilia() == DVML.COD_SERVICO) {
                actuazlizar_quantidade_tabela_formulario(String.valueOf(qtd), desconto);
//                setTotalRetencao();
                setTotalPagar();
//                calculaTotalIVA();
//                valor_por_extenco();
            } else {
                resetValue("Não é possivel para esta quantidade.", 4);
            }
        }
    }

    private void resetValue(String msg, int columnValue) {
        System.out.println("Cheguei aqui...");
        table.setValueAt(1, linha_actual, columnValue);
        util.ui.Mensagem.showMessageDialog(null, msg);
        table.clearSelection();
    }

    private static void actuazlizar_quantidade_tabela_formulario(String quantidade, double desconto) {
        DefaultTableModel modelo = (DefaultTableModel) table.getModel();
        double qtd = Double.parseDouble(quantidade);
        double retencao = 0;

        double preco_venda = CfMethods.parseMoedaFormatada(String.valueOf(modelo.getValueAt(linha_actual, 3)));
        double taxa = Double.parseDouble(String.valueOf(modelo.getValueAt(linha_actual, 6)));
//        double ret = CfMethods.parseMoedaFormatada( String.valueOf( modelo.getValueAt( linha_actual, 7) ) );
        double ret = Double.parseDouble(String.valueOf(modelo.getValueAt(linha_actual, 7)));

//        double total_iliquido_linha = (( preco_venda * qtd ) - desconto);
        String total_iliquido_linha = CfMethods.formatarComoMoeda(getValorIliquido(
                qtd,
                preco_venda,
                desconto
        ));

        String total_liquido_linha = CfMethods.formatarComoMoeda(getValorComImpostoIva(
                qtd,
                taxa,
                preco_venda,
                desconto
        ));

        retencao = getValorComRetencao(qtd, ret, preco_venda, desconto);

        String total_retencao = CfMethods.formatarComoMoeda(retencao);

        modelo.setValueAt(qtd, linha_actual, 4);
        modelo.setValueAt(desconto, linha_actual, 5);
        modelo.setValueAt(total_retencao, linha_actual, 8);
//
        modelo.setValueAt(total_iliquido_linha, linha_actual, 9);
        modelo.setValueAt(total_liquido_linha, linha_actual, 10);
        //a linha_actual recebe o default
        linha_actual = -1;

    }

    private static double getValorIliquido(double qtd, double preco_venda, double desconto) {
        double subtotal_linha = (preco_venda * qtd);
        double desconto_valor = (subtotal_linha * (desconto / 100));
        return ((subtotal_linha - desconto_valor));

    }

    private static double getValorComImpostoIva(double qtd, double taxa, double preco_venda, double desconto) {
        double subtotal_linha = (preco_venda * qtd);
        double desconto_valor = (subtotal_linha * (desconto / 100));
        double valor_iva = 1 + (taxa / 100);//
        return ((subtotal_linha - desconto_valor) * valor_iva);

    }

    private static double getValorComRetencao(double qtd, double ret, double preco_venda, double desconto) {
        double subtotal_linha = (preco_venda * qtd);
        double desconto_valor = (subtotal_linha * (desconto / 100));
        double valor_ret = (((subtotal_linha - desconto_valor) * ret) / 100);//
        return (valor_ret);

    }

    private String getNomeCliente(TbVenda venda_local) {

        if (venda_local.getCodigoCliente().getNome().equals(DVML._CLIENTE_CONSUMIDOR_FINAL)) {
            String nome_cliente_consumidor_final = !venda_local.getNomeConsumidorFinal().equals("") ? " (" + venda_local.getNomeConsumidorFinal() + ")" : "";
            return venda_local.getNomeCliente() + nome_cliente_consumidor_final;
        }
        return venda_local.getCodigoCliente().getNome();
    }

    private void eliminar_amortizacoes(Integer codigo_documento) {
        AmortizacaoDividaDao.eliminarAmortizacaoByCodVenda(codigo_documento, conexao);
    }

}
