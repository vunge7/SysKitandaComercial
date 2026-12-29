package rh.web;

import java.awt.BorderLayout;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import util.ui.ComponentesWeb;
import util.ui.FormularioWeb;

/** Meses do salário: abrir e fechar. O salário só se processa com o mês aberto e fechado. */
public class PeriodosWeb extends JFrame {

    /** Um mês de um ano (id 0 = ainda não foi aberto). */
    public static final class Periodo {

        public int id, mes, recibos;
        public String nome = "";
        public LocalDate abertura, fecho;

        public String estado() {
            return id == 0 || abertura == null ? "Por abrir" : fecho == null ? "Aberto" : recibos > 0 ? "Processado" : "Fechado, pronto a processar";
        }
    }

    private final int idUser;
    private final Runnable aoMudar;
    private final JComboBox<String> ano = new JComboBox<>();
    private final DefaultTableModel modelo = UiRH.modelo("Mês", "Aberto desde", "Fechado em", "Estado", "Recibos");
    private final JTable tabela = UiRH.tabela(modelo, 160, 130, 130, 220, 90);
    private final JLabel dica = FormularioWeb.dica(" ");
    private final JButton abrir, fechar, anular;
    private List<Periodo> meses = new ArrayList<>();

    /** aoMudar corre depois de cada alteração (pode ser null). */
    public PeriodosWeb(int idUser, String anoInicial, Runnable aoMudar) {
        this.idUser = idUser;
        this.aoMudar = aoMudar;
        FormularioWeb.combo(ano);
        try (Connection cn = DadosRH.ligacao()) {
            for (String a : anos(cn)) {
                ano.addItem(a);
            }
        } catch (Exception e) {
            UiRH.erro(this, e);
        }
        ano.setSelectedItem(anoInicial == null ? String.valueOf(LocalDate.now().getYear()) : anoInicial);
        tabela.setRowSorter(null);
        tabela.getColumnModel().getColumn(3).setCellRenderer(new UiRH.RendererEstado());
        abrir = UiRH.botao("Abrir mês", ComponentesWeb.Variante.SUCESSO, "Começar o mês seleccionado", this::abrir);
        fechar = UiRH.botao("Fechar mês", ComponentesWeb.Variante.PRIMARIO, "Depois de fechado, o salário pode ser processado", this::fechar);
        anular = UiRH.botao("Anular", ComponentesWeb.Variante.PERIGO, "Apaga a abertura do mês (só sem recibos)", this::anular);
        tabela.getSelectionModel().addListSelectionListener(e -> botoes());
        ano.addActionListener(e -> carregar());

        JPanel lista = ComponentesWeb.transparente(new BorderLayout());
        javax.swing.JScrollPane rolagem = UiRH.rolagem(tabela);
        rolagem.setPreferredSize(new java.awt.Dimension(400, 422)); // os 12 meses à vista
        lista.add(rolagem, BorderLayout.CENTER);
        JPanel topo = FormularioWeb.cartao("Ano", ComponentesWeb.AZUL_VIVO, FormularioWeb.grelha(220, 2, ano,
                FormularioWeb.dica("<html>Abra o mês, registe faltas e outras operações, feche-o e processe os salários.</html>")));
        UiRH.janela(this, "Meses do Salário", "Abrir e fechar cada mês antes de processar", null,
                UiRH.bloco(topo, FormularioWeb.cartao("Meses", UiRH.COR_RH, lista)), dica, abrir, fechar, anular, UiRH.sair(this));
        FormularioWeb.ajustar(this, 980, 800, 560, 480);
        carregar();
    }

    // ------------------------------------------------------------- dados
    static List<String> anos(Connection cn) throws SQLException {
        List<String> l = new ArrayList<>();
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery("SELECT descrisao FROM tb_ano ORDER BY descrisao DESC")) {
            while (rs.next()) {
                l.add(DadosRH.t(rs.getString(1)));
            }
        }
        return l;
    }

    static List<Periodo> meses(Connection cn, String ano) throws SQLException {
        List<Periodo> l = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement("SELECT m.pk_mes_rh, m.descricao, p.pk_fecho_periodo, p.data_abertura, p.data_fecho,"
                + " (SELECT COUNT(*) FROM recibo_rh r WHERE r.fk_fecho_periodo = p.pk_fecho_periodo) FROM tb_mes_rh m LEFT JOIN"
                + " (fecho_periodo p JOIN tb_ano a ON a.idAno = p.fk_ano AND a.descrisao = ?) ON p.fk_periodo = m.pk_mes_rh"
                + " WHERE m.pk_mes_rh BETWEEN 1 AND 12 ORDER BY m.pk_mes_rh, p.pk_fecho_periodo")) {
            ps.setString(1, ano);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (!l.isEmpty() && l.get(l.size() - 1).mes == rs.getInt(1)) {
                        continue; // mês aberto duas vezes: vale o primeiro, como no processamento
                    }
                    Periodo p = new Periodo();
                    p.mes = rs.getInt(1);
                    p.nome = DadosRH.t(rs.getString(2));
                    p.id = rs.getInt(3);
                    p.abertura = DadosRH.data(rs.getDate(4));
                    p.fecho = DadosRH.data(rs.getDate(5));
                    p.recibos = rs.getInt(6);
                    l.add(p);
                }
            }
        }
        return l;
    }

    /** Porque não se pode abrir, ou null. Cada mês espera pelo fecho do anterior; num ano sem nada, começa-se em qualquer um. */
    static String erroAbrir(List<Periodo> l, int i) {
        if (l.get(i).id != 0) {
            return l.get(i).nome + " já foi aberto.";
        }
        for (int k = i - 1; k >= 0; k--) {
            if (l.get(k).id != 0) {
                return k == i - 1 ? (l.get(k).fecho == null ? "Feche primeiro " + l.get(k).nome + "." : null)
                        : "Abra primeiro " + l.get(k + 1).nome + ".";
            }
        }
        for (int k = i + 1; k < l.size(); k++) {
            if (l.get(k).id != 0) {
                return "Já há meses abertos depois de " + l.get(i).nome + ".";
            }
        }
        return null;
    }

    static String erroAnular(List<Periodo> l, int i) {
        Periodo p = l.get(i);
        return p.id == 0 ? p.nome + " ainda não foi aberto."
                : p.recibos > 0 ? p.nome + " tem " + p.recibos + " recibos processados e não pode ser anulado."
                : i + 1 < l.size() && l.get(i + 1).id != 0 ? "O mês seguinte já foi aberto." : null;
    }

    // ------------------------------------------------------------- ecrã
    private void carregar() {
        int l = tabela.getSelectedRow();
        try (Connection cn = DadosRH.ligacao()) {
            meses = meses(cn, (String) ano.getSelectedItem());
        } catch (Exception e) {
            UiRH.erro(this, e);
            return;
        }
        modelo.setRowCount(0);
        int escolha = -1;
        for (int i = 0; i < meses.size(); i++) {
            Periodo p = meses.get(i);
            modelo.addRow(new Object[]{p.nome, UiRH.data(p.abertura), UiRH.data(p.fecho), p.estado(), p.recibos == 0 ? "" : p.recibos});
            if (escolha < 0 && (p.id != 0 && p.fecho == null || erroAbrir(meses, i) == null)) {
                escolha = i; // o que falta fazer a seguir
            }
        }
        escolha = l >= 0 ? l : Math.max(0, escolha);
        if (escolha < modelo.getRowCount()) {
            tabela.setRowSelectionInterval(escolha, escolha);
        }
        botoes();
    }

    private void botoes() {
        int i = tabela.getSelectedRow();
        boolean ha = i >= 0 && i < meses.size();
        Periodo p = ha ? meses.get(i) : null;
        String erro = ha ? erroAbrir(meses, i) : "";
        abrir.setEnabled(ha && erro == null);
        fechar.setEnabled(ha && p.id != 0 && p.fecho == null);
        anular.setEnabled(ha && erroAnular(meses, i) == null);
        dica.setText(!ha ? " " : p.id == 0 ? (erro == null ? "Pode abrir " + p.nome + "." : erro)
                : p.fecho == null ? "Feche " + p.nome + " para processar os salários."
                : p.recibos > 0 ? p.nome + " tem " + p.recibos + (p.recibos == 1 ? " recibo processado." : " recibos processados.")
                : p.nome + " está pronto a processar.");
    }

    private void abrir() {
        int i = tabela.getSelectedRow();
        Periodo p = meses.get(i);
        LocalDate proposta = LocalDate.of(Integer.parseInt((String) ano.getSelectedItem()), p.mes, 1);
        LocalDate minimo = i > 0 && meses.get(i - 1).fecho != null ? meses.get(i - 1).fecho.plusDays(1) : null;
        LocalDate d = pedirData("Abrir " + p.nome, "Conta faltas e operações a partir de", minimo != null ? minimo : proposta, minimo, null);
        if (d == null) {
            return;
        }
        gravar("INSERT INTO fecho_periodo (data_abertura, fk_usuario, fk_ano, fk_periodo)"
                + " VALUES (?, ?, (SELECT MIN(idAno) FROM tb_ano WHERE descrisao = ?), ?)", Date.valueOf(d), idUser, ano.getSelectedItem(), p.mes);
    }

    private void fechar() {
        Periodo p = meses.get(tabela.getSelectedRow());
        LocalDate hoje = LocalDate.now();
        if (p.abertura.isAfter(hoje)) {
            UiRH.aviso(this, p.nome + " só começa em " + UiRH.data(p.abertura) + ". Verifique a data do computador.");
            return;
        }
        LocalDate fim = LocalDate.of(Integer.parseInt((String) ano.getSelectedItem()), p.mes, 1).plusMonths(1).minusDays(1);
        LocalDate proposta = fim.isAfter(hoje) || fim.isBefore(p.abertura) ? hoje : fim;
        LocalDate d = pedirData("Fechar " + p.nome, "Conta faltas e operações até", proposta, p.abertura, hoje);
        if (d != null) {
            gravar("UPDATE fecho_periodo SET data_fecho = ? WHERE pk_fecho_periodo = ?", Date.valueOf(d), p.id);
        }
    }

    private void anular() {
        int i = tabela.getSelectedRow();
        String erro = erroAnular(meses, i);
        if (erro != null) {
            UiRH.aviso(this, erro);
        } else if (ComponentesWeb.confirmarOperacao(this, "Anular " + meses.get(i).nome, "As datas de abertura e de fecho deste mês são apagadas.")) {
            gravar("DELETE FROM fecho_periodo WHERE pk_fecho_periodo = ?", meses.get(i).id);
        }
    }

    private void gravar(String sql, Object... valores) {
        try (Connection cn = DadosRH.ligacao(); PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) {
                ps.setObject(i + 1, valores[i]);
            }
            ps.executeUpdate();
        } catch (Exception e) {
            throw UiRH.falha(e);
        }
        carregar();
        if (aoMudar != null) {
            aoMudar.run();
        }
    }

    /** Pede uma data entre os limites (null = sem limite); devolve null se desistir. */
    private LocalDate pedirData(String titulo, String rotulo, LocalDate proposta, LocalDate minimo, LocalDate maximo) {
        com.toedter.calendar.JDateChooser data = UiRH.escolhaData(proposta);
        LocalDate[] r = {null};
        JDialog[] d = new JDialog[1];
        JButton ok = UiRH.botao("Confirmar", ComponentesWeb.Variante.SUCESSO, null, () -> {
            LocalDate v = UiRH.data(data.getDate());
            if (v == null || minimo != null && v.isBefore(minimo) || maximo != null && v.isAfter(maximo)) {
                UiRH.aviso(d[0], "Escolha uma data" + (minimo == null ? "" : " a partir de " + UiRH.data(minimo))
                        + (maximo == null ? "" : " até " + UiRH.data(maximo)) + ".");
                return;
            }
            r[0] = v;
            d[0].dispose();
        });
        JButton nao = UiRH.botao("Cancelar", ComponentesWeb.Variante.PERIGO, null, () -> d[0].dispose());
        d[0] = UiRH.dialogo(this, titulo, FormularioWeb.pilha(8, ComponentesWeb.campo(rotulo, data)), new JLabel(), 400, 190, ok, nao);
        d[0].setVisible(true);
        return r[0];
    }
}
