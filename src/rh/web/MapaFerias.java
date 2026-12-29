package rh.web;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import util.ui.ComponentesWeb;
import util.ui.EstiloUI;
import util.ui.FormularioWeb;

/**
 * Mapa de férias: uma linha por funcionário e uma barra por período. Arrastar
 * numa linha vazia marca; arrastar a barra muda-a de data; arrastar uma ponta
 * estica ou encolhe. Nada fica gravado sem confirmar na janela que se abre.
 */
final class MapaFerias extends JPanel {

    static final int LINHA = 34, NOMES = 230;
    private static final DateTimeFormatter CURTA = DateTimeFormatter.ofPattern("dd/MM");
    private static final Color VERDE = new Color(34, 160, 84), LARANJA = new Color(234, 138, 0), AZUL = ComponentesWeb.AZUL_VIVO,
            CINZA = new Color(132, 146, 166), FIM_SEMANA = new Color(238, 240, 245), FERIADO = new Color(228, 214, 250), FORA = new Color(218, 222, 230);

    private final FeriasWeb dono;
    private int ano;
    private List<DadosRH.Funcionario> funcionarios = new ArrayList<>();
    private List<DadosRH.Ferias> ferias = new ArrayList<>();
    private Map<Integer, Integer> saldos = new HashMap<>();
    private Map<LocalDate, String> feriados = new HashMap<>();
    private final List<DadosRH.Funcionario> visiveis = new ArrayList<>();
    private int[] ausentes = new int[0];

    private final JTextField pesquisa = new JTextField();
    private final JComboBox<String> departamento = new JComboBox<>();
    private final JComboBox<String> vista = new JComboBox<>(new String[]{"Ano inteiro", "Trimestre", "Mês"});
    private final JButton atras = UiRH.botao("‹", ComponentesWeb.Variante.SECUNDARIO, "Período anterior", () -> andar(-1));
    private final JButton frente = UiRH.botao("›", ComponentesWeb.Variante.SECUNDARIO, "Período seguinte", () -> andar(1));
    private final JLabel lbPeriodo = new JLabel(" ");
    private final JLabel lbDica = FormularioWeb.dica(" ");
    /** Primeiro mês à vista, a contar de Janeiro do ano (0); pode ir até Março do ano seguinte. */
    private int mes;
    private LocalDate de, ate;
    private boolean aCarregar;

    final Barras barras = new Barras();
    private final Nomes nomes = new Nomes();
    private final Dias dias = new Dias();

    MapaFerias(FeriasWeb dono) {
        super(new BorderLayout(0, 8));
        this.dono = dono;
        setOpaque(false);
        FormularioWeb.campoTexto(pesquisa);
        FormularioWeb.combo(departamento, vista);
        lbPeriodo.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(14f));
        lbPeriodo.setForeground(ComponentesWeb.AZUL);
        pesquisa.getDocument().addDocumentListener(FaltasWeb.documento(this::filtrar));
        departamento.addActionListener(e -> {
            if (!aCarregar) {
                filtrar();
            }
        });
        vista.addActionListener(e -> {
            // ao aproximar, começa no mês de hoje (ou em Janeiro, se o ano for outro)
            LocalDate hoje = LocalDate.now();
            mes = hoje.getYear() == ano ? hoje.getMonthValue() - 1 : 0;
            if (vista.getSelectedIndex() == 1) {
                mes -= mes % 3;
            }
            periodo();
        });

        JScrollPane rol = new JScrollPane(barras);
        rol.setRowHeaderView(nomes);
        rol.setColumnHeaderView(dias);
        JLabel canto = new JLabel("  Funcionário · dias que faltam marcar");
        canto.setOpaque(true);
        canto.setBackground(ComponentesWeb.AZUL);
        canto.setForeground(Color.WHITE);
        canto.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(11.5f));
        rol.setCorner(JScrollPane.UPPER_LEFT_CORNER, canto);
        rol.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        rol.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        rol.getVerticalScrollBar().setUnitIncrement(LINHA);
        rol.setBorder(javax.swing.BorderFactory.createLineBorder(ComponentesWeb.LINHA));
        rol.getViewport().setBackground(Color.WHITE);
        rol.getRowHeader().setBackground(Color.WHITE);
        rol.setPreferredSize(new Dimension(500, 430));

        JPanel legenda = UiRH.linha(chave("Pedido por aprovar", LARANJA), chave("Marcadas", VERDE), chave("Em gozo", AZUL), chave("Já gozadas", CINZA),
                chave("Feriado", FERIADO));
        add(FormularioWeb.pilha(8, FormularioWeb.grelha(165, 4, ComponentesWeb.campo("Pesquisar", pesquisa), ComponentesWeb.campo("Departamento", departamento),
                ComponentesWeb.campo("Ver", vista), ComponentesWeb.campo(" ", UiRH.linha(atras, lbPeriodo, frente))), legenda, lbDica), BorderLayout.NORTH);
        add(rol, BorderLayout.CENTER);
        dica(null);
    }

    private static JLabel chave(String texto, Color cor) {
        JLabel l = FormularioWeb.dica(texto);
        l.setIcon(new ComponentesWeb.IconeCor(cor, 12));
        return l;
    }

    private void dica(String s) {
        lbDica.setText(s != null ? s : "Arraste numa linha para marcar. Na barra: arraste para mudar, estique a ponta ou clique para mais opções.");
        lbDica.setForeground(s == null ? ComponentesWeb.TEXTO_SUAVE : ComponentesWeb.AZUL);
    }

    // ------------------------------------------------------------- dados
    /** ferias: as que tocam no período do mapa, seja qual for o ano a que contam. */
    void mostrar(int ano, List<DadosRH.Funcionario> fs, List<DadosRH.Ferias> ferias, Map<Integer, Integer> saldos, Map<LocalDate, String> feriados) {
        if (this.ano != ano) {
            mes = 0;
        }
        this.ano = ano;
        this.funcionarios = new ArrayList<>(fs);
        this.ferias = ferias;
        this.saldos = saldos;
        this.feriados = feriados;
        aCarregar = true;
        Object antes = departamento.getSelectedItem();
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
        if (antes != null && deps.contains(antes.toString())) {
            departamento.setSelectedItem(antes);
        }
        aCarregar = false;
        periodo();
    }

    static LocalDate inicioDoMapa(int ano) {
        return LocalDate.of(ano, 1, 1);
    }

    static LocalDate fimDoMapa(int ano) {
        return LocalDate.of(ano + 1, 3, 31);
    }

    private int mesesAVista() {
        return vista.getSelectedIndex() == 0 ? 12 : vista.getSelectedIndex() == 1 ? 3 : 1;
    }

    private void andar(int sentido) {
        mes = Math.max(0, Math.min(15 - mesesAVista(), mes + sentido * mesesAVista()));
        periodo();
    }

    private void periodo() {
        if (ano == 0) {
            return;
        }
        int n = mesesAVista();
        if (n == 12) {
            mes = 0;
        }
        de = LocalDate.of(ano, 1, 1).plusMonths(mes);
        ate = de.plusMonths(n).minusDays(1);
        atras.setEnabled(mes > 0);
        frente.setEnabled(n < 12 && mes + n < 15);
        lbPeriodo.setText(n == 12 ? String.valueOf(ano) : n == 1 ? nomeMes(de, TextStyle.FULL) + " " + de.getYear()
                : nomeMes(de, TextStyle.SHORT) + " a " + nomeMes(ate, TextStyle.SHORT) + " " + ate.getYear());
        filtrar();
    }

    private static String nomeMes(LocalDate d, TextStyle estilo) {
        String s = d.getMonth().getDisplayName(estilo, UiRH.PT).replace(".", "");
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private void filtrar() {
        String q = UiRH.normalizar(pesquisa.getText());
        String dep = departamento.getSelectedIndex() <= 0 ? null : (String) departamento.getSelectedItem();
        visiveis.clear();
        Set<Integer> ids = new HashSet<>();
        for (DadosRH.Funcionario f : funcionarios) {
            if ((q.isEmpty() || UiRH.normalizar(f.rotulo()).contains(q)) && (dep == null || dep.equals(f.departamento))) {
                visiveis.add(f);
                ids.add(f.id);
            }
        }
        // quantos estão fora em cada dia, dos que se vêem
        ausentes = new int[de == null ? 0 : (int) ChronoUnit.DAYS.between(de, ate) + 1];
        for (int i = 0; i < ausentes.length; i++) {
            LocalDate d = de.plusDays(i);
            for (DadosRH.Ferias f : ferias) {
                if (ids.contains(f.idFuncionario) && util(d) && !d.isBefore(f.inicio) && !d.isAfter(f.fim)) {
                    ausentes[i]++;
                }
            }
        }
        for (JComponent c : new JComponent[]{barras, nomes, dias}) {
            c.revalidate();
            c.repaint();
        }
    }

    private boolean util(LocalDate d) {
        return !CalendarioRH.fimDeSemana(d) && !feriados.containsKey(d);
    }

    // ------------------------------------------------------------- posições
    int x(LocalDate d) {
        return (int) Math.round(ChronoUnit.DAYS.between(de, d) * (double) barras.getWidth() / ausentes.length);
    }

    private LocalDate dia(int x) {
        int i = (int) Math.floor(x * (double) ausentes.length / Math.max(1, barras.getWidth()));
        return de.plusDays(Math.max(0, Math.min(ausentes.length - 1, i)));
    }

    private static Color cor(DadosRH.Ferias f) {
        String s = f.situacao();
        return DadosRH.PEDIDO.equals(f.estado) ? LARANJA : "Em gozo".equals(s) ? AZUL : "Gozadas".equals(s) ? CINZA : VERDE;
    }

    private int uteis(LocalDate a, LocalDate b) {
        return CalendarioRH.diasUteis(a, b, feriados).size();
    }

    private String descricao(DadosRH.Funcionario f, LocalDate a, LocalDate b) {
        int n = uteis(a, b);
        return f.nome + ": " + UiRH.data(a) + " a " + UiRH.data(b) + "  ·  " + n + (n == 1 ? " dia útil" : " dias úteis");
    }

    /** O mapa em tabela, para o Excel: períodos, direito e saldo de cada um. */
    JTable paraExcel() {
        javax.swing.table.DefaultTableModel m = UiRH.modelo("Nº", "Funcionário", "Departamento", "Períodos", "Dias por marcar");
        for (DadosRH.Funcionario f : visiveis) {
            StringBuilder p = new StringBuilder();
            for (DadosRH.Ferias x : ferias) {
                if (x.idFuncionario == f.id && !x.fim.isBefore(de) && !x.inicio.isAfter(ate)) {
                    p.append(p.length() == 0 ? "" : "; ").append(UiRH.data(x.inicio)).append(" a ").append(UiRH.data(x.fim))
                            .append(DadosRH.PEDIDO.equals(x.estado) ? " (por aprovar)" : "");
                }
            }
            m.addRow(new Object[]{f.numero, f.nome, f.departamento, p.toString(), saldos.getOrDefault(f.id, 0)});
        }
        return new JTable(m);
    }

    // ------------------------------------------------------------- desenho
    private static Graphics2D suave(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    private static String cortar(String s, FontMetrics fm, int largura) {
        if (fm.stringWidth(s) <= largura) {
            return s;
        }
        while (!s.isEmpty() && fm.stringWidth(s + "…") > largura) {
            s = s.substring(0, s.length() - 1);
        }
        return s + "…";
    }

    private final class Nomes extends JComponent {

        Nomes() {
            setToolTipText("");
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(NOMES, visiveis.size() * LINHA);
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            int l = e.getY() / LINHA;
            return l < 0 || l >= visiveis.size() ? null : visiveis.get(l).rotulo() + " · " + visiveis.get(l).departamento;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = suave(g);
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, getWidth(), getHeight());
            for (int l = 0; l < visiveis.size(); l++) {
                DadosRH.Funcionario f = visiveis.get(l);
                int y = l * LINHA, saldo = saldos.getOrDefault(f.id, 0);
                g2.setFont(EstiloUI.FONTE);
                g2.setColor(ComponentesWeb.TEXTO);
                g2.drawString(cortar(f.nome, g2.getFontMetrics(), getWidth() - 62), 10, y + 22);
                g2.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(12f));
                g2.setColor(saldo < 0 ? ComponentesWeb.VERMELHO : saldo == 0 ? VERDE : ComponentesWeb.TEXTO_SUAVE);
                String s = saldo + " d";
                g2.drawString(s, getWidth() - 10 - g2.getFontMetrics().stringWidth(s), y + 22);
                g2.setColor(ComponentesWeb.LINHA);
                g2.drawLine(0, y + LINHA - 1, getWidth(), y + LINHA - 1);
            }
            g2.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight());
            g2.dispose();
        }
    }

    /** Meses, dias (ou o primeiro de cada mês) e, em baixo, quantos estão fora em cada dia. */
    private final class Dias extends JComponent {

        Dias() {
            setToolTipText("");
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(100, 58);
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            if (de == null) {
                return null;
            }
            LocalDate d = dia(e.getX());
            int n = ausentes[(int) ChronoUnit.DAYS.between(de, d)];
            return UiRH.data(d) + (feriados.containsKey(d) ? " · " + feriados.get(d) : "") + " · " + (n == 0 ? "ninguém fora" : n == 1 ? "1 pessoa fora" : n + " pessoas fora");
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (de == null) {
                return;
            }
            Graphics2D g2 = suave(g);
            g2.setColor(ComponentesWeb.AZUL);
            g2.fillRect(0, 0, getWidth(), 42);
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 42, getWidth(), 16);
            int largura = x(de.plusDays(1));
            int maximo = 0;
            for (int n : ausentes) {
                maximo = Math.max(maximo, n);
            }
            for (int i = 0; i < ausentes.length; i++) {
                LocalDate d = de.plusDays(i);
                int a = x(d), b = x(d.plusDays(1));
                if (d.getDayOfMonth() == 1) {
                    int fim = x(d.plusMonths(1));
                    g2.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(12f));
                    FontMetrics fm = g2.getFontMetrics();
                    String m = nomeMes(d, fim - a > 75 ? TextStyle.FULL : TextStyle.SHORT);
                    g2.setColor(Color.WHITE);
                    g2.drawString(cortar(m, fm, fim - a), a + Math.max(1, (fim - a - fm.stringWidth(m)) / 2), largura < 9 ? 26 : 16);
                    g2.setColor(new Color(255, 255, 255, 70));
                    g2.drawLine(a, 0, a, 42);
                }
                if (b - a >= 15 || b - a >= 9 && d.getDayOfWeek().getValue() == 1) {
                    g2.setFont(EstiloUI.FONTE.deriveFont(11f));
                    g2.setColor(util(d) ? Color.WHITE : new Color(160, 196, 240));
                    String n = String.valueOf(d.getDayOfMonth());
                    g2.drawString(n, a + (b - a - g2.getFontMetrics().stringWidth(n)) / 2, 34);
                }
                if (ausentes[i] > 0) {
                    // mais forte quanto mais gente fora
                    int forca = 70 + 185 * ausentes[i] / maximo;
                    g2.setColor(new Color(ComponentesWeb.VERMELHO.getRed(), ComponentesWeb.VERMELHO.getGreen(), ComponentesWeb.VERMELHO.getBlue(),
                            ausentes[i] == 1 ? 60 : forca));
                    g2.fillRect(a, 43, Math.max(1, b - a), 14);
                    if (b - a >= 15) {
                        g2.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(10.5f));
                        g2.setColor(ausentes[i] == 1 ? ComponentesWeb.TEXTO : Color.WHITE);
                        String n = String.valueOf(ausentes[i]);
                        g2.drawString(n, a + (b - a - g2.getFontMetrics().stringWidth(n)) / 2, 54);
                    }
                }
            }
            g2.dispose();
        }
    }

    final class Barras extends JComponent implements javax.swing.Scrollable {

        // o que se está a arrastar
        private DadosRH.Funcionario quem;
        private DadosRH.Ferias barra;
        private int modo; // 0 nova, 1 mover, 2 início, 3 fim
        private LocalDate partida, a, b;
        private Point premido;

        Barras() {
            setToolTipText("");
            MouseAdapter rato = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    largar();
                    int l = e.getY() / LINHA;
                    if (de == null || l < 0 || l >= visiveis.size()) {
                        return;
                    }
                    barra = barraEm(e.getPoint());
                    if (!SwingUtilities.isLeftMouseButton(e)) {
                        if (barra != null) {
                            menu(barra, e.getX(), e.getY());
                        }
                        barra = null;
                        return;
                    }
                    quem = visiveis.get(l);
                    premido = e.getPoint();
                    partida = dia(e.getX());
                    modo = barra == null ? 0 : modoEm(barra, e.getX());
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    if (quem == null || a == null && Math.abs(e.getX() - premido.x) < 4) {
                        return;
                    }
                    LocalDate d = dia(e.getX());
                    if (modo == 0) {
                        a = d.isBefore(partida) ? d : partida;
                        b = d.isBefore(partida) ? partida : d;
                    } else if (modo == 1) {
                        // muda de data com os mesmos dias úteis, a começar num dia de trabalho
                        a = barra.inicio.plusDays(ChronoUnit.DAYS.between(partida, d));
                        while (!util(a)) {
                            a = a.plusDays(1);
                        }
                        b = CalendarioRH.somarDiasUteis(a, Math.max(1, uteis(barra.inicio, barra.fim)), feriados);
                    } else if (modo == 2) {
                        a = d.isAfter(barra.fim) ? barra.fim : d;
                        b = barra.fim;
                    } else {
                        a = barra.inicio;
                        b = d.isBefore(barra.inicio) ? barra.inicio : d;
                    }
                    dica(descricao(quem, a, b));
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    DadosRH.Funcionario f = quem;
                    DadosRH.Ferias x = barra;
                    LocalDate i = a, j = b;
                    if (f != null && i != null && (x == null || !i.equals(x.inicio) || !j.equals(x.fim))) {
                        UiRH.executar(MapaFerias.this, () -> dono.confirmar(f, x, i, j));
                    } else if (f != null && x != null && i == null) {
                        menu(x, e.getX(), e.getY());
                    }
                    largar();
                }

                @Override
                public void mouseMoved(MouseEvent e) {
                    DadosRH.Ferias x = de == null ? null : barraEm(e.getPoint());
                    int m = x == null ? 0 : modoEm(x, e.getX());
                    setCursor(Cursor.getPredefinedCursor(x == null ? Cursor.CROSSHAIR_CURSOR : m == 1 ? Cursor.HAND_CURSOR
                            : m == 2 ? Cursor.W_RESIZE_CURSOR : Cursor.E_RESIZE_CURSOR));
                }
            };
            addMouseListener(rato);
            addMouseMotionListener(rato);
        }

        private void largar() {
            quem = null;
            barra = null;
            a = b = null;
            dica(null);
            repaint();
        }

        private DadosRH.Ferias barraEm(Point p) {
            int l = p.y / LINHA;
            if (l < 0 || l >= visiveis.size()) {
                return null;
            }
            for (DadosRH.Ferias f : ferias) {
                if (f.idFuncionario == visiveis.get(l).id && !f.fim.isBefore(de) && !f.inicio.isAfter(ate)
                        && p.x >= x(f.inicio) - 1 && p.x <= Math.max(x(f.fim.plusDays(1)), x(f.inicio) + 5)) {
                    return f;
                }
            }
            return null;
        }

        private int modoEm(DadosRH.Ferias f, int px) {
            int i = x(f.inicio), j = x(f.fim.plusDays(1));
            int ponta = Math.min(7, (j - i) / 4); // barras curtas: quase tudo serve para mover
            return px <= i + ponta && !f.inicio.isBefore(de) ? 2 : px >= j - ponta && !f.fim.isAfter(ate) ? 3 : 1;
        }

        private void menu(DadosRH.Ferias f, int px, int py) {
            JPopupMenu m = new JPopupMenu();
            JMenuItem alterar = new JMenuItem("Alterar...");
            alterar.addActionListener(e -> UiRH.executar(MapaFerias.this, () -> dono.confirmar(funcionario(f), f, f.inicio, f.fim)));
            m.add(alterar);
            List<DadosRH.Ferias> uma = new ArrayList<>();
            uma.add(f);
            if (DadosRH.PEDIDO.equals(f.estado)) {
                JMenuItem aprovar = new JMenuItem("Aprovar"), recusar = new JMenuItem("Recusar");
                aprovar.addActionListener(e -> dono.mudarEstado(uma, DadosRH.APROVADO));
                recusar.addActionListener(e -> dono.mudarEstado(uma, DadosRH.RECUSADO));
                m.add(aprovar);
                m.add(recusar);
            }
            JMenuItem cancelar = new JMenuItem("Cancelar férias");
            cancelar.addActionListener(e -> dono.mudarEstado(uma, DadosRH.CANCELADO));
            m.add(cancelar);
            m.show(this, px, py);
        }

        private DadosRH.Funcionario funcionario(DadosRH.Ferias f) {
            for (DadosRH.Funcionario x : funcionarios) {
                if (x.id == f.idFuncionario) {
                    return x;
                }
            }
            throw new IllegalStateException("O funcionário já não está activo.");
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(200, visiveis.size() * LINHA);
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            if (de == null) {
                return null;
            }
            DadosRH.Ferias f = barraEm(e.getPoint());
            return f == null ? null : f.funcionario + ": " + UiRH.data(f.inicio) + " a " + UiRH.data(f.fim) + " · " + f.dias + " dias úteis · " + f.situacao()
                    + (f.ano != ano ? " · conta para " + f.ano : "") + (f.observacao.isEmpty() ? "" : " · " + f.observacao);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = suave(g);
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, getWidth(), getHeight());
            if (de == null || ausentes.length == 0) {
                g2.dispose();
                return;
            }
            int alto = visiveis.size() * LINHA;
            for (int i = 0; i < ausentes.length; i++) {
                LocalDate d = de.plusDays(i);
                int p = x(d), q = x(d.plusDays(1));
                if (!util(d)) {
                    g2.setColor(feriados.containsKey(d) ? FERIADO : FIM_SEMANA);
                    g2.fillRect(p, 0, Math.max(1, q - p), alto);
                }
                if (d.getDayOfMonth() == 1 || q - p >= 15) {
                    g2.setColor(ComponentesWeb.LINHA);
                    g2.drawLine(p, 0, p, alto);
                }
            }
            for (int l = 0; l < visiveis.size(); l++) {
                DadosRH.Funcionario f = visiveis.get(l);
                int y = l * LINHA;
                if (f.admissao != null && f.admissao.isAfter(de)) {
                    g2.setColor(FORA);
                    g2.fillRect(0, y, f.admissao.isAfter(ate) ? getWidth() : x(f.admissao), LINHA - 1);
                }
                g2.setColor(ComponentesWeb.LINHA);
                g2.drawLine(0, y + LINHA - 1, getWidth(), y + LINHA - 1);
                for (DadosRH.Ferias x : ferias) {
                    if (x.idFuncionario == f.id && !x.fim.isBefore(de) && !x.inicio.isAfter(ate)) {
                        desenhar(g2, x.inicio, x.fim, y, cor(x), x == barra && a != null ? 70 : 255, x.dias);
                    }
                }
                if (f == quem && a != null) {
                    desenhar(g2, a, b, y, barra == null ? VERDE : cor(barra), 190, uteis(a, b));
                }
            }
            LocalDate hoje = LocalDate.now();
            if (!hoje.isBefore(de) && !hoje.isAfter(ate)) {
                g2.setColor(ComponentesWeb.VERMELHO);
                g2.drawLine(x(hoje), 0, x(hoje), alto);
            }
            g2.dispose();
        }

        private void desenhar(Graphics2D g2, LocalDate i, LocalDate j, int y, Color cor, int alfa, int uteis) {
            int p = x(i.isBefore(de) ? de : i), q = Math.max(p + 4, x((j.isAfter(ate) ? ate : j).plusDays(1)));
            g2.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), alfa));
            g2.fillRoundRect(p, y + 5, q - p, LINHA - 11, 9, 9);
            g2.setFont(EstiloUI.FONTE_NEGRITO.deriveFont(11f));
            g2.setColor(Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            String longo = i.format(CURTA) + " a " + j.format(CURTA) + " · " + uteis + " d", curto = uteis + " d", s = String.valueOf(uteis);
            String t = fm.stringWidth(longo) + 10 <= q - p ? longo : fm.stringWidth(curto) + 6 <= q - p ? curto : fm.stringWidth(s) + 2 <= q - p ? s : "";
            g2.drawString(t, p + (q - p - fm.stringWidth(t)) / 2, y + 21);
        }

        // a largura é sempre a da janela: o período à vista cabe todo
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return new Dimension(500, 380);
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
            return LINHA;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
            return LINHA * 5;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() != null && getParent().getHeight() > visiveis.size() * LINHA;
        }
    }
}
