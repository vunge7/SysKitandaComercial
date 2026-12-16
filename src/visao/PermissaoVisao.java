/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package visao;


import java.sql.Connection;
import dao.AccessoArmazemDao;
import dao.ArmazemDao;
import dao.DadosInstituicaoDao;
import dao.ItemPermissaoDao;
import dao.PermissaoDao;
import dao.UsuarioDao;
import entity.AccessoArmazem;
import entity.TbArmazem;
import entity.TbItemPermissao;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManagerFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.ItemPermissaoModelo;

import util.BDConexao;
import util.DVML;
import util.JPAEntityMannagerFactoryUtil;

/**
 *
 * @author Domingos Dala Vunge
 */
public class PermissaoVisao extends javax.swing.JFrame
{

    /**
     * Creates new form PermissaoVisao
     */
    private EntityManagerFactory emf = JPAEntityMannagerFactoryUtil.em;
    private UsuarioDao usuarioDao = new UsuarioDao( emf );
    private PermissaoDao permissaoDao = new PermissaoDao( emf );
    private DadosInstituicaoDao dadosInstituicaoDao = new DadosInstituicaoDao( emf );
    private ItemPermissaoDao itemPermissaoDao = new ItemPermissaoDao( emf );
    private ArmazemDao armazemDao = new ArmazemDao( emf );
    private AccessoArmazemDao accessoArmazemDao = new AccessoArmazemDao( emf );
    private DefaultListModel<String> list_model = new DefaultListModel<>();

    public PermissaoVisao( BDConexao conexao )
    {

        initComponents();
//        jcbActivarDesconto.setVisible( false);
        cmbUsuario.setModel( new DefaultComboBoxModel( ( Vector ) usuarioDao.getAllUsuarios() ) );
        setLocationRelativeTo( null );
        setArmazem(dadosInstituicaoDao.findTbDadosInstituicao( 1 ).getConfigArmazens() );
        jcbActivarDesconto.setVisible( false );
        list_armazem.setModel( list_model );
        adicionar_armazem_list_model();
        // aspecto dos formulários do SysKitandaHotel, sobre o initComponents
        carregarPermissoesDinamicas();
        montarOutrasOpcoes();
        util.ui.LayoutSeguro.aplicar( this, "Permissões", this::montarLayoutWeb );
    }

    // ------------- "Outras opções": permissões de util.PermissoesMenu -------------
    private final java.util.Map<String, javax.swing.JCheckBox> outrasOpcoes = new java.util.LinkedHashMap<>();

    /** Separador com as opções dos menus que antes ficavam sempre livres. */
    private void montarOutrasOpcoes()
    {
        util.PermissoesMenu.garantirNaBD();
        javax.swing.JPanel grelha = new javax.swing.JPanel( new java.awt.GridLayout( 0, 3, 10, 10 ) );
        grelha.setBorder( javax.swing.BorderFactory.createEmptyBorder( 10, 10, 10, 10 ) );
        for ( java.util.Map.Entry<String, String[]> g : util.PermissoesMenu.GRUPOS.entrySet() )
        {
            javax.swing.JPanel caixa = new javax.swing.JPanel();
            caixa.setLayout( new javax.swing.BoxLayout( caixa, javax.swing.BoxLayout.Y_AXIS ) );
            caixa.setBorder( javax.swing.BorderFactory.createTitledBorder( g.getKey().toUpperCase() ) );
            for ( String d : g.getValue() )
            {
                javax.swing.JCheckBox cb = new javax.swing.JCheckBox( d );
                outrasOpcoes.put( d, cb );
                caixa.add( cb );
            }
            grelha.add( caixa );
        }
        javax.swing.JPanel topo = new javax.swing.JPanel( new java.awt.BorderLayout() );
        topo.add( grelha, java.awt.BorderLayout.NORTH );
        javax.swing.JLabel nota = new javax.swing.JLabel( "<html>Opções dos menus que passaram a ser controladas. "
                + "Inventário e Consultas estão no separador P-1. "
                + "Um utilizador sem permissões só tem \"Alteração da Senha\" e \"Sair\".</html>" );
        nota.setBorder( javax.swing.BorderFactory.createEmptyBorder( 0, 12, 10, 12 ) );
        topo.add( nota, java.awt.BorderLayout.SOUTH );
        jTabbedPane1.addTab( "Outras opções", new javax.swing.JScrollPane( topo ) );
        // o utilizador já escolhido no arranque
        if ( cmbUsuario.getSelectedItem() != null )
        {
            try
            {
                marcarOutrasOpcoes( itemPermissaoDao.getAllPermissoesByIdUsuarioAndModulo( getIdUsuario(), DVML.MODULO_GESTAO_COMERCIAL ) );
            }
            catch ( Exception e )
            {
                e.printStackTrace();
            }
        }
    }

    private void marcarOutrasOpcoes( List<TbItemPermissao> itens )
    {
        for ( javax.swing.JCheckBox cb : outrasOpcoes.values() )
        {
            cb.setSelected( false );
        }
        if ( itens == null )
        {
            return;
        }
        for ( TbItemPermissao i : itens )
        {
            javax.swing.JCheckBox cb = i.getIdPermissao() == null ? null : outrasOpcoes.get( i.getIdPermissao().getDescricao() );
            if ( cb != null )
            {
                cb.setSelected( true );
            }
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings( "unchecked" )
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel8 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        cmbUsuario = new javax.swing.JComboBox();
        jLabel2 = new javax.swing.JLabel();
        rdSelecionarTodos = new javax.swing.JRadioButton();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel7 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jcbCadastrarUsuario = new javax.swing.JCheckBox();
        jcbProduto = new javax.swing.JCheckBox();
        jcbFornencedor = new javax.swing.JCheckBox();
        jcbPermissao = new javax.swing.JCheckBox();
        jcbPercentagemDesconto = new javax.swing.JCheckBox();
        jcbCadastroDeArmazem = new javax.swing.JCheckBox();
        jcbPrecosPorPercentagem = new javax.swing.JCheckBox();
        jcbCadastroCliente = new javax.swing.JCheckBox();
        jcbTurno = new javax.swing.JCheckBox();
        jcbAnulamentosSaidasProdutos = new javax.swing.JCheckBox();
        jcbTransferenciaArmazens = new javax.swing.JCheckBox();
        jcbGuiaTransporte = new javax.swing.JCheckBox();
        jcbAlteracaoGuiaTransporte = new javax.swing.JCheckBox();
        jcbConverterGuiaTransporteDocumento = new javax.swing.JCheckBox();
        jcbRelatorioMensalClientesVips = new javax.swing.JCheckBox();
        jcbAnulamentoEntradasProdutos = new javax.swing.JCheckBox();
        jcbAcertoStockMassa = new javax.swing.JCheckBox();
        jcbActualizacaoPrecos = new javax.swing.JCheckBox();
        jcbConsultas = new javax.swing.JCheckBox();
        jPanel2 = new javax.swing.JPanel();
        jcbIventario = new javax.swing.JCheckBox();
        jcbRelatorioVendasIntervaloDatas = new javax.swing.JCheckBox();
        jcbListarVendasPorUsuario = new javax.swing.JCheckBox();
        jcbRelatorioQuantidadeProdutosVendidos = new javax.swing.JCheckBox();
        jcbListagensTodosProdutos = new javax.swing.JCheckBox();
        jcbListagensDeTodosProdutosComDesconto = new javax.swing.JCheckBox();
        jcbRelatorioVendasTempoReal = new javax.swing.JCheckBox();
        jcbVendasDetalhadasClientes = new javax.swing.JCheckBox();
        jcbVendasDetalhadasUsuarios = new javax.swing.JCheckBox();
        jcbRelatorioVendaFormaPagamento = new javax.swing.JCheckBox();
        jcbRelatorioTodosServicos = new javax.swing.JCheckBox();
        jcbRelatorioNotasCredito = new javax.swing.JCheckBox();
        jcbRelatorioAcertoStock = new javax.swing.JCheckBox();
        jcbRelatorioComprasFornecedores = new javax.swing.JCheckBox();
        jcbReemprimirFactura = new javax.swing.JCheckBox();
        jcbRelatorioQTDComprados = new javax.swing.JCheckBox();
        jcbRelatorioVendasPorClienteData = new javax.swing.JCheckBox();
        jcbReemprimirNota = new javax.swing.JCheckBox();
        jMenuItemRelatorioQtdDetalhado = new javax.swing.JCheckBox();
        jcbRelatorioTransferencia = new javax.swing.JCheckBox();
        jcbRelatorioMensal = new javax.swing.JCheckBox();
        jcbHistoricoBonusEmpresa = new javax.swing.JCheckBox();
        jcbListarClientes = new javax.swing.JCheckBox();
        jcbImprimirPrecos = new javax.swing.JCheckBox();
        jcbCompraPorFazer = new javax.swing.JCheckBox();
        jcbRelatorioFornecedor = new javax.swing.JCheckBox();
        jcbDadosEmpresa = new javax.swing.JCheckBox();
        jcbReemprimirCompra = new javax.swing.JCheckBox();
        jPanel1 = new javax.swing.JPanel();
        jcbVenda = new javax.swing.JCheckBox();
        jcbProcessarRecibos = new javax.swing.JCheckBox();
        jcbNotasCreditoDebito = new javax.swing.JCheckBox();
        jcbQuebras = new javax.swing.JCheckBox();
        jcbSaidasProdutos = new javax.swing.JCheckBox();
        jcbGestaoMesas = new javax.swing.JCheckBox();
        jcbReimprimirSaidasProdutos = new javax.swing.JCheckBox();
        jcbRelatoriosSaidasProdutosDatas = new javax.swing.JCheckBox();
        jcbMapaExistencia = new javax.swing.JCheckBox();
        jcbGavetasPrateleiras = new javax.swing.JCheckBox();
        jcbRelatorioEntradas = new javax.swing.JCheckBox();
        jcbEntradas = new javax.swing.JCheckBox();
        jcbListagensUsuarios = new javax.swing.JCheckBox();
        jcbFrontOffice = new javax.swing.JCheckBox();
        jcbNotaLevantamento = new javax.swing.JCheckBox();
        jcbActivarDesconto = new javax.swing.JCheckBox();
        jcbCancelamentoEntradas = new javax.swing.JCheckBox();
        jcbUnidades = new javax.swing.JCheckBox();
        jcbAcertoStock = new javax.swing.JCheckBox();
        jPanel3 = new javax.swing.JPanel();
        jcbEncomendas = new javax.swing.JCheckBox();
        jcbCompras = new javax.swing.JCheckBox();
        jcbNotasCreditoCompra = new javax.swing.JCheckBox();
        jPanel5 = new javax.swing.JPanel();
        jcbSubFamilia = new javax.swing.JCheckBox();
        jcbMarca = new javax.swing.JCheckBox();
        jcbModelo = new javax.swing.JCheckBox();
        jcbGrupo = new javax.swing.JCheckBox();
        jcbVasilhame = new javax.swing.JCheckBox();
        jPanel9 = new javax.swing.JPanel();
        jcbGerarSaftVendas = new javax.swing.JCheckBox();
        jcbConfiguracaoSistema = new javax.swing.JCheckBox();
        jcbReactivarProdutos = new javax.swing.JCheckBox();
        jcbFechoCaixa = new javax.swing.JCheckBox();
        jcbAberturaCaixa = new javax.swing.JCheckBox();
        jcbGerarSaftCompras = new javax.swing.JCheckBox();
        jcbConsultas1 = new javax.swing.JCheckBox();
        jcbPedidosCancelados = new javax.swing.JCheckBox();
        jcbCardex = new javax.swing.JCheckBox();
        jPanel6 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabela_accesso = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        list_armazem = new javax.swing.JList<>();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("..::::::: DVML - PERMISSÃO VISÃO ::::::.....");

        jPanel8.setBackground(new java.awt.Color(0, 0, 102));

        jLabel1.setFont(new java.awt.Font("Lucida Grande", 1, 13)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Usuario");

        cmbUsuario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbUsuarioActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Lucida Grande", 1, 16)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("PRIVILÊGIOS AOS USUÁRIOS DE GESTÃO COMERCIAL");

        rdSelecionarTodos.setForeground(new java.awt.Color(255, 255, 255));
        rdSelecionarTodos.setText("Selecionar Todos");
        rdSelecionarTodos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                rdSelecionarTodosMouseClicked(evt);
            }
        });
        rdSelecionarTodos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rdSelecionarTodosActionPerformed(evt);
            }
        });

        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/actualizar_1_32x32.png"))); // NOI18N
        jButton1.setText("Actualizar");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setBackground(new java.awt.Color(255, 0, 0));
        jButton2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/LOGOUT - VERMELHO/Logout 32x32.png"))); // NOI18N
        jButton2.setText("Sair");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 451, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rdSelecionarTodos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 229, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, 186, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(jButton2)
                .addGap(16, 16, 16))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton2))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel8Layout.createSequentialGroup()
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(rdSelecionarTodos))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );

        jPanel7.setBorder(javax.swing.BorderFactory.createTitledBorder(""));

        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder("SISTEMA"));

        jcbCadastrarUsuario.setText("Cadastrar Usuario");

        jcbProduto.setText("Produto");

        jcbFornencedor.setText("Fornecedor");

        jcbPermissao.setText("Permissao");

        jcbPercentagemDesconto.setText("Percentagem de Desconto");

        jcbCadastroDeArmazem.setText("Cadastro de Armazem");
        jcbCadastroDeArmazem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbCadastroDeArmazemActionPerformed(evt);
            }
        });

        jcbPrecosPorPercentagem.setText("Precos por Percentagem");

        jcbCadastroCliente.setText("Cadastro de Cliente");

        jcbTurno.setText("Gestao de Turno");

        jcbAnulamentosSaidasProdutos.setText("Anulamentos Saidas Produtos");

        jcbTransferenciaArmazens.setText("Transferencia de Armazem");
        jcbTransferenciaArmazens.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbTransferenciaArmazensActionPerformed(evt);
            }
        });

        jcbGuiaTransporte.setText("Guia Transporte");

        jcbAlteracaoGuiaTransporte.setText("Alteração da Guia Transporte");

        jcbConverterGuiaTransporteDocumento.setText("Converter Guia Transporte Em Documento");

        jcbRelatorioMensalClientesVips.setText("Relatorio Mensal de Clientes Vip");

        jcbAnulamentoEntradasProdutos.setText("Anulamentos Entradas Produtos");

        jcbAcertoStockMassa.setText("Acerto Stock Em Massa");

        jcbActualizacaoPrecos.setText("Actualização de Preços");

        jcbConsultas.setText("Consultas");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(jcbAnulamentoEntradasProdutos, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jcbRelatorioMensalClientesVips, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jcbConverterGuiaTransporteDocumento, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jcbPermissao, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 226, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jcbAnulamentosSaidasProdutos, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jcbPrecosPorPercentagem, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jcbTransferenciaArmazens, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jcbPercentagemDesconto, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jcbAlteracaoGuiaTransporte, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jcbCadastrarUsuario, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jcbTurno, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jcbCadastroCliente, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jcbCadastroDeArmazem, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jcbFornencedor, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jcbProduto, javax.swing.GroupLayout.Alignment.LEADING))
                                .addGap(18, 18, 18)
                                .addComponent(jcbGuiaTransporte, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(35, 35, 35))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jcbAcertoStockMassa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jcbActualizacaoPrecos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jcbConsultas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addContainerGap())))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jcbTurno)
                    .addComponent(jcbGuiaTransporte))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbCadastrarUsuario)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbCadastroCliente)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbCadastroDeArmazem)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbProduto)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbFornencedor)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jcbPermissao)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbPercentagemDesconto)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbPrecosPorPercentagem)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbAnulamentosSaidasProdutos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbTransferenciaArmazens)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbAlteracaoGuiaTransporte)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbConverterGuiaTransporteDocumento)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbRelatorioMensalClientesVips)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbAnulamentoEntradasProdutos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbAcertoStockMassa)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbActualizacaoPrecos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbConsultas)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder("LISTAGENS"));

        jcbIventario.setText("Inventario");
        jcbIventario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbIventarioActionPerformed(evt);
            }
        });

        jcbRelatorioVendasIntervaloDatas.setText("Relatorio de Vendas por Intervalo de Datas");

        jcbListarVendasPorUsuario.setText("Relatorio de Vendas Por Usuario e Data");
        jcbListarVendasPorUsuario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbListarVendasPorUsuarioActionPerformed(evt);
            }
        });

        jcbRelatorioQuantidadeProdutosVendidos.setText("Relatorio de Quatidades de Produtos Vendidos");

        jcbListagensTodosProdutos.setText("Relatorio de Todos Produtos");

        jcbListagensDeTodosProdutosComDesconto.setText("Listagens de Todos os Produtos com Desconto");
        jcbListagensDeTodosProdutosComDesconto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbListagensDeTodosProdutosComDescontoActionPerformed(evt);
            }
        });

        jcbRelatorioVendasTempoReal.setText("Relatorio Diario de Todas Vendas em Tempo Real");

        jcbVendasDetalhadasClientes.setText("Vendas Detalhadas por Clientes");
        jcbVendasDetalhadasClientes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbVendasDetalhadasClientesActionPerformed(evt);
            }
        });

        jcbVendasDetalhadasUsuarios.setText("Vendas Detalhadas por Usuarios");
        jcbVendasDetalhadasUsuarios.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbVendasDetalhadasUsuariosActionPerformed(evt);
            }
        });

        jcbRelatorioVendaFormaPagamento.setText("Relatorio de Vendas por Formas de Pagamentos");
        jcbRelatorioVendaFormaPagamento.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbRelatorioVendaFormaPagamentoActionPerformed(evt);
            }
        });

        jcbRelatorioTodosServicos.setText("Relatorio de Todos Servicos");
        jcbRelatorioTodosServicos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbRelatorioTodosServicosActionPerformed(evt);
            }
        });

        jcbRelatorioNotasCredito.setText("Relatorio de Notas de Creditos");
        jcbRelatorioNotasCredito.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbRelatorioNotasCreditoActionPerformed(evt);
            }
        });

        jcbRelatorioAcertoStock.setText("Relatorio de Acerto de Stock");
        jcbRelatorioAcertoStock.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbRelatorioAcertoStockActionPerformed(evt);
            }
        });

        jcbRelatorioComprasFornecedores.setText("Relatorio de Compras por Fornecedores");
        jcbRelatorioComprasFornecedores.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbRelatorioComprasFornecedoresActionPerformed(evt);
            }
        });

        jcbReemprimirFactura.setText("Reimprimir Factura");

        jcbRelatorioQTDComprados.setText("Relatorio de Quantidades de Produtos Comprados");
        jcbRelatorioQTDComprados.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbRelatorioQTDCompradosActionPerformed(evt);
            }
        });

        jcbRelatorioVendasPorClienteData.setText("Relatorio de Vendas por Cliente e Data");
        jcbRelatorioVendasPorClienteData.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbRelatorioVendasPorClienteDataActionPerformed(evt);
            }
        });

        jcbReemprimirNota.setText("Reimprimir Nota Credito");
        jcbReemprimirNota.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbReemprimirNotaActionPerformed(evt);
            }
        });

        jMenuItemRelatorioQtdDetalhado.setText("Relatorio Detalhado de Quantidades Vendidos");
        jMenuItemRelatorioQtdDetalhado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemRelatorioQtdDetalhadoActionPerformed(evt);
            }
        });

        jcbRelatorioTransferencia.setText("Relatorio Transferencias Armazem");
        jcbRelatorioTransferencia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbRelatorioTransferenciaActionPerformed(evt);
            }
        });

        jcbRelatorioMensal.setText("Relatorio Mensal");
        jcbRelatorioMensal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbRelatorioMensalActionPerformed(evt);
            }
        });

        jcbHistoricoBonusEmpresa.setText("Historico de Bonus da Empresa");
        jcbHistoricoBonusEmpresa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbHistoricoBonusEmpresaActionPerformed(evt);
            }
        });

        jcbListarClientes.setText("Lista de Clientes");
        jcbListarClientes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbListarClientesActionPerformed(evt);
            }
        });

        jcbImprimirPrecos.setText("Imprimir Precos");

        jcbCompraPorFazer.setText("Compra Por Fazer");
        jcbCompraPorFazer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbCompraPorFazerActionPerformed(evt);
            }
        });

        jcbRelatorioFornecedor.setText("Relatorio por Fornecedor");
        jcbRelatorioFornecedor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbRelatorioFornecedorActionPerformed(evt);
            }
        });

        jcbDadosEmpresa.setText("Dados da Empresa");

        jcbReemprimirCompra.setText("Reimprimir Compra");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                .addComponent(jcbRelatorioQuantidadeProdutosVendidos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(104, 104, 104))
                            .addComponent(jcbListagensDeTodosProdutosComDesconto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jcbRelatorioVendasIntervaloDatas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jcbListarVendasPorUsuario, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jcbRelatorioVendasTempoReal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jcbRelatorioVendaFormaPagamento, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jcbRelatorioComprasFornecedores, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jcbRelatorioQTDComprados, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jMenuItemRelatorioQtdDetalhado, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jcbIventario, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jcbRelatorioTransferencia, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jcbRelatorioVendasPorClienteData, javax.swing.GroupLayout.PREFERRED_SIZE, 346, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(jcbVendasDetalhadasClientes, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jcbListarClientes, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(jcbVendasDetalhadasUsuarios, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jcbImprimirPrecos, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(jcbRelatorioTodosServicos, javax.swing.GroupLayout.PREFERRED_SIZE, 205, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jcbCompraPorFazer, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(jcbListagensTodosProdutos, javax.swing.GroupLayout.PREFERRED_SIZE, 189, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jcbRelatorioFornecedor, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                            .addComponent(jcbRelatorioNotasCredito, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 208, Short.MAX_VALUE)
                                            .addComponent(jcbRelatorioAcertoStock, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jcbDadosEmpresa, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addContainerGap())
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jcbReemprimirFactura, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jcbHistoricoBonusEmpresa, javax.swing.GroupLayout.PREFERRED_SIZE, 211, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jcbReemprimirCompra, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel2Layout.createSequentialGroup()
                                .addComponent(jcbReemprimirNota, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jcbRelatorioMensal, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(22, 22, 22))))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jcbIventario)
                    .addComponent(jcbRelatorioTransferencia))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbRelatorioVendasIntervaloDatas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbRelatorioVendasTempoReal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbListarVendasPorUsuario)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbRelatorioQuantidadeProdutosVendidos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jcbListagensTodosProdutos)
                    .addComponent(jcbRelatorioFornecedor))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbListagensDeTodosProdutosComDesconto)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jcbVendasDetalhadasClientes)
                    .addComponent(jcbListarClientes))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jcbVendasDetalhadasUsuarios)
                    .addComponent(jcbImprimirPrecos))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbRelatorioVendaFormaPagamento)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jcbRelatorioTodosServicos)
                    .addComponent(jcbCompraPorFazer))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jcbRelatorioNotasCredito)
                    .addComponent(jcbDadosEmpresa))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbRelatorioAcertoStock)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jMenuItemRelatorioQtdDetalhado)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbRelatorioComprasFornecedores)
                .addGap(2, 2, 2)
                .addComponent(jcbRelatorioQTDComprados)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbRelatorioVendasPorClienteData)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jcbReemprimirFactura)
                    .addComponent(jcbHistoricoBonusEmpresa))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jcbReemprimirNota)
                    .addComponent(jcbRelatorioMensal))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbReemprimirCompra)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("FICHEIROS"));

        jcbVenda.setText("Venda");

        jcbProcessarRecibos.setText("Processar Recibos de Factura");

        jcbNotasCreditoDebito.setText("Notas de Credito e Debito");

        jcbQuebras.setText("Quebras");

        jcbSaidasProdutos.setText("Saidas Produtos");

        jcbGestaoMesas.setText("Gestao de Mesas");

        jcbReimprimirSaidasProdutos.setText("Reimprimir Saidas de Produtos");

        jcbRelatoriosSaidasProdutosDatas.setText("Relatorios Saidas de Produtos por Datas");

        jcbMapaExistencia.setText("Mapa de Existencia");

        jcbGavetasPrateleiras.setText("Gavetas/Prateleiras");
        jcbGavetasPrateleiras.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbGavetasPrateleirasActionPerformed(evt);
            }
        });

        jcbRelatorioEntradas.setText("Relatorio de Entradas");
        jcbRelatorioEntradas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbRelatorioEntradasActionPerformed(evt);
            }
        });

        jcbEntradas.setText("Entrada de Produtos");
        jcbEntradas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbEntradasActionPerformed(evt);
            }
        });

        jcbListagensUsuarios.setText("Listar Usuarios");

        jcbFrontOffice.setText("Front Office");

        jcbNotaLevantamento.setText("Nota de Levantamento");

        jcbActivarDesconto.setText("Activar Desconto");
        jcbActivarDesconto.setEnabled(false);

        jcbCancelamentoEntradas.setText("Cancelamento de Entrada");

        jcbUnidades.setText("Unidades");

        jcbAcertoStock.setText("Acerto Stock");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jcbSaidasProdutos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jcbNotaLevantamento, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jcbGestaoMesas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jcbReimprimirSaidasProdutos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jcbRelatoriosSaidasProdutosDatas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jcbMapaExistencia, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jcbGavetasPrateleiras, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jcbVenda)
                            .addComponent(jcbProcessarRecibos)
                            .addComponent(jcbNotasCreditoDebito, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(jcbActivarDesconto, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jcbFrontOffice, javax.swing.GroupLayout.PREFERRED_SIZE, 191, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jcbCancelamentoEntradas, javax.swing.GroupLayout.PREFERRED_SIZE, 203, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jcbQuebras, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jcbAcertoStock, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jcbRelatorioEntradas)
                            .addComponent(jcbEntradas, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jcbListagensUsuarios, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jcbUnidades, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jcbVenda)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(jcbActivarDesconto, javax.swing.GroupLayout.PREFERRED_SIZE, 9, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbFrontOffice)
                .addGap(4, 4, 4)
                .addComponent(jcbSaidasProdutos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbProcessarRecibos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbNotasCreditoDebito)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jcbNotaLevantamento)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbCancelamentoEntradas)
                .addGap(12, 12, 12)
                .addComponent(jcbQuebras)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbAcertoStock)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jcbUnidades)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jcbGestaoMesas)
                .addGap(8, 8, 8)
                .addComponent(jcbReimprimirSaidasProdutos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbRelatoriosSaidasProdutosDatas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jcbMapaExistencia)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbGavetasPrateleiras)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbRelatorioEntradas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbEntradas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbListagensUsuarios)
                .addGap(32, 32, 32))
        );

        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder("LOGISTICA"));

        jcbEncomendas.setText("Encomendas");

        jcbCompras.setText("Compras");

        jcbNotasCreditoCompra.setText("Notas Credito Compra");
        jcbNotasCreditoCompra.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbNotasCreditoCompraActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jcbNotasCreditoCompra, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jcbCompras, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jcbEncomendas))
                        .addGap(0, 11, Short.MAX_VALUE))))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jcbEncomendas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbCompras)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbNotasCreditoCompra))
        );

        jPanel5.setBorder(javax.swing.BorderFactory.createTitledBorder("TABELAS"));

        jcbSubFamilia.setText("SubFamilia");

        jcbMarca.setText("Marca");

        jcbModelo.setText("Modelo");

        jcbGrupo.setText("Grupo");

        jcbVasilhame.setText("Vasilhames");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jcbGrupo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jcbSubFamilia)
                            .addComponent(jcbMarca)
                            .addComponent(jcbModelo, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jcbVasilhame)
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addComponent(jcbSubFamilia)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 9, Short.MAX_VALUE)
                .addComponent(jcbMarca)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbModelo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbGrupo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbVasilhame)
                .addGap(20, 20, 20))
        );

        jPanel9.setBorder(javax.swing.BorderFactory.createTitledBorder("CONFIGURACOES"));

        jcbGerarSaftVendas.setText("Gerar SAFT de Vendas");

        jcbConfiguracaoSistema.setText("Configuração Sistema");

        jcbReactivarProdutos.setText("Reactivar Produtos");

        jcbFechoCaixa.setText("Fecho de Caixa");

        jcbAberturaCaixa.setText("Abertura de Caixa");

        jcbGerarSaftCompras.setText("Gerar SAFT de Compras");

        jcbConsultas1.setText("Relatorio Quebras");

        jcbPedidosCancelados.setText("Pedidos Cancelados");

        jcbCardex.setText("Cardex");

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jcbGerarSaftVendas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jcbConfiguracaoSistema, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jcbReactivarProdutos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jcbAberturaCaixa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jcbFechoCaixa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jcbGerarSaftCompras, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jcbConsultas1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jcbPedidosCancelados, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addComponent(jcbCardex, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jcbGerarSaftVendas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbGerarSaftCompras)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbConfiguracaoSistema)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbReactivarProdutos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbAberturaCaixa)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbFechoCaixa)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbCardex)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbConsultas1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jcbPedidosCancelados)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 384, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addContainerGap(78, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("P-1", jPanel7);

        tabela_accesso.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cod.", "Armazem", "Usuario"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tabela_accesso);
        if (tabela_accesso.getColumnModel().getColumnCount() > 0) {
            tabela_accesso.getColumnModel().getColumn(0).setMaxWidth(100);
            tabela_accesso.getColumnModel().getColumn(2).setResizable(false);
        }

        list_armazem.setFont(new java.awt.Font("Lucida Grande", 0, 13)); // NOI18N
        list_armazem.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane2.setViewportView(list_armazem);

        jButton3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/2215_32x32.png"))); // NOI18N
        jButton3.setText(">>");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/2934_32x32.png"))); // NOI18N
        jButton4.setText("Remover");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Lucida Grande", 1, 18)); // NOI18N
        jLabel3.setText("ACCESSO DE ARMAZEM AOS USUARIOS");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 371, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton4))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jButton3)
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 718, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(222, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(136, 136, 136)
                        .addComponent(jButton3))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addGap(34, 34, 34)
                                .addComponent(jButton4))
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 518, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("P-2", jPanel6);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(layout.createSequentialGroup()
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1219, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jcbIventarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jcbIventarioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbIventarioActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void rdSelecionarTodosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_rdSelecionarTodosMouseClicked
        // TODO add your handling code here:

        if ( rdSelecionarTodos.isSelected() )
        {
            status_item( true );
        }
        else
        {
            status_item( false );
        }

    }//GEN-LAST:event_rdSelecionarTodosMouseClicked

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        try
        {
            // TODO add your handling code here:
            procedimento_salvar();
        }
        catch ( Exception ex )
        {
            Logger.getLogger( PermissaoVisao.class.getName() ).log( Level.SEVERE, null, ex );
            ex.printStackTrace();
        }
    }//GEN-LAST:event_jButton1ActionPerformed

    private void cmbUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbUsuarioActionPerformed

        try
        {
            // TODO add your handling code here
            setStatusUsuario( ( Vector ) itemPermissaoDao.getAllPermissoesByIdUsuarioAndModulo( getIdUsuario(), DVML.MODULO_GESTAO_COMERCIAL ) );

            adicionar_accesso_armazem();

        }
        catch ( Exception ex )
        {
            ex.printStackTrace();

        }

    }//GEN-LAST:event_cmbUsuarioActionPerformed

    private void jcbListarVendasPorUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jcbListarVendasPorUsuarioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbListarVendasPorUsuarioActionPerformed

    private void jcbEntradasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jcbEntradasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbEntradasActionPerformed

    private void rdSelecionarTodosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdSelecionarTodosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rdSelecionarTodosActionPerformed

    private void jcbListagensDeTodosProdutosComDescontoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jcbListagensDeTodosProdutosComDescontoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbListagensDeTodosProdutosComDescontoActionPerformed

    private void jcbRelatorioEntradasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jcbRelatorioEntradasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbRelatorioEntradasActionPerformed

    private void jcbCadastroDeArmazemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jcbCadastroDeArmazemActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbCadastroDeArmazemActionPerformed

    private void jcbCompraPorFazerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jcbCompraPorFazerActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbCompraPorFazerActionPerformed

    private void jcbRelatorioFornecedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jcbRelatorioFornecedorActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbRelatorioFornecedorActionPerformed

    private void jcbVendasDetalhadasClientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jcbVendasDetalhadasClientesActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbVendasDetalhadasClientesActionPerformed

    private void jcbGavetasPrateleirasActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbGavetasPrateleirasActionPerformed
    {//GEN-HEADEREND:event_jcbGavetasPrateleirasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbGavetasPrateleirasActionPerformed

    private void jcbVendasDetalhadasUsuariosActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbVendasDetalhadasUsuariosActionPerformed
    {//GEN-HEADEREND:event_jcbVendasDetalhadasUsuariosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbVendasDetalhadasUsuariosActionPerformed

    private void jcbRelatorioVendaFormaPagamentoActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbRelatorioVendaFormaPagamentoActionPerformed
    {//GEN-HEADEREND:event_jcbRelatorioVendaFormaPagamentoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbRelatorioVendaFormaPagamentoActionPerformed

    private void jcbRelatorioTodosServicosActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbRelatorioTodosServicosActionPerformed
    {//GEN-HEADEREND:event_jcbRelatorioTodosServicosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbRelatorioTodosServicosActionPerformed

    private void jcbRelatorioNotasCreditoActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbRelatorioNotasCreditoActionPerformed
    {//GEN-HEADEREND:event_jcbRelatorioNotasCreditoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbRelatorioNotasCreditoActionPerformed

    private void jcbRelatorioAcertoStockActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbRelatorioAcertoStockActionPerformed
    {//GEN-HEADEREND:event_jcbRelatorioAcertoStockActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbRelatorioAcertoStockActionPerformed

    private void jcbHistoricoBonusEmpresaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbHistoricoBonusEmpresaActionPerformed
    {//GEN-HEADEREND:event_jcbHistoricoBonusEmpresaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbHistoricoBonusEmpresaActionPerformed

    private void jcbRelatorioComprasFornecedoresActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbRelatorioComprasFornecedoresActionPerformed
    {//GEN-HEADEREND:event_jcbRelatorioComprasFornecedoresActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbRelatorioComprasFornecedoresActionPerformed

    private void jcbRelatorioVendasPorClienteDataActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbRelatorioVendasPorClienteDataActionPerformed
    {//GEN-HEADEREND:event_jcbRelatorioVendasPorClienteDataActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbRelatorioVendasPorClienteDataActionPerformed

    private void jcbNotasCreditoCompraActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbNotasCreditoCompraActionPerformed
    {//GEN-HEADEREND:event_jcbNotasCreditoCompraActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbNotasCreditoCompraActionPerformed

    private void jcbRelatorioQTDCompradosActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbRelatorioQTDCompradosActionPerformed
    {//GEN-HEADEREND:event_jcbRelatorioQTDCompradosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbRelatorioQTDCompradosActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jButton3ActionPerformed
    {//GEN-HEADEREND:event_jButton3ActionPerformed
        // TODO add your handling code here:
        adicionar_accesso();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jButton4ActionPerformed
    {//GEN-HEADEREND:event_jButton4ActionPerformed
        // TODO add your handling code here:
        remover_accesso();
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jcbTransferenciaArmazensActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbTransferenciaArmazensActionPerformed
    {//GEN-HEADEREND:event_jcbTransferenciaArmazensActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbTransferenciaArmazensActionPerformed

    private void jcbReemprimirNotaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbReemprimirNotaActionPerformed
    {//GEN-HEADEREND:event_jcbReemprimirNotaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbReemprimirNotaActionPerformed

    private void jcbListarClientesActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbListarClientesActionPerformed
    {//GEN-HEADEREND:event_jcbListarClientesActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbListarClientesActionPerformed

    private void jMenuItemRelatorioQtdDetalhadoActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuItemRelatorioQtdDetalhadoActionPerformed
    {//GEN-HEADEREND:event_jMenuItemRelatorioQtdDetalhadoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jMenuItemRelatorioQtdDetalhadoActionPerformed

    private void jcbRelatorioTransferenciaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbRelatorioTransferenciaActionPerformed
    {//GEN-HEADEREND:event_jcbRelatorioTransferenciaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbRelatorioTransferenciaActionPerformed

    private void jcbRelatorioMensalActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbRelatorioMensalActionPerformed
    {//GEN-HEADEREND:event_jcbRelatorioMensalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jcbRelatorioMensalActionPerformed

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
            java.util.logging.Logger.getLogger( PermissaoVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( InstantiationException ex )
        {
            java.util.logging.Logger.getLogger( PermissaoVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( IllegalAccessException ex )
        {
            java.util.logging.Logger.getLogger( PermissaoVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( javax.swing.UnsupportedLookAndFeelException ex )
        {
            java.util.logging.Logger.getLogger( PermissaoVisao.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater( new Runnable()
        {
            public void run()
            {
                new PermissaoVisao( BDConexao.getInstancia() ).setVisible( true );
            }
        } );
    }

    // =====================================================================
    // LAYOUT WEB (padrão dos formulários do SysKitandaHotel: cabeçalho azul,
    // cartões coloridos e barra de acções). As caixas de permissão continuam
    // nos seus painéis e com o mesmo texto (é com ele que as permissões são
    // gravadas): só o aspecto e a disposição mudam.
    // =====================================================================
    private void montarLayoutWeb()
    {
        // ---- cabeçalho: utilizador e "seleccionar todos"
        jLabel1.setText( "Utilizador" );
        util.ui.FormularioWeb.combo( cmbUsuario );
        cmbUsuario.setPreferredSize( new java.awt.Dimension( 240, 30 ) );
        util.ui.ComponentesWeb.pilula( rdSelecionarTodos, true );
        rdSelecionarTodos.setBorder( javax.swing.BorderFactory.createEmptyBorder( 6, 12, 6, 14 ) );
        javax.swing.JPanel direita = util.ui.ComponentesWeb.transparente(
                new util.ui.EstiloUI.WrapLayout( java.awt.FlowLayout.RIGHT, 10, 4 ) );
        direita.add( util.ui.FormularioWeb.campoCabecalho( jLabel1, cmbUsuario ) );
        javax.swing.JPanel rodapeSelecionar = util.ui.ComponentesWeb.transparente( new java.awt.BorderLayout() );
        rodapeSelecionar.setBorder( javax.swing.BorderFactory.createEmptyBorder( 17, 0, 0, 0 ) );
        rodapeSelecionar.add( rdSelecionarTodos, java.awt.BorderLayout.SOUTH );
        direita.add( rodapeSelecionar );

        // ---- separador 1: um cartão por grupo de permissões
        Object[][] grupos =
        {
            { jPanel1, "Ficheiros", util.ui.ComponentesWeb.AZUL_VIVO },
            { jPanel2, "Listagens e Relatórios", util.ui.ComponentesWeb.LARANJA },
            { jPanel4, "Sistema", util.ui.ComponentesWeb.ROXO },
            { jPanel3, "Logística", util.ui.ComponentesWeb.VERDE },
            { jPanel5, "Tabelas", util.ui.ComponentesWeb.CIANO },
            { jPanel9, "Configurações", util.ui.ComponentesWeb.AZUL_MEDIO }
        };
        java.util.List<java.awt.Component> cartoes = new java.util.ArrayList<>();
        for ( Object[] g : grupos )
        {
            javax.swing.JPanel painel = ( javax.swing.JPanel ) g[ 0 ];
            java.util.List<javax.swing.JCheckBox> caixas = new java.util.ArrayList<>();
            for ( java.awt.Component comp : painel.getComponents() )
            {
                if ( comp instanceof javax.swing.JCheckBox )
                {
                    caixas.add( ( javax.swing.JCheckBox ) comp );
                }
            }
            caixas.sort( ( x, y ) -> x.getText().compareToIgnoreCase( y.getText() ) );
            cartoes.add( cartaoPermissoes( ( String ) g[ 1 ], ( java.awt.Color ) g[ 2 ], caixas, null ) );
        }
        // formulários novos: um cartão por menu, gerado a partir do catálogo
        for ( java.util.Map.Entry<String, java.util.List<javax.swing.JCheckBox>> g : gruposDinamicos.entrySet() )
        {
            cartoes.add( cartaoPermissoes( "Novos · " + g.getKey(), util.ui.ComponentesWeb.LARANJA, g.getValue(), "automático" ) );
        }
        if ( gruposDinamicos.isEmpty() )
        {
            cartoes.add( util.ui.FormularioWeb.cartao( "Formulários novos", util.ui.ComponentesWeb.CINZA,
                    util.ui.FormularioWeb.dica( "<html>Os formulários que forem acrescentados ao menu aparecem aqui "
                            + "sozinhos, prontos a autorizar.</html>" ) ) );
        }
        // filtro: mostra só as permissões cujo nome contém o texto
        final javax.swing.JTextField txtFiltro = new javax.swing.JTextField();
        util.ui.FormularioWeb.campoTexto( txtFiltro );
        txtFiltro.setToolTipText( "Escreva parte do nome da permissão" );
        txtFiltro.getDocument().addDocumentListener( new javax.swing.event.DocumentListener()
        {
            @Override
            public void insertUpdate( javax.swing.event.DocumentEvent e )
            {
                filtrarPermissoes( txtFiltro.getText() );
            }

            @Override
            public void removeUpdate( javax.swing.event.DocumentEvent e )
            {
                filtrarPermissoes( txtFiltro.getText() );
            }

            @Override
            public void changedUpdate( javax.swing.event.DocumentEvent e )
            {
                filtrarPermissoes( txtFiltro.getText() );
            }
        } );
        javax.swing.JPanel linhaFiltro = util.ui.ComponentesWeb.transparente( new java.awt.BorderLayout( 10, 0 ) );
        linhaFiltro.add( util.ui.ComponentesWeb.campo( "Filtrar permissões", txtFiltro ), java.awt.BorderLayout.CENTER );
        linhaFiltro.add( util.ui.FormularioWeb.dica( "  Os cartões reorganizam-se com a largura da janela" ), java.awt.BorderLayout.EAST );

        java.util.List<java.awt.Component> pilha = new java.util.ArrayList<>();
        pilha.add( linhaFiltro );
        pilha.addAll( cartoes );
        javax.swing.JPanel grelhaPermissoes = util.ui.FormularioWeb.pilha( 10, pilha.toArray( new java.awt.Component[ 0 ] ) );
        jPanel7.removeAll();
        jPanel7.setBorder( javax.swing.BorderFactory.createEmptyBorder( 8, 8, 8, 8 ) );
        jPanel7.setOpaque( false );
        jPanel7.setLayout( new java.awt.BorderLayout() );
        jPanel7.add( grelhaPermissoes, java.awt.BorderLayout.NORTH );

        // ---- separador 2: acesso aos armazéns
        util.ui.EstiloUI.estilizarTabela( tabela_accesso, true );
        tabela_accesso.setRowHeight( 28 );
        for ( javax.swing.JScrollPane sp : new javax.swing.JScrollPane[]
        {
            jScrollPane1, jScrollPane2
        } )
        {
            sp.setBorder( new javax.swing.border.LineBorder( util.ui.ComponentesWeb.LINHA, 1, true ) );
            sp.getViewport().setBackground( java.awt.Color.WHITE );
            sp.setPreferredSize( new java.awt.Dimension( 300, 280 ) );
        }
        list_armazem.setFont( util.ui.EstiloUI.FONTE.deriveFont( 13.5f ) );
        list_armazem.setFixedCellHeight( 28 );
        list_armazem.setSelectionBackground( util.ui.EstiloUI.SELECCAO );
        list_armazem.setSelectionForeground( java.awt.Color.WHITE );
        jButton3.setText( ">>" ); // o texto não muda
        util.ui.ComponentesWeb.botao( jButton3, util.ui.ComponentesWeb.Variante.SUCESSO, null,
                "Dar ao utilizador acesso ao armazém seleccionado" );
        jButton4.setText( "Remover" );
        util.ui.ComponentesWeb.botao( jButton4, util.ui.ComponentesWeb.Variante.AVISO, null,
                "Retirar ao utilizador o acesso seleccionado" );
        util.ui.ComponentesWeb.Cartao disponiveis = util.ui.FormularioWeb.cartao( "Armazéns", util.ui.ComponentesWeb.VERDE,
                jScrollPane2 );
        disponiveis.adicionarAccao( jButton3 );
        util.ui.ComponentesWeb.Cartao acessos = util.ui.FormularioWeb.cartao( "Acessos do utilizador",
                util.ui.ComponentesWeb.AZUL_VIVO, jScrollPane1 );
        acessos.adicionarAccao( jButton4 );
        jLabel3.setText( "Escolha um armazém e carregue em >> para o dar ao utilizador" );
        jPanel6.removeAll();
        jPanel6.setBorder( javax.swing.BorderFactory.createEmptyBorder( 8, 8, 8, 8 ) );
        jPanel6.setOpaque( false );
        jPanel6.setLayout( new java.awt.BorderLayout( 0, 8 ) );
        jPanel6.add( util.ui.FormularioWeb.dica( jLabel3.getText() ), java.awt.BorderLayout.NORTH );
        jPanel6.add( util.ui.FormularioWeb.grelha( 320, 2, disponiveis, acessos ), java.awt.BorderLayout.CENTER );

        jTabbedPane1.setTitleAt( jTabbedPane1.indexOfComponent( jPanel7 ), "Permissões dos módulos" );
        jTabbedPane1.setTitleAt( jTabbedPane1.indexOfComponent( jPanel6 ), "Acesso aos armazéns" );
        jTabbedPane1.setFont( util.ui.EstiloUI.FONTE_NEGRITO.deriveFont( 13f ) );
        jTabbedPane1.setForeground( util.ui.ComponentesWeb.AZUL );

        // ---- acções
        util.ui.FormularioWeb.botaoAlterar( jButton1, "Gravar as permissões do utilizador escolhido" );
        jButton2.setText( "Sair" );
        util.ui.FormularioWeb.botaoSair( jButton2, "Fechar esta janela" );

        util.ui.FormularioWeb.montar( this,
                util.ui.FormularioWeb.cabecalho( "Permissões dos Utilizadores",
                        "Privilégios dos utilizadores de Gestão Comercial", direita ),
                jTabbedPane1,
                util.ui.FormularioWeb.barraAccoes( util.ui.FormularioWeb.dica( "Escolha o utilizador, marque as permissões e carregue em Actualizar" ),
                        jButton1, jButton2 ),
                "Kitanda  ·  Permissões" );
        util.ui.FormularioWeb.ajustar( this, 1180, 780, 820, 560 );
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox cmbUsuario;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JCheckBox jMenuItemRelatorioQtdDetalhado;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JCheckBox jcbAberturaCaixa;
    private javax.swing.JCheckBox jcbAcertoStock;
    private javax.swing.JCheckBox jcbAcertoStockMassa;
    private javax.swing.JCheckBox jcbActivarDesconto;
    private javax.swing.JCheckBox jcbActualizacaoPrecos;
    private javax.swing.JCheckBox jcbAlteracaoGuiaTransporte;
    private javax.swing.JCheckBox jcbAnulamentoEntradasProdutos;
    private javax.swing.JCheckBox jcbAnulamentosSaidasProdutos;
    private javax.swing.JCheckBox jcbCadastrarUsuario;
    private javax.swing.JCheckBox jcbCadastroCliente;
    private javax.swing.JCheckBox jcbCadastroDeArmazem;
    private javax.swing.JCheckBox jcbCancelamentoEntradas;
    private javax.swing.JCheckBox jcbCardex;
    private javax.swing.JCheckBox jcbCompraPorFazer;
    private javax.swing.JCheckBox jcbCompras;
    private javax.swing.JCheckBox jcbConfiguracaoSistema;
    private javax.swing.JCheckBox jcbConsultas;
    private javax.swing.JCheckBox jcbConsultas1;
    private javax.swing.JCheckBox jcbConverterGuiaTransporteDocumento;
    private javax.swing.JCheckBox jcbDadosEmpresa;
    private javax.swing.JCheckBox jcbEncomendas;
    private javax.swing.JCheckBox jcbEntradas;
    private javax.swing.JCheckBox jcbFechoCaixa;
    private javax.swing.JCheckBox jcbFornencedor;
    private javax.swing.JCheckBox jcbFrontOffice;
    private javax.swing.JCheckBox jcbGavetasPrateleiras;
    private javax.swing.JCheckBox jcbGerarSaftCompras;
    private javax.swing.JCheckBox jcbGerarSaftVendas;
    private javax.swing.JCheckBox jcbGestaoMesas;
    private javax.swing.JCheckBox jcbGrupo;
    private javax.swing.JCheckBox jcbGuiaTransporte;
    private javax.swing.JCheckBox jcbHistoricoBonusEmpresa;
    private javax.swing.JCheckBox jcbImprimirPrecos;
    private javax.swing.JCheckBox jcbIventario;
    private javax.swing.JCheckBox jcbListagensDeTodosProdutosComDesconto;
    private javax.swing.JCheckBox jcbListagensTodosProdutos;
    private javax.swing.JCheckBox jcbListagensUsuarios;
    private javax.swing.JCheckBox jcbListarClientes;
    private javax.swing.JCheckBox jcbListarVendasPorUsuario;
    private javax.swing.JCheckBox jcbMapaExistencia;
    private javax.swing.JCheckBox jcbMarca;
    private javax.swing.JCheckBox jcbModelo;
    private javax.swing.JCheckBox jcbNotaLevantamento;
    private javax.swing.JCheckBox jcbNotasCreditoCompra;
    private javax.swing.JCheckBox jcbNotasCreditoDebito;
    private javax.swing.JCheckBox jcbPedidosCancelados;
    private javax.swing.JCheckBox jcbPercentagemDesconto;
    private javax.swing.JCheckBox jcbPermissao;
    private javax.swing.JCheckBox jcbPrecosPorPercentagem;
    private javax.swing.JCheckBox jcbProcessarRecibos;
    private javax.swing.JCheckBox jcbProduto;
    private javax.swing.JCheckBox jcbQuebras;
    private javax.swing.JCheckBox jcbReactivarProdutos;
    private javax.swing.JCheckBox jcbReemprimirCompra;
    private javax.swing.JCheckBox jcbReemprimirFactura;
    private javax.swing.JCheckBox jcbReemprimirNota;
    private javax.swing.JCheckBox jcbReimprimirSaidasProdutos;
    private javax.swing.JCheckBox jcbRelatorioAcertoStock;
    private javax.swing.JCheckBox jcbRelatorioComprasFornecedores;
    private javax.swing.JCheckBox jcbRelatorioEntradas;
    private javax.swing.JCheckBox jcbRelatorioFornecedor;
    private javax.swing.JCheckBox jcbRelatorioMensal;
    private javax.swing.JCheckBox jcbRelatorioMensalClientesVips;
    private javax.swing.JCheckBox jcbRelatorioNotasCredito;
    private javax.swing.JCheckBox jcbRelatorioQTDComprados;
    private javax.swing.JCheckBox jcbRelatorioQuantidadeProdutosVendidos;
    private javax.swing.JCheckBox jcbRelatorioTodosServicos;
    private javax.swing.JCheckBox jcbRelatorioTransferencia;
    private javax.swing.JCheckBox jcbRelatorioVendaFormaPagamento;
    private javax.swing.JCheckBox jcbRelatorioVendasIntervaloDatas;
    private javax.swing.JCheckBox jcbRelatorioVendasPorClienteData;
    private javax.swing.JCheckBox jcbRelatorioVendasTempoReal;
    private javax.swing.JCheckBox jcbRelatoriosSaidasProdutosDatas;
    private javax.swing.JCheckBox jcbSaidasProdutos;
    private javax.swing.JCheckBox jcbSubFamilia;
    private javax.swing.JCheckBox jcbTransferenciaArmazens;
    private javax.swing.JCheckBox jcbTurno;
    private javax.swing.JCheckBox jcbUnidades;
    private javax.swing.JCheckBox jcbVasilhame;
    private javax.swing.JCheckBox jcbVenda;
    private javax.swing.JCheckBox jcbVendasDetalhadasClientes;
    private javax.swing.JCheckBox jcbVendasDetalhadasUsuarios;
    private javax.swing.JList<String> list_armazem;
    private javax.swing.JRadioButton rdSelecionarTodos;
    private javax.swing.JTable tabela_accesso;
    // End of variables declaration//GEN-END:variables

    /** Cartões de permissões (para o filtro esconder os vazios). */
    private final java.util.List<Object[]> cartoesPermissoes = new java.util.ArrayList<>();

    /** Cartão de largura total com as caixas numa grelha que se reorganiza (1 a 4 colunas). */
    private javax.swing.JComponent cartaoPermissoes( String titulo, java.awt.Color cor,
            java.util.List<javax.swing.JCheckBox> caixas, String etiqueta )
    {
        javax.swing.JPanel grelha = util.ui.ComponentesWeb.transparente( new util.ui.ComponentesWeb.GrelhaResponsiva( 250, 4, 4 ) );
        for ( javax.swing.JCheckBox ck : caixas )
        {
            java.awt.Container pai = ck.getParent();
            if ( pai != null )
            {
                pai.remove( ck );
            }
            ck.setOpaque( false );
            ck.setFont( util.ui.EstiloUI.FONTE.deriveFont( 13f ) );
            ck.setForeground( util.ui.ComponentesWeb.TEXTO );
            ck.setFocusPainted( false );
            ck.setToolTipText( ck.getText() );
            grelha.add( ck );
        }
        util.ui.ComponentesWeb.Cartao cartao = util.ui.FormularioWeb.cartao( titulo + "  ·  " + caixas.size(), cor, grelha );
        if ( etiqueta != null )
        {
            cartao.adicionarAccao( new util.ui.ComponentesWeb.Etiqueta( etiqueta, cor ) );
        }
        javax.swing.JButton todas = new javax.swing.JButton( "Todas" );
        javax.swing.JButton nenhuma = new javax.swing.JButton( "Nenhuma" );
        for ( javax.swing.JButton b : new javax.swing.JButton[]
        {
            todas, nenhuma
        } )
        {
            util.ui.ComponentesWeb.botao( b, util.ui.ComponentesWeb.Variante.SECUNDARIO, null, null );
            b.putClientProperty( "web.pilula", Boolean.TRUE );
            b.setBorder( javax.swing.BorderFactory.createEmptyBorder( 3, 10, 3, 10 ) );
            b.setFont( util.ui.EstiloUI.FONTE_NEGRITO.deriveFont( 11.5f ) );
        }
        todas.setToolTipText( "Marcar todas as permissões visíveis deste grupo" );
        nenhuma.setToolTipText( "Desmarcar todas as permissões visíveis deste grupo" );
        todas.addActionListener( e -> marcarVisiveis( caixas, true ) );
        nenhuma.addActionListener( e -> marcarVisiveis( caixas, false ) );
        cartao.adicionarAccao( todas );
        cartao.adicionarAccao( nenhuma );
        cartoesPermissoes.add( new Object[]
        {
            cartao, caixas
        } );
        return cartao;
    }

    private static void marcarVisiveis( java.util.List<javax.swing.JCheckBox> caixas, boolean marcar )
    {
        for ( javax.swing.JCheckBox ck : caixas )
        {
            if ( ck.isVisible() && ck.isEnabled() )
            {
                ck.setSelected( marcar );
            }
        }
    }

    /** Mostra só as caixas cujo nome contém o texto; os cartões sem nenhuma escondem-se. */
    @SuppressWarnings( "unchecked" )
    private void filtrarPermissoes( String texto )
    {
        String t = texto == null ? "" : java.text.Normalizer.normalize( texto.trim().toLowerCase(), java.text.Normalizer.Form.NFD )
                .replaceAll( "\\p{M}", "" );
        for ( Object[] par : cartoesPermissoes )
        {
            int visiveis = 0;
            for ( javax.swing.JCheckBox ck : ( java.util.List<javax.swing.JCheckBox> ) par[ 1 ] )
            {
                if ( ck == jcbActivarDesconto )
                {
                    continue; // escondida pelo código
                }
                String nome = java.text.Normalizer.normalize( ck.getText().toLowerCase(), java.text.Normalizer.Form.NFD )
                        .replaceAll( "\\p{M}", "" );
                boolean ok = t.isEmpty() || nome.contains( t );
                ck.setVisible( ok );
                if ( ok )
                {
                    visiveis++;
                }
            }
            ( ( java.awt.Component ) par[ 0 ] ).setVisible( visiveis > 0 );
        }
        jPanel7.revalidate();
        jPanel7.repaint();
    }

    // =====================================================================
    // PERMISSÕES DINÂMICAS (formulários novos, sem desenhar caixas à mão)
    // =====================================================================
    private final java.util.List<javax.swing.JCheckBox> caixasDinamicas = new java.util.ArrayList<>();
    private final java.util.Map<String, java.util.List<javax.swing.JCheckBox>> gruposDinamicos = new java.util.LinkedHashMap<>();

    /**
     * Lê o catálogo (util.permissoes.RegistoPermissoes) e cria uma caixa por
     * formulário novo. As que já têm caixa própria neste ecrã ficam de fora.
     */
    private void carregarPermissoesDinamicas()
    {
        try
        {
            java.util.Set<String> existentes = new java.util.HashSet<>();
            existentes.add( "Venda" );
            for ( javax.swing.JPanel painel : new javax.swing.JPanel[]
            {
                jPanel1, jPanel2, jPanel3, jPanel4, jPanel5, jPanel9
            } )
            {
                for ( java.awt.Component c : painel.getComponents() )
                {
                    if ( c instanceof javax.swing.JCheckBox )
                    {
                        existentes.add( ( ( javax.swing.JCheckBox ) c ).getText().trim() );
                    }
                }
            }
            for ( util.permissoes.RegistoPermissoes.Entrada e
                    : util.permissoes.RegistoPermissoes.listar( DVML.MODULO_GESTAO_COMERCIAL ) )
            {
                if ( existentes.contains( e.descricao.trim() ) )
                {
                    continue;
                }
                javax.swing.JCheckBox ck = new javax.swing.JCheckBox( e.descricao );
                ck.setToolTipText( "Formulário novo (menu " + e.grupo + "), registado automaticamente" );
                caixasDinamicas.add( ck );
                gruposDinamicos.computeIfAbsent( e.grupo, k -> new java.util.ArrayList<>() ).add( ck );
            }
        }
        catch ( RuntimeException e )
        {
            e.printStackTrace();
        }
    }

    public int getIdUsuario()
    {
        return usuarioDao.getUsuarioByNome1( cmbUsuario.getSelectedItem().toString() );
    }

    public void procedimento_salvar()
    {

        Vector<String> vector = getItemSelecionado();
        TbItemPermissao itemPermissao;
        int codigo_usuario = getIdUsuario();
        long codigo_permissao = 0;
        boolean salvou = true;

        if ( itemPermissaoDao.deletar_items( codigo_usuario, "1" ) )
        {

            for ( int i = 0; i < vector.size(); i++ )
            {

                codigo_permissao = permissaoDao.getIdByDescricao( vector.get( i ) );

                try
                {
                    System.out.println( "Codigo: " + codigo_permissao );
                    System.out.println( "Designação: " + vector.get( i ) );
                    itemPermissao = new TbItemPermissao();
                    itemPermissao.setIdPermissao( permissaoDao.findTbPermissao( codigo_permissao ) );
                    itemPermissao.setIdUsuario( usuarioDao.findTbUsuario( getIdUsuario() ) );
                    itemPermissao.setStatus( "true" );
                    itemPermissao.setModulo( "1" );

                    itemPermissaoDao.create( itemPermissao );

                }
                catch ( Exception e )
                {
                    e.printStackTrace();
                    salvou = false;
                    util.ui.Mensagem.showMessageDialog( null, "Falha ao dar algumas permissões ao utilizador!...", "ERROR", JOptionPane.ERROR_MESSAGE );
                    break;
                }

            }

            if ( salvou )
            {
                util.ui.Mensagem.showMessageDialog( null, "Operação efectuada com sucesso!..." );
            }

        }
        else
        {
            util.ui.Mensagem.showMessageDialog( null, "Falha ao dar permissão no usuário", "ERRO", JOptionPane.ERROR_MESSAGE );
        }

    }

    public Vector getItemSelecionado()
    {

        Vector vector = new Vector();

        //FICHEIRO    
        if ( jcbVenda.isSelected() )
        {
            vector.add( "Venda" );
        }
        
        if ( jcbProcessarRecibos.isSelected() )
        {
            vector.add( jcbProcessarRecibos.getText() );
        }
        if ( jcbNotasCreditoDebito.isSelected() )
        {
            vector.add( jcbNotasCreditoDebito.getText() );
        }
        if ( jcbGerarSaftVendas.isSelected() )
        {
            vector.add(jcbGerarSaftVendas.getText() );
        }
        
        if ( jcbGerarSaftCompras.isSelected() )
        {
            vector.add(jcbGerarSaftCompras.getText() );
        }
        
        if ( jcbEntradas.isSelected() )
        {
            vector.add(jcbEntradas.getText() );
        }

        //LISTAGENS    
        if ( jcbListagensUsuarios.isSelected() )
        {
            vector.add( jcbListagensUsuarios.getText() );
        }

        if ( jcbRelatorioFornecedor.isSelected() )
        {
            vector.add( jcbRelatorioFornecedor.getText() );
        }

        if ( jcbIventario.isSelected() )
        {
            vector.add( jcbIventario.getText() );
        }

        if ( jcbEntradas.isSelected() )
        {
            vector.add(jcbEntradas.getText() );
        }

        if ( jcbRelatorioVendasIntervaloDatas.isSelected() )
        {
            vector.add( jcbRelatorioVendasIntervaloDatas.getText() );
        }

        if ( jcbRelatorioVendasTempoReal.isSelected() )
        {
            vector.add( jcbRelatorioVendasTempoReal.getText() );
        }

        if ( jcbListarVendasPorUsuario.isSelected() )
        {
            vector.add( jcbListarVendasPorUsuario.getText() );
        }

        if ( jcbRelatorioEntradas.isSelected())
        {
            vector.add( jcbRelatorioEntradas.getText() );
        }

        if ( jcbRelatorioQuantidadeProdutosVendidos.isSelected() )
        {
            vector.add( jcbRelatorioQuantidadeProdutosVendidos.getText() );
        }

        if ( jcbListagensTodosProdutos.isSelected() )
        {
            vector.add( jcbListagensTodosProdutos.getText() );
        }

        if ( jcbListagensDeTodosProdutosComDesconto.isSelected() )
        {
            vector.add( jcbListagensDeTodosProdutosComDesconto.getText() );
        }

        if ( jcbCompraPorFazer.isSelected() )
        {
            vector.add( jcbCompraPorFazer.getText() );
        }

        if ( jcbVendasDetalhadasClientes.isSelected() )
        {
            vector.add( jcbVendasDetalhadasClientes.getText() );
        }

        if ( jcbVendasDetalhadasUsuarios.isSelected() )
        {
            vector.add( jcbVendasDetalhadasUsuarios.getText() );
        }
        //

        if ( jcbRelatorioVendaFormaPagamento.isSelected() )
        {
            vector.add( jcbRelatorioVendaFormaPagamento.getText() );
        }

        if ( jcbRelatorioTodosServicos.isSelected() )
        {
            vector.add( jcbRelatorioTodosServicos.getText() );
        }

        if ( jcbRelatorioNotasCredito.isSelected() )
        {
            vector.add( jcbRelatorioNotasCredito.getText() );
        }
        if ( jcbRelatorioAcertoStock.isSelected() )
        {
            vector.add( jcbRelatorioAcertoStock.getText() );
        }

        if ( jcbHistoricoBonusEmpresa.isSelected() )
        {
            vector.add( jcbHistoricoBonusEmpresa.getText() );
        }

        if ( jcbRelatorioComprasFornecedores.isSelected() )
        {
            vector.add( jcbRelatorioComprasFornecedores.getText() );
        }

        if ( jcbReemprimirCompra.isSelected() )
        {
            vector.add( jcbReemprimirCompra.getText() );
        }
        if ( jcbRelatorioVendasPorClienteData.isSelected() )
        {
            vector.add( jcbRelatorioVendasPorClienteData.getText() );
        }
        if ( jcbNotasCreditoCompra.isSelected() )
        {
            vector.add( jcbNotasCreditoCompra.getText() );
        }
        if ( jcbRelatorioQTDComprados.isSelected() )
        {
            vector.add( jcbRelatorioQTDComprados.getText() );
        }
        if ( jcbReactivarProdutos.isSelected() )
        {
            vector.add( jcbReactivarProdutos.getText() );
        }
        if ( jcbRelatorioTransferencia.isSelected() )
        {
            vector.add( jcbRelatorioTransferencia.getText() );
        }

//            if(jcbDescontoFinanceiro.isSelected())
//                vector.add(jcbDescontoFinanceiro.getText());
        if ( jcbActivarDesconto.isSelected() )
        {
            vector.add( "Activar Desconto" );
        }

        //SISTEMA   
        if ( jcbCadastrarUsuario.isSelected() )
        {
            vector.add( "Cadastrar Usuario" );
        }
        if ( jcbAcertoStock.isSelected() )
        {
            vector.add( jcbAcertoStock.getText() );
        }
        if ( jcbCadastroDeArmazem.isSelected() )
        {
            vector.add( jcbCadastroDeArmazem.getText() );
        }
        if ( jcbProduto.isSelected() )
        {
            vector.add( "Produto" );
        }

        if ( jcbFornencedor.isSelected() )
        {
            vector.add( "Fornecedor" );
        }
        if ( jcbTurno.isSelected() )
        {
            vector.add( "Categoria" );
        }
        if ( jcbReemprimirFactura.isSelected() )
        {
            vector.add( "Reemprimir Factura" );
        }
//            if(jcbPagamentoCredito.isSelected())
//                vector.add("Pagamento Credito");
//            if(jcbEntradaProdutos.isSelected())
//                vector.add("Entrada dos Produto");
        if ( jcbPermissao.isSelected() )
        {
            vector.add( "Permissao" );
        }
        if ( jcbPercentagemDesconto.isSelected() )
        {
            vector.add( "Percentagem de Desconto" );
        }
        if ( jcbDadosEmpresa.isSelected() )
        {
            vector.add( "Dados da Empresa" );
        }

        if ( jcbCadastroCliente.isSelected() )
        {
            vector.add( jcbCadastroCliente.getText() );
        }

        if ( jcbVasilhame.isSelected() )
        {
            vector.add( "Vasilhame" );
        }

        if ( jcbPrecosPorPercentagem.isSelected() )
        {
            vector.add( jcbPrecosPorPercentagem.getText() );
        }

        if ( jcbImprimirPrecos.isSelected() )
        {
            vector.add( jcbImprimirPrecos.getText() );
        }
//
//            if(jcbPromocao.isSelected())
//                vector.add(jcbPromocao.getText());
//            
        if ( jcbTurno.isSelected() )
        {
            vector.add( jcbTurno.getText() );
        }
        if ( jcbTransferenciaArmazens.isSelected() )
        {
            vector.add( jcbTransferenciaArmazens.getText() );
        }
        if ( jcbRelatorioMensal.isSelected() )
        {
            vector.add( jcbRelatorioMensal.getText() );
        }

        //Logistica
//        if ( jcbSolicitacaoCompras.isSelected() )
//        {
//            vector.add( jcbSolicitacaoCompras.getText() );
//        }
//
//        if ( jcbAutorizacaoCompras.isSelected() )
//        {
//            vector.add( jcbAutorizacaoCompras.getText() );
//        }

        if ( jcbEncomendas.isSelected() )
        {
            vector.add( jcbEncomendas.getText() );
        }

        if ( jcbCompras.isSelected() )
        {
            vector.add( jcbCompras.getText() );
        }

        //Tabelas
//        if ( jcbFamilia.isSelected() )
//        {
//            vector.add( jcbFamilia.getText() );
//        }

        if ( jcbSubFamilia.isSelected() )
        {
            vector.add( jcbSubFamilia.getText() );
        }

        if ( jcbMarca.isSelected() )
        {
            vector.add( jcbMarca.getText() );
        }

        if ( jcbModelo.isSelected() )
        {
            vector.add( jcbModelo.getText() );
        }

        if ( jcbGrupo.isSelected() )
        {
            vector.add( jcbGrupo.getText() );
        }
        if ( jcbUnidades.isSelected() )
        {
            vector.add( jcbUnidades.getText() );
        }
        if ( jcbQuebras.isSelected() )
        {
            vector.add(jcbQuebras.getText() );
        }
        if ( jcbSaidasProdutos.isSelected() )
        {
            vector.add( jcbSaidasProdutos.getText() );
        }
        if ( jcbGestaoMesas.isSelected() )
        {
            vector.add( jcbGestaoMesas.getText() );
        }
        if ( jcbReimprimirSaidasProdutos.isSelected() )
        {
            vector.add( jcbReimprimirSaidasProdutos.getText() );
        }
        if ( jcbRelatoriosSaidasProdutosDatas.isSelected() )
        {
            vector.add( jcbRelatoriosSaidasProdutosDatas.getText() );
        }
        if ( jcbCancelamentoEntradas.isSelected() )
        {
            vector.add( jcbCancelamentoEntradas.getText() );
        }
        if ( jcbMapaExistencia.isSelected() )
        {
            vector.add( jcbMapaExistencia.getText() );
        }
        if ( jcbAnulamentosSaidasProdutos.isSelected() )
        {
            vector.add( jcbAnulamentosSaidasProdutos.getText() );
        }
        if ( jcbGavetasPrateleiras.isSelected() )
        {
            vector.add( jcbGavetasPrateleiras.getText() );
        }
        if ( jcbTransferenciaArmazens.isSelected() )
        {
            vector.add( jcbTransferenciaArmazens.getText() );
        }
        if ( jcbFrontOffice.isSelected() )
        {
            vector.add( jcbFrontOffice.getText() );
        }
        if ( jcbNotaLevantamento.isSelected() )
        {
            vector.add( jcbNotaLevantamento.getText() );
        }
        if ( jcbReemprimirNota.isSelected() )
        {
            vector.add( jcbReemprimirNota.getText() );
        }
        if ( jcbListarClientes.isSelected() )
        {
            vector.add( jcbListarClientes.getText() );
        }
        if ( jcbConfiguracaoSistema.isSelected() )
        {
            vector.add( jcbConfiguracaoSistema.getText() );
        }
        if ( jcbAberturaCaixa.isSelected() )
        {
            vector.add( jcbAberturaCaixa.getText() );
        }
        if ( jMenuItemRelatorioQtdDetalhado.isSelected() )
        {
            vector.add( jMenuItemRelatorioQtdDetalhado.getText() );
        }
        if ( jcbFechoCaixa.isSelected() )
        {
            vector.add( jcbFechoCaixa.getText() );
        }
        if ( jcbConsultas.isSelected() )
        {
            vector.add( jcbConsultas.getText() );
        }
        if ( jcbConsultas1.isSelected() )
        {
            vector.add( jcbConsultas1.getText() );
        }
        if ( jcbPedidosCancelados.isSelected() )
        {
            vector.add( jcbPedidosCancelados.getText() );
        }
        
        
        if ( jcbGuiaTransporte.isSelected() )
        {
            vector.add( jcbGuiaTransporte.getText() );
        }
        if ( jcbAlteracaoGuiaTransporte.isSelected() )
        {
            vector.add( jcbAlteracaoGuiaTransporte.getText() );
        }
        if ( jcbAnulamentoEntradasProdutos.isSelected() )
        {
            vector.add( jcbAnulamentoEntradasProdutos.getText() );
        }
        if ( jcbConverterGuiaTransporteDocumento.isSelected() )
        {
            vector.add( jcbConverterGuiaTransporteDocumento.getText() );
        }
        if ( jcbRelatorioMensalClientesVips.isSelected() )
        {
            vector.add( jcbRelatorioMensalClientesVips.getText() );
        }
        if ( jcbCardex.isSelected() )
        {
            vector.add( jcbCardex.getText() );
        }
        if ( jcbAcertoStockMassa.isSelected() )
        {
            vector.add( jcbAcertoStockMassa.getText() );
        }
        if ( jcbActualizacaoPrecos.isSelected() )
        {
            vector.add( jcbActualizacaoPrecos.getText() );
        }

        // formulários novos (catálogo automático)
        for ( javax.swing.JCheckBox ck : caixasDinamicas )
        {
            if ( ck.isSelected() && !vector.contains( ck.getText() ) )
            {
                vector.add( ck.getText() );
            }
        }
        for ( javax.swing.JCheckBox cb : outrasOpcoes.values() )
        {
            if ( cb.isSelected() && !vector.contains( cb.getText() ) )
            {
                vector.add( cb.getText() );
            }
        }

        return vector;
    }

    public void status_item( boolean status )
    {
        for ( javax.swing.JCheckBox ck : caixasDinamicas )
        {
            ck.setSelected( status );
        }

        for ( javax.swing.JCheckBox cb : outrasOpcoes.values() )
        {
            cb.setSelected( status );
        }

        //FICHEIRO
        jcbVenda.setSelected( status );
        jcbProcessarRecibos.setSelected( status );
        jcbNotasCreditoDebito.setSelected( status );
        jcbGerarSaftVendas.setSelected( status );
        jcbGerarSaftCompras.setSelected( status );
        jcbActivarDesconto.setSelected( status );
        jcbReactivarProdutos.setSelected( status );

        //LISTAGENS
        jcbListagensUsuarios.setSelected( status );
        jcbRelatorioFornecedor.setSelected( status );
        jcbIventario.setSelected( status );
        jcbEntradas.setSelected( status );
        jcbRelatorioVendasIntervaloDatas.setSelected( status );
        jcbListarVendasPorUsuario.setSelected( status );
        jcbRelatorioVendasTempoReal.setSelected( status );
        jcbRelatorioEntradas.setSelected(status );
        jcbCancelamentoEntradas.setSelected(status );
//                jcbRegistroEntradaStock.setSelected(status);
        jcbRelatorioQuantidadeProdutosVendidos.setSelected( status );
        jcbListagensTodosProdutos.setSelected( status );
        jcbListagensDeTodosProdutosComDesconto.setSelected( status );
        jcbCompraPorFazer.setSelected( status );
        jcbVendasDetalhadasClientes.setSelected( status );
        jcbVendasDetalhadasUsuarios.setSelected( status );
        jcbRelatorioVendaFormaPagamento.setSelected( status );
        jcbRelatorioTodosServicos.setSelected( status );
        jcbRelatorioNotasCredito.setSelected( status );
        jcbRelatorioAcertoStock.setSelected( status );
        jcbHistoricoBonusEmpresa.setSelected( status );
        jcbRelatorioComprasFornecedores.setSelected( status );
        jcbReemprimirCompra.setSelected( status );
        jcbRelatorioVendasPorClienteData.setSelected( status );
        jcbRelatorioQTDComprados.setSelected( status );

        //SISTEMA
        jcbCadastrarUsuario.setSelected( status );
        jcbAcertoStock.setSelected( status );
        jcbCadastroDeArmazem.setSelected( status );
        jcbProduto.setSelected( status );
        jcbFornencedor.setSelected( status );
        jcbTurno.setSelected( status );
        jcbFornencedor.setSelected( status );
        jcbReemprimirFactura.setSelected( status );
        jcbTransferenciaArmazens.setSelected( status );
        //jcbPagamentoCredito.setSelected(status);
//                jcbEntradaProdutos.setSelected(status);
        jcbPermissao.setSelected( status );
        jcbPercentagemDesconto.setSelected( status );
        jcbDadosEmpresa.setSelected( status );
        jcbCadastroCliente.setSelected( status );
        jcbVasilhame.setSelected( status );
        jcbImprimirPrecos.setSelected( status );
        jcbPrecosPorPercentagem.setSelected( status );
        jcbNotasCreditoCompra.setSelected( status );
//                jcbPromocao.setSelected(status);

        //LOGISTICA
//        jcbSolicitacaoCompras.setSelected( status );
//        jcbAutorizacaoCompras.setSelected( status );
        jcbEncomendas.setSelected( status );
        jcbCompras.setSelected( status );

        //TABELAS
//        jcbFamilia.setSelected( status );
        jcbSubFamilia.setSelected( status );
        jcbMarca.setSelected( status );
        jcbModelo.setSelected( status );
        jcbGrupo.setSelected( status );
        jcbRelatorioMensal.setSelected( status );

        //OUTROS
        jcbUnidades.setSelected( status );
        jcbQuebras.setSelected( status );
        jcbSaidasProdutos.setSelected( status );
        jcbGestaoMesas.setSelected( status );
        jcbReimprimirSaidasProdutos.setSelected( status );
        jcbRelatoriosSaidasProdutosDatas.setSelected( status );
        jcbMapaExistencia.setSelected( status );
        jcbAnulamentosSaidasProdutos.setSelected( status );
        jcbGavetasPrateleiras.setSelected( status );
        jcbNotaLevantamento.setSelected( status );
        jcbFrontOffice.setSelected( status );
        jcbTransferenciaArmazens.setSelected( status );
        jcbReemprimirNota.setSelected( status );
        jcbListarClientes.setSelected( status );
        jcbConfiguracaoSistema.setSelected( status );
        jcbAberturaCaixa.setSelected( status );
        jcbFechoCaixa.setSelected( status );
        jMenuItemRelatorioQtdDetalhado.setSelected( status );
        jcbRelatorioTransferencia.setSelected( status );
        jcbConsultas.setSelected( status );
        jcbConsultas1.setSelected( status );
        jcbPedidosCancelados.setSelected( status );
        jcbGuiaTransporte.setSelected( status );
        jcbAlteracaoGuiaTransporte.setSelected( status );
        jcbAnulamentoEntradasProdutos.setSelected( status );
        jcbConverterGuiaTransporteDocumento.setSelected( status );
        jcbRelatorioMensalClientesVips.setSelected( status );
        jcbCardex.setSelected( status );
        jcbAcertoStockMassa.setSelected( status );
        jcbActualizacaoPrecos.setSelected( status );

    }

    public void setStatusUsuario( Vector<TbItemPermissao> vector )
    {

        ItemPermissaoModelo itemPermissaoModelo = new ItemPermissaoModelo();
        String permissao = "";

        //limpa
        status_item( false );
        marcarOutrasOpcoes( vector );

        // formulários novos (catálogo automático)
        if ( vector != null )
        {
            java.util.Set<String> tem = new java.util.HashSet<>();
            for ( TbItemPermissao item : vector )
            {
                if ( item != null && item.getIdPermissao() != null )
                {
                    tem.add( item.getIdPermissao().getDescricao() );
                }
            }
            for ( javax.swing.JCheckBox ck : caixasDinamicas )
            {
                ck.setSelected( tem.contains( ck.getText() ) );
            }
        }

        for ( int i = 0; i < vector.size(); i++ )
        {

            permissao = vector.get( i ).getIdPermissao().getDescricao();

            System.out.println( "PERMISSAO -- > " + permissao );
            //FICHEIRO
            if ( permissao.equals( "Venda" ) )
            {
                jcbVenda.setSelected( true );
            }
            else if ( permissao.equals( jcbProcessarRecibos.getText() ) )
            {
                jcbProcessarRecibos.setSelected( true );
            }
            else if ( permissao.equals( jcbNotasCreditoDebito.getText() ) )
            {
                jcbNotasCreditoDebito.setSelected( true );
            }
            else if ( permissao.equals(jcbGerarSaftCompras.getText() ) )
            {
                jcbGerarSaftCompras.setSelected( true );
            }
            
            else if ( permissao.equals(jcbGerarSaftVendas.getText() ) )
            {
                jcbGerarSaftVendas.setSelected( true );
            }
            else if ( permissao.equals( "Activar Desconto" ) )
            {
                jcbActivarDesconto.setSelected( true );
            }

            //LISTAGENS
            else if ( permissao.equals( jcbListagensUsuarios.getText() ) )
            {
                jcbListagensUsuarios.setSelected( true );
            }
            else if ( permissao.equals( jcbRelatorioFornecedor.getText() ) )
            {
                jcbRelatorioFornecedor.setSelected( true );
            }
            else if ( permissao.equals( jcbIventario.getText() ) )
            {
                jcbIventario.setSelected( true );
            }
            else if ( permissao.equals(jcbEntradas.getText() ) )
            {
                jcbEntradas.setSelected( true );
            }
            else if ( permissao.equals( jcbRelatorioVendasIntervaloDatas.getText() ) )
            {
                jcbRelatorioVendasIntervaloDatas.setSelected( true );
            }
            else if ( permissao.equals( jcbRelatorioVendasTempoReal.getText() ) )
            {
                jcbRelatorioVendasTempoReal.setSelected( true );
            }
            else if ( permissao.equals( jcbListarVendasPorUsuario.getText() ) )
            {
                jcbListarVendasPorUsuario.setSelected( true );
            }
            else if ( permissao.equals( jcbRelatorioEntradas.getText( )) )
            {
                jcbRelatorioEntradas.setSelected( true );
            }
            else if ( permissao.equals( jcbCancelamentoEntradas.getText( )) )
            {
                jcbCancelamentoEntradas.setSelected( true );
            }
            
            else if ( permissao.equals( jcbRelatorioQuantidadeProdutosVendidos.getText() ) )
            {
                jcbRelatorioQuantidadeProdutosVendidos.setSelected( true );
            }
            else if ( permissao.equals( jcbListagensTodosProdutos.getText() ) )
            {
                jcbListagensTodosProdutos.setSelected( true );
            }
            else if ( permissao.equals( jcbReactivarProdutos.getText() ) )
            {
                jcbReactivarProdutos.setSelected( true );
            }
            else if ( permissao.equals( jcbListagensDeTodosProdutosComDesconto.getText() ) )
            {
                jcbListagensDeTodosProdutosComDesconto.setSelected( true );
            }
            else if ( permissao.equals( jcbCompraPorFazer.getText() ) )
            {
                jcbCompraPorFazer.setSelected( true );
            }
            else if ( permissao.equals( jcbVendasDetalhadasClientes.getText() ) )
            {
                jcbVendasDetalhadasClientes.setSelected( true );
            }
            else if ( permissao.equals( jcbVendasDetalhadasUsuarios.getText() ) )
            {
                jcbVendasDetalhadasUsuarios.setSelected( true );
            }
            else if ( permissao.equals( jcbRelatorioVendasPorClienteData.getText() ) )
            {
                jcbRelatorioVendasPorClienteData.setSelected( true );
            }
            else if ( permissao.equals( jcbRelatorioQTDComprados.getText() ) )
            {
                jcbRelatorioQTDComprados.setSelected( true );
            }

            else if ( permissao.equals( jcbRelatorioVendaFormaPagamento.getText() ) )
            {
                jcbRelatorioVendaFormaPagamento.setSelected( true );
            }
            else if ( permissao.equals( jcbRelatorioTodosServicos.getText() ) )
            {
                jcbRelatorioTodosServicos.setSelected( true );
            }
            else if ( permissao.equals( jcbRelatorioNotasCredito.getText() ) )
            {
                jcbRelatorioNotasCredito.setSelected( true );
            }
            else if ( permissao.equals( jcbRelatorioAcertoStock.getText() ) )
            {
                jcbRelatorioAcertoStock.setSelected( true );
            }
            else if ( permissao.equals( jcbHistoricoBonusEmpresa.getText() ) )
            {
                jcbHistoricoBonusEmpresa.setSelected( true );
            }
            else if ( permissao.equals( jcbRelatorioComprasFornecedores.getText() ) )
            {
                jcbRelatorioComprasFornecedores.setSelected( true );
            }
            else if ( permissao.equals( jcbReemprimirCompra.getText() ) )
            {
                jcbReemprimirCompra.setSelected( true );
            }
            else if ( permissao.equals( jcbNotasCreditoCompra.getText() ) )
            {
                jcbNotasCreditoCompra.setSelected( true );
            }

            //SISTEMA
            else if ( permissao.equals( "Cadastrar Usuario" ) )
            {
                jcbCadastrarUsuario.setSelected( true );
            }
            else if ( permissao.equals( jcbCadastroDeArmazem.getText() ) )
            {
                jcbCadastroDeArmazem.setSelected( true );
            }
            else if ( permissao.equals( jcbAcertoStock.getText() ) )
            {
                jcbAcertoStock.setSelected( true );
            }

            else if ( permissao.equals( "Produto" ) )
            {
                jcbProduto.setSelected( true );
            }
            else if ( permissao.equals( "Fornecedor" ) )
            {
                jcbFornencedor.setSelected( true );
            }
            else if ( permissao.equals( "Gestao de Turno" ) )
            {
                jcbTurno.setSelected( true );
            }
            else if ( permissao.equals( "Reemprimir Factura" ) )
            {
                jcbReemprimirFactura.setSelected( true );
            }
//                else if(permissao.equals("Entrada dos Produto"))
//                        jcbEntradaProdutos.setSelected(true);
            else if ( permissao.equals( "Permissao" ) )
            {
                jcbPermissao.setSelected( true );
            }
            else if ( permissao.equals( "Percentagem de Desconto" ) )
            {
                jcbPercentagemDesconto.setSelected( true );
            }
            else if ( permissao.equals( "Dados da Empresa" ) )
            {
                jcbDadosEmpresa.setSelected( true );
            }

            else if ( permissao.equals( jcbCadastroCliente.getText() ) )
            {
                jcbCadastroCliente.setSelected( true );
            }

            else if ( permissao.equals( "Vasilhame" ) )
            {
                jcbVasilhame.setSelected( true );
            }

            else if ( permissao.equals( jcbImprimirPrecos.getText() ) )
            {
                jcbImprimirPrecos.setSelected( true );
            }

            else if ( permissao.equals( jcbPrecosPorPercentagem.getText() ) )
            {
                jcbPrecosPorPercentagem.setSelected( true );
            }
            else if ( permissao.equals( jcbTransferenciaArmazens.getText() ) )
            {
                jcbTransferenciaArmazens.setSelected( true );
            }
            else if ( permissao.equals( jcbConsultas.getText() ) )
            {
                jcbConsultas.setSelected( true );
            }
            else if ( permissao.equals( jcbRelatorioMensal.getText() ) )
            {
                jcbRelatorioMensal.setSelected( true );
            }

            else if ( permissao.equals( jcbEncomendas.getText() ) )
            {
                jcbEncomendas.setSelected( true );
            }

            else if ( permissao.equals( jcbCompras.getText() ) )
            {
                jcbCompras.setSelected( true );
            }

            else if ( permissao.equals( jcbSubFamilia.getText() ) )
            {
                jcbSubFamilia.setSelected( true );
            }

            else if ( permissao.equals( jcbMarca.getText() ) )
            {
                jcbMarca.setSelected( true );
            }

            else if ( permissao.equals( jcbModelo.getText() ) )
            {
                jcbModelo.setSelected( true );
            }

            else if ( permissao.equals( jcbGrupo.getText() ) )
            {
                jcbGrupo.setSelected( true );
            }

            else if ( permissao.equals( jcbUnidades.getText() ) )
            {
                jcbUnidades.setSelected( true );
            }

            else if ( permissao.equals(jcbQuebras.getText() ) )
            {
                jcbQuebras.setSelected( true );
            }

            else if ( permissao.equals( jcbSaidasProdutos.getText() ) )
            {
                jcbSaidasProdutos.setSelected( true );
            }

            else if ( permissao.equals( jcbGestaoMesas.getText() ) )
            {
                jcbGestaoMesas.setSelected( true );
            }

            else if ( permissao.equals( jcbReimprimirSaidasProdutos.getText() ) )
            {
                jcbReimprimirSaidasProdutos.setSelected( true );
            }

            else if ( permissao.equals( jcbRelatoriosSaidasProdutosDatas.getText() ) )
            {
                jcbRelatoriosSaidasProdutosDatas.setSelected( true );
            }

            else if ( permissao.equals( jcbMapaExistencia.getText() ) )
            {
                jcbMapaExistencia.setSelected( true );
            }

            else if ( permissao.equals( jcbAnulamentosSaidasProdutos.getText() ) )
            {
                jcbAnulamentosSaidasProdutos.setSelected( true );
            }

            else if ( permissao.equals( jcbGavetasPrateleiras.getText() ) )
            {
                jcbGavetasPrateleiras.setSelected( true );
            }
            else if ( permissao.equals( jcbFrontOffice.getText() ) )
            {
                jcbFrontOffice.setSelected( true );
            }
            else if ( permissao.equals( jcbNotaLevantamento.getText() ) )
            {
                jcbNotaLevantamento.setSelected( true );
            }
            else if ( permissao.equals( jcbListarClientes.getText() ) )
            {
                jcbListarClientes.setSelected( true );
            }
            else if ( permissao.equals( jcbReemprimirNota.getText() ) )
            {
                jcbReemprimirNota.setSelected( true );
            }
            else if ( permissao.equals( jcbConfiguracaoSistema.getText() ) )
            {
                jcbConfiguracaoSistema.setSelected( true );
            }
            else if ( permissao.equals( jcbAberturaCaixa.getText() ) )
            {
                jcbAberturaCaixa.setSelected( true );
            }
            else if ( permissao.equals( jMenuItemRelatorioQtdDetalhado.getText() ) )
            {
                jMenuItemRelatorioQtdDetalhado.setSelected( true );
            }
            else if ( permissao.equals( jcbFechoCaixa.getText() ) )
            {
                jcbFechoCaixa.setSelected( true );
            }
            else if ( permissao.equals( jcbRelatorioTransferencia.getText() ) )
            {
                jcbRelatorioTransferencia.setSelected( true );
            }
            
            else if ( permissao.equals( jcbConsultas1.getText() ) )
            {
                jcbConsultas1.setSelected( true );
            }
            else if ( permissao.equals( jcbPedidosCancelados.getText() ) )
            {
                jcbPedidosCancelados.setSelected( true );
            }

            else if ( permissao.equals( jcbGuiaTransporte.getText() ) )
            {
                jcbGuiaTransporte.setSelected( true );
            }
            else if ( permissao.equals( jcbAlteracaoGuiaTransporte.getText() ) )
            {
                jcbAlteracaoGuiaTransporte.setSelected( true );
            }
            else if ( permissao.equals( jcbAnulamentoEntradasProdutos.getText() ) )
            {
                jcbAnulamentoEntradasProdutos.setSelected( true );
            }
            else if ( permissao.equals( jcbConverterGuiaTransporteDocumento.getText() ) )
            {
                jcbConverterGuiaTransporteDocumento.setSelected( true );
            }
            else if ( permissao.equals( jcbRelatorioMensalClientesVips.getText() ) )
            {
                jcbRelatorioMensalClientesVips.setSelected( true );
            }
            else if ( permissao.equals( jcbCardex.getText() ) )
            {
                jcbCardex.setSelected( true );
            }
            else if ( permissao.equals( jcbAcertoStockMassa.getText() ) )
            {
                jcbAcertoStockMassa.setSelected( true );
            }
            else if ( permissao.equals( jcbActualizacaoPrecos.getText() ) )
            {
                jcbActualizacaoPrecos.setSelected( true );
            }

        }

    }

    private void adicionar_armazem_list_model()
    {
        List<TbArmazem> armazens = armazemDao.getArmazens1();
        list_model.clear();
        for ( int i = 0; i < armazens.size(); i++ )
        {
            list_model.addElement( armazens.get( i ).getDesignacao() );
        }
    }

    private void adicionar_accesso_armazem()
    {
        int idUsuario = getIdUsuario();
        List<AccessoArmazem> allAccessoByIdUSuario = accessoArmazemDao.getAllAccessoByIdUSuario( idUsuario );

        DefaultTableModel modelo = ( DefaultTableModel ) tabela_accesso.getModel();
        modelo.setRowCount( 0 );

        if ( !Objects.isNull( allAccessoByIdUSuario ) )
        {

            for ( AccessoArmazem accessoArmazem : allAccessoByIdUSuario )
            {
                modelo.addRow( new Object[]
                {
                    accessoArmazem.getPkAccessoArmazem(),
                    accessoArmazem.getFkArmazem().getDesignacao(),
                    accessoArmazem.getFkUsuario().getNome()
                } );
            }
        }

    }

    private TbArmazem getArmazem( String designacao )
    {
        return armazemDao.getArmazemByDescricao( designacao );
    }

    private void adicionar_accesso()
    {
        Object[] selectedValues = list_armazem.getSelectedValues();
        int idUsuario = getIdUsuario();
        boolean sucesso = true;
        if ( !Objects.isNull( selectedValues ) )
        {
            for ( Object selectedValue : selectedValues )
            {
                try
                {

                    boolean existe_accesso = accessoArmazemDao.existe_accesso( idUsuario, getArmazem( String.valueOf( selectedValue ) ).getCodigo() );

                    if ( !existe_accesso )
                    {
                        AccessoArmazem accessoArmazem = new AccessoArmazem();
                        accessoArmazem.setDataTime( new Date() );
                        accessoArmazem.setFkArmazem( getArmazem( String.valueOf( selectedValue ) ) );
                        accessoArmazem.setFkUsuario( usuarioDao.findTbUsuario( idUsuario ) );
                        accessoArmazemDao.create( accessoArmazem );
                    }

                }
                catch ( Exception e )
                {
                    sucesso = false;
                    e.printStackTrace();
                    System.err.println( "Falha ao registrar o accesso: " + e.getMessage() );
                }
            }
            if ( sucesso )
            {
                adicionar_accesso_armazem();
                util.ui.Mensagem.showMessageDialog( null, "Accesso atribuido com sucesso." );
            }

        }

    }

    private void setArmazem( String armazem )
    {
        if ( !armazem.equalsIgnoreCase( "Multi_armazem" ) )
        {
            jTabbedPane1.setEnabled( true );

        }
        else
        {
            jTabbedPane1.setEnabled( true );

        }
    }

    private void remover_accesso()
    {

        int opcao = util.ui.Mensagem.showConfirmDialog( null, "Deseja remanete remover o accesso neste armazem para este usuario?" );
        boolean sucesso = true;
        if ( opcao == JOptionPane.YES_OPTION )
        {

            int[] selectedRow = tabela_accesso.getSelectedRows();

            if ( selectedRow.length >= 0 )
            {

                for ( int i : selectedRow )
                {
                    DefaultTableModel modelo = ( DefaultTableModel ) tabela_accesso.getModel();
                    int id_linha = Integer.parseInt( modelo.getValueAt( i, 0 ).toString() );

                    try
                    {
                        accessoArmazemDao.destroy( id_linha );
                    }
                    catch ( Exception e )
                    {
                        e.printStackTrace();
                        accessoArmazemDao.getEntityManager().getTransaction().rollback();
                        sucesso = false;
                    }
                }

                if ( sucesso )
                {
                    adicionar_accesso_armazem();
                    util.ui.Mensagem.showMessageDialog( null, "Accesso removido com sucesso." );
                }

            }
            else
            {
                util.ui.Mensagem.showMessageDialog( null, "Seleccione o armazem para retirar o accesso." );
            }

        }

    }

}
