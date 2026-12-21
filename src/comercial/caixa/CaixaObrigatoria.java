package comercial.caixa;

import java.awt.Component;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import javax.swing.SwingUtilities;
import util.BDConexao;
import util.ui.Mensagem;

/**
 * Regras da caixa, iguais às da gestão hoteleira (hotel.caixa.CaixaObrigatoria),
 * pedidas pelo utilizador em 2026-12-13 por causa dos fechos a zero (vendas
 * feitas antes de abrir a caixa ficam fora do fecho):
 * <ul>
 * <li>quem recebe pagamentos (FR ou RC) tem de ter a caixa aberta, em qualquer
 * perfil, também o Administrador. Verificado ao abrir as janelas da forma de
 * pagamento, por onde passam todas as FR e RC;</li>
 * <li>ao entrar, os perfis de caixa (Administrador, Sub-Administrador, Caixa, POS) são
 * lembrados da abertura, e avisados se ficou uma caixa de um turno anterior por
 * fechar;</li>
 * <li>ao terminar a sessão avisa que o fecho é obrigatório e deixa fazê-lo logo.</li>
 * </ul>
 */
public final class CaixaObrigatoria {

    private static final SimpleDateFormat DH = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    /** O "dia de trabalho" começa às 06:00 (o fecho geral é manual: não há hora configurada). */
    private static final int HORA_INICIO_DIA = 6;
    private static volatile boolean lembreteAntigaMostrado;

    private CaixaObrigatoria() {
    }

    private static int sessao() {
        Integer c = util.SessaoUtil.getCodUsuario();
        return c == null ? 0 : c;
    }

    // =====================================================================
    // ANTES DE RECEBER UM PAGAMENTO
    // =====================================================================
    /**
     * Antes de receber um pagamento (FR / RC): garante que o utilizador da
     * sessão tem a caixa aberta; se não tiver, oferece a abertura.
     *
     * @return true se pode continuar
     */
    public static boolean garantirParaPagamento(Component pai, boolean touch) {
        int id = sessao();
        if (id <= 0) {
            return true; // sem sessão (testes / formulários antigos): não bloqueia
        }
        try (Connection cn = BDConexao.novaLigacao()) {
            Integer pk = FechoCaixa.caixaAberta(cn, id);
            if (pk != null) {
                if (!lembreteAntigaMostrado) {
                    Timestamp ab = abertura(cn, pk);
                    if (ab != null && ab.before(inicioDoDia()) && comVendas(cn, id)) {
                        lembreteAntigaMostrado = true;
                        Mensagem.showMessageDialog(pai, "A sua caixa Nº " + pk + " está aberta desde " + DH.format(ab)
                                + ".\nO pagamento fica nesta caixa, mas lembre-se: faça o fecho no fim de cada turno.",
                                "Caixa de um turno anterior", javax.swing.JOptionPane.WARNING_MESSAGE);
                    }
                }
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return true; // uma falha de leitura não pode parar a facturação
        }
        int e = Mensagem.escolher(pai, Mensagem.Tipo.AVISO, "Abertura de caixa obrigatória",
                "Não tem a caixa aberta.\n\nPara receber pagamentos (Factura/Recibo ou Recibo) é obrigatório abrir a caixa:\n"
                + "assim cada pagamento fica no fecho de quem o recebeu.",
                "Abrir a caixa agora", "Cancelar");
        return e == 0 && AberturaCaixaWeb.abrir(pai, id, touch);
    }

    // =====================================================================
    // AO ENTRAR
    // =====================================================================
    /**
     * Perfis que trabalham na caixa: 1 Administrador (vende quando falta o
     * Sub-Administrador, pedido de 2026-12-14), 2 Sub-Administrador, 3 Caixa, 4 POS.
     */
    public static boolean perfilDeCaixa(int tipo) {
        return tipo >= 1 && tipo <= 4;
    }

    /**
     * Depois de entrar: se o perfil trabalha na caixa e não a abriu, oferece a
     * abertura; se ficou aberta de um dia anterior, lembra o fecho.
     * Corre depois de a janela de entrada aparecer.
     */
    public static void aoEntrar(Component janelaDada, int idUser, String area, boolean touch) {
        if (idUser <= 0) {
            return;
        }
        SwingUtilities.invokeLater(() -> {
            // a janela de entrada pode ter aparecido entretanto (ecrãs abertos de forma diferida)
            Component janela = janelaDada != null && janelaDada.isShowing() ? janelaDada : janelaPrincipal();
            try {
                perguntarAoEntrar(janela, idUser, area, touch);
            } finally {
                // depois de "Abrir a caixa agora" ou "Mais tarde", a janela de trabalho fica à frente
                // (sem isto o Windows voltava ao login, por trás, e parecia que era preciso entrar de novo)
                java.awt.Window w = janela instanceof java.awt.Window ? (java.awt.Window) janela
                        : janela == null ? null : SwingUtilities.getWindowAncestor(janela);
                if (w != null && w.isShowing()) {
                    w.toFront();
                    w.requestFocus();
                }
            }
        });
    }

    /** A janela que o login abriu: a mais recente das que aparecem desde {@code antes}. */
    public static java.awt.Window janelaNova(java.util.Set<java.awt.Window> antes) {
        java.awt.Window nova = null;
        for (java.awt.Window w : java.awt.Window.getWindows()) {
            if (w instanceof javax.swing.JFrame && w.isShowing() && (antes == null || !antes.contains(w))) {
                nova = w;
            }
        }
        return nova;
    }

    /** A janela de trabalho visível mais recente que não é o login. */
    private static java.awt.Window janelaPrincipal() {
        java.awt.Window r = null;
        for (java.awt.Window w : java.awt.Window.getWindows()) {
            if (w instanceof javax.swing.JFrame && w.isShowing() && !w.getClass().getName().equals("visao.LoginVisao")) {
                r = w;
            }
        }
        return r;
    }

    private static void perguntarAoEntrar(Component janela, int idUser, String area, boolean touch) {
        {
            try (Connection cn = BDConexao.novaLigacao()) {
                String[] u = FechoCaixa.utilizador(cn, idUser);
                int tipo = Integer.parseInt(u[2]);
                // o Administrador não tem o aviso do login (continua com a caixa obrigatória para receber e ao sair)
                if (!perfilDeCaixa(tipo) || tipo == 1) {
                    return;
                }
                Integer pk = FechoCaixa.caixaAberta(cn, idUser);
                if (pk == null) {
                    // obrigatório escolher: sem X, sem Esc, sem minimizar (2026-12-14)
                    int e = Mensagem.escolherObrigatoria(janela, Mensagem.Tipo.INFO, "Abertura de caixa", "Bom trabalho, " + u[0] + ".\n\n"
                            + "Ainda não abriu a caixa. A abertura é obrigatória antes de receber pagamentos\n"
                            + "e, se fizer vendas, o fecho é obrigatório antes de sair.",
                            "Abrir a caixa agora", "Mais tarde");
                    if (e == 0) {
                        AberturaCaixaWeb.abrir(janela, idUser, touch);
                    }
                    return;
                }
                Timestamp ab = abertura(cn, pk);
                // caixa de um turno anterior SEM vendas nem recibos: não há fecho a fazer, continua com ela
                if (ab != null && ab.before(inicioDoDia()) && comVendas(cn, idUser)) {
                    int e = Mensagem.escolherObrigatoria(janela, Mensagem.Tipo.AVISO, "Fecho de caixa em falta",
                            "A sua caixa Nº " + pk + " está aberta desde " + DH.format(ab)
                            + ".\nO fecho de cada turno é obrigatório. Feche essa caixa e abra uma nova para hoje.",
                            "Fechar essa caixa agora", "Continuar com ela");
                    if (e == 0 && FechoCaixaWeb.mostrar(janela, idUser, area, touch)) {
                        AberturaCaixaWeb.abrir(janela, idUser, touch);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // =====================================================================
    // AO SAIR
    // =====================================================================
    /**
     * Ao terminar a sessão ou fechar o sistema: se a caixa está aberta e teve
     * pagamentos, avisa que o fecho é obrigatório.
     *
     * @return true se pode sair; false se o utilizador cancelou
     */
    public static boolean confirmarSaida(Component janela, int idUser, String area, boolean touch) {
        if (idUser <= 0) {
            return true;
        }
        FechoCaixa.Resumo r;
        try (Connection cn = BDConexao.novaLigacao()) {
            if (FechoCaixa.caixaAberta(cn, idUser) == null) {
                return true;
            }
            r = FechoCaixa.ler(cn, idUser);
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
        if (r == null || r.fechada() || !r.temMovimento()) {
            return true; // caixa sem pagamentos: continua no próximo turno
        }
        int e = Mensagem.escolher(janela, Mensagem.Tipo.AVISO, "FECHO DE CAIXA OBRIGATÓRIO",
                "Tem a caixa Nº " + r.pkCaixa + " aberta desde " + DH.format(r.abertura) + " com:\n"
                + "Vendas (FR): " + r.numeroVendas + " · " + UiCaixa.moeda(r.totalVendas) + " Kz\n"
                + "Recibos (RC): " + r.numeroRecibos + " · " + UiCaixa.moeda(r.totalRecibos) + " Kz\n"
                + "Total em caixa: " + UiCaixa.moeda(r.totalEsperado()) + " Kz\n\n"
                + "Antes de sair faça o fecho: é impresso e enviado aos responsáveis.\n"
                + "Se sair sem fechar, a caixa fica em aberto e aparece no fecho geral como \"por fechar\".",
                "Fechar a caixa agora", "Sair sem fechar", "Cancelar");
        if (e == 0) {
            FechoCaixaWeb.mostrar(janela, idUser, area, touch);
            return true;
        }
        return e == 1;
    }

    /**
     * Para os botões de terminar sessão: o utilizador da sessão (ou o dado) pode
     * sair? Mostra o aviso do fecho obrigatório quando é preciso.
     */
    public static boolean podeSair(Component janela, int idUser) {
        int id = idUser > 0 ? idUser : sessao();
        try {
            return confirmarSaida(janela, id, "Vendas", false);
        } catch (RuntimeException | LinkageError e) {
            e.printStackTrace();
            return true; // o aviso nunca pode impedir a saída por erro
        }
    }

    /**
     * O mesmo, para os menus onde o Administrador não termina a sessão (volta ao
     * menu inicial, MetodosUtil.logo_out): só avisa os outros perfis.
     */
    public static boolean podeSairSeNaoAdministrador(Component janela, int idUser) {
        idUser = idUser > 0 ? idUser : sessao();
        if (idUser <= 0) {
            return true;
        }
        try (Connection cn = BDConexao.novaLigacao()) {
            if ("1".equals(FechoCaixa.utilizador(cn, idUser)[2])) {
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
        return podeSair(janela, idUser);
    }

    // =====================================================================
    // JANELA DE ENTRADA FECHADA NO X
    // =====================================================================
    /** As janelas visíveis agora (para LoginVisao saber quais abriu a seguir). */
    public static java.util.Set<java.awt.Window> janelasVisiveis() {
        java.util.Set<java.awt.Window> s = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        for (java.awt.Window w : java.awt.Window.getWindows()) {
            if (w.isVisible()) {
                s.add(w);
            }
        }
        return s;
    }

    /**
     * As janelas de entrada que o login abriu (Root, Venda, POS, Lavandaria...)
     * passam a avisar do fecho obrigatório quando se fecham no X: o perfil Caixa
     * sai assim, a tela de venda não tem botão de terminar sessão.
     */
    public static void vigiarSaida(java.util.Set<java.awt.Window> antes) {
        SwingUtilities.invokeLater(() -> {
            for (java.awt.Window w : java.awt.Window.getWindows()) {
                if (w.isVisible() && !antes.contains(w) && w instanceof javax.swing.JFrame) {
                    instalarAoFechar((javax.swing.JFrame) w);
                }
            }
        });
    }

    private static void instalarAoFechar(javax.swing.JFrame f) {
        if (Boolean.TRUE.equals(f.getRootPane().getClientProperty("caixa.vigiarSaida"))) {
            return;
        }
        final int op = f.getDefaultCloseOperation();
        if (op == javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE) {
            return; // a própria janela trata do fecho
        }
        f.getRootPane().putClientProperty("caixa.vigiarSaida", Boolean.TRUE);
        f.setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        f.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (!podeSair(f, 0)) {
                    return;
                }
                if (op == javax.swing.WindowConstants.HIDE_ON_CLOSE) {
                    f.setVisible(false);
                } else {
                    f.dispose();
                    if (op == javax.swing.WindowConstants.EXIT_ON_CLOSE) {
                        System.exit(0);
                    }
                }
            }
        });
    }

    // =====================================================================
    /**
     * A caixa aberta do utilizador teve vendas (FR) ou recibos (RC)? O fecho só
     * é obrigatório para quem vendeu na sua abertura (pedido de 2026-12-14):
     * abrir e não vender não obriga a fechar.
     */
    static boolean comVendas(Connection cn, int idUser) {
        try {
            FechoCaixa.Resumo r = FechoCaixa.ler(cn, idUser);
            return r != null && !r.fechada() && r.temMovimento();
        } catch (Exception e) {
            e.printStackTrace();
            return true; // na dúvida, lembra
        }
    }

    private static Timestamp abertura(Connection cn, int pk) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("SELECT data_abertura FROM caixa WHERE pk_caixa = ?")) {
            ps.setInt(1, pk);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getTimestamp(1) : null;
            }
        }
    }

    /**
     * Início do "dia de trabalho": as 06:00 de hoje, ou de ontem se ainda não
     * chegou, menos 4 horas — um turno da noite que começou ontem às 21:00 não é
     * "de um dia anterior" às 02:00.
     */
    static Date inicioDoDia() {
        Calendar k = Calendar.getInstance();
        Calendar agora = (Calendar) k.clone();
        k.set(Calendar.HOUR_OF_DAY, HORA_INICIO_DIA);
        k.set(Calendar.MINUTE, 0);
        k.set(Calendar.SECOND, 0);
        k.set(Calendar.MILLISECOND, 0);
        if (agora.before(k)) {
            k.add(Calendar.DAY_OF_MONTH, -1);
        }
        k.add(Calendar.HOUR_OF_DAY, -4);
        return k.getTime();
    }
}
