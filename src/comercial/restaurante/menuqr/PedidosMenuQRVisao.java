package comercial.restaurante.menuqr;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import util.ui.ComponentesWeb;
import util.ui.EstiloUI;
import util.ui.FormularioWeb;

/**
 * Pedidos feitos pelos clientes no menu QR, à espera de confirmação. O
 * empregado aceita (os itens entram na mesa e sai o talão da cozinha/bar) ou
 * recusa com um motivo, que o cliente vê no telemóvel. Actualiza-se sozinho
 * de 4 em 4 segundos. Não é modal: o empregado continua a trabalhar.
 */
public class PedidosMenuQRVisao extends JDialog {

    private static PedidosMenuQRVisao instancia;
    private static final SimpleDateFormat HORA = new SimpleDateFormat("HH:mm");
    private static final String[] MOTIVOS = {
        "Um dos produtos esgotou. Fale com o empregado, por favor.",
        "A cozinha já fechou.",
        "Pedido repetido.",
        "Fale com o empregado, por favor."
    };

    private final int idUsuario;
    private final JPanel listaPendentes = new JPanel();
    private final DefaultTableModel modeloHistorico = new DefaultTableModel(
            new Object[]{"Hora", "Mesa", "Pedido", "Itens", "Total", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JLabel lbEstado = new JLabel(" ");
    private final Timer temporizador;
    private boolean aLer;
    private String assinatura = "";

    private PedidosMenuQRVisao(java.awt.Window pai, int idUsuario) {
        super(pai, "Pedidos do Menu QR", ModalityType.MODELESS);
        this.idUsuario = idUsuario;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        montar();
        FormularioWeb.ajustar(this, 1100, 720, 820, 520);
        temporizador = new Timer(4000, e -> carregar());
        temporizador.start();
        carregar();
    }

    /** Abre o ecrã (ou traz para a frente, se já estiver aberto). */
    public static void abrir(java.awt.Window pai, int idUsuario) {
        if (instancia != null && instancia.isDisplayable()) {
            instancia.toFront();
            instancia.carregar();
            return;
        }
        instancia = new PedidosMenuQRVisao(pai, idUsuario);
        instancia.setVisible(true);
    }

    static boolean aberto() {
        return instancia != null && instancia.isShowing();
    }

    @Override
    public void dispose() {
        temporizador.stop();
        instancia = null;
        super.dispose();
        AvisoMenuQR.actualizar();
    }

    // =====================================================================
    // LAYOUT
    // =====================================================================
    private void montar() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(ComponentesWeb.FUNDO_PAGINA);
        setContentPane(raiz);
        JButton qr = new JButton("Configurar e QR codes");
        ComponentesWeb.botao(qr, ComponentesWeb.Variante.SECUNDARIO, null, "Ligar o servidor, escolher as categorias e imprimir os QR codes das mesas (administradores)");
        qr.addActionListener(e -> ConfiguracaoMenuQRVisao.abrir(this, idUsuario));
        JPanel direita = ComponentesWeb.transparente(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        direita.add(qr);
        raiz.add(FormularioWeb.cabecalho("Pedidos do Menu QR",
                "Pedidos feitos pelos clientes no telemóvel: aceite para entrarem na mesa", direita), BorderLayout.NORTH);

        listaPendentes.setLayout(new BoxLayout(listaPendentes, BoxLayout.Y_AXIS));
        listaPendentes.setOpaque(false);
        JPanel envolve = new LarguraDoViewport();
        envolve.add(listaPendentes, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(envolve, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.getViewport().setOpaque(false);
        sp.setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(18);

        JTable historico = new JTable(modeloHistorico);
        historico.setRowHeight(28);
        EstiloUI.estilizarTabela(historico, true);
        int[] larguras = {48, 78, 52, 210, 100, 74};
        for (int i = 0; i < larguras.length; i++) {
            historico.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
        JScrollPane spH = new JScrollPane(historico);
        spH.setBorder(BorderFactory.createLineBorder(ComponentesWeb.LINHA));
        spH.setPreferredSize(new Dimension(440, 300));

        JPanel colunas = new JPanel(new BorderLayout(14, 0));
        colunas.setOpaque(false);
        colunas.setBorder(BorderFactory.createEmptyBorder(12, 14, 8, 14));
        colunas.add(FormularioWeb.cartao("À espera de confirmação", new Color(234, 88, 12), sp), BorderLayout.CENTER);
        colunas.add(FormularioWeb.cartao("Decididos hoje", ComponentesWeb.AZUL_VIVO, spH), BorderLayout.EAST);
        raiz.add(colunas, BorderLayout.CENTER);

        JButton fechar = new JButton("Fechar");
        ComponentesWeb.botao(fechar, ComponentesWeb.Variante.SECUNDARIO, null, "Fechar (os avisos continuam)");
        fechar.addActionListener(e -> dispose());
        lbEstado.setFont(EstiloUI.FONTE.deriveFont(12.5f));
        raiz.add(FormularioWeb.barraAccoes(lbEstado, fechar), BorderLayout.SOUTH);
    }

    // =====================================================================
    // DADOS
    // =====================================================================
    private void carregar() {
        if (aLer) {
            return;
        }
        aLer = true;
        new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() throws Exception {
                return new Object[]{MenuQR.pendentes(), MenuQR.decididosHoje()};
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                aLer = false;
                try {
                    Object[] r = get();
                    mostrarPendentes((List<MenuQR.PedidoQR>) r[0]);
                    mostrarHistorico((List<MenuQR.PedidoQR>) r[1]);
                    lbEstado.setText(estadoServidor());
                    lbEstado.setForeground(ComponentesWeb.TEXTO_SUAVE);
                } catch (Exception e) {
                    lbEstado.setText("Não foi possível ler os pedidos: " + causa(e));
                    lbEstado.setForeground(ComponentesWeb.VERMELHO);
                }
            }
        }.execute();
    }

    private static String estadoServidor() {
        if (ServidorMenuQR.aCorrer()) {
            return "Servidor do menu ligado neste computador em " + MenuQR.enderecoBase(ServidorMenuQR.configActual())
                    + "  ·  actualizado às " + HORA.format(new Date());
        }
        if (ServidorMenuQR.ultimoErro() != null) {
            return "Servidor do menu desligado: " + ServidorMenuQR.ultimoErro();
        }
        return "O servidor do menu não corre neste computador (pode correr noutro)  ·  actualizado às " + HORA.format(new Date());
    }

    private void mostrarPendentes(List<MenuQR.PedidoQR> pendentes) {
        // só redesenha se mudou (para não perder o scroll de 4 em 4 segundos)
        StringBuilder sb = new StringBuilder();
        for (MenuQR.PedidoQR p : pendentes) {
            sb.append(p.id).append(',');
        }
        long minuto = System.currentTimeMillis() / 60000;
        String nova = sb.toString() + "@" + minuto;
        if (nova.equals(assinatura)) {
            return;
        }
        assinatura = nova;
        listaPendentes.removeAll();
        if (pendentes.isEmpty()) {
            JLabel vazio = new JLabel("Não há pedidos à espera. Os pedidos novos aparecem aqui sozinhos.");
            vazio.setForeground(ComponentesWeb.TEXTO_SUAVE);
            vazio.setBorder(BorderFactory.createEmptyBorder(30, 10, 30, 10));
            listaPendentes.add(vazio);
        }
        for (MenuQR.PedidoQR p : pendentes) {
            listaPendentes.add(cartaoPedido(p));
            listaPendentes.add(Box.createVerticalStrut(10));
        }
        listaPendentes.revalidate();
        listaPendentes.repaint();
    }

    private JComponent cartaoPedido(MenuQR.PedidoQR p) {
        JPanel c = new JPanel(new BorderLayout(0, 8));
        c.setBackground(Color.WHITE);
        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, new Color(234, 88, 12)),
                BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(ComponentesWeb.LINHA),
                        BorderFactory.createEmptyBorder(10, 12, 10, 12))));
        c.setAlignmentX(Component.LEFT_ALIGNMENT);

        long min = p.data == null ? 0 : Math.max(0, (System.currentTimeMillis() - p.data.getTime()) / 60000);
        String quem = p.nomeCliente == null || p.nomeCliente.trim().isEmpty() ? "" : "  ·  " + p.nomeCliente.trim();
        JLabel titulo = new JLabel(p.designacaoMesa + "   ·   pedido n.º " + p.id + quem);
        titulo.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(16f));
        JLabel hora = new JLabel((p.data == null ? "" : HORA.format(p.data)) + "  (há " + (min == 0 ? "menos de 1 min" : min + " min") + ")");
        hora.setForeground(min >= 5 ? ComponentesWeb.VERMELHO : ComponentesWeb.TEXTO_SUAVE);
        JPanel topo = ComponentesWeb.transparente(new BorderLayout(10, 0));
        topo.add(titulo, BorderLayout.CENTER);
        topo.add(hora, BorderLayout.EAST);
        c.add(topo, BorderLayout.NORTH);

        JPanel itens = ComponentesWeb.transparente(new GridLayout(0, 1, 0, 2));
        for (MenuQR.ItemQR i : p.itens) {
            String obs = i.obs == null || i.obs.trim().isEmpty() ? "" : "  —  <i style='color:#c2410c'>" + html(i.obs) + "</i>";
            JLabel l = new JLabel("<html><b>" + i.quantidade + " ×</b> " + html(i.designacao) + obs + "</html>");
            l.setFont(EstiloUI.FONTE.deriveFont(14f));
            JLabel v = new JLabel(moeda(i.totalComIva()));
            JPanel linha = ComponentesWeb.transparente(new BorderLayout(10, 0));
            linha.add(l, BorderLayout.CENTER);
            linha.add(v, BorderLayout.EAST);
            itens.add(linha);
        }
        if (p.obs != null && !p.obs.trim().isEmpty()) {
            JLabel nota = new JLabel("<html><b>Nota:</b> " + html(p.obs) + "</html>");
            nota.setForeground(new Color(194, 65, 12));
            itens.add(nota);
        }
        c.add(itens, BorderLayout.CENTER);

        JLabel total = new JLabel("Total: " + moeda(p.total()));
        total.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(15f));
        JButton recusar = new JButton("Recusar");
        ComponentesWeb.botao(recusar, ComponentesWeb.Variante.PERIGO, null, "Recusa o pedido; o cliente vê o motivo no telemóvel");
        JButton aceitar = new JButton("Aceitar e enviar para a " + p.designacaoMesa);
        ComponentesWeb.botao(aceitar, ComponentesWeb.Variante.SUCESSO, null, "Os itens entram na mesa e sai o talão da cozinha/bar");
        recusar.addActionListener(e -> recusar(p, recusar, aceitar));
        aceitar.addActionListener(e -> aceitar(p, recusar, aceitar));
        JPanel botoes = ComponentesWeb.transparente(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.add(recusar);
        botoes.add(aceitar);
        // total numa linha e botões noutra: com a janela estreita não se sobrepõem
        JPanel baixo = ComponentesWeb.transparente(new BorderLayout(0, 6));
        baixo.add(total, BorderLayout.NORTH);
        baixo.add(botoes, BorderLayout.SOUTH);
        c.add(baixo, BorderLayout.SOUTH);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    private void mostrarHistorico(List<MenuQR.PedidoQR> l) {
        modeloHistorico.setRowCount(0);
        for (MenuQR.PedidoQR p : l) {
            StringBuilder itens = new StringBuilder();
            for (MenuQR.ItemQR i : p.itens) {
                itens.append(itens.length() == 0 ? "" : ", ").append(i.quantidade).append("× ").append(i.designacao);
            }
            modeloHistorico.addRow(new Object[]{p.data == null ? "" : HORA.format(p.data), p.designacaoMesa, p.id,
                itens.toString(), moeda(p.total()), MenuQR.ACEITE.equals(p.estado) ? "Aceite" : "Recusado"});
        }
    }

    // =====================================================================
    // ACÇÕES
    // =====================================================================
    private void aceitar(MenuQR.PedidoQR p, JButton... botoes) {
        activar(false, botoes);
        new SwingWorker<List<Integer>, Void>() {
            @Override
            protected List<Integer> doInBackground() throws Exception {
                return MenuQR.aceitar(p.id, idUsuario);
            }

            @Override
            protected void done() {
                try {
                    List<Integer> itens = get();
                    MenuQR.Config c = MenuQR.lerConfig();
                    if (c.imprimirTalao) {
                        String garcom = nomeUtilizador(idUsuario);
                        for (Integer id : itens) {
                            comercial.restaurante.TicketCozinha.item(id, comercial.restaurante.TicketCozinha.NOVO, garcom);
                        }
                    }
                    lbEstado.setText("Pedido n.º " + p.id + " aceite: " + itens.size() + (itens.size() == 1 ? " item entrou" : " itens entraram")
                            + " na " + p.designacaoMesa + ".");
                    lbEstado.setForeground(ComponentesWeb.VERDE);
                } catch (Exception e) {
                    util.ui.Mensagem.erro(PedidosMenuQRVisao.this, "Não foi possível aceitar o pedido n.º " + p.id + ".\n" + causa(e));
                    activar(true, botoes);
                }
                assinatura = "";
                carregar();
                AvisoMenuQR.actualizar();
            }
        }.execute();
    }

    private void recusar(MenuQR.PedidoQR p, JButton... botoes) {
        JComboBox<String> motivo = new JComboBox<>(MOTIVOS);
        motivo.setEditable(true);
        motivo.setPreferredSize(new Dimension(460, motivo.getPreferredSize().height));
        JPanel painel = new JPanel(new BorderLayout(0, 6));
        painel.add(new JLabel("Motivo (o cliente vê esta mensagem no telemóvel):"), BorderLayout.NORTH);
        painel.add(motivo, BorderLayout.CENTER);
        int r = JOptionPane.showConfirmDialog(this, painel, "Recusar o pedido n.º " + p.id + " da " + p.designacaoMesa,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r != JOptionPane.OK_OPTION) {
            return;
        }
        Object m = motivo.getEditor().getItem();
        String texto = m == null ? "" : m.toString().trim();
        activar(false, botoes);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                MenuQR.recusar(p.id, idUsuario, texto);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    lbEstado.setText("Pedido n.º " + p.id + " recusado.");
                    lbEstado.setForeground(ComponentesWeb.TEXTO_SUAVE);
                } catch (Exception e) {
                    util.ui.Mensagem.erro(PedidosMenuQRVisao.this, "Não foi possível recusar o pedido n.º " + p.id + ".\n" + causa(e));
                    activar(true, botoes);
                }
                assinatura = "";
                carregar();
                AvisoMenuQR.actualizar();
            }
        }.execute();
    }

    private static void activar(boolean sim, JButton... botoes) {
        for (JButton b : botoes) {
            b.setEnabled(sim);
        }
    }

    /** Painel que acompanha a largura da área visível (os cartões encolhem em vez de rolar para o lado). */
    private static final class LarguraDoViewport extends JPanel implements javax.swing.Scrollable {

        LarguraDoViewport() {
            super(new BorderLayout());
            setOpaque(false);
        }

        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
            return 18;
        }

        public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
            return Math.max(18, r.height - 40);
        }

        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    // =====================================================================
    // AUXILIARES
    // =====================================================================
    static String nomeUtilizador(int id) {
        try (Connection cn = MenuQR.ligar(); PreparedStatement ps = cn.prepareStatement("SELECT nome FROM tb_usuario WHERE codigo = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : "";
            }
        } catch (Exception e) {
            return "";
        }
    }

    static String moeda(double v) {
        return kitanda.util.CfMethods.formatarComoMoeda(v);
    }

    static String html(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    static String causa(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null && t.getCause() != t) {
            t = t.getCause();
        }
        return t.getMessage() == null ? t.toString() : t.getMessage();
    }
}
