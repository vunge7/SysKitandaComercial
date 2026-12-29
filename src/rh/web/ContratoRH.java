package rh.web;

import java.awt.Window;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JToggleButton;
import util.ui.ComponentesWeb;
import util.ui.FormularioWeb;

/** Renovar um contrato a prazo, ou passá-lo a tempo indeterminado, sem abrir a ficha toda. */
final class ContratoRH {

    private ContratoRH() {
    }

    static void renovar(Window dono, int idUser, int idFuncionario, Runnable aoGravar) {
        String nome;
        LocalDate fim;
        String duracaoActual;
        try (Connection cn = DadosRH.ligacao(); PreparedStatement ps = cn.prepareStatement(
                "SELECT nome, data_fim_contrato, duracao_contrato, tipo_contrato FROM tb_funcionario WHERE idFuncionario = ?")) {
            ps.setInt(1, idFuncionario);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return;
                }
                nome = DadosRH.t(rs.getString(1));
                fim = DadosRH.data(rs.getDate(2));
                duracaoActual = DadosRH.t(rs.getString(3));
                if (!"Determinado".equalsIgnoreCase(DadosRH.t(rs.getString(4))) || fim == null) {
                    UiRH.aviso(dono, nome + " não tem um contrato a prazo com data de fim.");
                    return;
                }
            }
        } catch (Exception e) {
            throw UiRH.falha(e);
        }
        JToggleButton rbPrazo = new JToggleButton("Renovar a prazo", true), rbSem = new JToggleButton("Passar a tempo indeterminado");
        ButtonGroup g = new ButtonGroup();
        g.add(rbPrazo);
        g.add(rbSem);
        com.toedter.calendar.JDateChooser inicio = UiRH.escolhaData(fim.plusDays(1));
        JComboBox<String> duracao = new JComboBox<>(new String[]{"1 Mes", "3 Meses", "6 Meses", "9 Meses", "12 Meses"});
        duracao.setSelectedItem(duracaoActual);
        FormularioWeb.combo(duracao);
        JLabel lb = FormularioWeb.dica(" ");
        lb.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        Runnable ver = () -> {
            duracao.setEnabled(rbPrazo.isSelected());
            LocalDate i = UiRH.data(inicio.getDate()), novo = novoFim(i, duracao, rbPrazo);
            lb.setText("<html>O contrato actual " + (fim.isBefore(LocalDate.now()) ? "terminou" : "termina") + " em " + UiRH.data(fim) + ".<br><b>"
                    + (i == null ? "Escolha o início." : rbSem.isSelected() ? "Passa a tempo indeterminado em " + UiRH.data(i) + "." : "Novo fim: " + UiRH.data(novo) + ".")
                    + "</b></html>");
        };
        rbPrazo.addActionListener(e -> ver.run());
        rbSem.addActionListener(e -> ver.run());
        duracao.addActionListener(e -> ver.run());
        inicio.addPropertyChangeListener("date", e -> ver.run());
        ver.run();
        JDialog[] d = new JDialog[1];
        JButton ok = UiRH.botao("Gravar renovação", ComponentesWeb.Variante.SUCESSO, null, () -> {
            LocalDate i = UiRH.data(inicio.getDate());
            LocalDate novo = novoFim(i, duracao, rbPrazo);
            if (i == null || !i.isAfter(fim) || rbPrazo.isSelected() && novo == null) {
                UiRH.aviso(d[0], "A renovação começa depois do fim do contrato actual (" + UiRH.data(fim) + ").");
                return;
            }
            gravar(idUser, idFuncionario, fim, i, rbPrazo.isSelected() ? (String) duracao.getSelectedItem() : null, novo);
            d[0].dispose();
            if (aoGravar != null) {
                aoGravar.run();
            }
        });
        d[0] = UiRH.dialogo(dono, "Renovar contrato — " + nome, FormularioWeb.pilha(8, FormularioWeb.pilulas(rbPrazo, rbSem),
                FormularioWeb.grelha(150, 2, ComponentesWeb.campo("Início da renovação", inicio), ComponentesWeb.campo("Duração", duracao))), lb, 500, 280, ok,
                UiRH.botao("Desistir", ComponentesWeb.Variante.PERIGO, null, () -> d[0].dispose()));
        d[0].setVisible(true);
    }

    private static LocalDate novoFim(LocalDate inicio, JComboBox<String> duracao, JToggleButton rbPrazo) {
        return inicio == null || !rbPrazo.isSelected() ? null : DadosFicha.fimDoContrato(inicio, (String) duracao.getSelectedItem());
    }

    /** duracao null = tempo indeterminado. A data de admissão não muda: a antiguidade continua a contar. */
    static void gravar(int idUser, int idFuncionario, LocalDate fimAntigo, LocalDate inicio, String duracao, LocalDate fim) {
        try (Connection cn = DadosRH.ligacao()) {
            cn.setAutoCommit(false);
            try {
                // data_contrato é a admissão: em fichas antigas pode faltar, e guarda-se antes de mudar o início
                int n = DadosRH.executar(cn, "UPDATE tb_funcionario SET data_contrato = COALESCE(data_contrato, data_inicio_contrato), data_inicio_contrato = ?,"
                        + " data_fim_contrato = ?, duracao_contrato = ?, tipo_contrato = ? WHERE idFuncionario = ? AND data_fim_contrato = ?",
                        java.sql.Date.valueOf(inicio), fim == null ? null : java.sql.Date.valueOf(fim), duracao == null ? "Indeterminado" : duracao,
                        duracao == null ? "Indeterminado" : "Determinado", idFuncionario, java.sql.Date.valueOf(fimAntigo));
                if (n == 0) {
                    throw new IllegalStateException("O contrato foi alterado entretanto. Actualize e veja a data de fim.");
                }
                DadosRH.registarAlteracao(cn, idFuncionario, "Contrato", null, null, (duracao == null ? "Passou a tempo indeterminado em " + UiRH.data(inicio)
                        : "Renovado de " + UiRH.data(inicio) + " a " + UiRH.data(fim)) + " (terminava em " + UiRH.data(fimAntigo) + ")", idUser);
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
    }
}
