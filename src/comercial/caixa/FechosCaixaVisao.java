package comercial.caixa;

import com.toedter.calendar.JDateChooser;
import comercial.email.EmailDados;
import comercial.whatsapp.WhatsAppDados;
import comercial.whatsapp.WhatsAppEnvio;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.view.JasperViewer;
import util.BDConexao;
import util.ui.ComponentesWeb;
import util.ui.EstiloUI;
import util.ui.FormularioWeb;

/**
 * Menu Relatórios → Gestão de Fechos de Caixa (pedido do utilizador em 2026-11-14):
 * - reimpressão do fecho de cada utilizador (filtros: utilizador, datas, nº do fecho);
 * - fecho geral por data (reimprimir, imprimir, reenviar) e o histórico dos automáticos;
 * - quem recebe os fechos: e-mails e números de WhatsApp dos responsáveis
 *   (os mesmos contactos de "Relatórios por E-mail / WhatsApp", com a opção
 *   "Recebe os fechos"), e a hora do fecho geral. Alterações só para o tipo 1.
 */
public final class FechosCaixaVisao extends JFrame {

    private static final SimpleDateFormat DH = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private static final SimpleDateFormat D = new SimpleDateFormat("dd/MM/yyyy");

    private final boolean administrador;

    // ---- fechos por utilizador
    private final JComboBox<Item> cbUtilizador = new JComboBox<>();
    private final JDateChooser dcDe = new JDateChooser();
    private final JDateChooser dcAte = new JDateChooser();
    private final JTextField tfNumero = new JTextField(8);
    private final JCheckBox chAbertas = new JCheckBox("Incluir abertas");
    private final DefaultTableModel mFechos = modelo("Nº fecho", "Caixa", "Utilizador", "Perfil", "Abertura", "Fecho", "Vendas FR (registado)");
    private final JTable tbFechos = new JTable(mFechos);
    private final List<Integer> pkFechos = new ArrayList<>();
    private final JLabel lbFechos = FormularioWeb.dica(" ");

    // ---- fecho geral
    private final JDateChooser dcGeral = new JDateChooser();
    private final DefaultTableModel mGeral = modelo("Utilizador", "Perfil", "Fechos", "Vendas FR", "Recibos RC", "Total", "Contado", "Diferença");
    private final JTable tbGeral = new JTable(mGeral);
    private final JLabel lbHora = FormularioWeb.dica(" ");
    private final JLabel lbResumoGeral = FormularioWeb.dica(" ");

    // ---- destinatários
    private final DefaultTableModel mEmail = modelo("Nome", "Cargo", "E-mail", "Activo", "Recebe fechos");
    private final JTable tbEmail = new JTable(mEmail);
    private final List<EmailDados.Contacto> emails = new ArrayList<>();
    private final DefaultTableModel mWhats = modelo("Nome", "Cargo", "WhatsApp", "Activo", "Recebe fechos");
    private final JTable tbWhats = new JTable(mWhats);
    private final List<WhatsAppDados.Contacto> whats = new ArrayList<>();
    private final JLabel lbEstadoEmail = new JLabel(" "), lbEstadoWhats = new JLabel(" "), lbEstadoInst = new JLabel(" ");

    public FechosCaixaVisao() {
        super("Gestão de Fechos de Caixa");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        administrador = sessaoAdministrador();
        montar();
        carregarUtilizadores();
        pesquisarFechos();
        carregarGeral();
        carregarContactos();
    }

    private static DefaultTableModel modelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    private static final class Item {

        final int id;
        final String texto;

        Item(int id, String texto) {
            this.id = id;
            this.texto = texto;
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    // =====================================================================
    // INTERFACE
    // =====================================================================
    private void montar() {
        JPanel cab = FormularioWeb.cabecalho("Gestão de Fechos de Caixa",
                "Reimpressão dos fechos de cada utilizador e do fecho geral · quem recebe os fechos", null);
        IconeCaixa.noCabecalho(cab, IconeCaixa.Tipo.FECHOS);
        IconeCaixa.noCabecalho(cab, IconeCaixa.Tipo.FECHOS);
        JTabbedPane abas = new JTabbedPane();
        abas.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(13.5f));
        abas.addTab("Fechos por utilizador", abaFechos());
        abas.addTab("Fecho geral (por data)", abaGeral());
        if (!administrador) {
            abas.setEnabledAt(1, false);
            abas.setToolTipTextAt(1, "Só o Administrador vê e reimprime o fecho geral");
        }
        abas.addTab("Quem recebe os fechos", abaDestinatarios());

        JButton sair = new JButton("Sair");
        FormularioWeb.botaoSair(sair, "Fechar");
        sair.addActionListener(e -> dispose());
        JComponent accoes = FormularioWeb.barraAccoes(FormularioWeb.dica(administrador
                ? "Os talões são gerados de novo a partir da base de dados (com QR de controlo)."
                : "Só o Administrador altera os destinatários e vê o fecho geral."), sair);
        JPanel conteudo = ComponentesWeb.transparente(new BorderLayout());
        conteudo.add(abas, BorderLayout.CENTER);
        FormularioWeb.montar(this, cab, conteudo, accoes, "Gestão de Fechos de Caixa");
        FormularioWeb.ajustar(this, 1180, 740, 860, 560);
    }

    private JPanel abaFechos() {
        Calendar k = Calendar.getInstance();
        dcAte.setDate(k.getTime());
        k.add(Calendar.DAY_OF_MONTH, -7);
        dcDe.setDate(k.getTime());
        dcDe.setDateFormatString("dd/MM/yyyy");
        dcAte.setDateFormatString("dd/MM/yyyy");
        FormularioWeb.data(dcDe);
        FormularioWeb.data(dcAte);
        FormularioWeb.combo(cbUtilizador);
        FormularioWeb.campoTexto(tfNumero);
        chAbertas.setOpaque(false);
        tfNumero.addActionListener(e -> pesquisarFechos());
        cbUtilizador.addActionListener(e -> pesquisarFechos());
        chAbertas.addActionListener(e -> pesquisarFechos());
        JButton pesquisar = new JButton("Pesquisar");
        ComponentesWeb.botao(pesquisar, ComponentesWeb.Variante.PRIMARIO, null, "Aplica os filtros");
        pesquisar.addActionListener(e -> pesquisarFechos());

        JPanel filtros = FormularioWeb.grelha(150, 6,
                ComponentesWeb.campo("Utilizador", cbUtilizador),
                ComponentesWeb.campo("Fecho de", dcDe),
                ComponentesWeb.campo("até", dcAte),
                ComponentesWeb.campo("Nº do fecho (ignora o resto)", tfNumero),
                ComponentesWeb.campo(" ", chAbertas),
                ComponentesWeb.campo(" ", pesquisar));

        UiCaixa.tabela(tbFechos, new int[]{80, 70, 210, 130, 135, 135, 140}, ComponentesWeb.AZUL);
        tbFechos.getColumnModel().getColumn(6).setCellRenderer(new UiCaixa.RendererValor(false));
        tbFechos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    verFecho(false);
                }
            }
        });
        JButton ver = new JButton("Reimprimir / ver talão");
        ComponentesWeb.botao(ver, ComponentesWeb.Variante.SUCESSO, null, "Mostra o talão do fecho seleccionado");
        ver.addActionListener(e -> verFecho(false));
        ver.setIcon(new IconeCaixa(IconeCaixa.Tipo.FECHOS, 22));
        ver.setIcon(new IconeCaixa(IconeCaixa.Tipo.FECHOS, 22));
        JButton imprimir = new JButton("Imprimir directo");
        ComponentesWeb.botao(imprimir, ComponentesWeb.Variante.SECUNDARIO, null, "Envia o talão para a impressora");
        imprimir.addActionListener(e -> verFecho(true));
        JButton reenviar = new JButton("Reenviar aos responsáveis");
        ComponentesWeb.botao(reenviar, ComponentesWeb.Variante.SECUNDARIO, null, "Envia de novo o talão por e-mail e WhatsApp");
        reenviar.addActionListener(e -> reenviarFecho());
        JPanel botoes = ComponentesWeb.transparente(new BorderLayout());
        botoes.add(lbFechos, BorderLayout.WEST);
        JPanel bd = ComponentesWeb.transparente(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bd.add(ver);
        bd.add(imprimir);
        bd.add(reenviar);
        botoes.add(bd, BorderLayout.EAST);

        // botões por cima da tabela: em baixo ficavam cortados e só se viam a deslizar o ecrã
        JPanel lista = ComponentesWeb.transparente(new BorderLayout(0, 8));
        JScrollPane spFechos = new JScrollPane(tbFechos);
        spFechos.setPreferredSize(new java.awt.Dimension(800, 180));
        lista.add(botoes, BorderLayout.NORTH);
        lista.add(spFechos, BorderLayout.CENTER);

        JPanel p = ComponentesWeb.transparente(new BorderLayout(0, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 6, 6, 6));
        p.add(FormularioWeb.cartao("Filtros", ComponentesWeb.AZUL_VIVO, filtros), BorderLayout.NORTH);
        p.add(FormularioWeb.cartao("Fechos de caixa", ComponentesWeb.VERDE, lista), BorderLayout.CENTER);
        return p;
    }

    private JPanel abaGeral() {
        dcGeral.setDate(new Date());
        dcGeral.setDateFormatString("dd/MM/yyyy");
        FormularioWeb.data(dcGeral);
        dcGeral.addPropertyChangeListener("date", e -> carregarGeral());
        JButton ver = new JButton("Ver / reimprimir");
        ComponentesWeb.botao(ver, ComponentesWeb.Variante.SUCESSO, null, "Mostra o fecho geral da data escolhida");
        ver.addActionListener(e -> verGeral(dcGeral.getDate(), false));
        ver.setIcon(new IconeCaixa(IconeCaixa.Tipo.FECHOS, 22));
        JButton imprimir = new JButton("Imprimir directo");
        ComponentesWeb.botao(imprimir, ComponentesWeb.Variante.SECUNDARIO, null, "Imprime o fecho geral da data escolhida");
        imprimir.addActionListener(e -> verGeral(dcGeral.getDate(), true));
        JButton enviar = new JButton("Enviar aos responsáveis");
        ComponentesWeb.botao(enviar, ComponentesWeb.Variante.SECUNDARIO, null, "Envia o fecho geral da data por e-mail e WhatsApp");
        enviar.addActionListener(e -> enviarGeral(dcGeral.getDate()));
        for (JButton bt : new JButton[]{ver, imprimir, enviar}) {
            bt.setEnabled(administrador);
        }
        dcGeral.setEnabled(administrador);

        JPanel escolha = ComponentesWeb.transparente(new FlowLayout(FlowLayout.LEFT, 10, 0));
        escolha.add(ComponentesWeb.campo("Data", dcGeral));
        dcGeral.setPreferredSize(new java.awt.Dimension(160, FormularioWeb.ALTURA_CAMPO));
        JPanel bts = ComponentesWeb.transparente(new FlowLayout(FlowLayout.LEFT, 8, 18));
        bts.add(ver);
        bts.add(imprimir);
        bts.add(enviar);
        escolha.add(bts);
        JPanel topo = ComponentesWeb.transparente(new BorderLayout(0, 6));
        topo.add(escolha, BorderLayout.NORTH);
        topo.add(lbHora, BorderLayout.SOUTH);
        lbHora.setText("Fecho geral manual: escolha a data e veja de novo os fechos de caixa feitos pelos utilizadores"
                + " que trabalharam nesse dia, agrupados por utilizador. É só uma reimpressão: nada é gravado.");

        UiCaixa.tabela(tbGeral, new int[]{220, 140, 60, 140, 140, 140, 140, 130}, ComponentesWeb.AZUL);
        for (int c = 3; c <= 7; c++) {
            tbGeral.getColumnModel().getColumn(c).setCellRenderer(new UiCaixa.RendererValor(c == 7));
        }
        tbGeral.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && administrador) {
                    verGeral(dcGeral.getDate(), false);
                }
            }
        });

        JPanel lista = ComponentesWeb.transparente(new BorderLayout(0, 6));
        lista.add(rolagem(tbGeral, 300), BorderLayout.CENTER);
        lista.add(lbResumoGeral, BorderLayout.SOUTH);
        JPanel p = ComponentesWeb.transparente(new BorderLayout(0, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 6, 6, 6));
        p.add(FormularioWeb.cartao("Fecho geral de um dia", ComponentesWeb.AZUL_VIVO, topo), BorderLayout.NORTH);
        p.add(FormularioWeb.cartao("Fechos de caixa do dia, por utilizador", ComponentesWeb.VERDE, lista), BorderLayout.CENTER);
        return p;
    }

    private JPanel abaDestinatarios() {
        UiCaixa.tabela(tbEmail, new int[]{160, 120, 220, 60, 100}, new java.awt.Color(21, 128, 61));
        UiCaixa.tabela(tbWhats, new int[]{160, 120, 160, 60, 100}, new java.awt.Color(21, 128, 61));
        JPanel email = blocoContactos(tbEmail, true);
        JPanel whatsapp = blocoContactos(tbWhats, false);
        JPanel duas = new JPanel(new GridLayout(1, 2, 12, 0));
        duas.setOpaque(false);
        duas.add(FormularioWeb.cartao("E-mail dos responsáveis", ComponentesWeb.AZUL_VIVO, email));
        duas.add(FormularioWeb.cartao("WhatsApp dos responsáveis", ComponentesWeb.IconeWhatsApp.VERDE_WHATSAPP, whatsapp));

        JPanel p = ComponentesWeb.transparente(new BorderLayout(0, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 6, 6, 6));
        JLabel info = new JLabel("<html><div style='width:820px'>Quem tem <b>\"Recebe fechos\" = Sim</b> (e está activo) recebe o talão de cada fecho de caixa"
                + " no momento do fecho e o <b>fecho geral</b> quando o Administrador o envia. São os mesmos contactos dos formulários"
                + " \"Relatórios por E-mail\" e \"Relatórios por WhatsApp\" (onde se agendam os mapas);"
                + " um contacto criado aqui só recebe os fechos.</div></html>");
        info.setFont(EstiloUI.FONTE.deriveFont(13f));
        info.setForeground(ComponentesWeb.TEXTO);
        // estado dos canais: sem conta configurada (ou WhatsApp em Simulação) nada sai
        JButton cfgEmail = new JButton("Configurar o e-mail");
        JButton cfgWhats = new JButton("Configurar o WhatsApp");
        JButton actualizar = new JButton("Actualizar");
        ComponentesWeb.botao(cfgEmail, ComponentesWeb.Variante.SECUNDARIO, null, "Conta que envia os e-mails (Relatórios por E-mail)");
        ComponentesWeb.botao(cfgWhats, ComponentesWeb.Variante.SECUNDARIO, null, "Fornecedor e conta do WhatsApp (Relatórios por WhatsApp)");
        ComponentesWeb.botao(actualizar, ComponentesWeb.Variante.SECUNDARIO, null, "Ler de novo os destinatários e o estado dos envios");
        cfgEmail.addActionListener(e -> comercial.email.EnvioRelatoriosEmailVisao.abrir(this, BDConexao.getInstancia(), codigoSessao()));
        cfgWhats.addActionListener(e -> comercial.whatsapp.EnvioRelatoriosWhatsAppVisao.abrir(this, BDConexao.getInstancia(), codigoSessao()));
        actualizar.addActionListener(e -> carregarContactos());
        cfgEmail.setEnabled(administrador);
        cfgWhats.setEnabled(administrador);
        JPanel estado = new JPanel(new GridLayout(0, 1, 0, 6));
        estado.setOpaque(false);
        estado.add(linhaEstado(lbEstadoEmail, cfgEmail));
        estado.add(linhaEstado(lbEstadoWhats, cfgWhats, actualizar));
        estado.add(linhaEstado(lbEstadoInst));
        p.add(FormularioWeb.pilha(10, info, FormularioWeb.cartao("Estado dos envios", ComponentesWeb.LARANJA, estado),
                FormularioWeb.cartao("Relatório diário automático (Lavandaria)", ComponentesWeb.AZUL_VIVO, painelAnexos()), duas),
                BorderLayout.NORTH);
        return p;
    }

    /**
     * Os anexos do relatório diário da lavandaria (RelatorioDiarioLavandaria):
     * um ou vários, escolhidos aqui. Enviados à "Hora do Fecho Automático"
     * (Configurações Sistema) quando o negócio é Lavandaria e "Enviar Email" = Sim,
     * aos mesmos destinatários dos fechos e aos contactos dos dados da instituição.
     */
    private JPanel painelAnexos() {
        List<JCheckBox> caixas = new ArrayList<>();
        JPanel opcoes = ComponentesWeb.transparente(new FlowLayout(FlowLayout.LEFT, 14, 0));
        java.util.Set<String> escolha;
        String quando = "";
        JCheckBox chDesligar = new JCheckBox("Desligar o computador depois do envio (aviso de 2 minutos, pode cancelar)", true);
        chDesligar.setOpaque(false);
        chDesligar.setFont(EstiloUI.FONTE.deriveFont(13f));
        chDesligar.setEnabled(administrador);
        try (Connection cn = BDConexao.novaLigacao()) {
            escolha = RelatorioDiarioLavandaria.seleccionados(cn);
            chDesligar.setSelected(RelatorioDiarioLavandaria.desligarDepois(cn));
            try (java.sql.Statement st = cn.createStatement();
                    ResultSet rs = st.executeQuery("SELECT negocio, enviar_email, TIME_FORMAT(hora_termino_venda, '%H:%i')"
                            + " FROM tb_dados_instituicao LIMIT 1")) {
                if (rs.next()) {
                    boolean lav = "Lavandaria".equalsIgnoreCase(FechoCaixa.texto(rs.getString(1)));
                    boolean enviar = "Sim".equalsIgnoreCase(FechoCaixa.texto(rs.getString(2)));
                    quando = !lav ? "Só para o negócio Lavandaria (este é " + FechoCaixa.texto(rs.getString(1)) + ")."
                            : !enviar ? "DESLIGADO: em Configurações Sistema, \"Enviar Email\" está em \"Nao\"."
                            : "Enviado todos os dias às " + FechoCaixa.texto(rs.getString(3))
                            + " (\"Hora do Fecho Automático\" nas Configurações Sistema).";
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            escolha = new java.util.HashSet<>();
        }
        for (RelatorioDiarioLavandaria.Anexo a : RelatorioDiarioLavandaria.ANEXOS) {
            JCheckBox c = new JCheckBox(a.nome, escolha.contains(a.chave));
            c.setOpaque(false);
            c.setFont(EstiloUI.FONTE.deriveFont(13f));
            c.putClientProperty("chave", a.chave);
            c.setEnabled(administrador);
            caixas.add(c);
            opcoes.add(c);
        }
        JButton gravar = new JButton("Gravar anexos");
        FormularioWeb.botaoSalvar(gravar, "Grava os anexos escolhidos");
        gravar.setEnabled(administrador);
        gravar.addActionListener(e -> {
            java.util.Set<String> s = new java.util.LinkedHashSet<>();
            for (JCheckBox c : caixas) {
                if (c.isSelected()) {
                    s.add((String) c.getClientProperty("chave"));
                }
            }
            if (s.isEmpty()) {
                util.ui.Mensagem.showMessageDialog(this, "Escolha pelo menos um anexo.", "Relatório diário", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try (Connection cn = BDConexao.novaLigacao()) {
                RelatorioDiarioLavandaria.gravarSeleccionados(cn, s);
                RelatorioDiarioLavandaria.gravarDesligarDepois(cn, chDesligar.isSelected());
                util.ui.Mensagem.showMessageDialog(this, "Anexos gravados: " + s.size() + ".", "Relatório diário",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                util.ui.Mensagem.showMessageDialog(this, "Falha ao gravar: " + ex.getMessage(), "Relatório diário", JOptionPane.ERROR_MESSAGE);
            }
        });
        opcoes.add(gravar);
        JButton teste = new JButton("Enviar teste");
        ComponentesWeb.botao(teste, ComponentesWeb.Variante.SECUNDARIO, null,
                "Envia agora os anexos gravados só para um e-mail (não desliga o computador)");
        teste.setEnabled(administrador);
        teste.addActionListener(e -> enviarTesteRelatorio());
        opcoes.add(teste);
        JLabel lbQuando = new JLabel(quando);
        lbQuando.setFont(EstiloUI.FONTE.deriveFont(13f));
        lbQuando.setForeground(quando.startsWith("Enviado") ? new java.awt.Color(21, 128, 61) : new java.awt.Color(180, 83, 9));
        JPanel p = ComponentesWeb.transparente(new BorderLayout(0, 6));
        p.add(opcoes, BorderLayout.NORTH);
        p.add(chDesligar, BorderLayout.CENTER);
        p.add(lbQuando, BorderLayout.SOUTH);
        return p;
    }

    /** Envio de teste do relatório diário: os anexos gravados, só para o e-mail indicado. */
    private void enviarTesteRelatorio() {
        String sugestao = "";
        try (Connection cn = BDConexao.novaLigacao()) {
            List<String> inst = EnvioFechoCaixa.emailsFechoInstituicao(cn);
            sugestao = inst.isEmpty() ? "" : inst.get(0);
        } catch (Exception ignorado) {
        }
        JTextField tf = new JTextField(sugestao, 28);
        FormularioWeb.campoTexto(tf);
        if (util.ui.Mensagem.showConfirmDialog(this, new Object[]{"Enviar os anexos gravados (gerados agora) só para este e-mail:",
            tf}, "Enviar teste", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        String para = EmailDados.normalizarEmail(tf.getText());
        if (para == null) {
            util.ui.Mensagem.showMessageDialog(this, "E-mail inválido.", "Enviar teste", JOptionPane.WARNING_MESSAGE);
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                try (Connection cn = BDConexao.novaLigacao()) {
                    RelatorioDiarioLavandaria.gerarAnexos(cn);
                    return RelatorioDiarioLavandaria.enviar(cn, para);
                }
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try {
                    int n = get();
                    util.ui.Mensagem.showMessageDialog(FechosCaixaVisao.this, n > 0 ? "Teste enviado para " + para + "."
                            : "O teste não foi entregue. Veja o detalhe no histórico de \"Relatórios por E-mail\".",
                            "Enviar teste", n > 0 ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
                } catch (Exception e) {
                    util.ui.Mensagem.showMessageDialog(FechosCaixaVisao.this, "Falha: " + e.getMessage(), "Enviar teste",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private static JPanel linhaEstado(JLabel lb, JButton... bts) {
        lb.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(13f));
        JPanel p = ComponentesWeb.transparente(new FlowLayout(FlowLayout.LEFT, 10, 0));
        p.add(lb);
        for (JButton b : bts) {
            p.add(b);
        }
        return p;
    }

    private static void estado(JLabel lb, String texto, boolean bom) {
        lb.setText(texto);
        lb.setForeground(bom ? new java.awt.Color(21, 128, 61) : new java.awt.Color(220, 38, 38));
    }

    private JPanel blocoContactos(JTable t, boolean email) {
        JButton novo = new JButton("Novo");
        JButton editar = new JButton("Editar");
        JButton remover = new JButton("Remover");
        ComponentesWeb.botao(novo, ComponentesWeb.Variante.SUCESSO, "/imagens/salvar_16x16.png", "Novo destinatário");
        ComponentesWeb.botao(editar, ComponentesWeb.Variante.PRIMARIO, "/imagens/alterar_16x16.png", "Alterar o seleccionado");
        ComponentesWeb.botao(remover, ComponentesWeb.Variante.AVISO, "/imagens/eliminar_16x16.png", "Remover o seleccionado");
        novo.addActionListener(e -> editarContacto(email, -1));
        editar.addActionListener(e -> editarContacto(email, t.getSelectedRow()));
        remover.addActionListener(e -> removerContacto(email, t.getSelectedRow()));
        t.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editarContacto(email, t.getSelectedRow());
                }
            }
        });
        for (JButton b : new JButton[]{novo, editar, remover}) {
            b.setEnabled(administrador);
        }
        JPanel bts = ComponentesWeb.transparente(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bts.add(novo);
        bts.add(editar);
        bts.add(remover);
        JScrollPane sp = new JScrollPane(t);
        sp.setPreferredSize(new java.awt.Dimension(420, 130));
        JPanel p = ComponentesWeb.transparente(new BorderLayout(0, 8));
        p.add(sp, BorderLayout.CENTER);
        p.add(bts, BorderLayout.SOUTH);
        return p;
    }

    // =====================================================================
    // FECHOS POR UTILIZADOR
    // =====================================================================
    private void carregarUtilizadores() {
        cbUtilizador.removeAllItems();
        cbUtilizador.addItem(new Item(0, "Todos os utilizadores"));
        try (Connection cn = BDConexao.novaLigacao();
                PreparedStatement ps = cn.prepareStatement("SELECT u.codigo, u.nome, t.descricao FROM tb_usuario u"
                        + " LEFT JOIN tb_tipo_usuario t ON t.idTipoUsuario = u.idTipoUsuario"
                        + " WHERE EXISTS (SELECT 1 FROM caixa c WHERE c.cod_usuario_abertura = u.codigo) ORDER BY u.nome");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String t = FechoCaixa.texto(rs.getString(3));
                cbUtilizador.addItem(new Item(rs.getInt(1), FechoCaixa.texto(rs.getString(2)) + (t.isEmpty() ? "" : " (" + t + ")")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void pesquisarFechos() {
        if (cbUtilizador.getItemCount() == 0) {
            return;
        }
        mFechos.setRowCount(0);
        pkFechos.clear();
        String numero = tfNumero.getText().trim();
        StringBuilder sql = new StringBuilder("SELECT c.pk_caixa, c.numero_fecho, COALESCE(u.nome, c.usuario_abertura), t.descricao,"
                + " c.data_abertura, c.data_fecho, c.total_vendas FROM caixa c LEFT JOIN tb_usuario u ON u.codigo = c.cod_usuario_abertura"
                + " LEFT JOIN tb_tipo_usuario t ON t.idTipoUsuario = u.idTipoUsuario WHERE 1 = 1");
        List<Object> p = new ArrayList<>();
        if (!numero.isEmpty()) {
            sql.append(" AND (c.numero_fecho = ? OR c.pk_caixa = ?)");
            int n;
            try {
                n = Integer.parseInt(numero.replaceAll("\\D", ""));
            } catch (NumberFormatException e) {
                n = -1;
            }
            p.add(n);
            p.add(n);
        } else {
            Item u = (Item) cbUtilizador.getSelectedItem();
            if (u != null && u.id > 0) {
                sql.append(" AND c.cod_usuario_abertura = ?");
                p.add(u.id);
            }
            Date de = inicio(dcDe.getDate()), ate = fim(dcAte.getDate());
            sql.append(" AND ((c.data_fecho BETWEEN ? AND ?)");
            p.add(new Timestamp(de.getTime()));
            p.add(new Timestamp(ate.getTime()));
            if (chAbertas.isSelected()) {
                sql.append(" OR c.data_fecho IS NULL");
            }
            sql.append(")");
        }
        sql.append(" ORDER BY COALESCE(c.data_fecho, NOW()) DESC, c.pk_caixa DESC LIMIT 1000");
        BigDecimal total = BigDecimal.ZERO;
        try (Connection cn = BDConexao.novaLigacao(); PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            for (int i = 0; i < p.size(); i++) {
                ps.setObject(i + 1, p.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pkFechos.add(rs.getInt(1));
                    int nf = rs.getInt(2);
                    boolean semNumero = rs.wasNull();
                    Timestamp f = rs.getTimestamp(6);
                    BigDecimal v = BigDecimal.valueOf(rs.getDouble(7)).setScale(2, BigDecimal.ROUND_HALF_UP);
                    total = total.add(v);
                    mFechos.addRow(new Object[]{semNumero ? "—" : String.valueOf(nf), rs.getInt(1), FechoCaixa.texto(rs.getString(3)),
                        FechoCaixa.texto(rs.getString(4)), fmt(rs.getTimestamp(5)), f == null ? "ABERTA" : DH.format(f), v});
                }
            }
        } catch (Exception e) {
            util.ui.Mensagem.showMessageDialog(this, "Falha na pesquisa: " + e.getMessage(), "Gestão de Fechos de Caixa", JOptionPane.ERROR_MESSAGE);
        }
        lbFechos.setText(mFechos.getRowCount() + " fecho(s) · vendas FR registadas: " + UiCaixa.moeda(total)
                + " Kz · o talão recalcula FR + RC a partir dos documentos");
    }

    private FechoCaixa.Resumo seleccionado() {
        int l = tbFechos.getSelectedRow();
        if (l < 0) {
            util.ui.Mensagem.showMessageDialog(this, "Seleccione um fecho na lista.", "Gestão de Fechos de Caixa", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        try (Connection cn = BDConexao.novaLigacao()) {
            return FechoCaixa.lerPorId(cn, pkFechos.get(tbFechos.convertRowIndexToModel(l)));
        } catch (Exception e) {
            util.ui.Mensagem.showMessageDialog(this, "Falha ao ler o fecho: " + e.getMessage(), "Gestão de Fechos de Caixa", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void verFecho(boolean imprimir) {
        FechoCaixa.Resumo r = seleccionado();
        if (r == null) {
            return;
        }
        try (Connection cn = BDConexao.novaLigacao()) {
            JasperPrint jp = EnvioFechoCaixa.gerar(cn, r);
            mostrar(jp, imprimir, r.fechada() ? "Fecho de caixa Nº " + r.numero() + " · " + r.nomeUtilizador
                    : "Caixa Nº " + r.pkCaixa + " (aberta) · " + r.nomeUtilizador);
        } catch (Exception e) {
            util.ui.Mensagem.showMessageDialog(this, "Falha ao gerar o talão: " + e.getMessage(), "Gestão de Fechos de Caixa", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void reenviarFecho() {
        FechoCaixa.Resumo r = seleccionado();
        if (r == null) {
            return;
        }
        if (!r.fechada()) {
            util.ui.Mensagem.showMessageDialog(this, "Esta caixa ainda está aberta: só se enviam fechos feitos.", "Gestão de Fechos de Caixa",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String quem = destinatarios();
        if (quem == null) {
            return;
        }
        if (!ComponentesWeb.confirmarOperacao(this, "Reenviar fecho", "Enviar o fecho Nº " + r.numero() + " de "
                + r.nomeUtilizador + " para:\n" + quem)) {
            return;
        }
        try (Connection cn = BDConexao.novaLigacao()) {
            File pdf = EnvioFechoCaixa.guardarPdf(EnvioFechoCaixa.gerar(cn, r), r, r.nomeUtilizador);
            EnvioFechoCaixa.enviarEmSegundoPlano(r, r.nomeUtilizador, r.area, pdf, null, codigoSessao());
            util.ui.Mensagem.showMessageDialog(this, "O fecho está a ser enviado (o resultado fica no histórico de cada canal).",
                    "Gestão de Fechos de Caixa", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            util.ui.Mensagem.showMessageDialog(this, "Falha: " + e.getMessage(), "Gestão de Fechos de Caixa", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =====================================================================
    // FECHO GERAL
    // =====================================================================
    private void carregarGeral() {
        mGeral.setRowCount(0);
        lbResumoGeral.setText(" ");
        Date data = dcGeral.getDate();
        if (!administrador || data == null) {
            return;
        }
        try (Connection cn = BDConexao.novaLigacao()) {
            FechoGeral.Resultado g = FechoGeral.doDia(cn, data);
            for (List<FechoCaixa.Resumo> grupo : FechoGeral.porUtilizador(g.fechos)) {
                FechoCaixa.Resumo p = grupo.get(0);
                int fr = 0, rc = 0;
                java.math.BigDecimal vFr = java.math.BigDecimal.ZERO, vRc = java.math.BigDecimal.ZERO, contado = null;
                for (FechoCaixa.Resumo r : grupo) {
                    fr += r.numeroVendas;
                    rc += r.numeroRecibos;
                    vFr = vFr.add(r.totalVendas);
                    vRc = vRc.add(r.totalRecibos);
                    java.math.BigDecimal c = r.totalContado();
                    if (c != null) {
                        contado = (contado == null ? java.math.BigDecimal.ZERO : contado).add(c);
                    }
                }
                java.math.BigDecimal total = vFr.add(vRc);
                mGeral.addRow(new Object[]{p.nomeUtilizador, p.tipoUtilizador, grupo.size(), vFr, vRc, total,
                    contado, contado == null ? null : contado.subtract(total)});
            }
            StringBuilder t = new StringBuilder();
            t.append(g.fechos.size()).append(g.fechos.size() == 1 ? " fecho de caixa · " : " fechos de caixa · ")
                    .append("total ").append(UiCaixa.moeda(g.total())).append(" Kz");
            if (!g.abertas.isEmpty()) {
                t.append("  ·  ATENÇÃO, caixas por fechar:");
                for (FechoCaixa.Resumo r : g.abertas) {
                    t.append(" ").append(r.nomeUtilizador).append(" (caixa ").append(r.pkCaixa).append(");");
                }
            }
            if (g.totalSemCaixa.signum() != 0) {
                t.append("  ·  pagamentos sem caixa: ").append(UiCaixa.moeda(g.totalSemCaixa)).append(" Kz");
            }
            lbResumoGeral.setText(t.toString());
        } catch (Exception e) {
            e.printStackTrace();
            lbResumoGeral.setText("Falha ao ler os fechos do dia: " + e.getMessage());
        }
    }

    private FechoGeral.Resultado calcularGeral(Connection cn, Date data) throws Exception {
        return FechoGeral.doDia(cn, data);
    }

    private void verGeral(Date data, boolean imprimir) {
        if (!administrador) {
            util.ui.Mensagem.showMessageDialog(this, "Só o Administrador vê e reimprime o fecho geral.", "Gestão de Fechos de Caixa",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (data == null) {
            util.ui.Mensagem.showMessageDialog(this, "Escolha a data.", "Gestão de Fechos de Caixa", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try (Connection cn = BDConexao.novaLigacao()) {
            FechoGeral.Resultado g = calcularGeral(cn, data);
            mostrar(FechoGeral.gerar(cn, g), imprimir, "Fecho geral de " + D.format(data));
        } catch (Exception e) {
            util.ui.Mensagem.showMessageDialog(this, "Falha ao gerar o fecho geral: " + e.getMessage(), "Gestão de Fechos de Caixa", JOptionPane.ERROR_MESSAGE);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void enviarGeral(Date data) {
        if (data == null || !administrador) {
            return;
        }
        String quem = destinatarios();
        if (quem == null) {
            return;
        }
        if (!ComponentesWeb.confirmarOperacao(this, "Enviar fecho geral", "Enviar o fecho geral de " + D.format(data) + " para:\n" + quem)) {
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                try (Connection cn = BDConexao.novaLigacao()) {
                    FechoGeral.Resultado g = calcularGeral(cn, data);
                    File pdf = FechoGeral.guardarPdf(FechoGeral.gerar(cn, g), g);
                    return FechoGeral.enviar(cn, g, pdf, codigoSessao());
                }
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try {
                    int n = get();
                    util.ui.Mensagem.showMessageDialog(FechosCaixaVisao.this, n + " envio(s) entregue(s). O detalhe fica no histórico"
                            + " de \"Relatórios por E-mail / WhatsApp\".", "Gestão de Fechos de Caixa", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    util.ui.Mensagem.showMessageDialog(FechosCaixaVisao.this, "Falha: " + e.getMessage(), "Gestão de Fechos de Caixa",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // =====================================================================
    // DESTINATÁRIOS
    // =====================================================================
    private void carregarContactos() {
        mEmail.setRowCount(0);
        mWhats.setRowCount(0);
        emails.clear();
        whats.clear();
        try (Connection cn = BDConexao.novaLigacao()) {
            for (EmailDados.Contacto c : EmailDados.contactos(cn, false)) {
                emails.add(c);
                mEmail.addRow(new Object[]{c.nome, c.cargo, c.email, c.activo ? "Sim" : "Não", c.recebeFecho ? "Sim" : "Não"});
            }
            for (WhatsAppDados.Contacto c : WhatsAppDados.contactos(cn, false)) {
                whats.add(c);
                mWhats.addRow(new Object[]{c.nome, c.cargo, WhatsAppDados.numeroLegivel(c.numero), c.activo ? "Sim" : "Não",
                    c.recebeFecho ? "Sim" : "Não"});
            }
            String pe = comercial.email.EmailEnvio.daBase(cn).problemaConfiguracao();
            estado(lbEstadoEmail, pe == null ? "E-mail: pronto a enviar (" + EmailDados.contactosFecho(cn).size() + " a receber os fechos)."
                    : "E-mail: NÃO ENVIA — " + pe, pe == null);
            String pw = EnvioFechoCaixa.estadoWhatsApp(cn);
            int nw = WhatsAppDados.contactosFecho(cn).size();
            estado(lbEstadoWhats, pw == null ? "WhatsApp: pronto a enviar (" + nw + " a receber os fechos)."
                    : "WhatsApp: NÃO ENVIA — " + pw, pw == null);
            List<String> inst = EnvioFechoCaixa.emailsFechoInstituicao(cn);
            estado(lbEstadoInst, inst.isEmpty() ? "E-mail do fecho nos dados da instituição: nenhum válido."
                    : "Também recebe (dados da instituição): " + String.join(", ", inst), !inst.isEmpty());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Lista de quem vai receber (para confirmar); null se não houver ninguém. */
    private String destinatarios() {
        StringBuilder s = new StringBuilder();
        try (Connection cn = BDConexao.novaLigacao()) {
            for (EmailDados.Contacto c : EmailDados.contactosFecho(cn)) {
                s.append("  E-mail: ").append(c.nome).append(" <").append(c.email).append(">\n");
            }
            for (WhatsAppDados.Contacto c : WhatsAppDados.contactosFecho(cn)) {
                s.append("  WhatsApp: ").append(c.nome).append(" ").append(WhatsAppDados.numeroLegivel(c.numero)).append("\n");
            }
            for (String e : EnvioFechoCaixa.emailsFechoInstituicao(cn)) {
                if (s.indexOf("<" + e + ">") < 0) {
                    s.append("  E-mail do fecho (dados da instituição): ").append(e).append("\n");
                }
            }
        } catch (Exception e) {
            util.ui.Mensagem.showMessageDialog(this, "Falha: " + e.getMessage(), "Gestão de Fechos de Caixa", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        if (s.length() == 0) {
            util.ui.Mensagem.showMessageDialog(this, "Não há ninguém a receber os fechos.\nIndique os responsáveis no separador"
                    + " \"Quem recebe os fechos\".", "Gestão de Fechos de Caixa", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return s.toString();
    }

    private void editarContacto(boolean email, int linha) {
        if (!administrador) {
            return;
        }
        boolean novo = linha < 0;
        JTextField tfNome = new JTextField(), tfCargo = new JTextField(), tfEndereco = new JTextField();
        JCheckBox chActivo = new JCheckBox("Activo", true), chFecho = new JCheckBox("Recebe os fechos de caixa e o fecho geral", true);
        if (!novo) {
            if (email) {
                EmailDados.Contacto c = emails.get(linha);
                tfNome.setText(c.nome);
                tfCargo.setText(c.cargo);
                tfEndereco.setText(c.email);
                chActivo.setSelected(c.activo);
                chFecho.setSelected(c.recebeFecho);
            } else {
                WhatsAppDados.Contacto c = whats.get(linha);
                tfNome.setText(c.nome);
                tfCargo.setText(c.cargo);
                tfEndereco.setText(WhatsAppDados.numeroLegivel(c.numero));
                chActivo.setSelected(c.activo);
                chFecho.setSelected(c.recebeFecho);
            }
        }
        FormularioWeb.campoTexto(tfNome, tfCargo, tfEndereco);
        JPanel f = new JPanel(new GridLayout(0, 1, 0, 6));
        f.add(ComponentesWeb.campo("Nome", tfNome));
        f.add(ComponentesWeb.campo("Cargo (ex.: Director, Gerente, Chefe de Loja)", tfCargo));
        f.add(ComponentesWeb.campo(email ? "E-mail" : "Número de WhatsApp (ex.: 923 456 789)", tfEndereco));
        f.add(chActivo);
        f.add(chFecho);
        f.setPreferredSize(new java.awt.Dimension(420, f.getPreferredSize().height));
        while (true) {
            if (util.ui.Mensagem.showConfirmDialog(this, f, novo ? "Novo destinatário" : "Alterar destinatário",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
                return;
            }
            if (tfNome.getText().trim().isEmpty()) {
                util.ui.Mensagem.showMessageDialog(this, "Indique o nome.", "Destinatário", JOptionPane.WARNING_MESSAGE);
                continue;
            }
            try (Connection cn = BDConexao.novaLigacao()) {
                if (email) {
                    String e = EmailDados.normalizarEmail(tfEndereco.getText());
                    if (e == null) {
                        util.ui.Mensagem.showMessageDialog(this, "E-mail inválido.", "Destinatário", JOptionPane.WARNING_MESSAGE);
                        continue;
                    }
                    EmailDados.Contacto c = novo ? new EmailDados.Contacto() : emails.get(linha);
                    c.nome = tfNome.getText().trim();
                    c.cargo = tfCargo.getText().trim();
                    c.email = e;
                    c.activo = chActivo.isSelected();
                    c.recebeFecho = chFecho.isSelected();
                    EmailDados.gravarContacto(cn, c);
                } else {
                    String n = WhatsAppDados.normalizarNumero(tfEndereco.getText(), WhatsAppEnvio.daBase(cn).indicativo());
                    if (n == null) {
                        util.ui.Mensagem.showMessageDialog(this, "Número inválido.", "Destinatário", JOptionPane.WARNING_MESSAGE);
                        continue;
                    }
                    WhatsAppDados.Contacto c = novo ? new WhatsAppDados.Contacto() : whats.get(linha);
                    c.nome = tfNome.getText().trim();
                    c.cargo = tfCargo.getText().trim();
                    c.numero = n;
                    c.activo = chActivo.isSelected();
                    c.recebeFecho = chFecho.isSelected();
                    WhatsAppDados.gravarContacto(cn, c);
                }
                carregarContactos();
                return;
            } catch (Exception ex) {
                util.ui.Mensagem.showMessageDialog(this, "Falha ao gravar: " + ex.getMessage(), "Destinatário", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
    }

    private void removerContacto(boolean email, int linha) {
        if (!administrador || linha < 0) {
            return;
        }
        String nome = email ? emails.get(linha).nome : whats.get(linha).nome;
        if (!ComponentesWeb.confirmarOperacao(this, "Remover destinatário", "Remover " + nome
                + "?\nDeixa também de receber os mapas agendados neste canal.")) {
            return;
        }
        try (Connection cn = BDConexao.novaLigacao()) {
            if (email) {
                EmailDados.removerContacto(cn, emails.get(linha).id);
            } else {
                WhatsAppDados.removerContacto(cn, whats.get(linha).id);
            }
            carregarContactos();
        } catch (Exception e) {
            util.ui.Mensagem.showMessageDialog(this, "Falha: " + e.getMessage(), "Destinatário", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =====================================================================
    // AUXILIARES
    // =====================================================================
    private void mostrar(JasperPrint jp, boolean imprimir, String titulo) throws Exception {
        if (imprimir) {
            JasperPrintManager.printReport(jp, true);
            return;
        }
        JasperViewer v = new JasperViewer(jp, false);
        v.setTitle(titulo);
        v.setVisible(true);
    }

    private static JScrollPane rolagem(JTable t, int altura) {
        JScrollPane sp = new JScrollPane(t);
        sp.setPreferredSize(new java.awt.Dimension(800, altura));
        return sp;
    }

    private static String fmt(Date d) {
        return d == null ? "" : DH.format(d);
    }

    private static Date inicio(Date d) {
        Calendar k = Calendar.getInstance();
        k.setTime(d == null ? new Date() : d);
        k.set(Calendar.HOUR_OF_DAY, 0);
        k.set(Calendar.MINUTE, 0);
        k.set(Calendar.SECOND, 0);
        k.set(Calendar.MILLISECOND, 0);
        return k.getTime();
    }

    private static Date fim(Date d) {
        Calendar k = Calendar.getInstance();
        k.setTime(d == null ? new Date() : d);
        k.set(Calendar.HOUR_OF_DAY, 23);
        k.set(Calendar.MINUTE, 59);
        k.set(Calendar.SECOND, 59);
        k.set(Calendar.MILLISECOND, 999);
        return k.getTime();
    }


    /** Utilizador da sessão (util.SessaoUtil do comercial); 0 se não houver. */
    static int codigoSessao() {
        Integer c = util.SessaoUtil.getCodUsuario();
        return c == null ? 0 : c;
    }

    /** O utilizador da sessão é do tipo 1 (Administrador). Sem sessão: não. */
    private static boolean sessaoAdministrador() {
        int codigo = codigoSessao();
        if (codigo <= 0) {
            return false;
        }
        try (java.sql.PreparedStatement ps = BDConexao.getInstancia().getConnectionAtiva()
                .prepareStatement("SELECT idTipoUsuario FROM tb_usuario WHERE codigo = ?")) {
            ps.setInt(1, codigo);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) == 1;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
