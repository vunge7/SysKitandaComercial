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
import javax.swing.JTable;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import util.ui.ComponentesWeb;
import util.ui.FormularioWeb;

/** Remunerações, descontos e abonos de um funcionário num mês (entram no recibo desse mês). */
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
        mes.addActionListener(e -> carregar());
        ano.addActionListener(e -> carregar());
        tabela.getColumnModel().getColumn(2).setCellRenderer(new comercial.caixa.UiCaixa.RendererValor(false));

        JButton juntar = UiRH.botao("Adicionar", ComponentesWeb.Variante.SUCESSO, "Lançar no mês escolhido", this::juntar);
        JButton tirar = UiRH.botao("Remover", ComponentesWeb.Variante.PERIGO, "Apagar a linha seleccionada", this::tirar);
        JButton nomes = UiRH.botao("Nomes e INSS", ComponentesWeb.Variante.SECUNDARIO, "Mudar os nomes dos itens e se pagam INSS", () -> {
            TabelasRH.itensSalario(this);
            itens();
            carregar();
        });
        JButton faltas = UiRH.botao("Faltas", ComponentesWeb.Variante.SECUNDARIO, "Registar e justificar faltas", () -> {
            if (!UiRH.trazerParaFrente(FaltasWeb.class)) {
                new FaltasWeb(idUser).setVisible(true);
            }
        });
        JButton excel = UiRH.botao("Excel", ComponentesWeb.Variante.SECUNDARIO, "Exportar a lista", () -> UiRH.exportarExcel(this, tabela, "Outras operações"));

        JPanel topo = FormularioWeb.pilha(10,
                FormularioWeb.cartao("Funcionário e mês", ComponentesWeb.AZUL_VIVO, FormularioWeb.pilha(6,
                        FormularioWeb.grelha(220, 3, ComponentesWeb.campo("Funcionário (nº ou nome)", funcionario),
                                ComponentesWeb.campo("Mês", mes), ComponentesWeb.campo("Ano", ano)), estado)),
                FormularioWeb.grelha(170, 3, kRemuneracoes, kAbonos, kDescontos),
                FormularioWeb.cartao("Novo lançamento", ComponentesWeb.VERDE, FormularioWeb.pilha(6,
                        FormularioWeb.pilulas(rbRemuneracao, rbAbono, rbDesconto), FormularioWeb.grelha(170, 3,
                                ComponentesWeb.campo("Item", item), ComponentesWeb.campo("Valor (Kz)", valor), ComponentesWeb.campo(" ", UiRH.linha(juntar))))));
        JPanel lista = ComponentesWeb.transparente(new BorderLayout());
        lista.add(UiRH.rolagem(tabela), BorderLayout.CENTER);
        UiRH.janela(this, "Outras Operações", "Remunerações, abonos e descontos que entram no recibo do mês", null,
                UiRH.bloco(topo, FormularioWeb.cartao("Lançamentos do mês", UiRH.COR_RH, lista)),
                FormularioWeb.dica("Entram no recibo quando o mês for processado"), tirar, nomes, faltas, excel, UiRH.sair(this));
        FormularioWeb.ajustar(this, 1180, 860, 640, 520);
        itens();
        carregar();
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
        kRemuneracoes.setValor(UiRH.moeda(total[1]), "somam ao salário");
        kAbonos.setValor(UiRH.moeda(total[3]), "somam ao salário");
        kDescontos.setValor(UiRH.moeda(total[2]), "saem do salário");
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
        carregar();
    }

    private void tirar() {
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
        carregar();
    }
}
