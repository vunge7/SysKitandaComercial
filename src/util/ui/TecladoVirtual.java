package util.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.beans.PropertyChangeListener;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.text.JTextComponent;

/**
 * Teclado no ecrã para computadores tácteis (sem rato nem teclado).
 *
 * A janela NÃO recebe o foco: as teclas escrevem no último campo de texto que
 * teve o foco (JTextField, JPasswordField, JTextArea...). Enter dispara a
 * acção do campo (como o Enter do teclado físico), "Seguinte" passa ao campo
 * seguinte. Arrasta-se pela barra de cima.
 *
 * Uso: {@code TecladoVirtual.alternar(janela, campoInicial)} num botão.
 */
public final class TecladoVirtual extends JDialog
{

    // ---- cores (paleta do login / MenuWeb) ----
    private static final Color FUNDO_A = new Color(14, 32, 58);
    private static final Color FUNDO_B = new Color(5, 18, 36);
    private static final Color TECLA = new Color(250, 250, 252);
    private static final Color TECLA_FIM = new Color(226, 231, 240);
    private static final Color TECLA_ESPECIAL = new Color(62, 84, 116);
    private static final Color TECLA_ESPECIAL_FIM = new Color(44, 63, 92);
    private static final Color TECLA_ACTIVA = MenuWeb.DOURADO;
    private static final Color TEXTO_TECLA = new Color(18, 32, 52);

    private enum Modo
    {
        LETRAS, SIMBOLOS, ACENTOS
    }

    private static TecladoVirtual instancia;

    private JTextComponent alvo;
    private Modo modo = Modo.LETRAS;
    private boolean maiusculas;
    private boolean fixarMaiusculas;
    private long ultimoShift;
    private final JPanel teclas = new JPanel( new GridLayout( 0, 1, 0, 7 ) );
    private final PropertyChangeListener seguidorFoco = e ->
    {
        Object novo = e.getNewValue();
        if ( novo instanceof JTextComponent && ( ( JTextComponent ) novo ).isEditable() )
        {
            alvo = ( JTextComponent ) novo;
        }
    };

    private TecladoVirtual( Window dono )
    {
        super( dono );
        setUndecorated( true );
        setFocusableWindowState( false );   // não tira o foco ao campo
        setAutoRequestFocus( false );
        setAlwaysOnTop( true );
        setBackground( new Color( 0, 0, 0, 0 ) );

        JPanel raiz = new JPanel( new BorderLayout( 0, 8 ) )
        {
            @Override
            protected void paintComponent( Graphics g )
            {
                Graphics2D g2 = suave( g );
                g2.setPaint( new GradientPaint( 0, 0, FUNDO_A, 0, getHeight(), FUNDO_B ) );
                g2.fill( new RoundRectangle2D.Float( 0, 0, getWidth(), getHeight(), 26, 26 ) );
                g2.setColor( new Color( 255, 255, 255, 30 ) );
                g2.draw( new RoundRectangle2D.Float( 0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 26, 26 ) );
                g2.dispose();
            }
        };
        raiz.setOpaque( false );
        raiz.setBorder( BorderFactory.createEmptyBorder( 8, 14, 14, 14 ) );
        raiz.add( criarBarra(), BorderLayout.NORTH );
        teclas.setOpaque( false );
        raiz.add( teclas, BorderLayout.CENTER );
        setContentPane( raiz );

        montarTeclas();
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addPropertyChangeListener( "permanentFocusOwner", seguidorFoco );
    }

    // =====================================================================
    // API
    // =====================================================================
    /** Mostra o teclado (ou esconde, se já estiver aberto). */
    public static void alternar( Component origem, JTextComponent campoInicial )
    {
        if ( instancia != null && instancia.isShowing() )
        {
            instancia.setVisible( false );
            return;
        }
        mostrar( origem, campoInicial );
    }

    public static void mostrar( Component origem, JTextComponent campoInicial )
    {
        Window dono = origem instanceof Window ? ( Window ) origem : SwingUtilities.getWindowAncestor( origem );
        if ( instancia == null || instancia.getOwner() != dono || !instancia.isDisplayable() )
        {
            if ( instancia != null )
            {
                instancia.fechar();
            }
            instancia = new TecladoVirtual( dono );
        }
        Component focado = KeyboardFocusManager.getCurrentKeyboardFocusManager().getPermanentFocusOwner();
        if ( focado instanceof JTextComponent && SwingUtilities.getWindowAncestor( focado ) == dono )
        {
            instancia.alvo = ( JTextComponent ) focado;
        }
        else if ( campoInicial != null )
        {
            instancia.alvo = campoInicial;
            campoInicial.requestFocusInWindow();
        }
        instancia.posicionar( dono );
        instancia.setVisible( true );
    }

    /**
     * Botão "Teclado" (secundário, com ícone) para pôr na barra de acções de
     * um formulário: abre/fecha o teclado sobre a janela onde estiver.
     */
    public static javax.swing.JButton botao( final JTextComponent campoInicial )
    {
        final javax.swing.JButton b = new javax.swing.JButton();
        ComponentesWeb.botao( b, ComponentesWeb.Variante.SECUNDARIO, null,
                "Abrir ou fechar o teclado no ecrã (computadores tácteis)" );
        b.setIcon( new Icone() );
        b.setText( "Teclado" );
        b.setIconTextGap( 8 );
        b.setFocusable( false );   // o campo activo continua com o foco
        b.addActionListener( e -> alternar( b, campoInicial ) );
        return b;
    }

    /** Ícone de teclado desenhado (a letra do Windows não o tem). */
    public static final class Icone implements javax.swing.Icon
    {

        @Override
        public void paintIcon( Component c, Graphics g, int x, int y )
        {
            Graphics2D g2 = suave( g );
            g2.translate( x, y );
            g2.setColor( MenuWeb.AZUL_NOITE );
            g2.setStroke( new BasicStroke( 1.6f ) );
            g2.drawRoundRect( 1, 4, 22, 14, 4, 4 );
            for ( int linha = 0; linha < 2; linha++ )
            {
                for ( int col = 0; col < 5; col++ )
                {
                    g2.fillRect( 4 + col * 4, 7 + linha * 3, 2, 2 );
                }
            }
            g2.fillRoundRect( 7, 14, 10, 2, 2, 2 );
            g2.dispose();
        }

        @Override
        public int getIconWidth()
        {
            return 24;
        }

        @Override
        public int getIconHeight()
        {
            return 22;
        }
    }

    public static void esconder()
    {
        if ( instancia != null )
        {
            instancia.setVisible( false );
        }
    }

    private void fechar()
    {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().removePropertyChangeListener( "permanentFocusOwner", seguidorFoco );
        dispose();
    }

    @Override
    public void dispose()
    {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().removePropertyChangeListener( "permanentFocusOwner", seguidorFoco );
        if ( instancia == this )
        {
            instancia = null;
        }
        super.dispose();
    }

    /** Em baixo, ao centro do ecrã onde está a janela. */
    private void posicionar( Window dono )
    {
        Rectangle ecra = ( dono != null ? dono.getGraphicsConfiguration() : getGraphicsConfiguration() ).getBounds();
        Insets margens = getToolkit().getScreenInsets( dono != null ? dono.getGraphicsConfiguration() : getGraphicsConfiguration() );
        int largura = Math.min( ecra.width - 20, 1120 );
        int altura = Math.min( ( int ) ( largura * 0.36 ), ( int ) ( ecra.height * 0.46 ) );
        setSize( largura, altura );
        setLocation( ecra.x + ( ecra.width - largura ) / 2, ecra.y + ecra.height - margens.bottom - altura - 8 );
    }

    // =====================================================================
    // Barra de cima: título, arrastar, fechar
    // =====================================================================
    private JComponent criarBarra()
    {
        JPanel barra = new JPanel( new BorderLayout() );
        barra.setOpaque( false );
        barra.setPreferredSize( new Dimension( 10, 34 ) );

        JComponent pega = new JComponent()
        {
            @Override
            protected void paintComponent( Graphics g )
            {
                Graphics2D g2 = suave( g );
                g2.setFont( EstiloUI.FONTE_NEGRITO.deriveFont( 13f ) );
                g2.setColor( MenuWeb.DOURADO_CLARO );
                String titulo = "TECLADO";
                g2.drawString( titulo, 4, getHeight() / 2 + 5 );
                // pega de arrastar ao centro
                g2.setColor( new Color( 255, 255, 255, 70 ) );
                int w = 64;
                g2.fillRoundRect( ( getWidth() - w ) / 2, getHeight() / 2 - 3, w, 6, 6, 6 );
                g2.dispose();
            }
        };
        pega.setCursor( Cursor.getPredefinedCursor( Cursor.MOVE_CURSOR ) );
        MouseAdapter arrastar = new MouseAdapter()
        {
            private Point inicio;

            @Override
            public void mousePressed( MouseEvent e )
            {
                inicio = e.getLocationOnScreen();
                inicio.translate( -getX(), -getY() );
            }

            @Override
            public void mouseDragged( MouseEvent e )
            {
                if ( inicio != null )
                {
                    Point p = e.getLocationOnScreen();
                    setLocation( p.x - inicio.x, p.y - inicio.y );
                }
            }
        };
        pega.addMouseListener( arrastar );
        pega.addMouseMotionListener( arrastar );
        barra.add( pega, BorderLayout.CENTER );

        Tecla fechar = new Tecla( "Fechar  ✕", Tipo.FECHAR, () -> setVisible( false ) );
        fechar.setPreferredSize( new Dimension( 112, 30 ) );
        fechar.tamanhoLetra = 13f;
        barra.add( fechar, BorderLayout.EAST );
        return barra;
    }

    // =====================================================================
    // Disposição das teclas
    // =====================================================================
    private void montarTeclas()
    {
        teclas.removeAll();
        switch ( modo )
        {
            case SIMBOLOS:
                linha( "1 2 3 4 5 6 7 8 9 0", true );
                linha( "@ # $ % & * ( ) / \\", false );
                linhaComTeclas( new Tecla( "ABC", Tipo.ESPECIAL, () -> trocarModo( Modo.LETRAS ) ), 1.5,
                        "- _ + = ! ? ; : ' \"", null, 0 );
                linhaFinal();
                break;
            case ACENTOS:
                linha( "á à â ã é ê í ó ô õ", true );
                linha( "ú ü ç ñ º ª € « » ´", false );
                linhaComTeclas( turno(), 1.5, "Á Â Ã É Ê Í Ó Ô Õ Ú", null, 0 );
                linhaFinal();
                break;
            default:
                linha( "1 2 3 4 5 6 7 8 9 0", true );
                linha( "q w e r t y u i o p", false );
                linhaComTeclas( null, 0.5, "a s d f g h j k l ç", null, 0 );
                linhaComTeclas( turno(), 1.5, "z x c v b n m , . -", null, 0 );
                linhaFinal();
                break;
        }
        teclas.revalidate();
        teclas.repaint();
    }

    private Tecla turno()
    {
        Tecla t = new Tecla( fixarMaiusculas ? "⇪" : "⇧", Tipo.ESPECIAL, this::carregarShift );
        t.activa = maiusculas;
        t.tamanhoLetra = 24f;
        return t;
    }

    /** Linha de caracteres; com apagar no fim se pedido. */
    private void linha( String caracteres, boolean comApagar )
    {
        Tecla apagar = null;
        if ( comApagar )
        {
            apagar = new Tecla( "⌫", Tipo.ESPECIAL, this::apagar );
            apagar.repetir = true;
            apagar.tamanhoLetra = 22f;
        }
        linhaComTeclas( null, 0, caracteres, apagar, 1.6 );
    }

    private void linhaComTeclas( Tecla antes, double pesoAntes, String caracteres, Tecla depois, double pesoDepois )
    {
        JPanel l = novaLinha();
        GridBagConstraints g = restricao();
        if ( antes != null )
        {
            g.weightx = pesoAntes;
            l.add( antes, g );
        }
        else if ( pesoAntes > 0 )
        {
            g.weightx = pesoAntes;
            l.add( espaco(), g );
        }
        for ( String c : caracteres.split( " " ) )
        {
            final String base = c;
            String mostrar = maiusculas && modo != Modo.SIMBOLOS ? base.toUpperCase( new java.util.Locale( "pt" ) ) : base;
            g.weightx = 1;
            l.add( new Tecla( mostrar, Tipo.NORMAL, () -> escreverLetra( base ) ), g );
        }
        if ( depois != null )
        {
            g.weightx = pesoDepois;
            l.add( depois, g );
        }
        else if ( antes != null || pesoAntes > 0 )
        {
            g.weightx = pesoAntes;
            l.add( espaco(), g );
        }
        teclas.add( l );
    }

    private void linhaFinal()
    {
        JPanel l = novaLinha();
        GridBagConstraints g = restricao();

        g.weightx = 1.4;
        l.add( new Tecla( modo == Modo.SIMBOLOS ? "ABC" : "?123", Tipo.ESPECIAL,
                () -> trocarModo( modo == Modo.SIMBOLOS ? Modo.LETRAS : Modo.SIMBOLOS ) ), g );
        g.weightx = 1.2;
        l.add( new Tecla( modo == Modo.ACENTOS ? "ABC" : "áé", Tipo.ESPECIAL,
                () -> trocarModo( modo == Modo.ACENTOS ? Modo.LETRAS : Modo.ACENTOS ) ), g );
        g.weightx = 1;
        l.add( new Tecla( "@", Tipo.NORMAL, () -> escrever( "@" ) ), g );
        g.weightx = 4.6;
        Tecla espaco = new Tecla( "espaço", Tipo.NORMAL, () -> escrever( " " ) );
        espaco.tamanhoLetra = 15f;
        l.add( espaco, g );
        g.weightx = 1;
        Tecla esq = new Tecla( "◀", Tipo.ESPECIAL, () -> moverCursor( -1 ) );
        esq.repetir = true;
        l.add( esq, g );
        Tecla dir = new Tecla( "▶", Tipo.ESPECIAL, () -> moverCursor( 1 ) );
        dir.repetir = true;
        l.add( dir, g );
        g.weightx = 1.8;
        Tecla seguinte = new Tecla( "Seguinte ⇥", Tipo.ESPECIAL, this::campoSeguinte );
        seguinte.tamanhoLetra = 15f;
        l.add( seguinte, g );
        g.weightx = 2.0;
        Tecla entrar = new Tecla( "Entrar ↵", Tipo.ENTRAR, this::enter );
        entrar.tamanhoLetra = 16f;
        l.add( entrar, g );
        teclas.add( l );
    }

    private static JPanel novaLinha()
    {
        JPanel l = new JPanel( new GridBagLayout() );
        l.setOpaque( false );
        return l;
    }

    private static GridBagConstraints restricao()
    {
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.weighty = 1;
        g.insets = new Insets( 0, 3, 0, 3 );
        return g;
    }

    private static JComponent espaco()
    {
        JPanel p = new JPanel();
        p.setOpaque( false );
        p.setPreferredSize( new Dimension( 1, 1 ) );
        return p;
    }

    // =====================================================================
    // Acções
    // =====================================================================
    private void trocarModo( Modo novo )
    {
        modo = novo;
        montarTeclas();
    }

    private void carregarShift()
    {
        long agora = System.currentTimeMillis();
        if ( fixarMaiusculas )
        {
            fixarMaiusculas = false;
            maiusculas = false;
        }
        else if ( maiusculas && agora - ultimoShift < 450 )
        {
            fixarMaiusculas = true;   // dois toques rápidos: fixa as maiúsculas
        }
        else
        {
            maiusculas = !maiusculas;
        }
        ultimoShift = agora;
        montarTeclas();
    }

    private void escreverLetra( String base )
    {
        String s = maiusculas && modo != Modo.SIMBOLOS ? base.toUpperCase( new java.util.Locale( "pt" ) ) : base;
        escrever( s );
        if ( maiusculas && !fixarMaiusculas && Character.isLetter( base.charAt( 0 ) ) )
        {
            maiusculas = false;
            montarTeclas();
        }
    }

    private JTextComponent alvoValido()
    {
        if ( alvo == null || !alvo.isShowing() || !alvo.isEditable() || !alvo.isEnabled() )
        {
            return null;
        }
        if ( !alvo.isFocusOwner() )
        {
            alvo.requestFocusInWindow();
        }
        return alvo;
    }

    /**
     * Escreve como o teclado físico: KEY_PRESSED, KEY_TYPED e KEY_RELEASED
     * para o campo. Assim as pesquisas que filtram em keyPressed/keyReleased
     * (clientes, produtos, utilizadores...) reagem como se se tivesse escrito.
     */
    private void escrever( String s )
    {
        JTextComponent t = alvoValido();
        if ( t == null )
        {
            return;
        }
        for ( char c : s.toCharArray() )
        {
            int codigo = KeyEvent.getExtendedKeyCodeForChar( c );
            long agora = System.currentTimeMillis();
            t.dispatchEvent( new KeyEvent( t, KeyEvent.KEY_PRESSED, agora, 0, codigo, c ) );
            t.dispatchEvent( new KeyEvent( t, KeyEvent.KEY_TYPED, agora, 0, KeyEvent.VK_UNDEFINED, c ) );
            t.dispatchEvent( new KeyEvent( t, KeyEvent.KEY_RELEASED, agora, 0, codigo, c ) );
        }
    }

    /** Tecla de controlo (apagar, setas, Enter) como o teclado físico. */
    private void teclaControlo( JTextComponent t, int codigo, char caracter )
    {
        long agora = System.currentTimeMillis();
        t.dispatchEvent( new KeyEvent( t, KeyEvent.KEY_PRESSED, agora, 0, codigo, caracter ) );
        if ( caracter != KeyEvent.CHAR_UNDEFINED )
        {
            t.dispatchEvent( new KeyEvent( t, KeyEvent.KEY_TYPED, agora, 0, KeyEvent.VK_UNDEFINED, caracter ) );
        }
        t.dispatchEvent( new KeyEvent( t, KeyEvent.KEY_RELEASED, agora, 0, codigo, caracter ) );
    }

    private void apagar()
    {
        JTextComponent t = alvoValido();
        if ( t != null )
        {
            teclaControlo( t, KeyEvent.VK_BACK_SPACE, (char) 8 );
        }
    }

    private void moverCursor( int passo )
    {
        JTextComponent t = alvoValido();
        if ( t != null )
        {
            teclaControlo( t, passo < 0 ? KeyEvent.VK_LEFT : KeyEvent.VK_RIGHT, KeyEvent.CHAR_UNDEFINED );
        }
    }

    private void campoSeguinte()
    {
        JTextComponent t = alvoValido();
        if ( t != null )
        {
            t.transferFocus();
        }
    }

    /** Enter: como o Enter do teclado (no login, o Enter na senha entra no sistema). */
    private void enter()
    {
        JTextComponent t = alvoValido();
        if ( t != null )
        {
            teclaControlo( t, KeyEvent.VK_ENTER, (char) 10 );
        }
    }

    // =====================================================================
    // Tecla desenhada
    // =====================================================================
    private enum Tipo
    {
        NORMAL, ESPECIAL, ENTRAR, FECHAR
    }

    private static Graphics2D suave( Graphics g )
    {
        Graphics2D g2 = ( Graphics2D ) g.create();
        g2.setRenderingHint( RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON );
        g2.setRenderingHint( RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON );
        return g2;
    }

    private static final class Tecla extends JComponent
    {

        private final String texto;
        private final Tipo tipo;
        private final Runnable accao;
        private boolean premida;
        boolean activa;
        boolean repetir;
        float tamanhoLetra = 21f;
        private Timer repeticao;

        Tecla( String texto, Tipo tipo, Runnable accao )
        {
            this.texto = texto;
            this.tipo = tipo;
            this.accao = accao;
            setPreferredSize( new Dimension( 56, 54 ) );
            setMinimumSize( new Dimension( 20, 20 ) );
            setCursor( Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) );
            addMouseListener( new MouseAdapter()
            {
                @Override
                public void mousePressed( MouseEvent e )
                {
                    premida = true;
                    repaint();
                    if ( repetir )
                    {
                        accao.run();
                        repeticao = new Timer( 70, ev -> accao.run() );
                        repeticao.setInitialDelay( 450 );
                        repeticao.start();
                    }
                }

                @Override
                public void mouseReleased( MouseEvent e )
                {
                    boolean dentro = contains( e.getPoint() );
                    premida = false;
                    repaint();
                    if ( repeticao != null )
                    {
                        repeticao.stop();
                        repeticao = null;
                    }
                    else if ( dentro )
                    {
                        accao.run();
                    }
                }

                @Override
                public void mouseExited( MouseEvent e )
                {
                    if ( premida && repeticao != null )
                    {
                        repeticao.stop();
                        repeticao = null;
                    }
                }
            } );
        }

        @Override
        protected void paintComponent( Graphics g )
        {
            Graphics2D g2 = suave( g );
            int w = getWidth(), h = getHeight();
            int desce = premida ? 2 : 0;
            float arco = Math.min( 16, h * 0.3f );

            Color a, b, letra;
            switch ( tipo )
            {
                case ENTRAR:
                    a = MenuWeb.DOURADO_CLARO;
                    b = MenuWeb.DOURADO;
                    letra = MenuWeb.AZUL_NOITE;
                    break;
                case FECHAR:
                    a = new Color( 205, 70, 60 );
                    b = new Color( 170, 40, 35 );
                    letra = Color.WHITE;
                    break;
                case ESPECIAL:
                    a = activa ? TECLA_ACTIVA.brighter() : TECLA_ESPECIAL;
                    b = activa ? TECLA_ACTIVA : TECLA_ESPECIAL_FIM;
                    letra = activa ? MenuWeb.AZUL_NOITE : Color.WHITE;
                    break;
                default:
                    a = TECLA;
                    b = TECLA_FIM;
                    letra = TEXTO_TECLA;
            }
            if ( premida )
            {
                a = a.darker();
                b = b.darker();
            }
            // sombra
            if ( !premida )
            {
                g2.setColor( new Color( 0, 0, 0, 90 ) );
                g2.fill( new RoundRectangle2D.Float( 1, 3, w - 2, h - 3, arco, arco ) );
            }
            g2.setPaint( new GradientPaint( 0, desce, a, 0, h, b ) );
            g2.fill( new RoundRectangle2D.Float( 1, desce, w - 2, h - 3, arco, arco ) );
            g2.setColor( new Color( 255, 255, 255, premida ? 20 : 70 ) );
            g2.setStroke( new BasicStroke( 1f ) );
            g2.draw( new RoundRectangle2D.Float( 1.5f, desce + 0.5f, w - 3, h - 4, arco, arco ) );

            float tam = Math.max( 10f, Math.min( tamanhoLetra, h * 0.42f ) );
            Font f = ( tipo == Tipo.NORMAL && texto.length() == 1 ? EstiloUI.FONTE : EstiloUI.FONTE_NEGRITO ).deriveFont( tam );
            // símbolos (⌫ ⇧ ◀ ▶) que a fonte do sistema não tenha
            if ( f.canDisplayUpTo( texto ) != -1 )
            {
                f = new Font( "Segoe UI Symbol", Font.BOLD, Math.round( tam ) );
            }
            g2.setFont( f );
            FontMetrics fm = g2.getFontMetrics();
            String s = texto;
            while ( fm.stringWidth( s ) > w - 8 && s.length() > 1 )
            {
                s = s.substring( 0, s.length() - 1 );
            }
            g2.setColor( letra );
            g2.drawString( s, ( w - fm.stringWidth( s ) ) / 2, desce + ( h - 3 - fm.getHeight() ) / 2 + fm.getAscent() );
            g2.dispose();
        }
    }
}
