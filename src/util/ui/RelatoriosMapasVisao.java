package util.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Janela "Relatórios e Mapas": todos os relatórios do menu por secções, com
 * pesquisa e cartões compactos (organização do MenuRelatoriosVisao do hotel).
 *
 * <p>
 * Não tem relatórios próprios: lê os itens dos menus recebidos, e cada cartão
 * carrega no item original. As permissões e as opções escondidas são por isso
 * as mesmas da barra lateral. Um item novo no menu aparece aqui sozinho, em
 * "Outros" enquanto não tiver lugar em {@link #LUGARES}.
 */
public final class RelatoriosMapasVisao extends JFrame {

    public static final String TITULO = "Relatórios e Mapas";

    private static final String VENDAS = "Vendas";
    private static final String DETALHADAS = "Vendas Detalhadas e Quantidades";
    private static final String STOCK = "Stock e Armazém";
    private static final String COMPRAS = "Compras e Fornecedores";
    private static final String LISTAS = "Listas";
    private static final String DOCUMENTOS = "Documentos";
    private static final String MENSALIDADES = "Mensalidades";
    private static final String CAIXA = "Caixa e Envios";
    private static final String OUTROS = "Outros";

    /** Secções, pela ordem em que aparecem. */
    private static final Map<String, MenuWeb.Simbolo> SECCOES = new LinkedHashMap<>();
    /** Texto do item de menu → {secção, nome a mostrar}. */
    private static final Map<String, String[]> LUGARES = new HashMap<>();

    static {
        SECCOES.put(VENDAS, MenuWeb.Simbolo.GRAFICO);
        SECCOES.put(DETALHADAS, MenuWeb.Simbolo.PRANCHETA);
        SECCOES.put(STOCK, MenuWeb.Simbolo.CAIXA);
        SECCOES.put(COMPRAS, MenuWeb.Simbolo.CARRINHO);
        SECCOES.put(LISTAS, MenuWeb.Simbolo.PESSOAS);
        SECCOES.put(DOCUMENTOS, MenuWeb.Simbolo.RECIBO);
        SECCOES.put(MENSALIDADES, MenuWeb.Simbolo.CALENDARIO);
        SECCOES.put(CAIXA, MenuWeb.Simbolo.TALAO_FECHO);
        SECCOES.put(OUTROS, MenuWeb.Simbolo.GRAFICO);

        lugar("Relatorio de Vendas por Intervalo de Datas", VENDAS, "Vendas por Intervalo de Datas");
        lugar("Relatório Resumido de Vendas", VENDAS, "Resumo de Vendas");
        // o mesmo relatório, com o texto dos menus Oficina/Restaurante e Lavandaria
        lugar("Relatorio de Vendas Resumidas", VENDAS, "Resumo de Vendas");
        lugar("Relatorio Resumido Vendas", VENDAS, "Resumo de Vendas");
        lugar("Vendas por cliente (tabela e mapa)", VENDAS, "Vendas por Cliente (tabela e mapa)");
        lugar("Relatorio de Vendas por Cliente e Data", VENDAS, "Vendas por Cliente e Data");
        lugar("Relatorio de Vendas Por Usuario e Data", VENDAS, "Vendas por Utilizador e Data");
        lugar("Relatorio de Vendas por Formas de Pagamentos", VENDAS, "Vendas por Formas de Pagamento");
        lugar("Relatorio Diario de Todas Vendas em Tempo Real", VENDAS, "Vendas do Dia em Tempo Real");
        lugar("Relatorio Mensal", VENDAS, "Relatório Mensal");
        lugar("Relatorio Mensal de Clientes Vip", VENDAS, "Relatório Mensal de Clientes VIP");

        lugar("Vendas Detalhadas por Usuarios", DETALHADAS, "Vendas Detalhadas por Utilizador");
        lugar("Vendas Detalhadas por Clientes", DETALHADAS, "Vendas Detalhadas por Cliente");
        lugar("Relatorio de Quatidades de Produtos Vendidos", DETALHADAS, "Quantidades de Produtos Vendidos");
        lugar("Relatorio Detalhado de Quantidades Vendidos", DETALHADAS, "Quantidades Vendidas (detalhado)");

        lugar("Inventário", STOCK, "Inventário");
        lugar("Inventario", STOCK, "Inventário");
        lugar("Controlo Movimentos", STOCK, "Controlo de Movimentos");
        lugar("Mapa de Existencia", STOCK, "Mapa de Existência");
        lugar("Relatorio de Entradas", STOCK, "Relatório de Entradas");
        lugar("Relatorios Saidas de Produtos por Datas", STOCK, "Saídas de Produtos por Datas");
        lugar("Relatorio Transferencias Armazem", STOCK, "Transferências de Armazém");
        lugar("Relatorio de Acerto de Stock", STOCK, "Acertos de Stock");
        lugar("Relatorio Quebras", STOCK, "Relatório de Quebras");

        lugar("Relatorio de Compras por Fornecedores", COMPRAS, "Compras por Fornecedor");
        lugar("Relatorio de Quantidades de Produtos Comprados", COMPRAS, "Quantidades de Produtos Comprados");
        lugar("Compra Por Fazer", COMPRAS, "Compras por Fazer");
        lugar("Relatório por Fornecedor", COMPRAS, "Relatório por Fornecedor");

        lugar("Relatorio de Todos Produtos", LISTAS, "Lista de Produtos");
        lugar("Relatorio de Todos Servicos", LISTAS, "Lista de Serviços");
        lugar("Listagens de Todos os Produtos com Desconto", LISTAS, "Produtos com Desconto");
        lugar("Lista de Clientes", LISTAS, "Lista de Clientes");
        lugar("Listar Usuarios", LISTAS, "Lista de Utilizadores");
        lugar("Historico de Bonus da Empresa", LISTAS, "Histórico de Bónus da Empresa");

        lugar("Reimprimir Factura", DOCUMENTOS, "Reimprimir Factura");
        lugar("Reimprimir Nota Credito", DOCUMENTOS, "Reimprimir Nota de Crédito");
        lugar("Reimprimir Saidas de Produtos", DOCUMENTOS, "Reimprimir Saídas de Produtos");
        lugar("Relatorio de Notas de Creditos", DOCUMENTOS, "Relatório de Notas de Crédito");

        lugar("Controlo de devedores (mensalidades)", MENSALIDADES, "Controlo de Devedores");
        lugar("Relatório de multas (mensalidades)", MENSALIDADES, "Relatório de Multas");
        lugar("Relatório Mensalidades", MENSALIDADES, "Relatório de Mensalidades");

        lugar("Gestão de Fechos de Caixa", CAIXA, "Gestão de Fechos de Caixa");
        lugar("Relatórios por E-mail", CAIXA, "Relatórios por E-mail");
        lugar("Relatórios por WhatsApp", CAIXA, "Relatórios por WhatsApp");
    }

    private static void lugar(String textoMenu, String seccao, String rotulo) {
        LUGARES.put(textoMenu, new String[]{seccao, rotulo});
    }

    /** Secção no ecrã → os seus cartões (para a pesquisa). */
    private final Map<JPanel, Map<JButton, String>> seccoes = new LinkedHashMap<>();
    private final JTextField txtPesquisa = new JTextField();
    private final JLabel lbSemResultados = new JLabel("Nenhum relatório encontrado.");

    private RelatoriosMapasVisao(String nome, String perfil, JMenu... menus) {
        super(TITULO);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        Map<String, List<JMenuItem>> porSeccao = new LinkedHashMap<>();
        for (String s : SECCOES.keySet()) {
            porSeccao.put(s, new ArrayList<>());
        }
        for (JMenuItem item : itens(menus)) {
            String[] l = LUGARES.get(item.getText());
            porSeccao.get(l == null ? OUTROS : l[0]).add(item);
        }

        PaginaMenuWeb pagina = new PaginaMenuWeb("Relatórios e Mapas",
                "Escolha um relatório ou pesquise pelo nome ou pelas iniciais.", new JLabel(nome), perfil);
        pagina.semBusca(); // a pesquisa desta página é a dos relatórios
        pagina.grupo("Ir para");

        List<Component> blocos = new ArrayList<>();
        blocos.add(linhaPesquisa());
        blocos.add(lbSemResultados);
        for (Map.Entry<String, List<JMenuItem>> s : porSeccao.entrySet()) {
            if (!s.getValue().isEmpty()) {
                JPanel p = seccao(s.getKey(), SECCOES.get(s.getKey()), s.getValue());
                pagina.ancora(s.getKey(), p);
                blocos.add(p);
            }
        }
        pagina.conteudo(FormularioWeb.pilha(18, blocos.toArray(new Component[0])));

        JButton sair = new JButton("Sair");
        sair.addActionListener(e -> dispose());
        pagina.sair(sair, "Voltar ao menu principal");
        pagina.montar(this, "SysKitanda Comercial  ·  Relatórios e Mapas", 4);
    }

    public static void abrir(String nome, String perfil, JMenu... menus) {
        new RelatoriosMapasVisao(nome, perfil, menus).setVisible(true);
    }

    /** Há pelo menos um relatório que o utilizador possa abrir? */
    public static boolean temAcesso(JMenu... menus) {
        for (JMenuItem i : itens(menus)) {
            if (i.isEnabled()) {
                return true;
            }
        }
        return false;
    }

    /** Itens visíveis dos menus e submenus; os de um submenu escondido ficam de fora. */
    private static List<JMenuItem> itens(JMenu... menus) {
        List<JMenuItem> l = new ArrayList<>();
        for (JMenu m : menus) {
            for (Component c : m.getMenuComponents()) {
                if (!c.isVisible()) {
                    continue;
                }
                if (c instanceof JMenu) {
                    l.addAll(itens((JMenu) c));
                } else if (c instanceof JMenuItem) {
                    l.add((JMenuItem) c);
                }
            }
        }
        return l;
    }

    private JPanel linhaPesquisa() {
        FormularioWeb.campoTexto(txtPesquisa);
        txtPesquisa.setToolTipText("Escreva parte do nome ou as iniciais do relatório (ex.: vid = Vendas por Intervalo de Datas)");
        txtPesquisa.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filtrar();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filtrar();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
            }
        });
        JPanel campo = ComponentesWeb.campo("Pesquisar relatório", txtPesquisa);
        campo.setPreferredSize(new Dimension(380, 52));
        JPanel linha = ComponentesWeb.transparente(new BorderLayout());
        linha.add(campo, BorderLayout.WEST);

        lbSemResultados.setFont(EstiloUI.FONTE.deriveFont(14f));
        lbSemResultados.setForeground(MenuWeb.TEXTO_SUAVE);
        lbSemResultados.setVisible(false);
        return linha;
    }

    private JPanel seccao(String titulo, MenuWeb.Simbolo simbolo, List<JMenuItem> itens) {
        Map<JButton, String> cartoes = new LinkedHashMap<>();
        for (final JMenuItem item : itens) {
            String[] l = LUGARES.get(item.getText());
            String rotulo = l == null ? item.getText() : l[1];
            JButton b = new JButton(item.getText());
            b.setEnabled(item.isEnabled());
            b.addActionListener(e -> item.doClick());
            MenuWeb.cartaoCompacto(b, simbolo, rotulo, 250, 62);
            cartoes.put(b, rotulo);
        }
        JPanel s = FormularioWeb.pilha(8, MenuWeb.rotuloGrupo(titulo, MenuWeb.DOURADO.darker()),
                FormularioWeb.grelha(250, 4, cartoes.keySet().toArray(new Component[0])));
        seccoes.put(s, cartoes);
        return s;
    }

    private void filtrar() {
        String q = PaginaMenuWeb.normalizar(txtPesquisa.getText()).replaceAll("\\s+", " ").trim();
        boolean algum = false;
        for (Map.Entry<JPanel, Map<JButton, String>> s : seccoes.entrySet()) {
            boolean naSeccao = false;
            for (Map.Entry<JButton, String> c : s.getValue().entrySet()) {
                boolean sim = q.isEmpty() || PaginaMenuWeb.corresponde(c.getValue(), q);
                c.getKey().setVisible(sim);
                naSeccao |= sim;
            }
            s.getKey().setVisible(naSeccao);
            algum |= naSeccao;
        }
        lbSemResultados.setVisible(!algum);
    }
}
