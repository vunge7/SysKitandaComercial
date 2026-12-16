/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package visao;


import java.sql.Connection;
import comercial.controller.ClientesController;
import comercial.controller.VendasController;
import entity.TbCliente;
import java.util.List;
import java.util.Objects;
import javax.swing.table.DefaultTableModel;
import util.BDConexao;
import util.MetodosUtil;

public class RelatorioLavandariaEntregaVisao extends javax.swing.JFrame
{

    private VendasController vendasController;
    private ClientesController clientesController;
    private BDConexao conexao;
    private int id_user;

    public RelatorioLavandariaEntregaVisao( int id_user, BDConexao conexao )
    {

        initComponents();

        setLocationRelativeTo( null );
        setResizable( false );
        this.conexao = conexao;
        this.id_user = id_user;

        vendasController = new VendasController( conexao );
        clientesController = new ClientesController( conexao );
        mostrarTodosClientes();
        // aspecto Kitanda e responsivo; se falhar, abre o desenho antigo
        util.ui.LayoutSeguro.aplicar( this, "Entregas por cliente", this::montarLayoutWeb );
    }

    // =====================================================================
    // LAYOUT WEB: clientes (com pesquisa) -> recolhas do cliente -> peças
    // entregues e por entregar. Em ecrãs estreitos as colunas empilham.
    // =====================================================================
    private void montarLayoutWeb()
    {
        javax.swing.JTextField pesquisa = new javax.swing.JTextField();
        util.ui.FormularioWeb.campoTexto( pesquisa );
        pesquisa.setToolTipText( "Nome ou telefone do cliente" );
        javax.swing.table.TableRowSorter<javax.swing.table.TableModel> filtro = new javax.swing.table.TableRowSorter<>( jTable1.getModel() );
        jTable1.setRowSorter( filtro );
        pesquisa.getDocument().addDocumentListener( new javax.swing.event.DocumentListener()
        {
            private void filtrar()
            {
                String q = pesquisa.getText().trim();
                filtro.setRowFilter( q.isEmpty() ? null : javax.swing.RowFilter.regexFilter( "(?i)" + java.util.regex.Pattern.quote( q ) ) );
            }

            public void insertUpdate( javax.swing.event.DocumentEvent e )
            {
                filtrar();
            }

            public void removeUpdate( javax.swing.event.DocumentEvent e )
            {
                filtrar();
            }

            public void changedUpdate( javax.swing.event.DocumentEvent e )
            {
            }
        } );

        for ( javax.swing.JTable t : new javax.swing.JTable[]
        {
            jTable1, jTableRecolha, jTablePecasEntregues, jTablePorEntregar
        } )
        {
            comercial.caixa.UiCaixa.tabela( t, new int[ 0 ], util.ui.ComponentesWeb.AZUL );
        }
        // o nº da recolha (FR FR0826S69448N/633) tem de caber; as contagens são curtas
        javax.swing.table.TableColumnModel cm = jTableRecolha.getColumnModel();
        String[] titulos =
        {
            "Recolha", "Data", "Entregues", "Por entregar"
        };
        int[] larguras =
        {
            120, 85, 70, 85
        };
        for ( int i = 0; i < Math.min( cm.getColumnCount(), larguras.length ); i++ )
        {
            cm.getColumn( i ).setHeaderValue( titulos[ i ] );
            cm.getColumn( i ).setPreferredWidth( larguras[ i ] );
        }
        for ( javax.swing.JScrollPane sp : new javax.swing.JScrollPane[]
        {
            jScrollPane1, jScrollPane2, jScrollPane4, jScrollPane5
        } )
        {
            sp.setBorder( javax.swing.BorderFactory.createLineBorder( util.ui.ComponentesWeb.LINHA ) );
            sp.getViewport().setBackground( java.awt.Color.WHITE );
            sp.setPreferredSize( new java.awt.Dimension( 300, 230 ) );
        }
        jScrollPane1.setPreferredSize( new java.awt.Dimension( 300, 480 ) );
        jScrollPane2.setPreferredSize( new java.awt.Dimension( 300, 480 ) );

        javax.swing.JPanel clientes = util.ui.ComponentesWeb.transparente( new java.awt.BorderLayout( 0, 8 ) );
        clientes.add( util.ui.ComponentesWeb.campo( "Pesquisar", pesquisa ), java.awt.BorderLayout.NORTH );
        clientes.add( jScrollPane1, java.awt.BorderLayout.CENTER );
        javax.swing.JPanel cartaoClientes = util.ui.FormularioWeb.cartao( "1 · Clientes", util.ui.ComponentesWeb.AZUL_VIVO, clientes );
        javax.swing.JPanel cartaoRecolhas = util.ui.FormularioWeb.cartao( "2 · Recolhas do cliente", util.ui.ComponentesWeb.CIANO, jScrollPane2 );
        javax.swing.JPanel pecas = util.ui.FormularioWeb.pilha( 10,
                util.ui.FormularioWeb.cartao( "3 · Peças entregues", util.ui.ComponentesWeb.VERDE, jScrollPane4 ),
                util.ui.FormularioWeb.cartao( "Peças por entregar", util.ui.ComponentesWeb.LARANJA, jScrollPane5 ) );

        javax.swing.JPanel colunas = util.ui.ComponentesWeb.transparente(
                new util.ui.ComponentesWeb.ColunasResponsivas( new double[]
                {
                    0.3, 0.3, 0.4
                }, new int[]
                {
                    260, 280, 320
                }, 10 ) );
        colunas.add( cartaoClientes );
        colunas.add( cartaoRecolhas );
        colunas.add( pecas );

        jButton2.setText( "Sair" );
        util.ui.FormularioWeb.botaoSair( jButton2, "Fechar o relatório" );
        util.ui.FormularioWeb.montar( this,
                util.ui.FormularioWeb.cabecalho( "Entregas por Cliente", "Escolha o cliente e a recolha para ver o que foi entregue e o que falta", null ),
                colunas,
                util.ui.FormularioWeb.barraAccoes( util.ui.FormularioWeb.dica( "Clique num cliente e depois numa recolha" ), jButton2 ),
                "Lavandaria  ·  Entregas por cliente" );
        setResizable( true );
        util.ui.FormularioWeb.ajustar( this, 1280, 800, 720, 520 );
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
        jButton2 = new javax.swing.JButton();
        jPanel6 = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTablePecasEntregues = new javax.swing.JTable();
        jScrollPane5 = new javax.swing.JScrollPane();
        jTablePorEntregar = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel8 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTableRecolha = new javax.swing.JTable();

        jTextArea1.setColumns(20);
        jTextArea1.setRows(5);
        jScrollPane3.setViewportView(jTextArea1);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("....:::::: KITANDA - LISTAGENS DE TODOS OS PRODUTOS NO STOCK ::::::....");

        jPanel1.setBackground(new java.awt.Color(0, 51, 102));
        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(""));

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel1.setText("RELATÓRIO DETALHADO DE ENTREGAS");

        jButton2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/LOGOUT - VERMELHO/Logout 32x32.png"))); // NOI18N
        jButton2.setToolTipText("Sair");
        jButton2.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                jButton2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 926, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jButton2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 66, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jTablePecasEntregues.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][]
            {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String []
            {
                "Cod.", "Descriçao", "Doc.", "Usuário"
            }
        )
        {
            boolean[] canEdit = new boolean []
            {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex)
            {
                return canEdit [columnIndex];
            }
        });
        jScrollPane4.setViewportView(jTablePecasEntregues);
        if (jTablePecasEntregues.getColumnModel().getColumnCount() > 0)
        {
            jTablePecasEntregues.getColumnModel().getColumn(0).setMaxWidth(50);
        }

        jTablePorEntregar.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][]
            {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String []
            {
                "Cod.", "Designacao", "Obs"
            }
        ));
        jScrollPane5.setViewportView(jTablePorEntregar);
        if (jTablePorEntregar.getColumnModel().getColumnCount() > 0)
        {
            jTablePorEntregar.getColumnModel().getColumn(0).setMaxWidth(50);
        }

        jLabel2.setText("Peças Entregues");

        jLabel3.setText("Peças Por Entregar");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(266, Short.MAX_VALUE))
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 276, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 295, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jPanel7.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jTable1.setFont(new java.awt.Font("Segoe UI", 0, 22)); // NOI18N
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][]
            {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String []
            {
                "id", "Cliente", "Telefone"
            }
        )
        {
            boolean[] canEdit = new boolean []
            {
                false, false, false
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
        });
        jTable1.addKeyListener(new java.awt.event.KeyAdapter()
        {
            public void keyPressed(java.awt.event.KeyEvent evt)
            {
                jTable1KeyPressed(evt);
            }
        });
        jScrollPane1.setViewportView(jTable1);
        if (jTable1.getColumnModel().getColumnCount() > 0)
        {
            jTable1.getColumnModel().getColumn(0).setMaxWidth(45);
            jTable1.getColumnModel().getColumn(1).setMaxWidth(235);
            jTable1.getColumnModel().getColumn(2).setMaxWidth(130);
        }

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 388, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1)
                .addContainerGap())
        );

        jPanel8.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jTableRecolha.setFont(new java.awt.Font("Segoe UI", 0, 22)); // NOI18N
        jTableRecolha.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][]
            {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String []
            {
                "Recolha ID", "Data", "Nº Peças Entregue", "Nº Peças Por Entregar"
            }
        )
        {
            boolean[] canEdit = new boolean []
            {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex)
            {
                return canEdit [columnIndex];
            }
        });
        jTableRecolha.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mouseClicked(java.awt.event.MouseEvent evt)
            {
                jTableRecolhaMouseClicked(evt);
            }
        });
        jTableRecolha.addKeyListener(new java.awt.event.KeyAdapter()
        {
            public void keyReleased(java.awt.event.KeyEvent evt)
            {
                jTableRecolhaKeyReleased(evt);
            }
        });
        jScrollPane2.setViewportView(jTableRecolha);

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 501, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(2, 2, 2)
                        .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jTable1KeyPressed(java.awt.event.KeyEvent evt)//GEN-FIRST:event_jTable1KeyPressed
    {//GEN-HEADEREND:event_jTable1KeyPressed
        // TODO add your handling code here:
        adicionarRelatorioPorCliente();
        adicionarDetalheDoc();
    }//GEN-LAST:event_jTable1KeyPressed

    private void jTable1MouseClicked(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jTable1MouseClicked
    {//GEN-HEADEREND:event_jTable1MouseClicked
        // TODO add your handling code here:
        adicionarRelatorioPorCliente();
        adicionarDetalheDoc();
        adicionarDetalheDocPorEntregar();
    }//GEN-LAST:event_jTable1MouseClicked

    private void jTableRecolhaMouseClicked(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jTableRecolhaMouseClicked
    {//GEN-HEADEREND:event_jTableRecolhaMouseClicked
        // TODO add your handling code here:
        adicionarDetalheDoc();
        adicionarDetalheDocPorEntregar();
//        adic
    }//GEN-LAST:event_jTableRecolhaMouseClicked

    private void jTableRecolhaKeyReleased(java.awt.event.KeyEvent evt)//GEN-FIRST:event_jTableRecolhaKeyReleased
    {//GEN-HEADEREND:event_jTableRecolhaKeyReleased
        // TODO add your handling code here:
        adicionarDetalheDoc();
        adicionarDetalheDocPorEntregar();
    }//GEN-LAST:event_jTableRecolhaKeyReleased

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
            java.util.logging.Logger.getLogger( RelatorioLavandariaEntregaVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( InstantiationException ex )
        {
            java.util.logging.Logger.getLogger( RelatorioLavandariaEntregaVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( IllegalAccessException ex )
        {
            java.util.logging.Logger.getLogger( RelatorioLavandariaEntregaVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( javax.swing.UnsupportedLookAndFeelException ex )
        {
            java.util.logging.Logger.getLogger( RelatorioLavandariaEntregaVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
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
                new RelatorioLavandariaEntregaVisao( 15, BDConexao.getInstancia() ).setVisible( true );
            }
        } );
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTablePecasEntregues;
    private javax.swing.JTable jTablePorEntregar;
    private javax.swing.JTable jTableRecolha;
    private javax.swing.JTextArea jTextArea1;
    // End of variables declaration//GEN-END:variables

    private void mostrarTodosClientes()
    {
        List<TbCliente> listaClientes = vendasController.listarAllClientesLavandariaEntregas();
        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        modelo.setRowCount( 0 );
        if ( Objects.nonNull( listaClientes ) )
        {
            jTable1.setRowHeight( 30 );
            for ( TbCliente cliente : listaClientes )
            {
                modelo.addRow( new Object[]
                {
                    cliente.getCodigo(),
                    cliente.getNome(),
                    cliente.getTelefone()
                } );
            }
        }
    }

    private int getIdClienteSelecionado()
    {
        DefaultTableModel modelo = ( DefaultTableModel ) jTable1.getModel();
        // índice do modelo (a lista pode estar filtrada pela pesquisa)
        int linhaSelecionada = jTable1.convertRowIndexToModel( jTable1.getSelectedRow() );
        return Integer.parseInt( modelo.getValueAt( linhaSelecionada, 0 ).toString() );
    }

    private String getEntregaID()
    {
        try
        {
            DefaultTableModel modelo = ( DefaultTableModel ) jTableRecolha.getModel();
            int linhaSelecionada = jTableRecolha.convertRowIndexToModel( jTableRecolha.getSelectedRow() );
            return modelo.getValueAt( linhaSelecionada, 0 ).toString();
        }
        catch ( Exception e )
        {
            return "";
        }

    }

    private void adicionarRelatorioPorCliente()
    {
        int idCliente = getIdClienteSelecionado();
        List<VendasController.RelatorioRecolhaLavandaria> relatorio = vendasController.relatorioRecolhaLavandariaByIdCliente( idCliente );

        jTableRecolha.setRowHeight( 30 );
        DefaultTableModel modelo = ( DefaultTableModel ) jTableRecolha.getModel();
        modelo.setRowCount( 0 );

        if ( Objects.nonNull( relatorio ) )
        {
            for ( VendasController.RelatorioRecolhaLavandaria item : relatorio )
            {
                String codFact = item.getCodFact();
                String dataRecolha = MetodosUtil.getDataBanco( item.getData() );
                int numeroPecasEntregues = item.getPecasEntregue();
                int numeroPecasPorEntregar = item.getPecasPorEntregar();

                modelo.addRow( new Object[]
                {
                    codFact,
                    dataRecolha,
                    numeroPecasEntregues,
                    numeroPecasPorEntregar
                } );
            }
        }

    }

    private void adicionarDetalheDoc()
    {
        String entregaID = getEntregaID();
        List<VendasController.PecasEntregues> relatorio = vendasController.relatorioPecasEntreguesByCodFact( entregaID );
        jTablePecasEntregues.setRowHeight( 30 );
        DefaultTableModel modelo = ( DefaultTableModel ) jTablePecasEntregues.getModel();
        modelo.setRowCount( 0 );

        if ( Objects.nonNull( relatorio ) )
        {
            for ( VendasController.PecasEntregues item : relatorio )
            {

                String codFact = item.getDoc();
                int codServico = item.getCodServico();
                String designacao = item.getDesignacao();
                String usuario = item.getUsuario();

                modelo.addRow( new Object[]
                {
                    codServico,
                    designacao,
                    codFact,
                    usuario
                } );
            }
        }
    }

    private void adicionarDetalheDocPorEntregar()
    {
        String entregaID = getEntregaID();
        List<VendasController.PecasPorEntregar> relatorio = vendasController.relatorioPorEntregarByCodFact( entregaID );
        jTablePorEntregar.setRowHeight( 30 );
        DefaultTableModel modelo = ( DefaultTableModel ) jTablePorEntregar.getModel();
        modelo.setRowCount( 0 );

        if ( Objects.nonNull( relatorio ) )
        {
            for ( VendasController.PecasPorEntregar item : relatorio )
            {

                int codServico = item.getCodServico();
                String obs = item.getObs();
                String designacao = item.getDesignacao();

                modelo.addRow( new Object[]
                {
                    codServico,
                    designacao,
                    obs
                } );
            }
        }
    }

}
