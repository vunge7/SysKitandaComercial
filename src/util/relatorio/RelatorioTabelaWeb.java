package util.relatorio;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import util.DVML;

/**
 * Gerador de relatórios em tabela com o aspecto "web" do sistema (o mesmo do
 * sistema de hotel): cabeçalho com logótipo, dados da empresa,
 * título e filtro; cartões de indicadores; tabela com cabeçalho azul e linhas
 * alternadas; linha de totais; quadros de resumo lado a lado; legenda;
 * rodapé com página X de Y. A4 deitado ou, com vertical(true), ao alto.
 *
 * Cada relatório só define as colunas e os dados; o .jrxml é gerado e
 * compilado aqui. Os textos fixos (títulos, cabeçalhos) vão como texto do
 * XML e os valores como campos/parâmetros — nada de acentos dentro de
 * expressões Java (o compilador do Jasper lê-as em Cp1252).
 */
public final class RelatorioTabelaWeb {


    // ---------------------------------------------------------------------
    /** Coluna da tabela principal. */
    public static final class Coluna {

        final String titulo, campo;
        final int largura;
        final boolean numero, negrito;
        final String cor;
        /** Números sem casas decimais (contagens). */
        boolean inteiro;

        /** cor: hex "#RRGGBB" ou null. Coluna numérica: valor Double, formato 0,00. */
        public Coluna(String titulo, String campo, int largura, boolean numero, boolean negrito, String cor) {
            this.titulo = titulo;
            this.campo = campo;
            this.largura = largura;
            this.numero = numero;
            this.negrito = negrito;
            this.cor = cor;
        }

        public static Coluna texto(String titulo, String campo, int largura) {
            return new Coluna(titulo, campo, largura, false, false, null);
        }

        public static Coluna numero(String titulo, String campo, int largura) {
            return new Coluna(titulo, campo, largura, true, false, null);
        }

        public static Coluna inteiro(String titulo, String campo, int largura) {
            Coluna c = new Coluna(titulo, campo, largura, true, false, null);
            c.inteiro = true;
            return c;
        }
    }

    /** Cartão de indicador no topo. */
    public static final class Kpi {

        final String rotulo, valor, nota, cor;

        public Kpi(String rotulo, String valor, String nota, String cor) {
            this.rotulo = rotulo;
            this.valor = valor;
            this.nota = nota;
            this.cor = cor;
        }
    }

    /** Quadro de resumo (pequena tabela) no fim. */
    public static final class Resumo {

        final String titulo;
        final String[] cabecalhos;
        final int[] larguras;
        final boolean[] numeros;
        final List<String[]> linhas = new ArrayList<>();

        public Resumo(String titulo, String[] cabecalhos, int[] larguras, boolean[] numeros) {
            this.titulo = titulo;
            this.cabecalhos = cabecalhos;
            this.larguras = larguras;
            this.numeros = numeros;
        }

        public Resumo linha(String... valores) {
            linhas.add(valores);
            return this;
        }
    }

    // ---------------------------------------------------------------------
    /** Área útil da folha A4: 802 deitada, 555 ao alto. */
    private int largura = 802;
    private boolean vertical;
    private final String titulo;
    private String filtro = "";
    private final List<Coluna> colunas = new ArrayList<>();
    private final List<Kpi> kpis = new ArrayList<>();
    private final List<Resumo> resumos = new ArrayList<>();
    private final List<Map<String, ?>> linhas = new ArrayList<>();
    private Map<String, String> totais;
    private String legenda;
    // quadro de conferência (opcional), logo a seguir aos totais
    private String conferenciaTitulo, conferenciaNota;
    private final List<String[]> conferenciaLinhas = new ArrayList<>();
    // segunda linha por registo (opcional): situação a cores + informação
    private String campoSituacao, campoCor, campoInfo;
    private int colunaSituacao, colunaInfo;
    private String corTitulo = "#0F2E5A";
    private final Map<String, Object> parametros = new HashMap<>();
    // destaque de fundo por registo (opcional): campo Boolean, cor e texto para a legenda
    private String campoDestaque, corDestaque, legendaDestaque;
    private boolean legendaDestaqueJunta;

    public RelatorioTabelaWeb(String titulo) {
        this.titulo = titulo;
    }

    /** A4 ao alto (vertical); por omissão a folha é deitada (horizontal). */
    public RelatorioTabelaWeb vertical(boolean v) {
        vertical = v;
        largura = v ? 555 : 802;
        return this;
    }

    public RelatorioTabelaWeb filtro(String f) {
        this.filtro = f == null ? "" : pdf(f);
        return this;
    }

    public RelatorioTabelaWeb coluna(Coluna c) {
        colunas.add(c);
        return this;
    }

    public RelatorioTabelaWeb kpi(String rotulo, String valor, String nota, String cor) {
        kpis.add(new Kpi(rotulo, valor, nota, cor));
        return this;
    }

    public RelatorioTabelaWeb resumo(Resumo r) {
        resumos.add(r);
        return this;
    }

    public RelatorioTabelaWeb linha(Map<String, ?> l) {
        linhas.add(l);
        return this;
    }

    /** Valores já formatados por campo, mostrados por baixo da coluna respectiva. */
    public RelatorioTabelaWeb totais(Map<String, String> t) {
        this.totais = t;
        return this;
    }

    /**
     * Segunda linha em cada registo: o texto de campoSituacao (a partir da
     * coluna colunaSituacao), colorido pelo inteiro de campoCor (1 verde, 2
     * vermelho, 3 laranja, 4 roxo, 5 cinzento), e o de campoInfo (a partir da
     * coluna colunaInfo) em cinzento itálico.
     */
    public RelatorioTabelaWeb segundaLinha(String campoSituacao, int colunaSituacao, String campoCor, String campoInfo, int colunaInfo) {
        this.campoSituacao = campoSituacao;
        this.colunaSituacao = colunaSituacao;
        this.campoCor = campoCor;
        this.campoInfo = campoInfo;
        this.colunaInfo = colunaInfo;
        return this;
    }

    /**
     * Quadro de conferência a seguir aos totais. Cada linha: {texto, valor,
     * estilo, cor}; estilo "t" = linha de total (negrito, com traço por cima),
     * "s" = parcela (recuada, cinzenta), "" = normal. A nota (styled) vai por baixo.
     */
    public RelatorioTabelaWeb conferencia(String titulo, List<String[]> linhas, String nota) {
        this.conferenciaTitulo = titulo;
        this.conferenciaLinhas.clear();
        this.conferenciaLinhas.addAll(linhas);
        this.conferenciaNota = nota;
        return this;
    }

    /**
     * Fundo de cor nos registos em que o campo (Boolean) é verdadeiro, por cima
     * do zebrado (ex.: documentos vencidos a âmbar). A explicação entra na
     * legenda, só se algum registo estiver destacado.
     */
    public RelatorioTabelaWeb destaque(String campoBoolean, String corFundo, String textoLegenda) {
        this.campoDestaque = campoBoolean;
        this.corDestaque = corFundo;
        this.legendaDestaque = textoLegenda;
        return this;
    }

    /** Texto com marcação "styled" do Jasper (ex.: &lt;b&gt;, &lt;style forecolor=...&gt;). */
    public RelatorioTabelaWeb legenda(String l) {
        this.legenda = l;
        return this;
    }

    /** Dados da empresa, logótipo, etc. (EMPRESA_NOME, EMPRESA_NIF, EMPRESA_ENDERECO, EMPRESA_TELEFONE, EMPRESA_EMAIL). */
    public RelatorioTabelaWeb parametro(String nome, Object valor) {
        parametros.put(nome, valor);
        return this;
    }

    // =====================================================================
    public JasperPrint gerar() throws Exception {
        ajustarLarguras();
        juntarLegendaDestaque();
        String xml = jrxml();
        JasperReport jr = JasperCompileManager.compileReport(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        Map<String, Object> p = new HashMap<>(parametros);
        p.put(JRParameter.REPORT_LOCALE, new Locale("pt", "PT"));
        p.put("EMITIDO_EM", new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
        p.put("SOFTWARE", DVML.NAME_SOFTWARE + " " + DVML.VERSION_SOFTWARE);
        File logo = new File(DVML.CAMINHO_REPORT + "logo_dvml.png");
        p.put("LOGO", logo.exists() ? logo.getPath() : null);
        File fundo = new File(DVML.CAMINHO_REPORT + "fundo.png");
        p.put("FUNDO", fundo.exists() ? fundo.getPath() : null);
        p.put("FILTRO", filtro);
        for (int i = 0; i < resumos.size(); i++) {
            List<Map<String, ?>> rl = new ArrayList<>();
            for (String[] l : resumos.get(i).linhas) {
                Map<String, Object> m = new HashMap<>();
                for (int j = 0; j < l.length; j++) {
                    m.put("r" + j, l[j]);
                }
                rl.add(m);
            }
            p.put("DS_R" + i, new JRMapCollectionDataSource(rl));
        }
        return JasperFillManager.fillReport(jr, p, new JRMapCollectionDataSource(linhas));
    }

    /** A explicação do destaque vai para a legenda se houver registos destacados. */
    private void juntarLegendaDestaque() {
        if (campoDestaque == null || legendaDestaque == null || legendaDestaqueJunta) {
            return;
        }
        for (Map<String, ?> l : linhas) {
            if (Boolean.TRUE.equals(l.get(campoDestaque))) {
                legenda = (legenda == null || legenda.isEmpty() ? "" : legenda + "\n") + legendaDestaque;
                legendaDestaqueJunta = true;
                return;
            }
        }
    }

    /** As colunas ocupam a largura toda (proporcionalmente). */
    private void ajustarLarguras() {
        int soma = 0;
        for (Coluna c : colunas) {
            soma += c.largura;
        }
        if (soma == largura || soma == 0) {
            return;
        }
        List<Coluna> novas = new ArrayList<>();
        int usado = 0;
        for (int i = 0; i < colunas.size(); i++) {
            Coluna c = colunas.get(i);
            int w = i == colunas.size() - 1 ? largura - usado : Math.round(c.largura * (float) largura / soma);
            usado += w;
            Coluna nc = new Coluna(c.titulo, c.campo, w, c.numero, c.negrito, c.cor);
            nc.inteiro = c.inteiro;
            novas.add(nc);
        }
        colunas.clear();
        colunas.addAll(novas);
    }

    // =====================================================================
    // JRXML
    // =====================================================================
    private String jrxml() {
        StringBuilder x = new StringBuilder();
        x.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
                .append("<jasperReport xmlns=\"http://jasperreports.sourceforge.net/jasperreports\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"")
                .append(" xsi:schemaLocation=\"http://jasperreports.sourceforge.net/jasperreports http://jasperreports.sourceforge.net/xsd/jasperreport.xsd\"")
                .append(" name=\"tabela_web\" language=\"java\" pageWidth=\"").append(largura + 40)
                .append("\" pageHeight=\"").append(vertical ? 842 : 595).append("\" orientation=\"").append(vertical ? "Portrait" : "Landscape")
                .append("\" columnWidth=\"").append(largura).append("\"")
                .append(" leftMargin=\"20\" rightMargin=\"20\" topMargin=\"18\" bottomMargin=\"18\" whenResourceMissingType=\"Empty\" isSummaryWithPageHeaderAndFooter=\"true\">\n");
        x.append("<style name=\"base\" isDefault=\"true\" fontName=\"SansSerif\" fontSize=\"7\"/>\n");
        x.append("<style name=\"zebra\" mode=\"Transparent\">");
        if (campoDestaque != null) {
            // antes do zebrado: o Jasper fica com o primeiro estilo condicional verdadeiro
            x.append("<conditionalStyle><conditionExpression><![CDATA[$F{").append(campoDestaque).append("} != null && $F{")
                    .append(campoDestaque).append("}.booleanValue()]]></conditionExpression><style mode=\"Opaque\" backcolor=\"")
                    .append(corDestaque == null ? "#FEF3C7" : corDestaque).append("\"/></conditionalStyle>");
        }
        x.append("<conditionalStyle><conditionExpression><![CDATA[$V{REPORT_COUNT} % 2 == 0]]></conditionExpression>")
                .append("<style mode=\"Opaque\" backcolor=\"#F1F5FB\"/></conditionalStyle></style>\n");
        if (campoSituacao != null) {
            // cor da situação pelo inteiro de campoCor
            String[] cores = {"#15803D", "#B91C1C", "#C2410C", "#7C3AED", "#6B7280"};
            x.append("<style name=\"sit\" fontName=\"SansSerif\" fontSize=\"7\" isBold=\"true\" forecolor=\"#1F2937\">");
            for (int i = 0; i < cores.length; i++) {
                x.append("<conditionalStyle><conditionExpression><![CDATA[$F{").append(campoCor).append("} != null && $F{")
                        .append(campoCor).append("} == ").append(i + 1).append("]]></conditionExpression><style forecolor=\"")
                        .append(cores[i]).append("\"/></conditionalStyle>");
            }
            x.append("</style>\n");
        }
        for (int i = 0; i < resumos.size(); i++) {
            x.append("<subDataset name=\"r").append(i).append("\">");
            for (int j = 0; j < resumos.get(i).cabecalhos.length; j++) {
                x.append("<field name=\"r").append(j).append("\" class=\"java.lang.String\"/>");
            }
            x.append("</subDataset>\n");
        }
        for (String p : new String[]{"EMPRESA_NOME", "EMPRESA_NIF", "EMPRESA_ENDERECO", "EMPRESA_TELEFONE", "EMPRESA_EMAIL",
            "LOGO", "FUNDO", "FILTRO", "EMITIDO_EM", "SOFTWARE"}) {
            x.append("<parameter name=\"").append(p).append("\" class=\"java.lang.String\"/>\n");
        }
        for (int i = 0; i < resumos.size(); i++) {
            x.append("<parameter name=\"DS_R").append(i).append("\" class=\"net.sf.jasperreports.engine.JRDataSource\"/>\n");
        }
        for (Coluna c : colunas) {
            x.append("<field name=\"").append(c.campo).append("\" class=\"")
                    .append(c.numero ? "java.lang.Double" : "java.lang.String").append("\"/>\n");
        }
        if (campoDestaque != null) {
            x.append("<field name=\"").append(campoDestaque).append("\" class=\"java.lang.Boolean\"/>\n");
        }
        boolean duasLinhas = campoSituacao != null;
        if (duasLinhas) {
            x.append("<field name=\"").append(campoSituacao).append("\" class=\"java.lang.String\"/>\n");
            x.append("<field name=\"").append(campoCor).append("\" class=\"java.lang.Integer\"/>\n");
            if (campoInfo != null) {
                x.append("<field name=\"").append(campoInfo).append("\" class=\"java.lang.String\"/>\n");
            }
        }

        // fundo (marca de água)
        x.append("<background><band height=\"").append(vertical ? 806 : 559).append("\"><image scaleImage=\"RetainShape\" hAlign=\"Center\" vAlign=\"Middle\" onErrorType=\"Blank\">")
                .append("<reportElement x=\"").append((largura - 310) / 2).append("\" y=\"").append(vertical ? 270 : 150).append("\" width=\"310\" height=\"260\"><printWhenExpression><![CDATA[$P{FUNDO} != null]]></printWhenExpression></reportElement>")
                .append("<imageExpression><![CDATA[$P{FUNDO}]]></imageExpression></image></band></background>\n");

        // título
        // ao alto: mais espaço para o filtro e no máximo 3 cartões por fila
        int porFila = vertical ? 3 : Math.max(1, kpis.size()), filas = (kpis.size() + porFila - 1) / porFila;
        int yKpis = vertical ? 72 : 58;
        int alturaTitulo = kpis.isEmpty() ? yKpis + 4 : yKpis + filas * 70;
        int xt = vertical ? 300 : 440, wt = largura - xt, wEmpresa = vertical ? 196 : 340;
        x.append("<title><band height=\"").append(alturaTitulo).append("\">\n");
        x.append("<image scaleImage=\"RetainShape\" hAlign=\"Left\" vAlign=\"Top\" onErrorType=\"Blank\"><reportElement x=\"0\" y=\"0\" width=\"90\" height=\"48\">")
                .append("<printWhenExpression><![CDATA[$P{LOGO} != null]]></printWhenExpression></reportElement><imageExpression><![CDATA[$P{LOGO}]]></imageExpression></image>\n");
        x.append(campoTexto(98, 2, wEmpresa, 15, "$P{EMPRESA_NOME}", 11, true, null, "Left", false));
        x.append(campoTexto(98, 17, wEmpresa, 30,
                "($P{EMPRESA_ENDERECO} == null ? \"\" : $P{EMPRESA_ENDERECO} + \"\\n\") + ($P{EMPRESA_NIF} == null || $P{EMPRESA_NIF}.isEmpty() ? \"\" : \"NIF: \" + $P{EMPRESA_NIF})"
                + " + ($P{EMPRESA_TELEFONE} == null || $P{EMPRESA_TELEFONE}.isEmpty() ? \"\" : \"   \\u00b7   Tel.: \" + $P{EMPRESA_TELEFONE})"
                + " + ($P{EMPRESA_EMAIL} == null || $P{EMPRESA_EMAIL}.isEmpty() ? \"\" : \"   \\u00b7   \" + $P{EMPRESA_EMAIL})", 8, false, null, "Left", true));
        // títulos compridos com letra menor, para caberem numa linha
        x.append(textoFixo(vertical ? xt : 420, 0, vertical ? wt : 382, 28, titulo, vertical ? 14 : titulo.length() > 26 ? 16 : 20, true, corTitulo, "Right", true));
        x.append(campoTexto(xt, 28, wt, vertical ? 24 : 12, "$P{FILTRO}", 8, true, "#1D4ED8", "Right", true));
        x.append(campoTexto(xt, vertical ? 54 : 41, wt, 10, "\"Emitido em \" + $P{EMITIDO_EM}", 7, false, "#4B5563", "Right", false).replace("<reportElement ", "<reportElement positionType=\"Float\" "));
        if (!kpis.isEmpty()) {
            int gap = 8;
            for (int i = 0; i < kpis.size(); i++) {
                Kpi k = kpis.get(i);
                int n = Math.min(porFila, kpis.size() - i / porFila * porFila);
                int w = (largura - gap * (n - 1)) / n;
                int xk = i % porFila * (w + gap), yk = yKpis + i / porFila * 70;
                String cor = k.cor == null ? "#2584EB" : k.cor;
                x.append("<rectangle radius=\"6\"><reportElement positionType=\"Float\" x=\"").append(xk).append("\" y=\"").append(yk).append("\" width=\"").append(w)
                        .append("\" height=\"62\" backcolor=\"").append(clara(cor)).append("\"/><graphicElement><pen lineWidth=\"0.0\"/></graphicElement></rectangle>\n");
                x.append("<rectangle><reportElement positionType=\"Float\" x=\"").append(xk).append("\" y=\"").append(yk).append("\" width=\"").append(w)
                        .append("\" height=\"4\" backcolor=\"").append(cor).append("\"/><graphicElement><pen lineWidth=\"0.0\"/></graphicElement></rectangle>\n");
                x.append(textoFixo(xk + 10, yk + 10, w - 16, 12, k.rotulo, 8, true, "#475569", "Left"));
                x.append(textoFixo(xk + 10, yk + 24, w - 16, 20, k.valor, 14, true, cor, "Left"));
                x.append(textoFixo(xk + 10, yk + 46, w - 16, 10, k.nota == null ? "" : k.nota, 7, false, "#64748B", "Left"));
            }
        }
        x.append("</band></title>\n");

        // cabeçalho da tabela
        x.append("<columnHeader><band height=\"17\">");
        x.append("<rectangle><reportElement x=\"0\" y=\"0\" width=\"").append(largura).append("\" height=\"17\" backcolor=\"#0F2E5A\"/><graphicElement><pen lineWidth=\"0.0\"/></graphicElement></rectangle>");
        int cx = 0;
        for (Coluna c : colunas) {
            x.append(textoFixo(cx + 3, 0, c.largura - 6, 17, c.titulo, 7, true, "#FFFFFF", c.numero ? "Right" : "Left", true));
            cx += c.largura;
        }
        x.append("</band></columnHeader>\n");

        // detalhe
        int alturaLinha = duasLinhas ? 22 : 14;
        x.append("<detail><band height=\"").append(alturaLinha).append("\">");
        x.append("<frame><reportElement style=\"zebra\" stretchType=\"RelativeToBandHeight\" x=\"0\" y=\"0\" width=\"").append(largura).append("\" height=\"")
                .append(alturaLinha).append("\"/></frame>");
        x.append("<line><reportElement positionType=\"FixRelativeToBottom\" x=\"0\" y=\"").append(alturaLinha - 1)
                .append("\" width=\"").append(largura).append("\" height=\"1\" forecolor=\"#E2E8F0\"/></line>");
        if (duasLinhas) {
            int xs = xColuna(colunaSituacao), xi = campoInfo == null ? largura : xColuna(colunaInfo);
            x.append("<textField isStretchWithOverflow=\"true\"><reportElement style=\"sit\" positionType=\"Float\" x=\"").append(xs + 3)
                    .append("\" y=\"11\" width=\"").append(xi - xs - 6).append("\" height=\"10\"/>")
                    .append("<textFieldExpression><![CDATA[\"\\u25cf \" + $F{").append(campoSituacao).append("}]]></textFieldExpression></textField>");
            if (campoInfo != null) {
                x.append("<textField isStretchWithOverflow=\"true\"><reportElement positionType=\"Float\" x=\"").append(xi + 3)
                        .append("\" y=\"11\" width=\"").append(largura - xi - 6).append("\" height=\"10\" forecolor=\"#64748B\"/>")
                        .append("<textElement><font size=\"7\" isItalic=\"true\"/></textElement>")
                        .append("<textFieldExpression><![CDATA[$F{").append(campoInfo).append("}]]></textFieldExpression></textField>");
            }
        }
        cx = 0;
        for (Coluna c : colunas) {
            x.append("<textField").append(duasLinhas ? "" : " isStretchWithOverflow=\"true\"")
                    .append(c.numero ? " pattern=\"" + (c.inteiro ? "#,##0" : "#,##0.00") + "\" isBlankWhenNull=\"true\"" : "").append(">")
                    .append("<reportElement x=\"").append(cx + 3).append("\" y=\"1\" width=\"").append(c.largura - 6).append("\" height=\"")
                    .append(duasLinhas ? 10 : 12).append("\"")
                    .append(c.cor != null ? " forecolor=\"" + c.cor + "\"" : "").append("/>")
                    .append("<textElement textAlignment=\"").append(c.numero ? "Right" : "Left").append("\" verticalAlignment=\"Middle\">")
                    .append("<font size=\"7\" isBold=\"").append(c.negrito).append("\"/></textElement>")
                    .append("<textFieldExpression><![CDATA[$F{").append(c.campo).append("}]]></textFieldExpression></textField>");
            cx += c.largura;
        }
        x.append("</band></detail>\n");

        // rodapé
        x.append("<pageFooter><band height=\"24\">");
        x.append("<line><reportElement x=\"0\" y=\"2\" width=\"").append(largura).append("\" height=\"1\" forecolor=\"#94A3B8\"/></line>");
        x.append(campoTexto(0, 5, largura - 202, 10, "$P{EMPRESA_NOME} + ($P{EMPRESA_NIF} == null || $P{EMPRESA_NIF}.isEmpty() ? \"\" : \" \\u00b7 NIF \" + $P{EMPRESA_NIF})", 7, true, null, "Left", false));
        x.append(textoFixo(0, 14, vertical ? 240 : 400, 9, titulo, 6, false, "#64748B", "Left"));
        x.append(campoTexto(vertical ? 250 : 400, 14, vertical ? 170 : 260, 9, "\"Processado por \" + $P{SOFTWARE}", 6, false, "#64748B", "Left", false));
        x.append(campoTexto(largura - 125, 5, 100, 12, "\"P\\u00e1g. \" + $V{PAGE_NUMBER} + \" de\"", 8, false, null, "Right", false));
        x.append("<textField evaluationTime=\"Report\"><reportElement x=\"").append(largura - 25).append("\" y=\"5\" width=\"25\" height=\"12\"/><textElement><font size=\"8\"/></textElement>")
                .append("<textFieldExpression><![CDATA[\" \" + $V{PAGE_NUMBER}]]></textFieldExpression></textField>");
        x.append("</band></pageFooter>\n");

        // resumo final
        x.append("<summary><band height=\"").append(alturaResumo()).append("\" splitType=\"Prevent\">");
        int y = 0;
        if (totais != null && !totais.isEmpty()) {
            x.append("<rectangle><reportElement x=\"0\" y=\"0\" width=\"").append(largura).append("\" height=\"16\" backcolor=\"#E2E8F0\"/><graphicElement><pen lineWidth=\"0.0\"/></graphicElement></rectangle>");
            x.append("<line><reportElement x=\"0\" y=\"0\" width=\"").append(largura).append("\" height=\"1\" forecolor=\"#0F2E5A\"/></line>");
            cx = 0;
            for (Coluna c : colunas) {
                String v = totais.get(c.campo);
                if (v != null) {
                    x.append(textoFixo(cx + 3, 0, c.largura - 6, 16, v, 7, true, "#0F2E5A", c.numero ? "Right" : "Left", true));
                }
                cx += c.largura;
            }
            y = 26;
        }
        if (conferenciaTitulo != null) {
            int h = alturaConferencia();
            x.append("<rectangle radius=\"4\"><reportElement x=\"0\" y=\"").append(y).append("\" width=\"").append(largura).append("\" height=\"").append(h - 8)
                    .append("\" backcolor=\"#F8FAFC\" forecolor=\"#CBD5E1\"/><graphicElement><pen lineWidth=\"0.75\"/></graphicElement></rectangle>");
            x.append(textoFixo(10, y + 4, 600, 14, conferenciaTitulo, 10, true, "#0F2E5A", "Left"));
            int yy = y + 20, fim = Math.min(570, largura - 10); // onde acabam os valores
            for (String[] l : conferenciaLinhas) {
                String estilo = l.length > 2 && l[2] != null ? l[2] : "";
                boolean total = estilo.equals("t"), parcela = estilo.equals("s");
                String cor = l.length > 3 && l[3] != null ? l[3] : (parcela ? "#64748B" : "#1F2937");
                if (total) {
                    x.append("<line><reportElement x=\"10\" y=\"").append(yy).append("\" width=\"").append(fim - 10).append("\" height=\"1\" forecolor=\"#94A3B8\"/></line>");
                }
                x.append(textoFixo(parcela ? 30 : 10, yy, fim - 100 - (parcela ? 50 : 30), 12, l[0], 8, total, cor, "Left", true));
                x.append(textoFixo(fim - 100, yy, 100, 12, l.length > 1 ? l[1] : "", 8, !parcela, cor, "Right", true));
                yy += 12;
            }
            if (conferenciaNota != null && !conferenciaNota.isEmpty()) {
                x.append("<staticText><reportElement x=\"10\" y=\"").append(yy + 3).append("\" width=\"").append(largura - 20).append("\" height=\"").append(vertical ? 30 : 20).append("\" forecolor=\"#475569\"/>")
                        .append("<textElement markup=\"styled\"><font size=\"7\" isItalic=\"true\"/></textElement><text><![CDATA[")
                        .append(pdf(conferenciaNota)).append("]]></text></staticText>");
            }
            y += h;
        }
        // quadros de resumo: dois por fila
        int colunaX = 0, filaY = y, filaAltura = 0;
        for (int i = 0; i < resumos.size(); i++) {
            Resumo r = resumos.get(i);
            int lq = vertical ? 271 : 392;
            if (i % 2 == 0) {
                colunaX = 0;
                filaY += filaAltura;
                filaAltura = 0;
            } else {
                colunaX = vertical ? 284 : 410;
            }
            int yy = filaY;
            x.append(textoFixo(colunaX, yy, lq, 14, r.titulo, 10, true, "#0F2E5A", "Left"));
            yy += 16;
            x.append("<rectangle><reportElement x=\"").append(colunaX).append("\" y=\"").append(yy).append("\" width=\"").append(lq)
                    .append("\" height=\"13\" backcolor=\"#E2E8F0\"/><graphicElement><pen lineWidth=\"0.0\"/></graphicElement></rectangle>");
            int[] ws = escalar(r.larguras, lq);
            int rx = colunaX;
            for (int j = 0; j < r.cabecalhos.length; j++) {
                x.append(textoFixo(rx + 4, yy, ws[j] - 8, 13, r.cabecalhos[j], 7, true, "#1F2937", r.numeros[j] ? "Right" : "Left", true));
                rx += ws[j];
            }
            yy += 13;
            x.append("<componentElement><reportElement x=\"").append(colunaX).append("\" y=\"").append(yy).append("\" width=\"").append(lq).append("\" height=\"13\"/>")
                    .append("<jr:list xmlns:jr=\"http://jasperreports.sourceforge.net/jasperreports/components\" xsi:schemaLocation=\"http://jasperreports.sourceforge.net/jasperreports/components http://jasperreports.sourceforge.net/xsd/components.xsd\" printOrder=\"Vertical\">")
                    .append("<datasetRun subDataset=\"r").append(i).append("\"><dataSourceExpression><![CDATA[$P{DS_R").append(i).append("}]]></dataSourceExpression></datasetRun>")
                    .append("<jr:listContents height=\"13\" width=\"").append(lq).append("\">")
                    .append("<line><reportElement x=\"0\" y=\"12\" width=\"").append(lq).append("\" height=\"1\" forecolor=\"#E2E8F0\"/></line>");
            rx = 0;
            for (int j = 0; j < r.cabecalhos.length; j++) {
                x.append("<textField isStretchWithOverflow=\"true\"><reportElement x=\"").append(rx + 4).append("\" y=\"0\" width=\"").append(ws[j] - 8)
                        .append("\" height=\"13\"/><textElement textAlignment=\"").append(r.numeros[j] ? "Right" : "Left")
                        .append("\" verticalAlignment=\"Middle\"><font size=\"7\" isBold=\"").append(j == 0).append("\"/></textElement>")
                        .append("<textFieldExpression><![CDATA[$F{r").append(j).append("}]]></textFieldExpression></textField>");
                rx += ws[j];
            }
            x.append("</jr:listContents></jr:list></componentElement>");
            filaAltura = Math.max(filaAltura, 16 + 13 + 13 + 14);
        }
        y = filaY + filaAltura;
        if (legenda != null && !legenda.isEmpty()) {
            x.append("<staticText><reportElement positionType=\"Float\" x=\"0\" y=\"").append(y + 4).append("\" width=\"").append(largura).append("\" height=\"14\" forecolor=\"#0F2E5A\"/>")
                    .append("<textElement><font size=\"9\" isBold=\"true\"/></textElement><text><![CDATA[Legenda]]></text></staticText>");
            x.append("<staticText><reportElement positionType=\"Float\" x=\"0\" y=\"").append(y + 18).append("\" width=\"").append(largura).append("\" height=\"").append(vertical ? 66 : 40).append("\"/>")
                    .append("<textElement markup=\"styled\"><font size=\"7\"/></textElement><text><![CDATA[").append(pdf(legenda)).append("]]></text></staticText>");
        }
        x.append("</band></summary>\n");
        x.append("</jasperReport>\n");
        return x.toString();
    }

    /** Posição x (início) da coluna de índice i. */
    private int xColuna(int i) {
        int x = 0;
        for (int k = 0; k < i && k < colunas.size(); k++) {
            x += colunas.get(k).largura;
        }
        return x;
    }

    private int alturaResumo() {
        int h = totais != null && !totais.isEmpty() ? 26 : 0;
        h += alturaConferencia();
        h += ((resumos.size() + 1) / 2) * (16 + 13 + 13 + 14);
        if (legenda != null && !legenda.isEmpty()) {
            h += vertical ? 88 : 62;
        }
        return Math.max(20, h + 6);
    }

    private int alturaConferencia() {
        if (conferenciaTitulo == null) {
            return 0;
        }
        return 20 + conferenciaLinhas.size() * 12 + (conferenciaNota == null || conferenciaNota.isEmpty() ? 4 : vertical ? 36 : 26) + 10;
    }

    private static int[] escalar(int[] ws, int total) {
        int soma = 0;
        for (int w : ws) {
            soma += w;
        }
        int[] r = new int[ws.length];
        int usado = 0;
        for (int i = 0; i < ws.length; i++) {
            r[i] = i == ws.length - 1 ? total - usado : Math.round(ws[i] * (float) total / soma);
            usado += r[i];
        }
        return r;
    }

    private static String textoFixo(int x, int y, int w, int h, String texto, int tam, boolean negrito, String cor, String alinhamento) {
        return textoFixo(x, y, w, h, texto, tam, negrito, cor, alinhamento, false);
    }

    private static String textoFixo(int x, int y, int w, int h, String texto, int tam, boolean negrito, String cor,
            String alinhamento, boolean meio) {
        return "<staticText><reportElement x=\"" + x + "\" y=\"" + y + "\" width=\"" + w + "\" height=\"" + h + "\""
                + (cor != null ? " forecolor=\"" + cor + "\"" : "") + "/>"
                + "<textElement textAlignment=\"" + alinhamento + "\"" + (meio ? " verticalAlignment=\"Middle\"" : "") + ">"
                + "<font size=\"" + tam + "\" isBold=\"" + negrito + "\"/></textElement>"
                + "<text><![CDATA[" + (texto == null ? "" : pdf(texto).replace("]]>", "] ]>")) + "]]></text></staticText>\n";
    }

    /** A letra do PDF (Helvetica) não tem o sinal "−" (U+2212): sai em branco. Passa a hífen. */
    private static String pdf(String s) {
        return s == null ? null : s.replace('−', '-');
    }

    private static String campoTexto(int x, int y, int w, int h, String expressao, int tam, boolean negrito, String cor,
            String alinhamento, boolean estica) {
        return "<textField" + (estica ? " isStretchWithOverflow=\"true\"" : "") + "><reportElement x=\"" + x + "\" y=\"" + y + "\" width=\"" + w
                + "\" height=\"" + h + "\"" + (cor != null ? " forecolor=\"" + cor + "\"" : "") + "/>"
                + "<textElement textAlignment=\"" + alinhamento + "\"><font size=\"" + tam + "\" isBold=\"" + negrito + "\"/></textElement>"
                + "<textFieldExpression><![CDATA[" + expressao + "]]></textFieldExpression></textField>\n";
    }

    /** Versão muito clara da cor (fundo dos cartões). */
    private static String clara(String hex) {
        try {
            int r = Integer.parseInt(hex.substring(1, 3), 16), g = Integer.parseInt(hex.substring(3, 5), 16),
                    b = Integer.parseInt(hex.substring(5, 7), 16);
            r = r + (255 - r) * 9 / 10;
            g = g + (255 - g) * 9 / 10;
            b = b + (255 - b) * 9 / 10;
            return String.format("#%02X%02X%02X", r, g, b);
        } catch (Exception e) {
            return "#F8FAFC";
        }
    }
}
