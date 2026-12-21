/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package lista;

import java.sql.Connection;
import comercial.controller.CaixasController;
import dao.DadosInstituicaoDao;
import java.io.File;
import java.sql.SQLException;
import java.util.Date;
import java.util.HashMap;
import javax.persistence.EntityManagerFactory;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import util.BDConexao;
import util.DVML;
import static util.DVML.CAMINHO_REPORT;
import util.JPAEntityMannagerFactoryUtil;
import util.MetodosUtil;
import util.email.EnvioEmailUtil;

/**
 *
 * @author Domingos Dala Vunge
 */
public final class NLExporToPdfForSandEmailReport
{

    //relatorio_dirario_produto_top
    //relatorio_dirario_resumo_caixa
    //relatorio_dirario_mes_caixa
    private EntityManagerFactory emf = JPAEntityMannagerFactoryUtil.em;
    private DadosInstituicaoDao dadosInstituicaoDao = new DadosInstituicaoDao( emf );
    private CaixasController caixasController;

    public NLExporToPdfForSandEmailReport( BDConexao conexao )
    {
        try
        {
            caixasController = new CaixasController( conexao );
            exportReportToPdf( "relatorio_diario_resumo_caixa_lavandaria.jasper", "relatorio_diario_resumo_caixa_lavandaria.pdf" );
            // 2026-12-15: a reconciliação deixou de sair daqui — o reconciliacao_caixa_lavandaria.jasper precisa do
            // utilizador e da caixa (vinham a null: saía vazio). O do fecho de caixa gera-o o ReconciliacaoCaixaReport;
            // o do relatório diário é o fecho geral do dia (comercial.caixa.RelatorioDiario).
            exportReportToPdf( "relatorio_diario_mes_caixa.jasper", "relatorio_diario_mes_caixa.pdf" );
//            exportReportToPdf( "relatorio_mensal.jasper", "relatorio_mensal.pdf" );

        }
        catch ( SQLException e )
        {
            util.ui.Mensagem.showMessageDialog( null, "Falha a visualizar o report.\nEroor: " + e.getLocalizedMessage() );
        }
    }

    /**
     * 2026-12-15: o período é o DIA de hoje (00:00 até agora). Antes ia da
     * abertura da primeira caixa ABERTA HOJE ao fecho da última: com a caixa
     * aberta noutro dia (ou ainda por fechar) as datas iam a null, o relatório
     * não tinha páginas e o PDF não era gerado — o e-mail saía sem ele.
     */
    public HashMap getParametros()
    {
        java.util.Calendar k = java.util.Calendar.getInstance();
        java.sql.Timestamp agora = new java.sql.Timestamp( k.getTimeInMillis() );
        k.set( java.util.Calendar.HOUR_OF_DAY, 0 );
        k.set( java.util.Calendar.MINUTE, 0 );
        k.set( java.util.Calendar.SECOND, 0 );
        k.set( java.util.Calendar.MILLISECOND, 0 );
        HashMap hashMap = new HashMap();
        hashMap.put( "ID_DOCUMENTO", DVML.DOC_FACTURA_RECIBO_FR );
        hashMap.put( "DATA_1", new java.sql.Timestamp( k.getTimeInMillis() ) );
        hashMap.put( "DATA_2", agora );
        // os sub-relatórios (vendas por utilizador, formas de pagamento) na pasta dos relatórios
        hashMap.put( "SUBREPORT_DIR", new File( CAMINHO_REPORT ).getAbsolutePath() + File.separator );

        hashMap.put( "NOME_EMPRESA", dadosInstituicaoDao.findTbDadosInstituicao( 1 ).getNome() );
        hashMap.put( "NIF_EMPRESA", dadosInstituicaoDao.findTbDadosInstituicao( 1 ).getNif() );
        hashMap.put( "ENDERECO_EMPRESA", dadosInstituicaoDao.findTbDadosInstituicao( 1 ).getEnderecos() );
        hashMap.put( "TOP", 20 );
        hashMap.put( "ANO", ( new Date().getYear() + 1900 ) );
        hashMap.put( "MES", MetodosUtil.getMesPagarU( new Date().getMonth() + 1 ) );
        hashMap.put( "ID_MES", ( new Date().getMonth() + 1 ) );
        return hashMap;
    }

    public void exportReportToPdf( String name_file_retport, String name_file_pdf ) throws SQLException
    {

        Connection connection = ( Connection ) BDConexao.getConexao();
        String caminho_and_file = CAMINHO_REPORT + name_file_retport;
        File file = new File( caminho_and_file ).getAbsoluteFile();
        String caminhoAbsoluto = file.getAbsolutePath();
        System.out.println( "FILE: " + name_file_retport );
        try
        {
            // o PDF de ontem não pode seguir como se fosse o de hoje
            File pdf = new File( "anexos", name_file_pdf );
            pdf.getParentFile().mkdirs();
            pdf.delete();
            JasperPrint jasperPrint = JasperFillManager.fillReport( caminhoAbsoluto, getParametros(), connection );
            System.out.println( "PAGE: " + jasperPrint.getPages().size() );
            if ( jasperPrint.getPages().size() >= 1 )
            {
                //exporta o ficheiro como pdf no directorio 'anexos'
                JasperExportManager.exportReportToPdfFile( jasperPrint, pdf.getPath() );
            }
            else
            {
                System.out.println( "[Relatório diário] " + name_file_retport + ": sem vendas no período, PDF não gerado" );
            }

        }
        catch ( JRException jex )
        {
            jex.printStackTrace();
            util.ui.Mensagem.showMessageDialog( null, "Falha ao converter o report em pdf.\nErro: " + jex.getLocalizedMessage(), "Erro", JOptionPane.ERROR_MESSAGE );
        }
        catch ( Exception ex )
        {
            ex.printStackTrace();
            util.ui.Mensagem.showMessageDialog( null, "Falha ao converter o report em pdf.\nErro: " + ex.getLocalizedMessage(), "Erro", JOptionPane.ERROR_MESSAGE );
        }
    }

    public static void main( String[] args ) throws JRException, SQLException
    {
        NLExporToPdfForSandEmailReport r = new NLExporToPdfForSandEmailReport( BDConexao.getInstancia() );
    }

}
