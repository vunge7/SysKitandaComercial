package comercial.restaurante.menuqr;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import util.BDConexao;
import util.DVML;

/**
 * Menu digital das mesas (pedido de 2026-12-10): o cliente lê o QR code da
 * mesa no telemóvel/iPad, vê o menu e faz o pedido. O pedido fica PENDENTE
 * até um empregado o aceitar no sistema; só então entra na mesa (tb_pedido /
 * tb_item_pedidos, como se o empregado o tivesse lançado) e sai o talão da
 * cozinha/bar. O telemóvel nunca emite documentos: a conta e a factura
 * continuam no balcão.
 *
 * <p>
 * Tabelas próprias (criadas na primeira utilização):
 * <ul>
 * <li>menu_qr_mesa: código secreto (token) de cada mesa, que vai no QR;</li>
 * <li>menu_qr_categoria_oculta: categorias que não aparecem no menu (ex.:
 * ingredientes);</li>
 * <li>menu_qr_pedido / menu_qr_item: pedidos feitos no telemóvel.</li>
 * </ul>
 * A configuração do servidor (ligado, porta, armazém...) é deste computador e
 * fica em menuqr.properties, ao lado do whatsapp.properties.
 */
public final class MenuQR {

    public static final String PENDENTE = "PENDENTE";
    public static final String ACEITE = "ACEITE";
    public static final String RECUSADO = "RECUSADO";

    /** Limites do que um telemóvel pode enviar. */
    public static final int MAX_LINHAS = 30;
    public static final int MAX_QTD = 20;
    public static final int MAX_OBS = 200;
    public static final int MAX_PENDENTES_MESA = 3;

    private static volatile boolean estruturaVerificada;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private MenuQR() {
    }

    // =====================================================================
    // CONFIGURAÇÃO (por computador)
    // =====================================================================
    public static final class Config {

        public boolean activo;
        public int porta = 8085;
        public int armazem = 1;
        /** Endereço que vai nos QR codes; vazio = o IP deste PC na rede local. */
        public String endereco = "";
        public boolean imprimirTalao = true;
        /** Mostrar o aviso de pedidos novos neste PC (mesmo sem ser o do servidor). */
        public boolean avisar;
        /** Nome da rede Wi-Fi impresso nos cartões das mesas (opcional). */
        public String wifi = "";
    }

    private static final File FICHEIRO = new File("menuqr.properties");

    public static synchronized Config lerConfig() {
        Config c = new Config();
        if (!FICHEIRO.exists()) {
            return c;
        }
        Properties p = new Properties();
        try (InputStream in = new FileInputStream(FICHEIRO)) {
            p.load(in);
        } catch (Exception e) {
            e.printStackTrace();
            return c;
        }
        c.activo = "true".equalsIgnoreCase(p.getProperty("activo", "false"));
        c.porta = inteiro(p.getProperty("porta"), 8085);
        c.armazem = inteiro(p.getProperty("armazem"), 1);
        c.endereco = p.getProperty("endereco", "").trim();
        c.imprimirTalao = !"false".equalsIgnoreCase(p.getProperty("imprimir_talao", "true"));
        c.avisar = "true".equalsIgnoreCase(p.getProperty("avisar", String.valueOf(c.activo)));
        c.wifi = p.getProperty("wifi", "").trim();
        return c;
    }

    public static synchronized void gravarConfig(Config c) throws Exception {
        Properties p = new Properties();
        p.setProperty("activo", String.valueOf(c.activo));
        p.setProperty("porta", String.valueOf(c.porta));
        p.setProperty("armazem", String.valueOf(c.armazem));
        p.setProperty("endereco", c.endereco == null ? "" : c.endereco.trim());
        p.setProperty("imprimir_talao", String.valueOf(c.imprimirTalao));
        p.setProperty("avisar", String.valueOf(c.avisar));
        p.setProperty("wifi", c.wifi == null ? "" : c.wifi.trim());
        try (OutputStream out = new FileOutputStream(FICHEIRO)) {
            p.store(out, "Menu QR das mesas (restaurante)");
        }
    }

    private static int inteiro(String s, int seFalhar) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return seFalhar;
        }
    }

    /** IPv4 deste PC na rede local (Wi-Fi/cabo), ignorando adaptadores virtuais. */
    public static String ipLocal() {
        String reserva = null;
        try {
            Enumeration<NetworkInterface> ifs = NetworkInterface.getNetworkInterfaces();
            while (ifs != null && ifs.hasMoreElements()) {
                NetworkInterface ni = ifs.nextElement();
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) {
                    continue;
                }
                String nome = (ni.getDisplayName() + " " + ni.getName()).toLowerCase();
                boolean virtual = nome.contains("virtual") || nome.contains("vmware") || nome.contains("vbox")
                        || nome.contains("hyper-v") || nome.contains("vethernet") || nome.contains("wsl")
                        || nome.contains("docker") || nome.contains("tap") || nome.contains("vpn");
                for (InetAddress a : Collections.list(ni.getInetAddresses())) {
                    if (a instanceof Inet4Address && a.isSiteLocalAddress()) {
                        if (!virtual) {
                            return a.getHostAddress();
                        }
                        if (reserva == null) {
                            reserva = a.getHostAddress();
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return reserva != null ? reserva : "127.0.0.1";
    }

    /** Endereço base dos QR codes, ex.: http://192.168.1.10:8085 */
    public static String enderecoBase(Config c) {
        String e = c.endereco == null ? "" : c.endereco.trim();
        if (e.isEmpty()) {
            return "http://" + ipLocal() + ":" + c.porta;
        }
        if (!e.startsWith("http://") && !e.startsWith("https://")) {
            e = "http://" + e;
        }
        while (e.endsWith("/")) {
            e = e.substring(0, e.length() - 1);
        }
        return e;
    }

    public static String enderecoMesa(Config c, String token) {
        return enderecoBase(c) + "/m/" + token;
    }

    // =====================================================================
    // ESTRUTURA
    // =====================================================================
    public static void garantirEstrutura(Connection cn) throws SQLException {
        if (estruturaVerificada) {
            return;
        }
        try (Statement st = cn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS menu_qr_mesa ("
                    + " fk_mesa INT NOT NULL PRIMARY KEY,"
                    + " token VARCHAR(40) NOT NULL,"
                    + " data_criacao DATETIME NOT NULL,"
                    + " UNIQUE KEY uk_menu_qr_mesa_token (token)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8");
            st.execute("CREATE TABLE IF NOT EXISTS menu_qr_categoria_oculta ("
                    + " fk_tipo_produto INT NOT NULL PRIMARY KEY"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8");
            st.execute("CREATE TABLE IF NOT EXISTS menu_qr_pedido ("
                    + " id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                    + " fk_mesa INT NOT NULL,"
                    + " nome_cliente VARCHAR(80) NULL,"
                    + " obs VARCHAR(300) NULL,"
                    + " ip VARCHAR(60) NULL,"
                    + " data_pedido DATETIME NOT NULL,"
                    + " estado VARCHAR(15) NOT NULL DEFAULT 'PENDENTE' COMMENT 'PENDENTE, ACEITE, RECUSADO',"
                    + " motivo VARCHAR(200) NULL COMMENT 'motivo da recusa, mostrado ao cliente',"
                    + " fk_pedido INT NULL COMMENT 'tb_pedido onde os itens entraram',"
                    + " fk_usuario INT NULL,"
                    + " data_decisao DATETIME NULL,"
                    + " KEY idx_menu_qr_pedido_estado (estado, data_pedido),"
                    + " KEY idx_menu_qr_pedido_mesa (fk_mesa, estado)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8");
            st.execute("CREATE TABLE IF NOT EXISTS menu_qr_item ("
                    + " id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                    + " fk_menu_qr_pedido INT NOT NULL,"
                    + " fk_produto INT NOT NULL,"
                    + " designacao VARCHAR(700) NULL,"
                    + " quantidade INT NOT NULL,"
                    + " preco DECIMAL(30,6) NOT NULL COMMENT 'preço unitário sem IVA no momento do pedido',"
                    + " taxa_iva DOUBLE NOT NULL DEFAULT 0,"
                    + " obs VARCHAR(200) NULL,"
                    + " KEY idx_menu_qr_item_pedido (fk_menu_qr_pedido)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8");
        }
        estruturaVerificada = true;
    }

    /** Ligação nova com as tabelas garantidas; quem chama fecha-a. */
    static Connection ligar() throws SQLException {
        Connection cn = BDConexao.novaLigacao();
        garantirEstrutura(cn);
        return cn;
    }

    // =====================================================================
    // MESAS E CÓDIGOS
    // =====================================================================
    public static final class Mesa {

        public final int codigo;
        public final String designacao;
        public final String token;

        Mesa(int codigo, String designacao, String token) {
            this.codigo = codigo;
            this.designacao = designacao;
            this.token = token;
        }
    }

    private static String novoToken() {
        byte[] b = new byte[12];
        ALEATORIO.nextBytes(b);
        StringBuilder sb = new StringBuilder();
        for (byte x : b) {
            sb.append(String.format("%02x", x & 0xff));
        }
        return sb.toString();
    }

    /** Mesas de sala (sem a do balcão e a das facturas penduradas), cada uma com o seu código (criado se faltar). */
    public static List<Mesa> mesas() throws SQLException {
        List<Mesa> l = new ArrayList<>();
        try (Connection cn = ligar()) {
            List<Integer> semCodigo = new ArrayList<>();
            try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery("SELECT m.pk_mesas FROM tb_mesas m"
                    + " WHERE NOT EXISTS (SELECT 1 FROM menu_qr_mesa q WHERE q.fk_mesa = m.pk_mesas)")) {
                while (rs.next()) {
                    semCodigo.add(rs.getInt(1));
                }
            }
            if (!semCodigo.isEmpty()) {
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT IGNORE INTO menu_qr_mesa (fk_mesa, token, data_criacao) VALUES (?, ?, NOW())")) {
                    for (Integer m : semCodigo) {
                        ps.setInt(1, m);
                        ps.setString(2, novoToken());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }
            try (PreparedStatement ps = cn.prepareStatement("SELECT m.pk_mesas, m.designacao, q.token FROM tb_mesas m"
                    + " JOIN menu_qr_mesa q ON q.fk_mesa = m.pk_mesas WHERE m.pk_mesas NOT IN (?, ?)"
                    + " ORDER BY LENGTH(m.designacao), m.designacao")) {
                ps.setInt(1, DVML.MESA_BALCAO);
                ps.setInt(2, DVML.MESA_PENDENTE);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        l.add(new Mesa(rs.getInt(1), rs.getString(2), rs.getString(3)));
                    }
                }
            }
        }
        return l;
    }

    /** Novo código para a mesa: o QR antigo deixa de funcionar (é preciso imprimir de novo). */
    public static void renovarToken(int mesa) throws SQLException {
        try (Connection cn = ligar(); PreparedStatement ps = cn.prepareStatement(
                "UPDATE menu_qr_mesa SET token = ?, data_criacao = NOW() WHERE fk_mesa = ?")) {
            ps.setString(1, novoToken());
            ps.setInt(2, mesa);
            ps.executeUpdate();
        }
    }

    /** Mesa do código, ou null se o código não existir (QR antigo ou inventado). */
    public static Mesa mesaDoToken(String token) throws SQLException {
        if (token == null || !token.matches("[0-9a-f]{16,40}")) {
            return null;
        }
        try (Connection cn = ligar(); PreparedStatement ps = cn.prepareStatement(
                "SELECT m.pk_mesas, m.designacao, q.token FROM menu_qr_mesa q JOIN tb_mesas m ON m.pk_mesas = q.fk_mesa"
                + " WHERE q.token = ? AND m.pk_mesas NOT IN (?, ?)")) {
            ps.setString(1, token);
            ps.setInt(2, DVML.MESA_BALCAO);
            ps.setInt(3, DVML.MESA_PENDENTE);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Mesa(rs.getInt(1), rs.getString(2), rs.getString(3)) : null;
            }
        }
    }

    public static String nomeRestaurante() {
        try (Connection cn = ligar(); Statement st = cn.createStatement();
                ResultSet rs = st.executeQuery("SELECT nome FROM tb_dados_instituicao LIMIT 1")) {
            if (rs.next() && rs.getString(1) != null) {
                return rs.getString(1).trim();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Menu";
    }

    // =====================================================================
    // CATÁLOGO
    // =====================================================================
    public static final class Categoria {

        public final int codigo;
        public final String designacao;
        public final int produtos;
        public boolean visivel;

        Categoria(int codigo, String designacao, int produtos, boolean visivel) {
            this.codigo = codigo;
            this.designacao = designacao;
            this.produtos = produtos;
            this.visivel = visivel;
        }
    }

    public static final class Produto {

        public final int codigo;
        public final String designacao;
        public final int categoria;
        public final double preco;
        public final double taxaIva;
        public final boolean esgotado;
        public final boolean temFoto;

        Produto(int codigo, String designacao, int categoria, double preco, double taxaIva, boolean esgotado, boolean temFoto) {
            this.codigo = codigo;
            this.designacao = designacao;
            this.categoria = categoria;
            this.preco = preco;
            this.taxaIva = taxaIva;
            this.esgotado = esgotado;
            this.temFoto = temFoto;
        }

        /** Preço que o cliente paga (com IVA), arredondado a 2 casas. */
        public double precoComIva() {
            return Math.round(preco * (1 + taxaIva / 100.0) * 100) / 100.0;
        }
    }

    /** Produtos activos vendáveis no armazém (serviços valem sempre), como no ecrã de pedidos. */
    private static final String VENDAVEL = " (p.status IS NULL OR p.status <> 'Desactivo')"
            + " AND (t.fk_familia = ? OR EXISTS (SELECT 1 FROM tb_stock s WHERE s.cod_produto_codigo = p.codigo AND s.cod_armazem = ?))";

    /** Todas as categorias com produtos vendáveis, com a indicação de visível no menu. */
    public static List<Categoria> categorias(int armazem) throws SQLException {
        String sql = "SELECT t.codigo, t.designacao, COUNT(*),"
                + " NOT EXISTS (SELECT 1 FROM menu_qr_categoria_oculta o WHERE o.fk_tipo_produto = t.codigo)"
                + " FROM tb_tipo_produto t JOIN tb_produto p ON p.cod_Tipo_Produto = t.codigo WHERE" + VENDAVEL
                + " GROUP BY t.codigo, t.designacao ORDER BY t.designacao";
        List<Categoria> l = new ArrayList<>();
        try (Connection cn = ligar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, DVML.COD_SERVICO);
            ps.setInt(2, armazem);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    l.add(new Categoria(rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getBoolean(4)));
                }
            }
        }
        return l;
    }

    /** Grava as categorias escondidas do menu (numa transacção). */
    public static void gravarCategoriasOcultas(Set<Integer> ocultas) throws SQLException {
        try (Connection cn = ligar()) {
            boolean ac = cn.getAutoCommit();
            cn.setAutoCommit(false);
            try {
                try (Statement st = cn.createStatement()) {
                    st.executeUpdate("DELETE FROM menu_qr_categoria_oculta");
                }
                try (PreparedStatement ps = cn.prepareStatement("INSERT INTO menu_qr_categoria_oculta (fk_tipo_produto) VALUES (?)")) {
                    for (Integer c : ocultas) {
                        ps.setInt(1, c);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                cn.commit();
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            } finally {
                cn.setAutoCommit(ac);
            }
        }
    }

    private static final String COLUNAS_PRODUTO = "SELECT p.codigo, p.designacao, t.codigo, t.fk_familia, p.stocavel,"
            + " (SELECT s.quantidade_existente FROM tb_stock s WHERE s.cod_produto_codigo = p.codigo AND s.cod_armazem = ? LIMIT 1),"
            + " (SELECT pr.preco_venda FROM tb_preco pr WHERE pr.fk_produto = p.codigo ORDER BY pr.pk_preco DESC LIMIT 1),"
            + " (SELECT i.taxa FROM produto_imposto pi JOIN imposto i ON i.pk_imposto = pi.fk_imposto WHERE pi.fk_produto = p.codigo LIMIT 1),"
            + " (p.photo IS NOT NULL AND LENGTH(p.photo) > 0)"
            + " FROM tb_produto p JOIN tb_tipo_produto t ON t.codigo = p.cod_Tipo_Produto";

    private static final String SO_VISIVEIS = " AND NOT EXISTS (SELECT 1 FROM menu_qr_categoria_oculta o WHERE o.fk_tipo_produto = t.codigo)";

    /** O menu: produtos das categorias visíveis, com preço. */
    public static List<Produto> produtosDoMenu(int armazem) throws SQLException {
        String sql = COLUNAS_PRODUTO + " WHERE" + VENDAVEL + SO_VISIVEIS + " ORDER BY t.designacao, p.designacao LIMIT 1500";
        try (Connection cn = ligar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, armazem);
            ps.setInt(2, DVML.COD_SERVICO);
            ps.setInt(3, armazem);
            List<Produto> l = new ArrayList<>();
            for (Produto p : lerProdutos(ps)) {
                if (p.preco > 0) {
                    l.add(p);
                }
            }
            return l;
        }
    }

    /** Os produtos pedidos, se ainda estiverem no menu (o preço é sempre o do sistema, nunca o do telemóvel). */
    static Map<Integer, Produto> produtosPorCodigo(Connection cn, Set<Integer> codigos, int armazem) throws SQLException {
        Map<Integer, Produto> m = new LinkedHashMap<>();
        if (codigos.isEmpty()) {
            return m;
        }
        StringBuilder in = new StringBuilder();
        for (int i = 0; i < codigos.size(); i++) {
            in.append(i == 0 ? "?" : ",?");
        }
        String sql = COLUNAS_PRODUTO + " WHERE p.codigo IN (" + in + ") AND" + VENDAVEL + SO_VISIVEIS;
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            int k = 1;
            ps.setInt(k++, armazem);
            for (Integer c : codigos) {
                ps.setInt(k++, c);
            }
            ps.setInt(k++, DVML.COD_SERVICO);
            ps.setInt(k, armazem);
            for (Produto p : lerProdutos(ps)) {
                if (p.preco > 0) {
                    m.put(p.codigo, p);
                }
            }
        }
        return m;
    }

    private static List<Produto> lerProdutos(PreparedStatement ps) throws SQLException {
        List<Produto> l = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                boolean servico = rs.getInt(4) == DVML.COD_SERVICO;
                boolean stocavel = "true".equals(rs.getString(5));
                boolean esgotado = stocavel && !servico && rs.getDouble(6) <= 0;
                l.add(new Produto(rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getDouble(7), rs.getDouble(8),
                        esgotado, rs.getBoolean(9)));
            }
        }
        return l;
    }

    /** Fotografia do produto, só se estiver no menu; null se não houver. */
    public static byte[] foto(int produto, int armazem) throws SQLException {
        String sql = "SELECT p.photo FROM tb_produto p JOIN tb_tipo_produto t ON t.codigo = p.cod_Tipo_Produto"
                + " WHERE p.codigo = ? AND" + VENDAVEL + SO_VISIVEIS;
        try (Connection cn = ligar(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, produto);
            ps.setInt(2, DVML.COD_SERVICO);
            ps.setInt(3, armazem);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBytes(1) : null;
            }
        }
    }

    // =====================================================================
    // PEDIDOS DO TELEMÓVEL
    // =====================================================================
    /** Linha pedida pelo cliente (só o código, a quantidade e a observação contam). */
    public static final class LinhaPedida {

        public int produto;
        public int quantidade;
        public String obs;
    }

    public static final class ItemQR {

        public int produto;
        public String designacao;
        public int quantidade;
        public double preco;
        public double taxaIva;
        public String obs;

        public double totalComIva() {
            return Math.round(quantidade * preco * (1 + taxaIva / 100.0) * 100) / 100.0;
        }
    }

    public static final class PedidoQR {

        public int id;
        public int mesa;
        public String designacaoMesa;
        public String nomeCliente;
        public String obs;
        public Date data;
        public String estado;
        public String motivo;
        public final List<ItemQR> itens = new ArrayList<>();

        public double total() {
            double t = 0;
            for (ItemQR i : itens) {
                t += i.totalComIva();
            }
            return Math.round(t * 100) / 100.0;
        }
    }

    /** Recusa do pedido do telemóvel, com a mensagem para o cliente. */
    public static final class PedidoInvalido extends Exception {

        public PedidoInvalido(String mensagem) {
            super(mensagem);
        }
    }

    private static String limpar(String s, int max) {
        if (s == null) {
            return "";
        }
        // sem caracteres de controlo; o resto é escapado onde for mostrado
        String t = s.replaceAll("[\\p{Cntrl}&&[^\\n]]", " ").replace('\n', ' ').trim();
        return t.length() > max ? t.substring(0, max) : t;
    }

    /**
     * Grava o pedido do telemóvel como PENDENTE. Os preços e a disponibilidade
     * são confirmados aqui; nada do que vem do telemóvel é aceite sem
     * verificação.
     *
     * @return o número do pedido
     */
    public static int registar(Mesa mesa, List<LinhaPedida> linhas, String nomeCliente, String obs, String ip, int armazem)
            throws SQLException, PedidoInvalido {
        if (linhas == null || linhas.isEmpty()) {
            throw new PedidoInvalido("O pedido está vazio.");
        }
        if (linhas.size() > MAX_LINHAS) {
            throw new PedidoInvalido("Pedido grande demais: no máximo " + MAX_LINHAS + " linhas de cada vez.");
        }
        Set<Integer> codigos = new HashSet<>();
        for (LinhaPedida l : linhas) {
            if (l.quantidade < 1 || l.quantidade > MAX_QTD) {
                throw new PedidoInvalido("Quantidade inválida (de 1 a " + MAX_QTD + " por linha).");
            }
            codigos.add(l.produto);
        }
        try (Connection cn = ligar()) {
            boolean ac = cn.getAutoCommit();
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT COUNT(*) FROM menu_qr_pedido WHERE fk_mesa = ? AND estado = ?")) {
                    ps.setInt(1, mesa.codigo);
                    ps.setString(2, PENDENTE);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) >= MAX_PENDENTES_MESA) {
                            throw new PedidoInvalido("Esta mesa já tem pedidos à espera de confirmação. Aguarde um momento, por favor.");
                        }
                    }
                }
                Map<Integer, Produto> produtos = produtosPorCodigo(cn, codigos, armazem);
                for (LinhaPedida l : linhas) {
                    Produto p = produtos.get(l.produto);
                    if (p == null) {
                        throw new PedidoInvalido("Um dos produtos já não está disponível. Actualize o menu, por favor.");
                    }
                    if (p.esgotado) {
                        throw new PedidoInvalido("\"" + p.designacao + "\" esgotou entretanto. Retire-o do pedido, por favor.");
                    }
                }
                int id;
                try (PreparedStatement ps = cn.prepareStatement("INSERT INTO menu_qr_pedido"
                        + " (fk_mesa, nome_cliente, obs, ip, data_pedido, estado) VALUES (?, ?, ?, ?, NOW(), ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, mesa.codigo);
                    ps.setString(2, limpar(nomeCliente, 80));
                    ps.setString(3, limpar(obs, 300));
                    ps.setString(4, limpar(ip, 60));
                    ps.setString(5, PENDENTE);
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) {
                        k.next();
                        id = k.getInt(1);
                    }
                }
                try (PreparedStatement ps = cn.prepareStatement("INSERT INTO menu_qr_item"
                        + " (fk_menu_qr_pedido, fk_produto, designacao, quantidade, preco, taxa_iva, obs) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                    for (LinhaPedida l : linhas) {
                        Produto p = produtos.get(l.produto);
                        ps.setInt(1, id);
                        ps.setInt(2, p.codigo);
                        ps.setString(3, p.designacao);
                        ps.setInt(4, l.quantidade);
                        ps.setDouble(5, p.preco);
                        ps.setDouble(6, p.taxaIva);
                        ps.setString(7, limpar(l.obs, MAX_OBS));
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                cn.commit();
                return id;
            } catch (SQLException | PedidoInvalido | RuntimeException e) {
                cn.rollback();
                throw e;
            } finally {
                cn.setAutoCommit(ac);
            }
        }
    }

    /** Estado de um pedido, só se for da mesa do código (o cliente não vê pedidos de outras mesas). */
    public static PedidoQR estado(Mesa mesa, int id) throws SQLException {
        List<PedidoQR> l = ler(" WHERE q.id = ? AND q.fk_mesa = ?", id, mesa.codigo);
        return l.isEmpty() ? null : l.get(0);
    }

    /** Pedidos à espera de confirmação, o mais antigo primeiro. */
    public static List<PedidoQR> pendentes() throws SQLException {
        return ler(" WHERE q.estado = '" + PENDENTE + "' ORDER BY q.data_pedido, q.id LIMIT 100");
    }

    /** Pedidos já decididos hoje, o mais recente primeiro (histórico do ecrã). */
    public static List<PedidoQR> decididosHoje() throws SQLException {
        return ler(" WHERE q.estado <> '" + PENDENTE + "' AND q.data_pedido >= CURDATE() ORDER BY q.data_decisao DESC, q.id DESC LIMIT 200");
    }

    public static int contarPendentes() throws SQLException {
        try (Connection cn = ligar(); PreparedStatement ps = cn.prepareStatement(
                "SELECT COUNT(*) FROM menu_qr_pedido WHERE estado = ?")) {
            ps.setString(1, PENDENTE);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Número do pedido pendente mais recente (para saber se chegou um novo). */
    public static int ultimoPendente() throws SQLException {
        try (Connection cn = ligar(); PreparedStatement ps = cn.prepareStatement(
                "SELECT COALESCE(MAX(id), 0) FROM menu_qr_pedido WHERE estado = ?")) {
            ps.setString(1, PENDENTE);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private static List<PedidoQR> ler(String filtro, Object... parametros) throws SQLException {
        String sql = "SELECT q.id, q.fk_mesa, m.designacao, q.nome_cliente, q.obs, q.data_pedido, q.estado, q.motivo"
                + " FROM menu_qr_pedido q JOIN tb_mesas m ON m.pk_mesas = q.fk_mesa" + filtro;
        Map<Integer, PedidoQR> mapa = new LinkedHashMap<>();
        try (Connection cn = ligar()) {
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                for (int i = 0; i < parametros.length; i++) {
                    ps.setObject(i + 1, parametros[i]);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        PedidoQR p = new PedidoQR();
                        p.id = rs.getInt(1);
                        p.mesa = rs.getInt(2);
                        p.designacaoMesa = rs.getString(3);
                        p.nomeCliente = rs.getString(4);
                        p.obs = rs.getString(5);
                        Timestamp t = rs.getTimestamp(6);
                        p.data = t == null ? null : new Date(t.getTime());
                        p.estado = rs.getString(7);
                        p.motivo = rs.getString(8);
                        mapa.put(p.id, p);
                    }
                }
            }
            if (mapa.isEmpty()) {
                return new ArrayList<>();
            }
            StringBuilder in = new StringBuilder();
            for (Integer id : mapa.keySet()) {
                in.append(in.length() == 0 ? "" : ",").append(id);
            }
            try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(
                    "SELECT fk_menu_qr_pedido, fk_produto, designacao, quantidade, preco, taxa_iva, obs FROM menu_qr_item"
                    + " WHERE fk_menu_qr_pedido IN (" + in + ") ORDER BY id")) {
                while (rs.next()) {
                    ItemQR i = new ItemQR();
                    i.produto = rs.getInt(2);
                    i.designacao = rs.getString(3);
                    i.quantidade = rs.getInt(4);
                    i.preco = rs.getDouble(5);
                    i.taxaIva = rs.getDouble(6);
                    i.obs = rs.getString(7);
                    mapa.get(rs.getInt(1)).itens.add(i);
                }
            }
        }
        return new ArrayList<>(mapa.values());
    }

    // =====================================================================
    // DECISÃO DO EMPREGADO
    // =====================================================================
    /**
     * Aceita o pedido: os itens entram no pedido aberto da mesa (criado se não
     * houver), como se o empregado os tivesse lançado no ecrã de pedidos
     * (lugar do balcão, enviado à cozinha). Tudo numa transacção.
     *
     * @return os itens criados em tb_item_pedidos (para os talões)
     * @throws SQLException se o pedido já tiver sido decidido noutro posto
     */
    public static List<Integer> aceitar(int idPedidoQR, int idUsuario) throws SQLException {
        List<Integer> criados = new ArrayList<>();
        try (Connection cn = ligar()) {
            boolean ac = cn.getAutoCommit();
            cn.setAutoCommit(false);
            try {
                int mesa;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT fk_mesa, estado FROM menu_qr_pedido WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, idPedidoQR);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("O pedido " + idPedidoQR + " não existe.");
                        }
                        if (!PENDENTE.equals(rs.getString(2))) {
                            throw new SQLException("O pedido " + idPedidoQR + " já foi " + rs.getString(2).toLowerCase() + " noutro posto.");
                        }
                        mesa = rs.getInt(1);
                    }
                }
                int pedido = 0;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT MAX(pk_pedido) FROM tb_pedido WHERE fk_mesas = ? AND status_pedido = 0")) {
                    ps.setInt(1, mesa);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            pedido = rs.getInt(1);
                        }
                    }
                }
                if (pedido == 0) {
                    // as mesmas colunas que a função PEDIDO_CRIAR preenche
                    try (PreparedStatement ps = cn.prepareStatement(
                            "INSERT INTO tb_pedido (data_pedido, hora_pedido, fk_mesas, status_pedido)"
                            + " VALUES (CURDATE(), CURTIME(), ?, 0)", Statement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, mesa);
                        ps.executeUpdate();
                        try (ResultSet k = ps.getGeneratedKeys()) {
                            k.next();
                            pedido = k.getInt(1);
                        }
                    }
                }
                // as mesmas colunas que ITEM_PEDIDO_CRIAR (ecrã de pedidos): preço sem IVA, total = qtd x preço
                try (PreparedStatement sel = cn.prepareStatement(
                        "SELECT fk_produto, quantidade, preco, obs FROM menu_qr_item WHERE fk_menu_qr_pedido = ? ORDER BY id");
                        PreparedStatement ins = cn.prepareStatement("INSERT INTO tb_item_pedidos"
                                + " (fk_lugares, fk_produtos, qtd, fk_pedidos, status_convertido, total_item,"
                                + " status_enviado, status_efectuado, data_entrega, obs, preco)"
                                + " VALUES (?, ?, ?, ?, 0, ?, 1, 0, NOW(), ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                    sel.setInt(1, idPedidoQR);
                    try (ResultSet rs = sel.executeQuery()) {
                        while (rs.next()) {
                            int qtd = rs.getInt(2);
                            double preco = rs.getDouble(3);
                            String obs = rs.getString(4);
                            ins.setInt(1, DVML.LUGAR_BALCAO);
                            ins.setInt(2, rs.getInt(1));
                            ins.setInt(3, qtd);
                            ins.setInt(4, pedido);
                            ins.setDouble(5, qtd * preco);
                            ins.setString(6, obs == null || obs.isEmpty() ? "Menu QR" : "Menu QR: " + obs);
                            ins.setDouble(7, preco);
                            ins.executeUpdate();
                            try (ResultSet k = ins.getGeneratedKeys()) {
                                if (k.next()) {
                                    criados.add(k.getInt(1));
                                }
                            }
                        }
                    }
                }
                try (PreparedStatement ps = cn.prepareStatement("UPDATE menu_qr_pedido SET estado = ?, fk_pedido = ?,"
                        + " fk_usuario = ?, data_decisao = NOW() WHERE id = ?")) {
                    ps.setString(1, ACEITE);
                    ps.setInt(2, pedido);
                    ps.setInt(3, idUsuario);
                    ps.setInt(4, idPedidoQR);
                    ps.executeUpdate();
                }
                cn.commit();
                return criados;
            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            } finally {
                cn.setAutoCommit(ac);
            }
        }
    }

    /** Recusa o pedido; o motivo aparece no telemóvel do cliente. */
    public static void recusar(int idPedidoQR, int idUsuario, String motivo) throws SQLException {
        try (Connection cn = ligar(); PreparedStatement ps = cn.prepareStatement("UPDATE menu_qr_pedido SET estado = ?,"
                + " motivo = ?, fk_usuario = ?, data_decisao = NOW() WHERE id = ? AND estado = ?")) {
            ps.setString(1, RECUSADO);
            ps.setString(2, limpar(motivo, 200));
            ps.setInt(3, idUsuario);
            ps.setInt(4, idPedidoQR);
            ps.setString(5, PENDENTE);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("O pedido " + idPedidoQR + " já foi decidido noutro posto.");
            }
        }
    }
}
