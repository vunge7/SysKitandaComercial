package comercial.relatorios;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Leitura dos documentos para o ecrã Vendas por Intervalo de Datas
 * ({@link VendasGeraisVisao}). Só lê: nunca escreve na base de dados.
 * <p>
 * Regras do comercial:
 * <ul>
 * <li>o total de FR, FT e NC é a soma das linhas (o mesmo valor que o ecrã
 * antigo gravava em total_venda antes de listar);</li>
 * <li>os recibos ligam-se às FT por amortizacao_divida (fk_venda = FT,
 * ref_cod_fact = recibo); nos registos antigos, pelo ref_cod_fact do recibo;</li>
 * <li>a nota de crédito aponta o documento em ref_cod_fact e marca-o com
 * status_eliminado = 'true'. Se o valor da NC for menor do que o do documento,
 * ele fica rectificado (continua a contar pela diferença), não anulado;</li>
 * <li>o recibo não é venda: é o pagamento de uma FT já contada;</li>
 * <li>lucro = valor das linhas sem IVA (já com desconto) − preço de compra
 * (o da linha, tb_item_venda.fk_preco) × quantidade; na NC é negativo.</li>
 * </ul>
 */
public final class VendasGeraisDados {

    public static final int DOC_FR = 1, DOC_FT = 2, DOC_PP = 3, DOC_NC = 5, DOC_RC = 6;
    /** Documentos que o ecrã mostra, pela ordem dos botões. */
    static final int[] TIPOS = {DOC_FR, DOC_FT, DOC_RC, DOC_NC, DOC_PP};

    /** Cor/grupo da situação. */
    static final int NEUTRO = 0, PAGO = 1, POR_PAGAR = 2, PARCIAL = 3, ANULADO = 4;

    /** Diferenças de cêntimos (arredondamento das linhas) não contam como dívida. */
    private static final double TOLERANCIA = 0.05;

    /** O que se pesquisa. Com o número preenchido, as datas e os outros filtros não contam (só os armazéns). */
    public static final class Filtro {

        String numero = "";
        Date de, ate;
        Collection<Integer> tipos = new ArrayList<>();
        /** Armazéns a que o utilizador tem acesso (ou só o escolhido). */
        Collection<Integer> armazens = new ArrayList<>();
        String cliente = "";
        int codigoCliente, operador, formaPagamento;
    }

    /** Um documento da lista. */
    public static final class Doc {

        int codigo, fkDocumento, codigoCliente;
        String codFact = "", tipo = "", cliente = "", armazem = "", operador = "", origem = "", situacao = "";
        Date data, vencimento;
        double iliquido, iva, total, pago, divida;
        /** Só FR, FT e NC. */
        double lucro;
        /** Linhas sem preço de compra: contam como lucro inteiro. */
        int semCusto;
        /** Valor das notas de crédito sobre este documento (positivo). */
        double notas;
        /** Recibos acima do valor da FT. */
        double aMais;
        boolean anulado;
        /** Conta nas vendas líquidas (FR, FT e NC de vendas; não as anuladas sem nota de crédito). */
        boolean contaNasVendas;
        /** NC: tipo do documento de origem (0 = desconhecido). */
        int tipoOrigem;
        int cor;
        /** Dias de atraso de uma FT por pagar. */
        long diasVencida;

        boolean venda() {
            return fkDocumento == DOC_FR || fkDocumento == DOC_FT;
        }

        /** Factura válida: total menos o que as notas de crédito já abateram. */
        double facturado() {
            return venda() && !anulado ? arred(total - notas) : 0;
        }

        /** Dinheiro que entrou: FR a pronto e recibos. */
        double recebido() {
            return fkDocumento == DOC_FR ? facturado() : fkDocumento == DOC_RC && !anulado ? total : 0;
        }
    }

    private static final class Ligacao {

        final String codFact;
        final double valor;

        Ligacao(String codFact, double valor) {
            this.codFact = codFact;
            this.valor = valor;
        }
    }

    private VendasGeraisDados() {
    }

    // =====================================================================
    public static List<Doc> consultar(Connection cn, Filtro f) throws SQLException {
        List<Doc> docs = new ArrayList<>();
        if (f.armazens.isEmpty()) {
            return docs;
        }
        // Ligações lidas uma vez (são poucas): ref_cod_fact não tem índice e uma
        // subconsulta por documento percorria a tb_venda inteira de cada vez.
        Map<String, List<Ligacao>> notasDe = new HashMap<>();     // documento -> notas de crédito
        Map<Integer, List<Ligacao>> recibosDe = new HashMap<>();  // código da FT -> recibos
        Map<String, List<Ligacao>> facturasDe = new HashMap<>();  // recibo -> FT que paga
        lerLigacoes(cn, notasDe, recibosDe, facturasDe);

        StringBuilder sql = new StringBuilder("SELECT v.codigo, v.cod_fact, v.fk_documento, d.abreviacao, v.dataVenda, v.hora,"
                + " v.codigo_cliente, v.nome_cliente, c.nome AS cliente_nome, v.nome_consumidor_final, a.designacao AS armazem,"
                + " u.nome AS operador, v.total_iva, v.total_venda, v.ref_cod_fact, v.status_eliminado, v.dataVencimento,"
                + " o.fk_documento AS tipo_origem,"
                + " ( SELECT SUM( i.total ) FROM tb_item_venda i WHERE i.codigo_venda = v.codigo ) AS total_linhas,"
                + " ( SELECT SUM( i.total - i.total / ( 1 + IFNULL( i.valor_iva, 0 ) / 100 ) ) FROM tb_item_venda i"
                + "   WHERE i.codigo_venda = v.codigo ) AS iva_linhas,"
                + " ( SELECT SUM( i.quantidade * IFNULL( p.preco_compra, 0 ) ) FROM tb_item_venda i"
                + "   LEFT JOIN tb_preco p ON p.pk_preco = i.fk_preco WHERE i.codigo_venda = v.codigo ) AS custo,"
                + " ( SELECT COUNT( * ) FROM tb_item_venda i LEFT JOIN tb_preco p ON p.pk_preco = i.fk_preco"
                + "   WHERE i.codigo_venda = v.codigo AND i.total > 0 AND IFNULL( p.preco_compra, 0 ) <= 0 ) AS sem_custo"
                + " FROM tb_venda v"
                + " LEFT JOIN documento d ON d.pk_documento = v.fk_documento"
                + " LEFT JOIN tb_cliente c ON c.codigo = v.codigo_cliente"
                + " LEFT JOIN tb_armazem a ON a.codigo = v.idArmazemFK"
                + " LEFT JOIN tb_usuario u ON u.codigo = v.codigo_usuario"
                + " LEFT JOIN tb_venda o ON v.fk_documento = " + DOC_NC + " AND o.cod_fact = v.ref_cod_fact"
                + " WHERE v.idArmazemFK IN ( " + lista(f.armazens) + " )");
        List<Object> par = new ArrayList<>();
        String numero = f.numero == null ? "" : f.numero.trim();
        if (!numero.isEmpty()) {
            sql.append(" AND v.fk_documento IN ( 1, 2, 3, 5, 6 )");
            // o documento e os que se ligam a ele (notas de crédito e recibos)
            Set<String> ligados = ligados(cn, numero, notasDe, recibosDe, facturasDe);
            sql.append(" AND ( v.cod_fact LIKE ?");
            par.add("%" + numero + "%");
            if (!ligados.isEmpty()) {
                sql.append(" OR v.cod_fact IN ( ");
                int i = 0;
                for (String l : ligados) {
                    sql.append(i++ > 0 ? ", ?" : "?");
                    par.add(l);
                }
                sql.append(" )");
            }
            sql.append(" )");
        } else {
            sql.append(" AND v.fk_documento IN ( ").append(lista(f.tipos)).append(" )");
            if (f.de != null) {
                sql.append(" AND v.dataVenda >= ?");
                par.add(new Timestamp(inicioDia(f.de).getTime()));
            }
            if (f.ate != null) {
                Calendar c = Calendar.getInstance();
                c.setTime(inicioDia(f.ate));
                c.add(Calendar.DAY_OF_MONTH, 1);
                sql.append(" AND v.dataVenda < ?");
                par.add(new Timestamp(c.getTimeInMillis()));
            }
            String cliente = f.cliente == null ? "" : f.cliente.trim();
            if (!cliente.isEmpty()) {
                sql.append(" AND ( c.nome LIKE ? OR v.nome_cliente LIKE ? OR v.nome_consumidor_final LIKE ? OR v.cliente_nif LIKE ? )");
                for (int i = 0; i < 4; i++) {
                    par.add("%" + cliente + "%");
                }
            }
            if (f.codigoCliente > 0) {
                sql.append(" AND v.codigo_cliente = ").append(f.codigoCliente);
            }
            if (f.operador > 0) {
                sql.append(" AND v.codigo_usuario = ").append(f.operador);
            }
            if (f.formaPagamento > 0) {
                sql.append(" AND EXISTS ( SELECT 1 FROM forma_pagamento_item fpi WHERE fpi.fk_venda = v.codigo"
                        + " AND fpi.fk_forma_pagamento = ").append(f.formaPagamento).append(" )");
            }
        }
        sql.append(" ORDER BY v.dataVenda, v.codigo");
        try (PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            for (int i = 0; i < par.size(); i++) {
                ps.setObject(i + 1, par.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    docs.add(ler(rs, notasDe, recibosDe, facturasDe));
                }
            }
        }
        return docs;
    }

    private static void lerLigacoes(Connection cn, Map<String, List<Ligacao>> notasDe,
            Map<Integer, List<Ligacao>> recibosDe, Map<String, List<Ligacao>> facturasDe) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("SELECT n.cod_fact, n.ref_cod_fact,"
                + " ( SELECT SUM( i.total ) FROM tb_item_venda i WHERE i.codigo_venda = n.codigo ) FROM tb_venda n"
                + " WHERE n.fk_documento = " + DOC_NC + " AND n.ref_cod_fact <> '' ORDER BY n.codigo");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                juntar(notasDe, chave(rs.getString(2)), new Ligacao(texto(rs.getString(1)), rs.getDouble(3)));
            }
        }
        // recibos anulados não pagam nada
        Set<String> comAmortizacao = new java.util.HashSet<>();
        try (PreparedStatement ps = cn.prepareStatement("SELECT a.fk_venda, a.ref_cod_fact,"
                + " SUM( IFNULL( a.valor_pago, IFNULL( a.valor_entregue, 0 ) - IFNULL( a.troco, 0 ) ) ), f.cod_fact"
                + " FROM amortizacao_divida a JOIN tb_venda f ON f.codigo = a.fk_venda AND f.fk_documento = " + DOC_FT
                + " LEFT JOIN tb_venda r ON r.cod_fact = a.ref_cod_fact"
                + " WHERE r.codigo IS NULL OR r.status_eliminado <> 'true'"
                + " GROUP BY a.fk_venda, a.ref_cod_fact, f.cod_fact ORDER BY MIN( a.pk_amortizacao_divida )");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String recibo = texto(rs.getString(2)), ft = texto(rs.getString(4));
                juntar(recibosDe, rs.getInt(1), new Ligacao(recibo, rs.getDouble(3)));
                if (!recibo.isEmpty()) {
                    juntar(facturasDe, chave(recibo), new Ligacao(ft, rs.getDouble(3)));
                }
                comAmortizacao.add(chave(ft));
            }
        }
        // registos antigos: o recibo aponta a FT em ref_cod_fact, sem amortização
        try (PreparedStatement ps = cn.prepareStatement("SELECT f.codigo, f.cod_fact, r.cod_fact, r.valor_entregue"
                + " FROM tb_venda r JOIN tb_venda f ON f.cod_fact = r.ref_cod_fact"
                + " WHERE r.fk_documento = " + DOC_RC + " AND r.ref_cod_fact <> '' AND r.status_eliminado <> 'true'"
                + " AND f.fk_documento = " + DOC_FT + " ORDER BY r.codigo");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                if (!comAmortizacao.contains(chave(rs.getString(2)))) {
                    juntar(recibosDe, rs.getInt(1), new Ligacao(texto(rs.getString(3)), rs.getDouble(4)));
                    juntar(facturasDe, chave(rs.getString(3)), new Ligacao(texto(rs.getString(2)), rs.getDouble(4)));
                }
            }
        }
    }

    /** Documentos ligados aos que têm este número: notas de crédito, recibos, FT pagas e o documento de origem. */
    private static Set<String> ligados(Connection cn, String numero, Map<String, List<Ligacao>> notasDe,
            Map<Integer, List<Ligacao>> recibosDe, Map<String, List<Ligacao>> facturasDe) throws SQLException {
        Set<String> r = new LinkedHashSet<>();
        try (PreparedStatement ps = cn.prepareStatement("SELECT codigo, cod_fact, ref_cod_fact FROM tb_venda WHERE cod_fact LIKE ?"
                + " AND fk_documento IN ( 1, 2, 3, 5, 6 ) LIMIT 500")) {
            ps.setString(1, "%" + numero + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String cod = chave(rs.getString(2));
                    acrescentar(r, notasDe.get(cod));
                    acrescentar(r, facturasDe.get(cod));
                    acrescentar(r, recibosDe.get(rs.getInt(1)));
                    if (!texto(rs.getString(3)).isEmpty()) {
                        r.add(texto(rs.getString(3)));
                    }
                }
            }
        }
        return r;
    }

    private static Doc ler(ResultSet rs, Map<String, List<Ligacao>> notasDe, Map<Integer, List<Ligacao>> recibosDe,
            Map<String, List<Ligacao>> facturasDe) throws SQLException {
        Doc d = new Doc();
        d.codigo = rs.getInt("codigo");
        d.codFact = texto(rs.getString("cod_fact"));
        d.fkDocumento = rs.getInt("fk_documento");
        d.tipo = d.fkDocumento == DOC_RC ? "RC" : texto(rs.getString("abreviacao"));
        d.data = dataHora(rs.getTimestamp("dataVenda"), rs.getTime("hora"));
        d.vencimento = d.fkDocumento == DOC_FT ? rs.getDate("dataVencimento") : null;
        d.codigoCliente = rs.getInt("codigo_cliente");
        d.cliente = cliente(rs.getString("cliente_nome"), rs.getString("nome_cliente"), rs.getString("nome_consumidor_final"));
        d.armazem = texto(rs.getString("armazem"));
        d.operador = texto(rs.getString("operador"));
        double linhas = rs.getDouble("total_linhas");
        boolean semLinhas = rs.wasNull();
        d.total = d.venda() || d.fkDocumento == DOC_NC ? linhas : rs.getDouble("total_venda");
        d.iva = d.fkDocumento == DOC_RC ? 0 : rs.getDouble("total_iva");
        if (Math.abs(d.iva) > Math.abs(d.total) || semLinhas && d.fkDocumento != DOC_RC) {
            // IVA gravado impossível (maior do que o documento) ou nota sem linhas: vale o das linhas
            d.iva = arred(rs.getDouble("iva_linhas"));
        }
        d.iliquido = arred(d.total - d.iva);
        if (d.venda() || d.fkDocumento == DOC_NC) {
            d.lucro = arred(linhas - rs.getDouble("iva_linhas") - rs.getDouble("custo"));
            d.semCusto = rs.getInt("sem_custo");
        }
        String ref = texto(rs.getString("ref_cod_fact"));
        ref = "null".equalsIgnoreCase(ref) ? "" : ref; // há registos com a palavra null gravada
        boolean eliminado = "true".equalsIgnoreCase(texto(rs.getString("status_eliminado")));
        List<Ligacao> notas = notasDe.get(chave(d.codFact));
        d.notas = soma(notas);

        switch (d.fkDocumento) {
            case DOC_NC:
                // valor a abater: negativo na tabela, nos totais e nos relatórios
                d.total = 0 - d.total; // 0 - x: evita mostrar "-0,00"
                d.iva = 0 - d.iva;
                d.iliquido = 0 - d.iliquido;
                d.lucro = 0 - d.lucro;
                d.tipoOrigem = rs.getInt("tipo_origem");
                d.contaNasVendas = d.tipoOrigem != DOC_RC;
                d.situacao = semLinhas ? "Nota de crédito sem linhas · não abate nada"
                        : d.tipoOrigem == DOC_RC ? "Nota de crédito de um recibo" : "Nota de crédito";
                d.origem = ref.isEmpty() ? "" : "de " + ref;
                d.cor = ANULADO;
                break;
            case DOC_RC:
                List<Ligacao> facturas = facturasDe.get(chave(d.codFact));
                String pagas = facturas != null ? codigos(facturas) : ref;
                d.anulado = eliminado || notas != null;
                d.origem = pagas.isEmpty() ? "" : "paga " + pagas;
                d.situacao = d.anulado ? "Recibo anulado" + (notas == null ? "" : " · " + codigos(notas)) : "Recibo";
                d.cor = d.anulado ? ANULADO : PAGO;
                d.pago = d.anulado ? 0 : d.total;
                break;
            case DOC_PP:
                d.situacao = eliminado ? "Proforma anulada" : "Proforma (não é venda)";
                d.anulado = eliminado;
                break;
            default:
                situacaoVenda(d, eliminado, notas, recibosDe.get(d.codigo));
                d.origem = ref.equalsIgnoreCase(d.codFact) ? "" : ref;
        }
        return d;
    }

    /** FR e FT: anulado, rectificado, pago, pago em parte ou por pagar. */
    private static void situacaoVenda(Doc d, boolean eliminado, List<Ligacao> notas, List<Ligacao> recibos) {
        boolean notaCobreTudo = d.notas > 0 && d.notas >= d.total - TOLERANCIA;
        d.anulado = notaCobreTudo || eliminado && d.notas < TOLERANCIA;
        // anulado sem nota de crédito com valor: nada o abate, por isso nem entra nas vendas líquidas
        d.contaNasVendas = !(d.anulado && d.notas < TOLERANCIA);
        if (d.anulado) {
            d.situacao = "Anulado" + (notas == null ? "" : " · " + codigos(notas));
            d.cor = ANULADO;
            return;
        }
        double valor = d.facturado();
        String rectificado = d.notas >= TOLERANCIA ? " · rectificado por " + codigos(notas) : "";
        if (d.fkDocumento == DOC_FR) {
            d.pago = valor;
            d.situacao = "Pago (a pronto)" + rectificado;
            d.cor = PAGO;
            return;
        }
        double recebido = soma(recibos);
        d.pago = Math.min(valor, recebido);
        d.divida = arred(valor - d.pago);
        if (d.divida < tolerancia(valor)) {
            d.divida = 0;
            d.pago = valor;
            d.aMais = recebido - valor > tolerancia(valor) ? arred(recebido - valor) : 0;
            d.situacao = "Pago" + (recibos == null ? "" : " · " + codigos(recibos)) + rectificado;
            d.cor = PAGO;
            return;
        }
        if (d.vencimento != null) {
            d.diasVencida = Math.max(0, Math.round((inicioDia(new Date()).getTime() - inicioDia(d.vencimento).getTime()) / 86400000d));
        }
        String vencida = d.diasVencida > 0 ? " · vencida há " + d.diasVencida + (d.diasVencida == 1 ? " dia" : " dias") : "";
        if (d.pago >= TOLERANCIA) {
            d.situacao = "Pago em parte · " + codigos(recibos) + rectificado + vencida;
            d.cor = PARCIAL;
        } else {
            d.situacao = "Por pagar" + rectificado + vencida;
            d.cor = POR_PAGAR;
        }
    }

    // =====================================================================
    // TOTAIS
    // =====================================================================
    /** Totais da lista (ecrã e relatórios). */
    public static final class Totais {

        int n, nVendas, nFacturado, nRecebido, nFR, nFT, nRC, nNC, nPP, nDivida, nAnulados, nVencidas, nAMais, nSemCusto;
        /** vendas = FR + FT − NC. facturado = FR + FT válidas, já sem o que as NC abateram. */
        double vendas, facturado, recebido, fr, ft, rc, nc, pp, divida, vencido, iva, aMais, lucro;

    }

    public static Totais totais(List<Doc> docs) {
        Totais t = new Totais();
        t.n = docs.size();
        for (Doc d : docs) {
            if (d.contaNasVendas) {
                t.vendas += d.total;
                t.iva += d.iva;
                t.lucro += d.lucro;
                t.nSemCusto += d.semCusto;
                t.nVendas++;
            }
            if (d.anulado) {
                t.nAnulados++;
            }
            if (d.venda() && !d.anulado) {
                t.facturado += d.facturado();
                t.nFacturado++;
                if (d.fkDocumento == DOC_FR) {
                    t.fr += d.facturado();
                    t.nFR++;
                } else {
                    t.ft += d.facturado();
                    t.nFT++;
                }
            }
            if (d.recebido() != 0) {
                t.recebido += d.recebido();
                t.nRecebido++;
            }
            if (d.fkDocumento == DOC_RC && !d.anulado) {
                t.rc += d.total;
                t.nRC++;
            }
            if (d.fkDocumento == DOC_NC) {
                t.nc += d.total;
                t.nNC++;
            }
            if (d.fkDocumento == DOC_PP && !d.anulado) {
                t.pp += d.total;
                t.nPP++;
            }
            if (d.divida > 0) {
                t.divida += d.divida;
                t.nDivida++;
                if (d.diasVencida > 0) {
                    t.vencido += d.divida;
                    t.nVencidas++;
                }
            }
            if (d.aMais > 0) {
                t.aMais += d.aMais;
                t.nAMais++;
            }
        }
        return t;
    }

    /**
     * Movimento na conta do cliente: {débito, crédito}. FR = débito e crédito
     * (paga no acto); FT = débito; recibo e NC de FT = crédito; NC de FR = os
     * dois (o valor é devolvido, a conta não muda); NC de recibo = débito
     * (a dívida volta). Anulados sem nota de crédito não mexem na conta.
     */
    static double[] conta(Doc d) {
        double v = Math.abs(d.total);
        switch (d.fkDocumento) {
            case DOC_FR:
                return d.contaNasVendas ? new double[]{v, v} : new double[2];
            case DOC_FT:
                return d.contaNasVendas ? new double[]{v, 0} : new double[2];
            case DOC_RC:
                return d.anulado && d.notas < TOLERANCIA ? new double[2] : new double[]{0, v};
            case DOC_NC:
                return d.tipoOrigem == DOC_RC ? new double[]{v, 0} : d.tipoOrigem == DOC_FR ? new double[]{v, v} : new double[]{0, v};
            default:
                return new double[2];
        }
    }

    // =====================================================================
    static String cliente(String ficha, String noDocumento, String consumidorFinal) {
        String c = texto(ficha);
        if (c.isEmpty() || c.equalsIgnoreCase(util.DVML._CLIENTE_CONSUMIDOR_FINAL)) {
            String nd = texto(noDocumento), cf = texto(consumidorFinal);
            c = nd.isEmpty() ? c : nd;
            if (!cf.isEmpty() && !"null".equalsIgnoreCase(cf) && !cf.equalsIgnoreCase(c)) {
                c += " (" + cf + ")";
            }
        }
        return c;
    }

    /** Alguns registos têm a data sem hora: a hora está na coluna própria. */
    private static Date dataHora(Timestamp data, java.sql.Time hora) {
        if (data == null || hora == null) {
            return data;
        }
        Calendar c = Calendar.getInstance(), h = Calendar.getInstance();
        c.setTime(data);
        if (c.get(Calendar.HOUR_OF_DAY) != 0 || c.get(Calendar.MINUTE) != 0 || c.get(Calendar.SECOND) != 0) {
            return data;
        }
        h.setTime(hora);
        c.set(Calendar.HOUR_OF_DAY, h.get(Calendar.HOUR_OF_DAY));
        c.set(Calendar.MINUTE, h.get(Calendar.MINUTE));
        c.set(Calendar.SECOND, h.get(Calendar.SECOND));
        return c.getTime();
    }

    static Date inicioDia(Date d) {
        Calendar c = Calendar.getInstance();
        c.setTime(d);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    static String formatar(Date d, String padrao) {
        return d == null ? "" : new SimpleDateFormat(padrao).format(d);
    }

    /** Os valores antigos perdiam casas decimais: 1,51 em 6 milhões é arredondamento, não dívida. */
    private static double tolerancia(double valor) {
        return Math.max(TOLERANCIA, Math.min(5, valor / 1000000));
    }

    static double arred(double v) {
        return Math.round(v * 100d) / 100d;
    }

    static String texto(String s) {
        return s == null ? "" : s.trim();
    }

    private static String chave(String s) {
        return texto(s).toUpperCase();
    }

    private static double soma(List<Ligacao> l) {
        double s = 0;
        if (l != null) {
            for (Ligacao x : l) {
                s += x.valor;
            }
        }
        return arred(s);
    }

    private static String codigos(List<Ligacao> l) {
        Set<String> s = new LinkedHashSet<>();
        for (Ligacao x : l) {
            s.add(x.codFact.isEmpty() ? "pagamento sem recibo" : x.codFact);
        }
        return String.join(", ", s);
    }

    private static void acrescentar(Set<String> r, List<Ligacao> l) {
        if (l != null) {
            for (Ligacao x : l) {
                r.add(x.codFact);
            }
        }
    }

    private static <K> void juntar(Map<K, List<Ligacao>> m, K chave, Ligacao l) {
        m.computeIfAbsent(chave, k -> new ArrayList<>()).add(l);
    }

    private static String lista(Collection<Integer> c) {
        StringBuilder s = new StringBuilder();
        for (Integer i : new TreeSet<>(c)) {
            s.append(s.length() > 0 ? ", " : "").append(i);
        }
        return s.length() == 0 ? "0" : s.toString();
    }

    // =====================================================================
    // LINHAS E PAGAMENTOS (para os relatórios)
    // =====================================================================
    /** Por documento: {taxa, total com IVA} de cada taxa. */
    static Map<Integer, List<double[]>> taxas(Connection cn, List<Doc> docs, Map<Integer, String> motivos) throws SQLException {
        Map<Integer, List<double[]>> r = new HashMap<>();
        for (String ids : blocos(docs)) {
            try (PreparedStatement ps = cn.prepareStatement("SELECT codigo_venda, IFNULL( valor_iva, 0 ), SUM( total ), MAX( motivo_isensao )"
                    + " FROM tb_item_venda WHERE codigo_venda IN ( " + ids + " ) GROUP BY codigo_venda, IFNULL( valor_iva, 0 )");
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    r.computeIfAbsent(rs.getInt(1), k -> new ArrayList<>()).add(new double[]{rs.getDouble(2), rs.getDouble(3)});
                    if (rs.getDouble(2) == 0 && !texto(rs.getString(4)).isEmpty()) {
                        motivos.put(rs.getInt(1), texto(rs.getString(4)));
                    }
                }
            }
        }
        return r;
    }

    /** Por documento: forma de pagamento -> valor (já sem o troco). */
    static Map<Integer, Map<String, Double>> formas(Connection cn, List<Doc> docs) throws SQLException {
        Map<Integer, Map<String, Double>> r = new HashMap<>();
        for (String ids : blocos(docs)) {
            try (PreparedStatement ps = cn.prepareStatement("SELECT f.fk_venda, IFNULL( fp.designacao, 'Outra' ),"
                    + " SUM( CASE WHEN IFNULL( f.valor_real, 0 ) > 0 THEN f.valor_real ELSE f.valor - IFNULL( f.troco, 0 ) END )"
                    + " FROM forma_pagamento_item f LEFT JOIN forma_pagamento fp ON fp.pk_forma_pagamento = f.fk_forma_pagamento"
                    + " WHERE f.fk_venda IN ( " + ids + " ) GROUP BY f.fk_venda, fp.designacao");
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (rs.getDouble(3) != 0) {
                        r.computeIfAbsent(rs.getInt(1), k -> new LinkedHashMap<>()).put(texto(rs.getString(2)), rs.getDouble(3));
                    }
                }
            }
        }
        return r;
    }

    private static List<String> blocos(List<Doc> docs) {
        List<String> r = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        int n = 0;
        for (Doc d : docs) {
            sb.append(sb.length() > 0 ? "," : "").append(d.codigo);
            if (++n % 2000 == 0) {
                r.add(sb.toString());
                sb.setLength(0);
            }
        }
        if (sb.length() > 0) {
            r.add(sb.toString());
        }
        return r;
    }
}
