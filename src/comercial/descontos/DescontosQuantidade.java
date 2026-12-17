package comercial.descontos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import util.BDConexao;

/**
 * Descontos por quantidade em massa: uma REGRA diz "a partir de N peças, X %"
 * para todos os clientes (ou os escolhidos) e todos os serviços/produtos (ou os
 * escolhidos). Aplicado na Recolha (lavandaria):
 * <ul>
 * <li>a quantidade conta o TOTAL de peças da recolha (as taxas Urgente /
 * Expresso não são peças);</li>
 * <li>em cada linha vale só o MAIOR desconto: regra geral, desconto específico
 * cliente+serviço (formulário "Percentagem de Desconto", tb_desconto, que conta
 * a quantidade da própria linha) ou o desconto da ficha do cliente — este último
 * é tratado na Recolha (desconto financeiro).</li>
 * </ul>
 * Tabelas: tb_desconto_regra (+ _cliente / _produto quando não é "todos"),
 * criadas na primeira utilização. 2026-12-06.
 */
public final class DescontosQuantidade
{

    /** Uma regra de desconto por quantidade. */
    public static final class Regra
    {

        public int id;
        public String designacao = "";
        public boolean todosClientes = true;
        public boolean todosProdutos = true;
        public double quantidadeMinima = 1;
        public double percentagem;
        public boolean activo = true;
        public Timestamp dataRegisto;
        public String utilizador = "";
        public final Set<Integer> clientes = new HashSet<>();
        public final Set<Integer> produtos = new HashSet<>();

        boolean abrange( int idCliente, int idProduto )
        {
            return ( todosClientes || clientes.contains( idCliente ) )
                    && ( todosProdutos || produtos.contains( idProduto ) );
        }
    }

    private static final long VALIDADE_CACHE = 30_000L;
    private static volatile boolean pronta;
    private static volatile List<Regra> cacheRegras;
    private static volatile long lidasEm;
    /** tb_desconto por cliente: produto → {quantidade, percentagem}. */
    private static final Map<Integer, Map<Integer, double[]>> CACHE_ESPECIFICOS = new HashMap<>();
    private static final Map<Integer, Long> ESPECIFICOS_LIDOS_EM = new HashMap<>();

    private DescontosQuantidade()
    {
    }

    // =====================================================================
    // ESTRUTURA
    // =====================================================================
    /** Cria as tabelas (numa ligação própria: CREATE TABLE faz commit implícito). */
    public static void garantir()
    {
        if ( pronta )
        {
            return;
        }
        try ( Connection c = BDConexao.novaLigacao() )
        {
            garantir( c );
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
    }

    static synchronized void garantir( Connection c ) throws SQLException
    {
        if ( pronta )
        {
            return;
        }
        try ( Statement st = c.createStatement() )
        {
            st.execute( "CREATE TABLE IF NOT EXISTS tb_desconto_regra ("
                    + " pk_regra INT NOT NULL AUTO_INCREMENT,"
                    + " designacao VARCHAR(120) NOT NULL DEFAULT '',"
                    + " todos_clientes TINYINT(1) NOT NULL DEFAULT 1,"
                    + " todos_produtos TINYINT(1) NOT NULL DEFAULT 1,"
                    + " quantidade_minima DOUBLE NOT NULL DEFAULT 1,"
                    + " percentagem DOUBLE NOT NULL DEFAULT 0,"
                    + " activo TINYINT(1) NOT NULL DEFAULT 1,"
                    + " data_registo DATETIME NULL,"
                    + " fk_usuario INT NULL,"
                    + " PRIMARY KEY (pk_regra)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=latin1" );
            st.execute( "CREATE TABLE IF NOT EXISTS tb_desconto_regra_cliente ("
                    + " fk_regra INT NOT NULL, fk_cliente INT NOT NULL,"
                    + " PRIMARY KEY (fk_regra, fk_cliente), KEY idx_drc_cliente (fk_cliente)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=latin1" );
            st.execute( "CREATE TABLE IF NOT EXISTS tb_desconto_regra_produto ("
                    + " fk_regra INT NOT NULL, fk_produto INT NOT NULL,"
                    + " PRIMARY KEY (fk_regra, fk_produto), KEY idx_drp_produto (fk_produto)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=latin1" );
        }
        pronta = true;
    }

    // =====================================================================
    // LER / GRAVAR (formulário)
    // =====================================================================
    /** Todas as regras (activas e inactivas), as mais recentes primeiro. */
    public static List<Regra> listar( Connection c ) throws SQLException
    {
        garantir(); // ligação própria: CREATE TABLE não pode tocar na transacção de quem chama
        List<Regra> l = new ArrayList<>();
        Map<Integer, Regra> porId = new HashMap<>();
        try ( Statement st = c.createStatement();
                ResultSet rs = st.executeQuery( "SELECT r.pk_regra, r.designacao, r.todos_clientes, r.todos_produtos,"
                        + " r.quantidade_minima, r.percentagem, r.activo, r.data_registo, COALESCE(u.nome, '')"
                        + " FROM tb_desconto_regra r LEFT JOIN tb_usuario u ON u.codigo = r.fk_usuario"
                        + " ORDER BY r.activo DESC, r.pk_regra DESC" ) )
        {
            while ( rs.next() )
            {
                Regra r = new Regra();
                r.id = rs.getInt( 1 );
                r.designacao = rs.getString( 2 ) == null ? "" : rs.getString( 2 );
                r.todosClientes = rs.getInt( 3 ) != 0;
                r.todosProdutos = rs.getInt( 4 ) != 0;
                r.quantidadeMinima = rs.getDouble( 5 );
                r.percentagem = rs.getDouble( 6 );
                r.activo = rs.getInt( 7 ) != 0;
                try
                {
                    r.dataRegisto = rs.getTimestamp( 8 );
                }
                catch ( SQLException semData )
                {
                    r.dataRegisto = null;
                }
                r.utilizador = rs.getString( 9 );
                l.add( r );
                porId.put( r.id, r );
            }
        }
        try ( Statement st = c.createStatement();
                ResultSet rs = st.executeQuery( "SELECT fk_regra, fk_cliente FROM tb_desconto_regra_cliente" ) )
        {
            while ( rs.next() )
            {
                Regra r = porId.get( rs.getInt( 1 ) );
                if ( r != null )
                {
                    r.clientes.add( rs.getInt( 2 ) );
                }
            }
        }
        try ( Statement st = c.createStatement();
                ResultSet rs = st.executeQuery( "SELECT fk_regra, fk_produto FROM tb_desconto_regra_produto" ) )
        {
            while ( rs.next() )
            {
                Regra r = porId.get( rs.getInt( 1 ) );
                if ( r != null )
                {
                    r.produtos.add( rs.getInt( 2 ) );
                }
            }
        }
        return l;
    }

    /** Grava (cria se id = 0) numa só transacção da ligação dada. Devolve o id. */
    public static int gravar( Connection c, Regra r, int idUsuario ) throws SQLException
    {
        garantir(); // ligação própria: CREATE TABLE não pode tocar na transacção de quem chama
        boolean auto = c.getAutoCommit();
        c.setAutoCommit( false );
        try
        {
            if ( r.id == 0 )
            {
                try ( PreparedStatement ps = c.prepareStatement( "INSERT INTO tb_desconto_regra (designacao, todos_clientes, todos_produtos,"
                        + " quantidade_minima, percentagem, activo, data_registo, fk_usuario) VALUES (?, ?, ?, ?, ?, ?, NOW(), ?)",
                        Statement.RETURN_GENERATED_KEYS ) )
                {
                    preencher( ps, r );
                    ps.setInt( 7, idUsuario );
                    ps.executeUpdate();
                    try ( ResultSet k = ps.getGeneratedKeys() )
                    {
                        k.next();
                        r.id = k.getInt( 1 );
                    }
                }
            }
            else
            {
                try ( PreparedStatement ps = c.prepareStatement( "UPDATE tb_desconto_regra SET designacao = ?, todos_clientes = ?,"
                        + " todos_produtos = ?, quantidade_minima = ?, percentagem = ?, activo = ?, fk_usuario = ? WHERE pk_regra = ?" ) )
                {
                    preencher( ps, r );
                    ps.setInt( 7, idUsuario );
                    ps.setInt( 8, r.id );
                    ps.executeUpdate();
                }
            }
            listas( c, r );
            c.commit();
        }
        catch ( SQLException e )
        {
            c.rollback();
            throw e;
        }
        finally
        {
            c.setAutoCommit( auto );
        }
        invalidar();
        return r.id;
    }

    private static void preencher( PreparedStatement ps, Regra r ) throws SQLException
    {
        ps.setString( 1, r.designacao == null ? "" : r.designacao.trim() );
        ps.setInt( 2, r.todosClientes ? 1 : 0 );
        ps.setInt( 3, r.todosProdutos ? 1 : 0 );
        ps.setDouble( 4, r.quantidadeMinima );
        ps.setDouble( 5, r.percentagem );
        ps.setInt( 6, r.activo ? 1 : 0 );
    }

    private static void listas( Connection c, Regra r ) throws SQLException
    {
        try ( Statement st = c.createStatement() )
        {
            st.executeUpdate( "DELETE FROM tb_desconto_regra_cliente WHERE fk_regra = " + r.id );
            st.executeUpdate( "DELETE FROM tb_desconto_regra_produto WHERE fk_regra = " + r.id );
        }
        if ( !r.todosClientes && !r.clientes.isEmpty() )
        {
            try ( PreparedStatement ps = c.prepareStatement( "INSERT INTO tb_desconto_regra_cliente (fk_regra, fk_cliente) VALUES (?, ?)" ) )
            {
                for ( int id : r.clientes )
                {
                    ps.setInt( 1, r.id );
                    ps.setInt( 2, id );
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        }
        if ( !r.todosProdutos && !r.produtos.isEmpty() )
        {
            try ( PreparedStatement ps = c.prepareStatement( "INSERT INTO tb_desconto_regra_produto (fk_regra, fk_produto) VALUES (?, ?)" ) )
            {
                for ( int id : r.produtos )
                {
                    ps.setInt( 1, r.id );
                    ps.setInt( 2, id );
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        }
    }

    public static void activar( Connection c, int id, boolean activo ) throws SQLException
    {
        try ( PreparedStatement ps = c.prepareStatement( "UPDATE tb_desconto_regra SET activo = ? WHERE pk_regra = ?" ) )
        {
            ps.setInt( 1, activo ? 1 : 0 );
            ps.setInt( 2, id );
            ps.executeUpdate();
        }
        invalidar();
    }

    public static void eliminar( Connection c, int id ) throws SQLException
    {
        boolean auto = c.getAutoCommit();
        c.setAutoCommit( false );
        try ( Statement st = c.createStatement() )
        {
            st.executeUpdate( "DELETE FROM tb_desconto_regra_cliente WHERE fk_regra = " + id );
            st.executeUpdate( "DELETE FROM tb_desconto_regra_produto WHERE fk_regra = " + id );
            st.executeUpdate( "DELETE FROM tb_desconto_regra WHERE pk_regra = " + id );
            c.commit();
        }
        catch ( SQLException e )
        {
            c.rollback();
            throw e;
        }
        finally
        {
            c.setAutoCommit( auto );
        }
        invalidar();
    }

    /** Esquece o que está em memória (depois de gravar, ou para ler já o que mudou). */
    public static synchronized void invalidar()
    {
        cacheRegras = null;
        CACHE_ESPECIFICOS.clear();
        ESPECIFICOS_LIDOS_EM.clear();
    }

    // =====================================================================
    // CÁLCULO (Recolha)
    // =====================================================================
    /**
     * Percentagem de desconto de uma linha (0 se nenhum se aplica): o maior
     * entre as regras gerais activas que abrangem o cliente e o serviço e cujo
     * mínimo é atingido pelo total de peças da recolha, e o desconto específico
     * cliente+serviço (tb_desconto) quando a quantidade da linha chega ao dele.
     */
    public static double percentagem( int idCliente, int idProduto, double quantidadeLinha, double totalPecas )
    {
        if ( idProduto <= 0 )
        {
            return 0;
        }
        double melhor = 0;
        for ( Regra r : regrasActivas() )
        {
            if ( r.percentagem > melhor && totalPecas >= r.quantidadeMinima && r.abrange( idCliente, idProduto ) )
            {
                melhor = r.percentagem;
            }
        }
        double[] especifico = especificos( idCliente ).get( idProduto );
        if ( especifico != null && especifico[ 1 ] > melhor && quantidadeLinha >= especifico[ 0 ] )
        {
            melhor = especifico[ 1 ];
        }
        return Math.max( 0, Math.min( 100, melhor ) );
    }

    /** Regra geral que dá esta percentagem (para explicar ao operador), ou null. */
    public static Regra regraAplicada( int idCliente, int idProduto, double totalPecas )
    {
        Regra escolhida = null;
        for ( Regra r : regrasActivas() )
        {
            if ( totalPecas >= r.quantidadeMinima && r.abrange( idCliente, idProduto )
                    && ( escolhida == null || r.percentagem > escolhida.percentagem ) )
            {
                escolhida = r;
            }
        }
        return escolhida;
    }

    /** Menor número de peças que activa alguma regra para este cliente (0 se não há regras). */
    public static double proximoMinimo( int idCliente, double totalPecas )
    {
        double prox = 0;
        for ( Regra r : regrasActivas() )
        {
            if ( r.quantidadeMinima > totalPecas && ( r.todosClientes || r.clientes.contains( idCliente ) )
                    && ( prox == 0 || r.quantidadeMinima < prox ) )
            {
                prox = r.quantidadeMinima;
            }
        }
        return prox;
    }

    private static List<Regra> regrasActivas()
    {
        List<Regra> l = cacheRegras;
        if ( l != null && System.currentTimeMillis() - lidasEm < VALIDADE_CACHE )
        {
            return l;
        }
        List<Regra> activas = new ArrayList<>();
        try
        {
            Connection c = BDConexao.getConexao(); // partilhada: só leitura, não se fecha
            for ( Regra r : listar( c ) )
            {
                if ( r.activo && r.percentagem > 0 )
                {
                    activas.add( r );
                }
            }
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
        cacheRegras = activas;
        lidasEm = System.currentTimeMillis();
        return activas;
    }

    private static synchronized Map<Integer, double[]> especificos( int idCliente )
    {
        Long em = ESPECIFICOS_LIDOS_EM.get( idCliente );
        Map<Integer, double[]> m = CACHE_ESPECIFICOS.get( idCliente );
        if ( m != null && em != null && System.currentTimeMillis() - em < VALIDADE_CACHE )
        {
            return m;
        }
        m = new HashMap<>();
        try
        {
            Connection c = BDConexao.getConexao();
            try ( PreparedStatement ps = c.prepareStatement( "SELECT fk_produto, quantidade, valor FROM tb_desconto WHERE fk_cliente = ?" ) )
            {
                ps.setInt( 1, idCliente );
                try ( ResultSet rs = ps.executeQuery() )
                {
                    while ( rs.next() )
                    {
                        double[] atual = m.get( rs.getInt( 1 ) );
                        double[] novo = new double[]
                        {
                            rs.getDouble( 2 ), rs.getDouble( 3 )
                        };
                        if ( atual == null || novo[ 1 ] > atual[ 1 ] )
                        {
                            m.put( rs.getInt( 1 ), novo );
                        }
                    }
                }
            }
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
        CACHE_ESPECIFICOS.put( idCliente, m );
        ESPECIFICOS_LIDOS_EM.put( idCliente, System.currentTimeMillis() );
        return m;
    }

    /** "10 % a partir de 12 peças" */
    public static String resumo( Regra r )
    {
        return numero( r.percentagem ) + " % a partir de " + numero( r.quantidadeMinima )
                + ( r.quantidadeMinima == 1 ? " peça" : " peças" );
    }

    public static String numero( double v )
    {
        return new java.text.DecimalFormat( "#,##0.##", java.text.DecimalFormatSymbols.getInstance( new java.util.Locale( "pt", "PT" ) ) ).format( v );
    }
}
