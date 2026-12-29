package rh.web;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import util.ui.ComponentesWeb;
import util.ui.EstiloUI;
import util.ui.FormularioWeb;

/**
 * Folha do mês: funcionários nas linhas e dias nas colunas. Um clique marca a
 * falta, outro justifica e outro limpa; arrastar marca vários dias ou várias
 * pessoas. Nada vai para a base antes de "Gravar folha".
 */
final class FolhaFaltas extends JPanel {

    /** O que uma casa mostra: o que está na base (original) e o que se escolheu. */
    private static final class Casa {

        DadosRH.Falta original;
        int registos;
        DadosRH.TipoFalta tipo;
        double horas;

        boolean mudou() {
            return original == null ? tipo != null
                    : tipo == null || tipo.id != original.idTipo || tipo.justificada != original.justificada || horas != original.horas;
        }
    }

    private static final Color FUNDO_INJ = new Color(254, 215, 215), FUNDO_JUST = new Color(209, 243, 222), FUNDO_FERIAS = new Color(214, 232, 253),
            FUNDO_FIM = new Color(234, 237, 243), FUNDO_FERIADO = new Color(236, 226, 252), FUNDO_FORA = new Color(218, 222, 230),
            COR_PENDENTE = new Color(234, 138, 0);

    private final Runnable aoGravar;
    private List<DadosRH.Funcionario> funcionarios = new ArrayList<>();
    private final List<DadosRH.Funcionario> visiveis = new ArrayList<>();
    private final List<LocalDate> dias = new ArrayList<>();
    private final Map<LocalDate, String> feriados = new HashMap<>();
    private final Map<String, Casa> casas = new HashMap<>();
    private final Set<String> ferias = new HashSet<>();
    private Map<Integer, List<LocalDate[]>> recibos = new HashMap<>();
    private final Map<Integer, DadosRH.TipoFalta> tipos = new HashMap<>();
    private final List<DadosRH.TipoFalta> activos = new ArrayList<>();
    private DadosRH.TipoFalta injustificada;
    private LocalDate de, ate;

    private final JTextField pesquisa = new JTextField();
    private final JComboBox<String> departamento = new JComboBox<>();
    private final JComboBox<DadosRH.TipoFalta> justificarComo = new JComboBox<>();
    private final JLabel lbEstado = FormularioWeb.dica(" ");
    private final Modelo modelo = new Modelo();
    private final Nomes nomes = new Nomes();
    private final JTable grelha = new JTable(modelo) {
        @Override
        public boolean getScrollableTracksViewportWidth() {
            // enche a largura; quando não cabe, rola e os nomes ficam parados
            return getParent() != null && getParent().getWidth() >= getColumnCount() * 27;
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            int l = rowAtPoint(e.getPoint()), c = columnAtPoint(e.getPoint());
            return l < 0 || c < 0 ? null : descricao(visiveis.get(l), dias.get(c));
        }
    };
    private final JTable tNomes = new JTable(nomes);
    final JButton gravar, desfazer;

    FolhaFaltas(Runnable aoGravar) {
        super(new BorderLayout(0, 8));
        this.aoGravar = aoGravar;
        setOpaque(false);
        FormularioWeb.campoTexto(pesquisa);
        FormularioWeb.combo(departamento, justificarComo);
        gravar = UiRH.botao("Gravar folha", ComponentesWeb.Variante.SUCESSO, "Grava as marcações novas, alteradas e limpas", this::gravar);
        desfazer = UiRH.botao("Desfazer", ComponentesWeb.Variante.SECUNDARIO, "Volta ao que está gravado", this::recarregar);
        JButton outro = UiRH.botao("Outro tipo ou horas", ComponentesWeb.Variante.SECUNDARIO,
                "Escolhe o tipo para as casas seleccionadas (ou botão direito do rato)", null);
        outro.addActionListener(e -> menu(outro, 0, outro.getHeight()));

        pesquisa.getDocument().addDocumentListener(FaltasWeb.documento(this::filtrar));
        departamento.addActionListener(e -> filtrar());

        prepararTabelas();
        JScrollPane rol = new JScrollPane(grelha);
        rol.setRowHeaderView(tNomes);
        rol.setCorner(JScrollPane.UPPER_LEFT_CORNER, tNomes.getTableHeader());
        rol.setBorder(javax.swing.BorderFactory.createLineBorder(ComponentesWeb.LINHA));
        rol.getViewport().setBackground(Color.WHITE);
        rol.getRowHeader().setBackground(Color.WHITE);
        rol.setPreferredSize(new Dimension(500, 400));

        JPanel legenda = UiRH.linha(chave("Injustificada", FUNDO_INJ), chave("Justificada", FUNDO_JUST), chave("Férias", FUNDO_FERIAS),
                chave("Fim de semana", FUNDO_FIM), chave("Feriado", FUNDO_FERIADO), chave("Por gravar", COR_PENDENTE));
        add(FormularioWeb.pilha(8,
                FormularioWeb.grelha(170, 4, ComponentesWeb.campo("Pesquisar", pesquisa), ComponentesWeb.campo("Departamento", departamento),
                        ComponentesWeb.campo("O segundo clique justifica como", justificarComo), ComponentesWeb.campo(" ", UiRH.linha(outro))),
                legenda, lbEstado), BorderLayout.NORTH);
        add(rol, BorderLayout.CENTER);
        rol.addComponentListener(new java.awt.event.ComponentAdapter() {
            private int antes = -1;

            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                if (rol.getWidth() != antes) {
                    antes = rol.getWidth();
                    SwingUtilities.invokeLater(FolhaFaltas.this::irParaHoje);
                }
            }
        });
    }

    private static JLabel chave(String texto, Color cor) {
        JLabel l = FormularioWeb.dica(texto);
        l.setIcon(new ComponentesWeb.IconeCor(cor, 12));
        return l;
    }

    private void prepararTabelas() {
        for (JTable t : new JTable[]{grelha, tNomes}) {
            t.setRowHeight(32);
            t.setFont(EstiloUI.FONTE);
            t.setGridColor(ComponentesWeb.LINHA);
            t.setShowGrid(true);
            t.setIntercellSpacing(new Dimension(1, 1));
            t.getTableHeader().setReorderingAllowed(false);
            t.getTableHeader().setResizingAllowed(false);
            t.getTableHeader().setDefaultRenderer(new Titulo());
            t.setBackground(Color.WHITE);
        }
        grelha.setCellSelectionEnabled(true);
        grelha.setSelectionMode(ListSelectionModel.SINGLE_INTERVAL_SELECTION);
        grelha.setDefaultRenderer(Object.class, new Desenho());
        grelha.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        int[] larguras = {190, 62, 62};
        for (int i = 0; i < larguras.length; i++) {
            tNomes.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
        tNomes.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tNomes.setRowSelectionAllowed(false);
        tNomes.setFocusable(false);
        tNomes.setPreferredScrollableViewportSize(new Dimension(314, 0));
        tNomes.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int l, int c) {
                super.getTableCellRendererComponent(t, v, false, false, l, c);
                boolean feito = !recibosDoMes(visiveis.get(l).id).isEmpty();
                setHorizontalAlignment(c == 0 ? SwingConstants.LEFT : SwingConstants.CENTER);
                setBorder(javax.swing.BorderFactory.createEmptyBorder(0, c == 0 ? 8 : 2, 0, 2));
                setForeground(c == 1 ? ComponentesWeb.VERMELHO : c == 2 ? ComponentesWeb.VERDE.darker() : feito ? ComponentesWeb.TEXTO_SUAVE : ComponentesWeb.TEXTO);
                setToolTipText(c == 0 ? visiveis.get(l).rotulo() + (feito ? " — recibo já processado" : "") : null);
                return this;
            }
        });
        MouseAdapter rato = new MouseAdapter() {
            private Point inicio;

            @Override
            public void mousePressed(MouseEvent e) {
                inicio = casa(e);
                if (SwingUtilities.isRightMouseButton(e) && inicio != null && !grelha.isCellSelected(inicio.y, inicio.x)) {
                    grelha.changeSelection(inicio.y, inicio.x, false, false);
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                Point fim = casa(e);
                if (inicio == null || fim == null) {
                    return;
                }
                if (SwingUtilities.isRightMouseButton(e) || !fim.equals(inicio)) {
                    menu(grelha, e.getX(), e.getY());
                } else if (SwingUtilities.isLeftMouseButton(e) && !e.isShiftDown() && !e.isControlDown()) {
                    clique(visiveis.get(fim.y), dias.get(fim.x));
                }
            }

            private Point casa(MouseEvent e) {
                int l = grelha.rowAtPoint(e.getPoint()), c = grelha.columnAtPoint(e.getPoint());
                return l < 0 || c < 0 ? null : new Point(c, l);
            }
        };
        grelha.addMouseListener(rato);
        // com o teclado: espaço faz o mesmo que o clique
        grelha.getInputMap().put(javax.swing.KeyStroke.getKeyStroke("SPACE"), "marcar");
        grelha.getActionMap().put("marcar", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                int l = grelha.getSelectionModel().getLeadSelectionIndex(), c = grelha.getColumnModel().getSelectionModel().getLeadSelectionIndex();
                if (l >= 0 && l < visiveis.size() && c >= 0 && c < dias.size()) {
                    clique(visiveis.get(l), dias.get(c));
                }
            }
        });
    }

    // ------------------------------------------------------------- dados
    void mostrar(LocalDate de, LocalDate ate) {
        this.de = de;
        this.ate = ate;
        recarregar();
        SwingUtilities.invokeLater(this::irParaHoje);
    }

    /** Quando os dias não cabem todos, o de hoje fica à vista (sem mexer na rolagem da página). */
    private void irParaHoje() {
        int c = dias.indexOf(LocalDate.now());
        javax.swing.JViewport v = (javax.swing.JViewport) grelha.getParent();
        int x = c < 0 ? 0 : grelha.getCellRect(0, c, true).x + 60 - v.getWidth();
        v.setViewPosition(new Point(Math.max(0, Math.min(x, grelha.getWidth() - v.getWidth())), v.getViewPosition().y));
    }

    void recarregar() {
        if (de == null) {
            return;
        }
        List<DadosRH.Funcionario> fs;
        List<DadosRH.Falta> faltas;
        List<DadosRH.TipoFalta> todos;
        Set<String> gozo = new HashSet<>();
        Map<LocalDate, String> fer = new HashMap<>();
        Map<Integer, List<LocalDate[]>> rec;
        try (Connection cn = DadosRH.ligacao()) {
            fs = DadosRH.funcionarios(cn, true);
            faltas = DadosRH.faltas(cn, de, ate, null);
            todos = DadosRH.tiposFalta(cn, false);
            rec = DadosRH.periodosComRecibo(cn, de, ate);
            for (int a = de.getYear(); a <= ate.getYear(); a++) {
                fer.putAll(DadosRH.feriados(cn, a));
            }
            // as férias do ano anterior podem gozar-se neste
            for (int a = de.getYear() - 1; a <= ate.getYear() + 1; a++) {
                for (DadosRH.Ferias x : DadosRH.ferias(cn, a, null)) {
                    if (DadosRH.APROVADO.equals(x.estado) && x.inicio != null && x.fim != null) {
                        for (LocalDate d = x.inicio.isBefore(de) ? de : x.inicio; !d.isAfter(x.fim) && !d.isAfter(ate); d = d.plusDays(1)) {
                            gozo.add(x.idFuncionario + "|" + d);
                        }
                    }
                }
            }
        } catch (Exception e) {
            throw UiRH.falha(e);
        }
        funcionarios = fs;
        recibos = rec;
        feriados.clear();
        feriados.putAll(fer);
        ferias.clear();
        ferias.addAll(gozo);
        tipos.clear();
        activos.clear();
        injustificada = null;
        Object antes = justificarComo.getSelectedItem();
        justificarComo.removeAllItems();
        for (DadosRH.TipoFalta t : todos) {
            tipos.put(t.id, t);
            if (!t.activo) {
                continue;
            }
            activos.add(t);
            if (t.justificada) {
                justificarComo.addItem(t);
                if (antes == null ? "DO".equals(t.codigo) : t.id == ((DadosRH.TipoFalta) antes).id) {
                    justificarComo.setSelectedItem(t);
                }
            } else if (injustificada == null || "FI".equals(t.codigo)) {
                injustificada = t;
            }
        }
        casas.clear();
        for (DadosRH.Falta f : faltas) {
            Casa c = casas.computeIfAbsent(f.idFuncionario + "|" + f.data, k -> new Casa());
            c.registos++;
            if (c.registos > 1) {
                c.original.horas += f.horas; // só para mostrar: estas casas não se alteram aqui
                c.original.justificada &= f.justificada;
            } else {
                c.original = f;
            }
            c.horas = c.original.horas;
            c.tipo = tipoDe(c.original);
        }
        dias.clear();
        for (LocalDate d = de; !d.isAfter(ate); d = d.plusDays(1)) {
            dias.add(d);
        }
        Object dep = departamento.getSelectedItem();
        TreeSet<String> deps = new TreeSet<>();
        for (DadosRH.Funcionario f : fs) {
            if (!f.departamento.isEmpty()) {
                deps.add(f.departamento);
            }
        }
        departamento.removeAllItems();
        departamento.addItem("Todos");
        for (String d : deps) {
            departamento.addItem(d);
        }
        if (dep != null) {
            departamento.setSelectedItem(dep);
        }
        modelo.fireTableStructureChanged();
        for (int i = 0; i < grelha.getColumnCount(); i++) {
            grelha.getColumnModel().getColumn(i).setMinWidth(27);
            grelha.getColumnModel().getColumn(i).setPreferredWidth(30);
        }
        filtrar();
    }

    private DadosRH.TipoFalta tipoDe(DadosRH.Falta f) {
        DadosRH.TipoFalta t = tipos.get(f.idTipo);
        if (t != null && t.justificada == f.justificada) {
            return t;
        }
        // registos antigos, sem tipo (ou cujo tipo mudou entretanto): vale o que está na falta
        t = new DadosRH.TipoFalta();
        t.id = f.idTipo;
        t.justificada = f.justificada;
        t.codigo = f.justificada ? "J" : "FI";
        t.designacao = f.justificada ? "Justificada" : "Injustificada";
        return t;
    }

    private void filtrar() {
        String q = UiRH.normalizar(pesquisa.getText());
        String dep = departamento.getSelectedIndex() <= 0 ? null : (String) departamento.getSelectedItem();
        visiveis.clear();
        for (DadosRH.Funcionario f : funcionarios) {
            if ((q.isEmpty() || UiRH.normalizar(f.rotulo()).contains(q)) && (dep == null || dep.equals(f.departamento))) {
                visiveis.add(f);
            }
        }
        modelo.fireTableDataChanged();
        nomes.fireTableDataChanged();
        estado(null);
    }

    private List<LocalDate[]> recibosDoMes(int idF) {
        return recibos.getOrDefault(idF, new ArrayList<>());
    }

    // ------------------------------------------------------------- marcar
    /** Porque não se pode mexer nesta casa, ou null. */
    private String impedimento(DadosRH.Funcionario f, LocalDate d) {
        Casa c = casas.get(f.id + "|" + d);
        if (c != null && c.registos > 1) {
            return f.nome + " tem " + c.registos + " registos em " + UiRH.data(d) + ": altere-os no separador \"Registar e listar\".";
        }
        if (c != null && c.original != null) {
            return null; // o que já existe pode sempre corrigir-se
        }
        return ferias.contains(f.id + "|" + d) ? f.nome + " está de férias em " + UiRH.data(d) + "."
                : f.admissao != null && d.isBefore(f.admissao) ? f.nome + " só foi admitido(a) em " + UiRH.data(f.admissao) + "." : null;
    }

    void clique(DadosRH.Funcionario f, LocalDate d) {
        String erro = impedimento(f, d);
        if (erro != null) {
            estado(erro);
            return;
        }
        Casa c = casas.computeIfAbsent(f.id + "|" + d, k -> new Casa());
        DadosRH.TipoFalta just = (DadosRH.TipoFalta) justificarComo.getSelectedItem();
        boolean futuro = d.isAfter(LocalDate.now());
        if (c.tipo == null) {
            // um dia que ainda não chegou só pode ter uma falta já autorizada
            c.tipo = futuro && just != null ? just : injustificada != null ? injustificada : just;
            c.horas = UiRH.DIA_HORAS;
        } else {
            c.tipo = c.tipo.justificada ? null : just;
        }
        actualizar();
    }

    /** O tipo (null limpa) nas casas seleccionadas; horas null mantém o que lá está ou dia inteiro. */
    void aplicar(DadosRH.TipoFalta tipo, Double horas) {
        int[] ls = grelha.getSelectedRows(), cs = grelha.getSelectedColumns();
        boolean algumUtil = false;
        for (int c : cs) {
            algumUtil |= util(dias.get(c));
        }
        String erro = null;
        int saltadas = 0;
        for (int l : ls) {
            for (int k : cs) {
                LocalDate d = dias.get(k);
                String chave = visiveis.get(l).id + "|" + d;
                Casa c = casas.get(chave);
                boolean cheia = c != null && c.tipo != null;
                if (tipo == null && !cheia || !cheia && algumUtil && !util(d)) {
                    continue; // ao arrastar por uma semana, sábado, domingo e feriados ficam de fora
                }
                String i = impedimento(visiveis.get(l), d);
                if (i != null) {
                    erro = i;
                    saltadas++;
                    continue;
                }
                if (c == null) {
                    casas.put(chave, c = new Casa());
                }
                c.tipo = tipo;
                c.horas = horas != null ? horas : cheia ? c.horas : UiRH.DIA_HORAS;
            }
        }
        actualizar();
        if (erro != null) {
            estado(saltadas == 1 ? erro : saltadas + " casas não foram alteradas. " + erro);
        }
    }

    private boolean util(LocalDate d) {
        return !CalendarioRH.fimDeSemana(d) && !feriados.containsKey(d);
    }

    private void menu(Component onde, int x, int y) {
        if (grelha.getSelectedRowCount() == 0 || grelha.getSelectedColumnCount() == 0) {
            estado("Seleccione primeiro uma ou mais casas na folha.");
            return;
        }
        JPopupMenu m = new JPopupMenu();
        for (DadosRH.TipoFalta t : activos) {
            JMenuItem i = new JMenuItem(t.toString(), new ComponentesWeb.IconeCor(t.justificada ? ComponentesWeb.VERDE : ComponentesWeb.VERMELHO, 10));
            i.addActionListener(e -> aplicar(t, null));
            m.add(i);
        }
        m.addSeparator();
        JMenuItem horas = new JMenuItem("Só algumas horas...");
        horas.addActionListener(e -> pedirHoras());
        m.add(horas);
        JMenuItem limpar = new JMenuItem("Limpar");
        limpar.addActionListener(e -> aplicar(null, null));
        m.add(limpar);
        m.show(onde, x, y);
    }

    private void pedirHoras() {
        JSpinner h = new JSpinner(new SpinnerNumberModel(1.0, 0.5, UiRH.DIA_HORAS, 0.5));
        FormularioWeb.spinner(h);
        JComboBox<DadosRH.TipoFalta> t = new JComboBox<>(activos.toArray(new DadosRH.TipoFalta[0]));
        FormularioWeb.combo(t);
        for (DadosRH.TipoFalta x : activos) {
            if ("AT".equals(x.codigo)) {
                t.setSelectedItem(x);
            }
        }
        JPanel p = FormularioWeb.pilha(8, ComponentesWeb.campo("Horas de falta", h), ComponentesWeb.campo("Tipo", t));
        p.setPreferredSize(new Dimension(380, 130));
        if (util.ui.Mensagem.showConfirmDialog(this, p, "Só algumas horas", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION
                && t.getSelectedItem() != null) {
            aplicar((DadosRH.TipoFalta) t.getSelectedItem(), ((Number) h.getValue()).doubleValue());
        }
    }

    private void actualizar() {
        grelha.repaint();
        tNomes.repaint();
        estado(null);
    }

    int pendentes() {
        int n = 0;
        for (Casa c : casas.values()) {
            n += c.mudou() ? 1 : 0;
        }
        return n;
    }

    private void estado(String aviso) {
        int n = pendentes();
        gravar.setEnabled(n > 0);
        desfazer.setEnabled(n > 0);
        lbEstado.setText(aviso != null ? aviso : n > 0 ? n + (n == 1 ? " alteração por gravar." : " alterações por gravar.")
                : "1.º clique: falta · 2.º: justificada · 3.º: limpa. Arraste para marcar vários dias ou pessoas.");
        lbEstado.setForeground(aviso != null ? ComponentesWeb.VERMELHO : n > 0 ? COR_PENDENTE.darker() : ComponentesWeb.TEXTO_SUAVE);
    }

    // ------------------------------------------------------------- gravar
    void gravar() {
        guardar();
    }

    /** Devolve false se o utilizador desistiu. */
    private boolean guardar() {
        List<DadosRH.Falta> novas = new ArrayList<>(), alteradas = new ArrayList<>();
        List<Integer> apagadas = new ArrayList<>();
        Map<DadosRH.Falta, DadosRH.TipoFalta> tipo = new HashMap<>();
        Set<String> comRecibo = new TreeSet<>();
        for (Map.Entry<String, Casa> x : casas.entrySet()) {
            Casa c = x.getValue();
            if (!c.mudou()) {
                continue;
            }
            int idF = Integer.parseInt(x.getKey().substring(0, x.getKey().indexOf('|')));
            LocalDate dia = LocalDate.parse(x.getKey().substring(x.getKey().indexOf('|') + 1));
            if (DadosRH.temRecibo(recibos, idF, dia)) {
                comRecibo.add(nome(idF));
            }
            if (c.tipo == null) {
                apagadas.add(c.original.id);
                continue;
            }
            DadosRH.Falta f = new DadosRH.Falta();
            f.id = c.original == null ? 0 : c.original.id;
            f.idFuncionario = idF;
            f.data = dia;
            f.horas = c.horas;
            f.idTipo = c.tipo.id;
            f.justificada = c.tipo.justificada;
            f.tipo = c.tipo.designacao;
            // a nota que já existia só se mantém se a falta continuar com o mesmo tipo
            f.descricao = c.original == null ? "" : c.original.descricao;
            f.justificacao = c.original != null && c.original.idTipo == f.idTipo ? c.original.justificacao : "";
            (f.id == 0 ? novas : alteradas).add(f);
        }
        if (novas.isEmpty() && alteradas.isEmpty() && apagadas.isEmpty()) {
            return true;
        }
        String aviso = (apagadas.isEmpty() ? "" : apagadas.size() + (apagadas.size() == 1 ? " falta já gravada vai ser apagada. " : " faltas já gravadas vão ser apagadas. "))
                + (comRecibo.isEmpty() ? "" : FaltasWeb.avisoRecibo(comRecibo));
        if (!aviso.isEmpty() && !ComponentesWeb.confirmarOperacao(this, "Gravar folha de faltas", aviso.trim())) {
            return false;
        }
        int saltadas;
        try (Connection cn = DadosRH.ligacao()) {
            saltadas = DadosRH.gravarFolha(cn, novas, alteradas, apagadas);
        } catch (Exception e) {
            throw UiRH.falha(e);
        }
        recarregar();
        aoGravar.run();
        estado(saltadas > 0 ? saltadas + (saltadas == 1 ? " marcação não ficou gravada" : " marcações não ficaram gravadas") + ": entretanto já tinha sido registada falta nesse dia." : null);
        if (saltadas == 0) {
            int n = novas.size() + alteradas.size() + apagadas.size();
            lbEstado.setText("Folha gravada (" + n + (n == 1 ? " alteração)." : " alterações)."));
            lbEstado.setForeground(ComponentesWeb.VERDE.darker());
        }
        return true;
    }

    /** Antes de mudar de mês ou sair: grava, descarta ou fica. */
    boolean podeLargar() {
        int n = pendentes();
        if (n == 0) {
            return true;
        }
        int r = util.ui.Mensagem.showConfirmDialog(this, "A folha tem " + n + (n == 1 ? " alteração" : " alterações") + " por gravar.\nQuer gravar?",
                "Folha de faltas", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            try {
                return guardar();
            } catch (RuntimeException e) {
                UiRH.erro(this, e);
                return false;
            }
        }
        return r == JOptionPane.NO_OPTION;
    }

    private String nome(int idF) {
        for (DadosRH.Funcionario f : funcionarios) {
            if (f.id == idF) {
                return f.nome;
            }
        }
        return "";
    }

    private String descricao(DadosRH.Funcionario f, LocalDate d) {
        Casa c = casas.get(f.id + "|" + d);
        String t = f.nome + ", " + d.getDayOfWeek().getDisplayName(TextStyle.FULL, UiRH.PT) + " " + UiRH.data(d);
        if (c != null && c.tipo != null) {
            return t + ": " + (c.registos > 1 ? c.registos + " registos" : c.tipo) + ", " + UiRH.horas(c.horas);
        }
        return ferias.contains(f.id + "|" + d) ? t + ": férias" : feriados.containsKey(d) ? t + ": " + feriados.get(d) : t;
    }

    /** A folha como tabela simples, para o Excel. */
    JTable paraExcel() {
        String[] titulos = new String[dias.size() + 4];
        titulos[0] = "Nº";
        titulos[1] = "Funcionário";
        for (int i = 0; i < dias.size(); i++) {
            titulos[i + 2] = dias.get(i).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM"));
        }
        titulos[dias.size() + 2] = "Desconta";
        titulos[dias.size() + 3] = "Justificadas";
        javax.swing.table.DefaultTableModel m = UiRH.modelo(titulos);
        for (int l = 0; l < visiveis.size(); l++) {
            Object[] v = new Object[titulos.length];
            v[0] = visiveis.get(l).numero;
            v[1] = visiveis.get(l).nome;
            for (int i = 0; i < dias.size(); i++) {
                String k = visiveis.get(l).id + "|" + dias.get(i);
                Casa c = casas.get(k);
                v[i + 2] = c != null && c.tipo != null ? c.tipo.codigo + (c.horas == UiRH.DIA_HORAS ? "" : " " + UiRH.horas(c.horas)) : ferias.contains(k) ? "Férias" : "";
            }
            v[dias.size() + 2] = nomes.getValueAt(l, 1);
            v[dias.size() + 3] = nomes.getValueAt(l, 2);
            m.addRow(v);
        }
        return new JTable(m);
    }

    // ------------------------------------------------------------- desenho
    private final class Modelo extends AbstractTableModel {

        @Override
        public int getRowCount() {
            return visiveis == null ? 0 : visiveis.size();
        }

        @Override
        public int getColumnCount() {
            return dias == null ? 0 : dias.size();
        }

        @Override
        public String getColumnName(int c) {
            LocalDate d = dias.get(c);
            return d.getDayOfWeek().getDisplayName(TextStyle.SHORT, UiRH.PT).substring(0, 1).toUpperCase(UiRH.PT) + "|" + d.getDayOfMonth();
        }

        @Override
        public Object getValueAt(int l, int c) {
            return casas.get(visiveis.get(l).id + "|" + dias.get(c));
        }
    }

    private final class Nomes extends AbstractTableModel {

        @Override
        public int getRowCount() {
            return visiveis == null ? 0 : visiveis.size();
        }

        @Override
        public int getColumnCount() {
            return 3;
        }

        @Override
        public String getColumnName(int c) {
            return new String[]{"Funcionário", "Desconta", "Justif."}[c];
        }

        @Override
        public Object getValueAt(int l, int c) {
            DadosRH.Funcionario f = visiveis.get(l);
            if (c == 0) {
                return f.nome;
            }
            double h = 0;
            for (LocalDate d : dias) {
                Casa x = casas.get(f.id + "|" + d);
                if (x != null && x.tipo != null && x.tipo.justificada == (c == 2)) {
                    h += x.horas;
                }
            }
            return h == 0 ? "" : UiRH.horas(h);
        }
    }

    /** Cabeçalho: dia da semana por cima do número; hoje fica destacado. */
    private final class Titulo extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int l, int c) {
            String[] x = String.valueOf(v).split("\\|");
            super.getTableCellRendererComponent(t, x.length == 2 ? "<html><center><span style='font-size:8px'>" + x[0] + "</span><br><b>" + x[1] + "</b></center></html>" : x[0],
                    false, false, l, c);
            boolean hoje = t == grelha && c < dias.size() && dias.get(c).equals(LocalDate.now());
            boolean livre = t == grelha && c < dias.size() && !util(dias.get(c));
            setOpaque(true);
            setBackground(hoje ? ComponentesWeb.VERDE : livre ? ComponentesWeb.AZUL.brighter().brighter() : ComponentesWeb.AZUL);
            setForeground(Color.WHITE);
            setFont(EstiloUI.FONTE_NEGRITO.deriveFont(12f));
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(255, 255, 255, 60)));
            setPreferredSize(new Dimension(27, 38));
            return this;
        }
    }

    private final class Desenho extends DefaultTableCellRenderer {

        private Casa casa;
        private boolean deFerias, sel;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean foco, int l, int c) {
            super.getTableCellRendererComponent(t, "", false, false, l, c);
            DadosRH.Funcionario f = visiveis.get(l);
            LocalDate d = dias.get(c);
            casa = (Casa) v;
            sel = s;
            deFerias = ferias.contains(f.id + "|" + d);
            boolean cheia = casa != null && casa.tipo != null;
            setBackground(cheia ? (casa.tipo.justificada ? FUNDO_JUST : FUNDO_INJ) : f.admissao != null && d.isBefore(f.admissao) ? FUNDO_FORA
                    : deFerias ? FUNDO_FERIAS : feriados.containsKey(d) ? FUNDO_FERIADO : CalendarioRH.fimDeSemana(d) ? FUNDO_FIM : Color.WHITE);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            if (casa != null && casa.tipo != null) {
                boolean parte = casa.horas != UiRH.DIA_HORAS;
                g2.setColor(casa.tipo.justificada ? ComponentesWeb.VERDE.darker() : ComponentesWeb.VERMELHO.darker());
                escrever(g2, casa.registos > 1 ? "+" + casa.registos : casa.tipo.codigo, 12f, w, parte ? h / 2 : h / 2 + 5);
                if (parte) {
                    escrever(g2, UiRH.horas(casa.horas).replace(" ", ""), 9.5f, w, h - 4);
                }
            } else if (deFerias) {
                g2.setColor(ComponentesWeb.AZUL_MEDIO);
                escrever(g2, "F", 11f, w, h / 2 + 4);
            }
            if (casa != null && casa.mudou()) {
                g2.setColor(COR_PENDENTE);
                g2.fillPolygon(new int[]{w - 9, w, w}, new int[]{0, 0, 9}, 3);
            }
            if (sel) {
                g2.setColor(ComponentesWeb.AZUL_VIVO);
                g2.drawRect(0, 0, w - 1, h - 1);
                g2.drawRect(1, 1, w - 3, h - 3);
            }
            g2.dispose();
        }

        private void escrever(Graphics2D g2, String s, float tamanho, int w, int y) {
            g2.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(tamanho));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(s, (w - fm.stringWidth(s)) / 2, y);
        }
    }
}
