package comercial.caixa;

import comercial.email.EmailDados;
import comercial.email.EmailEnvio;
import comercial.whatsapp.RelatorioWhatsApp;
import comercial.whatsapp.WhatsAppDados;
import comercial.whatsapp.WhatsAppEnvio;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Relatórios diários enviados à "Hora do Fecho Automático" (Configurações
 * Sistema) quando "Enviar Email" = Sim, em qualquer negócio
 * (util.cronjob.ValidadorJob). Pedido do utilizador em 2026-12-14:
 * <ul>
 * <li>os anexos escolhem-se nas Configurações (por omissão: o resumo de caixa
 * diário e os dois que a versão anterior já enviava);</li>
 * <li>recebem: os e-mails e telefones (WhatsApp) dos dados da instituição e os
 * contactos marcados "Recebe fechos" nos formulários de envios.</li>
 * </ul>
 * Substitui o EnvioEmailUtil (conta fixa, só o e-mail da instituição, sem histórico).
 */
public final class RelatorioDiario {

    /** Um anexo possível: chave gravada, ficheiro em anexos/, nome para o utilizador, marcado por omissão. */
    public static final class Anexo {

        public final String chave, ficheiro, nome;
        public final boolean omissao;

        Anexo(String chave, String ficheiro, String nome, boolean omissao) {
            this.chave = chave;
            this.ficheiro = ficheiro;
            this.nome = nome;
            this.omissao = omissao;
        }

        /**
         * O nome e o ficheiro, como chega no e-mail: "Relatório diário do mês
         * (relatorio_diario_mes_caixa.pdf)" — o cliente reconhece o anexo pelo
         * nome do ficheiro (pedido de 2026-12-15).
         */
        public String rotulo() {
            return nome + " (" + ficheiro + ")";
        }
    }

    /** Os PDF que o fecho automático gera (lista.NLExporToPdfForSandEmailReport) e o relatório mensal. */
    public static final List<Anexo> ANEXOS = Arrays.asList(
            new Anexo("resumo", "relatorio_diario_resumo_caixa_lavandaria.pdf", "Resumo de caixa diário", true),
            new Anexo("reconciliacao", "reconciliacao_caixa_lavandaria.pdf", "Reconciliação de caixa", false),
            new Anexo("mes", "relatorio_diario_mes_caixa.pdf", "Relatório diário do mês", true),
            new Anexo("mensal", "relatorio_mensal.pdf", "Relatório mensal", true));

    private static final String CHAVE_CONFIG = "relatorio_diario.anexos";
    private static final String CHAVE_DESLIGAR = "relatorio_diario.desligar";
    /** Aviso antes de desligar: dá para cancelar. */
    public static final int SEGUNDOS_ANTES_DE_DESLIGAR = 120;
    private static final File PASTA = new File("anexos");
    /** Um PDF mais antigo do que isto não é o de hoje (a exportação falhou): não se envia. */
    private static final long VALIDADE_MS = 6L * 3600000;

    private RelatorioDiario() {
    }

    // =====================================================================
    // ESCOLHA DOS ANEXOS
    // =====================================================================
    public static Set<String> seleccionados(Connection cn) {
        String v = EmailDados.lerConfig(cn).get(CHAVE_CONFIG);
        Set<String> s = new LinkedHashSet<>();
        if (v == null) {
            for (Anexo a : ANEXOS) {
                if (a.omissao) {
                    s.add(a.chave);
                }
            }
            return s;
        }
        for (String p : v.split(",")) {
            if (!p.trim().isEmpty()) {
                s.add(p.trim());
            }
        }
        return s;
    }

    public static void gravarSeleccionados(Connection cn, Set<String> chaves) throws java.sql.SQLException {
        Map<String, String> m = new java.util.LinkedHashMap<>();
        m.put(CHAVE_CONFIG, String.join(",", chaves));
        EmailDados.gravarConfig(cn, m);
    }

    /**
     * Gera de novo os PDF diários em anexos/ sem fechar caixas (para o envio de
     * teste; no envio automático gera-os MetodosUtil.fechoAutomatico).
     */
    public static void gerarAnexos(Connection cn) {
        PASTA.mkdirs();
        new lista.NLExporToPdfForSandEmailReport(util.BDConexao.getInstancia());
    }

    /**
     * A reconciliação de caixa do dia (2026-12-15): o fecho geral de hoje — os
     * fechos de todos os utilizadores, as caixas por fechar e os pagamentos
     * fora de caixa. Antes era o reconciliacao_caixa_lavandaria.jasper, que
     * precisa do utilizador e da caixa e no relatório diário saía vazio.
     * Só lê: não grava nada. null se falhar.
     */
    static File gerarReconciliacao(Connection cn, File destino) {
        try {
            FechoGeral.Resultado g = FechoGeral.doDia(cn, new Date());
            net.sf.jasperreports.engine.JasperPrint jp = FechoGeral.gerar(cn, g);
            destino.getParentFile().mkdirs();
            net.sf.jasperreports.engine.JasperExportManager.exportReportToPdfFile(jp, destino.getPath());
            return destino;
        } catch (Throwable e) {
            log("reconciliação de caixa não gerada: " + e);
            return null;
        }
    }

    /** Desligar o computador depois do envio automático (por omissão: sim; pedido de 2026-12-14). */
    public static boolean desligarDepois(Connection cn) {
        String v = EmailDados.lerConfig(cn).get(CHAVE_DESLIGAR);
        return v == null || !"0".equals(v.trim());
    }

    public static void gravarDesligarDepois(Connection cn, boolean desligar) throws java.sql.SQLException {
        Map<String, String> m = new java.util.LinkedHashMap<>();
        m.put(CHAVE_DESLIGAR, desligar ? "1" : "0");
        EmailDados.gravarConfig(cn, m);
    }

    // =====================================================================
    // ENVIO
    // =====================================================================
    /**
     * Envia os anexos escolhidos (já gerados pelo fecho automático) a todos os
     * destinatários. Corre no job: nunca mostra janelas, só regista.
     *
     * @return quantos envios foram entregues
     */
    public static int enviar(Connection cn) {
        return enviar(cn, null);
    }

    /**
     * @param soParaEmail se não for null: ENVIO DE TESTE, só para este e-mail
     *        (sem WhatsApp e sem mais ninguém)
     */
    public static int enviar(Connection cn, String soParaEmail) {
        Set<String> escolha = seleccionados(cn);
        List<File> pdfs = new ArrayList<>();
        for (Anexo a : ANEXOS) {
            if (!escolha.contains(a.chave)) {
                continue;
            }
            File f = "mensal".equals(a.chave) ? EnvioFechoCaixa.gerarMensal(cn)
                    : "reconciliacao".equals(a.chave) ? gerarReconciliacao(cn, new File(PASTA, a.ficheiro))
                    : new File(PASTA, a.ficheiro);
            if (f != null && f.exists() && System.currentTimeMillis() - f.lastModified() < VALIDADE_MS) {
                pdfs.add(f);
            } else {
                log("anexo \"" + a.nome + "\" não gerado hoje: fica de fora");
            }
        }
        if (pdfs.isEmpty()) {
            log("nenhum anexo para enviar");
            return 0;
        }
        String dia = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
        String titulo = (soParaEmail != null ? "TESTE · " : "") + "Relatório diário · " + dia;
        String nomeInst = EnvioFechoCaixa.nomeHotel(cn);
        StringBuilder corpo = new StringBuilder("*").append(nomeInst).append("* · Relatório diário de ").append(dia)
                .append("\nEm anexo:");
        List<RelatorioWhatsApp.Resultado> docs = new ArrayList<>();
        for (File f : pdfs) {
            String nome = nomeDoAnexo(f);
            corpo.append("\n- ").append(nome).append(" (").append(f.getName()).append(")");
            docs.add(RelatorioWhatsApp.documento(RelatorioWhatsApp.RESUMO_DIA, f, nome + " · " + dia, nome + " · " + dia));
        }
        int ok = 0;
        try {
            EmailDados.garantirTabelas(cn);
            WhatsAppDados.garantirTabelas(cn);

            // ---- e-mail: contactos com "Recebe fechos" + e-mails dos dados da instituição (um e-mail com todos os anexos)
            List<String[]> emails = new ArrayList<>(); // {id|null, nome, endereço}
            List<String> vistos = new ArrayList<>();
            if (soParaEmail != null) {
                vistos.add(soParaEmail); // teste: ninguém mais
                emails.add(new String[]{null, "Envio de teste", soParaEmail});
            }
            for (EmailDados.Contacto c : soParaEmail != null ? new ArrayList<EmailDados.Contacto>() : EmailDados.contactosFecho(cn)) {
                if (!vistos.contains(c.email)) {
                    vistos.add(c.email);
                    emails.add(new String[]{String.valueOf(c.id), c.nome, c.email});
                }
            }
            for (String e : soParaEmail != null ? new ArrayList<String>() : EnvioFechoCaixa.emailsFechoInstituicao(cn)) {
                if (!vistos.contains(e)) {
                    vistos.add(e);
                    emails.add(new String[]{null, "Dados da instituição", e});
                }
            }
            EmailEnvio email = EmailEnvio.daBase(cn);
            String pe = email.problemaConfiguracao();
            for (String[] d : emails) {
                Integer id = d[0] == null ? null : Integer.valueOf(d[0]);
                try {
                    if (pe != null) {
                        throw new IllegalStateException(pe);
                    }
                    String detalhe = email.enviar(cn, d[2], docs);
                    EmailDados.registarEnvio(cn, id, d[1], d[2], titulo, EmailDados.MODO_AUTOMATICO, EmailDados.ESTADO_ENVIADO, detalhe, null);
                    ok++;
                } catch (Exception ex) {
                    String erro = ex.getMessage() == null ? ex.toString() : ex.getMessage();
                    EmailDados.registarEnvio(cn, id, d[1], d[2], titulo, EmailDados.MODO_AUTOMATICO, EmailDados.ESTADO_FALHOU, erro, null);
                    log("e-mail para " + d[2] + " falhou: " + erro);
                }
            }

            // ---- WhatsApp: contactos com "Recebe fechos" + telefones dos dados da instituição (um documento por mensagem)
            List<String[]> numeros = new ArrayList<>();
            List<String> vistosW = new ArrayList<>();
            for (WhatsAppDados.Contacto c : soParaEmail != null ? new ArrayList<WhatsAppDados.Contacto>() : WhatsAppDados.contactosFecho(cn)) {
                if (!vistosW.contains(c.numero)) {
                    vistosW.add(c.numero);
                    numeros.add(new String[]{String.valueOf(c.id), c.nome, c.numero});
                }
            }
            WhatsAppEnvio whats = WhatsAppEnvio.daBase(cn);
            for (String n : soParaEmail != null ? new ArrayList<String>() : telefonesInstituicao(cn, whats.indicativo())) {
                if (!vistosW.contains(n)) {
                    vistosW.add(n);
                    numeros.add(new String[]{null, "Dados da instituição", n});
                }
            }
            String pw = EnvioFechoCaixa.estadoWhatsApp(cn);
            for (String[] d : numeros) {
                Integer id = d[0] == null ? null : Integer.valueOf(d[0]);
                try {
                    if (pw != null) {
                        throw new IllegalStateException(pw);
                    }
                    StringBuilder det = new StringBuilder();
                    for (RelatorioWhatsApp.Resultado r : docs) {
                        det.append(whats.enviar(d[2], r)).append(' ');
                    }
                    WhatsAppDados.registarEnvio(cn, id, d[1], d[2], titulo, WhatsAppDados.MODO_AUTOMATICO,
                            WhatsAppDados.ESTADO_ENVIADO, det.toString().trim(), null);
                    ok++;
                } catch (Exception ex) {
                    String erro = ex.getMessage() == null ? ex.toString() : ex.getMessage();
                    WhatsAppDados.registarEnvio(cn, id, d[1], d[2], titulo, WhatsAppDados.MODO_AUTOMATICO,
                            WhatsAppDados.ESTADO_FALHOU, erro, null);
                    log("WhatsApp para " + d[2] + " falhou: " + erro);
                }
            }
        } catch (Throwable e) {
            log("envio falhou: " + e);
        }
        log(titulo + ": " + ok + " envio(s) entregue(s), " + pdfs.size() + " anexo(s)");
        return ok;
    }

    /**
     * Os telefones dos dados da instituição que podem ser WhatsApp: telemóveis
     * (em Angola começam por 9) ou números internacionais (+ / 00). O campo pode
     * ter vários, separados por "/", ";" ou ",".
     */
    public static List<String> telefonesInstituicao(Connection cn, String indicativo) {
        List<String> l = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement("SELECT telefone FROM tb_dados_instituicao LIMIT 1");
                ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getString(1) != null) {
                for (String parte : rs.getString(1).split("[/;,]+")) {
                    String t = parte.trim();
                    boolean internacional = t.startsWith("+") || t.startsWith("00");
                    String n = WhatsAppDados.normalizarNumero(t, indicativo);
                    if (n == null) {
                        continue;
                    }
                    boolean telemovelAngola = n.startsWith("2449") && n.length() == 12;
                    if ((telemovelAngola || (internacional && !n.startsWith("244"))) && !l.contains(n)) {
                        l.add(n);
                    }
                }
            }
        } catch (Exception e) {
            // sem telefone
        }
        return l;
    }

    // =====================================================================
    // DESLIGAR O COMPUTADOR
    // =====================================================================
    /** O comando que desliga o Windows com aviso; null noutros sistemas. */
    static String[] comandoDesligar() {
        if (!System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT).contains("windows")) {
            return null;
        }
        return new String[]{"shutdown", "/s", "/t", String.valueOf(SEGUNDOS_ANTES_DE_DESLIGAR), "/c",
            "Kitanda: relatorio diario enviado. O computador vai desligar-se."};
    }

    /**
     * Depois do envio automático: desliga o computador em 2 minutos, com uma
     * janela para cancelar (shutdown /a). Só no Windows.
     */
    public static void desligarComputador() {
        String[] cmd = comandoDesligar();
        if (cmd == null) {
            log("desligar: só no Windows");
            return;
        }
        try {
            new ProcessBuilder(cmd).inheritIO().start();
            log("o computador desliga-se dentro de " + SEGUNDOS_ANTES_DE_DESLIGAR + " s");
        } catch (Exception e) {
            log("não foi possível desligar: " + e);
            return;
        }
        if (java.awt.GraphicsEnvironment.isHeadless()) {
            return;
        }
        javax.swing.SwingUtilities.invokeLater(() -> {
            final long fim = System.currentTimeMillis() + SEGUNDOS_ANTES_DE_DESLIGAR * 1000L;
            javax.swing.JDialog d = new javax.swing.JDialog((java.awt.Frame) null, "Fecho automático", false);
            d.setAlwaysOnTop(true);
            javax.swing.JLabel lb = new javax.swing.JLabel();
            lb.setFont(lb.getFont().deriveFont(java.awt.Font.BOLD, 17f));
            lb.setForeground(new java.awt.Color(180, 60, 0));
            Runnable texto = () -> {
                long s = Math.max(0, (fim - System.currentTimeMillis()) / 1000);
                lb.setText("<html>Relatório diário enviado.<br>O computador desliga-se dentro de " + s + " segundos.</html>");
            };
            texto.run();
            javax.swing.Timer t = new javax.swing.Timer(1000, e -> texto.run());
            t.start();
            javax.swing.JButton cancelar = new javax.swing.JButton("Cancelar o desligar");
            cancelar.addActionListener(e -> {
                try {
                    new ProcessBuilder("shutdown", "/a").inheritIO().start();
                    log("desligar cancelado pelo utilizador");
                } catch (Exception ex) {
                    log("não foi possível cancelar: " + ex);
                }
                t.stop();
                d.dispose();
            });
            javax.swing.JPanel p = new javax.swing.JPanel(new java.awt.BorderLayout(0, 14));
            p.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 22, 16, 22));
            p.add(lb, java.awt.BorderLayout.CENTER);
            javax.swing.JPanel b = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 0));
            b.add(cancelar);
            p.add(b, java.awt.BorderLayout.SOUTH);
            d.setContentPane(p);
            d.pack();
            d.setLocationRelativeTo(null);
            d.setVisible(true);
        });
    }

    private static String nomeDoAnexo(File f) {
        for (Anexo a : ANEXOS) {
            if (a.ficheiro.equals(f.getName())) {
                return a.nome;
            }
        }
        return f.getName();
    }

    private static void log(String m) {
        System.out.println("[Relatório diário] " + m);
    }
}
