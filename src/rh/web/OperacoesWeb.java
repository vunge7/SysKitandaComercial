package rh.web;

import java.awt.BorderLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import util.ui.ComponentesWeb;
import util.ui.FormularioWeb;

/**
 * Remunerações, descontos e abonos do mês (entram no recibo desse mês): uma
 * folha com todos os funcionários e um separador para lançar um a um.
 */
public class OperacoesWeb extends JFrame {

    private static final String[] TIPOS = {"", "Remuneração", "Desconto", "Abono"};

    private final int idUser;
    private final JComboBox<DadosRH.Funcionario> funcionario;
    private final JComboBox<String> mes = new JComboBox<>(), ano = new JComboBox<>();
    private final JToggleButton rbRemuneracao = new JToggleButton("Remuneração", true), rbAbono = new JToggleButton("Abono"),
            rbDesconto = new JToggleButton("Desconto");
    private final JComboBox<DadosFicha.Opcao> item = new JComboBox<>();
    private final JSpinner valor = new JSpinner(new SpinnerNumberModel(0d, 0d, 1e11, 1000d));
    private final DefaultTableModel modelo = UiRH.modelo("Tipo", "Item", "Valor (Kz)", "Data");
    private final JTable tabela = UiRH.tabela(modelo, 140, 280, 150, 120);
    private final List<Integer> ids = new ArrayList<>();
    private final ComponentesWeb.CartaoKpi kRemuneracoes = new ComponentesWeb.CartaoKpi("+", "Remunerações", ComponentesWeb.VERDE).compacto();
    private final ComponentesWeb.CartaoKpi kAbonos = new ComponentesWeb.CartaoKpi("A", "Abonos", ComponentesWeb.AZUL_VIVO).compacto();
    private final ComponentesWeb.CartaoKpi kDescontos = new ComponentesWeb.CartaoKpi("-", "Descontos", ComponentesWeb.VERMELHO).compacto();
    private final JLabel estado = FormularioWeb.dica("Escolha o funcionário para ver o que já foi lançado.");
    private boolean processado;
    private LocalDate de, ate;
    private final JLabel lbMes = FormularioWeb.dica(" ");
    private final JTabbedPane abas = new JTabbedPane();
    private final JButton gravarFolha = UiRH.botao("Gravar folha", ComponentesWeb.Variante.SUCESSO, "Grava os valores que mudaram", () -> guardarFolha());
    private final JButton desfazerFolha = UiRH.botao("Desfazer", ComponentesWeb.Variante.SECUNDARIO, "Volta ao que está gravado", null);
    private final JButton copiar = UiRH.botao("Copiar mês anterior", ComponentesWeb.Variante.SECUNDARIO, "Traz os valores do mês anterior para as casas vazias", this::copiarAnterior);
    private final FolhaValores folha;
    private int mesActual = -1;
    private Object anoActual;
    private boolean aMudar;

    public OperacoesWeb(int idUser) {
        this.idUser = idUser;
        List<DadosRH.Funcionario> todos = new ArrayList<>();
        try (Connection cn = DadosRH.ligacao()) {
            todos = DadosRH.funcionarios(cn, true);
            for (String a : PeriodosWeb.anos(cn)) {
                ano.addItem(a);
            }
            for (PeriodosWeb.Periodo p : PeriodosWeb.meses(cn, String.valueOf(LocalDate.now().getYear()))) {
                mes.addItem(p.nome);
            }
        } catch (Exception e) {
            UiRH.erro(this, e);
        }
        funcionario = UiRH.seletor(todos);
        FormularioWeb.combo(mes, ano, item);
        valor.setEditor(new JSpinner.NumberEditor(valor, "#,##0.00"));
        FormularioWeb.spinner(valor);
        ano.setSelectedItem(String.valueOf(LocalDate.now().getYear()));
        mes.setSelectedIndex(Math.min(mes.getItemCount(), LocalDate.now().getMonthValue()) - 1);
        ButtonGroup g = new ButtonGroup();
        for (JToggleButton b : new JToggleButton[]{rbRemuneracao, rbAbono, rbDesconto}) {
            g.add(b);
            b.addActionListener(e -> itens());
        }
        funcionario.addActionListener(e -> carregar());
        mes.addActionListener(e -> mudarMes());
        ano.addActionListener(e -> mudarMes());
        folha = new FolhaValores(this::botoesFolha, copiar);
        desfazerFolha.addActionListener(e -> folha.desfazer());
        tabela.getColumnModel().getColumn(2).setCellRenderer(new comercial.caixa.UiCaixa.RendererValor(false));

        JButton juntar = UiRH.botao("Adicionar", ComponentesWeb.Variante.SUCESSO, "Lançar no mês escolhido", this::juntar);
        JButton tirar = UiRH.botao("Remover", ComponentesWeb.Variante.PERIGO, "Apagar a linha seleccionada", this::tirar);
        JButton nomes = UiRH.botao("Nomes e INSS", ComponentesWeb.Variante.SECUNDARIO, "Mudar os nomes dos itens e se pagam INSS", () -> {
            if (folha.podeLargar(this::guardarFolha)) {
                TabelasRH.itensSalario(this);
                itens();
                actualizarTudo();
            }
        });
        JButton faltas = UiRH.botao("Faltas", ComponentesWeb.Variante.SECUNDARIO, "Registar e justificar faltas", () -> {
            if (!UiRH.trazerParaFrente(FaltasWeb.class)) {
                new FaltasWeb(idUser).setVisible(true);
            }
        });
        JButton excel = UiRH.botao("Excel", ComponentesWeb.Variante.SECUNDARIO, "Exportar a lista", () -> UiRH.exportarExcel(this,
                abas.getSelectedIndex() == 0 ? folha.paraExcel() : tabela, "Outras operações " + mes.getSelectedItem() + " " + ano.getSelectedItem()));
        JButton sair = new JButton("Sair");
        FormularioWeb.botaoSair(sair, "Fechar esta janela");
        sair.addActionListener(e -> sair());

        JPanel topo = FormularioWeb.pilha(10,
                FormularioWeb.cartao("Funcionário", ComponentesWeb.AZUL_VIVO, FormularioWeb.pilha(6,
                        ComponentesWeb.campo("Funcionário (nº ou nome)", funcionario), estado)),
                FormularioWeb.cartao("Novo lançamento", ComponentesWeb.VERDE, FormularioWeb.pilha(6,
                        FormularioWeb.pilulas(rbRemuneracao, rbAbono, rbDesconto), FormularioWeb.grelha(170, 3,
                                ComponentesWeb.campo("Item", item), ComponentesWeb.campo("Valor (Kz)", valor), ComponentesWeb.campo(" ", UiRH.linha(juntar))))));
        JPanel lista = ComponentesWeb.transparente(new BorderLayout());
        lista.add(UiRH.rolagem(tabela), BorderLayout.CENTER);
        ComponentesWeb.abas(abas);
        abas.addTab("Folha do mês", FormularioWeb.cartao("Todos os funcionários", UiRH.COR_RH, folha));
        abas.addTab("Um funcionário", UiRH.bloco(topo, FormularioWeb.cartao("Lançamentos do mês", UiRH.COR_RH, lista)));
        JPanel cabeca = FormularioWeb.pilha(10,
                FormularioWeb.cartao("Mês do salário", ComponentesWeb.AZUL_VIVO, FormularioWeb.grelha(190, 3, mes, ano, lbMes)),
                FormularioWeb.grelha(170, 3, kRemuneracoes, kAbonos, kDescontos));
        Runnable separador = () -> {
            boolean naFolha = abas.getSelectedIndex() == 0;
            gravarFolha.setVisible(naFolha);
            desfazerFolha.setVisible(naFolha);
            tirar.setVisible(!naFolha);
            totais();
        };
        abas.addChangeListener(e -> separador.run());
        separador.run();
        UiRH.janela(this, "Outras Operações", "Remunerações, abonos e descontos que entram no recibo do mês", null,
                UiRH.bloco(cabeca, abas),
                FormularioWeb.dica("Entram no recibo quando o mês for processado"), gravarFolha, desfazerFolha, tirar, nomes, faltas, excel, sair);
        FormularioWeb.ajustar(this, 1360, 900, 640, 520);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                sair();
            }
        });
        itens();
        mudarMes();
    }

    private int grupo() {
        return rbRemuneracao.isSelected() ? 1 : rbDesconto.isSelected() ? 2 : 3;
    }

    private void itens() {
        item.removeAllItems();
        try (Connection cn = DadosRH.ligacao(); PreparedStatement ps = cn.prepareStatement(
                "SELECT pk_master_table, designcao FROM master_table WHERE fk_master_table = ? ORDER BY designcao")) {
            ps.setInt(1, grupo());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    item.addItem(new DadosFicha.Opcao(rs.getInt(1), DadosRH.t(rs.getString(2))));
                }
            }
        } catch (Exception e) {
            UiRH.erro(this, e);
        }
    }

    private YearMonth mesEscolhido() {
        return YearMonth.of(Integer.parseInt((String) ano.getSelectedItem()), mes.getSelectedIndex() + 1);
    }

    /** As datas do mês: as do período se já foi aberto, senão o mês do calendário. */
    static LocalDate[] intervalo(PeriodosWeb.Periodo p, YearMonth m) {
        LocalDate de = p != null && p.abertura != null ? p.abertura : m.atDay(1);
        LocalDate ate = p != null && p.fecho != null ? p.fecho : m.atEndOfMonth();
        return new LocalDate[]{de, ate.isBefore(de) ? de : ate};
    }

    /** A data do lançamento: hoje, se calhar dentro do mês; senão o dia mais próximo. */
    static LocalDate dataLancamento(LocalDate hoje, LocalDate de, LocalDate ate) {
        return hoje.isBefore(de) ? de : hoje.isAfter(ate) ? ate : hoje;
    }

    private void carregar() {
        DadosRH.Funcionario f = UiRH.escolhido(funcionario);
        modelo.setRowCount(0);
        ids.clear();
        double[] total = new double[4];
        if (f == null || ano.getSelectedItem() == null || mes.getSelectedIndex() < 0) {
            estado.setText("Escolha o funcionário para ver o que já foi lançado.");
            estado.setForeground(ComponentesWeb.TEXTO_SUAVE);
        } else {
            try (Connection cn = DadosRH.ligacao()) {
                PeriodosWeb.Periodo p = PeriodosWeb.meses(cn, (String) ano.getSelectedItem()).get(mes.getSelectedIndex());
                LocalDate[] i = intervalo(p, mesEscolhido());
                de = i[0];
                ate = i[1];
                processado = p.id != 0 && temRecibo(cn, f.id, p.id);
                estado.setText(f.funcao + (f.departamento.isEmpty() ? "" : "  ·  " + f.departamento) + "  ·  de " + UiRH.data(de) + " a " + UiRH.data(ate)
                        + (processado ? "  ·  O recibo deste mês já foi processado: o que lançar agora não entra nele." : ""));
                estado.setForeground(processado ? ComponentesWeb.VERMELHO : ComponentesWeb.TEXTO_SUAVE);
                try (PreparedStatement ps = cn.prepareStatement("SELECT i.pk_item_salario_extra, m.fk_master_table, m.designcao, i.valor, i.data_hora"
                        + " FROM item_salario_extra i JOIN master_table m ON m.pk_master_table = i.fk_master_table"
                        + " WHERE i.fk_tb_funcionario = ? AND DATE(i.data_hora) BETWEEN ? AND ? ORDER BY m.fk_master_table, m.designcao, i.pk_item_salario_extra")) {
                    ps.setInt(1, f.id);
                    ps.setDate(2, java.sql.Date.valueOf(de));
                    ps.setDate(3, java.sql.Date.valueOf(ate));
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            int g = rs.getInt(2);
                            if (g < 1 || g > 3) {
                                continue;
                            }
                            ids.add(rs.getInt(1));
                            total[g] += rs.getDouble(4);
                            modelo.addRow(new Object[]{TIPOS[g], DadosRH.t(rs.getString(3)), java.math.BigDecimal.valueOf(rs.getDouble(4)),
                                UiRH.data(DadosRH.data(rs.getDate(5)))});
                        }
                    }
                }
            } catch (Exception e) {
                UiRH.erro(this, e);
            }
        }
        totalFuncionario = total;
        totais();
    }

    private double[] totalFuncionario = new double[4];

    /** Os cartões seguem o separador: todos, na folha; um, no lançamento individual. */
    private void totais() {
        double[] t = totalFuncionario;
        boolean naFolha = abas.getSelectedIndex() == 0;
        if (naFolha) {
            t = new double[4];
            for (FolhaValores.Linha l : folha.linhas()) {
                for (int c = 0; c < l.agora.length; c++) {
                    t[grupos[c]] += l.agora[c];
                }
            }
        }
        String quem = naFolha ? " · todos" : " · este funcionário";
        kRemuneracoes.setValor(UiRH.moeda(t[1]), "somam ao salário" + quem);
        kAbonos.setValor(UiRH.moeda(t[3]), "somam ao salário" + quem);
        kDescontos.setValor(UiRH.moeda(t[2]), "saem do salário" + quem);
    }

    // ------------------------------------------------------------- folha do mês
    private int[] grupos = {};
    private PeriodosWeb.Periodo periodoFolha;
    private LocalDate deFolha, ateFolha;

    private void sair() {
        if (folha.podeLargar(this::guardarFolha)) {
            dispose();
        }
    }

    private void mudarMes() {
        if (aMudar || ano.getSelectedItem() == null || mes.getSelectedIndex() < 0
                || mes.getSelectedIndex() == mesActual && ano.getSelectedItem().equals(anoActual)) {
            return;
        }
        if (mesActual >= 0 && !folha.podeLargar(this::guardarFolha)) {
            aMudar = true;
            mes.setSelectedIndex(mesActual);
            ano.setSelectedItem(anoActual);
            aMudar = false;
            return;
        }
        mesActual = mes.getSelectedIndex();
        anoActual = ano.getSelectedItem();
        actualizarTudo();
    }

    private void actualizarTudo() {
        UiRH.executar(this, this::carregarFolha);
        carregar();
    }

    private void botoesFolha() {
        boolean ha = folha != null && folha.pendentes() > 0;
        gravarFolha.setEnabled(ha);
        desfazerFolha.setEnabled(ha);
        if (folha != null) {
            totais();
        }
    }

    /** Quanto tem cada um em cada item nesse intervalo ("funcionário|item"). */
    private static java.util.Map<String, Double> lancado(Connection cn, LocalDate de, LocalDate ate) throws SQLException {
        java.util.Map<String, Double> m = new java.util.HashMap<>();
        try (PreparedStatement ps = cn.prepareStatement("SELECT fk_tb_funcionario, fk_master_table, SUM(valor) FROM item_salario_extra"
                + " WHERE DATE(data_hora) BETWEEN ? AND ? GROUP BY fk_tb_funcionario, fk_master_table")) {
            ps.setDate(1, java.sql.Date.valueOf(de));
            ps.setDate(2, java.sql.Date.valueOf(ate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    m.put(rs.getInt(1) + "|" + rs.getInt(2), rs.getDouble(3));
                }
            }
        }
        return m;
    }

    private static java.util.Set<Integer> comRecibo(Connection cn, PeriodosWeb.Periodo p) throws SQLException {
        java.util.Set<Integer> s = new java.util.HashSet<>();
        if (p.id != 0) {
            try (PreparedStatement ps = cn.prepareStatement("SELECT fk_funcionario FROM recibo_rh WHERE fk_fecho_periodo = ?")) {
                ps.setInt(1, p.id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        s.add(rs.getInt(1));
                    }
                }
            }
        }
        return s;
    }

    private void carregarFolha() {
        try (Connection cn = DadosRH.ligacao()) {
            periodoFolha = PeriodosWeb.meses(cn, (String) ano.getSelectedItem()).get(mes.getSelectedIndex());
            LocalDate[] i = intervalo(periodoFolha, mesEscolhido());
            deFolha = i[0];
            ateFolha = i[1];
            List<FolhaValores.Coluna> cs = new ArrayList<>();
            List<Integer> gs = new ArrayList<>();
            java.awt.Color[] cores = {null, new java.awt.Color(22, 120, 66), new java.awt.Color(168, 40, 40), ComponentesWeb.AZUL_MEDIO};
            try (java.sql.Statement st = cn.createStatement(); ResultSet rs = st.executeQuery("SELECT pk_master_table, designcao, fk_master_table FROM master_table"
                    + " WHERE fk_master_table BETWEEN 1 AND 3 ORDER BY FIELD(fk_master_table, 1, 3, 2), pk_master_table")) {
                while (rs.next()) {
                    int g = rs.getInt(3);
                    gs.add(g);
                    cs.add(new FolhaValores.Coluna(rs.getInt(1), DadosRH.t(rs.getString(2)), g == 2 ? -1 : 1, cores[g]));
                }
            }
            java.util.Map<String, Double> valores = lancado(cn, deFolha, ateFolha);
            java.util.Set<Integer> feitos = comRecibo(cn, periodoFolha);
            List<FolhaValores.Linha> ls = new ArrayList<>();
            for (DadosRH.Funcionario f : DadosRH.funcionarios(cn, true)) {
                FolhaValores.Linha l = new FolhaValores.Linha(f, cs.size());
                for (int c = 0; c < cs.size(); c++) {
                    l.antes[c] = l.agora[c] = valores.getOrDefault(f.id + "|" + cs.get(c).id, 0d);
                }
                l.bloqueio = feitos.contains(f.id) ? "o recibo deste mês já está processado" : null;
                ls.add(l);
            }
            grupos = gs.stream().mapToInt(Integer::intValue).toArray();
            lbMes.setText("De " + UiRH.data(deFolha) + " a " + UiRH.data(ateFolha) + "  ·  " + periodoFolha.estado().toLowerCase(UiRH.PT)
                    + (feitos.isEmpty() ? "" : "  ·  " + feitos.size() + (feitos.size() == 1 ? " recibo feito" : " recibos feitos")));
            folha.mostrar(cs, ls);
        } catch (Exception e) {
            throw UiRH.falha(e);
        }
    }

    /** Traz o mês anterior para as casas vazias (nada fica gravado até "Gravar folha"). */
    private void copiarAnterior() {
        if (!folha.terminarEdicao()) {
            return;
        }
        YearMonth m = mesEscolhido().minusMonths(1);
        java.util.Map<String, Double> valores;
        try (Connection cn = DadosRH.ligacao()) {
            LocalDate[] i = intervalo(PeriodosWeb.meses(cn, String.valueOf(m.getYear())).get(m.getMonthValue() - 1), m);
            // se o mês de cá já foi aberto a meio do anterior, esses dias são deste e não se copiam duas vezes
            valores = lancado(cn, i[0], !i[1].isBefore(deFolha) ? deFolha.minusDays(1) : i[1]);
        } catch (Exception e) {
            throw UiRH.falha(e);
        }
        int n = 0;
        for (FolhaValores.Linha l : folha.linhas()) {
            for (int c = 0; c < l.agora.length; c++) {
                double v = valores.getOrDefault(l.f.id + "|" + folha.colunas().get(c).id, 0d);
                if (l.bloqueio == null && l.agora[c] == 0 && v > 0) {
                    l.agora[c] = v;
                    n++;
                }
            }
        }
        folha.actualizar();
        folha.dizer(n == 0 ? "O mês anterior não tem lançamentos para copiar." : n + (n == 1 ? " valor copiado" : " valores copiados") + ". Confira e grave a folha.", null);
    }

    private boolean guardarFolha() {
        if (!folha.terminarEdicao()) {
            return false;
        }
        int n = folha.pendentes();
        if (n == 0) {
            return true;
        }
        try (Connection cn = DadosRH.ligacao()) {
            cn.setAutoCommit(false);
            try {
                java.util.Map<String, Double> actuais = lancado(cn, deFolha, ateFolha);
                java.util.Set<Integer> feitos = comRecibo(cn, periodoFolha);
                Timestamp quando = Timestamp.valueOf(dataLancamento(LocalDate.now(), deFolha, ateFolha).atStartOfDay());
                for (FolhaValores.Linha l : folha.linhas()) {
                    for (int c = 0; c < l.agora.length; c++) {
                        if (!l.mudou(c)) {
                            continue;
                        }
                        int item = folha.colunas().get(c).id;
                        if (feitos.contains(l.f.id) || Math.abs(actuais.getOrDefault(l.f.id + "|" + item, 0d) - l.antes[c]) > 0.004) {
                            throw new IllegalStateException((feitos.contains(l.f.id) ? "O recibo de " + l.f.nome + " foi processado entretanto."
                                    : folha.colunas().get(c).nome + " de " + l.f.nome + " foi alterado entretanto noutro computador.")
                                    + "\nNada foi gravado. Mude de mês e volte para actualizar a folha.");
                        }
                        DadosRH.executar(cn, "DELETE FROM item_salario_extra WHERE fk_tb_funcionario = ? AND fk_master_table = ? AND DATE(data_hora) BETWEEN ? AND ?",
                                l.f.id, item, java.sql.Date.valueOf(deFolha), java.sql.Date.valueOf(ateFolha));
                        if (l.agora[c] > 0) {
                            DadosRH.executar(cn, "INSERT INTO item_salario_extra (valor, data_hora, fk_master_table, fk_tb_funcionario, fk_tb_usuario) VALUES (?, ?, ?, ?, ?)",
                                    l.agora[c], quando, item, l.f.id, idUser);
                        }
                    }
                }
                cn.commit();
            } catch (Exception e) {
                cn.rollback();
                throw e;
            } finally {
                cn.setAutoCommit(true);
            }
        } catch (Exception e) {
            throw UiRH.falha(e);
        }
        actualizarTudo();
        folha.dizer("Folha gravada (" + n + (n == 1 ? " valor)." : " valores)."), ComponentesWeb.VERDE.darker());
        return true;
    }

    private static boolean temRecibo(Connection cn, int idFuncionario, int idPeriodo) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("SELECT COUNT(*) FROM recibo_rh WHERE fk_funcionario = ? AND fk_fecho_periodo = ?")) {
            ps.setInt(1, idFuncionario);
            ps.setInt(2, idPeriodo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private void juntar() {
        DadosRH.Funcionario f = UiRH.escolhido(funcionario);
        DadosFicha.Opcao o = (DadosFicha.Opcao) item.getSelectedItem();
        double v = ((Number) valor.getValue()).doubleValue();
        if (f == null || o == null || v <= 0) {
            UiRH.aviso(this, f == null ? "Escolha o funcionário." : o == null ? "Escolha o item." : "Indique o valor.");
            return;
        }
        if (processado && !ComponentesWeb.confirmarOperacao(this, "Recibo já processado", "Este lançamento não entra no recibo de " + mes.getSelectedItem() + ".")) {
            return;
        }
        if (!folha.podeLargar(this::guardarFolha)) {
            return;
        }
        try (Connection cn = DadosRH.ligacao(); PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO item_salario_extra (valor, data_hora, fk_master_table, fk_tb_funcionario, fk_tb_usuario) VALUES (?, ?, ?, ?, ?)")) {
            ps.setDouble(1, v);
            ps.setTimestamp(2, Timestamp.valueOf(dataLancamento(LocalDate.now(), de, ate).atStartOfDay()));
            ps.setInt(3, o.id);
            ps.setInt(4, f.id);
            ps.setInt(5, idUser);
            ps.executeUpdate();
        } catch (Exception e) {
            throw UiRH.falha(e);
        }
        valor.setValue(0d);
        actualizarTudo();
    }

    private void tirar() {
        if (!folha.podeLargar(this::guardarFolha)) {
            return;
        }
        int l = UiRH.linha(tabela);
        if (l < 0) {
            UiRH.aviso(this, "Seleccione o lançamento na lista.");
            return;
        }
        if (!ComponentesWeb.confirmarOperacao(this, "Remover lançamento", modelo.getValueAt(l, 1) + ": " + UiRH.moeda(((Number) modelo.getValueAt(l, 2)).doubleValue()) + " Kz")) {
            return;
        }
        try (Connection cn = DadosRH.ligacao(); PreparedStatement ps = cn.prepareStatement("DELETE FROM item_salario_extra WHERE pk_item_salario_extra = ?")) {
            ps.setInt(1, ids.get(l));
            ps.executeUpdate();
        } catch (Exception e) {
            throw UiRH.falha(e);
        }
        actualizarTudo();
    }
}
