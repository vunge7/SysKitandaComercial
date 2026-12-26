/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package comercial.controller;

import entity.Familia;
import entity.Grupo;
import entity.Modelo;
import entity.TbFornecedor;
import entity.TbLocal;
import entity.TbProduto;
import entity.TbStock;
import entity.TbTipoProduto;
import entity.Unidade;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Vector;
import util.BDConexao;
import util.DVML;
import util.LogActividadeUtil;
import util.MetodosUtil;
import static util.MetodosUtil.normalizarDesignacao;

/**
 *
 * @author Martinho Luis & Domingos Dala Vunge
 */
public class ProdutosController implements EntidadeFactory {

    /**
     * Último preço de retalho em cada produto (GROUP BY fk_produto): escalão que
     * começa em 0, senão em 1, senão o último. O último registo de tb_preco é o
     * do grosso e não pode aparecer como preço de venda.
     */
    private static final String SQL_ID_PRECO_RETALHO
            = "COALESCE(MAX(IF(qtd_baixo = 0, pk_preco, NULL)), "
            + "MAX(IF(qtd_baixo = 1, pk_preco, NULL)), MAX(pk_preco))";

    private BDConexao conexao;

    public ProdutosController(BDConexao conexao) {
        this.conexao = conexao;
    }

    @Override
    public boolean salvar(Object object) {

        TbProduto produto = (TbProduto) object;
        PreparedStatement stmt;
        System.out.println("UNIDADE CONTROLLER: " + produto.getCodUnidade());
        String INSERT = "INSERT INTO tb_produto( "
                + " designacao, preco, data_fabrico, data_expiracao, "
                + " codBarra, status, data_entrada, stocavel, "
                + " preco_venda, "
                + " quantidade_desconto , codigo_manual , cod_unidade , cod_local , "
                + " cod_fornecedores , cod_Tipo_Produto , fk_modelo , fk_grupo , "
                + " photo , status_iva , cozinha , unidade_compra , factor_conversao , controla_lote, cod_user_create, user_create "
                + ")"
                + " VALUES("
                + " ? , ?, ? , ?, "
                + " ? , ?, ? , ?, "
                + " ? , ?, ? , ?, "
                + " ? , ?, ? , ?, "
                + " ? , ?, ?, ?, ?, ?, ?, ?, ? "
                //                + " ?"
                + " ) ";

        try {

            stmt = BDConexao.getConnection().prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS);

            int cod = 1;
            stmt.setString(cod++, produto.getDesignacao());
            stmt.setBigDecimal(cod++, produto.getPreco());
            stmt.setString(cod++, MetodosUtil.getDataBanco(produto.getDataFabrico()));
            stmt.setString(cod++, MetodosUtil.getDataBanco(produto.getDataExpiracao()));

            stmt.setString(cod++, produto.getCodBarra());
            stmt.setString(cod++, produto.getStatus());
            stmt.setString(cod++, MetodosUtil.getDataBanco(produto.getDataEntrada()));
            stmt.setString(cod++, produto.getStocavel());

            stmt.setDouble(cod++, produto.getPrecoVenda());
//            stmt.setDouble( cod++, produto.getPercentagemDesconto() );
            stmt.setInt(cod++, produto.getQuantidadeDesconto());
            stmt.setString(cod++, produto.getCodigoManual());

            stmt.setInt(cod++, produto.getCodUnidade().getPkUnidade());
            stmt.setInt(cod++, produto.getCodLocal().getCodigo());
            stmt.setInt(cod++, produto.getCodFornecedores().getCodigo());
            stmt.setInt(cod++, produto.getCodTipoProduto().getCodigo());

            stmt.setInt(cod++, produto.getFkModelo().getPkModelo());
            stmt.setInt(cod++, produto.getFkGrupo().getPkGrupo());
            stmt.setBytes(cod++, produto.getPhoto());

            stmt.setString(cod++, produto.getStatusIva());
            stmt.setString(cod++, produto.getCozinha());
            stmt.setDouble(cod++, produto.getUnidadeCompra());
            stmt.setDouble(cod++, produto.getFactorConversao());
            stmt.setBoolean(cod++, produto.getControlaLote());
            stmt.setInt(cod++, produto.getCodUserCreate());
            stmt.setString(cod++, produto.getUserCreate());
            stmt.executeUpdate();

            Integer idGerado = null;
            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                if (chaves.next()) {
                    idGerado = chaves.getInt(1);
                }
            }
            stmt.close();

            LogActividadeUtil.registar(LogActividadeUtil.MODULO_PRODUTOS, LogActividadeUtil.CRIAR,
                    "tb_produto", idGerado, "Criou o produto: " + produto.getDesignacao(),
                    null, LogActividadeUtil.formatar(retratoProduto(produto)));
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;

    }

    public int getIdProduto(String designacao) {
        String FIND_BY_CODIGO = "SELECT codigo AS id FROM tb_produto WHERE designacao = '" + designacao + "'";
        ResultSet result = conexao.executeQuery(FIND_BY_CODIGO);
        try {
            if (result.next()) {
                return result.getInt("id");

            }
        } catch (SQLException e) {
//            e.printStackTrace();
        }
        return 0;

    }

    public static List<TbProduto> buscarProdutosComStock(LocalDate inicio, LocalDate fim) throws Exception {

        List<TbProduto> lista = new ArrayList<>();

        String sql = "SELECT DISTINCT p.* "
                + "FROM tb_produto p "
                + "INNER JOIN tb_stock s ON s.cod_produto_codigo = p.codigo "
                + "WHERE s.dataEntrada BETWEEN ? AND ?";

        Connection conn = BDConexao.getConnection(); // ligação partilhada: não fechar
        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, java.sql.Timestamp.valueOf(inicio.atStartOfDay()));
            ps.setTimestamp(2, java.sql.Timestamp.valueOf(fim.atTime(23, 59, 59)));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    TbProduto p = new TbProduto();

                    p.setCodigo(rs.getInt("codigo"));
                    p.setDesignacao(rs.getString("designacao"));
                    p.setPreco(rs.getBigDecimal("preco"));
                    p.setCodBarra(rs.getString("codBarra"));
                    p.setStatus(rs.getString("status"));
                    p.setStocavel(rs.getString("stocavel"));
                    p.setPrecoVenda(rs.getDouble("preco_venda"));
                    p.setPercentagemDesconto(rs.getDouble("percentagem_desconto"));
                    p.setQuantidadeDesconto(rs.getInt("quantidade_desconto"));
                    p.setCodigoManual(rs.getString("codigo_manual"));
                    p.setCozinha(rs.getString("cozinha"));
                    p.setStatusIva(rs.getString("status_iva"));
                    p.setUnidadeCompra(rs.getDouble("unidade_compra"));
                    p.setFactorConversao(rs.getDouble("factor_conversao"));
                    p.setControlaLote(rs.getBoolean("controla_lote"));

                    // Datas
                    p.setDataEntrada(rs.getDate("data_entrada"));
                    p.setDataFabrico(rs.getDate("data_fabrico"));
                    p.setDataExpiracao(rs.getDate("data_expiracao"));

                    lista.add(p);
                }
            }

        } catch (Exception e) {
            throw new Exception("Erro ao buscar produtos com stock: " + e.getMessage(), e);
        }

        return lista;
    }

    public static List<TbProduto> buscarProdutosComStockSaft(LocalDate inicio, LocalDate fim) throws Exception {

        List<TbProduto> lista = new ArrayList<>();

        String sql = "SELECT p.codigo, p.designacao, p.stocavel, "
                + "s.quantidade_existente, s.preco_venda "
                + "FROM tb_produto p "
                + "INNER JOIN tb_stock s ON s.cod_produto_codigo = p.codigo "
                + "WHERE s.dataEntrada BETWEEN ? AND ?";

        Connection conn = BDConexao.getConnection(); // ligação partilhada: não fechar
        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, java.sql.Timestamp.valueOf(inicio.atStartOfDay()));
            ps.setTimestamp(2, java.sql.Timestamp.valueOf(fim.atTime(23, 59, 59)));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    TbProduto p = new TbProduto();
                    p.setCodigo(rs.getInt("codigo"));
                    p.setDesignacao(rs.getString("designacao"));
                    p.setStocavel(rs.getString("stocavel"));

                    // 🔥 CRIAR STOCK MANUALMENTE
                    TbStock stock = new TbStock();
                    stock.setQuantidadeExistente(rs.getDouble("quantidade_existente"));
                    stock.setPrecoVenda(rs.getBigDecimal("preco_venda"));

                    // 🔥 ASSOCIAR AO PRODUTO
                    List<TbStock> listaStock = new ArrayList<>();
                    listaStock.add(stock);

                    p.setTbStockList(listaStock);

                    lista.add(p);
                }
            }

        } catch (Exception e) {
            throw new Exception("Erro ao buscar produtos com stock: " + e.getMessage(), e);
        }

        return lista;
    }

    public boolean desactivar(BDConexao conexao, TbProduto produto) {
        String sql = "UPDATE tb_produto SET status = ? WHERE codigo = ?";
        TbProduto anterior = findByCod(produto.getCodigo());

        try (PreparedStatement stmt = conexao.getConnectionAtiva().prepareStatement(sql)) {
            stmt.setString(1, produto.getStatus());
            stmt.setInt(2, produto.getCodigo());
            int linhas = stmt.executeUpdate();

            if (linhas > 0) {
                LogActividadeUtil.registar(LogActividadeUtil.MODULO_PRODUTOS, LogActividadeUtil.ALTERAR,
                        "tb_produto", produto.getCodigo(),
                        "Alterou o estado do produto: " + (anterior != null ? anterior.getDesignacao() : produto.getCodigo()),
                        "status=" + (anterior != null ? anterior.getStatus() : ""), "status=" + produto.getStatus());
            }
            return linhas > 0; // true se pelo menos 1 linha foi atualizada
        } catch (SQLException e) {
            System.err.println("[ERRO] Falha ao desactivar produto: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean actualizar(Object object) {
        TbProduto produto = (TbProduto) object;
        System.out.println("USER: " + produto.getUserUpdate());
        PreparedStatement stmt;
        String UPDATE = "UPDATE tb_produto SET "
                + " designacao = ?, "
                + " preco = ? ,   "
                + " data_fabrico = ? , "
                + " data_expiracao = ?,  "
                + " codBarra = ? , "
                + " status = ? , "
                + " data_entrada = ?  , "
                + " stocavel = ?, "
                + " preco_venda = ? , "
                + " percentagem_desconto = ?, "
                + " quantidade_desconto = ?, "
                + " codigo_manual = ?, "
                + " cod_unidade = ?, "
                + " cod_local = ?, "
                + " cod_fornecedores = ? , "
                + " cod_Tipo_Produto = ? ,  "
                + " fk_modelo = ? ,  "
                + " fk_grupo = ? , "
                + " photo = ?, "
                + " status_iva = ? , "
                + " cozinha = ? , "
                + " unidade_compra = ? , "
                + " factor_conversao = ? , "
                + " controla_lote = ? , "
                + " cod_user_update = ? , "
                + " user_update = ? "
                + " WHERE codigo = ?";
        TbProduto anterior = findByCod(produto.getCodigo());
        try {
            System.out.println(UPDATE);

            stmt = conexao.getConnection().prepareStatement(UPDATE);

            int cod = 1;
            stmt.setString(cod++, produto.getDesignacao());
            stmt.setBigDecimal(cod++, produto.getPreco());
            stmt.setString(cod++, MetodosUtil.getDataBanco(produto.getDataFabrico()));

            stmt.setString(cod++, MetodosUtil.getDataBanco(produto.getDataExpiracao()));
            stmt.setString(cod++, produto.getCodBarra());
            stmt.setString(cod++, produto.getStatus());
            stmt.setString(cod++, MetodosUtil.getDataBanco(produto.getDataEntrada()));
            stmt.setString(cod++, produto.getStocavel());
            stmt.setDouble(cod++, produto.getPrecoVenda());
            stmt.setDouble(cod++, produto.getPercentagemDesconto());
            stmt.setInt(cod++, produto.getQuantidadeDesconto());
            stmt.setString(cod++, produto.getCodigoManual());
            stmt.setInt(cod++, produto.getCodUnidade().getPkUnidade());
            stmt.setInt(cod++, produto.getCodLocal().getCodigo());
            stmt.setInt(cod++, produto.getCodFornecedores().getCodigo());
            stmt.setInt(cod++, produto.getCodTipoProduto().getCodigo());
            stmt.setInt(cod++, produto.getFkModelo().getPkModelo());
            stmt.setInt(cod++, produto.getFkGrupo().getPkGrupo());
            stmt.setBytes(cod++, produto.getPhoto());
            stmt.setString(cod++, produto.getStatusIva());
            stmt.setString(cod++, produto.getCozinha());
            stmt.setDouble(cod++, produto.getUnidadeCompra());
            stmt.setDouble(cod++, produto.getFactorConversao());
            stmt.setBoolean(cod++, produto.getControlaLote());
            stmt.setInt(cod++, produto.getCodUserUpdate());
            stmt.setString(cod++, produto.getUserUpdate());
            stmt.setInt(cod++, produto.getCodigo());
            stmt.executeUpdate();
            stmt.close();

            // só regista se algum dos campos auditados mudou
            String[] diferencas = LogActividadeUtil.diferencas(
                    anterior != null ? retratoProduto(anterior) : null, retratoProduto(produto));
            if (diferencas != null) {
                LogActividadeUtil.registar(LogActividadeUtil.MODULO_PRODUTOS, LogActividadeUtil.ALTERAR,
                        "tb_produto", produto.getCodigo(), "Alterou o produto: " + produto.getDesignacao(),
                        diferencas[0], diferencas[1]);
            }
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;

    }

    @Override
    public boolean eliminar(int codigo) {
        TbProduto anterior = findByCod(codigo);
        String DELETE = "DELETE FROM tb_produto WHERE codigo = " + codigo;
        boolean eliminado = conexao.executeUpdate(DELETE);
        if (eliminado) {
            LogActividadeUtil.registar(LogActividadeUtil.MODULO_PRODUTOS, LogActividadeUtil.ELIMINAR,
                    "tb_produto", codigo,
                    "Eliminou o produto: " + (anterior != null ? anterior.getDesignacao() : codigo),
                    anterior != null ? LogActividadeUtil.formatar(retratoProduto(anterior)) : null, null);
        }
        return eliminado;
    }

    // campos do produto que ficam registados na auditoria (log_actividade)
    private static Map<String, Object> retratoProduto(TbProduto produto) {
        Map<String, Object> retrato = LogActividadeUtil.novoRetrato();
        retrato.put("designacao", produto.getDesignacao());
        retrato.put("preco", produto.getPreco());
        retrato.put("preco_venda", produto.getPrecoVenda());
        retrato.put("codBarra", produto.getCodBarra());
        retrato.put("codigo_manual", produto.getCodigoManual());
        retrato.put("status", produto.getStatus());
        retrato.put("status_iva", produto.getStatusIva());
        retrato.put("stocavel", produto.getStocavel());
        return retrato;
    }

    @Override
    public List<TbProduto> listarTodos() {

        String FIND_ALL = "SELECT * FROM tb_produto ORDER BY codigo ASC";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        List<TbProduto> lista_produto = new ArrayList<>();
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
                produto.setCozinha(result.getString("cozinha"));
                produto.setUnidadeCompra(result.getDouble("unidade_compra"));
                produto.setFactorConversao(result.getDouble("factor_conversao"));
                produto.setControlaLote(result.getBoolean("controla_lote"));

                lista_produto.add(produto);

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista_produto;
    }

    @Override
    public Vector<String> getVector() {
        String FIND_ALL = "SELECT designacao FROM tb_produto WHERE status <> 'Desactivo' ORDER BY codigo ASC";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        Vector<String> lista_mesas = new Vector<>();
        try {
            while (result.next()) {
                lista_mesas.add(result.getString("designacao"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista_mesas;

    }

    public Vector<String> getVectorStocavel() {
        String FIND_ALL = "SELECT designacao FROM tb_produto WHERE stocavel = true AND status <> 'Desactivo' ORDER BY codigo ASC";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        Vector<String> lista_mesas = new Vector<>();
        try {
            while (result.next()) {
                lista_mesas.add(result.getString("designacao"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista_mesas;

    }

    public Vector<String> getVectorDesignacao() {
        String FIND_ALL = "SELECT designacao FROM tb_produto WHERE status <> 'Desactivo' ORDER BY designacao ASC";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        Vector<String> lista_mesas = new Vector<>();
        try {
            while (result.next()) {
                lista_mesas.add(result.getString("designacao"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista_mesas;

    }

    public Vector<String> getVectorRefeicao() {
        String FIND_ALL = "SELECT designacao FROM tb_produto WHERE fk_grupo = 3 AND status <> 'Desactivo' ORDER BY codigo ASC";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        Vector<String> lista_mesas = new Vector<>();
        try {
            while (result.next()) {
                lista_mesas.add(result.getString("designacao"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista_mesas;

    }

    public Vector<TbProduto> getProdutosByTipoProduto(int idTipoProduto) {
        System.out.println("D:SERVICO");
        System.out.println("ID_TIPO_PRODUTO: " + idTipoProduto);
        String FIND_ALL = "SELECT * FROM tb_produto WHERE cod_Tipo_Produto = " + idTipoProduto + " AND status <> 'Desactivo' ORDER BY codigo ASC";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        TbProduto produto;
        Vector<TbProduto> lista_produtos = new Vector<>();
        try {
            while (result.next()) {
                produto = new TbProduto();
                setResultProduto(result, produto);
                lista_produtos.add(produto);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista_produtos;
    }

    public Vector<TbProduto> getProdutosByTipoProduto(List<Integer> idsTipoProduto) {
        System.out.println("D:SERVICO");
        System.out.println("IDS_TIPO_PRODUTO: " + idsTipoProduto);

        Vector<TbProduto> lista_produtos = new Vector<>();

        if (idsTipoProduto == null || idsTipoProduto.isEmpty()) {
            return lista_produtos;
        }

        StringBuilder sql = new StringBuilder(
                "SELECT * FROM tb_produto WHERE cod_Tipo_Produto IN ("
        );

        // cria ?, ?, ?
        for (int i = 0; i < idsTipoProduto.size(); i++) {
            sql.append("?");
            if (i < idsTipoProduto.size() - 1) {
                sql.append(",");
            }
        }

        sql.append(") ORDER BY codigo ASC");

        try (PreparedStatement ps = conexao.getConnection().prepareStatement(sql.toString())) {
            // seta os valores
            for (int i = 0; i < idsTipoProduto.size(); i++) {
                ps.setInt(i + 1, idsTipoProduto.get(i));
            }

            ResultSet result = ps.executeQuery();

            while (result.next()) {
                TbProduto produto = new TbProduto();
                setResultProduto(result, produto);
                lista_produtos.add(produto);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista_produtos;
    }

    public Vector<TbProduto> getProdutosByUnidade(int idUnidade) {

        String FIND_ALL = "SELECT * FROM tb_produto WHERE cod_unidade = " + idUnidade + " ORDER BY codigo ASC";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        TbProduto produto;
        Vector<TbProduto> lista_produtos = new Vector<>();
        try {
            while (result.next()) {
                produto = new TbProduto();
                setResultProduto(result, produto);
                lista_produtos.add(produto);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista_produtos;
    }

    public Vector<TbProduto> getAllProdutosAssociados(int idProduto) {
        System.out.println("D:SERVICO");
        System.out.println("ID_TIPO_PRODUTO: " + idProduto);
        String FIND_ALL = "SELECT * FROM tb_produto WHERE cod_pai = " + idProduto + " AND status <> 'Desactivo'";
        System.out.println(FIND_ALL);
        ResultSet result = conexao.executeQuery(FIND_ALL);
        TbProduto produto;
        Vector<TbProduto> lista_produtos = new Vector<>();
        try {
            while (result.next()) {
                produto = new TbProduto();
                setResultProduto(result, produto);
                lista_produtos.add(produto);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista_produtos;
    }

    public Vector<TbProduto> getProdutosByTipoProdutoAndIdGrupo(int idTipoProduto, int idGrupo) {
        System.out.println("D:SERVICO");
        System.out.println("ID_TIPO_PRODUTO: " + idTipoProduto);
        String FIND_ALL = "SELECT * FROM tb_produto "
                + " WHERE cod_Tipo_Produto = " + idTipoProduto
                + " AND fk_grupo = " + idGrupo
                + " AND status <> 'Desactivo'"
                + " ORDER BY codigo ASC";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        TbProduto produto;
        Vector<TbProduto> lista_produtos = new Vector<>();
        try {
            while (result.next()) {
                produto = new TbProduto();
                setResultProduto(result, produto);
                lista_produtos.add(produto);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista_produtos;
    }

    public String getDescricaoById(int codigo) {
        String FIND_BY_CODIGO = "SELECT designacao AS designacao FROM tb_produto WHERE codigo = " + codigo;
        ResultSet result = conexao.executeQuery(FIND_BY_CODIGO);
        try {
            if (result.next()) {
                return result.getString("designacao");

            }
        } catch (SQLException e) {
//            e.printStackTrace();
        }
        return "";

    }

    public TbProduto findByCod(int codigo) {

        String FIND__BY_CODIGO = "SELECT * FROM tb_produto WHERE codigo = " + codigo + "";
        ResultSet result = conexao.executeQuery(FIND__BY_CODIGO);
        TbProduto produto = null;

        try {
            if (result.next()) {
                produto = new TbProduto();
                setResultProduto(result, produto);
            }
        } catch (SQLException e) {
        }
        return produto;

    }

    public TbProduto buscarPorCodigo(int codigo) {

        String FIND__BY_CODIGO = "SELECT * FROM tb_produto WHERE codigo = " + codigo + "";
        ResultSet result = conexao.executeQuery(FIND__BY_CODIGO);
        TbProduto produto = null;

        try {
            if (result.next()) {
                produto = new TbProduto();
                setResultProduto(result, produto);
            }
        } catch (SQLException e) {
        }
        return produto;

    }

    @Override
    public Object findById(int codigo) {

        String sql = "SELECT * FROM tb_produto WHERE codigo = " + codigo;
        System.out.println(sql);
        ResultSet result = conexao.executeQuery(sql);
        TbProduto produto = null;

        try {
            if (result.next()) {
                produto = new TbProduto();
                setResultProduto(result, produto);
            }
        } catch (SQLException e) {
        }
        return produto;

    }

    public Object findByIdStatus(int codigo) {

        String sql = "SELECT * FROM tb_produto WHERE codigo = " + codigo + " AND status = 'Activo'";
        System.out.println(sql);
        ResultSet result = conexao.executeQuery(sql);
        TbProduto produto = null;

        try {
            if (result.next()) {
                produto = new TbProduto();
                setResultProduto(result, produto);
            }
        } catch (SQLException e) {
        }
        return produto;

    }

    public Object findByIdCod(int codigo) {

        String sql = "SELECT * FROM tb_produto WHERE fk_grupo = " + DVML.COD_GRUPO_INGREDIENTES + " AND codigo = " + codigo;
        ResultSet result = conexao.executeQuery(sql);
        TbProduto produto = null;

        try {
            if (result.next()) {
                produto = new TbProduto();
                setResultProduto(result, produto);
            }
        } catch (SQLException e) {
        }
        return produto;

    }

    public Object findByIdUnid(int codUnidade) {

        String sql = "SELECT p.cod_unidade FROM tb_produto p WHERE p.cod_unidade = " + codUnidade;
        ResultSet result = conexao.executeQuery(sql);
        TbProduto produto = null;

        try {
            if (result.next()) {
                produto = new TbProduto();
                setResultProduto(result, produto);
            }
        } catch (SQLException e) {
        }
        return produto;

    }

    public TbProduto findByCodBarra(String codBarra) {

        String FIND_BY_COD_BARRA = "SELECT * FROM tb_produto WHERE status = 'Activo' AND codBarra = '" + codBarra + "'";
        ResultSet result = conexao.executeQuery(FIND_BY_COD_BARRA);
        TbProduto produto = null;

        try {
            if (result.next()) {
                produto = new TbProduto();
                setResultProduto(result, produto);
            }
        } catch (SQLException e) {
        }
        return produto;

    }

    public TbProduto findByCodManual1(String codigo_manual) {

        String FIND_BY_COD_BARRA = "SELECT * FROM tb_produto WHERE status = 'Activo' AND codigo_manual = '" + codigo_manual + "'";
        ResultSet result = conexao.executeQuery(FIND_BY_COD_BARRA);
        TbProduto produto = null;

        try {
            if (result.next()) {
                produto = new TbProduto();
                setResultProduto(result, produto);
            }
        } catch (SQLException e) {
        }
        return produto;

    }

    public TbProduto findByCodInterno(int codigo) {

        String FIND_BY_CODIGO = "SELECT * FROM tb_produto WHERE codigo = " + codigo;
        ResultSet result = conexao.executeQuery(FIND_BY_CODIGO);
        TbProduto produto = null;

        try {
            if (result.next()) {
                produto = new TbProduto();
                setResultProduto(result, produto);
            }
        } catch (SQLException e) {
        }
        return produto;

    }

    public TbProduto findByCodBarra1(int codBarra) {

        String FIND_BY_COD_BARRA = "SELECT * FROM tb_produto WHERE codBarra = " + codBarra + "";
        ResultSet result = conexao.executeQuery(FIND_BY_COD_BARRA);
        TbProduto produto = null;

        try {
            if (result.next()) {
                produto = new TbProduto();
                setResultProduto(result, produto);
            }
        } catch (SQLException e) {
        }
        return produto;

    }

    public TbProduto findByCodManual(String codManual) {

        String FIND_BY_COD_BARRA = "SELECT * FROM tb_produto WHERE status = 'Activo' AND codigo_manual = '" + codManual + "'";
        ResultSet result = conexao.executeQuery(FIND_BY_COD_BARRA);
        TbProduto produto = null;

        try {
            if (result.next()) {
                produto = new TbProduto();
                setResultProduto(result, produto);
            }
        } catch (SQLException e) {
        }
        return produto;

    }

    public TbProduto findByDesignacao(String designacao) {
        String sql = "SELECT * FROM tb_produto WHERE designacao = ?";
        TbProduto produto = null;

        try (PreparedStatement stmt = conexao.getConnection().prepareStatement(sql)) {
            stmt.setString(1, designacao);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                produto = new TbProduto();
                setResultProduto(rs, produto);
            }
        } catch (SQLException e) {
            e.printStackTrace(); // ou use um logger
        }

        return produto;
    }

    public TbProduto getLastProduto() {
        String LAST_ID = "SELECT * FROM tb_produto WHERE codigo = (SELECT MAX(codigo) as codigo FROM tb_produto)";
        ResultSet result = conexao.executeQuery(LAST_ID);
        TbProduto produto = null;

        try {
            if (result.next()) {
                produto = new TbProduto();
                setResultProduto(result, produto);
            }
        } catch (SQLException e) {
        }

        return produto;

    }

    private void setResultProduto(ResultSet result, TbProduto produto) {
        try {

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
            produto.setCozinha(result.getString("cozinha"));
            produto.setUnidadeCompra(result.getDouble("unidade_compra"));
            produto.setFactorConversao(result.getDouble("factor_conversao"));
            produto.setControlaLote(result.getBoolean("controla_lote"));

        } catch (SQLException e) {
        }

    }

    public Vector<String> getVectorByIdTipoProduto(int idTipoProduto) {
        String FIND_ALL = "SELECT designacao FROM tb_produto WHERE  cod_Tipo_Produto = " + idTipoProduto + " AND status <> 'Desactivo' ORDER BY designacao ASC";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        Vector<String> lista_mesas = new Vector<>();
        try {
            while (result.next()) {
                lista_mesas.add(result.getString("designacao"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista_mesas;

    }

    public Vector<String> getVectorByIdTipoProdutoRefeicao(int idTipoProduto) {
        String FIND_ALL = "SELECT designacao FROM tb_produto WHERE fk_grupo = 3 AND status <> 'Desactivo' AND cod_Tipo_Produto = " + idTipoProduto + " ORDER BY designacao ASC";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        Vector<String> lista_mesas = new Vector<>();
        try {
            while (result.next()) {
                lista_mesas.add(result.getString("designacao"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista_mesas;

    }

    public boolean existProdutoByCodigoBarraExcepto(int idProduto, String codBarra) {

        String sql = "SELECT p.codigo FROM tb_produto p WHERE p.codBarra = '" + codBarra + "' AND p.codigo <> " + idProduto;
        ResultSet rs = conexao.executeQuery(sql);

        try {
            return rs.next();
        } catch (SQLException e) {
        }

        return false;
    }

    public boolean existProdutoByCodigoBarra(String codBarra) {
        String sql = "SELECT p.codigo FROM tb_produto p WHERE p.codBarra = '" + codBarra + "'";
        ResultSet rs = conexao.executeQuery(sql);

        try {
            return rs.next();
        } catch (SQLException e) {
        }

        return false;
    }

//    public boolean existProdutoByCodigoManual( String codigo_manual )
//    {
//        String sql = "SELECT p.codigo FROM tb_produto p WHERE p.codigo_manual = " + codigo_manual + "";
//        ResultSet rs = conexao.executeQuery( sql );
//
//        try
//        {
//            return rs.next();
//        }
//        catch ( SQLException e )
//        {
//        }
//
//        return false;
//    }
    public boolean existProdutoByCodigoManual(String codigo_manual) {
        String sql = "SELECT 1 FROM tb_produto p WHERE p.codigo_manual = ?";
        try (PreparedStatement ps = conexao.getConnection().prepareStatement(sql)) {
            ps.setString(1, codigo_manual);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true se encontrou
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean existProdutoByDesignacaoExcepto(int idProduto, String designacao) {
        String sql = "SELECT p.codigo FROM tb_produto p WHERE p.designacao = '" + designacao + "' AND p.codigo <> " + idProduto;
        ResultSet rs = conexao.executeQuery(sql);
        try {
            return rs.next();
        } catch (SQLException e) {
        }

        return false;
    }

    public boolean exist_designacao_produto(BDConexao conexao, String designacao) {
        designacao = normalizarDesignacao(designacao);
        String sql = "SELECT p.codigo FROM tb_produto p WHERE p.designacao = ?";

        try (PreparedStatement ps = conexao.getConnectionAtiva().prepareStatement(sql)) {
            ps.setString(1, designacao);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // retorna true se encontrou um registro
            }

        } catch (SQLException e) {
            System.err.println("[ERRO] Falha ao verificar designação do produto: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    public Object findByName(String designacao) {

        String FIND_BY_CODIGO = "SELECT * FROM tb_produto WHERE designacao = '" + designacao + "' ";
        ResultSet result = conexao.executeQuery(FIND_BY_CODIGO);
        TbProduto produto = null;
        try {

            if (result.next()) {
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
                produto.setCozinha(result.getString("cozinha"));
                produto.setUnidadeCompra(result.getDouble("unidade_compra"));
                produto.setFactorConversao(result.getDouble("factor_conversao"));
                produto.setControlaLote(result.getBoolean("controla_lote"));

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return produto;

    }

    public List<TbProduto> listarTodosByCodPai(int codPai) {
        String FIND_ALL = "SELECT * FROM tb_produto  WHERE cod_pai = " + codPai + "   ORDER BY codigo ASC";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        List<TbProduto> lista_produto = new ArrayList<>();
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
                produto.setCozinha(result.getString("cozinha"));
                produto.setCodPai(result.getInt("cod_pai"));
                produto.setUnidadeCompra(result.getDouble("unidade_compra"));
                produto.setFactorConversao(result.getDouble("factor_conversao"));
                produto.setControlaLote(result.getBoolean("controla_lote"));
                lista_produto.add(produto);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista_produto;
    }

    public boolean actualizarCodPai(int codigo, int codPai) {
        String UPDATE = "UPDATE  tb_produto SET cod_pai = " + codPai + " WHERE codigo = " + codigo;
        return conexao.executeUpdate(UPDATE);
    }

    public boolean eliminarCodPai(int codigo) {
        String UPDATE = "UPDATE  tb_produto SET cod_pai = 0 WHERE codigo = " + codigo;
        return conexao.executeUpdate(UPDATE);
    }

    public TbProduto getProdutoByDesignacao(String designacao) {
        String FIND_BY_CODIGO = "SELECT *  FROM tb_produto  WHERE designacao = '" + designacao + "'";
        ResultSet result = conexao.executeQuery(FIND_BY_CODIGO);
        TbProduto produtos = null;
        try {
            if (result.next()) {
                produtos = new TbProduto();
                setResultProduto(result, produtos);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return produtos;

    }

    public TbProduto getProdutoByBarra(String codBarra) {
        String FIND_BY_CODIGO = "SELECT *  FROM tb_produto  WHERE codBarra = '" + codBarra + "'";
        ResultSet result = conexao.executeQuery(FIND_BY_CODIGO);
        TbProduto produtos = null;
        try {
            if (result.next()) {
                produtos = new TbProduto();
                setResultProduto(result, produtos);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return produtos;

    }

    public TbProduto getProdutoByManual(String codManual) {
        String FIND_BY_CODIGO = "SELECT *  FROM tb_produto  WHERE codigo_manual = '" + codManual + "'";
        ResultSet result = conexao.executeQuery(FIND_BY_CODIGO);
        TbProduto produtos = null;
        try {
            if (result.next()) {
                produtos = new TbProduto();
                setResultProduto(result, produtos);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return produtos;

    }

//    public List<Object[]> listarStockPorArmazem(Connection conn, int codArmazem) {
//        List<Object[]> lista = new ArrayList<>();
//
//        String sql = "SELECT p.codigo, p.designacao, tp.designacao AS tipo, " +
//                     "       pr.preco_compra, pr.preco_venda, " +
//                     "       s.quantidade_existente " +
//                     "FROM tb_produto p " +
//                     "JOIN tb_tipo_produto tp ON p.cod_Tipo_Produto = tp.codigo " +
//                     "JOIN tb_stock s ON s.cod_produto_codigo = p.codigo " +
//                     "JOIN tb_preco pr ON pr.fk_produto = p.codigo " +
//                     "WHERE s.cod_armazem = ? " +
//                     "  AND pr.data = ( " +
//                     "      SELECT MAX(p2.data) " +
//                     "      FROM tb_preco p2 " +
//                     "      WHERE p2.fk_produto = p.codigo " +
//                     "  ) " +
//                     "ORDER BY p.designacao ASC";
//
//        try (PreparedStatement pst = conn.prepareStatement(sql)) {
//            pst.setInt(1, codArmazem);
//            ResultSet rs = pst.executeQuery();
//
//            while (rs.next()) {
//                Object[] linha = new Object[]{
//                    rs.getInt("codigo"),
//                    rs.getString("designacao"),
//                    rs.getString("tipo"),
//                    rs.getBigDecimal("preco_compra"),
//                    rs.getBigDecimal("preco_venda"),
//                    rs.getDouble("quantidade_existente"),
//                    0.0, // quantidade de acerto
//                    rs.getDouble("quantidade_existente") // quantidade final
//                };
//                lista.add(linha);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        return lista;
//    }
    public List<Object[]> listarStockPorArmazem(Connection conn, int codArmazem) {
        List<Object[]> lista = new ArrayList<>();

        String sql
                = "SELECT p.codigo, p.designacao, tp.designacao AS tipo_produto, "
                + "       (SELECT AVG(pr.preco_compra) FROM tb_preco pr WHERE pr.fk_produto = p.codigo) AS preco_medio_compra, "
                + "       (SELECT pr2.preco_venda FROM tb_preco pr2 WHERE pr2.fk_produto = p.codigo "
                + "            ORDER BY pr2.data DESC, pr2.hora DESC LIMIT 1) AS preco_venda_atual, "
                + "       (SELECT COALESCE(SUM(s.quantidade_existente),0) FROM tb_stock s "
                + "            WHERE s.cod_produto_codigo = p.codigo AND s.cod_armazem = ?) AS qtd_existente "
                + "FROM tb_produto p "
                + "JOIN tb_tipo_produto tp ON tp.codigo = p.cod_Tipo_Produto "
                + "WHERE p.status <> 'Desactivo' AND EXISTS (SELECT 1 FROM tb_stock s2 WHERE s2.cod_produto_codigo = p.codigo AND s2.cod_armazem = ?) "
                + "ORDER BY p.designacao ASC";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, codArmazem);
            pst.setInt(2, codArmazem);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Object[] linha = new Object[]{
                        rs.getInt("codigo"),
                        rs.getString("designacao"),
                        rs.getString("tipo_produto"),
                        rs.getBigDecimal("preco_medio_compra"),
                        rs.getBigDecimal("preco_venda_atual"),
                        rs.getDouble("qtd_existente"),
                        0.0, // qtd acerto (editável)
                        rs.getDouble("qtd_existente")// existência total inicial
                    };
                    lista.add(linha);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public List<Object[]> listarProdutos(Connection conn) {
        List<Object[]> lista = new ArrayList<>();

//        String sql = "SELECT p.codigo AS codigo, "
//                + "p.designacao AS designacao, "
//                + "t.designacao AS categoria, "
//                + "COALESCE(pr.preco_venda, 0) AS preco_compra, "
//                + "COALESCE(pr.preco_medio, 0) AS preco_medio, " // <-- acrescentado
//                + "COALESCE(pr.preco_venda, 0) AS preco_venda, "
//                + "COALESCE(SUM(i.taxa), 0) AS iva, "
//                + "ROUND(COALESCE(pr.preco_venda, 0) * (1 + COALESCE(SUM(i.taxa), 0) / 100.0), 2) AS preco_com_iva "
//                + "FROM tb_produto p "
//                + "INNER JOIN tb_tipo_produto t ON t.codigo = p.cod_Tipo_Produto "
//                + "LEFT JOIN ( "
//                + "   SELECT pr1.fk_produto, pr1.preco_venda, pr1.preco_medio "
//                + "   FROM tb_preco pr1 "
//                + "   INNER JOIN ( "
//                + "       SELECT fk_produto, MAX(pk_preco) AS max_preco "
//                + "       FROM tb_preco "
//                + "       GROUP BY fk_produto "
//                + "   ) pr2 ON pr1.fk_produto = pr2.fk_produto AND pr1.pk_preco = pr2.max_preco "
//                + ") pr ON pr.fk_produto = p.codigo "
//                + "LEFT JOIN produto_imposto pi ON pi.fk_produto = p.codigo "
//                + "LEFT JOIN imposto i ON i.pk_imposto = pi.fk_imposto "
//                + "GROUP BY p.codigo, p.designacao, t.designacao, pr.preco_venda, pr.preco_medio;";
        String sql = "SELECT p.codigo AS codigo, "
                + "p.designacao AS designacao, "
                + "t.designacao AS categoria, "
                + "COALESCE(pr.preco_compra, 0) AS preco_compra, "
                + "COALESCE(pr.preco_venda, 0) AS preco_venda, "
                + "COALESCE(pr.preco_medio, 0) AS preco_medio, "
                + "COALESCE(SUM(i.taxa), 0) AS iva, "
                + "ROUND(COALESCE(pr.preco_venda, 0) * (1 + COALESCE(SUM(i.taxa), 0) / 100.0), 2) AS preco_com_iva "
                + "FROM tb_produto p "
                + "INNER JOIN tb_tipo_produto t ON t.codigo = p.cod_tipo_produto "
                + "LEFT JOIN ( "
                + "    SELECT pr1.fk_produto, pr1.preco_compra, pr1.preco_venda, pr1.preco_medio "
                + "    FROM tb_preco pr1 "
                + "    INNER JOIN ( "
                + "        SELECT fk_produto, " + SQL_ID_PRECO_RETALHO + " AS max_preco "
                + "        FROM tb_preco "
                + "        GROUP BY fk_produto "
                + "    ) pr2 ON pr1.fk_produto = pr2.fk_produto AND pr1.pk_preco = pr2.max_preco "
                + ") pr ON pr.fk_produto = p.codigo "
                + "LEFT JOIN produto_imposto pi ON pi.fk_produto = p.codigo "
                + "LEFT JOIN imposto i ON i.pk_imposto = pi.fk_imposto "
                + "WHERE p.status <> 'Desactivo' "
                + "GROUP BY p.codigo, p.designacao, t.designacao, pr.preco_compra, pr.preco_venda, pr.preco_medio;";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Object[] linha = new Object[]{
                        rs.getInt("codigo"),
                        rs.getString("designacao"),
                        rs.getString("categoria"),
                        rs.getBigDecimal("preco_compra"),
                        rs.getBigDecimal("preco_medio"), // <-- acrescentado
                        rs.getBigDecimal("preco_venda"),
                        rs.getBigDecimal("iva"),
                        rs.getBigDecimal("preco_com_iva")
                    };
                    lista.add(linha);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public List<Object[]> listarProdutosByCategoria(Connection conn, String categoria) {
        List<Object[]> lista = new ArrayList<>();

        String sql = "SELECT p.codigo AS codigo, "
                + "p.designacao AS designacao, "
                + "t.designacao AS categoria, "
                + "COALESCE(pr.preco_compra, 0) AS preco_compra, "
                + "COALESCE(pr.preco_venda, 0) AS preco_venda, "
                + "COALESCE(pr.preco_medio, 0) AS preco_medio, "
                + "COALESCE(SUM(i.taxa), 0) AS iva, "
                + "ROUND(COALESCE(pr.preco_venda, 0) * (1 + COALESCE(SUM(i.taxa), 0) / 100.0), 2) AS preco_com_iva "
                + "FROM tb_produto p "
                + "INNER JOIN tb_tipo_produto t ON t.codigo = p.cod_tipo_produto "
                + "LEFT JOIN ( "
                + "    SELECT pr1.fk_produto, pr1.preco_compra, pr1.preco_venda, pr1.preco_medio "
                + "    FROM tb_preco pr1 "
                + "    INNER JOIN ( "
                + "        SELECT fk_produto, " + SQL_ID_PRECO_RETALHO + " AS max_preco "
                + "        FROM tb_preco "
                + "        GROUP BY fk_produto "
                + "    ) pr2 ON pr1.fk_produto = pr2.fk_produto AND pr1.pk_preco = pr2.max_preco "
                + ") pr ON pr.fk_produto = p.codigo "
                + "LEFT JOIN produto_imposto pi ON pi.fk_produto = p.codigo "
                + "LEFT JOIN imposto i ON i.pk_imposto = pi.fk_imposto "
                + "WHERE t.designacao = ? AND p.status <> 'Desactivo' "
                + "GROUP BY p.codigo, p.designacao, t.designacao, pr.preco_compra, pr.preco_venda, pr.preco_medio;";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, categoria); // parâmetro seguro

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Object[] linha = new Object[]{
                        rs.getInt("codigo"),
                        rs.getString("designacao"),
                        rs.getString("categoria"),
                        rs.getBigDecimal("preco_compra"),
                        rs.getBigDecimal("preco_medio"),
                        rs.getBigDecimal("preco_venda"),
                        rs.getBigDecimal("iva"),
                        rs.getBigDecimal("preco_com_iva")
                    };
                    lista.add(linha);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public List<Object[]> listarStockPorCodigoManual(Connection conn, String codigoManual, int codArmazem) {
        List<Object[]> lista = new ArrayList<>();

        String sql = "SELECT p.codigo, p.designacao, tp.designacao AS tipo_produto, "
                + "       (SELECT AVG(pr.preco_compra) FROM tb_preco pr WHERE pr.fk_produto = p.codigo) AS preco_medio_compra, "
                + "       (SELECT pr2.preco_venda FROM tb_preco pr2 WHERE pr2.fk_produto = p.codigo "
                + "            ORDER BY pr2.data DESC, pr2.hora DESC LIMIT 1) AS preco_venda_atual, "
                + "       (SELECT COALESCE(SUM(s.quantidade_existente),0) FROM tb_stock s "
                + "            WHERE s.cod_produto_codigo = p.codigo AND s.cod_armazem = ?) AS qtd_existente "
                + "FROM tb_produto p "
                + "JOIN tb_tipo_produto tp ON tp.codigo = p.cod_Tipo_Produto "
                + "WHERE p.codigo_manual = ? AND p.status <> 'Desactivo' "
                + "  AND EXISTS (SELECT 1 FROM tb_stock s2 WHERE s2.cod_produto_codigo = p.codigo AND s2.cod_armazem = ?) "
                + "ORDER BY p.designacao ASC";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, codArmazem);
            pst.setString(2, codigoManual);
            pst.setInt(3, codArmazem);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Object[] linha = new Object[]{
                        rs.getInt("codigo"),
                        rs.getString("designacao"),
                        rs.getString("tipo_produto"),
                        rs.getBigDecimal("preco_medio_compra"),
                        rs.getBigDecimal("preco_venda_atual"),
                        rs.getDouble("qtd_existente"),
                        0.0, // qtd acerto (editável)
                        rs.getDouble("qtd_existente") // existência total inicial
                    };
                    lista.add(linha);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public List<Object[]> listarStockPorCodigoBarra(Connection conn, String codBarra, int codArmazem) {
        List<Object[]> lista = new ArrayList<>();

        String sql = "SELECT p.codigo, p.designacao, tp.designacao AS tipo_produto, "
                + "       (SELECT AVG(pr.preco_compra) FROM tb_preco pr WHERE pr.fk_produto = p.codigo) AS preco_medio_compra, "
                + "       (SELECT pr2.preco_venda FROM tb_preco pr2 WHERE pr2.fk_produto = p.codigo "
                + "            ORDER BY pr2.data DESC, pr2.hora DESC LIMIT 1) AS preco_venda_atual, "
                + "       (SELECT COALESCE(SUM(s.quantidade_existente),0) FROM tb_stock s "
                + "            WHERE s.cod_produto_codigo = p.codigo AND s.cod_armazem = ?) AS qtd_existente "
                + "FROM tb_produto p "
                + "JOIN tb_tipo_produto tp ON tp.codigo = p.cod_Tipo_Produto "
                + "WHERE p.codBarra = ? AND p.status <> 'Desactivo' "
                + "  AND EXISTS (SELECT 1 FROM tb_stock s2 WHERE s2.cod_produto_codigo = p.codigo AND s2.cod_armazem = ?) "
                + "ORDER BY p.designacao ASC";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, codArmazem);
            pst.setString(2, codBarra);
            pst.setInt(3, codArmazem);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Object[] linha = new Object[]{
                        rs.getInt("codigo"),
                        rs.getString("designacao"),
                        rs.getString("tipo_produto"),
                        rs.getBigDecimal("preco_medio_compra"),
                        rs.getBigDecimal("preco_venda_atual"),
                        rs.getDouble("qtd_existente"),
                        0.0, // qtd acerto (editável)
                        rs.getDouble("qtd_existente") // existência total inicial
                    };
                    lista.add(linha);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public static List<TbProduto> buscarProdutosComStockSaftFullEmpty(LocalDate inicio, LocalDate fim) throws Exception {

        List<TbProduto> lista = new ArrayList<>();

        String sql = "SELECT p.codigo, p.designacao, p.stocavel, "
                + "s.quantidade_existente, s.preco_venda "
                + "FROM tb_produto p "
                + "LEFT JOIN tb_stock s ON s.cod_produto_codigo = p.codigo "
                + "AND s.dataEntrada BETWEEN ? AND ?";

        Connection conn = BDConexao.getConnection(); // ligação partilhada: não fechar
        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, java.sql.Timestamp.valueOf(inicio.atStartOfDay()));
            ps.setTimestamp(2, java.sql.Timestamp.valueOf(fim.atTime(23, 59, 59)));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    TbProduto p = new TbProduto();
                    p.setCodigo(rs.getInt("codigo"));
                    p.setDesignacao(rs.getString("designacao"));
                    p.setStocavel(rs.getString("stocavel"));

                    // 🔥 Só cria stock se existir
                    if (rs.getObject("quantidade_existente") != null) {

                        TbStock stock = new TbStock();
                        stock.setQuantidadeExistente(rs.getDouble("quantidade_existente"));
                        stock.setPrecoVenda(rs.getBigDecimal("preco_venda"));

                        List<TbStock> listaStock = new ArrayList<>();
                        listaStock.add(stock);

                        p.setTbStockList(listaStock);
                    } else {
                        // produto sem stock
                        p.setTbStockList(new ArrayList<>());
                    }

                    lista.add(p);
                }
            }

        } catch (Exception e) {
            throw new Exception("Erro ao buscar produtos com stock: " + e.getMessage(), e);
        }

        return lista;
    }

    public List<Object[]> listarProdutosByCodigoManual(Connection conn, String codigoManual) {
        List<Object[]> lista = new ArrayList<>();

        String sql = "SELECT p.codigo AS codigo, "
                + "p.designacao AS designacao, "
                + "t.designacao AS categoria, "
                + "COALESCE(pr.preco_compra, 0) AS preco_compra, "
                + "COALESCE(pr.preco_venda, 0) AS preco_venda, "
                + "COALESCE(pr.preco_medio, 0) AS preco_medio, "
                + "COALESCE(SUM(i.taxa), 0) AS iva, "
                + "ROUND(COALESCE(pr.preco_venda, 0) * (1 + COALESCE(SUM(i.taxa), 0) / 100.0), 2) AS preco_com_iva "
                + "FROM tb_produto p "
                + "INNER JOIN tb_tipo_produto t ON t.codigo = p.cod_tipo_produto "
                + "LEFT JOIN ( "
                + "    SELECT pr1.fk_produto, pr1.preco_compra, pr1.preco_venda, pr1.preco_medio "
                + "    FROM tb_preco pr1 "
                + "    INNER JOIN ( "
                + "        SELECT fk_produto, " + SQL_ID_PRECO_RETALHO + " AS max_preco "
                + "        FROM tb_preco "
                + "        GROUP BY fk_produto "
                + "    ) pr2 ON pr1.fk_produto = pr2.fk_produto AND pr1.pk_preco = pr2.max_preco "
                + ") pr ON pr.fk_produto = p.codigo "
                + "LEFT JOIN produto_imposto pi ON pi.fk_produto = p.codigo "
                + "LEFT JOIN imposto i ON i.pk_imposto = pi.fk_imposto "
                + "WHERE p.codigo_manual = ? AND p.status <> 'Desactivo' "
                + "GROUP BY p.codigo, p.designacao, t.designacao, pr.preco_compra, pr.preco_venda, pr.preco_medio";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, codigoManual);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Object[] linha = new Object[]{
                        rs.getInt("codigo"),
                        rs.getString("designacao"),
                        rs.getString("categoria"),
                        rs.getBigDecimal("preco_compra"),
                        rs.getBigDecimal("preco_medio"),
                        rs.getBigDecimal("preco_venda"),
                        rs.getBigDecimal("iva"),
                        rs.getBigDecimal("preco_com_iva")
                    };
                    lista.add(linha);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public String findDesignacaoByCodigoBarra(Connection conexao, String codigoBarra) {
        String sql = "SELECT designacao FROM tb_produto WHERE codBarra = ? LIMIT 1";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setString(1, codigoBarra);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("designacao");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public TbProduto findProdutoByCodigoBarra(String codigoBarra) {
        String sql = "SELECT * FROM tb_produto WHERE codBarra = ? LIMIT 1";

        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setString(1, codigoBarra);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TbProduto produto = new TbProduto();
                    produto.setCodigo(rs.getInt("codigo"));
                    produto.setDesignacao(rs.getString("designacao"));
                    produto.setCodBarra(rs.getString("codBarra"));
                    // acrescente outros campos se precisar
                    return produto;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public TbProduto findProdutoByDesignacao(String designacao) {
        String sql = "SELECT * FROM tb_produto WHERE designacao = ? LIMIT 1";

        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setString(1, designacao);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TbProduto produto = new TbProduto();
                    produto.setCodigo(rs.getInt("codigo"));
                    produto.setDesignacao(rs.getString("designacao"));
                    produto.setCodBarra(rs.getString("codBarra"));
                    return produto;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void main(String[] args) {
        BDConexao conexao = BDConexao.getInstancia();
        ProdutosController pc = new ProdutosController(conexao);
        System.out.println("LAST ID PRODUTO: " + pc.getLastProduto().getCodigo());
    }

}
