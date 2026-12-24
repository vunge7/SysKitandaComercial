/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package comercial.controller;

import enties.util.BuscaModeloProduto;
import entity.Familia;
import entity.Grupo;
import entity.Modelo;
import entity.TbArmazem;
import entity.TbFornecedor;
import entity.TbLocal;
import entity.TbProduto;
import entity.TbStock;
import entity.TbTipoProduto;
import entity.Unidade;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Vector;
import util.BDConexao;
import util.DVML;
import util.MetodosUtil;

/**
 *
 * @author Martinho Luis & Domingos Dala Vunge
 */
public class StoksController implements EntidadeFactory {

    private BDConexao conexao;

    public StoksController(BDConexao conexao) {
        this.conexao = conexao;
    }

    @Override
    public boolean salvar(Object object) {

        TbStock stock = (TbStock) object;

        String sql = "INSERT INTO tb_stock ("
                + "cod_produto_codigo, quantidade_existente, status, preco_venda, "
                + "quant_critica, quant_baixa, quantidade_antiga, cod_armazem, "
                + "preco_venda_grosso, dataEntrada, qtd_grosso, preco_venda_fabrica"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        // A ligação é a partilhada (a do controller, ou a BDConexao.getInstancia()):
        // NÃO pode ir para o try-with-resources. Fechá-la desfazia a transacção em
        // curso (ex.: o registo do produto gravava o artigo, o stock fechava a ligação
        // e o Connector/J fazia rollback de tudo).
        Connection conn = conexao != null ? conexao.getConnectionAtiva() : BDConexao.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, stock.getCodProdutoCodigo().getCodigo());
            ps.setDouble(2, stock.getQuantidadeExistente());
            ps.setString(3, stock.getStatus());
            ps.setBigDecimal(4, stock.getPrecoVenda());
            ps.setInt(5, stock.getQuantCritica());
            ps.setInt(6, stock.getQuantBaixa());
            ps.setDouble(7, stock.getQuantidadeAntiga());
            ps.setInt(8, stock.getCodArmazem().getCodigo());
            ps.setBigDecimal(9, stock.getPrecoVendaGrosso());

            // 🔥 CORREÇÃO DEFINITIVA DA DATA (SEM MILISSEGUNDOS)
            if (stock.getDataEntrada() != null) {
                java.sql.Timestamp ts = new java.sql.Timestamp(stock.getDataEntrada().getTime());
                ts.setNanos(0); // 🔥 remove milissegundos (causa do problema)
                ps.setTimestamp(10, ts);
            } else {
                ps.setNull(10, java.sql.Types.TIMESTAMP);
            }

            ps.setDouble(11, stock.getQtdGrosso());
            ps.setBigDecimal(12, stock.getPrecoVendaFabrica());

            // 🔍 Debug útil (podes remover depois)
            System.out.println("DATA A SER INSERIDA: " + stock.getDataEntrada());

            int linhas = ps.executeUpdate();

            System.out.println("LINHAS INSERIDAS: " + linhas);

            return linhas > 0;

        } catch (Exception e) {
            System.err.println("ERRO AO SALVAR STOCK:");
            e.printStackTrace();
            return false;
        }
    }
//    public boolean salvar(Object object) {
//
//        TbStock stock = (TbStock) object;
//
//        String sql = "INSERT INTO tb_stock ("
//                + "cod_produto_codigo, quantidade_existente, status, preco_venda, "
//                + "quant_critica, quant_baixa, quantidade_antiga, cod_armazem, "
//                + "preco_venda_grosso, dataEntrada, qtd_grosso, preco_venda_fabrica"
//                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
//
//        try (Connection conn = BDConexao.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
//
//            ps.setInt(1, stock.getCodProdutoCodigo().getCodigo());
//            ps.setDouble(2, stock.getQuantidadeExistente());
//            ps.setString(3, stock.getStatus());
//            ps.setBigDecimal(4, stock.getPrecoVenda());
//            ps.setInt(5, stock.getQuantCritica());
//            ps.setInt(6, stock.getQuantBaixa());
//            ps.setDouble(7, stock.getQuantidadeAntiga());
//            ps.setInt(8, stock.getCodArmazem().getCodigo());
//            ps.setBigDecimal(9, stock.getPrecoVendaGrosso());
//
//            // 🔥 AQUI ESTÁ A CHAVE DO PROBLEMA (DATA)
//            if (stock.getDataEntrada() != null) {
//                ps.setTimestamp(10, new java.sql.Timestamp(stock.getDataEntrada().getTime()));
//            } else {
//                ps.setNull(10, java.sql.Types.TIMESTAMP);
//            }
//
//            ps.setDouble(11, stock.getQtdGrosso());
//            ps.setBigDecimal(12, stock.getPrecoVendaFabrica());
//
//            int linhas = ps.executeUpdate();
//
//            return linhas > 0;
//
//        } catch (Exception e) {
//            e.printStackTrace(); // 👈 MUITO IMPORTANTE para veres erro real
//            return false;
//        }
//    }
//    public boolean salvar(Object object) {
//
//    TbStock stock = (TbStock) object;
//
//    String dataFormatada = MetodosUtil.getDataFormatadaFull(stock.getDataEntrada());
//
//    String INSERT = "INSERT INTO tb_stock( cod_produto_codigo, quantidade_existente, status, preco_venda, quant_critica, quant_baixa, quantidade_antiga, "
//            + " cod_armazem , preco_venda_grosso , dataEntrada, qtd_grosso , preco_venda_fabrica "
//            + ") VALUES ("
//            + stock.getCodProdutoCodigo().getCodigo() + ", "
//            + stock.getQuantidadeExistente() + ", "
//            + "'" + stock.getStatus() + "', "
//            + stock.getPrecoVenda() + ", "
//            + stock.getQuantCritica() + ", "
//            + stock.getQuantBaixa() + ", "
//            + stock.getQuantidadeAntiga() + ", "
//            + stock.getCodArmazem().getCodigo() + ", "
//            + stock.getPrecoVendaGrosso() + ", "
//            + "'" + dataFormatada + "', "
//            + stock.getQtdGrosso() + ", "
//            + stock.getPrecoVendaFabrica()
//            + ")";
//
//    System.out.println("SQL: " + INSERT); // 👈 IMPORTANTE PARA DEBUG
//
//    return conexao.executeUpdate(INSERT);
//}
//    public boolean salvar( Object object )
//    {
//
//        TbStock stock = (TbStock) object;
//        String INSERT = "INSERT INTO tb_stock( cod_produto_codigo, quantidade_existente, status, preco_venda, quant_critica, quant_baixa, quantidade_antiga, "
//                + " cod_armazem , preco_venda_grosso , dataEntrada, qtd_grosso , preco_venda_fabrica "
//                + ")"
//                + " VALUES("
//                + stock.getCodProdutoCodigo().getCodigo() + " , "
//                + stock.getQuantidadeExistente() + " , "
//                + "'" + stock.getStatus() + "' , "
//                + stock.getPrecoVenda() + " , "
//                + "'" + stock.getQuantCritica() + "' , "
//                + "'" + stock.getQuantBaixa() + "' , "
//                + stock.getQuantidadeAntiga() + " , "
//                + stock.getCodArmazem().getCodigo() + " , "
//                + stock.getPrecoVendaGrosso() + " , "
//                 + "'" + MetodosUtil.getDataBancoFull( stock.getDataEntrada() ) + "' , "
//                + "'" + stock.getQtdGrosso() + "' , "
//                + stock.getPrecoVendaFabrica()
//                + " ) ";
//
//        return conexao.executeUpdate( INSERT );
//
//    }

    @Override
    public boolean actualizar(Object object) {
        return true;
    }

    @Override
    public boolean eliminar(int codigo) {
        String DELETE = "DELETE FROM tb_stock WHERE codigo = " + codigo;
        return conexao.executeUpdate(DELETE);
    }

    @Override
    public List<TbStock> listarTodos() {

        String FIND_ALL = "SELECT s.* FROM tb_stock s JOIN tb_produto p ON p.codigo = s.cod_produto_codigo WHERE p.status <> 'Desactivo' ORDER BY s.codigo ASC";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        List<TbStock> lista_stock = new ArrayList<>();
        TbStock stock;
        try {

            while (result.next()) {
                stock = new TbStock();
                stock.setCodigo(result.getInt("codigo"));
                stock.setCodProdutoCodigo(new TbProduto(result.getInt("cod_produto_codigo")));
                stock.setDataEntrada(result.getDate("dataEntrada"));
//                stock.setDataEntrada( result.getDate( "data_entrada" ) );
                stock.setQuantidadeExistente(result.getDouble("quantidade_existente"));
                stock.setStatus(result.getString("status"));
                stock.setPrecoVenda(result.getBigDecimal("preco_venda"));
                stock.setQuantCritica(result.getInt("quant_critica"));
                stock.setQuantBaixa(result.getInt("quant_baixa"));
                stock.setQuantidadeAntiga(result.getDouble("quantidade_antiga"));
                stock.setCodArmazem(new TbArmazem(result.getInt("cod_armazem")));
                stock.setPrecoVendaGrosso(result.getBigDecimal("preco_venda_grosso"));
                stock.setQtdGrosso(result.getInt("qtd_grosso"));
                stock.setPrecoVendaFabrica(result.getBigDecimal("preco_venda_fabrica"));

                lista_stock.add(stock);

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista_stock;
    }

    @Override
    public Vector<String> getVector() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public Object findById(int codigo) {

        String FIND__BY_CODIGO = "SELECT * FROM tb_stock WHERE codigo = " + codigo;
        ResultSet result = conexao.executeQuery(FIND__BY_CODIGO);
        TbStock stock = null;
        try {

            if (result.next()) {
                stock = new TbStock();
                stock.setCodigo(result.getInt("codigo"));
                stock.setCodProdutoCodigo(new TbProduto(result.getInt("cod_produto_codigo")));
                stock.setDataEntrada(result.getDate("dataEntrada"));
//                stock.setDataEntrada( result.getDate( "data_entrada" ) );
                stock.setQuantidadeExistente(result.getDouble("quantidade_existente"));
                stock.setStatus(result.getString("status"));
                stock.setPrecoVenda(result.getBigDecimal("preco_venda"));
                stock.setQuantCritica(result.getInt("quant_critica"));
                stock.setQuantBaixa(result.getInt("quant_baixa"));
                stock.setQuantidadeAntiga(result.getDouble("quantidade_antiga"));
                stock.setCodArmazem(new TbArmazem(result.getInt("cod_armazem")));
                stock.setPrecoVendaGrosso(result.getBigDecimal("preco_venda_grosso"));
                stock.setQtdGrosso(result.getInt("qtd_grosso"));
                stock.setPrecoVendaFabrica(result.getBigDecimal("preco_venda_fabrica"));

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stock;

    }

    public static void inserir_datas_stock(Connection conn) throws SQLException {

        String sql = "CALL proc_inserir_data_compra_to_data_stock()";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.execute();
        }

    }

    public boolean salvarStock(Object object, Connection conn) {

        TbStock stock = (TbStock) object;

        String sql = "INSERT INTO tb_stock ("
                + "cod_produto_codigo, quantidade_existente, status, preco_venda, "
                + "quant_critica, quant_baixa, quantidade_antiga, cod_armazem, "
                + "preco_venda_grosso, dataEntrada, qtd_grosso, preco_venda_fabrica"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            // 1️⃣ Campos básicos
            ps.setInt(1, stock.getCodProdutoCodigo().getCodigo());
            ps.setDouble(2, stock.getQuantidadeExistente());
            ps.setString(3, stock.getStatus());
            ps.setBigDecimal(4, stock.getPrecoVenda());
            ps.setInt(5, stock.getQuantCritica());
            ps.setInt(6, stock.getQuantBaixa());
            ps.setDouble(7, stock.getQuantidadeAntiga());
            ps.setInt(8, stock.getCodArmazem().getCodigo());

            // 2️⃣ Evitar NULL em BigDecimal
            ps.setBigDecimal(9,
                    stock.getPrecoVendaGrosso() != null ? stock.getPrecoVendaGrosso() : BigDecimal.ZERO
            );

            // 🔥 DATA (CORREÇÃO CRÍTICA)
            if (stock.getDataEntrada() != null) {
                java.sql.Timestamp ts = new java.sql.Timestamp(stock.getDataEntrada().getTime());
                ts.setNanos(0); // remove milissegundos
                ps.setTimestamp(10, ts);

                System.out.println("DATA ENVIADA: " + ts); // debug
            } else {
                ps.setTimestamp(10, new java.sql.Timestamp(System.currentTimeMillis()));
                System.out.println("DATA DEFAULT USADA");
            }

            // 3️⃣ Restantes campos
            ps.setDouble(11, stock.getQtdGrosso());

            ps.setBigDecimal(12,
                    stock.getPrecoVendaFabrica() != null ? stock.getPrecoVendaFabrica() : BigDecimal.ZERO
            );

            // 🔍 DEBUG COMPLETO
            System.out.println("EXECUTANDO INSERT STOCK...");

            int linhas = ps.executeUpdate();

            System.out.println("LINHAS INSERIDAS: " + linhas);

            return linhas > 0;

        } catch (Exception e) {
            System.err.println("ERRO AO INSERIR STOCK:");
            e.printStackTrace();
            return false;
        }
    }

//    public boolean salvarStock(Object object, Connection conn) {
//
//    TbStock stock = (TbStock) object;
//
//    String sql = "INSERT INTO tb_stock ("
//            + "cod_produto_codigo, quantidade_existente, status, preco_venda, "
//            + "quant_critica, quant_baixa, quantidade_antiga, cod_armazem, "
//            + "preco_venda_grosso, dataEntrada, qtd_grosso, preco_venda_fabrica"
//            + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
//
//    try (PreparedStatement ps = conn.prepareStatement(sql)) {
//
//        ps.setInt(1, stock.getCodProdutoCodigo().getCodigo());
//        ps.setDouble(2, stock.getQuantidadeExistente());
//        ps.setString(3, stock.getStatus());
//        ps.setBigDecimal(4, stock.getPrecoVenda());
//        ps.setInt(5, stock.getQuantCritica());
//        ps.setInt(6, stock.getQuantBaixa());
//        ps.setDouble(7, stock.getQuantidadeAntiga());
//        ps.setInt(8, stock.getCodArmazem().getCodigo());
//        ps.setBigDecimal(9, stock.getPrecoVendaGrosso());
//
//        java.sql.Timestamp ts = new java.sql.Timestamp(stock.getDataEntrada().getTime());
//        ts.setNanos(0);
//        ps.setTimestamp(10, ts);
//
//        ps.setDouble(11, stock.getQtdGrosso());
//        ps.setBigDecimal(12, stock.getPrecoVendaFabrica());
//
//        return ps.executeUpdate() > 0;
//
//    } catch (Exception e) {
//        e.printStackTrace();
//        return false;
//    }
//}
    public TbStock getLasStock() {

        String FIND__BY_CODIGO = "SELECT MAX(codigo) as maximo_id, s.*  FROM tb_stock s";
        ResultSet result = conexao.executeQuery(FIND__BY_CODIGO);
        TbStock stock = null;
        try {

            if (result.next()) {
                stock = new TbStock();
                stock.setCodigo(result.getInt("maximo_id"));
                stock.setCodProdutoCodigo(new TbProduto(result.getInt("cod_produto_codigo")));
                stock.setDataEntrada(result.getDate("dataEntrada"));
//                stock.setDataEntrada( result.getDate( "data_entrada" ) );
                stock.setQuantidadeExistente(result.getDouble("quantidade_existente"));
                stock.setStatus(result.getString("status"));
                stock.setPrecoVenda(result.getBigDecimal("preco_venda"));
                stock.setQuantCritica(result.getInt("quant_critica"));
                stock.setQuantBaixa(result.getInt("quant_baixa"));
                stock.setQuantidadeAntiga(result.getDouble("quantidade_antiga"));
                stock.setCodArmazem(new TbArmazem(result.getInt("cod_armazem")));
                stock.setPrecoVendaGrosso(result.getBigDecimal("preco_venda_grosso"));
                stock.setQtdGrosso(result.getInt("qtd_grosso"));
                stock.setPrecoVendaFabrica(result.getBigDecimal("preco_venda_fabrica"));

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stock;

    }

    public TbStock getStockByIdProdutoAndIdArmazem1(int idProduto, int idArmazem, BDConexao conexao) {

        String FIND__BY_CODIGO = "SELECT * FROM tb_stock s WHERE s.cod_produto_codigo = " + idProduto + " AND s.cod_armazem = " + idArmazem;
        ResultSet result = conexao.executeQuery(FIND__BY_CODIGO);
        TbStock stock = null;
        try {

            if (result.next()) {
                stock = new TbStock();
                stock.setCodigo(result.getInt("codigo"));
                stock.setCodProdutoCodigo(new TbProduto(result.getInt("cod_produto_codigo")));
                stock.setDataEntrada(result.getDate("dataEntrada"));
//                stock.setDataEntrada( result.getDate("data_entrada" ) );
                stock.setQuantidadeExistente(result.getDouble("quantidade_existente"));
                stock.setStatus(result.getString("status"));
                stock.setPrecoVenda(result.getBigDecimal("preco_venda"));
                stock.setQuantCritica(result.getInt("quant_critica"));
                stock.setQuantBaixa(result.getInt("quant_baixa"));
                stock.setQuantidadeAntiga(result.getDouble("quantidade_antiga"));
                stock.setCodArmazem(new TbArmazem(result.getInt("cod_armazem")));
                stock.setPrecoVendaGrosso(result.getBigDecimal("preco_venda_grosso"));
                stock.setQtdGrosso(result.getInt("qtd_grosso"));
                stock.setPrecoVendaFabrica(result.getBigDecimal("preco_venda_fabrica"));

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stock;

    }

    public List<TbProduto> get_all_produtos_by_id_tipo_produto_and_id_armazem(int idTipoProduto, int idArmazem, BDConexao conexao) {

//        String FIND__BY_CODIGO = "SELECT * FROM tb_stock s WHERE s.cod_produto_codigo = " + idProduto + " AND s.cod_armazem = " + idArmazem;s.cod_armazem = " + idArmazem + " AND
        String FIND__BY_CODIGO = " SELECT p.* FROM tb_stock s INNER JOIN tb_produto p ON p.codigo = s.cod_produto_codigo WHERE p.status <> 'Desactivo' AND p.cod_Tipo_Produto = " + idTipoProduto + " AND s.cod_armazem = " + idArmazem;
        ResultSet result = conexao.executeQuery(FIND__BY_CODIGO);
//        TbStock stock = null;
        List<TbProduto> lista_stock = new ArrayList<>();
        TbProduto produto;
        try {

            while (result.next()) {
                produto = new TbProduto();
                produto.setCodigo(result.getInt("codigo"));
                produto.setDesignacao(result.getString("designacao"));

                produto.setPreco(result.getBigDecimal("preco"));
                produto.setDataFabrico(result.getDate("data_fabrico"));
                produto.setDataExpiracao(result.getDate("data_expiracao"));
                produto.setCodBarra(result.getString("codBarra"));
                produto.setStatus(result.getString("status"));
                produto.setDataEntrada(result.getDate("data_entrada"));
                produto.setStocavel(result.getString("stocavel"));
                produto.setPrecoVenda(result.getDouble("preco_venda"));
                produto.setPercentagemDesconto(result.getDouble("percentagem_desconto"));
                produto.setQuantidadeDesconto(result.getInt("quantidade_desconto"));
                produto.setCodigoManual(result.getString("codigo_manual"));
                produto.setCodUnidade(new Unidade(result.getInt("cod_unidade")));
                produto.setCodLocal(new TbLocal(result.getInt("cod_local")));
                produto.setCodFornecedores(new TbFornecedor(result.getInt("cod_fornecedores")));
                produto.setCodTipoProduto(new TbTipoProduto(result.getInt("cod_Tipo_Produto")));
                produto.setFkModelo(new Modelo(result.getInt("fk_modelo")));
                produto.setFkGrupo(new Grupo(result.getInt("fk_grupo")));
                produto.setPhoto(result.getBytes("photo"));
                produto.setStatusIva(result.getString("status_iva"));
                produto.setCozinha(result.getString("cozinha")); // gestão de mesas: talão da cozinha
                lista_stock.add(produto);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista_stock;

    }

    public TbStock getStockByIdProdutoAndIdArmazem(int idProduto, int idArmazem) {

        String FIND__BY_CODIGO = "SELECT * FROM tb_stock s WHERE s.cod_produto_codigo = " + idProduto + " AND s.cod_armazem = " + idArmazem;
        ResultSet result = conexao.executeQuery(FIND__BY_CODIGO);
        TbStock stock = null;
        try {

            if (result.next()) {
                stock = new TbStock();
                stock.setCodigo(result.getInt("codigo"));
                stock.setCodProdutoCodigo(new TbProduto(result.getInt("cod_produto_codigo")));
                stock.setDataEntrada(result.getDate("dataEntrada"));
//                stock.setDataEntrada( result.getDate("data_entrada" ) );
                stock.setQuantidadeExistente(result.getDouble("quantidade_existente"));
                stock.setStatus(result.getString("status"));
                stock.setPrecoVenda(result.getBigDecimal("preco_venda"));
                stock.setQuantCritica(result.getInt("quant_critica"));
                stock.setQuantBaixa(result.getInt("quant_baixa"));
                stock.setQuantidadeAntiga(result.getDouble("quantidade_antiga"));
                stock.setCodArmazem(new TbArmazem(result.getInt("cod_armazem")));
                stock.setPrecoVendaGrosso(result.getBigDecimal("preco_venda_grosso"));
                stock.setQtdGrosso(result.getInt("qtd_grosso"));
                stock.setPrecoVendaFabrica(result.getBigDecimal("preco_venda_fabrica"));

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stock;

    }

    public boolean existeStock(int codigo, int idArmazem, BDConexao conexao) throws SQLException {
        String query = "SELECT * FROM tb_stock s WHERE s.cod_produto_codigo = " + codigo + " AND s.cod_armazem = " + idArmazem;
        ResultSet resultSet = conexao.executeQuery(query);

        return resultSet.next();

    }

    public boolean existe_stock(int codigo, int idArmazem) {
        try {
            String query = "SELECT * FROM tb_stock s WHERE s.cod_produto_codigo = " + codigo + " AND s.cod_armazem = " + idArmazem;
            System.err.println(query);
            ResultSet resultSet = conexao.executeQuery(query);
            return resultSet.next();
        } catch (SQLException ex) {
//            Logger.getLogger( VendaDao.class.getName() ).log( Level.SEVERE, null, ex );
        }
        return false;

    }

//    public Vector<BuscaModeloProduto> getFonte( int idArmazem, int codJanela )
//    {
//        BDConexao conexaoTemp = BDConexao.getInstancia();
//        Vector<BuscaModeloProduto> busca = new Vector<>();
//
//        String condicao = ( codJanela != DVML.JANELA_COMPRA ) ? "IN (1,2)" : "IN (2)";
//
//        String sql
//                = "SELECT "
//                + "    p.codigo AS codigo, "
//                + "    p.designacao AS designacao, "
//                + "    tp.designacao AS categoria, "
//                + "    f.pk_familia AS cod_familia, "
//                + "    s.quantidade_existente AS qtd, "
//                + "    (s.quant_baixa < s.quantidade_existente AND s.quantidade_existente < s.quant_critica) AS estado_critico, "
//                + "    pr.preco_venda AS preco_venda "
//                + "FROM tb_produto p "
//                + "INNER JOIN tb_tipo_produto tp ON tp.codigo = p.cod_Tipo_Produto "
//                + "INNER JOIN familia f ON f.pk_familia = tp.fk_familia "
//                + "LEFT JOIN tb_stock s ON s.cod_produto_codigo = p.codigo AND s.cod_armazem = ? "
//                + "LEFT JOIN ( "
//                + "    SELECT fk_produto, MAX(pk_preco) AS ultimo_preco_id "
//                + "    FROM tb_preco "
//                + "    WHERE qtd_baixo = 0 "
//                + "    GROUP BY fk_produto "
//                + ") ult_preco ON ult_preco.fk_produto = p.codigo "
//                + "LEFT JOIN tb_preco pr ON pr.pk_preco = ult_preco.ultimo_preco_id "
//                + "WHERE p.fk_grupo = 1 "
//                + "  AND f.pk_familia " + condicao + " "
//                + "GROUP BY p.codigo "
//                + "ORDER BY p.designacao";
//
//        try
//        {
//            PreparedStatement ps = conexaoTemp.getConnection1().prepareStatement( sql );
//            ps.setInt( 1, idArmazem );
//
//            ResultSet rs = ps.executeQuery();
//            while ( rs.next() )
//            {
//                int codigo = rs.getInt( "codigo" );
//                String designacao = rs.getString( "designacao" );
//                String categoria = rs.getString( "categoria" );
//                String qtd = ( rs.getLong( "cod_familia" ) == 1 ) ? "-" : String.valueOf( rs.getLong( "qtd" ) );
//                double precoVenda = rs.getDouble( "preco_venda" );
//
//                String estadoCritico;
//                if ( rs.getLong( "cod_familia" ) == 1 )
//                {
//                    estadoCritico = "-";
//                }
//                else
//                {
//                    estadoCritico = rs.getBoolean( "estado_critico" ) ? "true" : "false";
//                }
//
//                BuscaModeloProduto bmp = new BuscaModeloProduto();
//                bmp.setCodigo( codigo );
//                bmp.setDesignacao( designacao );
//                bmp.setCategoria( categoria );
//                bmp.setQtd( qtd );
//                bmp.setPrecoVenda( precoVenda );
//                bmp.setEstadoCritico( estadoCritico );
//
//                busca.add( bmp );
//            }
//
//            rs.close();
//            ps.close();
//        }
//        catch ( SQLException e )
//        {
//            e.printStackTrace();
//        }
//        finally
//        {
//            conexaoTemp.close();
//        }
//
//        System.out.println( "SIZE_: " + busca.size() );
//        return busca;
//    }
//    public Vector<BuscaModeloProduto> getFonte( int idArmazem, int codJanela )
//    {
//        BDConexao conexao = BDConexao.getInstancia();
//        Vector<BuscaModeloProduto> busca = new Vector<>();
//
//        String condicao = ( codJanela != DVML.JANELA_COMPRA ) ? "IN (1,2)" : "IN (2)";
//
//        String sql
//                = "SELECT "
//                + "    p.codigo AS codigo, "
//                + "    p.designacao AS designacao, "
//                + "    tp.designacao AS categoria, "
//                + "    f.pk_familia AS cod_familia, "
//                + "    s.quantidade_existente AS qtd, "
//                + "    (s.quant_baixa < s.quantidade_existente AND s.quantidade_existente < s.quant_critica) AS estado_critico, "
//                + "    pr.preco_venda AS preco_venda "
//                + "FROM tb_produto p "
//                + "INNER JOIN tb_tipo_produto tp ON tp.codigo = p.cod_Tipo_Produto "
//                + "INNER JOIN familia f ON f.pk_familia = tp.fk_familia "
//                + "LEFT JOIN tb_stock s ON s.cod_produto_codigo = p.codigo AND s.cod_armazem = ? "
//                + "LEFT JOIN ( "
//                + "    SELECT fk_produto, MAX(pk_preco) AS ultimo_preco_id "
//                + "    FROM tb_preco "
//                + "    WHERE qtd_baixo = 0 "
//                + "    GROUP BY fk_produto "
//                + ") ult_preco ON ult_preco.fk_produto = p.codigo "
//                + "LEFT JOIN tb_preco pr ON pr.pk_preco = ult_preco.ultimo_preco_id "
//                + "WHERE p.fk_grupo = 1 "
//                + "  AND f.pk_familia " + condicao + " "
//                + "ORDER BY p.designacao";
//
//        try ( PreparedStatement ps = conexao.getConnectionAtiva().prepareStatement( sql ) )
//        {
//            ps.setInt( 1, idArmazem );
//
//            try ( ResultSet rs = ps.executeQuery() )
//            {
//                while ( rs.next() )
//                {
//                    int codigo = rs.getInt( "codigo" );
//                    String designacao = rs.getString( "designacao" );
//                    String categoria = rs.getString( "categoria" );
//                    long codFamilia = rs.getLong( "cod_familia" );
//
//                    String qtd = ( codFamilia == 1 ) ? "-" : String.valueOf( rs.getLong( "qtd" ) );
//                    double precoVenda = rs.getDouble( "preco_venda" );
//
//                    String estadoCritico = ( codFamilia == 1 )
//                            ? "-"
//                            : ( rs.getBoolean( "estado_critico" ) ? "true" : "false" );
//
//                    BuscaModeloProduto bmp = new BuscaModeloProduto();
//                    bmp.setCodigo( codigo );
//                    bmp.setDesignacao( designacao );
//                    bmp.setCategoria( categoria );
//                    bmp.setQtd( qtd );
//                    bmp.setPrecoVenda( precoVenda );
//                    bmp.setEstadoCritico( estadoCritico );
//
//                    busca.add( bmp );
//                }
//            }
//
//        }
//        catch ( SQLException e )
//        {
//            System.err.println( "[ERRO] Falha ao buscar produtos: " + e.getMessage() );
//            e.printStackTrace();
//        }
//
//        System.out.println( "SIZE_: " + busca.size() );
//        return busca;
//    }
    public Vector<BuscaModeloProduto> getFonte(int idArmazem, int codJanela) {
        BDConexao conexao = BDConexao.getInstancia();
        Vector<BuscaModeloProduto> busca = new Vector<>();

        String condicao = (codJanela != DVML.JANELA_COMPRA) ? "IN (1,2)" : "IN (2)";

        String sql
                = "SELECT "
                + "   p.codigo AS codigo, "
                + "   p.designacao AS designacao, "
                + "   tp.designacao AS categoria, "
                + "   f.pk_familia AS cod_familia, "
                + "   COALESCE(s.quantidade_existente,0) AS qtd, "
                + "   s.quant_critica, "
                + "   s.quant_baixa, "
                + "   CASE "
                + "       WHEN s.quant_baixa < s.quantidade_existente "
                + "            AND s.quantidade_existente < s.quant_critica "
                + "       THEN TRUE "
                + "       ELSE FALSE "
                + "   END AS estado_critico, "
                + "   pr.preco_venda AS preco_venda, "
                + "   COALESCE(im.taxa,0) AS taxa_imposto, "
                + "   ( "
                + "       pr.preco_venda "
                + "       + "
                + "       (pr.preco_venda * (COALESCE(im.taxa,0)/100)) "
                + "   ) AS preco_com_iva "
                + "FROM tb_produto p "
                + "INNER JOIN tb_tipo_produto tp "
                + "   ON tp.codigo = p.cod_Tipo_Produto "
                + "INNER JOIN familia f "
                + "   ON f.pk_familia = tp.fk_familia "
                /*
         STOCK CONSOLIDADO APENAS DO ARMAZÉM
                 */
                + "LEFT JOIN ( "
                + "   SELECT "
                + "       cod_produto_codigo, "
                + "       SUM(quantidade_existente) AS quantidade_existente, "
                + "       MAX(quant_baixa) AS quant_baixa, "
                + "       MAX(quant_critica) AS quant_critica "
                + "   FROM tb_stock "
                + "   WHERE cod_armazem = ? "
                + "   GROUP BY cod_produto_codigo "
                + ") s "
                + "   ON s.cod_produto_codigo = p.codigo "
                /*
         ÚLTIMO PREÇO
                 */
                + "LEFT JOIN tb_preco pr "
                + "   ON pr.pk_preco = ( "
                + "       SELECT MAX(p2.pk_preco) "
                + "       FROM tb_preco p2 "
                + "       WHERE p2.fk_produto = p.codigo "
                + "       AND p2.qtd_baixo = 0 "
                + "   ) "
                /*
         IMPOSTO
                 */
                + "LEFT JOIN ( "
                + "   SELECT "
                + "       pi1.fk_produto, "
                + "       MAX(im1.taxa) AS taxa "
                + "   FROM produto_imposto pi1 "
                + "   INNER JOIN imposto im1 "
                + "       ON im1.pk_imposto = pi1.fk_imposto "
                + "   GROUP BY pi1.fk_produto "
                + ") im "
                + "   ON im.fk_produto = p.codigo "
                + "WHERE p.fk_grupo = 1 "
                + "AND p.status = 'Activo' "
                + "AND f.pk_familia " + condicao + " "
                + "ORDER BY p.designacao";

        try (PreparedStatement ps = conexao.getConnectionAtiva().prepareStatement(sql)) {
            ps.setInt(1, idArmazem);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int codigo = rs.getInt("codigo");
                    String designacao = rs.getString("designacao");
                    String categoria = rs.getString("categoria");
                    long codFamilia = rs.getLong("cod_familia");

                    String qtd = (codFamilia == 1) ? "-" : String.valueOf(rs.getLong("qtd"));

                    // Preço com IVA (arredondado)
                    double precoComIva = new BigDecimal(rs.getDouble("preco_com_iva"))
                            .setScale(2, RoundingMode.HALF_UP)
                            .doubleValue();

                    double taxaImposto = rs.getDouble("taxa_imposto");

                    String estadoCritico = (codFamilia == 1)
                            ? "-"
                            : (rs.getBoolean("estado_critico") ? "true" : "false");

                    BuscaModeloProduto bmp = new BuscaModeloProduto();
                    bmp.setCodigo(codigo);
                    bmp.setDesignacao(designacao);
                    bmp.setCategoria(categoria);
                    bmp.setQtd(qtd);

                    // Preço final com IVA
                    bmp.setPrecoVenda(precoComIva);

//                    bmp.setTaxaImposto( taxaImposto );
                    bmp.setEstadoCritico(estadoCritico);

                    busca.add(bmp);
                }
            }

        } catch (SQLException e) {
            System.err.println("[ERRO] Falha ao buscar produtos: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("SIZE_: " + busca.size());
        return busca;
    }

    public Vector<BuscaModeloProduto> getFonteRefeicao(int idArmazem, int codJanela) {

        BDConexao conexaoTemp = BDConexao.getInstancia();

        String codicao = (codJanela != DVML.JANELA_COMPRA) ? "IN(1,2)" : "IN(2)";
        Vector<BuscaModeloProduto> busca = new Vector<>();
        String sql = "SELECT "
                + "	p.codigo AS codigo , "
                + "     p.designacao AS designacao, "
                + "	tp.designacao AS categoria, "
                + "	f.pk_familia AS cod_familia, "
                + "     ("
                + "		 SELECT  quantidade_existente FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem
                + "     ) AS qtd, "
                + "     ("
                + "		  ("
                + "			(SELECT  quant_baixa FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem + ")  < "
                + "			(SELECT  quantidade_existente FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem =    " + idArmazem + ") "
                + "		  )"
                + "          AND  "
                + "		  ( "
                + "                     (SELECT  quantidade_existente FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem + ") <"
                + "                     (SELECT  quant_critica FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem + ") "
                + "		  ) "
                + "     ) AS estado_critico , "
                + "	 ("
                + "       SELECT preco_venda FROM tb_preco where fk_produto = p.codigo AND qtd_baixo = 0 ORDER BY pk_preco DESC LIMIT 1 "
                + "	 ) AS preco_venda "
                + "FROM tb_produto p "
                + "INNER JOIN tb_tipo_produto tp ON tp.codigo = p.cod_Tipo_Produto "
                + "INNER JOIN familia f ON f.pk_familia = tp.fk_familia "
                + " WHERE p.fk_grupo = 3 AND p.status <> 'Desactivo' AND f.pk_familia " + codicao + " "
                //  + "AND p.codigo BETWEEN 1 AND 30  "
                + "GROUP BY p.codigo "
                + "ORDER BY p.designacao ";
//        String sql = "SELECT "
//                + "	p.codigo AS codigo , "
//                + "     p.designacao AS designacao, "
//                + "	tp.designacao AS categoria, "
//                + "	f.pk_familia AS cod_familia, "
//                + "     ("
//                + "		 SELECT  quantidade_existente FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem
//                + "     ) AS qtd, "
//                + "     ("
//                + "		  ("
//                + "			(SELECT  quant_baixa FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem + ")  < "
//                + "			(SELECT  quantidade_existente FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem =    " + idArmazem + ") "
//                + "		  )"
//                + "          AND  "
//                + "		  ( "
//                + "                     (SELECT  quantidade_existente FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem + ") <"
//                + "                     (SELECT  quant_critica FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem + ") "
//                + "		  ) "
//                + "     ) AS estado_critico , "
//                + "	 ("
//                + "         SELECT preco_venda FROM tb_preco WHERE pk_preco = (  SELECT max(pk_preco) FROM tb_preco WHERE fk_produto = p.codigo AND qtd_baixo = ( SELECT MIN(qtd_baixo) AS QTD_MIN FROM tb_preco WHERE fk_produto = p.codigo GROUP BY fk_produto  ) )"
//                + "	 ) AS preco_venda "
//                + "FROM tb_produto p "
//                + "INNER JOIN tb_tipo_produto tp ON tp.codigo = p.cod_Tipo_Produto "
//                + "INNER JOIN familia f ON f.pk_familia = tp.fk_familia "
//                + " WHERE f.pk_familia " + codicao + " "
//                + "AND p.codigo BETWEEN 31 AND 33  "
//                + "GROUP BY p.codigo "
//                + "ORDER BY p.designacao ";

        System.out.println(sql);
        ResultSet rs = conexaoTemp.executeQuery(sql);
        try {
            while (rs.next()) {

                int codigo = rs.getInt("codigo");
//                System.out.println( "CODIGO: " + codigo );
                String designacao = rs.getString("designacao");
                String categoria = rs.getString("categoria");
                String qtd = ((rs.getLong("cod_familia") == 1) ? "-" : String.valueOf(rs.getLong("qtd")));
                double precoVenda = rs.getDouble("preco_venda");

                String estadoCritico = ((rs.getInt("cod_familia") == 1) ? "-" : rs.getString("estado_critico"));

                if (Objects.isNull(estadoCritico) || estadoCritico.equals("0")) {
                    estadoCritico = "false";
                } else if (estadoCritico.equals("1")) {
                    estadoCritico = "true";
                }

                BuscaModeloProduto bmp = new BuscaModeloProduto();
                bmp.setCodigo(codigo);
                bmp.setDesignacao(designacao);
                bmp.setCategoria(categoria);
                bmp.setQtd(qtd);
                bmp.setPrecoVenda(precoVenda);
                bmp.setEstadoCritico(estadoCritico);

                busca.add(bmp);

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        System.out.println("SIZE_: " + busca.size());

        conexaoTemp.close();

        return busca;
    }

    public Vector<BuscaModeloProduto> getFonteIngredientes(int idArmazem, int codJanela) {

        BDConexao conexaoTemp = BDConexao.getInstancia();

        String codicao = (codJanela != DVML.JANELA_COMPRA) ? "IN(1,2)" : "IN(2)";
        Vector<BuscaModeloProduto> busca = new Vector<>();
        String sql = "SELECT "
                + "	p.codigo AS codigo , "
                + "     p.designacao AS designacao, "
                + "	tp.designacao AS categoria, "
                + "	f.pk_familia AS cod_familia, "
                + "     ("
                + "		 SELECT  quantidade_existente FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem
                + "     ) AS qtd, "
                + "     ("
                + "		  ("
                + "			(SELECT  quant_baixa FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem + ")  < "
                + "			(SELECT  quantidade_existente FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem =    " + idArmazem + ") "
                + "		  )"
                + "          AND  "
                + "		  ( "
                + "                     (SELECT  quantidade_existente FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem + ") <"
                + "                     (SELECT  quant_critica FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem + ") "
                + "		  ) "
                + "     ) AS estado_critico , "
                + "	 ("
                + "       SELECT preco_venda FROM tb_preco where fk_produto = p.codigo AND qtd_baixo = 0 ORDER BY pk_preco DESC LIMIT 1 "
                + "	 ) AS preco_venda "
                + "FROM tb_produto p "
                + "INNER JOIN tb_tipo_produto tp ON tp.codigo = p.cod_Tipo_Produto "
                + "INNER JOIN familia f ON f.pk_familia = tp.fk_familia "
                + " WHERE p.fk_grupo = 2 AND p.status <> 'Desactivo' AND f.pk_familia " + codicao + " "
                //  + "AND p.codigo BETWEEN 1 AND 30  "
                + "GROUP BY p.codigo "
                + "ORDER BY p.designacao ";
//        String sql = "SELECT "
//                + "	p.codigo AS codigo , "
//                + "     p.designacao AS designacao, "
//                + "	tp.designacao AS categoria, "
//                + "	f.pk_familia AS cod_familia, "
//                + "     ("
//                + "		 SELECT  quantidade_existente FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem
//                + "     ) AS qtd, "
//                + "     ("
//                + "		  ("
//                + "			(SELECT  quant_baixa FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem + ")  < "
//                + "			(SELECT  quantidade_existente FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem =    " + idArmazem + ") "
//                + "		  )"
//                + "          AND  "
//                + "		  ( "
//                + "                     (SELECT  quantidade_existente FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem + ") <"
//                + "                     (SELECT  quant_critica FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem + ") "
//                + "		  ) "
//                + "     ) AS estado_critico , "
//                + "	 ("
//                + "         SELECT preco_venda FROM tb_preco WHERE pk_preco = (  SELECT max(pk_preco) FROM tb_preco WHERE fk_produto = p.codigo AND qtd_baixo = ( SELECT MIN(qtd_baixo) AS QTD_MIN FROM tb_preco WHERE fk_produto = p.codigo GROUP BY fk_produto  ) )"
//                + "	 ) AS preco_venda "
//                + "FROM tb_produto p "
//                + "INNER JOIN tb_tipo_produto tp ON tp.codigo = p.cod_Tipo_Produto "
//                + "INNER JOIN familia f ON f.pk_familia = tp.fk_familia "
//                + " WHERE f.pk_familia " + codicao + " "
//                + "AND p.codigo BETWEEN 31 AND 33  "
//                + "GROUP BY p.codigo "
//                + "ORDER BY p.designacao ";

        System.out.println(sql);
        ResultSet rs = conexaoTemp.executeQuery(sql);
        try {
            while (rs.next()) {

                int codigo = rs.getInt("codigo");
//                System.out.println( "CODIGO: " + codigo );
                String designacao = rs.getString("designacao");
                String categoria = rs.getString("categoria");
                String qtd = ((rs.getLong("cod_familia") == 1) ? "-" : String.valueOf(rs.getLong("qtd")));
                double precoVenda = rs.getDouble("preco_venda");

                String estadoCritico = ((rs.getInt("cod_familia") == 1) ? "-" : rs.getString("estado_critico"));

                if (Objects.isNull(estadoCritico) || estadoCritico.equals("0")) {
                    estadoCritico = "false";
                } else if (estadoCritico.equals("1")) {
                    estadoCritico = "true";
                }

                BuscaModeloProduto bmp = new BuscaModeloProduto();
                bmp.setCodigo(codigo);
                bmp.setDesignacao(designacao);
                bmp.setCategoria(categoria);
                bmp.setQtd(qtd);
                bmp.setPrecoVenda(precoVenda);
                bmp.setEstadoCritico(estadoCritico);

                busca.add(bmp);

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        System.out.println("SIZE_: " + busca.size());

        conexaoTemp.close();

        return busca;
    }

    public List<TbStock> findStockByDesignacaoProduto(int idArmazem, String designacao) {

        String FIND_ALL = "SELECT s.* FROM tb_stock s INNER JOIN tb_produto p ON p.codigo = s.cod_produto_codigo WHERE s.cod_armazem = " + idArmazem + " AND p.status <> 'Desactivo' AND p.designacao LIKE '%" + designacao + "%' ";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        System.out.println("Query " + FIND_ALL);
        List<TbStock> lista_stock = new ArrayList<>();
        TbStock stock;
        try {

            if (result.next()) {
                stock = new TbStock();
                stock.setCodigo(result.getInt("codigo"));
                stock.setCodProdutoCodigo(new TbProduto(result.getInt("cod_produto_codigo")));
                stock.setDataEntrada(result.getDate("dataEntrada"));
//                stock.setDataEntrada( result.getDate("data_entrada" ) );
                stock.setQuantidadeExistente(result.getDouble("quantidade_existente"));
                stock.setStatus(result.getString("status"));
                stock.setPrecoVenda(result.getBigDecimal("preco_venda"));
                stock.setQuantCritica(result.getInt("quant_critica"));
                stock.setQuantBaixa(result.getInt("quant_baixa"));
                stock.setQuantidadeAntiga(result.getDouble("quantidade_antiga"));
                stock.setCodArmazem(new TbArmazem(result.getInt("cod_armazem")));
                stock.setPrecoVendaGrosso(result.getBigDecimal("preco_venda_grosso"));
                stock.setQtdGrosso(result.getInt("qtd_grosso"));
                stock.setPrecoVendaFabrica(result.getBigDecimal("preco_venda_fabrica"));
                lista_stock.add(stock);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista_stock;

    }

    public List<TbProduto> get_all_produtos_by_id_tipo_produto_and_id_armazem(int idTipoProduto, int idArmazem) {

//        String FIND__BY_CODIGO = "SELECT * FROM tb_stock s WHERE s.cod_produto_codigo = " + idProduto + " AND s.cod_armazem = " + idArmazem;s.cod_armazem = " + idArmazem + " AND
        String FIND__BY_CODIGO = " SELECT p.* FROM tb_stock s INNER JOIN tb_produto p ON p.codigo = s.cod_produto_codigo WHERE p.status <> 'Desactivo' AND p.cod_Tipo_Produto = " + idTipoProduto + " AND s.cod_armazem = " + idArmazem;
        ResultSet result = conexao.executeQuery(FIND__BY_CODIGO);
//        TbStock stock = null;
        List<TbProduto> lista_stock = new ArrayList<>();
        TbProduto produto;
        try {

            while (result.next()) {
                produto = new TbProduto();

                produto.setCodigo(result.getInt("codigo"));
                produto.setDesignacao(result.getString("designacao"));
                produto.setPreco(result.getBigDecimal("preco"));
                produto.setDataFabrico(result.getDate("data_fabrico"));
                produto.setDataExpiracao(result.getDate("data_expiracao"));
                produto.setCodBarra(result.getString("codBarra"));
                produto.setStatus(result.getString("status"));
                produto.setDataEntrada(result.getDate("data_entrada"));
                produto.setStocavel(result.getString("stocavel"));
                produto.setPrecoVenda(result.getDouble("preco_venda"));
                produto.setPercentagemDesconto(result.getDouble("percentagem_desconto"));
                produto.setQuantidadeDesconto(result.getInt("quantidade_desconto"));
                produto.setCodigoManual(result.getString("codigo_manual"));
                produto.setCodUnidade(new Unidade(result.getInt("cod_unidade")));
                produto.setCodLocal(new TbLocal(result.getInt("cod_local")));
                produto.setCodFornecedores(new TbFornecedor(result.getInt("cod_fornecedores")));
                produto.setCodTipoProduto(new TbTipoProduto(result.getInt("cod_Tipo_Produto")));
                produto.setFkModelo(new Modelo(result.getInt("fk_modelo")));
                produto.setFkGrupo(new Grupo(result.getInt("fk_grupo")));
                produto.setPhoto(result.getBytes("photo"));
                produto.setStatusIva(result.getString("status_iva"));
                produto.setCozinha(result.getString("cozinha")); // gestão de mesas: talão da cozinha
                lista_stock.add(produto);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista_stock;

    }

    public List<TbProduto> get_all_produtos_by_id_tipo_produto_and_id_armazem_and_grupo(int idTipoProduto, int idArmazem, int idGrupo) {

//        String FIND__BY_CODIGO = "SELECT * FROM tb_stock s WHERE s.cod_produto_codigo = " + idProduto + " AND s.cod_armazem = " + idArmazem;s.cod_armazem = " + idArmazem + " AND
        String FIND__BY_CODIGO = " SELECT p.* FROM tb_stock s "
                + " INNER JOIN tb_produto p ON p.codigo = s.cod_produto_codigo "
                + " WHERE p.cod_Tipo_Produto = " + idTipoProduto
                + " AND s.cod_armazem = " + idArmazem
                + " AND p.fk_grupo = " + idGrupo
                + " AND p.status <> 'Desactivo'";
        ResultSet result = conexao.executeQuery(FIND__BY_CODIGO);
//        TbStock stock = null;
        List<TbProduto> lista_stock = new ArrayList<>();
        TbProduto produto;
        try {

            while (result.next()) {
                produto = new TbProduto();
                produto.setCodigo(result.getInt("codigo"));
                produto.setDesignacao(result.getString("designacao"));
                produto.setPreco(result.getBigDecimal("preco"));
                produto.setDataFabrico(result.getDate("data_fabrico"));
                produto.setDataExpiracao(result.getDate("data_expiracao"));
                produto.setCodBarra(result.getString("codBarra"));
                produto.setStatus(result.getString("status"));
                produto.setDataEntrada(result.getDate("data_entrada"));
                produto.setStocavel(result.getString("stocavel"));
                produto.setPrecoVenda(result.getDouble("preco_venda"));
                produto.setPercentagemDesconto(result.getDouble("percentagem_desconto"));
                produto.setQuantidadeDesconto(result.getInt("quantidade_desconto"));
                produto.setCodigoManual(result.getString("codigo_manual"));
                produto.setCodUnidade(new Unidade(result.getInt("cod_unidade")));
                produto.setCodLocal(new TbLocal(result.getInt("cod_local")));
                produto.setCodFornecedores(new TbFornecedor(result.getInt("cod_fornecedores")));
                produto.setCodTipoProduto(new TbTipoProduto(result.getInt("cod_Tipo_Produto")));
                produto.setFkModelo(new Modelo(result.getInt("fk_modelo")));
                produto.setFkGrupo(new Grupo(result.getInt("fk_grupo")));
                produto.setPhoto(result.getBytes("photo"));
                produto.setStatusIva(result.getString("status_iva"));
                produto.setCozinha(result.getString("cozinha")); // gestão de mesas: talão da cozinha
                lista_stock.add(produto);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista_stock;

    }

    public TbStock getStockByCodBarraAndIdArmazem(String codBarra, int idArmazem) {

//        String FIND__BY_CODIGO = "SELECT * FROM tb_stock s WHERE s.cod_produto_codigo.codBarra = '" + codBarra  + "' AND s.cod_armazem = " + idArmazem;
//        String FIND_ALL = "SELECT s.* FROM tb_stock s INNER JOIN tb_produto p ON p.codigo = s.cod_produto_codigo WHERE s.cod_armazem = " + idArmazem  + " AND p.designacao LIKE '%" + designacao+ "%' ";
        String FIND__BY_CODIGO = "SELECT s.* FROM tb_stock s "
                + " INNER JOIN tb_produto p ON p.codigo = s.cod_produto_codigo "
                + " WHERE p.status <> 'Desactivo' AND p.codBarra = '" + codBarra + "' AND s.cod_armazem = " + idArmazem;
        ResultSet result = conexao.executeQuery(FIND__BY_CODIGO);
        TbStock stock = null;
        try {

            if (result.next()) {
                stock = new TbStock();
                stock.setCodigo(result.getInt("codigo"));
                stock.setCodProdutoCodigo(new TbProduto(result.getInt("cod_produto_codigo")));
                stock.setDataEntrada(result.getDate("dataEntrada"));
//                stock.setDataEntrada( result.getDate("data_entrada" ) );
                stock.setQuantidadeExistente(result.getDouble("quantidade_existente"));
                stock.setStatus(result.getString("status"));
                stock.setPrecoVenda(result.getBigDecimal("preco_venda"));
                stock.setQuantCritica(result.getInt("quant_critica"));
                stock.setQuantBaixa(result.getInt("quant_baixa"));
                stock.setQuantidadeAntiga(result.getDouble("quantidade_antiga"));
                stock.setCodArmazem(new TbArmazem(result.getInt("cod_armazem")));
                stock.setPrecoVendaGrosso(result.getBigDecimal("preco_venda_grosso"));
                stock.setQtdGrosso(result.getInt("qtd_grosso"));
                stock.setPrecoVendaFabrica(result.getBigDecimal("preco_venda_fabrica"));

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stock;

    }

    public TbStock getStockByCodManualAndIdArmazem(String codManueal, int idArmazem) {

//        String FIND__BY_CODIGO = "SELECT * FROM tb_stock s WHERE s.cod_produto_codigo.codBarra = '" + codBarra  + "' AND s.cod_armazem = " + idArmazem;
//        String FIND_ALL = "SELECT s.* FROM tb_stock s INNER JOIN tb_produto p ON p.codigo = s.cod_produto_codigo WHERE s.cod_armazem = " + idArmazem  + " AND p.designacao LIKE '%" + designacao+ "%' ";
        String FIND__BY_CODIGO = "SELECT s.* FROM tb_stock s "
                + " INNER JOIN tb_produto p ON p.codigo = s.cod_produto_codigo "
                + " WHERE p.status <> 'Desactivo' AND p.codigo_manual = '" + codManueal + "' AND s.cod_armazem = " + idArmazem;
        ResultSet result = conexao.executeQuery(FIND__BY_CODIGO);
        TbStock stock = null;
        try {

            if (result.next()) {
                stock = new TbStock();
                stock.setCodigo(result.getInt("codigo"));
                stock.setCodProdutoCodigo(new TbProduto(result.getInt("cod_produto_codigo")));
                stock.setDataEntrada(result.getDate("dataEntrada"));
//                stock.setDataEntrada( result.getDate("data_entrada" ) );
                stock.setQuantidadeExistente(result.getDouble("quantidade_existente"));
                stock.setStatus(result.getString("status"));
                stock.setPrecoVenda(result.getBigDecimal("preco_venda"));
                stock.setQuantCritica(result.getInt("quant_critica"));
                stock.setQuantBaixa(result.getInt("quant_baixa"));
                stock.setQuantidadeAntiga(result.getDouble("quantidade_antiga"));
                stock.setCodArmazem(new TbArmazem(result.getInt("cod_armazem")));
                stock.setPrecoVendaGrosso(result.getBigDecimal("preco_venda_grosso"));
                stock.setQtdGrosso(result.getInt("qtd_grosso"));
                stock.setPrecoVendaFabrica(result.getBigDecimal("preco_venda_fabrica"));

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stock;

    }

    public boolean adicionar_quantidades(int cod, double quantidade, double qtdCritica, double qtdBaixa, int idArmazem) {

        double qtdExistente = getQuantidadeProduto(cod, idArmazem);
        System.out.println("QTD_EXISTENTE: " + qtdExistente);
        double qtdUpdate = (qtdExistente + quantidade);
        System.out.println("QTD_UPDATE: " + qtdUpdate);
        String sql = "UPDATE tb_stock SET quantidade_existente =  " + qtdUpdate + ",  "
                + " quant_critica = " + qtdCritica + ",  "
                + " quant_baixa = " + qtdBaixa
                + " WHERE cod_produto_codigo = " + cod + " AND  cod_armazem = " + idArmazem;
        return conexao.executeUpdate(sql);

    }

    public boolean adicionar_quantidades(int cod, double quantidade, double qtdCritica,
            double qtdBaixa, Date dataEntrada, int idArmazem) {

        double qtdExistente = getQuantidadeProduto(cod, idArmazem);
        double qtdUpdate = qtdExistente + quantidade;

        String sql = "UPDATE tb_stock SET quantidade_existente = ?, "
                + "quant_critica = ?, "
                + "dataEntrada = ?, "
                + "quant_baixa = ? "
                + "WHERE cod_produto_codigo = ? AND cod_armazem = ?";

        try (PreparedStatement ps = conexao.getConnection().prepareStatement(sql)) {

            ps.setDouble(1, qtdUpdate);
            ps.setDouble(2, qtdCritica);

            // ⚠️ Conversão correta de java.util.Date → java.sql.Date
            if (dataEntrada != null) {
                ps.setTimestamp(3, new java.sql.Timestamp(dataEntrada.getTime()));
            } else {
                ps.setNull(3, java.sql.Types.TIMESTAMP);
            }
//        if (dataEntrada != null) {
//            ps.setDate(3, new java.sql.Date(dataEntrada.getTime()));
//        } else {
//            ps.setNull(3, java.sql.Types.DATE);
//        }

            ps.setDouble(4, qtdBaixa);
            ps.setInt(5, cod);
            ps.setInt(6, idArmazem);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace(); // ⚠️ NÃO ENGOLIR ERROS
            return false;
        }
    }

//    public boolean adicionar_quantidades(int cod, double quantidade, double qtdCritica, double qtdBaixa, Date dataEntrada, int idArmazem) {
//
//        double qtdExistente = getQuantidadeProduto(cod, idArmazem);
//        System.out.println("QTD_EXISTENTE: " + qtdExistente);
//        double qtdUpdate = (qtdExistente + quantidade);
//        System.out.println("QTD_UPDATE: " + qtdUpdate);
//        String sql = "UPDATE tb_stock SET quantidade_existente =  " + qtdUpdate + ",  "
//                + " quant_critica = " + qtdCritica + ",  "
//                + " dataEntrada = " + dataEntrada + ",  "
//                + " quant_baixa = " + qtdBaixa
//                + " WHERE cod_produto_codigo = " + cod + " AND  cod_armazem = " + idArmazem;
//        return conexao.executeUpdate(sql);
//
//    }
    public boolean adicionar_quantidades(int cod, double quantidade, int idArmazem) {

        double qtdExistente = getQuantidadeProduto(cod, idArmazem);
//        System.out.println( "QTD_EXISTENTE: " + qtdExistente );
        double qtdUpdate = (qtdExistente + quantidade);
//        System.out.println( "QTD_UPDATE: " + qtdUpdate );
        String sql = "UPDATE tb_stock SET quantidade_existente =  " + qtdUpdate
                + " WHERE cod_produto_codigo = " + cod + " AND  cod_armazem = " + idArmazem;
        return conexao.executeUpdate(sql);

    }

    public static boolean adicionar_quantidades(int cod, double quantidade, int idArmazem, BDConexao conexao) {

        double qtdExistente = getQuantidadeProduto(cod, idArmazem, conexao);
//        System.out.println( "QTD_EXISTENTE: " + qtdExistente );
        double qtdUpdate = (qtdExistente + quantidade);
//        System.out.println( "QTD_UPDATE: " + qtdUpdate );
        String sql = "UPDATE tb_stock SET quantidade_existente =  " + qtdUpdate
                + " WHERE cod_produto_codigo = " + cod + " AND  cod_armazem = " + idArmazem;
        return conexao.executeUpdate(sql);

    }

//        
//    public static void actualizar_quantidade( int cod, double quantidade )
//    {
//
//        String sql = "UPDATE tb_stock SET quantidade_existente =  " + ( getQuantidadeProduto( cod ) - quantidade ) + " WHERE cod_produto_codigo = " + cod + " AND  cod_armazem = " + getCodigoArmazem();
//        System.out.println( "Quantidade   : " + quantidade );
//        conexao.executeUpdate( sql );
//
//    }
    public boolean subtrair_quantidades(int cod, double quantidade, int idArmazem) {

        double qtdExistente = getQuantidadeProduto(cod, idArmazem);
        double qtdUpdate = (qtdExistente - quantidade);
//        System.out.println( "QTD_UPDATE: " + qtdUpdate );
        String sql = "UPDATE tb_stock SET quantidade_existente =  " + qtdUpdate
                + " WHERE cod_produto_codigo = " + cod + " AND  cod_armazem = " + idArmazem;
        return conexao.executeUpdate(sql);

    }

    public static boolean subtrair_quantidades(int cod, double quantidade, int idArmazem, BDConexao conexao) {

        double qtdExistente = getQuantidadeProduto(cod, idArmazem, conexao);
        double qtdUpdate = (qtdExistente - quantidade);
//        System.out.println( "QTD_UPDATE: " + qtdUpdate );
        String sql = "UPDATE tb_stock SET quantidade_existente =  " + qtdUpdate
                + " WHERE cod_produto_codigo = " + cod + " AND  cod_armazem = " + idArmazem;
        return conexao.executeUpdate(sql);

    }

    public double getQuantidadeProduto(int cod_produto, int idArmazem) {
        String sql = "SELECT quantidade_existente FROM  tb_stock WHERE  cod_produto_codigo = " + cod_produto + " AND cod_armazem = " + idArmazem;
        ResultSet rs = conexao.executeQuery(sql);
        try {
            if (rs.next()) {
                return rs.getDouble("quantidade_existente");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return 0;
        }

        return 0;
    }

    public Vector<BuscaModeloProduto> getFonteComprasSemRefeicao(int idArmazem, int codJanela) {
        BDConexao conexaoTemp = BDConexao.getInstancia();
        Vector<BuscaModeloProduto> busca = new Vector<>();

        // Define a condição para filtrar famílias de produtos
        String condicao = (codJanela != DVML.JANELA_COMPRA) ? "IN(1,2)" : "IN(2)";

        // Query otimizada e sem duplicações
        String sql
                = "SELECT "
                + "   p.codigo AS codigo, "
                + "   p.designacao AS designacao, "
                + "   tp.designacao AS categoria, "
                + "   f.pk_familia AS cod_familia, "
                + "   s.quantidade_existente AS qtd, "
                + "   s.quant_critica AS quant_critica, "
                + "   s.quant_baixa AS quant_baixa, "
                + "   CASE "
                + "       WHEN s.quant_baixa < s.quantidade_existente "
                + "            AND s.quantidade_existente < s.quant_critica "
                + "       THEN TRUE "
                + "       ELSE FALSE "
                + "   END AS estado_critico, "
                + "   pr.preco_venda AS preco_venda "
                + "FROM tb_produto p "
                + "INNER JOIN tb_tipo_produto tp ON tp.codigo = p.cod_Tipo_Produto "
                + "INNER JOIN familia f ON f.pk_familia = tp.fk_familia "
                + "LEFT JOIN tb_stock s ON s.cod_produto_codigo = p.codigo AND s.cod_armazem = ? "
                + "LEFT JOIN tb_preco pr ON pr.pk_preco = ( "
                + "    SELECT MAX(pk_preco) "
                + "    FROM tb_preco "
                + "    WHERE fk_produto = p.codigo AND qtd_baixo = 0 "
                + ") "
                + "WHERE p.status = 'Activo' AND p.fk_grupo <> 3 AND f.pk_familia " + condicao + " "
                + "ORDER BY p.designacao";

        try (PreparedStatement ps = conexaoTemp.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idArmazem);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BuscaModeloProduto bmp = new BuscaModeloProduto();

                    int codFamilia = rs.getInt("cod_familia");

                    bmp.setCodigo(rs.getInt("codigo"));
                    bmp.setDesignacao(rs.getString("designacao"));
                    bmp.setCategoria(rs.getString("categoria"));

                    if (codFamilia == 1) {
                        bmp.setQtd("-");
                        bmp.setEstadoCritico("-");
                    } else {
                        long qtd = rs.getLong("qtd");
                        boolean estadoCritico = rs.getBoolean("estado_critico");
                        bmp.setQtd(String.valueOf(qtd));
                        bmp.setEstadoCritico(String.valueOf(estadoCritico));
                    }

                    bmp.setPrecoVenda(rs.getDouble("preco_venda"));
                    busca.add(bmp);
                }
            }

        } catch (SQLException e) {
            System.err.println("Erro ao buscar produtos: " + e.getMessage());
            e.printStackTrace();
        } finally {
            conexaoTemp.close();
        }

        System.out.println("TOTAL DE REGISTOS: " + busca.size());
        return busca;
    }

//    public Vector<BuscaModeloProduto> getFonteComprasSemRefeicao( int idArmazem, int codJanela )
//    {
//
//        BDConexao conexaoTemp = BDConexao.getInstancia();
//
//        String codicao = ( codJanela != DVML.JANELA_COMPRA ) ? "IN(1,2)" : "IN(2)";
//        Vector<BuscaModeloProduto> busca = new Vector<>();
//        String sql = "SELECT "
//                + "	p.codigo AS codigo , "
//                + "     p.designacao AS designacao, "
//                + "	tp.designacao AS categoria, "
//                + "	f.pk_familia AS cod_familia, "
//                + "     ("
//                + "		 SELECT  quantidade_existente FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem
//                + "     ) AS qtd, "
//                + "     ("
//                + "		  ("
//                + "			(SELECT  quant_baixa FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem + ")  < "
//                + "			(SELECT  quantidade_existente FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem =    " + idArmazem + ") "
//                + "		  )"
//                + "          AND  "
//                + "		  ( "
//                + "                     (SELECT  quantidade_existente FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem + ") <"
//                + "                     (SELECT  quant_critica FROM tb_stock WHERE cod_produto_codigo = p.codigo AND cod_armazem = " + idArmazem + ") "
//                + "		  ) "
//                + "     ) AS estado_critico , "
//                + "	 ("
//                + "       SELECT preco_venda FROM tb_preco where fk_produto = p.codigo AND qtd_baixo = 0 ORDER BY pk_preco DESC LIMIT 1 "
//                + "	 ) AS preco_venda "
//                + "FROM tb_produto p "
//                + "INNER JOIN tb_tipo_produto tp ON tp.codigo = p.cod_Tipo_Produto "
//                + "INNER JOIN familia f ON f.pk_familia = tp.fk_familia "
//                + " WHERE p.fk_grupo <> 3 AND f.pk_familia " + codicao + " "
//                + "GROUP BY p.codigo "
//                + "ORDER BY p.designacao ";
//
//        System.out.println( sql );
//        ResultSet rs = conexaoTemp.executeQuery( sql );
//        try
//        {
//            while ( rs.next() )
//            {
//
//                int codigo = rs.getInt( "codigo" );
//                String designacao = rs.getString( "designacao" );
//                String categoria = rs.getString( "categoria" );
//                String qtd = ( ( rs.getLong( "cod_familia" ) == 1 ) ? "-" : String.valueOf( rs.getLong( "qtd" ) ) );
//                double precoVenda = rs.getDouble( "preco_venda" );
//
//                String estadoCritico = ( ( rs.getInt( "cod_familia" ) == 1 ) ? "-" : rs.getString( "estado_critico" ) );
//
//                if ( Objects.isNull( estadoCritico ) || estadoCritico.equals( "0" ) )
//                {
//                    estadoCritico = "false";
//                }
//                else if ( estadoCritico.equals( "1" ) )
//                {
//                    estadoCritico = "true";
//                }
//
//                BuscaModeloProduto bmp = new BuscaModeloProduto();
//                bmp.setCodigo( codigo );
//                bmp.setDesignacao( designacao );
//                bmp.setCategoria( categoria );
//                bmp.setQtd( qtd );
//                bmp.setPrecoVenda( precoVenda );
//                bmp.setEstadoCritico( estadoCritico );
//
//                busca.add( bmp );
//
//            }
//
//        }
//        catch ( SQLException e )
//        {
//            e.printStackTrace();
//        }
//
//        System.out.println( "SIZE_: " + busca.size() );
//
//        conexaoTemp.close();
//
//        return busca;
//    }
    public static double getQuantidadeProduto(int cod_produto, int idArmazem, BDConexao conexao) {
        String sql = "SELECT quantidade_existente FROM  tb_stock WHERE  cod_produto_codigo = " + cod_produto + " AND cod_armazem = " + idArmazem;
        ResultSet rs = conexao.executeQuery(sql);
        try {
            if (rs.next()) {
                return rs.getDouble("quantidade_existente");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return 0;
        }

        return 0;
    }

    public void salvarAcertos(Connection conn, int codArmazem, List<Object[]> linhas, int usuarioId) throws SQLException {
        String updateStock = "UPDATE tb_stock SET quantidade_existente = ? WHERE cod_produto_codigo = ? AND cod_armazem = ?";
        String insertAcerto = "INSERT INTO acerto_stock (cod_produto, cod_armazem, quantidade_antes, quantidade_acerto, quantidade_depois, usuario_id, data, hora) VALUES (?, ?, ?, ?, ?, ?, CURRENT_DATE, CURRENT_TIME)";

        try (
                PreparedStatement pstUpdate = conn.prepareStatement(updateStock); PreparedStatement pstInsert = conn.prepareStatement(insertAcerto)) {
            conn.setAutoCommit(false); // Início da transação

            for (Object[] linha : linhas) {
                int codProduto = (Integer) linha[0];
                double qtdAntes = Double.parseDouble(linha[5].toString());
                double qtdAcerto = Double.parseDouble(linha[6].toString());
                double qtdDepois = Double.parseDouble(linha[7].toString());

                if (qtdAcerto != 0) {
                    // Atualiza tb_stock
                    pstUpdate.setDouble(1, qtdDepois);
                    pstUpdate.setInt(2, codProduto);
                    pstUpdate.setInt(3, codArmazem);
                    pstUpdate.addBatch();

                    // Insere histórico em acerto_stock
                    pstInsert.setInt(1, codProduto);
                    pstInsert.setInt(2, codArmazem);
                    pstInsert.setDouble(3, qtdAntes);
                    pstInsert.setDouble(4, qtdAcerto);
                    pstInsert.setDouble(5, qtdDepois);
                    pstInsert.setInt(6, usuarioId);
                    pstInsert.addBatch();
                }
            }

            pstUpdate.executeBatch();
            pstInsert.executeBatch();

            conn.commit(); // Confirma tudo
        } catch (SQLException e) {
            conn.rollback(); // Desfaz tudo em caso de erro
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

//public void salvarAcertoLinha(Connection conn, int codProduto, int codArmazem, int usuarioId,
//                              String nomeUsuario, String designacaoProduto, String designacaoArmazem,
//                              double qtdAntes, double qtdAcerto, double qtdDepois) throws SQLException {
//
//    String sqlUpdateStock = "UPDATE tb_stock SET quantidade_existente = ? WHERE cod_produto_codigo = ? AND cod_armazem = ?";
//    String sqlInsertAcerto = "INSERT INTO acerto_stock (data_hora, cod_produto, designacao_produto, cod_usuario, nome_usuario, qtd_anterior, qtd_acerto, qtd_depois, cod_armazem, designcao_armazem) "
//                           + "VALUES (NOW(), ?, ?, ?, ?, ?, ?, ?, ?, ?)";
//
//    try {
//        conn.setAutoCommit(false); // iniciar transação
//
//        try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdateStock);
//             PreparedStatement psInsert = conn.prepareStatement(sqlInsertAcerto)) {
//
//            // --- Atualiza tb_stock ---
//            psUpdate.setDouble(1, qtdDepois);
//            psUpdate.setInt(2, codProduto);
//            psUpdate.setInt(3, codArmazem);
//            psUpdate.executeUpdate();
//
//            // --- Insere histórico acerto_stock ---
//            psInsert.setInt(1, codProduto);
//            psInsert.setString(2, designacaoProduto);
//            psInsert.setInt(3, usuarioId);
//            psInsert.setString(4, nomeUsuario);
//            psInsert.setDouble(5, qtdAntes);
//            psInsert.setDouble(6, qtdAcerto);
//            psInsert.setDouble(7, qtdDepois);
//            psInsert.setInt(8, codArmazem);
//            psInsert.setString(9, designacaoArmazem);
//            psInsert.executeUpdate();
//
//            conn.commit(); // commit transação
//        } catch (SQLException e) {
//            conn.rollback();
//            throw e;
//        } finally {
//            conn.setAutoCommit(true);
//        }
//    } catch (SQLException e) {
//        throw e;
//    }
//}
    public void salvarAcertoLinha(Connection conn,
            int codProduto,
            int codArmazem,
            int usuarioId,
            String nomeUsuario,
            String designacaoProduto,
            String designacaoArmazem,
            double qtdAntes,
            double qtdAcerto,
            double qtdDepois) throws SQLException {

        String sqlAcerto = "INSERT INTO acerto_stock "
                + "(data_hora, cod_produto, designacao_produto, cod_usuario, nome_usuario, "
                + "qtd_anterior, qtd_acerto, qtd_depois, cod_armazem, designcao_armazem) "
                + "VALUES (NOW(), ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String sqlStock = "UPDATE tb_stock "
                + "SET quantidade_existente = ? "
                + "WHERE cod_produto_codigo = ? AND cod_armazem = ?";

        // inicia transação
        boolean autoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);

        try (
                PreparedStatement psAcerto = conn.prepareStatement(sqlAcerto); PreparedStatement psStock = conn.prepareStatement(sqlStock)) {
            // --- grava acerto_stock ---
            psAcerto.setInt(1, codProduto);
            psAcerto.setString(2, designacaoProduto);
            psAcerto.setInt(3, usuarioId);
            psAcerto.setString(4, nomeUsuario);
            psAcerto.setDouble(5, qtdAntes);
            psAcerto.setDouble(6, qtdAcerto);
            psAcerto.setDouble(7, qtdDepois);
            psAcerto.setInt(8, codArmazem);
            psAcerto.setString(9, designacaoArmazem);
            psAcerto.executeUpdate();

            // --- atualiza tb_stock ---
            psStock.setDouble(1, qtdDepois);
            psStock.setInt(2, codProduto);
            psStock.setInt(3, codArmazem);
            psStock.executeUpdate();

            // confirma transação
            conn.commit();

        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            // restaura autoCommit
            conn.setAutoCommit(autoCommit);
        }
    }

}
