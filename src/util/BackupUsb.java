/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;


import java.sql.Connection;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.io.*;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.text.SimpleDateFormat;
import java.nio.charset.StandardCharsets;
import java.awt.Window;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import javax.swing.SwingUtilities;
import util.ui.AvisoBackup;

public class BackupUsb {

    static final String SENHA = "MinhaSenhaForte123"; // a mesma de sempre no comercial: os backups antigos continuam a abrir // 🔑 Trocar por senha segura
    private static final String ALGORITMO = "AES/CBC/PKCS5Padding";
    private static final long LIMITE_ESPERA_SAIDA_MS = 15 * 60 * 1000;

    private static Thread threadBackup;
    private static boolean ganchoSaidaInstalado;
    private static long limiteSaida;
    private static final String FICHEIRO_ERROS = "Before\\bd\\backup_erros.log";
    /** Existe enquanto uma cópia não terminar bem; tem as pastas que ela começou. */
    private static final String FICHEIRO_PENDENTE = "Before\\bd\\backup_pendente.txt";
    private static final String FICHEIRO_TRINCO = "Before\\bd\\backup.lock";

    public static void main(String[] args) {
        realizarBackup();
    }

    /**
     * Corre o backup sem ocupar a interface. Se já houver um a correr, não
     * começa outro. A aplicação não fecha a meio: ver {@link #aguardarFim()}.
     */
    public static void iniciarEmSegundoPlano() {
        iniciar(false);
    }

    /**
     * No arranque: se a última cópia não chegou ao fim (o computador foi desligado
     * logo a seguir a sair, por exemplo) ou falhou, repete-a sem incomodar ninguém.
     */
    public static void retomarSeFicouPorTerminar() {
        if (noSistema(FICHEIRO_PENDENTE).exists()) {
            iniciar(true);
        }
    }

    private static synchronized void iniciar(boolean soSePendente) {
        if (backupEmCurso()) {
            return;
        }
        if (!ganchoSaidaInstalado) {
            // cobre todas as saídas: System.exit, fecho da janela, fim de sessão
            Runtime.getRuntime().addShutdownHook(new Thread(BackupUsb::aguardarFim, "BackupUsb-saida"));
            ganchoSaidaInstalado = true;
        }
        threadBackup = new Thread(() -> backupComAviso(soSePendente), "BackupUsb");
        threadBackup.setPriority(Thread.MIN_PRIORITY);
        threadBackup.start();
    }

    private static void backupComAviso(boolean soSePendente) {
        List<String> falhas = realizarBackup(soSePendente);
        // já a sair, este aviso não chega a aparecer: a cópia repete-se no próximo arranque
        if (!falhas.isEmpty()) {
            SwingUtilities.invokeLater(() -> AvisoBackup.mostrar(falhas, FICHEIRO_ERROS));
        }
    }

    public static synchronized boolean backupEmCurso() {
        return threadBackup != null && threadBackup.isAlive();
    }

    /**
     * Espera que o backup termine, com um limite para um mysqldump preso não
     * impedir a aplicação de fechar. Passado o limite, o backup anterior continua
     * intacto, porque só é apagado depois de o novo estar pronto.
     */
    private static void aguardarFim() {
        Thread backup;
        long limite;
        synchronized (BackupUsb.class) {
            backup = threadBackup;
            if (limiteSaida == 0) {
                limiteSaida = System.currentTimeMillis() + LIMITE_ESPERA_SAIDA_MS;
            }
            limite = limiteSaida;
        }
        if (backup == null || !backup.isAlive()) {
            return;
        }
        // o próprio Java retira as janelas ao encerrar; falta só deixar abrir o sistema de novo
        SessaoInactiva.parar();
        SingleInstanceManager.libertar();
        try {
            long restante = limite - System.currentTimeMillis();
            if (restante > 0) {
                backup.join(restante);
            }
            if (backup.isAlive()) {
                registarErro("sistema fechado", "a cópia não terminou dentro do limite de espera");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Fecha a aplicação. Com um backup a correr, o sistema desaparece logo do ecrã
     * e o processo só termina quando a cópia acabar: ver {@link #aguardarFim()}.
     */
    public static void sairDaAplicacao() {
        SessaoInactiva.parar();
        for (Window w : Window.getWindows()) {
            try {
                w.dispose();
            } catch (RuntimeException e) {
                e.printStackTrace(); // uma janela com erro não impede a saída
            }
        }
        System.exit(0);
    }

    private static File noSistema(String caminho) {
        return new File(System.getProperty("user.dir"), caminho);
    }

    /** @return os destinos onde a cópia falhou (vazio se correu tudo bem). */
    public static List<String> realizarBackup() {
        return realizarBackup(false);
    }

    /**
     * Uma cópia de cada vez neste computador: quem reabre o sistema logo a seguir a
     * sair pode ainda ter a cópia anterior a terminar, e uma apagaria a pasta da outra.
     */
    private static List<String> realizarBackup(boolean soSePendente) {
        File trinco = noSistema(FICHEIRO_TRINCO);
        trinco.getParentFile().mkdirs();
        try (RandomAccessFile ficheiro = new RandomAccessFile(trinco, "rw");
             FileLock vez = ficheiro.getChannel().lock()) {
            File pendente = noSistema(FICHEIRO_PENDENTE);
            if (soSePendente && !pendente.exists()) {
                return Collections.emptyList(); // a anterior acabou bem entretanto
            }
            limparIncompletas(pendente);
            marcarPendente(null);
            List<String> falhas = copiar();
            if (falhas.isEmpty()) {
                pendente.delete();
            }
            return falhas;
        } catch (IOException e) {
            e.printStackTrace();
            registarErro("pasta do sistema", e.getMessage());
            return copiar(); // sem trinco (pasta só de leitura, por exemplo), como antes
        }
    }

    /** Com pasta nula, começa o ficheiro de novo; senão acrescenta-a. */
    private static void marcarPendente(File pasta) {
        try (FileOutputStream saida = new FileOutputStream(noSistema(FICHEIRO_PENDENTE), pasta != null)) {
            if (pasta != null) {
                saida.write((pasta.getAbsolutePath() + "\r\n").getBytes(StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Uma cópia interrompida deixa o .sql por encriptar, com os dados dos clientes à vista. */
    private static void limparIncompletas(File pendente) throws IOException {
        if (!pendente.exists()) {
            return;
        }
        for (String linha : Files.readAllLines(pendente.toPath(), StandardCharsets.UTF_8)) {
            if (linha.trim().isEmpty()) {
                continue;
            }
            File pasta = new File(linha.trim());
            new File(pasta, "backup.sql").delete();
            new File(pasta, "backup.sql.enc.tmp").delete();
            pasta.delete(); // só sai se ficou vazia
        }
    }

    private static List<String> copiar() {
        List<String> falhas = new ArrayList<>();
        // 📌 Data e Hora
        String data = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        String hora = new SimpleDateFormat("HH-mm-ss").format(new Date());

        // ===============================
        // 1️⃣ Backup nas pendrives (todas com pasta BK)
        // ===============================
        for (File root : File.listRoots()) {
            File pastaBK = new File(root, "BK");
            if (pastaBK.exists() && pastaBK.isDirectory()) {
                try {
                    gravarCopia(new File(pastaBK, data + "\\" + hora));
                } catch (Exception e) {
                    // uma pendrive com problemas não impede as outras cópias
                    e.printStackTrace();
                    String destino = "unidade " + root.getPath();
                    falhas.add(destino);
                    registarErro(destino, e.getMessage());
                }
            }
        }

        // ===============================
        // 2️⃣ Backup na pasta do projeto (mantém só o último)
        // ===============================
        try {
            File dirProjeto = new File(System.getProperty("user.dir") + "\\Before\\bd\\bk_automatico");
            File novo = new File(dirProjeto, data + "\\" + hora);
            gravarCopia(novo);
            // 🔹 Só agora: se a cópia nova falhar, a anterior continua disponível
            apagarAnteriores(dirProjeto, novo);
        } catch (Exception e) {
            e.printStackTrace();
            falhas.add("pasta do sistema");
            registarErro("pasta do sistema", e.getMessage());
        }
        return falhas;
    }

    /** Sem consola na instalação, é aqui que o suporte encontra o motivo da falha. */
    private static void registarErro(String destino, String motivo) {
        File ficheiro = new File(System.getProperty("user.dir"), FICHEIRO_ERROS);
        ficheiro.getParentFile().mkdirs();
        String agora = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        try (PrintWriter saida = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(ficheiro, true), StandardCharsets.UTF_8))) {
            saida.println(agora + " | " + destino + " | " + motivo);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Grava e encripta uma cópia na pasta indicada. Se existir backup.sql.enc, a
     * cópia está completa: o nome final só é dado no fim. Se falhar, não deixa nada.
     */
    private static void gravarCopia(File pasta) throws Exception {
        if (!pasta.isDirectory() && !pasta.mkdirs()) {
            throw new IOException("Não foi possível criar a pasta: " + pasta);
        }
        marcarPendente(pasta);
        File sql = new File(pasta, "backup.sql");
        File temporario = new File(pasta, "backup.sql.enc.tmp");
        File encriptado = new File(pasta, "backup.sql.enc");
        try {
            executarBackup(sql.getAbsolutePath());
            // 🔐 Encripta o ficheiro
            encriptarArquivo(sql, temporario);
            if (!temporario.renameTo(encriptado)) {
                throw new IOException("Não foi possível concluir o ficheiro: " + encriptado);
            }
            System.out.println("🔒 Backup encriptado: " + encriptado.getAbsolutePath());
        } finally {
            sql.delete(); // remove original
            temporario.delete();
            if (!encriptado.exists()) {
                apagarDiretorio(pasta);
            }
        }
    }

    /** Apaga tudo em bk_automatico menos a cópia nova (bk_automatico\data\hora). */
    private static void apagarAnteriores(File dirProjeto, File novo) {
        File pastaDataNova = novo.getParentFile();
        File[] datas = dirProjeto.listFiles();
        if (datas == null) {
            return;
        }
        for (File data : datas) {
            if (!data.equals(pastaDataNova)) {
                apagarDiretorio(data);
                continue;
            }
            File[] horas = data.listFiles();
            if (horas != null) {
                for (File hora : horas) {
                    if (!hora.equals(novo)) {
                        apagarDiretorio(hora);
                    }
                }
            }
        }
    }

    // ===============================
    // Método que executa o mysqldump
    // ===============================
    private static void executarBackup(String arquivoBackup) throws IOException, InterruptedException {
        String mysqldump = "C:\\Program Files (x86)\\MySQL\\MySQL Server 5.1\\bin\\mysqldump.exe";

        String usuario = "root";
        String senha = "DoV90x?#";
        String banco = "kitanda_db";

        ProcessBuilder pb = new ProcessBuilder(
            mysqldump,
            "-u", usuario,
            "-p" + senha,
            // cópia consistente sem bloquear as tabelas (são InnoDB): o sistema continua a gravar
            "--single-transaction",
            "--routines",
            "--events",
            "--triggers",
            "--databases", banco
        );

        pb.redirectErrorStream(true);
        Process processo = pb.start();

        try (InputStream is = processo.getInputStream();
             FileOutputStream fos = new FileOutputStream(arquivoBackup)) {

            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
            fos.flush();
        }

        int retorno = processo.waitFor();
        if (retorno != 0) {
            System.out.println("❌ Erro ao criar backup em: " + arquivoBackup);
            throw new IOException("O mysqldump terminou com o código " + retorno + errosDoDump(new File(arquivoBackup)));
        }
        System.out.println("✅ Backup criado em: " + arquivoBackup);
    }

    /**
     * O erro do mysqldump fica misturado com o dump, no fim do ficheiro. Só as
     * linhas de erro seguem para o registo: o resto são dados dos clientes.
     */
    private static String errosDoDump(File dump) throws IOException {
        try (RandomAccessFile ficheiro = new RandomAccessFile(dump, "r")) {
            byte[] fim = new byte[(int) Math.min(ficheiro.length(), 2048)];
            ficheiro.seek(ficheiro.length() - fim.length);
            ficheiro.readFully(fim);
            StringBuilder erros = new StringBuilder();
            for (String linha : new String(fim, StandardCharsets.UTF_8).split("\\r?\\n")) {
                if (linha.startsWith("mysqldump: ")) {
                    erros.append(" - ").append(linha);
                }
            }
            return erros.toString();
        }
    }

    // ===============================
    // 🔐 Métodos de Encriptação AES
    // ===============================
    private static void encriptarArquivo(File inputFile, File outputFile) throws Exception {
        // Gera chave AES a partir da senha
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(SENHA.toCharArray(), salt, 65536, 128);
        SecretKeySpec chave = new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");

        // Inicializa Cipher
        Cipher cipher = Cipher.getInstance(ALGORITMO);
        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);
        IvParameterSpec ivspec = new IvParameterSpec(iv);
        cipher.init(Cipher.ENCRYPT_MODE, chave, ivspec);

        try (FileInputStream fis = new FileInputStream(inputFile);
             FileOutputStream fos = new FileOutputStream(outputFile)) {

            // Guarda salt e IV no início do ficheiro (necessários para desencriptar depois)
            fos.write(salt);
            fos.write(iv);

            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                byte[] output = cipher.update(buffer, 0, bytesRead);
                if (output != null) fos.write(output);
            }
            byte[] outputBytes = cipher.doFinal();
            if (outputBytes != null) fos.write(outputBytes);
        }
    }

    // ===============================
    // Método utilitário para apagar diretórios
    // ===============================
    private static void apagarDiretorio(File dir) {
        if (dir.isDirectory()) {
            for (File f : dir.listFiles()) {
                apagarDiretorio(f);
            }
        }
        dir.delete();
    }
}


