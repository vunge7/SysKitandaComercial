package comercial.lavandaria;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.HashPrintServiceAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.PrintServiceAttributeSet;
import javax.print.attribute.standard.Copies;
import javax.print.attribute.standard.JobName;
import javax.print.attribute.standard.MediaPrintableArea;
import javax.print.attribute.standard.PrinterName;
import net.sf.jasperreports.engine.JRExporterParameter;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.export.JRPrintServiceExporter;
import net.sf.jasperreports.engine.export.JRPrintServiceExporterParameter;
import util.BDConexao;

/**
 * Etiquetas das peças da recolha (ticket_recolha_unico), UMA POR PEÇA.
 *
 * Antes saía tudo num só trabalho de impressão e a térmica só cortava no fim.
 * Uma linha com quantidade 10 dá 10 etiquetas (Peça 1..10).
 * Por omissão saem em TEXTO da impressora, num só trabalho, com o corte entre
 * peças no sítio certo (EtiquetasTexto) — sem o branco da lâmina em cada
 * etiqueta. Modo "jasper" (etiquetas.properties) ou falha: o modo antigo,
 * em que cada peça é um trabalho próprio e o driver corta no fim de cada um.
 * O relatório não tem paginação (isIgnorePagination) e começa em y=0 com
 * topMargin=0, por isso cada etiqueta tem só a altura do conteúdo — sem
 * espaço em branco em cima, para poupar papel.
 */
public final class TicketsPecas
{

    private static final String RELATORIO = "relatorios/ticket_recolha_unico.jasper";

    private TicketsPecas()
    {
    }

    /**
     * Imprime uma etiqueta por peça da venda na impressora indicada.
     *
     * @return número de etiquetas enviadas
     */
    public static int imprimir( int codVenda, String impressora )
    {
        List<Map<String, ?>> pecas;
        try
        {
            pecas = lerPecas( BDConexao.getConexao(), codVenda );
        }
        catch ( Exception e )
        {
            e.printStackTrace();
            return 0;
        }
        if ( pecas.isEmpty() )
        {
            return 0;
        }

        PrintService servico = procurarImpressora( impressora );
        if ( servico == null )
        {
            System.err.println( "TicketsPecas: impressora não encontrada: " + impressora );
            return 0;
        }

        // por omissão: texto da impressora, um só trabalho, corte entre peças
        // sem o branco da lâmina em cada uma (EtiquetasTexto)
        EtiquetasTexto.Config config = EtiquetasTexto.ler();
        if ( config.texto() && EtiquetasTexto.aceitaTexto( servico ) )
        {
            try
            {
                EtiquetasTexto.imprimir( pecas, servico, config, "Etiquetas " + pecas.get( 0 ).get( "cod_fact" ) );
                return pecas.size();
            }
            catch ( Exception e )
            {
                e.printStackTrace();   // segue para o modo antigo
            }
        }

        String jasper = new File( RELATORIO ).getAbsolutePath();
        int enviados = 0;
        for ( int i = 0; i < pecas.size(); i++ )
        {
            try
            {
                List<Map<String, ?>> uma = new ArrayList<Map<String, ?>>();
                uma.add( pecas.get( i ) );
                HashMap<String, Object> parametros = new HashMap<String, Object>();
                parametros.put( "CodVenda", codVenda );
                parametros.put( "TotalPecas", pecas.size() );
                JasperPrint print = JasperFillManager.fillReport( jasper, parametros, new JRMapCollectionDataSource( uma ) );
                enviar( print, servico, impressora, "Peça " + ( i + 1 ) + "/" + pecas.size() );
                enviados++;
            }
            catch ( Exception e )
            {
                e.printStackTrace();
            }
        }
        return enviados;
    }

    /**
     * Uma linha por PEÇA a etiquetar — o mesmo que o proc_itens_ticket, mas
     * repetindo cada linha da venda pela sua QUANTIDADE (o proc ignorava a
     * quantidade: 10 camisas iguais davam um só ticket).
     *
     * Serviço com peças (PecasServico, ex.: Fato completo = Casaco, Calça,
     * Colete) dá uma etiqueta por peça e por unidade de cada peça, com
     * "de: <serviço>"; a numeração "Peça N" é seguida; a data de entrega é a
     * da venda (dataVencimento).
     */
    static List<Map<String, ?>> lerPecas( Connection c, int codVenda )
    {
        List<Map<String, ?>> linhas = new ArrayList<Map<String, ?>>();
        String sql = "SELECT p.codigo, p.designacao, v.cod_fact, c.nome, c.telefone, u.nome, v.dataVencimento, i.obs, i.quantidade"
                + " FROM tb_item_venda i"
                + " INNER JOIN tb_venda v ON v.codigo = i.codigo_venda"
                + " INNER JOIN tb_produto p ON p.codigo = i.codigo_produto"
                + " INNER JOIN tb_cliente c ON c.codigo = v.codigo_cliente"
                + " INNER JOIN tb_usuario u ON u.codigo = v.codigo_usuario"
                + " WHERE v.codigo = ? ORDER BY i.codigo";
        try
        {
            PreparedStatement ps = c.prepareStatement( sql );
            try
            {
                ps.setInt( 1, codVenda );
                ResultSet rs = ps.executeQuery();
                int posicao = 1;
                while ( rs.next() )
                {
                    int codProduto = rs.getInt( 1 );
                    String designacao = rs.getString( 2 );
                    String codFact = rs.getString( 3 );
                    String nomeCliente = rs.getString( 4 );
                    String telefone = rs.getString( 5 );
                    String usuario = rs.getString( 6 );
                    java.sql.Date entrega = data( rs.getObject( 7 ) );
                    String obs = rs.getString( 8 );
                    int quantidade = unidades( rs.getDouble( 9 ) );
                    if ( TaxasLavandaria.eTaxa( designacao ) )
                    {
                        continue; // Urgente/Expresso é um serviço, não uma peça: sem etiqueta
                    }

                    List<String> filhos = new ArrayList<String>();
                    for ( PecasServico.Peca peca : PecasServico.listar( c, codProduto ) )
                    {
                        for ( int q = 0; q < peca.quantidade; q++ )
                        {
                            filhos.add( peca.designacao );
                        }
                    }

                    for ( int u = 0; u < quantidade; u++ )
                    {
                        if ( filhos.isEmpty() )
                        {
                            linhas.add( linha( designacao, "", codFact, posicao++, nomeCliente, telefone, usuario, entrega, obs, codVenda ) );
                        }
                        else
                        {
                            for ( String filho : filhos )
                            {
                                linhas.add( linha( filho, designacao, codFact, posicao++, nomeCliente, telefone, usuario, entrega, obs, codVenda ) );
                            }
                        }
                    }
                }
                rs.close();
            }
            finally
            {
                ps.close();
            }
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
        return linhas;
    }

    /** Quantidade da linha em peças: arredondada, nunca menos de 1. */
    static int unidades( double quantidade )
    {
        return Math.max( 1, ( int ) Math.round( quantidade ) );
    }

    private static Map<String, ?> linha( String designacao, String designacaoPai, String codFact, int posicao,
            String nomeCliente, String telefone, String usuario, java.sql.Date entrega, String obs, int codVenda )
    {
        Map<String, Object> l = new HashMap<String, Object>();
        l.put( "designacao", designacao );
        l.put( "designacao_pai", designacaoPai );
        l.put( "cod_fact", codFact );
        l.put( "posicao", posicao );
        l.put( "nome_cliente", nomeCliente );
        l.put( "telefone_cliente", telefone );
        l.put( "usuario", usuario );
        l.put( "data_entrega", entrega );
        l.put( "obs", obs );
        l.put( "cod_venda", codVenda );
        return l;
    }

    private static java.sql.Date data( Object v )
    {
        if ( v instanceof java.sql.Date )
        {
            return ( java.sql.Date ) v;
        }
        if ( v instanceof java.util.Date )
        {
            return new java.sql.Date( ( ( java.util.Date ) v ).getTime() );
        }
        return null;
    }

    static PrintService procurarImpressora( String nome )
    {
        if ( nome == null )
        {
            return null;
        }
        for ( PrintService ps : PrintServiceLookup.lookupPrintServices( null, null ) )
        {
            if ( ps.getName().equals( nome ) )
            {
                return ps;
            }
        }
        return null;
    }

    /** Mesmo envio do AnyReport.mostrar2 (margens 0 mm), um trabalho por etiqueta. */
    private static void enviar( JasperPrint print, PrintService servico, String impressora, String trabalho ) throws Exception
    {
        PrintRequestAttributeSet pedido = new HashPrintRequestAttributeSet();
        PrintServiceAttributeSet atributos = new HashPrintServiceAttributeSet();
        atributos.add( new PrinterName( impressora, null ) );
        pedido.add( new Copies( 1 ) );
        pedido.add( new JobName( trabalho, null ) );
        pedido.add( new MediaPrintableArea( 0, 0, 80, 297, MediaPrintableArea.MM ) );

        JRPrintServiceExporter exporter = new JRPrintServiceExporter();
        exporter.setParameter( JRPrintServiceExporterParameter.PRINT_SERVICE, servico );
        exporter.setParameter( JRExporterParameter.JASPER_PRINT, print );
        exporter.setParameter( JRPrintServiceExporterParameter.PRINT_REQUEST_ATTRIBUTE_SET, pedido );
        exporter.setParameter( JRPrintServiceExporterParameter.PRINT_SERVICE_ATTRIBUTE_SET, atributos );
        exporter.setParameter( JRPrintServiceExporterParameter.DISPLAY_PAGE_DIALOG, Boolean.FALSE );
        exporter.setParameter( JRPrintServiceExporterParameter.DISPLAY_PRINT_DIALOG, Boolean.FALSE );
        exporter.exportReport();
    }
}
