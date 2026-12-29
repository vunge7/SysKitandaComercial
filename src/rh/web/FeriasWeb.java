package rh.web;

import java.awt.Dimension;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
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
 * Férias: o mapa do ano (MapaFerias) para planear a equipa a arrastar, e um
 * separador para marcar (ou registar o pedido do funcionário), aprovar ou recusar,
 * e ver o saldo de cada um no ano. Os dias são dias úteis (sem fins de
 * semana nem feriados). Grava em pedido_feria, que o salário já conhece.
 */
public class FeriasWeb extends JFrame {

    private final int idUser;
    private final JComboBox<Integer> cbAno = new JComboBox<>();
    private final List<DadosRH.Funcionario> funcionarios = new ArrayList<>();
    private final List<DadosRH.Ferias> ferias = new ArrayList<>();
    private final Map<Integer, Integer> direitos = new HashMap<>();
    private Map<LocalDate, String> feriados = new LinkedHashMap<>();

    // marcação
    private final JComboBox<DadosRH.Funcionario> cbFunc = UiRH.seletor(funcionarios);
    private final com.toedter.calendar.JDateChooser dInicio = UiRH.escolhaData(null);
    private final com.toedter.calendar.JDateChooser dFim = UiRH.escolhaData(null);
    private final JToggleButton rbAprovado = new JToggleButton("Marcar (aprovadas)", true), rbPedido = new JToggleButton("Pedido do funcionário");
    private final JTextField txtObs = new JTextField();
    private final javax.swing.JLabel lbResumo = FormularioWeb.dica(" ");
    private final javax.swing.JLabel lbSaldo = FormularioWeb.dica(" ");
    private DadosRH.Ferias emEdicao;
    private final JButton gravar = UiRH.botao("Gravar férias", ComponentesWeb.Variante.SUCESSO, null, this::gravar);
    private final JButton limpar = UiRH.botao("Limpar", ComponentesWeb.Variante.SECUNDARIO, "Começar uma marcação nova", this::limpar);

    // listas
    private final JComboBox<String> cbEstado = new JComboBox<>(new String[]{"Todas", "Por aprovar", "Aprovadas", "Recusadas / canceladas"});
    private final JTextField filtro = new JTextField();
    private final DefaultTableModel mFerias = UiRH.modelo("Nº", "Funcionário", "Departamento", "Início", "Fim", "Dias úteis", "Situação", "Observação");
    private final JTable tFerias = UiRH.tabela(mFerias, 60, 220, 140, 95, 95, 80, 110, 220);
    private final DefaultTableModel mSaldos = UiRH.modelo("Nº", "Funcionário", "Departamento", "Admissão", "Direito", "Marcadas", "Gozadas", "Saldo");
    private final JTable tSaldos = UiRH.tabela(mSaldos, 60, 230, 150, 95, 75, 80, 75, 75);
    private final JTabbedPane abas = new JTabbedPane();
    private final JTabbedPane vistas = new JTabbedPane();
    private final MapaFerias mapa = new MapaFerias(this);
    private final List<DadosRH.Ferias> visiveis = new ArrayList<>();
    private final List<DadosRH.Funcionario> visiveisSaldo = new ArrayList<>();

    private final ComponentesWeb.CartaoKpi kGozo = new ComponentesWeb.CartaoKpi(ComponentesWeb.CartaoKpi.PESSOA, "De férias hoje", ComponentesWeb.AZUL_VIVO).compacto();
    private final ComponentesWeb.CartaoKpi kPedidos = new ComponentesWeb.CartaoKpi("?", "Pedidos por aprovar", ComponentesWeb.LARANJA).compacto();
    private final ComponentesWeb.CartaoKpi kMarcadas = new ComponentesWeb.CartaoKpi(ComponentesWeb.CartaoKpi.VISTO, "Dias marcados no ano", ComponentesWeb.VERDE).compacto();
    private final ComponentesWeb.CartaoKpi kPorMarcar = new ComponentesWeb.CartaoKpi("!", "Sem férias marcadas", ComponentesWeb.VERMELHO).compacto();

    public FeriasWeb(int idUser) {
        this.idUser = idUser;
        int ano = LocalDate.now().getYear();
        for (int a = ano - 2; a <= ano + 1; a++) {
            cbAno.addItem(a);
        }
        cbAno.setSelectedItem(ano);
        FormularioWeb.combo(cbAno, cbEstado);
        FormularioWeb.campoTexto(txtObs, filtro);
        ButtonGroup g = new ButtonGroup();
        g.add(rbAprovado);
        g.add(rbPedido);
        dInicio.addPropertyChangeListener("date", e -> {
            if (dInicio.getDate() != null && (dFim.getDate() == null || dFim.getDate().before(dInicio.getDate()))) {
                dFim.setDate(dInicio.getDate());
            }
            resumo();
        });
        dFim.addPropertyChangeListener("date", e -> resumo());
        cbAno.addActionListener(e -> carregar());
        cbEstado.addActionListener(e -> mostrar());
        filtro.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                mostrar();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                mostrar();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
            }
        });
        tFerias.getSelectionModel().setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        tFerias.getColumnModel().getColumn(6).setCellRenderer(new UiRH.RendererEstado());
        tFerias.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editar();
                }
            }
        });
        tSaldos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int l = UiRH.linha(tSaldos);
                    if (l >= 0) {
                        limpar();
                        cbFunc.setSelectedItem(visiveisSaldo.get(l));
                        resumo();
                    }
                }
            }
        });

        JPanel formulario = FormularioWeb.pilha(9,
                ComponentesWeb.campo("Funcionário (escreva para procurar)", cbFunc),
                FormularioWeb.grelha(120, 2, ComponentesWeb.campo("Primeiro dia", dInicio), ComponentesWeb.campo("Último dia", dFim)),
                ComponentesWeb.campo("Situação", FormularioWeb.pilulas(rbAprovado, rbPedido)),
                ComponentesWeb.campo("Observação (opcional)", txtObs),
                lbResumo, lbSaldo,
                UiRH.linha(gravar, limpar));
        JPanel esquerda = FormularioWeb.cartao("Marcar férias", ComponentesWeb.VERDE, formulario);
        cbFunc.addActionListener(e -> resumo());

        JPanel filtros = FormularioWeb.grelha(170, 2, ComponentesWeb.campo("Mostrar", cbEstado),
                ComponentesWeb.campo("Pesquisar", filtro));
        abas.addTab("Marcações e pedidos", UiRH.rolagem(tFerias));
        abas.addTab("Saldo por funcionário", UiRH.rolagem(tSaldos));
        ComponentesWeb.abas(abas);
        tFerias.getColumnModel().getColumn(3).setMinWidth(88);
        tFerias.getColumnModel().getColumn(4).setMinWidth(88);
        tFerias.getColumnModel().getColumn(6).setMinWidth(90);
        tSaldos.getColumnModel().getColumn(3).setMinWidth(88);
        JPanel lista = UiRH.bloco(filtros, abas);
        JPanel direita = FormularioWeb.cartao("Férias do ano", UiRH.COR_RH, lista);

        JPanel colunas = ComponentesWeb.transparente(new ComponentesWeb.ColunasResponsivas(new double[]{0.3, 0.7}, new int[]{300, 560}, 10));
        colunas.add(esquerda);
        colunas.add(direita);

        ComponentesWeb.abas(vistas);
        vistas.addTab("Mapa do ano", FormularioWeb.cartao("Quem está fora e quando", UiRH.COR_RH, mapa));
        vistas.addTab("Marcar, aprovar e saldos", colunas);
        JPanel topo = FormularioWeb.grelha(165, 5, FormularioWeb.cartao("Ano", ComponentesWeb.AZUL_VIVO, cbAno), kGozo, kPedidos, kMarcadas, kPorMarcar);

        javax.swing.JLabel dica = FormularioWeb.dica(" ");
        JButton aprovar = UiRH.botao("Aprovar", ComponentesWeb.Variante.SUCESSO, "Aprovar os pedidos seleccionados", () -> mudarEstado(seleccionadas(), DadosRH.APROVADO));
        JButton recusar = UiRH.botao("Recusar", ComponentesWeb.Variante.AVISO, "Recusar os pedidos seleccionados", () -> mudarEstado(seleccionadas(), DadosRH.RECUSADO));
        JButton cancelar = UiRH.botao("Cancelar férias", ComponentesWeb.Variante.SECUNDARIO, "Anular férias marcadas (ficam no histórico)",
                () -> mudarEstado(seleccionadas(), DadosRH.CANCELADO));
        JButton eliminar = UiRH.botao("Eliminar", ComponentesWeb.Variante.PERIGO, "Apagar um registo errado", this::eliminar);
        JButton direito = UiRH.botao("Alterar direito", ComponentesWeb.Variante.SECUNDARIO,
                "Dias a que o funcionário seleccionado (no saldo) tem direito neste ano", this::alterarDireito);
        JButton feriadosBt = UiRH.botao("Feriados", ComponentesWeb.Variante.SECUNDARIO, "Feriados, pontes e tolerâncias do ano", () -> {
            TabelasRH.feriados(this);
            carregar();
        });
        JButton excel = UiRH.botao("Mapa (Excel)", ComponentesWeb.Variante.SECUNDARIO, "Exporta a lista que está à vista",
                () -> UiRH.exportarExcel(this, vistas.getSelectedIndex() == 0 ? mapa.paraExcel() : abas.getSelectedIndex() == 0 ? tFerias : tSaldos,
                        (vistas.getSelectedIndex() == 0 ? "Mapa de ferias " : abas.getSelectedIndex() == 0 ? "Marcacoes de ferias " : "Saldo de ferias ") + cbAno.getSelectedItem()));
        UiRH.janela(this, "Férias", "Marque, aprove e acompanhe o saldo de cada funcionário", null, UiRH.bloco(topo, vistas),
                dica, aprovar, recusar, cancelar, eliminar, direito, feriadosBt, excel,
                UiRH.sair(this));
        FormularioWeb.ajustar(this, 1360, 900, 640, 520);
        Runnable separador = () -> {
            boolean noMapa = vistas.getSelectedIndex() == 0;
            for (JButton b : new JButton[]{aprovar, recusar, cancelar, eliminar, direito}) {
                b.setVisible(!noMapa);
            }
            dica.setText(noMapa ? "A linha vermelha é o dia de hoje" : "Duplo clique numa marcação para a alterar");
        };
        vistas.addChangeListener(e -> separador.run());
        separador.run();
        carregar();
    }

    private int ano() {
        return (Integer) cbAno.getSelectedItem();
    }

    private void carregar() {
        Object escolhido = cbFunc.getSelectedItem();
        List<DadosRH.Ferias> noMapa = new ArrayList<>();
        ferias.clear();
        direitos.clear();
        try (Connection cn = DadosRH.ligacao()) {
            funcionarios.clear();
            funcionarios.addAll(DadosRH.funcionarios(cn, true));
            ferias.addAll(DadosRH.ferias(cn, ano(), null));
            direitos.putAll(DadosRH.direitos(cn, funcionarios, ano()));
            feriados = new LinkedHashMap<>(DadosRH.feriados(cn, ano()));
            feriados.putAll(DadosRH.feriados(cn, ano() + 1));
            noMapa.addAll(DadosRH.feriasEntre(cn, MapaFerias.inicioDoMapa(ano()), MapaFerias.fimDoMapa(ano())));
        } catch (Exception e) {
            UiRH.erro(this, e);
        }
        cbFunc.setModel(new javax.swing.DefaultComboBoxModel<>(funcionarios.toArray(new DadosRH.Funcionario[0])));
        cbFunc.setSelectedItem(null);
        if (escolhido instanceof DadosRH.Funcionario) {
            for (DadosRH.Funcionario f : funcionarios) {
                if (f.id == ((DadosRH.Funcionario) escolhido).id) {
                    cbFunc.setSelectedItem(f);
                }
            }
        }
        mostrar();
        resumo();
        Map<Integer, Integer> saldos = new HashMap<>();
        for (DadosRH.Funcionario f : funcionarios) {
            saldos.put(f.id, direitos.getOrDefault(f.id, 0) - marcados(f.id, null));
        }
        mapa.mostrar(ano(), funcionarios, noMapa, saldos, feriados);
    }

    /** Dias já marcados (contam para o saldo) por funcionário, sem a marcação em edição. */
    private int marcados(int idFuncionario, DadosRH.Ferias excepto) {
        int n = 0;
        for (DadosRH.Ferias f : ferias) {
            if (f.idFuncionario == idFuncionario && f.conta() && f != excepto) {
                n += f.dias;
            }
        }
        return n;
    }

    private List<LocalDate> diasUteis() {
        LocalDate de = UiRH.data(dInicio.getDate()), ate = UiRH.data(dFim.getDate());
        if (de == null || ate == null || ate.isBefore(de)) {
            return new ArrayList<>();
        }
        return CalendarioRH.diasUteis(de, ate, feriados);
    }

    private void resumo() {
        DadosRH.Funcionario f = UiRH.escolhido(cbFunc);
        int dias = diasUteis().size();
        lbResumo.setText(dInicio.getDate() == null ? "Escolha o primeiro e o último dia"
                : dias + (dias == 1 ? " dia útil" : " dias úteis") + " (sem fins de semana nem feriados)");
        if (f == null) {
            lbSaldo.setText(" ");
            return;
        }
        int direito = direitos.getOrDefault(f.id, 22), usados = marcados(f.id, emEdicao);
        int saldo = direito - usados - dias;
        lbSaldo.setText("Direito " + direito + " · já marcados " + usados + " · ficam " + saldo);
        lbSaldo.setForeground(saldo < 0 ? ComponentesWeb.VERMELHO : ComponentesWeb.TEXTO_SUAVE);
    }

    private void mostrar() {
        String q = UiRH.normalizar(filtro.getText());
        int estado = cbEstado.getSelectedIndex();
        LocalDate hoje = LocalDate.now();
        mFerias.setRowCount(0);
        visiveis.clear();
        int emGozo = 0, pedidos = 0, diasMarcados = 0;
        java.util.Set<Integer> comFerias = new java.util.HashSet<>();
        for (DadosRH.Ferias f : ferias) {
            if (DadosRH.PEDIDO.equals(f.estado)) {
                pedidos++;
            }
            if (f.conta()) {
                diasMarcados += f.dias;
                comFerias.add(f.idFuncionario);
            }
            if ("Em gozo".equals(f.situacao())) {
                emGozo++;
            }
            if (estado == 1 && !DadosRH.PEDIDO.equals(f.estado) || estado == 2 && !DadosRH.APROVADO.equals(f.estado)
                    || estado == 3 && f.conta()) {
                continue;
            }
            if (!q.isEmpty() && !UiRH.normalizar(f.numero + " " + f.funcionario + " " + f.departamento).contains(q)) {
                continue;
            }
            visiveis.add(f);
            mFerias.addRow(new Object[]{f.numero, f.funcionario, f.departamento, UiRH.data(f.inicio), UiRH.data(f.fim), f.dias,
                f.situacao(), f.observacao});
        }
        mSaldos.setRowCount(0);
        visiveisSaldo.clear();
        int semFerias = 0;
        for (DadosRH.Funcionario f : funcionarios) {
            int direito = direitos.getOrDefault(f.id, 0);
            if (!comFerias.contains(f.id) && direito > 0) {
                semFerias++;
            }
            if (!q.isEmpty() && !UiRH.normalizar(f.rotulo() + " " + f.departamento).contains(q)) {
                continue;
            }
            int marcadas = 0, gozadas = 0;
            for (DadosRH.Ferias x : ferias) {
                if (x.idFuncionario != f.id || !x.conta()) {
                    continue;
                }
                marcadas += x.dias;
                if (DadosRH.APROVADO.equals(x.estado) && x.inicio != null) {
                    LocalDate ate = x.fim.isBefore(hoje) ? x.fim : hoje.minusDays(1);
                    if (!ate.isBefore(x.inicio)) {
                        gozadas += CalendarioRH.diasUteis(x.inicio, ate, feriados).size();
                    }
                }
            }
            visiveisSaldo.add(f);
            mSaldos.addRow(new Object[]{f.numero, f.nome, f.departamento, UiRH.data(f.admissao), direito, marcadas, Math.min(gozadas, marcadas),
                direito - marcadas});
        }
        kGozo.setValor(String.valueOf(emGozo), emGozo == 0 ? "todos ao serviço" : "ausentes hoje");
        kPedidos.setValor(String.valueOf(pedidos), pedidos == 0 ? "nada pendente" : "seleccione e aprove");
        kMarcadas.setValor(String.valueOf(diasMarcados), "dias úteis em " + ano());
        kPorMarcar.setValor(String.valueOf(semFerias), semFerias == 0 ? "todos com férias" : "funcionários");
    }

    private void limpar() {
        emEdicao = null;
        cbFunc.setEnabled(true);
        cbFunc.setSelectedItem(null);
        dInicio.setDate(null);
        dFim.setDate(null);
        txtObs.setText("");
        rbAprovado.setSelected(true);
        gravar.setText("Gravar férias");
        resumo();
    }

    private void editar() {
        int l = UiRH.linha(tFerias);
        if (l < 0) {
            return;
        }
        DadosRH.Ferias f = visiveis.get(l);
        emEdicao = f;
        for (DadosRH.Funcionario x : funcionarios) {
            if (x.id == f.idFuncionario) {
                cbFunc.setSelectedItem(x);
            }
        }
        cbFunc.setEnabled(false);
        dInicio.setDate(UiRH.paraDate(f.inicio));
        dFim.setDate(UiRH.paraDate(f.fim));
        txtObs.setText(f.observacao);
        (DadosRH.PEDIDO.equals(f.estado) ? rbPedido : rbAprovado).setSelected(true);
        gravar.setText("Gravar alteração");
        resumo();
    }

    private void gravar() {
        DadosRH.Funcionario func = UiRH.escolhido(cbFunc);
        LocalDate de = UiRH.data(dInicio.getDate()), ate = UiRH.data(dFim.getDate());
        if (func == null) {
            UiRH.aviso(this, "Escolha o funcionário.");
            return;
        }
        if (de == null || ate == null || ate.isBefore(de)) {
            UiRH.aviso(this, "Indique o primeiro e o último dia de férias.");
            return;
        }
        if (guardar(this, func, emEdicao, de, ate, rbPedido.isSelected() ? DadosRH.PEDIDO : DadosRH.APROVADO, txtObs.getText(), false)) {
            limpar();
            carregar();
        }
    }

    // ------------------------------------------------------------- regras
    /** O que há a dizer sobre um período antes de o gravar. */
    private static final class Verificacao {

        String erro;
        int dias, direito, usados;
        final List<String> avisos = new ArrayList<>();

        int saldo() {
            return direito - usados - dias;
        }
    }

    private int anoDe(DadosRH.Ferias edicao) {
        return edicao == null ? ano() : edicao.ano;
    }

    private Verificacao verificar(DadosRH.Funcionario f, DadosRH.Ferias edicao, LocalDate de, LocalDate ate) {
        Verificacao v = new Verificacao();
        if (de == null || ate == null || ate.isBefore(de)) {
            v.erro = "Indique o primeiro e o último dia de férias.";
            return v;
        }
        java.util.Set<String> colegas = new java.util.TreeSet<>();
        int faltas = 0;
        try (Connection cn = DadosRH.ligacao()) {
            Map<LocalDate, String> fer = new HashMap<>();
            for (int a = de.getYear(); a <= ate.getYear(); a++) {
                fer.putAll(DadosRH.feriados(cn, a));
            }
            v.dias = CalendarioRH.diasUteis(de, ate, fer).size();
            v.direito = DadosRH.direito(cn, f, anoDe(edicao));
            for (DadosRH.Ferias x : DadosRH.ferias(cn, anoDe(edicao), f.id)) {
                v.usados += x.conta() && (edicao == null || x.id != edicao.id) ? x.dias : 0;
            }
            // de qualquer ano: férias de 2026 gozadas em 2027 também ocupam os dias
            for (DadosRH.Ferias x : DadosRH.feriasEntre(cn, de, ate)) {
                if (edicao != null && x.id == edicao.id) {
                    continue;
                }
                if (x.idFuncionario == f.id) {
                    v.erro = f.nome + " já tem férias de " + UiRH.data(x.inicio) + " a " + UiRH.data(x.fim) + " (" + x.situacao().toLowerCase(UiRH.PT)
                            + ") que se sobrepõem a este período.";
                } else if (!f.departamento.isEmpty() && f.departamento.equals(x.departamento)) {
                    colegas.add(x.funcionario);
                }
            }
            for (DadosRH.Falta x : DadosRH.faltas(cn, de, ate, f.id)) {
                faltas += x.justificada ? 0 : 1;
            }
        } catch (Exception e) {
            throw UiRH.falha(e);
        }
        if (v.erro == null) {
            v.erro = v.dias == 0 ? "O período escolhido não tem dias úteis."
                    : f.admissao != null && de.isBefore(f.admissao) ? f.nome + " só foi admitido(a) em " + UiRH.data(f.admissao) + "." : null;
        }
        if (v.saldo() < 0) {
            v.avisos.add("Fica com " + -v.saldo() + (v.saldo() == -1 ? " dia" : " dias") + " a mais do que o direito de " + anoDe(edicao) + ".");
        }
        if (!colegas.isEmpty()) {
            List<String> l = new ArrayList<>(colegas);
            v.avisos.add("Também de férias em " + f.departamento + " nestes dias: " + String.join(", ", l.subList(0, Math.min(3, l.size())))
                    + (l.size() > 3 ? " e mais " + (l.size() - 3) : "") + ".");
        }
        if (faltas > 0) {
            v.avisos.add("Tem " + faltas + (faltas == 1 ? " falta injustificada" : " faltas injustificadas") + " nestes dias, que descontam no salário.");
        }
        return v;
    }

    /** Verifica e grava; false se não ficou gravado. avisosVistos: já estavam à vista de quem confirmou. */
    private boolean guardar(java.awt.Component pai, DadosRH.Funcionario func, DadosRH.Ferias edicao, LocalDate de, LocalDate ate, String estado,
            String obs, boolean avisosVistos) {
        Verificacao v = verificar(func, edicao, de, ate);
        if (v.erro != null) {
            UiRH.aviso(pai, v.erro);
            return false;
        }
        if (!avisosVistos && !v.avisos.isEmpty() && util.ui.Mensagem.showConfirmDialog(pai, func.nome + ":\n" + String.join("\n", v.avisos)
                + "\n\nGravar mesmo assim?", "Férias", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return false;
        }
        DadosRH.Ferias f = new DadosRH.Ferias();
        f.id = edicao == null ? 0 : edicao.id;
        f.idFuncionario = func.id;
        f.inicio = de;
        f.fim = ate;
        f.dias = v.dias;
        f.ano = anoDe(edicao);
        f.observacao = obs.trim();
        f.estado = estado;
        try (Connection cn = DadosRH.ligacao()) {
            int id = DadosRH.gravarFerias(cn, f, idUser);
            if (DadosRH.APROVADO.equals(estado) && (edicao == null || !DadosRH.APROVADO.equals(edicao.estado))) {
                DadosRH.mudarEstadoFerias(cn, id, DadosRH.APROVADO, idUser); // fica registado quem aprovou
            }
        } catch (Exception e) {
            throw UiRH.falha(e);
        }
        return true;
    }

    /** Janela que o mapa abre depois de arrastar: datas ainda acertáveis, saldo e avisos à vista. */
    void confirmar(DadosRH.Funcionario f, DadosRH.Ferias edicao, LocalDate de, LocalDate ate) {
        com.toedter.calendar.JDateChooser i = UiRH.escolhaData(de), j = UiRH.escolhaData(ate);
        JToggleButton marcar = new JToggleButton("Marcar (aprovadas)"), pedido = new JToggleButton("Pedido por aprovar");
        ButtonGroup g = new ButtonGroup();
        g.add(marcar);
        g.add(pedido);
        (edicao != null && DadosRH.PEDIDO.equals(edicao.estado) ? pedido : marcar).setSelected(true);
        JTextField obs = new JTextField(edicao == null ? "" : edicao.observacao);
        FormularioWeb.campoTexto(obs);
        javax.swing.JLabel texto = FormularioWeb.dica(" ");
        texto.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        javax.swing.JDialog[] d = new javax.swing.JDialog[1];
        JButton ok = UiRH.botao(edicao == null ? "Gravar férias" : "Gravar alteração", ComponentesWeb.Variante.SUCESSO, null, () -> {
            if (guardar(d[0], f, edicao, UiRH.data(i.getDate()), UiRH.data(j.getDate()), pedido.isSelected() ? DadosRH.PEDIDO : DadosRH.APROVADO,
                    obs.getText(), true)) {
                d[0].dispose();
                carregar();
            }
        });
        Runnable ver = () -> {
            Verificacao v = verificar(f, edicao, UiRH.data(i.getDate()), UiRH.data(j.getDate()));
            StringBuilder s = new StringBuilder("<html>");
            if (v.erro != null) {
                s.append("<font color='#c62828'><b>").append(html(v.erro)).append("</b></font>");
            } else {
                s.append("<b>").append(v.dias).append(v.dias == 1 ? " dia útil" : " dias úteis").append("</b> · direito ").append(v.direito)
                        .append(" · já marcados ").append(v.usados).append(" · ficam <b>").append(v.saldo()).append("</b>");
                for (String a : v.avisos) {
                    s.append("<br><font color='#b45309'>").append(html(a)).append("</font>");
                }
            }
            texto.setText(s.append("</html>").toString());
            ok.setEnabled(v.erro == null);
        };
        i.addPropertyChangeListener("date", e -> UiRH.executar(this, ver));
        j.addPropertyChangeListener("date", e -> UiRH.executar(this, ver));
        ver.run();
        JPanel p = FormularioWeb.pilha(8, FormularioWeb.grelha(150, 2, ComponentesWeb.campo("Primeiro dia", i), ComponentesWeb.campo("Último dia", j)),
                ComponentesWeb.campo("Situação", FormularioWeb.pilulas(marcar, pedido)), ComponentesWeb.campo("Observação (opcional)", obs));
        d[0] = UiRH.dialogo(this, (edicao == null ? "Marcar férias — " : "Alterar férias — ") + f.nome, p, texto, 520, 400, ok,
                UiRH.botao("Desistir", ComponentesWeb.Variante.PERIGO, null, () -> d[0].dispose()));
        d[0].setVisible(true);
    }

    private static String html(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;");
    }

    private List<DadosRH.Ferias> seleccionadas() {
        List<DadosRH.Ferias> l = new ArrayList<>();
        if (abas.getSelectedIndex() == 0) {
            for (int i : UiRH.linhas(tFerias)) {
                l.add(visiveis.get(i));
            }
        }
        if (l.isEmpty()) {
            abas.setSelectedIndex(0);
            UiRH.aviso(this, "Seleccione uma ou mais marcações na lista \"Marcações e pedidos\".");
        }
        return l;
    }

    void mudarEstado(List<DadosRH.Ferias> sel, String estado) {
        if (sel.isEmpty()) {
            return;
        }
        if (!DadosRH.CANCELADO.equals(estado)) {
            sel.removeIf(f -> !DadosRH.PEDIDO.equals(f.estado));
            if (sel.isEmpty()) {
                UiRH.aviso(this, "Só os pedidos (ainda por aprovar) podem ser aprovados ou recusados.");
                return;
            }
        } else if (!ComponentesWeb.confirmarOperacao(this, "Cancelar férias",
                "Cancelar " + sel.size() + (sel.size() == 1 ? " marcação" : " marcações") + ". Os dias voltam ao saldo.")) {
            return;
        }
        try (Connection cn = DadosRH.ligacao()) {
            for (DadosRH.Ferias f : sel) {
                DadosRH.mudarEstadoFerias(cn, f.id, estado, idUser);
            }
        } catch (Exception e) {
            UiRH.erro(this, e);
        }
        carregar();
    }

    private void eliminar() {
        List<DadosRH.Ferias> sel = seleccionadas();
        if (sel.isEmpty() || !ComponentesWeb.confirmarOperacao(this, "Eliminar férias",
                "Apagar " + sel.size() + (sel.size() == 1 ? " registo" : " registos") + " (só para registos errados; para anular use Cancelar).")) {
            return;
        }
        try (Connection cn = DadosRH.ligacao()) {
            for (DadosRH.Ferias f : sel) {
                DadosRH.eliminarFerias(cn, f.id);
            }
        } catch (Exception e) {
            UiRH.erro(this, e);
        }
        if (sel.contains(emEdicao)) {
            limpar();
        }
        carregar();
    }

    private void alterarDireito() {
        int l = abas.getSelectedIndex() == 1 ? UiRH.linha(tSaldos) : -1;
        if (l < 0) {
            abas.setSelectedIndex(1);
            UiRH.aviso(this, "Seleccione o funcionário na lista \"Saldo por funcionário\".");
            return;
        }
        DadosRH.Funcionario f = visiveisSaldo.get(l);
        JSpinner sp = new JSpinner(new SpinnerNumberModel((int) direitos.getOrDefault(f.id, 22), 0, 60, 1));
        FormularioWeb.spinner(sp);
        JPanel p = FormularioWeb.pilha(8, ComponentesWeb.campo("Dias úteis de férias em " + ano(), sp),
                FormularioWeb.dica("Ex.: dias que transitaram do ano anterior ou acordo especial."));
        p.setPreferredSize(new Dimension(360, 100));
        if (util.ui.Mensagem.showConfirmDialog(this, p, "Direito a férias · " + f.nome, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try (Connection cn = DadosRH.ligacao()) {
            DadosRH.gravarDireito(cn, f.id, ano(), (Integer) sp.getValue());
        } catch (Exception e) {
            UiRH.erro(this, e);
        }
        carregar();
    }
}
