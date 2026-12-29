/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package lista;

import java.sql.SQLException;

/**
 *
 * @author MartinhoLuis / Domingos Dala Vunge
 */
public class ListaRecibo
{

    private int idFuncionario;
    private Integer ano;
    private String periodo;
    private String segundaVia = null;

    public ListaRecibo( Integer ano, String periodo, int idFuncionario ) throws SQLException
    {

        this.idFuncionario = idFuncionario;
        this.ano = ano;
        this.periodo = periodo;
        mostrar();

    }

    public ListaRecibo( Integer ano, String periodo, int idFuncionario, String segundaVia ) throws SQLException
    {

        this.idFuncionario = idFuncionario;
        this.ano = ano;
        this.periodo = periodo;
        this.segundaVia = segundaVia;
        mostrar();

    }

    public void mostrar() throws SQLException
    {
        rh.web.ReciboImpressao.mostrar( this.ano, this.periodo, this.idFuncionario, segundaVia != null );
    }

    public static void main( String[] args ) throws SQLException
    {
        ListaRecibo reciboEntradas = new ListaRecibo( 2021, "Abril", 1 );
    }

}
