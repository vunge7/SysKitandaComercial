package util.fe.payloads;
//dev-fe

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import entity.TbVenda;
import java.util.*;
import java.util.stream.Collectors;
import javax.swing.JOptionPane;
import util.fe.BasicAuthUtil;
import util.fe.DataUtil;
import util.fe.FEConfig;
import util.fe.JsonUtil;
import util.fe.JwsGenerator;
import util.fe.SubmissionUUID;
import util.fe.dto.*;
import util.fe.http.HttpClientUtil;

public class PayloadFactory {

    private static final String SOFTWARE_KEY = "Chaves/ChavePrivada_2048_PKCS8.pem";

    // =====================================================
    // ERROS DO ÚLTIMO ENVIO (para quem chama poder reagir)
    // =====================================================
    /**
     * Descrições de erro devolvidas pela AGT no último envio/consulta.
     * Por thread: o envio automático em segundo plano não se mistura com a
     * venda que está a ser feita na caixa.
     */
    private static final ThreadLocal<List<String>> ULTIMOS_ERROS_TL
            = ThreadLocal.withInitial(ArrayList::new);

    /**
     * Envio em lote: true = não mostrar JOptionPane por cada documento
     * (os erros continuam disponíveis em getUltimosErros()). Por thread.
     */
    private static final ThreadLocal<Boolean> MODO_SILENCIOSO
            = ThreadLocal.withInitial(() -> Boolean.FALSE);

    public static void setModoSilencioso(boolean silencioso) {
        MODO_SILENCIOSO.set(silencioso);
    }

    public static boolean isModoSilencioso() {
        return MODO_SILENCIOSO.get();
    }

    /**
     * Sem a confirmação "Factura Válida" a meio do processo: quem chama mostra a
     * sua no fim (ex.: Nota de Crédito, depois de gravar). Os erros e avisos
     * continuam a aparecer. Como no SysKitandaHotel.
     */
    private static final ThreadLocal<Boolean> CONFIRMACAO_ADIADA
            = ThreadLocal.withInitial(() -> Boolean.FALSE);

    public static void setConfirmacaoAdiada(boolean adiada) {
        CONFIRMACAO_ADIADA.set(adiada);
    }

    /**
     * Sem a mensagem de documento inválido (nem a de número recusado) a meio do
     * envio: EmissaoFE decide se repete com outro número e quem chama avisa no
     * fim, com o motivo. Os erros ficam em getUltimosErros().
     */
    private static final ThreadLocal<Boolean> AVISO_INVALIDA_ADIADO
            = ThreadLocal.withInitial(() -> Boolean.FALSE);

    public static void setAvisoInvalidaAdiado(boolean adiado) {
        AVISO_INVALIDA_ADIADO.set(adiado);
    }

    /**
     * Lista para onde vão as janelas (confirmação "Factura Válida" e avisos) em vez
     * de abrirem a meio do envio; null = abrem logo. EmissaoFE mostra-as depois de
     * gravar: até lá a transacção e a numeração da série estão presas, e os outros
     * postos ficavam à espera que o operador carregasse em OK.
     */
    private static final ThreadLocal<List<Runnable>> JANELAS_ADIADAS = new ThreadLocal<>();

    public static void adiarJanelas(List<Runnable> destino) {
        JANELAS_ADIADAS.set(destino);
    }

    private static void mostrarOuAdiar(Runnable janela) {
        List<Runnable> adiadas = JANELAS_ADIADAS.get();
        if (adiadas == null) {
            janela.run();
        } else {
            adiadas.add(janela);
        }
    }

    private static void aviso(Object mensagem, String titulo, int tipo) {
        if (!MODO_SILENCIOSO.get()) {
            mostrarOuAdiar(() -> util.ui.Mensagem.showMessageDialog(null, mensagem, titulo, tipo));
        }
    }

    public static void limparUltimosErros() {
        ULTIMOS_ERROS_TL.get().clear();
        ULTIMOS_CODIGOS_TL.get().clear();
    }

    public static List<String> getUltimosErros() {
        return new ArrayList<>(ULTIMOS_ERROS_TL.get());
    }

    /** Códigos de erro (idError / errorCode) devolvidos pela AGT no último envio/consulta. */
    private static final ThreadLocal<List<String>> ULTIMOS_CODIGOS_TL
            = ThreadLocal.withInitial(ArrayList::new);

    public static List<String> getUltimosCodigosErro() {
        return new ArrayList<>(ULTIMOS_CODIGOS_TL.get());
    }

    /**
     * Regista a descrição (e o código) de um erro da AGT. Aceita os dois
     * formatos da AGT: idError/descriptionError (registarFactura) e
     * errorCode/errorDescription (documentStatusList do obterEstado).
     */
    private static void registarErro(JsonNode erro) {
        if (erro == null) {
            return;
        }
        JsonNode codigo = erro.has("idError") ? erro.get("idError") : erro.get("errorCode");
        JsonNode descricao = erro.has("descriptionError") ? erro.get("descriptionError") : erro.get("errorDescription");
        String cod = codigo == null || codigo.isNull() ? "" : codigo.asText().trim();
        if (!cod.isEmpty()) {
            ULTIMOS_CODIGOS_TL.get().add(cod.toUpperCase());
        }
        if (descricao != null && !descricao.isNull()) {
            ULTIMOS_ERROS_TL.get().add((cod.isEmpty() ? "" : cod + ": ") + descricao.asText());
        }
    }

    private static String descricaoErro(JsonNode erro) {
        JsonNode d = erro.has("descriptionError") ? erro.get("descriptionError") : erro.get("errorDescription");
        return d == null || d.isNull() ? "" : d.asText();
    }

    /**
     * E09 (FE-RNG-012): a AGT recusou o número do documento por já existir no
     * repositório ("Factura especificada no parâmetro documentNo (...) está
     * duplicado na presente lista ou já consta no repositório do sistema").
     * O E46 (enviado antes e rejeitado) NÃO é duplicado: o documento não está
     * no repositório - ver ultimoErroDocumentoRejeitadoAntes().
     */
    public static boolean ultimoErroNumeroDuplicado() {
        if (ULTIMOS_CODIGOS_TL.get().contains("E09")) {
            return true;
        }
        if (ultimoErroDocumentoRejeitadoAntes()) {
            return false;
        }
        for (String e : ULTIMOS_ERROS_TL.get()) {
            String s = e.toLowerCase();
            if (s.contains("documentno") && (s.contains("duplicad") || s.contains("consta no reposit"))) {
                return true;
            }
        }
        return false;
    }

    /**
     * E46 (FE-RNG-073): o nº do documento já foi submetido antes e REJEITADO
     * pela AGT ("... já foi submetido. Caso pretenda efetuar uma correção ...").
     * Não está no repositório e a AGT não aceita de novo o mesmo número: a
     * correcção tem de ser feita com um novo número de documento.
     */
    public static boolean ultimoErroDocumentoRejeitadoAntes() {
        if (ULTIMOS_CODIGOS_TL.get().contains("E46")) {
            return true;
        }
        for (String e : ULTIMOS_ERROS_TL.get()) {
            String s = e.toLowerCase();
            if ((s.contains("foi submetido") && s.contains("documento"))
                    || s.contains("novo número de documento") || s.contains("novo numero de documento")) {
                return true;
            }
        }
        return false;
    }

    /** A AGT recusou o número (já existe ou já foi rejeitado): só passa com outro. */
    public static boolean ultimoErroNumeroRecusado() {
        return ultimoErroNumeroDuplicado() || ultimoErroDocumentoRejeitadoAntes();
    }

    // =====================================================
    // BASE PAYLOAD
    // =====================================================
    private static Map<String, Object> criarBasePayload(String taxRegistrationNumber) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("schemaVersion", "2.0");
        payload.put("submissionUUID", SubmissionUUID.gerar());
        payload.put("taxRegistrationNumber", taxRegistrationNumber);
        payload.put("submissionTimeStamp", DataUtil.converter(new Date()));
        payload.put("softwareInfo", criarSoftwareInfo());
        return payload;
    }

    private static Map<String, Object> criarSoftwareInfo() {
        Map<String, Object> softwareInfoDetail = JwsGenerator.softwareInfoDetail();
        String jwsSoftwareSignature = JwsGenerator.gerarJws(SOFTWARE_KEY, softwareInfoDetail);

        Map<String, Object> softwareInfo = new LinkedHashMap<>();
        softwareInfo.put("softwareInfoDetail", softwareInfoDetail);
        softwareInfo.put("jwsSoftwareSignature", jwsSoftwareSignature);
        return softwareInfo;
    }

    // =====================================================
    // CRIAR SÉRIE
    // =====================================================
    public static Map<String, Object> criarPayloadCriarSerie(
            String taxRegistrationNumber,
            String establishmentNumber,
            String seriesYear,
            String documentType
    ) {

        Map<String, Object> payload = criarBasePayload(taxRegistrationNumber);

//        System.out.println( "#taxRegistrationNumber: " + taxRegistrationNumber );
//        System.out.println( "#seriesYear: " + seriesYear );
//        System.out.println( "#documentType: " + documentType );
//
        String submissionUUID = payload.get("submissionUUID").toString();
//        System.out.println( "submissionUUID" + submissionUUID );

        payload.put("seriesYear", seriesYear);
        payload.put("documentType", documentType);
        payload.put("establishmentNumber", establishmentNumber);

        Map<String, Object> signatureMap = new LinkedHashMap<>();
        signatureMap.put("taxRegistrationNumber", taxRegistrationNumber);
        signatureMap.put("submissionUUID", submissionUUID);
        signatureMap.put("seriesYear", seriesYear);
        signatureMap.put("documentType", documentType);
        signatureMap.put("establishmentNumber", establishmentNumber);
//        signatureMap.put( "seriesContingencyIndicator", "N" );

//        payload.put( "jwsSignature", JwsGenerator.gerarJws( SOFTWARE_KEY, signatureMap ) );
        payload.put("jwsSignature", JwsGenerator.gerarJws(FEConfig.getChaveClientePrivada(), signatureMap));
        payload.put("seriesContingencyIndicator", "N");
        return payload;
    }

    // =====================================================
    // LISTAR FATURAS
    // =====================================================
    public static Map<String, Object> criarPayloadListarFacturas(String taxRegistrationNumber, String queryStartDate, String queryEndDate) {
        return criarPayloadListarFacturas(taxRegistrationNumber, queryStartDate, queryEndDate, null);
    }

    /**
     * @param page página pedida (0 = primeira) ou null para não enviar o campo.
     * A AGT devolve no máximo 10 facturas por resposta.
     */
    public static Map<String, Object> criarPayloadListarFacturas(String taxRegistrationNumber, String queryStartDate, String queryEndDate, Integer page) {

        Map<String, Object> payload = criarBasePayload(taxRegistrationNumber);
        if (page != null) {
            payload.put("page", page);
        }

        Map<String, Object> signatureMap = new LinkedHashMap<>();
        signatureMap.put("taxRegistrationNumber", taxRegistrationNumber);
        signatureMap.put("queryStartDate", queryStartDate);
        signatureMap.put("queryEndDate", queryEndDate);

        payload.put("jwsSignature", JwsGenerator.gerarJws(FEConfig.getChaveClientePrivada(), signatureMap));
        payload.put("queryStartDate", queryStartDate);
        payload.put("queryEndDate", queryEndDate);
        // Facturas emitidas pelo NIF (sem este campo a AGT pode listar as RECEBIDAS)
        payload.put("tipoListagem", "EMITIDAS");

        return payload;
    }

    // =====================================================
    // CRIAR DOCUMENTOS
    // =====================================================
    public static Map<String, Object> criarPayloadCriarDocumento(String taxRegistrationNumber, List<DocumentDTO> docs) {

        Map<String, Object> payload = criarBasePayload(taxRegistrationNumber);

        payload.put("numberOfEntries", docs.size());
        payload.put("documents", montarDocumentos(taxRegistrationNumber, docs));

        // 🔐 Assinatura do payload principal
        Map<String, Object> signatureMap = new LinkedHashMap<>();
        signatureMap.put("taxRegistrationNumber", taxRegistrationNumber);
        signatureMap.put("numberOfEntries", docs.size());

        payload.put("jwsSignature", JwsGenerator.gerarJws(FEConfig.getChaveClientePrivada(), signatureMap));

        return payload;
    }

    private static List<Map<String, Object>> montarDocumentos(String taxRegistrationNumber, List<DocumentDTO> docs) {

        return docs.stream().map(dto
                -> {
            Map<String, Object> document = montarCamposBaseDocumento(taxRegistrationNumber, dto);

            String tipo = dto.getDocumentType();

            switch (tipo) {
                case "FT":
                case "FR":
                case "NC":
                    montarFatura(document, dto);
                    break;
                case "RC":
                case "RG":
                    montarRecibo(document, dto);
                    break;
                default:
                    throw new AssertionError();
            }

            return document;
        }).collect(Collectors.toList());
    }

    private static Map<String, Object> montarCamposBaseDocumento(String taxRegistrationNumber, DocumentDTO dto) {

        Map<String, Object> document = new LinkedHashMap<>();

        Map<String, Object> signaturePayload = jwsDocumentSignature(taxRegistrationNumber, dto);
        document.put("jwsDocumentSignature", JwsGenerator.gerarJws(FEConfig.getChaveClientePrivada(), signaturePayload));

        document.put("documentNo", dto.getDocumentNo());
        document.put("documentStatus", dto.getDocumentStatus());
        document.put("documentDate", dto.getDocumentDate());
        document.put("documentType", dto.getDocumentType());
        document.put("eacCode", dto.getEacCode());
        document.put("systemEntryDate", dto.getSystemEntryDate());
        document.put("customerTaxID", dto.getCustomerTaxID());
        document.put("customerCountry", dto.getCustomerCountry());
        document.put("companyName", dto.getCompanyName());

        return document;
    }

    // =====================================================
    // FATURA
    // =====================================================
    private static void montarFatura(Map<String, Object> document, DocumentDTO dto) {

        document.put("lines", dto.getLines().stream()
                .map(e -> linhaToMap(e, dto.getDocumentType()))
                .collect(Collectors.toList()));

        document.put("documentTotals", totaisToMap(dto));
        adicionarRetencoes(document, dto);
    }

    private static Map<String, Object> linhaToMap(LineDTO l, String documentType) {

        Map<String, Object> linha = new LinkedHashMap<>();
        linha.put("lineNumber", l.getLineNumber());
        linha.put("productCode", l.getProductCode());
        linha.put("productDescription", l.getProductDescription());
        linha.put("quantity", l.getQuantity());
        linha.put("unitOfMeasure", l.getUnitOfMeasure());
        linha.put("unitPrice", l.getUnitPrice());
        linha.put("unitPriceBase", l.getUnitPriceBase());
        if (documentType.endsWith("NC")) {
            linha.put("referenceInfo", l.getReferenceInfoDTOs()
                    .stream()
                    .map(PayloadFactory::referenceInfo)
                    .collect(Collectors.toList())
            );
        }
        linha.put("debitAmount", l.getDebitAmount());
        linha.put("creditAmount", l.getCreditAmount());
        linha.put("settlementAmount", l.getSettlementAmount());

        if (Objects.nonNull(l.getTaxes())) {
            linha.put("taxes", l.getTaxes().stream()
                    .map(PayloadFactory::taxToMap)
                    .collect(Collectors.toList()));
        }

        return linha;
    }

    private static Map<String, Object> referenceInfo(ReferenceInfoDTO r) {
        Map<String, Object> referenceInfo = new LinkedHashMap<>();
        referenceInfo.put("referenceItemLineNo", r.getReferenceItemLineNo());
        referenceInfo.put("reference", r.getReference());
        referenceInfo.put("reason", r.getReason());
        return referenceInfo;
    }

    private static Map<String, Object> taxToMap(TaxDTO t) {

        Map<String, Object> tax = new LinkedHashMap<>();
        tax.put("taxType", t.getTaxType());
        tax.put("taxCountryRegion", t.getTaxCountryRegion());
        tax.put("taxCode", t.getTaxCode());
        tax.put("taxPercentage", t.getTaxPercentage());
        tax.put("taxContribution", t.getTaxContribution());
        // linha isenta (ISE): a AGT exige o código de isenção
        if (t.getTaxExemptionCode() != null && !t.getTaxExemptionCode().trim().isEmpty()) {
            tax.put("taxExemptionCode", t.getTaxExemptionCode().trim());
        }
        return tax;
    }

    // =====================================================
    // RECIBO
//    // =====================================================
//    private static void montarRecibo( Map<String, Object> document, DocumentDTO dto )
//    {
//
//        List<Map<String, Object>> sourceDocs = dto.getSourceDocuments().stream()
//                .map( sd ->
//                {
//                    Map<String, Object> m = new LinkedHashMap<>();
//                    m.put( "lineNo", sd.getLineNo() );
//
//                    Map<String, Object> id = new LinkedHashMap<>();
//                    id.put( "originatingON", sd.getOriginatingON() );
//                    id.put( "documentDate", sd.getDocumentDate() );
//
//                    m.put( "sourceDocumentID", id );
//                    m.put( "creditAmount", sd.getCreditAmount() );
//                    return m;
//                } ).collect( Collectors.toList() );
//
//        Map<String, Object> paymentReceipt = new LinkedHashMap<>();
//        paymentReceipt.put( "sourceDocuments", sourceDocs );
//
//        document.put( "paymentReceipt", paymentReceipt );
//        document.put( "documentTotals", totaisToMap( dto ) );
//    }
    // =====================================================
// RECIBO
// =====================================================
    private static void montarRecibo(Map<String, Object> document, DocumentDTO dto) {
        List<Map<String, Object>> sourceDocs = new ArrayList<>();

        for (SourceDocumentDTO sd : dto.getSourceDocuments()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("lineNo", sd.getLineNo());

            Map<String, Object> id = new LinkedHashMap<>();
            id.put("originatingON", sd.getOriginatingON());
            id.put("documentDate", sd.getDocumentDate());

            m.put("sourceDocumentID", id);
            m.put("creditAmount", sd.getCreditAmount());

            sourceDocs.add(m);
        }

        Map<String, Object> paymentReceipt = new LinkedHashMap<>();
        paymentReceipt.put("sourceDocuments", sourceDocs);

        document.put("paymentReceipt", paymentReceipt);
        document.put("documentTotals", totaisToMap(dto));
    }

    private static Map<String, Object> totaisToMap(DocumentDTO dto) {

        Map<String, Object> totals = new LinkedHashMap<>();
        totals.put("taxPayable", dto.getDocumentTotals().getTaxPayable());
        totals.put("netTotal", dto.getDocumentTotals().getNetTotal());
        totals.put("grossTotal", dto.getDocumentTotals().getGrossTotal());
        return totals;
    }

    private static void adicionarRetencoes(Map<String, Object> document, DocumentDTO dto) {

        if (dto.getWithholdingTaxList() == null) {
            return;
        }

        List<Map<String, Object>> list = dto.getWithholdingTaxList().stream()
                .map(w
                        -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("withholdingTaxType", w.getWithholdingTaxType());
                    m.put("withholdingTaxDescription", w.getWithholdingTaxDescription());
                    m.put("withholdingTaxAmount", w.getWithholdingTaxAmount());
                    return m;
                }).collect(Collectors.toList());

        document.put("withholdingTaxList", list);
    }

    // =====================================================
    // ASSINATURA DOCUMENTO
    // =====================================================
    public static Map<String, Object> jwsDocumentSignature(String taxRegistrationNumber, DocumentDTO dto) {

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("documentNo", dto.getDocumentNo());
        payload.put("taxRegistrationNumber", taxRegistrationNumber);
        payload.put("documentType", dto.getDocumentType());
        payload.put("documentDate", dto.getDocumentDate());
        payload.put("customerTaxID", dto.getCustomerTaxID());
        payload.put("customerCountry", dto.getCustomerCountry());
        payload.put("companyName", dto.getCompanyName());
        payload.put("documentTotals", totaisToMap(dto));

        return payload;
    }

    public static Map<String, Object> consultaPayloadFactura(
            String taxRegistrationNumber,
            String requestID) {

        Map<String, Object> softwareInfoDetail = JwsGenerator.softwareInfoDetail();
        Map<String, Object> jsonJWSignature = JwsGenerator.jwsConsutlarFactura(taxRegistrationNumber, requestID);

        String jwsSoftwareSignature = JwsGenerator.gerarJws("Chaves/ChavePrivada_2048_PKCS8.pem", softwareInfoDetail);
        String jwsSignature = JwsGenerator.gerarJws(FEConfig.getChaveClientePrivada(), jsonJWSignature);

        // softwareInfo
        Map<String, Object> softwareInfo = new LinkedHashMap<>();
        softwareInfo.put("softwareInfoDetail", softwareInfoDetail);
        softwareInfo.put("jwsSoftwareSignature", jwsSoftwareSignature);

        // payload principal
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("schemaVersion", "2.0");
//        payload.put("schemaVersion", "1.0");
        payload.put("submissionUUID", SubmissionUUID.gerar());
        payload.put("taxRegistrationNumber", taxRegistrationNumber);
        payload.put("submissionTimeStamp", DataUtil.converter(new Date()));
        payload.put("softwareInfo", softwareInfo);
        payload.put("jwsSignature", jwsSignature);
        payload.put("requestID", requestID);

        return payload;
    }

    public static boolean obterEstadoFactura(
            String taxRegistrationNumber,
            String resposta,
            TbVenda venda
    ) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();

        // 1️⃣ Extrair requestID
//        JsonNode rootNode = mapper.readTree(resposta);
//        String requestID = rootNode.get("requestID").asText();
        JsonNode rootNode = mapper.readTree(resposta);

        JsonNode requestNode = rootNode.get("requestID");

//        if (requestNode == null || requestNode.isNull() || requestNode.asText().trim().isEmpty()) {
//            System.out.println("ERRO: requestID não encontrado na resposta da submissão.");
//            System.out.println(resposta);
//            return false;
//        }
//
//        String requestID = requestNode.asText().trim();
//        JsonNode requestNode = rootNode.get("requestID");
        if (requestNode == null || requestNode.isNull() || requestNode.asText().trim().isEmpty()) {

            System.out.println("ERRO: requestID não encontrado na resposta da submissão.");
            System.out.println(resposta);

            JsonNode erros = rootNode.get("errorList");

            if (erros != null && erros.isArray()) {
                for (JsonNode erro : erros) {

                    JsonNode idError = erro.get("idError");
                    JsonNode descricao = erro.get("descriptionError");
                    registarErro(erro);

                    System.out.println(
                            "Código erro: "
                            + (idError != null ? idError.asText() : "")
                    );

                    System.out.println(
                            "Descrição: "
                            + (descricao != null ? descricao.asText() : "")
                    );
                }
            }

            return false;
        }

        String requestID = requestNode.asText().trim();

        venda.setRequestID(requestID);

        System.out.println("RequestID recebido: " + requestID);

        // 2️⃣ Criar payload de consulta
        Map<String, Object> jsonPayload = PayloadFactory.consultaPayloadFactura(
                taxRegistrationNumber,
                requestID
        );

        String payload = JsonUtil.toJson(jsonPayload);
        System.out.println(payload);

        String basicAuth = BasicAuthUtil.gerarAuthorizationHeader(
                FEConfig.getUsername(),
                FEConfig.getPassword()
        );

        try {
            // 3️⃣ Chamada à FE
            String r = HttpClientUtil.postJson(
                    FEConfig.getEndpointObterEstado(),
                    payload,
                    basicAuth
            );

            JsonUtil.print(r);

            JsonNode estadoRoot = mapper.readTree(r);

            JsonNode documentStatusList = estadoRoot.get("documentStatusList");
            JsonNode requestErrorList = estadoRoot.get("requestErrorList");

            // =====================================================
            // 🔎 1º VERIFICAR ERROS DO PEDIDO (ANTES DO DOCUMENTO)
            // =====================================================
            if (requestErrorList != null && requestErrorList.isArray() && requestErrorList.size() > 0) {
                for (JsonNode erro : requestErrorList) {

                    if (Objects.nonNull(erro.get("idError"))) {
                        registarErro(erro);
                        String idErro = erro.get("idError").asText();
                        String descriptionError = erro.get("descriptionError").asText();
                        venda.setEstado("P");

                        if (AVISO_INVALIDA_ADIADO.get() && ultimoErroNumeroRecusado()) {
                            return false; // EmissaoFE repete com o número seguinte
                        }

                        // ✅ REGRA DE NEGÓCIO
                        if ("E94".equalsIgnoreCase(idErro)) {
                            aviso("Documeto processado no estado PENDENTE.\nAguardando a resposta da AGT.",
                                    "Mensagem", JOptionPane.INFORMATION_MESSAGE);
                            System.err.println("Documeto processado no estado PENDENTE.\nAguardando a resposta da AGT.");
                            System.out.println("E94 - Solicitação não encontrada. Considerando TRUE.");
                            //return true;
                        }

                        System.err.println("Erro da FE: " + erro.get("descriptionError").asText());
                        // Outros erros reais
                        aviso(
                                "Erro da FE: " + erro.get("descriptionError").asText(),
                                "Erro na Consulta",
                                JOptionPane.WARNING_MESSAGE
                        );
                        return true;
                    }

                }
            }

            // =====================================================
            // 🔎 2º VERIFICAR STATUS DA FACTURA
            // =====================================================
            if (documentStatusList != null && documentStatusList.isArray() && documentStatusList.size() > 0) {
                JsonNode doc = documentStatusList.get(0);
                String documentStatus = doc.get("documentStatus").asText();

                // ✅ FACTURA VÁLIDA
                if ("V".equalsIgnoreCase(documentStatus)) {

                    System.out.println("Documento validado com sucesso ✅");
                    // polegar verde (ConfirmacaoPositiva), como no SysKitandaHotel
                    if (!MODO_SILENCIOSO.get() && !CONFIRMACAO_ADIADA.get()) {
                        String validado = "Documento " + venda.getCodFact() + " validado com sucesso pela AGT.";
                        mostrarOuAdiar(() -> util.ui.ConfirmacaoPositiva.mostrar(
                                "Factura Válida", "Factura Válida", validado));
                    }
                    venda.setEstado("V");
                    return true;
                } // ❌ FACTURA INVÁLIDA
                else if ("I".equalsIgnoreCase(documentStatus)) {
                    venda.setEstado("I");
                    StringBuilder mensagens = new StringBuilder("Documento inválido ❌\n\n");

                    JsonNode errorList = doc.get("errorList");

                    if (errorList != null && errorList.isArray()) {
                        for (JsonNode erro : errorList) {
                            registarErro(erro);
                            mensagens.append("• ")
                                    .append(descricaoErro(erro))
                                    .append("\n");
                        }
                    }

                    System.err.println("Erro de Validação");
                    if (!AVISO_INVALIDA_ADIADO.get()) {
                        aviso(
                                mensagens.toString(),
                                "Erro de Validação",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }

                    return false;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        // Caso inesperado
        return false;
    }

}
