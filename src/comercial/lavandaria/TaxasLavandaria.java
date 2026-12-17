package comercial.lavandaria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import util.BDConexao;
import util.DVML;
import util.MetodosUtil;

/**
 * Taxas da recolha (Urgente +50% / Expresso +100%) sem cadastro manual.
 *
 * Os serviços "Taxa de Urgência 50" e "Taxa Expresso 100" e a categoria
 * "Urgencia" são criados na primeira vez que fazem falta (base de dados nova
 * ou limpa). O IVA do serviço segue o regime dos Dados da Instituição
 * (Geral 14%, Simplificado 7%, Exclusão sem IVA / M04).
 *
 * Usa uma ligação própria (BDConexao.novaLigacao) com commit próprio: não mexe
 * na transacção da ligação partilhada.
 */
public final class TaxasLavandaria
{

    /** qtd_alto usado nos preços (igual ao dos serviços antigos). */
    private static final long QTD_MAXIMA = 214748364L;
    /** Motivo de isenção no Regime de Exclusão (M04), como os serviços de taxa antigos. */
    private static final String MOTIVO_POR_OMISSAO = "M04";

    private TaxasLavandaria()
    {
    }

    /**
     * true se a designação (ou "designação-obs" da tabela da recolha) é um dos
     * serviços de taxa (Urgente +50% / Expresso +100%). As taxas não são peças:
     * não contam no total de peças nem dão etiqueta.
     */
    public static boolean eTaxa( String designacao )
    {
        if ( designacao == null )
        {
            return false;
        }
        String d = designacao.trim().toLowerCase();
        return d.matches( "^taxa de urg.ncia 50(\\D.*)?$" ) || d.matches( "^taxa expresso 100(\\D.*)?$" );
    }

    /**
     * Acerta DVML.COD_CATEGORIA_URGENCIA com a categoria "Urgencia" da base de
     * dados (criando-a se não existir), para o catálogo da recolha a esconder.
     */
    public static void prepararCategoria()
    {
        try ( Connection c = BDConexao.novaLigacao() )
        {
            c.setAutoCommit( false );
            try
            {
                DVML.COD_CATEGORIA_URGENCIA = categoria( c );
                c.commit();
            }
            catch ( SQLException e )
            {
                c.rollback();
                throw e;
            }
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
    }

    /**
     * Código do serviço de taxa (cria-o, com preço e IVA, se não existir).
     *
     * @param designacao DVML.TAXA_URGENCIA_50 ou DVML.TAXA_EXPRESSO_100
     * @param idPedido   pedido da recolha (uma das peças serve de modelo: unidade, local, fornecedor); 0 se não houver
     * @param idUsuario  utilizador que fica no preço
     * @return o código do produto, ou 0 se não foi possível
     */
    public static int garantirServico( String designacao, int idPedido, int idUsuario )
    {
        try ( Connection c = BDConexao.novaLigacao() )
        {
            c.setAutoCommit( false );
            try
            {
                int categoria = categoria( c );
                DVML.COD_CATEGORIA_URGENCIA = categoria;
                int ref = referencia( c, idPedido, categoria );
                int codigo = produtoExistente( c, designacao );
                if ( codigo == 0 )
                {
                    codigo = criarProduto( c, designacao, categoria, ref );
                }
                aplicarRegime( c, codigo, ref );
                garantirPrecos( c, codigo, idUsuario );
                c.commit();
                return codigo;
            }
            catch ( SQLException e )
            {
                c.rollback();
                throw e;
            }
        }
        catch ( Exception e )
        {
            e.printStackTrace();
            return 0;
        }
    }

    // ------------------------------------------------------------------

    private static int categoria( Connection c ) throws SQLException
    {
        // 1) pelo nome (Urgencia / Urgência)
        try ( PreparedStatement ps = c.prepareStatement(
                "SELECT codigo FROM tb_tipo_produto WHERE designacao LIKE 'Urg%ncia' ORDER BY codigo LIMIT 1" );
                ResultSet rs = ps.executeQuery() )
        {
            if ( rs.next() )
            {
                return rs.getInt( 1 );
            }
        }
        // 2) cria: com o código 20 de sempre, se estiver livre
        int familia = primeiro( c, "SELECT pk_familia FROM familia ORDER BY (designacao LIKE 'Servi%') DESC, pk_familia LIMIT 1" );
        if ( familia == 0 )
        {
            try ( Statement st = c.createStatement() )
            {
                st.executeUpdate( "INSERT INTO familia (designacao) VALUES ('Serviços')", Statement.RETURN_GENERATED_KEYS );
                try ( ResultSet rs = st.getGeneratedKeys() )
                {
                    rs.next();
                    familia = rs.getInt( 1 );
                }
            }
        }
        boolean livre = primeiro( c, "SELECT COUNT(*) FROM tb_tipo_produto WHERE codigo = 20" ) == 0;
        String sql = livre
                ? "INSERT INTO tb_tipo_produto (codigo, designacao, fk_familia) VALUES (20, 'Urgencia', ?)"
                : "INSERT INTO tb_tipo_produto (designacao, fk_familia) VALUES ('Urgencia', ?)";
        try ( PreparedStatement ps = c.prepareStatement( sql, Statement.RETURN_GENERATED_KEYS ) )
        {
            ps.setInt( 1, familia );
            ps.executeUpdate();
            if ( livre )
            {
                return 20;
            }
            try ( ResultSet rs = ps.getGeneratedKeys() )
            {
                rs.next();
                return rs.getInt( 1 );
            }
        }
    }

    private static int produtoExistente( Connection c, String designacao ) throws SQLException
    {
        try ( PreparedStatement ps = c.prepareStatement( "SELECT codigo FROM tb_produto WHERE designacao = ? ORDER BY codigo LIMIT 1" ) )
        {
            ps.setString( 1, designacao );
            try ( ResultSet rs = ps.executeQuery() )
            {
                return rs.next() ? rs.getInt( 1 ) : 0;
            }
        }
    }

    /** Produto que serve de modelo (unidade, local, fornecedor, IVA): uma peça do pedido, senão o último artigo. */
    private static int referencia( Connection c, int idPedido, int categoria ) throws SQLException
    {
        if ( idPedido > 0 )
        {
            try ( PreparedStatement ps = c.prepareStatement(
                    "SELECT p.codigo FROM tb_item_pedidos i JOIN tb_produto p ON p.codigo = i.fk_produtos"
                    + " WHERE i.fk_pedidos = ? AND (p.cod_Tipo_Produto IS NULL OR p.cod_Tipo_Produto <> ?)"
                    + " ORDER BY i.pk_item_pedidos LIMIT 1" ) )
            {
                ps.setInt( 1, idPedido );
                ps.setInt( 2, categoria );
                try ( ResultSet rs = ps.executeQuery() )
                {
                    if ( rs.next() )
                    {
                        return rs.getInt( 1 );
                    }
                }
            }
            catch ( SQLException e )
            {
                // nomes de colunas diferentes numa base antiga: segue para o último artigo
            }
        }
        try ( PreparedStatement ps = c.prepareStatement(
                "SELECT codigo FROM tb_produto WHERE cod_Tipo_Produto IS NULL OR cod_Tipo_Produto <> ? ORDER BY codigo DESC LIMIT 1" ) )
        {
            ps.setInt( 1, categoria );
            try ( ResultSet rs = ps.executeQuery() )
            {
                return rs.next() ? rs.getInt( 1 ) : 0;
            }
        }
    }

    private static int criarProduto( Connection c, String designacao, int categoria, int ref ) throws SQLException
    {
        int unidade, local, fornecedor;
        Integer modelo, grupo;
        String statusIva = "true";
        if ( ref > 0 )
        {
            try ( PreparedStatement ps = c.prepareStatement(
                    "SELECT cod_unidade, cod_local, cod_fornecedores, fk_modelo, fk_grupo, status_iva FROM tb_produto WHERE codigo = ?" ) )
            {
                ps.setInt( 1, ref );
                try ( ResultSet rs = ps.executeQuery() )
                {
                    rs.next();
                    unidade = rs.getInt( 1 );
                    local = rs.getInt( 2 );
                    fornecedor = rs.getInt( 3 );
                    modelo = ( Integer ) rs.getObject( 4 );
                    grupo = ( Integer ) rs.getObject( 5 );
                    statusIva = rs.getString( 6 );
                }
            }
        }
        else
        {
            unidade = primeiro( c, "SELECT MIN(pk_unidade) FROM unidade" );
            local = primeiro( c, "SELECT MIN(codigo) FROM tb_local" );
            fornecedor = primeiro( c, "SELECT MIN(codigo) FROM tb_fornecedor" );
            modelo = nuloSeZero( primeiro( c, "SELECT MIN(pk_modelo) FROM modelo" ) );
            grupo = nuloSeZero( primeiro( c, "SELECT MIN(pk_grupo) FROM grupo" ) );
        }

        int codigo;
        try ( PreparedStatement ps = c.prepareStatement(
                "INSERT INTO tb_produto (designacao, preco, data_fabrico, data_expiracao, codBarra, status, data_entrada,"
                + " stocavel, preco_venda, codigo_manual, cod_unidade, cod_local, cod_fornecedores, cod_Tipo_Produto,"
                + " fk_modelo, fk_grupo, status_iva, cozinha)"
                + " VALUES (?, 0, CURDATE(), CURDATE(), '0', 'Activo', CURDATE(), 'false', 0, '', ?, ?, ?, ?, ?, ?, ?, 'Nao Enviar Ticket')",
                Statement.RETURN_GENERATED_KEYS ) )
        {
            ps.setString( 1, designacao );
            ps.setInt( 2, unidade );
            ps.setInt( 3, local );
            ps.setInt( 4, fornecedor );
            ps.setInt( 5, categoria );
            ps.setObject( 6, modelo );
            ps.setObject( 7, grupo );
            ps.setString( 8, statusIva == null ? "true" : statusIva );
            ps.executeUpdate();
            try ( ResultSet rs = ps.getGeneratedKeys() )
            {
                rs.next();
                codigo = rs.getInt( 1 );
            }
        }
        try ( PreparedStatement ps = c.prepareStatement( "UPDATE tb_produto SET codBarra = ? WHERE codigo = ?" ) )
        {
            ps.setString( 1, String.valueOf( codigo ) );
            ps.setInt( 2, codigo );
            ps.executeUpdate();
        }

        // o IVA / isenção é posto a seguir por aplicarRegime
        return codigo;
    }

    /**
     * IVA do serviço de taxa conforme o regime da instituição (Dados da Instituição):
     * Regime Geral = IVA 14%, Regime Simplificado = IVA 7%, Regime de Exclusão = sem IVA (isento, M04).
     * Sem regime configurado, copia o IVA / isenção da peça de referência.
     * Só mexe no serviço quando a configuração actual é diferente.
     */
    private static void aplicarRegime( Connection c, int codigo, int ref ) throws SQLException
    {
        String regime = null;
        try ( Statement st = c.createStatement(); ResultSet rs = st.executeQuery( "SELECT regime FROM tb_dados_instituicao ORDER BY 1 LIMIT 1" ) )
        {
            if ( rs.next() )
            {
                regime = rs.getString( 1 );
            }
        }
        catch ( SQLException e )
        {
            regime = null; // base antiga sem a coluna
        }

        java.util.List<Integer> impostos = new java.util.ArrayList<>();
        java.util.List<Integer> motivos = new java.util.ArrayList<>();
        if ( regime != null && !regime.trim().isEmpty() )
        {
            double taxa = MetodosUtil.getTaxaIva( regime );
            if ( taxa > 0 )
            {
                impostos.add( imposto( c, taxa ) );
            }
            else
            {
                int motivo = motivo( c, MOTIVO_POR_OMISSAO );
                if ( motivo > 0 )
                {
                    motivos.add( motivo );
                }
            }
        }
        else if ( ref > 0 )
        {
            impostos.addAll( lista( c, "SELECT fk_imposto FROM produto_imposto WHERE fk_produto = " + ref ) );
            motivos.addAll( lista( c, "SELECT fk_produtos_motivos_isensao FROM produto_isento WHERE fk_produto = " + ref ) );
        }
        else
        {
            int motivo = motivo( c, MOTIVO_POR_OMISSAO );
            if ( motivo > 0 )
            {
                motivos.add( motivo );
            }
        }

        if ( impostos.equals( lista( c, "SELECT fk_imposto FROM produto_imposto WHERE fk_produto = " + codigo + " ORDER BY 1" ) )
                && motivos.equals( lista( c, "SELECT fk_produtos_motivos_isensao FROM produto_isento WHERE fk_produto = " + codigo + " ORDER BY 1" ) ) )
        {
            return; // já está certo
        }
        try ( Statement st = c.createStatement() )
        {
            st.executeUpdate( "DELETE FROM produto_imposto WHERE fk_produto = " + codigo );
            st.executeUpdate( "DELETE FROM produto_isento WHERE fk_produto = " + codigo );
            for ( int i : impostos )
            {
                st.executeUpdate( "INSERT INTO produto_imposto (fk_produto, fk_imposto) VALUES (" + codigo + ", " + i + ")" );
            }
            for ( int m : motivos )
            {
                st.executeUpdate( "INSERT INTO produto_isento (fk_produto, fk_produtos_motivos_isensao) VALUES (" + codigo + ", " + m + ")" );
            }
            st.executeUpdate( "UPDATE tb_produto SET status_iva = '" + ( impostos.isEmpty() ? "false" : "true" ) + "' WHERE codigo = " + codigo );
        }
    }

    /** O imposto "IVA" com a taxa indicada (criado se não existir). */
    private static int imposto( Connection c, double taxa ) throws SQLException
    {
        try ( PreparedStatement ps = c.prepareStatement( "SELECT pk_imposto FROM imposto WHERE taxa = ? ORDER BY pk_imposto LIMIT 1" ) )
        {
            ps.setDouble( 1, taxa );
            try ( ResultSet rs = ps.executeQuery() )
            {
                if ( rs.next() )
                {
                    return rs.getInt( 1 );
                }
            }
        }
        try ( PreparedStatement ps = c.prepareStatement( "INSERT INTO imposto (descricao, taxa, data_hora) VALUES ('IVA', ?, NOW())",
                Statement.RETURN_GENERATED_KEYS ) )
        {
            ps.setDouble( 1, taxa );
            ps.executeUpdate();
            try ( ResultSet rs = ps.getGeneratedKeys() )
            {
                rs.next();
                return rs.getInt( 1 );
            }
        }
    }

    private static int motivo( Connection c, String codigoRegime ) throws SQLException
    {
        return primeiro( c, "SELECT pk_produtos_motivos_isensao FROM produtos_motivos_isensao WHERE codigo_regime = '" + codigoRegime + "' LIMIT 1" );
    }

    private static java.util.List<Integer> lista( Connection c, String sql ) throws SQLException
    {
        java.util.List<Integer> l = new java.util.ArrayList<>();
        try ( Statement st = c.createStatement(); ResultSet rs = st.executeQuery( sql ) )
        {
            while ( rs.next() )
            {
                l.add( rs.getInt( 1 ) );
            }
        }
        return l;
    }

    /**
     * MetodosUtil.actualizarPrecoVendaManual precisa de dois preços: o de
     * retalho (0..5) e o seguinte (6..máx). Cria os que faltarem.
     */
    private static void garantirPrecos( Connection c, int codigo, int idUsuario ) throws SQLException
    {
        int usuario = idUsuario;
        if ( usuario <= 0 || primeiro( c, "SELECT COUNT(*) FROM tb_usuario WHERE codigo = " + usuario ) == 0 )
        {
            usuario = primeiro( c, "SELECT MIN(codigo) FROM tb_usuario" );
        }
        if ( primeiro( c, "SELECT COUNT(*) FROM tb_preco WHERE fk_produto = " + codigo + " AND qtd_baixo = 0" ) == 0 )
        {
            inserirPreco( c, codigo, usuario, 0, 5 );
        }
        if ( primeiro( c, "SELECT COUNT(*) FROM tb_preco WHERE fk_produto = " + codigo + " AND qtd_baixo = 6" ) == 0 )
        {
            inserirPreco( c, codigo, usuario, 6, QTD_MAXIMA );
        }
    }

    private static void inserirPreco( Connection c, int codigo, int usuario, long baixo, long alto ) throws SQLException
    {
        try ( PreparedStatement ps = c.prepareStatement(
                "INSERT INTO tb_preco (data, hora, preco_compra, percentagem_ganho, fk_produto, fk_usuario, preco_venda,"
                + " qtd_baixo, qtd_alto, preco_anterior, retalho) VALUES (CURDATE(), CURTIME(), 0, 0, ?, ?, 0, ?, ?, 0, 1)" ) )
        {
            ps.setInt( 1, codigo );
            ps.setInt( 2, usuario );
            ps.setLong( 3, baixo );
            ps.setLong( 4, alto );
            ps.executeUpdate();
        }
    }

    private static int primeiro( Connection c, String sql ) throws SQLException
    {
        try ( Statement st = c.createStatement(); ResultSet rs = st.executeQuery( sql ) )
        {
            return rs.next() ? rs.getInt( 1 ) : 0;
        }
    }

    private static Integer nuloSeZero( int v )
    {
        return v == 0 ? null : v;
    }
}
