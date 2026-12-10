package comercial.restaurante.menuqr;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.imageio.ImageIO;

/**
 * Servidor web do menu QR, dentro do próprio sistema (com.sun.net.httpserver,
 * que vem com o Java: não precisa de bibliotecas novas). Corre num só PC do
 * restaurante; os telemóveis ligam-se pelo Wi-Fi da casa.
 *
 * <pre>
 * GET  /m/{código}                 página do menu (menu.html)
 * GET  /api/menu?t={código}        restaurante, mesa, categorias e produtos (JSON)
 * GET  /foto/{produto}             fotografia reduzida (JPEG)
 * POST /api/pedido?t={código}      {nome, obs, itens:[{id, qtd, obs}]} -> {ok, id}
 * GET  /api/estado?t={código}&id=n estado do pedido (PENDENTE, ACEITE, RECUSADO)
 * </pre>
 *
 * Os preços são sempre os do sistema; o telemóvel só diz o que quer e quanto.
 */
public final class ServidorMenuQR {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final int MAX_CORPO = 32 * 1024;
    private static final long CACHE_MENU_MS = 30_000;
    private static final int LADO_FOTO = 480;

    private static HttpServer servidor;
    private static ExecutorService fios;
    private static volatile MenuQR.Config config;
    private static volatile String ultimoErro;

    /** Menu em cache (30 s), para não ir à base de dados por cada telemóvel. */
    private static volatile byte[] menuCache;
    private static volatile long menuCacheHora;
    private static final Map<Integer, byte[]> FOTOS = Collections.synchronizedMap(new LinkedHashMap<Integer, byte[]>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Integer, byte[]> e) {
            return size() > 300;
        }
    });
    /** Envios recentes por IP (limite contra abusos). */
    private static final Map<String, Deque<Long>> ENVIOS = new ConcurrentHashMap<>();

    private ServidorMenuQR() {
    }

    // =====================================================================
    // LIGAR / DESLIGAR
    // =====================================================================
    public static synchronized boolean aCorrer() {
        return servidor != null;
    }

    public static String ultimoErro() {
        return ultimoErro;
    }

    public static MenuQR.Config configActual() {
        return config;
    }

    /** Liga o servidor (ou volta a ligar, se já estiver a correr, com a configuração nova). */
    public static synchronized void ligar(MenuQR.Config c) throws IOException {
        desligar();
        try {
            // garante as tabelas antes do primeiro telemóvel
            MenuQR.ligar().close();
        } catch (Exception e) {
            throw new IOException("Não foi possível preparar as tabelas do menu QR: " + e.getMessage(), e);
        }
        HttpServer s;
        try {
            s = HttpServer.create(new InetSocketAddress(c.porta), 50);
        } catch (IOException e) {
            ultimoErro = "A porta " + c.porta + " está ocupada por outro programa. Escolha outra porta.";
            throw new IOException(ultimoErro, e);
        }
        fios = Executors.newFixedThreadPool(8, r -> {
            Thread t = new Thread(r, "menu-qr");
            t.setDaemon(true);
            return t;
        });
        s.setExecutor(fios);
        s.createContext("/", ServidorMenuQR::tratar);
        s.start();
        servidor = s;
        config = c;
        menuCache = null;
        FOTOS.clear();
        ultimoErro = null;
        System.out.println("Menu QR: servidor ligado em " + MenuQR.enderecoBase(c));
    }

    public static synchronized void desligar() {
        if (servidor != null) {
            servidor.stop(0);
            servidor = null;
        }
        if (fios != null) {
            fios.shutdownNow();
            fios = null;
        }
    }

    /** Ao abrir o menu do restaurante: liga o servidor se este PC o tiver activo. */
    public static void arrancarSeActivo() {
        MenuQR.Config c = MenuQR.lerConfig();
        if (!c.activo || aCorrer()) {
            return;
        }
        try {
            ligar(c);
        } catch (IOException e) {
            ultimoErro = e.getMessage();
            e.printStackTrace();
        }
    }

    /** O menu mudou (categorias escondidas, preços): o próximo telemóvel já vê o novo. */
    public static void limparCache() {
        menuCache = null;
        FOTOS.clear();
    }

    // =====================================================================
    // PEDIDOS HTTP
    // =====================================================================
    private static void tratar(HttpExchange x) throws IOException {
        try {
            String caminho = x.getRequestURI().getPath();
            String metodo = x.getRequestMethod();
            if ("GET".equals(metodo) && caminho.startsWith("/m/")) {
                pagina(x);
            } else if ("GET".equals(metodo) && "/api/menu".equals(caminho)) {
                menu(x);
            } else if ("GET".equals(metodo) && caminho.startsWith("/foto/")) {
                foto(x, caminho.substring(6));
            } else if ("POST".equals(metodo) && "/api/pedido".equals(caminho)) {
                pedido(x);
            } else if ("GET".equals(metodo) && "/api/estado".equals(caminho)) {
                estado(x);
            } else if ("GET".equals(metodo) && ("/".equals(caminho) || "/favicon.ico".equals(caminho))) {
                texto(x, 404, "Leia o QR code da sua mesa para ver o menu.");
            } else {
                texto(x, 404, "Página não encontrada.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            try {
                erroJson(x, 500, "Ocorreu um erro no sistema. Chame o empregado, por favor.");
            } catch (Exception ignorar) {
                // a ligação já se perdeu
            }
        } finally {
            x.close();
        }
    }

    private static void pagina(HttpExchange x) throws IOException {
        byte[] html;
        try (InputStream in = ServidorMenuQR.class.getResourceAsStream("menu.html")) {
            if (in == null) {
                texto(x, 500, "Falta o ficheiro menu.html no sistema.");
                return;
            }
            html = ler(in, 1024 * 1024);
        }
        x.getResponseHeaders().set("Content-Security-Policy",
                "default-src 'self'; img-src 'self' data:; style-src 'self' 'unsafe-inline'; script-src 'self' 'unsafe-inline'; frame-ancestors 'none'");
        enviar(x, 200, "text/html; charset=utf-8", html, false);
    }

    private static void menu(HttpExchange x) throws Exception {
        MenuQR.Mesa mesa = MenuQR.mesaDoToken(parametros(x).get("t"));
        if (mesa == null) {
            erroJson(x, 404, "Este QR code já não é válido. Peça ajuda ao empregado.");
            return;
        }
        byte[] catalogo = menuCache;
        if (catalogo == null || System.currentTimeMillis() - menuCacheHora > CACHE_MENU_MS) {
            catalogo = montarCatalogo();
            menuCache = catalogo;
            menuCacheHora = System.currentTimeMillis();
        }
        // o catálogo é igual para todas as mesas; a mesa vai à parte
        ObjectNode r = (ObjectNode) JSON.readTree(catalogo);
        r.put("mesa", mesa.designacao);
        enviar(x, 200, "application/json; charset=utf-8", JSON.writeValueAsBytes(r), false);
    }

    private static byte[] montarCatalogo() throws Exception {
        int armazem = config.armazem;
        List<MenuQR.Produto> produtos = MenuQR.produtosDoMenu(armazem);
        ObjectNode r = JSON.createObjectNode();
        r.put("restaurante", MenuQR.nomeRestaurante());
        ArrayNode cats = r.putArray("categorias");
        Map<Integer, Boolean> comProdutos = new HashMap<>();
        for (MenuQR.Produto p : produtos) {
            comProdutos.put(p.categoria, Boolean.TRUE);
        }
        for (MenuQR.Categoria c : MenuQR.categorias(armazem)) {
            if (c.visivel && comProdutos.containsKey(c.codigo)) {
                ObjectNode o = cats.addObject();
                o.put("id", c.codigo);
                o.put("nome", c.designacao);
            }
        }
        ArrayNode ps = r.putArray("produtos");
        for (MenuQR.Produto p : produtos) {
            ObjectNode o = ps.addObject();
            o.put("id", p.codigo);
            o.put("nome", p.designacao);
            o.put("cat", p.categoria);
            o.put("preco", p.precoComIva());
            o.put("foto", p.temFoto);
            o.put("esgotado", p.esgotado);
        }
        return JSON.writeValueAsBytes(r);
    }

    private static void foto(HttpExchange x, String id) throws Exception {
        int codigo;
        try {
            codigo = Integer.parseInt(id);
        } catch (NumberFormatException e) {
            texto(x, 404, "Sem fotografia.");
            return;
        }
        byte[] jpg = FOTOS.get(codigo);
        if (jpg == null) {
            byte[] original = MenuQR.foto(codigo, config.armazem);
            jpg = original == null ? null : reduzir(original);
            if (jpg == null) {
                texto(x, 404, "Sem fotografia.");
                return;
            }
            FOTOS.put(codigo, jpg);
        }
        x.getResponseHeaders().set("Cache-Control", "public, max-age=600");
        enviar(x, 200, "image/jpeg", jpg, true);
    }

    /** Fotografia em JPEG com o lado maior até 480 px (as originais podem ter vários MB). */
    private static byte[] reduzir(byte[] original) {
        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(original));
            if (img == null) {
                return null;
            }
            double f = Math.min(1.0, (double) LADO_FOTO / Math.max(img.getWidth(), img.getHeight()));
            int w = Math.max(1, (int) Math.round(img.getWidth() * f));
            int h = Math.max(1, (int) Math.round(img.getHeight() * f));
            BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setColor(java.awt.Color.WHITE);
            g.fillRect(0, 0, w, h);
            g.drawImage(img, 0, 0, w, h, null);
            g.dispose();
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            ImageIO.write(out, "jpg", b);
            return b.toByteArray();
        } catch (Exception e) {
            return null;
        }
    }

    private static void pedido(HttpExchange x) throws Exception {
        MenuQR.Mesa mesa = MenuQR.mesaDoToken(parametros(x).get("t"));
        if (mesa == null) {
            erroJson(x, 404, "Este QR code já não é válido. Peça ajuda ao empregado.");
            return;
        }
        String ip = x.getRemoteAddress() == null ? "" : x.getRemoteAddress().getAddress().getHostAddress();
        if (!permitirEnvio(ip)) {
            erroJson(x, 429, "Muitos pedidos seguidos. Aguarde um pouco, por favor.");
            return;
        }
        byte[] corpo = ler(x.getRequestBody(), MAX_CORPO);
        if (corpo == null) {
            erroJson(x, 413, "Pedido grande demais.");
            return;
        }
        JsonNode j;
        try {
            j = JSON.readTree(corpo);
        } catch (Exception e) {
            erroJson(x, 400, "Pedido inválido.");
            return;
        }
        List<MenuQR.LinhaPedida> linhas = new ArrayList<>();
        JsonNode itens = j == null ? null : j.get("itens");
        if (itens != null && itens.isArray()) {
            for (JsonNode i : itens) {
                MenuQR.LinhaPedida l = new MenuQR.LinhaPedida();
                l.produto = i.path("id").asInt(0);
                l.quantidade = i.path("qtd").asInt(0);
                l.obs = i.path("obs").asText("");
                linhas.add(l);
            }
        }
        try {
            int id = MenuQR.registar(mesa, linhas, j.path("nome").asText(""), j.path("obs").asText(""), ip, config.armazem);
            ObjectNode r = JSON.createObjectNode();
            r.put("ok", true);
            r.put("id", id);
            enviar(x, 200, "application/json; charset=utf-8", JSON.writeValueAsBytes(r), false);
            AvisoMenuQR.novoPedido();
        } catch (MenuQR.PedidoInvalido e) {
            erroJson(x, 422, e.getMessage());
        }
    }

    private static void estado(HttpExchange x) throws Exception {
        Map<String, String> p = parametros(x);
        MenuQR.Mesa mesa = MenuQR.mesaDoToken(p.get("t"));
        int id;
        try {
            id = Integer.parseInt(p.get("id"));
        } catch (Exception e) {
            id = 0;
        }
        MenuQR.PedidoQR ped = mesa == null || id <= 0 ? null : MenuQR.estado(mesa, id);
        if (ped == null) {
            erroJson(x, 404, "Pedido não encontrado.");
            return;
        }
        ObjectNode r = JSON.createObjectNode();
        r.put("ok", true);
        r.put("id", ped.id);
        r.put("estado", ped.estado);
        r.put("motivo", ped.motivo == null ? "" : ped.motivo);
        r.put("total", ped.total());
        ArrayNode a = r.putArray("itens");
        for (MenuQR.ItemQR i : ped.itens) {
            ObjectNode o = a.addObject();
            o.put("nome", i.designacao);
            o.put("qtd", i.quantidade);
            o.put("total", i.totalComIva());
            o.put("obs", i.obs == null ? "" : i.obs);
        }
        enviar(x, 200, "application/json; charset=utf-8", JSON.writeValueAsBytes(r), false);
    }

    /** No máximo 1 envio a cada 8 segundos e 20 por hora, por telemóvel (IP). */
    private static boolean permitirEnvio(String ip) {
        long agora = System.currentTimeMillis();
        Deque<Long> d = ENVIOS.computeIfAbsent(ip, k -> new ArrayDeque<>());
        synchronized (d) {
            while (!d.isEmpty() && agora - d.peekFirst() > 3_600_000L) {
                d.pollFirst();
            }
            if (!d.isEmpty() && agora - d.peekLast() < 8_000L) {
                return false;
            }
            if (d.size() >= 20) {
                return false;
            }
            d.addLast(agora);
        }
        if (ENVIOS.size() > 2000) {
            ENVIOS.clear();
        }
        return true;
    }

    // =====================================================================
    // AUXILIARES
    // =====================================================================
    private static Map<String, String> parametros(HttpExchange x) {
        Map<String, String> m = new HashMap<>();
        String q = x.getRequestURI().getRawQuery();
        if (q == null) {
            return m;
        }
        for (String par : q.split("&")) {
            int i = par.indexOf('=');
            if (i <= 0) {
                continue;
            }
            try {
                m.put(URLDecoder.decode(par.substring(0, i), "UTF-8"), URLDecoder.decode(par.substring(i + 1), "UTF-8"));
            } catch (Exception ignorar) {
                // parâmetro mal formado: ignora-se
            }
        }
        return m;
    }

    /** Lê até ao limite; null se passar. */
    private static byte[] ler(InputStream in, int limite) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) != -1) {
            if (b.size() + n > limite) {
                return null;
            }
            b.write(buf, 0, n);
        }
        return b.toByteArray();
    }

    private static void erroJson(HttpExchange x, int codigo, String mensagem) throws IOException {
        ObjectNode r = JSON.createObjectNode();
        r.put("ok", false);
        r.put("erro", mensagem);
        enviar(x, codigo, "application/json; charset=utf-8", JSON.writeValueAsBytes(r), false);
    }

    private static void texto(HttpExchange x, int codigo, String t) throws IOException {
        enviar(x, codigo, "text/plain; charset=utf-8", t.getBytes(StandardCharsets.UTF_8), false);
    }

    private static void enviar(HttpExchange x, int codigo, String tipo, byte[] corpo, boolean guardavel) throws IOException {
        x.getResponseHeaders().set("Content-Type", tipo);
        x.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        x.getResponseHeaders().set("Referrer-Policy", "no-referrer");
        if (!guardavel) {
            x.getResponseHeaders().set("Cache-Control", "no-store");
        }
        x.sendResponseHeaders(codigo, corpo.length == 0 ? -1 : corpo.length);
        if (corpo.length > 0) {
            try (OutputStream o = x.getResponseBody()) {
                o.write(corpo);
            }
        }
    }
}
