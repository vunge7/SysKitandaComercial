/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package lista;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.HashMap;
import javax.persistence.EntityManagerFactory;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;
import util.BDConexao;

/**
 *
 * @author Domingos Dala Vunge
 */

public  class RelGeralContas {

   
    private Date data_inicio,data_fim ;
    private int id_banco  = 0;

    public RelGeralContas(int id_banco, Date data_inicio, Date data_fim ) 
    {
        this.id_banco = id_banco;
        this.data_inicio = data_inicio;
        this.data_fim = data_fim;
       
        try {
            mostrar();
        } catch (Exception e) {
        }
        
    }

    public void mostrar() throws SQLException{

        Connection connection =  BDConexao.getConnection();
        HashMap hashMap = new HashMap();
     
        hashMap.put("ID_BANCO", this.id_banco);      
        hashMap.put("PARM_DATA_INICIO", this.data_inicio);      
        hashMap.put("PARM_DATA_FIM", this.data_fim);      
        hashMap.put("SUBREPORT_DIR", "relatorio/");
          
        //obter o path do relatorio
        String relatorio = "relatorios/Princ_Relatorio_Contas.jasper";

        File file = new File(relatorio).getAbsoluteFile();
        String obterCaminho = file.getAbsolutePath();

        try {
          
            JasperFillManager.fillReport(obterCaminho, hashMap, connection);
            JasperPrint jasperPrint = JasperFillManager.fillReport(obterCaminho, hashMap, connection);

            if (jasperPrint.getPages().size() >= 1) {
                JasperViewer jasperViewer = new JasperViewer(jasperPrint, false);
                jasperViewer.setVisible(true);
            } else {
                util.ui.Mensagem.showMessageDialog(null, "Não existe registro para esse intervalo de data!...", "ERROR", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (JRException jex) {
            jex.printStackTrace();
            util.ui.Mensagem.showMessageDialog(null, "Falha ao mostrar o relatorio", "DVML-COMERCIAL, LDA" , JOptionPane.ERROR);
        } catch (Exception ex) {
            ex.printStackTrace();
            util.ui.Mensagem.showMessageDialog(null, "Erro ao tentar mostrar o relatorio", "DVML-COMERCIAL, LDA" , JOptionPane.ERROR_MESSAGE);
        }

        }

    public static void main(String[] args){
        
        new RelGeralContas(1, new Date(), new Date());
        
    }

    
}
