package util;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.GeneralSecurityException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Restaura os backups completos do sistema (mysqldump), encriptados (.enc) ou não
 * (.sql), na base de dados escolhida. O nome da base gravado dentro do backup é
 * ignorado: nada é escrito fora da base de destino.
 */
public final class RestauroBackup {

    private static final String UTILIZADOR = "root";
    private static final String SENHA_BD = "DoV90x?#";
    private static final int CABECALHO = 32; // salt (16) + IV (16)

    /** Nomes aceites para a base de destino. */
    private static final Pattern NOME_BD = Pattern.compile("[A-Za-z0-9_]{1,64}");

    /** Linhas do dump que criam, apagam ou escolhem a base: levariam o restauro para outra base. */
    private static final Pattern LINHA_DE_BASE = Pattern.compile(
            "(?i)^\\s*(?:/\\*!\\d+\\s*)?(?:(?:CREATE|DROP)\\s+(?:DATABASE|SCHEMA)\\b.*|USE\\s+`?[^`;\\s]+`?\\s*);\\s*$");

    private RestauroBackup() {
    }

    /** A senha não abre o ficheiro (ou o ficheiro está danificado). */
    public static class SenhaErrada extends IOException {
        public SenhaErrada() {
            super("A senha não abre este backup, ou o ficheiro está danificado.");
        }
    }

    public static boolean encriptado(File f) {
        return f.getName().toLowerCase().endsWith(".enc");
    }

    public static boolean nomeValido(String bd) {
        return NOME_BD.matcher(bd).matches()
                && !bd.equalsIgnoreCase("mysql") && !bd.equalsIgnoreCase("information_schema")
                && !bd.equalsIgnoreCase("performance_schema") && !bd.equalsIgnoreCase("sys");
    }

    // =====================================================================
    // DESENCRIPTAR
    // =====================================================================
    /**
     * Desencripta para um ficheiro temporário, que quem chama tem de apagar.
     * Com senha null experimenta as senhas com que o próprio sistema encripta.
     */
    public static File desencriptar(File enc, String senha) throws IOException, GeneralSecurityException {
        String[] senhas = senha != null ? new String[]{senha}
                : new String[]{BackupUsb.SENHA, BackupService.SENHA_PADRAO};
        for (String s : senhas) {
            File destino = Files.createTempFile("kitanda_restauro", ".sql").toFile();
            boolean ok = false;
            try {
                ok = desencriptar(enc, destino, s);
            } finally {
                if (!ok) {
                    destino.delete();
                }
            }
            if (ok) {
                return destino;
            }
        }
        throw new SenhaErrada();
    }

    private static boolean desencriptar(File enc, File destino, String senha) throws IOException, GeneralSecurityException {
        if (enc.length() <= CABECALHO) {
            throw new IOException("O ficheiro está vazio ou incompleto.");
        }
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(enc)));
             OutputStream out = new BufferedOutputStream(new FileOutputStream(destino))) {
            byte[] salt = new byte[16];
            byte[] iv = new byte[16];
            in.readFully(salt);
            in.readFully(iv);
            byte[] chave = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(new PBEKeySpec(senha.toCharArray(), salt, 65536, 128)).getEncoded();
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(chave, "AES"), new IvParameterSpec(iv));

            byte[] b = new byte[8192];
            boolean primeiro = true;
            int n;
            while ((n = in.read(b)) > 0) {
                byte[] claro = cipher.update(b, 0, n);
                if (claro != null && claro.length > 0) {
                    // com a senha errada saem bytes ao acaso: não vale a pena ler o resto
                    if (primeiro && !pareceTexto(claro)) {
                        return false;
                    }
                    primeiro = false;
                    out.write(claro);
                }
            }
            // não usar CipherInputStream: no Java 8 esconde o erro de um ficheiro cortado
            out.write(cipher.doFinal());
            return true;
        } catch (javax.crypto.BadPaddingException | javax.crypto.IllegalBlockSizeException e) {
            return false;
        }
    }

    private static boolean pareceTexto(byte[] b) {
        for (int i = 0; i < Math.min(b.length, 64); i++) {
            if (b[i] >= 0 && b[i] < 32 && b[i] != '\n' && b[i] != '\r' && b[i] != '\t') {
                return false;
            }
        }
        return true;
    }

    // =====================================================================
    // RESTAURAR
    // =====================================================================
    /** Backup completo, com a estrutura das tabelas; os do separador Backup só trazem INSERT. */
    public static boolean temEstrutura(File sql) throws IOException {
        try (BufferedReader r = leitor(sql)) {
            String linha;
            while ((linha = r.readLine()) != null) {
                if (linha.startsWith("CREATE TABLE")) {
                    return true;
                }
                if (linha.startsWith("INSERT INTO")) {
                    return false;
                }
            }
        }
        return false;
    }

    /** Só um dump que chegou ao fim tem "Dump completed" (mysqldump) ou a reposição do charset (MySQL Administrator). */
    public static boolean completo(File sql) throws IOException {
        try (RandomAccessFile f = new RandomAccessFile(sql, "r")) {
            byte[] fim = new byte[(int) Math.min(f.length(), 4096)];
            f.seek(f.length() - fim.length);
            f.readFully(fim);
            String texto = new String(fim, StandardCharsets.ISO_8859_1);
            return texto.contains("-- Dump completed")
                    || texto.contains("SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT");
        }
    }

    public static List<String> bases() throws SQLException {
        List<String> nomes = new ArrayList<>();
        try (Connection cn = ligar(""); Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SHOW DATABASES")) {
            while (rs.next()) {
                if (nomeValido(rs.getString(1))) {
                    nomes.add(rs.getString(1));
                }
            }
        }
        return nomes;
    }

    public static Connection ligar(String bd) throws SQLException {
        String[] srv = BDConexao.servidor();
        return DriverManager.getConnection("jdbc:mysql://" + srv[0] + ":" + srv[1] + "/" + bd
                + "?useSSL=false&zeroDateTimeBehavior=convertToNull", UTILIZADOR, SENHA_BD);
    }

    /**
     * Substitui a base de destino pelo conteúdo do backup: fica igual ao backup, sem
     * tabelas que só existiam antes. Quem chama faz primeiro a cópia de segurança.
     *
     * @return número de tabelas restauradas
     */
    public static int restaurar(File sql, String bd) throws Exception {
        if (!nomeValido(bd)) {
            throw new IOException("Nome de base de dados inválido: " + bd);
        }
        String cliente = clienteMysql(); // antes de apagar seja o que for
        if (!completo(sql)) {
            throw new IOException("O backup está incompleto (falta o fim do ficheiro). Nada foi alterado.");
        }
        try (Connection cn = ligar(""); Statement st = cn.createStatement()) {
            st.executeUpdate("DROP DATABASE IF EXISTS `" + bd + "`");
            st.executeUpdate("CREATE DATABASE `" + bd + "` DEFAULT CHARACTER SET latin1");
        }
        correrCliente(cliente, sql, bd);
        try (Connection cn = ligar(""); Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM information_schema.tables"
                     + " WHERE table_schema = '" + bd + "' AND table_type = 'BASE TABLE'")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /** Pelo mysql.exe e não por JDBC: só ele entende os DELIMITER das rotinas e triggers. */
    private static void correrCliente(String cliente, File sql, String bd) throws Exception {
        String[] srv = BDConexao.servidor();
        ProcessBuilder pb = new ProcessBuilder(cliente, "-u" + UTILIZADOR, "-h", srv[0], "-P", srv[1],
                "--default-character-set=utf8", bd);
        pb.environment().put("MYSQL_PWD", SENHA_BD);
        pb.redirectErrorStream(true);
        Process p = pb.start();

        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        Thread leitura = new Thread(() -> {
            try (InputStream in = p.getInputStream()) {
                byte[] b = new byte[4096];
                int n;
                while ((n = in.read(b)) > 0) {
                    saida.write(b, 0, n);
                }
            } catch (IOException e) {
                // o processo terminou: o código de saída diz o resto
            }
        }, "RestauroBackup-saida");
        leitura.start();

        IOException falha = null;
        // ISO_8859_1 nos dois lados: os bytes passam tal como estão no ficheiro
        try (BufferedReader r = leitor(sql);
             BufferedWriter w = new BufferedWriter(new OutputStreamWriter(p.getOutputStream(), StandardCharsets.ISO_8859_1))) {
            String linha;
            while ((linha = r.readLine()) != null) {
                if (linha.length() < 300 && LINHA_DE_BASE.matcher(linha).matches()) {
                    continue;
                }
                w.write(linha);
                w.write('\n');
            }
        } catch (IOException e) {
            falha = e; // o mysql.exe parou num erro e fechou a entrada
        }
        int codigo = p.waitFor();
        leitura.join();
        if (codigo != 0 || falha != null) {
            String motivo = saida.toString("UTF-8").trim();
            throw new IOException("O restauro parou a meio: "
                    + (motivo.isEmpty() && falha != null ? falha.getMessage() : motivo), falha);
        }
    }

    private static BufferedReader leitor(File f) throws IOException {
        return new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.ISO_8859_1));
    }

    private static String clienteMysql() throws IOException {
        for (String raiz : new String[]{"C:\\Program Files (x86)\\MySQL\\", "C:\\Program Files\\MySQL\\"}) {
            for (String versao : new String[]{"5.1", "5.5"}) {
                File f = new File(raiz + "MySQL Server " + versao + "\\bin\\mysql.exe");
                if (f.isFile()) {
                    return f.getPath();
                }
            }
        }
        for (String pasta : String.valueOf(System.getenv("PATH")).split(File.pathSeparator)) {
            File f = new File(pasta, "mysql.exe");
            if (f.isFile()) {
                return f.getPath();
            }
        }
        throw new IOException("Não foi encontrado o mysql.exe neste computador. Nada foi alterado.");
    }
}
