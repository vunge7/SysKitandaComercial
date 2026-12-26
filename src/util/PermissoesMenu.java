package util;

import dao.ItemPermissaoDao;
import dao.PermissaoDao;
import dao.UsuarioDao;
import entity.TbItemPermissao;
import entity.TbPermissao;
import entity.TbUsuario;
import java.awt.Component;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.AbstractButton;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;

/**
 * Permissões das opções dos menus que antes ficavam sempre disponíveis
 * (Inventário, Consultas, Desactivar Produtos, Validade, SAFT de inventário,
 * Multas, Espelho da BD, Fechos e Envios, relatórios novos...).
 *
 * Regra: um utilizador sem permissões só tem "Alteração da Senha", "Sobre" e
 * "Sair". Cada opção listada aqui só fica activa se o utilizador tiver a
 * permissão com a mesma descrição (ecrã Permissões, separador "Outras opções").
 *
 * As descrições novas são criadas em tb_permissao na primeira vez; nessa
 * altura são dadas aos administradores que já existem, para não perderem
 * opções que usavam. Utilizadores novos ficam sem elas até lhes serem dadas.
 */
public final class PermissoesMenu
{

    // ---- descrições (tb_permissao.descricao) ----
    public static final String VENDAS_CLIENTE = "Vendas por Cliente (tabela e mapa)";
    public static final String DEVEDORES = "Controlo de Devedores";
    public static final String RELATORIO_MULTAS = "Relatório de Multas";
    public static final String CONTROLO_MOVIMENTOS = "Controlo Movimentos";
    public static final String INVENTARIO = "Inventario";
    public static final String RESUMO_VENDAS = "Relatório Resumido de Vendas";
    public static final String RELATORIO_MENSALIDADES = "Relatório Mensalidades";
    public static final String CONSULTAS = "Consultas";
    public static final String DESACTIVAR_PRODUTOS = "Desactivar Produtos";
    public static final String ACTUALIZAR_CODIGOS = "Actualizar Codigos";
    public static final String VALIDADE = "Validade de Produtos";
    public static final String SAFT_INVENTARIO = "Gerar SAFT de Inventário";
    public static final String CONFIGURAR_MULTA = "Configurar Multa";
    public static final String ESPELHO = "Espelho da Base de Dados";
    public static final String ESTADO_CLIENTES = "Estado dos Clientes (Mensalidades)";
    public static final String INSCRICOES = "Inscrições e Reactivações";
    public static final String FECHOS = "Gestão de Fechos de Caixa";
    public static final String ENVIO_EMAIL = "Relatórios por E-mail";
    public static final String ENVIO_WHATSAPP = "Relatórios por WhatsApp";
    public static final String DESPACHO = "Despacho";
    public static final String FICHA_TECNICA = "Ficha Técnica";
    public static final String ENTRADAS_PRATOS = "Entradas de Pratos";
    public static final String CRIAR_PRATOS = "Criar Pratos";
    public static final String CRIAR_INGREDIENTES = "Criar Ingredientes";
    // já existiam em tb_permissao e no ecrã de permissões, mas alguns menus não as aplicavam
    public static final String GUIA_TRANSPORTE = "Guia Transporte";
    public static final String ALTERACAO_GUIA = "Alteração da Guia Transporte";
    public static final String CONVERTER_GUIA = "Converter Guia Transporte Em Documento";
    public static final String RELATORIO_QUEBRAS = "Relatorio Quebras";
    public static final String QTD_DETALHADO = "Relatorio Detalhado de Quantidades Vendidos";

    /** Desconto financeiro nas telas de venda (já existia em tb_permissao, sem efeito até 2026-12-24). */
    public static final String ACTIVAR_DESCONTO = "Activar Desconto";

    /** Grupos e descrições que o ecrã de permissões mostra no separador "Outras opções". */
    public static final Map<String, String[]> GRUPOS = new LinkedHashMap<>();

    static
    {
        GRUPOS.put( "Relatórios", new String[]
        {
            VENDAS_CLIENTE, CONTROLO_MOVIMENTOS, RESUMO_VENDAS, RELATORIO_MENSALIDADES
        } );
        GRUPOS.put( "Tabelas", new String[]
        {
            DESACTIVAR_PRODUTOS, ACTUALIZAR_CODIGOS, VALIDADE
        } );
        GRUPOS.put( "Configurações", new String[]
        {
            SAFT_INVENTARIO, ESPELHO
        } );
        GRUPOS.put( "Mensalidades", new String[]
        {
            DEVEDORES, ESTADO_CLIENTES, INSCRICOES, CONFIGURAR_MULTA, RELATORIO_MULTAS
        } );
        GRUPOS.put( "Fechos e Envios", new String[]
        {
            FECHOS, ENVIO_EMAIL, ENVIO_WHATSAPP
        } );
        GRUPOS.put( "Oficina e Restaurante", new String[]
        {
            DESPACHO, FICHA_TECNICA, ENTRADAS_PRATOS, CRIAR_PRATOS, CRIAR_INGREDIENTES
        } );
    }

    /** Texto do item de menu (em qualquer dos menus de negócio) → permissão. */
    private static final Map<String, String> POR_TEXTO = new HashMap<>();

    static
    {
        POR_TEXTO.put( "Vendas por cliente (tabela e mapa)", VENDAS_CLIENTE );
        POR_TEXTO.put( "Controlo de devedores (mensalidades)", DEVEDORES );
        POR_TEXTO.put( "Relatório de multas (mensalidades)", RELATORIO_MULTAS );
        POR_TEXTO.put( "Controlo Movimentos", CONTROLO_MOVIMENTOS );
        POR_TEXTO.put( "Inventário", INVENTARIO );
        POR_TEXTO.put( "Inventario", INVENTARIO );
        POR_TEXTO.put( "Relatório Resumido de Vendas", RESUMO_VENDAS );
        POR_TEXTO.put( "Relatorio Resumido Vendas", RESUMO_VENDAS );
        POR_TEXTO.put( "Relatorio de Vendas Resumidas", RESUMO_VENDAS );
        POR_TEXTO.put( "Relatório Mensalidades", RELATORIO_MENSALIDADES );
        POR_TEXTO.put( "Consultas", CONSULTAS );
        POR_TEXTO.put( "Desactivar Produtos", DESACTIVAR_PRODUTOS );
        POR_TEXTO.put( "Actualizar Codigos", ACTUALIZAR_CODIGOS );
        POR_TEXTO.put( "Validade de Produtos", VALIDADE );
        POR_TEXTO.put( "Gerar SAFT de Inventário", SAFT_INVENTARIO );
        POR_TEXTO.put( "Configurar Multa", CONFIGURAR_MULTA );
        POR_TEXTO.put( "Espelho da Base de Dados", ESPELHO );
        POR_TEXTO.put( "Gestão de Fechos de Caixa", FECHOS );
        POR_TEXTO.put( "Relatórios por E-mail", ENVIO_EMAIL );
        POR_TEXTO.put( "Relatórios por WhatsApp", ENVIO_WHATSAPP );
        POR_TEXTO.put( "Despacho", DESPACHO );
        POR_TEXTO.put( "Ficha Técnica", FICHA_TECNICA );
        POR_TEXTO.put( "Entradas de Pratos", ENTRADAS_PRATOS );
        POR_TEXTO.put( "Criar Pratos", CRIAR_PRATOS );
        POR_TEXTO.put( "Criar Ingredientes", CRIAR_INGREDIENTES );
        POR_TEXTO.put( "Guia Transporte", GUIA_TRANSPORTE );
        POR_TEXTO.put( "Alteração da Guia Transporte", ALTERACAO_GUIA );
        POR_TEXTO.put( "Converter Guia Transporte Em Documento", CONVERTER_GUIA );
        POR_TEXTO.put( "Relatorio Quebras", RELATORIO_QUEBRAS );
        POR_TEXTO.put( "Relatorio Detalhado de Quantidades Vendidos", QTD_DETALHADO );
        // a opção nova usa a permissão do formulário antigo de descontos
        POR_TEXTO.put( comercial.descontos.DescontosQuantidadeVisao.TEXTO_MENU, "Percentagem de Desconto" );
    }

    private static volatile boolean garantido;

    private PermissoesMenu()
    {
    }

    /** Todas as descrições novas (as do separador "Outras opções"). */
    public static List<String> novas()
    {
        List<String> l = new ArrayList<>();
        for ( String[] g : GRUPOS.values() )
        {
            for ( String d : g )
            {
                l.add( d );
            }
        }
        return l;
    }

    /**
     * Cria em tb_permissao as descrições que faltam. Se teve de criar alguma
     * (primeira vez nesta BD), dá aos administradores todas as opções que
     * passaram a ser controladas, para não perderem o que já usavam.
     */
    public static synchronized void garantirNaBD()
    {
        if ( garantido )
        {
            return;
        }
        garantido = true;
        try
        {
            PermissaoDao permissaoDao = new PermissaoDao( JPAEntityMannagerFactoryUtil.em );
            boolean criou = false;
            for ( String d : novas() )
            {
                if ( permissaoDao.getIdByDescricao( d ) == 0 )
                {
                    TbPermissao p = new TbPermissao();
                    p.setDescricao( d );
                    permissaoDao.create( p );
                    criou = true;
                }
            }
            if ( criou )
            {
                darAosAdministradores( permissaoDao );
            }
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
    }

    private static void darAosAdministradores( PermissaoDao permissaoDao )
    {
        Set<String> controladas = new TreeSet<>( novas() );
        controladas.add( INVENTARIO );
        controladas.add( CONSULTAS );
        controladas.add( GUIA_TRANSPORTE );
        controladas.add( ALTERACAO_GUIA );
        controladas.add( CONVERTER_GUIA );
        controladas.add( RELATORIO_QUEBRAS );
        controladas.add( QTD_DETALHADO );
        UsuarioDao usuarioDao = new UsuarioDao( JPAEntityMannagerFactoryUtil.em );
        ItemPermissaoDao itemDao = new ItemPermissaoDao( JPAEntityMannagerFactoryUtil.em );
        for ( TbUsuario u : usuarioDao.findTbUsuarioEntities() )
        {
            if ( u.getIdTipoUsuario() == null
                    || !DVML.COD_TIPO_USUARIO_ADMINISTRADOR.equals( u.getIdTipoUsuario().getIdTipoUsuario() ) )
            {
                continue;
            }
            Set<String> tem = doUtilizador( u.getCodigo() );
            for ( String d : controladas )
            {
                if ( tem.contains( d ) )
                {
                    continue;
                }
                try
                {
                    TbItemPermissao item = new TbItemPermissao();
                    item.setIdPermissao( permissaoDao.findTbPermissao( permissaoDao.getIdByDescricao( d ) ) );
                    item.setIdUsuario( u );
                    item.setStatus( "true" );
                    item.setModulo( DVML.MODULO_GESTAO_COMERCIAL );
                    itemDao.create( item );
                }
                catch ( Exception e )
                {
                    e.printStackTrace();
                }
            }
        }
    }

    /** Descrições das permissões do utilizador no módulo comercial. */
    public static Set<String> doUtilizador( int usuario )
    {
        Set<String> s = new TreeSet<>();
        try
        {
            // a consulta devolve null quando o utilizador não tem nenhuma permissão
            List<TbItemPermissao> itens = new ItemPermissaoDao( JPAEntityMannagerFactoryUtil.em )
                    .getAllPermissoesByIdUsuarioAndModulo( usuario, DVML.MODULO_GESTAO_COMERCIAL );
            for ( TbItemPermissao i : itens == null ? new ArrayList<TbItemPermissao>() : itens )
            {
                if ( i.getIdPermissao() != null )
                {
                    s.add( i.getIdPermissao().getDescricao() );
                }
            }
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
        return s;
    }

    public static boolean tem( int usuario, String descricao )
    {
        return doUtilizador( usuario ).contains( descricao );
    }

    /**
     * Percorre a barra de menus e desactiva cada opção controlada aqui que o
     * utilizador não tenha. Só restringe: o que as regras antigas do menu já
     * desactivaram continua desactivado.
     */
    public static void aplicar( int usuario, JMenuBar barra )
    {
        if ( barra == null )
        {
            return;
        }
        garantirNaBD();
        Set<String> tem = doUtilizador( usuario );
        for ( int i = 0; i < barra.getMenuCount(); i++ )
        {
            aplicar( tem, barra.getMenu( i ) );
        }
    }

    /** O mesmo, para um menu só (ex.: itens acrescentados depois). */
    public static void aplicar( int usuario, JMenu menu )
    {
        garantirNaBD();
        aplicar( doUtilizador( usuario ), menu );
    }

    private static void aplicar( Set<String> tem, JMenu menu )
    {
        if ( menu == null )
        {
            return;
        }
        for ( Component c : menu.getMenuComponents() )
        {
            if ( c instanceof JMenu )
            {
                aplicar( tem, ( JMenu ) c );
            }
            else if ( c instanceof JMenuItem )
            {
                JMenuItem item = ( JMenuItem ) c;
                String p = POR_TEXTO.get( item.getText() );
                if ( p != null && !tem.contains( p ) )
                {
                    item.setEnabled( false );
                }
            }
        }
    }

    /** Um botão (das páginas de menu web) que só fica activo com a permissão. */
    public static <B extends AbstractButton> B exigir( B botao, int usuario, String descricao )
    {
        garantirNaBD();
        if ( !tem( usuario, descricao ) )
        {
            botao.setEnabled( false );
            botao.setToolTipText( "Sem permissão: " + descricao );
        }
        return botao;
    }
}
