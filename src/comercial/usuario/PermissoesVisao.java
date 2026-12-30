package comercial.usuario;

import comercial.usuario.PermissoesDados.Grupo;
import comercial.usuario.PermissoesDados.Item;
import comercial.usuario.UtilizadoresDados.Linha;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import util.ui.ComponentesWeb;
import util.ui.FormularioWeb;
import util.ui.Mensagem;

/**
 * Permissões dos utilizadores (módulo comercial): utilizadores à esquerda;
 * à direita as opções dos menus em cartões por área (cada um com contador e
 * "marcar todos"), pesquisa, filtro Todas / Concedidas / Por conceder,
 * perfis rápidos, copiar de outro utilizador e o acesso aos armazéns.
 * Nada é gravado até carregar em Gravar; a barra de baixo mostra se há
 * alterações por gravar.
 *
 * Substitui o antigo visao.PermissaoVisao (mesmas tabelas e descrições).
 */
public class PermissoesVisao extends JFrame
{

    private static PermissoesVisao aberta;

    // ---- lista de utilizadores
    private final JTextField txtPesquisaUtilizador = new JTextField();
    private final DefaultTableModel modelo = new DefaultTableModel( new Object[]
    {
        "Utilizador", "Opções"
    }, 0 )
    {
        @Override
        public boolean isCellEditable( int r, int c )
        {
            return false;
        }
    };
    private final JTable tabela = new JTable( modelo );
    private List<Linha> linhas = new ArrayList<Linha>();
    private Map<Integer, Integer> contagens = new java.util.HashMap<Integer, Integer>();

    // ---- utilizador aberto
    private final JLabel lbNome = new JLabel( "Escolha um utilizador" );
    private final JLabel lbCategoria = new JLabel( " " );
    private final Progresso progresso = new Progresso();
    private final JTextField txtPesquisaOpcao = new JTextField();
    private final JToggleButton fTodas = new JToggleButton( "Todas", true );
    private final JToggleButton fConcedidas = new JToggleButton( "Concedidas" );
    private final JToggleButton fPorConceder = new JToggleButton( "Por conceder" );
    private final JComboBox<String> cmbPerfil = new JComboBox<String>();
    private final JComboBox<Object> cmbCopiar = new JComboBox<Object>();
    private final JLabel lbEstado = new JLabel();
    private final JButton btGravar = new JButton( "Gravar" );
    private final JLabel lbArmazens = FormularioWeb.dica( " " );
    private final JButton btArmazens = new JButton( "Todos" );
    private final JPanel grelha;

    private final List<CartaoGrupo> cartoes = new ArrayList<CartaoGrupo>();
    private final Map<String, JCheckBox> opcoes = new LinkedHashMap<String, JCheckBox>();
    private final Map<Integer, JCheckBox> armazens = new LinkedHashMap<Integer, JCheckBox>();
    private final int total;

    private int codigo = 0;
    private String nomeUtilizador = "";
    private Set<String> originais = new TreeSet<String>();
    private Set<Integer> armazensOriginais = new TreeSet<Integer>();
    /** Evita tratar como "mudança" o que o próprio ecrã marca ao carregar. */
    private boolean aCarregar;

    public static void abrir()
    {
        if ( aberta != null && aberta.isDisplayable() )
        {
            aberta.toFront();
            return;
        }
        aberta = new PermissoesVisao();
        aberta.setVisible( true );
    }

    public PermissoesVisao()
    {
        setTitle( "Permissões" );
        setDefaultCloseOperation( WindowConstants.DO_NOTHING_ON_CLOSE );
        addWindowListener( new WindowAdapter()
        {
            @Override
            public void windowClosing( WindowEvent e )
            {
                fechar();
            }
        } );
        util.PermissoesMenu.garantirNaBD();
        total = PermissoesDados.descricoesCatalogo().size();
        FormularioWeb.campoTexto( txtPesquisaUtilizador, txtPesquisaOpcao );
        FormularioWeb.combo( cmbPerfil, cmbCopiar );

        // ------------------------------------------------------------ utilizadores
        tabela.setRowHeight( 46 );
        tabela.setSelectionMode( ListSelectionModel.SINGLE_SELECTION );
        tabela.setTableHeader( null );
        tabela.setShowGrid( false );
        tabela.setIntercellSpacing( new Dimension( 0, 0 ) );
        tabela.getColumnModel().getColumn( 0 ).setCellRenderer( new RendererUtilizador() );
        tabela.getColumnModel().getColumn( 1 ).setCellRenderer( new RendererContagem() );
        tabela.getColumnModel().getColumn( 1 ).setPreferredWidth( 92 );
        tabela.getColumnModel().getColumn( 1 ).setMaxWidth( 100 );
        tabela.getSelectionModel().addListSelectionListener( e ->
        {
            if ( !e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0 && !aCarregar )
            {
                Linha l = linhas.get( tabela.convertRowIndexToModel( tabela.getSelectedRow() ) );
                if ( l.codigo != codigo )
                {
                    if ( podeSairDoActual() )
                    {
                        abrirUtilizador( l );
                    }
                    else
                    {
                        seleccionarNaLista( codigo );
                    }
                }
            }
        } );
        JScrollPane rolagemLista = new JScrollPane( tabela );
        rolagemLista.setPreferredSize( new Dimension( 300, 230 ) );
        rolagemLista.setBorder( BorderFactory.createLineBorder( ComponentesWeb.LINHA ) );
        rolagemLista.getViewport().setBackground( Color.WHITE );
        txtPesquisaUtilizador.getDocument().addDocumentListener( new Mudanca( this::recarregarLista ) );
        JPanel corpoLista = ComponentesWeb.transparente( new BorderLayout( 0, 8 ) );
        corpoLista.add( ComponentesWeb.campo( "Pesquisar utilizador", txtPesquisaUtilizador ), BorderLayout.NORTH );
        corpoLista.add( rolagemLista, BorderLayout.CENTER );
        corpoLista.add( FormularioWeb.dica( "<html>Só aparecem utilizadores activos.<br>\"Ver Logs\" é só dos administradores.</html>" ),
                BorderLayout.SOUTH );
        JComponent cartaoLista = FormularioWeb.cartao( "Utilizadores", ComponentesWeb.AZUL_VIVO, corpoLista );

        // ------------------------------------------------------------ resumo e ferramentas
        lbNome.setFont( ComponentesWeb.fonte( Font.BOLD, 19f ) );
        lbNome.setForeground( ComponentesWeb.TEXTO );
        lbCategoria.setFont( ComponentesWeb.fonte( Font.PLAIN, 13f ) );
        lbCategoria.setForeground( ComponentesWeb.TEXTO_SUAVE );
        JPanel nomes = ComponentesWeb.transparente( new GridLayout( 2, 1, 0, 2 ) );
        nomes.add( lbNome );
        nomes.add( lbCategoria );
        JPanel resumoTopo = ComponentesWeb.transparente( new BorderLayout( 16, 0 ) );
        resumoTopo.add( nomes, BorderLayout.CENTER );
        progresso.setPreferredSize( new Dimension( 240, 44 ) );
        resumoTopo.add( progresso, BorderLayout.EAST );

        txtPesquisaOpcao.getDocument().addDocumentListener( new Mudanca( this::filtrar ) );
        javax.swing.ButtonGroup bg = new javax.swing.ButtonGroup();
        for ( JToggleButton b : new JToggleButton[]
        {
            fTodas, fConcedidas, fPorConceder
        } )
        {
            bg.add( b );
            b.addActionListener( e -> filtrar() );
        }

        cmbPerfil.addItem( "Aplicar um perfil…" );
        for ( String p : PermissoesDados.perfis().keySet() )
        {
            cmbPerfil.addItem( p );
        }
        cmbPerfil.setToolTipText( "Junta às opções marcadas as de um perfil típico (depois pode ajustar)" );
        cmbPerfil.addActionListener( e -> aplicarPerfil() );
        cmbCopiar.setToolTipText( "Marca exactamente as mesmas opções de outro utilizador" );
        cmbCopiar.addActionListener( e -> copiarDe() );
        cmbCopiar.setRenderer( new javax.swing.DefaultListCellRenderer()
        {
            @Override
            public Component getListCellRendererComponent( javax.swing.JList<?> l, Object v, int i, boolean sel, boolean foco )
            {
                return super.getListCellRendererComponent( l, v instanceof Linha ? ( ( Linha ) v ).nome : v, i, sel, foco );
            }
        } );

        JButton btTudo = new JButton( "Marcar tudo" );
        ComponentesWeb.botao( btTudo, ComponentesWeb.Variante.SECUNDARIO, null, "Marca todas as opções visíveis" );
        btTudo.setBorder( BorderFactory.createEmptyBorder( 6, 14, 6, 14 ) );
        btTudo.addActionListener( e -> marcarVisiveis( true ) );
        JButton btNada = new JButton( "Limpar" );
        ComponentesWeb.botao( btNada, ComponentesWeb.Variante.SECUNDARIO, null, "Desmarca todas as opções visíveis" );
        btNada.setBorder( BorderFactory.createEmptyBorder( 6, 14, 6, 14 ) );
        btNada.addActionListener( e -> marcarVisiveis( false ) );

        // uma linha de ferramentas (passa a duas ou mais em janelas estreitas)
        JPanel campos = FormularioWeb.grelha( 200, 3,
                ComponentesWeb.campo( "Procurar opção", txtPesquisaOpcao ),
                ComponentesWeb.campo( "Perfil rápido", cmbPerfil ),
                ComponentesWeb.campo( "Copiar permissões de", cmbCopiar ) );
        JPanel botoes = ComponentesWeb.transparente( new FlowLayout( FlowLayout.RIGHT, 6, 0 ) );
        botoes.add( btTudo );
        botoes.add( btNada );
        JPanel mostrar = ComponentesWeb.transparente( new BorderLayout( 6, 0 ) );
        JLabel lbMostrar = FormularioWeb.dica( "Mostrar:" );
        mostrar.add( lbMostrar, BorderLayout.WEST );
        mostrar.add( FormularioWeb.pilulas( fTodas, fConcedidas, fPorConceder ), BorderLayout.CENTER );
        JPanel filtrosEBotoes = ComponentesWeb.transparente( new BorderLayout( 10, 0 ) );
        filtrosEBotoes.add( mostrar, BorderLayout.WEST );
        filtrosEBotoes.add( botoes, BorderLayout.EAST );
        JPanel ferramentas = FormularioWeb.pilha( 8, campos, filtrosEBotoes );
        txtPesquisaOpcao.setToolTipText( "Ex.: venda, inventário, SAF-T, caixa" );

        JComponent cartaoResumo = FormularioWeb.cartao( null, null,
                FormularioWeb.pilha( 10, resumoTopo, ferramentas ) );

        // ------------------------------------------------------------ cartões das opções
        grelha = FormularioWeb.grelha( 300, 3 );
        for ( Grupo g : PermissoesDados.catalogo() )
        {
            CartaoGrupo c = new CartaoGrupo( g );
            cartoes.add( c );
            grelha.add( c );
        }
        JLabel semResultados = FormularioWeb.dica( "Nenhuma opção corresponde à pesquisa." );
        semResultados.setVisible( false );
        semResultados.setName( "semResultados" );
        JPanel paginaOpcoes = ComponentesWeb.transparente( new BorderLayout( 0, 8 ) );
        paginaOpcoes.setBorder( BorderFactory.createEmptyBorder( 8, 2, 2, 2 ) );
        paginaOpcoes.add( semResultados, BorderLayout.NORTH );
        paginaOpcoes.add( grelha, BorderLayout.CENTER );
        this.semResultados = semResultados;

        // ------------------------------------------------------------ armazéns
        // sempre à vista, por baixo do utilizador escolhido (num separador passavam despercebidos)
        JPanel listaArmazens = ComponentesWeb.transparente( new GridLayout( 0, 1, 0, 0 ) );
        for ( Map.Entry<Integer, String> a : PermissoesDados.armazens().entrySet() )
        {
            JCheckBox cb = novaOpcao( a.getValue(), ComponentesWeb.CIANO );
            cb.setToolTipText( a.getValue() );
            armazens.put( a.getKey(), cb );
            listaArmazens.add( cb );
        }
        JPanel corpoArmazens = ComponentesWeb.transparente( new BorderLayout( 0, 4 ) );
        if ( armazens.isEmpty() )
        {
            corpoArmazens.add( FormularioWeb.dica( "Não há armazéns cadastrados." ), BorderLayout.CENTER );
        }
        else
        {
            JPanel encosto = ComponentesWeb.transparente( new BorderLayout() );
            encosto.add( listaArmazens, BorderLayout.NORTH );
            JScrollPane rolagemArmazens = ComponentesWeb.rolagemVertical( encosto );
            int altura = Math.min( listaArmazens.getPreferredSize().height, 5 * listaArmazens.getPreferredSize().height / armazens.size() );
            rolagemArmazens.setPreferredSize( new Dimension( 240, altura + 2 ) );
            corpoArmazens.add( rolagemArmazens, BorderLayout.CENTER );
            corpoArmazens.add( lbArmazens, BorderLayout.SOUTH );
        }
        ComponentesWeb.Cartao cartaoArmazens = new ComponentesWeb.Cartao( "Acesso aos armazéns", ComponentesWeb.CIANO, new BorderLayout() );
        cartaoArmazens.getCorpo().add( corpoArmazens, BorderLayout.CENTER );
        btArmazens.setFont( ComponentesWeb.fonte( Font.BOLD, 12f ) );
        btArmazens.setForeground( ComponentesWeb.CIANO );
        btArmazens.setContentAreaFilled( false );
        btArmazens.setBorderPainted( false );
        btArmazens.setFocusPainted( false );
        btArmazens.setBorder( BorderFactory.createEmptyBorder( 2, 4, 2, 4 ) );
        btArmazens.setCursor( Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) );
        btArmazens.setVisible( armazens.size() > 1 );
        btArmazens.addActionListener( e -> alternarArmazens() );
        cartaoArmazens.adicionarAccao( btArmazens );

        JPanel esquerda = ComponentesWeb.transparente( new BorderLayout( 0, 10 ) );
        esquerda.add( cartaoLista, BorderLayout.CENTER );
        esquerda.add( cartaoArmazens, BorderLayout.SOUTH );

        JScrollPane rolagemOpcoes = ComponentesWeb.rolagemVertical( paginaOpcoes );
        rolagemOpcoes.setPreferredSize( new Dimension( 760, 430 ) );

        JPanel direita = ComponentesWeb.transparente( new BorderLayout( 0, 10 ) );
        direita.add( cartaoResumo, BorderLayout.NORTH );
        direita.add( rolagemOpcoes, BorderLayout.CENTER );

        // ------------------------------------------------------------ acções
        FormularioWeb.botaoSalvar( btGravar, "Gravar as permissões (Ctrl+S)" );
        btGravar.addActionListener( e -> gravar() );
        JButton btRepor = new JButton( "Desfazer" );
        ComponentesWeb.botao( btRepor, ComponentesWeb.Variante.SECUNDARIO, null, "Volta ao que está gravado" );
        btRepor.addActionListener( e ->
        {
            if ( codigo > 0 )
            {
                carregarMarcacoes( originais, armazensOriginais );
            }
        } );
        JButton btFechar = new JButton( "Fechar" );
        FormularioWeb.botaoSair( btFechar, "Fechar" );
        btFechar.addActionListener( e -> fechar() );
        lbEstado.setFont( ComponentesWeb.fonte( Font.BOLD, 12.5f ) );

        FormularioWeb.montar( this,
                FormularioWeb.cabecalho( "Permissões", "O que cada utilizador pode abrir nos menus e em que armazéns trabalha", null ),
                FormularioWeb.listaEFormulario( esquerda, direita ),
                FormularioWeb.barraAccoes( lbEstado, btRepor, btGravar, btFechar ),
                "Permissões" );
        FormularioWeb.ajustar( this, 1366, 820, 820, 560 );

        getRootPane().registerKeyboardAction( e -> gravar(),
                KeyStroke.getKeyStroke( KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK ), JComponent.WHEN_IN_FOCUSED_WINDOW );

        recarregarLista();
        actualizarEstado();
        if ( !linhas.isEmpty() )
        {
            abrirUtilizador( linhas.get( 0 ) );
            seleccionarNaLista( linhas.get( 0 ).codigo );
        }
    }

    private final JLabel semResultados;

    private static JPanel rodapeBotao( JComponent b )
    {
        JPanel p = ComponentesWeb.transparente( new BorderLayout() );
        p.add( b, BorderLayout.SOUTH );
        return p;
    }

    // =====================================================================
    // LISTA DE UTILIZADORES
    // =====================================================================
    private void recarregarLista()
    {
        contagens = PermissoesDados.contagens();
        linhas = UtilizadoresDados.listar( false, txtPesquisaUtilizador.getText() );
        aCarregar = true;
        modelo.setRowCount( 0 );
        for ( Linha l : linhas )
        {
            Integer n = contagens.get( l.codigo );
            modelo.addRow( new Object[]
            {
                l, n == null ? 0 : n
            } );
        }
        aCarregar = false;
        seleccionarNaLista( codigo );
        actualizarCopiar();
    }

    private void seleccionarNaLista( int cod )
    {
        aCarregar = true;
        tabela.clearSelection();
        for ( int i = 0; i < linhas.size(); i++ )
        {
            if ( linhas.get( i ).codigo == cod && cod > 0 )
            {
                tabela.setRowSelectionInterval( i, i );
                tabela.scrollRectToVisible( tabela.getCellRect( i, 0, true ) );
                break;
            }
        }
        aCarregar = false;
    }

    private void actualizarCopiar()
    {
        aCarregar = true;
        cmbCopiar.removeAllItems();
        cmbCopiar.addItem( "Escolha um utilizador…" );
        for ( Linha l : UtilizadoresDados.listar( false, "" ) )
        {
            if ( l.codigo != codigo )
            {
                cmbCopiar.addItem( l );
            }
        }
        aCarregar = false;
    }

    // =====================================================================
    // UTILIZADOR ABERTO
    // =====================================================================
    private void abrirUtilizador( Linha l )
    {
        codigo = l.codigo;
        nomeUtilizador = l.nome;
        lbNome.setText( l.nome );
        lbCategoria.setText( ( l.categoria.isEmpty() ? "" : l.categoria + "  ·  " ) + l.userName );
        originais = PermissoesDados.permissoes( codigo );
        armazensOriginais = PermissoesDados.acessos( codigo );
        carregarMarcacoes( originais, armazensOriginais );
        actualizarCopiar();
    }

    private void carregarMarcacoes( Set<String> perms, Set<Integer> arms )
    {
        aCarregar = true;
        for ( Map.Entry<String, JCheckBox> e : opcoes.entrySet() )
        {
            e.getValue().setSelected( perms.contains( e.getKey() ) );
        }
        for ( Map.Entry<Integer, JCheckBox> e : armazens.entrySet() )
        {
            e.getValue().setSelected( arms.contains( e.getKey() ) );
        }
        aCarregar = false;
        mudou();
    }

    private Set<String> marcadas()
    {
        Set<String> s = new TreeSet<String>();
        for ( Map.Entry<String, JCheckBox> e : opcoes.entrySet() )
        {
            if ( e.getValue().isSelected() )
            {
                s.add( e.getKey() );
            }
        }
        return s;
    }

    private Set<Integer> armazensMarcados()
    {
        Set<Integer> s = new TreeSet<Integer>();
        for ( Map.Entry<Integer, JCheckBox> e : armazens.entrySet() )
        {
            if ( e.getValue().isSelected() )
            {
                s.add( e.getKey() );
            }
        }
        return s;
    }

    /** Há diferenças entre o ecrã e o que está gravado? */
    private boolean alterado()
    {
        if ( codigo <= 0 )
        {
            return false;
        }
        Set<String> doCatalogo = new TreeSet<String>( originais );
        doCatalogo.retainAll( opcoes.keySet() );
        return !doCatalogo.equals( marcadas() ) || !armazensOriginais.equals( armazensMarcados() );
    }

    /** Chamado a cada marcação: contadores, progresso, filtro e estado. */
    private void mudou()
    {
        if ( aCarregar )
        {
            return;
        }
        for ( CartaoGrupo c : cartoes )
        {
            c.actualizarContador();
        }
        int n = marcadas().size();
        progresso.definir( n, total );
        actualizarArmazens();
        if ( !fTodas.isSelected() )
        {
            filtrar();
        }
        actualizarEstado();
    }

    /** Aviso do cartão dos armazéns (sem nenhum, há vendas e relatórios que não abrem). */
    private void actualizarArmazens()
    {
        int n = armazensMarcados().size();
        btArmazens.setText( n == armazens.size() ? "Nenhum" : "Todos" );
        lbArmazens.setForeground( n == 0 ? new Color( 185, 28, 28 ) : ComponentesWeb.TEXTO_SUAVE );
        lbArmazens.setText( n == 0
                ? "<html>Sem armazém: há vendas e relatórios que<br>este utilizador não consegue abrir.</html>"
                : "<html>" + n + " de " + armazens.size() + " — só trabalha nos marcados.<br>&nbsp;</html>" );
    }

    private void alternarArmazens()
    {
        if ( codigo <= 0 )
        {
            return;
        }
        boolean marcar = armazensMarcados().size() < armazens.size();
        aCarregar = true;
        for ( JCheckBox cb : armazens.values() )
        {
            cb.setSelected( marcar );
        }
        aCarregar = false;
        mudou();
    }

    private void actualizarEstado()
    {
        boolean alt = alterado();
        btGravar.setEnabled( alt );
        if ( codigo <= 0 )
        {
            lbEstado.setForeground( ComponentesWeb.TEXTO_SUAVE );
            lbEstado.setText( "Escolha um utilizador na lista." );
        }
        else if ( alt )
        {
            lbEstado.setForeground( new Color( 194, 65, 12 ) );
            lbEstado.setText( "●  Alterações por gravar" );
        }
        else
        {
            lbEstado.setForeground( new Color( 21, 128, 61 ) );
            lbEstado.setText( "✔  Tudo gravado" );
        }
        setTitle( alt ? "Permissões *" : "Permissões" );
    }

    // =====================================================================
    // FILTRO, PERFIS E CÓPIA
    // =====================================================================
    private void filtrar()
    {
        String q = normalizar( txtPesquisaOpcao.getText() );
        boolean algum = false;
        for ( CartaoGrupo c : cartoes )
        {
            boolean grupoCorresponde = !q.isEmpty() && normalizar( c.grupo.titulo ).contains( q );
            int visiveis = 0;
            for ( Map.Entry<Item, JCheckBox> e : c.itens.entrySet() )
            {
                JCheckBox cb = e.getValue();
                boolean texto = q.isEmpty() || grupoCorresponde
                        || normalizar( e.getKey().rotulo ).contains( q ) || normalizar( e.getKey().descricao ).contains( q );
                boolean estado = fTodas.isSelected() || ( fConcedidas.isSelected() == cb.isSelected() );
                cb.setVisible( texto && estado );
                if ( texto && estado )
                {
                    visiveis++;
                }
            }
            c.setVisible( visiveis > 0 );
            algum |= visiveis > 0;
        }
        semResultados.setVisible( !algum );
        grelha.revalidate();
        grelha.repaint();
    }

    private static String normalizar( String s )
    {
        return java.text.Normalizer.normalize( s == null ? "" : s, java.text.Normalizer.Form.NFD )
                .replaceAll( "\\p{M}", "" ).toLowerCase().trim();
    }

    private void marcarVisiveis( boolean marcar )
    {
        if ( codigo <= 0 )
        {
            return;
        }
        aCarregar = true;
        for ( JCheckBox cb : opcoes.values() )
        {
            if ( cb.isVisible() )
            {
                cb.setSelected( marcar );
            }
        }
        aCarregar = false;
        mudou();
    }

    private void aplicarPerfil()
    {
        if ( aCarregar || cmbPerfil.getSelectedIndex() <= 0 )
        {
            return;
        }
        String perfil = String.valueOf( cmbPerfil.getSelectedItem() );
        if ( codigo > 0 )
        {
            aCarregar = true;
            for ( String d : PermissoesDados.perfis().get( perfil ) )
            {
                JCheckBox cb = opcoes.get( d );
                if ( cb != null )
                {
                    cb.setSelected( true );
                }
            }
            aCarregar = false;
            mudou();
        }
        aCarregar = true;
        cmbPerfil.setSelectedIndex( 0 );
        aCarregar = false;
    }

    private void copiarDe()
    {
        if ( aCarregar || codigo <= 0 || !( cmbCopiar.getSelectedItem() instanceof Linha ) )
        {
            return;
        }
        Linha outro = ( Linha ) cmbCopiar.getSelectedItem();
        if ( Mensagem.confirmar( this, Mensagem.Tipo.PERGUNTA, "Copiar permissões",
                "Marcar exactamente as mesmas opções e armazéns de «" + outro.nome + "»?\n"
                + "As marcações actuais de «" + nomeUtilizador + "» são substituídas (só ficam gravadas ao carregar em Gravar).",
                "Copiar", "Cancelar" ) )
        {
            carregarMarcacoes( PermissoesDados.permissoes( outro.codigo ), PermissoesDados.acessos( outro.codigo ) );
        }
        aCarregar = true;
        cmbCopiar.setSelectedIndex( 0 );
        aCarregar = false;
    }

    // =====================================================================
    // GRAVAR / SAIR
    // =====================================================================
    private void gravar()
    {
        if ( codigo <= 0 || !alterado() )
        {
            return;
        }
        Integer sessao = util.SessaoUtil.getCodUsuario();
        if ( sessao != null && sessao == codigo && originais.contains( "Permissao" ) && !marcadas().contains( "Permissao" ) )
        {
            if ( !Mensagem.confirmar( this, Mensagem.Tipo.AVISO, "Retirar o acesso às permissões",
                    "Está a retirar a si próprio a opção «Permissões».\nDepois de gravar já não poderá voltar a este ecrã.\n\nContinuar?",
                    "Gravar mesmo assim", "Cancelar" ) )
            {
                return;
            }
        }
        try
        {
            PermissoesDados.gravar( codigo, nomeUtilizador, marcadas(), armazensMarcados() );
            originais = PermissoesDados.permissoes( codigo );
            armazensOriginais = PermissoesDados.acessos( codigo );
            int manter = codigo;
            recarregarLista();
            seleccionarNaLista( manter );
            mudou();
            Mensagem.sucesso( this, "Permissões de «" + nomeUtilizador + "» gravadas.\n"
                    + "As alterações contam a partir da próxima vez que o utilizador abrir o menu." );
        }
        catch ( Exception ex )
        {
            ex.printStackTrace();
            Mensagem.erro( this, "Não foi possível gravar as permissões (nada foi alterado):\n" + ex.getMessage() );
        }
    }

    /** true se pode trocar de utilizador / fechar (sem alterações ou o operador aceitou perdê-las). */
    private boolean podeSairDoActual()
    {
        if ( !alterado() )
        {
            return true;
        }
        return Mensagem.confirmar( this, Mensagem.Tipo.AVISO, "Alterações por gravar",
                "As permissões de «" + nomeUtilizador + "» têm alterações que ainda não foram gravadas.\nDescartar essas alterações?",
                "Descartar", "Continuar a editar" );
    }

    private void fechar()
    {
        if ( podeSairDoActual() )
        {
            dispose();
        }
    }

    // =====================================================================
    // COMPONENTES
    // =====================================================================
    private JCheckBox novaOpcao( String texto, Color cor )
    {
        JCheckBox cb = new JCheckBox( texto );
        cb.setOpaque( false );
        cb.setFocusPainted( false );
        cb.setFont( ComponentesWeb.fonte( Font.PLAIN, 13f ) );
        cb.setForeground( ComponentesWeb.TEXTO );
        cb.setIcon( new Visto( cor, false ) );
        cb.setSelectedIcon( new Visto( cor, true ) );
        cb.setRolloverIcon( new Visto( cor, false, true ) );
        cb.setRolloverSelectedIcon( new Visto( cor, true, true ) );
        cb.setIconTextGap( 10 );
        cb.setBorder( BorderFactory.createEmptyBorder( 4, 2, 4, 2 ) );
        cb.setCursor( Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) );
        cb.addItemListener( e -> mudou() );
        return cb;
    }

    /** Cartão de uma área do menu: contador, "Todos" e as opções. */
    private final class CartaoGrupo extends ComponentesWeb.Cartao
    {
        final Grupo grupo;
        final Map<Item, JCheckBox> itens = new LinkedHashMap<Item, JCheckBox>();
        final JLabel contador = new JLabel();
        final JButton todos = new JButton( "Todos" );

        CartaoGrupo( Grupo g )
        {
            super( g.titulo, g.cor, new BorderLayout( 0, 6 ) );
            this.grupo = g;
            contador.setFont( ComponentesWeb.fonte( Font.BOLD, 11.5f ) );
            contador.setOpaque( true );
            contador.setBorder( BorderFactory.createEmptyBorder( 2, 8, 2, 8 ) );
            todos.setFont( ComponentesWeb.fonte( Font.BOLD, 12f ) );
            todos.setForeground( g.cor );
            todos.setContentAreaFilled( false );
            todos.setBorderPainted( false );
            todos.setFocusPainted( false );
            todos.setBorder( BorderFactory.createEmptyBorder( 2, 4, 2, 4 ) );
            todos.setCursor( Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) );
            todos.addActionListener( e -> alternarTodos() );
            adicionarAccao( contador );
            adicionarAccao( todos );

            JLabel desc = FormularioWeb.dica( g.descricao );
            JPanel lista = ComponentesWeb.transparente( new GridLayout( 0, 1, 0, 0 ) );
            for ( Item i : g.itens )
            {
                JCheckBox cb = novaOpcao( i.rotulo, g.cor );
                if ( !i.rotulo.equals( i.descricao ) )
                {
                    cb.setToolTipText( "Permissão: " + i.descricao );
                }
                itens.put( i, cb );
                opcoes.put( i.descricao, cb );
                lista.add( cb );
            }
            // as opções ficam com a sua altura (num cartão mais baixo que o vizinho não se esticam)
            JPanel topo = ComponentesWeb.transparente( new BorderLayout( 0, 6 ) );
            topo.add( desc, BorderLayout.NORTH );
            topo.add( lista, BorderLayout.CENTER );
            getCorpo().add( topo, BorderLayout.NORTH );
            actualizarContador();
        }

        void alternarTodos()
        {
            if ( codigo <= 0 )
            {
                return;
            }
            boolean marcar = false;
            for ( JCheckBox cb : itens.values() )
            {
                if ( cb.isVisible() && !cb.isSelected() )
                {
                    marcar = true;
                }
            }
            aCarregar = true;
            for ( JCheckBox cb : itens.values() )
            {
                if ( cb.isVisible() )
                {
                    cb.setSelected( marcar );
                }
            }
            aCarregar = false;
            mudou();
        }

        void actualizarContador()
        {
            int n = 0;
            for ( JCheckBox cb : itens.values() )
            {
                if ( cb.isSelected() )
                {
                    n++;
                }
            }
            contador.setText( n + " / " + itens.size() );
            boolean cheio = n == itens.size();
            contador.setBackground( n == 0 ? new Color( 241, 245, 249 ) : ComponentesWeb.mistura( grupo.cor, Color.WHITE, 0.85 ) );
            contador.setForeground( n == 0 ? ComponentesWeb.TEXTO_SUAVE : grupo.cor.darker() );
            todos.setText( cheio ? "Nenhum" : "Todos" );
            todos.setToolTipText( cheio ? "Desmarcar todas as opções de " + grupo.titulo : "Marcar todas as opções de " + grupo.titulo );
        }
    }

    /** Caixa de marcação arredondada, com a cor da área. */
    private static final class Visto implements Icon
    {
        private final Color cor;
        private final boolean marcado, realce;

        Visto( Color cor, boolean marcado )
        {
            this( cor, marcado, false );
        }

        Visto( Color cor, boolean marcado, boolean realce )
        {
            this.cor = cor;
            this.marcado = marcado;
            this.realce = realce;
        }

        @Override
        public void paintIcon( Component c, Graphics g, int x, int y )
        {
            Graphics2D g2 = ( Graphics2D ) g.create();
            g2.setRenderingHint( RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON );
            g2.setRenderingHint( RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE );
            int s = 18;
            if ( marcado )
            {
                g2.setColor( realce ? cor.darker() : cor );
                g2.fillRoundRect( x, y, s, s, 6, 6 );
                g2.setColor( Color.WHITE );
                g2.setStroke( new java.awt.BasicStroke( 2.2f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND ) );
                g2.drawPolyline( new int[]
                {
                    x + 4, x + 8, x + 14
                }, new int[]
                {
                    y + 9, y + 13, y + 5
                }, 3 );
            }
            else
            {
                g2.setColor( realce ? ComponentesWeb.mistura( cor, Color.WHITE, 0.9 ) : Color.WHITE );
                g2.fillRoundRect( x, y, s, s, 6, 6 );
                g2.setColor( realce ? cor : new Color( 176, 190, 208 ) );
                g2.setStroke( new java.awt.BasicStroke( 1.4f ) );
                g2.drawRoundRect( x, y, s - 1, s - 1, 6, 6 );
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth()
        {
            return 18;
        }

        @Override
        public int getIconHeight()
        {
            return 18;
        }
    }

    /** Barra "N de M opções". */
    private static final class Progresso extends JComponent
    {
        private int n, total;

        void definir( int n, int total )
        {
            this.n = n;
            this.total = total;
            repaint();
        }

        @Override
        protected void paintComponent( Graphics g )
        {
            Graphics2D g2 = ( Graphics2D ) g.create();
            g2.setRenderingHint( RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON );
            g2.setRenderingHint( RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON );
            int w = getWidth() - 2;
            g2.setFont( ComponentesWeb.fonte( Font.BOLD, 13f ) );
            g2.setColor( ComponentesWeb.TEXTO );
            String s = n + " de " + total + " opções";
            g2.drawString( s, w - g2.getFontMetrics().stringWidth( s ), 16 );
            int y = 26, h = 10;
            g2.setColor( new Color( 226, 232, 240 ) );
            g2.fillRoundRect( 0, y, w, h, h, h );
            if ( total > 0 && n > 0 )
            {
                g2.setColor( ComponentesWeb.VERDE );
                g2.fillRoundRect( 0, y, Math.max( h, w * n / total ), h, h, h );
            }
            g2.dispose();
        }
    }

    /** Nome e categoria em duas linhas. */
    private static final class RendererUtilizador extends DefaultTableCellRenderer
    {
        @Override
        public Component getTableCellRendererComponent( JTable t, Object v, boolean sel, boolean foco, int r, int c )
        {
            Linha l = ( Linha ) v;
            String cor = sel ? "#ffffff" : "#64748b";
            super.getTableCellRendererComponent( t, "<html><nobr><b>" + esc( l.nome ) + "</b></nobr><br><nobr><span style='color:" + cor + "'>"
                    + esc( l.categoria ) + ( l.userName.isEmpty() ? "" : "  ·  " + esc( l.userName ) ) + "</span></nobr></html>",
                    sel, false, r, c );
            setBorder( BorderFactory.createEmptyBorder( 0, 10, 0, 4 ) );
            setFont( ComponentesWeb.fonte( Font.PLAIN, 13f ) );
            if ( !sel )
            {
                setBackground( r % 2 == 0 ? Color.WHITE : new Color( 248, 250, 252 ) );
                setForeground( ComponentesWeb.TEXTO );
            }
            return this;
        }

        private static String esc( String s )
        {
            return s == null ? "" : s.replace( "&", "&amp;" ).replace( "<", "&lt;" );
        }
    }

    /** Nº de opções concedidas, como uma pastilha. */
    private final class RendererContagem extends DefaultTableCellRenderer
    {
        private int n;
        private boolean sel;

        @Override
        public Component getTableCellRendererComponent( JTable t, Object v, boolean sel, boolean foco, int r, int c )
        {
            super.getTableCellRendererComponent( t, "", sel, false, r, c );
            this.n = v instanceof Integer ? ( Integer ) v : 0;
            this.sel = sel;
            if ( !sel )
            {
                setBackground( r % 2 == 0 ? Color.WHITE : new Color( 248, 250, 252 ) );
            }
            setToolTipText( n + " de " + total + " opções concedidas" );
            return this;
        }

        @Override
        protected void paintComponent( Graphics g )
        {
            super.paintComponent( g );
            Graphics2D g2 = ( Graphics2D ) g.create();
            g2.setRenderingHint( RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON );
            g2.setRenderingHint( RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON );
            String s = n == 0 ? "nenhuma" : String.valueOf( n );
            g2.setFont( ComponentesWeb.fonte( Font.BOLD, 11.5f ) );
            int w = g2.getFontMetrics().stringWidth( s ) + 16, h = 22;
            int x = getWidth() - w - 10, y = ( getHeight() - h ) / 2;
            g2.setColor( sel ? new Color( 255, 255, 255, 60 ) : n == 0 ? new Color( 254, 226, 226 ) : new Color( 220, 252, 231 ) );
            g2.fillRoundRect( x, y, w, h, h, h );
            g2.setColor( sel ? Color.WHITE : n == 0 ? new Color( 185, 28, 28 ) : new Color( 21, 128, 61 ) );
            g2.drawString( s, x + 8, y + ( h + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent() ) / 2 );
            g2.dispose();
        }
    }

    private static final class Mudanca implements DocumentListener
    {
        private final Runnable r;

        Mudanca( Runnable r )
        {
            this.r = r;
        }

        @Override
        public void insertUpdate( DocumentEvent e )
        {
            SwingUtilities.invokeLater( r );
        }

        @Override
        public void removeUpdate( DocumentEvent e )
        {
            SwingUtilities.invokeLater( r );
        }

        @Override
        public void changedUpdate( DocumentEvent e )
        {
        }
    }
}
