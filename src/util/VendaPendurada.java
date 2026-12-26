package util;

import com.toedter.calendar.JDateChooser;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.JTextComponent;

/**
 * Venda pendurada quando a sessão termina por inactividade (2026-12-24): a venda
 * que estava no ecrã fica guardada na base de dados e volta, tal como estava,
 * quando o mesmo utilizador entra e abre o mesmo ecrã de vendas.
 *
 * Diferente do botão "Pendurar" (tb_pedido, FacturasPendentesVisao), que só
 * guarda produto, quantidade e preço: aqui ficam também o cliente, o documento,
 * os descontos, os meses das mensalidades e os pedidos do ginásio.
 *
 * Serve também para a compra a fornecedores (CompraInformalVisao, ver {@link #nome}).
 *
 * Cada ecrã regista-se no fim do construtor. A Recolha, a Venda Expresso e as
 * mesas não precisam: gravam cada artigo na base de dados quando é lançado.
 */
public final class VendaPendurada {

    private static final List<VendaPendurada> ABERTAS = new ArrayList<>();
    /** Vendas que não foi possível gravar na base: ficam até a aplicação fechar. */
    private static final List<Object[]> EM_MEMORIA = new ArrayList<>(); // {utilizador, ecrã, data, dados}

    private final JFrame janela;
    private final int utilizador;
    private final JTable tabela;
    private final int colDesignacao;
    private final Map<String, JComponent> campos = new LinkedHashMap<>();
    /** O que se diz ao utilizador: "venda" ou "compra" (sempre no feminino). */
    private String nome = "venda";
    private JComboBox<?> tipoDocumento;
    private Runnable totais = () -> {
    };
    private Supplier<HashMap<String, Object>> lerExtra;
    private Consumer<Map<String, Object>> reporExtra;

    private VendaPendurada(JFrame janela, int utilizador, JTable tabela, int colDesignacao) {
        this.janela = janela;
        this.utilizador = utilizador;
        this.tabela = tabela;
        this.colDesignacao = colDesignacao;
    }

    /** @param colDesignacao coluna da designação: só contam as linhas que a têm */
    public static VendaPendurada de(JFrame janela, int utilizador, JTable tabela, int colDesignacao) {
        return new VendaPendurada(janela, utilizador, tabela, colDesignacao);
    }

    /** Como se chama nas mensagens, no singular e no feminino: "compra". */
    public VendaPendurada nome(String n) {
        nome = n;
        return this;
    }

    public VendaPendurada documento(JComboBox<?> combo) {
        tipoDocumento = combo;
        return campo("documento", combo);
    }

    /** Caixa de escolha, texto, data ou número que faz parte da venda. */
    public VendaPendurada campo(String nome, JComponent c) {
        campos.put(nome, c);
        return this;
    }

    /** O que o ecrã faz para recalcular os totais a partir da tabela. */
    public VendaPendurada totais(Runnable r) {
        totais = r;
        return this;
    }

    /** Dados fora da tabela; ler também os limpa, para não passarem para o utilizador seguinte. */
    public VendaPendurada extra(Supplier<HashMap<String, Object>> ler, Consumer<Map<String, Object>> repor) {
        lerExtra = ler;
        reporExtra = repor;
        return this;
    }

    public void registar() {
        ABERTAS.add(this);
        janela.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                SwingUtilities.invokeLater(VendaPendurada.this::retomar);
            }

            @Override
            public void windowClosed(WindowEvent e) {
                ABERTAS.remove(VendaPendurada.this);
            }
        });
    }

    // =====================================================================
    // GUARDAR (fim da sessão)
    // =====================================================================
    /** Os ecrãs de venda abertos agora: pedir antes de fechar as janelas. */
    static List<VendaPendurada> abertas() {
        List<VendaPendurada> l = new ArrayList<>();
        for (VendaPendurada v : ABERTAS) {
            if (v.janela.isDisplayable()) {
                l.add(v);
            }
        }
        return l;
    }

    /** O que está por gravar agora: "venda", "compra", os dois ou nada. */
    static Set<String> nomesPorGravar() {
        Set<String> nomes = new LinkedHashSet<>();
        for (VendaPendurada v : abertas()) {
            if (!v.linhas().isEmpty()) {
                nomes.add(v.nome);
            }
        }
        return nomes;
    }

    /**
     * Guarda as vendas que ficaram por gravar. Chamar só depois de todas as
     * janelas estarem fechadas: com a mensagem "Factura efectuada com sucesso"
     * no ecrã a factura já existe mas a tabela ainda não foi limpa.
     *
     * @return o que ficou pendurado: "venda", "compra", os dois ou nada
     */
    static Set<String> guardar(List<VendaPendurada> vendas) {
        Set<String> nomes = new LinkedHashSet<>();
        for (VendaPendurada v : vendas) {
            try {
                HashMap<String, Object> dados = v.ler();
                if (dados != null) {
                    gravar(v.utilizador, v.ecra(), new Date(), dados);
                    nomes.add(v.nome);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        return nomes;
    }

    private String ecra() {
        // o ecrã aberto só para um documento (ex.: proforma) não troca vendas com o normal
        boolean fixo = tipoDocumento != null && !tipoDocumento.isEnabled();
        return janela.getClass().getSimpleName() + (fixo ? ":" + tipoDocumento.getSelectedItem() : "");
    }

    private ArrayList<ArrayList<Object>> linhas() {
        ArrayList<ArrayList<Object>> l = new ArrayList<>();
        for (int i = 0; i < tabela.getModel().getRowCount(); i++) {
            if (vazio(tabela.getModel().getValueAt(i, colDesignacao))) {
                continue; // a linha em branco do fim, ou um código ainda por confirmar
            }
            ArrayList<Object> linha = new ArrayList<>();
            for (int c = 0; c < tabela.getModel().getColumnCount(); c++) {
                Object o = tabela.getModel().getValueAt(i, c);
                linha.add(o == null || o instanceof Number || o instanceof Boolean ? o : o.toString());
            }
            l.add(linha);
        }
        return l;
    }

    private static boolean vazio(Object o) {
        return o == null || o.toString().trim().isEmpty();
    }

    private HashMap<String, Object> ler() {
        HashMap<String, Object> extra = lerExtra == null ? new HashMap<>() : lerExtra.get();
        ArrayList<ArrayList<Object>> linhas = linhas();
        if (linhas.isEmpty()) {
            return null;
        }
        HashMap<String, Object> valores = new HashMap<>();
        for (Map.Entry<String, JComponent> e : campos.entrySet()) {
            JComponent c = e.getValue();
            Object v = null;
            if (c instanceof JComboBox) {
                Object s = ((JComboBox<?>) c).getSelectedItem();
                v = s == null ? null : s.toString();
            } else if (c instanceof JTextComponent) {
                v = ((JTextComponent) c).getText();
            } else if (c instanceof JSpinner) {
                v = ((JSpinner) c).getValue();
            } else if (c instanceof JDateChooser) {
                v = ((JDateChooser) c).getDate();
            } else if (c instanceof JCheckBox) {
                v = ((JCheckBox) c).isSelected();
            }
            valores.put(e.getKey(), v);
        }
        HashMap<String, Object> d = new HashMap<>();
        d.put("linhas", linhas);
        int n = tabela.getModel().getRowCount() - 1;
        if (vazio(tabela.getModel().getValueAt(n, colDesignacao))) {
            // a linha em branco onde se lança o artigo seguinte (no POS as colunas de valor levam 0)
            ArrayList<Object> branco = new ArrayList<>();
            for (int c = 0; c < tabela.getModel().getColumnCount(); c++) {
                Object o = tabela.getModel().getValueAt(n, c);
                branco.add(o instanceof Number ? (Object) 0d : "");
            }
            d.put("linhaEmBranco", branco);
        }
        d.put("campos", valores);
        d.put("extra", extra);
        return d;
    }

    // =====================================================================
    // RETOMAR (o utilizador voltou a abrir o ecrã)
    // =====================================================================
    private void retomar() {
        if (!janela.isShowing() || !linhas().isEmpty()) {
            return;
        }
        Object[] venda = null;
        try {
            venda = buscar(utilizador, ecra());
            if (venda == null) {
                return;
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> dados = (Map<String, Object>) venda[1];
            repor(dados);
        } catch (Exception ex) {
            ex.printStackTrace();
            if (venda != null) {
                devolver(venda);
                util.ui.Mensagem.aviso(janela, "Tem uma " + nome + " pendurada, mas não foi possível abri-la agora.\n"
                        + "Continua guardada: feche este ecrã e volte a abri-lo.");
            }
            return;
        }
        Date quando = (Date) venda[0];
        int n = linhas().size();
        boolean hoje = new SimpleDateFormat("yyyyMMdd").format(quando).equals(new SimpleDateFormat("yyyyMMdd").format(new Date()));
        util.ui.Mensagem.showMessageDialog(janela, "A " + nome + " que ficou pendurada "
                + (hoje ? "às " + new SimpleDateFormat("HH:mm").format(quando)
                        : "em " + new SimpleDateFormat("dd/MM/yyyy 'às' HH:mm").format(quando))
                + " está de volta, com " + n + (n == 1 ? " artigo" : " artigos") + ".\nPode continuar."
                + (hoje ? "" : "\nConfirme os preços: a " + nome + " não é de hoje."),
                Character.toUpperCase(nome.charAt(0)) + nome.substring(1) + " pendurada", javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    private void devolver(Object[] venda) {
        try {
            ((DefaultTableModel) tabela.getModel()).setRowCount(0);
            @SuppressWarnings("unchecked")
            HashMap<String, Object> dados = (HashMap<String, Object>) venda[1];
            gravar(utilizador, ecra(), (Date) venda[0], dados);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private void repor(Map<String, Object> dados) {
        Map<String, Object> valores = (Map<String, Object>) dados.get("campos");
        // 1.º as escolhas: mudar de documento ou de cliente mexe nos outros campos
        for (Map.Entry<String, JComponent> e : campos.entrySet()) {
            if (e.getValue() instanceof JComboBox) {
                escolher((JComboBox<?>) e.getValue(), valores.get(e.getKey()));
            }
        }
        for (Map.Entry<String, JComponent> e : campos.entrySet()) {
            Object v = valores.get(e.getKey());
            if (e.getValue() instanceof JTextComponent) {
                ((JTextComponent) e.getValue()).setText(v == null ? "" : v.toString());
            } else if (e.getValue() instanceof JDateChooser && v != null) {
                ((JDateChooser) e.getValue()).setDate((Date) v);
            } else if (e.getValue() instanceof JCheckBox && v != null) {
                ((JCheckBox) e.getValue()).setSelected((Boolean) v);
            }
        }
        DefaultTableModel m = (DefaultTableModel) tabela.getModel();
        m.setRowCount(0);
        for (List<Object> linha : (List<ArrayList<Object>>) dados.get("linhas")) {
            m.addRow(new Vector<>(linha));
        }
        if (dados.get("linhaEmBranco") != null) {
            m.addRow(new Vector<>((List<Object>) dados.get("linhaEmBranco")));
        }
        if (reporExtra != null) {
            reporExtra.accept((Map<String, Object>) dados.get("extra"));
        }
        totais.run();
        // 2.º o desconto global: desconta-se ao total já calculado
        for (Map.Entry<String, JComponent> e : campos.entrySet()) {
            Object v = valores.get(e.getKey());
            if (e.getValue() instanceof JSpinner && e.getValue().isVisible() && v != null && !v.equals(((JSpinner) e.getValue()).getValue())) {
                ((JSpinner) e.getValue()).setValue(v);
            }
        }
    }

    /** Só mexe na escolha se for diferente e existir na lista. */
    private static void escolher(JComboBox<?> c, Object texto) {
        if (texto == null || c.getSelectedItem() != null && texto.equals(c.getSelectedItem().toString())) {
            return;
        }
        for (int i = 0; i < c.getItemCount(); i++) {
            Object o = c.getItemAt(i);
            if (o != null && texto.equals(o.toString())) {
                c.setSelectedIndex(i);
                return;
            }
        }
    }

    // =====================================================================
    // BASE DE DADOS
    // =====================================================================
    private static void garantir(Connection cn) throws SQLException {
        try (Statement st = cn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS venda_pendurada ("
                    + "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY, "
                    + "fk_usuario INT NOT NULL, "
                    + "ecra VARCHAR(100) NOT NULL, "
                    + "data_hora DATETIME NOT NULL, "
                    + "dados MEDIUMBLOB NOT NULL, "
                    + "KEY idx_venda_pendurada (fk_usuario, ecra)) DEFAULT CHARSET=utf8");
        }
    }

    private static void gravar(int utilizador, String ecra, Date quando, HashMap<String, Object> dados) {
        try (Connection cn = BDConexao.novaLigacao()) {
            garantir(cn);
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            try (ObjectOutputStream o = new ObjectOutputStream(b)) {
                o.writeObject(dados);
            }
            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT INTO venda_pendurada (fk_usuario, ecra, data_hora, dados) VALUES (?, ?, ?, ?)")) {
                ps.setInt(1, utilizador);
                ps.setString(2, ecra);
                ps.setTimestamp(3, new Timestamp(quando.getTime()));
                ps.setBytes(4, b.toByteArray());
                ps.executeUpdate();
            }
        } catch (Exception ex) {
            ex.printStackTrace(); // sem ligação: fica em memória neste computador
            EM_MEMORIA.add(new Object[]{utilizador, ecra, quando, dados});
        }
    }

    /** A venda mais antiga deste utilizador neste ecrã, já retirada da base: {data, dados}; null se não há. */
    private static Object[] buscar(int utilizador, String ecra) throws Exception {
        for (Object[] v : EM_MEMORIA) {
            if (v[0].equals(utilizador) && v[1].equals(ecra)) {
                EM_MEMORIA.remove(v);
                return new Object[]{v[2], v[3]};
            }
        }
        try (Connection cn = BDConexao.novaLigacao()) {
            garantir(cn);
            int id;
            Date quando;
            Object dados;
            try (PreparedStatement ps = cn.prepareStatement("SELECT id, data_hora, dados FROM venda_pendurada"
                    + " WHERE fk_usuario = ? AND ecra = ? ORDER BY id LIMIT 1")) {
                ps.setInt(1, utilizador);
                ps.setString(2, ecra);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    id = rs.getInt(1);
                    quando = new Date(rs.getTimestamp(2).getTime());
                    try (ObjectInputStream o = new ObjectInputStream(new ByteArrayInputStream(rs.getBytes(3)))) {
                        dados = o.readObject();
                    }
                }
            }
            // só um computador a pode retomar
            try (PreparedStatement ps = cn.prepareStatement("DELETE FROM venda_pendurada WHERE id = ?")) {
                ps.setInt(1, id);
                return ps.executeUpdate() == 1 ? new Object[]{quando, dados} : null;
            }
        }
    }
}
