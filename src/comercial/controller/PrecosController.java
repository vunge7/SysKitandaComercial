/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package comercial.controller;


import java.sql.Connection;
import entity.TbPreco;
import entity.TbProduto;
import entity.TbUsuario;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import util.BDConexao;
import util.LogActividadeUtil;
import util.MetodosUtil;

/**
 *
 * @author Martinho Luis
 */
public class PrecosController implements EntidadeFactory
{

    private BDConexao conexao;

    public PrecosController( BDConexao conexao )
    {
        this.conexao = conexao;
    }

    @Override
    public boolean salvar( Object object )
    {
        TbPreco preco = (TbPreco) object;
        String INSERT = "INSERT INTO tb_preco( data  ,  preco_compra , percentagem_ganho , fk_produto , fk_usuario , preco_venda , qtd_baixo , qtd_alto , preco_anterior , retalho "
                + ")"
                + " VALUES("
                + "'" + MetodosUtil.getDataBanco( preco.getData() ) + "',"
                //                + "'" + MetodosUtil.getHoraBanco( preco.getHora() ) + "',"
                + preco.getPrecoCompra() + " , "
                + preco.getPercentagemGanho() + " , "
                + preco.getFkProduto().getCodigo() + ", "
                + preco.getFkUsuario().getCodigo() + ", "
                + preco.getPrecoVenda() + " , "
                + "'" + preco.getQtdBaixo() + "' , "
                + "'" + preco.getQtdAlto() + "' , "
                + preco.getPrecoAnterior() + " , "
                + preco.getRetalho()
                + " ) ";

        System.out.println( "QUERY " + INSERT );

        int idProduto = preco.getFkProduto().getCodigo();
        TbPreco anterior = getLastIdPrecoByIdProduto( idProduto, preco.getQtdBaixo() );

        boolean gravado = conexao.executeUpdate( INSERT );
        if ( gravado )
        {
            registarLog( preco, anterior, idProduto );
        }
        return gravado;

    }

    // regista na auditoria a criação/alteração do preço (ignora quando os valores não mudam)
    private void registarLog( TbPreco preco, TbPreco anterior, int idProduto )
    {
        String designacao = BDConexao.getDescrisoByCodigo( "tb_produto", "designacao", idProduto );
        String produto = designacao != null ? designacao : String.valueOf( idProduto );
        String faixa = " (qtd " + preco.getQtdBaixo() + " - " + preco.getQtdAlto() + ")";

        if ( anterior == null )
        {
            LogActividadeUtil.registar( LogActividadeUtil.MODULO_PRECOS, LogActividadeUtil.CRIAR,
                    "tb_preco", idProduto, "Criou o preço do produto: " + produto + faixa,
                    null, LogActividadeUtil.formatar( retratoPreco( preco ) ) );
            return;
        }

        String[] diferencas = LogActividadeUtil.diferencas( retratoPreco( anterior ), retratoPreco( preco ) );
        if ( diferencas != null )
        {
            LogActividadeUtil.registar( LogActividadeUtil.MODULO_PRECOS, LogActividadeUtil.ALTERAR,
                    "tb_preco", idProduto, "Alterou o preço do produto: " + produto + faixa,
                    diferencas[ 0 ], diferencas[ 1 ] );
        }
    }

    private static Map<String, Object> retratoPreco( TbPreco preco )
    {
        Map<String, Object> retrato = LogActividadeUtil.novoRetrato();
        retrato.put( "preco_compra", preco.getPrecoCompra() );
        retrato.put( "preco_venda", preco.getPrecoVenda() );
        retrato.put( "percentagem_ganho", preco.getPercentagemGanho() );
        return retrato;
    }

    @Override
    public boolean actualizar( Object object )
    {
        return true;
    }

    @Override
    public boolean eliminar( int codigo )
    {
        String DELETE = "DELETE FROM tb_preco WHERE pk_preco = " + codigo;
        return conexao.executeUpdate( DELETE );
    }

    @Override
    public List<TbPreco> listarTodos()
    {

        String FIND_ALL = "SELECT * FROM tb_preco ORDER BY pk_preco ASC";
        ResultSet result = conexao.executeQuery( FIND_ALL );
        List<TbPreco> lista_preco = new ArrayList<>();
        TbPreco preco;
        try
        {

            while ( result.next() )
            {

                preco = new TbPreco();
                setResultSetPreco( result, preco );
                lista_preco.add( preco );

            }

        }
        catch ( SQLException e )
        {
            e.printStackTrace();
        }

        return lista_preco;
    }

    @Override
    public Vector<String> getVector()
    {
        throw new UnsupportedOperationException( "Not supported yet." ); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public Object findById( int codigo )
    {

        String FIND__BY_CODIGO = "SELECT * FROM tb_preco WHERE pk_preco = " + codigo;
        ResultSet result = conexao.executeQuery( FIND__BY_CODIGO );
        TbPreco preco = null;
        try
        {

            if ( result.next() )
            {
                preco = new TbPreco();
                setResultSetPreco( result, preco );

            }

        }
        catch ( SQLException e )
        {
            e.printStackTrace();
        }
        return preco;

    }

    public TbPreco findByIdCompra( int codigo )
    {
        TbPreco preco = null;
        String sql = "SELECT * FROM tb_preco WHERE pk_preco = ?";

        try ( PreparedStatement ps = conexao.getConnection().prepareStatement( sql ) )
        {
            ps.setInt( 1, codigo );
            ResultSet rs = ps.executeQuery();

            if ( rs.next() )
            {
                preco = new TbPreco();
                setResultSetPreco( rs, preco );
            }

            rs.close();
        }
        catch ( SQLException e )
        {
            e.printStackTrace();
        }

        return preco;
    }

    public TbPreco getLastPreco( int idProduto )
    {

        String sql = "SELECT * FROM tb_preco WHERE pk_preco = (SELECT MAX(pk_preco)  FROM tb_preco  WHERE fk_produto = " + idProduto + ")";
        ResultSet result = conexao.executeQuery( sql );
        TbPreco preco = null;
        try
        {

            if ( result.next() )
            {
                preco = new TbPreco();
                setResultSetPreco( result, preco );

            }

        }
        catch ( SQLException e )
        {
            e.printStackTrace();
        }
        return preco;

    }

    /**
     * SQL do último preço do escalão da quantidade. Os escalões são inteiros
     * (0-5, 6-...): 5,5 não cabia em nenhum e o preço vinha a zero; conta-se a
     * parte inteira, por isso só é grosso ao atingir a quantidade de grosso.
     * Abaixo de 1, os produtos com o retalho a começar em 1 usam esse escalão.
     */
    private static String sqlIdPrecoDoEscalao( int idProduto, double qtd )
    {
        long inteira = (long) Math.floor( qtd );
        return "SELECT COALESCE( MAX( IF( " + inteira + " BETWEEN qtd_baixo AND qtd_alto, pk_preco, NULL ) ), "
                + "MAX( IF( " + inteira + " = 0 AND qtd_baixo = 1, pk_preco, NULL ) ) ) AS MAXIMO "
                + "FROM tb_preco WHERE fk_produto = " + idProduto;
    }

    public TbPreco getLastIdPrecoByIdProduto( int idProduto, double qtd )
    {

        String sql = "SELECT * FROM tb_preco WHERE pk_preco = ( " + sqlIdPrecoDoEscalao( idProduto, qtd ) + " )";
        ResultSet result = conexao.executeQuery( sql );
        TbPreco preco = null;
        try
        {

            if ( result.next() )
            {
                preco = new TbPreco();
                setResultSetPreco( result, preco );

            }

        }
        catch ( SQLException e )
        {
            e.printStackTrace();
        }
        return preco;

    }
    
    public TbPreco getLastIdPrecoByIdProduto1(int idProduto, BigDecimal quantidade) {
    TbPreco preco = null;

    try {
        String sql = "SELECT * FROM tb_preco WHERE fk_produto = ? ORDER BY data DESC, hora DESC LIMIT 1";
        Connection conn = BDConexao.getInstancia().getConnectionAtiva();
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, idProduto);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            preco = new TbPreco();
            preco.setPkPreco(rs.getInt("pk_preco"));
            preco.setPrecoCompra(rs.getBigDecimal("preco_compra").setScale(2, RoundingMode.HALF_UP));
            preco.setPrecoVenda(rs.getBigDecimal("preco_venda").setScale(2, RoundingMode.HALF_UP));
            
            // Para preco_anterior que é Double
            Double precoAnterior = rs.getDouble("preco_anterior");
            preco.setPrecoAnterior(precoAnterior != null ? BigDecimal.valueOf(precoAnterior).setScale(2, RoundingMode.HALF_UP).doubleValue() : 0d);

            // demais campos
            preco.setQtdBaixo(rs.getInt("qtd_baixo"));
            preco.setQtdAlto(rs.getInt("qtd_alto"));
            preco.setRetalho(rs.getBoolean("retalho"));
            preco.setFkProduto(new TbProduto(rs.getInt("fk_produto")));
            preco.setFkUsuario(new TbUsuario(rs.getInt("fk_usuario")));
            preco.setData(rs.getDate("data"));
            preco.setHora(rs.getTime("hora"));
        }

        rs.close();
        ps.close();

    } catch (SQLException ex) {
        ex.printStackTrace();
        Logger.getLogger(PrecosController.class.getName()).log(Level.SEVERE, null, ex);
    }

    return preco;
}


    public TbPreco getLastIdPrecoByIdProdutos( int idProduto, double qtd )
    {

//        String FIND__BY_CODIGO = "SELECT MAX(pk_preco) as maximo_id, p.*  FROM tb_preco p WHERE p.fk_produto = " + idProduto + " AND " + qtd + "BETWEEN p.qtd_baixo AND p.qtd_alto";
        String FIND__BY_CODIGO = "SELECT * FROM tb_preco WHERE pk_preco = ( " + sqlIdPrecoDoEscalao( idProduto, qtd ) + " )";
        ResultSet result = conexao.executeQuery( FIND__BY_CODIGO );
        TbPreco preco = null;
        try
        {

            if ( result.next() )
            {
                preco = new TbPreco();
                setResultSetPreco( result, preco );

            }

        }
        catch ( SQLException e )
        {
            e.printStackTrace();
        }
        return preco;

    }

    public TbPreco getLastIdPrecoByIdProdutos( int idProduto )
    {

        String FIND__BY_CODIGO = "SELECT * FROM tb_preco WHERE pk_preco = (SELECT MAX(pk_preco)  FROM tb_preco  WHERE fk_produto = " + idProduto + ")";
        ResultSet result = conexao.executeQuery( FIND__BY_CODIGO );
        TbPreco preco = null;
        try
        {

            if ( result.next() )
            {
                preco = new TbPreco();
                setResultSetPreco( result, preco );

            }

        }
        catch ( SQLException e )
        {
            e.printStackTrace();
        }
        return preco;

    }

    /**
     * Preço de retalho em vigor. O último registo de tb_preco é o do grosso:
     * getLastIdPrecoByIdProdutos( id ) não serve para mostrar ou regravar o
     * preço de venda do retalho nos produtos com dois preços.
     */
    public TbPreco getPrecoRetalho( int idProduto )
    {
        TbPreco retalho = getLastIdPrecoByIdProduto( idProduto, 0 );
        return retalho != null ? retalho : getLastIdPrecoByIdProdutos( idProduto );
    }

    public static int getLastIdPrecoByIdProdutoIntAndQTD( int idProduto, double qtd, BDConexao conexao )
    {

        String sql = sqlIdPrecoDoEscalao( idProduto, qtd );

        System.out.println( sql );
        ResultSet result = conexao.executeQuery( sql );

        try
        {
            if ( result.next() )
            {
                return result.getInt( "MAXIMO" );
            }
        }
        catch ( SQLException ex )
        {

        }
        return 0;

    }

//    public static int getLastIdPrecoByIdProdutoIntAndPrecoAntigoQtdAlto( int fk_produto, int qtd_baixo, BDConexao conexao )
//    {
//        String sql = "SELECT MAX(pk_preco) AS MAXIMO FROM tb_preco p WHERE p.fk_produto = " + fk_produto + " AND p.qtd_baixo = " + qtd_baixo;
//        System.out.println( sql );
//        ResultSet result = conexao.executeQuery( sql );
//
//        try
//        {
//            if ( result.next() )
//            {
//                return result.getInt( "MAXIMO" );
//            }
//        }
//        catch ( SQLException ex )
//        {
//
//        }
//        return 0;
//
//    }
    public static int getLastIdPrecoByIdProdutoIntAndPrecoAntigoQtdAlto( int fk_produto, int qtd_baixo, BDConexao conexao )
    {
        int idMaximo = 0;
        String sql = "SELECT MAX(pk_preco) AS maximo FROM tb_preco WHERE fk_produto = ? AND qtd_baixo = ?";

        try ( PreparedStatement ps = conexao.getConnection().prepareStatement( sql ) )
        {
            ps.setInt( 1, fk_produto );
            ps.setInt( 2, qtd_baixo );

            try ( ResultSet rs = ps.executeQuery() )
            {
                if ( rs.next() )
                {
                    idMaximo = rs.getInt( "maximo" );
                }
            }
        }
        catch ( SQLException e )
        {
            e.printStackTrace(); // Ou registra num logger, se tiver
        }

        return idMaximo;
    }

    private void setResultSetPreco( ResultSet result, TbPreco preco )
    {
        try
        {
            preco.setPkPreco( result.getInt( "pk_preco" ) );
            preco.setData( result.getDate( "data" ) );
            preco.setHora( result.getDate( "hora" ) );
            preco.setPrecoCompra( result.getBigDecimal( "preco_compra" ) );
            preco.setPercentagemGanho( result.getBigDecimal( "percentagem_ganho" ) );
            preco.setFkProduto( new TbProduto( result.getInt( "fk_produto" ) ) );
            preco.setFkUsuario( new TbUsuario( result.getInt( "fk_usuario" ) ) );
            preco.setPrecoVenda( result.getBigDecimal( "preco_venda" ) );
            preco.setQtdBaixo( result.getInt( "qtd_baixo" ) );
            preco.setQtdAlto( result.getInt( "qtd_alto" ) );
            preco.setPrecoAnterior( result.getDouble( "preco_anterior" ) );
            preco.setRetalho( result.getBoolean( "retalho" ) );
        }
        catch ( Exception e )
        {
        }

    }

    /**
     * Retorna o preço médio dos últimos 5 registros de um produto com base no
     * preco_compra
     *
     * @param idProduto o código do produto
     * @return preço médio dos últimos 5 registros como BigDecimal, ou
     * BigDecimal.ZERO se não houver registros
     */
    public BigDecimal getPrecoMedioUltimos10( int idProduto, BigDecimal precoCompraAtual )
    {
        String sql = "SELECT AVG(preco_compra) AS pm FROM ("
                + "    SELECT preco_compra FROM tb_preco "
                + "    WHERE fk_produto = " + idProduto + " AND qtd_alto = 5"
                + "    ORDER BY pk_preco DESC LIMIT 4" // pega 4 do banco
                + ") AS ultimos";

        ResultSet result = conexao.executeQuery( sql );
        BigDecimal soma = precoCompraAtual != null ? precoCompraAtual : BigDecimal.ZERO;
        int count = precoCompraAtual != null ? 1 : 0;

        try
        {
            if ( result.next() )
            {
                BigDecimal ultimo = result.getBigDecimal( "pm" );
                if ( ultimo != null )
                {
                    // média ponderando o valor atual + últimos 4 do banco
                    soma = soma.add( ultimo.multiply( BigDecimal.valueOf( 4 ) ) );
                    count += 4;
                }
            }
        }
        catch ( SQLException e )
        {
            e.printStackTrace();
        }

        return count > 0 ? soma.divide( BigDecimal.valueOf( count ), 2, RoundingMode.HALF_UP ) : BigDecimal.ZERO;
    }

}
