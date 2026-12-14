package comercial.restaurante;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import util.BDConexao;

/**
 * Envio dos pedidos para a cozinha (Configurações Sistema → "Envio para a
 * cozinha"; tb_dados_instituicao.envio_cozinha). Pedido de 2026-12-14:
 * <ul>
 * <li><b>Automático</b> (por omissão): como sempre — o prato marcado "Enviar
 * Ticket" sai logo na cozinha ao ser lançado na mesa;</li>
 * <li><b>Manual</b>: na janela da observação, ao lançar, o operador escolhe
 * "Sim, enviar" ou "Não enviar" (nem sempre é preciso mandar para a
 * cozinha).</li>
 * </ul>
 */
public final class EnvioCozinha
{

    public static final String AUTOMATICO = "Automatico";
    public static final String MANUAL = "Manual";

    private EnvioCozinha()
    {
    }

    /** "Envio Manual" configurado? Lido a cada pedido: a mudança vale logo em todos os postos. */
    public static boolean manual()
    {
        try ( Connection c = BDConexao.novaLigacao() )
        {
            garantirColuna( c );
            try ( Statement st = c.createStatement();
                    ResultSet rs = st.executeQuery( "SELECT envio_cozinha FROM tb_dados_instituicao ORDER BY 1 LIMIT 1" ) )
            {
                return rs.next() && MANUAL.equalsIgnoreCase( rs.getString( 1 ) == null ? "" : rs.getString( 1 ).trim() );
            }
        }
        catch ( Exception e )
        {
            e.printStackTrace();
            return false; // na dúvida, o comportamento de sempre
        }
    }

    public static void definirManual( boolean manual ) throws SQLException
    {
        try ( Connection c = BDConexao.novaLigacao() )
        {
            garantirColuna( c );
            try ( Statement st = c.createStatement() )
            {
                st.executeUpdate( "UPDATE tb_dados_instituicao SET envio_cozinha = '" + ( manual ? MANUAL : AUTOMATICO ) + "'" );
            }
        }
    }

    private static void garantirColuna( Connection c ) throws SQLException
    {
        try ( ResultSet rs = c.getMetaData().getColumns( c.getCatalog(), null, "tb_dados_instituicao", "envio_cozinha" ) )
        {
            if ( rs.next() )
            {
                return;
            }
        }
        try ( Statement st = c.createStatement() )
        {
            st.executeUpdate( "ALTER TABLE tb_dados_instituicao ADD COLUMN envio_cozinha VARCHAR(12) NOT NULL DEFAULT '" + AUTOMATICO + "'" );
        }
    }
}
