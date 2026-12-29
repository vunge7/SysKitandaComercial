package rh.web;

import java.awt.BorderLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import util.ui.ComponentesWeb;
import util.ui.FormularioWeb;

/** Departamentos, funções, habilitações, especialidades e regimes de trabalho, num só ecrã. */
public class TabelasWeb extends JFrame {

    private static final DadosFicha.Tabela[] TABELAS = {DadosFicha.Tabela.DEPARTAMENTO, DadosFicha.Tabela.FUNCAO, DadosFicha.Tabela.GRAU,
        DadosFicha.Tabela.ESPECIALIDADE, DadosFicha.Tabela.REGIME};
    private static final String[] NOMES = {"Departamentos", "Funções", "Habilitações", "Especialidades", "Regimes de trabalho"};
    private static final String[] CHAVES = {"fk_departamento", "fk_funcao", "fk_grau_academico", "fk_especialidade", "fk_modalidade"};

    private final JToggleButton[] rb = new JToggleButton[TABELAS.length];
    private final DefaultTableModel modelo = UiRH.modelo("Designação", "Dias úteis", "Funcionários");
    private final JTable tabela = UiRH.tabela(modelo, 360, 110, 120);
    private final JTextField nome = new JTextField();
    private final JSpinner dias = new JSpinner(new SpinnerNumberModel(22, 1, 31, 1));
    private final JPanel campoDias = ComponentesWeb.campo("Dias úteis por mês", dias);
    private final JLabel estado = FormularioWeb.dica(" ");
    private final List<Integer> ids = new ArrayList<>();
    private int qual, id;

    public TabelasWeb() {
        FormularioWeb.campoTexto(nome);
        FormularioWeb.spinner(dias);
        ButtonGroup g = new ButtonGroup();
        for (int i = 0; i < rb.length; i++) {
            int n = i;
            rb[i] = new JToggleButton(NOMES[i], i == 0);
            g.add(rb[i]);
            rb[i].addActionListener(e -> {
                qual = n;
                novo();
                carregar();
            });
        }
        tabela.getSelectionModel().addListSelectionListener(e -> {
            int l = UiRH.linha(tabela);
            if (!e.getValueIsAdjusting() && l >= 0 && l < ids.size()) {
                id = ids.get(l);
                nome.setText((String) modelo.getValueAt(l, 0));
                Object d = modelo.getValueAt(l, 1);
                dias.setValue(d instanceof Number ? Math.max(1, Math.min(31, ((Number) d).intValue())) : 22);
                estado.setText("A alterar \"" + nome.getText() + "\"");
            }
        });
        JButton novo = UiRH.botao("Novo", ComponentesWeb.Variante.SECUNDARIO, "Limpar para acrescentar", () -> {
            novo();
            nome.requestFocusInWindow();
        });
        JButton gravar = UiRH.botao("Gravar", ComponentesWeb.Variante.SUCESSO, null, this::gravar);
        JButton eliminar = UiRH.botao("Eliminar", ComponentesWeb.Variante.PERIGO, "Só o que não estiver em uso", this::eliminar);
        getRootPane().setDefaultButton(gravar);

        JPanel topo = FormularioWeb.pilha(10,
                FormularioWeb.cartao("Tabela", ComponentesWeb.AZUL_VIVO, FormularioWeb.grelha(150, 5, pilulas())),
                FormularioWeb.cartao("Registo", ComponentesWeb.VERDE, FormularioWeb.pilha(6,
                        FormularioWeb.grelha(260, 2, ComponentesWeb.campo("Designação", nome), campoDias), estado)));
        JPanel lista = ComponentesWeb.transparente(new BorderLayout());
        lista.add(UiRH.rolagem(tabela), BorderLayout.CENTER);
        UiRH.janela(this, "Tabelas do RH", "O que aparece nas listas da ficha do funcionário", null,
                UiRH.bloco(topo, FormularioWeb.cartao("Registos", UiRH.COR_RH, lista)),
                FormularioWeb.dica("Carregue numa linha para a alterar"), novo, gravar, eliminar, UiRH.sair(this));
        FormularioWeb.ajustar(this, 980, 720, 600, 520);
        novo();
        carregar();
    }

    private java.awt.Component[] pilulas() {
        java.awt.Component[] c = new java.awt.Component[rb.length];
        for (int i = 0; i < rb.length; i++) {
            c[i] = FormularioWeb.pilulas(rb[i]);
        }
        return c;
    }

    private boolean regime() {
        return TABELAS[qual] == DadosFicha.Tabela.REGIME;
    }

    private void novo() {
        id = 0;
        tabela.clearSelection();
        nome.setText("");
        dias.setValue(22);
        campoDias.setVisible(regime());
        estado.setText("Registo novo em " + NOMES[qual]);
    }

    private void carregar() {
        DadosFicha.Tabela t = TABELAS[qual];
        modelo.setRowCount(0);
        ids.clear();
        try (Connection cn = DadosRH.ligacao(); Statement st = cn.createStatement(); ResultSet rs = st.executeQuery("SELECT t." + t.chave + ", t." + t.nome + ", "
                + (regime() ? "t.dias_uteis_trabalho" : "NULL") + ", (SELECT COUNT(*) FROM tb_funcionario f WHERE f." + CHAVES[qual] + " = t." + t.chave + ")"
                + " FROM " + t.tabela + " t ORDER BY 2")) {
            while (rs.next()) {
                ids.add(rs.getInt(1));
                modelo.addRow(new Object[]{DadosRH.t(rs.getString(2)), regime() ? (Object) rs.getInt(3) : "", rs.getInt(4)});
            }
        } catch (Exception e) {
            UiRH.erro(this, e);
        }
        javax.swing.table.TableColumn c = tabela.getColumnModel().getColumn(1);
        c.setMinWidth(0);
        c.setMaxWidth(regime() ? 200 : 0);
        c.setPreferredWidth(regime() ? 110 : 0);
    }

    private void gravar() {
        DadosFicha.Tabela t = TABELAS[qual];
        String n = nome.getText().trim();
        if (n.isEmpty() || n.length() > 45) {
            UiRH.aviso(this, n.isEmpty() ? "Escreva a designação." : "A designação não pode passar de 45 letras.");
            return;
        }
        for (int i = 0; i < ids.size(); i++) {
            if (ids.get(i) != id && UiRH.normalizar((String) modelo.getValueAt(i, 0)).equals(UiRH.normalizar(n))) {
                UiRH.aviso(this, "\"" + n + "\" já existe.");
                return;
            }
        }
        String extra = regime() ? id == 0 ? ", dias_uteis_trabalho" : ", dias_uteis_trabalho = ?" : "";
        String sql = id == 0 ? "INSERT INTO " + t.tabela + " (" + t.nome + extra + ") VALUES (?" + (regime() ? ", ?" : "") + ")"
                : "UPDATE " + t.tabela + " SET " + t.nome + " = ?" + extra + " WHERE " + t.chave + " = ?";
        try (Connection cn = DadosRH.ligacao(); PreparedStatement ps = cn.prepareStatement(sql)) {
            int k = 1;
            ps.setString(k++, n);
            if (regime()) {
                ps.setInt(k++, (Integer) dias.getValue());
            }
            if (id != 0) {
                ps.setInt(k, id);
            }
            ps.executeUpdate();
        } catch (Exception e) {
            throw UiRH.falha(e);
        }
        novo();
        carregar();
        estado.setText("\"" + n + "\" gravado.");
    }

    private void eliminar() {
        int l = UiRH.linha(tabela);
        if (l < 0) {
            UiRH.aviso(this, "Seleccione o registo na lista.");
            return;
        }
        int uso = ((Number) modelo.getValueAt(l, 2)).intValue();
        if (uso > 0) {
            UiRH.aviso(this, "\"" + modelo.getValueAt(l, 0) + "\" está em " + uso + (uso == 1 ? " ficha" : " fichas") + " e não pode ser eliminado.");
            return;
        }
        if (!ComponentesWeb.confirmarOperacao(this, "Eliminar", "\"" + modelo.getValueAt(l, 0) + "\"")) {
            return;
        }
        try (Connection cn = DadosRH.ligacao(); PreparedStatement ps = cn.prepareStatement(
                "DELETE FROM " + TABELAS[qual].tabela + " WHERE " + TABELAS[qual].chave + " = ?")) {
            ps.setInt(1, ids.get(l));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw UiRH.falha(e);
        }
        novo();
        carregar();
    }
}
