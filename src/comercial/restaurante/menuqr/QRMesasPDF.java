package comercial.restaurante.menuqr;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

/**
 * Folhas A4 com os QR codes das mesas, 6 por folha (2 x 3), para recortar e
 * pôr nas mesas: nome do restaurante, número da mesa, QR e instruções.
 * Grava em anexos/menuqr/ e devolve o ficheiro.
 *
 * Não usa o iText: o PdfWriter refere o BouncyCastle antigo
 * (DERObjectIdentifier), que não está no classpath, e o processador JPA do
 * NetBeans (EclipseLink modelgen) falhava o Clean and Build. Cada folha é
 * desenhada em Java 2D a 200 dpi e gravada como uma imagem por página.
 */
public final class QRMesasPDF {

    /** A4 em pontos PDF (1/72"). */
    private static final float A4_L = 595.28f, A4_A = 841.89f;
    private static final int DPI = 200;
    private static final float ESCALA = DPI / 72f;
    private static final float MARGEM = 24, ALT_CELULA = 264, LADO_QR = 128;
    private static final int POR_FOLHA = 6;

    private QRMesasPDF() {
    }

    public static File gerar(List<MenuQR.Mesa> mesas, MenuQR.Config c) throws Exception {
        File pasta = new File("anexos" + File.separator + "menuqr");
        if (!pasta.exists() && !pasta.mkdirs()) {
            throw new Exception("Não foi possível criar a pasta " + pasta.getAbsolutePath());
        }
        File f = new File(pasta, "QR_Mesas_" + new SimpleDateFormat("yyyy-MM-dd_HHmm").format(new Date()) + ".pdf");
        String restaurante = MenuQR.nomeRestaurante();

        List<byte[]> paginas = new ArrayList<>();
        for (int i = 0; i < Math.max(1, mesas.size()); i += POR_FOLHA) {
            List<MenuQR.Mesa> folha = mesas.isEmpty() ? mesas : mesas.subList(i, Math.min(mesas.size(), i + POR_FOLHA));
            paginas.add(jpeg(desenharFolha(folha, c, restaurante)));
        }
        try (OutputStream out = new FileOutputStream(f)) {
            escreverPdf(out, paginas);
        }
        return f;
    }

    // =====================================================================
    // DESENHO DE UMA FOLHA (coordenadas em pontos, desenhadas a 200 dpi)
    // =====================================================================
    private static BufferedImage desenharFolha(List<MenuQR.Mesa> mesas, MenuQR.Config c, String restaurante) throws Exception {
        BufferedImage img = new BufferedImage(Math.round(A4_L * ESCALA), Math.round(A4_A * ESCALA), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, img.getWidth(), img.getHeight());
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g.scale(ESCALA, ESCALA);

            float largura = (A4_L - 2 * MARGEM) / 2;
            for (int i = 0; i < mesas.size(); i++) {
                float x = MARGEM + (i % 2) * largura;
                float y = MARGEM + (i / 2) * ALT_CELULA;
                desenharCelula(g, mesas.get(i), c, restaurante, x, y, largura, ALT_CELULA);
            }
        } finally {
            g.dispose();
        }
        return img;
    }

    private static void desenharCelula(Graphics2D g, MenuQR.Mesa m, MenuQR.Config c, String restaurante,
            float x, float y, float l, float a) throws Exception {
        g.setColor(new Color(203, 213, 225));
        g.setStroke(new BasicStroke(0.6f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{4f, 3f}, 0f));
        g.draw(new Rectangle2D.Float(x, y, l, a)); // tracejado: linha de corte
        g.setStroke(new BasicStroke(1f));

        String endereco = MenuQR.enderecoMesa(c, m.token);
        float cx = x + l / 2, larguraTexto = l - 24;
        float yy = y + 12;
        yy = centrado(g, restaurante, new Font("SansSerif", Font.BOLD, 13), new Color(100, 116, 139), cx, yy, larguraTexto, 1);
        yy = centrado(g, m.designacao, new Font("SansSerif", Font.BOLD, 24), new Color(15, 23, 42), cx, yy + 1, larguraTexto, 1);
        yy += 4;
        desenharQR(g, endereco, cx - LADO_QR / 2, yy, LADO_QR);
        yy += LADO_QR + 6;
        yy = centrado(g, "Aponte a câmara do telemóvel para ver o menu e fazer o seu pedido",
                new Font("SansSerif", Font.PLAIN, 10), new Color(51, 65, 85), cx, yy, larguraTexto, 2);
        if (c.wifi != null && !c.wifi.trim().isEmpty()) {
            yy = centrado(g, "Wi-Fi: " + c.wifi.trim(), new Font("SansSerif", Font.BOLD, 10), new Color(194, 65, 12), cx, yy + 1, larguraTexto, 1);
        }
        centrado(g, endereco, new Font("SansSerif", Font.PLAIN, 7), new Color(148, 163, 184), cx, yy + 1, larguraTexto, 1);
    }

    /** QR desenhado módulo a módulo (nítido em qualquer tamanho), com margem branca. */
    private static void desenharQR(Graphics2D g, String texto, float x, float y, float lado) throws Exception {
        Map<EncodeHintType, Object> dicas = new EnumMap<>(EncodeHintType.class);
        dicas.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        dicas.put(EncodeHintType.MARGIN, 0);
        dicas.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        BitMatrix bm = new QRCodeWriter().encode(texto, BarcodeFormat.QR_CODE, 0, 0, dicas);
        int n = bm.getWidth();
        float margem = lado * 0.06f;
        float modulo = (lado - 2 * margem) / n;
        g.setColor(Color.WHITE);
        g.fill(new RoundRectangle2D.Float(x, y, lado, lado, 6, 6));
        g.setColor(Color.BLACK);
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (bm.get(i, j)) {
                    // um pouco maior que o módulo, para não ficarem fendas entre quadrados
                    g.fill(new Rectangle2D.Float(x + margem + i * modulo, y + margem + j * modulo, modulo + 0.05f, modulo + 0.05f));
                }
            }
        }
    }

    /** Texto centrado, partido em até maxLinhas (a última leva "…" se não couber); devolve o y seguinte. */
    private static float centrado(Graphics2D g, String texto, Font f, Color cor, float cx, float y, float largura, int maxLinhas) {
        g.setFont(f);
        g.setColor(cor);
        FontMetrics fm = g.getFontMetrics();
        List<String> linhas = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        for (String palavra : (texto == null ? "" : texto.trim()).split("\\s+")) {
            String tentativa = actual.length() == 0 ? palavra : actual + " " + palavra;
            if (fm.stringWidth(tentativa) <= largura || actual.length() == 0) {
                actual.setLength(0);
                actual.append(tentativa);
            } else {
                linhas.add(actual.toString());
                actual.setLength(0);
                actual.append(palavra);
            }
        }
        linhas.add(actual.toString());
        if (linhas.size() > maxLinhas) {
            List<String> cortadas = new ArrayList<>(linhas.subList(0, maxLinhas));
            StringBuilder ultima = new StringBuilder(cortadas.get(maxLinhas - 1));
            for (int i = maxLinhas; i < linhas.size(); i++) {
                ultima.append(' ').append(linhas.get(i));
            }
            cortadas.set(maxLinhas - 1, ultima.toString());
            linhas = cortadas;
        }
        String ultima = linhas.get(linhas.size() - 1);
        if (fm.stringWidth(ultima) > largura) {
            while (ultima.length() > 1 && fm.stringWidth(ultima + "…") > largura) {
                ultima = ultima.substring(0, ultima.length() - 1);
            }
            linhas.set(linhas.size() - 1, ultima + "…");
        }
        for (String linha : linhas) {
            y += fm.getAscent();
            g.drawString(linha, cx - fm.stringWidth(linha) / 2f, y);
            y += fm.getDescent() + 1;
        }
        return y;
    }

    // =====================================================================
    // PDF MÍNIMO: uma imagem JPEG a ocupar cada página A4
    // =====================================================================
    private static byte[] jpeg(BufferedImage img) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        Iterator<ImageWriter> it = ImageIO.getImageWritersByFormatName("jpeg");
        ImageWriter w = it.next();
        ImageWriteParam p = w.getDefaultWriteParam();
        p.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        p.setCompressionQuality(0.92f);
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(b)) {
            w.setOutput(ios);
            w.write(null, new IIOImage(img, null, null), p);
        } finally {
            w.dispose();
        }
        return b.toByteArray();
    }

    private static void escreverPdf(OutputStream destino, List<byte[]> jpegs) throws IOException {
        Pdf pdf = new Pdf(destino);
        int n = jpegs.size();
        // objectos: 1 catálogo, 2 páginas, depois por folha: página, conteúdo, imagem
        pdf.texto("%PDF-1.4\n%âãÏÓ\n");
        pdf.objecto(1, "<< /Type /Catalog /Pages 2 0 R >>");
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < n; i++) {
            kids.append(3 + i * 3).append(" 0 R ");
        }
        pdf.objecto(2, "<< /Type /Pages /Count " + n + " /Kids [ " + kids + "] >>");
        String l = fmt(A4_L), a = fmt(A4_A);
        for (int i = 0; i < n; i++) {
            int pag = 3 + i * 3, cont = pag + 1, img = pag + 2;
            pdf.objecto(pag, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + l + " " + a + "]"
                    + " /Resources << /XObject << /Im0 " + img + " 0 R >> >> /Contents " + cont + " 0 R >>");
            byte[] desenho = ("q " + l + " 0 0 " + a + " 0 0 cm /Im0 Do Q\n").getBytes(StandardCharsets.US_ASCII);
            pdf.fluxo(cont, "<< /Length " + desenho.length + " >>", desenho);
            int lp = Math.round(A4_L * ESCALA), ap = Math.round(A4_A * ESCALA);
            pdf.fluxo(img, "<< /Type /XObject /Subtype /Image /Width " + lp + " /Height " + ap
                    + " /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length " + jpegs.get(i).length + " >>", jpegs.get(i));
        }
        pdf.fechar(2 + n * 3);
    }

    private static String fmt(float v) {
        return String.format(java.util.Locale.ROOT, "%.2f", v);
    }

    /** Escreve objectos PDF e guarda as posições para a tabela xref. */
    private static final class Pdf {

        private final OutputStream out;
        private long pos;
        private final List<Long> posicoes = new ArrayList<>();

        Pdf(OutputStream out) {
            this.out = out;
        }

        void bytes(byte[] b) throws IOException {
            out.write(b);
            pos += b.length;
        }

        void texto(String s) throws IOException {
            bytes(s.getBytes(StandardCharsets.ISO_8859_1));
        }

        private void inicio(int num) throws IOException {
            while (posicoes.size() < num) {
                posicoes.add(0L);
            }
            posicoes.set(num - 1, pos);
            texto(num + " 0 obj\n");
        }

        void objecto(int num, String corpo) throws IOException {
            inicio(num);
            texto(corpo + "\nendobj\n");
        }

        void fluxo(int num, String dicionario, byte[] dados) throws IOException {
            inicio(num);
            texto(dicionario + "\nstream\n");
            bytes(dados);
            texto("\nendstream\nendobj\n");
        }

        void fechar(int total) throws IOException {
            long xref = pos;
            StringBuilder sb = new StringBuilder("xref\n0 " + (total + 1) + "\n0000000000 65535 f \n");
            for (int i = 0; i < total; i++) {
                sb.append(String.format("%010d 00000 n \n", posicoes.get(i)));
            }
            sb.append("trailer\n<< /Size ").append(total + 1).append(" /Root 1 0 R >>\nstartxref\n").append(xref).append("\n%%EOF\n");
            texto(sb.toString());
            out.flush();
        }
    }
}
