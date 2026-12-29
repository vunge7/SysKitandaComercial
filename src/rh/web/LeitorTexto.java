package rh.web;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.io.File;
import java.io.IOException;

/**
 * Lê o texto de uma imagem neste computador, sem internet (motor Tesseract 5.4.1).
 * Precisa da pasta "ocr" ao lado do programa: vai com a instalação, como "relatorios".
 */
final class LeitorTexto {

    /** As funções da API em C do Tesseract que aqui se usam. */
    public interface Motor extends Library {

        Pointer TessBaseAPICreate();

        int TessBaseAPIInit3(Pointer t, String pasta, String lingua);

        void TessBaseAPISetPageSegMode(Pointer t, int modo);

        void TessBaseAPISetImage(Pointer t, byte[] pontos, int largura, int altura, int bytesPorPonto, int bytesPorLinha);

        void TessBaseAPISetSourceResolution(Pointer t, int dpi);

        Pointer TessBaseAPIGetUTF8Text(Pointer t);

        void TessDeleteText(Pointer texto);

        void TessBaseAPIDelete(Pointer t);
    }

    /** Como procurar as linhas: página normal, uma só coluna, ou texto solto. */
    static final int PAGINA = 3, COLUNA = 4, SOLTO = 11;

    private static Motor motor;

    private LeitorTexto() {
    }

    private static File pasta() throws IOException {
        File p = new File("ocr");
        if (!new File(p, "por.traineddata").isFile()) {
            throw new IOException("Falta a pasta \"ocr\" ao lado do programa: é ela que lê a frente do BI.\nCopie-a da instalação.");
        }
        return p;
    }

    private static Motor motor() throws IOException {
        File p = pasta();
        if (motor == null) {
            File d = new File(p, Native.POINTER_SIZE == 8 ? "win64" : "win32").getAbsoluteFile();
            try {
                // o Windows só encontra as que já estiverem carregadas, por isso a ordem conta
                for (String n : new String[]{"vcruntime140", "vcruntime140_1", "msvcp140", "libleptonica1841"}) {
                    if (new File(d, n + ".dll").isFile()) {
                        System.load(new File(d, n + ".dll").getPath());
                    }
                }
                motor = Native.load(new File(d, "libtesseract541.dll").getPath(), Motor.class);
            } catch (LinkageError e) {
                throw new IOException("O leitor de texto não arrancou neste computador.\n" + e.getMessage(), e);
            }
        }
        return motor;
    }

    /** O texto da imagem, linha a linha. Um de cada vez: o motor não é para usar em paralelo. */
    static synchronized String ler(BufferedImage img, int modo) throws IOException {
        Motor m = motor();
        BufferedImage cinza = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g = cinza.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(img, 0, 0, null);
        g.dispose();
        Pointer t = m.TessBaseAPICreate();
        try {
            // caminho relativo: o motor não abre pastas com acentos no nome
            if (m.TessBaseAPIInit3(t, "ocr", "por") != 0) {
                throw new IOException("O leitor de texto não conseguiu abrir ocr\\por.traineddata. Volte a copiar a pasta \"ocr\".");
            }
            m.TessBaseAPISetPageSegMode(t, modo);
            m.TessBaseAPISetImage(t, ((DataBufferByte) cinza.getRaster().getDataBuffer()).getData(), cinza.getWidth(), cinza.getHeight(), 1, cinza.getWidth());
            m.TessBaseAPISetSourceResolution(t, 300);
            Pointer texto = m.TessBaseAPIGetUTF8Text(t);
            if (texto == null) {
                return "";
            }
            try {
                return texto.getString(0, "UTF-8");
            } finally {
                m.TessDeleteText(texto);
            }
        } finally {
            m.TessBaseAPIDelete(t);
        }
    }
}
