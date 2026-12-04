/*
 * FicheiroSAFTVisao.java
 *
 * Gera o ficheiro SAF-T (AO) de vendas de um mês. A janela é montada em
 * código (padrão web: util.ui.FormularioWeb); o período é sempre um mês
 * inteiro, escolhido por mês e ano.
 */
package visao;

import dao.AmortizacaoDividaDao;
import dao.AnoEconomicoDao;
import dao.DadosInstituicaoDao;
import dao.NotasDao;
import dao.VendaDao;
import entity.AmortizacaoDivida;
import entity.Notas;
import entity.NotasItem;
import entity.TbCliente;
import entity.TbDadosInstituicao;
import entity.TbItemVenda;
import entity.TbProduto;
import entity.TbVenda;
import comercial.controller.VendasController;
import comercial.controller.AmortizacaoDividasController;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.Dimension;
import java.io.*;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import javax.persistence.EntityManagerFactory;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import static kitanda.util.CfConstantes.YYYY_MM_DD;
import static kitanda.util.CfConstantes.YYYY_MM_DD_T_HH_MM_SS;
import util.BDConexao;
import util.DVML;
import static util.DVML.*;
import util.DefinicoesUtil;
import util.JPAEntityMannagerFactoryUtil;
import util.MetodosUtil;
import static util.MetodosUtil.*;
import util.ui.ComponentesWeb;
import util.ui.FormularioWeb;
import util.ui.LayoutSeguro;

/**
 *
 * @author Domingos Dala Vunge
 */
public class FicheiroSAFTVisao extends javax.swing.JFrame {

    private static final String[] MESES = {"Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
        "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"};
    private static final String[] MESES_FICHEIRO = {"JANEIRO", "FEVEREIRO", "MARCO", "ABRIL", "MAIO", "JUNHO",
        "JULHO", "AGOSTO", "SETEMBRO", "OUTUBRO", "NOVEMBRO", "DEZEMBRO"};

    private static EntityManagerFactory emf = JPAEntityMannagerFactoryUtil.em;
    private static DadosInstituicaoDao dadosInstituicaoDao = new DadosInstituicaoDao(emf);
    private static AnoEconomicoDao anoEconomicoDao = new AnoEconomicoDao(emf);
    private static AmortizacaoDividaDao amortizacaoDividaDao = new AmortizacaoDividaDao(emf);
    private static VendaDao vendaDao = new VendaDao(emf);
    private static NotasDao notasDao = new NotasDao(emf);
    private static List<TbCliente> list_cliente_venda = null;
    private static List<TbProduto> list_produto_venda = null;
    private static List<TbProduto> list_produto_notas = null;
    private static List<TbVenda> list_venda = null;
    private static List<TbVenda> list_recibo = null;
    private static List<TbVenda> list_proforma = null;
    private static List<Notas> list_notas = null;
    private static List<TbItemVenda> list_item_proforma = null;
    private static List<TbItemVenda> list_item_venda = null;
    private static List<NotasItem> list_notas_item = null;
    private static BDConexao conexao;
    private static AmortizacaoDividasController amortizacaoDividasController;
    private static int line_number = 0;

    // componentes (os três públicos são usados por VendasController / AmortizacaoDividaController)
    public static JButton btnSalvar;
    public static JProgressBar jProgressBar1;
    public static JTextArea txtStatus;
    private static JComboBox<String> cbMes;
    private static JSpinner spAno;
    private JLabel lbPeriodo;
    private JButton btnAbrirPasta;
    private JButton btnCancelar;

    public FicheiroSAFTVisao(BDConexao conexao) {
        FicheiroSAFTVisao.conexao = conexao;
        amortizacaoDividasController = new AmortizacaoDividasController(conexao);

        initComponents();
        LayoutSeguro.aplicar(this, "Ficheiro SAF-T", this::montarLayoutWeb);
        actualizarPeriodo();
    }

    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Gerar ficheiro SAF-T");

        // por omissão o mês anterior: é o que normalmente se entrega
        Calendar anterior = Calendar.getInstance();
        anterior.add(Calendar.MONTH, -1);
        int anoActual = Calendar.getInstance().get(Calendar.YEAR);

        cbMes = new JComboBox<>(MESES);
        cbMes.setSelectedIndex(anterior.get(Calendar.MONTH));
        cbMes.addActionListener(e -> actualizarPeriodo());

        spAno = new JSpinner(new SpinnerNumberModel(anterior.get(Calendar.YEAR), 2019, anoActual + 1, 1));
        spAno.setEditor(new JSpinner.NumberEditor(spAno, "0"));
        spAno.addChangeListener(e -> actualizarPeriodo());

        lbPeriodo = FormularioWeb.dica("");

        btnSalvar = new JButton("Gerar SAF-T");
        btnSalvar.addActionListener(e -> DefinicoesUtil.executarComBotao(btnSalvar, () -> procedimentoGerarSaft()));

        btnAbrirPasta = new JButton("Abrir pasta");
        btnAbrirPasta.addActionListener(e -> abrirPasta());

        btnCancelar = new JButton("Sair");
        btnCancelar.addActionListener(e -> dispose());

        jProgressBar1 = new JProgressBar();
        jProgressBar1.setStringPainted(true);

        txtStatus = new JTextArea(5, 40);
        txtStatus.setEditable(false);
        txtStatus.setLineWrap(true);
        txtStatus.setWrapStyleWord(true);

        // disposição simples (só se vê se o padrão web falhar a montar)
        JPanel topo = new JPanel();
        topo.add(new JLabel("Mês"));
        topo.add(cbMes);
        topo.add(new JLabel("Ano"));
        topo.add(spAno);
        topo.add(btnSalvar);
        topo.add(btnCancelar);
        JPanel raiz = new JPanel(new BorderLayout(0, 8));
        raiz.add(topo, BorderLayout.NORTH);
        raiz.add(new JScrollPane(txtStatus), BorderLayout.CENTER);
        raiz.add(jProgressBar1, BorderLayout.SOUTH);
        getContentPane().add(raiz);
        pack();
        setLocationRelativeTo(null);
    }

    private void montarLayoutWeb() {
        FormularioWeb.combo(cbMes);
        FormularioWeb.spinner(spAno);
        FormularioWeb.botaoSalvar(btnSalvar, "Gera o ficheiro SAF-T do mês escolhido");
        ComponentesWeb.botao(btnAbrirPasta, ComponentesWeb.Variante.SECUNDARIO, null, "Abre a pasta onde ficam os ficheiros SAF-T");
        FormularioWeb.botaoSair(btnCancelar, "Fechar a janela");

        JPanel campos = FormularioWeb.grelha(180, 2, campo("Mês", cbMes), campo("Ano", spAno));
        JPanel periodo = ComponentesWeb.transparente(new BorderLayout(0, 8));
        periodo.add(campos, BorderLayout.NORTH);
        periodo.add(lbPeriodo, BorderLayout.SOUTH);

        jProgressBar1.setPreferredSize(new Dimension(100, 22));
        txtStatus.setFont(util.ui.EstiloUI.FONTE.deriveFont(13f));
        txtStatus.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane rolagemEstado = new JScrollPane(txtStatus);
        rolagemEstado.setBorder(BorderFactory.createLineBorder(ComponentesWeb.LINHA));
        rolagemEstado.setPreferredSize(new Dimension(100, 120));
        JPanel progresso = ComponentesWeb.transparente(new BorderLayout(0, 10));
        progresso.add(jProgressBar1, BorderLayout.NORTH);
        progresso.add(rolagemEstado, BorderLayout.CENTER);

        FormularioWeb.montar(this,
                FormularioWeb.cabecalho("Ficheiro SAF-T de vendas (AO)", "Escolha o mês e gere o ficheiro para a AGT", null),
                FormularioWeb.pilha(12,
                        FormularioWeb.cartao("Período", ComponentesWeb.AZUL_VIVO, periodo),
                        FormularioWeb.cartao("Progresso", ComponentesWeb.VERDE, progresso)),
                FormularioWeb.barraAccoes(FormularioWeb.dica("O ficheiro inclui todos os documentos do mês"),
                        btnSalvar, btnAbrirPasta, btnCancelar),
                "Ficheiro SAF-T");
        FormularioWeb.ajustar(this, 720, 620, 560, 420);
    }

    private static JPanel campo(String rotulo, java.awt.Component componente) {
        JLabel l = new JLabel(rotulo);
        l.setFont(util.ui.EstiloUI.FONTE_NEGRITO.deriveFont(12.5f));
        l.setForeground(ComponentesWeb.TEXTO_SUAVE);
        l.setLabelFor(componente);
        JPanel p = ComponentesWeb.transparente(new BorderLayout(0, 4));
        p.add(l, BorderLayout.NORTH);
        p.add(componente, BorderLayout.CENTER);
        return p;
    }

    private void actualizarPeriodo() {
        SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy");
        lbPeriodo.setText("Período: de " + f.format(dataInicio()) + " a " + f.format(dataFim()));
    }

    /** Primeiro dia do mês escolhido, 00:00:00. */
    private static Date dataInicio() {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(((Number) spAno.getValue()).intValue(), cbMes.getSelectedIndex(), 1);
        return c.getTime();
    }

    /** Último dia do mês escolhido, 23:59:59. */
    private static Date dataFim() {
        Calendar c = Calendar.getInstance();
        c.setTime(dataInicio());
        c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
        c.set(Calendar.HOUR_OF_DAY, 23);
        c.set(Calendar.MINUTE, 59);
        c.set(Calendar.SECOND, 59);
        return c.getTime();
    }

    private void abrirPasta() {
        try {
            File pasta = new File(CAMINHO_SAFT);
            pasta.mkdirs();
            Desktop.getDesktop().open(pasta);
        } catch (IOException | RuntimeException e) {
            util.ui.Mensagem.showMessageDialog(this, "Não foi possível abrir a pasta: " + e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new FicheiroSAFTVisao(BDConexao.getInstancia()).setVisible(true));
    }

    public void actualizar_hash() {
        list_venda = vendaDao.getAllVendaForUpdateHash(dataInicio(), dataFim());
        VendasController.actualizar_hash(list_venda, vendaDao, conexao);
    }

    private static String getNomeFicheiro() {
        return "SAFT_" + MESES_FICHEIRO[cbMes.getSelectedIndex()] + "_" + spAno.getValue() + ".xml";
    }

    /** Chamado no fim da actualização dos hashes (VendasController / AmortizacaoDividaController). */
    public static void gerarFcheiroSAFT() {
        try {
            File ficheiro = gerarFicheiroSAFTInterno();
            estado("Ficheiro gerado: " + ficheiro.getCanonicalPath());
        } catch (Throwable e) {
            e.printStackTrace();
            estado("Falha ao gerar o ficheiro SAF-T: " + e);
        } finally {
            SwingUtilities.invokeLater(() -> btnSalvar.setEnabled(true));
        }
    }

    private static void estado(String texto) {
        SwingUtilities.invokeLater(() -> txtStatus.setText(texto));
    }

    private static File gerarFicheiroSAFTInterno() throws IOException {
        //#TOP
        int numero_linha;
        List<AmortizacaoDivida> linhas_amortizacao;
        File directorio = new File(CAMINHO_SAFT);
//        File ficheiroSAFT = new File( CAMINHO_SAFT + "/" + FICHEIRO_SAFT );
        File ficheiroSAFT = new File(CAMINHO_SAFT + "/" + getNomeFicheiro());

        List<TbVenda> list_venda = vendaDao.getAllVendaExceptoFacturaProformaAndReciboAlterado(dataInicio(), dataFim());
        list_cliente_venda = vendaDao.getAllClienteVenda(dataInicio(), dataFim());
        list_recibo = vendaDao.getAllRecibo(dataInicio(), dataFim());
        list_proforma = vendaDao.getAllFacturaProforma(dataInicio(), dataFim());
        list_produto_venda = vendaDao.getAllProdutosVenda(dataInicio(), dataFim());

        //CRIAR CAMINHO DO DIRECTORIO DO FICHEIRO SAFT CASO NÃO EXISTAM
        directorio.mkdirs();

        //ELIMINAR O FICHEIRO SAFT CASO EXISTA
        if (ficheiroSAFT.exists()) {
            ficheiroSAFT.delete();
        }

        TbDadosInstituicao dadosDadosInstituicao = dadosInstituicaoDao.findTbDadosInstituicao(1);
        /*Prencher as constantes do Header*/
        AGT_SAFT_COMPANY_ID = dadosDadosInstituicao.getNif();
        AGT_SAFT_TAX_REGISTRATION_NUMBER = dadosDadosInstituicao.getNif();
        AGT_SAFT_TAX_ACCOUNTING_BASIS = "F";
        AGT_SAFT_COMPANY_NAME = getStringValida(dadosDadosInstituicao.getNome());
        AGT_SAFT_BUSINESS_NAME = getStringValida(dadosDadosInstituicao.getNome());
        AGT_SAFT_ADDRESS_DETAIL = getStringValida(dadosDadosInstituicao.getEnderecos());
        AGT_SAFT_CITY = getStringValida("Luanda");
        AGT_SAFT_COUNTRY = "AO";
        AGT_SAFT_FISCAL_YEAR = anoEconomicoDao.getLastObject().getDesignacao();
        AGT_SAFT_START_DATE = formateDate(YYYY_MM_DD, dataInicio());
        AGT_SAFT_END_DATE = formateDate(YYYY_MM_DD, dataFim());
        AGT_SAFT_CURRENCY_CODE = "AOA";
        AGT_SAFT_DATE_CREATED = formateDate(YYYY_MM_DD, new Date());
        AGT_SAFT_TAX_ENTITY = getStringValida(dadosDadosInstituicao.getPosto());
//        AGT_SAFT_TAX_ENTITY = "Global";
        AGT_SAFT_PRODUCT_COMPANY_TAX_ID = "5417221951";
        AGT_SAFT_SOFTWARE_VALIDATION_NUMBER = "258/AGT/2020";
        AGT_SAFT_PRODUCT_ID = NAME_SOFTWARE + "/" + NAME_COMPANY;
        AGT_SAFT_PRODUCT_VERSION = VERSION_SOFTWARE;
        AGT_SAFT_TELEPHONE = "923409284 940537124";
        AGT_SAFT_FAX = "0000000";
        AGT_SAFT_EMAIL = "dvml.comercial@gmail.com";
        AGT_SAFT_WEBSITE = "";

        StringBuilder buffer = new StringBuilder();
//encoding="utf-8"
        //ADICIONAR LINHAS AO FICHEIRO SAFT
        buffer.append("<?xml version=\"1.0\" encoding=\"windows-1252\"?>");
//        buffer.append( "<?xml version=\"1.0\" encoding=\"utf-8\"?>" );
        buffer.append("\n");
        buffer.append("<AuditFile  xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:schemaLocation=\"urn:OECD:StandardAuditFile-Tax:AO_1.01_01 SAFTAO1.01_01.xsd\" xmlns=\"urn:OECD:StandardAuditFile-Tax:AO_1.01_01\">");
        {
            buffer.append("\n");

            //CABEÇALHO
            buffer.append("<Header>");
            {
                buffer.append("\n");
                buffer.append("<AuditFileVersion>").append(AGT_SAFT_AUDIT_FILE_VERSION).append("</AuditFileVersion>");
                buffer.append("\n");
                buffer.append("<CompanyID>").append(AGT_SAFT_COMPANY_ID).append("</CompanyID>");
                buffer.append("\n");
                buffer.append("<TaxRegistrationNumber>").append(AGT_SAFT_TAX_REGISTRATION_NUMBER).append("</TaxRegistrationNumber>");
                buffer.append("\n");
                buffer.append("<TaxAccountingBasis>").append(AGT_SAFT_TAX_ACCOUNTING_BASIS).append("</TaxAccountingBasis>");
                buffer.append("\n");
                buffer.append("<CompanyName>").append(AGT_SAFT_COMPANY_NAME).append("</CompanyName>");
                buffer.append("\n");
                buffer.append("<BusinessName>").append(AGT_SAFT_BUSINESS_NAME).append("</BusinessName>");
                buffer.append("\n");

                buffer.append("<CompanyAddress>");
                {
                    buffer.append("\n");
                    buffer.append("<AddressDetail>").append(AGT_SAFT_ADDRESS_DETAIL).append("</AddressDetail>");
                    buffer.append("\n");
                    buffer.append("<City>").append(AGT_SAFT_CITY).append("</City>");
                    buffer.append("\n");
                    buffer.append("<Country>").append(AGT_SAFT_COUNTRY).append("</Country>");
                    buffer.append("\n");
                }
                buffer.append("</CompanyAddress>");

                buffer.append("\n");
                buffer.append("<FiscalYear>").append(AGT_SAFT_FISCAL_YEAR).append("</FiscalYear>");
                buffer.append("\n");
                buffer.append("<StartDate>").append(AGT_SAFT_START_DATE).append("</StartDate>");
                buffer.append("\n");
                buffer.append("<EndDate>").append(AGT_SAFT_END_DATE).append("</EndDate>");
                buffer.append("\n");
                buffer.append("<CurrencyCode>").append(AGT_SAFT_CURRENCY_CODE).append("</CurrencyCode>");
                buffer.append("\n");
                buffer.append("<DateCreated>").append(AGT_SAFT_DATE_CREATED).append("</DateCreated>");
                buffer.append("\n");
                buffer.append("<TaxEntity>").append(AGT_SAFT_TAX_ENTITY).append("</TaxEntity>");
                buffer.append("\n");
                buffer.append("<ProductCompanyTaxID>").append(AGT_SAFT_PRODUCT_COMPANY_TAX_ID).append("</ProductCompanyTaxID>");
                buffer.append("\n");
                buffer.append("<SoftwareValidationNumber>").append(AGT_SAFT_SOFTWARE_VALIDATION_NUMBER).append("</SoftwareValidationNumber>");
                buffer.append("\n");
                buffer.append("<ProductID>").append(AGT_SAFT_PRODUCT_ID).append("</ProductID>");
                buffer.append("\n");
                buffer.append("<ProductVersion>").append(AGT_SAFT_PRODUCT_VERSION).append("</ProductVersion>");
                buffer.append("\n");
                buffer.append("<Telephone>").append(AGT_SAFT_TELEPHONE).append("</Telephone>");
                buffer.append("\n");
                buffer.append("<Fax>").append(AGT_SAFT_FAX).append("</Fax>");
                buffer.append("\n");
                buffer.append("<Email>").append(AGT_SAFT_EMAIL).append("</Email>");
                buffer.append("\n");
                buffer.append("<Website>").append(AGT_SAFT_WEBSITE).append("</Website>");
                buffer.append("\n");

            }
            buffer.append("</Header>");
            buffer.append("\n");

            //REGISTROS RELACIONADOS AS FATURAS
            buffer.append("<MasterFiles>");
            {

                {
                    //INICIO CICLO DOS CLIENTE
                    for (TbCliente cliente : list_cliente_venda) {

                        buffer.append("<Customer>");
                        AGT_SAFT_CUSTOMER_ID = String.valueOf(cliente.getCodigo());
                        AGT_SAFT_CUSTOMER_ACCOUNT_ID = "Desconhecido";
//                        AGT_SAFT_CUSTOMER_TAX_ID = ( "".equals( cliente.getNif() ) || cliente.getNif() == null ) ? NUMBER_NIF_GENERICO : cliente.getNif();
                        AGT_SAFT_CUSTOMER_TAX_ID = getNifCliente(cliente);
                        System.out.println("TAX ID: " + AGT_SAFT_CUSTOMER_TAX_ID);
                        AGT_SAFT_CUSTUMER_COMPANY_NAME = getStringValida(cliente.getNome());
                        String morada_cliente = (!cliente.getMorada().equals("") ? cliente.getMorada() : "n/a");
                        AGT_SAFT_CUSTUMER_ADDRESS_DETAIL = getStringValida(morada_cliente);
                        AGT_SAFT_CUSTUMER_CITY = getStringValida("Luanda");
                        AGT_SAFT_CUSTUMER_POSTAL_CODE = "*";
                        AGT_SAFT_CUSTUMER_COUNTRY = "AO";
                        AGT_SAFT_SELF_BILLING_INDICATOR = "0";

                        buffer.append("\n");
                        buffer.append("<CustomerID>").append(AGT_SAFT_CUSTOMER_ID).append("</CustomerID>");
                        buffer.append("\n");
                        buffer.append("<AccountID>").append(AGT_SAFT_CUSTOMER_ACCOUNT_ID).append("</AccountID>");
                        buffer.append("\n");
                        buffer.append("<CustomerTaxID>").append(AGT_SAFT_CUSTOMER_TAX_ID).append("</CustomerTaxID>");
                        buffer.append("\n");
                        buffer.append("<CompanyName>").append(AGT_SAFT_CUSTUMER_COMPANY_NAME).append("</CompanyName>");

                        buffer.append("\n");
                        buffer.append("<BillingAddress>");
                        {
                            buffer.append("\n");
                            buffer.append("<AddressDetail>").append(AGT_SAFT_CUSTUMER_ADDRESS_DETAIL).append("</AddressDetail>");
                            buffer.append("\n");
                            buffer.append("<City>").append(AGT_SAFT_CUSTUMER_CITY).append("</City>");
                            buffer.append("\n");
                            buffer.append("<PostalCode>").append(AGT_SAFT_CUSTUMER_POSTAL_CODE).append("</PostalCode>");
                            buffer.append("\n");
                            buffer.append("<Country>").append(AGT_SAFT_CUSTUMER_COUNTRY).append("</Country>");
                            buffer.append("\n");
                        }
                        buffer.append("</BillingAddress>");

                        buffer.append("\n");
                        buffer.append("<SelfBillingIndicator>").append(AGT_SAFT_SELF_BILLING_INDICATOR).append("</SelfBillingIndicator>");
                        buffer.append("\n");
                        buffer.append("</Customer>");
                    }
                    //FIM CICLO DOS CLIENTES

                }

                //PRODUTOS
                {

                    System.err.println("Tamanho Lista Produto: " + list_produto_venda.size());

                    //INICIO CICLO DOS PRODUTOS 
                    for (TbProduto produto : list_produto_venda) {

                        System.err.println("id produto: " + produto.getCodigo());
                        System.err.println("designacao: " + produto.getDesignacao());
                        buffer.append("<Product>");
                        buffer.append("\n");
                        AGT_SAFT_PRODUCT_TYPE = getStringValida("P");
                        buffer.append("<ProductType>").append(AGT_SAFT_PRODUCT_TYPE).append("</ProductType>");
                        AGT_SAFT_PRODUCT_CODE = String.valueOf(produto.getCodigo());
                        AGT_SAFT_PRODUCT_GROUP = getStringValida(produto.getCodTipoProduto().getDesignacao());
                        AGT_SAFT_PRODUCT_DESCRIPTION = getStringValida(produto.getDesignacao());
                        AGT_SAFT_PRODUCT_NUMBER_CODE = !produto.getCodBarra().equals("") ? produto.getCodBarra() : "999999999";

                        buffer.append("\n");
                        buffer.append("<ProductCode>").append(AGT_SAFT_PRODUCT_CODE).append("</ProductCode>");
                        buffer.append("\n");
                        buffer.append("<ProductGroup>").append(AGT_SAFT_PRODUCT_GROUP).append("</ProductGroup>");
                        buffer.append("\n");
                        buffer.append("<ProductDescription>").append(AGT_SAFT_PRODUCT_DESCRIPTION).append("</ProductDescription>");
                        buffer.append("\n");
                        buffer.append("<ProductNumberCode>").append(AGT_SAFT_PRODUCT_NUMBER_CODE).append("</ProductNumberCode>");
                        buffer.append("\n");
                        buffer.append("</Product>");
                        buffer.append("\n");
                    }
                    //FIM CICLO DOS PRODUTOS 

                }

                //TABELAS DE IMPOSTOS - EX: ISENTO DE IMPOSTOS E COM IVA
                buffer.append("<TaxTable>");
                {
                    AGT_SAFT_TAX_TYPE = "IVA";
                    AGT_SAFT_TAX_CODE = "NOR";
                    AGT_SAFT_TAX_COUNTRY_REGION = "AO";
                    AGT_SAFT_TAX_DESCRIPTION = getStringValida("IMPOSTO SOBRE VALOR ACRESCENTADO");
                    AGT_SAFT_TAX_PERCENTAGE = "14";
                    AGT_SAFT_TAX_AMOUNT = "14";

                    buffer.append("\n");
                    buffer.append("<TaxTableEntry>");
                    {
                        buffer.append("\n");
                        buffer.append("<TaxType>").append(AGT_SAFT_TAX_TYPE).append("</TaxType>");
                        buffer.append("\n");
                        buffer.append("<TaxCountryRegion>").append(AGT_SAFT_TAX_COUNTRY_REGION).append("</TaxCountryRegion>");
                        buffer.append("\n");
                        buffer.append("<TaxCode>").append(AGT_SAFT_TAX_CODE).append("</TaxCode>");
                        buffer.append("\n");
                        buffer.append("<Description>").append(AGT_SAFT_TAX_DESCRIPTION).append("</Description>");
                        buffer.append("\n");
                        buffer.append("<TaxPercentage>").append(AGT_SAFT_TAX_PERCENTAGE).append("</TaxPercentage>");
//                        buffer.append("\n");
//                        buffer.append("<TaxAmount>").append(AGT_SAFT_TAX_AMOUNT).append("</TaxAmount>");
//                        buffer.append("\n");
                    }
                    buffer.append("</TaxTableEntry>");
                    buffer.append("\n");
                }
                buffer.append("</TaxTable>");
                buffer.append("\n");
            }
            buffer.append("</MasterFiles>");
            buffer.append("\n");

            buffer.append("<SourceDocuments>");
            buffer.append("\n");
            {
                //#FT, FR 
                buffer.append("<SalesInvoices>");
                buffer.append("\n");
                {
                    AGT_SAFT_NUMBER_OF_ENTRIES = String.valueOf((!Objects.isNull(list_venda) ? list_venda.size() : 0) + (!Objects.isNull(list_notas) ? list_notas.size() : 0));
//                    AGT_SAFT_TOTAL_DEBIT = String.valueOf( getValorCasasDecimais( MetodosUtil.getTotalNotasCreditoSemIva( list_notas, DOC_NOTA_CREDITO_NC ), CASAS_DECIMAIS ) );

                    BigDecimal totalCreditGeral = new BigDecimal(0);
                    BigDecimal totalCreditFR = new BigDecimal(0);
                    BigDecimal totalCreditFT = new BigDecimal(0);

                    BigDecimal totalDebitoGeral = new BigDecimal(0);
                    BigDecimal totalGreralNC = new BigDecimal(0);
                    totalGreralNC = MetodosUtil.getTotalSemIva(list_venda, DOC_NOTA_CREDITO_NC);

                    totalDebitoGeral = totalGreralNC;

                    totalCreditFR = MetodosUtil.getTotalSemIva(list_venda, DOC_FACTURA_RECIBO_FR);
                    totalCreditFT = MetodosUtil.getTotalSemIva(list_venda, DOC_FACTURA_FT);

                    totalCreditGeral = totalCreditFR.add(totalCreditFT);

                    AGT_SAFT_TOTAL_DEBIT = String.valueOf(
                            totalDebitoGeral
                    );
                    AGT_SAFT_TOTAL_CREDIT = String.valueOf(totalCreditGeral);

                    buffer.append("<NumberOfEntries>").append(AGT_SAFT_NUMBER_OF_ENTRIES).append("</NumberOfEntries>");
                    buffer.append("\n");
                    buffer.append("<TotalDebit>").append(AGT_SAFT_TOTAL_DEBIT).append("</TotalDebit>");
                    buffer.append("\n");
                    buffer.append("<TotalCredit>").append(AGT_SAFT_TOTAL_CREDIT).append("</TotalCredit>");
                    buffer.append("\n");
                    //INICIO DO CICLO DAS VENDAS

                    if (Objects.nonNull(list_venda)) {
                        for (TbVenda venda : list_venda) {

                            AGT_SAFT_INVOICE_NO = venda.getCodFact();
                            AGT_SAFT_INVOICE_STATUS = "N";
                            AGT_SAFT_INVOICE_STATUS_DATE = formateDate(YYYY_MM_DD_T_HH_MM_SS, venda.getDataVenda());
                            AGT_SAFT_SOURCE_ID = getStringValidaNomeUSuario(venda.getCodigoUsuario().getNome());
                            AGT_SAFT_SOURCE_BILLING = "P";
                            AGT_SAFT_HASH = venda.getHashCod();
                            AGT_SAFT_HASH_CONTROL = "1.0";
                            AGT_SAFT_PERIOD = String.valueOf(venda.getDataVenda().getMonth() + 1);
                            AGT_SAFT_INVOICE_DATE = formateDate(YYYY_MM_DD, venda.getDataVenda());
                            AGT_SAFT_INVOICE_TYPE = venda.getFkDocumento().getAbreviacao();
                            AGT_SAFT_STATUS_SELF_BILLING_INDICATOR = "0";
                            AGT_SAFT_STATUS_CASH_VAT_SCHEME_INDICATOR = "0";
                            AGT_SAFT_STATUS_THIRD_PARTIES_BILLING_INDICATOR = "0";
                            AGT_SAFT_INVOICE_SOURCE_ID = getStringValidaNomeUSuario(venda.getCodigoUsuario().getNome());
                            AGT_SAFT_INVOICE_SYSTEM_ENTRY_DATE = formateDate(YYYY_MM_DD_T_HH_MM_SS, venda.getDataVenda());
                            AGT_SAFT_INVOICE_CUSTOMER_ID = String.valueOf(venda.getCodigoCliente().getCodigo());

                            buffer.append("<Invoice>");
                            {

                                System.out.println("INVOICE NO: " + AGT_SAFT_INVOICE_NO);
                                //FIM DAS VENDAS
                                buffer.append("\n");
                                buffer.append("<InvoiceNo>").append(AGT_SAFT_INVOICE_NO).append("</InvoiceNo>");
                                buffer.append("\n");
                                buffer.append("<DocumentStatus>");
                                {
                                    buffer.append("\n");
                                    buffer.append("<InvoiceStatus>").append(AGT_SAFT_INVOICE_STATUS).append("</InvoiceStatus>");
                                    buffer.append("\n");
                                    buffer.append("<InvoiceStatusDate>").append(AGT_SAFT_INVOICE_STATUS_DATE).append("</InvoiceStatusDate>");
                                    buffer.append("\n");
                                    buffer.append("<SourceID>").append(AGT_SAFT_SOURCE_ID).append("</SourceID>");
                                    buffer.append("\n");
                                    buffer.append("<SourceBilling>").append(AGT_SAFT_SOURCE_BILLING).append("</SourceBilling>");
                                    buffer.append("\n");

                                }
                                buffer.append("</DocumentStatus>");
                                buffer.append("\n");
                                buffer.append("<Hash>").append(AGT_SAFT_HASH).append("</Hash>");
                                buffer.append("\n");
                                buffer.append("<HashControl>").append(AGT_SAFT_HASH_CONTROL).append("</HashControl>");
                                buffer.append("\n");
                                buffer.append("<Period>").append(AGT_SAFT_PERIOD).append("</Period>");
                                buffer.append("\n");
                                buffer.append("<InvoiceDate>").append(AGT_SAFT_INVOICE_DATE).append("</InvoiceDate>");
                                buffer.append("\n");
                                buffer.append("<InvoiceType>").append(AGT_SAFT_INVOICE_TYPE).append("</InvoiceType>");
                                buffer.append("\n");

                                buffer.append("<SpecialRegimes>");
                                {
                                    buffer.append("\n");
                                    buffer.append("<SelfBillingIndicator>").append(AGT_SAFT_STATUS_SELF_BILLING_INDICATOR).append("</SelfBillingIndicator>");
                                    buffer.append("\n");
                                    buffer.append("<CashVATSchemeIndicator>").append(AGT_SAFT_STATUS_CASH_VAT_SCHEME_INDICATOR).append("</CashVATSchemeIndicator>");
                                    buffer.append("\n");
                                    buffer.append("<ThirdPartiesBillingIndicator>").append(AGT_SAFT_STATUS_THIRD_PARTIES_BILLING_INDICATOR).append("</ThirdPartiesBillingIndicator>");
                                    buffer.append("\n");

                                }
                                buffer.append("</SpecialRegimes>");
                                buffer.append("\n");
                                buffer.append("<SourceID>").append(AGT_SAFT_INVOICE_SOURCE_ID).append("</SourceID>");
                                buffer.append("\n");
                                buffer.append("<SystemEntryDate>").append(AGT_SAFT_INVOICE_SYSTEM_ENTRY_DATE).append("</SystemEntryDate>");
                                buffer.append("\n");
                                buffer.append("<CustomerID>").append(AGT_SAFT_INVOICE_CUSTOMER_ID).append("</CustomerID>");
                                buffer.append("\n");

                                list_item_venda = venda.getTbItemVendaList();
                                line_number = 1;
                                //INICIO LINHA
                                for (TbItemVenda item_venda : list_item_venda) {

                                    System.out.println("Venda: " + venda.getCodigo());
                                    System.out.println("Produto: " + item_venda.getCodigoProduto());
                                    System.out.println("Preço: " + item_venda.getFkPreco());
                                    System.out.println("Quantidade: " + item_venda.getQuantidade());

                                    System.out.println("Factura: " + venda.getCodigo());
                                    System.out.println("Produto: " + item_venda.getCodigoProduto().getCodigo());
                                    System.out.println("Valor IVA: " + item_venda.getValorIva());

                                    AGT_SAFT_LINE_NUMBER = "" + line_number;
                                    AGT_SAFT_LINE_PRODUCT_CODE = String.valueOf(item_venda.getCodigoProduto().getCodigo());
                                    AGT_SAFT_LINE_QUANTITY = String.valueOf(getValorCasasDecimais(item_venda.getQuantidade(), CASAS_DECIMAIS));
                                    AGT_SAFT_LINE_UNIT_OF_MEASURE = "Un";
                                    AGT_SAFT_LINE_UNIT_PRICE = String.valueOf(getValorCasasDecimais(item_venda.getFkPreco().getPrecoVenda().doubleValue(), CASAS_DECIMAIS));
                                    AGT_SAFT_LINE_TAX_POINT_DATE = formateDate(YYYY_MM_DD, item_venda.getCodigoProduto().getDataEntrada());
                                    AGT_SAFT_LINE_PRODUCT_DESCRIPTION = getStringValida(item_venda.getCodigoProduto().getDesignacao());
                                    AGT_SAFT_LINE_DESCRIPTION = "N/A";
                                    AGT_SAFT_LINE_CREDIT_AMOUNT = String.valueOf(getValorCasasDecimais(item_venda.getFkPreco().getPrecoVenda().doubleValue() * item_venda.getQuantidade(), CASAS_DECIMAIS));
                                    AGT_SAFT_LINE_DEBIT_AMOUNT = String.valueOf(getValorCasasDecimais(item_venda.getFkPreco().getPrecoVenda().doubleValue() * item_venda.getQuantidade(), CASAS_DECIMAIS));
//                                AGT_SAFT_LINE_TAX_TYPE = String.valueOf( getTaxType( item_venda.getCodigoProduto().getCodigo() ) );

                                    Double valorIva = item_venda.getValorIva();

                                    if (valorIva == null) {
                                        valorIva = 0.0;
                                    }

                                    AGT_SAFT_LINE_TAX_TYPE = valorIva > 0 ? "IVA" : "NS";
                                    AGT_SAFT_LINE_TAX_COUNTRY_REGION = "AO";
                                    AGT_SAFT_LINE_TAX_CODE = valorIva > 0 ? "NOR" : "NS";
                                    AGT_SAFT_LINE_TAX_PERCENTAGE = String.valueOf(valorIva);

//                                    AGT_SAFT_LINE_TAX_TYPE = String.valueOf(item_venda.getValorIva().doubleValue() > 0 ? "IVA" : "NS");
//                                    AGT_SAFT_LINE_TAX_COUNTRY_REGION = "AO";
                                    ////                                AGT_SAFT_LINE_TAX_CODE = String.valueOf( getTaxCode( item_venda.getCodigoProduto().getCodigo() ) );
//                                    AGT_SAFT_LINE_TAX_CODE = String.valueOf(item_venda.getValorIva().doubleValue() > 0 ? "NOR" : "NS");
                                    
                                    
//                                AGT_SAFT_LINE_TAX_PERCENTAGE = String.valueOf( getTaxaPercantagem( item_venda.getCodigoProduto().getCodigo() ) );
//                                    AGT_SAFT_LINE_TAX_PERCENTAGE = String.valueOf(item_venda.getValorIva());
                                    //AGT_SAFT_LINE_SETTLEMENT_AMOUNT = String.valueOf(getValorCasasDecimais((item_venda.getDesconto() * item_venda.getQuantidade()), CASAS_DECIMAIS));
                                    AGT_SAFT_LINE_SETTLEMENT_AMOUNT = String.valueOf(getValorCasasDecimais(item_venda.getDesconto(), CASAS_DECIMAIS));
                                    AGT_SAFT_LINE_TAX_EXEMPTION_REASON = getStringValida(getMotivoIsensao(item_venda.getCodigoProduto().getCodigo()));
                                    AGT_SAFT_LINE_TAX_TAX_EXEMPTION_CODE = getCodigoRegime(item_venda.getCodigoProduto().getCodigo());

                                    if (item_venda.getCodigoVenda().getFkDocumento().getPkDocumento() == DVML.DOC_NOTA_CREDITO_NC) {
                                        AGT_LINE_REFERENCES_REFERENCE = item_venda.getCodigoVenda().getRefCodFact();
                                        AGT_LINE_REFERENCES_REASON = (item_venda.getCodigoVenda().getObs().length() < 50) ? item_venda.getCodigoVenda().getObs() : item_venda.getCodigoVenda().getObs().substring(0, 49); // so e permitido 50 caracteres
                                    }

                                    //AGT_SAFT_LINE_ORIGINATION_ON = item_venda.
                                    buffer.append("<Line>");
                                    {
                                        buffer.append("\n");
                                        buffer.append("<LineNumber>").append(AGT_SAFT_LINE_NUMBER).append("</LineNumber>");
                                        buffer.append("\n");

                                        buffer.append("<ProductCode>").append(AGT_SAFT_LINE_PRODUCT_CODE).append("</ProductCode>");
                                        buffer.append("\n");
                                        buffer.append("<ProductDescription>").append(AGT_SAFT_LINE_PRODUCT_DESCRIPTION).append("</ProductDescription>");
                                        buffer.append("\n");
                                        buffer.append("<Quantity>").append(AGT_SAFT_LINE_QUANTITY).append("</Quantity>");
                                        buffer.append("\n");
                                        buffer.append("<UnitOfMeasure>").append(AGT_SAFT_LINE_UNIT_OF_MEASURE).append("</UnitOfMeasure>");
                                        buffer.append("\n");
                                        buffer.append("<UnitPrice>").append(AGT_SAFT_LINE_UNIT_PRICE).append("</UnitPrice>");
                                        buffer.append("\n");
                                        buffer.append("<TaxPointDate>").append(AGT_SAFT_LINE_TAX_POINT_DATE).append("</TaxPointDate>");
                                        buffer.append("\n");

                                        if (item_venda.getCodigoVenda().getFkDocumento().getPkDocumento() == DVML.DOC_NOTA_CREDITO_NC) {
                                            //4.1.4.19.10
                                            buffer.append("<References>");
                                            {
                                                buffer.append("<Reference>").append(AGT_LINE_REFERENCES_REFERENCE).append("</Reference>");
                                                buffer.append("\n");
                                                buffer.append("<Reason>").append(AGT_LINE_REFERENCES_REASON).append("</Reason>");
                                                buffer.append("\n");
                                            }
                                            buffer.append("</References>");
                                        }

                                        //buffer.append("<Description>").append(AGT_SAFT_LINE_DESCRIPTION).append("</Description>");
                                        buffer.append("<Description>").append(AGT_SAFT_LINE_PRODUCT_DESCRIPTION).append("</Description>");
                                        buffer.append("\n");

                                        if (item_venda.getCodigoVenda().getFkDocumento().getPkDocumento() == DVML.DOC_NOTA_CREDITO_NC) {
                                            buffer.append("<DebitAmount>").append(AGT_SAFT_LINE_DEBIT_AMOUNT).append("</DebitAmount>");
                                            buffer.append("\n");
                                        } else {
                                            buffer.append("<CreditAmount>").append(AGT_SAFT_LINE_CREDIT_AMOUNT).append("</CreditAmount>");
                                            buffer.append("\n");
                                        }

//                                    buffer.append( "<CreditAmount>" ).append( AGT_SAFT_LINE_CREDIT_AMOUNT ).append( "</CreditAmount>" );
//                                    buffer.append( "\n" );
                                        buffer.append("<Tax>");
                                        {
                                            buffer.append("\n");
                                            buffer.append("<TaxType>").append(AGT_SAFT_LINE_TAX_TYPE).append("</TaxType>");
                                            buffer.append("\n");
                                            buffer.append("<TaxCountryRegion>").append(AGT_SAFT_LINE_TAX_COUNTRY_REGION).append("</TaxCountryRegion>");
                                            buffer.append("\n");
                                            buffer.append("<TaxCode>").append(AGT_SAFT_LINE_TAX_CODE).append("</TaxCode>");
                                            buffer.append("\n");
                                            buffer.append("<TaxPercentage>").append(AGT_SAFT_LINE_TAX_PERCENTAGE).append("</TaxPercentage>");
                                            buffer.append("\n");
                                        }
                                        buffer.append("</Tax>");
                                        buffer.append("\n");
                                        if (!AGT_SAFT_LINE_TAX_EXEMPTION_REASON.isEmpty()) {
                                            buffer.append("<TaxExemptionReason>").append(AGT_SAFT_LINE_TAX_EXEMPTION_REASON).append("</TaxExemptionReason>");
                                            buffer.append("\n");
                                            buffer.append("<TaxExemptionCode>").append(AGT_SAFT_LINE_TAX_TAX_EXEMPTION_CODE).append("</TaxExemptionCode>");
                                            buffer.append("\n");
                                        }
                                        buffer.append("<SettlementAmount>").append(AGT_SAFT_LINE_SETTLEMENT_AMOUNT).append("</SettlementAmount>");
                                        buffer.append("\n");

                                    }
                                    buffer.append("</Line>");
                                    line_number++;

                                }
                                //FIM LINHA
                                buffer.append("\n");
                                BigDecimal total_iva_sem_desconto = MetodosUtil.getTotalVendaIVASemIncluirDesconto(venda.getTbItemVendaList());

                                BigDecimal net_total = MetodosUtil.getNetTotal(venda.getTbItemVendaList());
//                            double gross_total = ( net_total + total_iva_sem_desconto );
                                BigDecimal gross_total = MetodosUtil.getGrossTotal(venda.getTbItemVendaList());
                                //AGT_SAFT_LINE_TAX_PAYABLE = String.valueOf( getValorCasasDecimais( venda.getTotalIva(), CASAS_DECIMAIS ) );
                                System.out.println("DOC: " + venda.getCodFact() + " - AGT_SAFT_LINE_TAX_PAYABLE = " + total_iva_sem_desconto);
//                            AGT_SAFT_LINE_TAX_PAYABLE = String.valueOf( getValorCasasDecimais( total_iva_sem_desconto, CASAS_DECIMAIS ) );
                                AGT_SAFT_LINE_TAX_PAYABLE = String.valueOf(total_iva_sem_desconto);

//                            AGT_SAFT_LINE_NET_TOTAL = String.valueOf( getValorCasasDecimais( venda.getTotalGeral(), CASAS_DECIMAIS ) );
                                AGT_SAFT_LINE_NET_TOTAL = String.valueOf(net_total);
                                //AGT_SAFT_LINE_GROSS_TOTAL = String.valueOf( getValorCasasDecimais( venda.getTotalGeral() + venda.getTotalIva(), CASAS_DECIMAIS ) );
//                            AGT_SAFT_LINE_GROSS_TOTAL = String.valueOf( getValorCasasDecimais( venda.getTotalGeral() + total_iva_sem_desconto, CASAS_DECIMAIS ) );
                                AGT_SAFT_LINE_GROSS_TOTAL = String.valueOf(gross_total);
                                AGT_SAFT_TOTAL_DESCONTO_FACTURA = String.valueOf(getValorCasasDecimais(venda.getDescontoTotal().doubleValue(), CASAS_DECIMAIS));
                                buffer.append("<DocumentTotals>");
                                {
                                    buffer.append("\n");
                                    buffer.append("<TaxPayable>").append(AGT_SAFT_LINE_TAX_PAYABLE).append("</TaxPayable>");
                                    buffer.append("\n");
                                    buffer.append("<NetTotal>").append(AGT_SAFT_LINE_NET_TOTAL).append("</NetTotal>");
                                    buffer.append("\n");
                                    buffer.append("<GrossTotal>").append(AGT_SAFT_LINE_GROSS_TOTAL).append("</GrossTotal>");
                                    buffer.append("\n");

                                    // NO CASO DE MOEDA ESTRANGEIRA
                                    if (!Objects.equals(venda.getFkCambio().getFkMoeda().getPkMoeda(), DVML.MOEDA_NACIONAL)) {

                                        AGT_SAFT_MOEDA_ESTRANGEIRA = venda.getFkCambio().getFkMoeda().getAbreviacao();
                                        AGT_SAFT_MOEDA_CAMBIO = getValorCasasDecimais(venda.getFkCambio().getValor(), CASAS_DECIMAIS);

                                        buffer.append("<Currency>");
                                        {
                                            buffer.append("\n");
                                            buffer.append("<CurrencyCode>").append(AGT_SAFT_MOEDA_ESTRANGEIRA).append("</CurrencyCode>");
                                            buffer.append("\n");
                                            buffer.append("<CurrencyAmount>").append(AGT_SAFT_LINE_GROSS_TOTAL).append("</CurrencyAmount>");
                                            buffer.append("\n");
                                            buffer.append("<ExchangeRate>").append(AGT_SAFT_MOEDA_CAMBIO).append("</ExchangeRate>");
                                            buffer.append("\n");

                                        }
                                        buffer.append("</Currency>");

                                    }

                                    //desconto
                                    buffer.append("<Settlement>");
                                    {
                                        buffer.append("\n");
                                        buffer.append("<SettlementAmount>").append(AGT_SAFT_TOTAL_DESCONTO_FACTURA).append("</SettlementAmount>");
                                        buffer.append("\n");
                                    }
                                    buffer.append("</Settlement>");
                                    buffer.append("\n");

                                }
                                buffer.append("</DocumentTotals>");
                                buffer.append("\n");

                            }

                            buffer.append("</Invoice>");

                            buffer.append("\n");

                        }//FIM DO CICLO DAS VENDAS
                    }

                }
                buffer.append("</SalesInvoices>");
                buffer.append("\n");

                if (!Objects.isNull(list_proforma)) {

                    BigDecimal totalGeralCreditoPP = new BigDecimal(0);
                    BigDecimal totalGeralCreditoCM = new BigDecimal(0);
                    BigDecimal totalGeralCredito = new BigDecimal(0);
                    totalGeralCreditoPP = MetodosUtil.getTotalSemIva(list_proforma, DOC_FACTURA_PROFORMA_PP);
                    totalGeralCreditoCM = MetodosUtil.getTotalSemIva(list_proforma, DOC_FACTURA_CONSULTA_MESA);
                    totalGeralCredito = totalGeralCreditoPP.add(totalGeralCreditoCM);

                    //#pp ===========================================================================================================================================================
                    buffer.append("<WorkingDocuments>");
                    buffer.append("\n");
                    {
                        AGT_SAFT_NUMBER_OF_ENTRIES = String.valueOf(list_proforma.size());
                        AGT_SAFT_TOTAL_DEBIT = String.valueOf(MetodosUtil.getTotalNotasCreditoSemIva(list_notas, DOC_FACTURA_PROFORMA_PP));
                        AGT_SAFT_TOTAL_CREDIT = String.valueOf(totalGeralCredito);

                        buffer.append("\n");
                        buffer.append("<NumberOfEntries>").append(AGT_SAFT_NUMBER_OF_ENTRIES).append("</NumberOfEntries>");
                        buffer.append("\n");
                        buffer.append("<TotalDebit>").append(AGT_SAFT_TOTAL_DEBIT).append("</TotalDebit>");
                        buffer.append("\n");
                        buffer.append("<TotalCredit>").append(AGT_SAFT_TOTAL_CREDIT).append("</TotalCredit>");
                        buffer.append("\n");
                        //INICIO DO CICLO DAS PROFORMAS
                        for (TbVenda workDocument : list_proforma) {

                            AGT_SAFT_INVOICE_NO = workDocument.getCodFact();
                            AGT_SAFT_INVOICE_STATUS = "N";
                            AGT_SAFT_INVOICE_STATUS_DATE = formateDate(YYYY_MM_DD_T_HH_MM_SS, workDocument.getDataVenda());
                            AGT_SAFT_SOURCE_ID = getStringValidaNomeUSuario(workDocument.getCodigoUsuario().getNome() + " " + workDocument.getCodigoUsuario().getSobreNome());
                            AGT_SAFT_SOURCE_BILLING = "P";
                            AGT_SAFT_HASH = workDocument.getHashCod();

                            System.err.println("#AGT_SAFT_HASH: " + AGT_SAFT_HASH);

                            AGT_SAFT_HASH_CONTROL = "1.0";
                            AGT_SAFT_PERIOD = String.valueOf(workDocument.getDataVenda().getMonth() + 1);
                            AGT_SAFT_INVOICE_DATE = formateDate(YYYY_MM_DD, workDocument.getDataVenda());
                            AGT_SAFT_INVOICE_TYPE = workDocument.getFkDocumento().getAbreviacao();
                            AGT_SAFT_STATUS_SELF_BILLING_INDICATOR = "0";
                            AGT_SAFT_STATUS_CASH_VAT_SCHEME_INDICATOR = "0";
                            AGT_SAFT_STATUS_THIRD_PARTIES_BILLING_INDICATOR = "0";
                            AGT_SAFT_INVOICE_SOURCE_ID = getStringValidaNomeUSuario(workDocument.getCodigoUsuario().getNome() + " " + workDocument.getCodigoUsuario().getSobreNome());
                            AGT_SAFT_INVOICE_SYSTEM_ENTRY_DATE = formateDate(YYYY_MM_DD_T_HH_MM_SS, workDocument.getDataVenda());
                            AGT_SAFT_INVOICE_CUSTOMER_ID = String.valueOf(workDocument.getCodigoCliente().getCodigo());

                            buffer.append("<WorkDocument>");
                            {
                                //FIM DAS PROFORMAS
                                buffer.append("\n");
                                buffer.append("<DocumentNumber>").append(AGT_SAFT_INVOICE_NO).append("</DocumentNumber>");
                                buffer.append("\n");
                                buffer.append("<DocumentStatus>");
                                {
                                    buffer.append("\n");
                                    buffer.append("<WorkStatus>").append(AGT_SAFT_INVOICE_STATUS).append("</WorkStatus>");
                                    buffer.append("\n");
                                    buffer.append("<WorkStatusDate>").append(AGT_SAFT_INVOICE_STATUS_DATE).append("</WorkStatusDate>");
                                    buffer.append("\n");
                                    buffer.append("<SourceID>").append(AGT_SAFT_SOURCE_ID).append("</SourceID>");
                                    buffer.append("\n");
                                    buffer.append("<SourceBilling>").append(AGT_SAFT_SOURCE_BILLING).append("</SourceBilling>");
                                    buffer.append("\n");

                                }
                                buffer.append("\n");
                                buffer.append("</DocumentStatus>");
                                buffer.append("\n");
                                buffer.append("<Hash>").append(AGT_SAFT_HASH).append("</Hash>");
                                buffer.append("\n");
                                buffer.append("<HashControl>").append(AGT_SAFT_HASH_CONTROL).append("</HashControl>");
                                buffer.append("\n");
                                buffer.append("<Period>").append(AGT_SAFT_PERIOD).append("</Period>");
                                buffer.append("\n");
                                buffer.append("<WorkDate>").append(AGT_SAFT_INVOICE_DATE).append("</WorkDate>");
                                buffer.append("\n");
                                buffer.append("<WorkType>").append(AGT_SAFT_INVOICE_TYPE).append("</WorkType>");
                                buffer.append("\n");

                                buffer.append("\n");
//                            buffer.append ( "<SpecialRegimes>" );
//                            {
//                                buffer.append ( "\n" );
//                                buffer.append ( "<SelfBillingIndicator>" ).append ( AGT_SAFT_STATUS_SELF_BILLING_INDICATOR ).append ( "</SelfBillingIndicator>" );
//                                buffer.append ( "\n" );
//                                buffer.append ( "<CashVATSchemeIndicator>" ).append ( AGT_SAFT_STATUS_CASH_VAT_SCHEME_INDICATOR ).append ( "</CashVATSchemeIndicator>" );
//                                buffer.append ( "\n" );
//                                buffer.append ( "<ThirdPartiesBillingIndicator>" ).append ( AGT_SAFT_STATUS_THIRD_PARTIES_BILLING_INDICATOR ).append ( "</ThirdPartiesBillingIndicator>" );
//                                buffer.append ( "\n" );
//
//                            }
//                            buffer.append ( "\n" );
//                            buffer.append ( "</SpecialRegimes>" );
//                            buffer.append ( "\n" );
                                buffer.append("<SourceID>").append(AGT_SAFT_INVOICE_SOURCE_ID).append("</SourceID>");
                                buffer.append("\n");
                                buffer.append("<SystemEntryDate>").append(AGT_SAFT_INVOICE_SYSTEM_ENTRY_DATE).append("</SystemEntryDate>");
                                buffer.append("\n");
                                buffer.append("<CustomerID>").append(AGT_SAFT_INVOICE_CUSTOMER_ID).append("</CustomerID>");
                                buffer.append("\n");

                                list_item_proforma = workDocument.getTbItemVendaList();
                                line_number = 1;
                                //INICIO LINHA
                                for (TbItemVenda item_proforma : list_item_proforma) {

                                    AGT_SAFT_LINE_NUMBER = "" + line_number;
                                    AGT_SAFT_LINE_PRODUCT_CODE = String.valueOf(item_proforma.getCodigoProduto().getCodigo());
                                    AGT_SAFT_LINE_QUANTITY = String.valueOf(item_proforma.getQuantidade());
                                    AGT_SAFT_LINE_UNIT_OF_MEASURE = "Un";
                                    AGT_SAFT_LINE_UNIT_PRICE = String.valueOf(getValorCasasDecimais(item_proforma.getFkPreco().getPrecoVenda().doubleValue(), CASAS_DECIMAIS));
                                    AGT_SAFT_LINE_TAX_POINT_DATE = formateDate(YYYY_MM_DD, item_proforma.getCodigoProduto().getDataEntrada());
                                    AGT_SAFT_LINE_PRODUCT_DESCRIPTION = getStringValida(item_proforma.getCodigoProduto().getDesignacao());
                                    AGT_SAFT_LINE_DESCRIPTION = "N/A";
                                    AGT_SAFT_LINE_CREDIT_AMOUNT = String.valueOf(getValorCasasDecimais(item_proforma.getFkPreco().getPrecoVenda().doubleValue() * item_proforma.getQuantidade(), CASAS_DECIMAIS));
                                    AGT_SAFT_LINE_TAX_TYPE = String.valueOf(getTaxType(item_proforma.getCodigoProduto().getCodigo()));
                                    AGT_SAFT_LINE_TAX_COUNTRY_REGION = "AO";
                                    AGT_SAFT_LINE_TAX_CODE = String.valueOf(getTaxCode(item_proforma.getCodigoProduto().getCodigo()));
                                    AGT_SAFT_LINE_TAX_PERCENTAGE = String.valueOf(getTaxaPercantagem(item_proforma.getCodigoProduto().getCodigo()));
                                    System.err.println("DESCONTO PROFORMA: " + item_proforma.getDesconto());
                                    AGT_SAFT_LINE_SETTLEMENT_AMOUNT = String.valueOf(getValorCasasDecimais((item_proforma.getDesconto() * item_proforma.getQuantidade()), CASAS_DECIMAIS));
                                    AGT_SAFT_LINE_TAX_EXEMPTION_REASON = getStringValida(getMotivoIsensao(item_proforma.getCodigoProduto().getCodigo()));
                                    AGT_SAFT_LINE_TAX_TAX_EXEMPTION_CODE = getCodigoRegime(item_proforma.getCodigoProduto().getCodigo());

                                    buffer.append("<Line>");
                                    {
                                        buffer.append("\n");
                                        buffer.append("<LineNumber>").append(AGT_SAFT_LINE_NUMBER).append("</LineNumber>");
                                        buffer.append("\n");
                                        buffer.append("<ProductCode>").append(AGT_SAFT_LINE_PRODUCT_CODE).append("</ProductCode>");
                                        buffer.append("\n");
                                        buffer.append("<ProductDescription>").append(AGT_SAFT_LINE_PRODUCT_DESCRIPTION).append("</ProductDescription>");
                                        buffer.append("\n");
                                        buffer.append("<Quantity>").append(AGT_SAFT_LINE_QUANTITY).append("</Quantity>");
                                        buffer.append("\n");
                                        buffer.append("<UnitOfMeasure>").append(AGT_SAFT_LINE_UNIT_OF_MEASURE).append("</UnitOfMeasure>");
                                        buffer.append("\n");
                                        buffer.append("<UnitPrice>").append(AGT_SAFT_LINE_UNIT_PRICE).append("</UnitPrice>");
                                        buffer.append("\n");
                                        buffer.append("<TaxPointDate>").append(AGT_SAFT_LINE_TAX_POINT_DATE).append("</TaxPointDate>");
                                        buffer.append("\n");
                                        //buffer.append("<Description>").append(AGT_SAFT_LINE_DESCRIPTION).append("</Description>");
                                        buffer.append("<Description>").append(AGT_SAFT_LINE_PRODUCT_DESCRIPTION).append("</Description>");
                                        buffer.append("\n");
                                        buffer.append("<CreditAmount>").append(AGT_SAFT_LINE_CREDIT_AMOUNT).append("</CreditAmount>");
                                        buffer.append("\n");

                                        buffer.append("<Tax>");
                                        {
                                            buffer.append("\n");
                                            buffer.append("<TaxType>").append(AGT_SAFT_LINE_TAX_TYPE).append("</TaxType>");
                                            buffer.append("\n");
                                            buffer.append("<TaxCountryRegion>").append(AGT_SAFT_LINE_TAX_COUNTRY_REGION).append("</TaxCountryRegion>");
                                            buffer.append("\n");
                                            buffer.append("<TaxCode>").append(AGT_SAFT_LINE_TAX_CODE).append("</TaxCode>");
                                            buffer.append("\n");
                                            buffer.append("<TaxPercentage>").append(AGT_SAFT_LINE_TAX_PERCENTAGE).append("</TaxPercentage>");
                                            buffer.append("\n");
                                        }
                                        buffer.append("</Tax>");
                                        buffer.append("\n");
                                        if (!AGT_SAFT_LINE_TAX_EXEMPTION_REASON.isEmpty()) {
                                            buffer.append("<TaxExemptionReason>").append(AGT_SAFT_LINE_TAX_EXEMPTION_REASON).append("</TaxExemptionReason>");
                                            buffer.append("\n");
                                            buffer.append("<TaxExemptionCode>").append(AGT_SAFT_LINE_TAX_TAX_EXEMPTION_CODE).append("</TaxExemptionCode>");
                                            buffer.append("\n");
                                        }
                                        buffer.append("<SettlementAmount>").append(AGT_SAFT_LINE_SETTLEMENT_AMOUNT).append("</SettlementAmount>");
                                        buffer.append("\n");

                                    }
                                    buffer.append("</Line>");
                                    line_number++;

                                }
                                //FIM LINHA
                                buffer.append("\n");

                                BigDecimal net_total = MetodosUtil.getNetTotal(workDocument.getTbItemVendaList());
                                BigDecimal gross_total = MetodosUtil.getGrossTotal(workDocument.getTbItemVendaList());
//                                AGT_SAFT_LINE_TAX_PAYABLE = String.valueOf( getValorCasasDecimais( proforma.getTotalIva(), CASAS_DECIMAIS ) );
//                                AGT_SAFT_LINE_NET_TOTAL = String.valueOf( getValorCasasDecimais( ( proforma.getTotalGeral() ), CASAS_DECIMAIS ) );
                                ////                                AGT_SAFT_LINE_NET_TOTAL = String.valueOf(getValorCasasDecimais((proforma.getTotalGeral() - proforma.getTotalIva()), CASAS_DECIMAIS));
//                                AGT_SAFT_LINE_GROSS_TOTAL = String.valueOf( getValorCasasDecimais( proforma.getTotalGeral() + proforma.getTotalIva(), CASAS_DECIMAIS ) );;
                                BigDecimal total_iva_sem_desconto = MetodosUtil.getTotalVendaIVASemIncluirDesconto(workDocument.getTbItemVendaList());
                                //AGT_SAFT_LINE_TAX_PAYABLE = String.valueOf( getValorCasasDecimais( venda.getTotalIva(), CASAS_DECIMAIS ) );
                                AGT_SAFT_LINE_TAX_PAYABLE = String.valueOf(total_iva_sem_desconto);
                                AGT_SAFT_LINE_NET_TOTAL = String.valueOf(net_total);
                                //AGT_SAFT_LINE_GROSS_TOTAL = String.valueOf( getValorCasasDecimais( venda.getTotalGeral() + venda.getTotalIva(), CASAS_DECIMAIS ) );
                                AGT_SAFT_LINE_GROSS_TOTAL = String.valueOf(gross_total);
                                AGT_SAFT_TOTAL_DESCONTO_FACTURA = String.valueOf(getValorCasasDecimais(workDocument.getDescontoTotal().doubleValue(), CASAS_DECIMAIS));

                                buffer.append("<DocumentTotals>");
                                {
                                    buffer.append("\n");
                                    buffer.append("<TaxPayable>").append(AGT_SAFT_LINE_TAX_PAYABLE).append("</TaxPayable>");
                                    buffer.append("\n");
                                    buffer.append("<NetTotal>").append(AGT_SAFT_LINE_NET_TOTAL).append("</NetTotal>");
                                    buffer.append("\n");
                                    buffer.append("<GrossTotal>").append(AGT_SAFT_LINE_GROSS_TOTAL).append("</GrossTotal>");
                                    buffer.append("\n");
                                }
                                buffer.append("</DocumentTotals>");
                                buffer.append("\n");
                            }
                            buffer.append("</WorkDocument>");
                            buffer.append("\n");

                            buffer.append("\n");

                        }//FIM DO CICLO DAS PROFORMAS

                    }
                    buffer.append("</WorkingDocuments>");
                    buffer.append("\n");
                }

                if (!Objects.isNull(list_recibo)) {
                    //#RE  RECIBO
                    buffer.append("<Payments>");
                    {

                        AGT_SAFT_NUMBER_OF_ENTRIES = String.valueOf(list_recibo.size());
                        AGT_SAFT_TOTAL_DEBIT = "0";
                        System.out.println("CONTROLLER: " + Objects.nonNull(amortizacaoDividasController));
                        AGT_SAFT_TOTAL_CREDIT = String.valueOf(MetodosUtil.getTotalSemIvaForPayment(list_recibo, DOC_RECIBO_RC, amortizacaoDividasController));

                        buffer.append("\n");
                        buffer.append("<NumberOfEntries>").append(AGT_SAFT_NUMBER_OF_ENTRIES).append("</NumberOfEntries>");
                        buffer.append("\n");
                        buffer.append("<TotalDebit>").append(AGT_SAFT_TOTAL_DEBIT).append("</TotalDebit>");
                        buffer.append("\n");
                        buffer.append("<TotalCredit>").append(AGT_SAFT_TOTAL_CREDIT).append("</TotalCredit>");
                        buffer.append("\n");

                        for (TbVenda recibo : list_recibo) {
//                            AGT_SAFT_PAYMENT_REF_NO = recibo.getCodFact();
                            AGT_SAFT_PAYMENT_REF_NO = recibo.getCodFact().replaceAll("RE", "RC");
                            AGT_SAFT_PERIOD = String.valueOf(recibo.getDataVenda().getMonth() + 1);
                            //o campo só é obrigatorio se aplicação for intergrada com um sistema de facturação.
                            AGT_SAFT_TRANSACTION_ID = "Desconhecido";
                            AGT_SAFT_TRANSACTION_DATE = formateDate(YYYY_MM_DD, recibo.getDataVenda());;
                            AGT_SAFT_PAYMENT_TYPE = "RC";
                            AGT_SAFT_DESCRIPTION = getStringValida("Sem descrição");
                            AGT_SAFT_SYSTEM_ID = String.valueOf(recibo.getCodigo());
                            AGT_PAYMENT_STATUS = "N";
                            AGT_PAYMENT_STATUS_DATE = formateDate(YYYY_MM_DD_T_HH_MM_SS, recibo.getDataVenda());
                            AGT_REASON = "";//NÃO OBRIGATORIO - OMITIDO NO SAFT POR ENQUANTO
                            String usuario = getStringValidaNomeUSuario(recibo.getCodigoUsuario().getNome() + " " + recibo.getCodigoUsuario().getSobreNome());;
                            AGT_PAYMENT_SOURCE_ID = getStringValidaNomeUSuario(usuario);
                            AGT_SOURCE_PAYMENT = "P";
                            AGT_SYSTEM_ENTRY_DATE = formateDate(YYYY_MM_DD_T_HH_MM_SS, recibo.getDataVenda());
                            AGT_CUSTOMER_ID = String.valueOf(recibo.getCodigoCliente().getCodigo());
                            linhas_amortizacao = amortizacaoDividasController.findAllByCodRef(recibo.getCodFact());

                            /*
                            double total_iva_sem_desconto = MetodosUtil.getTotalVendaIVASemIncluirDesconto( venda.getTbItemVendaList() );
                            //AGT_SAFT_LINE_TAX_PAYABLE = String.valueOf( getValorCasasDecimais( venda.getTotalIva(), CASAS_DECIMAIS ) );
                            AGT_SAFT_LINE_TAX_PAYABLE = String.valueOf( getValorCasasDecimais( total_iva_sem_desconto, CASAS_DECIMAIS ) );
                            AGT_SAFT_LINE_NET_TOTAL = String.valueOf( getValorCasasDecimais( venda.getTotalGeral(), CASAS_DECIMAIS ) );
                            //AGT_SAFT_LINE_GROSS_TOTAL = String.valueOf( getValorCasasDecimais( venda.getTotalGeral() + venda.getTotalIva(), CASAS_DECIMAIS ) );
                            AGT_SAFT_LINE_GROSS_TOTAL = String.valueOf( getValorCasasDecimais( venda.getTotalGeral() + total_iva_sem_desconto, CASAS_DECIMAIS ) );
                        
                             */
                            BigDecimal total_iva_sem_desconto = MetodosUtil.getTotalVendaIVASemIncluirDescontoForPayment(linhas_amortizacao);
//                            AGT_TAX_PAYABLE = String.valueOf( getValorCasasDecimais( total_iva_sem_desconto, CASAS_DECIMAIS ) );
                            AGT_TAX_PAYABLE = String.valueOf(total_iva_sem_desconto);
//          sfassa                  AGT_NET_TOTAL = String.valueOf( getValorCasasDecimais( recibo.getTotalGeral(), CASAS_DECIMAIS ) );;

                            BigDecimal net_total = MetodosUtil.getNetTotalForPayment(linhas_amortizacao);
                            BigDecimal gross_total = (net_total.add(total_iva_sem_desconto));

//                            AGT_NET_TOTAL = String.valueOf( getValorCasasDecimais( net_total, CASAS_DECIMAIS ) );
                            AGT_NET_TOTAL = String.valueOf(net_total);

                            AGT_GROSS_TOTAL = String.valueOf(gross_total);

                            AGT_SETTLEMENT_AMOUNT = String.valueOf(recibo.getDescontoTotal());
                            AGT_SAFT_CURRENCY_CODE = "AOA";
                            AGT_CREDIT_AMOUNT = AGT_GROSS_TOTAL;
                            //linha Rate
                            AGT_EXCHANGE_RATE = "7";
                            //OS SEGINTES CAMPOS NÃO ESTÃO EM USO DE MOMENTO
                            AGT_WITH_HOLDING_TAX_TYPE = "";//NÃO OBRIGATORIO - OMITIDO NO SAFT POR ENQUANTO
                            AGT_WITH_HOLDING_TAX_DESCIPTION = "";//NÃO OBRIGATORIO - OMITIDO NO SAFT POR ENQUANTO
                            AGT_WITH_HOLDING_TAX_AMOUNT = "";//NÃO OBRIGATORIO - OMITIDO NO SAFT POR ENQUANTO
                            //------------------------------------------------

                            buffer.append("<Payment>");
                            {
                                buffer.append("\n");
                                buffer.append("<PaymentRefNo>").append(AGT_SAFT_PAYMENT_REF_NO).append("</PaymentRefNo>");
                                buffer.append("\n");
                                buffer.append("<Period>").append(AGT_SAFT_PERIOD).append("</Period>");
//                            buffer.append( "\n" );
//                            buffer.append( "<TransactionID>" ).append( AGT_SAFT_TRANSACTION_ID ).append( "</TransactionID>" );
                                buffer.append("\n");
                                buffer.append("<TransactionDate>").append(AGT_SAFT_TRANSACTION_DATE).append("</TransactionDate>");
                                buffer.append("\n");
                                buffer.append("<PaymentType>").append(AGT_SAFT_PAYMENT_TYPE).append("</PaymentType>");
                                buffer.append("\n");
                                buffer.append("<Description>").append(AGT_SAFT_DESCRIPTION).append("</Description>");
                                buffer.append("\n");
                                buffer.append("<SystemID>").append(AGT_SAFT_SYSTEM_ID).append("</SystemID>");
                                buffer.append("\n");
                                buffer.append("<DocumentStatus>");
                                {
                                    buffer.append("\n");
                                    buffer.append("<PaymentStatus>").append(AGT_PAYMENT_STATUS).append("</PaymentStatus>");
                                    buffer.append("\n");
                                    buffer.append("<PaymentStatusDate>").append(AGT_PAYMENT_STATUS_DATE).append("</PaymentStatusDate>");
//                                buffer.append( "\n" );
//                                buffer.append( "<Reason>" ).append( AGT_REASON ).append( "</Reason>" );
                                    buffer.append("\n");
                                    buffer.append("<SourceID>").append(AGT_PAYMENT_SOURCE_ID).append("</SourceID>");
                                    buffer.append("\n");
                                    buffer.append("<SourcePayment>").append(AGT_SOURCE_PAYMENT).append("</SourcePayment>");
                                    buffer.append("\n");

                                }
                                buffer.append("</DocumentStatus>");
                                buffer.append("\n");
                                buffer.append("<SourceID>").append(AGT_PAYMENT_SOURCE_ID).append("</SourceID>");
                                buffer.append("\n");
                                buffer.append("<SystemEntryDate>").append(AGT_SYSTEM_ENTRY_DATE).append("</SystemEntryDate>");
                                buffer.append("\n");
                                buffer.append("<CustomerID>").append(AGT_CUSTOMER_ID).append("</CustomerID>");
//                                linhas_amortizacao = recibo.getAmortizacaoDividaList();
                                line_number = 0;
                                for (AmortizacaoDivida linha : linhas_amortizacao) {

                                    ++line_number;
                                    AGT_LINE_NUMBER = "" + line_number;
                                    AGT_LINE_SOURCE_DOCUMENT_ID_ORIGINATING_ON = linha.getRefCodFact().replaceAll("RE", "RC");
                                    AGT_LINE_SOURCE_DOCUMENT_INVOICE_DATE = formateDate(YYYY_MM_DD, recibo.getDataVenda());
                                    AGT_LINE_SOURCE_DOCUMENT_DESCRIPTION = "";//NÃO OBRIGATORIO - OMITIDO NO SAFT POR ENQUANTO
                                    AGT_LINE_SATTLEMENT_AMOUNT = String.valueOf(linha.getDesconto());
                                    AGT_LINE_DEBIT_AMOUNT = "0.0";
                                    double pu = linha.getNetTotal().doubleValue();
                                    AGT_LINE_CREDIT_AMOUNT = String.valueOf(getValorCasasDecimais(pu, CASAS_DECIMAIS));
                                    AGT_LINE_TAX_TYPE = "IVA";
                                    AGT_LINE_TAX_COUNTRY_REGION = "AO";
                                    AGT_LINE_TAX_CODE = "NOR";
                                    AGT_LINE_TAX_PERCENTAGE = String.valueOf(linha.getTax().doubleValue());
                                    AGT_LINE_TAX_AMOUNT = "";//NÃO OBRIGATORIO - OMITIDO NO SAFT POR ENQUANTO
                                    AGT_LINE_TAX_EXCEPTION_REASON = "";
                                    AGT_LINE_TAX_EXCEPTION_CODE = "";

                                    buffer.append("<Line>");
                                    {
                                        buffer.append("<LineNumber>").append(AGT_LINE_NUMBER).append("</LineNumber>");
                                        buffer.append("<SourceDocumentID>");
                                        {
                                            buffer.append("<OriginatingON>").append(AGT_LINE_SOURCE_DOCUMENT_ID_ORIGINATING_ON).append("</OriginatingON>");
                                            buffer.append("<InvoiceDate>").append(AGT_LINE_SOURCE_DOCUMENT_INVOICE_DATE).append("</InvoiceDate>");
//                                        buffer.append( "<Description>" ).append( AGT_LINE_SOURCE_DOCUMENT_DESCRIPTION ).append( "</Description>" );
                                        }
                                        buffer.append("</SourceDocumentID>");
                                        buffer.append("<SettlementAmount>").append(AGT_LINE_SATTLEMENT_AMOUNT).append("</SettlementAmount>");
                                        // buffer.append( "<DebitAmount>" ).append( AGT_LINE_DEBIT_AMOUNT ).append( "</DebitAmount>" );
                                        buffer.append("<CreditAmount>").append(AGT_LINE_CREDIT_AMOUNT).append("</CreditAmount>");

                                        buffer.append("<Tax>");
                                        {
                                            buffer.append("<TaxType>").append(AGT_LINE_TAX_TYPE).append("</TaxType>");
                                            buffer.append("<TaxCountryRegion>").append(AGT_LINE_TAX_COUNTRY_REGION).append("</TaxCountryRegion>");
                                            buffer.append("<TaxCode>").append(AGT_LINE_TAX_CODE).append("</TaxCode>");
                                            buffer.append("<TaxPercentage>").append(AGT_LINE_TAX_PERCENTAGE).append("</TaxPercentage>");
                                            //buffer.append( "<TaxAmount>" ).append( AGT_LINE_TAX_AMOUNT ).append( "</TaxAmount>" );
                                        }
                                        buffer.append("</Tax>");
                                        buffer.append("\n");
                                        if (linha.getTax().doubleValue() == 0) {
                                            buffer.append("<TaxExemptionReason>").append(AGT_LINE_TAX_EXCEPTION_REASON).append("</TaxExemptionReason>");
                                            buffer.append("<TaxExemptionCode>").append(AGT_LINE_TAX_EXCEPTION_CODE).append("</TaxExemptionCode>");
                                        }
                                        buffer.append("\n");
                                    }
                                    buffer.append("</Line>");
                                }

                                buffer.append("\n");
                                buffer.append("<DocumentTotals>");
                                {
                                    buffer.append("<TaxPayable>").append(AGT_TAX_PAYABLE).append("</TaxPayable>");
                                    buffer.append("\n");
                                    buffer.append("<NetTotal>").append(AGT_NET_TOTAL).append("</NetTotal>");
                                    buffer.append("\n");
                                    buffer.append("<GrossTotal>").append(AGT_GROSS_TOTAL).append("</GrossTotal>");
                                    buffer.append("\n");
                                    buffer.append("<Settlement>");
                                    {
                                        buffer.append("\n");
                                        buffer.append("<SettlementAmount>").append(AGT_SETTLEMENT_AMOUNT).append("</SettlementAmount>");
                                        buffer.append("\n");
                                    }
                                    buffer.append("</Settlement>");
                                    buffer.append("\n");
                                    buffer.append("<Currency>");
                                    {
                                        buffer.append("\n");
                                        buffer.append("<CurrencyCode>").append(AGT_SAFT_CURRENCY_CODE).append("</CurrencyCode>");
                                        buffer.append("\n");
                                        buffer.append("<CurrencyAmount>").append(AGT_CREDIT_AMOUNT).append("</CurrencyAmount>");
                                        buffer.append("\n");
                                        buffer.append("<ExchangeRate>").append(AGT_EXCHANGE_RATE).append("</ExchangeRate>");
                                    }
                                    buffer.append("</Currency>");
                                    buffer.append("\n");

                                }
                                buffer.append("</DocumentTotals>");
                            }
                            buffer.append("</Payment>");
                        }

                    }
                    buffer.append("</Payments>");
                    buffer.append("\n");

                }

            }

            buffer.append("</SourceDocuments>");
            buffer.append("\n");
        }
        buffer.append("</AuditFile>");
        escreverNoDocumento(buffer.toString(), ficheiroSAFT);

        try {
            Desktop.getDesktop().open(new File(CAMINHO_SAFT));
        } catch (IOException e) {
        }
        return ficheiroSAFT;
    }

    private List<NotasItem> getConvertVendasToNotas(TbVenda documentoOrigem) {
        System.err.println("Venda: " + documentoOrigem);
        List<NotasItem> lista_nota = new ArrayList<>();
        List<TbItemVenda> lista_item = documentoOrigem.getTbItemVendaList();
        NotasItem notasItem;
        for (TbItemVenda linha : lista_item) {
            notasItem = new NotasItem();

            notasItem.setFkProduto(linha.getCodigoProduto());
            notasItem.setFkNota(null);
            notasItem.setQuantidade((double) linha.getQuantidade());
            notasItem.setDesconto(linha.getDesconto());
            notasItem.setValorIva(linha.getValorIva());
            notasItem.setMotivoIsensao(linha.getMotivoIsensao());
            notasItem.setTotal(linha.getTotal());
            notasItem.setFkPreco(linha.getFkPreco());

            lista_nota.add(notasItem);

        }

        return lista_nota;

    }

    /**
     * Problema que impede o SAF-T do mês (null se estiver tudo bem): mês sem
     * documentos, ou documentos sem linhas (a AGT recusa-os).
     */
    private static String validarPeriodo(Date data_inicio, Date data_fim) {
        if (vendaDao.getAllVendaForUpdateHash(data_inicio, data_fim) == null) {
            return "Não existem documentos em " + MESES[cbMes.getSelectedIndex()] + " de " + spAno.getValue()
                    + ": não é possível gerar o SAF-T.";
        }
        List<String> semLinhas = vendaDao.getDocumentosSemLinhas(data_inicio, data_fim);
        if (!semLinhas.isEmpty()) {
            return "Os seguintes documentos não têm linhas e a AGT recusaria o ficheiro:\n\n"
                    + String.join("\n", semLinhas)
                    + "\n\nCorrija-os (cada documento precisa de pelo menos uma linha) e gere de novo.";
        }
        return null;

    }

    private List<TbProduto> lista_produto_filtrado(List<TbProduto> list_produto_vendas, List<TbProduto> list_produto_notas) {

        List<TbProduto> list_produto_local = list_produto_vendas;
        boolean existe;

        for (TbProduto produto_nota : list_produto_notas) {
            System.out.println("NOTA PRODUTO: " + produto_nota.getDesignacao());
            existe = false;
            for (TbProduto produto_venda : list_produto_vendas) {

                if (Objects.equals(produto_nota.getCodigo(), produto_venda.getCodigo())) {
                    System.out.println("EXISTE");
                    existe = true;
                    break;
                }

            }

            if (!existe) {
                list_produto_local.add(produto_nota);
            }

        }

        return list_produto_local;

    }

    private List<TbCliente> lista_cliente_filtrado(List<TbCliente> list_cliente_a, List<TbCliente> list_cliente_b) {

        List<TbCliente> list_cliente_local = list_cliente_a;
        boolean existe;

        for (TbCliente cliente_nota : list_cliente_b) {
            System.out.println("NOTA CLIENTE: " + cliente_nota.getNome());
            existe = false;
            for (TbCliente cliente_venda : list_cliente_a) {

                if (Objects.equals(cliente_nota.getCodigo(), cliente_venda.getCodigo())) {
                    System.out.println("EXISTE");
                    existe = true;
                    break;
                }

            }

            if (!existe) {
                list_cliente_local.add(cliente_nota);
            }

        }

        return list_cliente_local;

    }

    private static String getNifCliente(TbCliente cliente_local) {
        if (!Objects.isNull(cliente_local)) {
            try {
                return !cliente_local.getNif().equals("") ? cliente_local.getNif() : DVML.NUMBER_NIF_GENERICO;
            } catch (Exception e) {
                return DVML.NUMBER_NIF_GENERICO;
            }
        }
        return DVML.NUMBER_NIF_GENERICO;
    }

    private static String getStringValida(String valor) {
        Pattern pattern;
        try {
            String valor_valido = valor;
            valor_valido = valor_valido
                    .replaceAll("&", " e ")
                    .replaceAll("/", " ")
                    .replaceAll("-", " ")
                    .replaceAll("-", " ")
                    .replaceAll("ª", " ")
                    .replaceAll("º", " ");
            String nfdNormalizedString = Normalizer.normalize(valor_valido, Normalizer.Form.NFD);
            pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");

            return pattern.matcher(nfdNormalizedString).replaceAll("");
        } catch (Exception e) {
            return "";
        }
    }

    private static String getStringValidaNomeUSuario(String valor) {
        String valor_valido = valor;
        valor_valido = valor_valido
                .replaceAll("&", " e ")
                .replaceAll("/", " ")
                .replaceAll("-", " ")
                .replaceAll("-", " ")
                .replaceAll("ª", " ")
                .replaceAll("º", " ");
        String nfdNormalizedString = Normalizer.normalize(valor_valido, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");

        int tamnho = pattern.matcher(nfdNormalizedString).replaceAll("").length();

        if (tamnho <= 30) {
            return pattern.matcher(nfdNormalizedString).replaceAll("");
        } else {
            return pattern.matcher(nfdNormalizedString).replaceAll("").substring(0, 29);
        }

    }

    public void scrolltable() {
//        txtStatus.scrollRectToVisible( txtStatus.getCellRect( table.getRowCount() - 1, table.getColumnCount(), true ) );
    }

    /** Valida o mês em segundo plano; se estiver bem, actualiza os hashes e no fim gera o ficheiro (gerarFcheiroSAFT). */
    private void procedimentoGerarSaft() {
        btnSalvar.setEnabled(false);
        jProgressBar1.setValue(0);
        txtStatus.setText("A verificar os documentos de " + MESES[cbMes.getSelectedIndex()] + " de " + spAno.getValue() + "...");
        Date inicio = dataInicio();
        Date fim = dataFim();
        new Thread(() -> {
            try {
                String problema = validarPeriodo(inicio, fim);
                if (problema != null) {
                    estado(problema);
                    SwingUtilities.invokeLater(() -> {
                        btnSalvar.setEnabled(true);
                        util.ui.Mensagem.showMessageDialog(this, problema, "SAF-T", JOptionPane.WARNING_MESSAGE);
                    });
                    return;
                }
                estado("A actualizar os hashes dos documentos, aguarde...");
                actualizar_hash(); // segue numa thread própria e termina em gerarFcheiroSAFT()
            } catch (RuntimeException e) {
                e.printStackTrace();
                estado("Falha ao preparar o SAF-T: " + e);
                SwingUtilities.invokeLater(() -> btnSalvar.setEnabled(true));
            }
        }, "saft-validacao").start();
    }

}
