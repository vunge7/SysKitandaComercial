/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package comercial.controller;

import dao.VendaDao;
import entity.AnoEconomico;
import entity.Cambio;
import entity.Documento;
import entity.TbArmazem;
import entity.TbBanco;
import entity.TbCliente;
import entity.TbVenda;
import entity.TbUsuario;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import util.BDConexao;
import util.DVML;
import util.MetodosUtil;
import visao.FicheiroSAFTVisao;
import static visao.FicheiroSAFTVisao.jProgressBar1;

/**
 *
 * @author Martinho Luis & Domingos Dala Vunge
 */
public class VendasController implements EntidadeFactory {

    private BDConexao conexao;

    public VendasController(BDConexao conexao) {
        this.conexao = conexao;
    }

    @Override
    public boolean salvar(Object object) {
        TbVenda venda = (TbVenda) object;
        String INSERT = "INSERT INTO tb_venda( dataVenda , total_venda , performance , credito , valor_entregue , troco , "
                + " hora , nome_cliente , status_eliminado , desconto_total  , total_iva , total_geral , cod_fact , assinatura , "
                + " hash_cod , obs , ref_cod_fact , total_por_extenso  , desconto_comercial , desconto_financeiro , "
                + " total_incidencia , local_carga , local_descarga , codigo_usuario , codigo_cliente , idArmazemFK , "
                + " fk_documento , fk_ano_economico , fk_cambio , dataVencimento  , cliente_nif , total_incidencia_isento , ref_data_fact , "
                + " nome_consumidor_final , referencia , matricula  , modelo , num_chassi , num_motor , kilometro , nome_motorista ,"
                + " marca_carro , cor_carro , n_doc_motorista , total_retencao  , gorjeta "
                + ")"
                + " VALUES("
                + "'" + MetodosUtil.getDataBancoFull(venda.getDataVenda()) + "' , "
                + venda.getTotalVenda() + " , "
                + "'" + venda.getPerformance() + "' , "
                + "'" + venda.getCredito() + "' , "
                + venda.getValorEntregue() + " , "
                + venda.getTroco() + " , "
                + "'" + MetodosUtil.getHoraBanco(venda.getHora()) + "' , "
                + "'" + venda.getNomeCliente() + "' , "
                + "'" + venda.getStatusEliminado() + "' , "
                + venda.getDescontoTotal() + " , "
                + venda.getTotalIva() + " , "
                + venda.getTotalGeral() + " , "
                + "'" + venda.getCodFact() + "' , "
                + "'" + venda.getAssinatura() + "' , "
                + "'" + venda.getHashCod() + "' , "
                + "'" + venda.getObs() + "' , "
                + "'" + venda.getRefCodFact() + "' , "
                + "'" + venda.getTotalPorExtenso() + "' , "
                + venda.getDescontoComercial() + " , "
                + venda.getDescontoFinanceiro() + " , "
                + venda.getTotalIncidencia() + " , "
                + "'" + venda.getLocalCarga() + "' , "
                + "'" + venda.getLocalDescarga() + "' , "
                //                + venda.getIdBanco().getIdBanco() + ", "
                + venda.getCodigoUsuario().getCodigo() + ", "
                + venda.getCodigoCliente().getCodigo() + ", "
                + venda.getIdArmazemFK().getCodigo() + ", "
                + venda.getFkDocumento().getPkDocumento() + ", "
                + venda.getFkAnoEconomico().getPkAnoEconomico() + ", "
                + venda.getFkCambio().getPkCambio() + ", "
                + "'" + MetodosUtil.getDataBanco(venda.getDataVencimento()) + "' , "
                + "'" + venda.getClienteNif() + "' , "
                + venda.getTotalIncidenciaIsento() + " , "
                + "'" + MetodosUtil.getDataBancoFull(venda.getRefDataFact()) + "' , "
                //                + "'" + venda.getCont() + "' , "
                + "'" + venda.getNomeConsumidorFinal() + "' , "
                + "'" + venda.getReferencia() + "' , "
                + "'" + venda.getMatricula() + "' , "
                + "'" + venda.getModelo() + "' , "
                + "'" + venda.getNumChassi() + "' , "
                + "'" + venda.getNumMotor() + "' , "
                + "'" + venda.getKilometro() + "' , "
                + "'" + venda.getNomeMotorista() + "' , "
                + "'" + venda.getMarcaCarro() + "' , "
                + "'" + venda.getCorCarro() + "' , "
                + "'" + venda.getNDocMotorista() + "' , "
                + venda.getTotalRetencao() + " , "
                + venda.getGorjeta()
                + " ) ";

        try {
            util.fe.EmissaoFE.libertarNumero(conexao.getConnectionAtiva(), venda.getCodFact());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Modo INSERT" + INSERT);
        return conexao.executeUpdate(INSERT);

    }

    @Override
    public boolean actualizar(Object object) {
        TbVenda venda = (TbVenda) object;

        String sql = "UPDATE tb_venda SET "
                + " total_por_extenso  = '" + venda.getTotalPorExtenso() + "'"
                + " , desconto_comercial = " + venda.getDescontoComercial()
                + ", desconto_financeiro  = " + venda.getDescontoFinanceiro()
                + ", total_venda = " + venda.getTotalVenda()
                + ", total_geral = " + venda.getTotalGeral()
                + ", codigo_usuario = " + venda.getCodigoUsuario().getCodigo()
                + " WHERE cod_fact = '" + venda.getCodFact() + "'";
        System.out.println(sql);
        return conexao.executeUpdate(sql);
    }

    @Override
    public boolean eliminar(int codigo) {
        String DELETE = "DELETE FROM tb_venda WHERE codigo = " + codigo;
        return conexao.executeUpdate(DELETE);
    }

    @Override
    public List<TbVenda> listarTodos() {

        String FIND_ALL = "SELECT * FROM tb_venda ORDER BY codigo ASC";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        List<TbVenda> lista_venda = new ArrayList<>();
        TbVenda venda;
        try {

            while (result.next()) {
                venda = new TbVenda();
                venda.setCodigo(result.getInt("maximo_id"));
                venda.setDataVenda(result.getDate("dataVenda"));
                venda.setTotalVenda(result.getBigDecimal("total_venda"));
                venda.setPerformance(result.getString("performance"));
                venda.setCredito(result.getString("credito"));
                venda.setValorEntregue(result.getBigDecimal("valor_entregue"));
                venda.setTroco(result.getBigDecimal("troco"));
                venda.setHora(result.getTime("hora"));
                venda.setNomeCliente(result.getString("nome_cliente"));
                venda.setStatusEliminado(result.getString("status_eliminado"));
                venda.setDescontoTotal(result.getBigDecimal("desconto_total"));
                venda.setTotalIva(result.getBigDecimal("total_iva"));
                venda.setTotalGeral(result.getBigDecimal("total_geral"));
                venda.setCodFact(result.getString("cod_fact"));
                venda.setAssinatura(result.getString("assinatura"));
                venda.setHashCod(result.getString("hash_cod"));
                venda.setObs(result.getString("obs"));
                venda.setRefCodFact(result.getString("ref_cod_fact"));
                venda.setTotalPorExtenso(result.getString("total_por_extenso"));
                venda.setStatusRecibo(result.getBoolean("status_recibo"));
                venda.setDescontoComercial(result.getBigDecimal("desconto_comercial"));
                venda.setDescontoFinanceiro(result.getBigDecimal("desconto_financeiro"));
                venda.setTotalIncidencia(result.getBigDecimal("total_incidencia"));
                venda.setLocalCarga(result.getString("local_carga"));
                venda.setLocalDescarga(result.getString("local_descarga"));
                venda.setIdBanco(new TbBanco(result.getInt("idBanco")));
                venda.setCodigoUsuario(new TbUsuario(result.getInt("codigo_usuario")));
                venda.setCodigoCliente(new TbCliente(result.getInt("codigo_cliente")));
                venda.setIdArmazemFK(new TbArmazem(result.getInt("idArmazemFK")));
                venda.setFkDocumento(new Documento(result.getInt("fk_documento")));
                venda.setFkAnoEconomico(new AnoEconomico(result.getInt("fk_ano_economico")));
                venda.setFkCambio(new Cambio(result.getInt("fk_cambio")));
                venda.setDataVencimento(result.getDate("dataVencimento"));
                venda.setClienteNif(result.getString("cliente_nif"));
                venda.setTotalIncidenciaIsento(result.getBigDecimal("total_incidencia_isento"));
                venda.setRefDataFact(result.getDate("ref_data_fact"));
                venda.setCont(result.getInt("cont"));
                venda.setNomeConsumidorFinal(result.getString("nome_consumidor_final"));
                venda.setReferencia(result.getString("referencia"));
                venda.setMatricula(result.getString("matricula"));
                venda.setModelo(result.getString("modelo"));
                venda.setNumChassi(result.getString("num_chassi"));
                venda.setNumMotor(result.getString("num_motor"));
                venda.setKilometro(result.getString("kilometro"));
                venda.setNomeMotorista(result.getString("nome_motorista"));
                venda.setMarcaCarro(result.getString("marca_carro"));
                venda.setCorCarro(result.getString("cor_carro"));
                venda.setNDocMotorista(result.getString("n_doc_motorista"));
                venda.setTotalRetencao(result.getBigDecimal("total_retencao"));
                venda.setGorjeta(result.getBigDecimal("gorjeta"));

                lista_venda.add(venda);

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista_venda;
    }

    @Override
    public Vector<String> getVector() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public Object findById(int codigo) {

        String FIND__BY_CODIGO = "SELECT * FROM tb_venda WHERE codigo = " + codigo;
        ResultSet result = conexao.executeQuery(FIND__BY_CODIGO);
        TbVenda venda = null;
        try {

            if (result.next()) {
                venda = new TbVenda();
                venda.setCodigo(result.getInt("codigo"));
                venda.setDataVenda(result.getTimestamp("dataVenda"));
                venda.setTotalVenda(result.getBigDecimal("total_venda"));
                venda.setPerformance(result.getString("performance"));
                venda.setCredito(result.getString("credito"));
                venda.setValorEntregue(result.getBigDecimal("valor_entregue"));
                venda.setTroco(result.getBigDecimal("troco"));
                venda.setHora(result.getTime("hora"));
                venda.setNomeCliente(result.getString("nome_cliente"));
                venda.setStatusEliminado(result.getString("status_eliminado"));
                venda.setDescontoTotal(result.getBigDecimal("desconto_total"));
                venda.setTotalIva(result.getBigDecimal("total_iva"));
                venda.setTotalGeral(result.getBigDecimal("total_geral"));
                venda.setCodFact(result.getString("cod_fact"));
                venda.setAssinatura(result.getString("assinatura"));
                venda.setHashCod(result.getString("hash_cod"));
                venda.setObs(result.getString("obs"));
                venda.setRefCodFact(result.getString("ref_cod_fact"));
                venda.setTotalPorExtenso(result.getString("total_por_extenso"));
                venda.setStatusRecibo(result.getBoolean("status_recibo"));
                venda.setDescontoComercial(result.getBigDecimal("desconto_comercial"));
                venda.setDescontoFinanceiro(result.getBigDecimal("desconto_financeiro"));
                venda.setTotalIncidencia(result.getBigDecimal("total_incidencia"));
                venda.setLocalCarga(result.getString("local_carga"));
                venda.setLocalDescarga(result.getString("local_descarga"));
                venda.setIdBanco(new TbBanco(result.getInt("idBanco")));
                venda.setCodigoUsuario(new TbUsuario(result.getInt("codigo_usuario")));
                venda.setCodigoCliente(new TbCliente(result.getInt("codigo_cliente")));
                venda.setIdArmazemFK(new TbArmazem(result.getInt("idArmazemFK")));
                venda.setFkDocumento(new Documento(result.getInt("fk_documento")));
                venda.setFkAnoEconomico(new AnoEconomico(result.getInt("fk_ano_economico")));
                venda.setFkCambio(new Cambio(result.getInt("fk_cambio")));
                venda.setDataVencimento(result.getDate("dataVencimento"));
                venda.setClienteNif(result.getString("cliente_nif"));
                venda.setTotalIncidenciaIsento(result.getBigDecimal("total_incidencia_isento"));
                venda.setRefDataFact(result.getDate("ref_data_fact"));
                venda.setCont(result.getInt("cont"));
                venda.setNomeConsumidorFinal(result.getString("nome_consumidor_final"));
                venda.setReferencia(result.getString("referencia"));
                venda.setMatricula(result.getString("matricula"));
                venda.setModelo(result.getString("modelo"));
                venda.setNumChassi(result.getString("num_chassi"));
                venda.setNumMotor(result.getString("num_motor"));
                venda.setKilometro(result.getString("kilometro"));
                venda.setNomeMotorista(result.getString("nome_motorista"));
                venda.setMarcaCarro(result.getString("marca_carro"));
                venda.setCorCarro(result.getString("cor_carro"));
                venda.setNDocMotorista(result.getString("n_doc_motorista"));
                venda.setTotalRetencao(result.getBigDecimal("total_retencao"));
                venda.setGorjeta(result.getBigDecimal("gorjeta"));
                venda.setRequestID(result.getString("requestID"));
                venda.setEstado(result.getString("estado"));
                venda.setSubmissionUUID(result.getString("submissionUUID"));
                venda.setDataRegisto(lerDataRegisto(result));

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return venda;

    }

    /** data_registo, ou null se a coluna ainda não existir nesta base. */
    private static java.util.Date lerDataRegisto(ResultSet result) {
        try {
            return result.getTimestamp("data_registo");
        } catch (SQLException e) {
            return null;
        }
    }

    public void actualizar_hash_and_assinatura(int id_venda, double gross_total) throws SQLException {
        TbVenda venda = (TbVenda) findById(id_venda);

        String hash = MetodosUtil.criptografia_hash(venda, gross_total, conexao);
        String assinatura = MetodosUtil.assinatura_doc(hash);

        String sql = "UPDATE tb_venda v SET v.hash_cod = '" + hash + "', v.assinatura = '" + assinatura + "' WHERE v.codigo = " + id_venda;

        conexao.executeUpdate(sql);
    }

    public Integer salvarRetornaID(TbVenda venda) throws SQLException {
        String sql = "INSERT INTO tb_venda ("
                + "dataVenda, total_venda, performance, credito, valor_entregue, troco, hora, nome_cliente, status_eliminado, desconto_total, "
                + "total_iva, total_geral, cod_fact, assinatura, hash_cod, obs, ref_cod_fact, total_por_extenso, status_recibo, desconto_comercial, "
                + "desconto_financeiro, total_incidencia, local_carga, local_descarga, idBanco, codigo_usuario, codigo_cliente, idArmazemFK, fk_documento, fk_ano_economico, "
                + "fk_cambio, dataVencimento, cliente_nif, total_incidencia_isento, ref_data_fact, cont, nome_consumidor_final, referencia, matricula, modelo, "
                + "num_chassi, num_motor, kilometro, nome_motorista, marca_carro, cor_carro, n_doc_motorista, total_retencao, gorjeta, estado,requestID, submissionUUID, data_registo  "
                + ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        // momento real da gravação (systemEntryDate), mesmo que a data do documento seja retroactiva
        if (venda.getDataRegisto() == null) {
            venda.setDataRegisto(new java.util.Date(System.currentTimeMillis() / 1000L * 1000L));
        }

        util.fe.EmissaoFE.libertarNumero(conexao.getConnectionAtiva(), venda.getCodFact());

        try (PreparedStatement stmt = conexao.getConnectionAtiva().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // 1 - Datas
            stmt.setTimestamp(1, new java.sql.Timestamp(venda.getDataVenda().getTime()));

            // 2 - Valores principais
            stmt.setBigDecimal(2, venda.getTotalVenda());
            stmt.setString(3, venda.getPerformance());
            stmt.setString(4, venda.getCredito());
            stmt.setBigDecimal(5, venda.getValorEntregue());
            stmt.setBigDecimal(6, venda.getTroco());

            // 7 - Hora e cliente
            stmt.setTime(7, new java.sql.Time(venda.getHora().getTime()));
            stmt.setString(8, venda.getNomeCliente());
            stmt.setString(9, venda.getStatusEliminado());

            // 10 - Totais e dados fiscais
            stmt.setBigDecimal(10, venda.getDescontoTotal());
            stmt.setBigDecimal(11, venda.getTotalIva());
            stmt.setBigDecimal(12, venda.getTotalGeral());
            stmt.setString(13, venda.getCodFact());
            stmt.setString(14, venda.getAssinatura());
            stmt.setString(15, venda.getHashCod());
            stmt.setString(16, venda.getObs());
            stmt.setString(17, venda.getRefCodFact());
            stmt.setString(18, venda.getTotalPorExtenso());
            stmt.setBoolean(19, venda.getStatusRecibo());
            stmt.setBigDecimal(20, venda.getDescontoComercial());
            stmt.setBigDecimal(21, venda.getDescontoFinanceiro());
            stmt.setBigDecimal(22, venda.getTotalIncidencia());
            stmt.setString(23, venda.getLocalCarga());
            stmt.setString(24, venda.getLocalDescarga());

            // 25 - FK (relacionamentos opcionais)
            stmt.setInt(25, (venda.getIdBanco() != null) ? venda.getIdBanco().getIdBanco() : 0);
            stmt.setInt(26, (venda.getCodigoUsuario() != null) ? venda.getCodigoUsuario().getCodigo() : 0);
            stmt.setInt(27, (venda.getCodigoCliente() != null) ? venda.getCodigoCliente().getCodigo() : 0);
            stmt.setInt(28, (venda.getIdArmazemFK() != null) ? venda.getIdArmazemFK().getCodigo() : 0);
            stmt.setInt(29, (venda.getFkDocumento() != null) ? venda.getFkDocumento().getPkDocumento() : 0);
            stmt.setInt(30, (venda.getFkAnoEconomico() != null) ? venda.getFkAnoEconomico().getPkAnoEconomico() : 0);
            stmt.setInt(31, (venda.getFkCambio() != null) ? venda.getFkCambio().getPkCambio() : 0);

            // 32 - Datas opcionais e campos complementares
            if (venda.getDataVencimento() != null) {
                stmt.setDate(32, new java.sql.Date(venda.getDataVencimento().getTime()));
            } else {
                stmt.setNull(32, java.sql.Types.DATE);
            }

            stmt.setString(33, venda.getClienteNif());
            stmt.setBigDecimal(34, venda.getTotalIncidenciaIsento());

            if (venda.getRefDataFact() != null) {
                stmt.setDate(35, new java.sql.Date(venda.getRefDataFact().getTime()));
            } else {
                stmt.setNull(35, java.sql.Types.DATE);
            }

            stmt.setInt(36, venda.getCont());
            stmt.setString(37, venda.getNomeConsumidorFinal());
            stmt.setString(38, venda.getReferencia());
            stmt.setString(39, venda.getMatricula());
            stmt.setString(40, venda.getModelo());
            stmt.setString(41, venda.getNumChassi());
            stmt.setString(42, venda.getNumMotor());
            stmt.setString(43, venda.getKilometro());
            stmt.setString(44, venda.getNomeMotorista());
            stmt.setString(45, venda.getMarcaCarro());
            stmt.setString(46, venda.getCorCarro());
            stmt.setString(47, venda.getNDocMotorista());
            stmt.setBigDecimal(48, venda.getTotalRetencao());
            stmt.setBigDecimal(49, venda.getGorjeta());
            stmt.setString(50, venda.getEstado());
            stmt.setString(51, venda.getRequestID());
            stmt.setString(52, venda.getSubmissionUUID());
            stmt.setTimestamp(53, new java.sql.Timestamp(venda.getDataRegisto().getTime()));

            int resultado = stmt.executeUpdate();

            if (resultado > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("[ERRO] Falha ao salvar venda: " + e.getMessage());
            e.printStackTrace();
            throw e; // Propaga o erro para tratamento superior, se necessário
        }

        return null;
    }

//    public Integer salvarRetornaID( TbVenda venda ) throws SQLException
//    {
//        String sql = "INSERT INTO tb_venda ("
//                + "dataVenda, total_venda, performance, credito, valor_entregue, troco, hora, nome_cliente, status_eliminado, desconto_total, "
//                + "total_iva, total_geral, cod_fact, assinatura, hash_cod, obs, ref_cod_fact, total_por_extenso, status_recibo, desconto_comercial, "
//                + "desconto_financeiro, total_incidencia, local_carga, local_descarga, idBanco, codigo_usuario, codigo_cliente, idArmazemFK, fk_documento, fk_ano_economico, "
//                + "fk_cambio, dataVencimento, cliente_nif, total_incidencia_isento, ref_data_fact, cont, nome_consumidor_final, referencia, matricula, modelo, "
//                + "num_chassi, num_motor, kilometro, nome_motorista, marca_carro, cor_carro, n_doc_motorista, total_retencao, gorjeta "
//                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, "
//                + "?, ?, ?, ?, ?, ?, ?, ?, ?, ?, "
//                + "?, ?, ?, ?, ?, ?, ?, ?, ?, ?, "
//                + "?, ?, ?, ?, ?, ?, ?, ?, ?, ?, "
//                + "?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
//
//        PreparedStatement stmt = conexao.getConnectionAtiva().prepareStatement( sql, Statement.RETURN_GENERATED_KEYS );
//
    ////        stmt.setDate( 1, new java.sql.Date( venda.getDataVenda().getTime() ) );
//        stmt.setTimestamp( 1, new java.sql.Timestamp( venda.getDataVenda().getTime() ) );
//
//        stmt.setBigDecimal( 2, venda.getTotalVenda() );
//        stmt.setString( 3, venda.getPerformance() );
//        stmt.setString( 4, venda.getCredito() );
//        stmt.setBigDecimal( 5, venda.getValorEntregue() );
//        stmt.setBigDecimal( 6, venda.getTroco() );
//
//        stmt.setTime( 7, new java.sql.Time( venda.getHora().getTime() ) );
//        stmt.setString( 8, venda.getNomeCliente() );
//        stmt.setString( 9, venda.getStatusEliminado() );
//        stmt.setBigDecimal( 10, venda.getDescontoTotal() );
//        stmt.setBigDecimal( 11, venda.getTotalIva() );
//        stmt.setBigDecimal( 12, venda.getTotalGeral() );
//        stmt.setString( 13, venda.getCodFact() );
//        stmt.setString( 14, venda.getAssinatura() );
//        stmt.setString( 15, venda.getHashCod() );
//        stmt.setString( 16, venda.getObs() );
//        stmt.setString( 17, venda.getRefCodFact() );
//        stmt.setString( 18, venda.getTotalPorExtenso() );
//        stmt.setBoolean( 19, venda.getStatusRecibo() );
//        stmt.setBigDecimal( 20, venda.getDescontoComercial() );
//        stmt.setBigDecimal( 21, venda.getDescontoFinanceiro() );
//        stmt.setBigDecimal( 22, venda.getTotalIncidencia() );
//        stmt.setString( 23, venda.getLocalCarga() );
//        stmt.setString( 24, venda.getLocalDescarga() );
//
//        stmt.setInt( 25, venda.getIdBanco() != null ? venda.getIdBanco().getIdBanco() : 0 );
//        stmt.setInt( 26, venda.getCodigoUsuario() != null ? venda.getCodigoUsuario().getCodigo() : 0 );
//        stmt.setInt( 27, venda.getCodigoCliente() != null ? venda.getCodigoCliente().getCodigo() : 0 );
//        stmt.setInt( 28, venda.getIdArmazemFK() != null ? venda.getIdArmazemFK().getCodigo() : 0 );
//        stmt.setInt( 29, venda.getFkDocumento() != null ? venda.getFkDocumento().getPkDocumento() : 0 );
//        stmt.setInt( 30, venda.getFkAnoEconomico() != null ? venda.getFkAnoEconomico().getPkAnoEconomico() : 0 );
//        stmt.setInt( 31, venda.getFkCambio() != null ? venda.getFkCambio().getPkCambio() : 0 );
//
//        stmt.setDate( 32, venda.getDataVencimento() != null ? new java.sql.Date( venda.getDataVencimento().getTime() ) : null );
//        stmt.setString( 33, venda.getClienteNif() );
//        stmt.setBigDecimal( 34, venda.getTotalIncidenciaIsento() );
//        stmt.setDate( 35, venda.getRefDataFact() != null ? new java.sql.Date( venda.getRefDataFact().getTime() ) : null );
//        stmt.setInt( 36, venda.getCont() );
//        stmt.setString( 37, venda.getNomeConsumidorFinal() );
//        stmt.setString( 38, venda.getReferencia() );
//        stmt.setString( 39, venda.getMatricula() );
//        stmt.setString( 40, venda.getModelo() );
//        stmt.setString( 41, venda.getNumChassi() );
//        stmt.setString( 42, venda.getNumMotor() );
//        stmt.setString( 43, venda.getKilometro() );
//        stmt.setString( 44, venda.getNomeMotorista() );
//        stmt.setString( 45, venda.getMarcaCarro() );
//        stmt.setString( 46, venda.getCorCarro() );
//        stmt.setString( 47, venda.getNDocMotorista() );
//        stmt.setBigDecimal( 48, venda.getTotalRetencao() );
//        stmt.setBigDecimal( 49, venda.getGorjeta() );
//
//        int resultado = stmt.executeUpdate();
//        if ( resultado > 0 )
//        {
//            ResultSet rs = stmt.getGeneratedKeys();
//            if ( rs.next() )
//            {
//                return rs.getInt( 1 ); // Código gerado
//            }
//        }
//
//        return null;
//    }
    public List<TbVenda> findVendasByClientes(int codigo) {

        String FIND_ALL = "SELECT v.* FROM tb_venda v INNER JOIN amortizacao_divida a ON a.fk_venda = v.codigo WHERE v.codigo_cliente = " + codigo;
        ResultSet result = conexao.executeQuery(FIND_ALL);
        List<TbVenda> lista_venda = new ArrayList<>();
        TbVenda venda;
        try {

            while (result.next()) {
                venda = new TbVenda();
                venda.setCodigo(result.getInt("codigo"));
                venda.setDataVenda(result.getDate("dataVenda"));
                venda.setTotalVenda(result.getBigDecimal("total_venda"));
                venda.setPerformance(result.getString("performance"));
                venda.setCredito(result.getString("credito"));
                venda.setValorEntregue(result.getBigDecimal("valor_entregue"));
                venda.setTroco(result.getBigDecimal("troco"));
                venda.setHora(result.getTime("hora"));
                venda.setNomeCliente(result.getString("nome_cliente"));
                venda.setStatusEliminado(result.getString("status_eliminado"));
                venda.setDescontoTotal(result.getBigDecimal("desconto_total"));
                venda.setTotalIva(result.getBigDecimal("total_iva"));
                venda.setTotalGeral(result.getBigDecimal("total_geral"));
                venda.setCodFact(result.getString("cod_fact"));
                venda.setAssinatura(result.getString("assinatura"));
                venda.setHashCod(result.getString("hash_cod"));
                venda.setObs(result.getString("obs"));
                venda.setRefCodFact(result.getString("ref_cod_fact"));
                venda.setTotalPorExtenso(result.getString("total_por_extenso"));
                venda.setStatusRecibo(result.getBoolean("status_recibo"));
                venda.setDescontoComercial(result.getBigDecimal("desconto_comercial"));
                venda.setDescontoFinanceiro(result.getBigDecimal("desconto_financeiro"));
                venda.setTotalIncidencia(result.getBigDecimal("total_incidencia"));
                venda.setLocalCarga(result.getString("local_carga"));
                venda.setLocalDescarga(result.getString("local_descarga"));
                venda.setIdBanco(new TbBanco(result.getInt("idBanco")));
                venda.setCodigoUsuario(new TbUsuario(result.getInt("codigo_usuario")));
                venda.setCodigoCliente(new TbCliente(result.getInt("codigo_cliente")));
                venda.setIdArmazemFK(new TbArmazem(result.getInt("idArmazemFK")));
                venda.setFkDocumento(new Documento(result.getInt("fk_documento")));
                venda.setFkAnoEconomico(new AnoEconomico(result.getInt("fk_ano_economico")));
                venda.setFkCambio(new Cambio(result.getInt("fk_cambio")));
                venda.setDataVencimento(result.getDate("dataVencimento"));
                venda.setClienteNif(result.getString("cliente_nif"));
                venda.setTotalIncidenciaIsento(result.getBigDecimal("total_incidencia_isento"));
                venda.setRefDataFact(result.getDate("ref_data_fact"));
                venda.setCont(result.getInt("cont"));
                venda.setNomeConsumidorFinal(result.getString("nome_consumidor_final"));
                venda.setReferencia(result.getString("referencia"));
                venda.setMatricula(result.getString("matricula"));
                venda.setModelo(result.getString("modelo"));
                venda.setNumChassi(result.getString("num_chassi"));
                venda.setNumMotor(result.getString("num_motor"));
                venda.setKilometro(result.getString("kilometro"));
                venda.setNomeMotorista(result.getString("nome_motorista"));
                venda.setMarcaCarro(result.getString("marca_carro"));
                venda.setCorCarro(result.getString("cor_carro"));
                venda.setNDocMotorista(result.getString("n_doc_motorista"));
                venda.setTotalRetencao(result.getBigDecimal("total_retencao"));
                venda.setGorjeta(result.getBigDecimal("gorjeta"));

                lista_venda.add(venda);

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista_venda;
    }

    public List<TbVenda> findVendasByClientesDoc(int codigo) {

//        String FIND_ALL = "SELECT DISTINCT v.* FROM tb_venda v WHERE v.codigo = (SELECT MAX(v.codigo) FROM tb_venda v WHERE v.codigo_cliente = " + codigo + ") AND fk_documento = " + DVML.DOC_FACTURA_FT;
//        String FIND_ALL = "SELECT DISTINCT v.* FROM tb_venda v WHERE v.codigo = (SELECT MAX(v.codigo) FROM tb_venda v WHERE v.codigo_cliente = " + codigo + ")";
//        String FIND_ALL = "SELECT DISTINCT v.codigo, total_venda, cod_fact, codigo_cliente FROM tb_venda v WHERE v.codigo = (SELECT MAX(v.codigo) FROM tb_venda v WHERE v.codigo_cliente = " + codigo + " AND fk_documento = " + DVML.DOC_FACTURA_FT;
        String FIND_ALL = "SELECT v.* FROM tb_venda v WHERE v.codigo_cliente = " + codigo + " AND status_eliminado = 'false'"
                + " AND (v.estado IS NULL OR v.estado <> 'I')" // uma FT inválida na AGT não é dívida
                + " AND fk_documento = " + DVML.DOC_FACTURA_FT;
//        String FIND_ALL = "SELECT v.* FROM tb_venda v WHERE v.codigo_cliente = " + codigo + " AND fk_documento = " + DVML.DOC_FACTURA_FT;
        ResultSet result = conexao.executeQuery(FIND_ALL);
        List<TbVenda> lista_venda = new ArrayList<>();
        TbVenda venda;
        try {

            while (result.next()) {
                venda = new TbVenda();
                venda.setCodigo(result.getInt("codigo"));
                venda.setDataVenda(result.getDate("dataVenda"));
                venda.setTotalVenda(result.getBigDecimal("total_venda"));
                venda.setPerformance(result.getString("performance"));
                venda.setCredito(result.getString("credito"));
                venda.setValorEntregue(result.getBigDecimal("valor_entregue"));
                venda.setTroco(result.getBigDecimal("troco"));
                venda.setHora(result.getTime("hora"));
                venda.setNomeCliente(result.getString("nome_cliente"));
                venda.setStatusEliminado(result.getString("status_eliminado"));
                venda.setDescontoTotal(result.getBigDecimal("desconto_total"));
                venda.setTotalIva(result.getBigDecimal("total_iva"));
                venda.setTotalGeral(result.getBigDecimal("total_geral"));
                venda.setCodFact(result.getString("cod_fact"));
                venda.setAssinatura(result.getString("assinatura"));
                venda.setHashCod(result.getString("hash_cod"));
                venda.setObs(result.getString("obs"));
                venda.setRefCodFact(result.getString("ref_cod_fact"));
                venda.setTotalPorExtenso(result.getString("total_por_extenso"));
                venda.setStatusRecibo(result.getBoolean("status_recibo"));
                venda.setDescontoComercial(result.getBigDecimal("desconto_comercial"));
                venda.setDescontoFinanceiro(result.getBigDecimal("desconto_financeiro"));
                venda.setTotalIncidencia(result.getBigDecimal("total_incidencia"));
                venda.setLocalCarga(result.getString("local_carga"));
                venda.setLocalDescarga(result.getString("local_descarga"));
                venda.setCodigoUsuario(new TbUsuario(result.getInt("codigo_usuario")));
                venda.setCodigoCliente(new TbCliente(result.getInt("codigo_cliente")));
                venda.setIdArmazemFK(new TbArmazem(result.getInt("idArmazemFK")));
                venda.setFkDocumento(new Documento(result.getInt("fk_documento")));
                venda.setFkAnoEconomico(new AnoEconomico(result.getInt("fk_ano_economico")));
                venda.setFkCambio(new Cambio(result.getInt("fk_cambio")));
                venda.setDataVencimento(result.getDate("dataVencimento"));
                venda.setClienteNif(result.getString("cliente_nif"));
                venda.setTotalIncidenciaIsento(result.getBigDecimal("total_incidencia_isento"));
                venda.setRefCodFact(result.getString("ref_data_fact"));
                venda.setCont(result.getInt("cont"));
                venda.setNomeConsumidorFinal(result.getString("nome_consumidor_final"));
                venda.setReferencia(result.getString("referencia"));
                venda.setMatricula(result.getString("matricula"));
                venda.setModelo(result.getString("modelo"));
                venda.setNumChassi(result.getString("num_chassi"));
                venda.setNumMotor(result.getString("num_motor"));
                venda.setKilometro(result.getString("kilometro"));
                venda.setNomeMotorista(result.getString("nome_motorista"));
                venda.setMarcaCarro(result.getString("marca_carro"));
                venda.setCorCarro(result.getString("cor_carro"));
                venda.setNDocMotorista(result.getString("n_doc_motorista"));
                venda.setGorjeta(result.getBigDecimal("gorjeta"));
                venda.setRequestID(result.getString("requestID"));
                venda.setEstado(result.getString("estado"));
                venda.setSubmissionUUID(result.getString("submissionUUID"));
                venda.setDataRegisto(lerDataRegisto(result));

                lista_venda.add(venda);

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista_venda;
    }

    public TbVenda getLastVenda() {

        String FIND__BY_CODIGO = "   SELECT * FROM tb_venda WHERE codigo = ( SELECT MAX(codigo) as maximo_id   FROM tb_venda v ) ";
        ResultSet result = conexao.executeQuery(FIND__BY_CODIGO);
        TbVenda venda = null;
        try {

            if (result.next()) {
                venda = new TbVenda();
                venda.setCodigo(result.getInt("codigo"));
                venda.setDataVenda(result.getDate("dataVenda"));
                venda.setTotalVenda(result.getBigDecimal("total_venda"));
                venda.setPerformance(result.getString("performance"));
                venda.setCredito(result.getString("credito"));
                venda.setValorEntregue(result.getBigDecimal("valor_entregue"));
                venda.setTroco(result.getBigDecimal("troco"));
                venda.setHora(result.getTime("hora"));
                venda.setNomeCliente(result.getString("nome_cliente"));
                venda.setStatusEliminado(result.getString("status_eliminado"));
                venda.setDescontoTotal(result.getBigDecimal("desconto_total"));
                venda.setTotalIva(result.getBigDecimal("total_iva"));
                venda.setTotalGeral(result.getBigDecimal("total_geral"));
                venda.setCodFact(result.getString("cod_fact"));
                venda.setAssinatura(result.getString("assinatura"));
                venda.setHashCod(result.getString("hash_cod"));
                venda.setObs(result.getString("obs"));
                venda.setRefCodFact(result.getString("ref_cod_fact"));
                venda.setTotalPorExtenso(result.getString("total_por_extenso"));
                venda.setStatusRecibo(result.getBoolean("status_recibo"));
                venda.setDescontoComercial(result.getBigDecimal("desconto_comercial"));
                venda.setDescontoFinanceiro(result.getBigDecimal("desconto_financeiro"));
                venda.setTotalIncidencia(result.getBigDecimal("total_incidencia"));
                venda.setLocalCarga(result.getString("local_carga"));
                venda.setLocalDescarga(result.getString("local_descarga"));
                venda.setIdBanco(new TbBanco(result.getInt("idBanco")));
                venda.setCodigoUsuario(new TbUsuario(result.getInt("codigo_usuario")));
                venda.setCodigoCliente(new TbCliente(result.getInt("codigo_cliente")));
                venda.setIdArmazemFK(new TbArmazem(result.getInt("idArmazemFK")));
                venda.setFkDocumento(new Documento(result.getInt("fk_documento")));
                venda.setFkAnoEconomico(new AnoEconomico(result.getInt("fk_ano_economico")));
                venda.setFkCambio(new Cambio(result.getInt("fk_cambio")));
                venda.setDataVencimento(result.getDate("dataVencimento"));
                venda.setClienteNif(result.getString("cliente_nif"));
                venda.setTotalIncidenciaIsento(result.getBigDecimal("total_incidencia_isento"));
                venda.setRefDataFact(result.getDate("ref_data_fact"));
                venda.setCont(result.getInt("cont"));
                venda.setNomeConsumidorFinal(result.getString("nome_consumidor_final"));
                venda.setReferencia(result.getString("referencia"));
                venda.setMatricula(result.getString("matricula"));
                venda.setModelo(result.getString("modelo"));
                venda.setNumChassi(result.getString("num_chassi"));
                venda.setNumMotor(result.getString("num_motor"));
                venda.setKilometro(result.getString("kilometro"));
                venda.setNomeMotorista(result.getString("nome_motorista"));
                venda.setMarcaCarro(result.getString("marca_carro"));
                venda.setCorCarro(result.getString("cor_carro"));
                venda.setNDocMotorista(result.getString("n_doc_motorista"));
                venda.setTotalRetencao(result.getBigDecimal("total_retencao"));
                venda.setGorjeta(result.getBigDecimal("gorjeta"));

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return venda;

    }

    private TbVenda getVendaResultSet(TbVenda venda, ResultSet result) {
        try {
            venda.setCodigo(result.getInt("codigo"));
            venda.setDataVenda(result.getDate("dataVenda"));
            venda.setTotalVenda(result.getBigDecimal("total_venda"));
            venda.setPerformance(result.getString("performance"));
            venda.setCredito(result.getString("credito"));
            venda.setValorEntregue(result.getBigDecimal("valor_entregue"));
            venda.setTroco(result.getBigDecimal("troco"));
            venda.setHora(result.getTime("hora"));
            venda.setNomeCliente(result.getString("nome_cliente"));
            venda.setStatusEliminado(result.getString("status_eliminado"));
            venda.setDescontoTotal(result.getBigDecimal("desconto_total"));
            venda.setTotalIva(result.getBigDecimal("total_iva"));
            venda.setTotalGeral(result.getBigDecimal("total_geral"));
            venda.setCodFact(result.getString("cod_fact"));
            venda.setAssinatura(result.getString("assinatura"));
            venda.setHashCod(result.getString("hash_cod"));
            venda.setObs(result.getString("obs"));
            venda.setRefCodFact(result.getString("ref_cod_fact"));
            venda.setTotalPorExtenso(result.getString("total_por_extenso"));
            venda.setStatusRecibo(result.getBoolean("status_recibo"));
            venda.setDescontoComercial(result.getBigDecimal("desconto_comercial"));
            venda.setDescontoFinanceiro(result.getBigDecimal("desconto_financeiro"));
            venda.setTotalIncidencia(result.getBigDecimal("total_incidencia"));
            venda.setLocalCarga(result.getString("local_carga"));
            venda.setLocalDescarga(result.getString("local_descarga"));
            venda.setIdBanco(new TbBanco(result.getInt("idBanco")));
            venda.setCodigoUsuario(new TbUsuario(result.getInt("codigo_usuario")));
            venda.setCodigoCliente(new TbCliente(result.getInt("codigo_cliente")));
            venda.setIdArmazemFK(new TbArmazem(result.getInt("idArmazemFK")));
            venda.setFkDocumento(new Documento(result.getInt("fk_documento")));
            venda.setFkAnoEconomico(new AnoEconomico(result.getInt("fk_ano_economico")));
            venda.setFkCambio(new Cambio(result.getInt("fk_cambio")));
            venda.setDataVencimento(result.getDate("dataVencimento"));
            venda.setClienteNif(result.getString("cliente_nif"));
            venda.setTotalIncidenciaIsento(result.getBigDecimal("total_incidencia_isento"));
            venda.setRefDataFact(result.getDate("ref_data_fact"));
            venda.setCont(result.getInt("cont"));
            venda.setNomeConsumidorFinal(result.getString("nome_consumidor_final"));
            venda.setReferencia(result.getString("referencia"));
            venda.setMatricula(result.getString("matricula"));
            venda.setModelo(result.getString("modelo"));
            venda.setNumChassi(result.getString("num_chassi"));
            venda.setNumMotor(result.getString("num_motor"));
            venda.setKilometro(result.getString("kilometro"));
            venda.setNomeMotorista(result.getString("nome_motorista"));
            venda.setMarcaCarro(result.getString("marca_carro"));
            venda.setCorCarro(result.getString("cor_carro"));
            venda.setNDocMotorista(result.getString("n_doc_motorista"));
            venda.setTotalRetencao(result.getBigDecimal("total_retencao"));
            venda.setGorjeta(result.getBigDecimal("gorjeta"));
            venda.setCodigoCliente(new TbCliente(result.getInt("codigo_cliente")));
            venda.setRequestID(result.getString("requestID"));
            venda.setEstado(result.getString("estado"));
            venda.setSubmissionUUID(result.getString("submissionUUID"));
            venda.setDataRegisto(lerDataRegisto(result));

        } catch (Exception e) {
        }

        return venda;
    }

    public List<TbVenda> listarTodosByData1AndData2AndTipoDocumento(Date data_1, Date data_2, int pk_documento) {
        String FIND_ALL = "SELECT * FROM tb_venda WHERE fk_documento = " + pk_documento + " AND DATE(dataVenda) BETWEEN '" + MetodosUtil.getDataBanco(data_1) + "' AND '" + MetodosUtil.getDataBanco(data_2) + "'";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        List<TbVenda> lista_venda = new ArrayList<>();
        TbVenda venda;
        try {
            while (result.next()) {
                venda = new TbVenda();
                System.out.println(result.getString("cod_fact"));
                venda = getVendaResultSet(venda, result);
                lista_venda.add(venda);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista_venda;
    }

    /**
     *
     * @param cod_fact
     * @decricao busca todos os recibos de uma determnada factura.
     * @return
     */
    public List<TbVenda> listarAllReciboByCodFact(String cod_fact) {
        String FIND_ALL = "SELECT * FROM tb_venda WHERE ref_cod_fact = '" + cod_fact + "' AND fk_documento = " + DVML.DOC_RECIBO_RC;
        ResultSet result = conexao.executeQuery(FIND_ALL);
        List<TbVenda> lista_venda = new ArrayList<>();
        TbVenda venda;
        try {
            while (result.next()) {
                System.out.println(result.getString("cod_fact"));
                venda = new TbVenda();
                lista_venda.add(getVendaResultSet(venda, result));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista_venda;
    }

    public static boolean actualizar_hash(List<TbVenda> list, BDConexao conexao) {

        for (int i = 0; i < list.size(); i++) {
            TbVenda venda = list.get(i);

            BigDecimal totalGross = MetodosUtil.getGrossTotal(venda.getTbItemVendaList());
            System.out.println("InvoiceNo: " + venda.getCodFact());
            String hash = MetodosUtil.criptografia_hash(venda, totalGross.doubleValue(), conexao);

            String sql = "UPDATE tb_venda set hash_cod = '" + hash + "' WHERE codigo = " + venda.getCodigo();

            conexao.executeUpdate(sql);

        }

        return true;
    }

    public boolean actualizarCodFac(String codFact, int codigo) {
        String sql = "UPDATE tb_venda SET cod_fact = '" + codFact + "' WHERE codigo = " + codigo;
        return conexao.executeUpdate(sql);
    }

    public Integer getLastCodigoVenda(int pk_documento, int pk_ano_economico) {
        System.err.println("PK_DOCUMENTO: " + pk_documento);
        System.err.println("PK_ANO_ECONOMICO: " + pk_ano_economico);
        String query = "SELECT MAX(codigo) AS last_id FROM tb_venda WHERE fk_documento = " + pk_documento + " AND fk_ano_economico = " + pk_ano_economico;

        System.out.println(query);
        ResultSet resultSet = conexao.executeQuery(query);

        try {
            if (resultSet.next()) {
                Integer last_id = resultSet.getInt("last_id");
                return last_id;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        return 0;

    }

    /**
     * Maior número já usado (parte depois da última "/" do cod_fact) para o
     * documento e ano. Antes lia o cod_fact do ÚLTIMO registo gravado: se esse
     * registo tivesse um número mais baixo (ex.: série nova) ou um formato que
     * não se conseguia ler, a contagem voltava a 1 (sem o UNIQUE em cod_fact
     * nada o impedia). O MAX nunca desce.
     */
    public int getUltimaContagemByIdDocumentoAndAnoEconomico(int pk_documento, int pk_ano_economico) {
        String sql = "SELECT MAX(CAST(SUBSTRING_INDEX(TRIM(cod_fact), '/', -1) AS UNSIGNED)) AS ultimo "
                + "FROM tb_venda WHERE fk_documento = " + pk_documento
                + " AND fk_ano_economico = " + pk_ano_economico
                + " AND (estado IS NULL OR estado <> 'I')"; // nº de factura inválida (I) pode ser reutilizado
        try {
            ResultSet rs = conexao.executeQuery(sql);
            return (rs != null && rs.next()) ? rs.getInt("ultimo") : 0;
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Codigo Ordem Documento: " + 0);
        }

        return 0;

    }

    public int getProximoNumeroDocumento(int fkDocumento, int fkAnoEconomico) throws SQLException {
        String sql
                = "SELECT MAX(CAST(SUBSTRING_INDEX(cod_fact, '/', -1) AS UNSIGNED)) AS ultimo "
                + "FROM tb_venda "
                + "WHERE fk_documento = " + fkDocumento + " AND fk_ano_economico = " + fkAnoEconomico;

        ResultSet rs = conexao.executeQuery(sql);

        if (rs.next()) {
            int ultimo = rs.getInt("ultimo");
            return ultimo + 1;
        }
        return 1; // se ainda não existir nenhum documento
    }

    public List<TbVenda> listarTodosIdDocumentoAndIdAnoEconomico(int pk_documento, int pk_ano_economico) {
        String FIND_ALL = "SELECT * FROM tb_venda WHERE fk_documento = " + pk_documento + " AND fk_ano_economico = " + pk_ano_economico;
        ResultSet result = conexao.executeQuery(FIND_ALL);
        List<TbVenda> lista_venda = new ArrayList<>();
        TbVenda venda;
        try {
            while (result.next()) {
                venda = new TbVenda();
                System.out.println(result.getString("cod_fact"));
                venda = getVendaResultSet(venda, result);
                lista_venda.add(venda);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista_venda;
    }

    public boolean actualizarContagem() {
        List<TbVenda> list = listarTodosIdDocumentoAndIdAnoEconomico(
                DVML.DOC_FACTURA_RECIBO_FR, 5);

        int cod = 1;
        String codFact;
        boolean sucesso = true;

        for (TbVenda documento : list) {
            codFact = "FR 2024/" + cod;
            actualizarCodFac(codFact, documento.getCodigo());
            cod++;
        }

        return sucesso;
    }

    public TbVenda getVendaByCodFact(String cod_fact) {
        String FIND_ALL = "SELECT * FROM tb_venda WHERE cod_fact = '" + cod_fact + "'";
        ResultSet result = conexao.executeQuery(FIND_ALL);

        TbVenda venda = null;
        try {
            if (result.next()) {
                System.out.println(result.getString("cod_fact"));
                venda = new TbVenda();
                getVendaResultSet(venda, result);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return venda;
    }
//            public TbVenda getVendaByCodFact( String cod_fact )
//    {
//        String FIND_ALL = "SELECT * FROM tb_venda WHERE cod_fact = '" + cod_fact + "'";
//        ResultSet result = conexao.executeQuery( FIND_ALL );
//       
//        TbVenda venda = null;
//        try
//        {
//            if ( result.next() )
//            {
//                System.out.println( result.getString( "cod_fact" ) );
//                venda = new TbVenda();
//                getVendaResultSet( venda, result );
//            }
//        }
//        catch ( SQLException e )
//        {
//            e.printStackTrace();
//        }
//
//        return venda;
//    }

    public TbVenda findByCodFact(String cod_fact) {
        String FIND_ALL = "SELECT * FROM tb_venda WHERE cod_fact = '" + cod_fact + "' AND fk_documento = " + DVML.DOC_GUIA_TRANSPORTE_GT;
        ResultSet result = conexao.executeQuery(FIND_ALL);

        TbVenda venda = null;
        try {
            if (result.next()) {
                System.out.println(result.getString("cod_fact"));
                venda = new TbVenda();
                getVendaResultSet(venda, result);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return venda;
    }

    public TbVenda findByCodFactX(String cod_fact) {
        String FIND_ALL = "SELECT * FROM tb_venda WHERE cod_fact = '" + cod_fact + "'";
        ResultSet result = conexao.executeQuery(FIND_ALL);

        TbVenda venda = null;
        try {
            if (result.next()) {
                System.out.println(result.getString("cod_fact"));
                venda = new TbVenda();
                getVendaResultSet(venda, result);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return venda;
    }

    public TbVenda findByCodFactDoc(String cod_fact, int pk_documento) {
        String FIND_ALL = "SELECT * FROM tb_venda WHERE cod_fact = '" + cod_fact + "' AND fk_documento = " + pk_documento;
        ResultSet result = conexao.executeQuery(FIND_ALL);
        System.out.println("Query" + FIND_ALL);

        TbVenda venda = null;
        try {
            if (result.next()) {
                System.out.println(result.getString("cod_fact"));
                venda = new TbVenda();
                getVendaResultSet(venda, result);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return venda;
    }
    
    

    /**
     * Código da venda gravada com este número (a mais recente, se houver
     * repetidos antigos); 0 se não existir. Para quem grava com {@link #salvar}
     * e não pode usar getLastVenda(): esse devolve a última venda de qualquer
     * posto.
     */
    public int getCodigoByCodFact(String codFact) {
        try (PreparedStatement ps = conexao.getConnectionAtiva().prepareStatement(
                "SELECT codigo FROM tb_venda WHERE cod_fact = ? ORDER BY codigo DESC LIMIT 1")) {
            ps.setString(1, codFact);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public TbVenda findByCodFactAndDoc(String cod_fact, int pk_documento) {

        String FIND_ALL = "SELECT * FROM tb_venda WHERE cod_fact = '" + cod_fact + "' AND fk_documento = " + pk_documento;
        ResultSet result = conexao.executeQuery(FIND_ALL);
        System.out.println("Query" + FIND_ALL);
        TbVenda venda = null;
        try {

            if (result.next()) {
                venda = new TbVenda();
                venda.setCodigo(result.getInt("codigo"));
                venda.setDataVenda(result.getDate("dataVenda"));
                venda.setTotalVenda(result.getBigDecimal("total_venda"));
                venda.setPerformance(result.getString("performance"));
                venda.setCredito(result.getString("credito"));
                venda.setValorEntregue(result.getBigDecimal("valor_entregue"));
                venda.setTroco(result.getBigDecimal("troco"));
                venda.setHora(result.getTime("hora"));
                venda.setNomeCliente(result.getString("nome_cliente"));
                venda.setStatusEliminado(result.getString("status_eliminado"));
                venda.setDescontoTotal(result.getBigDecimal("desconto_total"));
                venda.setTotalIva(result.getBigDecimal("total_iva"));
                venda.setTotalGeral(result.getBigDecimal("total_geral"));
                venda.setCodFact(result.getString("cod_fact"));
                venda.setAssinatura(result.getString("assinatura"));
                venda.setHashCod(result.getString("hash_cod"));
                venda.setObs(result.getString("obs"));
                venda.setRefCodFact(result.getString("ref_cod_fact"));
                venda.setTotalPorExtenso(result.getString("total_por_extenso"));
                venda.setStatusRecibo(result.getBoolean("status_recibo"));
                venda.setDescontoComercial(result.getBigDecimal("desconto_comercial"));
                venda.setDescontoFinanceiro(result.getBigDecimal("desconto_financeiro"));
                venda.setTotalIncidencia(result.getBigDecimal("total_incidencia"));
                venda.setLocalCarga(result.getString("local_carga"));
                venda.setLocalDescarga(result.getString("local_descarga"));
                venda.setIdBanco(new TbBanco(result.getInt("idBanco")));
                venda.setCodigoUsuario(new TbUsuario(result.getInt("codigo_usuario")));
                venda.setCodigoCliente(new TbCliente(result.getInt("codigo_cliente")));
                venda.setIdArmazemFK(new TbArmazem(result.getInt("idArmazemFK")));
                venda.setFkDocumento(new Documento(result.getInt("fk_documento")));
                venda.setFkAnoEconomico(new AnoEconomico(result.getInt("fk_ano_economico")));
                venda.setFkCambio(new Cambio(result.getInt("fk_cambio")));
                venda.setDataVencimento(result.getDate("dataVencimento"));
                venda.setClienteNif(result.getString("cliente_nif"));
                venda.setTotalIncidenciaIsento(result.getBigDecimal("total_incidencia_isento"));
                venda.setRefDataFact(result.getDate("ref_data_fact"));
                venda.setCont(result.getInt("cont"));
                venda.setNomeConsumidorFinal(result.getString("nome_consumidor_final"));
                venda.setReferencia(result.getString("referencia"));
                venda.setMatricula(result.getString("matricula"));
                venda.setModelo(result.getString("modelo"));
                venda.setNumChassi(result.getString("num_chassi"));
                venda.setNumMotor(result.getString("num_motor"));
                venda.setKilometro(result.getString("kilometro"));
                venda.setNomeMotorista(result.getString("nome_motorista"));
                venda.setMarcaCarro(result.getString("marca_carro"));
                venda.setCorCarro(result.getString("cor_carro"));
                venda.setNDocMotorista(result.getString("n_doc_motorista"));
                venda.setTotalRetencao(result.getBigDecimal("total_retencao"));
                venda.setGorjeta(result.getBigDecimal("gorjeta"));
                venda.setRequestID(result.getString("requestID"));
                venda.setEstado(result.getString("estado"));
                venda.setSubmissionUUID(result.getString("submissionUUID"));
                venda.setDataRegisto(lerDataRegisto(result));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return venda;

    }

    public TbVenda getVendaByCodFactFT(String cod_fact) {
        String FIND_ALL = "SELECT * FROM tb_venda WHERE cod_fact = '" + cod_fact + "'";
        ResultSet result = conexao.executeQuery(FIND_ALL);

        TbVenda venda = null;
        try {
            if (result.next()) {
                System.out.println(result.getString("cod_fact"));
                venda = new TbVenda();
                getVendaResultSet(venda, result);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return venda;
    }

    public static boolean actualizar_hash_new(List<TbVenda> list, BDConexao conexao) {

        for (int i = 0; i < list.size(); i++) {
            TbVenda venda = list.get(i);

            BigDecimal totalGross = MetodosUtil.getGrossTotal(venda.getTbItemVendaList());
            System.out.println("InvoiceNo: " + venda.getCodFact());
            String hash = MetodosUtil.criptografia_hash(venda, totalGross.doubleValue(), conexao);

            String sql = "UPDATE tb_venda set hash_cod = '" + hash + "' WHERE codigo = " + venda.getCodigo();

            conexao.executeUpdate(sql);

        }

        return true;
    }

    public static boolean actualizar_hash(List<TbVenda> list, VendaDao vendaDao, BDConexao conexao) {

//        for ( int i = 0; i < list.size(); i++ )
//        {
//            TbVenda venda = list.get( i );
//
//            double totalGross = MetodosUtil.getGrossTotal( venda.getTbItemVendaList() );
//            System.out.println( "InvoiceNo: " + venda.getCodFact() );
//            String hash = MetodosUtil.criptografia_hash( venda, totalGross, conexao );
//
//            String sql = "UPDATE tb_venda set hash_cod = '" + hash + "' WHERE codigo = " + venda.getCodigo();
//
//            conexao.executeUpdate( sql );
//
//        }
//
//        return true;
        jProgressBar1.setMaximum(list.size());
        jProgressBar1.setValue(0);

        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                boolean efectuado = true;

                for (int i = 0, j = 1; i < list.size(); i++) {
                    try {
//                        Thread.sleep( 50 );
                        Thread.sleep(100);
                        TbVenda venda = list.get(i);
                        BigDecimal totalGross = MetodosUtil.getGrossTotal(venda.getTbItemVendaList());
                        System.out.println("InvoiceNo: " + venda.getCodFact());
                        String hash = MetodosUtil.criptografia_hash(venda, totalGross.doubleValue(), conexao);

                        String sql = "UPDATE tb_venda set hash_cod = '" + hash + "' WHERE codigo = " + venda.getCodigo();
                        conexao.executeUpdate(sql);
                        jProgressBar1.setValue(j++);

                    } catch (InterruptedException ex) {
                        Logger.getLogger(VendasController.class.getName()).log(Level.SEVERE, null, ex);
                    }

                }
                if (efectuado) {

                    try {
                        FicheiroSAFTVisao.txtStatus.setText("A escrever no ficheiro, aguarde!...");
                        FicheiroSAFTVisao.gerarFcheiroSAFT();
                        this.finalize();
                    } catch (Throwable ex) {
                        Logger.getLogger(VendasController.class.getName()).log(Level.SEVERE, null, ex);
                    }

                }

            }
        });

        t.start();

        return true;

    }

    public TbVenda getVendas(int codigo) {
//        String FIND__BY_CODIGO = "SELECT cod_fact as cod_fact, v.*  FROM tb_venda v WHERE cod_fact = '" + cod_factura + "'";
//        String FIND__BY_CODIGO = "SELECT * FROM tb_venda WHERE cod_fact = '" + cod_factura + "'";
        String FIND_BY_CODIGO = "SELECT v.codigo FROM tb_venda v WHERE codigo = " + codigo;

        ResultSet result = conexao.executeQuery(FIND_BY_CODIGO);
        TbVenda venda = null;
        try {

            if (result.next()) {
                venda = new TbVenda();
                venda.setCodigo(result.getInt("codigo"));
                venda.setDataVenda(result.getDate("dataVenda"));
                venda.setTotalVenda(result.getBigDecimal("total_venda"));
                venda.setPerformance(result.getString("performance"));
                venda.setCredito(result.getString("credito"));
                venda.setValorEntregue(result.getBigDecimal("valor_entregue"));
                venda.setTroco(result.getBigDecimal("troco"));
                venda.setHora(result.getTime("hora"));
                venda.setNomeCliente(result.getString("nome_cliente"));
                venda.setStatusEliminado(result.getString("status_eliminado"));
                venda.setDescontoTotal(result.getBigDecimal("desconto_total"));
                venda.setTotalIva(result.getBigDecimal("total_iva"));
                venda.setTotalGeral(result.getBigDecimal("total_geral"));
                venda.setCodFact(result.getString("cod_fact"));
                venda.setAssinatura(result.getString("assinatura"));
                venda.setHashCod(result.getString("hash_cod"));
                venda.setObs(result.getString("obs"));
                venda.setRefCodFact(result.getString("ref_cod_fact"));
                venda.setTotalPorExtenso(result.getString("total_por_extenso"));
                venda.setStatusRecibo(result.getBoolean("status_recibo"));
                venda.setDescontoComercial(result.getBigDecimal("desconto_comercial"));
                venda.setDescontoFinanceiro(result.getBigDecimal("desconto_financeiro"));
                venda.setTotalIncidencia(result.getBigDecimal("total_incidencia"));
                venda.setLocalCarga(result.getString("local_carga"));
                venda.setLocalDescarga(result.getString("local_descarga"));
//                venda.setIdBanco( new TbBanco( result.getInt( "idBanco" ) ) );
                venda.setCodigoUsuario(new TbUsuario(result.getInt("codigo_usuario")));
                venda.setCodigoCliente(new TbCliente(result.getInt("codigo_cliente")));
                venda.setIdArmazemFK(new TbArmazem(result.getInt("idArmazemFK")));
                venda.setFkDocumento(new Documento(result.getInt("fk_documento")));
                venda.setFkAnoEconomico(new AnoEconomico(result.getInt("fk_ano_economico")));
                venda.setFkCambio(new Cambio(result.getInt("fk_cambio")));
                venda.setDataVencimento(result.getDate("dataVencimento"));
                venda.setClienteNif(result.getString("cliente_nif"));
                venda.setTotalIncidenciaIsento(result.getBigDecimal("total_incidencia_isento"));
                venda.setRefDataFact(result.getDate("ref_data_fact"));
//                venda.setCont( result.getInt( "cont" ) );
                venda.setNomeConsumidorFinal(result.getString("nome_consumidor_final"));
                venda.setReferencia(result.getString("referencia"));
                venda.setMatricula(result.getString("matricula"));
                venda.setModelo(result.getString("modelo"));
                venda.setNumChassi(result.getString("num_chassi"));
                venda.setNumMotor(result.getString("num_motor"));
                venda.setKilometro(result.getString("kilometro"));
                venda.setNomeMotorista(result.getString("nome_motorista"));
                venda.setMarcaCarro(result.getString("marca_carro"));
                venda.setCorCarro(result.getString("cor_carro"));
                venda.setNDocMotorista(result.getString("n_doc_motorista"));
                venda.setTotalRetencao(result.getBigDecimal("total_retencao"));
                venda.setGorjeta(result.getBigDecimal("gorjeta"));
                venda.setRequestID(result.getString("requestID"));
                venda.setEstado(result.getString("estado"));
                venda.setSubmissionUUID(result.getString("submissionUUID"));
                venda.setDataRegisto(lerDataRegisto(result));
//                venda.setAreaVenda( result.getString( "area_venda" ) );

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return venda;

    }

    public int getUltimaContagemByIdDocumentoAndAnoEconomico(int pk_documento, int pk_ano_economico, BDConexao conexao) {
        try {
            Integer codVenda = getLastCodigoVenda(pk_documento, pk_ano_economico, conexao);
            System.out.println("LastCodVenda: " + codVenda);
            String codFact = MetodosUtil.getCodFact(codVenda, conexao);
            System.out.println("LastCodFact: " + codFact);

            if (codFact != null) {
                String cod = codFact.split("/")[1];
                //System.out.println( "Codigo Ordem Documento: " + cod );
                return Integer.parseInt(cod);
            } else {
                return 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Codigo Ordem Documento: " + 0);
        }

        return 0;

    }

    public Integer getLastCodigoVenda(int pk_documento, int pk_ano_economico, BDConexao conexao) {
        System.err.println("PK_DOCUMENTO: " + pk_documento);
        System.err.println("PK_ANO_ECONOMICO: " + pk_ano_economico);
        String query = "SELECT MAX(codigo) AS last_id FROM tb_venda WHERE fk_documento = " + pk_documento + " AND fk_ano_economico = " + pk_ano_economico;

        System.out.println(query);
        ResultSet resultSet = conexao.executeQuery(query);

        try {
            if (resultSet.next()) {
                Integer last_id = resultSet.getInt("last_id");
                return last_id;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            Logger.getLogger(VendaDao.class.getName()).log(Level.SEVERE, null, ex);
        }

        return 0;

    }

    public List<TbCliente> listarAllClientesLavandariaEntregas() {
        String FIND_ALL = "select c.codigo , c.nome, c.telefone  "
                + "from tb_item_venda i "
                + "inner join tb_venda v on v.codigo = i.codigo_venda  "
                + "inner join tb_cliente c on c.codigo  = v.codigo_cliente  "
                + "where i.status_entrega = 'false' "
                + "and v.fk_documento  in(1, 2) "
                + "group by c.nome "
                + "order by c.nome asc ";
        ResultSet result = conexao.executeQuery(FIND_ALL);
        List<TbCliente> lista_clientes = new ArrayList<>();
        TbCliente cliente;
        try {
            while (result.next()) {
                int codigo = result.getInt("codigo");
                String nome = result.getString("nome");
                String telefone = result.getString("telefone");

                cliente = new TbCliente();
                cliente.setCodigo(codigo);
                cliente.setNome(nome);
                cliente.setTelefone(telefone);

                lista_clientes.add(cliente);

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista_clientes;
    }

    public List<RelatorioRecolhaLavandaria> relatorioRecolhaLavandariaByIdCliente(int idCliente) {
        String query = "select   "
                + "	v.cod_fact as codFact , "
                + "	date(v.dataVenda) as dataVenda , "
                + "	( "
                + "         getNumeroPecasLavandaria(false, v.cod_fact) "
                + "	) as pecas_por_entregar, "
                + "	( "
                + "         getNumeroPecasLavandaria(true, v.cod_fact) "
                + "	) as pecas_entregas "
                + "from tb_venda v  "
                + "inner join tb_cliente c on c.codigo  = v.codigo_cliente "
                + "where  v.fk_documento  in(1, 2)"
                + "and  v.codigo_cliente  = " + idCliente;
        //+ "  having pecas_por_entregar > 0";
        ResultSet result = conexao.executeQuery(query);
        List<RelatorioRecolhaLavandaria> lista = new ArrayList<>();
        RelatorioRecolhaLavandaria rrl;
        try {
            while (result.next()) {
                String codFact = result.getString("codFact");
                Date data = result.getDate("dataVenda");
                int pecasPorEntregar = result.getInt("pecas_por_entregar");
                int pecasEntregas = result.getInt("pecas_entregas");
                rrl = new RelatorioRecolhaLavandaria();
                rrl.setCodFact(codFact);
                rrl.setData(data);
                rrl.setPecasPorEntregar(pecasPorEntregar);
                rrl.setPecasEntregue(pecasEntregas);

                lista.add(rrl);

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public List<PecasEntregues> relatorioPecasEntreguesByCodFact(String refCodFact) {
        String query = "select "
                + "	p.codigo  as codigo, "
                + "	p.designacao as designacao ,"
                + "	v.cod_fact as doc, "
                + "	u.nome as nome_usuario "
                + "from tb_item_venda i "
                + "inner join tb_venda v on v.codigo = i.codigo_venda "
                + "inner join tb_produto p on p.codigo = i.codigo_produto "
                + "inner join tb_usuario u on u.codigo = v.codigo_usuario "
                + "where i.status_entrega = 0 "
                + "and v.ref_cod_fact  = '" + refCodFact + "'";
        //+ "  having pecas_por_entregar > 0";

        System.out.println(query);
        ResultSet result = conexao.executeQuery(query);
        List<PecasEntregues> lista = new ArrayList<>();
        PecasEntregues pe;
        try {
            while (result.next()) {
                int codServico = result.getInt("codigo");
                String designacao = result.getString("designacao");
                String codFact = result.getString("doc");
                String usuario = result.getString("nome_usuario");

                pe = new PecasEntregues();
                pe.setCodServico(codServico);
                pe.setDesignacao(designacao);
                pe.setDoc(codFact);
                pe.setUsuario(usuario);

                lista.add(pe);

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public List<PecasPorEntregar> relatorioPorEntregarByCodFact(String codFact) {
        String query = " select "
                + "	 p.codigo  as codigo, "
                + "	 p.designacao as designacao , "
                + "	 i.obs as obs "
                + " from tb_item_venda i "
                + " inner join tb_venda v on v.codigo = i.codigo_venda "
                + " inner join tb_produto p on p.codigo = i.codigo_produto "
                + " inner join tb_usuario u on u.codigo = v.codigo_usuario "
                + " where i.status_entrega = 0 "
                + " and v.cod_fact  = '" + codFact + "'";
        //+ "  having pecas_por_entregar > 0";
        ResultSet result = conexao.executeQuery(query);
        List<PecasPorEntregar> lista = new ArrayList<>();
        PecasPorEntregar pe;
        try {
            while (result.next()) {
                int codServico = result.getInt("codigo");
                String designacao = result.getString("designacao");
                String obs = result.getString("obs");

                pe = new PecasPorEntregar();
                pe.setCodServico(codServico);
                pe.setDesignacao(designacao);
                pe.setObs(obs);

                lista.add(pe);

                //BONIFICADOS
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public List<TbUsuario> listarUsuario(Date data) {
        String FIND_ALL = "select u.codigo as codigo, u.nome as nome "
                + "from tb_venda v "
                + "inner join tb_usuario u on u.codigo = v.codigo_usuario "
                + "where date(v.dataVenda) =  '" + MetodosUtil.getDataBanco(data) + "' "
                + "and v.status_eliminado = 'false' "
                + "and v.fk_documento = 1 "
                + "GROUP by u.codigo ";
        System.out.println(FIND_ALL);
        ResultSet result = conexao.executeQuery(FIND_ALL);
        List<TbUsuario> listaUsuario = new ArrayList<>();
        try {
            while (result.next()) {
                int codigo = result.getInt("codigo");
                String nome = result.getString("nome");

                TbUsuario usuario = new TbUsuario();
                usuario.setCodigo(codigo);
                usuario.setNome(nome);

                listaUsuario.add(usuario);

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return listaUsuario;
    }

    public class RelatorioRecolhaLavandaria {

        String codFact;
        Date data;
        int pecasEntregue;
        int pecasPorEntregar;

        public RelatorioRecolhaLavandaria() {
        }

        public String getCodFact() {
            return codFact;
        }

        public void setCodFact(String codFact) {
            this.codFact = codFact;
        }

        public Date getData() {
            return data;
        }

        public void setData(Date data) {
            this.data = data;
        }

        public int getPecasEntregue() {
            return pecasEntregue;
        }

        public void setPecasEntregue(int pecasEntregue) {
            this.pecasEntregue = pecasEntregue;
        }

        public int getPecasPorEntregar() {
            return pecasPorEntregar;
        }

        public void setPecasPorEntregar(int pecasPorEntregar) {
            this.pecasPorEntregar = pecasPorEntregar;
        }

    }

    public class PecasEntregues {

        int codServico;
        String designacao;
        String doc;
        String usuario;

        public PecasEntregues() {
        }

        public int getCodServico() {
            return codServico;
        }

        public void setCodServico(int codServico) {
            this.codServico = codServico;
        }

        public String getDesignacao() {
            return designacao;
        }

        public void setDesignacao(String designacao) {
            this.designacao = designacao;
        }

        public String getDoc() {
            return doc;
        }

        public void setDoc(String doc) {
            this.doc = doc;
        }

        public String getUsuario() {
            return usuario;
        }

        public void setUsuario(String usuario) {
            this.usuario = usuario;
        }

    }

    public class PecasPorEntregar {

        int codServico;
        String designacao;
        String obs;

        public PecasPorEntregar() {
        }

        public int getCodServico() {
            return codServico;
        }

        public void setCodServico(int codServico) {
            this.codServico = codServico;
        }

        public String getDesignacao() {
            return designacao;
        }

        public void setDesignacao(String designacao) {
            this.designacao = designacao;
        }

        public String getObs() {
            return obs;
        }

        public void setObs(String obs) {
            this.obs = obs;
        }

    }

    public TbVenda findByCodFactReemprensao(String codFact) {
        TbVenda venda = null;

        String sql = "SELECT * FROM tb_venda WHERE cod_fact = ?";

        BDConexao conexao = BDConexao.getInstancia();

        try (PreparedStatement ps = conexao.getConnectionAtiva().prepareStatement(sql)) {

            ps.setString(1, codFact);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    venda = new TbVenda();

                    // Mapeamento básico
                    venda.setCodigo(rs.getInt("codigo"));
                    venda.setCodFact(rs.getString("cod_fact"));
                    venda.setDataVenda(rs.getTimestamp("dataVenda")); // usa Timestamp se a coluna tiver data/hora
                    venda.setTotalVenda(rs.getBigDecimal("total_venda"));
                    venda.setTotalGeral(rs.getBigDecimal("total_geral"));
                    venda.setTotalIva(rs.getBigDecimal("total_iva"));
                    venda.setValorEntregue(rs.getBigDecimal("valor_entregue"));
                    venda.setTroco(rs.getBigDecimal("troco"));
                    venda.setCredito(rs.getString("credito"));
                    venda.setStatusEliminado(rs.getString("status_eliminado"));
                    venda.setDescontoTotal(rs.getBigDecimal("desconto_total"));
                    venda.setObs(rs.getString("obs"));
                    venda.setNomeCliente(rs.getString("nome_cliente"));
                    venda.setAssinatura(rs.getString("assinatura"));
                    venda.setHashCod(rs.getString("hash_cod"));
                    venda.setRefCodFact(rs.getString("ref_cod_fact"));
                    venda.setClienteNif(rs.getString("cliente_nif"));
                    venda.setReferencia(rs.getString("referencia"));
                    venda.setTotalPorExtenso(rs.getString("total_por_extenso"));
                    venda.setMatricula(rs.getString("matricula"));
                    venda.setModelo(rs.getString("modelo"));
                    venda.setNomeMotorista(rs.getString("nome_motorista"));
                    venda.setMarcaCarro(rs.getString("marca_carro"));
                    venda.setCorCarro(rs.getString("cor_carro"));
                    venda.setNDocMotorista(rs.getString("n_doc_motorista"));
                    venda.setGorjeta(rs.getBigDecimal("gorjeta"));
                    venda.setTotalRetencao(rs.getBigDecimal("total_retencao"));
                    venda.setRequestID(rs.getString("requestID"));
                    venda.setEstado(rs.getString("estado"));
                    venda.setSubmissionUUID(rs.getString("submissionUUID"));
                    venda.setDataRegisto(lerDataRegisto(rs));
                    // Adiciona mais campos conforme tua entidade TbVenda
                }
            }

        } catch (SQLException e) {
            System.err.println("[ERRO] Falha ao buscar venda por código de factura: " + e.getMessage());
            e.printStackTrace();
        }

        return venda;
    }

//    public TbVenda findByCodFactReemprensao( String codFact )
//    {
//        TbVenda venda = null;
//        String sql = "SELECT * FROM tb_venda WHERE cod_fact = ?"; // ajuste conforme o nome real da tabela
//
//        BDConexao bd = BDConexao.getInstancia(); // cria a conexão
//
//        try ( Connection conn = bd.getConnection1(); PreparedStatement ps = conn.prepareStatement( sql ) )
//        {
//
//            ps.setString( 1, codFact ); // define o parâmetro
//
//            try ( ResultSet rs = ps.executeQuery() )
//            {
//                if ( rs.next() )
//                {
//                    venda = new TbVenda();
//
//                    // Mapeando os campos do ResultSet para o objeto TbVenda
//                    venda.setCodigo( rs.getInt( "codigo" ) ); // exemplo
//                    venda.setCodFact( rs.getString( "cod_fact" ) );
//                    venda.setDataVenda( rs.getDate( "dataVenda" ) );
//                    venda.setTotalVenda( rs.getBigDecimal( "total_venda" ) );
//                    // mapeie todos os outros campos que existirem
//                }
//            }
//
//        }
//        catch ( SQLException e )
//        {
//            e.printStackTrace(); // ou use logging
//        }
//
//        return venda;
//    }
//   public List<TbVenda> getAllFRVendaByBetweenDataAndArmazemAndDocumento(
//        Date data_inicio, Date data_fim, int codigo_usuario) {
//
//    List<TbVenda> vendas = new ArrayList<>();
//    String sql = "SELECT * FROM tb_venda "
//               + "WHERE DATE(dataVenda) BETWEEN ? AND ? "
//               + "AND status_eliminado = false "
//               + "AND credito = false "
//               + "AND codigo_usuario = ?"; // novo filtro
//
//    BDConexao bd = BDConexao.getInstancia();
//
//    try (Connection conn = bd.getConnection1();
//         PreparedStatement ps = conn.prepareStatement(sql)) {
//
//        // Definindo os parâmetros do PreparedStatement
//        ps.setDate(1, new java.sql.Date(data_inicio.getTime()));
//        ps.setDate(2, new java.sql.Date(data_fim.getTime()));
//        ps.setInt(3, codigo_usuario);
//
//        try (ResultSet result = ps.executeQuery()) {
//            while (result.next()) {
//                TbVenda venda = new TbVenda();
//
//                // Mapear todos os campos necessários da tabela para a entidade
//                venda.setCodigo(result.getInt("codigo"));
//                venda.setCodFact(result.getString("cod_fact"));
//                venda.setDataVenda(result.getDate("dataVenda"));
//                venda.setHora(result.getTime("hora"));
//
    ////                venda.setHora(result.getDate("hora"));
//                venda.setTotalVenda(result.getBigDecimal("total_venda"));
//                venda.setIdArmazemFK( new TbArmazem( result.getInt( "idArmazemFK" ) ) );
//                venda.setFkDocumento( new Documento( result.getInt( "fk_documento" ) ) );
//                venda.setCodigoUsuario( new TbUsuario( result.getInt( "codigo_usuario" ) ) );
//                venda.setCodigoCliente(new TbCliente( result.getInt( "codigo_cliente" ) ) );
//                // adicione outros campos conforme necessário
//
//                vendas.add(venda);
//            }
//        }
//
//    } catch (SQLException e) {
//        e.printStackTrace(); // ou use logger apropriado
//    }
//
//    return vendas;
//}
    public List<TbVenda> getAllFRVendaByBetweenDataAndArmazemAndDocumentos(
            BDConexao conexao, Date dataInicio, Date dataFim, int codigoUsuario) {

        List<TbVenda> vendas = new ArrayList<>();

        String sql = "SELECT v.*, c.nome AS nome_cliente "
                + "FROM tb_venda v "
                + "JOIN tb_cliente c ON v.codigo_cliente = c.codigo "
                + "WHERE DATE(v.dataVenda) BETWEEN ? AND ? "
                + "AND v.status_eliminado = 'false' "
                + "AND v.credito = false "
                + "AND v.fk_documento = 1 "
                + "AND v.codigo_usuario = ? "
                + "ORDER BY v.codigo ASC";

        try (PreparedStatement ps = conexao.getConnectionAtiva().prepareStatement(sql)) {

            ps.setDate(1, new java.sql.Date(dataInicio.getTime()));
            ps.setDate(2, new java.sql.Date(dataFim.getTime()));
            ps.setInt(3, codigoUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TbVenda venda = new TbVenda();

                    // Campos principais
                    venda.setCodigo(rs.getInt("codigo"));
                    venda.setCodFact(rs.getString("cod_fact"));
                    venda.setDataVenda(rs.getTimestamp("dataVenda")); // usa Timestamp (mantém data/hora)
                    venda.setHora(rs.getTime("hora"));
                    venda.setTotalVenda(rs.getBigDecimal("total_venda"));
                    venda.setTotalGeral(rs.getBigDecimal("total_geral"));
                    venda.setTotalIva(rs.getBigDecimal("total_iva"));
                    venda.setCredito(rs.getString("credito"));
                    venda.setStatusEliminado(rs.getString("status_eliminado"));

                    // Armazém, documento e usuário
                    venda.setIdArmazemFK(new TbArmazem(rs.getInt("idArmazemFK")));
                    venda.setFkDocumento(new Documento(rs.getInt("fk_documento")));
                    venda.setCodigoUsuario(new TbUsuario(rs.getInt("codigo_usuario")));

                    // Cliente (ID e nome)
                    TbCliente cliente = new TbCliente(rs.getInt("codigo_cliente"));
                    cliente.setNome(rs.getString("nome_cliente"));
                    venda.setCodigoCliente(cliente);

                    vendas.add(venda);
                }
            }

        } catch (SQLException e) {
            System.err.println("[ERRO] Falha ao buscar vendas por período e armazém: " + e.getMessage());
            e.printStackTrace();
        }

        return vendas;
    }

//    public List<TbVenda> getAllFRVendaByBetweenDataAndArmazemAndDocumentos(
//            Date data_inicio, Date data_fim, int codigo_usuario )
//    {
//
//        List<TbVenda> vendas = new ArrayList<>();
//
//        String sql = "SELECT v.*, c.nome AS nome_cliente "
//                + "FROM tb_venda v "
//                + "JOIN tb_cliente c ON v.codigo_cliente = c.codigo "
//                + "WHERE DATE(v.dataVenda) BETWEEN ? AND ? "
//                + "AND v.status_eliminado = 'false' "
//                + "AND v.credito = false "
//                + "AND v.fk_documento = 1 "
//                + "AND v.codigo_usuario = ? ORDER BY codigo ASC";
//
//        BDConexao bd = BDConexao.getInstancia();
//
//        try ( Connection conn = bd.getConnection1(); PreparedStatement ps = conn.prepareStatement( sql ) )
//        {
//
//            // Definindo os parâmetros do PreparedStatement
//            ps.setDate( 1, new java.sql.Date( data_inicio.getTime() ) );
//            ps.setDate( 2, new java.sql.Date( data_fim.getTime() ) );
//            ps.setInt( 3, codigo_usuario );
    ////        ps.setInt(4, pk_documento);
//
//            try ( ResultSet result = ps.executeQuery() )
//            {
//                while ( result.next() )
//                {
//                    TbVenda venda = new TbVenda();
//
//                    // Mapear todos os campos da tabela tb_venda
//                    venda.setCodigo( result.getInt( "codigo" ) );
//                    venda.setCodFact( result.getString( "cod_fact" ) );
//                    venda.setDataVenda( result.getDate( "dataVenda" ) );
//                    venda.setHora( result.getTime( "hora" ) );
//                    venda.setTotalVenda( result.getBigDecimal( "total_venda" ) );
//                    venda.setIdArmazemFK( new TbArmazem( result.getInt( "idArmazemFK" ) ) );
//                    venda.setFkDocumento( new Documento( result.getInt( "fk_documento" ) ) );
//                    venda.setCodigoUsuario( new TbUsuario( result.getInt( "codigo_usuario" ) ) );
//                    // Cliente com ID e nome
//                    TbCliente cliente = new TbCliente( result.getInt( "codigo_cliente" ) );
//                    cliente.setNome( result.getString( "nome_cliente" ) );
//                    venda.setCodigoCliente( cliente );
//
//                    vendas.add( venda );
//                }
//            }
//
//        }
//        catch ( SQLException e )
//        {
//            e.printStackTrace(); // ou usa logger apropriado
//        }
//
//        return vendas;
//    }
//    public String gerarCodDoc( int fkDocumento, int fkAnoEconomico, int fkSerie ) throws SQLException
//    {
//        int proximo = getProximoNumeroDocumento( fkDocumento, fkAnoEconomico );
//
//        String sql
//                = "SELECT d.abreviacao, s.designacao "
//                + "FROM series s "
//                + "JOIN documento d ON d.pk_documento = s.fk_documento "
//                + "WHERE s.id = " + fkSerie;
//        ResultSet rs = conexao.executeQuery( sql );
//
//        if ( !rs.next() )
//        {
//            throw new RuntimeException( "Série inválida" );
//        }
//
//        String tipo = rs.getString( "abreviacao" );   // FR
//        String serie = rs.getString( "designacao" );  // 7825S960N
//
//        return tipo + " " + serie + "/" + proximo;
//    }
     public String gerarCodFact(int fkSerie) throws SQLException {
        String sqlSerie
                = "SELECT d.abreviacao, s.designacao "
                + "FROM series s "
                + "JOIN documento d ON d.pk_documento = s.fk_documento "
                + "WHERE s.id = ?";

        PreparedStatement psSerie = conexao.prepareStatement(sqlSerie);
        psSerie.setInt(1, fkSerie);
        ResultSet rsSerie = psSerie.executeQuery();

        if (!rsSerie.next()) {
            throw new RuntimeException(
                    "Série inválida. ID recebido: " + fkSerie
            );
        }

//        if (!rsSerie.next()) {
//            throw new RuntimeException("Série inválida");
//        }
        String tipo = rsSerie.getString("abreviacao");   // FR
        String serie = rsSerie.getString("designacao");  // FR7826S1200N

        // Documentos enviados à AGT (FT, FR, NC, RC...): só não contam os
        // inválidos, para se poder repetir o número de um inválido. Os sem
        // estado (FT a crédito da Recolha, janelas antigas) contam: antes
        // (só 'P'/'V') esses números eram usados de novo.
        // Factura proforma (PP): não vai à AGT e nunca tem estado. Conta todas as da série.
        boolean semEstadoAGT = "PP".equalsIgnoreCase(tipo == null ? "" : tipo.trim());
        String sqlUltimo
                = "SELECT MAX(CAST(SUBSTRING_INDEX(cod_fact, '/', -1) AS UNSIGNED)) AS ultimo "
                + "FROM tb_venda "
                + "WHERE " + (semEstadoAGT ? "" : "UPPER(TRIM(COALESCE(estado,''))) <> 'I' AND ") + "REPLACE(cod_fact,' ','') LIKE ?";

        PreparedStatement psUltimo = conexao.prepareStatement(sqlUltimo);
        psUltimo.setString(1, "%" + serie + "/%");

        ResultSet rsUltimo = psUltimo.executeQuery();

        int proximo = 1;

        if (rsUltimo.next() && rsUltimo.getObject("ultimo") != null) {
            proximo = rsUltimo.getInt("ultimo") + 1;
        }

        return tipo + " " + serie + "/" + proximo;
    }

    public String gerarCodFactR(int fkSerie) throws SQLException {
        String sqlSerie
                = "SELECT d.abreviacao, s.designacao "
                + "FROM series s "
                + "JOIN documento d ON d.pk_documento = s.fk_documento "
                + "WHERE s.id = ?";

        PreparedStatement psSerie = conexao.prepareStatement(sqlSerie);
        psSerie.setInt(1, fkSerie);
        ResultSet rsSerie = psSerie.executeQuery();

        if (!rsSerie.next()) {
            throw new RuntimeException("Série inválida");
        }

        String tipo = rsSerie.getString("abreviacao");   // FR
        String serie = rsSerie.getString("designacao");  // FR7826S1200N

        String sqlUltimo
                = "SELECT MAX(CAST(SUBSTRING_INDEX(cod_fact, '/', -1) AS UNSIGNED)) AS ultimo "
                + "FROM tb_venda "
                + "WHERE REPLACE(cod_fact,' ','') LIKE ?";

        PreparedStatement psUltimo = conexao.prepareStatement(sqlUltimo);
        psUltimo.setString(1, "%" + serie + "/%");

        ResultSet rsUltimo = psUltimo.executeQuery();

        int proximo = 1;

        if (rsUltimo.next() && rsUltimo.getObject("ultimo") != null) {
            proximo = rsUltimo.getInt("ultimo") + 1;
        }

        return tipo + " " + serie + "/" + proximo;
    }
//    public String gerarCodFact(int fkSerie) throws SQLException {
//        String sqlSerie
//                = "SELECT d.abreviacao, s.designacao "
//                + "FROM series s "
//                + "JOIN documento d ON d.pk_documento = s.fk_documento "
//                + "WHERE s.id = ?";
//
//        PreparedStatement psSerie = conexao.prepareStatement(sqlSerie);
//        psSerie.setInt(1, fkSerie);
//        ResultSet rsSerie = psSerie.executeQuery();
//
//        if (!rsSerie.next()) {
//            throw new RuntimeException("Série inválida");
//        }
//
//        String tipo = rsSerie.getString("abreviacao");   // FR
//        String serie = rsSerie.getString("designacao");  // FR7826S1200N
//
//        String sqlUltimo
//                = "SELECT MAX(CAST(SUBSTRING_INDEX(cod_fact, '/', -1) AS UNSIGNED)) AS ultimo "
//                + "FROM tb_venda "
//                + "WHERE REPLACE(cod_fact,' ','') LIKE ?";
//
//        PreparedStatement psUltimo = conexao.prepareStatement(sqlUltimo);
//        psUltimo.setString(1, "%" + serie + "/%");
//
//        ResultSet rsUltimo = psUltimo.executeQuery();
//
//        int proximo = 1;
//
//        if (rsUltimo.next() && rsUltimo.getObject("ultimo") != null) {
//            proximo = rsUltimo.getInt("ultimo") + 1;
//        }
//
//        return tipo + " " + serie + "/" + proximo;
//    }
    
    

    public static void main(String[] args) {
        BDConexao conexao = BDConexao.getInstancia();
        VendasController v = new VendasController(conexao);

        try {
            System.out.println("" + v.gerarCodFact(1));
        } catch (Exception e) {
        }

    }
    
    public Integer salvar1(Object object, Connection conecction) {

        TbVenda venda = (TbVenda) object;

        String sql = "INSERT INTO tb_venda ("
                + "dataVenda, total_venda, performance, credito, valor_entregue, troco, hora, nome_cliente, status_eliminado, desconto_total, "
                + "total_iva, total_geral, cod_fact, assinatura, hash_cod, obs, ref_cod_fact, total_por_extenso, desconto_comercial, desconto_financeiro, "
                + "total_incidencia, local_carga, local_descarga, codigo_usuario, codigo_cliente, idArmazemFK, fk_documento, fk_ano_economico, fk_cambio, dataVencimento, "
                + "cliente_nif, total_incidencia_isento, ref_data_fact, nome_consumidor_final, referencia, matricula, modelo, num_chassi, num_motor, kilometro, "
                + "nome_motorista, marca_carro, cor_carro, n_doc_motorista, gorjeta, requestID, estado, submissionUUID"
                + ") VALUES ("
                + "?,?,?,?,?,?,?,?,?,?"
                + ",?,?,?,?,?,?,?,?,?,?"
                + ",?,?,?,?,?,?,?,?,?,?"
                + ",?,?,?,?,?,?,?,?,?,?"
                + ",?,?,?,?,?, ?, ?, ?"
                + ")";

        try (PreparedStatement ps = conecction.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            int i = 1;
            util.fe.EmissaoFE.libertarNumero(conecction, venda.getCodFact());

            // Primeiro Bloco
            ps.setTimestamp(i++, new java.sql.Timestamp(venda.getDataVenda().getTime()));
            ps.setBigDecimal(i++, venda.getTotalVenda());
            ps.setString(i++, venda.getPerformance());
            ps.setString(i++, venda.getCredito());
            ps.setBigDecimal(i++, venda.getValorEntregue());
            ps.setBigDecimal(i++, venda.getTroco());
            ps.setString(i++, MetodosUtil.getHoraBanco(venda.getHora()));
            ps.setString(i++, venda.getNomeCliente());
            ps.setString(i++, venda.getStatusEliminado());
            ps.setBigDecimal(i++, venda.getDescontoTotal());

            // Segundo Bloco
            ps.setBigDecimal(i++, venda.getTotalIva());
            ps.setBigDecimal(i++, venda.getTotalGeral());
            ps.setString(i++, venda.getCodFact());
            ps.setString(i++, venda.getAssinatura());
            ps.setString(i++, venda.getHashCod());
            ps.setString(i++, venda.getObs());
            ps.setString(i++, venda.getRefCodFact());
            ps.setString(i++, venda.getTotalPorExtenso());
            ps.setBigDecimal(i++, venda.getDescontoComercial());
            ps.setBigDecimal(i++, venda.getDescontoFinanceiro());

            // Terceiro Bloco
            ps.setBigDecimal(i++, venda.getTotalIncidencia());
            ps.setString(i++, venda.getLocalCarga());
            ps.setString(i++, venda.getLocalDescarga());
            ps.setInt(i++, venda.getCodigoUsuario().getCodigo());
            ps.setInt(i++, venda.getCodigoCliente().getCodigo());
            ps.setInt(i++, venda.getIdArmazemFK().getCodigo());
            ps.setInt(i++, venda.getFkDocumento().getPkDocumento());
            ps.setInt(i++, venda.getFkAnoEconomico().getPkAnoEconomico());
            ps.setInt(i++, venda.getFkCambio().getPkCambio());
            ps.setDate(i++, venda.getDataVencimento() != null ? new java.sql.Date(venda.getDataVencimento().getTime()) : null);

            // Quarto Bloco
            ps.setString(i++, venda.getClienteNif());
            ps.setBigDecimal(i++, venda.getTotalIncidenciaIsento());
            ps.setTimestamp(i++, venda.getRefDataFact() != null ? new java.sql.Timestamp(venda.getRefDataFact().getTime()) : null);
            ps.setString(i++, venda.getNomeConsumidorFinal());
            ps.setString(i++, venda.getReferencia());
            ps.setString(i++, venda.getMatricula());
            ps.setString(i++, venda.getModelo());
            ps.setString(i++, venda.getNumChassi());
            ps.setString(i++, venda.getNumMotor());
            ps.setString(i++, venda.getKilometro());

            // Quinto Bloco
            ps.setString(i++, venda.getNomeMotorista());
            ps.setString(i++, venda.getMarcaCarro());
            ps.setString(i++, venda.getCorCarro());
            ps.setString(i++, venda.getNDocMotorista());
            ps.setBigDecimal(i++, venda.getGorjeta());
            ps.setString(i++, venda.getRequestID());
            ps.setString(i++, venda.getEstado());
            ps.setString(i++, venda.getSubmissionUUID());

            ps.executeUpdate();
            System.out.println("##Entrou sim em salvar1()");
//            new Exception("TRACE").printStackTrace();

            System.out.println("HashCode Venda: " + System.identityHashCode(venda));
            System.out.println("CodFact: " + venda.getCodFact());
            // Recuperar ID gerado
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int generatedId = rs.getInt(1);
                    venda.setCodigo(generatedId); // opcional
                    return generatedId;
                } else {
                    throw new SQLException("Falha ao obter o ID gerado para a venda.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public boolean actualizarEstadoFE(TbVenda venda, Connection connection) {

        String sql = "UPDATE tb_venda "
                + "SET requestID = ?, "
                + "    estado = ?, "
                + "    submissionUUID = ? "
                + "WHERE codigo = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            int i = 1;

            ps.setString(i++, venda.getRequestID());
            ps.setString(i++, venda.getEstado());
            ps.setString(i++, venda.getSubmissionUUID());
            ps.setInt(i++, venda.getCodigo());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
        // =====================================================================
// VendasController - SUBSTITUI o findCodigosVendasFE anterior
// (imports necessários: java.sql.*, java.util.ArrayList, java.util.Date, java.util.List)
// =====================================================================
/**
 * @param estado "P", "V", "I" ou null (todas). "P" inclui também estado NULL
 *        e as facturas por comunicar à AGT (contingência, sem requestID).
 * @param inicio data/hora inicial (inclusiva) ou null para não filtrar
 * @param fimExclusivo data/hora final (EXCLUSIVA) ou null para não filtrar
 */
public List<Integer> findCodigosVendasFE(Connection connection, String estado,
        Date inicio, Date fimExclusivo) {

    List<Integer> codigos = new ArrayList<>();

    // Entram as já submetidas (requestID real) E as facturas FE emitidas em
    // contingência (estado P sem requestID, ou requestID = cod_fact), que o
    // ciclo em segundo plano (ComunicacaoPendentesFE) ainda vai comunicar.
    // As proformas (requestID = cod_fact, fora de FT/FR/NC/RC) ficam de fora.
    StringBuilder sql = new StringBuilder(
            "SELECT codigo FROM tb_venda "
            + "WHERE ((requestID IS NOT NULL AND requestID <> '' "
            + "AND (cod_fact IS NULL OR requestID <> cod_fact)) "
            + "OR (" + FILTRO_DOCS_FE + ")) ");

    if ("P".equals(estado)) {
        sql.append("AND (estado = 'P' OR estado IS NULL) ");
    } else if (estado != null) {
        sql.append("AND estado = ? ");
    }
    if (inicio != null) {
        sql.append("AND dataVenda >= ? ");
    }
    if (fimExclusivo != null) {
        sql.append("AND dataVenda < ? ");
    }
    sql.append("ORDER BY codigo DESC");

    try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {

        ps.setMaxRows(500); // limite de segurança

        int i = 1;
        if (estado != null && !"P".equals(estado)) {
            ps.setString(i++, estado);
        }
        if (inicio != null) {
            ps.setTimestamp(i++, new java.sql.Timestamp(inicio.getTime()));
        }
        if (fimExclusivo != null) {
            ps.setTimestamp(i++, new java.sql.Timestamp(fimExclusivo.getTime()));
        }

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                codigos.add(rs.getInt("codigo"));
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }
    return codigos;
}

/**
 * Facturas (FT), Facturas Recibo (FR), Notas de Crédito (NC) e Recibos (RC)
 * do período, comunicados ou NÃO à AGT (ao contrário do findCodigosVendasFE,
 * não exige requestID). Ficam de fora as proformas (têm requestID = cod_fact
 * mas nunca vão à AGT). As anuladas ENTRAM: foram emitidas e a NC que as
 * anula referencia-as, por isso têm de existir na AGT.
 * Ordem cronológica (codigo ASC): o documento de origem vai antes da NC/RC.
 * Só leitura: não altera nada na BD.
 *
 * @param inicio data/hora inicial (inclusiva)
 * @param fimExclusivo data/hora final (EXCLUSIVA)
 */
public List<Integer> findCodigosVendasParaComunicarAGT(Connection connection,
        Date inicio, Date fimExclusivo) {

    List<Integer> codigos = new ArrayList<>();
    String sql = "SELECT codigo FROM tb_venda "
            + "WHERE fk_documento IN (" + DVML.DOC_FACTURA_RECIBO_FR + ", " + DVML.DOC_FACTURA_FT
            + ", " + DVML.DOC_NOTA_CREDITO_NC + ", " + DVML.DOC_RECIBO_RC + ") "
            + "AND cod_fact IS NOT NULL AND cod_fact <> '' "
            + "AND dataVenda >= ? AND dataVenda < ? "
            + "ORDER BY codigo ASC";

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        ps.setTimestamp(1, new java.sql.Timestamp(inicio.getTime()));
        ps.setTimestamp(2, new java.sql.Timestamp(fimExclusivo.getTime()));
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                codigos.add(rs.getInt("codigo"));
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return codigos;
}

// =====================================================================
// MODO CONTINGÊNCIA: facturas emitidas sem ligação à AGT
// estado = 'P' e sem requestID (a AGT nunca as recebeu).
// requestID = cod_fact é o marcador usado nas proformas / gravações locais.
// =====================================================================
private static final String FILTRO_DOCS_FE = "fk_documento IN (" + DVML.DOC_FACTURA_RECIBO_FR + ", "
        + DVML.DOC_FACTURA_FT + ", " + DVML.DOC_NOTA_CREDITO_NC + ", " + DVML.DOC_RECIBO_RC + ") "
        + "AND cod_fact IS NOT NULL AND cod_fact <> '' ";

private static final String FILTRO_POR_COMUNICAR = FILTRO_DOCS_FE
        + "AND (estado = 'P' OR estado IS NULL) "
        + "AND (requestID IS NULL OR requestID = '' OR requestID = cod_fact) ";

private static final String FILTRO_AGUARDA_AGT = FILTRO_DOCS_FE
        + "AND (estado = 'P' OR estado IS NULL) "
        + "AND requestID IS NOT NULL AND requestID <> '' AND requestID <> cod_fact ";

/** Códigos das vendas por comunicar à AGT, por ordem cronológica. */
public List<Integer> findCodigosVendasPorComunicarAGT(Connection connection) {
    return listarCodigos(connection, "SELECT codigo FROM tb_venda WHERE " + FILTRO_POR_COMUNICAR
            + "ORDER BY codigo ASC");
}

/** Códigos das vendas já submetidas que aguardam validação (P com requestID). */
public List<Integer> findCodigosVendasAguardandoAGT(Connection connection) {
    return listarCodigos(connection, "SELECT codigo FROM tb_venda WHERE " + FILTRO_AGUARDA_AGT
            + "ORDER BY codigo ASC");
}

public int contarPorComunicarAGT(Connection connection) {
    String sql = "SELECT COUNT(*) FROM tb_venda WHERE " + FILTRO_POR_COMUNICAR;
    try (PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
        return rs.next() ? rs.getInt(1) : 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return 0;
    }
}

private List<Integer> listarCodigos(Connection connection, String sql) {
    List<Integer> codigos = new ArrayList<>();
    try (PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            codigos.add(rs.getInt(1));
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return codigos;
}

/**
 * Documentos pagos por um recibo (para o paymentReceipt da AGT), a partir
 * da amortizacao_divida gravada pelo EmissaoRecibos (ref_cod_fact = nº do
 * recibo, fk_venda = factura paga, valor_pago = valor liquidado).
 * Só leitura.
 */
public List<util.fe.dto.SourceDocumentDTO> findDocumentosPagosPorRecibo(Connection connection,
        String codFactRecibo) {

    List<util.fe.dto.SourceDocumentDTO> fontes = new ArrayList<>();
    String sql = "SELECT v.cod_fact, v.dataVenda, a.valor_pago "
            + "FROM amortizacao_divida a INNER JOIN tb_venda v ON v.codigo = a.fk_venda "
            + "WHERE a.ref_cod_fact = ? ORDER BY a.pk_amortizacao_divida";

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        ps.setString(1, codFactRecibo);
        try (ResultSet rs = ps.executeQuery()) {
            int linha = 1;
            while (rs.next()) {
                util.fe.dto.SourceDocumentDTO sd = new util.fe.dto.SourceDocumentDTO();
                sd.setLineNo(linha++);
                sd.setOriginatingON(rs.getString("cod_fact"));
                java.sql.Timestamp data = rs.getTimestamp("dataVenda");
                sd.setDocumentDate(data == null ? null : util.fe.DataUtil.converterNormal(data));
                java.math.BigDecimal valor = rs.getBigDecimal("valor_pago");
                sd.setCreditAmount(valor == null ? java.math.BigDecimal.ZERO : valor);
                fontes.add(sd);
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return fontes;
}

/**
 * Histórico de facturação de um cliente: facturas, facturas recibo, recibos e
 * notas de crédito no intervalo [inicio, fimExclusivo).
 *
 * @param nif NIF exacto, ou null/vazio para não filtrar
 * @param nome parte do nome do cliente (venda ou ficha), ou null/vazio
 */
public List<util.fe.dto.DocumentoHistoricoDTO> findHistoricoCliente(Connection connection, String nif,
        String nome, Date inicio, Date fimExclusivo) {

    List<util.fe.dto.DocumentoHistoricoDTO> lista = new ArrayList<>();
    boolean porNif = nif != null && !nif.trim().isEmpty();
    boolean porNome = nome != null && !nome.trim().isEmpty();

    String sql = "SELECT v.codigo, v.cod_fact, v.fk_documento, v.dataVenda, v.hora, v.total_geral, "
            + "v.nome_cliente, v.cliente_nif, v.estado, v.requestID, c.morada "
            + "FROM tb_venda v LEFT JOIN tb_cliente c ON v.codigo_cliente = c.codigo "
            + "WHERE v.fk_documento IN (1, 2, 5, 6, 15) "
            + (porNif ? "AND v.cliente_nif = ? " : "")
            + (porNome ? "AND (v.nome_cliente LIKE ? OR c.nome LIKE ?) " : "")
            + "AND v.dataVenda >= ? AND v.dataVenda < ? "
            + "AND (v.estado IS NULL OR v.estado <> 'I') " // os inválidos não fazem parte
            + "ORDER BY v.dataVenda, v.codigo";

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
        int i = 1;
        if (porNif) {
            ps.setString(i++, nif.trim());
        }
        if (porNome) {
            String like = "%" + nome.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
            ps.setString(i++, like);
            ps.setString(i++, like);
        }
        ps.setTimestamp(i++, new java.sql.Timestamp(inicio.getTime()));
        ps.setTimestamp(i++, new java.sql.Timestamp(fimExclusivo.getTime()));

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String tipo = util.fe.dto.DocumentoHistoricoDTO.tipoPorDocumentoLocal(rs.getInt("fk_documento"));
                if (tipo == null) {
                    continue;
                }
                // dataVenda pode vir sem hora: completa com a coluna "hora"
                java.util.Calendar data = java.util.Calendar.getInstance();
                data.setTime(rs.getTimestamp("dataVenda"));
                java.sql.Time hora = rs.getTime("hora");
                if (hora != null && data.get(java.util.Calendar.HOUR_OF_DAY) == 0
                        && data.get(java.util.Calendar.MINUTE) == 0
                        && data.get(java.util.Calendar.SECOND) == 0) {
                    java.util.Calendar h = java.util.Calendar.getInstance();
                    h.setTime(hora);
                    data.set(java.util.Calendar.HOUR_OF_DAY, h.get(java.util.Calendar.HOUR_OF_DAY));
                    data.set(java.util.Calendar.MINUTE, h.get(java.util.Calendar.MINUTE));
                    data.set(java.util.Calendar.SECOND, h.get(java.util.Calendar.SECOND));
                }

                util.fe.dto.DocumentoHistoricoDTO d = new util.fe.dto.DocumentoHistoricoDTO(
                        rs.getInt("codigo"), rs.getString("cod_fact"), tipo, data.getTime(),
                        rs.getBigDecimal("total_geral"));
                d.setNomeCliente(rs.getString("nome_cliente"));
                d.setMoradaCliente(rs.getString("morada"));
                d.setNifCliente(rs.getString("cliente_nif"));
                d.setEstado(util.fe.dto.DocumentoHistoricoDTO.textoEstadoLocal(
                        rs.getString("estado"), rs.getString("requestID")));
                lista.add(d);
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return lista;
}

/**
 * NIF do cliente de cada nº de documento (cod_fact) encontrado na BD local.
 * Se "codigos" / "estados" não forem null, preenche-os com o código da venda e
 * com o texto do estado local (null = inválido).
 */
public Map<String, String> findClienteNifPorCodFact(Connection connection, Collection<String> codFacts,
        Map<String, Integer> codigos, Map<String, String> estados) {

    Map<String, String> nifs = new HashMap<>();
    List<String> lista = new ArrayList<>(codFacts);
    final int LOTE = 500; // evita IN (...) demasiado grande

    for (int inicio = 0; inicio < lista.size(); inicio += LOTE) {
        List<String> parte = lista.subList(inicio, Math.min(inicio + LOTE, lista.size()));

        StringBuilder sql = new StringBuilder(
                "SELECT codigo, cod_fact, cliente_nif, estado, requestID FROM tb_venda WHERE cod_fact IN (");
        for (int i = 0; i < parte.size(); i++) {
            sql.append(i == 0 ? "?" : ", ?");
        }
        sql.append(")");

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < parte.size(); i++) {
                ps.setString(i + 1, parte.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    nifs.put(rs.getString("cod_fact"), rs.getString("cliente_nif"));
                    if (codigos != null) {
                        codigos.put(rs.getString("cod_fact"), rs.getInt("codigo"));
                    }
                    if (estados != null) {
                        estados.put(rs.getString("cod_fact"), util.fe.dto.DocumentoHistoricoDTO.textoEstadoLocal(
                                rs.getString("estado"), rs.getString("requestID")));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    return nifs;
}

 /**
     * Para cada nº de factura (cod_fact) dado, devolve o código da venda local
     * que o tem. Os números que não existem na BD não aparecem no mapa.
     */
    public Map<String, Integer> findCodigosPorCodFact(Connection connection, Collection<String> codFacts) {
        return findCodigosPorCodFact(connection, codFacts, null);
    }

    /**
     * Igual ao anterior; se "estados" não for null, preenche-o com o estado
     * (P/V/I, pode ser null) de cada nº de factura encontrado.
     */
    public Map<String, Integer> findCodigosPorCodFact(Connection connection, Collection<String> codFacts,
            Map<String, String> estados) {

        Map<String, Integer> encontrados = new HashMap<>();
        List<String> lista = new ArrayList<>(codFacts);
        final int LOTE = 500; // evita IN (...) demasiado grande

        for (int inicio = 0; inicio < lista.size(); inicio += LOTE) {
            List<String> parte = lista.subList(inicio, Math.min(inicio + LOTE, lista.size()));

            StringBuilder sql = new StringBuilder("SELECT codigo, cod_fact, estado FROM tb_venda WHERE cod_fact IN (");
            for (int i = 0; i < parte.size(); i++) {
                sql.append(i == 0 ? "?" : ", ?");
            }
            sql.append(")");

            try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
                for (int i = 0; i < parte.size(); i++) {
                    ps.setString(i + 1, parte.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        encontrados.put(rs.getString("cod_fact"), rs.getInt("codigo"));
                        if (estados != null) {
                            estados.put(rs.getString("cod_fact"), rs.getString("estado"));
                        }
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return encontrados;
    }

    /**
     * Nome do cliente de cada nº de documento (cod_fact) encontrado na BD local:
     * nome gravado na venda, senão o do consumidor final, senão o da ficha do
     * cliente. Só leitura.
     */
    public Map<String, String> findNomesClientePorCodFact(Connection connection, Collection<String> codFacts) {

        Map<String, String> nomes = new HashMap<>();
        List<String> lista = new ArrayList<>(codFacts);
        final int LOTE = 500; // evita IN (...) demasiado grande

        for (int inicio = 0; inicio < lista.size(); inicio += LOTE) {
            List<String> parte = lista.subList(inicio, Math.min(inicio + LOTE, lista.size()));

            StringBuilder sql = new StringBuilder(
                    "SELECT v.cod_fact, COALESCE(NULLIF(TRIM(v.nome_cliente), ''), "
                    + "NULLIF(TRIM(v.nome_consumidor_final), ''), c.nome) AS nome "
                    + "FROM tb_venda v LEFT JOIN tb_cliente c ON v.codigo_cliente = c.codigo "
                    + "WHERE v.cod_fact IN (");
            for (int i = 0; i < parte.size(); i++) {
                sql.append(i == 0 ? "?" : ", ?");
            }
            sql.append(")");

            try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
                for (int i = 0; i < parte.size(); i++) {
                    ps.setString(i + 1, parte.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        nomes.put(rs.getString("cod_fact"), rs.getString("nome"));
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return nomes;
    }

    public boolean updateFieldsFE(String submissionUUID, String requesID, String estado, int codigo) {

        // Antes: "SET a = 'x' AND requestID = 'y' AND estado = 'z'" -> o MySQL gravava
        // 0/1 em submissionUUID e não mudava requestID nem estado. Separadores = vírgulas.
        String sql = "UPDATE tb_venda SET submissionUUID = ?, requestID = ?, estado = ? WHERE codigo = ?";
        try (PreparedStatement ps = conexao.getConnectionAtiva().prepareStatement(sql)) {
            ps.setString(1, submissionUUID);
            ps.setString(2, requesID);
            ps.setString(3, estado);
            ps.setInt(4, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public void actualiarStatusConsulta(String codFact){
        String query = "UPDATE tb_venda SET status_convertido_consulta = true WHERE cod_fact = '" +codFact + "'";
        conexao.executeUpdate(query);
    }

}
