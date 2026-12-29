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
import java.util.Date;

public class BackupUsb {

    private static final String SENHA = "MinhaSenhaForte123"; // 🔑 Trocar por senha segura
    private static final String ALGORITMO = "AES/CBC/PKCS5Padding";

    public static void main(String[] args) {
        realizarBackup();
    }

    // ===============================
    // Backup em segundo plano (ao entrar no sistema)
    // ===============================
    /** Backup a correr neste momento (null se não houver). */
    private static volatile Thread emCurso;
    private static volatile boolean ganchoInstalado = false;

    /**
     * Faz o mesmo backup sem prender o ecrã: corre numa thread própria, de
     * prioridade baixa, e nunca há dois ao mesmo tempo (um pedido durante um
     * backup em curso é ignorado). Se a aplicação fechar a meio, o fecho
     * espera até 2 minutos para o ficheiro não ficar cortado.
     */
    public static synchronized void realizarBackupEmSegundoPlano() {
        if (emCurso != null && emCurso.isAlive()) {
            System.out.println("Backup já em curso: pedido ignorado.");
            return;
        }
        Thread t = new Thread(() -> {
            long inicio = System.currentTimeMillis();
            try {
                realizarBackup();
            } finally {
                System.out.println("Backup em segundo plano terminado em "
                        + (System.currentTimeMillis() - inicio) / 1000 + " s");
                emCurso = null;
            }
        }, "kitanda-backup");
        t.setDaemon(false);
        t.setPriority(Thread.MIN_PRIORITY);
        instalarGanchoDeFecho();
        emCurso = t;
        t.start();
    }

    /** Espera (no máximo o tempo indicado) que um backup em segundo plano termine. */
    public static void aguardarBackupEmCurso(long maxMillis) {
        Thread t = emCurso;
        if (t != null && t.isAlive() && t != Thread.currentThread()) {
            try {
                t.join(maxMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static void instalarGanchoDeFecho() {
        if (ganchoInstalado) {
            return;
        }
        ganchoInstalado = true;
        Runtime.getRuntime().addShutdownHook(new Thread(() -> aguardarBackupEmCurso(120_000L),
                "kitanda-backup-fecho"));
    }

    public static void realizarBackup() {
        try {
            String[] base = BDConexao.baseEmUso(); // antes de apagar a cópia anterior: sem ligação não se mexe em nada
            // 📌 Data e Hora
            String data = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            String hora = new SimpleDateFormat("HH-mm-ss").format(new Date());

            // ===============================
            // 1️⃣ Backup nas pendrives (todas com pasta BK)
            // ===============================
            File[] roots = File.listRoots();
            for (File root : roots) {
                File pastaBK = new File(root, "BK");
                if (pastaBK.exists() && pastaBK.isDirectory()) {
                    File pastaHora = new File(pastaBK, data + "\\" + hora);
                    pastaHora.mkdirs();

                    String arquivoBackup = pastaHora.getAbsolutePath() + "\\backup.sql";
                    try {
                        executarBackup(arquivoBackup, base);

                        // 🔐 Encripta o ficheiro
                        encriptarArquivo(new File(arquivoBackup), new File(arquivoBackup + ".enc"));
                        new File(arquivoBackup).delete(); // remove original
                    } catch (Exception e) {
                        apagarExcepto(pastaHora, null); // uma pendrive com problemas não impede a cópia local
                        e.printStackTrace();
                    }
                }
            }

            // ===============================
            // 2️⃣ Backup na pasta do projeto (mantém só o último)
            // ===============================
            String pastaProjeto = System.getProperty("user.dir") + "\\Before\\bd\\bk_automatico";

            // 🔹 Cria estrutura nova
            File pastaHoraProjeto = new File(pastaProjeto + "\\" + data + "\\" + hora);
            pastaHoraProjeto.mkdirs();

            String arquivoBackupProjeto = pastaHoraProjeto.getAbsolutePath() + "\\backup.sql";
            try {
                executarBackup(arquivoBackupProjeto, base);

                // 🔐 Encripta o ficheiro
                encriptarArquivo(new File(arquivoBackupProjeto), new File(arquivoBackupProjeto + ".enc"));
                new File(arquivoBackupProjeto).delete(); // remove original
            } catch (Exception e) {
                apagarExcepto(pastaHoraProjeto, null); // incompleta: fica a cópia anterior
                throw e;
            }
            // 🔹 Só com a nova pronta se apagam as anteriores
            apagarExcepto(new File(pastaProjeto), pastaHoraProjeto);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===============================
    // Método que executa o mysqldump
    // ===============================
    private static void executarBackup(String arquivoBackup, String[] base) throws IOException, InterruptedException {
        String mysqldump = "C:\\Program Files (x86)\\MySQL\\MySQL Server 5.1\\bin\\mysqldump.exe";

        String usuario = "root";
        String senha = "DoV90x?#";

        ProcessBuilder pb = new ProcessBuilder(
            mysqldump,
            "-h", base[0],
            "-P", base[1],
            "-u", usuario,
            "-p" + senha,
            "--routines",
            "--events",
            "--triggers",
            "--databases", base[2]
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
        if (retorno == 0) {
            System.out.println("✅ Backup de " + base[2] + " criado em: " + arquivoBackup);
        } else {
            throw new IOException("mysqldump devolveu " + retorno + " ao copiar " + base[2]);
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

        System.out.println("🔒 Backup encriptado: " + outputFile.getAbsolutePath());
    }

    // ===============================
    // Método utilitário para apagar diretórios
    // ===============================
    /** Apaga a pasta toda menos a que se quer guardar (as pastas que a contêm ficam, por não estarem vazias). */
    private static void apagarExcepto(File dir, File guardar) {
        if (dir.equals(guardar)) {
            return;
        }
        File[] filhos = dir.listFiles();
        if (filhos != null) {
            for (File f : filhos) {
                apagarExcepto(f, guardar);
            }
        }
        dir.delete();
    }
}
