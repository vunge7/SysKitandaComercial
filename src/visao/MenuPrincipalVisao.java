/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package visao;

import comercial.controller.VendasController;
import dao.DadosInstituicaoDao;
import dao.ItemPermissaoDao;
import dao.ProdutoDao;
import dao.UsuarioDao;
import entity.TbItemPermissao;
import entity.TbProduto;
import entity.TbUsuario;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManagerFactory;
import javax.swing.JFrame;
import static kitanda.util.CfConstantes.YYYYMMDD_HHMMSS;
import lista.*;
import util.BDConexao;
import util.DVML;
import util.FrmLotesAExpirar;
import util.JPAEntityMannagerFactoryUtil;
import util.MetodosUtil;
import static util.MetodosUtil.rodarComandoWindows;
import util.OperacaoSistemaUtil;
import visao.venda.VendaModernaVisao;

/**
 *
 * @author Domingos Dala vunge
 *
 */
public class MenuPrincipalVisao extends javax.swing.JFrame {

    private EntityManagerFactory emf = JPAEntityMannagerFactoryUtil.em;
    private ItemPermissaoDao itemPermissaoDao = new ItemPermissaoDao(emf);
    private UsuarioDao usuarioDao = new UsuarioDao(emf);
    private DadosInstituicaoDao dadosInstituicaoDao = new DadosInstituicaoDao(emf);
    private int cod_utilizador;
    private int idEmpresa;
    private boolean administrador = false;
    private int id_armazem = 0;
    private BDConexao conexao;
    private OperacaoSistemaUtil osu = new OperacaoSistemaUtil();

    public MenuPrincipalVisao(int cod, int id_empresa, boolean administrador, BDConexao conexao) {

        this.conexao = conexao;
        initComponents();
        btnProdutosEspirados.setVisible(false);
        setLocationRelativeTo(null);
        jmFamilia.setVisible(false);
        jMenuItemRelatorioMensal.setVisible(false);
        jcbRelatorioMensalClientesVips.setVisible(false);
//        jMenuItem11.setVisible( false);

        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setResizable(true);

        //DESATIVR ENTRADAS
        //        jmEntradaProdutos.setVisible ( true );
        //DESATIVAR ITENS DO MENU
        //jmRelatorioVendasPorUsuarioData.setVisible ( false);
        //jmRelatorioVendasPorUsuarioData.setVisible ( false);
        setArmazem(dadosInstituicaoDao.findTbDadosInstituicao(1).getConfigArmazens());
        jmVendaDetalhadasClientes.setVisible(false);
        jmRelatorioVendasPorClienteData.setVisible(true);
//        jmAnulamentoEntradaProdutos.setVisible( false );
        jmListagensTodosProdutoComDesconto.setVisible(false);

        this.setExtendedState(this.getExtendedState() | MenuPrincipalVisao.MAXIMIZED_BOTH);

        cod_utilizador = cod;
        idEmpresa = id_empresa;
        this.administrador = administrador;

        jmSolicitacaoCompras.setVisible(false);
        jmAutorizacaoCompras.setVisible(false);
        jmEncomendas.setVisible(false);

        boas_vinda();
        busca_permissao();
        visao.espelho.EspelhoBDVisao.adicionarAoMenu(jMenu6, cod, conexao);
        // descontos em massa por quantidade, logo a seguir a "Percentagem de Desconto" (mesma permissão)
        comercial.descontos.DescontosQuantidadeVisao.adicionarAoMenu(jMenu3, jPercentagemDesconto, this, cod);
        // opções que antes ficavam sempre livres (Inventário, Consultas, Validade, SAFT de inventário...)
        util.PermissoesMenu.aplicar( cod, jMenuBar1 );
        permitirLogsAoAdministrador();
        mostrarNumeroDeprodutosExpirados();
        jMenuItemGestaoCreditos.setVisible(false);
        activar_opcoes();
        // aspecto do menu principal do SysKitandaHotel (marca Kitanda), sobre o initComponents
        util.ui.LayoutSeguro.aplicar(this, "Menu principal", this::montarLayoutWeb);
        comercial.caixa.MenuFechos.iniciarAgendadores();
    }

    // =====================================================================
    // LAYOUT WEB (igual ao menu principal do SysKitandaHotel): barra lateral
    // azul com as operações por grupos, saudação e cartões dos módulos.
    // Os itens de menu do initComponents continuam a existir com os seus
    // eventos e permissões: os botões da página só os "carregam" e seguem o
    // estado deles (activo/visível). Os atalhos de teclado mantêm-se.
    // =====================================================================
    private void montarLayoutWeb()
    {
        String nome = "", perfil = null;
        try
        {
            TbUsuario u = usuarioDao.findTbUsuario( this.cod_utilizador );
            nome = u.getNome();
            perfil = u.getIdTipoUsuario() == null ? null : u.getIdTipoUsuario().getDescricao();
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
        // nome, ícones e frase do negócio (Comercial, Ginásio, Centro Infantil, Prestação de Serviços...)
        util.ui.Tema.Negocio negocio = util.ui.Tema.actual();
        util.ui.MenuWeb.Simbolo[] simbolos = util.ui.Tema.simbolosModulos( negocio );
        util.ui.PaginaMenuWeb pagina = new util.ui.PaginaMenuWeb( util.ui.Tema.area(),
                util.ui.Tema.descricao( negocio ) + " · seleccione um módulo para começar.",
                new javax.swing.JLabel( nome ), perfil );

        // ---- relatórios novos (tabela no ecrã + iReport), no grupo "Relatórios e Mapas"
        javax.swing.JMenuItem jmVendasPorClienteNovo = new javax.swing.JMenuItem( "Vendas por cliente (tabela e mapa)" );
        jmVendasPorClienteNovo.addActionListener( e -> comercial.relatorios.VendasClientesVisao.abrir( this, BDConexao.getInstancia() ) );
        jmenuRelatorios.insert( jmVendasPorClienteNovo, 0 );
        if ( comercial.mensalidade.Mensalidades.activo() )
        {
            javax.swing.JMenuItem jmDevedores = new javax.swing.JMenuItem( "Controlo de devedores (mensalidades)" );
            jmDevedores.addActionListener( e -> comercial.mensalidade.DevedoresVisao.abrir( this, BDConexao.getInstancia() ) );
            jmenuRelatorios.insert( jmDevedores, 1 );
            javax.swing.JMenuItem jmMultas = new javax.swing.JMenuItem( "Relatório de multas (mensalidades)" );
            jmMultas.addActionListener( e -> comercial.mensalidade.MultasRelatorioVisao.abrir( this, BDConexao.getInstancia() ) );
            jmenuRelatorios.insert( jmMultas, 2 );
        }
        // os itens acabados de acrescentar também seguem as permissões
        util.PermissoesMenu.aplicar( cod_utilizador, jmenuRelatorios );

        // ---- lavandaria: o cartão "Gestão Comercial" abre este menu (e não o MenuPrincipalLavandariaVisao)
        final boolean lavandaria = negocio == util.ui.Tema.Negocio.LAVANDARIA;
        if ( lavandaria )
        {
            pagina.grupo( "Lavandaria" );
            pagina.item( botaoMenuLavandaria(), "Menu Lavandaria" );
        }

        // ---- barra lateral: um grupo por menu, com os itens (e submenus)
        java.util.Map<javax.swing.JMenu, String> grupos = new java.util.LinkedHashMap<>();
        grupos.put( jMenu1, "Operações" );
        grupos.put( jMenu5, "Logística" );
        grupos.put( jMenu3, "Sistema" );
        grupos.put( jMenu7, "Tabelas" );
        grupos.put( jmenuRelatorios, "Relatórios e Mapas" );
        grupos.put( jMenu6, "Configurações" );
        grupos.put( jMenu4, "Ajuda" );
        for ( java.util.Map.Entry<javax.swing.JMenu, String> g : grupos.entrySet() )
        {
            pagina.grupo( g.getValue() );
            adicionarItensLateral( pagina, g.getKey() );
        }
        // fechos de caixa e envio de relatórios por e-mail / WhatsApp (como na gestão hoteleira)
        comercial.caixa.MenuFechos.adicionarAPagina( pagina, this, cod_utilizador );
        // indicadores do negócio (vendas, gráfico, mais vendidos): só administradores
        if (util.ui.PainelNegocio.podeVer(cod_utilizador)) {
            pagina.painel(new util.ui.PainelNegocio(false, cod_utilizador));
        }

        // ---- cartões dos módulos principais
        if ( lavandaria )
        {
            pagina.cartao( botaoMenuLavandaria(), util.ui.MenuWeb.Simbolo.LAVANDARIA, "Menu Lavandaria",
                    "Recolha, entrega, serviços, relatórios e caixa" );
        }
        pagina.cartao( espelho( jmVenda ), lavandaria ? util.ui.MenuWeb.Simbolo.CARRINHO : simbolos[0], "Venda",
                "Facturação e ponto de venda" );
        pagina.cartao( espelho( jmFrontOffice ), util.ui.MenuWeb.Simbolo.TALHERES, "Front Office",
                "Mesas, pedidos e vendas ao balcão" );
        pagina.cartao( espelho( jmCompras ), util.ui.MenuWeb.Simbolo.PRANCHETA, "Compras",
                "Compras a fornecedores" );
        pagina.cartao( espelho( jMenuItemEntradasProdutos ), util.ui.MenuWeb.Simbolo.CHAVE, "Entrada de Produtos",
                "Entradas em stock" );
        pagina.cartao( espelho( jmSaidasProdutos ), util.ui.MenuWeb.Simbolo.PRANCHETA, "Saídas de Produtos",
                "Saídas e consumos de stock" );
        pagina.cartao( espelho( jmProduto ), simbolos[2], "Produtos",
                "Cadastro de produtos e serviços" );
        pagina.cartao( espelho( jmCadastroCliente ), simbolos[1], "Clientes",
                "Cadastro de clientes" );
        pagina.cartao( espelho( jmProcessarRecibo ), util.ui.MenuWeb.Simbolo.CARTEIRA, "Recibos",
                "Processar recibos de factura" );
        pagina.cartao( espelho( jMenuItem17 ), util.ui.MenuWeb.Simbolo.GRAFICO, "Inventário",
                "Existências por armazém" );
        // janela com todos os relatórios por secções (como no hotel): os mesmos itens e permissões do menu
        final javax.swing.JMenu menuFechos = comercial.caixa.MenuFechos.adicionarABarra( null, this, cod_utilizador );
        final String nomeUtilizador = nome, perfilUtilizador = perfil;
        javax.swing.JButton relatorios = new javax.swing.JButton( "Relatórios e Mapas" );
        relatorios.addActionListener( e -> util.ui.RelatoriosMapasVisao.abrir( nomeUtilizador, perfilUtilizador,
                jmenuRelatorios, menuFechos ) );
        relatorios.setEnabled( util.ui.RelatoriosMapasVisao.temAcesso( jmenuRelatorios, menuFechos ) );
        pagina.cartao( relatorios, simbolos[3], "Relatórios e Mapas",
                "Vendas, stock, compras, listas e documentos" );

        // ---- mensalidades (Ginásio, Centro Infantil, Prestação de Serviço): devedores e alertas de renovação
        if ( comercial.mensalidade.Mensalidades.activo() )
        {
            javax.swing.JButton devedores = new javax.swing.JButton( "Controlo de devedores" );
            devedores.addActionListener( e -> comercial.mensalidade.DevedoresVisao.abrir( this, BDConexao.getInstancia() ) );
            util.PermissoesMenu.exigir( devedores, cod_utilizador, util.PermissoesMenu.DEVEDORES );
            pagina.cartao( devedores, util.ui.MenuWeb.Simbolo.CARTEIRA, "Devedores",
                    "Mensalidades em atraso e a vencer" );
            pagina.grupo( "Mensalidades" );
            javax.swing.JButton itemDevedores = new javax.swing.JButton( "Controlo de devedores" );
            itemDevedores.addActionListener( e -> comercial.mensalidade.DevedoresVisao.abrir( this, BDConexao.getInstancia() ) );
            util.PermissoesMenu.exigir( itemDevedores, cod_utilizador, util.PermissoesMenu.DEVEDORES );
            pagina.item( itemDevedores, "Controlo de devedores" );
            javax.swing.JButton itemEstado = new javax.swing.JButton( "Estado dos clientes" );
            itemEstado.addActionListener( e -> comercial.mensalidade.EstadoClientesDialog.abrir( this, BDConexao.getInstancia() ) );
            util.PermissoesMenu.exigir( itemEstado, cod_utilizador, util.PermissoesMenu.ESTADO_CLIENTES );
            pagina.item( itemEstado, "Estado dos clientes (cartões)" );
            javax.swing.JButton itemInscricoes = new javax.swing.JButton( "Inscrições" );
            itemInscricoes.addActionListener( e -> comercial.mensalidade.InscricoesVisao.abrir( this, BDConexao.getInstancia() ) );
            util.PermissoesMenu.exigir( itemInscricoes, cod_utilizador, util.PermissoesMenu.INSCRICOES );
            pagina.item( itemInscricoes, "Desistências e reactivações" );
            javax.swing.JButton itemMultas = new javax.swing.JButton( "Multas" );
            itemMultas.addActionListener( e -> comercial.mensalidade.ConfigMultasVisao.abrir( this, BDConexao.getInstancia() ) );
            util.PermissoesMenu.exigir( itemMultas, cod_utilizador, util.PermissoesMenu.CONFIGURAR_MULTA );
            pagina.item( itemMultas, "Regras das multas" );
            javax.swing.JButton itemRelMultas = new javax.swing.JButton( "Relatório de multas" );
            itemRelMultas.addActionListener( e -> comercial.mensalidade.MultasRelatorioVisao.abrir( this, BDConexao.getInstancia() ) );
            util.PermissoesMenu.exigir( itemRelMultas, cod_utilizador, util.PermissoesMenu.RELATORIO_MULTAS );
            pagina.item( itemRelMultas, "Relatório de multas" );
            javax.swing.JButton itemAlertas = new javax.swing.JButton( "Alertas de renovação" );
            itemAlertas.addActionListener( e -> comercial.mensalidade.AlertasMensalidade.verificarAgora( true ) );
            util.PermissoesMenu.exigir( itemAlertas, cod_utilizador, util.PermissoesMenu.DEVEDORES );
            pagina.item( itemAlertas, "Ver alertas de renovação" );
            // alertas de hora a hora (configuráveis no controlo de devedores)
            if ( util.PermissoesMenu.tem( cod_utilizador, util.PermissoesMenu.DEVEDORES ) )
            {
                comercial.mensalidade.AlertasMensalidade.iniciar( this );
            }
        }

        // ---- sair: o mesmo item "Sair" do menu Ficheiro
        javax.swing.JButton sair = new javax.swing.JButton( jMenuItem3.getText() );
        sair.addActionListener( e -> jMenuItem3.doClick() );
        pagina.sair( sair, "Terminar a sessão e voltar ao início de sessão" );

        // a barra de menus sai de vista: os atalhos (Ctrl+V, Shift+P, ...) continuam
        javax.swing.JRootPane rp = getRootPane();
        for ( javax.swing.JMenuItem item : itensDoMenu() )
        {
            final javax.swing.JMenuItem alvo = item;
            if ( alvo.getAccelerator() != null )
            {
                rp.registerKeyboardAction( e ->
                {
                    if ( alvo.isEnabled() && alvo.isVisible() )
                    {
                        alvo.doClick();
                    }
                }, alvo.getAccelerator(), javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW );
            }
        }
        setJMenuBar( null );
        pagina.montar( this, "SysKitanda Comercial  ·  Gestão Comercial", 5 );
    }

    /** Abre o menu da lavandaria (recolha, entrega e o resto); segue a permissão "Front Office". */
    private javax.swing.JButton botaoMenuLavandaria()
    {
        final javax.swing.JButton b = new javax.swing.JButton( "Menu Lavandaria" );
        b.addActionListener( e ->
        {
            try
            {
                JanelaFrontOfficeLavandariaVisao.abrir( cod_utilizador );
            }
            catch ( RuntimeException ex )
            {
                ex.printStackTrace();
                util.ui.Mensagem.showMessageDialog( this, "Não foi possível abrir o menu da lavandaria:\n" + ex.getMessage() );
            }
        } );
        b.setEnabled( jmFrontOffice.isEnabled() );
        jmFrontOffice.addPropertyChangeListener( "enabled", e -> b.setEnabled( jmFrontOffice.isEnabled() ) );
        return b;
    }

    /** Todos os itens (também os dos submenus) da barra de menus original. */
    private java.util.List<javax.swing.JMenuItem> itensDoMenu()
    {
        java.util.List<javax.swing.JMenuItem> itens = new java.util.ArrayList<>();
        for ( int i = 0; i < jMenuBar1.getMenuCount(); i++ )
        {
            recolherItens( jMenuBar1.getMenu( i ), itens );
        }
        return itens;
    }

    private static void recolherItens( javax.swing.JMenu menu, java.util.List<javax.swing.JMenuItem> itens )
    {
        if ( menu == null )
        {
            return;
        }
        for ( java.awt.Component c : menu.getMenuComponents() )
        {
            if ( c instanceof javax.swing.JMenu )
            {
                recolherItens( ( javax.swing.JMenu ) c, itens );
            }
            else if ( c instanceof javax.swing.JMenuItem )
            {
                itens.add( ( javax.swing.JMenuItem ) c );
            }
        }
    }

    /** Itens de um menu na barra lateral; um submenu leva o nome dele à frente. */
    private void adicionarItensLateral( util.ui.PaginaMenuWeb pagina, javax.swing.JMenu menu )
    {
        for ( java.awt.Component c : menu.getMenuComponents() )
        {
            if ( c == jMenuItem3 )
            {
                continue; // "Sair" fica no botão de baixo
            }
            if ( c instanceof javax.swing.JMenu )
            {
                javax.swing.JMenu sub = ( javax.swing.JMenu ) c;
                for ( java.awt.Component s : sub.getMenuComponents() )
                {
                    if ( s instanceof javax.swing.JMenuItem && !( s instanceof javax.swing.JMenu ) )
                    {
                        javax.swing.JMenuItem item = ( javax.swing.JMenuItem ) s;
                        javax.swing.JButton b = espelho( item );
                        pagina.item( b, sub.getText() + " · " + item.getText() );
                        seguirMenu( sub, b );
                    }
                }
            }
            else if ( c instanceof javax.swing.JMenuItem )
            {
                javax.swing.JMenuItem item = ( javax.swing.JMenuItem ) c;
                pagina.item( espelho( item ), item.getText() );
            }
        }
    }

    /**
     * Botão que carrega no item de menu e segue o estado dele: as permissões
     * (setEnabled) e as regras de visibilidade (setVisible) continuam a ser
     * aplicadas aos itens originais.
     */
    private static javax.swing.JButton espelho( final javax.swing.JMenuItem item )
    {
        final javax.swing.JButton b = new javax.swing.JButton( item.getText() );
        b.setToolTipText( item.getText() );
        b.addActionListener( e ->
        {
            if ( item.isEnabled() )
            {
                item.doClick();
            }
        } );
        b.setEnabled( item.isEnabled() );
        b.setVisible( item.isVisible() );
        item.addPropertyChangeListener( "enabled", e -> b.setEnabled( item.isEnabled() ) );
        item.addComponentListener( new java.awt.event.ComponentAdapter()
        {
            @Override
            public void componentShown( java.awt.event.ComponentEvent e )
            {
                b.setVisible( true );
            }

            @Override
            public void componentHidden( java.awt.event.ComponentEvent e )
            {
                b.setVisible( false );
            }
        } );
        return b;
    }

    /** Um submenu escondido ou desactivado esconde/desactiva os seus itens na barra lateral. */
    private static void seguirMenu( final javax.swing.JMenu sub, final javax.swing.JButton b )
    {
        if ( !sub.isVisible() )
        {
            b.setVisible( false );
        }
        if ( !sub.isEnabled() )
        {
            b.setEnabled( false );
        }
        sub.addComponentListener( new java.awt.event.ComponentAdapter()
        {
            @Override
            public void componentHidden( java.awt.event.ComponentEvent e )
            {
                b.setVisible( false );
            }
        } );
        sub.addPropertyChangeListener( "enabled", e ->
        {
            if ( !sub.isEnabled() )
            {
                b.setEnabled( false );
            }
        } );
    }


    public void busca_permissao() {

        try {
            // TODO add your handling code here
            setStatusUsuario((Vector) itemPermissaoDao.getAllPermissoesByIdUsuarioAndModulo(this.cod_utilizador, DVML.MODULO_GESTAO_COMERCIAL));
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

    // "Ver Logs": só para Administradores (nenhuma permissão o dá a outros utilizadores);
    // para os restantes a opção nem aparece
    private void permitirLogsAoAdministrador() {
        boolean admin = ehAdministrador();
        jmVerLogs.setEnabled(admin);
        jmVerLogs.setVisible(admin);
    }

    private boolean ehAdministrador() {
        TbUsuario usuario = usuarioDao.findTbUsuario(this.cod_utilizador);
        return usuario != null && usuario.getIdTipoUsuario() != null
                && DVML.COD_TIPO_USUARIO_ADMINISTRADOR.equals(usuario.getIdTipoUsuario().getIdTipoUsuario());
    }

    private void boas_vinda() {
        TbUsuario usuario = usuarioDao.findTbUsuario(this.cod_utilizador);

        System.err.println("usuario: " + this.cod_utilizador);
        if (usuario.getCodigoSexo().getCodigo() == 1) {
            lb_nome_usuario.setText("Seja bem vindo! Sr.º  " + usuario.getNome());
        } else {
            lb_nome_usuario.setText("Seja bem vinda! Sr.ª  " + usuario.getNome());
        }

    }

    public void setStatusUsuario(Vector<TbItemPermissao> vector) {

        String permissao = "";
        //limpa
        setPermissoes(false);

        for (int i = 0; i < vector.size(); i++) {

            permissao = vector.get(i).getIdPermissao().getDescricao();

            System.out.println("PERMISSAO PRINCIPAL " + permissao);

            if (permissao.equals("Venda")) {
                jmVenda.setEnabled(true);
            } else if (permissao.equals("Relatorio por Fornecedor")) {
                jmRelatorioPorFonecedor.setEnabled(true);
            } else if (permissao.equals(jmListarUsuario.getText())) {
                jmListarUsuario.setEnabled(true);
            } else if (permissao.equals(jmReactivarProdutos.getText())) {
                jmReactivarProdutos.setEnabled(true);
            } else if (permissao.equals(jmReactivarProdutos.getText())) {
                jmReactivarProdutos.setEnabled(true);
            } else if (permissao.equals(jMenuItemRelatorioQuebras.getText())) {
                jMenuItemRelatorioQuebras.setEnabled(true);
            } else if (permissao.equals(jMenuItemRelatorioQtdDetalhado.getText())) {
                jMenuItemRelatorioQtdDetalhado.setEnabled(true);
            } else if (permissao.equals(jmListagemVasilhames.getText())) {
                jmListagemVasilhames.setEnabled(true);
            } else if (permissao.equals(jMenuItemCancelamentoEntradas.getText())) {
                jMenuItemCancelamentoEntradas.setEnabled(true);
            } else if (permissao.equals(jmTodasVendas.getText())) {
                jmTodasVendas.setEnabled(true);
            } else if (permissao.equals(jmRelatorioVendasPorUsuarioData.getText())) {
                jmRelatorioVendasPorUsuarioData.setEnabled(true);
            } else if (permissao.equals(jmRelatorioDiarioTodasVendasTempoReal.getText())) {
                jmRelatorioDiarioTodasVendasTempoReal.setEnabled(true);
            } else if (permissao.equals(jmRelatorioDiario.getText())) {
                jmRelatorioDiario.setEnabled(true);
            } else if (permissao.equals(jMenuItemEntradasProdutos.getText())) {
                jMenuItemEntradasProdutos.setEnabled(true);
            } else if (permissao.equals(jmListagensTodosProdutos.getText())) {
                jmListagensTodosProdutos.setEnabled(true);
            } else if (permissao.equals(jmListagensTodosProdutoComDesconto.getText())) {
                jmListagensTodosProdutoComDesconto.setEnabled(true);
            } else if (permissao.equals(jmProdutosActualizar.getText())) {
                jmProdutosActualizar.setEnabled(true);
            } else if (permissao.equals(jmVendaDetalhadasUsuarios.getText())) {
                jmVendaDetalhadasUsuarios.setEnabled(true);
            } else if (permissao.equals(jmRelatorioFormaPagamento.getText())) {
                jmRelatorioFormaPagamento.setEnabled(true);
            } else if (permissao.equals(jmRelatorioTodosServicos.getText())) {
                jmRelatorioTodosServicos.setEnabled(true);
            } else if (permissao.equals(jmRelatorioNotasCredito.getText())) {
                jmRelatorioNotasCredito.setEnabled(true);
            } else if (permissao.equals(jmRelatorioAcertoStock.getText())) {
                jmRelatorioAcertoStock.setEnabled(true);
            } else if (permissao.equals(jmHistoricoBonusEmpresa.getText())) {
                jmHistoricoBonusEmpresa.setEnabled(true);
            } else if (permissao.equals(jmRelatorioComprasPorFornecedor.getText())) {
                jmRelatorioComprasPorFornecedor.setEnabled(true);
            } else if (permissao.equals(jmReeprmirCompra.getText())) {
                jmReeprmirCompra.setEnabled(true);
            } else if (permissao.equals(jmRelatorioVendasPorClienteData.getText())) {
                jmRelatorioVendasPorClienteData.setEnabled(true);
            } else if (permissao.equals(jmVendaDetalhadasClientes.getText())) {
                jmVendaDetalhadasClientes.setEnabled(true);
            } else if (permissao.equals(jmNotasCreditoCompra.getText())) {
                jmNotasCreditoCompra.setEnabled(true);
            } //SISTEMA
            else if (permissao.equals("Cadastrar Usuario")) {
                jmCadastroUsuario.setEnabled(true);
            } else if (permissao.equals(jmAcertoStock.getText())) {
                jmAcertoStock.setEnabled(true);
            } else if (permissao.equals(jmTransferenciaArmazem.getText())) {
                jmTransferenciaArmazem.setEnabled(true);
            } else if (permissao.equals(jMenuItemRelatorioMensal.getText())) {
                jMenuItemRelatorioMensal.setEnabled(true);
            } else if (permissao.equals(jmCadastroArmazem.getText())) {
                jmCadastroArmazem.setEnabled(true);
            } else if (permissao.equals("Produto")) {
                jmProduto.setEnabled(true);
            } else if (permissao.equals("Reemprimir Factura")) {
                jmReeprmirFacura.setEnabled(true);
            } else if (permissao.equals("Permissao")) {
                jmPermissao.setEnabled(true);
            } else if (permissao.equals("Percentagem de Desconto")) {
                jPercentagemDesconto.setEnabled(true);
            } else if (permissao.equals("Dados da Empresa")) {
                jDadosEmpresa.setEnabled(true);
            } else if (permissao.equals("Cadastro Cliente F")) {
                jmCadastroCliente.setEnabled(true);
            } else if (permissao.equals("Vasilhame")) {
                jmVasilhame.setEnabled(true);
            } else if (permissao.equals(jmCadastroCliente.getText())) {
                jmCadastroCliente.setEnabled(true);
            } else if (permissao.equals(jmImprimirPrecos.getText())) {
                jmImprimirPrecos.setEnabled(true);
//            } 
//            
//            else if (permissao.equals(jmConverterProforma.getText())) {
//                jmConverterProforma.setEnabled(true);
            } else if (permissao.equals(jmProcessarRecibo.getText())) {
                jmProcessarRecibo.setEnabled(true);
            } else if (permissao.equals(jmNotas.getText())) {
                jmNotas.setEnabled(true);
            } else if (permissao.equals(jmGerarSaftVendas.getText())) {
                jmGerarSaftVendas.setEnabled(true);
            } else if (permissao.equals(jmGerarSaftCompras.getText())) {
                jmGerarSaftCompras.setEnabled(true);
            } else if (permissao.equals(jmEstornos.getText())) {
                jmEstornos.setEnabled(true);
            } else if (permissao.equals(jmTurno.getText())) {
                jmTurno.setEnabled(true);
            } //LOGISTICA
            else if (permissao.equals(jmSolicitacaoCompras.getText())) {
                jmSolicitacaoCompras.setEnabled(true);
            } else if (permissao.equals(jmAutorizacaoCompras.getText())) {
                jmAutorizacaoCompras.setEnabled(true);
            } else if (permissao.equals(jmEncomendas.getText())) {
                jmEncomendas.setEnabled(true);
            } else if (permissao.equals(jmCompras.getText())) {
                jmCompras.setEnabled(true);
            } else if (permissao.equals(jmRelatorioQTDComprados.getText())) {
                jmRelatorioQTDComprados.setEnabled(true);
            } //TABELAS
            else if (permissao.equals(jmFamilia.getText())) {
                jmFamilia.setEnabled(true);
            } else if (permissao.equals(jmSubFamilia.getText())) {
                jmSubFamilia.setEnabled(true);
            } else if (permissao.equals(jmMarca.getText())) {
                jmMarca.setEnabled(true);
            } else if (permissao.equals(jmModelo.getText())) {
                jmModelo.setEnabled(true);
            } else if (permissao.equals(jmGrupo.getText())) {
                jmGrupo.setEnabled(true);
            } else if (permissao.equals(jmUnidades.getText())) {
                jmUnidades.setEnabled(true);
            } else if (permissao.equals(jmReimprimirSaidasProdutos.getText())) {
                jmReimprimirSaidasProdutos.setEnabled(true);
            } else if (permissao.equals(jmRelatoriosSaidasProdutosPorDatas.getText())) {
                jmRelatoriosSaidasProdutosPorDatas.setEnabled(true);
            } else if (permissao.equals(jmMapaExistencia.getText())) {
                jmMapaExistencia.setEnabled(true);
            } else if (permissao.equals(jmAnulamentoSaidasProdutos.getText())) {
                jmAnulamentoSaidasProdutos.setEnabled(true);
            } else if (permissao.equals(jmGavetasPrateleiras.getText())) {
                jmGavetasPrateleiras.setEnabled(true);
            } else if (permissao.equals(jmFrontOffice.getText())) {
                jmFrontOffice.setEnabled(true);
            } else if (permissao.equals(jmSaidasProdutos.getText())) {
                jmSaidasProdutos.setEnabled(true);
            } else if (permissao.equals(jmNotaLevantamento.getText())) {
                jmNotaLevantamento.setEnabled(true);
            } else if (permissao.equals(jmReeprmirNota.getText())) {
                jmReeprmirNota.setEnabled(true);
            } else if (permissao.equals(jmListaClientes.getText())) {
                jmListaClientes.setEnabled(true);
            } else if (permissao.equals(jMenuConfiguracoesSistema.getText())) {
                jMenuConfiguracoesSistema.setEnabled(true);
            } else if (permissao.equals(jMenuItemRelatorioDeEntradas.getText())) {
                jMenuItemRelatorioDeEntradas.setEnabled(true);
            } else if (permissao.equals(jcbConverterGuiaTransporteDocumento.getText())) {
                jcbConverterGuiaTransporteDocumento.setEnabled(true);
            } else if (permissao.equals(jcbAnulamentoEntradasProdutos.getText())) {
                jcbAnulamentoEntradasProdutos.setEnabled(true);
            } else if (permissao.equals(jcbRelatorioMensalClientesVips.getText())) {
                jcbRelatorioMensalClientesVips.setEnabled(true);
            } else if (permissao.equals(jcbCardex.getText())) {
                jcbCardex.setEnabled(true);
            } else if (permissao.equals(jcbAcertoStockMassa.getText())) {
                jcbAcertoStockMassa.setEnabled(true);
            } else if (permissao.equals(jcbActualizacaoPrecos.getText())) {
                jcbActualizacaoPrecos.setEnabled(true);
            } else if (permissao.equals(jcbAlteracaoGuiaTransporte.getText())) {
                jcbAlteracaoGuiaTransporte.setEnabled(true);
            } else if (permissao.equals(jcbRelatorioTransferencia.getText())) {
                jcbRelatorioTransferencia.setEnabled(true);
            }

        }

    }

    public void setPermissoes(boolean status) {

        //FICHEIROS
        jmVenda.setEnabled(status);
        jmVerLogs.setEnabled(status);
//        jmGestaoCredito.setEnabled ( status );

        //LISTAGENS
        jmListarUsuario.setEnabled(status);
        jMenuItemRelatorioQuebras.setEnabled(status);
        jMenuItemRelatorioQtdDetalhado.setEnabled(status);
        jmRelatorioPorFonecedor.setEnabled(status);
        jmAcertoStock.setEnabled(status);
        jmListagemVasilhames.setEnabled(status);
        jmTodasVendas.setEnabled(status);
        jmReactivarProdutos.setEnabled(status);
        jMenuItemEntradasProdutos.setEnabled(status);
        jmRelatorioDiario.setEnabled(status);
        jmListagensTodosProdutos.setEnabled(status);
        jmListagensTodosProdutoComDesconto.setEnabled(status);
        jmProdutosActualizar.setEnabled(status);
        jmVenda.setEnabled(status);

        //SISTEMA      
        jmTurno.setEnabled(status);
        jmCadastroUsuario.setEnabled(status);
        jmListagensTodosProdutos.setEnabled(status);
        jmProduto.setEnabled(status);
        jmCadastroArmazem.setEnabled(status);
        jmReeprmirFacura.setEnabled(status);
        jmPermissao.setEnabled(status);
        jPercentagemDesconto.setEnabled(status);
        jDadosEmpresa.setEnabled(status);
        jmCadastroCliente.setEnabled(status);
        jmVasilhame.setEnabled(status);
        jmImprimirPrecos.setEnabled(status);
        jmVendaDetalhadasUsuarios.setEnabled(status);
//        jmConverterProforma.setEnabled(status);
        jmProcessarRecibo.setEnabled(status);
        jmNotas.setEnabled(status);
        jmGerarSaftCompras.setEnabled(status);
        jmGerarSaftVendas.setEnabled(status);
        jmSolicitacaoCompras.setEnabled(status);
        jmAutorizacaoCompras.setEnabled(status);
        jmEncomendas.setEnabled(status);
        jmCompras.setEnabled(status);
        jmRelatorioQTDComprados.setEnabled(status);

        //TABELAS
        jmFamilia.setEnabled(status);
        jmSubFamilia.setEnabled(status);
        jmMarca.setEnabled(status);
        jmModelo.setEnabled(status);
        jmGrupo.setEnabled(status);

        //OUTROS
        jmUnidades.setEnabled(status);
        jmEstornos.setEnabled(status);
        jmSaidasProdutos.setEnabled(status);
//        jmGestaoMesas.setEnabled( status );
        jmReimprimirSaidasProdutos.setEnabled(status);
        jmRelatoriosSaidasProdutosPorDatas.setEnabled(status);
        jmMapaExistencia.setEnabled(status);
        jmAnulamentoSaidasProdutos.setEnabled(status);
        jmGavetasPrateleiras.setEnabled(status);
        jmRelatorioFormaPagamento.setEnabled(status);
        jmRelatorioTodosServicos.setEnabled(status);
        jmRelatorioNotasCredito.setEnabled(status);
        jmRelatorioVendasPorUsuarioData.setEnabled(status);
        jmRelatorioAcertoStock.setEnabled(status);
        jmHistoricoBonusEmpresa.setEnabled(status);
        jmRelatorioComprasPorFornecedor.setEnabled(status);
        jmReeprmirCompra.setEnabled(status);
        jmRelatorioVendasPorClienteData.setEnabled(status);
        jmVendaDetalhadasClientes.setEnabled(status);
        jmRelatorioDiarioTodasVendasTempoReal.setEnabled(status);
        jmNotasCreditoCompra.setEnabled(status);
        jmTransferenciaArmazem.setEnabled(status);
        jmFrontOffice.setEnabled(status);
        jmNotaLevantamento.setEnabled(status);
        jmReeprmirNota.setEnabled(status);
        jmListaClientes.setEnabled(status);
        jMenuConfiguracoesSistema.setEnabled(status);
        jcbRelatorioTransferencia.setEnabled(status);
        jMenuItemRelatorioMensal.setEnabled(status);
        jMenuItemRelatorioDeEntradas.setEnabled(status);
        jMenuItemCancelamentoEntradas.setEnabled(status);
        jcbAlteracaoGuiaTransporte.setEnabled(status);
        jcbAnulamentoEntradasProdutos.setEnabled(status);
        jcbConverterGuiaTransporteDocumento.setEnabled(status);
        jcbRelatorioMensalClientesVips.setEnabled(status);
        jcbCardex.setEnabled(status);
        jcbAcertoStockMassa.setEnabled(status);
        jcbActualizacaoPrecos.setEnabled(status);

    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        btnProdutosEspirados = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        lb_nome_usuario = new javax.swing.JLabel();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jmVenda = new javax.swing.JMenuItem();
        jmFrontOffice = new javax.swing.JMenuItem();
        jmSaidasProdutos = new javax.swing.JMenuItem();
        jMenuItemEntradasProdutos = new javax.swing.JMenuItem();
        jMenuItemCancelamentoEntradas = new javax.swing.JMenuItem();
        jmProcessarRecibo = new javax.swing.JMenuItem();
        jmNotas = new javax.swing.JMenu();
        jMenuItem7 = new javax.swing.JMenuItem();
        jMenuItemRectificacao = new javax.swing.JMenuItem();
        jmNotaLevantamento = new javax.swing.JMenuItem();
        jMenuItemGestaoCreditos = new javax.swing.JMenuItem();
        jmEstornos = new javax.swing.JMenuItem();
        jcbAlteracaoGuiaTransporte = new javax.swing.JMenuItem();
        jcbConverterGuiaTransporteDocumento = new javax.swing.JMenuItem();
        jSeparator9 = new javax.swing.JPopupMenu.Separator();
        jMenuItem3 = new javax.swing.JMenuItem();
        jmenuRelatorios = new javax.swing.JMenu();
        jMenu2 = new javax.swing.JMenu();
        jMenuItem15 = new javax.swing.JMenuItem();
        jMenuItem17 = new javax.swing.JMenuItem();
        jMenuItem14 = new javax.swing.JMenuItem();
        jmTodasVendas = new javax.swing.JMenuItem();
        jmVendaDetalhadasUsuarios = new javax.swing.JMenuItem();
        jmRelatorioVendasPorUsuarioData = new javax.swing.JMenuItem();
        jmRelatorioVendasPorClienteData = new javax.swing.JMenuItem();
        jmRelatorioDiario = new javax.swing.JMenuItem();
        jMenuItemRelatorioQtdDetalhado = new javax.swing.JMenuItem();
        jmRelatorioFormaPagamento = new javax.swing.JMenuItem();
        jmVendaDetalhadasClientes = new javax.swing.JMenuItem();
        jmRelatorioDiarioTodasVendasTempoReal = new javax.swing.JMenuItem();
        jmListagensTodosProdutos = new javax.swing.JMenuItem();
        jmRelatorioTodosServicos = new javax.swing.JMenuItem();
        jmListagensTodosProdutoComDesconto = new javax.swing.JMenuItem();
        jmProdutosActualizar = new javax.swing.JMenuItem();
        jmRelatorioPorFonecedor = new javax.swing.JMenuItem();
        jmReeprmirFacura = new javax.swing.JMenuItem();
        jmReeprmirNota = new javax.swing.JMenuItem();
        jmReimprimirSaidasProdutos = new javax.swing.JMenuItem();
        jmRelatorioNotasCredito = new javax.swing.JMenuItem();
        jmMapaExistencia = new javax.swing.JMenuItem();
        jmRelatorioAcertoStock = new javax.swing.JMenuItem();
        jmHistoricoBonusEmpresa = new javax.swing.JMenuItem();
        jmRelatorioComprasPorFornecedor = new javax.swing.JMenuItem();
        jmListaClientes = new javax.swing.JMenuItem();
        jmRelatorioQTDComprados = new javax.swing.JMenuItem();
        jcbRelatorioTransferencia = new javax.swing.JMenuItem();
        jMenuItemRelatorioQuebras = new javax.swing.JMenuItem();
        jMenuItemRelatorioMensal = new javax.swing.JMenuItem();
        jcbRelatorioMensalClientesVips = new javax.swing.JMenuItem();
        jmRelatoriosSaidasProdutosPorDatas = new javax.swing.JMenuItem();
        jMenuItemRelatorioDeEntradas = new javax.swing.JMenuItem();
        jMenuItem5 = new javax.swing.JMenuItem();
        jMenu3 = new javax.swing.JMenu();
        jmTurno = new javax.swing.JMenuItem();
        jmCadastroUsuario = new javax.swing.JMenuItem();
        jmCadastroArmazem = new javax.swing.JMenuItem();
        jmTransferenciaArmazem = new javax.swing.JMenuItem();
        jmCadastroCliente = new javax.swing.JMenuItem();
        jmProduto = new javax.swing.JMenuItem();
        jPercentagemDesconto = new javax.swing.JMenuItem();
        jmImprimirPrecos = new javax.swing.JMenuItem();
        jmVasilhame = new javax.swing.JMenu();
        jm_cadastro_vasilhame = new javax.swing.JMenuItem();
        jm_entrada_vasilhame = new javax.swing.JMenuItem();
        jm_saida_vasilhame = new javax.swing.JMenuItem();
        jMenuItem2 = new javax.swing.JMenuItem();
        jmListagemVasilhames = new javax.swing.JMenuItem();
        jMenuItem4 = new javax.swing.JMenuItem();
        jmAnulamentoSaidasProdutos = new javax.swing.JMenuItem();
        jcbAnulamentoEntradasProdutos = new javax.swing.JMenuItem();
        jSeparatorLogs = new javax.swing.JPopupMenu.Separator();
        jmVerLogs = new javax.swing.JMenuItem();
        jMenu5 = new javax.swing.JMenu();
        jmSolicitacaoCompras = new javax.swing.JMenuItem();
        jmAutorizacaoCompras = new javax.swing.JMenuItem();
        jmEncomendas = new javax.swing.JMenuItem();
        jmCompras = new javax.swing.JMenuItem();
        jmReeprmirCompra = new javax.swing.JMenuItem();
        jmNotasCreditoCompra = new javax.swing.JMenu();
        jMenuItem13 = new javax.swing.JMenuItem();
        jMenuItem6 = new javax.swing.JMenuItem();
        jMenu6 = new javax.swing.JMenu();
        jDadosEmpresa = new javax.swing.JMenuItem();
        jmUnidades = new javax.swing.JMenuItem();
        jmGavetasPrateleiras = new javax.swing.JMenuItem();
        jcbCardex = new javax.swing.JMenuItem();
        jmAcertoStock = new javax.swing.JMenuItem();
        jcbAcertoStockMassa = new javax.swing.JMenuItem();
        jcbActualizacaoPrecos = new javax.swing.JMenuItem();
        jmReactivarProdutos = new javax.swing.JMenuItem();
        jmPermissao = new javax.swing.JMenuItem();
        jMenuItem8 = new javax.swing.JMenuItem();
        jMenuConfiguracoesSistema = new javax.swing.JMenuItem();
        jmListarUsuario = new javax.swing.JMenuItem();
        jmGerarSaftVendas = new javax.swing.JMenuItem();
        jmGerarSaftCompras = new javax.swing.JMenuItem();
        jMenuItem11 = new javax.swing.JMenuItem();
        operacaoInverterIva = new javax.swing.JMenuItem();
        jMenuItem10 = new javax.swing.JMenuItem();
        jMenu7 = new javax.swing.JMenu();
        jmFamilia = new javax.swing.JMenuItem();
        jmSubFamilia = new javax.swing.JMenuItem();
        jmMarca = new javax.swing.JMenuItem();
        jmModelo = new javax.swing.JMenuItem();
        jmGrupo = new javax.swing.JMenuItem();
        jMenuItemConsultas = new javax.swing.JMenuItem();
        jMenuItem1 = new javax.swing.JMenuItem();
        jMenuItem12 = new javax.swing.JMenuItem();
        jMenuItem16 = new javax.swing.JMenuItem();
        jMenu4 = new javax.swing.JMenu();
        jMenuItem9 = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("....::: KITANDA -  MENU PRINCIPAL :::....");
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Lucida Grande", 1, 24)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("KITANDA v1.1");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 620, 180, -1));

        btnProdutosEspirados.setFont(new java.awt.Font("Lucida Grande", 1, 13)); // NOI18N
        btnProdutosEspirados.setForeground(new java.awt.Color(255, 0, 0));
        btnProdutosEspirados.setText("...");
        btnProdutosEspirados.setToolTipText("Produtos Expirados");
        btnProdutosEspirados.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProdutosEspiradosActionPerformed(evt);
            }
        });
        getContentPane().add(btnProdutosEspirados, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 480, 50, 40));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/img70.png"))); // NOI18N
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1970, 900));

        lb_nome_usuario.setFont(new java.awt.Font("Lucida Grande", 1, 13)); // NOI18N
        lb_nome_usuario.setText("seja bem vindo! nome_completo");
        getContentPane().add(lb_nome_usuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(1415, 907, 306, 32));

        jMenuBar1.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(0, 102, 0)));
        jMenuBar1.setFont(new java.awt.Font("Segoe UI Symbol", 0, 12)); // NOI18N

        jMenu1.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jMenu1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/3863_32x32.png"))); // NOI18N
        jMenu1.setText("Ficheiro");

        jmVenda.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_V, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        jmVenda.setText("Venda");
        jmVenda.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmVendaActionPerformed(evt);
            }
        });
        jMenu1.add(jmVenda);

        jmFrontOffice.setText("Front Office");
        jmFrontOffice.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmFrontOfficeActionPerformed(evt);
            }
        });
        jMenu1.add(jmFrontOffice);

        jmSaidasProdutos.setText("Saidas Produtos");
        jmSaidasProdutos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmSaidasProdutosActionPerformed(evt);
            }
        });
        jMenu1.add(jmSaidasProdutos);

        jMenuItemEntradasProdutos.setText("Entrada de Produtos");
        jMenuItemEntradasProdutos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemEntradasProdutosActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItemEntradasProdutos);

        jMenuItemCancelamentoEntradas.setText("Cancelamento de Entrada");
        jMenuItemCancelamentoEntradas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemCancelamentoEntradasActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItemCancelamentoEntradas);

        jmProcessarRecibo.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_P, java.awt.event.InputEvent.SHIFT_DOWN_MASK));
        jmProcessarRecibo.setText("Processar Recibos de Factura");
        jmProcessarRecibo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmProcessarReciboActionPerformed(evt);
            }
        });
        jMenu1.add(jmProcessarRecibo);

        jmNotas.setText("Notas de Credito e Debito");

        jMenuItem7.setText("Emitir nota de credito para anulação de facturas");
        jMenuItem7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem7ActionPerformed(evt);
            }
        });
        jmNotas.add(jMenuItem7);

        jMenuItemRectificacao.setText("Emitir nota de credito para rectificação de facturas");
        jMenuItemRectificacao.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemRectificacaoActionPerformed(evt);
            }
        });
        jmNotas.add(jMenuItemRectificacao);

        jMenu1.add(jmNotas);

        jmNotaLevantamento.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_L, java.awt.event.InputEvent.SHIFT_DOWN_MASK));
        jmNotaLevantamento.setText("Notas de Entrega/Levantamento");
        jmNotaLevantamento.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmNotaLevantamentoActionPerformed(evt);
            }
        });
        jMenu1.add(jmNotaLevantamento);

        jMenuItemGestaoCreditos.setText("Gestao de Creditos");
        jMenuItemGestaoCreditos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemGestaoCreditosActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItemGestaoCreditos);

        jmEstornos.setText("Quebras");
        jmEstornos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmEstornosActionPerformed(evt);
            }
        });
        jMenu1.add(jmEstornos);

        jcbAlteracaoGuiaTransporte.setText("Alteração da Guia Transporte");
        jcbAlteracaoGuiaTransporte.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbAlteracaoGuiaTransporteActionPerformed(evt);
            }
        });
        jMenu1.add(jcbAlteracaoGuiaTransporte);

        jcbConverterGuiaTransporteDocumento.setText("Converter Guia Transporte Em Documento");
        jcbConverterGuiaTransporteDocumento.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbConverterGuiaTransporteDocumentoActionPerformed(evt);
            }
        });
        jMenu1.add(jcbConverterGuiaTransporteDocumento);
        jMenu1.add(jSeparator9);

        jMenuItem3.setText("Sair");
        jMenuItem3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem3ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem3);

        jMenuBar1.add(jMenu1);

        jmenuRelatorios.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jmenuRelatorios.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/1323287592_stock_task.png"))); // NOI18N
        jmenuRelatorios.setText("Relatorio/Mapa");

        jMenu2.setText("Controlo Stock");

        jMenuItem15.setText("Controlo Movimentos");
        jMenuItem15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem15ActionPerformed(evt);
            }
        });
        jMenu2.add(jMenuItem15);

        jMenuItem17.setText("Inventário");
        jMenuItem17.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem17ActionPerformed(evt);
            }
        });
        jMenu2.add(jMenuItem17);

        jmenuRelatorios.add(jMenu2);

        jMenuItem14.setText("Relatório Resumido de Vendas");
        jMenuItem14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem14ActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jMenuItem14);

        jmTodasVendas.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_V, java.awt.event.InputEvent.SHIFT_DOWN_MASK));
        jmTodasVendas.setText("Relatorio de Vendas por Intervalo de Datas");
        jmTodasVendas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmTodasVendasActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmTodasVendas);

        jmVendaDetalhadasUsuarios.setText("Vendas Detalhadas por Usuarios");
        jmVendaDetalhadasUsuarios.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmVendaDetalhadasUsuariosActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmVendaDetalhadasUsuarios);

        jmRelatorioVendasPorUsuarioData.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F, java.awt.event.InputEvent.SHIFT_DOWN_MASK));
        jmRelatorioVendasPorUsuarioData.setText("Relatorio de Vendas Por Usuario e Data");
        jmRelatorioVendasPorUsuarioData.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmRelatorioVendasPorUsuarioDataActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmRelatorioVendasPorUsuarioData);

        jmRelatorioVendasPorClienteData.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F, java.awt.event.InputEvent.SHIFT_DOWN_MASK));
        jmRelatorioVendasPorClienteData.setText("Relatorio de Vendas por Cliente e Data");
        jmRelatorioVendasPorClienteData.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmRelatorioVendasPorClienteDataActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmRelatorioVendasPorClienteData);

        jmRelatorioDiario.setText("Relatorio de Quatidades de Produtos Vendidos");
        jmRelatorioDiario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmRelatorioDiarioActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmRelatorioDiario);

        jMenuItemRelatorioQtdDetalhado.setText("Relatorio Detalhado de Quantidades Vendidos");
        jMenuItemRelatorioQtdDetalhado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemRelatorioQtdDetalhadoActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jMenuItemRelatorioQtdDetalhado);

        jmRelatorioFormaPagamento.setText("Relatorio de Vendas por Formas de Pagamentos");
        jmRelatorioFormaPagamento.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmRelatorioFormaPagamentoActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmRelatorioFormaPagamento);

        jmVendaDetalhadasClientes.setText("Vendas Detalhadas por Clientes");
        jmVendaDetalhadasClientes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmVendaDetalhadasClientesActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmVendaDetalhadasClientes);

        jmRelatorioDiarioTodasVendasTempoReal.setText("Relatorio Diario de Todas Vendas em Tempo Real");
        jmRelatorioDiarioTodasVendasTempoReal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmRelatorioDiarioTodasVendasTempoRealActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmRelatorioDiarioTodasVendasTempoReal);

        jmListagensTodosProdutos.setText("Relatorio de Todos Produtos");
        jmListagensTodosProdutos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmListagensTodosProdutosActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmListagensTodosProdutos);

        jmRelatorioTodosServicos.setText("Relatorio de Todos Servicos");
        jmRelatorioTodosServicos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmRelatorioTodosServicosActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmRelatorioTodosServicos);

        jmListagensTodosProdutoComDesconto.setText("Listagens de Todos os Produtos com Desconto");
        jmListagensTodosProdutoComDesconto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmListagensTodosProdutoComDescontoActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmListagensTodosProdutoComDesconto);

        jmProdutosActualizar.setText("Compra Por Fazer");
        jmProdutosActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmProdutosActualizarActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmProdutosActualizar);

        jmRelatorioPorFonecedor.setText("Relatório por Fornecedor");
        jmRelatorioPorFonecedor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmRelatorioPorFonecedorActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmRelatorioPorFonecedor);

        jmReeprmirFacura.setText("Reimprimir Factura");
        jmReeprmirFacura.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmReeprmirFacuraActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmReeprmirFacura);

        jmReeprmirNota.setText("Reimprimir Nota Credito");
        jmReeprmirNota.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmReeprmirNotaActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmReeprmirNota);

        jmReimprimirSaidasProdutos.setText("Reimprimir Saidas de Produtos");
        jmReimprimirSaidasProdutos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmReimprimirSaidasProdutosActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmReimprimirSaidasProdutos);

        jmRelatorioNotasCredito.setText("Relatorio de Notas de Creditos");
        jmRelatorioNotasCredito.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmRelatorioNotasCreditoActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmRelatorioNotasCredito);

        jmMapaExistencia.setText("Mapa de Existencia");
        jmMapaExistencia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmMapaExistenciaActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmMapaExistencia);

        jmRelatorioAcertoStock.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F, java.awt.event.InputEvent.SHIFT_DOWN_MASK));
        jmRelatorioAcertoStock.setText("Relatorio de Acerto de Stock");
        jmRelatorioAcertoStock.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmRelatorioAcertoStockActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmRelatorioAcertoStock);

        jmHistoricoBonusEmpresa.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F, java.awt.event.InputEvent.SHIFT_DOWN_MASK));
        jmHistoricoBonusEmpresa.setText("Historico de Bonus da Empresa");
        jmHistoricoBonusEmpresa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmHistoricoBonusEmpresaActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmHistoricoBonusEmpresa);

        jmRelatorioComprasPorFornecedor.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F, java.awt.event.InputEvent.SHIFT_DOWN_MASK));
        jmRelatorioComprasPorFornecedor.setText("Relatorio de Compras por Fornecedores");
        jmRelatorioComprasPorFornecedor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmRelatorioComprasPorFornecedorActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmRelatorioComprasPorFornecedor);

        jmListaClientes.setText("Lista de Clientes");
        jmListaClientes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmListaClientesActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmListaClientes);

        jmRelatorioQTDComprados.setText("Relatorio de Quantidades de Produtos Comprados");
        jmRelatorioQTDComprados.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmRelatorioQTDCompradosActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmRelatorioQTDComprados);

        jcbRelatorioTransferencia.setText("Relatorio Transferencias Armazem");
        jcbRelatorioTransferencia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbRelatorioTransferenciaActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jcbRelatorioTransferencia);

        jMenuItemRelatorioQuebras.setText("Relatorio Quebras");
        jMenuItemRelatorioQuebras.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemRelatorioQuebrasActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jMenuItemRelatorioQuebras);

        jMenuItemRelatorioMensal.setText("Relatorio Mensal");
        jMenuItemRelatorioMensal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemRelatorioMensalActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jMenuItemRelatorioMensal);

        jcbRelatorioMensalClientesVips.setText("Relatorio Mensal de Clientes Vip");
        jcbRelatorioMensalClientesVips.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbRelatorioMensalClientesVipsActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jcbRelatorioMensalClientesVips);

        jmRelatoriosSaidasProdutosPorDatas.setText("Relatorios Saidas de Produtos por Datas");
        jmRelatoriosSaidasProdutosPorDatas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmRelatoriosSaidasProdutosPorDatasActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jmRelatoriosSaidasProdutosPorDatas);

        jMenuItemRelatorioDeEntradas.setText("Relatorio de Entradas");
        jMenuItemRelatorioDeEntradas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemRelatorioDeEntradasActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jMenuItemRelatorioDeEntradas);

        jMenuItem5.setText("Relatório Mensalidades");
        jMenuItem5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem5ActionPerformed(evt);
            }
        });
        jmenuRelatorios.add(jMenuItem5);

        jMenuBar1.add(jmenuRelatorios);

        jMenu3.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jMenu3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/2215_32x32.png"))); // NOI18N
        jMenu3.setText("Sistema");

        jmTurno.setText("Gestao de Turno");
        jmTurno.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmTurnoActionPerformed(evt);
            }
        });
        jMenu3.add(jmTurno);

        jmCadastroUsuario.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_U, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        jmCadastroUsuario.setText("Cadastrar Usuario");
        jmCadastroUsuario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmCadastroUsuarioActionPerformed(evt);
            }
        });
        jMenu3.add(jmCadastroUsuario);

        jmCadastroArmazem.setText("Cadastro de Armazem");
        jmCadastroArmazem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmCadastroArmazemActionPerformed(evt);
            }
        });
        jMenu3.add(jmCadastroArmazem);

        jmTransferenciaArmazem.setText("Transferencia de Armazem");
        jmTransferenciaArmazem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmTransferenciaArmazemActionPerformed(evt);
            }
        });
        jMenu3.add(jmTransferenciaArmazem);

        jmCadastroCliente.setText("Cadastro de Cliente");
        jmCadastroCliente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmCadastroClienteActionPerformed(evt);
            }
        });
        jMenu3.add(jmCadastroCliente);

        jmProduto.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_P, java.awt.event.InputEvent.ALT_DOWN_MASK));
        jmProduto.setText("Produto");
        jmProduto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmProdutoActionPerformed(evt);
            }
        });
        jMenu3.add(jmProduto);

        jPercentagemDesconto.setText("Percentagem de Desconto");
        jPercentagemDesconto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jPercentagemDescontoActionPerformed(evt);
            }
        });
        jMenu3.add(jPercentagemDesconto);

        jmImprimirPrecos.setText("Imprimir Precos");
        jmImprimirPrecos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmImprimirPrecosActionPerformed(evt);
            }
        });
        jMenu3.add(jmImprimirPrecos);

        jmVasilhame.setText("Vasilhame");

        jm_cadastro_vasilhame.setText("Cadastro de Vasilhames");
        jm_cadastro_vasilhame.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jm_cadastro_vasilhameActionPerformed(evt);
            }
        });
        jmVasilhame.add(jm_cadastro_vasilhame);

        jm_entrada_vasilhame.setText("Entrada de Vasilhames");
        jm_entrada_vasilhame.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jm_entrada_vasilhameActionPerformed(evt);
            }
        });
        jmVasilhame.add(jm_entrada_vasilhame);

        jm_saida_vasilhame.setText("Saida de Vasilhames");
        jm_saida_vasilhame.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jm_saida_vasilhameActionPerformed(evt);
            }
        });
        jmVasilhame.add(jm_saida_vasilhame);

        jMenuItem2.setText("Relatório de Entradas");
        jMenuItem2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem2ActionPerformed(evt);
            }
        });
        jmVasilhame.add(jMenuItem2);

        jmListagemVasilhames.setText("Listar Vasilhames");
        jmListagemVasilhames.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmListagemVasilhamesActionPerformed(evt);
            }
        });
        jmVasilhame.add(jmListagemVasilhames);

        jMenuItem4.setText("Relatório de Saidas");
        jMenuItem4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem4ActionPerformed(evt);
            }
        });
        jmVasilhame.add(jMenuItem4);

        jMenu3.add(jmVasilhame);

        jmAnulamentoSaidasProdutos.setText("Anulamentos Saidas Produtos");
        jmAnulamentoSaidasProdutos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmAnulamentoSaidasProdutosActionPerformed(evt);
            }
        });
        jMenu3.add(jmAnulamentoSaidasProdutos);

        jcbAnulamentoEntradasProdutos.setText("Anulamentos Entradas Produtos");
        jcbAnulamentoEntradasProdutos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbAnulamentoEntradasProdutosActionPerformed(evt);
            }
        });
        jMenu3.add(jcbAnulamentoEntradasProdutos);
        jMenu3.add(jSeparatorLogs);

        jmVerLogs.setText("Ver Logs");
        jmVerLogs.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmVerLogsActionPerformed(evt);
            }
        });
        jMenu3.add(jmVerLogs);

        jMenuBar1.add(jMenu3);

        jMenu5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/1323444801_currency_dollar red.png"))); // NOI18N
        jMenu5.setText("Logistica");

        jmSolicitacaoCompras.setText("Solicitacao Compras");
        jmSolicitacaoCompras.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmSolicitacaoComprasActionPerformed(evt);
            }
        });
        jMenu5.add(jmSolicitacaoCompras);

        jmAutorizacaoCompras.setText("Autorizacao Compras");
        jmAutorizacaoCompras.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmAutorizacaoComprasActionPerformed(evt);
            }
        });
        jMenu5.add(jmAutorizacaoCompras);

        jmEncomendas.setText("Encomendas");
        jmEncomendas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmEncomendasActionPerformed(evt);
            }
        });
        jMenu5.add(jmEncomendas);

        jmCompras.setText("Compras");
        jmCompras.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmComprasActionPerformed(evt);
            }
        });
        jMenu5.add(jmCompras);

        jmReeprmirCompra.setText("Reimprimir Compra");
        jmReeprmirCompra.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmReeprmirCompraActionPerformed(evt);
            }
        });
        jMenu5.add(jmReeprmirCompra);

        jmNotasCreditoCompra.setText("Notas Credito Compra");

        jMenuItem13.setText("Emitir nota de credito para anulação de compras");
        jMenuItem13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem13ActionPerformed(evt);
            }
        });
        jmNotasCreditoCompra.add(jMenuItem13);

        jMenuItem6.setText("Relatorio de Notas de Credito de Compras");
        jMenuItem6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem6ActionPerformed(evt);
            }
        });
        jmNotasCreditoCompra.add(jMenuItem6);

        jMenu5.add(jmNotasCreditoCompra);

        jMenuBar1.add(jMenu5);

        jMenu6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens32x32/operation32x32.png"))); // NOI18N
        jMenu6.setText("Configurações");

        jDadosEmpresa.setText("Dados da Empresa");
        jDadosEmpresa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jDadosEmpresaActionPerformed(evt);
            }
        });
        jMenu6.add(jDadosEmpresa);

        jmUnidades.setText("Unidades");
        jmUnidades.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmUnidadesActionPerformed(evt);
            }
        });
        jMenu6.add(jmUnidades);

        jmGavetasPrateleiras.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_U, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        jmGavetasPrateleiras.setText("Gavetas/Prateleiras");
        jmGavetasPrateleiras.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmGavetasPrateleirasActionPerformed(evt);
            }
        });
        jMenu6.add(jmGavetasPrateleiras);

        jcbCardex.setText("Cardex");
        jcbCardex.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbCardexActionPerformed(evt);
            }
        });
        jMenu6.add(jcbCardex);

        jmAcertoStock.setText("Acerto Stock");
        jmAcertoStock.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmAcertoStockActionPerformed(evt);
            }
        });
        jMenu6.add(jmAcertoStock);

        jcbAcertoStockMassa.setText("Acerto Stock Em Massa");
        jcbAcertoStockMassa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbAcertoStockMassaActionPerformed(evt);
            }
        });
        jMenu6.add(jcbAcertoStockMassa);

        jcbActualizacaoPrecos.setText("Actualização de Preços");
        jcbActualizacaoPrecos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcbActualizacaoPrecosActionPerformed(evt);
            }
        });
        jMenu6.add(jcbActualizacaoPrecos);

        jmReactivarProdutos.setText("Reactivar Produtos");
        jmReactivarProdutos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmReactivarProdutosActionPerformed(evt);
            }
        });
        jMenu6.add(jmReactivarProdutos);

        jmPermissao.setText("Permissões");
        jmPermissao.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmPermissaoActionPerformed(evt);
            }
        });
        jMenu6.add(jmPermissao);

        jMenuItem8.setText("Alteração da Senha");
        jMenuItem8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem8ActionPerformed(evt);
            }
        });
        jMenu6.add(jMenuItem8);

        jMenuConfiguracoesSistema.setText("Configuração Sistema");
        jMenuConfiguracoesSistema.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuConfiguracoesSistemaActionPerformed(evt);
            }
        });
        jMenu6.add(jMenuConfiguracoesSistema);

        jmListarUsuario.setAccelerator(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_U, java.awt.event.InputEvent.SHIFT_DOWN_MASK));
        jmListarUsuario.setText("Listar Usuarios");
        jmListarUsuario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmListarUsuarioActionPerformed(evt);
            }
        });
        jMenu6.add(jmListarUsuario);

        jmGerarSaftVendas.setText("Gerar SAFT de Vendas");
        jmGerarSaftVendas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmGerarSaftVendasActionPerformed(evt);
            }
        });
        jMenu6.add(jmGerarSaftVendas);

        jmGerarSaftCompras.setText("Gerar SAFT de Compras");
        jmGerarSaftCompras.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmGerarSaftComprasActionPerformed(evt);
            }
        });
        jMenu6.add(jmGerarSaftCompras);

        jMenuItem11.setText("Gerar SAFT de Inventário");
        jMenuItem11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem11ActionPerformed(evt);
            }
        });
        jMenu6.add(jMenuItem11);

        operacaoInverterIva.setText("Operação Inverter IVA");
        operacaoInverterIva.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                operacaoInverterIvaActionPerformed(evt);
            }
        });
        jMenu6.add(operacaoInverterIva);

        jMenuItem10.setText("Configurar Multa");
        jMenuItem10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem10ActionPerformed(evt);
            }
        });
        jMenu6.add(jMenuItem10);

        jMenuBar1.add(jMenu6);

        jMenu7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/1588_32x32.png"))); // NOI18N
        jMenu7.setText("Tabelas");

        jmFamilia.setText("Familia");
        jmFamilia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmFamiliaActionPerformed(evt);
            }
        });
        jMenu7.add(jmFamilia);

        jmSubFamilia.setText("SubFamilia");
        jmSubFamilia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmSubFamiliaActionPerformed(evt);
            }
        });
        jMenu7.add(jmSubFamilia);

        jmMarca.setText("Marca");
        jmMarca.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmMarcaActionPerformed(evt);
            }
        });
        jMenu7.add(jmMarca);

        jmModelo.setText("Modelo");
        jmModelo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmModeloActionPerformed(evt);
            }
        });
        jMenu7.add(jmModelo);

        jmGrupo.setText("Grupo");
        jmGrupo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmGrupoActionPerformed(evt);
            }
        });
        jMenu7.add(jmGrupo);

        jMenuItemConsultas.setText("Consultas");
        jMenuItemConsultas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemConsultasActionPerformed(evt);
            }
        });
        jMenu7.add(jMenuItemConsultas);

        jMenuItem1.setText("Desactivar Produtos");
        jMenuItem1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem1ActionPerformed(evt);
            }
        });
        jMenu7.add(jMenuItem1);

        jMenuItem12.setText("Actualizar Codigos");
        jMenuItem12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem12ActionPerformed(evt);
            }
        });
        jMenu7.add(jMenuItem12);

        jMenuItem16.setText("Validade de Produtos");
        jMenuItem16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem16ActionPerformed(evt);
            }
        });
        jMenu7.add(jMenuItem16);

        jMenuBar1.add(jMenu7);

        jMenu4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens32x32/actualizar_32x32.png"))); // NOI18N
        jMenu4.setText("Ajuda");

        jMenuItem9.setText("Sobre o Autor");
        jMenuItem9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem9ActionPerformed(evt);
            }
        });
        jMenu4.add(jMenuItem9);

        jMenuBar1.add(jMenu4);

        setJMenuBar(jMenuBar1);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jmVendaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jmVendaActionPerformed
        try
        {

            try
            {
                util.TelaVendaUtil.abrir( cod_utilizador );
            }
            catch ( Exception ex )
            {
                ex.printStackTrace();
            }

        }
        catch ( Exception ex )
        {
            Logger.getLogger( MenuPrincipalVisao.class.getName() ).log( Level.SEVERE, null, ex );
        }

//        try {
//
//            try {
//
//                new VendaModernaVisao(cod_utilizador, BDConexao.getInstancia()).show(true);
////                new FormVendaResponsivaVisaoTop(cod_utilizador, BDConexao.getInstancia()).setVisible(true);
//            } catch (Exception ex) {
//                ex.printStackTrace();
//            }
//
//        } catch (Exception ex) {
//            Logger.getLogger(MenuPrincipalVisao.class.getName()).log(Level.SEVERE, null, ex);
//        }

    }//GEN-LAST:event_jmVendaActionPerformed

    private void jDadosEmpresaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jDadosEmpresaActionPerformed
        // TODO add your handling code here:
        new DadosInstituicaoVisao(this, rootPaneCheckingEnabled, BDConexao.getInstancia()).setVisible(true);
    }//GEN-LAST:event_jDadosEmpresaActionPerformed

    private void jmPermissaoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jmPermissaoActionPerformed
        // TODO add your handling code here:

        comercial.usuario.PermissoesVisao.abrir(); // novo ecrã de permissões
    }//GEN-LAST:event_jmPermissaoActionPerformed

    private void jMenuItem3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3ActionPerformed
        // TODO add your handling code here:

        MetodosUtil.logo_out(this.cod_utilizador, this.idEmpresa);
//        fazerBackupAgora();

    }//GEN-LAST:event_jMenuItem3ActionPerformed

    private void jMenuItem9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem9ActionPerformed
        new InformacoesEmpresaVisao().setVisible(true);
    }//GEN-LAST:event_jMenuItem9ActionPerformed

    private void jmAcertoStockActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jmAcertoStockActionPerformed
        // TODO add your handling code here:
        try {

            new AcertoStockVisao(this.cod_utilizador, BDConexao.getInstancia()).setVisible(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }//GEN-LAST:event_jmAcertoStockActionPerformed

    private void jmGerarSaftVendasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jmGerarSaftVendasActionPerformed
        // TODO add your handling code here:
        new FicheiroSAFTVisao(conexao).setVisible(true);
    }//GEN-LAST:event_jmGerarSaftVendasActionPerformed

    private void jMenuItem7ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuItem7ActionPerformed
    {//GEN-HEADEREND:event_jMenuItem7ActionPerformed
        iniciarProcessoAnulacao();

    }//GEN-LAST:event_jMenuItem7ActionPerformed

    private void jmProcessarReciboActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jmProcessarReciboActionPerformed

//        new ReciboVisao( cod_utilizador, this.conexao ).setVisible( true );
        new EmissaoRecibos(cod_utilizador, BDConexao.getInstancia()).setVisible(true);
    }//GEN-LAST:event_jmProcessarReciboActionPerformed

    private void jmUnidadesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jmUnidadesActionPerformed
        new UnidadeMedidasVisao(this, rootPaneCheckingEnabled).setVisible(true);
    }//GEN-LAST:event_jmUnidadesActionPerformed

    private void jmGavetasPrateleirasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jmGavetasPrateleirasActionPerformed
        new LocalVisao(this, rootPaneCheckingEnabled).setVisible(true);
    }//GEN-LAST:event_jmGavetasPrateleirasActionPerformed

    private void jmSolicitacaoComprasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jmSolicitacaoComprasActionPerformed
        try {

            new SolicitacaoComprasVisao(cod_utilizador, BDConexao.getInstancia()).setVisible(true);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }//GEN-LAST:event_jmSolicitacaoComprasActionPerformed

    private void jmAutorizacaoComprasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jmAutorizacaoComprasActionPerformed
        try {

            new AprovacaoCompraVisao(cod_utilizador, BDConexao.getInstancia()).setVisible(true);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }//GEN-LAST:event_jmAutorizacaoComprasActionPerformed

    private void jmEncomendasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jmEncomendasActionPerformed
        try {

            new EncomendaVisao(cod_utilizador, BDConexao.getInstancia()).setVisible(true);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }//GEN-LAST:event_jmEncomendasActionPerformed

    private void jmComprasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jmComprasActionPerformed
        try {

            new FornecedorOutroVisao(this, cod_utilizador, rootPaneCheckingEnabled, BDConexao.getInstancia()).setVisible(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }//GEN-LAST:event_jmComprasActionPerformed

    private void jmFamiliaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmFamiliaActionPerformed
    {//GEN-HEADEREND:event_jmFamiliaActionPerformed
        // TODO add your handling code here:
        new FamiliaVisao().setVisible(true);
    }//GEN-LAST:event_jmFamiliaActionPerformed

    private void jmSubFamiliaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmSubFamiliaActionPerformed
    {//GEN-HEADEREND:event_jmSubFamiliaActionPerformed
        // TODO add your handling code here:
        new CategoriasVisao(this.conexao).setVisible(true);
    }//GEN-LAST:event_jmSubFamiliaActionPerformed

    private void jmMarcaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmMarcaActionPerformed
    {//GEN-HEADEREND:event_jmMarcaActionPerformed
        // TODO add your handling code here:
        new MarcaVisao().setVisible(true);
    }//GEN-LAST:event_jmMarcaActionPerformed

    private void jmModeloActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmModeloActionPerformed
    {//GEN-HEADEREND:event_jmModeloActionPerformed
        // TODO add your handling code here:
        new ModeloVisao().setVisible(true);
    }//GEN-LAST:event_jmModeloActionPerformed

    private void jmGrupoActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmGrupoActionPerformed
    {//GEN-HEADEREND:event_jmGrupoActionPerformed
        // TODO add your handling code here:
        new GrupoVisao().setVisible(true);
    }//GEN-LAST:event_jmGrupoActionPerformed

    private void jMenuItem4ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuItem4ActionPerformed
    {//GEN-HEADEREND:event_jMenuItem4ActionPerformed
        // TODO add your handling code here:

        try {
            new ListarSaidasVasilhamesPorEntervaloData().setVisible(true);
        } catch (Exception e) {
        }
    }//GEN-LAST:event_jMenuItem4ActionPerformed

    private void jmListagemVasilhamesActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmListagemVasilhamesActionPerformed
    {//GEN-HEADEREND:event_jmListagemVasilhamesActionPerformed
        // TODO add your handling code here:

        new ListarVasilhamesStock().setVisible(true);
    }//GEN-LAST:event_jmListagemVasilhamesActionPerformed

    private void jMenuItem2ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuItem2ActionPerformed
    {//GEN-HEADEREND:event_jMenuItem2ActionPerformed
        // TODO add your handling code here:
        try {
            new ListarEntradasVasilhamesPorEntervaloData().setVisible(true);
        } catch (Exception e) {
        }
    }//GEN-LAST:event_jMenuItem2ActionPerformed

    private void jm_saida_vasilhameActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jm_saida_vasilhameActionPerformed
    {//GEN-HEADEREND:event_jm_saida_vasilhameActionPerformed
        // TODO add your handling code here:

        try {
            new SaidaVasilhameVisao(cod_utilizador).setVisible(true);
        } catch (Exception e) {
        }
    }//GEN-LAST:event_jm_saida_vasilhameActionPerformed

    private void jm_entrada_vasilhameActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jm_entrada_vasilhameActionPerformed
    {//GEN-HEADEREND:event_jm_entrada_vasilhameActionPerformed
        // TODO add your handling code here:

        try {
            new EntradaVasilhameVisao(this, rootPaneCheckingEnabled, cod_utilizador).setVisible(true);
        } catch (Exception e) {
        }
    }//GEN-LAST:event_jm_entrada_vasilhameActionPerformed

    private void jm_cadastro_vasilhameActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jm_cadastro_vasilhameActionPerformed
    {//GEN-HEADEREND:event_jm_cadastro_vasilhameActionPerformed
        // TODO add your handling code here:7
        new VasilhameVisao(cod_utilizador).setVisible(true);
    }//GEN-LAST:event_jm_cadastro_vasilhameActionPerformed

    private void jmImprimirPrecosActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmImprimirPrecosActionPerformed
    {//GEN-HEADEREND:event_jmImprimirPrecosActionPerformed
        // TODO add your handling code here:
        new ImprimirPrecoVisao(this.conexao).setVisible(true);
    }//GEN-LAST:event_jmImprimirPrecosActionPerformed

    private void jPercentagemDescontoActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jPercentagemDescontoActionPerformed
    {//GEN-HEADEREND:event_jPercentagemDescontoActionPerformed

        try {
            new PercentagemDesconto(this, rootPaneCheckingEnabled, cod_utilizador, BDConexao.getInstancia()).setVisible(true);
        } catch (SQLException ex) {
            Logger.getLogger(MenuPrincipalVisao.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jPercentagemDescontoActionPerformed

    private void jmProdutoActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmProdutoActionPerformed
    {//GEN-HEADEREND:event_jmProdutoActionPerformed
        try {
            // TODO add your handling code here:

            // new ProdutosVisao(this, rootPaneCheckingEnabled, cod_utilizador, this.conexao).setVisible(true);
            new visao.produto.ProdutosModernoVisao(this, rootPaneCheckingEnabled, cod_utilizador, this.conexao).setVisible(true);
        } catch (Exception ex) {
            Logger.getLogger(MenuPrincipalVisao.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jmProdutoActionPerformed

    private void jmCadastroClienteActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmCadastroClienteActionPerformed
    {//GEN-HEADEREND:event_jmCadastroClienteActionPerformed
        new ClienteVisao(this, rootPaneCheckingEnabled, BDConexao.getInstancia()).setVisible(true);
    }//GEN-LAST:event_jmCadastroClienteActionPerformed

    private void jmCadastroArmazemActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmCadastroArmazemActionPerformed
    {//GEN-HEADEREND:event_jmCadastroArmazemActionPerformed
        // TODO add your handling code here:
        new ArmazemVisao(cod_utilizador, this.conexao).setVisible(true);
    }//GEN-LAST:event_jmCadastroArmazemActionPerformed

    private void jmCadastroUsuarioActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmCadastroUsuarioActionPerformed
    {//GEN-HEADEREND:event_jmCadastroUsuarioActionPerformed
        // TODO add your handling code here:
        comercial.usuario.UtilizadoresVisao.abrir(); // novo formulário de utilizadores
    }//GEN-LAST:event_jmCadastroUsuarioActionPerformed

    private void jmTurnoActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmTurnoActionPerformed
    {//GEN-HEADEREND:event_jmTurnoActionPerformed
        // TODO add your handling code here:
        new TurnoVisao(cod_utilizador, BDConexao.getInstancia()).setVisible(true);
    }//GEN-LAST:event_jmTurnoActionPerformed

    private void jmReeprmirFacuraActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmReeprmirFacuraActionPerformed
    {//GEN-HEADEREND:event_jmReeprmirFacuraActionPerformed
        // TODO add your handling code here:

        new ReemprimirDocumentoVisao(this, rootPaneCheckingEnabled, BDConexao.getInstancia()).setVisible(true);


    }//GEN-LAST:event_jmReeprmirFacuraActionPerformed

    private void jmRelatorioPorFonecedorActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmRelatorioPorFonecedorActionPerformed
    {//GEN-HEADEREND:event_jmRelatorioPorFonecedorActionPerformed
        // TODO add your handling code here:
        new FornecedorRelatorioDiario(this.conexao).setVisible(true);
    }//GEN-LAST:event_jmRelatorioPorFonecedorActionPerformed

    private void jmVendaDetalhadasUsuariosActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmVendaDetalhadasUsuariosActionPerformed
    {//GEN-HEADEREND:event_jmVendaDetalhadasUsuariosActionPerformed
//        new ListarVendasDetalhadas( this.conexao ).setVisible(true);
        new ListarRelatorioVendaByIntervalo(this.conexao).setVisible(true);
    }//GEN-LAST:event_jmVendaDetalhadasUsuariosActionPerformed

    private void jmListarUsuarioActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmListarUsuarioActionPerformed
    {//GEN-HEADEREND:event_jmListarUsuarioActionPerformed
        // TODO add your handling code here:

        new ListaUsuarioVisao().setVisible(true);
    }//GEN-LAST:event_jmListarUsuarioActionPerformed

    private void jmProdutosActualizarActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmProdutosActualizarActionPerformed
    {//GEN-HEADEREND:event_jmProdutosActualizarActionPerformed

        try {
            // TODO add your handling code here
            new ListarProdutosAcomprar(cod_utilizador, BDConexao.getInstancia()).setVisible(true);

        } catch (SQLException ex) {
            Logger.getLogger(MenuPrincipalVisao.class.getName()).log(Level.SEVERE, null, ex);
        }

    }//GEN-LAST:event_jmProdutosActualizarActionPerformed

    private void jmListagensTodosProdutosActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmListagensTodosProdutosActionPerformed
    {//GEN-HEADEREND:event_jmListagensTodosProdutosActionPerformed
        // TODO add your handling code here:

        new ListarProdutosVisao(cod_utilizador).setVisible(true);
    }//GEN-LAST:event_jmListagensTodosProdutosActionPerformed

    private void jmRelatorioDiarioTodasVendasTempoRealActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmRelatorioDiarioTodasVendasTempoRealActionPerformed
    {//GEN-HEADEREND:event_jmRelatorioDiarioTodasVendasTempoRealActionPerformed
        // TODO add your handling code here:
        new RelatorioVendaEmTempoRealVisao(this.conexao).setVisible(true);
    }//GEN-LAST:event_jmRelatorioDiarioTodasVendasTempoRealActionPerformed

    private void jmRelatorioDiarioActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmRelatorioDiarioActionPerformed
    {//GEN-HEADEREND:event_jmRelatorioDiarioActionPerformed

        try {
            // TODO add your handling code here:
            new ListarRelatorioDiario(cod_utilizador, BDConexao.getInstancia()).setVisible(true);
        } catch (SQLException ex) {
            Logger.getLogger(MenuPrincipalVisao.class.getName()).log(Level.SEVERE, null, ex);
        }

    }//GEN-LAST:event_jmRelatorioDiarioActionPerformed

    private void jmRelatorioVendasPorUsuarioDataActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmRelatorioVendasPorUsuarioDataActionPerformed
    {//GEN-HEADEREND:event_jmRelatorioVendasPorUsuarioDataActionPerformed
        // TODO add your handling code here:
        new ListarVendasByUsuarios(cod_utilizador, BDConexao.getInstancia()).setVisible(true);
    }//GEN-LAST:event_jmRelatorioVendasPorUsuarioDataActionPerformed

    private void jmTodasVendasActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmTodasVendasActionPerformed
    {//GEN-HEADEREND:event_jmTodasVendasActionPerformed

        try {
            new comercial.relatorios.VendasGeraisVisao(this.conexao, cod_utilizador).setVisible(true);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }//GEN-LAST:event_jmTodasVendasActionPerformed

    private void jmMapaExistenciaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jmMapaExistenciaActionPerformed
        // TODO add your handling code here:
        new MapaExistenciaVisao(cod_utilizador, BDConexao.getInstancia()).setVisible(true);
    }//GEN-LAST:event_jmMapaExistenciaActionPerformed

    private void jmRelatoriosSaidasProdutosPorDatasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jmRelatoriosSaidasProdutosPorDatasActionPerformed
        // TODO add your handling code here:
        //        new ListarSaidasByUsuarios().setVisible(true);
        new ListarRelatorioSaidaByIntervalo(this.conexao).setVisible(true);
    }//GEN-LAST:event_jmRelatoriosSaidasProdutosPorDatasActionPerformed

    private void jmAnulamentoSaidasProdutosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jmAnulamentoSaidasProdutosActionPerformed
        new AnulamentoSaidasProdutosVisao(this, rootPaneCheckingEnabled, BDConexao.getInstancia()).setVisible(true);
    }//GEN-LAST:event_jmAnulamentoSaidasProdutosActionPerformed

    private void jmReimprimirSaidasProdutosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jmReimprimirSaidasProdutosActionPerformed
        new ReimprimirSaidasProdutos(this.conexao).setVisible(true);
    }//GEN-LAST:event_jmReimprimirSaidasProdutosActionPerformed

    private void jmRelatorioNotasCreditoActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmRelatorioNotasCreditoActionPerformed
    {//GEN-HEADEREND:event_jmRelatorioNotasCreditoActionPerformed
        new ListarRelatorioNotasCredito(this.conexao).setVisible(true);
    }//GEN-LAST:event_jmRelatorioNotasCreditoActionPerformed

    private void jMenuItem8ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuItem8ActionPerformed
    {//GEN-HEADEREND:event_jMenuItem8ActionPerformed
        comercial.usuario.AlterarSenhaVisao.abrir( usuarioDao.findTbUsuario(cod_utilizador), false );
    }//GEN-LAST:event_jMenuItem8ActionPerformed

    private void jmRelatorioFormaPagamentoActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmRelatorioFormaPagamentoActionPerformed
    {//GEN-HEADEREND:event_jmRelatorioFormaPagamentoActionPerformed

        try {
            new ListarRelatorioFormaPagamento(BDConexao.getInstancia(), this.cod_utilizador).setVisible(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }//GEN-LAST:event_jmRelatorioFormaPagamentoActionPerformed

    private void jmRelatorioVendasPorClienteDataActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmRelatorioVendasPorClienteDataActionPerformed
    {//GEN-HEADEREND:event_jmRelatorioVendasPorClienteDataActionPerformed
        new ListarVendasByClientes(cod_utilizador, BDConexao.getInstancia()).setVisible(true);
    }//GEN-LAST:event_jmRelatorioVendasPorClienteDataActionPerformed

    private void jmVendaDetalhadasClientesActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmVendaDetalhadasClientesActionPerformed
    {//GEN-HEADEREND:event_jmVendaDetalhadasClientesActionPerformed
        new ListarVendasDetalhadasClientes(this.conexao).setVisible(true);
    }//GEN-LAST:event_jmVendaDetalhadasClientesActionPerformed

    private void jmRelatorioTodosServicosActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmRelatorioTodosServicosActionPerformed
    {//GEN-HEADEREND:event_jmRelatorioTodosServicosActionPerformed
        new ListarServicosVisao(cod_utilizador, BDConexao.getInstancia()).setVisible(true);
    }//GEN-LAST:event_jmRelatorioTodosServicosActionPerformed

    private void jmRelatorioAcertoStockActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmRelatorioAcertoStockActionPerformed
    {//GEN-HEADEREND:event_jmRelatorioAcertoStockActionPerformed
//        relatorioAcertoStockVisualizar();
        new RelatorioAcertoStock(cod_utilizador, this.conexao).setVisible(true);
    }//GEN-LAST:event_jmRelatorioAcertoStockActionPerformed

    private void jmHistoricoBonusEmpresaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmHistoricoBonusEmpresaActionPerformed
    {//GEN-HEADEREND:event_jmHistoricoBonusEmpresaActionPerformed
        exibirRElatorioBonus();
    }//GEN-LAST:event_jmHistoricoBonusEmpresaActionPerformed

    private void jmRelatorioComprasPorFornecedorActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmRelatorioComprasPorFornecedorActionPerformed
    {//GEN-HEADEREND:event_jmRelatorioComprasPorFornecedorActionPerformed
        new ListarRelatorioCompra(this.conexao).setVisible(true);
    }//GEN-LAST:event_jmRelatorioComprasPorFornecedorActionPerformed

    private void jmReeprmirCompraActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmReeprmirCompraActionPerformed
    {//GEN-HEADEREND:event_jmReeprmirCompraActionPerformed
        new ReemprimirCompraVisao(this, rootPaneCheckingEnabled).setVisible(true);
    }//GEN-LAST:event_jmReeprmirCompraActionPerformed

    private void jMenuItem13ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuItem13ActionPerformed
    {//GEN-HEADEREND:event_jMenuItem13ActionPerformed
        iniciarProcessoAnulacaoCompras();
    }//GEN-LAST:event_jMenuItem13ActionPerformed

    private void jMenuItem6ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuItem6ActionPerformed
    {//GEN-HEADEREND:event_jMenuItem6ActionPerformed
        new ListarRelatorioNotasCreditosCompra().setVisible(true);
    }//GEN-LAST:event_jMenuItem6ActionPerformed

    private void jmRelatorioQTDCompradosActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmRelatorioQTDCompradosActionPerformed
    {//GEN-HEADEREND:event_jmRelatorioQTDCompradosActionPerformed
        try {
            // TODO add your handling code here:
            new ListarRelatorioComprasDiario(cod_utilizador, BDConexao.getInstancia()).setVisible(true);
        } catch (SQLException ex) {
            Logger.getLogger(MenuPrincipalVisao.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jmRelatorioQTDCompradosActionPerformed

    private void btnProdutosEspiradosActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_btnProdutosEspiradosActionPerformed
    {//GEN-HEADEREND:event_btnProdutosEspiradosActionPerformed
        // TODO add your handling code here:
        mostrarNumeroDeprodutosExpirados();
        new ProdutosExpiradosVisao(this, true).setVisible(true);
    }//GEN-LAST:event_btnProdutosEspiradosActionPerformed

    private void jmNotaLevantamentoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jmNotaLevantamentoActionPerformed
        // TODO add your handling code here:
        new NotaLevantamentoVisao(cod_utilizador, this.conexao).setVisible(true);
    }//GEN-LAST:event_jmNotaLevantamentoActionPerformed

    private void jmFrontOfficeActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmFrontOfficeActionPerformed
    {//GEN-HEADEREND:event_jmFrontOfficeActionPerformed
        // TODO add your handling code here:
        new FrontOfficeVisao(cod_utilizador, BDConexao.getInstancia()).setVisible(true);
//        new PosVisao("", cod_utilizador, this.conexao ).co( true );
    }//GEN-LAST:event_jmFrontOfficeActionPerformed

    private void jmTransferenciaArmazemActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmTransferenciaArmazemActionPerformed
    {//GEN-HEADEREND:event_jmTransferenciaArmazemActionPerformed
        // TODO add your handling code here:
        new TranferenciaArmazemVisao(cod_utilizador, BDConexao.getInstancia()).setVisible(true);
    }//GEN-LAST:event_jmTransferenciaArmazemActionPerformed

    private void jMenuItemGestaoCreditosActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuItemGestaoCreditosActionPerformed
    {//GEN-HEADEREND:event_jMenuItemGestaoCreditosActionPerformed
        new GestaoCreditos(this.cod_utilizador).setVisible(true);
    }//GEN-LAST:event_jMenuItemGestaoCreditosActionPerformed

    private void jmSaidasProdutosActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmSaidasProdutosActionPerformed
    {//GEN-HEADEREND:event_jmSaidasProdutosActionPerformed
        try {

            new SaidaProdutoVisao(cod_utilizador, BDConexao.getInstancia()).setVisible(true);

        } catch (Exception ex) {
            ex.printStackTrace();
            Logger.getLogger(MenuPrincipalVisao.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jmSaidasProdutosActionPerformed

    private void jMenuItemRectificacaoActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuItemRectificacaoActionPerformed
    {//GEN-HEADEREND:event_jMenuItemRectificacaoActionPerformed
        try {
            new NotasCreditoParcialVisao(cod_utilizador, BDConexao.getInstancia()).setVisible(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }//GEN-LAST:event_jMenuItemRectificacaoActionPerformed

    private void jmListagensTodosProdutoComDescontoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jmListagensTodosProdutoComDescontoActionPerformed
        // TODO add your handling code here:

        new ListagemTodosProdutosComDesconto(this.conexao);
    }//GEN-LAST:event_jmListagensTodosProdutoComDescontoActionPerformed

    private void jmListaClientesActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmListaClientesActionPerformed
    {//GEN-HEADEREND:event_jmListaClientesActionPerformed

        // TODO add your handling code here
        new ListaClientes(this.conexao);

    }//GEN-LAST:event_jmListaClientesActionPerformed

    private void jmReeprmirNotaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmReeprmirNotaActionPerformed
    {//GEN-HEADEREND:event_jmReeprmirNotaActionPerformed
        new ReemprimirNotaVisao(this, rootPaneCheckingEnabled, BDConexao.getInstancia()).setVisible(true);
    }//GEN-LAST:event_jmReeprmirNotaActionPerformed

    private void jMenuConfiguracoesSistemaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuConfiguracoesSistemaActionPerformed
    {//GEN-HEADEREND:event_jMenuConfiguracoesSistemaActionPerformed
        new ConfiguracoesVisao(this, rootPaneCheckingEnabled, BDConexao.getInstancia()).setVisible(true);
    }//GEN-LAST:event_jMenuConfiguracoesSistemaActionPerformed

    private void jmEstornosActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmEstornosActionPerformed
    {//GEN-HEADEREND:event_jmEstornosActionPerformed
        try {

            new EstornoVisao(cod_utilizador, BDConexao.getInstancia()).setVisible(true);

        } catch (Exception ex) {
            ex.printStackTrace();
            Logger.getLogger(MenuPrincipalVisao.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jmEstornosActionPerformed

    private void jMenuItemRelatorioQuebrasActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuItemRelatorioQuebrasActionPerformed
    {//GEN-HEADEREND:event_jMenuItemRelatorioQuebrasActionPerformed
        new ListarRelatorioQuebras(this.conexao).setVisible(true);
    }//GEN-LAST:event_jMenuItemRelatorioQuebrasActionPerformed

    private void jmReactivarProdutosActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmReactivarProdutosActionPerformed
    {//GEN-HEADEREND:event_jmReactivarProdutosActionPerformed
        try {
            // TODO add your handling code here:

            new ReactivarProdutosVisao(this, rootPaneCheckingEnabled, cod_utilizador, this.conexao).setVisible(true);
        } catch (Exception ex) {
            Logger.getLogger(MenuPrincipalVisao.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jmReactivarProdutosActionPerformed

    private void jcbAlteracaoGuiaTransporteActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbAlteracaoGuiaTransporteActionPerformed
    {//GEN-HEADEREND:event_jcbAlteracaoGuiaTransporteActionPerformed
        try {
            new AlteracaoGuiaTransporteVisao(this.cod_utilizador, BDConexao.getInstancia()).setVisible(true);
        } catch (SQLException ex) {
            Logger.getLogger(MenuPrincipalVisao.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jcbAlteracaoGuiaTransporteActionPerformed

    private void jcbConverterGuiaTransporteDocumentoActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbConverterGuiaTransporteDocumentoActionPerformed
    {//GEN-HEADEREND:event_jcbConverterGuiaTransporteDocumentoActionPerformed
        try {
            new ConverterGuiaFacturaVisao(this.cod_utilizador, BDConexao.getInstancia()).setVisible(true);
        } catch (SQLException ex) {
            Logger.getLogger(MenuPrincipalVisao.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jcbConverterGuiaTransporteDocumentoActionPerformed

    private void jMenuItemRelatorioQtdDetalhadoActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuItemRelatorioQtdDetalhadoActionPerformed
    {//GEN-HEADEREND:event_jMenuItemRelatorioQtdDetalhadoActionPerformed
        try {
            new ListarRelatorioDiarioByQtdDetalhado(cod_utilizador, this.conexao).setVisible(administrador);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }//GEN-LAST:event_jMenuItemRelatorioQtdDetalhadoActionPerformed

    private void jmGerarSaftComprasActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmGerarSaftComprasActionPerformed
    {//GEN-HEADEREND:event_jmGerarSaftComprasActionPerformed
        new FicheiroSAFTCompraVisao(conexao).setVisible(true);
    }//GEN-LAST:event_jmGerarSaftComprasActionPerformed

    private void jMenuItemRelatorioMensalActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuItemRelatorioMensalActionPerformed
    {//GEN-HEADEREND:event_jMenuItemRelatorioMensalActionPerformed
        new RelatorioMensal(conexao).setVisible(true);
    }//GEN-LAST:event_jMenuItemRelatorioMensalActionPerformed

    private void jcbRelatorioTransferenciaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbRelatorioTransferenciaActionPerformed
    {//GEN-HEADEREND:event_jcbRelatorioTransferenciaActionPerformed
        new RelatorioTransferenciaArmazem(cod_utilizador, BDConexao.getInstancia()).setVisible(true);
    }//GEN-LAST:event_jcbRelatorioTransferenciaActionPerformed

    private void jcbRelatorioMensalClientesVipsActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbRelatorioMensalClientesVipsActionPerformed
    {//GEN-HEADEREND:event_jcbRelatorioMensalClientesVipsActionPerformed

        // TODO add your handling code here:

    }//GEN-LAST:event_jcbRelatorioMensalClientesVipsActionPerformed

    private void jMenuItemEntradasProdutosActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuItemEntradasProdutosActionPerformed
    {//GEN-HEADEREND:event_jMenuItemEntradasProdutosActionPerformed
        try {
            new EntradaProdutoVisao(this, true, cod_utilizador, "", BDConexao.getInstancia()).setVisible(true);
        } catch (SQLException ex) {
            Logger.getLogger(MenuPrincipalVisao.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jMenuItemEntradasProdutosActionPerformed

    private void jMenuItemConsultasActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuItemConsultasActionPerformed
    {//GEN-HEADEREND:event_jMenuItemConsultasActionPerformed
        new ListarRelatorioVendaConsultaRestaurante(conexao).setVisible(true);
    }//GEN-LAST:event_jMenuItemConsultasActionPerformed

    private void jcbAnulamentoEntradasProdutosActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbAnulamentoEntradasProdutosActionPerformed
    {//GEN-HEADEREND:event_jcbAnulamentoEntradasProdutosActionPerformed
        new AnulamentoEntradaVisao(this, administrador).setVisible(true);
    }//GEN-LAST:event_jcbAnulamentoEntradasProdutosActionPerformed

    private void jmVerLogsActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jmVerLogsActionPerformed
    {//GEN-HEADEREND:event_jmVerLogsActionPerformed
        if (!ehAdministrador()) {
            util.ui.Mensagem.showMessageDialog(this, "O registo de actividades só está disponível para administradores.",
                    "Ver Logs", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            visao.log.LogActividadeVisao janela = new visao.log.LogActividadeVisao(conexao);
            janela.setVisible(true);
            janela.toFront();
        } catch (Throwable e) {
            // erro visível ao utilizador (antes só aparecia na consola)
            e.printStackTrace();
            util.ui.Mensagem.showMessageDialog(this,
                    "Não foi possível abrir o Registo de Actividades:\n" + e,
                    "Ver Logs", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_jmVerLogsActionPerformed

    private void jMenuItemRelatorioDeEntradasActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuItemRelatorioDeEntradasActionPerformed
    {//GEN-HEADEREND:event_jMenuItemRelatorioDeEntradasActionPerformed
        new ListarRelatorioEntradaByIntervalo(this.conexao).setVisible(true);
    }//GEN-LAST:event_jMenuItemRelatorioDeEntradasActionPerformed

    private void jMenuItemCancelamentoEntradasActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuItemCancelamentoEntradasActionPerformed
    {//GEN-HEADEREND:event_jMenuItemCancelamentoEntradasActionPerformed
        new AnulamentoEntradaVisao(this, administrador).setVisible(true);
    }//GEN-LAST:event_jMenuItemCancelamentoEntradasActionPerformed

    private void jcbAcertoStockMassaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbAcertoStockMassaActionPerformed
    {//GEN-HEADEREND:event_jcbAcertoStockMassaActionPerformed

//        int idDoUsuarioLogado = usuarioLogado.getCodigo(); // obténs do objecto de login
//        AcertoStockEmMassaVisao dlg = new AcertoStockEmMassaVisao( mainFrame, true, idDoUsuarioLogado );
//        dlg.setVisible( true );
        new AcertoStockEmMassaVisao(this, administrador, ERROR, YYYYMMDD_HHMMSS, BDConexao.getInstancia()).setVisible(true);

    }//GEN-LAST:event_jcbAcertoStockMassaActionPerformed

    private void jcbActualizacaoPrecosActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbActualizacaoPrecosActionPerformed
    {//GEN-HEADEREND:event_jcbActualizacaoPrecosActionPerformed
        // TODO add your handling code here:
        new DefinirPrecoEmMassaVisao(this, administrador, cod_utilizador, YYYYMMDD_HHMMSS).setVisible(true);
    }//GEN-LAST:event_jcbActualizacaoPrecosActionPerformed

    private void jcbCardexActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jcbCardexActionPerformed
    {//GEN-HEADEREND:event_jcbCardexActionPerformed
        // TODO add your handling code here:
        new CardexVisao(this, administrador, cod_utilizador, YYYYMMDD_HHMMSS, BDConexao.getInstancia()).setVisible(true);
    }//GEN-LAST:event_jcbCardexActionPerformed

    private void operacaoInverterIvaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_operacaoInverterIvaActionPerformed
    {//GEN-HEADEREND:event_operacaoInverterIvaActionPerformed
        FrmAplicarIvaPrecos frm = new FrmAplicarIvaPrecos(conexao);
        frm.setVisible(true);
    }//GEN-LAST:event_operacaoInverterIvaActionPerformed

    private void jMenuItem5ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuItem5ActionPerformed
    {//GEN-HEADEREND:event_jMenuItem5ActionPerformed
        new FrmRelatorioVendasMes().setVisible(true);
    }//GEN-LAST:event_jMenuItem5ActionPerformed

    private void jMenuItem10ActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jMenuItem10ActionPerformed
    {//GEN-HEADEREND:event_jMenuItem10ActionPerformed

//        new ConfiguracaoMultasVisao( cod_utilizador,BDConexao.getInstancia() ).setVisible( true );
        if (comercial.mensalidade.Mensalidades.activo()) {
            // regras novas: % ou valor fixo, base de contagem, serviço da multa
            comercial.mensalidade.ConfigMultasVisao.abrir(this, BDConexao.getInstancia());
            return;
        }
        new ConfiguracaoMultasVisao(cod_utilizador, WIDTH, id_armazem, BDConexao.getInstancia()).setVisible(true);


    }//GEN-LAST:event_jMenuItem10ActionPerformed

    private void jMenuItem11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem11ActionPerformed
        new FrmSaftInventario().setVisible(true);
    }//GEN-LAST:event_jMenuItem11ActionPerformed

    private void jMenuItem1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem1ActionPerformed
        FrmProdutosRepetidos frm
                = new FrmProdutosRepetidos(
                        null,
                        true
                );

        frm.setVisible(true);
    }//GEN-LAST:event_jMenuItem1ActionPerformed

    private void jMenuItem12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem12ActionPerformed
        FrmActualizarCodigosProduto frm
                = new FrmActualizarCodigosProduto(
                        null,
                        true
                );

        frm.setVisible(true);
    }//GEN-LAST:event_jMenuItem12ActionPerformed

    private void jMenuItem16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem16ActionPerformed
        new FrmLotesAExpirar(conexao).setVisible(true);
    }//GEN-LAST:event_jMenuItem16ActionPerformed

    private void jMenuItem14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem14ActionPerformed

        try {

            VendasController vendasController = new VendasController(conexao);
            vendasController.atualizarTotalVenda();

            // TODO add your handling code here:
            new ListarRelatorioDeVendasDiarias(cod_utilizador, BDConexao.getInstancia()).setVisible(true);
        } catch (SQLException ex) {
            Logger.getLogger(MenuPrincipalFarmaciaVisao.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jMenuItem14ActionPerformed

    private void jMenuItem15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem15ActionPerformed

        new RelatorioMovimentoStockVisao().setVisible(true);

    }//GEN-LAST:event_jMenuItem15ActionPerformed

    private void jMenuItem17ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem17ActionPerformed
        new InventariosVisao().setVisible(true);
    }//GEN-LAST:event_jMenuItem17ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(MenuPrincipalVisao.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MenuPrincipalVisao.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MenuPrincipalVisao.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MenuPrincipalVisao.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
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
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                //new MenuPrincipalVisao().setVisible(true);
            }
        });
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnProdutosEspirados;
    private javax.swing.JMenuItem jDadosEmpresa;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenu jMenu3;
    private javax.swing.JMenu jMenu4;
    private javax.swing.JMenu jMenu5;
    private javax.swing.JMenu jMenu6;
    private javax.swing.JMenu jMenu7;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuConfiguracoesSistema;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JMenuItem jMenuItem10;
    private javax.swing.JMenuItem jMenuItem11;
    private javax.swing.JMenuItem jMenuItem12;
    private javax.swing.JMenuItem jMenuItem13;
    private javax.swing.JMenuItem jMenuItem14;
    private javax.swing.JMenuItem jMenuItem15;
    private javax.swing.JMenuItem jMenuItem16;
    private javax.swing.JMenuItem jMenuItem17;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JMenuItem jMenuItem4;
    private javax.swing.JMenuItem jMenuItem5;
    private javax.swing.JMenuItem jMenuItem6;
    private javax.swing.JMenuItem jMenuItem7;
    private javax.swing.JMenuItem jMenuItem8;
    private javax.swing.JMenuItem jMenuItem9;
    private javax.swing.JMenuItem jMenuItemCancelamentoEntradas;
    private javax.swing.JMenuItem jMenuItemConsultas;
    private javax.swing.JMenuItem jMenuItemEntradasProdutos;
    private javax.swing.JMenuItem jMenuItemGestaoCreditos;
    private javax.swing.JMenuItem jMenuItemRectificacao;
    private javax.swing.JMenuItem jMenuItemRelatorioDeEntradas;
    private javax.swing.JMenuItem jMenuItemRelatorioMensal;
    private javax.swing.JMenuItem jMenuItemRelatorioQtdDetalhado;
    private javax.swing.JMenuItem jMenuItemRelatorioQuebras;
    private javax.swing.JMenuItem jPercentagemDesconto;
    private javax.swing.JPopupMenu.Separator jSeparator9;
    private javax.swing.JPopupMenu.Separator jSeparatorLogs;
    private javax.swing.JMenuItem jcbAcertoStockMassa;
    private javax.swing.JMenuItem jcbActualizacaoPrecos;
    private javax.swing.JMenuItem jcbAlteracaoGuiaTransporte;
    private javax.swing.JMenuItem jcbAnulamentoEntradasProdutos;
    private javax.swing.JMenuItem jcbCardex;
    private javax.swing.JMenuItem jcbConverterGuiaTransporteDocumento;
    private javax.swing.JMenuItem jcbRelatorioMensalClientesVips;
    private javax.swing.JMenuItem jcbRelatorioTransferencia;
    private javax.swing.JMenuItem jmAcertoStock;
    private javax.swing.JMenuItem jmAnulamentoSaidasProdutos;
    private javax.swing.JMenuItem jmAutorizacaoCompras;
    private javax.swing.JMenuItem jmCadastroArmazem;
    private javax.swing.JMenuItem jmCadastroCliente;
    private javax.swing.JMenuItem jmCadastroUsuario;
    private javax.swing.JMenuItem jmCompras;
    private javax.swing.JMenuItem jmEncomendas;
    private javax.swing.JMenuItem jmEstornos;
    private javax.swing.JMenuItem jmFamilia;
    public static javax.swing.JMenuItem jmFrontOffice;
    private javax.swing.JMenuItem jmGavetasPrateleiras;
    private javax.swing.JMenuItem jmGerarSaftCompras;
    private javax.swing.JMenuItem jmGerarSaftVendas;
    private javax.swing.JMenuItem jmGrupo;
    private javax.swing.JMenuItem jmHistoricoBonusEmpresa;
    private javax.swing.JMenuItem jmImprimirPrecos;
    private javax.swing.JMenuItem jmListaClientes;
    private javax.swing.JMenuItem jmListagemVasilhames;
    private javax.swing.JMenuItem jmListagensTodosProdutoComDesconto;
    private javax.swing.JMenuItem jmListagensTodosProdutos;
    private javax.swing.JMenuItem jmListarUsuario;
    private javax.swing.JMenuItem jmMapaExistencia;
    private javax.swing.JMenuItem jmMarca;
    private javax.swing.JMenuItem jmModelo;
    private javax.swing.JMenuItem jmNotaLevantamento;
    private javax.swing.JMenu jmNotas;
    private javax.swing.JMenu jmNotasCreditoCompra;
    private javax.swing.JMenuItem jmPermissao;
    private javax.swing.JMenuItem jmProcessarRecibo;
    private javax.swing.JMenuItem jmProduto;
    private javax.swing.JMenuItem jmProdutosActualizar;
    private javax.swing.JMenuItem jmReactivarProdutos;
    private javax.swing.JMenuItem jmReeprmirCompra;
    private javax.swing.JMenuItem jmReeprmirFacura;
    private javax.swing.JMenuItem jmReeprmirNota;
    private javax.swing.JMenuItem jmReimprimirSaidasProdutos;
    private javax.swing.JMenuItem jmRelatorioAcertoStock;
    private javax.swing.JMenuItem jmRelatorioComprasPorFornecedor;
    private javax.swing.JMenuItem jmRelatorioDiario;
    private javax.swing.JMenuItem jmRelatorioDiarioTodasVendasTempoReal;
    private javax.swing.JMenuItem jmRelatorioFormaPagamento;
    private javax.swing.JMenuItem jmRelatorioNotasCredito;
    private javax.swing.JMenuItem jmRelatorioPorFonecedor;
    private javax.swing.JMenuItem jmRelatorioQTDComprados;
    private javax.swing.JMenuItem jmRelatorioTodosServicos;
    private javax.swing.JMenuItem jmRelatorioVendasPorClienteData;
    private javax.swing.JMenuItem jmRelatorioVendasPorUsuarioData;
    private javax.swing.JMenuItem jmRelatoriosSaidasProdutosPorDatas;
    private javax.swing.JMenuItem jmSaidasProdutos;
    private javax.swing.JMenuItem jmSolicitacaoCompras;
    private javax.swing.JMenuItem jmSubFamilia;
    private javax.swing.JMenuItem jmTodasVendas;
    private javax.swing.JMenuItem jmTransferenciaArmazem;
    private javax.swing.JMenuItem jmTurno;
    private javax.swing.JMenuItem jmUnidades;
    private javax.swing.JMenu jmVasilhame;
    private javax.swing.JMenuItem jmVenda;
    private javax.swing.JMenuItem jmVendaDetalhadasClientes;
    private javax.swing.JMenuItem jmVendaDetalhadasUsuarios;
    private javax.swing.JMenuItem jmVerLogs;
    private javax.swing.JMenuItem jm_cadastro_vasilhame;
    private javax.swing.JMenuItem jm_entrada_vasilhame;
    private javax.swing.JMenuItem jm_saida_vasilhame;
    private javax.swing.JMenu jmenuRelatorios;
    private javax.swing.JLabel lb_nome_usuario;
    private javax.swing.JMenuItem operacaoInverterIva;
    // End of variables declaration//GEN-END:variables

    private void emitirNotaCreditoDebito() {
        try {
            new NotasCreditoDebitoVisao(cod_utilizador, this.conexao).setVisible(true);
        } catch (SQLException ex) {
            Logger.getLogger(MenuPrincipalVisao.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void iniciarProcessoAnulacao() {
        try {
            new NotasCreditoDebitoAnulacaoVisao(cod_utilizador, this.conexao).setVisible(true);
        } catch (SQLException ex) {
            Logger.getLogger(MenuPrincipalVisao.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void iniciarProcessoRectificacao() {
        try {
            new NotasCreditoRetificacaoVisao(cod_utilizador, this.conexao).setVisible(true);
        } catch (SQLException ex) {
            Logger.getLogger(MenuPrincipalVisao.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void iniciarProcessoAnulacaoCompras() {
        try {
            new NotasCreditoDebitoAnulacaoComprasVisao(cod_utilizador, this.conexao).setVisible(true);
        } catch (SQLException ex) {
            Logger.getLogger(MenuPrincipalVisao.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void relatorioAcertoStockVisualizar() {
        new AcertoStockHistoricoVisualizarJFrame().setVisible(true);
    }

    private void exibirRElatorioBonus() {
        new RelatorioBonusVisao(cod_utilizador).setVisible(true);
    }

    private void mostrarNumeroDeprodutosExpirados() {
        List<TbProduto> listProdutos = new ProdutoDao(emf).getAllProdutosExpirados();
        btnProdutosEspirados.setText((listProdutos.isEmpty() ? "0" : String.valueOf(listProdutos.size())));
    }

    private void setArmazem(String armazem) {
        if (!armazem.equalsIgnoreCase("Multi_armazem")) {
            jmTransferenciaArmazem.setVisible(false);
//            jmFrontOffice.setVisible( false );

        } else {
            jmTransferenciaArmazem.setVisible(true);
//            jmFrontOffice.setVisible( true );

        }
    }

    private void activar_opcoes() {

        if (cod_utilizador == 15) {
            operacaoInverterIva.setVisible(true);

        } else {
            operacaoInverterIva.setVisible(false);
        }

    }

    public static void fazerBackupAgora() {
        String data = new SimpleDateFormat(YYYYMMDD_HHMMSS).format(new Date());
//        String rodar_camando = "cmd /c mysqldump -uroot -pDoV90x?# --dump-date --triggers --tables --routines --skip-quote-names --compact --skip-opt --skip-set-charset --hex-blob kitanda_db > \"..\\BD_BACKUP\\_database_backup_" + data + ".sql\"";
        String rodar_camando = "cmd /c mysqldump --single-transaction -uroot -pDoV90x?# --dump-date --triggers --add-drop-database --routines --skip-quote-names --skip-set-charset --add-locks --disable-keys --databases kitanda_db > \"..\\BD_BACKUP\\_database_backup_" + data + ".sql\"";
//String rodar_camando = "cmd /c mysqldump --single-transaction=TRUE -uroot -pDoV90x?# --dump-date --triggers --add-drop-database  --routines --skip-quote-names --compact --skip-opt --skip-set-charset --hex-blob --add-locks --disable-keys --lock-tables  --databases kitanda_db > \"..\\BD_BACKUP\\_database_backup_" + data + ".sql\"";
        Process rodarComandoWindows = rodarComandoWindows(rodar_camando, true);

//        util.ui.Mensagem.showMessageDialog( null, "Backup realizado com sucesso! ", "Notificação", JOptionPane.INFORMATION_MESSAGE );
        System.err.println("Backup realizado com sucesso! ");

    }

}
