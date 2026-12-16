package util.fe.importacao;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import util.fe.BasicAuthUtil;
import util.fe.FEConfig;
import util.fe.JsonUtil;
import util.fe.dto.DocumentDTO;
import util.fe.dto.DocumentTotalsDTO;
import util.fe.dto.LineDTO;
import util.fe.dto.TaxDTO;
import util.fe.http.HttpClientUtil;
import util.fe.payloads.PayloadFactory;

/**
 * Importação de lotes de Facturas/Recibo (FR) em JSON: AGT primeiro, BD local depois.
 *
 * Os próprios ficheiros JSON são o log: o "--preparar" preenche-os (número,
 * série, valores ajustados ao arredondamento da AGT, código de isenção) e cada
 * envio escreve em cada documento o bloco "_kitanda" (requestID, estado AGT,
 * erros, tentativas rejeitadas, linha gravada na BD). Com esses ficheiros
 * qualquer execução seguinte reproduz exactamente o mesmo resultado: o que já
 * tem requestID não é reenviado.
 *
 * Correr a partir da raiz do projecto (chaves em "Chaves/"), com o JDK 8.
 * Senha da BD em KITANDA_DB_PASSWORD. Ver .claude/skills/importar-lotes-fe.
 *
 * <pre>
 * --pasta DIR --preparar [--serie-id 5] [--isencao M19] [--primeiro N] [--bd NOME]
 *                        [--utilizador 21] [--armazem 2] [--banco 1] [--forma-pagamento 1]
 * --pasta DIR --simular
 * --pasta DIR --piloto | --lote N | --todos      [--confirmo-producao]
 * --pasta DIR --renumerar        (depois de um documento 'I')
 * --pasta DIR --completar-log    (migra resultados de execuções antigas: resultado.csv/submetidos.csv;
 *                                 antes: --preparar --primeiro N --migrar)
 * </pre>
 *
 * @author Engº Domingos Dala Vunge
 */
public class ImportadorLotesFE {

    // valores monetários exactos e sempre com as casas decimais (1380959.00, não 1.380959E+6)
    static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            .enable(com.fasterxml.jackson.core.JsonGenerator.Feature.WRITE_BIGDECIMAL_AS_PLAIN)
            .setNodeFactory(com.fasterxml.jackson.databind.node.JsonNodeFactory.withExactBigDecimals(true));
    static final String GERADA = "<GERADA_NO_ENVIO>";
    static final String K = "_kitanda";
    static final BigDecimal CEM = BigDecimal.valueOf(100);
    static final BigDecimal CENTIMO = new BigDecimal("0.01");

    // =====================================================================
    // Configuração (fica gravada em _kitanda.config de cada ficheiro)
    // =====================================================================
    static class Config {

        String bd = "kitanda_db_fe_real_exp";
        int serieId = 5;
        String serie;
        int documentoId = 1;      // FR
        int anoEconomicoId;
        String ambiente;          // HML / PROD (o da BD no --preparar)
        String isencao = "M19";
        int clienteId = 1;        // Consumidor Final
        int utilizador = 21;
        int armazem = 2;
        int banco = 1;
        int cambio = 1;
        int formaPagamento = 1;   // Numerário
        int lugar = 1;
        int mesa = 16;
        int imposto = 1;
        String eacCode = "12345";
        int tamanhoLote = 30;

        ObjectNode json() {
            return MAPPER.valueToTree(this);
        }

        static Config ler(JsonNode n) {
            try {
                return MAPPER.treeToValue(n, Config.class);
            } catch (IOException e) {
                throw new IllegalStateException("_kitanda.config inválido: " + e.getMessage());
            }
        }

        // getters/setters para o Jackson
        public String getBd() { return bd; }
        public void setBd(String v) { bd = v; }
        public int getSerieId() { return serieId; }
        public void setSerieId(int v) { serieId = v; }
        public String getSerie() { return serie; }
        public void setSerie(String v) { serie = v; }
        public int getDocumentoId() { return documentoId; }
        public void setDocumentoId(int v) { documentoId = v; }
        public int getAnoEconomicoId() { return anoEconomicoId; }
        public void setAnoEconomicoId(int v) { anoEconomicoId = v; }
        public String getAmbiente() { return ambiente; }
        public void setAmbiente(String v) { ambiente = v; }
        public String getIsencao() { return isencao; }
        public void setIsencao(String v) { isencao = v; }
        public int getClienteId() { return clienteId; }
        public void setClienteId(int v) { clienteId = v; }
        public int getUtilizador() { return utilizador; }
        public void setUtilizador(int v) { utilizador = v; }
        public int getArmazem() { return armazem; }
        public void setArmazem(int v) { armazem = v; }
        public int getBanco() { return banco; }
        public void setBanco(int v) { banco = v; }
        public int getCambio() { return cambio; }
        public void setCambio(int v) { cambio = v; }
        public int getFormaPagamento() { return formaPagamento; }
        public void setFormaPagamento(int v) { formaPagamento = v; }
        public int getLugar() { return lugar; }
        public void setLugar(int v) { lugar = v; }
        public int getMesa() { return mesa; }
        public void setMesa(int v) { mesa = v; }
        public int getImposto() { return imposto; }
        public void setImposto(int v) { imposto = v; }
        public String getEacCode() { return eacCode; }
        public void setEacCode(String v) { eacCode = v; }
        public int getTamanhoLote() { return tamanhoLote; }
        public void setTamanhoLote(int v) { tamanhoLote = v; }
    }

    // =====================================================================
    // Modelo
    // =====================================================================
    static class Linha {

        String code, descricao, taxCode;
        BigDecimal unitPrice, credit, taxPerc, taxValue;
    }

    static class Ficheiro {

        File file;
        ObjectNode root;
        List<Doc> docs = new ArrayList<>();
    }

    static class Doc {

        Ficheiro ficheiro;
        ObjectNode node;
        int numOriginal;
        int numero;               // 0 = ainda sem número (ficheiro por preparar)
        String documentDate;
        Instant systemEntry;
        List<Linha> linhas = new ArrayList<>();
        BigDecimal net, tax, gross;

        ObjectNode k() {
            JsonNode k = node.get(K);
            if (k == null || !k.isObject()) {
                k = node.putObject(K);
            }
            return (ObjectNode) k;
        }

        String texto(String campo) {
            JsonNode v = k().get(campo);
            return v == null || v.isNull() ? null : v.asText();
        }
    }

    /** Uma linha de tb_venda a gravar: o documento final ou uma tentativa rejeitada ('I'). */
    static class Registo {

        Doc doc;
        ObjectNode tentativa;     // null = documento final
        int numero;
        String codFact;
        List<Linha> linhas;
        BigDecimal net, tax, gross;
    }

    // ---- estado
    Config cfg;
    Connection con;
    String nif, nomeCliente, motivoIsencao;
    int isencaoPk;
    final Map<String, Integer> produtos = new HashMap<>();
    final List<Ficheiro> ficheiros = new ArrayList<>();
    final List<Doc> docs = new ArrayList<>();
    File pasta, pastaResultado;
    PrintWriter log;

    // =====================================================================
    public static void main(String[] args) throws Exception {
        Map<String, String> a = new LinkedHashMap<>();
        String modo = null;
        for (int i = 0; i < args.length; i++) {
            String s = args[i];
            switch (s) {
                case "--preparar":
                case "--simular":
                case "--piloto":
                case "--todos":
                case "--renumerar":
                case "--completar-log":
                    modo = s;
                    break;
                case "--confirmo-producao":
                case "--migrar":
                    a.put(s, "sim");
                    break;
                case "--lote":
                    modo = s;
                    a.put(s, args[++i]);
                    break;
                default:
                    if (s.startsWith("--") && i + 1 < args.length) {
                        a.put(s, args[++i]);
                    } else {
                        throw new IllegalArgumentException("Argumento desconhecido: " + s);
                    }
            }
        }
        if (modo == null || !a.containsKey("--pasta")) {
            System.out.println("Uso: ImportadorLotesFE --pasta DIR (--preparar [opções] | --simular | --piloto | --lote N"
                    + " | --todos | --renumerar | --completar-log)");
            return;
        }
        PayloadFactory.setModoSilencioso(true);
        new ImportadorLotesFE().executar(modo, a);
    }

    void executar(String modo, Map<String, String> a) throws Exception {
        pasta = new File(a.get("--pasta"));
        pastaResultado = new File(pasta, "resultado");
        pastaResultado.mkdirs();
        log = new PrintWriter(new OutputStreamWriter(new FileOutputStream(new File(pastaResultado,
                "log_" + modo.substring(2) + "_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".txt")),
                StandardCharsets.UTF_8), true);
        String senha = System.getenv("KITANDA_DB_PASSWORD");
        if (senha == null) {
            throw new IllegalStateException("Defina KITANDA_DB_PASSWORD.");
        }
        carregarFicheiros();
        boolean preparar = "--preparar".equals(modo);
        cfg = preparar ? configDosArgumentos(a) : configDosFicheiros();
        con = DriverManager.getConnection("jdbc:mysql://localhost:3306/" + cfg.bd
                + "?zeroDateTimeBehavior=convertToNull&useSSL=false", "root", senha);
        try {
            boolean envia = "--piloto".equals(modo) || "--lote".equals(modo) || "--todos".equals(modo);
            lerDadosBase(preparar, a.containsKey("--confirmo-producao"), envia);
            switch (modo) {
                case "--preparar":
                    preparar(a.get("--primeiro"), "sim".equals(a.get("--migrar")));
                    break;
                case "--simular":
                    simular();
                    break;
                case "--renumerar":
                    renumerar();
                    break;
                case "--completar-log":
                    completarLog();
                    break;
                default:
                    processar(modo, a.get("--lote"));
            }
        } finally {
            con.close();
            log.close();
        }
    }

    void out(String s) {
        System.out.println(s);
        log.println(s);
    }

    // =====================================================================
    // Ficheiros
    // =====================================================================
    void carregarFicheiros() throws IOException {
        File[] fs = pasta.listFiles((d, n) -> n.toLowerCase().endsWith(".json"));
        if (fs == null || fs.length == 0) {
            throw new IllegalStateException("Sem JSON em " + pasta);
        }
        Arrays.sort(fs);
        for (File f : fs) {
            Ficheiro fi = new Ficheiro();
            fi.file = f;
            fi.root = (ObjectNode) MAPPER.readTree(f);
            for (JsonNode d : fi.root.path("documents")) {
                Doc doc = lerDocumento((ObjectNode) d);
                doc.ficheiro = fi;
                fi.docs.add(doc);
                docs.add(doc);
            }
            ficheiros.add(fi);
        }
        out("Documentos: " + docs.size() + " em " + fs.length + " ficheiros");
    }

    void gravarFicheiros() throws IOException {
        for (Ficheiro fi : ficheiros) {
            gravarFicheiro(fi);
        }
    }

    void gravarFicheiro(Ficheiro fi) throws IOException {
        File tmp = new File(fi.file.getPath() + ".tmp");
        MAPPER.writerWithDefaultPrettyPrinter().writeValue(tmp, fi.root);
        Files.move(tmp.toPath(), fi.file.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    Doc lerDocumento(ObjectNode d) {
        Doc doc = new Doc();
        doc.node = d;
        String no = d.path("documentNo").asText();
        boolean porPreparar = no.contains("<");
        JsonNode k = d.get(K);
        doc.numOriginal = k != null && k.has("numeroOriginal") ? k.get("numeroOriginal").asInt()
                : Integer.parseInt(no.substring(no.lastIndexOf('/') + 1).trim());
        doc.numero = porPreparar ? 0 : Integer.parseInt(no.substring(no.lastIndexOf('/') + 1).trim());
        if (!"FR".equals(d.path("documentType").asText())) {
            throw new IllegalStateException(no + ": só FR é suportado (documentType " + d.path("documentType").asText() + ")");
        }
        if (!"999999999".equals(d.path("customerTaxID").asText())) {
            throw new IllegalStateException(no + ": só Consumidor Final (999999999) é suportado");
        }
        doc.documentDate = d.path("documentDate").asText();
        doc.systemEntry = Instant.parse(d.path("systemEntryDate").asText());
        if (!doc.systemEntry.toString().startsWith(doc.documentDate)) {
            throw new IllegalStateException(no + ": systemEntryDate noutro dia que documentDate");
        }
        doc.linhas = lerLinhas(d.path("lines"), no);
        lerTotais(doc, d.path("documentTotals"), no);
        return doc;
    }

    static List<Linha> lerLinhas(JsonNode lines, String no) {
        List<Linha> r = new ArrayList<>();
        for (JsonNode l : lines) {
            Linha ln = new Linha();
            ln.code = l.path("productCode").asText();
            ln.descricao = l.path("productDescription").asText();
            ln.unitPrice = dec(l.path("unitPrice"));
            ln.credit = dec(l.path("creditAmount"));
            if (l.path("quantity").asInt() != 1 || ln.unitPrice.compareTo(ln.credit) != 0
                    || dec(l.path("unitPriceBase")).compareTo(ln.unitPrice) != 0) {
                throw new IllegalStateException(no + ": só linhas de quantidade 1 sem desconto são suportadas");
            }
            JsonNode t = l.path("taxes").get(0);
            ln.taxCode = t.path("taxCode").asText();
            ln.taxPerc = t.path("taxPercentage").decimalValue();
            ln.taxValue = dec(t.path("taxContribution"));
            if (!"ISE".equals(ln.taxCode) && !"NOR".equals(ln.taxCode)) {
                throw new IllegalStateException(no + ": taxCode " + ln.taxCode + " não suportado");
            }
            r.add(ln);
        }
        return r;
    }

    static void lerTotais(Doc doc, JsonNode t, String no) {
        doc.net = dec(t.path("netTotal"));
        doc.tax = dec(t.path("taxPayable"));
        doc.gross = dec(t.path("grossTotal"));
        BigDecimal net = BigDecimal.ZERO, tax = BigDecimal.ZERO;
        for (Linha l : doc.linhas) {
            net = net.add(l.credit);
            tax = tax.add(l.taxValue);
        }
        if (net.compareTo(doc.net) != 0 || tax.compareTo(doc.tax) != 0 || doc.net.add(doc.tax).compareTo(doc.gross) != 0) {
            throw new IllegalStateException(no + ": totais incoerentes com as linhas");
        }
    }

    static BigDecimal dec(JsonNode n) {
        return n.decimalValue().setScale(2, RoundingMode.UNNECESSARY);
    }

    String codFact(int numero) {
        return "FR " + cfg.serie + "/" + numero;
    }

    // =====================================================================
    // Configuração e dados base
    // =====================================================================
    Config configDosArgumentos(Map<String, String> a) {
        Config c = new Config();
        if (a.containsKey("--bd")) c.bd = a.get("--bd");
        if (a.containsKey("--serie-id")) c.serieId = Integer.parseInt(a.get("--serie-id"));
        if (a.containsKey("--isencao")) c.isencao = a.get("--isencao");
        if (a.containsKey("--utilizador")) c.utilizador = Integer.parseInt(a.get("--utilizador"));
        if (a.containsKey("--armazem")) c.armazem = Integer.parseInt(a.get("--armazem"));
        if (a.containsKey("--banco")) c.banco = Integer.parseInt(a.get("--banco"));
        if (a.containsKey("--forma-pagamento")) c.formaPagamento = Integer.parseInt(a.get("--forma-pagamento"));
        for (Doc d : docs) {
            if (d.numero != 0) {
                throw new IllegalStateException("O --preparar é só para ficheiros por preparar (documentNo com <SERIE>); "
                        + d.node.path("documentNo").asText() + " já está preparado.");
            }
        }
        return c;
    }

    Config configDosFicheiros() {
        String ref = null;
        for (Ficheiro fi : ficheiros) {
            JsonNode c = fi.root.path(K).path("config");
            if (c.isMissingNode()) {
                throw new IllegalStateException(fi.file.getName() + " não está preparado: correr primeiro --preparar");
            }
            if (ref == null) {
                ref = c.toString();
            } else if (!ref.equals(c.toString())) {
                throw new IllegalStateException(fi.file.getName() + ": _kitanda.config diferente dos outros ficheiros");
            }
        }
        for (Doc d : docs) {
            if (d.numero == 0) {
                throw new IllegalStateException("Documento por preparar: " + d.node.path("documentNo").asText());
            }
        }
        return Config.ler(ficheiros.get(0).root.path(K).path("config"));
    }

    void lerDadosBase(boolean preparar, boolean confirmoProducao, boolean vaiEscreverOuEnviar) throws SQLException {
        try (ResultSet r = con.createStatement().executeQuery(
                "SELECT nif, ambiente FROM tb_dados_instituicao WHERE idDadosInsitiuicao = 1")) {
            r.next();
            nif = r.getString("nif").trim();
            String amb = r.getString("ambiente") == null ? "" : r.getString("ambiente").trim().toUpperCase();
            if (preparar) {
                cfg.ambiente = amb;
            } else if (!amb.equals(cfg.ambiente)) {
                throw new IllegalStateException("A BD está em " + amb + " mas os ficheiros foram preparados para "
                        + cfg.ambiente + ". Abortado.");
            }
            if ("PROD".equals(amb) && vaiEscreverOuEnviar && !confirmoProducao) {
                throw new IllegalStateException("Ambiente PROD: repetir com --confirmo-producao.");
            }
            FEConfig.carregarAmbiente(amb);
        }
        try (ResultSet r = con.createStatement().executeQuery(
                "SELECT designacao, fk_documento, fk_ano_economico FROM series WHERE id = " + cfg.serieId)) {
            if (!r.next() || r.getInt("fk_documento") != cfg.documentoId) {
                throw new IllegalStateException("Série " + cfg.serieId + " não existe ou não é FR.");
            }
            String s = r.getString("designacao").trim();
            if (preparar) {
                cfg.serie = s;
                cfg.anoEconomicoId = r.getInt("fk_ano_economico");
            } else if (!s.equals(cfg.serie) || r.getInt("fk_ano_economico") != cfg.anoEconomicoId) {
                throw new IllegalStateException("Série " + cfg.serieId + " na BD (" + s + ") difere da dos ficheiros (" + cfg.serie + ")");
            }
        }
        try (ResultSet r = con.createStatement().executeQuery("SELECT nome FROM tb_cliente WHERE codigo = " + cfg.clienteId)) {
            r.next();
            nomeCliente = r.getString(1);
        }
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT pk_produtos_motivos_isensao, regime FROM produtos_motivos_isensao WHERE codigo_regime = ?")) {
            ps.setString(1, cfg.isencao);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) {
                    throw new IllegalStateException("Código de isenção " + cfg.isencao + " não existe em produtos_motivos_isensao");
                }
                isencaoPk = r.getInt(1);
                motivoIsencao = r.getString(2);
            }
        }
        out("Ambiente " + cfg.ambiente + " | BD " + cfg.bd + " | NIF " + nif + " | série " + cfg.serie
                + " (id " + cfg.serieId + ") | isenção " + cfg.isencao + " | " + FEConfig.getEndpointRegistrarFactura());
    }

    // =====================================================================
    // --preparar: numera, ajusta ao arredondamento da AGT e grava nos ficheiros
    // =====================================================================
    /**
     * @param migrar true só para ficheiros de uma importação feita antes deste formato
     * (os números já estão na BD; o --completar-log confirma os totais um a um).
     */
    void preparar(String primeiroArg, boolean migrar) throws Exception {
        Map<String, String> existentes = existentesNaSerie();
        int primeiro = primeiroArg != null ? Integer.parseInt(primeiroArg) : maiorNumeroNaBD() + 1;

        File orig = new File(pasta, "originais");
        orig.mkdirs();
        for (Ficheiro fi : ficheiros) {
            File dest = new File(orig, fi.file.getName());
            if (!dest.exists()) {
                Files.copy(fi.file.toPath(), dest.toPath());
            }
        }

        List<Doc> ord = new ArrayList<>(docs);
        ordenarPorTempo(ord);
        int ajustados = 0;
        for (int i = 0; i < ord.size(); i++) {
            Doc d = ord.get(i);
            d.numero = primeiro + i;
            if (!migrar && existentes.containsKey(codFact(d.numero))) {
                throw new IllegalStateException(codFact(d.numero) + " já existe na BD: usar --primeiro maior");
            }
            ObjectNode k = d.k();
            k.put("numeroOriginal", d.numOriginal);
            String antes = valoresTexto(d);
            ObjectNode originais = valoresNode(d);
            String ajuste = ajustarArredondamentoAGT(d);
            if (ajuste != null) {
                ajustados++;
                k.put("ajusteArredondamento", ajuste + " | net+iva " + antes + " -> " + valoresTexto(d));
                k.set("valoresOriginais", originais);
            }
            escreverDocumento(d);
        }
        for (Ficheiro fi : ficheiros) {
            prepararCabecalho(fi);
        }
        gravarFicheiros();
        out("Preparados " + ord.size() + " documentos: " + codFact(primeiro) + " .. " + codFact(primeiro + ord.size() - 1)
                + "; " + ajustados + " ajustados ao arredondamento da AGT. Originais em " + orig);
    }

    static void ordenarPorTempo(List<Doc> l) {
        l.sort((a, b) -> {
            int c = a.documentDate.compareTo(b.documentDate);
            if (c == 0) {
                c = a.systemEntry.compareTo(b.systemEntry);
            }
            return c != 0 ? c : Integer.compare(a.numOriginal, b.numOriginal);
        });
    }

    void prepararCabecalho(Ficheiro fi) {
        ObjectNode r = fi.root;
        r.put("taxRegistrationNumber", nif);
        r.put("submissionTimeStamp", GERADA);
        ObjectNode si = r.with("softwareInfo");
        ObjectNode det = si.with("softwareInfoDetail");
        det.put("productId", FEConfig.getSofwareName());
        det.put("productVersion", FEConfig.getProductionVersion());
        det.put("softwareValidationNumber", FEConfig.getSoftwareValidationNumber());
        si.put("jwsSoftwareSignature", GERADA);
        ObjectNode k = r.with(K);
        k.put("nota", "Ficheiro preparado pelo util.fe.importacao.ImportadorLotesFE: é o log da importação. "
                + "O cabeçalho é ilustrativo (cada envio gera o seu submissionUUID e as assinaturas); "
                + "requestID, estado AGT e linha gravada na BD estão no _kitanda de cada documento. "
                + "Originais em originais/.");
        k.put("preparadoEm", Instant.now().toString());
        k.set("config", cfg.json());
    }

    /** Escreve no nó JSON os valores actuais do documento (número, linhas, totais, isenção). */
    void escreverDocumento(Doc d) {
        ObjectNode n = d.node;
        n.put("documentNo", codFact(d.numero));
        n.put("jwsDocumentSignature", GERADA);
        n.put("eacCode", cfg.eacCode);
        n.put("customerCountry", "AO");
        n.put("companyName", nomeCliente);
        escreverLinhas((ArrayNode) n.get("lines"), d.linhas);
        ObjectNode t = n.with("documentTotals");
        t.put("taxPayable", d.tax);
        t.put("netTotal", d.net);
        t.put("grossTotal", d.gross);
        // _kitanda no fim do documento
        JsonNode k = n.remove(K);
        n.set(K, k);
    }

    void escreverLinhas(ArrayNode lines, List<Linha> linhas) {
        for (int i = 0; i < linhas.size(); i++) {
            Linha l = linhas.get(i);
            ObjectNode ln = (ObjectNode) lines.get(i);
            ln.put("unitPrice", l.unitPrice);
            ln.put("unitPriceBase", l.unitPrice);
            ln.put("creditAmount", l.credit);
            ObjectNode t = (ObjectNode) ln.path("taxes").get(0);
            t.put("taxContribution", l.taxValue);
            if ("ISE".equals(l.taxCode)) {
                t.put("taxExemptionCode", cfg.isencao);
            } else {
                t.remove("taxExemptionCode");
            }
        }
    }

    static String valoresTexto(Doc d) {
        return d.net.toPlainString() + "+" + d.tax.toPlainString();
    }

    static ObjectNode valoresNode(Doc d) {
        ObjectNode o = MAPPER.createObjectNode();
        ArrayNode ls = o.putArray("lines");
        for (Linha l : d.linhas) {
            ls.addObject().put("productCode", l.code).put("creditAmount", l.credit).put("taxContribution", l.taxValue);
        }
        o.putObject("documentTotals").put("taxPayable", d.tax).put("netTotal", d.net).put("grossTotal", d.gross);
        return o;
    }

    /** IVA da linha como a AGT o apura: base × taxa arredondado PARA CIMA ao cêntimo (senão E70). */
    static BigDecimal impostoAGT(BigDecimal base, BigDecimal taxa) {
        return base.multiply(taxa).divide(CEM, 2, RoundingMode.CEILING);
    }

    /**
     * IVA de cada linha NOR pela regra da AGT; se o total mudar, ajusta a base de
     * uma linha NOR (a maior primeiro; em último caso a isenta) para o
     * grossTotal ficar igual. Devolve a descrição do ajuste ou null.
     */
    static String ajustarArredondamentoAGT(Doc d) {
        boolean mudou = false;
        for (Linha l : d.linhas) {
            if ("NOR".equals(l.taxCode)) {
                BigDecimal t = impostoAGT(l.credit, l.taxPerc);
                if (t.compareTo(l.taxValue) != 0) {
                    l.taxValue = t;
                    mudou = true;
                }
            }
        }
        if (!mudou) {
            return null;
        }
        String ajuste = "IVA recalculado (tecto)";
        if (totalLinhas(d).compareTo(d.gross) != 0) {
            List<Linha> cand = new ArrayList<>();
            for (Linha l : d.linhas) {
                if ("NOR".equals(l.taxCode)) {
                    cand.add(l);
                }
            }
            cand.sort((a, b) -> b.credit.compareTo(a.credit));
            boolean ok = false;
            for (Linha l : cand) {
                BigDecimal alvo = d.gross.subtract(totalLinhas(d)).add(l.credit).add(l.taxValue);
                BigDecimal b0 = alvo.multiply(CEM).divide(CEM.add(l.taxPerc), 2, RoundingMode.HALF_UP);
                for (int k = 0; k <= 10 && !ok; k++) {
                    for (int s : new int[]{-1, 1}) {
                        BigDecimal b = b0.add(CENTIMO.multiply(BigDecimal.valueOf((long) s * k)));
                        if (b.add(impostoAGT(b, l.taxPerc)).compareTo(alvo) == 0) {
                            ajuste = l.code + " base " + l.credit.toPlainString() + "->" + b.toPlainString();
                            l.credit = b;
                            l.unitPrice = b;
                            l.taxValue = impostoAGT(b, l.taxPerc);
                            ok = true;
                            break;
                        }
                    }
                }
                if (ok) {
                    break;
                }
            }
            if (!ok) {
                for (Linha l : d.linhas) {
                    if ("ISE".equals(l.taxCode)) {
                        BigDecimal b = l.credit.add(d.gross.subtract(totalLinhas(d)));
                        ajuste = l.code + " base " + l.credit.toPlainString() + "->" + b.toPlainString();
                        l.credit = b;
                        l.unitPrice = b;
                        ok = true;
                        break;
                    }
                }
            }
            if (!ok) {
                throw new IllegalStateException("Nº original " + d.numOriginal + ": não foi possível manter o gross " + d.gross);
            }
        }
        BigDecimal net = BigDecimal.ZERO, tax = BigDecimal.ZERO;
        for (Linha l : d.linhas) {
            net = net.add(l.credit);
            tax = tax.add(l.taxValue);
        }
        if (net.add(tax).compareTo(d.gross) != 0) {
            throw new IllegalStateException("Nº original " + d.numOriginal + ": ajuste falhou");
        }
        d.net = net;
        d.tax = tax;
        return ajuste;
    }

    static BigDecimal totalLinhas(Doc d) {
        BigDecimal t = BigDecimal.ZERO;
        for (Linha l : d.linhas) {
            t = t.add(l.credit).add(l.taxValue);
        }
        return t;
    }

    // =====================================================================
    // --simular
    // =====================================================================
    void simular() throws Exception {
        garantirProdutos(false);
        Map<String, String> existentes = existentesNaSerie();
        BigDecimal soma = BigDecimal.ZERO;
        Map<String, Integer> estados = new LinkedHashMap<>();
        int foraRegra = 0;
        for (Doc d : docs) {
            soma = soma.add(d.gross);
            String e = d.texto("estadoAGT");
            estados.merge(e == null ? "por enviar" : e, 1, Integer::sum);
            for (Linha l : d.linhas) {
                if ("NOR".equals(l.taxCode) && impostoAGT(l.credit, l.taxPerc).compareTo(l.taxValue) != 0) {
                    foraRegra++;
                    out("  FORA DA REGRA DA AGT: " + codFact(d.numero) + " " + l.code);
                }
            }
        }
        List<Registo> fila = fila(existentes);
        out("Total gross: " + soma.toPlainString() + " | estados no log: " + estados + " | linhas fora da regra: " + foraRegra);
        out("Já na BD: " + existentes.size() + " | por gravar na BD: " + fila.size()
                + (fila.isEmpty() ? "" : " (a partir de " + fila.get(0).codFact + ")"));
        Doc tres = docs.stream().filter(x -> x.linhas.size() == 3).findFirst().orElse(docs.get(0));
        Map<String, Object> payload = PayloadFactory.criarPayloadCriarDocumento(nif, Collections.singletonList(dto(registo(tres))));
        Files.write(new File(pastaResultado, "amostra_payload.json").toPath(), JsonUtil.toJson(payload).getBytes(StandardCharsets.UTF_8));
        out("Amostra do payload (" + codFact(tres.numero) + ") em resultado/amostra_payload.json");
    }

    // =====================================================================
    // --renumerar: documentos 'I' passam a tentativas; os por enviar são renumerados
    // =====================================================================
    void renumerar() throws Exception {
        int movidos = 0;
        for (Doc d : docs) {
            if ("I".equals(d.texto("estadoAGT"))) {
                ObjectNode k = d.k();
                ObjectNode t = MAPPER.createObjectNode();
                t.put("documentNo", codFact(d.numero));
                for (String c : new String[]{"requestID", "submissionUUID", "estadoAGT", "errosAGT", "bdLocal"}) {
                    if (k.has(c)) {
                        t.set(c, k.remove(c));
                    }
                }
                t.set("lines", d.node.get("lines").deepCopy());
                t.set("documentTotals", d.node.get("documentTotals").deepCopy());
                k.withArray("tentativas").add(t);
                movidos++;
            }
        }
        // o maior número já usado (BD, documentos enviados, tentativas)
        int usado = maiorNumeroNaBD();
        List<Doc> porEnviar = new ArrayList<>();
        for (Doc d : docs) {
            if (d.texto("requestID") != null) {
                usado = Math.max(usado, d.numero);
            } else {
                porEnviar.add(d);
            }
            for (JsonNode t : d.k().path("tentativas")) {
                String no = t.path("documentNo").asText();
                usado = Math.max(usado, Integer.parseInt(no.substring(no.lastIndexOf('/') + 1)));
            }
        }
        ordenarPorTempo(porEnviar);
        int n = usado + 1;
        for (Doc d : porEnviar) {
            if (ajustarArredondamentoAGT(d) != null) {
                d.k().put("ajusteArredondamento", "reajustado no --renumerar");
            }
            d.numero = n++;
            escreverDocumento(d);
        }
        gravarFicheiros();
        out(movidos + " documento(s) 'I' passaram a tentativas; " + porEnviar.size() + " por enviar renumerados a partir de "
                + codFact(usado + 1));
    }

    // =====================================================================
    // --completar-log: resultados de execuções feitas antes do log em JSON
    // =====================================================================
    void completarLog() throws Exception {
        // resultado.csv: numero;cod_fact;numero_original;data;gross;requestID;estado;gravado;erros
        Map<String, String[]> resultado = new HashMap<>();
        List<String[]> rejeitados = new ArrayList<>();
        File csv = new File(pastaResultado, "resultado.csv");
        if (csv.exists()) {
            for (String linha : Files.readAllLines(csv.toPath(), StandardCharsets.UTF_8)) {
                String[] p = linha.split(";", 9);
                if (p.length >= 7) {
                    resultado.put(p[1], p);
                    if ("I".equals(p[6])) {
                        rejeitados.add(p);
                    }
                }
            }
        }
        // submetidos.csv: primeiro_cod_fact;requestID;uuid;numeros
        Map<String, String[]> envio = new HashMap<>();
        File sub = new File(pastaResultado, "submetidos.csv");
        if (sub.exists()) {
            for (String linha : Files.readAllLines(sub.toPath(), StandardCharsets.UTF_8)) {
                String[] p = linha.split(";");
                if (p.length == 4) {
                    for (String n : p[3].split(",")) {
                        envio.put(codFact(Integer.parseInt(n.trim())), new String[]{p[1], p[2]});
                    }
                }
            }
        }
        Map<String, ObjectNode> bd = linhasBD();
        int completos = 0;
        for (Doc d : docs) {
            ObjectNode k = d.k();
            String cf = codFact(d.numero);
            ObjectNode linhaBD = bd.get(cf);
            String[] env = envio.get(cf);
            String[] res = resultado.get(cf);
            if (linhaBD != null) {
                if (dec(linhaBD.get("total_venda")).compareTo(d.gross) != 0 || dec(linhaBD.get("total_iva")).compareTo(d.tax) != 0
                        || dec(linhaBD.get("total_geral")).compareTo(d.net) != 0) {
                    throw new IllegalStateException(cf + ": totais da BD diferentes dos do ficheiro");
                }
                k.put("estadoAGT", linhaBD.get("estado").asText());
                k.put("requestID", linhaBD.get("requestID").asText());
                k.put("submissionUUID", linhaBD.get("submissionUUID").asText());
                k.set("errosAGT", erros(res));
                k.set("bdLocal", bdLocal(linhaBD));
                completos++;
            } else if (env != null) {
                // enviado mas não gravado: a próxima execução consulta o estado (não reenvia)
                k.put("requestID", env[0]);
                k.put("submissionUUID", env[1]);
            }
            // tentativas rejeitadas deste documento (outro número)
            for (String[] p : rejeitados) {
                if (Integer.parseInt(p[2]) == d.numOriginal && !p[1].equals(cf) && !temTentativa(d, p[1])) {
                    ObjectNode t = MAPPER.createObjectNode();
                    t.put("documentNo", p[1]);
                    // requestID: BD > submetidos.csv > resultado.csv (o Excel estraga os números longos do CSV)
                    ObjectNode bt = bd.get(p[1]);
                    String[] e = envio.get(p[1]);
                    t.put("requestID", bt != null ? bt.get("requestID").asText() : e != null ? e[0] : p[5]);
                    if (bt != null) {
                        t.put("submissionUUID", bt.get("submissionUUID").asText());
                    } else if (e != null) {
                        t.put("submissionUUID", e[1]);
                    }
                    t.put("estadoAGT", "I");
                    t.set("errosAGT", erros(p));
                    // valores enviados nessa tentativa: os do ficheiro original
                    Doc o = documentoOriginal(d);
                    t.set("lines", o.node.get("lines").deepCopy());
                    escreverLinhasOriginais((ArrayNode) t.get("lines"), o.linhas);
                    t.set("documentTotals", o.node.get("documentTotals").deepCopy());
                    ObjectNode b = bd.get(p[1]);
                    if (b != null) {
                        t.set("bdLocal", bdLocal(b));
                    }
                    k.withArray("tentativas").add(t);
                }
            }
            // _kitanda no fim do documento
            d.node.remove(K);
            d.node.set(K, k);
        }
        gravarFicheiros();
        out("Log completado: " + completos + " documentos com estado da BD; " + rejeitados.size() + " tentativa(s) rejeitada(s)");
    }

    boolean temTentativa(Doc d, String documentNo) {
        for (JsonNode t : d.k().path("tentativas")) {
            if (documentNo.equals(t.path("documentNo").asText())) {
                return true;
            }
        }
        return false;
    }

    void escreverLinhasOriginais(ArrayNode lines, List<Linha> linhas) {
        for (int i = 0; i < linhas.size(); i++) {
            ObjectNode t = (ObjectNode) lines.get(i).path("taxes").get(0);
            if ("ISE".equals(linhas.get(i).taxCode)) {
                t.put("taxExemptionCode", cfg.isencao);
            }
        }
    }

    Doc documentoOriginal(Doc d) throws IOException {
        File f = new File(new File(pasta, "originais"), d.ficheiro.file.getName());
        for (JsonNode n : MAPPER.readTree(f).path("documents")) {
            Doc o = lerDocumento((ObjectNode) n);
            if (o.numOriginal == d.numOriginal) {
                return o;
            }
        }
        throw new IllegalStateException("Original nº " + d.numOriginal + " não encontrado em " + f);
    }

    static ArrayNode erros(String[] res) {
        ArrayNode a = MAPPER.createArrayNode();
        if (res != null && res.length >= 9 && !res[8].trim().isEmpty()) {
            for (String e : res[8].split(" \\| ")) {
                if (!e.trim().isEmpty() && !e.contains("null: null")) {
                    a.add(e.trim());
                }
            }
        }
        return a;
    }

    Map<String, ObjectNode> linhasBD() throws SQLException {
        Map<String, ObjectNode> m = new HashMap<>();
        try (PreparedStatement ps = con.prepareStatement("SELECT codigo, cod_fact, estado, requestID, submissionUUID, "
                + "hash_cod, assinatura, total_venda, total_iva, total_geral FROM tb_venda WHERE REPLACE(cod_fact,' ','') LIKE ?")) {
            ps.setString(1, "%" + cfg.serie + "/%");
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    ObjectNode o = MAPPER.createObjectNode();
                    o.put("codigo", r.getInt("codigo"));
                    o.put("estado", r.getString("estado"));
                    o.put("requestID", r.getString("requestID"));
                    o.put("submissionUUID", r.getString("submissionUUID"));
                    o.put("hash_cod", r.getString("hash_cod"));
                    o.put("assinatura", r.getString("assinatura"));
                    o.put("total_venda", r.getBigDecimal("total_venda"));
                    o.put("total_iva", r.getBigDecimal("total_iva"));
                    o.put("total_geral", r.getBigDecimal("total_geral"));
                    m.put(r.getString("cod_fact"), o);
                }
            }
        }
        return m;
    }

    static ObjectNode bdLocal(ObjectNode linhaBD) {
        ObjectNode b = MAPPER.createObjectNode();
        b.put("tb_venda_codigo", linhaBD.get("codigo").asInt());
        b.put("estado", linhaBD.get("estado").asText());
        b.put("assinatura", linhaBD.get("assinatura").asText());
        b.put("hash_cod", linhaBD.get("hash_cod").asText());
        return b;
    }

    // =====================================================================
    // Produtos (idempotente: procura por codigo_manual = productCode)
    // =====================================================================
    void garantirProdutos(boolean gravar) throws SQLException {
        Map<String, Linha> servicos = new LinkedHashMap<>();
        for (Doc d : docs) {
            for (Linha l : d.linhas) {
                Linha ja = servicos.putIfAbsent(l.code, l);
                if (ja != null && !ja.taxCode.equals(l.taxCode)) {
                    throw new IllegalStateException("Serviço " + l.code + " com taxCode diferente entre documentos");
                }
            }
        }
        for (Linha s : servicos.values()) {
            Integer id = idProduto(s.code);
            if (id == null && gravar) {
                id = criarProduto(s.code, s.descricao, "ISE".equals(s.taxCode));
                out("Produto criado: " + s.code + " -> codigo " + id);
            } else {
                out("Produto " + (id == null ? "a criar" : "existente") + ": " + s.code + (id == null ? "" : " -> codigo " + id)
                        + " (" + s.descricao + ", " + s.taxCode + ")");
            }
            if (id != null) {
                produtos.put(s.code, id);
            }
        }
    }

    Integer idProduto(String codigoManual) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT codigo FROM tb_produto WHERE codigo_manual = ? ORDER BY codigo")) {
            ps.setString(1, codigoManual);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? r.getInt(1) : null;
            }
        }
    }

    int criarProduto(String codigo, String designacao, boolean isento) throws SQLException {
        con.setAutoCommit(false);
        try {
            // mesmos valores por defeito do produto 1 (serviço, não stocável)
            String sql = "INSERT INTO tb_produto (designacao, preco, data_fabrico, data_expiracao, codBarra, status, "
                    + "data_entrada, stocavel, preco_venda, percentagem_desconto, quantidade_desconto, codigo_manual, "
                    + "cod_unidade, cod_local, cod_fornecedores, cod_Tipo_Produto, fk_modelo, fk_grupo, status_iva, "
                    + "cozinha, cod_pai, unidade_compra, factor_conversao, controla_lote) "
                    + "SELECT ?, 0, CURDATE(), CURDATE(), codBarra, 'Activo', CURDATE(), 'false', 0, 0, 0, ?, "
                    + "cod_unidade, cod_local, cod_fornecedores, cod_Tipo_Produto, fk_modelo, fk_grupo, ?, "
                    + "cozinha, 0, unidade_compra, factor_conversao, controla_lote FROM tb_produto WHERE codigo = 1";
            int id;
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, designacao);
                ps.setString(2, codigo);
                ps.setString(3, isento ? "false" : "true");
                ps.executeUpdate();
                try (ResultSet k = ps.getGeneratedKeys()) {
                    k.next();
                    id = k.getInt(1);
                }
            }
            inserirPreco(id, BigDecimal.ZERO, new java.sql.Date(System.currentTimeMillis()));
            if (isento) {
                con.createStatement().executeUpdate("INSERT INTO produto_isento (fk_produto, fk_produtos_motivos_isensao) VALUES ("
                        + id + ", " + isencaoPk + ")");
            } else {
                con.createStatement().executeUpdate("INSERT INTO produto_imposto (fk_produto, fk_imposto) VALUES ("
                        + id + ", " + cfg.imposto + ")");
            }
            con.commit();
            return id;
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }

    int inserirPreco(int idProduto, BigDecimal precoVenda, java.sql.Date data) throws SQLException {
        String sql = "INSERT INTO tb_preco (data, preco_compra, percentagem_ganho, fk_produto, fk_usuario, preco_venda, "
                + "qtd_baixo, qtd_alto, preco_anterior, retalho) VALUES (?, 0, 0, ?, ?, ?, 0, 214748364, 0, 1)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, data);
            ps.setInt(2, idProduto);
            ps.setInt(3, cfg.utilizador);
            ps.setBigDecimal(4, precoVenda);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                k.next();
                return k.getInt(1);
            }
        }
    }

    // =====================================================================
    // Fila: o que falta gravar na BD, por ordem de número (cadeia de hash)
    // =====================================================================
    Registo registo(Doc d) {
        Registo r = new Registo();
        r.doc = d;
        r.numero = d.numero;
        r.codFact = codFact(d.numero);
        r.linhas = d.linhas;
        r.net = d.net;
        r.tax = d.tax;
        r.gross = d.gross;
        return r;
    }

    List<Registo> fila(Map<String, String> existentes) {
        List<Registo> f = new ArrayList<>();
        for (Doc d : docs) {
            for (JsonNode t : d.k().path("tentativas")) {
                String no = t.path("documentNo").asText();
                // só se re-grava uma tentativa que tinha ficado gravada na BD
                if (t.has("bdLocal") && !existentes.containsKey(no)) {
                    Registo r = new Registo();
                    r.doc = d;
                    r.tentativa = (ObjectNode) t;
                    r.codFact = no;
                    r.numero = Integer.parseInt(no.substring(no.lastIndexOf('/') + 1));
                    r.linhas = lerLinhas(t.path("lines"), no);
                    Doc tmp = new Doc();
                    tmp.linhas = r.linhas;
                    lerTotais(tmp, t.path("documentTotals"), no);
                    r.net = tmp.net;
                    r.tax = tmp.tax;
                    r.gross = tmp.gross;
                    f.add(r);
                }
            }
            if (!existentes.containsKey(codFact(d.numero))) {
                f.add(registo(d));
            }
        }
        f.sort((a, b) -> Integer.compare(a.numero, b.numero));
        return f;
    }

    // =====================================================================
    // --piloto / --lote N / --todos
    // =====================================================================
    void processar(String modo, String loteArg) throws Exception {
        for (Doc d : docs) {
            if ("I".equals(d.texto("estadoAGT"))) {
                throw new IllegalStateException(codFact(d.numero) + " está 'I' na AGT: decidir com o utilizador e correr --renumerar.");
            }
        }
        garantirProdutos(true);
        Map<String, String> existentes = existentesNaSerie();
        List<Registo> fila = fila(existentes);
        if (fila.isEmpty()) {
            out("Nada a fazer: todos os documentos dos ficheiros já estão na BD.");
            return;
        }

        int limite = fila.size();
        if ("--lote".equals(modo)) {
            int n = Integer.parseInt(loteArg);
            List<Doc> ord = new ArrayList<>(docs);
            ord.sort((a, b) -> Integer.compare(a.numero, b.numero));
            int fim = Math.min(n * cfg.tamanhoLote, ord.size());
            if (n < 1 || (n - 1) * cfg.tamanhoLote >= ord.size()) {
                throw new IllegalArgumentException("Lote fora do intervalo: " + n);
            }
            int ultimo = ord.get(fim - 1).numero;
            limite = 0;
            while (limite < fila.size() && fila.get(limite).numero <= ultimo) {
                limite++;
            }
        }
        int maxEnvios = "--piloto".equals(modo) ? 1 : Integer.MAX_VALUE;

        // a fila vai por ordem de número e tudo o que está abaixo dela já está na BD,
        // por isso a cadeia de hash segue a numeração
        out("Por gravar: " + limite + " de " + fila.size() + " (a partir de " + fila.get(0).codFact + ")");

        int i = 0, gruposAGT = 0;
        while (i < limite) {
            Registo r = fila.get(i);
            String req = r.tentativa != null ? null : r.doc.texto("requestID");
            String est = r.tentativa != null ? "I" : r.doc.texto("estadoAGT");

            if (r.tentativa != null || (req != null && ("V".equals(est) || "I".equals(est)))) {
                // já decidido na AGT: só reconstruir a linha local, como está no log
                String uuid = r.tentativa != null ? r.tentativa.path("submissionUUID").asText(null) : r.doc.texto("submissionUUID");
                String rq = r.tentativa != null ? r.tentativa.path("requestID").asText(null) : req;
                ObjectNode b = gravarLocal(r, est, rq, uuid);
                (r.tentativa != null ? r.tentativa : r.doc.k()).set("bdLocal", b);
                gravarFicheiro(r.doc.ficheiro);
                out("  " + r.codFact + " -> " + est + " (reconstruído do log, sem chamar a AGT)");
                i++;
                continue;
            }
            if (gruposAGT >= maxEnvios) {
                break;
            }
            if (gruposAGT > 0) {
                Thread.sleep(30000); // pausa entre lotes (limite de pedidos 429)
            }
            List<Registo> grupo = new ArrayList<>();
            if (req != null) {
                // enviado antes mas sem estado final: consultar o mesmo requestID
                while (i < limite && fila.get(i).tentativa == null && req.equals(fila.get(i).doc.texto("requestID"))) {
                    grupo.add(fila.get(i++));
                }
            } else {
                int max = "--piloto".equals(modo) ? 1 : cfg.tamanhoLote;
                while (i < limite && grupo.size() < max && fila.get(i).tentativa == null && fila.get(i).doc.texto("requestID") == null) {
                    grupo.add(fila.get(i++));
                }
            }
            gruposAGT++;
            if (!processarGrupo(grupo)) {
                out("PARAGEM: há documentos 'I' ou erro no pedido. Ver o log e o _kitanda dos documentos.");
                return;
            }
        }
        out("Concluído.");
    }

    boolean processarGrupo(List<Registo> grupo) throws Exception {
        String desc = grupo.get(0).codFact + " .. " + grupo.get(grupo.size() - 1).codFact;
        out("=== Grupo " + desc + " (" + grupo.size() + ")");
        String requestID = grupo.get(0).doc.texto("requestID");
        String uuid = grupo.get(0).doc.texto("submissionUUID");
        if (requestID == null) {
            List<DocumentDTO> dtos = new ArrayList<>();
            for (Registo r : grupo) {
                dtos.add(dto(r));
            }
            Map<String, Object> payload = PayloadFactory.criarPayloadCriarDocumento(nif, dtos);
            uuid = (String) payload.get("submissionUUID");
            String json = JsonUtil.toJson(payload);
            log.println("PAYLOAD " + desc + ":\n" + json);
            String resposta = HttpClientUtil.postJson(FEConfig.getEndpointRegistrarFactura(), json, auth(), 15000, 60000);
            log.println("RESPOSTA registarFactura:\n" + resposta);
            JsonNode r = MAPPER.readTree(resposta == null || resposta.trim().isEmpty() ? "{}" : resposta);
            requestID = r.path("requestID").asText("").trim();
            if (requestID.isEmpty()) {
                out("ERRO no registarFactura (nada ficou registado): " + erros(r));
                return false;
            }
            // o requestID fica logo no log: nunca reenviar estes números
            for (Registo g : grupo) {
                g.doc.k().put("requestID", requestID);
                g.doc.k().put("submissionUUID", uuid);
                g.doc.k().put("submetidoEm", Instant.now().toString());
            }
            gravarFicheirosDe(grupo);
            out("requestID " + requestID);
        } else {
            out("Já submetido antes: requestID " + requestID + " - a consultar o estado");
        }

        Map<String, String> estados = new HashMap<>();
        Map<String, ArrayNode> errosDoc = new HashMap<>();
        if (!obterEstados(requestID, grupo, estados, errosDoc)) {
            return false;
        }
        boolean semInvalidos = true;
        for (Registo g : grupo) {
            String est = estados.get(g.codFact);
            ObjectNode k = g.doc.k();
            k.put("estadoAGT", est);
            k.set("errosAGT", errosDoc.get(g.codFact));
            if ("I".equals(est)) {
                semInvalidos = false;
            }
            // V e P gravados; I gravado como I (sem pagamento nem saldo)
            k.set("bdLocal", gravarLocal(g, est, requestID, uuid));
            out("  " + g.codFact + " -> " + est + (errosDoc.get(g.codFact).size() == 0 ? "" : " " + errosDoc.get(g.codFact)));
        }
        gravarFicheirosDe(grupo);
        return semInvalidos;
    }

    void gravarFicheirosDe(List<Registo> grupo) throws IOException {
        List<Ficheiro> fs = new ArrayList<>();
        for (Registo g : grupo) {
            if (!fs.contains(g.doc.ficheiro)) {
                fs.add(g.doc.ficheiro);
            }
        }
        for (Ficheiro f : fs) {
            gravarFicheiro(f);
        }
    }

    /** Consulta o obterEstado até a AGT terminar. false = erro de pedido (parar). Sem resposta final: P. */
    boolean obterEstados(String requestID, List<Registo> grupo, Map<String, String> estados,
            Map<String, ArrayNode> errosDoc) throws Exception {
        for (Registo g : grupo) {
            estados.put(g.codFact, "P");
            errosDoc.put(g.codFact, MAPPER.createArrayNode());
        }
        long[] esperas = {10, 15, 20, 30, 30, 60, 60, 90, 130, 130, 130, 130, 130};
        boolean limite = false;
        for (long espera : esperas) {
            Thread.sleep((limite ? Math.max(espera, 130) : espera) * 1000); // 429: a AGT pede 2 minutos
            limite = false;
            String json = JsonUtil.toJson(PayloadFactory.consultaPayloadFactura(nif, requestID));
            String resposta;
            try {
                resposta = HttpClientUtil.postJson(FEConfig.getEndpointObterEstado(), json, auth(), 15000, 60000);
            } catch (Exception e) {
                out("  obterEstado falhou (" + e.getMessage() + "), nova tentativa");
                continue;
            }
            log.println("RESPOSTA obterEstado " + requestID + ":\n" + resposta);
            JsonNode r = MAPPER.readTree(resposta == null || resposta.trim().isEmpty() ? "{}" : resposta);
            int rc = r.path("resultCode").asInt(-1);
            if (rc == 9) {
                out("  AGT cancelou o processamento: " + erros(r));
                return false;
            }
            List<JsonNode> lista = new ArrayList<>();
            for (JsonNode doc : r.path("documentStatusList")) {
                if (doc.isObject()) {
                    lista.add(doc); // a AGT devolve [""] quando a lista está vazia
                }
            }
            if (rc < 0 || rc > 2 || lista.isEmpty()) {
                limite = erros(r).contains("429") || erros(r).contains("E98");
                out("  obterEstado ainda sem resultado (resultCode " + rc + "): " + erros(r) + " - aguardar");
                continue;
            }
            for (JsonNode doc : lista) {
                String no = doc.path("documentNo").asText();
                if (!estados.containsKey(no)) {
                    continue;
                }
                String st = doc.path("documentStatus").asText("");
                estados.put(no, "V".equalsIgnoreCase(st) ? "V" : "I".equalsIgnoreCase(st) ? "I" : "P");
                for (JsonNode e : doc.path("errorList")) {
                    if (e.isObject()) {
                        errosDoc.get(no).add(texto(e, "errorCode", "idError") + ": " + texto(e, "errorDescription", "descriptionError"));
                    }
                }
            }
            return true;
        }
        out("  A AGT não terminou o processamento: ficam como P (requestID " + requestID + ")");
        return true;
    }

    String auth() {
        return BasicAuthUtil.gerarAuthorizationHeader(FEConfig.getUsername(), FEConfig.getPassword());
    }

    static String texto(JsonNode n, String... nomes) {
        for (String nome : nomes) {
            JsonNode v = n.get(nome);
            if (v != null && !v.isNull()) {
                return v.asText();
            }
        }
        return null;
    }

    static String erros(JsonNode r) {
        List<String> l = new ArrayList<>();
        for (String campo : new String[]{"errorList", "requestErrorList"}) {
            for (JsonNode e : r.path(campo)) {
                if (e.isObject()) {
                    l.add(texto(e, "errorCode", "idError") + ": " + texto(e, "errorDescription", "descriptionError"));
                }
            }
        }
        String c = texto(r, "errorCode", "idError");
        if (c != null) {
            l.add(c + ": " + texto(r, "errorDescription", "descriptionError"));
        }
        return l.isEmpty() ? r.toString() : String.join(" | ", l);
    }

    // =====================================================================
    // DocumentDTO (valores exactos do registo)
    // =====================================================================
    DocumentDTO dto(Registo r) {
        DocumentDTO dto = new DocumentDTO();
        dto.setDocumentNo(r.codFact);
        dto.setDocumentStatus("N");
        dto.setDocumentDate(r.doc.documentDate);
        dto.setDocumentType("FR");
        dto.setEacCode(cfg.eacCode);
        dto.setSystemEntryDate(r.doc.systemEntry.toString());
        dto.setCustomerTaxID("999999999");
        dto.setCustomerCountry("AO");
        dto.setCompanyName(nomeCliente);
        List<LineDTO> lines = new ArrayList<>();
        int n = 1;
        for (Linha l : r.linhas) {
            LineDTO line = new LineDTO();
            line.setLineNumber(n++);
            line.setProductCode(l.code);
            line.setProductDescription(l.descricao);
            line.setQuantity("1");
            line.setUnitOfMeasure("UN");
            line.setUnitPrice(l.unitPrice);
            line.setUnitPriceBase(l.unitPrice);
            line.setDebitAmount(BigDecimal.ZERO);
            line.setCreditAmount(l.credit);
            line.setSettlementAmount(BigDecimal.ZERO);
            TaxDTO tax = new TaxDTO();
            tax.setTaxType("IVA");
            tax.setTaxCountryRegion("AO");
            tax.setTaxCode(l.taxCode);
            tax.setTaxPercentage(l.taxPerc.stripTrailingZeros().toPlainString());
            tax.setTaxContribution(l.taxValue.doubleValue());
            if ("ISE".equals(l.taxCode)) {
                tax.setTaxExemptionCode(cfg.isencao);
            }
            line.setTaxes(Collections.singletonList(tax));
            lines.add(line);
        }
        dto.setLines(lines);
        DocumentTotalsDTO tot = new DocumentTotalsDTO();
        tot.setNetTotal(r.net);
        tot.setTaxPayable(r.tax);
        tot.setGrossTotal(r.gross);
        dto.setDocumentTotals(tot);
        return dto;
    }

    // =====================================================================
    // BD local
    // =====================================================================
    Map<String, String> existentesNaSerie() throws SQLException {
        Map<String, String> m = new HashMap<>();
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT cod_fact, estado FROM tb_venda WHERE REPLACE(cod_fact,' ','') LIKE ?")) {
            ps.setString(1, "%" + cfg.serie + "/%");
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    m.put(r.getString(1), r.getString(2));
                }
            }
        }
        return m;
    }

    int maiorNumeroNaBD() throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT MAX(CAST(SUBSTRING_INDEX(cod_fact, '/', -1) AS UNSIGNED)) "
                + "FROM tb_venda WHERE REPLACE(cod_fact,' ','') LIKE ?")) {
            ps.setString(1, "%" + cfg.serie + "/%");
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? r.getInt(1) : 0;
            }
        }
    }

    /** Grava tb_venda + itens (+ pagamento e saldo se não for 'I') + hash, numa transacção. */
    ObjectNode gravarLocal(Registo reg, String estado, String requestID, String uuid) throws Exception {
        Doc d = reg.doc;
        Date momento = Date.from(d.systemEntry);
        java.sql.Date dia = java.sql.Date.valueOf(d.documentDate);
        BigDecimal incidencia = BigDecimal.ZERO, incidenciaIsento = BigDecimal.ZERO;
        for (Linha l : reg.linhas) {
            if ("ISE".equals(l.taxCode)) {
                incidenciaIsento = incidenciaIsento.add(l.credit);
            } else {
                incidencia = incidencia.add(l.credit);
            }
        }
        String codFact = reg.codFact;

        con.setAutoCommit(false);
        try {
            String sql = "INSERT INTO tb_venda (dataVenda, total_venda, performance, credito, valor_entregue, troco, hora, "
                    + "nome_cliente, status_eliminado, desconto_total, total_iva, total_geral, cod_fact, assinatura, hash_cod, "
                    + "obs, ref_cod_fact, total_por_extenso, status_recibo, desconto_comercial, desconto_financeiro, "
                    + "total_incidencia, local_carga, local_descarga, idBanco, codigo_usuario, codigo_cliente, idArmazemFK, "
                    + "fk_documento, fk_ano_economico, fk_cambio, dataVencimento, cliente_nif, total_incidencia_isento, "
                    + "ref_data_fact, cont, nome_consumidor_final, referencia, matricula, modelo, num_chassi, num_motor, "
                    + "kilometro, nome_motorista, marca_carro, cor_carro, n_doc_motorista, total_retencao, gorjeta, estado, "
                    + "requestID, submissionUUID, data_registo) VALUES "
                    + "(?,?,'false','false',?,0,?,?,'false',0,?,?,?,'','','',NULL,?,0,0,0,?,'','',?,?,?,?,?,?,?,?,"
                    + "'999999999',?,?,0,?,'','','','','','','','','','',0,0,?,?,?,?)";
            int idVenda;
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                int i = 1;
                ps.setTimestamp(i++, new java.sql.Timestamp(momento.getTime()));
                ps.setBigDecimal(i++, reg.gross);
                ps.setBigDecimal(i++, reg.gross);
                ps.setTime(i++, new java.sql.Time(momento.getTime()));
                ps.setString(i++, nomeCliente);
                ps.setBigDecimal(i++, reg.tax);
                ps.setBigDecimal(i++, reg.net);
                ps.setString(i++, codFact);
                ps.setString(i++, "Recebemos a quantia de: " + porExtenso(reg.gross));
                ps.setBigDecimal(i++, incidencia);
                ps.setInt(i++, cfg.banco);
                ps.setInt(i++, cfg.utilizador);
                ps.setInt(i++, cfg.clienteId);
                ps.setInt(i++, cfg.armazem);
                ps.setInt(i++, cfg.documentoId);
                ps.setInt(i++, cfg.anoEconomicoId);
                ps.setInt(i++, cfg.cambio);
                ps.setDate(i++, dia);
                ps.setBigDecimal(i++, incidenciaIsento);
                ps.setDate(i++, dia);
                ps.setString(i++, nomeCliente);
                ps.setString(i++, estado);
                ps.setString(i++, requestID);
                ps.setString(i++, uuid);
                ps.setTimestamp(i++, new java.sql.Timestamp(momento.getTime()));
                ps.executeUpdate();
                try (ResultSet k = ps.getGeneratedKeys()) {
                    k.next();
                    idVenda = k.getInt(1);
                }
            }

            String sqlItem = "INSERT INTO tb_item_venda (quantidade, valor_iva, motivo_isensao, desconto, total, codigo_venda, "
                    + "codigo_produto, fk_preco, codigo_isensao, fk_lugares, fk_mesas, data_servico, valor_retencao, designacao_item) "
                    + "VALUES (1, ?, ?, 0, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?)";
            for (Linha l : reg.linhas) {
                int idProduto = produtos.get(l.code);
                int idPreco = inserirPreco(idProduto, l.unitPrice, dia);
                boolean ise = "ISE".equals(l.taxCode);
                try (PreparedStatement ps = con.prepareStatement(sqlItem)) {
                    ps.setBigDecimal(1, l.taxPerc);
                    ps.setString(2, ise ? motivoIsencao : "");
                    ps.setBigDecimal(3, l.credit.add(l.taxValue));
                    ps.setInt(4, idVenda);
                    ps.setInt(5, idProduto);
                    ps.setInt(6, idPreco);
                    ps.setString(7, ise ? cfg.isencao : "");
                    ps.setInt(8, cfg.lugar);
                    ps.setInt(9, cfg.mesa);
                    ps.setDate(10, dia);
                    ps.setString(11, l.descricao);
                    ps.executeUpdate();
                }
            }

            // um documento inválido na AGT não conta como dinheiro recebido
            if (!"I".equals(estado)) {
                try (PreparedStatement ps = con.prepareStatement("INSERT INTO forma_pagamento_item "
                        + "(valor, referencia, fk_forma_pagamento, fk_venda, troco, valor_real) VALUES (?, '', ?, ?, 0, ?)")) {
                    ps.setBigDecimal(1, reg.gross);
                    ps.setInt(2, cfg.formaPagamento);
                    ps.setInt(3, idVenda);
                    ps.setBigDecimal(4, reg.gross);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement("UPDATE tb_banco SET saldo_banco = saldo_banco + ? WHERE idBanco = ?")) {
                    ps.setBigDecimal(1, reg.gross);
                    ps.setInt(2, cfg.banco);
                    ps.executeUpdate();
                }
            }

            // hash e assinatura, como VendasController.actualizar_hash_and_assinatura
            String anterior = "";
            try (ResultSet r = con.createStatement().executeQuery("SELECT hash_cod FROM tb_venda WHERE fk_documento = "
                    + cfg.documentoId + " AND fk_ano_economico = " + cfg.anoEconomicoId + " AND codigo < " + idVenda
                    + " ORDER BY codigo DESC LIMIT 1")) {
                if (r.next() && r.getString(1) != null) {
                    anterior = r.getString(1).trim();
                }
            }
            String mensagem = new SimpleDateFormat("yyyy-MM-dd").format(momento) + ";"
                    + new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(momento) + ";"
                    + codFact + ";" + String.format(Locale.US, "%.2f", reg.gross) + ";" + anterior;
            String hash = assinarSha1(mensagem);
            String assinatura = "" + hash.charAt(0) + hash.charAt(10) + hash.charAt(20) + hash.charAt(30);
            try (PreparedStatement ps = con.prepareStatement("UPDATE tb_venda SET hash_cod = ?, assinatura = ? WHERE codigo = ?")) {
                ps.setString(1, hash);
                ps.setString(2, assinatura);
                ps.setInt(3, idVenda);
                ps.executeUpdate();
            }
            con.commit();

            ObjectNode b = MAPPER.createObjectNode();
            b.put("tb_venda_codigo", idVenda);
            b.put("estado", estado);
            b.put("assinatura", assinatura);
            b.put("hash_cod", hash);
            return b;
        } catch (Exception e) {
            con.rollback();
            throw new IllegalStateException("Falha a gravar " + codFact + " localmente (requestID " + requestID + "): "
                    + e.getMessage(), e);
        } finally {
            con.setAutoCommit(true);
        }
    }

    /** openssl dgst -sha1 -sign Chaves/ChavePrivada.pem | base64 (igual a MetodosUtil.criptografia_hash_venda). */
    static String assinarSha1(String mensagem) throws Exception {
        Process p = new ProcessBuilder("openssl", "dgst", "-sha1", "-sign", "Chaves/ChavePrivada.pem").start();
        p.getOutputStream().write(mensagem.getBytes());
        p.getOutputStream().close();
        java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = p.getInputStream().read(buf)) > 0) {
            bos.write(buf, 0, n);
        }
        if (p.waitFor() != 0 || bos.size() == 0) {
            throw new IllegalStateException("openssl falhou a assinar o documento");
        }
        return java.util.Base64.getEncoder().encodeToString(bos.toByteArray());
    }

    static String porExtenso(BigDecimal valor) {
        return util.MetodosUtil.valorPorExtensoBigDecima(valor, "Kwanza");
    }
}
