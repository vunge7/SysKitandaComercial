package util;

import entity.TbProduto;
import java.awt.Component;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Produto / serviço desactivado (tb_produto.status = 'Desactivo'): não se
 * vende, não se compra, não entra nem sai de stock. Quem escreve o código de
 * um artigo desactivado recebe sempre a mesma resposta — "está desactivado",
 * não "não encontrado" — para não pensar que o artigo não existe.
 *
 * Uso nos formulários:
 * <pre>
 *   if (ProdutoEstado.bloquear(this, produto)) return;          // já tenho o artigo
 *   if (ProdutoEstado.avisarSeDesactivado(this, codigoEscrito)) return;  // a pesquisa (filtrada) não o achou
 * </pre>
 */
public final class ProdutoEstado
{

    public static final String DESACTIVO = "Desactivo";

    private ProdutoEstado()
    {
    }

    public static boolean desactivado( TbProduto p )
    {
        return p != null && p.getStatus() != null && DESACTIVO.equalsIgnoreCase( p.getStatus().trim() );
    }

    public static String mensagem( String designacao )
    {
        return "O produto/serviço «" + designacao + "» está desactivado.\n"
                + "Para o voltar a usar, active-o em Produtos → «Activar / Desactivar».";
    }

    public static void avisar( Component pai, String designacao )
    {
        util.ui.Mensagem.aviso( pai, mensagem( designacao ) );
    }

    /** Se o artigo estiver desactivado, avisa e devolve true (o formulário não o usa). */
    public static boolean bloquear( Component pai, TbProduto p )
    {
        if ( desactivado( p ) )
        {
            avisar( pai, p.getDesignacao() );
            return true;
        }
        return false;
    }

    /**
     * Designação do artigo DESACTIVADO com este código (interno, de barras ou
     * manual), ou null se não houver nenhum. Para quando a pesquisa normal
     * (que já ignora os desactivados) não encontrou nada.
     */
    public static String designacaoDesactivado( String codigo )
    {
        if ( codigo == null || codigo.trim().isEmpty() )
        {
            return null;
        }
        String c = codigo.trim();
        try
        {
            Connection cn = BDConexao.getConexao();
            String sql = "SELECT designacao FROM tb_produto WHERE status = 'Desactivo' AND ("
                    + ( c.matches( "\\d{1,9}" ) ? "codigo = " + Integer.parseInt( c ) + " OR " : "" )
                    + "codBarra = ? OR codigo_manual = ?) LIMIT 1";
            try ( PreparedStatement ps = cn.prepareStatement( sql ) )
            {
                ps.setString( 1, c );
                ps.setString( 2, c );
                try ( ResultSet rs = ps.executeQuery() )
                {
                    if ( rs.next() )
                    {
                        return rs.getString( 1 );
                    }
                }
            }
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
        return null;
    }

    /** A pesquisa não encontrou o código: se for de um artigo desactivado, diz isso e devolve true. */
    public static boolean avisarSeDesactivado( Component pai, String codigo )
    {
        String d = designacaoDesactivado( codigo );
        if ( d != null )
        {
            avisar( pai, d );
            return true;
        }
        return false;
    }
}
