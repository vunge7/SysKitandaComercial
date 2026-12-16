package comercial.lavandaria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import util.BDConexao;

/**
 * Peças de um serviço da lavandaria: "Fato completo" = Casaco 1, Calça 1,
 * Colete 1; "Fato 2 peças" = Casaco 1, Calça 1; "Jogo de lençóis" = Lençol 2,
 * Fronha 2. Cada peça dá uma etiqueta; a factura continua a dizer só o
 * serviço vendido (e, impresso por baixo, "Inclui: …").
 *
 * Substitui a associação por tb_produto.cod_pai (que ficava no FILHO: um
 * filho só podia ter um pai, os filhos tinham de ser produtos com preço e
 * não havia quantidades). As associações antigas passam para cá uma vez
 * (e o cod_pai desses filhos volta a 0).
 *
 * As tabelas e a migração usam uma ligação própria: CREATE TABLE faz commit
 * implícito no MySQL e não pode tocar na ligação partilhada a meio de uma venda.
 */
public final class PecasServico
{

    private static volatile boolean pronta = false;

    private PecasServico()
    {
    }

    /** Uma peça da composição. */
    public static final class Peca
    {
        public final String designacao;
        public final int quantidade;

        public Peca( String designacao, int quantidade )
        {
            this.designacao = designacao;
            this.quantidade = quantidade;
        }
    }

    /** Cria a tabela (se faltar) e migra as associações por cod_pai. */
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
            st.execute( "CREATE TABLE IF NOT EXISTS tb_produto_pecas ("
                    + " pk_peca INT NOT NULL AUTO_INCREMENT,"
                    + " fk_produto INT NOT NULL,"
                    + " designacao VARCHAR(120) NOT NULL,"
                    + " quantidade INT NOT NULL DEFAULT 1,"
                    + " ordem INT NOT NULL DEFAULT 0,"
                    + " PRIMARY KEY (pk_peca),"
                    + " KEY idx_produto_pecas_produto (fk_produto)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=latin1" );   // como tb_produto (misturar dá "??" no CONCAT)
        }
        migrarCodPai( c );
        pronta = true;
    }

    /** Pais por cod_pai sem composição nova: os filhos passam a peças (1 cada). */
    private static void migrarCodPai( Connection c ) throws SQLException
    {
        List<int[]> filhos = new ArrayList<int[]>();      // {codigo filho, cod_pai}
        List<String> nomes = new ArrayList<String>();
        try ( Statement st = c.createStatement();
                ResultSet rs = st.executeQuery( "SELECT f.codigo, f.cod_pai, f.designacao FROM tb_produto f"
                        + " WHERE f.cod_pai > 0 AND f.cod_pai <> f.codigo"
                        + " AND NOT EXISTS (SELECT 1 FROM tb_produto_pecas pp WHERE pp.fk_produto = f.cod_pai)"
                        + " ORDER BY f.cod_pai, f.codigo" ) )
        {
            while ( rs.next() )
            {
                filhos.add( new int[]
                {
                    rs.getInt( 1 ), rs.getInt( 2 )
                } );
                nomes.add( rs.getString( 3 ) );
            }
        }
        if ( filhos.isEmpty() )
        {
            return;
        }
        boolean auto = c.getAutoCommit();
        c.setAutoCommit( false );
        try ( PreparedStatement ins = c.prepareStatement(
                "INSERT INTO tb_produto_pecas (fk_produto, designacao, quantidade, ordem) VALUES (?, ?, 1, ?)" );
                PreparedStatement limpa = c.prepareStatement( "UPDATE tb_produto SET cod_pai = 0 WHERE codigo = ?" ) )
        {
            int paiAnterior = -1, ordem = 0;
            for ( int i = 0; i < filhos.size(); i++ )
            {
                int pai = filhos.get( i )[ 1 ];
                ordem = pai == paiAnterior ? ordem + 1 : 1;
                paiAnterior = pai;
                ins.setInt( 1, pai );
                ins.setString( 2, limitar( nomes.get( i ) ) );
                ins.setInt( 3, ordem );
                ins.executeUpdate();
                limpa.setInt( 1, filhos.get( i )[ 0 ] );
                limpa.executeUpdate();
            }
            c.commit();
            System.out.println( "PecasServico: " + filhos.size() + " associações (cod_pai) passadas para tb_produto_pecas." );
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
    }

    /** Como listar(Connection, int), na ligação principal. */
    public static List<Peca> listar( int codProduto )
    {
        try
        {
            return listar( BDConexao.getConexao(), codProduto );
        }
        catch ( Exception e )
        {
            e.printStackTrace();
            return new ArrayList<Peca>();
        }
    }

    /** As peças do serviço, pela ordem gravada (vazia = o próprio serviço é a peça). */
    public static List<Peca> listar( Connection c, int codProduto )
    {
        garantir();
        List<Peca> l = new ArrayList<Peca>();
        try ( PreparedStatement ps = c.prepareStatement(
                "SELECT designacao, quantidade FROM tb_produto_pecas WHERE fk_produto = ? ORDER BY ordem, pk_peca" ) )
        {
            ps.setInt( 1, codProduto );
            try ( ResultSet rs = ps.executeQuery() )
            {
                while ( rs.next() )
                {
                    l.add( new Peca( rs.getString( 1 ), Math.max( 1, rs.getInt( 2 ) ) ) );
                }
            }
        }
        catch ( SQLException e )
        {
            e.printStackTrace();
        }
        return l;
    }

    /** Substitui a composição do serviço (ligação própria, um só commit). */
    public static void gravar( int codProduto, List<Peca> pecas ) throws SQLException
    {
        garantir();
        try ( Connection c = BDConexao.novaLigacao() )
        {
            c.setAutoCommit( false );
            try
            {
                try ( PreparedStatement del = c.prepareStatement( "DELETE FROM tb_produto_pecas WHERE fk_produto = ?" ) )
                {
                    del.setInt( 1, codProduto );
                    del.executeUpdate();
                }
                try ( PreparedStatement ins = c.prepareStatement(
                        "INSERT INTO tb_produto_pecas (fk_produto, designacao, quantidade, ordem) VALUES (?, ?, ?, ?)" ) )
                {
                    int ordem = 1;
                    for ( Peca p : pecas )
                    {
                        if ( p.designacao == null || p.designacao.trim().isEmpty() )
                        {
                            continue;
                        }
                        ins.setInt( 1, codProduto );
                        ins.setString( 2, limitar( p.designacao.trim() ) );
                        ins.setInt( 3, Math.max( 1, p.quantidade ) );
                        ins.setInt( 4, ordem++ );
                        ins.executeUpdate();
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
    }

    private static String limitar( String s )
    {
        return s == null ? "" : ( s.length() > 120 ? s.substring( 0, 120 ) : s );
    }
}
