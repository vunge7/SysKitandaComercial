package visao.produto;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import util.BDConexao;
import visao.design.BotaoModerno;
import visao.design.Cabecalho;
import visao.design.CampoPesquisa;
import visao.design.ControloSegmentado;
import visao.design.FundoJanela;
import visao.design.Rodape;
import visao.design.RolagemModerna;
import visao.design.TabelaModerna;
import visao.design.Tema;
import static visao.design.Formularios.estiloOpcao;
import static visao.design.Formularios.transparente;

/**
 * Activar / desactivar artigos (produtos e serviços).
 *
 * Mostra todos os artigos com o tipo, a categoria, o stock e o preço de venda;
 * cada linha tem um interruptor (Activo / Desactivado) que muda o estado com um
 * clique. Um artigo desactivado (tb_produto.status = 'Desactivo') deixa de
 * aparecer nas lupas, pesquisas, catálogos e listas de produtos; os documentos
 * já emitidos não mudam.
 */
public class ActivarProdutosDialog extends JDialog {

    static final String ACTIVO = "Activo";
    static final String DESACTIVO = "Desactivo";

    private static final int COL_CODIGO = 0, COL_DESIGNACAO = 1, COL_TIPO = 2, COL_CATEGORIA = 3,
            COL_STOCK = 4, COL_PRECO = 5, COL_PRECO_IVA = 6, COL_ESTADO = 7;

    private final int idUser;
    private final Modelo modelo = new Modelo();
    private final TabelaModerna tabela = new TabelaModerna(modelo);
    private final TableRowSorter<Modelo> ordenador = new TableRowSorter<>(modelo);
    private final CampoPesquisa pesquisa = new CampoPesquisa("Pesquisar por designação, código ou código de barras");
    private final JRadioButton rbTodos = new JRadioButton("Todos");
    private final JRadioButton rbActivos = new JRadioButton("Activos");
    private final JRadioButton rbDesactivados = new JRadioButton("Desactivados");
    private final JRadioButton rbTipoTodos = new JRadioButton("Produtos e serviços");
    private final JRadioButton rbProdutos = new JRadioButton("Produtos");
    private final JRadioButton rbServicos = new JRadioButton("Serviços");
    private final JLabel lbResumo = new JLabel(" ");
    private final JLabel lbMensagem = new JLabel(" ");

    /** Abre o diálogo (modal) por cima da janela indicada. */
    public static void abrir(java.awt.Window dono, int idUser) {
        ActivarProdutosDialog d = new ActivarProdutosDialog(dono, idUser);
        d.setVisible(true);
    }

    public ActivarProdutosDialog(java.awt.Window dono, int idUser) {
        super(dono, "Activar / Desactivar artigos", ModalityType.APPLICATION_MODAL);
        this.idUser = idUser;
        montar();
        carregar();
    }

    // ------------------------------------------------------------------
    // Ecrã
    // ------------------------------------------------------------------
    private void montar() {
        FundoJanela raiz = new FundoJanela();

        Cabecalho cabecalho = new Cabecalho("A", "Activar / Desactivar artigos",
                "Um artigo desactivado deixa de aparecer nas pesquisas, lupas e listas; as facturas emitidas não mudam");
        raiz.add(cabecalho, BorderLayout.NORTH);

        // filtros
        ButtonGroup g1 = new ButtonGroup();
        for (JRadioButton r : new JRadioButton[]{rbTodos, rbActivos, rbDesactivados}) {
            estiloOpcao(r);
            g1.add(r);
            r.addActionListener(e -> filtrar());
        }
        rbTodos.setSelected(true);
        ButtonGroup g2 = new ButtonGroup();
        for (JRadioButton r : new JRadioButton[]{rbTipoTodos, rbProdutos, rbServicos}) {
            estiloOpcao(r);
            g2.add(r);
            r.addActionListener(e -> filtrar());
        }
        rbTipoTodos.setSelected(true);

        pesquisa.setPreferredSize(new Dimension(380, Tema.ALTURA_CAMPO + 4));
        pesquisa.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                filtrar();
            }

            public void removeUpdate(DocumentEvent e) {
                filtrar();
            }

            public void changedUpdate(DocumentEvent e) {
                filtrar();
            }
        });

        JPanel filtros = transparente(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filtros.add(pesquisa);
        filtros.add(new ControloSegmentado(rbTodos, rbActivos, rbDesactivados));
        filtros.add(new ControloSegmentado(rbTipoTodos, rbProdutos, rbServicos));

        // tabela
        tabela.setRowSorter(ordenador);
        tabela.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        tabela.setAutoCreateRowSorter(false);
        int[] larguras = {80, 360, 90, 170, 90, 120, 120, 150};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
        DefaultTableCellRenderer direita = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object v) {
                setText(v instanceof Number ? moeda(((Number) v).doubleValue()) : "");
            }
        };
        direita.setHorizontalAlignment(SwingConstants.RIGHT);
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        tabela.getColumnModel().getColumn(COL_CODIGO).setCellRenderer(centro);
        tabela.getColumnModel().getColumn(COL_TIPO).setCellRenderer(centro);
        tabela.getColumnModel().getColumn(COL_STOCK).setCellRenderer(direita);
        tabela.getColumnModel().getColumn(COL_PRECO).setCellRenderer(direita);
        tabela.getColumnModel().getColumn(COL_PRECO_IVA).setCellRenderer(direita);
        tabela.getColumnModel().getColumn(COL_ESTADO).setCellRenderer(new Interruptor());
        tabela.getColumnModel().getColumn(COL_DESIGNACAO).setCellRenderer(new DesignacaoRenderer());

        // um clique no interruptor muda o estado da linha
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int linha = tabela.rowAtPoint(e.getPoint());
                int coluna = tabela.columnAtPoint(e.getPoint());
                if (linha >= 0 && tabela.convertColumnIndexToModel(coluna) == COL_ESTADO) {
                    alternar(java.util.Collections.singletonList(modelo.linhas.get(tabela.convertRowIndexToModel(linha))));
                }
            }
        });
        tabela.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int coluna = tabela.columnAtPoint(e.getPoint());
                tabela.setCursor(coluna >= 0 && tabela.convertColumnIndexToModel(coluna) == COL_ESTADO
                        ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }
        });
        // Espaço: muda o estado das linhas seleccionadas
        tabela.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "alternar");
        tabela.getActionMap().put("alternar", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                alternar(seleccionados());
            }
        });

        JPanel centroPainel = transparente(new BorderLayout(0, 10));
        centroPainel.setBorder(BorderFactory.createEmptyBorder(Tema.ESPACO, Tema.ESPACO * 2, 6, Tema.ESPACO * 2));
        centroPainel.add(filtros, BorderLayout.NORTH);
        centroPainel.add(new RolagemModerna(tabela), BorderLayout.CENTER);
        lbMensagem.setFont(Tema.NOTA);
        lbMensagem.setForeground(Tema.TEXTO_SUAVE);
        centroPainel.add(lbMensagem, BorderLayout.SOUTH);
        raiz.add(centroPainel, BorderLayout.CENTER);

        // rodapé: resumo + acções em massa
        lbResumo.setFont(Tema.ROTULO_FONTE);
        lbResumo.setForeground(Tema.ROTULO);
        JPanel esquerda = transparente(new FlowLayout(FlowLayout.LEFT, 10, 0));
        esquerda.add(lbResumo);

        BotaoModerno btActivar = new BotaoModerno("Activar seleccionados", Tema.SUCESSO, false);
        BotaoModerno btDesactivar = new BotaoModerno("Desactivar seleccionados", Tema.PERIGO, true);
        BotaoModerno btActualizar = new BotaoModerno("Actualizar", Tema.NEUTRA, true);
        BotaoModerno btFechar = new BotaoModerno("Fechar", Tema.NEUTRA, false);
        btActivar.addActionListener(e -> definir(seleccionados(), ACTIVO));
        btDesactivar.addActionListener(e -> definir(seleccionados(), DESACTIVO));
        btActualizar.addActionListener(e -> carregar());
        btFechar.addActionListener(e -> dispose());
        JPanel direitaPainel = transparente(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        direitaPainel.add(btActualizar);
        direitaPainel.add(btDesactivar);
        direitaPainel.add(btActivar);
        direitaPainel.add(btFechar);
        raiz.add(new Rodape(esquerda, direitaPainel, 900), BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        setContentPane(raiz);
        Rectangle ecra = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1280, ecra.width - 60), Math.min(780, ecra.height - 60));
        setMinimumSize(new Dimension(Math.min(820, ecra.width), Math.min(520, ecra.height)));
        setLocationRelativeTo(getOwner());
        mensagem("Clique no interruptor da coluna Estado (ou seleccione linhas e use Espaço) para activar / desactivar.");
    }

    // ------------------------------------------------------------------
    // Dados
    // ------------------------------------------------------------------
    static final class Linha {

        int codigo;
        String designacao, categoria, codBarra, codManual, estado;
        boolean servico;
        double stock, preco, iva;

        boolean activo() {
            return !DESACTIVO.equalsIgnoreCase(estado);
        }

        @Override
        public String toString() { // ordenação das colunas Designação e Estado
            return designacao == null ? "" : designacao;
        }
    }

    private void carregar() {
        mensagem("A carregar os artigos...");
        new SwingWorker<List<Linha>, Void>() {
            @Override
            protected List<Linha> doInBackground() throws Exception {
                return ler();
            }

            @Override
            protected void done() {
                try {
                    modelo.linhas = get();
                    modelo.fireTableDataChanged();
                    filtrar();
                    mensagem("Clique no interruptor da coluna Estado (ou seleccione linhas e use Espaço) para activar / desactivar.");
                } catch (Exception e) {
                    e.printStackTrace();
                    mensagem("Não foi possível ler os artigos: " + e.getMessage());
                }
            }
        }.execute();
    }

    /** Todos os artigos, com o último preço de venda (retalho), o IVA e o stock total. */
    static List<Linha> ler() throws Exception {
        String sql = "SELECT p.codigo, p.designacao, p.stocavel, p.status, p.codBarra, p.codigo_manual,"
                + " t.designacao AS categoria,"
                + " (SELECT pr.preco_venda FROM tb_preco pr WHERE pr.fk_produto = p.codigo AND pr.qtd_baixo = 0"
                + "   ORDER BY pr.pk_preco DESC LIMIT 1) AS preco,"
                + " (SELECT MAX(i.taxa) FROM produto_imposto pi JOIN imposto i ON i.pk_imposto = pi.fk_imposto"
                + "   WHERE pi.fk_produto = p.codigo) AS iva,"
                + " (SELECT SUM(s.quantidade_existente) FROM tb_stock s WHERE s.cod_produto_codigo = p.codigo) AS stock"
                + " FROM tb_produto p LEFT JOIN tb_tipo_produto t ON t.codigo = p.cod_Tipo_Produto"
                + " ORDER BY p.designacao";
        List<Linha> l = new ArrayList<>();
        try (Connection c = BDConexao.novaLigacao();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Linha x = new Linha();
                x.codigo = rs.getInt("codigo");
                x.designacao = rs.getString("designacao");
                x.servico = !"true".equalsIgnoreCase(rs.getString("stocavel"));
                x.estado = rs.getString("status");
                x.codBarra = rs.getString("codBarra");
                x.codManual = rs.getString("codigo_manual");
                x.categoria = rs.getString("categoria");
                x.preco = rs.getDouble("preco");
                x.iva = rs.getDouble("iva");
                x.stock = rs.getDouble("stock");
                l.add(x);
            }
        }
        return l;
    }

    /** Grava o novo estado dos artigos (uma só transacção). */
    static void gravarEstado(List<Linha> linhas, String estado) throws Exception {
        try (Connection c = BDConexao.novaLigacao()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement("UPDATE tb_produto SET status = ? WHERE codigo = ?")) {
                for (Linha x : linhas) {
                    ps.setString(1, estado);
                    ps.setInt(2, x.codigo);
                    ps.addBatch();
                }
                ps.executeBatch();
                c.commit();
            } catch (Exception e) {
                c.rollback();
                throw e;
            }
        }
    }

    // ------------------------------------------------------------------
    // Acções
    // ------------------------------------------------------------------
    private List<Linha> seleccionados() {
        List<Linha> l = new ArrayList<>();
        for (int v : tabela.getSelectedRows()) {
            l.add(modelo.linhas.get(tabela.convertRowIndexToModel(v)));
        }
        return l;
    }

    /** Um clique: cada artigo passa ao estado contrário. */
    private void alternar(List<Linha> linhas) {
        if (linhas.isEmpty()) {
            return;
        }
        boolean todosActivos = true;
        for (Linha x : linhas) {
            todosActivos &= x.activo();
        }
        definir(linhas, todosActivos ? DESACTIVO : ACTIVO);
    }

    private void definir(List<Linha> linhas, String estado) {
        if (linhas.isEmpty()) {
            util.ui.Mensagem.showMessageDialog(this, "Seleccione primeiro um ou mais artigos na tabela.",
                    getTitle(), JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        List<Linha> mudar = new ArrayList<>();
        for (Linha x : linhas) {
            if (x.activo() != ACTIVO.equals(estado)) {
                mudar.add(x);
            }
        }
        if (mudar.isEmpty()) {
            mensagem(ACTIVO.equals(estado) ? "Os artigos seleccionados já estão activos." : "Os artigos seleccionados já estão desactivados.");
            return;
        }
        if (DESACTIVO.equals(estado)) {
            // aviso antes de desactivar artigos com stock (deixam de se poder vender)
            int comStock = 0;
            for (Linha x : mudar) {
                if (!x.servico && x.stock > 0) {
                    comStock++;
                }
            }
            String texto = mudar.size() == 1
                    ? "Desactivar \"" + mudar.get(0).designacao + "\"?"
                    : "Desactivar " + mudar.size() + " artigos?";
            if (comStock > 0) {
                texto += "\n\nAtenção: " + (mudar.size() == 1 ? "este artigo tem" : comStock + " destes artigos têm")
                        + " stock. Depois de desactivado deixa de aparecer nas vendas e compras.";
            } else {
                texto += "\n\nDeixa de aparecer nas pesquisas, lupas e listas (pode voltar a activá-lo aqui).";
            }
            if (util.ui.Mensagem.showConfirmDialog(this, texto, getTitle(), JOptionPane.YES_NO_OPTION,
                    comStock > 0 ? JOptionPane.WARNING_MESSAGE : JOptionPane.QUESTION_MESSAGE) != JOptionPane.YES_OPTION) {
                return;
            }
        }
        try {
            gravarEstado(mudar, estado);
        } catch (Exception e) {
            e.printStackTrace();
            util.ui.Mensagem.showMessageDialog(this, "Não foi possível gravar: " + e.getMessage(), getTitle(), JOptionPane.ERROR_MESSAGE);
            return;
        }
        for (Linha x : mudar) {
            x.estado = estado;
        }
        modelo.fireTableDataChanged();
        filtrar();
        String alvo = mudar.size() == 1 ? "\"" + mudar.get(0).designacao + "\"" : mudar.size() + " artigos";
        mensagem(alvo + (ACTIVO.equals(estado) ? " activado(s): volta(m) a aparecer nas pesquisas e listas."
                : " desactivado(s): deixa(m) de aparecer nas pesquisas e listas."));
    }

    private void filtrar() {
        final String t = pesquisa.getText().trim().toLowerCase(Locale.ROOT);
        final boolean soActivos = rbActivos.isSelected();
        final boolean soDesactivados = rbDesactivados.isSelected();
        final boolean soProdutos = rbProdutos.isSelected();
        final boolean soServicos = rbServicos.isSelected();
        ordenador.setRowFilter(new javax.swing.RowFilter<Modelo, Integer>() {
            @Override
            public boolean include(Entry<? extends Modelo, ? extends Integer> e) {
                Linha x = modelo.linhas.get(e.getIdentifier());
                if (soActivos && !x.activo() || soDesactivados && x.activo()) {
                    return false;
                }
                if (soProdutos && x.servico || soServicos && !x.servico) {
                    return false;
                }
                if (t.isEmpty()) {
                    return true;
                }
                return contem(x.designacao, t) || String.valueOf(x.codigo).equals(t)
                        || contem(x.codBarra, t) || contem(x.codManual, t);
            }
        });
        int activos = 0, desactivados = 0;
        for (Linha x : modelo.linhas) {
            if (x.activo()) {
                activos++;
            } else {
                desactivados++;
            }
        }
        lbResumo.setText(modelo.linhas.size() + " artigos  ·  " + activos + " activos  ·  " + desactivados + " desactivados"
                + (tabela.getRowCount() != modelo.linhas.size() ? "  ·  a mostrar " + tabela.getRowCount() : ""));
    }

    private static boolean contem(String s, String t) {
        return s != null && s.toLowerCase(Locale.ROOT).contains(t);
    }

    private void mensagem(String texto) {
        lbMensagem.setText(texto);
    }

    private static String moeda(double v) {
        DecimalFormatSymbols s = new DecimalFormatSymbols();
        s.setDecimalSeparator(',');
        s.setGroupingSeparator('.');
        return new DecimalFormat("#,##0.00", s).format(v);
    }

    // ------------------------------------------------------------------
    // Modelo da tabela
    // ------------------------------------------------------------------
    private static final class Modelo extends AbstractTableModel {

        private static final String[] COLUNAS = {"Código", "Designação", "Tipo", "Categoria", "Stock", "Preço s/ IVA", "Preço c/ IVA", "Estado"};
        List<Linha> linhas = new ArrayList<>();

        public int getRowCount() {
            return linhas.size();
        }

        public int getColumnCount() {
            return COLUNAS.length;
        }

        @Override
        public String getColumnName(int c) {
            return COLUNAS[c];
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return c == COL_CODIGO ? Integer.class : c == COL_STOCK || c == COL_PRECO || c == COL_PRECO_IVA ? BigDecimal.class : Object.class;
        }

        public Object getValueAt(int r, int c) {
            Linha x = linhas.get(r);
            switch (c) {
                case COL_CODIGO:
                    return x.codigo;
                case COL_DESIGNACAO:
                    return x;
                case COL_TIPO:
                    return x.servico ? "Serviço" : "Produto";
                case COL_CATEGORIA:
                    return x.categoria == null ? "" : x.categoria;
                case COL_STOCK:
                    return x.servico ? null : BigDecimal.valueOf(x.stock);
                case COL_PRECO:
                    return BigDecimal.valueOf(x.preco);
                case COL_PRECO_IVA:
                    return BigDecimal.valueOf(x.preco * (1 + x.iva / 100d));
                default:
                    return x;
            }
        }
    }

    // ------------------------------------------------------------------
    // Renderizadores
    // ------------------------------------------------------------------
    /** Designação a cinzento e riscada quando o artigo está desactivado. */
    private static final class DesignacaoRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int r, int c) {
            Linha x = (Linha) v;
            super.getTableCellRendererComponent(t, x.designacao, sel, foco, r, c);
            if (!x.activo()) {
                setText("<html><s>" + escapar(x.designacao) + "</s></html>");
                if (!sel) {
                    setForeground(Tema.TEXTO_SUAVE);
                }
            } else if (!sel) {
                setForeground(Tema.TEXTO);
            }
            return this;
        }

        private static String escapar(String s) {
            return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        }
    }

    /** Interruptor: verde "Activo" ou cinzento "Desactivado". */
    private static final class Interruptor extends JComponent implements javax.swing.table.TableCellRenderer {

        private boolean ligado, seleccionado;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int r, int c) {
            ligado = ((Linha) v).activo();
            seleccionado = sel;
            setBackground(sel ? t.getSelectionBackground() : t.getBackground());
            setToolTipText(ligado ? "Activo — clique para desactivar" : "Desactivado — clique para activar");
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (seleccionado) {
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
            int w = 40, h = 22;
            int x = 12, y = (getHeight() - h) / 2;
            g2.setColor(ligado ? Tema.SUCESSO : new Color(203, 213, 225));
            g2.fillRoundRect(x, y, w, h, h, h);
            g2.setColor(Color.WHITE);
            int d = h - 6;
            g2.fillOval(ligado ? x + w - d - 3 : x + 3, y + 3, d, d);
            g2.setStroke(new BasicStroke(1f));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.setColor(ligado ? Tema.SUCESSO_TEXTO : Tema.TEXTO_SUAVE);
            g2.drawString(ligado ? "Activo" : "Desactivado", x + w + 10, getHeight() / 2 + 5);
            g2.dispose();
        }
    }
}
