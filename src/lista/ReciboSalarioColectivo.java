/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package lista;

import java.sql.SQLException;

/**
 *
 * @author Domingos Dala Vunge
 */
public class ReciboSalarioColectivo
{


    private int ano;
    private String periodo;
    public ReciboSalarioColectivo( int ano, String periodo ) throws SQLException
    {
        this.ano = ano;
        this.periodo = periodo;

        mostrar();

    }

    public void mostrar() throws SQLException
    {
        rh.web.ReciboImpressao.mostrar( this.ano, this.periodo, 0, false );
    }

    public static void main( String[] args ) throws SQLException
    {
        ReciboSalarioColectivo reciboEntradas = new ReciboSalarioColectivo( 2020, "Setembro" );
    }

}
