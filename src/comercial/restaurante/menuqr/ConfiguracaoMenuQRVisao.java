package comercial.restaurante.menuqr;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.net.URI;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.AbstractTableModel;
import util.ui.ComponentesWeb;
import util.ui.EstiloUI;
import util.ui.FormularioWeb;

/**
 * Configuração do menu QR (só administradores): ligar o servidor neste PC,
 * porta, armazém do stock, categorias que aparecem no menu e impressão dos QR
 * codes das mesas.
 */
public class ConfiguracaoMenuQRVisao extends JDialog {

    private static final class Armazem {

        final int codigo;
        final String nome;

        Armazem(int codigo, String nome) {
            this.codigo = codigo;
            this.nome = nome;
        }

        @Override
        public String toString() {
            return nome;
        }
    }

    private final JCheckBox chkActivo = new JCheckBox("Ligar o servidor do menu neste computador");
    private final JSpinner spPorta = new JSpinner(new SpinnerNumberModel(8085, 1024, 65535, 1));
    private final JComboBox<Armazem> cbArmazem = new JComboBox<>();
    private final JTextField txtEndereco = new JTextField();
    private final JTextField txtWifi = new JTextField();
    private final JCheckBox chkTalao = new JCheckBox("Imprimir o talão da cozinha/bar ao aceitar um pedido");
    private final JCheckBox chkAvisar = new JCheckBox("Avisar neste computador quando chegar um pedido");
    private final JLabel lbEnderecoActual = new JLabel(" ");

    private final List<MenuQR.Categoria> categorias = new ArrayList<>();
    private final ModeloCategorias modeloCategorias = new ModeloCategorias();
    private final List<MenuQR.Mesa> mesas = new ArrayList<>();
    private final ModeloMesas modeloMesas = new ModeloMesas();
    private final JTable tabelaMesas = new JTable(modeloMesas);
    private final JLabel lbRodape = new JLabel(" ");
    private final int idUsuario;
    /** Endereço base em uso no ecrã (ler as placas de rede é lento: não se faz por cada linha). */
    private String base = "";

    private ConfiguracaoMenuQRVisao(java.awt.Window pai, int idUsuario) {
        super(pai, "Configuração do Menu QR", ModalityType.APPLICATION_MODAL);
        this.idUsuario = idUsuario;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        montar();
        carregar();
        FormularioWeb.ajustar(this, 980, 700, 760, 520);
    }

    public static void abrir(java.awt.Window pai, int idUsuario) {
        if (!util.ui.SoAdministrador.verificar(pai, "Configuração do Menu QR")) {
            return;
        }
        new ConfiguracaoMenuQRVisao(pai, idUsuario).setVisible(true);
    }

    // =====================================================================
    // LAYOUT
    // =====================================================================
    private void montar() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(ComponentesWeb.FUNDO_PAGINA);
        setContentPane(raiz);
        raiz.add(FormularioWeb.cabecalho("Menu QR das Mesas",
                "Os clientes lêem o QR da mesa, vêem o menu e fazem o pedido no telemóvel", null), BorderLayout.NORTH);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Servidor", abaServidor());
        abas.addTab("Categorias no menu", abaCategorias());
        abas.addTab("QR codes das mesas", abaMesas());
        JPanel centro = ComponentesWeb.transparente(new BorderLayout());
        centro.setBorder(BorderFactory.createEmptyBorder(10, 14, 6, 14));
        centro.add(abas, BorderLayout.CENTER);
        raiz.add(centro, BorderLayout.CENTER);

        JButton fechar = new JButton("Fechar");
        ComponentesWeb.botao(fechar, ComponentesWeb.Variante.SECUNDARIO, null, "Fechar sem gravar");
        fechar.addActionListener(e -> dispose());
        JButton gravar = new JButton("Gravar");
        FormularioWeb.botaoSalvar(gravar, "Grava a configuração e liga/desliga o servidor");
        gravar.addActionListener(e -> gravar());
        lbRodape.setFont(EstiloUI.FONTE.deriveFont(12.5f));
        raiz.add(FormularioWeb.barraAccoes(lbRodape, fechar, gravar), BorderLayout.SOUTH);
    }

    private JComponent abaServidor() {
        FormularioWeb.campoTexto(txtEndereco, txtWifi);
        FormularioWeb.combo(cbArmazem);
        FormularioWeb.spinner(spPorta);
        spPorta.setEditor(new JSpinner.NumberEditor(spPorta, "#")); // 8085, não 8,085
        for (JCheckBox c : new JCheckBox[]{chkActivo, chkTalao, chkAvisar}) {
            c.setOpaque(false);
            c.setFont(EstiloUI.FONTE.deriveFont(13.5f));
        }
        chkActivo.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(14f));
        chkActivo.addActionListener(e -> {
            if (chkActivo.isSelected()) {
                chkAvisar.setSelected(true);
            }
            actualizarEndereco();
        });
        spPorta.addChangeListener(e -> actualizarEndereco());
        txtEndereco.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                actualizarEndereco();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                actualizarEndereco();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                actualizarEndereco();
            }
        });

        JPanel linha1 = ComponentesWeb.transparente(new GridLayout(1, 2, 12, 0));
        linha1.add(ComponentesWeb.campo("Porta", spPorta));
        linha1.add(ComponentesWeb.campo("Armazém do stock (para os esgotados)", cbArmazem));
        JPanel linha2 = ComponentesWeb.transparente(new GridLayout(1, 2, 12, 0));
        linha2.add(ComponentesWeb.campo("Endereço nos QR codes (vazio = automático)", txtEndereco));
        linha2.add(ComponentesWeb.campo("Nome do Wi-Fi a imprimir nos cartões (opcional)", txtWifi));

        JButton testar = new JButton("Abrir o menu no navegador");
        ComponentesWeb.botao(testar, ComponentesWeb.Variante.SECUNDARIO, null, "Abre o menu da primeira mesa neste computador, para experimentar");
        testar.addActionListener(e -> abrirNoNavegador(mesas.isEmpty() ? null : mesas.get(0)));
        lbEnderecoActual.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(13f));
        JPanel endereco = ComponentesWeb.transparente(new BorderLayout(10, 0));
        endereco.add(lbEnderecoActual, BorderLayout.CENTER);
        endereco.add(testar, BorderLayout.EAST);

        JPanel p = FormularioWeb.pilha(10, chkActivo, linha1, linha2, chkTalao, chkAvisar, endereco,
                FormularioWeb.dica("<html>O servidor corre num só computador (o que fica sempre ligado). Os telemóveis têm de estar "
                        + "no mesmo Wi-Fi. Na primeira vez, o Windows pergunta se deixa o Java usar a rede: escolha "
                        + "<b>Permitir</b> (redes privadas). Nos outros computadores marque só \"Avisar\".</html>"));
        p.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JPanel envolve = ComponentesWeb.transparente(new BorderLayout());
        envolve.add(p, BorderLayout.NORTH);
        return envolve;
    }

    private JComponent abaCategorias() {
        JTable t = new JTable(modeloCategorias);
        t.setRowHeight(30);
        EstiloUI.estilizarTabela(t, true);
        t.getColumnModel().getColumn(0).setMaxWidth(110);
        t.getColumnModel().getColumn(2).setMaxWidth(120);
        JButton todas = new JButton("Mostrar todas");
        JButton nenhuma = new JButton("Esconder todas");
        ComponentesWeb.botao(todas, ComponentesWeb.Variante.SECUNDARIO, null, null);
        ComponentesWeb.botao(nenhuma, ComponentesWeb.Variante.SECUNDARIO, null, null);
        todas.addActionListener(e -> marcarCategorias(true));
        nenhuma.addActionListener(e -> marcarCategorias(false));
        JPanel botoes = ComponentesWeb.transparente(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        botoes.add(nenhuma);
        botoes.add(todas);
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(ComponentesWeb.LINHA));
        JPanel p = ComponentesWeb.transparente(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(FormularioWeb.dica("Desmarque o que o cliente não deve ver no menu (ex.: ingredientes, gás, embalagens)."), BorderLayout.NORTH);
        p.add(sp, BorderLayout.CENTER);
        p.add(botoes, BorderLayout.SOUTH);
        return p;
    }

    private JComponent abaMesas() {
        tabelaMesas.setRowHeight(30);
        tabelaMesas.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        EstiloUI.estilizarTabela(tabelaMesas, true);
        tabelaMesas.getColumnModel().getColumn(0).setPreferredWidth(140);
        tabelaMesas.getColumnModel().getColumn(1).setPreferredWidth(520);
        JButton todas = new JButton("Imprimir QR de todas as mesas");
        ComponentesWeb.botao(todas, ComponentesWeb.Variante.PRIMARIO, null, "PDF com 6 cartões por folha A4");
        todas.addActionListener(e -> imprimir(new ArrayList<>(mesas)));
        JButton seleccionadas = new JButton("Imprimir as seleccionadas");
        ComponentesWeb.botao(seleccionadas, ComponentesWeb.Variante.SECUNDARIO, null, null);
        seleccionadas.addActionListener(e -> imprimir(seleccionadas()));
        JButton renovar = new JButton("Novo código");
        ComponentesWeb.botao(renovar, ComponentesWeb.Variante.AVISO, null,
                "O QR antigo da mesa deixa de funcionar (ex.: alguém levou o cartão ou partilhou a fotografia)");
        renovar.addActionListener(e -> renovar());
        JButton abrir = new JButton("Abrir no navegador");
        ComponentesWeb.botao(abrir, ComponentesWeb.Variante.SECUNDARIO, null, null);
        abrir.addActionListener(e -> {
            List<MenuQR.Mesa> s = seleccionadas();
            abrirNoNavegador(s.isEmpty() ? null : s.get(0));
        });
        JPanel botoes = ComponentesWeb.transparente(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        botoes.add(abrir);
        botoes.add(renovar);
        botoes.add(seleccionadas);
        botoes.add(todas);
        JScrollPane sp = new JScrollPane(tabelaMesas);
        sp.setBorder(BorderFactory.createLineBorder(ComponentesWeb.LINHA));
        JPanel p = ComponentesWeb.transparente(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(FormularioWeb.dica("Cada mesa tem um código secreto no QR: sem ele não se fazem pedidos. Grave primeiro o endereço no separador \"Servidor\"."),
                BorderLayout.NORTH);
        p.add(sp, BorderLayout.CENTER);
        p.add(botoes, BorderLayout.SOUTH);
        return p;
    }

    // =====================================================================
    // DADOS
    // =====================================================================
    private void carregar() {
        MenuQR.Config c = MenuQR.lerConfig();
        chkActivo.setSelected(c.activo);
        spPorta.setValue(c.porta);
        txtEndereco.setText(c.endereco);
        txtWifi.setText(c.wifi);
        chkTalao.setSelected(c.imprimirTalao);
        chkAvisar.setSelected(c.avisar);
        try (Connection cn = MenuQR.ligar(); Statement st = cn.createStatement();
                ResultSet rs = st.executeQuery("SELECT codigo, designacao FROM tb_armazem ORDER BY codigo")) {
            while (rs.next()) {
                Armazem a = new Armazem(rs.getInt(1), rs.getString(2));
                cbArmazem.addItem(a);
                if (a.codigo == c.armazem) {
                    cbArmazem.setSelectedItem(a);
                }
            }
        } catch (Exception e) {
            erro("Não foi possível ler os armazéns", e);
        }
        cbArmazem.addActionListener(e -> carregarCategorias());
        carregarCategorias();
        carregarMesas();
        actualizarEndereco();
    }

    private int armazemEscolhido() {
        Armazem a = (Armazem) cbArmazem.getSelectedItem();
        return a == null ? 1 : a.codigo;
    }

    private void carregarCategorias() {
        categorias.clear();
        try {
            categorias.addAll(MenuQR.categorias(armazemEscolhido()));
        } catch (Exception e) {
            erro("Não foi possível ler as categorias", e);
        }
        modeloCategorias.fireTableDataChanged();
    }

    private void carregarMesas() {
        mesas.clear();
        try {
            mesas.addAll(MenuQR.mesas());
        } catch (Exception e) {
            erro("Não foi possível ler as mesas", e);
        }
        modeloMesas.fireTableDataChanged();
    }

    private MenuQR.Config configDoEcra() {
        MenuQR.Config c = new MenuQR.Config();
        c.activo = chkActivo.isSelected();
        c.porta = (Integer) spPorta.getValue();
        c.armazem = armazemEscolhido();
        c.endereco = txtEndereco.getText().trim();
        c.wifi = txtWifi.getText().trim();
        c.imprimirTalao = chkTalao.isSelected();
        c.avisar = chkAvisar.isSelected();
        return c;
    }

    private void actualizarEndereco() {
        base = MenuQR.enderecoBase(configDoEcra());
        lbEnderecoActual.setText("Endereço do menu: " + base + "/m/…");
        modeloMesas.fireTableDataChanged();
    }

    private void marcarCategorias(boolean visivel) {
        for (MenuQR.Categoria c : categorias) {
            c.visivel = visivel;
        }
        modeloCategorias.fireTableDataChanged();
    }

    private List<MenuQR.Mesa> seleccionadas() {
        List<MenuQR.Mesa> l = new ArrayList<>();
        for (int r : tabelaMesas.getSelectedRows()) {
            l.add(mesas.get(tabelaMesas.convertRowIndexToModel(r)));
        }
        return l;
    }

    // =====================================================================
    // ACÇÕES
    // =====================================================================
    private void gravar() {
        MenuQR.Config c = configDoEcra();
        try {
            MenuQR.gravarConfig(c);
            Set<Integer> ocultas = new HashSet<>();
            for (MenuQR.Categoria cat : categorias) {
                if (!cat.visivel) {
                    ocultas.add(cat.codigo);
                }
            }
            MenuQR.gravarCategoriasOcultas(ocultas);
            ServidorMenuQR.limparCache();
        } catch (Exception e) {
            erro("Não foi possível gravar", e);
            return;
        }
        String servidor;
        if (c.activo) {
            try {
                ServidorMenuQR.ligar(c);
                servidor = "Servidor ligado em " + MenuQR.enderecoBase(c) + ".";
            } catch (Exception e) {
                erro("A configuração ficou gravada, mas o servidor não ligou", e);
                return;
            }
        } else {
            ServidorMenuQR.desligar();
            servidor = "Servidor desligado neste computador.";
        }
        if (c.avisar) {
            AvisoMenuQR.iniciar(idUsuario);
        } else {
            AvisoMenuQR.parar();
        }
        lbRodape.setText("Gravado. " + servidor);
        lbRodape.setForeground(ComponentesWeb.VERDE);
        util.ui.Mensagem.sucesso(this, "Configuração gravada.\n" + servidor);
    }

    private void imprimir(List<MenuQR.Mesa> l) {
        if (l.isEmpty()) {
            util.ui.Mensagem.aviso(this, "Seleccione pelo menos uma mesa.");
            return;
        }
        MenuQR.Config c = configDoEcra();
        if (c.endereco.isEmpty() && "127.0.0.1".equals(MenuQR.ipLocal())) {
            util.ui.Mensagem.aviso(this, "Este computador não está ligado a nenhuma rede: os telemóveis não iam conseguir abrir o menu.\n"
                    + "Ligue-o ao Wi-Fi/rede do restaurante ou escreva o endereço no separador \"Servidor\".");
            return;
        }
        try {
            File f = QRMesasPDF.gerar(l, c);
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(f);
            } else {
                util.ui.Mensagem.sucesso(this, "PDF gravado em:\n" + f.getAbsolutePath());
            }
        } catch (Exception e) {
            erro("Não foi possível gerar o PDF dos QR codes", e);
        }
    }

    private void renovar() {
        List<MenuQR.Mesa> l = seleccionadas();
        if (l.isEmpty()) {
            util.ui.Mensagem.aviso(this, "Seleccione a mesa (ou as mesas) a que quer dar um novo código.");
            return;
        }
        if (!util.ui.Mensagem.confirmar(this, "Dar um novo código a " + (l.size() == 1 ? l.get(0).designacao : l.size() + " mesas") + "?\n"
                + "O QR que está na mesa deixa de funcionar e é preciso imprimir um novo.")) {
            return;
        }
        try {
            for (MenuQR.Mesa m : l) {
                MenuQR.renovarToken(m.codigo);
            }
        } catch (Exception e) {
            erro("Não foi possível renovar o código", e);
        }
        carregarMesas();
    }

    private void abrirNoNavegador(MenuQR.Mesa m) {
        if (m == null) {
            util.ui.Mensagem.aviso(this, "Não há mesas (ou nenhuma está seleccionada).");
            return;
        }
        if (!ServidorMenuQR.aCorrer()) {
            util.ui.Mensagem.aviso(this, "O servidor não está ligado neste computador. Marque \"Ligar o servidor\" e grave primeiro.");
            return;
        }
        try {
            Desktop.getDesktop().browse(new URI(MenuQR.enderecoMesa(ServidorMenuQR.configActual(), m.token)));
        } catch (Exception e) {
            erro("Não foi possível abrir o navegador", e);
        }
    }

    private void erro(String titulo, Exception e) {
        e.printStackTrace();
        util.ui.Mensagem.erro(this, titulo + ".\n" + PedidosMenuQRVisao.causa(e));
    }

    // =====================================================================
    // MODELOS
    // =====================================================================
    private final class ModeloCategorias extends AbstractTableModel {

        private final String[] colunas = {"No menu", "Categoria", "Produtos"};

        public int getRowCount() {
            return categorias.size();
        }

        public int getColumnCount() {
            return 3;
        }

        @Override
        public String getColumnName(int c) {
            return colunas[c];
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return c == 0 ? Boolean.class : c == 2 ? Integer.class : String.class;
        }

        @Override
        public boolean isCellEditable(int r, int c) {
            return c == 0;
        }

        public Object getValueAt(int r, int c) {
            MenuQR.Categoria cat = categorias.get(r);
            return c == 0 ? cat.visivel : c == 1 ? cat.designacao : cat.produtos;
        }

        @Override
        public void setValueAt(Object v, int r, int c) {
            if (c == 0) {
                categorias.get(r).visivel = Boolean.TRUE.equals(v);
            }
        }
    }

    private final class ModeloMesas extends AbstractTableModel {

        public int getRowCount() {
            return mesas.size();
        }

        public int getColumnCount() {
            return 2;
        }

        @Override
        public String getColumnName(int c) {
            return c == 0 ? "Mesa" : "Endereço do QR";
        }

        public Object getValueAt(int r, int c) {
            MenuQR.Mesa m = mesas.get(r);
            return c == 0 ? m.designacao : base + "/m/" + m.token;
        }
    }
}
