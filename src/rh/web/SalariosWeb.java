package rh.web;

import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import util.ui.ComponentesWeb;
import util.ui.FormularioWeb;

/**
 * Salário base e subsídios de todos numa só folha: aumentos gerais ou por
 * departamento, com o custo antes e depois. Cada mudança fica em rh_alteracao
 * (quem, quando, de quanto para quanto e porquê).
 */
public class SalariosWeb extends JFrame {

    private final int idUser;
    private final ComponentesWeb.CartaoKpi kAntes = new ComponentesWeb.CartaoKpi("Kz", "Custo por mês, hoje", ComponentesWeb.AZUL_VIVO).compacto();
    private final ComponentesWeb.CartaoKpi kDepois = new ComponentesWeb.CartaoKpi("Kz", "Com as alterações", ComponentesWeb.ROXO).compacto();
    private final ComponentesWeb.CartaoKpi kDiferenca = new ComponentesWeb.CartaoKpi("+", "Diferença por mês", ComponentesWeb.VERDE).compacto();
    private final ComponentesWeb.CartaoKpi kPessoas = new ComponentesWeb.CartaoKpi(ComponentesWeb.CartaoKpi.PESSOA, "Pessoas com alteração", ComponentesWeb.LARANJA).compacto();
    private final JButton gravar = UiRH.botao("Gravar alterações", ComponentesWeb.Variante.SUCESSO, "Mostra o resumo antes de gravar", this::guardar);
    private final JButton desfazer = UiRH.botao("Desfazer", ComponentesWeb.Variante.SECUNDARIO, "Volta ao que está gravado", null);
    private final FolhaValores folha = new FolhaValores(this::totais);

    public SalariosWeb(int idUser) {
        this.idUser = idUser;
        desfazer.addActionListener(e -> folha.desfazer());
        JButton historico = UiRH.botao("Histórico", ComponentesWeb.Variante.SECUNDARIO, "Aumentos e alterações: quem, quando e porquê", this::historico);
        JButton excel = UiRH.botao("Excel", ComponentesWeb.Variante.SECUNDARIO, null, () -> UiRH.exportarExcel(this, folha.paraExcel(), "Salarios e subsidios"));
        JButton sair = new JButton("Sair");
        FormularioWeb.botaoSair(sair, "Fechar esta janela");
        sair.addActionListener(e -> sair());
        UiRH.janela(this, "Salários e Subsídios", "O que cada um ganha por mês, numa só folha", null,
                UiRH.bloco(FormularioWeb.grelha(170, 4, kAntes, kDepois, kDiferenca, kPessoas), FormularioWeb.cartao("Folha de salários", UiRH.COR_RH, folha)),
                FormularioWeb.dica("Vale para os meses ainda por processar"), gravar, desfazer, historico, excel, sair);
        FormularioWeb.ajustar(this, 1240, 860, 640, 520);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                sair();
            }
        });
        UiRH.executar(this, this::carregar);
    }

    private void sair() {
        if (folha.podeLargar(this::guardar2)) {
            dispose();
        }
    }

    private void carregar() {
        try (Connection cn = DadosRH.ligacao()) {
            List<FolhaValores.Coluna> cs = new ArrayList<>();
            cs.add(new FolhaValores.Coluna(0, "Salário base", 1, ComponentesWeb.AZUL));
            try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery("SELECT idSubsidios, descricao FROM tb_subsidios ORDER BY idSubsidios")) {
                while (rs.next()) {
                    cs.add(new FolhaValores.Coluna(rs.getInt(1), DadosRH.t(rs.getString(2)), 1, new Color(21, 101, 92)));
                }
            }
            Map<String, Double> subs = subsidios(cn);
            List<FolhaValores.Linha> ls = new ArrayList<>();
            for (DadosRH.Funcionario f : DadosRH.funcionarios(cn, true)) {
                FolhaValores.Linha l = new FolhaValores.Linha(f, cs.size());
                l.antes[0] = f.salario;
                for (int c = 1; c < cs.size(); c++) {
                    l.antes[c] = subs.getOrDefault(f.id + "|" + cs.get(c).id, 0d);
                }
                System.arraycopy(l.antes, 0, l.agora, 0, l.antes.length);
                ls.add(l);
            }
            folha.mostrar(cs, ls);
        } catch (Exception e) {
            throw UiRH.falha(e);
        }
    }

    private static Map<String, Double> subsidios(Connection cn) throws java.sql.SQLException {
        Map<String, Double> m = new HashMap<>();
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(
                "SELECT idFuncionarioFK, idSubsidioFK, SUM(valor_subsidio) FROM tb_item_subsidios_funcionario GROUP BY idFuncionarioFK, idSubsidioFK")) {
            while (rs.next()) {
                m.put(rs.getInt(1) + "|" + rs.getInt(2), rs.getDouble(3));
            }
        }
        return m;
    }

    private void totais() {
        double antes = 0, depois = 0;
        int pessoas = 0;
        for (FolhaValores.Linha l : folha.linhas()) {
            boolean mudou = false;
            for (int c = 0; c < l.antes.length; c++) {
                antes += l.antes[c];
                depois += l.agora[c];
                mudou |= l.mudou(c);
            }
            pessoas += mudou ? 1 : 0;
        }
        double dif = depois - antes;
        kAntes.setValor(UiRH.moeda(antes), "salário base + subsídios");
        kDepois.setValor(UiRH.moeda(depois), "sem o INSS da empresa");
        kDiferenca.setValor((dif > 0 ? "+" : "") + UiRH.moeda(dif), antes == 0 || dif == 0 ? "sem alteração" : String.format(UiRH.PT, "%+.1f%%", dif / antes * 100));
        kPessoas.setValor(String.valueOf(pessoas), pessoas == 0 ? "nada por gravar" : "por gravar");
        gravar.setEnabled(pessoas > 0);
        desfazer.setEnabled(pessoas > 0);
    }

    private void guardar() {
        guardar2();
    }

    /** Resumo, motivo e gravação; false se não ficou gravado. */
    private boolean guardar2() {
        if (!folha.terminarEdicao()) {
            return false;
        }
        int pessoas = 0, descem = 0;
        double dif = 0;
        for (FolhaValores.Linha l : folha.linhas()) {
            boolean mudou = false, desce = false;
            for (int c = 0; c < l.antes.length; c++) {
                mudou |= l.mudou(c);
                desce |= l.mudou(c) && l.agora[c] < l.antes[c];
                dif += l.agora[c] - l.antes[c];
            }
            pessoas += mudou ? 1 : 0;
            descem += desce ? 1 : 0;
        }
        if (pessoas == 0) {
            return true;
        }
        JTextField motivo = new JTextField();
        FormularioWeb.campoTexto(motivo);
        JPanel p = FormularioWeb.pilha(8,
                FormularioWeb.dica("<html><b>" + pessoas + (pessoas == 1 ? " pessoa muda" : " pessoas mudam") + "</b>, " + (dif < 0 ? "menos " : "mais ") + UiRH.moeda(Math.abs(dif))
                        + " Kz por mês." + (descem > 0 ? "<br><font color='#c62828'>" + descem + (descem == 1 ? " pessoa fica" : " pessoas ficam") + " com um valor mais baixo.</font>" : "")
                        + "<br>Os recibos já processados não mudam. Os meses por processar, mesmo anteriores,<br>passam a usar os valores novos.</html>"),
                ComponentesWeb.campo("Motivo (fica no histórico)", motivo));
        p.setPreferredSize(new java.awt.Dimension(480, 150));
        if (util.ui.Mensagem.showConfirmDialog(this, p, "Gravar salários", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return false;
        }
        gravar(motivo.getText().trim());
        folha.dizer("Gravado: " + pessoas + (pessoas == 1 ? " pessoa." : " pessoas."), ComponentesWeb.VERDE.darker());
        return true;
    }

    private void gravar(String motivo) {
        try (Connection cn = DadosRH.ligacao()) {
            cn.setAutoCommit(false);
            try {
                Map<Integer, Double> salarios = new HashMap<>();
                for (DadosRH.Funcionario f : DadosRH.funcionarios(cn, false)) {
                    salarios.put(f.id, f.salario);
                }
                Map<String, Double> subs = subsidios(cn);
                List<FolhaValores.Coluna> cs = folha.colunas();
                for (FolhaValores.Linha l : folha.linhas()) {
                    for (int c = 0; c < cs.size(); c++) {
                        if (!l.mudou(c)) {
                            continue;
                        }
                        double actual = c == 0 ? salarios.getOrDefault(l.f.id, 0d) : subs.getOrDefault(l.f.id + "|" + cs.get(c).id, 0d);
                        if (Math.abs(actual - l.antes[c]) > 0.004) {
                            throw new IllegalStateException(cs.get(c).nome + " de " + l.f.nome + " foi alterado entretanto noutro computador."
                                    + "\nNada foi gravado. Carregue em Desfazer, feche e volte a abrir a folha.");
                        }
                        if (c == 0) {
                            DadosRH.executar(cn, "INSERT INTO tb_salario (valor_tempo, idFuncionarioFK) VALUES (?, ?)", l.agora[c], l.f.id);
                        } else {
                            DadosRH.executar(cn, "DELETE FROM tb_item_subsidios_funcionario WHERE idFuncionarioFK = ? AND idSubsidioFK = ?", l.f.id, cs.get(c).id);
                            if (l.agora[c] > 0) {
                                DadosRH.executar(cn, "INSERT INTO tb_item_subsidios_funcionario (valor_subsidio, idSubsidioFK, idFuncionarioFK) VALUES (?, ?, ?)",
                                        l.agora[c], cs.get(c).id, l.f.id);
                            }
                        }
                        DadosRH.registarAlteracao(cn, l.f.id, cs.get(c).nome, l.antes[c], l.agora[c], motivo, idUser);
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
        carregar();
    }

    private void historico() {
        DefaultTableModel m = UiRH.modelo("Data", "Nº", "Funcionário", "O quê", "Antes", "Depois", "Motivo", "Quem alterou");
        try (Connection cn = DadosRH.ligacao(); PreparedStatement ps = cn.prepareStatement("SELECT a.data_hora, f.numero_funcionario, f.nome, a.item, a.antes, a.depois,"
                + " COALESCE(a.motivo, ''), COALESCE(u.nome, '') FROM rh_alteracao a JOIN tb_funcionario f ON f.idFuncionario = a.fk_funcionario"
                + " LEFT JOIN tb_usuario u ON u.codigo = a.fk_usuario ORDER BY a.pk DESC LIMIT 2000"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                boolean valores = rs.getObject(6) != null;
                m.addRow(new Object[]{rs.getTimestamp(1).toLocalDateTime().format(UiRH.DATA_HORA), DadosRH.t(rs.getString(2)), DadosRH.t(rs.getString(3)),
                    DadosRH.t(rs.getString(4)), valores ? UiRH.moeda(rs.getDouble(5)) : "", valores ? UiRH.moeda(rs.getDouble(6)) : "",
                    DadosRH.t(rs.getString(7)), DadosRH.t(rs.getString(8))});
            }
        } catch (Exception e) {
            throw UiRH.falha(e);
        }
        JTable t = UiRH.tabela(m, 130, 50, 190, 150, 110, 110, 200, 140);
        t.setRowSorter(null);
        javax.swing.JDialog[] d = new javax.swing.JDialog[1];
        d[0] = UiRH.dialogo(this, "Histórico de salários, subsídios e contratos",
                FormularioWeb.dica(m.getRowCount() == 0 ? "Ainda não há alterações registadas. O registo começa com esta versão do programa." : "As mais recentes primeiro."),
                UiRH.rolagem(t), 1080, 560, UiRH.botao("Excel", ComponentesWeb.Variante.SECUNDARIO, null, () -> UiRH.exportarExcel(d[0], t, "Historico de salarios")),
                UiRH.botao("Fechar", ComponentesWeb.Variante.PERIGO, null, () -> d[0].dispose()));
        d[0].setVisible(true);
    }
}
