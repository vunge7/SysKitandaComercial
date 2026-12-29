package rh.web;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.io.File;
import java.nio.file.Files;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import rh.web.DadosFicha.Opcao;
import rh.web.DadosFicha.Tabela;
import util.ui.ComponentesWeb;
import util.ui.FormularioWeb;

/**
 * Ficha do Funcionário: o ponto de partida do RH (salário, INSS, férias e
 * alertas de contrato lêem daqui). Uma aba por assunto, com o que falta
 * preencher sempre à vista; grava tudo de uma vez.
 */
public class FichaWeb extends JFrame {

    private static final int ABA_PESSOAL = 0, ABA_CONTRATO = 1, ABA_SALARIO = 2, ABA_FISCAL = 3;
    private static final String[] DOCUMENTOS = {"", "Bilhete de Idêntidade", "Passaporte", "Cédula", "Outros"};
    private static final String[] EXTENSOES = {"jpg", "jpeg", "png", "pdf", "doc", "docx"};
    private static final int MAX_TEXTO = 45; // largura das colunas nome e morada na base

    private final int idUser, idEmpresa;
    private final Runnable aoGravar;
    private int id;
    private boolean contaFechada, aCarregar;
    private String gravado = "";

    private final JLabel lbNome = new JLabel(), lbFalta = FormularioWeb.dica(" ");
    private final JTabbedPane abas = new JTabbedPane();
    // pessoal
    private final JTextField numero = new JTextField(), nome = new JTextField(), morada = new JTextField(),
            telefone1 = new JTextField(), telefone2 = new JTextField(), numeroDocumento = new JTextField();
    private final JToggleButton rbF = new JToggleButton("Feminino"), rbM = new JToggleButton("Masculino");
    private final com.toedter.calendar.JDateChooser nascimento = UiRH.escolhaData(null), emissao = UiRH.escolhaData(null),
            validade = UiRH.escolhaData(null);
    private final JComboBox<Opcao> estadoCivil = new JComboBox<>(), grau = new JComboBox<>(), especialidade = new JComboBox<>(),
            funcao = new JComboBox<>(), departamento = new JComboBox<>(), regime = new JComboBox<>(), tipoSubsidio = new JComboBox<>();
    private final JComboBox<String> documento = new JComboBox<>(DOCUMENTOS);
    // contrato
    private final com.toedter.calendar.JDateChooser admissao = UiRH.escolhaData(null), inicio = UiRH.escolhaData(null), fim = UiRH.escolhaData(null);
    private final JToggleButton rbDet = new JToggleButton("Determinado"), rbInd = new JToggleButton("Indeterminado");
    private final JComboBox<String> duracao = new JComboBox<>(new String[]{"", "1 Mes", "3 Meses", "6 Meses", "9 Meses", "12 Meses"});
    private final JToggleButton rbActivo = new JToggleButton("Activo"), rbInactivo = new JToggleButton("Inactivo");
    private final JLabel lbContrato = FormularioWeb.dica(" ");
    private final JButton corrigirFim = UiRH.botao("Usar esta data", ComponentesWeb.Variante.AVISO, "Acerta o fim do contrato pela duração", this::calcularFim);
    // salário
    private final JSpinner salario = valor(), valorSubsidio = valor(), valorFamiliar = valor();
    private final List<DadosFicha.Subsidio> subsidios = new ArrayList<>();
    private final DefaultTableModel mSubsidios = UiRH.modelo("Subsídio", "Valor mensal (Kz)");
    private final JTable tSubsidios = UiRH.tabela(mSubsidios, 260, 150);
    private final JLabel lbTotal = FormularioWeb.dica(" ");
    // fiscal e banco
    private final JTextField nif = new JTextField(), numeroInss = new JTextField(), numeroConta = new JTextField(), iban = new JTextField();
    private final JToggleButton rbInssSim = new JToggleButton("Sim"), rbInssNao = new JToggleButton("Não"),
            rbReformadoSim = new JToggleButton("Sim (8%)"), rbReformadoNao = new JToggleButton("Não (3%)");
    private final JToggleButton rbTransf = new JToggleButton("Transferência"), rbDeposito = new JToggleButton("Depósito"), rbCash = new JToggleButton("Cash");
    // agregado
    private final JTextField nomeFamiliar = new JTextField();
    private final com.toedter.calendar.JDateChooser nascFamiliar = UiRH.escolhaData(null);
    private final List<DadosFicha.Familiar> agregado = new ArrayList<>();
    private final DefaultTableModel mAgregado = UiRH.modelo("Nome", "Nascimento", "Idade", "Abono (Kz)");
    private final JTable tAgregado = UiRH.tabela(mAgregado, 260, 110, 70, 130);
    // anexos
    private final JComboBox<String> tipoAnexo = new JComboBox<>(new String[]{"", "Bilhete de Identidade", "Passaporte", "Contrato", "Certificado / Diploma",
        "Curriculum", "Atestado médico", "Registo criminal", "Declaração", "Outro"});
    private final List<DadosFicha.Anexo> anexos = new ArrayList<>();
    /** Cópias do documento lido, à espera do Gravar (a ficha nova ainda não existe na base). */
    private final List<File> porJuntar = new ArrayList<>();
    private String tipoPorJuntar;
    private final DefaultTableModel mAnexos = UiRH.modelo("Tipo", "Ficheiro", "Tamanho", "Adicionado em");
    private final JTable tAnexos = UiRH.tabela(mAnexos, 170, 300, 90, 140);

    /** id = 0 abre uma ficha em branco; aoGravar (pode ser null) corre depois de cada gravação. */
    public FichaWeb(int idUser, int idEmpresa, int id, Runnable aoGravar) {
        this.idUser = idUser;
        this.idEmpresa = idEmpresa;
        this.aoGravar = aoGravar;
        FormularioWeb.campoTexto(numero, nome, morada, telefone1, telefone2, numeroDocumento, nif, numeroInss, numeroConta, iban, nomeFamiliar);
        FormularioWeb.combo(estadoCivil, grau, especialidade, funcao, departamento, regime, tipoSubsidio, documento, duracao, tipoAnexo);
        grupo(rbF, rbM);
        grupo(rbDet, rbInd);
        grupo(rbActivo, rbInactivo);
        grupo(rbInssSim, rbInssNao);
        grupo(rbReformadoSim, rbReformadoNao);
        grupo(rbTransf, rbDeposito, rbCash);
        nascimento.setMaxSelectableDate(new java.util.Date());
        emissao.setMaxSelectableDate(new java.util.Date());
        iban.setToolTipText("AO06 e mais 21 algarismos; pode colar com espaços ou pontos");

        abas.addTab("Dados pessoais", aba(pessoal()));
        abas.addTab("Contrato e função", aba(contrato()));
        abas.addTab("Salário e subsídios", aba(salarios()));
        abas.addTab("INSS, NIF e banco", aba(fiscal()));
        abas.addTab("Agregado familiar", aba(familia()));
        abas.addTab("Documentos", aba(documentos()));
        ComponentesWeb.abas(abas);
        abas.addChangeListener(e -> falta());

        // o fim do contrato acompanha o início e a duração (antes era sempre 30 dias depois da admissão)
        admissao.addPropertyChangeListener("date", e -> {
            if (!aCarregar && inicio.getDate() == null) {
                inicio.setDate(admissao.getDate());
            }
        });
        inicio.addPropertyChangeListener("date", e -> mudouContrato());
        duracao.addActionListener(e -> mudouContrato());
        rbDet.addActionListener(e -> mudouContrato());
        rbInd.addActionListener(e -> mudouContrato());
        fim.addPropertyChangeListener("date", e -> avisoContrato());

        lbNome.setFont(util.ui.EstiloUI.FONTE_NEGRITO.deriveFont(17f));
        lbNome.setForeground(ComponentesWeb.TEXTO);
        JButton lerDocumento = UiRH.botao("Ler BI / Passaporte", ComponentesWeb.Variante.PRIMARIO, "Preenche a ficha com o QR Code do BI, uma foto ou um PDF",
                () -> LerDocumentoDialogo.abrir(this, this::documentoLido));
        JPanel topo = new JPanel(new BorderLayout(10, 0));
        topo.setOpaque(false);
        topo.add(FormularioWeb.pilha(2, lbNome, lbFalta), BorderLayout.CENTER);
        topo.add(UiRH.linha(lerDocumento), BorderLayout.EAST);
        JPanel conteudo = UiRH.bloco(topo, abas);
        JButton gravar = UiRH.botao("Gravar", ComponentesWeb.Variante.SUCESSO, "Grava a ficha toda", this::gravar);
        JButton novo = UiRH.botao("Novo funcionário", ComponentesWeb.Variante.PRIMARIO, "Ficha em branco", () -> {
            if (podeSair()) {
                abrir(0);
            }
        });
        JButton sair = new JButton("Sair");
        FormularioWeb.botaoSair(sair, "Fechar a ficha");
        sair.addActionListener(e -> fechar());
        UiRH.janela(this, "Ficha do Funcionário", "Tudo o que o salário, as férias e os avisos precisam de saber", null, conteudo,
                FormularioWeb.dica("Os campos com * são obrigatórios"), gravar, novo, sair);
        FormularioWeb.ajustar(this, 1060, 720, 820, 560);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                fechar();
            }
        });
        abrir(id);
    }

    // =====================================================================
    // ABAS
    // =====================================================================
    private JComponent pessoal() {
        return FormularioWeb.pilha(10,
                cartao("Identificação", FormularioWeb.grelha(210, 4,
                        ComponentesWeb.campo("Nº do funcionário *", numero), ComponentesWeb.campo("Nome completo *", nome),
                        ComponentesWeb.campo("Data de nascimento *", nascimento), ComponentesWeb.campo("Sexo *", FormularioWeb.pilulas(rbF, rbM)),
                        ComponentesWeb.campo("Estado civil *", estadoCivil))),
                cartao("Contactos", FormularioWeb.grelha(210, 3,
                        ComponentesWeb.campo("Telefone 1", telefone1), ComponentesWeb.campo("Telefone 2", telefone2), ComponentesWeb.campo("Morada", morada))),
                cartao("Documento de identificação", FormularioWeb.grelha(210, 4,
                        ComponentesWeb.campo("Documento", documento), ComponentesWeb.campo("Número", numeroDocumento),
                        ComponentesWeb.campo("Emitido em", emissao), ComponentesWeb.campo("Válido até", validade))));
    }

    private JComponent contrato() {
        return FormularioWeb.pilha(10,
                cartao("Função na empresa", FormularioWeb.grelha(230, 3,
                        ComponentesWeb.campo("Departamento *", comNovo(departamento, Tabela.DEPARTAMENTO, "departamento")),
                        ComponentesWeb.campo("Função *", comNovo(funcao, Tabela.FUNCAO, "função")),
                        ComponentesWeb.campo("Regime de trabalho *", regime),
                        ComponentesWeb.campo("Grau académico *", comNovo(grau, Tabela.GRAU, "grau académico")),
                        ComponentesWeb.campo("Especialidade *", comNovo(especialidade, Tabela.ESPECIALIDADE, "especialidade")),
                        ComponentesWeb.campo("Situação", FormularioWeb.pilulas(rbActivo, rbInactivo)))),
                cartao("Contrato", FormularioWeb.pilha(8, FormularioWeb.grelha(230, 3,
                        ComponentesWeb.campo("Admissão na empresa *", admissao),
                        ComponentesWeb.campo("Tipo de contrato *", FormularioWeb.pilulas(rbDet, rbInd)),
                        ComponentesWeb.campo("Início do contrato actual *", inicio),
                        ComponentesWeb.campo("Duração", duracao), ComponentesWeb.campo("Fim do contrato", fim)),
                        UiRH.linha(lbContrato, corrigirFim))));
    }

    private JComponent salarios() {
        JButton juntar = UiRH.botao("Adicionar", ComponentesWeb.Variante.PRIMARIO, "Junta o subsídio, ou altera o valor se já existir", this::juntarSubsidio);
        JButton tirar = UiRH.botao("Retirar", ComponentesWeb.Variante.PERIGO, "Retira o subsídio seleccionado", () -> {
            int l = UiRH.linha(tSubsidios);
            if (l < 0) {
                UiRH.aviso(this, "Seleccione o subsídio na lista.");
                return;
            }
            subsidios.remove(l);
            mostrarSubsidios();
        });
        salario.addChangeListener(e -> total());
        return FormularioWeb.pilha(10,
                cartao("Salário base", FormularioWeb.pilha(6, FormularioWeb.grelha(230, 3, ComponentesWeb.campo("Salário base mensal (Kz) *", salario)), lbTotal)),
                cartao("Subsídios", FormularioWeb.pilha(8, FormularioWeb.grelha(230, 3, ComponentesWeb.campo("Subsídio", tipoSubsidio),
                        ComponentesWeb.campo("Valor mensal (Kz)", valorSubsidio), ComponentesWeb.campo(" ", UiRH.linha(juntar, tirar))), lista(tSubsidios))));
    }

    private JComponent fiscal() {
        return FormularioWeb.pilha(10,
                cartao("Impostos e segurança social", FormularioWeb.grelha(230, 3, ComponentesWeb.campo("NIF", nif),
                        ComponentesWeb.campo("Nº de segurança social (INSS)", numeroInss),
                        ComponentesWeb.campo("Desconta INSS", FormularioWeb.pilulas(rbInssSim, rbInssNao)),
                        ComponentesWeb.campo("Reformado que voltou a trabalhar", FormularioWeb.pilulas(rbReformadoSim, rbReformadoNao)))),
                cartao("Pagamento do salário", FormularioWeb.grelha(230, 3,
                        ComponentesWeb.campo("Forma de pagamento", FormularioWeb.pilulas(rbTransf, rbDeposito, rbCash)),
                        ComponentesWeb.campo("Nº da conta", numeroConta), ComponentesWeb.campo("IBAN", iban))));
    }

    private JComponent familia() {
        JButton juntar = UiRH.botao("Adicionar", ComponentesWeb.Variante.PRIMARIO, null, this::juntarFamiliar);
        JButton tirar = UiRH.botao("Retirar", ComponentesWeb.Variante.PERIGO, "Retira o familiar seleccionado", () -> {
            int l = UiRH.linha(tAgregado);
            if (l < 0) {
                UiRH.aviso(this, "Seleccione o familiar na lista.");
                return;
            }
            agregado.remove(l);
            mostrarAgregado();
        });
        return cartao("Filhos e abono de família", FormularioWeb.pilha(8, FormularioWeb.grelha(190, 4, ComponentesWeb.campo("Nome", nomeFamiliar),
                ComponentesWeb.campo("Data de nascimento", nascFamiliar), ComponentesWeb.campo("Abono mensal (Kz)", valorFamiliar),
                ComponentesWeb.campo(" ", UiRH.linha(juntar, tirar))), lista(tAgregado)));
    }

    private JComponent documentos() {
        JButton juntar = UiRH.botao("Adicionar ficheiro", ComponentesWeb.Variante.PRIMARIO, "BI, certificado, contrato... (imagem, PDF ou Word)", this::juntarAnexo);
        JButton ver = UiRH.botao("Abrir", ComponentesWeb.Variante.SECUNDARIO, null, this::abrirAnexo);
        JButton tirar = UiRH.botao("Eliminar", ComponentesWeb.Variante.PERIGO, null, this::eliminarAnexo);
        tAnexos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    abrirAnexo();
                }
            }
        });
        return cartao("Documentos digitalizados", FormularioWeb.pilha(8, FormularioWeb.grelha(300, 2,
                ComponentesWeb.campo("Tipo de documento", tipoAnexo), ComponentesWeb.campo(" ", UiRH.linha(juntar, ver, tirar))), lista(tAnexos),
                FormularioWeb.dica("Até 5 MB por documento. Fica guardado na base de dados e abre em qualquer computador do sistema.")));
    }

    // =====================================================================
    // ABRIR
    // =====================================================================
    private void abrir(int idFuncionario) {
        DadosFicha.Ficha f = new DadosFicha.Ficha();
        try (Connection cn = DadosRH.ligacao()) {
            encher(estadoCivil, cn, Tabela.ESTADO_CIVIL);
            encher(grau, cn, Tabela.GRAU);
            encher(especialidade, cn, Tabela.ESPECIALIDADE);
            encher(funcao, cn, Tabela.FUNCAO);
            encher(departamento, cn, Tabela.DEPARTAMENTO);
            encher(regime, cn, Tabela.REGIME);
            encher(tipoSubsidio, cn, Tabela.SUBSIDIO);
            anexos.clear();
            if (idFuncionario > 0) {
                f = DadosFicha.ler(cn, idFuncionario);
                anexos.addAll(DadosFicha.anexos(cn, idFuncionario));
                if (trazerAntigos(cn, anexos)) {
                    anexos.clear();
                    anexos.addAll(DadosFicha.anexos(cn, idFuncionario));
                }
            } else {
                f.numero = DadosFicha.proximoNumero(cn);
            }
        } catch (Exception e) {
            UiRH.erro(this, e);
            return;
        }
        porJuntar.clear();
        mostrar(f);
        mostrarAnexos();
        abas.setSelectedIndex(ABA_PESSOAL);
        (idFuncionario > 0 ? numero : nome).requestFocusInWindow();
    }

    private void mostrar(DadosFicha.Ficha f) {
        aCarregar = true;
        id = f.id;
        contaFechada = f.contaFechada;
        numero.setText(f.numero);
        nome.setText(f.nome);
        morada.setText(f.morada);
        telefone1.setText(f.telefone1);
        telefone2.setText(f.telefone2);
        marcar(f.sexo, rbF, rbM);
        nascimento.setDate(UiRH.paraDate(f.nascimento));
        escolher(estadoCivil, f.estadoCivil);
        documento.setSelectedIndex(0);
        for (String d : DOCUMENTOS) {
            if (UiRH.normalizar(d).equals(UiRH.normalizar(f.documento))) {
                documento.setSelectedItem(d);
            }
        }
        numeroDocumento.setText(f.numeroDocumento);
        emissao.setDate(UiRH.paraDate(f.emissaoDocumento));
        validade.setDate(UiRH.paraDate(f.validadeDocumento));
        escolher(grau, f.grau);
        escolher(especialidade, f.especialidade);
        escolher(funcao, f.funcao);
        escolher(departamento, f.departamento);
        escolher(regime, f.regime);
        (f.activo ? rbActivo : rbInactivo).setSelected(true);
        admissao.setDate(UiRH.paraDate(f.admissao));
        inicio.setDate(UiRH.paraDate(f.inicioContrato));
        marcar(f.tipoContrato, rbDet, rbInd);
        duracao.setSelectedItem(rbDet.isSelected() ? f.duracao : "");
        fim.setDate(UiRH.paraDate(rbDet.isSelected() ? f.fimContrato : null));
        salario.setValue(f.salario);
        nif.setText(f.nif);
        numeroInss.setText(f.numeroInss);
        (f.descontaInss ? rbInssSim : rbInssNao).setSelected(true);
        (f.reformado ? rbReformadoSim : rbReformadoNao).setSelected(true);
        marcar(f.formaPagamento, rbTransf, rbDeposito, rbCash);
        numeroConta.setText(f.numeroConta);
        iban.setText(DadosFicha.ibanFormatado(f.iban));
        subsidios.clear();
        subsidios.addAll(f.subsidios);
        agregado.clear();
        agregado.addAll(f.agregado);
        nomeFamiliar.setText("");
        nascFamiliar.setDate(null);
        valorFamiliar.setValue(0d);
        valorSubsidio.setValue(0d);
        mostrarSubsidios();
        mostrarAgregado();
        aCarregar = false;
        fim.setEnabled(!rbInd.isSelected());
        duracao.setEnabled(!rbInd.isSelected());
        avisoContrato();
        String antiguidade = f.admissao == null || f.admissao.isAfter(LocalDate.now()) ? ""
                : "  ·  na empresa há " + FuncionariosWeb.anos(Period.between(f.admissao, LocalDate.now()));
        lbNome.setText(id == 0 ? "Novo funcionário" : f.numero + "  ·  " + f.nome + antiguidade + (f.activo ? "" : "  ·  Inactivo"));
        gravado = texto(recolher());
        falta();
    }

    // =====================================================================
    // CONTRATO
    // =====================================================================
    private void mudouContrato() {
        if (aCarregar) {
            return;
        }
        fim.setEnabled(!rbInd.isSelected());
        duracao.setEnabled(!rbInd.isSelected());
        if (rbInd.isSelected()) {
            fim.setDate(null);
        } else {
            calcularFim();
        }
        avisoContrato();
    }

    private void calcularFim() {
        LocalDate d = DadosFicha.fimDoContrato(UiRH.data(inicio.getDate()), (String) duracao.getSelectedItem());
        if (d != null) {
            fim.setDate(UiRH.paraDate(d));
        }
    }

    private void avisoContrato() {
        LocalDate certo = rbDet.isSelected() ? DadosFicha.fimDoContrato(UiRH.data(inicio.getDate()), (String) duracao.getSelectedItem()) : null;
        LocalDate escrito = UiRH.data(fim.getDate());
        boolean diferente = certo != null && !certo.equals(escrito);
        corrigirFim.setVisible(diferente);
        lbContrato.setForeground(diferente ? ComponentesWeb.VERMELHO : ComponentesWeb.TEXTO_SUAVE);
        lbContrato.setText(rbInd.isSelected() ? "Contrato sem data de fim."
                : diferente ? "Pela duração, o contrato acaba em " + UiRH.data(certo) + (escrito == null ? "." : ", e não em " + UiRH.data(escrito) + ".")
                        : "O fim do contrato é calculado pelo início e pela duração.");
    }

    // =====================================================================
    // LISTAS
    // =====================================================================
    private void juntarSubsidio() {
        Opcao o = (Opcao) tipoSubsidio.getSelectedItem();
        double v = numero(valorSubsidio);
        if (o == null || v <= 0) {
            UiRH.aviso(this, "Escolha o subsídio e indique o valor.");
            return;
        }
        DadosFicha.Subsidio s = null;
        for (DadosFicha.Subsidio x : subsidios) {
            if (x.tipo.equals(o)) {
                s = x;
            }
        }
        if (s == null) {
            s = new DadosFicha.Subsidio();
            s.tipo = o;
            subsidios.add(s);
        }
        s.valor = v;
        valorSubsidio.setValue(0d);
        mostrarSubsidios();
    }

    private void mostrarSubsidios() {
        mSubsidios.setRowCount(0);
        for (DadosFicha.Subsidio s : subsidios) {
            mSubsidios.addRow(new Object[]{s.tipo.nome, UiRH.moeda(s.valor)});
        }
        total();
    }

    private void total() {
        double t = ((Number) salario.getValue()).doubleValue();
        for (DadosFicha.Subsidio s : subsidios) {
            t += s.valor;
        }
        lbTotal.setText("Salário base + subsídios: " + UiRH.moeda(t) + " Kz por mês, antes de descontos.");
    }

    private void juntarFamiliar() {
        LocalDate n = UiRH.data(nascFamiliar.getDate());
        if (nomeFamiliar.getText().trim().isEmpty() || n == null || n.isAfter(LocalDate.now())) {
            UiRH.aviso(this, "Indique o nome e a data de nascimento.");
            return;
        }
        DadosFicha.Familiar a = new DadosFicha.Familiar();
        a.nome = nomeFamiliar.getText().trim();
        a.nascimento = n;
        a.valor = numero(valorFamiliar);
        agregado.add(a);
        nomeFamiliar.setText("");
        nascFamiliar.setDate(null);
        valorFamiliar.setValue(0d);
        mostrarAgregado();
    }

    private void mostrarAgregado() {
        mAgregado.setRowCount(0);
        for (DadosFicha.Familiar a : agregado) {
            mAgregado.addRow(new Object[]{a.nome, UiRH.data(a.nascimento),
                a.nascimento == null ? "" : Period.between(a.nascimento, LocalDate.now()).getYears() + " anos", UiRH.moeda(a.valor)});
        }
    }

    // =====================================================================
    // GRAVAR
    // =====================================================================
    private DadosFicha.Ficha recolher() {
        DadosFicha.Ficha f = new DadosFicha.Ficha();
        f.id = id;
        f.numero = numero.getText().trim();
        f.nome = nome.getText().trim().replaceAll("\\s+", " ");
        f.morada = morada.getText().trim();
        f.telefone1 = DadosFicha.telefone(telefone1.getText());
        f.telefone2 = DadosFicha.telefone(telefone2.getText());
        f.sexo = marcado(rbF, rbM);
        f.nascimento = UiRH.data(nascimento.getDate());
        f.estadoCivil = idDe(estadoCivil);
        f.documento = (String) documento.getSelectedItem();
        f.numeroDocumento = numeroDocumento.getText().trim().toUpperCase(UiRH.PT);
        f.emissaoDocumento = UiRH.data(emissao.getDate());
        f.validadeDocumento = UiRH.data(validade.getDate());
        f.grau = idDe(grau);
        f.especialidade = idDe(especialidade);
        f.funcao = idDe(funcao);
        f.departamento = idDe(departamento);
        f.regime = idDe(regime);
        f.activo = rbActivo.isSelected();
        f.admissao = UiRH.data(admissao.getDate());
        f.inicioContrato = UiRH.data(inicio.getDate());
        f.fimContrato = UiRH.data(fim.getDate());
        f.tipoContrato = marcado(rbDet, rbInd);
        f.duracao = duracao.getSelectedItem() == null ? "" : (String) duracao.getSelectedItem();
        f.salario = numero(salario);
        f.nif = nif.getText().trim().toUpperCase(UiRH.PT);
        f.numeroInss = numeroInss.getText().trim();
        f.descontaInss = rbInssSim.isSelected();
        f.reformado = rbReformadoSim.isSelected();
        f.formaPagamento = marcado(rbTransf, rbDeposito, rbCash);
        f.numeroConta = numeroConta.getText().trim();
        f.iban = DadosFicha.ibanFormatado(iban.getText());
        f.subsidios.addAll(subsidios);
        f.agregado.addAll(agregado);
        return f;
    }

    /** O que impede a gravação: {aba, texto}; null se estiver tudo. */
    private static Object[] erro(DadosFicha.Ficha f) {
        Object[][] regras = {
            {f.numero.isEmpty(), ABA_PESSOAL, "Indique o número do funcionário."},
            {f.nome.isEmpty(), ABA_PESSOAL, "Indique o nome."},
            {f.nome.length() > MAX_TEXTO, ABA_PESSOAL, "O nome não pode passar de " + MAX_TEXTO + " letras (tem " + f.nome.length() + ")."},
            {f.morada.length() > MAX_TEXTO, ABA_PESSOAL, "A morada não pode passar de " + MAX_TEXTO + " letras (tem " + f.morada.length() + ")."},
            {f.nascimento == null, ABA_PESSOAL, "Indique a data de nascimento."},
            {f.sexo.isEmpty(), ABA_PESSOAL, "Indique o sexo."},
            {f.estadoCivil == 0, ABA_PESSOAL, "Escolha o estado civil."},
            {f.emissaoDocumento != null && f.validadeDocumento != null && !f.validadeDocumento.isAfter(f.emissaoDocumento), ABA_PESSOAL,
                "A validade do documento tem de ser depois da emissão."},
            {f.departamento == 0, ABA_CONTRATO, "Escolha o departamento."},
            {f.funcao == 0, ABA_CONTRATO, "Escolha a função."},
            {f.regime == 0, ABA_CONTRATO, "Escolha o regime de trabalho (dá os dias úteis do mês ao salário)."},
            {f.grau == 0, ABA_CONTRATO, "Escolha o grau académico."},
            {f.especialidade == 0, ABA_CONTRATO, "Escolha a especialidade."},
            {f.admissao == null, ABA_CONTRATO, "Indique a data de admissão."},
            {f.tipoContrato.isEmpty(), ABA_CONTRATO, "Indique o tipo de contrato."},
            {f.inicioContrato == null, ABA_CONTRATO, "Indique o início do contrato."},
            {f.nascimento != null && f.admissao != null && !f.admissao.isAfter(f.nascimento), ABA_CONTRATO,
                "A admissão tem de ser depois da data de nascimento."},
            {"Determinado".equals(f.tipoContrato) && f.duracao.isEmpty(), ABA_CONTRATO, "Escolha a duração do contrato."},
            {"Determinado".equals(f.tipoContrato) && f.fimContrato == null, ABA_CONTRATO, "Indique o fim do contrato."},
            {f.fimContrato != null && f.inicioContrato != null && f.fimContrato.isBefore(f.inicioContrato), ABA_CONTRATO,
                "O fim do contrato é antes do início."},
            {f.salario <= 0, ABA_SALARIO, "Indique o salário base."}};
        for (Object[] r : regras) {
            if ((Boolean) r[0]) {
                return new Object[]{r[1], r[2]};
            }
        }
        return null;
    }

    /** O que falta mas não impede gravar. */
    private static List<String> emFalta(DadosFicha.Ficha f) {
        List<String> l = new ArrayList<>();
        if (f.telefone1.isEmpty()) {
            l.add("telefone");
        }
        if (f.numeroDocumento.isEmpty()) {
            l.add("documento de identificação");
        } else if (f.validadeDocumento != null && f.validadeDocumento.isBefore(LocalDate.now())) {
            l.add("documento em dia (caducou em " + UiRH.data(f.validadeDocumento) + ")");
        }
        if (f.nif.isEmpty()) {
            l.add("NIF");
        }
        if (f.descontaInss && f.numeroInss.isEmpty()) {
            l.add("nº do INSS (está marcado para descontar)");
        }
        if (f.iban.isEmpty() && !"Cash".equals(f.formaPagamento)) {
            l.add("IBAN");
        } else if (!f.iban.isEmpty() && DadosFicha.erroIban(f.iban) != null) {
            l.add("IBAN correcto");
        }
        return l;
    }

    private void falta() {
        if (aCarregar) {
            return;
        }
        List<String> l = emFalta(recolher());
        lbFalta.setText(l.isEmpty() ? "Ficha completa." : "Falta: " + String.join(", ", l) + ".");
        lbFalta.setForeground(l.isEmpty() ? ComponentesWeb.VERDE.darker() : new java.awt.Color(180, 95, 6));
    }

    private void gravar() {
        DadosFicha.Ficha f = recolher();
        Object[] erro = erro(f);
        if (erro != null) {
            abas.setSelectedIndex((Integer) erro[0]);
            UiRH.aviso(this, (String) erro[1]);
            return;
        }
        // fichas antigas trazem IBAN mal escritos: avisa, mas não impede de corrigir o resto
        String iban = f.iban.isEmpty() ? null : DadosFicha.erroIban(f.iban);
        if (iban != null && util.ui.Mensagem.showConfirmDialog(this, iban + "\nGravar mesmo assim?", "IBAN",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            abas.setSelectedIndex(ABA_FISCAL);
            return;
        }
        if (contaFechada && f.activo && !ComponentesWeb.confirmarOperacao(this, "Reactivar funcionário",
                "O contrato de " + f.nome + " foi fechado. Gravar como activo volta a pô-lo ao serviço.")) {
            return;
        }
        try (Connection cn = DadosRH.ligacao()) {
            if (DadosFicha.donoDoNumero(cn, f.numero, f.id) != null) {
                abas.setSelectedIndex(ABA_PESSOAL);
                UiRH.aviso(this, "O número " + f.numero + " já é de " + DadosFicha.donoDoNumero(cn, f.numero, f.id) + ".");
                return;
            }
            if (f.id == 0 && DadosFicha.outroComNome(cn, f.nome, 0) != null && util.ui.Mensagem.showConfirmDialog(this,
                    "Já existe um funcionário chamado " + f.nome + ".\nRegistar outro com o mesmo nome?", "Recursos Humanos",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
                return;
            }
            String donoDoc = f.numeroDocumento.isEmpty() ? null : DadosFicha.donoDoDocumento(cn, f.numeroDocumento, f.id);
            if (donoDoc != null && util.ui.Mensagem.showConfirmDialog(this, "O documento " + f.numeroDocumento + " já está na ficha de " + donoDoc
                    + ".\nGravar mesmo assim?", "Recursos Humanos", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
                return;
            }
            f = DadosFicha.ler(cn, DadosFicha.gravar(cn, f, idUser, idEmpresa));
        } catch (Exception e) {
            UiRH.erro(this, e);
            return;
        }
        mostrar(f);
        juntarLidos();
        if (aoGravar != null) {
            aoGravar.run();
        }
        UiRH.info(this, "Ficha de " + f.nome + " gravada.");
    }

    // =====================================================================
    // SAIR
    // =====================================================================
    private boolean podeSair() {
        return texto(recolher()).equals(gravado) || util.ui.Mensagem.showConfirmDialog(this, "Há alterações por gravar. Sair sem gravar?",
                "Ficha do Funcionário", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    private void fechar() {
        if (podeSair()) {
            dispose();
        }
    }

    private static String texto(DadosFicha.Ficha f) {
        return String.join("\u0001", f.numero, f.nome, f.sexo, f.morada, f.telefone1, f.telefone2, f.documento, f.numeroDocumento, f.nif, f.numeroInss,
                f.tipoContrato, f.duracao, f.formaPagamento, f.numeroConta, f.iban, DadosFicha.textoSubsidios(f.subsidios), DadosFicha.textoAgregado(f.agregado))
                + java.util.Arrays.asList(f.nascimento, f.emissaoDocumento, f.validadeDocumento, f.admissao, f.inicioContrato, f.fimContrato, f.estadoCivil,
                        f.grau, f.especialidade, f.funcao, f.departamento, f.regime, f.activo, f.descontaInss, f.reformado, f.salario);
    }

    // =====================================================================
    // DOCUMENTOS
    // =====================================================================
    /** Documentos antigos que estejam na pasta deste computador passam para a base; os outros ficam como estão. */
    private static boolean trazerAntigos(Connection cn, List<DadosFicha.Anexo> l) {
        boolean mudou = false;
        for (DadosFicha.Anexo a : l) {
            File f = new File(util.DVML.AGENDA_FUNCIONARIO_ANEXO_PATH, a.ficheiro);
            if (a.tamanho == 0 && !a.ficheiro.isEmpty() && f.isFile() && f.length() > 0 && f.length() <= DadosFicha.MAX_ANEXO) {
                try {
                    DadosFicha.guardarConteudo(cn, a.id, Files.readAllBytes(f.toPath()));
                    mudou = true;
                } catch (Exception e) {
                    e.printStackTrace(); // continua a abrir pela pasta
                }
            }
        }
        return mudou;
    }

    private void mostrarAnexos() {
        mAnexos.setRowCount(0);
        for (DadosFicha.Anexo a : anexos) {
            mAnexos.addRow(new Object[]{a.tipo, a.ficheiro, a.tamanho == 0 ? "fora da base" : Math.max(1, a.tamanho / 1024) + " KB",
                a.data == null ? "" : a.data.format(UiRH.DATA_HORA)});
        }
    }

    /** Depois de gravar a ficha: as cópias do documento lido entram em Documentos. */
    private void juntarLidos() {
        if (porJuntar.isEmpty()) {
            return;
        }
        try (Connection cn = DadosRH.ligacao()) {
            while (!porJuntar.isEmpty()) {
                File f = porJuntar.remove(0); // se falhar, avisa uma vez e a ficha continua gravada
                String n = f.getName();
                byte[] dados = LeitorDocumento.paraGuardar(f, DadosFicha.MAX_ANEXO);
                if (dados.length != f.length()) {
                    n = n.replaceFirst("\\.[^.]*$", "") + ".jpg"; // foto reduzida
                }
                DadosFicha.gravarAnexo(cn, id, tipoPorJuntar, n.length() > 100 ? n.substring(n.length() - 100) : n, dados, idUser);
            }
            anexos.clear();
            anexos.addAll(DadosFicha.anexos(cn, id));
        } catch (Exception e) {
            UiRH.erro(this, new IllegalStateException("A ficha ficou gravada, mas a cópia do documento não: " + e.getMessage()
                    + "\nPode juntá-la no separador Documentos.", e));
        }
        mostrarAnexos();
    }

    // =====================================================================
    // BI / PASSAPORTE
    // =====================================================================
    private void documentoLido(LeitorDocumento.Documento d, List<File> ficheiros) {
        List<LerDocumentoDialogo.Proposta> ps = new ArrayList<>();
        propor(ps, "Nome completo", d.nome, nome.getText(), () -> nome.setText(d.nome));
        propor(ps, "Sexo", d.sexo, marcado(rbF, rbM), () -> marcar(d.sexo, rbF, rbM));
        propor(ps, "Data de nascimento", d.nascimento, nascimento);
        for (int i = 0; d.estadoCivil != null && i < estadoCivil.getItemCount(); i++) {
            Opcao o = estadoCivil.getItemAt(i);
            if (LeitorDocumento.maiusculas(o.nome).startsWith(d.estadoCivil)) {
                propor(ps, "Estado civil", o.nome, estadoCivil.getSelectedItem() == null ? "" : ((Opcao) estadoCivil.getSelectedItem()).nome, () -> estadoCivil.setSelectedItem(o));
                break;
            }
        }
        propor(ps, "Documento", d.tipo, (String) documento.getSelectedItem(), () -> documento.setSelectedItem(d.tipo));
        propor(ps, "Número", d.numero, numeroDocumento.getText(), () -> numeroDocumento.setText(d.numero));
        propor(ps, "Emitido em", d.emissao, emissao);
        propor(ps, "Válido até", d.validade, validade);
        String m = d.morada != null && d.morada.length() > MAX_TEXTO ? d.morada.substring(0, MAX_TEXTO).trim() : d.morada;
        propor(ps, "Morada", m, morada.getText(), () -> morada.setText(m));
        boolean bi = LeitorDocumento.BI.equals(d.tipo) && LeitorDocumento.NUMERO_BI.matcher(d.numero).matches();
        if (bi && nif.getText().trim().isEmpty()) {
            propor(ps, "NIF (igual ao nº do BI)", d.numero, "", () -> nif.setText(d.numero));
        }

        List<String> avisos = new ArrayList<>();
        if (d.porIA) {
            avisos.add("Lido por IA, que se pode enganar: confira letra a letra o número e as datas.");
        }
        if (d.porTexto) {
            avisos.add("Lido das letras do documento: confira com ele antes de passar" + (d.duvidas.isEmpty() ? "." : ", sobretudo " + String.join(", ", d.duvidas) + "."));
            if (d.numero == null) {
                avisos.add("Não consegui ler o número: escreva-o à mão.");
            }
        }
        if (LeitorDocumento.BI.equals(d.tipo) && !bi) {
            avisos.add("O número " + d.numero + " não tem o formato do BI (000000000LA000).");
        }
        if (d.validade != null && d.validade.isBefore(LocalDate.now())) {
            avisos.add("O documento caducou em " + UiRH.data(d.validade) + ".");
        }
        if (d.nome != null && d.nome.length() > MAX_TEXTO) {
            avisos.add("O nome tem " + d.nome.length() + " letras e a ficha aceita " + MAX_TEXTO + ": abrevie um dos nomes do meio.");
        }
        if (d.nome != null && !nome.getText().trim().isEmpty() && !parecido(d.nome, nome.getText())) {
            avisos.add("Atenção: o nome lido não é o desta ficha. Será o documento de outra pessoa?");
        }
        try (Connection cn = DadosRH.ligacao()) {
            String dono = d.numero == null ? null : DadosFicha.donoDoDocumento(cn, d.numero, id);
            if (dono != null) {
                avisos.add("Este documento já está na ficha de " + dono + ".");
            }
        } catch (Exception e) {
            UiRH.erro(this, e);
            return;
        }
        if (ps.isEmpty()) {
            UiRH.info(this, "A ficha já tem tudo o que está no documento.");
            return;
        }
        javax.swing.JCheckBox guardar = ficheiros.isEmpty() ? null : new javax.swing.JCheckBox("Guardar a cópia no separador Documentos, ao gravar a ficha", true);
        if (LerDocumentoDialogo.conferir(this, ps, avisos, guardar)) {
            porJuntar.clear();
            if (guardar != null && guardar.isSelected()) {
                porJuntar.addAll(ficheiros);
                tipoPorJuntar = LeitorDocumento.PASSAPORTE.equals(d.tipo) ? "Passaporte" : "Bilhete de Identidade";
            }
            abas.setSelectedIndex(ABA_PESSOAL);
            falta();
        }
    }

    private static void propor(List<LerDocumentoDialogo.Proposta> ps, String campo, String lido, String actual, Runnable por) {
        if (lido != null && !lido.equals(actual == null ? "" : actual.trim())) {
            ps.add(new LerDocumentoDialogo.Proposta(campo, lido, actual, por));
        }
    }

    private static void propor(List<LerDocumentoDialogo.Proposta> ps, String campo, LocalDate lida, com.toedter.calendar.JDateChooser c) {
        propor(ps, campo, lida == null ? null : UiRH.data(lida), c.getDate() == null ? "" : UiRH.data(UiRH.data(c.getDate())), () -> c.setDate(UiRH.paraDate(lida)));
    }

    /** O primeiro nome e mais um em comum chegam (há fichas com nomes abreviados). */
    static boolean parecido(String a, String b) {
        List<String> x = java.util.Arrays.asList(LeitorDocumento.maiusculas(a).split("\\s+")), y = java.util.Arrays.asList(LeitorDocumento.maiusculas(b).split("\\s+"));
        return x.get(0).equals(y.get(0)) && x.stream().filter(n -> n.length() > 3 && y.contains(n)).count() >= Math.min(2, Math.min(x.size(), y.size()));
    }

    private void juntarAnexo() {
        if (id == 0) {
            UiRH.aviso(this, "Grave primeiro a ficha; depois junte os documentos.");
            return;
        }
        if (tipoAnexo.getSelectedIndex() <= 0) {
            UiRH.aviso(this, "Escolha o tipo de documento.");
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setAcceptAllFileFilterUsed(false);
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Imagem, PDF ou Word", EXTENSOES));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            juntarFicheiro(fc.getSelectedFile());
        }
    }

    private void juntarFicheiro(File origem) {
        String nomeFicheiro = origem.getName();
        int ponto = nomeFicheiro.lastIndexOf('.');
        String extensao = ponto < 0 ? "" : nomeFicheiro.substring(ponto + 1).toLowerCase(UiRH.PT);
        if (!origem.isFile() || origem.length() == 0 || !java.util.Arrays.asList(EXTENSOES).contains(extensao)) {
            UiRH.aviso(this, "Escolha uma imagem, um PDF ou um documento Word.");
            return;
        }
        if (origem.length() > DadosFicha.MAX_ANEXO) {
            UiRH.aviso(this, "O ficheiro tem mais de 5 MB. Digitalize-o com menos resolução.");
            return;
        }
        if (nomeFicheiro.length() > 100) { // largura da coluna
            nomeFicheiro = nomeFicheiro.substring(0, 99 - extensao.length()) + "." + extensao;
        }
        try (Connection cn = DadosRH.ligacao()) {
            DadosFicha.gravarAnexo(cn, id, (String) tipoAnexo.getSelectedItem(), nomeFicheiro, Files.readAllBytes(origem.toPath()), idUser);
            anexos.clear();
            anexos.addAll(DadosFicha.anexos(cn, id));
            tipoAnexo.setSelectedIndex(0);
        } catch (Exception e) {
            UiRH.erro(this, e);
        }
        mostrarAnexos();
    }

    private DadosFicha.Anexo anexoEscolhido() {
        int l = UiRH.linha(tAnexos);
        if (l < 0) {
            UiRH.aviso(this, "Seleccione um documento na lista.");
            return null;
        }
        return anexos.get(l);
    }

    private void abrirAnexo() {
        DadosFicha.Anexo a = anexoEscolhido();
        if (a == null) {
            return;
        }
        File f;
        try {
            f = ficheiroDe(a);
        } catch (Exception e) {
            UiRH.erro(this, e);
            return;
        }
        if (!f.isFile()) {
            UiRH.aviso(this, "Este documento é antigo e só existe no computador onde foi adicionado.\nAbra lá a ficha uma vez: passa para a base de dados.");
            return;
        }
        UiRH.abrir(this, f);
    }

    /** Cópia temporária para ver (apagada ao fechar o programa); os antigos sem conteúdo na base abrem pela pasta. */
    private static File ficheiroDe(DadosFicha.Anexo a) throws Exception {
        if (a.tamanho == 0) {
            return new File(util.DVML.AGENDA_FUNCIONARIO_ANEXO_PATH, a.ficheiro);
        }
        File pasta = Files.createTempDirectory("kitanda_rh").toFile();
        pasta.deleteOnExit();
        File f = new File(pasta, a.ficheiro.replaceAll("[\\\\/:*?\"<>|]", "_"));
        f.deleteOnExit();
        try (Connection cn = DadosRH.ligacao()) {
            Files.write(f.toPath(), DadosFicha.conteudo(cn, a.id));
        }
        return f;
    }

    private void eliminarAnexo() {
        DadosFicha.Anexo a = anexoEscolhido();
        if (a == null || !ComponentesWeb.confirmarOperacao(this, "Eliminar documento", "Apagar " + a.ficheiro + " da ficha.")) {
            return;
        }
        try (Connection cn = DadosRH.ligacao()) {
            DadosFicha.eliminarAnexo(cn, a.id);
            anexos.remove(a);
        } catch (Exception e) {
            UiRH.erro(this, e);
        }
        mostrarAnexos();
    }

    // =====================================================================
    // PEÇAS
    // =====================================================================
    private static JComponent aba(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(ComponentesWeb.FUNDO_PAGINA);
        p.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 2, 4, 2));
        p.add(c, BorderLayout.NORTH);
        return p;
    }

    private static JComponent cartao(String titulo, JComponent c) {
        return FormularioWeb.cartao(titulo, UiRH.COR_RH, c);
    }

    private static JComponent lista(JTable t) {
        JComponent r = UiRH.rolagem(t);
        r.setPreferredSize(new Dimension(400, 150));
        return r;
    }

    private static JSpinner valor() {
        JSpinner s = new JSpinner(new SpinnerNumberModel(0d, 0d, 1e12, 1000d));
        s.setEditor(new JSpinner.NumberEditor(s, "#,##0.00"));
        FormularioWeb.spinner(s);
        return s;
    }

    /** Lê também o que ainda está a ser escrito no campo. */
    private static double numero(JSpinner s) {
        try {
            s.commitEdit();
        } catch (java.text.ParseException e) {
            // texto que não é número: fica o último valor válido
        }
        return ((Number) s.getValue()).doubleValue();
    }

    private static void grupo(JToggleButton... bs) {
        ButtonGroup g = new ButtonGroup();
        for (JToggleButton b : bs) {
            g.add(b);
        }
    }

    private static void marcar(String texto, JToggleButton... bs) {
        ((javax.swing.DefaultButtonModel) bs[0].getModel()).getGroup().clearSelection();
        for (JToggleButton b : bs) {
            if (b.getText().equalsIgnoreCase(texto)) {
                b.setSelected(true);
            }
        }
    }

    private static String marcado(JToggleButton... bs) {
        for (JToggleButton b : bs) {
            if (b.isSelected()) {
                return b.getText();
            }
        }
        return "";
    }

    private static void encher(JComboBox<Opcao> c, Connection cn, Tabela t) throws java.sql.SQLException {
        c.setModel(new DefaultComboBoxModel<>(DadosFicha.opcoes(cn, t).toArray(new Opcao[0])));
        c.setSelectedItem(null);
    }

    private static void escolher(JComboBox<Opcao> c, int id) {
        c.setSelectedItem(null);
        for (int i = 0; i < c.getItemCount(); i++) {
            if (c.getItemAt(i).id == id) {
                c.setSelectedIndex(i);
            }
        }
    }

    private static int idDe(JComboBox<Opcao> c) {
        return c.getSelectedItem() == null ? 0 : ((Opcao) c.getSelectedItem()).id;
    }

    /** Combo com um "+" que acrescenta à tabela sem sair da ficha. */
    private JComponent comNovo(JComboBox<Opcao> c, Tabela t, String oQue) {
        JButton mais = new JButton("+");
        mais.addActionListener(e -> {
            JTextField campo = new JTextField();
            FormularioWeb.campoTexto(campo);
            JPanel p = FormularioWeb.pilha(6, ComponentesWeb.campo("Nome (" + oQue + ")", campo));
            p.setPreferredSize(new Dimension(320, 60));
            if (util.ui.Mensagem.showConfirmDialog(this, p, "Acrescentar " + oQue, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)
                    != JOptionPane.OK_OPTION || campo.getText().trim().isEmpty()) {
                return;
            }
            String n = campo.getText().trim();
            try (Connection cn = DadosRH.ligacao()) {
                Opcao o = DadosFicha.novaOpcao(cn, t, n.length() > MAX_TEXTO ? n.substring(0, MAX_TEXTO) : n);
                encher(c, cn, t);
                c.setSelectedItem(o);
            } catch (Exception ex) {
                UiRH.erro(this, ex);
            }
        });
        return FormularioWeb.comBotao(c, mais, "Acrescentar " + oQue);
    }
}
