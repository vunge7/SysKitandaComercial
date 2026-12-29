package rh.web;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import util.ui.ComponentesWeb;
import util.ui.FormularioWeb;

/**
 * Faltas e assiduidade: a folha do mês (FolhaFaltas) para marcar a equipa com
 * cliques, e um separador para registar períodos longos (um ou vários funcionários, um ou vários
 * dias úteis, dia inteiro ou horas, com o tipo de falta) e justificar num
 * clique. Grava em tb_falta, em horas, tal como o processamento de salários
 * já lê (falta injustificada desconta; justificada não).
 */
public class FaltasWeb extends JFrame {

    private final int idUser;
    private List<DadosRH.Funcionario> funcionarios = new ArrayList<>();
    private List<DadosRH.TipoFalta> tipos = new ArrayList<>();
    private final List<DadosRH.Falta> faltas = new ArrayList<>();

    // registo
    private final JTextField pesquisaFunc = new JTextField();
    private final DefaultListModel<DadosRH.Funcionario> mFunc = new DefaultListModel<>();
    private final JList<DadosRH.Funcionario> lFunc = new JList<>(mFunc);
    private final com.toedter.calendar.JDateChooser dDe = UiRH.escolhaData(LocalDate.now());
    private final com.toedter.calendar.JDateChooser dAte = UiRH.escolhaData(LocalDate.now());
    private final JToggleButton rbDia = new JToggleButton("Dia inteiro", true), rbHoras = new JToggleButton("Horas");
    private final JSpinner spHoras = new JSpinner(new SpinnerNumberModel(1.0, 0.5, UiRH.DIA_HORAS, 0.5));
    private final JComboBox<DadosRH.TipoFalta> cbTipo = new JComboBox<>();
    private final JTextField txtObs = new JTextField();
    private final javax.swing.JLabel lbResumo = FormularioWeb.dica(" ");
    /** Os escolhidos ficam aqui e não na lista: pesquisar outro nome não os larga. */
    private final java.util.Set<DadosRH.Funcionario> escolhidos = new java.util.LinkedHashSet<>();
    private final JCheckBox chTodosDias = new JCheckBox("Contar também fins de semana e feriados (turnos)");

    // lista
    private final JComboBox<String> cbMes = new JComboBox<>();
    private final JComboBox<String> cbEstado = new JComboBox<>(new String[]{"Todas", "Injustificadas", "Justificadas"});
    private final JTextField filtro = new JTextField();
    private final DefaultTableModel modelo = UiRH.modelo("Data", "Nº", "Funcionário", "Departamento", "Tipo", "Duração", "Situação", "Observação");
    private final JTable tabela = UiRH.tabela(modelo, 90, 60, 200, 130, 200, 80, 110, 200);
    private final ComponentesWeb.CartaoKpi kTotal = new ComponentesWeb.CartaoKpi("F", "Faltas no período", ComponentesWeb.AZUL_VIVO).compacto();
    private final ComponentesWeb.CartaoKpi kInj = new ComponentesWeb.CartaoKpi("!", "Injustificadas (descontam)", ComponentesWeb.VERMELHO).compacto();
    private final ComponentesWeb.CartaoKpi kJust = new ComponentesWeb.CartaoKpi(ComponentesWeb.CartaoKpi.VISTO, "Justificadas", ComponentesWeb.VERDE).compacto();
    private final List<LocalDate[]> periodos = new ArrayList<>();
    private final List<String> estados = new ArrayList<>();
    private final javax.swing.JLabel lbPeriodo = FormularioWeb.dica(" ");
    private final JTabbedPane abas = new JTabbedPane();
    private final FolhaFaltas folha = new FolhaFaltas(this::carregarFaltas);
    private int mesActual = -1;

    public FaltasWeb(int idUser) {
        this.idUser = idUser;
        FormularioWeb.campoTexto(pesquisaFunc, txtObs, filtro);
        FormularioWeb.combo(cbTipo, cbMes, cbEstado);
        FormularioWeb.spinner(spHoras);
        spHoras.setEnabled(false);
        ButtonGroup g = new ButtonGroup();
        g.add(rbDia);
        g.add(rbHoras);
        rbDia.addActionListener(e -> {
            spHoras.setEnabled(false);
            resumo();
        });
        rbHoras.addActionListener(e -> {
            spHoras.setEnabled(true);
            resumo();
        });
        spHoras.addChangeListener(e -> resumo());
        chTodosDias.setOpaque(false);
        chTodosDias.setFont(util.ui.EstiloUI.FONTE);
        chTodosDias.addActionListener(e -> resumo());
        lFunc.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lFunc.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                int i = lFunc.locationToIndex(e.getPoint());
                if (i >= 0 && lFunc.getCellBounds(i, i).contains(e.getPoint())) {
                    trocar(mFunc.get(i));
                }
            }
        });
        lFunc.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_SPACE && lFunc.getSelectedValue() != null) {
                    trocar(lFunc.getSelectedValue());
                    e.consume();
                }
            }
        });
        // escrever o nome e Enter escolhe o primeiro e deixa pronto para o seguinte
        pesquisaFunc.addActionListener(e -> {
            if (!pesquisaFunc.getText().trim().isEmpty() && !mFunc.isEmpty()) {
                if (!escolhidos.contains(mFunc.get(0))) {
                    trocar(mFunc.get(0));
                }
                pesquisaFunc.setText("");
            }
        });
        lFunc.setVisibleRowCount(9);
        lFunc.setCellRenderer(new ComponentesWeb.RendererLista(null) {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foco) {
                boolean marcado = escolhidos.contains(v);
                super.getListCellRendererComponent(l, v, i, marcado, foco);
                setIcon(new IconeCaixa(marcado));
                return this;
            }
        });
        lFunc.setFixedCellHeight(28);
        pesquisaFunc.setToolTipText("Escreva para filtrar; Enter escolhe o primeiro");
        pesquisaFunc.getDocument().addDocumentListener(documento(this::filtrarFuncionarios));
        filtro.getDocument().addDocumentListener(documento(this::mostrar));
        dDe.addPropertyChangeListener("date", e -> {
            if (dAte.getDate() == null || (dDe.getDate() != null && dAte.getDate().before(dDe.getDate()))) {
                dAte.setDate(dDe.getDate());
            }
            resumo();
        });
        dAte.addPropertyChangeListener("date", e -> resumo());
        cbEstado.addActionListener(e -> mostrar());
        tabela.getSelectionModel().setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        tabela.getColumnModel().getColumn(6).setCellRenderer(new UiRH.RendererEstado());
        tabela.getColumnModel().getColumn(0).setMinWidth(88);
        tabela.getColumnModel().getColumn(6).setMinWidth(100);

        carregarMeses(); // as datas de cada mês são as do salário
        cbMes.addActionListener(e -> mudarMes());

        JScrollPane rolFunc = new JScrollPane(lFunc);
        rolFunc.setPreferredSize(new Dimension(260, 230));
        JButton registar = UiRH.botao("Registar falta", ComponentesWeb.Variante.SUCESSO, "Grava uma falta por funcionário e por dia útil", this::registar);
        JPanel formulario = FormularioWeb.pilha(9,
                ComponentesWeb.campo("Funcionários", pesquisaFunc),
                rolFunc,
                UiRH.linha(UiRH.botao("Marcar os da lista", ComponentesWeb.Variante.SECUNDARIO, "Escolhe todos os que estão à vista", () -> {
                    escolhidos.addAll(java.util.Collections.list(mFunc.elements()));
                    lFunc.repaint();
                    resumo();
                }), UiRH.botao("Limpar", ComponentesWeb.Variante.SECUNDARIO, "Não escolhe ninguém", this::limparEscolhidos)),
                FormularioWeb.grelha(120, 2, ComponentesWeb.campo("De", dDe), ComponentesWeb.campo("Até", dAte)),
                chTodosDias,
                ComponentesWeb.campo("Duração", UiRH.linha(FormularioWeb.pilulas(rbDia, rbHoras), spHoras)),
                ComponentesWeb.campo("Tipo de falta", cbTipo),
                ComponentesWeb.campo("Observação (opcional)", txtObs),
                lbResumo,
                registar);
        JPanel esquerda = FormularioWeb.cartao("Registar falta", ComponentesWeb.VERMELHO, formulario);

        JPanel filtros = FormularioWeb.grelha(170, 2, ComponentesWeb.campo("Mostrar", cbEstado),
                ComponentesWeb.campo("Pesquisar", filtro));
        JPanel lista = UiRH.bloco(FormularioWeb.pilha(8, FormularioWeb.grelha(150, 3, kTotal, kInj, kJust), filtros), UiRH.rolagem(tabela));
        JPanel direita = FormularioWeb.cartao("Faltas do mês", UiRH.COR_RH, lista);

        JPanel colunas = ComponentesWeb.transparente(new ComponentesWeb.ColunasResponsivas(new double[]{0.32, 0.68}, new int[]{300, 520}, 10));
        colunas.add(esquerda);
        colunas.add(direita);

        ComponentesWeb.abas(abas);
        abas.addTab("Folha do mês", FormularioWeb.cartao("Marcar com cliques", UiRH.COR_RH, folha));
        abas.addTab("Registar e listar", colunas);
        JPanel topo = FormularioWeb.cartao("Mês do salário", ComponentesWeb.AZUL_VIVO,
                FormularioWeb.grelha(260, 2, cbMes, lbPeriodo));
        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tabela.getSelectedRow() >= 0) {
                    UiRH.executar(FaltasWeb.this, FaltasWeb.this::alterar);
                }
            }
        });

        JButton justificar = UiRH.botao("Justificar", ComponentesWeb.Variante.PRIMARIO, "Justificar as faltas seleccionadas", this::justificar);
        JButton alterar = UiRH.botao("Alterar", ComponentesWeb.Variante.SECUNDARIO, "Corrigir o dia, as horas, o tipo ou a nota (ou duplo clique)", this::alterar);
        JButton eliminar = UiRH.botao("Eliminar", ComponentesWeb.Variante.PERIGO, "Apagar as faltas seleccionadas (registo errado)", this::eliminar);
        JButton tiposBt = UiRH.botao("Tipos de falta", ComponentesWeb.Variante.SECUNDARIO, "Códigos de falta (como no Primavera)", this::editarTipos);
        JButton sair = new JButton("Sair");
        FormularioWeb.botaoSair(sair, "Fechar esta janela");
        sair.addActionListener(e -> sair());
        JButton excel = UiRH.botao("Excel", ComponentesWeb.Variante.SECUNDARIO, null, () -> UiRH.exportarExcel(this,
                abas.getSelectedIndex() == 0 ? folha.paraExcel() : tabela, (abas.getSelectedIndex() == 0 ? "Folha de faltas " : "Faltas ") + cbMes.getSelectedItem()));
        UiRH.janela(this, "Faltas e Assiduidade", "Registe e justifique faltas sem dar voltas: o salário já as considera", null, UiRH.bloco(topo, abas),
                FormularioWeb.dica("As injustificadas descontam no salário do mês"), folha.gravar, folha.desfazer, justificar, alterar, eliminar, tiposBt, excel, sair);
        FormularioWeb.ajustar(this, 1360, 900, 640, 520);
        Runnable separador = () -> {
            boolean naFolha = abas.getSelectedIndex() == 0;
            folha.gravar.setVisible(naFolha);
            folha.desfazer.setVisible(naFolha);
            justificar.setVisible(!naFolha);
            alterar.setVisible(!naFolha);
            eliminar.setVisible(!naFolha);
        };
        abas.addChangeListener(e -> separador.run());
        separador.run();
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                sair();
            }
        });
        carregar();
    }

    private void sair() {
        if (folha.podeLargar()) {
            dispose();
        }
    }

    /** O mês seguinte, o actual e os 12 anteriores, com as datas de abertura e fecho do salário quando existem. */
    private void carregarMeses() {
        Map<Integer, List<PeriodosWeb.Periodo>> anos = new java.util.HashMap<>();
        LocalDate inicio = LocalDate.now().withDayOfMonth(1).plusMonths(1);
        try (Connection cn = DadosRH.ligacao()) {
            for (int a = inicio.getYear(); a >= inicio.minusMonths(15).getYear(); a--) {
                anos.put(a, PeriodosWeb.meses(cn, String.valueOf(a)));
            }
        } catch (Exception e) {
            UiRH.erro(this, e);
        }
        for (int i = 0; i < 14; i++) {
            LocalDate m = inicio.minusMonths(i), fimMes = m.withDayOfMonth(m.lengthOfMonth());
            PeriodosWeb.Periodo p = periodo(anos, m), antes = periodo(anos, m.minusMonths(1));
            LocalDate de = m, ate = fimMes;
            if (p != null) {
                de = p.abertura;
                ate = p.fecho != null ? p.fecho : fimMes.isBefore(de) ? de.plusDays(30) : fimMes;
            } else if (antes != null && antes.fecho != null && antes.fecho.isBefore(fimMes)) {
                de = antes.fecho.plusDays(1); // ainda por abrir: começa a seguir ao fecho do anterior
            }
            periodos.add(new LocalDate[]{de, ate});
            estados.add(p == null ? "mês ainda por abrir" : p.fecho == null ? "mês aberto"
                    : p.recibos > 0 ? p.recibos + (p.recibos == 1 ? " recibo já processado" : " recibos já processados") : "mês fechado, por processar");
            String nome = m.getMonth().getDisplayName(java.time.format.TextStyle.FULL, UiRH.PT);
            cbMes.addItem(Character.toUpperCase(nome.charAt(0)) + nome.substring(1) + " " + m.getYear());
        }
        cbMes.setSelectedIndex(1);
        cbMes.setSelectedIndex(indicePeriodo(LocalDate.now()));
    }

    private static PeriodosWeb.Periodo periodo(Map<Integer, List<PeriodosWeb.Periodo>> anos, LocalDate mes) {
        for (PeriodosWeb.Periodo p : anos.getOrDefault(mes.getYear(), new ArrayList<>())) {
            if (p.mes == mes.getMonthValue() && p.id != 0 && p.abertura != null) {
                return p;
            }
        }
        return null;
    }

    private void mudarMes() {
        int i = cbMes.getSelectedIndex();
        if (i < 0 || i == mesActual) {
            return;
        }
        if (mesActual >= 0 && !folha.podeLargar()) {
            cbMes.setSelectedIndex(mesActual);
            return;
        }
        mesActual = i;
        LocalDate[] p = periodos.get(i);
        lbPeriodo.setText("De " + UiRH.data(p[0]) + " a " + UiRH.data(p[1]) + "  ·  " + estados.get(i));
        try {
            folha.mostrar(p[0], p[1]);
        } catch (RuntimeException e) {
            UiRH.erro(this, e);
        }
        carregarFaltas();
    }

    /** A folha acompanha o que se faz neste separador (as marcações por gravar perguntam primeiro). */
    private boolean prepararFolha() {
        return folha.podeLargar();
    }

    private void actualizarTudo() {
        folha.recarregar();
        carregarFaltas();
    }

    private void trocar(DadosRH.Funcionario f) {
        if (!escolhidos.remove(f)) {
            escolhidos.add(f);
        }
        lFunc.repaint();
        resumo();
    }

    private void limparEscolhidos() {
        escolhidos.clear();
        lFunc.repaint();
        resumo();
    }

    static String avisoRecibo(java.util.Collection<String> nomes) {
        List<String> l = new ArrayList<>(nomes);
        String quem = l.size() <= 3 ? String.join(", ", l) : l.get(0) + ", " + l.get(1) + " e mais " + (l.size() - 2);
        return quem + (l.size() == 1 ? " já tem" : " já têm") + " o recibo deste mês processado: a alteração fica registada, mas o recibo não muda.";
    }

    /** Pergunta antes de mexer em faltas de um mês cujo recibo já foi processado. */
    private boolean aceitaComRecibo(List<Object[]> funcionarioENomeEDia) {
        if (funcionarioENomeEDia.isEmpty()) {
            return true;
        }
        LocalDate de = null, ate = null;
        for (Object[] x : funcionarioENomeEDia) {
            LocalDate d = (LocalDate) x[2];
            de = de == null || d.isBefore(de) ? d : de;
            ate = ate == null || d.isAfter(ate) ? d : ate;
        }
        java.util.Set<String> nomes = new java.util.TreeSet<>();
        try (Connection cn = DadosRH.ligacao()) {
            Map<Integer, List<LocalDate[]>> r = DadosRH.periodosComRecibo(cn, de, ate);
            for (Object[] x : funcionarioENomeEDia) {
                if (DadosRH.temRecibo(r, (Integer) x[0], (LocalDate) x[2])) {
                    nomes.add((String) x[1]);
                }
            }
        } catch (Exception e) {
            throw UiRH.falha(e);
        }
        return nomes.isEmpty() || ComponentesWeb.confirmarOperacao(this, "Recibo já processado", avisoRecibo(nomes));
    }

    private boolean aceitaComRecibo(java.util.Collection<Integer> idsFaltas) {
        List<Object[]> l = new ArrayList<>();
        for (DadosRH.Falta f : faltas) {
            if (idsFaltas.contains(f.id)) {
                l.add(new Object[]{f.idFuncionario, f.funcionario, f.data});
            }
        }
        return aceitaComRecibo(l);
    }

    /** Caixa de marcar desenhada (a do sistema não acompanha a cor da linha). */
    private static final class IconeCaixa implements javax.swing.Icon {

        private final boolean marcada;

        IconeCaixa(boolean marcada) {
            this.marcada = marcada;
        }

        @Override
        public void paintIcon(java.awt.Component c, java.awt.Graphics g, int x, int y) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(java.awt.Color.WHITE);
            g2.fillRoundRect(x, y, 15, 15, 5, 5);
            g2.setColor(marcada ? java.awt.Color.WHITE : ComponentesWeb.TEXTO_SUAVE);
            g2.drawRoundRect(x, y, 15, 15, 5, 5);
            if (marcada) {
                g2.setColor(ComponentesWeb.AZUL);
                g2.setStroke(new java.awt.BasicStroke(2f));
                g2.drawPolyline(new int[]{x + 3, x + 7, x + 12}, new int[]{y + 8, y + 12, y + 4}, 3);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 16;
        }

        @Override
        public int getIconHeight() {
            return 16;
        }
    }

    static javax.swing.event.DocumentListener documento(Runnable r) {
        return new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                r.run();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                r.run();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
            }
        };
    }

    private void carregar() {
        try (Connection cn = DadosRH.ligacao()) {
            funcionarios = DadosRH.funcionarios(cn, true);
            tipos = DadosRH.tiposFalta(cn, true);
        } catch (Exception e) {
            UiRH.erro(this, e);
        }
        cbTipo.setModel(new javax.swing.DefaultComboBoxModel<>(tipos.toArray(new DadosRH.TipoFalta[0])));
        for (DadosRH.TipoFalta t : tipos) {
            if ("FI".equals(t.codigo)) {
                cbTipo.setSelectedItem(t); // por omissão, o caso normal e não o primeiro da ordem alfabética
            }
        }
        List<DadosRH.Funcionario> antes = new ArrayList<>(escolhidos);
        escolhidos.clear();
        for (DadosRH.Funcionario f : funcionarios) {
            for (DadosRH.Funcionario a : antes) {
                if (a.id == f.id) {
                    escolhidos.add(f);
                }
            }
        }
        filtrarFuncionarios();
        resumo();
        if (mesActual < 0) {
            mudarMes();
        } else {
            actualizarTudo();
        }
    }

    private void filtrarFuncionarios() {
        String q = UiRH.normalizar(pesquisaFunc.getText());
        mFunc.clear();
        for (DadosRH.Funcionario f : funcionarios) {
            if (q.isEmpty() || UiRH.normalizar(f.rotulo() + " " + f.departamento).contains(q)) {
                mFunc.addElement(f);
            }
        }
    }

    private List<LocalDate> dias() {
        LocalDate de = UiRH.data(dDe.getDate()), ate = UiRH.data(dAte.getDate());
        if (de == null || ate == null || ate.isBefore(de)) {
            return new ArrayList<>();
        }
        if (chTodosDias.isSelected()) {
            List<LocalDate> l = new ArrayList<>();
            for (LocalDate d = de; !d.isAfter(ate); d = d.plusDays(1)) {
                l.add(d);
            }
            return l;
        }
        Map<LocalDate, String> feriados = new LinkedHashMap<>();
        for (int a = de.getYear(); a <= ate.getYear(); a++) {
            feriados.putAll(DadosRH.feriados(a)); // em memória: isto corre a cada clique
        }
        return CalendarioRH.diasUteis(de, ate, feriados);
    }

    private void resumo() {
        int n = escolhidos.size();
        int d = dias().size();
        StringBuilder nomes = new StringBuilder();
        int k = 0;
        for (DadosRH.Funcionario f : escolhidos) {
            if (k++ == 4) {
                nomes.append(" e mais ").append(n - 4);
                break;
            }
            nomes.append(k == 1 ? "" : ", ").append(f.nome.replace("&", "&amp;").replace("<", "&lt;"));
        }
        String tipoDia = chTodosDias.isSelected() ? (d == 1 ? " dia" : " dias") : d == 1 ? " dia útil" : " dias úteis";
        lbResumo.setText(n == 0 ? "Escolha os funcionários na lista" : "<html><b>" + nomes + "</b><br>" + n + (n == 1 ? " funcionário" : " funcionários")
                + " × " + d + tipoDia + (rbHoras.isSelected() ? " de " + UiRH.horas(((Number) spHoras.getValue()).doubleValue()) : "") + "</html>");
    }

    private void registar() {
        List<DadosRH.Funcionario> sel = new ArrayList<>(escolhidos);
        DadosRH.TipoFalta tipo = (DadosRH.TipoFalta) cbTipo.getSelectedItem();
        List<LocalDate> dias = dias();
        if (sel.isEmpty()) {
            UiRH.aviso(this, "Escolha pelo menos um funcionário.");
            return;
        }
        if (tipo == null) {
            UiRH.aviso(this, "Escolha o tipo de falta.");
            return;
        }
        if (dias.isEmpty()) {
            UiRH.aviso(this, "O intervalo não tem dias úteis. Para quem trabalha por turnos, marque \"Contar também fins de semana e feriados\".");
            return;
        }
        double horas = rbDia.isSelected() ? UiRH.DIA_HORAS : ((Number) spHoras.getValue()).doubleValue();
        List<Integer> ids = new ArrayList<>();
        for (DadosRH.Funcionario f : sel) {
            ids.add(f.id);
        }
        List<Object[]> quem = new ArrayList<>();
        for (DadosRH.Funcionario f : sel) {
            for (LocalDate d : dias) {
                quem.add(new Object[]{f.id, f.nome, d});
            }
        }
        if (!prepararFolha() || !aceitaComRecibo(quem)) {
            return;
        }
        try (Connection cn = DadosRH.ligacao()) {
            int n = DadosRH.registarFaltas(cn, ids, dias, horas, tipo, txtObs.getText().trim());
            int saltadas = ids.size() * dias.size() - n;
            UiRH.info(this, n + (n == 1 ? " falta registada." : " faltas registadas.")
                    + (saltadas > 0 ? "\n" + saltadas + " já estavam registadas e não foram repetidas." : ""));
            txtObs.setText("");
            limparEscolhidos();
            folha.recarregar();
            cbMes.setSelectedIndex(indicePeriodo(dias.get(0)));
            carregarFaltas();
        } catch (Exception e) {
            UiRH.erro(this, e);
        }
    }

    private int indicePeriodo(LocalDate d) {
        for (int i = 0; i < periodos.size(); i++) {
            if (!d.isBefore(periodos.get(i)[0]) && !d.isAfter(periodos.get(i)[1])) {
                return i;
            }
        }
        return Math.max(0, cbMes.getSelectedIndex());
    }

    private void carregarFaltas() {
        int i = Math.max(0, cbMes.getSelectedIndex());
        if (periodos.isEmpty()) {
            return;
        }
        faltas.clear();
        try (Connection cn = DadosRH.ligacao()) {
            faltas.addAll(DadosRH.faltas(cn, periodos.get(i)[0], periodos.get(i)[1], null));
        } catch (Exception e) {
            UiRH.erro(this, e);
        }
        mostrar();
    }

    private final List<DadosRH.Falta> visiveis = new ArrayList<>();

    private void mostrar() {
        String q = UiRH.normalizar(filtro.getText());
        int estado = cbEstado.getSelectedIndex();
        modelo.setRowCount(0);
        visiveis.clear();
        double total = 0, inj = 0, just = 0;
        for (DadosRH.Falta f : faltas) {
            if (estado == 1 && f.justificada || estado == 2 && !f.justificada) {
                continue;
            }
            if (!q.isEmpty() && !UiRH.normalizar(f.numero + " " + f.funcionario + " " + f.departamento + " " + f.tipo).contains(q)) {
                continue;
            }
            visiveis.add(f);
            total += f.horas;
            if (f.justificada) {
                just += f.horas;
            } else {
                inj += f.horas;
            }
            modelo.addRow(new Object[]{UiRH.data(f.data), f.numero, f.funcionario, f.departamento, f.tipo, UiRH.horas(f.horas),
                f.justificada ? "Justificada" : "Injustificada", f.justificada && !f.justificacao.isEmpty() ? f.justificacao : f.descricao});
        }
        kTotal.setValor(UiRH.horas(total), visiveis.size() + " registos");
        kInj.setValor(UiRH.horas(inj), "descontam no salário");
        kJust.setValor(UiRH.horas(just), "não descontam");
    }

    private List<Integer> seleccionadas() {
        List<Integer> l = new ArrayList<>();
        for (int i : UiRH.linhas(tabela)) {
            l.add(visiveis.get(i).id);
        }
        if (l.isEmpty()) {
            UiRH.aviso(this, "Seleccione uma ou mais faltas na lista.");
        }
        return l;
    }

    private void justificar() {
        List<Integer> ids = seleccionadas();
        if (ids.isEmpty() || !prepararFolha() || !aceitaComRecibo(ids)) {
            return;
        }
        List<DadosRH.TipoFalta> justificadas = new ArrayList<>();
        for (DadosRH.TipoFalta t : tipos) {
            if (t.justificada) {
                justificadas.add(t);
            }
        }
        JComboBox<DadosRH.TipoFalta> cb = new JComboBox<>(justificadas.toArray(new DadosRH.TipoFalta[0]));
        JTextField motivo = new JTextField();
        JPanel p = FormularioWeb.pilha(8, ComponentesWeb.campo("Motivo (tipo)", cb), ComponentesWeb.campo("Documento / nota (opcional)", motivo));
        p.setPreferredSize(new Dimension(420, 120));
        if (util.ui.Mensagem.showConfirmDialog(this, p, "Justificar " + ids.size() + (ids.size() == 1 ? " falta" : " faltas"),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION || cb.getSelectedItem() == null) {
            return;
        }
        try (Connection cn = DadosRH.ligacao()) {
            DadosRH.justificar(cn, ids, (DadosRH.TipoFalta) cb.getSelectedItem(), motivo.getText());
            actualizarTudo();
        } catch (Exception e) {
            UiRH.erro(this, e);
        }
    }

    /** Corrige uma falta sem ter de a eliminar e marcar outra vez. */
    private void alterar() {
        List<Integer> ids = seleccionadas();
        if (ids.isEmpty()) {
            return;
        }
        if (ids.size() > 1) {
            UiRH.aviso(this, "Seleccione só uma falta para alterar.");
            return;
        }
        DadosRH.Falta f = null;
        for (DadosRH.Falta x : faltas) {
            f = x.id == ids.get(0) ? x : f;
        }
        if (!prepararFolha() || !aceitaComRecibo(ids)) {
            return;
        }
        com.toedter.calendar.JDateChooser dia = UiRH.escolhaData(f.data);
        JSpinner horas = new JSpinner(new SpinnerNumberModel(Math.max(0.5, f.horas), 0.5, Math.max(UiRH.DIA_HORAS, f.horas), 0.5));
        FormularioWeb.spinner(horas);
        JComboBox<DadosRH.TipoFalta> tipo = new JComboBox<>(tipos.toArray(new DadosRH.TipoFalta[0]));
        FormularioWeb.combo(tipo);
        tipo.setSelectedIndex(-1);
        for (DadosRH.TipoFalta t : tipos) {
            if (t.id == f.idTipo || f.idTipo == 0 && t.codigo.equals("FI") && !f.justificada) {
                tipo.setSelectedItem(t);
            }
        }
        JTextField obs = new JTextField(f.descricao), nota = new JTextField(f.justificacao);
        FormularioWeb.campoTexto(obs, nota);
        JPanel p = FormularioWeb.pilha(8, FormularioWeb.grelha(150, 2, ComponentesWeb.campo("Dia", dia), ComponentesWeb.campo("Horas (8 = dia inteiro)", horas)),
                ComponentesWeb.campo("Tipo", tipo), ComponentesWeb.campo("Observação", obs), ComponentesWeb.campo("Documento / nota da justificação", nota));
        JDialog[] d = new JDialog[1];
        DadosRH.Falta falta = f;
        JButton ok = UiRH.botao("Gravar", ComponentesWeb.Variante.SUCESSO, null, () -> {
            DadosRH.TipoFalta t = (DadosRH.TipoFalta) tipo.getSelectedItem();
            LocalDate novo = UiRH.data(dia.getDate());
            if (t == null || novo == null) {
                UiRH.aviso(d[0], t == null ? "Escolha o tipo de falta." : "Escolha o dia.");
                return;
            }
            DadosRH.Falta x = new DadosRH.Falta();
            x.id = falta.id;
            x.idFuncionario = falta.idFuncionario;
            x.funcionario = falta.funcionario;
            x.data = novo;
            x.horas = ((Number) horas.getValue()).doubleValue();
            x.idTipo = t.id;
            x.tipo = t.designacao;
            x.justificada = t.justificada;
            x.descricao = obs.getText().trim();
            // a nota automática (nome do tipo) acompanha a mudança de tipo
            x.justificacao = nota.getText().equals(falta.justificacao) && t.id != falta.idTipo ? "" : nota.getText();
            try (Connection cn = DadosRH.ligacao()) {
                DadosRH.alterarFalta(cn, x);
            } catch (Exception e) {
                throw UiRH.falha(e);
            }
            d[0].dispose();
            actualizarTudo();
        });
        d[0] = UiRH.dialogo(this, "Alterar falta — " + f.funcionario, p, new javax.swing.JLabel(), 480, 380, ok,
                UiRH.botao("Cancelar", ComponentesWeb.Variante.PERIGO, null, () -> d[0].dispose()));
        d[0].setVisible(true);
    }

    private void eliminar() {
        List<Integer> ids = seleccionadas();
        if (ids.isEmpty() || !prepararFolha() || !aceitaComRecibo(ids) || !ComponentesWeb.confirmarOperacao(this, "Eliminar faltas",
                "Apagar " + ids.size() + (ids.size() == 1 ? " falta" : " faltas") + " (registo errado).")) {
            return;
        }
        try (Connection cn = DadosRH.ligacao()) {
            DadosRH.eliminarFaltas(cn, ids);
            actualizarTudo();
        } catch (Exception e) {
            UiRH.erro(this, e);
        }
    }

    /** Tabela dos tipos de falta: código, designação, justificada, remunerada, activo. */
    private void editarTipos() {
        if (!prepararFolha()) {
            return;
        }
        DefaultTableModel m = new DefaultTableModel(new String[]{"Código", "Designação", "Justificada", "Remunerada", "Activo"}, 0) {
            @Override
            public Class<?> getColumnClass(int c) {
                return c >= 2 ? Boolean.class : String.class;
            }
        };
        List<DadosRH.TipoFalta> lista;
        try (Connection cn = DadosRH.ligacao()) {
            lista = DadosRH.tiposFalta(cn, false);
        } catch (Exception e) {
            UiRH.erro(this, e);
            return;
        }
        for (DadosRH.TipoFalta t : lista) {
            m.addRow(new Object[]{t.codigo, t.designacao, t.justificada, t.remunerada, t.activo});
        }
        JTable t = new JTable(m);
        comercial.caixa.UiCaixa.tabela(t, new int[]{70, 300, 90, 90, 70}, ComponentesWeb.AZUL);
        JDialog d = new JDialog(this, "Tipos de falta", true);
        JButton novo = UiRH.botao("Novo tipo", ComponentesWeb.Variante.SECUNDARIO, null, () -> m.addRow(new Object[]{"", "", true, false, true}));
        JButton gravar = UiRH.botao("Gravar", ComponentesWeb.Variante.SUCESSO, null, () -> {
            if (t.isEditing()) {
                t.getCellEditor().stopCellEditing();
            }
            try (Connection cn = DadosRH.ligacao()) {
                for (int i = 0; i < m.getRowCount(); i++) {
                    String cod = String.valueOf(m.getValueAt(i, 0)).trim(), des = String.valueOf(m.getValueAt(i, 1)).trim();
                    if (cod.isEmpty() || des.isEmpty()) {
                        continue;
                    }
                    DadosRH.TipoFalta tf = i < lista.size() ? lista.get(i) : new DadosRH.TipoFalta();
                    tf.codigo = cod.toUpperCase(UiRH.PT);
                    tf.designacao = des;
                    tf.justificada = Boolean.TRUE.equals(m.getValueAt(i, 2));
                    tf.remunerada = Boolean.TRUE.equals(m.getValueAt(i, 3));
                    tf.activo = Boolean.TRUE.equals(m.getValueAt(i, 4));
                    DadosRH.gravarTipoFalta(cn, tf);
                }
            } catch (Exception e) {
                throw UiRH.falha(e);
            }
            d.dispose();
            carregar();
        });
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(ComponentesWeb.FUNDO_PAGINA);
        p.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 14, 14, 14));
        p.add(FormularioWeb.dica("Justificada = não desconta no salário. Desactive em vez de apagar os que já foram usados."), BorderLayout.NORTH);
        p.add(UiRH.rolagem(t), BorderLayout.CENTER);
        p.add(UiRH.linha(novo, gravar, UiRH.botao("Fechar", ComponentesWeb.Variante.PERIGO, null, d::dispose)), BorderLayout.SOUTH);
        d.setContentPane(p);
        d.setSize(720, 460);
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }
}
