package rh.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.LuminanceSource;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.common.GlobalHistogramBinarizer;
import com.google.zxing.common.HybridBinarizer;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;

/**
 * Lê o BI ou o passaporte para preencher a ficha (modelo do SysKitandaEscolar,
 * pacote motorbi). O QR do verso do BI, em foto ou PDF, e as duas linhas do
 * fundo do passaporte são lidos aqui, sem internet; a frente do BI também, com
 * o LeitorTexto. O serviço bi-extractor (IA) é o último recurso, e só se
 * estiver em tb_configuracao_bi.
 */
final class LeitorDocumento {

    static final String BI = "Bilhete de Idêntidade", PASSAPORTE = "Passaporte";
    static final Pattern NUMERO_BI = Pattern.compile("\\d{9}[A-Z]{2}\\d{3}");
    private static final int MAX_PAGINAS = 6;
    private static final float MAX_LADO = 4000;

    /** O que se conseguiu ler; o que falta fica null. */
    static final class Documento {

        String tipo, numero, nome, sexo, estadoCivil, morada;
        LocalDate nascimento, emissao, validade;
        /** Lido de letras impressas (e não de um QR): pode ter letras trocadas. */
        boolean porTexto;
        /** Os campos em que as várias leituras não concordaram. */
        final List<String> duvidas = new ArrayList<>();
        boolean porIA;

        boolean vazio() {
            return numero == null && nome == null && nascimento == null;
        }
    }

    private LeitorDocumento() {
    }

    // =====================================================================
    // FOTO OU PDF -> QR
    // =====================================================================
    /** Texto do QR do ficheiro, ou null se não houver nenhum que se leia. */
    static String qr(File f) throws IOException {
        for (BufferedImage img : imagens(f)) {
            String s = qr(img);
            if (s != null) {
                return s;
            }
        }
        return null;
    }

    static List<BufferedImage> imagens(File f) throws IOException {
        if (f.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            return doPdf(f);
        }
        BufferedImage i = ImageIO.read(f);
        if (i == null) {
            throw new IOException("Não consigo abrir " + f.getName() + ". Use uma foto JPG ou PNG, ou um PDF.");
        }
        return Collections.singletonList(i);
    }

    /** Cada página desenhada inteira, como se vê: serve para qualquer maneira de gravar a digitalização. */
    private static List<BufferedImage> doPdf(File f) throws IOException {
        List<BufferedImage> l = new ArrayList<>();
        try (PDDocument pdf = PDDocument.load(f)) {
            PDFRenderer r = new PDFRenderer(pdf);
            for (int i = 0; i < Math.min(pdf.getNumberOfPages(), MAX_PAGINAS); i++) {
                PDRectangle c = pdf.getPage(i).getCropBox();
                // 300 pontos por polegada, sem passar de MAX_LADO nas páginas enormes
                float escala = Math.min(300 / 72f, MAX_LADO / Math.max(c.getWidth(), c.getHeight()));
                l.add(r.renderImage(i, escala, ImageType.RGB));
            }
        } catch (InvalidPasswordException e) {
            throw new IOException("O PDF " + f.getName() + " está protegido com palavra-passe.");
        } catch (IOException e) {
            throw new IOException("Não consigo abrir " + f.getName() + ": está estragado ou não é um PDF.", e);
        }
        return l;
    }

    static String qr(BufferedImage img) {
        int maior = Math.max(img.getWidth(), img.getHeight());
        String s = descodificar(img);
        for (int alvo : new int[]{1600, 1000}) {
            if (s == null && maior > alvo * 1.2) {
                s = descodificar(recorte(img, 0, 0, img.getWidth(), img.getHeight(), (double) alvo / maior));
            }
        }
        if (s == null && maior < 700) {
            s = descodificar(recorte(img, 0, 0, img.getWidth(), img.getHeight(), 2));
        }
        // cartão pequeno numa folha A4: procura por partes, ampliadas
        int w = img.getWidth() / 2, h = img.getHeight() / 2;
        for (int i = 0; i < 9 && s == null && maior >= 700; i++) {
            s = descodificar(recorte(img, i % 3 * w / 2, i / 3 * h / 2, w, h, Math.min(2, 2400.0 / Math.max(w, h))));
        }
        return s;
    }

    private static String descodificar(BufferedImage img) {
        Map<DecodeHintType, Object> dicas = new EnumMap<>(DecodeHintType.class);
        dicas.put(DecodeHintType.POSSIBLE_FORMATS, Collections.singletonList(BarcodeFormat.QR_CODE));
        dicas.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
        int w = img.getWidth(), h = img.getHeight();
        LuminanceSource fonte = new RGBLuminanceSource(w, h, img.getRGB(0, 0, w, h, null, 0, w));
        for (BinaryBitmap b : new BinaryBitmap[]{new BinaryBitmap(new HybridBinarizer(fonte)), new BinaryBitmap(new GlobalHistogramBinarizer(fonte))}) {
            try {
                String s = new MultiFormatReader().decode(b, dicas).getText();
                if (s != null && !s.trim().isEmpty()) {
                    return s.trim();
                }
            } catch (NotFoundException e) {
                // tenta a combinação seguinte
            }
        }
        return null;
    }

    private static BufferedImage recorte(BufferedImage img, int x, int y, int w, int h, double escala) {
        BufferedImage n = new BufferedImage(Math.max(1, (int) (w * escala)), Math.max(1, (int) (h * escala)), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = n.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(img, 0, 0, n.getWidth(), n.getHeight(), x, y, x + w, y + h, null);
        g.dispose();
        return n;
    }

    /** O ficheiro para guardar na ficha: fotografias acima do limite são reduzidas. */
    static byte[] paraGuardar(File f, int maximo) throws IOException {
        if (f.length() <= maximo) {
            return Files.readAllBytes(f.toPath());
        }
        if (f.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new IOException("O PDF tem mais de 5 MB. Digitalize-o com menos resolução.");
        }
        BufferedImage i = imagens(f).get(0);
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        ImageIO.write(recorte(i, 0, 0, i.getWidth(), i.getHeight(), Math.min(1, 2200.0 / Math.max(i.getWidth(), i.getHeight()))), "jpg", o);
        return o.toByteArray();
    }

    // =====================================================================
    // TEXTO -> DADOS
    // =====================================================================
    private static final String[][] CHAVES = {
        {"nome", "nome", "nome completo", "full name", "fullname"},
        {"numero", "bi", "numero bi", "num bi", "n bi", "no bi", "numero do bi", "bilhete", "id number", "idnumber", "n identificacao", "n identidade", "numero"},
        {"morada", "morada", "endereco", "residencia", "address"},
        {"nascimento", "data nascimento", "data de nascimento", "nascimento", "date of birth"},
        {"sexo", "sexo", "genero", "gender"},
        {"civil", "estado civil", "marital status"},
        {"emissao", "data emissao", "data de emissao", "emitido em", "emissao", "issued on"},
        {"validade", "validade", "valido ate", "data de validade", "data validade", "valid until"}};
    private static final Set<String> PROVINCIAS = new HashSet<>(Arrays.asList("BENGO", "BENGUELA", "BIE", "CABINDA", "CUANDO CUBANGO", "CUANDO", "CUBANGO",
            "CUANZA NORTE", "CUANZA SUL", "KWANZA NORTE", "KWANZA SUL", "KUANDO KUBANGO", "CUNENE", "HUAMBO", "HUILA", "ICOLO E BENGO", "LUANDA", "LUNDA NORTE",
            "LUNDA SUL", "MALANJE", "MOXICO", "MOXICO LESTE", "NAMIBE", "UIGE", "ZAIRE"));
    private static final Pattern PAR = Pattern.compile("([\\p{L}\\d][\\p{L}\\d_º°. -]*?)[ \\t]*[=:][ \\t]*([^,;\\r\\n]+)");
    private static final Pattern DATA = Pattern.compile("(\\d{1,2})[/.-](\\d{1,2})[/.-](\\d{4})|(\\d{4})-(\\d{2})-(\\d{2}).*");
    private static final Pattern CIVIL = Pattern.compile("(SOLTEIR|CASAD|DIVORCIAD|VIUV|SEPARAD).{0,4}");

    /** Texto de um QR do BI ou as linhas do fundo de um passaporte; vazio() se não reconhecer nada. */
    static Documento interpretar(String texto) {
        String limpo = texto.trim();
        Documento d = limpo.contains("<") && !limpo.contains("{") ? passaporte(limpo) : null;
        if (d == null) {
            d = json(limpo);
        }
        if (d == null || d.vazio()) {
            Map<String, String> m = new LinkedHashMap<>();
            Matcher p = PAR.matcher(limpo);
            while (p.find()) {
                m.put(p.group(1), p.group(2));
            }
            d = deCampos(m);
        }
        return d.vazio() ? porLinhas(limpo) : d;
    }

    private static Documento json(String s) {
        int i = s.indexOf('{'), f = s.lastIndexOf('}');
        if (i < 0 || f <= i) {
            return null;
        }
        try {
            return deJson(new ObjectMapper().readTree(s.substring(i, f + 1)));
        } catch (IOException e) {
            return null; // não é JSON: tenta as outras formas
        }
    }

    private static Documento deJson(JsonNode n) {
        Map<String, String> m = new LinkedHashMap<>();
        n.fields().forEachRemaining(e -> {
            if (e.getValue().isValueNode() && !e.getValue().isNull()) {
                m.put(e.getKey(), e.getValue().asText());
            }
        });
        return deCampos(m);
    }

    private static Documento deCampos(Map<String, String> lido) {
        Map<String, String> m = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : lido.entrySet()) {
            String k = maiusculas(e.getKey()).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim();
            for (String[] c : CHAVES) {
                if (Arrays.asList(c).subList(1, c.length).contains(k) && !e.getValue().trim().isEmpty()) {
                    m.putIfAbsent(c[0], e.getValue().trim());
                }
            }
        }
        Documento d = new Documento();
        d.nome = nomeProprio(m.get("nome"));
        numero(d, m.get("numero"));
        d.morada = nomeProprio(m.get("morada"));
        d.nascimento = data(m.get("nascimento"));
        d.sexo = sexo(m.get("sexo"));
        d.estadoCivil = civil(m.get("civil"));
        d.emissao = data(m.get("emissao"));
        d.validade = data(m.get("validade"));
        return d;
    }

    /** O formato do BI: nome, número, província, nascimento, sexo, estado civil, emissão e validade, um por linha. */
    private static Documento porLinhas(String s) {
        Documento d = new Documento();
        List<String> nome = new ArrayList<>();
        List<LocalDate> datas = new ArrayList<>();
        boolean acabouNome = false;
        for (String l : s.split("[\\r\\n|;]+")) {
            l = l.trim();
            String m = maiusculas(l);
            LocalDate dt = data(l);
            boolean bi = NUMERO_BI.matcher(m.replaceAll("[\\s-]", "")).matches(), coisa = true;
            if (l.isEmpty()) {
                continue;
            }
            if (bi) {
                numero(d, l);
            } else if (dt != null) {
                datas.add(dt);
            } else if (sexo(l) != null && l.length() > 1) {
                d.sexo = sexo(l);
            } else if (CIVIL.matcher(m).matches()) {
                d.estadoCivil = civil(l);
            } else {
                coisa = PROVINCIAS.contains(m) && !nome.isEmpty() || !l.matches("[\\p{L}' .-]+");
            }
            if (coisa) {
                acabouNome = true;
            } else if (!acabouNome) {
                nome.add(l);
            }
        }
        if (d.numero == null) {
            return new Documento(); // sem número do BI, o texto pode ser de um QR qualquer
        }
        d.nome = nomeProprio(String.join(" ", nome));
        d.nascimento = datas.size() > 0 ? datas.get(0) : null;
        d.emissao = datas.size() > 1 ? datas.get(1) : null;
        d.validade = datas.size() > 2 ? datas.get(2) : null;
        return d;
    }

    // =====================================================================
    // FRENTE DO BI -> TEXTO -> DADOS
    // =====================================================================
    /** Lê as letras da frente do BI (ou as linhas do fundo do passaporte); null se não parecer um documento. */
    static Documento frente(File f) throws IOException {
        Documento melhor = null;
        for (BufferedImage img : imagens(f)) {
            Documento d = frente(img);
            if (d != null && (melhor == null || pontos(d) > pontos(melhor))) {
                melhor = d;
            }
        }
        return melhor;
    }

    /** Lê a mesma imagem em vários tamanhos e fica, campo a campo, com o valor que mais se repete. */
    private static Documento frente(BufferedImage original) throws IOException {
        List<Documento> lidos = new ArrayList<>();
        int volta = 0, melhor = 0;
        for (int graus : new int[]{0, 90, 270, 180}) { // fotografia de lado ou de pernas para o ar
            Documento d = deTexto(LeitorTexto.ler(rodada(original, graus, 2400), LeitorTexto.PAGINA));
            if (pontos(d) > melhor) {
                melhor = pontos(d);
                volta = graus;
                lidos.clear();
                lidos.add(d);
            }
            if (melhor >= 3 || PASSAPORTE.equals(d.tipo)) {
                break;
            }
        }
        if (melhor == 0) {
            return null;
        }
        if (PASSAPORTE.equals(lidos.get(0).tipo)) {
            return lidos.get(0); // os dígitos de controlo já confirmam
        }
        int[][] outras = {{1700, LeitorTexto.PAGINA}, {3500, LeitorTexto.PAGINA}, {2900, LeitorTexto.COLUNA}, {4400, LeitorTexto.PAGINA}, {2100, LeitorTexto.COLUNA}};
        Documento d = escolher(lidos);
        for (int i = 0; i < outras.length && !(pontos(d) == 7 && d.duvidas.isEmpty()); i++) {
            Documento n = deTexto(LeitorTexto.ler(rodada(original, volta, outras[i][0]), outras[i][1]));
            if (!PASSAPORTE.equals(n.tipo)) {
                lidos.add(n);
                d = escolher(lidos);
            }
        }
        d.porTexto = true;
        return pontos(d) >= 3 ? d : null;
    }

    private static Documento escolher(List<Documento> l) {
        Documento d = new Documento();
        d.numero = votos(l, x -> x.numero, "o número", d);
        d.tipo = d.numero == null ? null : BI;
        d.nome = votos(l, x -> x.nome, "o nome", d);
        d.nascimento = votos(l, x -> x.nascimento, "a data de nascimento", d);
        d.sexo = votos(l, x -> x.sexo, null, d);
        d.estadoCivil = votos(l, x -> x.estadoCivil, null, d);
        d.emissao = votos(l, x -> x.emissao, "a data de emissão", d);
        d.validade = votos(l, x -> x.validade, "a validade", d);
        d.morada = votos(l, x -> x.morada, null, d);
        return d;
    }

    /** O valor mais repetido; se só uma leitura o deu, ou se outro teve os mesmos votos, fica em dúvida. */
    private static <T> T votos(List<Documento> l, java.util.function.Function<Documento, T> campo, String nome, Documento d) {
        Map<T, Integer> m = new LinkedHashMap<>();
        l.stream().map(campo).filter(java.util.Objects::nonNull).forEach(v -> m.merge(v, 1, Integer::sum));
        T melhor = null;
        for (T v : m.keySet()) {
            melhor = melhor == null || m.get(v) > m.get(melhor) ? v : melhor;
        }
        if (nome != null && melhor != null) {
            int n = m.get(melhor);
            if (n < 2 || Collections.frequency(m.values(), n) > 1) {
                d.duvidas.add(nome);
            }
        }
        return melhor;
    }

    private static BufferedImage rodada(BufferedImage img, int graus, int lado) {
        int w = img.getWidth(), h = img.getHeight();
        BufferedImage n = recorte(img, 0, 0, w, h, Math.min(3, (double) lado / Math.max(w, h)));
        if (graus == 0) {
            return n;
        }
        w = n.getWidth();
        h = n.getHeight();
        BufferedImage r = new BufferedImage(graus == 180 ? w : h, graus == 180 ? h : w, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = r.createGraphics();
        g.translate(r.getWidth() / 2.0, r.getHeight() / 2.0);
        g.rotate(Math.toRadians(graus));
        g.drawImage(n, -w / 2, -h / 2, null);
        g.dispose();
        return r;
    }

    private static int pontos(Documento d) {
        int n = 0;
        for (Object o : new Object[]{d.numero, d.nome, d.nascimento, d.emissao, d.validade, d.sexo, d.estadoCivil}) {
            n += o == null ? 0 : 1;
        }
        return n;
    }

    /** Os rótulos impressos na frente, com folga para letras mal lidas. */
    private static final String[][] ROTULOS = {
        {"nome", "NOME\\s+COMP\\w*|NOME(?=\\s*:)"},
        {"", "FI\\w{0,3}A[CG]\\w*|REP[UO]BLICA|CIDAD\\w+\\s+NACI\\w*|ALTURA(?:\\s*\\(?M\\)?)?"},
        {"numero", "(?:BILHETE\\s+DE\\s+)?IDENTIDADE\\s*N\\S{0,2}(?=[\\s:])"},
        {"morada", "RES[I1L]D[EA]NC\\w*"},
        {"", "NATUR\\w*(?:\\s+DE)?|PROV[I1L]NC\\w*(?:\\s+DE)?"},
        {"nascimento", "DATA\\s+(?:DE\\s+)?NASC\\w*"},
        {"", "SEXO"},
        {"", "ESTADO\\s+C[I1L]V\\w*"},
        {"emissao", "EM[I1L]T[I1L]D\\w*(?:\\s+EM)?|DATA\\s+(?:DE\\s+)?EM[I1L]SS\\w*"},
        {"validade", "V[A4][L1I][I1L]D\\w*(?:\\s+AT\\w*)?"}};
    private static final Pattern NUMERO_LIDO = Pattern.compile("(?<![A-Z0-9])([0-9OQDILSBZ]{9})\\s?([A-Z01]{2})O?\\s?([0-9OQDILSBZ]{3})(?![A-Z0-9])");
    private static final Pattern DATA_LIDA = Pattern.compile("(?<![0-9])([0-9OIL]{2})\\s?[/.\\-|]\\s?([0-9OIL]{2})\\s?[/.\\-|]\\s?([0-9OIL]{4})(?![0-9])");

    static Documento deTexto(String lido) {
        Documento d = passaporteNoTexto(lido);
        if (d != null) {
            return d;
        }
        d = new Documento();
        // mesma posição nas duas: uma com acentos, para guardar, e outra sem, para procurar
        String t = java.text.Normalizer.normalize(lido, java.text.Normalizer.Form.NFC);
        StringBuilder sem = new StringBuilder();
        for (char c : t.toCharArray()) {
            String m = maiusculasSemCortar(String.valueOf(c));
            sem.append(m.length() == 1 ? m.charAt(0) : c);
        }
        String m = sem.toString();

        // onde começa e acaba cada rótulo; o valor vai até ao rótulo seguinte
        java.util.TreeMap<Integer, String[]> onde = new java.util.TreeMap<>();
        for (String[] r : ROTULOS) {
            Matcher x = Pattern.compile("(?<![A-Z])(?:" + r[1] + ")").matcher(m);
            while (x.find()) {
                onde.putIfAbsent(x.start(), new String[]{r[0], String.valueOf(x.end())});
            }
        }
        Map<String, String> v = new LinkedHashMap<>();
        boolean filiacao = false; // sem este rótulo, a linha a seguir ao nome pode já ser a do pai
        for (Map.Entry<Integer, String[]> e : onde.entrySet()) {
            Integer fim = onde.higherKey(e.getKey());
            int de = Integer.parseInt(e.getValue()[1]), ate = fim == null ? t.length() : fim;
            if ("nome".equals(e.getValue()[0]) && fim != null) {
                filiacao = m.startsWith("FI", fim);
            }
            if (!e.getValue()[0].isEmpty() && ate > de) {
                v.putIfAbsent(e.getValue()[0], t.substring(de, ate));
            }
        }

        Matcher n = NUMERO_LIDO.matcher(m);
        if (n.find()) {
            numero(d, algarismos(n.group(1)) + n.group(2).replace('0', 'O').replace('1', 'I') + algarismos(n.group(3)));
        }
        d.nome = nomeLido(v.get("nome"), filiacao ? 2 : 1);
        d.morada = moradaLida(v.get("morada"));
        // FEMININO e SOLTEIRA não se confundem com mais nada: procuram-se no texto todo
        Matcher x = Pattern.compile("(?<![A-Z])(FEM[I1L]N[I1L]NO|MASCUL[I1L]NO)").matcher(m);
        d.sexo = x.find() ? x.group(1).startsWith("F") ? "Feminino" : "Masculino" : null;
        x = Pattern.compile("(?<![A-Z])(SOLTEIR|CASAD|DIVORCIAD|VIUV|SEPARAD)[OA](?![A-Z])").matcher(m);
        d.estadoCivil = x.find() ? x.group(1) : null;
        // as três datas da frente, por ordem: nascimento, emissão e validade
        java.util.TreeSet<LocalDate> datas = new java.util.TreeSet<>();
        x = DATA_LIDA.matcher(m);
        while (x.find()) {
            LocalDate dt = data(x);
            if (dt != null) {
                datas.add(dt);
            }
        }
        if (datas.size() == 3) {
            d.nascimento = datas.pollFirst();
            d.emissao = datas.pollFirst();
            d.validade = datas.pollFirst();
        } else {
            d.nascimento = dataLida(v.get("nascimento"));
            d.emissao = dataLida(v.get("emissao"));
            d.validade = dataLida(v.get("validade"));
        }
        // datas fora de ordem são má leitura: antes em branco do que erradas
        LocalDate hoje = LocalDate.now();
        if (d.nascimento != null && (d.nascimento.isAfter(hoje) || d.nascimento.getYear() < 1900)) {
            d.nascimento = null;
        }
        if (d.emissao != null && (d.emissao.isAfter(hoje) || d.nascimento != null && !d.emissao.isAfter(d.nascimento))) {
            d.emissao = null;
        }
        if (d.validade != null && (d.emissao != null && !d.validade.isAfter(d.emissao) || d.nascimento != null && !d.validade.isAfter(d.nascimento))) {
            d.validade = null;
        }
        return d;
    }

    private static String maiusculasSemCortar(String s) {
        return java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "").toUpperCase(Locale.ROOT);
    }

    private static String algarismos(String s) {
        return s.replaceAll("[OQD]", "0").replaceAll("[IL]", "1").replace('S', '5').replace('B', '8').replace('Z', '2');
    }

    /** Só na linha do rótulo: na linha de baixo pode estar a data de outro. */
    private static LocalDate dataLida(String s) {
        Matcher x = DATA_LIDA.matcher(s == null ? "" : maiusculasSemCortar(s.split("[\\r\\n]", 2)[0]));
        return x.find() ? data(x) : null;
    }

    private static LocalDate data(Matcher x) {
        return data(algarismos(x.group(1)) + "/" + algarismos(x.group(2)) + "/" + algarismos(x.group(3)));
    }

    /** Só linhas de letras maiúsculas, que é como o nome vem impresso; o resto é sujidade do fundo. */
    private static String nomeLido(String s, int linhas) {
        List<String> l = new ArrayList<>();
        for (String x : s == null ? new String[0] : s.split("[\\r\\n]+")) {
            StringBuilder b = new StringBuilder();
            for (String p : x.replaceAll("[^\\p{L}' -]", " ").trim().split("\\s+")) {
                if (p.equals(p.toUpperCase(UiRH.PT)) && (p.length() > 1 || p.equals("E")) && p.matches(".*\\p{L}.*")) {
                    b.append(b.length() == 0 ? "" : " ").append(p);
                }
            }
            if (b.length() > 2) {
                l.add(b.toString());
            } else if (!l.isEmpty()) {
                break;
            }
            if (l.size() == linhas) {
                break;
            }
        }
        String n = String.join(" ", l);
        return n.contains(" ") ? nomeProprio(n) : null;
    }

    private static String moradaLida(String s) {
        List<String> l = new ArrayList<>();
        for (String x : s == null ? new String[0] : s.split("[\\r\\n]+")) {
            x = x.replaceAll("^[^\\p{L}\\d]+|[^\\p{L}\\d.)]+$", "");
            if (x.length() > 2 && l.size() < 3) {
                l.add(x);
            }
        }
        return nomeProprio(String.join(" ", l));
    }

    /** As duas linhas do fundo do passaporte no meio do texto lido, se os dígitos de controlo baterem certo. */
    private static Documento passaporteNoTexto(String lido) {
        String antes = null;
        for (String x : lido.toUpperCase(Locale.ROOT).split("[\\r\\n]+")) {
            String l = x.replaceAll("[«‹]", "<").replaceAll("[^A-Z0-9<]", "");
            if (antes != null && l.length() >= 40) {
                String a = (antes + String.join("", Collections.nCopies(44, "<"))).substring(0, 44);
                try {
                    if (l.length() == 44) {
                        return passaporte(a + l);
                    }
                } catch (IllegalArgumentException e) {
                    return null; // mal lido: é melhor copiar as linhas à mão
                }
            }
            antes = l.matches("P[A-Z<][A-Z]{3}[A-Z<]{10,}") ? l : null;
        }
        return null;
    }

    // --- passaporte: duas linhas de 44 caracteres (norma ICAO 9303)
    private static Documento passaporte(String s) {
        String junto = s.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9<]", "");
        int i = junto.indexOf("P");
        if (i < 0 || junto.length() - i != 88) {
            throw new IllegalArgumentException("As linhas do passaporte têm 44 caracteres cada uma, contando os sinais <.\nForam lidos " + junto.length() + " em vez de 88.");
        }
        String a = junto.substring(i, i + 44), b = junto.substring(i + 44);
        confere("número do passaporte", b.substring(0, 9), b.charAt(9));
        confere("data de nascimento", b.substring(13, 19), b.charAt(19));
        confere("validade", b.substring(21, 27), b.charAt(27));
        String[] n = a.substring(5).split("<<", 2);
        Documento d = new Documento();
        d.tipo = PASSAPORTE;
        d.numero = b.substring(0, 9).replace("<", "");
        d.nome = nomeProprio(((n.length > 1 ? n[1] : "") + " " + n[0]).replace('<', ' '));
        d.sexo = sexo(b.substring(20, 21));
        d.nascimento = curta(b.substring(13, 19), true);
        d.validade = curta(b.substring(21, 27), false);
        return d;
    }

    private static void confere(String oQue, String s, char digito) {
        int soma = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            soma += (c == '<' ? 0 : Character.isDigit(c) ? c - '0' : c - 'A' + 10) * new int[]{7, 3, 1}[i % 3];
        }
        if ((digito == '<' ? 0 : digito - '0') != soma % 10) {
            throw new IllegalArgumentException("O campo \"" + oQue + "\" não bate certo com o dígito de controlo.\nConfira a segunda linha com o passaporte.");
        }
    }

    private static LocalDate curta(String s, boolean passado) {
        try {
            LocalDate d = LocalDate.of(2000 + Integer.parseInt(s.substring(0, 2)), Integer.parseInt(s.substring(2, 4)), Integer.parseInt(s.substring(4)));
            return passado && d.isAfter(LocalDate.now()) ? d.minusYears(100) : d;
        } catch (NumberFormatException | DateTimeException e) {
            return null;
        }
    }

    // --- peças
    private static void numero(Documento d, String s) {
        if (s == null) {
            return;
        }
        d.numero = maiusculas(s).replaceAll("[^A-Z0-9]", "");
        d.numero = d.numero.isEmpty() ? null : d.numero;
        d.tipo = d.numero == null ? null : NUMERO_BI.matcher(d.numero).matches() || Character.isDigit(d.numero.charAt(0)) ? BI : PASSAPORTE;
    }

    static LocalDate data(String s) {
        Matcher m = s == null ? null : DATA.matcher(s.trim());
        if (m == null || !m.matches()) {
            return null;
        }
        try {
            return m.group(1) != null ? LocalDate.of(Integer.parseInt(m.group(3)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(1)))
                    : LocalDate.of(Integer.parseInt(m.group(4)), Integer.parseInt(m.group(5)), Integer.parseInt(m.group(6)));
        } catch (DateTimeException e) {
            return null;
        }
    }

    private static String sexo(String s) {
        String m = s == null ? "" : maiusculas(s);
        return m.matches("F|FEM|FEMININO|FEMALE") ? "Feminino" : m.matches("M|MASC|MASCULINO|MALE") ? "Masculino" : null;
    }

    /** Só a raiz ("SOLTEIR"): na base está "Solteiro(a)" e no documento SOLTEIRA. */
    private static String civil(String s) {
        Matcher m = CIVIL.matcher(s == null ? "" : maiusculas(s));
        return m.matches() ? m.group(1) : null;
    }

    static String maiusculas(String s) {
        return java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "").toUpperCase(Locale.ROOT).trim();
    }

    /** "ANA DOMINGOS DA SILVA" -> "Ana Domingos da Silva". */
    static String nomeProprio(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        StringBuilder b = new StringBuilder();
        for (String p : s.trim().toLowerCase(UiRH.PT).split("\\s+")) {
            b.append(b.length() == 0 ? "" : " ").append(b.length() > 0 && p.matches("d[aeo]s?|e") ? p : Character.toUpperCase(p.charAt(0)) + p.substring(1));
        }
        return b.toString();
    }

    // =====================================================================
    // SERVIÇO DE IA (bi-extractor) — só se estiver configurado
    // =====================================================================
    /** {endereço, token}; endereço vazio = não configurado, e nada sai do computador. */
    static String[] servico() throws SQLException {
        String[] r = {"", ""};
        try (Connection cn = DadosRH.ligacao()) {
            tabela(cn);
            try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery("SELECT chave, valor FROM tb_configuracao_bi")) {
                while (rs.next()) {
                    String v = DadosRH.t(rs.getString(2)).trim();
                    if ("url_servico_ia".equals(rs.getString(1))) {
                        r[0] = v.replaceAll("/+$", "");
                    } else if ("token_servico_ia".equals(rs.getString(1))) {
                        r[1] = v;
                    }
                }
            }
        }
        return r;
    }

    static void gravarServico(String url, String token) throws SQLException {
        try (Connection cn = DadosRH.ligacao()) {
            tabela(cn);
            DadosRH.executar(cn, "REPLACE INTO tb_configuracao_bi (chave, valor) VALUES ('url_servico_ia', ?), ('token_servico_ia', ?)", url.trim(), token.trim());
        }
    }

    private static void tabela(Connection cn) throws SQLException {
        try (Statement st = cn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS tb_configuracao_bi (chave VARCHAR(60) NOT NULL PRIMARY KEY, valor VARCHAR(255))");
        }
    }

    static Documento porIA(File f, String[] servico) throws IOException {
        String n = f.getName().toLowerCase(Locale.ROOT), ext = n.endsWith(".pdf") ? "pdf" : n.endsWith(".png") ? "png" : "jpg";
        String limite = "----kitanda" + System.nanoTime();
        HttpURLConnection c = (HttpURLConnection) new URL(servico[0] + "/extract").openConnection();
        try {
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setConnectTimeout(15000);
            c.setReadTimeout(90000);
            c.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + limite);
            if (!servico[1].isEmpty()) {
                c.setRequestProperty("X-API-Key", servico[1]);
            }
            int estado;
            JsonNode r;
            try {
                try (OutputStream o = c.getOutputStream()) {
                    // o nome do ficheiro costuma ter o nome da pessoa: não vai
                    o.write(("--" + limite + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"documento." + ext + "\"\r\nContent-Type: "
                            + (ext.equals("pdf") ? "application/pdf" : ext.equals("png") ? "image/png" : "image/jpeg") + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
                    Files.copy(f.toPath(), o);
                    o.write(("\r\n--" + limite + "--\r\n").getBytes(StandardCharsets.UTF_8));
                }
                estado = c.getResponseCode();
                try (InputStream i = estado < 400 ? c.getInputStream() : c.getErrorStream()) {
                    r = i == null ? null : new ObjectMapper().readTree(i);
                }
            } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
                throw new IOException("O serviço de leitura respondeu de forma inesperada. Confira o endereço na configuração.");
            } catch (java.net.UnknownHostException | java.net.SocketException | java.net.SocketTimeoutException e) {
                throw new IOException("Não consegui contactar o serviço de leitura.\nVeja a internet, ou use o QR do verso do BI.");
            }
            if (estado == 401 || estado == 403) {
                throw new IOException("O serviço de leitura recusou o acesso: confira o token na configuração.");
            }
            if (r != null && r.path("errors").size() > 0) {
                throw new IOException("O serviço de leitura não conseguiu: " + r.path("errors").get(0).asText());
            }
            Documento d = r == null ? new Documento() : deJson(r.path("data").path("data"));
            if (d.vazio()) {
                throw new IOException("O serviço não encontrou dados no documento. Tente com uma foto mais nítida.");
            }
            d.porIA = true;
            return d;
        } finally {
            c.disconnect();
        }
    }
}
