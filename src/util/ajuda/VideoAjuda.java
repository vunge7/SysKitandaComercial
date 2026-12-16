package util.ajuda;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import javax.imageio.ImageIO;

/**
 * Vídeos de ajuda do Kitanda (.kvid): um ZIP com "video.txt" (fps, largura,
 * altura, quadros, título) e os quadros em PNG. O primeiro quadro vai inteiro;
 * os seguintes só com o rectângulo que mudou ("f00012-x-y.png"); um quadro sem
 * mudanças não tem ficheiro. Como os ecrãs mudam pouco de quadro para quadro,
 * um vídeo de 10 segundos ocupa poucas centenas de KB e não precisa de nenhum
 * leitor de vídeo instalado.
 */
public final class VideoAjuda {

    /** Um pedaço de quadro: a imagem e onde é colada. */
    static final class Remendo {

        final int x, y;
        final byte[] png;

        Remendo(int x, int y, byte[] png) {
            this.x = x;
            this.y = y;
            this.png = png;
        }

        BufferedImage imagem() throws IOException {
            return ImageIO.read(new ByteArrayInputStream(png));
        }
    }

    public final int fps, largura, altura, total;
    public final String titulo;
    /** remendos[i] = o que muda no quadro i (null = nada muda) */
    final Remendo[] remendos;

    private VideoAjuda(int fps, int largura, int altura, String titulo, Remendo[] remendos) {
        this.fps = fps;
        this.largura = largura;
        this.altura = altura;
        this.titulo = titulo;
        this.remendos = remendos;
        this.total = remendos.length;
    }

    public double duracaoSegundos() {
        return total / (double) fps;
    }

    // ------------------------------------------------------------------
    // Leitura
    // ------------------------------------------------------------------
    public static VideoAjuda ler(File f) throws IOException {
        try (ZipFile zip = new ZipFile(f)) {
            Properties p = new Properties();
            ZipEntry meta = zip.getEntry("video.txt");
            if (meta == null) {
                throw new IOException("ficheiro de vídeo inválido: " + f.getName());
            }
            try (InputStream in = zip.getInputStream(meta)) {
                p.load(new java.io.InputStreamReader(in, StandardCharsets.UTF_8));
            }
            int n = Integer.parseInt(p.getProperty("quadros"));
            Remendo[] r = new Remendo[n];
            Enumeration<? extends ZipEntry> es = zip.entries();
            while (es.hasMoreElements()) {
                ZipEntry e = es.nextElement();
                String nome = e.getName();
                if (!nome.startsWith("f") || !nome.endsWith(".png")) {
                    continue;
                }
                String[] partes = nome.substring(1, nome.length() - 4).split("-");
                int i = Integer.parseInt(partes[0]);
                int x = partes.length > 1 ? Integer.parseInt(partes[1]) : 0;
                int y = partes.length > 2 ? Integer.parseInt(partes[2]) : 0;
                try (InputStream in = zip.getInputStream(e)) {
                    r[i] = new Remendo(x, y, lerTudo(in));
                }
            }
            return new VideoAjuda(Integer.parseInt(p.getProperty("fps", "8")),
                    Integer.parseInt(p.getProperty("largura")), Integer.parseInt(p.getProperty("altura")),
                    p.getProperty("titulo", ""), r);
        }
    }

    /** Aplica o quadro i à tela (que tem de ter os quadros 0..i-1 já aplicados). */
    void aplicar(int i, BufferedImage tela) throws IOException {
        Remendo r = remendos[i];
        if (r != null) {
            Graphics2D g = tela.createGraphics();
            g.drawImage(r.imagem(), r.x, r.y, null);
            g.dispose();
        }
    }

    private static byte[] lerTudo(InputStream in) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) > 0) {
            b.write(buf, 0, n);
        }
        return b.toByteArray();
    }

    // ------------------------------------------------------------------
    // Gravação (usada para criar os vídeos)
    // ------------------------------------------------------------------
    public static final class Gravador {

        private final int fps;
        private final String titulo;
        private final List<Remendo> quadros = new ArrayList<>();
        private int[] anterior;
        private int largura, altura;

        public Gravador(int fps, String titulo) {
            this.fps = fps;
            this.titulo = titulo;
        }

        public int quadros() {
            return quadros.size();
        }

        public void adicionar(BufferedImage img) throws IOException {
            if (anterior == null) {
                largura = img.getWidth();
                altura = img.getHeight();
            } else if (img.getWidth() != largura || img.getHeight() != altura) {
                throw new IllegalArgumentException("todos os quadros têm de ter o mesmo tamanho");
            }
            int[] px = img.getRGB(0, 0, largura, altura, null, 0, largura);
            if (anterior == null) {
                quadros.add(new Remendo(0, 0, png(img)));
            } else {
                int x0 = largura, y0 = altura, x1 = -1, y1 = -1;
                for (int y = 0; y < altura; y++) {
                    int b = y * largura;
                    for (int x = 0; x < largura; x++) {
                        if (px[b + x] != anterior[b + x]) {
                            if (x < x0) {
                                x0 = x;
                            }
                            if (x > x1) {
                                x1 = x;
                            }
                            if (y < y0) {
                                y0 = y;
                            }
                            y1 = y;
                        }
                    }
                }
                if (x1 < 0) {
                    quadros.add(null);
                } else {
                    quadros.add(new Remendo(x0, y0, png(img.getSubimage(x0, y0, x1 - x0 + 1, y1 - y0 + 1))));
                }
            }
            anterior = px;
        }

        public void gravar(File destino) throws IOException {
            destino.getParentFile().mkdirs();
            try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(destino))) {
                zip.setLevel(0); // os PNG já vêm comprimidos
                Properties p = new Properties();
                p.setProperty("fps", String.valueOf(fps));
                p.setProperty("largura", String.valueOf(largura));
                p.setProperty("altura", String.valueOf(altura));
                p.setProperty("quadros", String.valueOf(quadros.size()));
                p.setProperty("titulo", titulo);
                zip.putNextEntry(new ZipEntry("video.txt"));
                ByteArrayOutputStream b = new ByteArrayOutputStream();
                p.store(new java.io.OutputStreamWriter(b, StandardCharsets.UTF_8), "Kitanda - video de ajuda");
                zip.write(b.toByteArray());
                zip.closeEntry();
                for (int i = 0; i < quadros.size(); i++) {
                    Remendo r = quadros.get(i);
                    if (r == null) {
                        continue;
                    }
                    String nome = i == 0 ? String.format("f%05d.png", i) : String.format("f%05d-%d-%d.png", i, r.x, r.y);
                    zip.putNextEntry(new ZipEntry(nome));
                    zip.write(r.png);
                    zip.closeEntry();
                }
            }
        }

        private static byte[] png(BufferedImage img) throws IOException {
            BufferedImage rgb = img;
            if (img.getType() != BufferedImage.TYPE_INT_RGB) {
                rgb = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_RGB);
                Graphics2D g = rgb.createGraphics();
                g.drawImage(img, 0, 0, null);
                g.dispose();
            }
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            ImageIO.write(rgb, "png", b);
            return b.toByteArray();
        }
    }
}
