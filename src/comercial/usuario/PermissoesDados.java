package comercial.usuario;

import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import util.BDConexao;
import util.DVML;
import util.LogActividadeUtil;
import util.PermissoesMenu;
import util.ui.ComponentesWeb;

/**
 * Permissões do módulo comercial (tb_permissao / tb_item_permissao, modulo
 * '1') e acesso aos armazéns (accesso_armazem), para o ecrã PermissoesVisao.
 *
 * O catálogo usa as MESMAS descrições que o antigo visao.PermissaoVisao
 * gravava e que os menus procuram (algumas com erros antigos, ex.:
 * "Reemprimir Factura", "Relatorio de Quatidades..."): o texto que se vê é o
 * rótulo, o que se grava é a descrição. Permissões que o utilizador tenha e
 * não estejam no catálogo mantêm-se ao gravar.
 */
public final class PermissoesDados
{

    private PermissoesDados()
    {
    }

    // =====================================================================
    // CATÁLOGO
    // =====================================================================
    /** Uma opção: descrição gravada em tb_permissao e o texto mostrado. */
    public static final class Item
    {
        public final String descricao, rotulo;

        Item( String descricao, String rotulo )
        {
            this.descricao = descricao;
            this.rotulo = rotulo;
        }
    }

    public static final class Grupo
    {
        public final String titulo, descricao;
        public final Color cor;
        public final List<Item> itens = new ArrayList<Item>();

        Grupo( String titulo, String descricao, Color cor )
        {
            this.titulo = titulo;
            this.descricao = descricao;
            this.cor = cor;
        }

        Grupo i( String descricao, String rotulo )
        {
            itens.add( new Item( descricao, rotulo ) );
            return this;
        }

        Grupo i( String descricao )
        {
            return i( descricao, descricao );
        }
    }

    private static List<Grupo> catalogo;

    public static synchronized List<Grupo> catalogo()
    {
        if ( catalogo != null )
        {
            return catalogo;
        }
        List<Grupo> g = new ArrayList<Grupo>();
        g.add( new Grupo( "Vendas e facturação", "Ponto de venda, documentos e descontos", ComponentesWeb.AZUL_VIVO )
                .i( "Venda", "Venda (ponto de venda)" )
                .i( "Front Office", "Front Office / Menu Lavandaria" )
                .i( "Converter Proformas em Facturas" )
                .i( "Processar Recibos de Factura" )
                .i( "Notas de Credito e Debito", "Notas de crédito e débito" )
                .i( "Notas de Entrega/Levantamento", "Notas de entrega / levantamento" )
                .i( "Gestao de Mesas", "Gestão de mesas" )
                .i( "Pedidos Cancelados" )
                .i( "Activar Desconto", "Activar desconto na venda" )
                .i( "Percentagem de Desconto", "Percentagem de desconto" )
                .i( PermissoesMenu.GUIA_TRANSPORTE, "Guia de transporte" )
                .i( PermissoesMenu.ALTERACAO_GUIA, "Alteração da guia de transporte" )
                .i( PermissoesMenu.CONVERTER_GUIA, "Converter guia em documento" )
                .i( PermissoesMenu.DESPACHO, "Despacho (oficina)" ) );
        g.add( new Grupo( "Caixa", "Abertura, fecho e envio de relatórios", ComponentesWeb.VERDE )
                .i( "Abertura de Caixa", "Abertura de caixa" )
                .i( "Fecho de Caixa", "Fecho de caixa" )
                .i( PermissoesMenu.FECHOS, "Gestão de fechos de caixa" )
                .i( PermissoesMenu.ENVIO_EMAIL, "Relatórios por e-mail" )
                .i( PermissoesMenu.ENVIO_WHATSAPP, "Relatórios por WhatsApp" ) );
        g.add( new Grupo( "Produtos e stock", "Cadastro, entradas, saídas e acertos", ComponentesWeb.LARANJA )
                .i( "Produto", "Produtos e serviços (cadastro)" )
                .i( "Entrada de Produtos", "Entrada de produtos" )
                .i( "Cancelamento de Entrada", "Cancelamento de entrada" )
                .i( "Anulamentos Entradas Produtos", "Anulamento de entradas" )
                .i( "Saidas Produtos", "Saídas de produtos" )
                .i( "Anulamentos Saidas Produtos", "Anulamento de saídas" )
                .i( "Reimprimir Saidas de Produtos", "Reimprimir saídas de produtos" )
                .i( "Quebras" )
                .i( "Acerto Stock", "Acerto de stock" )
                .i( "Acerto Stock Em Massa", "Acerto de stock em massa" )
                .i( "Transferencia de Armazem", "Transferência entre armazéns" )
                .i( "Actualização de Preços", "Actualização de preços" )
                .i( "Precos por Percentagem", "Preços por percentagem" )
                .i( "Imprimir Precos", "Imprimir preços" )
                .i( PermissoesMenu.CONSULTAS, "Consultas de stock" )
                .i( "Cardex" )
                .i( "Reactivar Produtos", "Reactivar produtos" )
                .i( PermissoesMenu.DESACTIVAR_PRODUTOS, "Desactivar produtos" )
                .i( PermissoesMenu.ACTUALIZAR_CODIGOS, "Actualizar códigos" )
                .i( PermissoesMenu.VALIDADE, "Validade de produtos" )
                .i( "Vasilhame", "Vasilhames" ) );
        g.add( new Grupo( "Compras", "Fornecedores, compras e encomendas", ComponentesWeb.ROXO )
                .i( "Compras" )
                .i( "Encomendas" )
                .i( "Reimprimir Compra", "Reimprimir compra" )
                .i( "Notas Credito Compra", "Notas de crédito de compra" )
                .i( "Fornecedor", "Fornecedores" )
                .i( "Compra Por Fazer", "Compras por fazer" ) );
        g.add( new Grupo( "Cadastros e sistema", "Clientes, utilizadores, armazéns e turnos", ComponentesWeb.CIANO )
                .i( "Cadastro de Cliente", "Clientes (cadastro)" )
                .i( "Cadastrar Usuario", "Utilizadores (cadastro)" )
                .i( "Listar Usuarios", "Listar utilizadores" )
                .i( "Permissao", "Permissões (este ecrã)" )
                .i( "Cadastro de Armazem", "Armazéns (cadastro)" )
                .i( "Gestao de Turno", "Gestão de turnos" )
                .i( "Categoria", "Categorias" )
                .i( "Dados da Empresa", "Dados da empresa" ) );
        g.add( new Grupo( "Tabelas", "Subfamílias, marcas, unidades e arrumação", new Color( 71, 85, 105 ) )
                .i( "SubFamilia", "Subfamílias" )
                .i( "Marca", "Marcas" )
                .i( "Modelo", "Modelos" )
                .i( "Grupo", "Grupos" )
                .i( "Unidades" )
                .i( "Gavetas/Prateleiras", "Gavetas / prateleiras" ) );
        g.add( new Grupo( "Relatórios de vendas", "Vendas, documentos e clientes", new Color( 37, 99, 235 ) )
                .i( "Relatorio de Vendas por Intervalo de Datas", "Vendas por intervalo de datas" )
                .i( PermissoesMenu.RESUMO_VENDAS, "Relatório resumido de vendas" )
                .i( PermissoesMenu.VENDAS_CLIENTE, "Vendas por cliente (tabela e mapa)" )
                .i( "Relatorio Diario de Todas Vendas em Tempo Real", "Vendas do dia em tempo real" )
                .i( "Relatorio de Vendas Por Usuario e Data", "Vendas por utilizador e data" )
                .i( "Relatorio de Vendas por Cliente e Data", "Vendas por cliente e data" )
                .i( "Vendas Detalhadas por Usuarios", "Vendas detalhadas por utilizador" )
                .i( "Vendas Detalhadas por Clientes", "Vendas detalhadas por cliente" )
                .i( "Relatorio de Vendas por Formas de Pagamentos", "Vendas por forma de pagamento" )
                .i( "Relatorio de Quatidades de Produtos Vendidos", "Quantidades vendidas" )
                .i( PermissoesMenu.QTD_DETALHADO, "Quantidades vendidas (detalhado)" )
                .i( "Relatorio Mensal", "Relatório mensal" )
                .i( "Relatorio Mensal de Clientes Vip", "Clientes VIP (mensal)" )
                .i( "Reemprimir Factura", "Reimprimir factura" )
                .i( "Reimprimir Nota Credito", "Reimprimir nota de crédito" )
                .i( "Relatorio de Notas de Creditos", "Notas de crédito" )
                .i( "Historico de Bonus da Empresa", "Histórico de bónus" )
                .i( "Lista de Clientes", "Lista de clientes" ) );
        g.add( new Grupo( "Relatórios de stock e compras", "Inventário, movimentos e compras", new Color( 194, 65, 12 ) )
                .i( PermissoesMenu.INVENTARIO, "Inventário" )
                .i( PermissoesMenu.CONTROLO_MOVIMENTOS, "Controlo de movimentos" )
                .i( "Mapa de Existencia", "Mapa de existência" )
                .i( "Relatorio de Todos Produtos", "Todos os produtos" )
                .i( "Relatorio de Todos Servicos", "Todos os serviços" )
                .i( "Listagens de Todos os Produtos com Desconto", "Produtos com desconto" )
                .i( "Relatorio por Fornecedor", "Produtos por fornecedor" )
                .i( "Relatorio de Acerto de Stock", "Acertos de stock" )
                .i( "Relatorio de Entradas", "Entradas" )
                .i( "Relatorios Saidas de Produtos por Datas", "Saídas por datas" )
                .i( "Relatorio Transferencias Armazem", "Transferências entre armazéns" )
                .i( PermissoesMenu.RELATORIO_QUEBRAS, "Quebras" )
                .i( "Relatorio de Compras por Fornecedores", "Compras por fornecedor" )
                .i( "Relatorio de Quantidades de Produtos Comprados", "Quantidades compradas" ) );
        g.add( new Grupo( "Mensalidades", "Ginásio, centro infantil e prestação de serviços", new Color( 190, 24, 93 ) )
                .i( PermissoesMenu.DEVEDORES, "Controlo de devedores" )
                .i( PermissoesMenu.ESTADO_CLIENTES, "Estado dos clientes" )
                .i( PermissoesMenu.INSCRICOES, "Inscrições e reactivações" )
                .i( PermissoesMenu.CONFIGURAR_MULTA, "Configurar multas" )
                .i( PermissoesMenu.RELATORIO_MULTAS, "Relatório de multas" )
                .i( PermissoesMenu.RELATORIO_MENSALIDADES, "Relatório de mensalidades" ) );
        g.add( new Grupo( "Configurações", "Sistema, SAF-T e base de dados", new Color( 15, 23, 42 ) )
                .i( "Configuração Sistema", "Configuração do sistema" )
                .i( "Gerar SAFT de Vendas", "Gerar SAF-T de vendas" )
                .i( "Gerar SAFT de Compras", "Gerar SAF-T de compras" )
                .i( PermissoesMenu.SAFT_INVENTARIO, "Gerar SAF-T de inventário" ) );
        g.add( new Grupo( "Restaurante", "Economato e pratos", new Color( 202, 138, 4 ) )
                .i( PermissoesMenu.FICHA_TECNICA, "Ficha técnica" )
                .i( PermissoesMenu.ENTRADAS_PRATOS, "Entradas de pratos" )
                .i( PermissoesMenu.CRIAR_PRATOS, "Criar pratos" )
                .i( PermissoesMenu.CRIAR_INGREDIENTES, "Criar ingredientes" ) );
        // FE: formulários novos registados sozinhos nos menus (util.permissoes.RegistoPermissoes)
        try
        {
            Set<String> ja = new java.util.HashSet<String>();
            for ( Grupo x : g )
            {
                for ( Item it : x.itens )
                {
                    ja.add( it.descricao.trim() );
                }
            }
            Grupo novos = new Grupo( "Formulários novos", "Registados automaticamente a partir dos menus", new Color( 100, 116, 139 ) );
            for ( util.permissoes.RegistoPermissoes.Entrada e : util.permissoes.RegistoPermissoes.listar( util.DVML.MODULO_GESTAO_COMERCIAL ) )
            {
                if ( e.descricao != null && ja.add( e.descricao.trim() ) )
                {
                    novos.i( e.descricao, e.descricao + "  (" + e.grupo + ")" );
                }
            }
            if ( !novos.itens.isEmpty() )
            {
                g.add( novos );
            }
        }
        catch ( RuntimeException e )
        {
            e.printStackTrace();
        }
        catalogo = g;
        return g;
    }

    /** Todas as descrições do catálogo. */
    public static Set<String> descricoesCatalogo()
    {
        Set<String> s = new LinkedHashSet<String>();
        for ( Grupo g : catalogo() )
        {
            for ( Item i : g.itens )
            {
                s.add( i.descricao );
            }
        }
        return s;
    }

    /** Perfis rápidos: um ponto de partida que depois se ajusta à mão. */
    public static Map<String, String[]> perfis()
    {
        Map<String, String[]> p = new LinkedHashMap<String, String[]>();
        p.put( "Operador de caixa", new String[]
        {
            "Venda", "Front Office", "Processar Recibos de Factura", "Abertura de Caixa", "Fecho de Caixa",
            "Cadastro de Cliente", "Reemprimir Factura", "Lista de Clientes", PermissoesMenu.CONSULTAS
        } );
        p.put( "Gestor de stock", new String[]
        {
            "Produto", "Entrada de Produtos", "Cancelamento de Entrada", "Saidas Produtos", "Reimprimir Saidas de Produtos",
            "Quebras", "Acerto Stock", "Transferencia de Armazem", PermissoesMenu.CONSULTAS, "Cardex",
            PermissoesMenu.VALIDADE, "Compras", "Encomendas", "Fornecedor", "Compra Por Fazer",
            PermissoesMenu.INVENTARIO, PermissoesMenu.CONTROLO_MOVIMENTOS, "Mapa de Existencia",
            "Relatorio de Todos Produtos", "Relatorio de Entradas", "Relatorios Saidas de Produtos por Datas",
            "SubFamilia", "Marca", "Modelo", "Grupo", "Unidades", "Gavetas/Prateleiras"
        } );
        p.put( "Gerente (relatórios)", relatorios() );
        return p;
    }

    private static String[] relatorios()
    {
        List<String> l = new ArrayList<String>();
        for ( Grupo g : catalogo() )
        {
            if ( g.titulo.startsWith( "Relatórios" ) )
            {
                for ( Item i : g.itens )
                {
                    l.add( i.descricao );
                }
            }
        }
        return l.toArray( new String[ 0 ] );
    }

    // =====================================================================
    // LEITURA
    // =====================================================================
    private static Connection cn() throws SQLException
    {
        return BDConexao.getConexao();
    }

    /** Nº de permissões (do catálogo) por utilizador. */
    public static Map<Integer, Integer> contagens()
    {
        Map<Integer, Integer> m = new HashMap<Integer, Integer>();
        Set<String> cat = descricoesCatalogo();
        String sql = "SELECT i.idUsuario, p.descricao FROM tb_item_permissao i"
                + " JOIN tb_permissao p ON p.idPermissao = i.idPermissao WHERE i.modulo = ?";
        try ( PreparedStatement ps = cn().prepareStatement( sql ) )
        {
            ps.setString( 1, DVML.MODULO_GESTAO_COMERCIAL );
            try ( ResultSet rs = ps.executeQuery() )
            {
                Map<Integer, Set<String>> vistos = new HashMap<Integer, Set<String>>();
                while ( rs.next() )
                {
                    int u = rs.getInt( 1 );
                    String d = rs.getString( 2 );
                    Set<String> v = vistos.get( u );
                    if ( v == null )
                    {
                        vistos.put( u, v = new TreeSet<String>() );
                    }
                    if ( cat.contains( d ) && v.add( d ) )
                    {
                        Integer n = m.get( u );
                        m.put( u, n == null ? 1 : n + 1 );
                    }
                }
            }
        }
        catch ( SQLException e )
        {
            e.printStackTrace();
        }
        return m;
    }

    /** Descrições das permissões do utilizador (todas, também as fora do catálogo). */
    public static Set<String> permissoes( int usuario )
    {
        Set<String> s = new TreeSet<String>();
        String sql = "SELECT p.descricao FROM tb_item_permissao i"
                + " JOIN tb_permissao p ON p.idPermissao = i.idPermissao WHERE i.idUsuario = ? AND i.modulo = ?";
        try ( PreparedStatement ps = cn().prepareStatement( sql ) )
        {
            ps.setInt( 1, usuario );
            ps.setString( 2, DVML.MODULO_GESTAO_COMERCIAL );
            try ( ResultSet rs = ps.executeQuery() )
            {
                while ( rs.next() )
                {
                    s.add( rs.getString( 1 ) );
                }
            }
        }
        catch ( SQLException e )
        {
            e.printStackTrace();
        }
        return s;
    }

    /** Armazéns (código → designação). */
    public static Map<Integer, String> armazens()
    {
        Map<Integer, String> m = new LinkedHashMap<Integer, String>();
        try ( Statement st = cn().createStatement();
              ResultSet rs = st.executeQuery( "SELECT codigo, designacao FROM tb_armazem ORDER BY designacao" ) )
        {
            while ( rs.next() )
            {
                m.put( rs.getInt( 1 ), rs.getString( 2 ) );
            }
        }
        catch ( SQLException e )
        {
            e.printStackTrace();
        }
        return m;
    }

    public static Set<Integer> acessos( int usuario )
    {
        Set<Integer> s = new TreeSet<Integer>();
        try ( PreparedStatement ps = cn().prepareStatement( "SELECT fk_armazem FROM accesso_armazem WHERE fk_usuario = ?" ) )
        {
            ps.setInt( 1, usuario );
            try ( ResultSet rs = ps.executeQuery() )
            {
                while ( rs.next() )
                {
                    s.add( rs.getInt( 1 ) );
                }
            }
        }
        catch ( SQLException e )
        {
            e.printStackTrace();
        }
        return s;
    }

    // =====================================================================
    // GRAVAÇÃO (uma transacção numa ligação própria)
    // =====================================================================
    /**
     * Grava as permissões marcadas (do catálogo) e o acesso aos armazéns.
     * As permissões fora do catálogo que o utilizador já tinha ficam.
     */
    public static void gravar( int usuario, String nomeUsuario, Set<String> marcadas, Set<Integer> armazens ) throws SQLException
    {
        Set<String> antes = permissoes( usuario );
        Set<String> depois = new TreeSet<String>( marcadas );
        Set<String> catalogoTodo = descricoesCatalogo();
        for ( String d : antes )
        {
            if ( !catalogoTodo.contains( d ) )
            {
                depois.add( d );
            }
        }
        Set<Integer> armazensAntes = acessos( usuario );

        try ( Connection c = BDConexao.novaLigacao() )
        {
            c.setAutoCommit( false );
            try
            {
                Map<String, Long> ids = idsPermissoes( c );
                List<Long> paraInserir = new ArrayList<Long>();
                for ( String d : depois )
                {
                    Long id = ids.get( d );
                    if ( id == null )
                    {
                        id = criarPermissao( c, d );
                        ids.put( d, id );
                    }
                    paraInserir.add( id );
                }
                try ( PreparedStatement ps = c.prepareStatement( "DELETE FROM tb_item_permissao WHERE idUsuario = ? AND modulo = ?" ) )
                {
                    ps.setInt( 1, usuario );
                    ps.setString( 2, DVML.MODULO_GESTAO_COMERCIAL );
                    ps.executeUpdate();
                }
                if ( !paraInserir.isEmpty() )
                {
                    StringBuilder sql = new StringBuilder( "INSERT INTO tb_item_permissao (idUsuario, idPermissao, status, modulo) VALUES " );
                    for ( int i = 0; i < paraInserir.size(); i++ )
                    {
                        sql.append( i == 0 ? "" : ", " ).append( "(?, ?, 'true', ?)" );
                    }
                    try ( PreparedStatement ps = c.prepareStatement( sql.toString() ) )
                    {
                        int k = 1;
                        for ( Long id : paraInserir )
                        {
                            ps.setInt( k++, usuario );
                            ps.setLong( k++, id );
                            ps.setString( k++, DVML.MODULO_GESTAO_COMERCIAL );
                        }
                        ps.executeUpdate();
                    }
                }
                // armazéns: tira os desmarcados, acrescenta os novos
                for ( Integer a : armazensAntes )
                {
                    if ( !armazens.contains( a ) )
                    {
                        try ( PreparedStatement ps = c.prepareStatement( "DELETE FROM accesso_armazem WHERE fk_usuario = ? AND fk_armazem = ?" ) )
                        {
                            ps.setInt( 1, usuario );
                            ps.setInt( 2, a );
                            ps.executeUpdate();
                        }
                    }
                }
                for ( Integer a : armazens )
                {
                    if ( !armazensAntes.contains( a ) )
                    {
                        try ( PreparedStatement ps = c.prepareStatement( "INSERT INTO accesso_armazem (fk_usuario, fk_armazem, data_time) VALUES (?, ?, NOW())" ) )
                        {
                            ps.setInt( 1, usuario );
                            ps.setInt( 2, a );
                            ps.executeUpdate();
                        }
                    }
                }
                c.commit();
            }
            catch ( SQLException e )
            {
                c.rollback();
                throw e;
            }
        }
        registar( usuario, nomeUsuario, antes, depois, armazensAntes, armazens );
    }

    private static Map<String, Long> idsPermissoes( Connection c ) throws SQLException
    {
        Map<String, Long> m = new HashMap<String, Long>();
        try ( Statement st = c.createStatement();
              ResultSet rs = st.executeQuery( "SELECT idPermissao, descricao FROM tb_permissao ORDER BY idPermissao" ) )
        {
            while ( rs.next() )
            {
                if ( !m.containsKey( rs.getString( 2 ) ) )
                {
                    m.put( rs.getString( 2 ), rs.getLong( 1 ) );   // havendo repetidas, a primeira (como PermissaoDao)
                }
            }
        }
        return m;
    }

    private static long criarPermissao( Connection c, String descricao ) throws SQLException
    {
        try ( PreparedStatement ps = c.prepareStatement( "INSERT INTO tb_permissao (descricao) VALUES (?)", Statement.RETURN_GENERATED_KEYS ) )
        {
            ps.setString( 1, descricao );
            ps.executeUpdate();
            try ( ResultSet rs = ps.getGeneratedKeys() )
            {
                rs.next();
                return rs.getLong( 1 );
            }
        }
    }

    private static void registar( int usuario, String nome, Set<String> antes, Set<String> depois,
            Set<Integer> armAntes, Set<Integer> armDepois )
    {
        Set<String> concedidas = new TreeSet<String>( depois );
        concedidas.removeAll( antes );
        Set<String> retiradas = new TreeSet<String>( antes );
        retiradas.removeAll( depois );
        if ( concedidas.isEmpty() && retiradas.isEmpty() && armAntes.equals( armDepois ) )
        {
            return;
        }
        StringBuilder d = new StringBuilder( "Alterou as permissões do utilizador: " ).append( nome );
        if ( !concedidas.isEmpty() )
        {
            d.append( " | Concedidas: " ).append( String.join( ", ", concedidas ) );
        }
        if ( !retiradas.isEmpty() )
        {
            d.append( " | Retiradas: " ).append( String.join( ", ", retiradas ) );
        }
        if ( !armAntes.equals( armDepois ) )
        {
            d.append( " | Armazéns: " ).append( armAntes ).append( " → " ).append( armDepois );
        }
        try
        {
            LogActividadeUtil.registar( LogActividadeUtil.MODULO_SISTEMA, LogActividadeUtil.ALTERAR,
                    "tb_item_permissao", usuario, d.toString(),
                    "permissoes=" + String.join( ", ", antes ), "permissoes=" + String.join( ", ", depois ) );
        }
        catch ( RuntimeException e )
        {
            e.printStackTrace();
        }
    }
}
