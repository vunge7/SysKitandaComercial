/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package lista;


import java.sql.Connection;
import java.io.File;
import java.util.HashMap;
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
public class ListagemTodosProdutosComDesconto {
    
    
    
    BDConexao conexao;
  
    public ListagemTodosProdutosComDesconto(BDConexao conexao)
    {
        this.conexao = conexao;
        mostrarProdutos();
        
    }
    
   
    public void mostrarProdutos() {
        java.sql.Connection connection = conexao.getConnectionAtiva();
        HashMap hashMap = new HashMap();
        String relatorio = "";
        
        
        relatorio = "relatorios/ListarTodosProdutoDeDesconto.jasper";
      
       
        File file = new File(relatorio).getAbsoluteFile();
        String obterCaminho = file.getAbsolutePath();

        try {
            
            JasperFillManager.fillReport(obterCaminho, hashMap, connection);

            JasperPrint jasperPrint = JasperFillManager.fillReport(obterCaminho, hashMap, connection);

            if (jasperPrint.getPages().size() >= 1) {
                JasperViewer jasperViewer = new JasperViewer(jasperPrint, false);

                jasperViewer.setVisible(true);
            } else {
                util.ui.Mensagem.showMessageDialog(null, "Nao Existem produtos Cadastrados!...");
            }
        } catch (JRException jex) {
            jex.printStackTrace();
            //System.out.println("aqui");
            util.ui.Mensagem.showMessageDialog(null, "FALHA AO TENTAR MOSTRAR OS PRODUTOS!...");
        } catch (Exception ex) {
            ex.printStackTrace();
            util.ui.Mensagem.showMessageDialog(null, "ERRO AO TENTAR OS PRODUTOS!...");
        }
    }
 
}
