package util.ui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.AbstractButton;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.RootPaneContainer;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;

/**
 * Janelas de relatório no padrão web do Kitanda (o mesmo de Clientes,
 * Permissões, Mesas...), responsivas, sem reescrever cada uma: no fim do
 * construtor basta
 * <pre>util.ui.RelatorioWeb.aplicar(this, "Vendas por intervalo de datas", "Escolha o período e imprima");</pre>
 * Os componentes originais (com os seus eventos) passam para:
 * cabeçalho · cartão «Filtros» (grelha que se reorganiza com a largura) ·
 * cartão «Opções» (pílulas) · tabela · barra de acções sempre visível.
 * Nada da lógica muda: só o sítio e o aspecto dos componentes.
 */
public final class RelatorioWeb {

    private RelatorioWeb() {
    }

    /** Um campo de filtro: o rótulo e o componente (às vezes com um botão pequeno ao lado). */
    private static final class Campo {

        final JComponent comp;
        String rotulo;
        JButton botao;

        Campo(JComponent comp) {
            this.comp = comp;
        }
    }

    public static <J extends Window & RootPaneContainer> void aplicar(J janela, String titulo, String subtitulo) {
        aplicar(janela, titulo, subtitulo, 980, 640);
    }

    public static <J extends Window & RootPaneContainer> void aplicar(J janela, String titulo, String subtitulo, int largura, int altura) {
        try {
            reorganizar(janela, titulo, subtitulo, largura, altura);
        } catch (RuntimeException e) {
            // nunca impedir a janela de abrir por causa do aspecto
            e.printStackTrace();
        }
    }

    private static <J extends Window & RootPaneContainer> void reorganizar(J janela, String titulo, String subtitulo, int largura, int altura) {
        if (janela.getRootPane().getClientProperty("relatorio.web") != null) {
            return; // já reorganizada (construtor que chama outro construtor)
        }
        janela.getRootPane().putClientProperty("relatorio.web", Boolean.TRUE);
        Container raiz = janela.getContentPane();
        janela.pack(); // posições do desenho original (para ligar rótulos aos campos)
        Map<Component, String> nomes = nomesDosCampos(janela);

        List<Component> todos = new ArrayList<>();
        recolher(raiz, todos);
        todos.removeIf(c -> !paisVisiveis(c, raiz)
                // visível mas com tamanho zero no desenho original: nunca se via
                || c.isVisible() && (c.getWidth() == 0 || c.getHeight() == 0) && !(c instanceof JLabel)
                // opções sem texto e desactivadas (só serviam de marcador)
                || c instanceof JToggleButton && limpar(((JToggleButton) c).getText()).isEmpty() && !c.isEnabled());

        List<JLabel> rotulos = new ArrayList<>();
        List<Campo> campos = new ArrayList<>();
        List<JToggleButton> opcoes = new ArrayList<>();
        List<AbstractButton> botoes = new ArrayList<>();
        List<JScrollPane> tabelas = new ArrayList<>();
        List<Campo> totais = new ArrayList<>();
        for (Component c : todos) {
            if (c instanceof JScrollPane && ((JScrollPane) c).getViewport().getView() instanceof JTable) {
                tabelas.add((JScrollPane) c);
            } else if (c instanceof JScrollPane && ((JScrollPane) c).getViewport().getView() instanceof JTextArea) {
                campos.add(new Campo((JComponent) c));
            } else if (c instanceof JRadioButton || c instanceof JCheckBox) {
                opcoes.add((JToggleButton) c);
            } else if (c instanceof AbstractButton) {
                botoes.add((AbstractButton) c);
            } else if (c instanceof javax.swing.JTextField && !((javax.swing.JTextField) c).isEditable()) {
                totais.add(new Campo((JComponent) c));
            } else if (c instanceof JComboBox || c instanceof JSpinner || eData(c)
                    || c instanceof JTextComponent && !(c instanceof JTextArea)) {
                campos.add(new Campo((JComponent) c));
            } else if (c instanceof JLabel) {
                rotulos.add((JLabel) c);
            }
        }

        // rótulo de cada campo: labelFor, à esquerda na mesma linha, por cima, ou o nome da variável
        List<JLabel> usados = new ArrayList<>();
        List<Campo> comRotulo = new ArrayList<>(campos);
        comRotulo.addAll(totais);
        java.util.Set<String> jaUsados = new java.util.HashSet<>();
        for (Campo f : comRotulo) {
            JLabel l = rotuloDe(f.comp, rotulos, raiz);
            if (l != null) {
                usados.add(l);
                f.rotulo = limpar(l.getText());
            }
            if (f.rotulo == null || f.rotulo.isEmpty() || jaUsados.contains(f.rotulo.toLowerCase())) {
                String n = deNome(nomes.get(f.comp));
                f.rotulo = !n.isEmpty() ? n : eData(f.comp) && jaUsados.contains(String.valueOf(f.rotulo).toLowerCase()) ? "Data final" : f.rotulo;
            }
            if (eData(f.comp) && f.rotulo != null) {
                String t = f.rotulo.toLowerCase();
                if (t.matches("de|desde|data|data de|in[íi]cio|data in[íi]cio")) {
                    f.rotulo = "Data inicial";
                } else if (t.matches("a|at[ée]|fim|data fim|data at[ée]")) {
                    f.rotulo = "Data final";
                }
                if (jaUsados.contains(f.rotulo.toLowerCase()) && f.rotulo.equals("Data inicial")) {
                    f.rotulo = "Data final";
                }
            }
            if (f.rotulo != null) {
                jaUsados.add(f.rotulo.toLowerCase());
            }
        }
        // botões só com imagem logo à direita de um campo (lupa, actualizar...) ficam colados a ele
        List<AbstractButton> acoes = new ArrayList<>();
        for (AbstractButton b : botoes) {
            Campo dono = textoVisivel(b).isEmpty() ? campoAEsquerda(b, campos, raiz) : null;
            if (dono != null && dono.botao == null && b instanceof JButton) {
                dono.botao = (JButton) b;
            } else {
                acoes.add(b);
            }
        }
        // títulos antigos (rótulos grandes que não são de nenhum campo) dão o subtítulo, se faltar
        if (subtitulo == null) {
            for (JLabel l : rotulos) {
                if (!usados.contains(l) && l.getIcon() == null && limpar(l.getText()).length() > 12 && l.getFont() != null && l.getFont().getSize() >= 16) {
                    subtitulo = capitalizar(limpar(l.getText()));
                    break;
                }
            }
        }

        // ---------------------------------------------------------- montar
        List<Component> blocos = new ArrayList<>();
        if (!campos.isEmpty()) {
            List<Component> celulas = new ArrayList<>();
            for (Campo f : campos) {
                estilizar(f.comp);
                Component c = f.comp;
                if (f.botao != null) {
                    c = FormularioWeb.comBotao(f.comp, f.botao, dicaDe(f.botao));
                }
                JPanel celula = ComponentesWeb.campo(f.rotulo == null ? "" : f.rotulo, c);
                seguirVisibilidade(f.comp, celula);
                celulas.add(celula);
            }
            blocos.add(FormularioWeb.cartao("Filtros", ComponentesWeb.AZUL_VIVO,
                    FormularioWeb.grelha(230, 3, celulas.toArray(new Component[0]))));
        }
        if (!totais.isEmpty()) {
            List<Component> celulas = new ArrayList<>();
            for (Campo f : totais) {
                FormularioWeb.campoTexto((javax.swing.JTextField) f.comp);
                ((javax.swing.JTextField) f.comp).setFont(f.comp.getFont().deriveFont(Font.BOLD, 15f));
                JPanel celula = ComponentesWeb.campo(f.rotulo == null || f.rotulo.isEmpty() ? "Total" : f.rotulo, f.comp);
                seguirVisibilidade(f.comp, celula);
                celulas.add(celula);
            }
            blocos.add(FormularioWeb.cartao("Totais", ComponentesWeb.LARANJA, FormularioWeb.grelha(200, 4, celulas.toArray(new Component[0]))));
        }
        if (!opcoes.isEmpty()) {
            JPanel p = FormularioWeb.pilulas(opcoes.toArray(new JToggleButton[0]));
            p.setLayout(new EstiloUI.WrapLayout(java.awt.FlowLayout.LEFT, 6, 4));
            blocos.add(FormularioWeb.cartao("Opções", ComponentesWeb.ROXO, p));
        }
        for (JScrollPane t : tabelas) {
            t.setPreferredSize(new Dimension(600, Math.max(260, Math.min(420, t.getPreferredSize().height))));
            t.setMinimumSize(new Dimension(200, 160));
            JTable tabela = (JTable) t.getViewport().getView();
            tabela.setRowHeight(Math.max(26, tabela.getRowHeight()));
            seguirVisibilidade(t, t);
            blocos.add(FormularioWeb.cartao("Resultados", ComponentesWeb.VERDE, t));
        }
        if (blocos.isEmpty()) {
            return; // nada para reorganizar
        }

        AbstractButton sair = null;
        List<AbstractButton> outros = new ArrayList<>();
        for (AbstractButton b : acoes) {
            arrumarTexto(b);
            if (textoVisivel(b).isEmpty() && dicaDe(b).isEmpty() && nomeDoIcone(b).isEmpty() && b.getWidth() < 48) {
                continue; // botão sem texto, dica nem imagem conhecida: não se percebe para que serve
            }
            String t = semAcentos((textoVisivel(b) + " " + dicaDe(b)).toLowerCase());
            if (b.getText() == null || b.getText().trim().isEmpty()) {
                String n = nomeDoIcone(b);
                if (!n.isEmpty()) {
                    b.setText(n);
                    t = semAcentos(n.toLowerCase());
                }
            }
            if (t.matches(".*\\b(sair|fechar|voltar|cancelar)\\b.*") && sair == null) {
                sair = b;
                FormularioWeb.botaoSair(b, "Fechar esta janela");
            } else {
                ComponentesWeb.Variante v = t.matches(".*(imprim|relat|gerar|pdf|visualiz|mostrar|mapa).*") ? ComponentesWeb.Variante.PRIMARIO
                        : t.matches(".*(excel|export|limpar|actualiz|atualiz|pesquis|procur|buscar|filtr).*") ? ComponentesWeb.Variante.SECUNDARIO
                        : t.matches(".*(elimin|apagar|anular|remov).*") ? ComponentesWeb.Variante.PERIGO : ComponentesWeb.Variante.SUCESSO;
                ComponentesWeb.botao(b, v, null, dicaDe(b).isEmpty() ? null : dicaDe(b));
                outros.add(b);
            }
        }
        if (sair != null) {
            outros.add(sair);
        }
        String dica = campos.isEmpty() ? "Escolha as opções e o relatório" : "Escolha os filtros e carregue no botão do relatório";

        FormularioWeb.montar(janela,
                FormularioWeb.cabecalho(titulo, subtitulo == null ? "Relatório" : subtitulo, null),
                FormularioWeb.pilha(12, blocos.toArray(new Component[0])),
                FormularioWeb.barraAccoes(FormularioWeb.dica(dica), outros.toArray(new AbstractButton[0])),
                titulo);
        FormularioWeb.ajustar(janela, largura, tabelas.isEmpty() ? Math.min(altura, 560) : altura, 560, 420);
    }

    // ------------------------------------------------------------------ apoio
    private static void recolher(Container c, List<Component> todos) {
        for (Component x : c.getComponents()) {
            todos.add(x);
            boolean folha = x instanceof JComboBox || x instanceof JSpinner || eData(x) || x instanceof JScrollPane
                    || x instanceof AbstractButton || x instanceof JTextComponent || x instanceof JTable;
            if (x instanceof Container && !folha) {
                recolher((Container) x, todos);
            }
        }
    }

    /** Todos os painéis por cima do componente estão visíveis (o próprio pode estar escondido: aparece quando o relatório o mostrar). */
    private static boolean paisVisiveis(Component c, Container raiz) {
        for (Container p = c.getParent(); p != null && p != raiz; p = p.getParent()) {
            if (!p.isVisible()) {
                return false;
            }
        }
        return true;
    }

    private static boolean eData(Component c) {
        String n = c.getClass().getName();
        return n.contains("JDateChooser") || n.contains("CampoData") || n.contains("JCalendar");
    }

    private static void estilizar(JComponent c) {
        if (c instanceof JComboBox) {
            FormularioWeb.combo((JComboBox<?>) c);
        } else if (c instanceof com.toedter.calendar.JDateChooser) {
            FormularioWeb.data((com.toedter.calendar.JDateChooser) c);
        } else if (c instanceof JSpinner) {
            FormularioWeb.spinner((JSpinner) c);
        } else if (c instanceof javax.swing.JTextField) {
            FormularioWeb.campoTexto((javax.swing.JTextField) c);
        }
    }

    /** A célula aparece/desaparece com o campo (há relatórios que mostram filtros só com uma opção marcada). */
    private static void seguirVisibilidade(final Component comp, final Component celula) {
        celula.setVisible(comp.isVisible());
        if (celula != comp) {
            comp.addComponentListener(new ComponentAdapter() {
                @Override
                public void componentShown(ComponentEvent e) {
                    celula.setVisible(true);
                    revalidar(celula);
                }

                @Override
                public void componentHidden(ComponentEvent e) {
                    celula.setVisible(false);
                    revalidar(celula);
                }
            });
        }
    }

    private static void revalidar(Component c) {
        Container p = c.getParent();
        if (p != null) {
            p.revalidate();
            p.repaint();
        }
    }

    private static Rectangle ret(Component c, Container raiz) {
        if (c.getParent() == null) {
            return new Rectangle();
        }
        Point p = SwingUtilities.convertPoint(c.getParent(), c.getLocation(), raiz);
        return new Rectangle(p.x, p.y, c.getWidth(), c.getHeight());
    }

    private static JLabel rotuloDe(JComponent campo, List<JLabel> rotulos, Container raiz) {
        for (JLabel l : rotulos) {
            if (l.getLabelFor() == campo && !limpar(l.getText()).isEmpty()) {
                return l;
            }
        }
        Rectangle r = ret(campo, raiz);
        if (r.width == 0 && r.height == 0) {
            return null;
        }
        JLabel esq = null, cima = null;
        int dEsq = 200, dCima = 40;
        for (JLabel l : rotulos) {
            String t = limpar(l.getText());
            if (t.length() < 2 || t.length() > 40 || l.getWidth() == 0 || t.length() > 20 && t.equals(t.toUpperCase())) {
                continue;
            }
            Rectangle q = ret(l, raiz);
            int meio = q.y + q.height / 2;
            if (meio >= r.y - 4 && meio <= r.y + r.height + 4 && q.x + q.width <= r.x + 12) {
                int d = r.x - (q.x + q.width);
                if (d < dEsq) {
                    dEsq = d;
                    esq = l;
                }
            }
            if (q.y + q.height <= r.y + 6 && q.x < r.x + r.width && q.x + q.width > r.x - 10) {
                int d = r.y - (q.y + q.height);
                if (d >= -6 && d < dCima) {
                    dCima = d;
                    cima = l;
                }
            }
        }
        if (cima != null && dCima <= 14 && (esq == null || dEsq > 30)) {
            return cima;
        }
        return esq != null ? esq : cima;
    }

    private static Campo campoAEsquerda(AbstractButton b, List<Campo> campos, Container raiz) {
        Rectangle r = ret(b, raiz);
        if (r.width == 0 || r.width > 80) {
            return null;
        }
        Campo melhor = null;
        int dist = 60;
        for (Campo f : campos) {
            Rectangle q = ret(f.comp, raiz);
            int meio = r.y + r.height / 2;
            if (meio >= q.y - 10 && meio <= q.y + q.height + 10 && q.x + q.width <= r.x + 4) {
                int d = r.x - (q.x + q.width);
                if (d < dist) {
                    dist = d;
                    melhor = f;
                }
            }
        }
        return melhor;
    }

    /** Variável de cada componente (para dar um rótulo a campos sem JLabel: cmbFornecedor → «Fornecedor»). */
    private static Map<Component, String> nomesDosCampos(Object janela) {
        Map<Component, String> m = new IdentityHashMap<>();
        for (Class<?> k = janela.getClass(); k != null && k != Object.class; k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (Component.class.isAssignableFrom(f.getType())) {
                    try {
                        f.setAccessible(true);
                        Object v = java.lang.reflect.Modifier.isStatic(f.getModifiers()) ? f.get(null) : f.get(janela);
                        if (v != null) {
                            m.put((Component) v, f.getName());
                        }
                    } catch (Exception e) {
                        // segue
                    }
                }
            }
        }
        return m;
    }

    private static String deNome(String nome) {
        if (nome == null) {
            return "";
        }
        String n = nome;
        for (int i = 0; i < 3; i++) {
            n = n.replaceFirst("(?i)^(form|cmb|txt|dc|jc|ck|rb|lb|sp|spn|jcb|cb|dt|jdc)_?(?=[A-Za-z])", "");
        }
        if (n.matches("(?i)j?(textfield|combobox|datechooser|spinner)\\d*")) {
            return "";
        }
        Map<String, String> pt = new LinkedHashMap<>();
        pt.put("DataInicio", "Data inicial");
        pt.put("DataFim", "Data final");
        pt.put("DataInicial", "Data inicial");
        pt.put("DataFinal", "Data final");
        for (Map.Entry<String, String> e : pt.entrySet()) {
            if (n.equalsIgnoreCase(e.getKey())) {
                return e.getValue();
            }
        }
        String s = n.replace('_', ' ').replaceAll("([a-zà-ú])([A-Z])", "$1 $2").trim().toLowerCase();
        return capitalizar(s);
    }

    private static String limpar(String s) {
        if (s == null) {
            return "";
        }
        return s.replaceAll("<[^>]*>", " ").replace("&nbsp;", " ").replaceAll("\\s+", " ").trim().replaceAll("[:*]+$", "").trim();
    }

    private static String capitalizar(String s) {
        if (s == null || s.isEmpty()) {
            return s;
        }
        String t = s.equals(s.toUpperCase()) ? s.toLowerCase() : s;
        return Character.toUpperCase(t.charAt(0)) + t.substring(1);
    }

    /** Textos antigos dos botões: «_sair» → «Sair», «IMPRIMIR» → «Imprimir», «Impimrir» → «Imprimir». */
    private static void arrumarTexto(AbstractButton b) {
        String t = b.getText();
        if (t == null || t.trim().isEmpty() || t.trim().regionMatches(true, 0, "<html>", 0, 6)) {
            return;
        }
        String n = t.replace('_', ' ').replaceAll("\\s+", " ").trim();
        n = n.replaceAll("(?i)impimrir|imprmir|imprimri", "Imprimir").replaceAll("(?i)visuali[sz]ar", "Visualizar");
        if (n.equals(n.toUpperCase()) || Character.isLowerCase(n.charAt(0))) {
            n = capitalizar(n.toLowerCase());
        }
        if (!n.equals(t)) {
            b.setText(n);
        }
    }

    private static String semAcentos(String s) {
        return java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    private static String textoVisivel(AbstractButton b) {
        return limpar(b.getText());
    }

    private static String dicaDe(AbstractButton b) {
        return b.getToolTipText() == null ? "" : limpar(b.getToolTipText());
    }

    private static String nomeDoIcone(AbstractButton b) {
        if (!(b.getIcon() instanceof ImageIcon) || ((ImageIcon) b.getIcon()).getDescription() == null) {
            return "";
        }
        String d = ((ImageIcon) b.getIcon()).getDescription().toLowerCase();
        d = d.substring(d.lastIndexOf('/') + 1);
        if (d.matches(".*(print|impr).*")) {
            return "Imprimir";
        }
        if (d.matches(".*(excel|xls).*")) {
            return "Excel";
        }
        if (d.matches(".*(exit|sair|close|fechar|logout).*")) {
            return "Sair";
        }
        if (d.matches(".*(lupa|search|pesquis|procur|find|zoom).*")) {
            return "Pesquisar";
        }
        if (d.matches(".*(refresh|actualiz|atualiz|reload).*")) {
            return "Actualizar";
        }
        if (d.matches(".*(add|plus|adicion|novo|mais).*")) {
            return "Novo";
        }
        return "";
    }

    /** Uso interno: fonte do título antigo (só para ignorar rótulos grandes). */
    static boolean grande(Font f) {
        return f != null && f.getSize() >= 16;
    }
}
