package rh.web;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EventObject;
import java.util.List;
import java.util.TreeSet;
import java.util.function.BooleanSupplier;
import javax.swing.AbstractAction;
import javax.swing.ButtonGroup;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import util.ui.ComponentesWeb;
import util.ui.EstiloUI;
import util.ui.FormularioWeb;

/**
 * Folha de valores em Kz: funcionários nas linhas e itens nas colunas, que se
 * preenche como no Excel (escrever e Enter, apagar com Delete, colar). O que
 * mudou fica marcado e só vai para a base quando quem a usa manda gravar.
 */
final class FolhaValores extends JPanel {

    static final class Coluna {

        final int id;
        final String nome;
        /** +1 soma ao total da linha, -1 tira. */
        final int sinal;
        final Color cor;

        Coluna(int id, String nome, int sinal, Color cor) {
            this.id = id;
            this.nome = nome;
            this.sinal = sinal;
            this.cor = cor;
        }
    }

    static final class Linha {

        final DadosRH.Funcionario f;
        final double[] antes, agora;
        /** Porque não se pode mexer (null = pode). */
        String bloqueio;

        Linha(DadosRH.Funcionario f, int colunas) {
            this.f = f;
            antes = new double[colunas];
            agora = new double[colunas];
        }

        boolean mudou(int c) {
            return Math.abs(antes[c] - agora[c]) > 0.004;
        }
    }

    static final int VALOR = 0, PERCENTAGEM = 1, SOMAR = 2;
    private static final Color MUDOU = new Color(255, 243, 205), BLOQUEADA = new Color(238, 240, 245), PENDENTE = new Color(234, 138, 0);

    private final Runnable aoMudar;
    private final List<Coluna> colunas = new ArrayList<>();
    private final List<Linha> linhas = new ArrayList<>();
    private final List<Linha> visiveis = new ArrayList<>();
    private final JTextField pesquisa = new JTextField();
    private final JComboBox<String> departamento = new JComboBox<>();
    private final JLabel lbEstado = FormularioWeb.dica(" ");
    private final Modelo modelo = new Modelo();
    private final Nomes nomes = new Nomes();
    private boolean aCarregar;
    final JTable tabela = new JTable(modelo) {
        @Override
        public boolean getScrollableTracksViewportWidth() {
            return getParent() != null && getParent().getWidth() >= getColumnCount() * 92;
        }

        @Override
        public boolean editCellAt(int l, int c, EventObject e) {
            boolean abriu = super.editCellAt(l, c, e);
            if (abriu && getEditorComponent() instanceof JTextField) {
                JTextField t = (JTextField) getEditorComponent();
                if (e instanceof KeyEvent) {
                    t.setText(""); // escrever por cima substitui, como no Excel
                } else {
                    t.selectAll();
                }
            }
            return abriu;
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            int l = rowAtPoint(e.getPoint()), c = columnAtPoint(e.getPoint());
            if (l < 0 || c < 0 || c >= colunas.size()) {
                return null;
            }
            Linha x = visiveis.get(l);
            return x.bloqueio != null ? x.f.nome + ": " + x.bloqueio
                    : x.f.nome + " · " + colunas.get(c).nome + (x.mudou(c) ? " · antes " + UiRH.moeda(x.antes[c]) : "");
        }
    };
    private final JTable tNomes = new JTable(nomes);

    /** botoes: acções próprias de cada tela, ao lado de "Preencher vários". */
    FolhaValores(Runnable aoMudar, JButton... botoes) {
        super(new BorderLayout(0, 8));
        this.aoMudar = aoMudar;
        setOpaque(false);
        FormularioWeb.campoTexto(pesquisa);
        FormularioWeb.combo(departamento);
        pesquisa.getDocument().addDocumentListener(FaltasWeb.documento(this::filtrar));
        departamento.addActionListener(e -> {
            if (!aCarregar) {
                filtrar();
            }
        });
        JButton preencher = UiRH.botao("Preencher vários", ComponentesWeb.Variante.PRIMARIO, "O mesmo valor ou um aumento para os que estão à vista", this::preencher);
        List<Component> b = new ArrayList<>();
        b.add(preencher);
        b.addAll(java.util.Arrays.asList(botoes));
        preparar();
        JScrollPane rol = new JScrollPane(tabela);
        rol.setRowHeaderView(tNomes);
        rol.setCorner(JScrollPane.UPPER_LEFT_CORNER, tNomes.getTableHeader());
        rol.setBorder(javax.swing.BorderFactory.createLineBorder(ComponentesWeb.LINHA));
        rol.getViewport().setBackground(Color.WHITE);
        rol.getRowHeader().setBackground(Color.WHITE);
        rol.setPreferredSize(new Dimension(500, 400));
        add(FormularioWeb.pilha(8, FormularioWeb.grelha(190, 3, ComponentesWeb.campo("Pesquisar", pesquisa), ComponentesWeb.campo("Departamento", departamento),
                ComponentesWeb.campo(" ", UiRH.linha(b.toArray(new Component[0])))), lbEstado), BorderLayout.NORTH);
        add(rol, BorderLayout.CENTER);
    }

    private void preparar() {
        for (JTable t : new JTable[]{tabela, tNomes}) {
            t.setRowHeight(32);
            t.setFont(EstiloUI.FONTE);
            t.setGridColor(ComponentesWeb.LINHA);
            t.setShowGrid(true);
            t.setIntercellSpacing(new Dimension(1, 1));
            t.getTableHeader().setReorderingAllowed(false);
            t.getTableHeader().setDefaultRenderer(new Titulo());
            t.setBackground(Color.WHITE);
        }
        tNomes.getTableHeader().setResizingAllowed(false);
        tNomes.setRowSelectionAllowed(false);
        tNomes.setFocusable(false);
        tNomes.setPreferredScrollableViewportSize(new Dimension(200, 0));
        tNomes.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int l, int c) {
                super.getTableCellRendererComponent(t, v, false, false, l, c);
                Linha x = visiveis.get(l);
                setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 2));
                setForeground(x.bloqueio != null ? ComponentesWeb.TEXTO_SUAVE : ComponentesWeb.TEXTO);
                setToolTipText(x.f.rotulo() + (x.f.departamento.isEmpty() ? "" : " · " + x.f.departamento) + (x.bloqueio == null ? "" : " — " + x.bloqueio));
                return this;
            }
        });
        tabela.setCellSelectionEnabled(true);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_INTERVAL_SELECTION);
        tabela.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        tabela.setDefaultRenderer(Object.class, new Desenho());
        JTextField campo = new JTextField();
        campo.setHorizontalAlignment(JTextField.RIGHT);
        campo.setBorder(javax.swing.BorderFactory.createLineBorder(ComponentesWeb.AZUL_VIVO, 2));
        DefaultCellEditor editor = new DefaultCellEditor(campo) {
            @Override
            public Component getTableCellEditorComponent(JTable t, Object v, boolean s, int l, int c) {
                double d = visiveis.get(l).agora[c];
                super.getTableCellEditorComponent(t, d == 0 ? "" : UiRH.moeda(d), s, l, c);
                campo.setForeground(ComponentesWeb.TEXTO);
                return campo;
            }

            @Override
            public boolean stopCellEditing() {
                if (Double.isNaN(ler(campo.getText()))) {
                    campo.setForeground(ComponentesWeb.VERMELHO); // não é um número: fica à espera de correcção
                    return false;
                }
                return super.stopCellEditing();
            }
        };
        editor.setClickCountToStart(1);
        tabela.setDefaultEditor(Object.class, editor);
        accao("DELETE", "limpar", () -> {
            for (int l : tabela.getSelectedRows()) {
                for (int c : tabela.getSelectedColumns()) {
                    por(l, c, 0);
                }
            }
            actualizar();
        });
        accao("ctrl V", "colar", this::colar);
    }

    private void accao(String tecla, String nome, Runnable r) {
        tabela.getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(tecla), nome);
        tabela.getActionMap().put(nome, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                r.run();
            }
        });
    }

    /** Lê "15000", "15.000", "15.000,50" ou "15000.5"; vazio é zero; NaN se não for um valor. */
    static double ler(String s) {
        s = s.replaceAll("[\\s\\u00a0]", "").replaceAll("(?i)(kz|aoa)$", "");
        if (s.isEmpty()) {
            return 0;
        }
        if (s.indexOf(',') >= 0) {
            s = s.replace(".", "").replace(',', '.');
        } else if (s.matches("\\d{1,3}(\\.\\d{3})+")) {
            s = s.replace(".", "");
        }
        return s.matches("\\d{1,12}(\\.\\d*)?|\\.\\d+") ? arredondar(Double.parseDouble(s), 0.01) : Double.NaN;
    }

    private static double arredondar(double v, double a) {
        return BigDecimal.valueOf(v).divide(BigDecimal.valueOf(a), 0, java.math.RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(a)).doubleValue();
    }

    // ------------------------------------------------------------- dados
    void mostrar(List<Coluna> cs, List<Linha> ls) {
        cancelarEdicao();
        colunas.clear();
        colunas.addAll(cs);
        linhas.clear();
        linhas.addAll(ls);
        aCarregar = true;
        Object antes = departamento.getSelectedItem();
        TreeSet<String> deps = new TreeSet<>();
        for (Linha l : ls) {
            if (!l.f.departamento.isEmpty()) {
                deps.add(l.f.departamento);
            }
        }
        departamento.removeAllItems();
        departamento.addItem("Todos");
        for (String d : deps) {
            departamento.addItem(d);
        }
        if (antes != null && deps.contains(antes.toString())) {
            departamento.setSelectedItem(antes);
        }
        aCarregar = false;
        modelo.fireTableStructureChanged();
        for (int i = 0; i < tabela.getColumnCount(); i++) {
            tabela.getColumnModel().getColumn(i).setMinWidth(70);
            tabela.getColumnModel().getColumn(i).setPreferredWidth(i == colunas.size() ? 130 : 112);
        }
        filtrar();
    }

    List<Linha> linhas() {
        return linhas;
    }

    List<Coluna> colunas() {
        return colunas;
    }

    int pendentes() {
        int n = 0;
        for (Linha l : linhas) {
            for (int c = 0; c < colunas.size(); c++) {
                n += l.mudou(c) ? 1 : 0;
            }
        }
        return n;
    }

    void desfazer() {
        cancelarEdicao();
        for (Linha l : linhas) {
            System.arraycopy(l.antes, 0, l.agora, 0, l.antes.length);
        }
        actualizar();
    }

    /** Fecha a casa que estiver a ser escrita; false se o que lá está não for um valor. */
    boolean terminarEdicao() {
        return !tabela.isEditing() || tabela.getCellEditor().stopCellEditing();
    }

    private void cancelarEdicao() {
        if (tabela.isEditing()) {
            tabela.getCellEditor().cancelCellEditing();
        }
    }

    private void filtrar() {
        cancelarEdicao();
        String q = UiRH.normalizar(pesquisa.getText());
        String dep = departamento.getSelectedIndex() <= 0 ? null : (String) departamento.getSelectedItem();
        visiveis.clear();
        for (Linha l : linhas) {
            if ((q.isEmpty() || UiRH.normalizar(l.f.rotulo() + " " + l.f.funcao).contains(q)) && (dep == null || dep.equals(l.f.departamento))) {
                visiveis.add(l);
            }
        }
        modelo.fireTableDataChanged();
        nomes.fireTableDataChanged();
        actualizar();
    }

    void actualizar() {
        tabela.repaint();
        tNomes.repaint();
        tabela.getTableHeader().repaint();
        dizer(null, null);
        aoMudar.run();
    }

    /** Mensagem por cima da folha; null volta ao estado normal. */
    void dizer(String s, Color cor) {
        int n = pendentes();
        lbEstado.setText(s != null ? s : n > 0 ? n + (n == 1 ? " valor por gravar." : " valores por gravar.")
                : "Escreva os valores e carregue em Enter para passar à pessoa seguinte. Também pode colar do Excel.");
        lbEstado.setForeground(cor != null ? cor : n > 0 ? PENDENTE.darker() : ComponentesWeb.TEXTO_SUAVE);
    }

    private boolean por(int l, int c, double v) {
        if (l >= visiveis.size() || c >= colunas.size() || visiveis.get(l).bloqueio != null) {
            return false;
        }
        visiveis.get(l).agora[c] = v;
        return true;
    }

    private void colar() {
        String s;
        try {
            s = (String) Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
        } catch (Exception e) {
            return; // nada de texto para colar
        }
        colar(s);
    }

    void colar(String s) {
        int l0 = tabela.getSelectedRow(), c0 = tabela.getSelectedColumn(), falhas = 0;
        if (l0 < 0 || c0 < 0) {
            return;
        }
        String[] ls = s.replaceAll("\\r?\\n$", "").split("\\r?\\n", -1);
        for (int i = 0; i < ls.length; i++) {
            String[] cs = ls[i].split("\t", -1);
            for (int j = 0; j < cs.length; j++) {
                double v = ler(cs[j]);
                falhas += Double.isNaN(v) || !por(l0 + i, c0 + j, v) ? 1 : 0;
            }
        }
        actualizar();
        if (falhas > 0) {
            dizer(falhas + (falhas == 1 ? " casa não foi colada" : " casas não foram coladas") + ": não são valores, ou não cabem na folha.", ComponentesWeb.VERMELHO);
        }
    }

    // ------------------------------------------------------------- preencher vários
    private void preencher() {
        if (!terminarEdicao() || colunas.isEmpty()) {
            return;
        }
        JComboBox<String> qual = new JComboBox<>();
        for (Coluna c : colunas) {
            qual.addItem(c.nome);
        }
        if (tabela.getSelectedColumn() >= 0 && tabela.getSelectedColumn() < colunas.size()) {
            qual.setSelectedIndex(tabela.getSelectedColumn());
        }
        JToggleButton rbValor = new JToggleButton("Pôr este valor", true), rbPerc = new JToggleButton("Aumentar em %"), rbSomar = new JToggleButton("Somar valor");
        ButtonGroup g = new ButtonGroup();
        g.add(rbValor);
        g.add(rbPerc);
        g.add(rbSomar);
        JTextField valor = new JTextField();
        JComboBox<String> arred = new JComboBox<>(new String[]{"Não arredondar", "Ao Kz", "Às centenas", "Aos milhares"});
        FormularioWeb.combo(qual, arred);
        FormularioWeb.campoTexto(valor);
        JCheckBox so = new JCheckBox("Só a quem já tem valor nesta coluna");
        so.setOpaque(false);
        int marcadas = tabela.getSelectedRowCount();
        JPanel p = FormularioWeb.pilha(8, ComponentesWeb.campo("Coluna", qual), FormularioWeb.pilulas(rbValor, rbPerc, rbSomar),
                FormularioWeb.grelha(150, 2, ComponentesWeb.campo("Valor (Kz) ou percentagem", valor), ComponentesWeb.campo("Arredondar", arred)), so,
                FormularioWeb.dica(marcadas > 1 ? "Aplica-se às " + marcadas + " linhas seleccionadas."
                        : "Aplica-se aos " + visiveis.size() + " que estão à vista. Escolha um departamento para limitar."));
        p.setPreferredSize(new Dimension(430, 235));
        if (util.ui.Mensagem.showConfirmDialog(this, p, "Preencher vários", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        double v = ler(valor.getText().replace("%", ""));
        if (Double.isNaN(v) || valor.getText().trim().isEmpty()) {
            UiRH.aviso(this, "Escreva um valor. Ex.: 15000 ou 12,5");
            return;
        }
        aplicar(qual.getSelectedIndex(), rbValor.isSelected() ? VALOR : rbPerc.isSelected() ? PERCENTAGEM : SOMAR, v, so.isSelected(),
                new double[]{0.01, 1, 100, 1000}[arred.getSelectedIndex()], marcadas > 1);
    }

    /** Sobre o valor que está à vista: aumentar duas vezes acumula, e "Desfazer" volta ao gravado. */
    void aplicar(int c, int modo, double v, boolean soComValor, double arred, boolean soSeleccionadas) {
        int n = 0, presas = 0;
        for (int l = 0; l < visiveis.size(); l++) {
            Linha x = visiveis.get(l);
            if (soSeleccionadas && !tabela.isRowSelected(l) || soComValor && x.agora[c] == 0) {
                continue;
            }
            double novo = arredondar(modo == VALOR ? v : modo == PERCENTAGEM ? x.agora[c] * (1 + v / 100) : x.agora[c] + v, arred);
            if (por(l, c, novo)) {
                n++;
            } else {
                presas++;
            }
        }
        actualizar();
        if (presas > 0) {
            dizer("Preenchidos " + n + ". " + presas + (presas == 1 ? " não mudou" : " não mudaram") + ": " + "o recibo já está processado.", ComponentesWeb.VERMELHO);
        }
    }

    /** Antes de mudar de mês ou sair: grava, descarta ou fica. */
    boolean podeLargar(BooleanSupplier guardar) {
        if (!terminarEdicao()) {
            return false;
        }
        int n = pendentes();
        if (n == 0) {
            return true;
        }
        int r = util.ui.Mensagem.showConfirmDialog(this, "A folha tem " + n + (n == 1 ? " valor" : " valores") + " por gravar.\nQuer gravar?", "Recursos Humanos",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            try {
                return guardar.getAsBoolean();
            } catch (RuntimeException e) {
                UiRH.erro(this, e);
                return false;
            }
        }
        return r == JOptionPane.NO_OPTION;
    }

    JTable paraExcel() {
        String[] t = new String[colunas.size() + 4];
        t[0] = "Nº";
        t[1] = "Funcionário";
        t[2] = "Departamento";
        for (int i = 0; i < colunas.size(); i++) {
            t[i + 3] = colunas.get(i).nome;
        }
        t[t.length - 1] = "Total";
        javax.swing.table.DefaultTableModel m = UiRH.modelo(t);
        for (int l = 0; l < visiveis.size(); l++) {
            Object[] v = new Object[t.length];
            v[0] = visiveis.get(l).f.numero;
            v[1] = visiveis.get(l).f.nome;
            v[2] = visiveis.get(l).f.departamento;
            for (int c = 0; c <= colunas.size(); c++) {
                v[c + 3] = modelo.getValueAt(l, c);
            }
            m.addRow(v);
        }
        return new JTable(m);
    }

    // ------------------------------------------------------------- tabela
    private final class Modelo extends AbstractTableModel {

        @Override
        public int getRowCount() {
            return visiveis == null ? 0 : visiveis.size();
        }

        @Override
        public int getColumnCount() {
            return colunas == null || colunas.isEmpty() ? 0 : colunas.size() + 1;
        }

        @Override
        public String getColumnName(int c) {
            return c == colunas.size() ? "Total" : colunas.get(c).nome;
        }

        @Override
        public Object getValueAt(int l, int c) {
            Linha x = visiveis.get(l);
            double v = 0;
            if (c < colunas.size()) {
                v = x.agora[c];
            } else {
                for (int i = 0; i < colunas.size(); i++) {
                    v += colunas.get(i).sinal * x.agora[i];
                }
            }
            return BigDecimal.valueOf(v);
        }

        @Override
        public boolean isCellEditable(int l, int c) {
            return c < colunas.size() && visiveis.get(l).bloqueio == null;
        }

        @Override
        public void setValueAt(Object v, int l, int c) {
            double d = ler(String.valueOf(v));
            if (!Double.isNaN(d) && l < visiveis.size() && por(l, c, d)) {
                actualizar();
            }
        }
    }

    private final class Nomes extends AbstractTableModel {

        @Override
        public int getRowCount() {
            return visiveis == null ? 0 : visiveis.size();
        }

        @Override
        public int getColumnCount() {
            return 1;
        }

        @Override
        public String getColumnName(int c) {
            return "Funcionário";
        }

        @Override
        public Object getValueAt(int l, int c) {
            return visiveis.get(l).f.nome;
        }
    }

    /** Cabeçalho com o nome do item e, por baixo, o total dos que estão à vista. */
    private final class Titulo extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int l, int c) {
            boolean valores = t == tabela;
            double total = 0;
            if (valores) {
                for (int i = 0; i < visiveis.size(); i++) {
                    total += ((BigDecimal) modelo.getValueAt(i, c)).doubleValue();
                }
            }
            String nome = String.valueOf(v).replace("&", "&amp;").replace("<", "&lt;");
            super.getTableCellRendererComponent(t, "<html><center>" + nome + "<br><span style='font-size:8px'>"
                    + (valores ? UiRH.moeda(total) : visiveis.size() + (visiveis.size() == 1 ? " pessoa" : " pessoas")) + "</span></center></html>", false, false, l, c);
            setOpaque(true);
            setBackground(valores && c < colunas.size() ? colunas.get(c).cor : ComponentesWeb.AZUL);
            setForeground(Color.WHITE);
            setFont(EstiloUI.FONTE_NEGRITO.deriveFont(12f));
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(255, 255, 255, 90)));
            setPreferredSize(new Dimension(70, colunas.stream().anyMatch(k -> k.nome.length() > 14) ? 64 : 48));
            setToolTipText(String.valueOf(v));
            return this;
        }
    }

    private final class Desenho extends DefaultTableCellRenderer {

        private boolean marcada;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int l, int c) {
            double d = ((BigDecimal) v).doubleValue();
            super.getTableCellRendererComponent(t, d == 0 ? "" : UiRH.moeda(d), false, false, l, c);
            Linha x = visiveis.get(l);
            boolean total = c == colunas.size();
            marcada = !total && x.mudou(c);
            setHorizontalAlignment(SwingConstants.RIGHT);
            setFont(total || marcada ? EstiloUI.FONTE_NEGRITO.deriveFont(12.5f) : EstiloUI.FONTE.deriveFont(12.5f));
            setForeground(total && d < 0 ? ComponentesWeb.VERMELHO : x.bloqueio != null ? ComponentesWeb.TEXTO_SUAVE : ComponentesWeb.TEXTO);
            setBackground(marcada ? MUDOU : x.bloqueio != null ? BLOQUEADA : total ? EstiloUI.LINHA_IMPAR : Color.WHITE);
            setBorder(sel ? javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, ComponentesWeb.AZUL_VIVO) : javax.swing.BorderFactory.createEmptyBorder(2, 6, 2, 6));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (marcada) {
                g.setColor(PENDENTE);
                g.fillPolygon(new int[]{getWidth() - 8, getWidth(), getWidth()}, new int[]{0, 0, 8}, 3);
            }
        }
    }
}
