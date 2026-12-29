package rh.web;

import java.awt.BorderLayout;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import util.ui.ComponentesWeb;
import util.ui.FormularioWeb;

/** Lista de funcionários à medida: escolhem-se as colunas e exporta-se para Excel. */
public class ListaMedidaWeb extends JFrame {

    private static final String[][] COLUNAS = {
        {"Nº", "f.numero_funcionario"}, {"Nome", "f.nome"}, {"Telefone", "COALESCE(NULLIF(f.telefone, ''), f.telefone_1)"}, {"Morada", "f.morada"},
        {"Sexo", "f.sexo"}, {"Nascimento", "DATE_FORMAT(f.data_nascimento, '%d/%m/%Y')"}, {"Função", "fn.designacao"}, {"Departamento", "d.designacao"},
        {"Habilitações", "g.designacao"}, {"Especialidade", "e.designacao"}, {"Regime", "m.designacao"}, {"Documento", "f.ndocID"}, {"NIF", "f.nif"},
        {"Nº INSS", "f.n_seguranca_social"}, {"Admissão", "DATE_FORMAT(COALESCE(f.data_contrato, f.data_inicio_contrato), '%d/%m/%Y')"},
        {"Contrato", "f.tipo_contrato"}, {"Fim do contrato", "DATE_FORMAT(f.data_fim_contrato, '%d/%m/%Y')"},
        {"Salário base", "(SELECT s.valor_tempo FROM tb_salario s WHERE s.idFuncionarioFK = f.idFuncionario ORDER BY s.idSalarioFK DESC LIMIT 1)"},
        {"IBAN", "(SELECT c.iban FROM tb_conta c WHERE c.idFuncionarioFK = f.idFuncionario ORDER BY c.idContaPK LIMIT 1)"}};

    private final JCheckBox[] caixas = new JCheckBox[COLUNAS.length];
    private final JCheckBox soActivos = new JCheckBox("Só funcionários activos", true);
    private final JTable tabela = UiRH.tabela(UiRH.modelo());
    private final JLabel estado = FormularioWeb.dica(" ");

    public ListaMedidaWeb() {
        for (int i = 0; i < caixas.length; i++) {
            caixas[i] = new JCheckBox(COLUNAS[i][0], i < 3 || i == 6 || i == 7);
        }
        for (JCheckBox c : caixas) {
            preparar(c);
        }
        preparar(soActivos);
        tabela.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JPanel lista = ComponentesWeb.transparente(new BorderLayout());
        lista.add(UiRH.rolagem(tabela), BorderLayout.CENTER);
        JButton excel = UiRH.botao("Exportar para Excel", ComponentesWeb.Variante.SUCESSO, null,
                () -> UiRH.exportarExcel(this, tabela, "Lista de funcionários"));
        UiRH.janela(this, "Lista à Medida", "Escolha as colunas e exporte para Excel", null,
                UiRH.bloco(FormularioWeb.cartao("Colunas", ComponentesWeb.AZUL_VIVO, FormularioWeb.pilha(8,
                        FormularioWeb.grelha(140, 7, caixas), soActivos)), FormularioWeb.cartao("Funcionários", UiRH.COR_RH, lista)),
                estado, excel, UiRH.sair(this));
        carregar();
    }

    private void preparar(JCheckBox c) {
        c.setOpaque(false);
        c.setFont(util.ui.EstiloUI.FONTE.deriveFont(13f));
        c.addActionListener(e -> carregar());
    }

    private void carregar() {
        List<String> nomes = new ArrayList<>(), campos = new ArrayList<>();
        for (int i = 0; i < caixas.length; i++) {
            if (caixas[i].isSelected()) {
                nomes.add(COLUNAS[i][0]);
                campos.add(COLUNAS[i][1]);
            }
        }
        DefaultTableModel m = UiRH.modelo(nomes.toArray(new String[0]));
        if (!nomes.isEmpty()) {
            try (Connection cn = DadosRH.ligacao(); Statement st = cn.createStatement(); ResultSet rs = st.executeQuery("SELECT " + String.join(", ", campos)
                    + " FROM tb_funcionario f LEFT JOIN tb_funcao fn ON fn.pk_funcao = f.fk_funcao LEFT JOIN tb_departamento d ON d.pk_departamento = f.fk_departamento"
                    + " LEFT JOIN tb_grau_academico g ON g.pk_grau_academico = f.fk_grau_academico LEFT JOIN tb_especialidade e ON e.pk_especialidade = f.fk_especialidade"
                    + " LEFT JOIN modalidade m ON m.pk_modalidade = f.fk_modalidade"
                    + (soActivos.isSelected() ? " WHERE COALESCE(f.activo, 1) = 1 AND COALESCE(f.idStatusFK, 1) <> 2 AND COALESCE(f.conta_fechada, 0) = 0" : "") + " ORDER BY f.nome")) {
                while (rs.next()) {
                    Object[] l = new Object[nomes.size()];
                    for (int i = 0; i < l.length; i++) {
                        l[i] = "Salário base".equals(nomes.get(i)) ? (Object) java.math.BigDecimal.valueOf(rs.getDouble(i + 1)) : DadosRH.t(rs.getString(i + 1));
                    }
                    m.addRow(l);
                }
            } catch (Exception e) {
                UiRH.erro(this, e);
            }
        }
        tabela.setModel(m);
        for (int i = 0; i < nomes.size(); i++) {
            String n = nomes.get(i);
            tabela.getColumnModel().getColumn(i).setPreferredWidth(n.equals("Nome") || n.equals("Morada") || n.equals("IBAN") ? 230 : n.equals("Nº") || n.equals("Sexo") ? 80 : 140);
            if ("Salário base".equals(n)) {
                tabela.getColumnModel().getColumn(i).setCellRenderer(new comercial.caixa.UiCaixa.RendererValor(false));
            }
        }
        estado.setText(m.getRowCount() + (m.getRowCount() == 1 ? " funcionário" : " funcionários") + "  ·  " + nomes.size() + " colunas");
    }
}
