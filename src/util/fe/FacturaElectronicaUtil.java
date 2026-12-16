package util.fe;

import comercial.controller.PrecosController;
import entity.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import javax.swing.JTable;
import kitanda.util.CfMethods;
import util.*;
import util.fe.dto.*;
import util.fe.http.HttpClientUtil;
import util.fe.payloads.PayloadFactory;

/**
 * Refatorado para eliminar redundância e isolar responsabilidades.
 *
 * @author Engº Domingos Dala Vunge (Refactored)
 */
public class FacturaElectronicaUtil {

    // --- MÉTODOS PÚBLICOS (API) ---
    public static boolean criarFE(TbVenda venda, TbDadosInstituicao inst, Documento doc, TbCliente cli, JTable table, TableColumIdUtil cols) {
        List<LineDTO> lines = new ArrayList<>();
        for (int i = 0; i < table.getRowCount(); i++) {
            lines.add(mapTableLineToDTO(i, table, cols, venda));
        }
        return processarEnvioFE(venda, inst, doc, cli, lines);
    }

    public static boolean criarFE(TbVenda venda, TbDadosInstituicao inst, Documento doc, TbCliente cli, List<TbItemVenda> itens, BDConexao conexao) {
        PrecosController precosCtrl = new PrecosController(conexao);
        List<LineDTO> lines = new ArrayList<>();
        for (int i = 0; i < itens.size(); i++) {
            lines.add(mapItemVendaToDTO(i, itens.get(i), precosCtrl, venda));
        }
        return processarEnvioFE(venda, inst, doc, cli, lines);
    }

    public static boolean criarFEGenerico(TbVenda venda, TbDadosInstituicao inst, Documento doc, TbCliente cli, List<TbItemVenda> itens, BDConexao conexao) {
        PrecosController precosCtrl = new PrecosController(conexao);
        List<LineDTO> lines = new ArrayList<>();
        for (int i = 0; i < itens.size(); i++) {
            lines.add(mapItemVendaToDTOMesas(i, itens.get(i), precosCtrl, venda));
        }
        return processarEnvioFE(venda, inst, doc, cli, lines);
    }

    /**
     * Comunica à AGT um recibo (RC/RG) já emitido, com os documentos que pagou
     * (paymentReceipt). Mesmo documento que o EmissaoRecibos.criarFE monta:
     * sem IVA, total = soma dos valores pagos. Não grava nada na BD: o
     * RequestID/estado ficam só no objecto "recibo".
     */
    public static boolean criarFERecibo(TbVenda recibo, TbDadosInstituicao inst, Documento doc, TbCliente cli,
            List<SourceDocumentDTO> documentosPagos) {
        DocumentDTO docDTO = new DocumentDTO();
        docDTO.setDocumentNo(recibo.getCodFact());
        docDTO.setDocumentStatus("N");
        docDTO.setDocumentDate(DataUtil.converterNormal(recibo.getDataVenda()));
        docDTO.setDocumentType(doc.getAbreviacao());
        docDTO.setEacCode("12345");
        docDTO.setSystemEntryDate(DataUtil.converter(recibo.getDataEntradaSistema()));
        docDTO.setCustomerTaxID(cli.getNif());
        docDTO.setCustomerCountry(paisISO(cli));
        docDTO.setCompanyName(cli.getNome());
        docDTO.setSourceDocuments(documentosPagos);

        BigDecimal total = BigDecimal.ZERO;
        for (SourceDocumentDTO sd : documentosPagos) {
            total = total.add(sd.getCreditAmount());
        }
        DocumentTotalsDTO totals = new DocumentTotalsDTO();
        totals.setNetTotal(total);
        totals.setTaxPayable(BigDecimal.ZERO);
        totals.setGrossTotal(total);
        docDTO.setDocumentTotals(totals);

        return enviarParaAPI(inst.getNif(), docDTO, recibo);
    }

    // --- LÓGICA DE MAPEAMENTO (ISOLAMENTO) ---
    private static LineDTO mapTableLineToDTO(int index, JTable table, TableColumIdUtil cols, TbVenda venda) {
        String idProd = table.getValueAt(index, cols.COLUMN_PRODUTO_ID).toString();
        String desc = table.getValueAt(index, cols.getCOLUMN_DESIGNACAO()).toString();
        BigDecimal unitPrice = BigDecimal.valueOf(CfMethods.parseMoedaFormatada(table.getValueAt(index, cols.getCOLUMN_PRECO_UNITARIO()).toString()));
        BigDecimal qtd = BigDecimal.valueOf(Double.parseDouble(table.getValueAt(index, cols.getCOLUMN_QTD()).toString()));
        BigDecimal descVal = BigDecimal.valueOf(Double.parseDouble(table.getValueAt(index, cols.getCOLUMN_DESCONTO()).toString()));
        BigDecimal taxa = BigDecimal.valueOf(Double.parseDouble(table.getValueAt(index, cols.getCOLUMN_TAXA()).toString()));

        return construirLineDTO(index + 1, idProd, desc, unitPrice, qtd, descVal, taxa, venda);
    }

    private static LineDTO mapItemVendaToDTO(int index, TbItemVenda item, PrecosController ctrl, TbVenda venda) {
        TbPreco preco = (TbPreco) ctrl.findById(item.getFkPreco().getPkPreco());
        return construirLineDTO(
                index + 1,
                String.valueOf(item.getCodigoProduto().getCodigo()),
                item.getDesignacaoItem(),
                preco.getPrecoVenda(),
                BigDecimal.valueOf(item.getQuantidade()),
                BigDecimal.valueOf(item.getDesconto()),
                BigDecimal.valueOf(item.getValorIva()),
                venda
        );
    }

//    private static LineDTO construirLineDTO(int lineNo, String cod, String desc, BigDecimal price, BigDecimal qtd, BigDecimal discount, BigDecimal taxPerc, TbVenda venda) {
//        BigDecimal unitPriceBase = price.subtract(discount);
//        BigDecimal base = unitPriceBase.multiply(qtd).setScale(2, RoundingMode.CEILING);
//        BigDecimal iva = FinanceUtils.getValorIVABigDecimal(qtd, taxPerc, unitPriceBase, discount);
//
//        LineDTO line = new LineDTO();
//        line.setLineNumber(lineNo);
//        line.setProductCode(cod);
//        line.setProductDescription(desc);
//        line.setQuantity(qtd.toString());
//        line.setUnitOfMeasure("UN");
//        line.setUnitPrice(price);
//        line.setUnitPriceBase(unitPriceBase);
//
//        // Lógica de Notas de Crédito vs Débito
//        if (venda.getFkDocumento().getPkDocumento() == DVML.DOC_NOTA_CREDITO_NC) {
//            ReferenceInfoDTO ref = new ReferenceInfoDTO();
//            ref.setReferenceItemLineNo(String.valueOf(lineNo));
//            ref.setReference(venda.getRefCodFact());
//            ref.setReason(venda.getObs());
//            line.setReferenceInfoDTOs(Collections.singletonList(ref));
//            line.setDebitAmount(base);
//            line.setCreditAmount(BigDecimal.ONE);
//        } else {
//            line.setDebitAmount(BigDecimal.ONE);
//            line.setCreditAmount(base);
//        }
//
//        if (taxPerc.doubleValue() > 0) {
//            TaxDTO tax = new TaxDTO();
//            tax.setTaxType("IVA");
//            tax.setTaxCountryRegion("AO");
//            tax.setTaxCode("NOR");
//            tax.setTaxPercentage(taxPerc.toString());
//            tax.setTaxContribution(iva.doubleValue());
//            line.setTaxes(Collections.singletonList(tax));
//        }
//
//        // Atributos temporários para cálculo de totais facilitado
    ////        line.setTotalIvaTemp(iva);
////        line.setTotalBaseTemp(base);
//        return line;
//    }
    
    
      private static LineDTO construirLineDTO(int lineNo,
            String cod,
            String desc,
            BigDecimal unitPriceBase,
            BigDecimal qtd,
            BigDecimal discount,
            BigDecimal taxPerc,
            TbVenda venda) {

        /**
         * FT / FR
         *
         * unitPriceBase = 1000 unitPrice = 900; discount = 100; quantity = 2;
         * taxPercentage = 7/100
         *
         * creditAmount = 900 * 2 = 1.800; //Para calcBaseValue = 1.800; // 10
         * casas decimais taxContibution = 1.800 * 0.07 = 126; "Valor total de
         * impostos da factura “taxPayable” (4,939.252), não corresponde à soma
         * dos impostos de todas as linhas (4,939.27)."
         */
        BigDecimal unitPrice = unitPriceBase.subtract(discount);
//        BigDecimal base = unitPriceBase.multiply(qtd).setScale(2, RoundingMode.CEILING);
        BigDecimal settlementAmount = unitPriceBase.subtract(unitPrice);
        //novo teste

//        System.out.println(base);
        LineDTO line = new LineDTO();
        line.setLineNumber(lineNo);
        line.setProductCode(cod);
        line.setProductDescription(desc);
        line.setQuantity(qtd.toString());
        line.setUnitOfMeasure("UN");

        line.setUnitPrice(unitPrice);
        line.setUnitPriceBase(unitPriceBase);
        line.setSettlementAmount(settlementAmount);

        BigDecimal calcBaseValue = unitPrice.multiply(qtd).setScale(10, RoundingMode.DOWN);

//        BigDecimal taxContribuition = FinanceUtils.getValorIVABigDecimal(qtd, taxPerc, unitPriceBase, discount);
        // A AGT apura o IVA de cada linha arredondado PARA CIMA ao cêntimo (senão E22/E70)
        BigDecimal taxContribuition = calcBaseValue.multiply(taxPerc)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.CEILING);
// Lógica de Notas de Crédito vs Débito
        if (venda.getFkDocumento().getPkDocumento() == DVML.DOC_NOTA_CREDITO_NC) {
            ReferenceInfoDTO ref = new ReferenceInfoDTO();

            ref.setReferenceItemLineNo(String.valueOf(lineNo));
            ref.setReference(venda.getRefCodFact());
            ref.setReason(venda.getObs());
            line.setReferenceInfoDTOs(Collections.singletonList(ref));
            BigDecimal debitAmount = unitPrice.multiply(qtd).setScale(2, RoundingMode.DOWN);
            line.setDebitAmount(debitAmount);
            line.setCreditAmount(BigDecimal.ZERO);
        } else {
            line.setDebitAmount(BigDecimal.ZERO);
            BigDecimal creditAmount = unitPrice.multiply(qtd).setScale(2, RoundingMode.DOWN);
            line.setCreditAmount(creditAmount);
        }

        if (taxPerc.doubleValue() > 0) {
            TaxDTO tax = new TaxDTO();
            tax.setTaxType("IVA");
            tax.setTaxCountryRegion("AO");
            tax.setTaxCode("NOR");
            tax.setTaxPercentage(taxPerc.toString());
            tax.setTaxContribution(taxContribuition.doubleValue());
            line.setTaxes(Collections.singletonList(tax));
        }

        // Atributos temporários para cálculo de totais facilitado
//        line.setTotalIvaTemp(iva);
//        line.setTotalBaseTemp(base);
        return line;
    }

    // --- PROCESSAMENTO CENTRALIZADO ---
    private static boolean processarEnvioFE(TbVenda venda, TbDadosInstituicao inst, Documento documento, TbCliente cliente, List<LineDTO> lines) {
        DocumentDTO docDTO = new DocumentDTO();
        docDTO.setDocumentNo(venda.getCodFact());
        docDTO.setDocumentStatus("N");
        docDTO.setDocumentDate(DataUtil.converterNormal(venda.getDataVenda()));
        docDTO.setDocumentType(documento.getAbreviacao());
        docDTO.setEacCode("12345");
        docDTO.setSystemEntryDate(DataUtil.converter(venda.getDataEntradaSistema()));
        docDTO.setCustomerTaxID(cliente.getNif());
        docDTO.setCustomerCountry(paisISO(cliente));
        docDTO.setCompanyName(cliente.getNome());
        docDTO.setLines(lines);

        // Totais
        BigDecimal totalBase = BigDecimal.ZERO;
        BigDecimal totalIva = BigDecimal.ZERO;
        for (LineDTO l : lines) {
            // Nota: Você pode precisar adicionar esses getters no seu DTO ou calcular aqui
            // Usando a lógica que já estava no loop original:
            totalBase = totalBase.add(l.getCreditAmount().equals(BigDecimal.ZERO) ? l.getDebitAmount() : l.getCreditAmount());
            if (l.getTaxes() != null && !l.getTaxes().isEmpty()) {
                totalIva = totalIva.add(BigDecimal.valueOf(l.getTaxes().get(0).getTaxContribution()));
            }
        }

        DocumentTotalsDTO totals = new DocumentTotalsDTO();
        totals.setNetTotal(totalBase);
        totals.setTaxPayable(totalIva);
        totals.setGrossTotal(totalBase.add(totalIva));
        docDTO.setDocumentTotals(totals);

        venda.setTotalIva(totalIva);
        venda.setTotalGeral(totalBase);

        // Retenção (Simulando a lógica original baseada no objeto venda se necessário)
        // Se a retenção vier dos itens, ela deve ser somada durante o loop de construção das linhas.
        return enviarParaAPI(inst.getNif(), docDTO, venda);
    }

    private static LineDTO mapItemVendaToDTOMesas(
            int index,
            TbItemVenda item,
            PrecosController ctrl,
            TbVenda venda) {

        TbPreco preco = (TbPreco) ctrl.findById(
                item.getFkPreco().getPkPreco()
        );

        String codigo = String.valueOf(
                item.getCodigoProduto().getCodigo()
        );

        //=========================================
        // Garantir descrição para a AGT
        //=========================================
        String descricao = item.getDesignacaoItem();

        if (descricao == null || descricao.trim().isEmpty()) {

            if (item.getCodigoProduto() != null) {

                descricao = item.getCodigoProduto()
                        .getDesignacao();

            }
        }

        if (descricao == null || descricao.trim().isEmpty()) {

            descricao = "Produto sem descrição";

        }

        System.out.println(
                "Produto AGT: "
                + codigo
                + " - "
                + descricao
        );

        return construirLineDTO(
                index + 1,
                codigo,
                descricao,
                preco.getPrecoVenda(),
                BigDecimal.valueOf(item.getQuantidade()),
                BigDecimal.valueOf(item.getDesconto()),
                BigDecimal.valueOf(item.getValorIva()),
//                item.getValorIva(),
                venda
        );
    }
    
    
    
    

    // --- MODO CONTINGÊNCIA (sem internet / AGT indisponível) ---
    /** Timeouts usados na emissão de uma venda (caixa não pode ficar parada). */
    public static final int TIMEOUT_EMISSAO_CONNECT_MS = 5000;
    public static final int TIMEOUT_EMISSAO_READ_MS = 10000;

    /**
     * true se o último envio desta thread não chegou à AGT (sem internet,
     * timeout, AGT em baixo). A venda fica em estado 'P' sem requestID e é
     * comunicada mais tarde (ComunicacaoPendentesFE).
     */
    private static final ThreadLocal<Boolean> ULTIMO_ENVIO_OFFLINE
            = ThreadLocal.withInitial(() -> Boolean.FALSE);

    public static boolean isUltimoEnvioOffline() {
        return ULTIMO_ENVIO_OFFLINE.get();
    }

    /**
     * customerCountry é obrigatório na AGT (mín. 2 caracteres). Cliente sem
     * país ISO registado (ex.: Consumidor Final) segue como Angola (AO).
     */
    public static String paisISO(TbCliente cliente) {
        String iso = cliente == null ? null : cliente.getPaisISO();
        return (iso == null || iso.trim().length() < 2) ? "AO" : iso.trim();
    }

    private static boolean marcarOffline(TbVenda venda, String motivo) {
        ULTIMO_ENVIO_OFFLINE.set(Boolean.TRUE);
        venda.setRequestID(null);
        venda.setEstado(DVML.ESTADO_PENDENTE);
        System.err.println("FE em modo OFFLINE (" + venda.getCodFact() + "): " + motivo);
        return false;
    }

    private static boolean enviarParaAPI(String nif, DocumentDTO doc, TbVenda venda) {
        ULTIMO_ENVIO_OFFLINE.set(Boolean.FALSE);

        Map<String, Object> payloadMap;
        try {
            payloadMap = PayloadFactory.criarPayloadCriarDocumento(nif, Collections.singletonList(doc));
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        String uuid = (String) payloadMap.get("submissionUUID");
        venda.setSubmissionUUID(uuid);

        // Sem ligação à AGT: não espera, a venda segue em 'P' (por comunicar)
        if (!AgtConectividade.agtDisponivel()) {
            return marcarOffline(venda, "AGT inacessível");
        }

        // Na emissão usam-se timeouts curtos; o envio em lote define os seus
        boolean definiuTimeouts = false;
        if (!HttpClientUtil.temTimeoutsThread()) {
            HttpClientUtil.setTimeoutsThread(TIMEOUT_EMISSAO_CONNECT_MS, TIMEOUT_EMISSAO_READ_MS);
            definiuTimeouts = true;
        }
        try {
            String json = JsonUtil.toJson(payloadMap);
            System.out.println("JASON: " + json);
            String auth = BasicAuthUtil.gerarAuthorizationHeader(FEConfig.getUsername(), FEConfig.getPassword());

            String response;
            try {
                response = HttpClientUtil.postJson(FEConfig.getEndpointRegistrarFactura(), json, auth);
            } catch (Exception e) {
                if (AgtConectividade.isErroDeRede(e)) {
                    AgtConectividade.marcarIndisponivel();
                    return marcarOffline(venda, e.getClass().getSimpleName() + " - " + e.getMessage());
                }
                throw e;
            }
            AgtConectividade.marcarDisponivel();
            if (response == null || response.trim().isEmpty()) {
                // AGT respondeu sem conteúdo (ex.: 5xx): tratar como indisponível
                return marcarOffline(venda, "resposta vazia da AGT");
            }
            return PayloadFactory.obterEstadoFactura(nif, response, venda);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            if (definiuTimeouts) {
                HttpClientUtil.limparTimeoutsThread();
            }
        }
    }
}
