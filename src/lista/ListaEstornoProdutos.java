/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package lista;


import java.sql.Connection;
import java.io.File;
import java.sql.SQLException;
import java.util.HashMap;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.HashPrintServiceAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.PrintServiceAttributeSet;
import javax.print.attribute.standard.MediaSizeName;
import javax.print.attribute.standard.PrinterName;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRExporter;
import net.sf.jasperreports.engine.JRExporterParameter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.export.JRPrintServiceExporter;
import net.sf.jasperreports.engine.export.JRPrintServiceExporterParameter;
import net.sf.jasperreports.view.JasperViewer;
import util.BDConexao;

/**
 *
 * @author Martinho Luis
 */
public class ListaEstornoProdutos {
    
    
    
     private BDConexao conexao  = BDConexao.getInstancia();
     private int codigo;
 
    public ListaEstornoProdutos(int codigo)
    {
  
        this.codigo = codigo;
       
        mostrarVenda();
    
    }

    
    
    public void mostrarVenda(){
        
        java.sql.Connection connection = conexao.getConnectionAtiva();
        HashMap hashMap = new HashMap();
        
        
        hashMap.put("COD_SAIDA", this.codigo);
       
     
        
        String relatorio = getCaminho();
       
        File file = new File(relatorio).getAbsoluteFile();
        String obterCaminho = file.getAbsolutePath();

//        try {
//            JasperFillManager.fillReport(obterCaminho, hashMap, connection);
//
//            JasperPrint jasperPrint = JasperFillManager.fillReport(obterCaminho, hashMap, connection);
//
//            if ( jasperPrint.getPages().size() >= 1 ) {
//                
//                JasperViewer jasperViewer = new JasperViewer(jasperPrint, false);
//                jasperViewer.setVisible(true);
//
//                    JasperPrintManager.printReport(jasperPrint, false);       
//                
//            } else {
//                util.ui.Mensagem.showMessageDialog(null, "Nao Existem Saidas!...");
//            }
//        } catch (JRException jex) {
//            jex.printStackTrace();
//            util.ui.Mensagem.showMessageDialog(null, "FALHA AO TENTAR MOSTRAR o COMPROVATIVO DE SAIDA!...");
//        } catch (Exception ex) {
//            ex.printStackTrace();
//            util.ui.Mensagem.showMessageDialog(null, "ERRO AO EFECTUAR A SAIDA!...");
//        }

        try {
            
            //JasperFillManager.fillReport(obterCaminho, hashMap, connection);
            JasperFillManager.fillReport(obterCaminho, hashMap, connection);
            JasperPrint jasperPrint = JasperFillManager.fillReport(obterCaminho, hashMap, connection);

            if (jasperPrint.getPages().size() >= 1) {
                JasperViewer jasperViewer = new JasperViewer(jasperPrint, false);
                jasperViewer.setVisible(true);
            } else {
                util.ui.Mensagem.showMessageDialog(null, "ERRO AO TENTAR MOSTRAR O COMPROVATIVO!...", "ERROR", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (JRException jex) {
            jex.printStackTrace();
            util.ui.Mensagem.showMessageDialog(null, "FALHA AO TENTAR MOSTRAR O COMPROVATIVO");
        } catch (Exception ex) {
            ex.printStackTrace();
            util.ui.Mensagem.showMessageDialog(null, "ERRO AO TENTAR MOSTRAR O COMPROVATIVO");
        }
    }

    public String getCaminho()
    {

            return "relatorios/factura_estorno_prod_A4.jasper";

    }

    public static void main(String[] args) throws JRException, SQLException {
          new ListaEstornoProdutos(1);
    }
      
}
    
    
    
    
    
   

