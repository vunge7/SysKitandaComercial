/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package comercial.controller;

import entity.Documento;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import util.BDConexao;
import util.MetodosUtil;

/**
 *
 * @author Martinho Luis
 */
public class DocumentosController implements EntidadeFactory {

    private BDConexao conexao;
    private static volatile boolean transacaoAtiva = false;
    private static volatile Connection transacaoConn = null;

    public DocumentosController(BDConexao conexao) {
        this.conexao = conexao;
    }

    @Override
    public boolean salvar(Object object) {
        Documento documento = (Documento) object;
        String INSERT = "INSERT INTO documento( designacao , abreviacao , cod_ultimo_doc , descricao_ultimo_doc , ultima_data "
                + ")"
                + " VALUES("
                + "'" + documento.getDesignacao() + "' , "
                + "'" + documento.getAbreviacao() + "' , "
                + "'" + documento.getCodUltimoDoc() + "' , "
                + "'" + documento.getDescricaoUltimoDoc() + "' , "
                + "'" + MetodosUtil.getDataBanco(documento.getUltimaData())
                + " ) ";

        return conexao.executeUpdate(INSERT);

    }

    @Override
    public boolean actualizar(Object object) {
        return true;
    }

    @Override
    public boolean eliminar(int codigo) {
        String DELETE = "DELETE FROM documento WHERE pk_documento = " + codigo;
        return conexao.executeUpdate(DELETE);
    }

    @Override
    public List<Documento> listarTodos() {

        String FIND_ALL = "SELECT * FROM documento ORDER BY pk_documento ASC";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        List<Documento> lista_documento = new ArrayList<>();
        Documento documento;
        try {

            while (result.next()) {
                documento = new Documento();
                documento.setDesignacao(result.getString("designacao"));
                documento.setAbreviacao(result.getString("abreviacao"));
                documento.setCodUltimoDoc(result.getInt("cod_ultimo_doc"));
                documento.setDescricaoUltimoDoc(result.getString("descricao_ultimo_doc"));
                documento.setUltimaData(result.getDate("ultima_data"));
                lista_documento.add(documento);

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista_documento;
    }

    @Override
    public Vector<String> getVector() {
        String FIND_ALL = "SELECT designacao FROM documento WHERE pk_documento IN(1,2,3,7,13)";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        Vector<String> lista = new Vector<>();
        try {
            while (result.next()) {
                lista.add(result.getString("designacao"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        lista.add(0, "-- Seleccione --");
        return lista;
    }

    public Vector<String> getVectorById(int id) {
        String FIND_ALL = "SELECT designacao FROM documento WHERE pk_documento = " + id;
        ResultSet result = conexao.executeQuery(FIND_ALL);
        Vector<String> lista = new Vector<>();
        try {
            while (result.next()) {
                lista.add(result.getString("designacao"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        lista.add(0, "-- Seleccione --");
        return lista;
    }

    public Vector<String> getVectorRecolha() {
        // FR e Proforma (o botão "Emitir Proforma" só aparece com a Proforma escolhida;
        // só com a FR na lista, a Recolha não conseguia emitir proformas)
        String FIND_ALL = "SELECT designacao FROM documento WHERE pk_documento IN(1,3) ORDER BY pk_documento";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        Vector<String> lista = new Vector<>();
        try {
            while (result.next()) {
                lista.add(result.getString("designacao"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        lista.add(0, "-- Seleccione --");
        return lista;
    }

    public Vector<String> getVectorMesas() {
        String FIND_ALL = "SELECT designacao FROM documento WHERE pk_documento IN(1,2,13)";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        Vector<String> lista = new Vector<>();
        try {
            while (result.next()) {
                lista.add(result.getString("designacao"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        lista.add(0, "-- Seleccione --");
        return lista;
    }

    public Vector<String> getVector2() {
        {
//            String FIND_ALL = "SELECT designacao FROM documento ORDER BY pk_documento ASC";
            String FIND_ALL = "SELECT designacao FROM documento WHERE pk_documento = 9";
            ResultSet result = conexao.executeQuery(FIND_ALL);
            Vector<String> lista_documento = new Vector<>();
            try {

                while (result.next()) {

                    lista_documento.add(result.getString("designacao"));

                }

            } catch (SQLException e) {
                e.printStackTrace();
            }

            return lista_documento;
        }
    }

    @Override
    public Object findById(int codigo) {

        String FIND__BY_CODIGO = "SELECT * FROM documento WHERE pk_documento = " + codigo;
        ResultSet result = conexao.executeQuery(FIND__BY_CODIGO);
        Documento documento = null;
        try {

            if (result.next()) {
                documento = new Documento();
                documento.setPkDocumento(result.getInt("pk_documento"));
                documento.setDesignacao(result.getString("designacao"));
                documento.setAbreviacao(result.getString("abreviacao"));
                documento.setCodUltimoDoc(result.getInt("cod_ultimo_doc"));
                documento.setDescricaoUltimoDoc(result.getString("descricao_ultimo_doc"));
                documento.setUltimaData(result.getDate("ultima_data"));

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return documento;

    }

    public Documento getLastLugar() {

        String FIND__BY_CODIGO = "SELECT MAX(documento) as maximo_id, d.*  FROM documento d";
        ResultSet result = conexao.executeQuery(FIND__BY_CODIGO);
        Documento documento = null;
        try {

            if (result.next()) {
                documento = new Documento();
                documento.setPkDocumento(result.getInt("maximo_id"));
                documento.setDesignacao(result.getString("designacao"));
                documento.setAbreviacao(result.getString("abreviacao"));
                documento.setCodUltimoDoc(result.getInt("cod_ultimo_doc"));
                documento.setDescricaoUltimoDoc(result.getString("descricao_ultimo_doc"));
                documento.setUltimaData(result.getDate("ultima_data"));

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return documento;

    }

    public Documento getDocumentoByDesignacao(String designacao) {

        String query = "SELECT *  FROM documento a WHERE designacao = '" + designacao.trim() + "'";
        System.out.println(query);
        ResultSet result = conexao.executeQuery(query);
        Documento documento = null;
        try {

            if (result.next()) {
                documento = new Documento();
                documento.setPkDocumento(result.getInt("pk_documento"));
                documento.setDesignacao(result.getString("designacao"));

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return documento;

    }

    public Vector<String> getVector3() {
        {
//            String FIND_ALL = "SELECT designacao FROM documento ORDER BY pk_documento ASC";
            String FIND_ALL = "SELECT designacao FROM documento WHERE pk_documento = 10";
            ResultSet result = conexao.executeQuery(FIND_ALL);
            Vector<String> lista_documento = new Vector<>();
            try {

                while (result.next()) {

                    lista_documento.add(result.getString("designacao"));

                }

            } catch (SQLException e) {
                e.printStackTrace();
            }

            return lista_documento;
        }
    }

    public Documento findDocumentoById(int codigo) {

        String FIND_BY_CODIGO = "SELECT * FROM documento WHERE pk_documento = " + codigo;
        ResultSet result = conexao.executeQuery(FIND_BY_CODIGO);
        Documento documento = null;
        try {
            if (result.next()) {
                documento = new Documento();
                documento = getDocumentoResultSet(documento, result);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return documento;

    }

    private Documento getDocumentoResultSet(Documento documento, ResultSet result) {
        try {
            documento.setPkDocumento(result.getInt("pk_documento"));
            documento.setDesignacao(result.getString("designacao"));
            documento.setAbreviacao(result.getString("abreviacao"));
            documento.setCodUltimoDoc(result.getInt("cod_ultimo_doc"));
            documento.setUltimaData(result.getDate("ultima_data"));

        } catch (Exception e) {
        }

        return documento;
    }

    public static void start(BDConexao conexao) {
        try {
            Connection conn = conexao.getConnectionAtiva();
            if (conn.getAutoCommit()) {
                conn.setAutoCommit(false);
                System.out.println("[TRANSAÇÃO] 🔹 Iniciada");
            }
        } catch (SQLException e) {
            System.err.println("[TRANSAÇÃO] ❌ Erro ao iniciar: " + e.getMessage());
        }
    }

    public static void commit(BDConexao conexao) {
        try {
            Connection conn = conexao.getConnectionAtiva();
            if (!conn.getAutoCommit()) {
                conn.commit();
                conn.setAutoCommit(true);
                System.out.println("[TRANSAÇÃO] ✅ Commit concluído");
            }
        } catch (SQLException e) {
            System.err.println("[TRANSAÇÃO] ❌ Erro ao fazer commit: " + e.getMessage());
        }
    }

    public static void rollback(BDConexao conexao) {
        try {
            Connection conn = conexao.getConnectionAtiva();
            if (!conn.getAutoCommit()) {
                conn.rollback();
                conn.setAutoCommit(true);
                System.out.println("[TRANSAÇÃO] 🔄 Rollback efetuado");
            }
        } catch (SQLException e) {
            System.err.println("[TRANSAÇÃO] ❌ Erro ao fazer rollback: " + e.getMessage());
        }
    }

    // ==============================
    // MÉTODOS DE TRANSAÇÃO
    // ==============================
    public static synchronized void startTransaction(Connection conn) {
        try {
            if (transacaoConn == null || transacaoConn.isClosed()) {
                transacaoConn = conn;
            }
            if (!transacaoConn.getAutoCommit()) {
                return; // já em transação
            }
            transacaoConn.setAutoCommit(false);
            System.out.println("[Transação] Iniciada");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

//public static synchronized void commitTransaction() {
//    try {
//        if (transacaoConn != null && !transacaoConn.getAutoCommit()) {
//            transacaoConn.commit();
//            transacaoConn.setAutoCommit(true);
//            System.out.println("[Transação] Commit efetuado");
//        }
//    } catch (SQLException e) {
//        e.printStackTrace();
//        rollBackTransaction();
//    }
//}
    public static synchronized void commitTransaction() {
        try {
            if (transacaoConn == null) {
                System.err.println("[Transação] ⚠ Nenhuma conexão ativa para commit!");
                return;
            }

            if (transacaoConn.isClosed()) {
                System.err.println("[Transação] ❌ Conexão já fechada antes do commit!");
                return;
            }

            if (!transacaoConn.getAutoCommit()) {
                transacaoConn.commit();
                transacaoConn.setAutoCommit(true);
                System.out.println("[Transação] ✅ Commit efetuado com sucesso.");
            }

        } catch (SQLException e) {
            System.err.println("[Transação] ❌ Erro no commit: " + e.getMessage());
            rollBackTransaction();
        }
    }

    public static synchronized void rollBackTransaction() {
        try {
            if (transacaoConn != null && !transacaoConn.getAutoCommit()) {
                transacaoConn.rollback();
                transacaoConn.setAutoCommit(true);
                System.out.println("[Transação] Rollback efetuado");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
// ==============================
// TRANSAÇÃO POR CONEXÃO
// ==============================

    public static void startTransaction1(Connection conn) throws SQLException {

        if (conn == null) {
            throw new SQLException("Connection é null.");
        }

        if (conn.getAutoCommit()) {
            conn.setAutoCommit(false);
            System.out.println("[Transação] 🔹 Iniciada na conexão " + conn);
        }
    }
    
     public Documento findByIdDocumento(int codigo) {

        String FIND__BY_CODIGO = "SELECT * FROM documento WHERE pk_documento = " + codigo;
        ResultSet result = conexao.executeQuery(FIND__BY_CODIGO);
        Documento documento = null;
        try {

            if (result.next()) {
                documento = new Documento();
                documento.setPkDocumento(result.getInt("pk_documento"));
                documento.setDesignacao(result.getString("designacao"));
                documento.setAbreviacao(result.getString("abreviacao"));
                documento.setCodUltimoDoc(result.getInt("cod_ultimo_doc"));
                documento.setDescricaoUltimoDoc(result.getString("descricao_ultimo_doc"));
                documento.setUltimaData(result.getDate("ultima_data"));

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return documento;

    }

    public static void commit(Connection conn) throws SQLException {

        if (conn == null) {
            throw new SQLException("Connection é null.");
        }

        if (!conn.getAutoCommit()) {
            conn.commit();
            conn.setAutoCommit(true);
            System.out.println("[Transação] ✅ Commit efetuado na conexão " + conn);
        }
    }
}
