/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package lista;


import java.sql.Connection;
import java.io.File;
import java.sql.SQLException;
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
public class ListaPedidos {
    
    
    
   private int pk_pedido;
   private int pk_lugar;
   private double totalPedidos;
   private double desconto;
  
 
    /**
     * Conta de um lugar (como no SysKitandaHotel): o mesmo talão do "Ver
     * Conta", só com o consumo por facturar desse lugar.
     */
    public static boolean mostrarContaLugar(int pkPedido, int pkLugar, double totalLugar, double desconto, int idUser) throws SQLException {
        Connection connection = BDConexao.getConexao();
        HashMap hashMap = new HashMap();
        hashMap.put("ID_PEDIDO", pkPedido);
        hashMap.put("ID_LUGAR", pkLugar);
        hashMap.put("TotalPedido", totalLugar);
        hashMap.put("Desconto", desconto);
        hashMap.put("IdUser", idUser);
        File relatorio = new File("relatorios/pedido_A5_lugar.jasper").getAbsoluteFile();
        String caminho = relatorio.getAbsolutePath();
        // sub-relatório na mesma pasta (se lá estiver); senão fica o "../relatorios/" do .jrxml
        File sub = new File(relatorio.getParentFile(), "sub_pedidos_A6.jasper");
        if (sub.exists()) {
            hashMap.put("SUBREPORT_DIR", relatorio.getParentFile().getAbsolutePath() + File.separator);
        }
        try {
            JasperPrint jasperPrint = JasperFillManager.fillReport(caminho, hashMap, connection);
            if (jasperPrint.getPages().size() >= 1) {
                new JasperViewer(jasperPrint, false).setVisible(true);
                return true;
            }
            util.ui.Mensagem.showMessageDialog(null, "Este lugar não tem consumo para mostrar.", "Conta do lugar", JOptionPane.WARNING_MESSAGE);
        } catch (JRException jex) {
            jex.printStackTrace();
            util.ui.Mensagem.showMessageDialog(null, "Não foi possível mostrar a conta do lugar:\n" + jex.getMessage());
        }
        return false;
    }

    public ListaPedidos(int pk_pedido) throws SQLException {
    
   
        this.pk_pedido = pk_pedido;

//        mostrar();
        mostrar_ticket_geral();
        
    }
    public ListaPedidos(int pk_pedido, double totalPedidos) throws SQLException {
        this(pk_pedido, totalPedidos, 0);
    }

    public ListaPedidos(int pk_pedido, double totalPedidos, double desconto) throws SQLException {
    
        this.desconto = desconto;
        this.pk_pedido = pk_pedido;
        this.totalPedidos = totalPedidos;

        mostrar();
        
    }
    
    public ListaPedidos(int pk_pedido, int pk_lugar) throws SQLException {
    
   
        this.pk_pedido = pk_pedido;
        this.pk_lugar = pk_lugar;

        mostrar_separado();
        
    }
   //Mostra Pedidos Gerais ou seja Pedidos de todos lugares de uma Mesa
    public void mostrar() throws SQLException{

        java.sql.Connection connection =  BDConexao.getConexao();
        HashMap hashMap = new HashMap();
  
       
        hashMap.put("ID_PEDIDO",  this.pk_pedido);
        hashMap.put("TotalPedido",  this.totalPedidos);
        hashMap.put("Desconto",  this.desconto);
       
        
        //obter o path do relatorio
        String relatorio = "relatorios/pedido_A5_1.jasper";

        File file = new File(relatorio).getAbsoluteFile();
        String obterCaminho = file.getAbsolutePath();

        try {

            //JasperFillManager.fillReport(obterCaminho, hashMap, connection);
            JasperFillManager.fillReport(obterCaminho, hashMap, connection);
            JasperPrint jasperPrint = JasperFillManager.fillReport(obterCaminho, hashMap, connection);

            if (jasperPrint.getPages().size() >= 1) {
                JasperViewer jasperViewer = new JasperViewer(jasperPrint, false);
                util.ui.PreVisualizacao.pontoDeVenda( jasperViewer );   // ponto de venda: minimizada só se imprimir directamente
                jasperViewer.setVisible(true);
            } else {
                util.ui.Mensagem.showMessageDialog(null, "ERRO AO TENTAR MOSTRAR O RECIBO!...", "ERROR", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (JRException jex) {
            jex.printStackTrace();
            util.ui.Mensagem.showMessageDialog(null, "FALHA AO TENTAR MOSTRAR O RCIBO");
        } catch (Exception ex) {
            ex.printStackTrace();
            util.ui.Mensagem.showMessageDialog(null, "ERRO AO TENTAR MOSTRAR O RECIBO");
        }

        }
    
    
    public void mostrar_ticket_geral() throws SQLException{

        java.sql.Connection connection =  BDConexao.getConexao();
        HashMap hashMap = new HashMap();
  
       
        hashMap.put("ID_PEDIDO",  this.pk_pedido);
//        hashMap.put("TotalPedido",  this.totalPedidos);
       
        
        //obter o path do relatorio
        String relatorio = "relatorios/ticket_geral.jasper";

        File file = new File(relatorio).getAbsoluteFile();
        String obterCaminho = file.getAbsolutePath();

        try {

            //JasperFillManager.fillReport(obterCaminho, hashMap, connection);
            JasperFillManager.fillReport(obterCaminho, hashMap, connection);
            JasperPrint jasperPrint = JasperFillManager.fillReport(obterCaminho, hashMap, connection);

            if (jasperPrint.getPages().size() >= 1) {
                JasperViewer jasperViewer = new JasperViewer(jasperPrint, false);
                util.ui.PreVisualizacao.pontoDeVenda( jasperViewer );   // ponto de venda: minimizada só se imprimir directamente
                jasperViewer.setVisible(true);
            } else {
                util.ui.Mensagem.showMessageDialog(null, "ERRO AO TENTAR MOSTRAR O RECIBO!...", "ERROR", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (JRException jex) {
            jex.printStackTrace();
            util.ui.Mensagem.showMessageDialog(null, "FALHA AO TENTAR MOSTRAR O RCIBO");
        } catch (Exception ex) {
            ex.printStackTrace();
            util.ui.Mensagem.showMessageDialog(null, "ERRO AO TENTAR MOSTRAR O RECIBO");
        }

        }
    
    //Mostra Pedidos Por Lugares ou seja Pedido de um lugar na Mesa
     public void mostrar_separado() throws SQLException{

        java.sql.Connection connection =  BDConexao.getConexao();
        HashMap hashMap = new HashMap();   
        hashMap.put("ID_PEDIDO",  this.pk_pedido);
        hashMap.put("ID_LUGAR",  this.pk_lugar);        
        //obter o path do relatorio
        String relatorio = "relatorios/pedido_A5_separado.jasper";

        File file = new File(relatorio).getAbsoluteFile();
        String obterCaminho = file.getAbsolutePath();

        try {
            
            //JasperFillManager.fillReport(obterCaminho, hashMap, connection);
            JasperFillManager.fillReport(obterCaminho, hashMap, connection);
            JasperPrint jasperPrint = JasperFillManager.fillReport(obterCaminho, hashMap, connection);

            if (jasperPrint.getPages().size() >= 1) {
                JasperViewer jasperViewer = new JasperViewer(jasperPrint, false);
                util.ui.PreVisualizacao.pontoDeVenda( jasperViewer );   // ponto de venda: minimizada só se imprimir directamente
                jasperViewer.setVisible(true);
            } else {
                util.ui.Mensagem.showMessageDialog(null, "ERRO AO TENTAR MOSTRAR O RECIBO!...", "ERROR", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (JRException jex) {
            jex.printStackTrace();
            util.ui.Mensagem.showMessageDialog(null, "FALHA AO TENTAR MOSTRAR O RCIBO");
        } catch (Exception ex) {
            ex.printStackTrace();
            util.ui.Mensagem.showMessageDialog(null, "ERRO AO TENTAR MOSTRAR O RECIBO");
        }

        }

    public static void main(String[] args) throws SQLException {
        ListaPedidos listaPedidos = new ListaPedidos(40); 
    }


}
    
    
    
    
    
   

