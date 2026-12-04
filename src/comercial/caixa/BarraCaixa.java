package comercial.caixa;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import util.BDConexao;
import util.ui.ComponentesWeb;
import util.ui.EstiloUI;

/**
 * Caixa do utilizador em qualquer ponto de venda (Venda POS, Gestão de Mesas,
 * Venda Expresso, Front Office): estado "Caixa aberto / fechado" e os botões
 * Abertura de caixa (verde) e Fecho de caixa (laranja, para não se confundir
 * com o Sair). Com o caixa fechado, os botões de cobrar dados ficam
 * desligados. O estado é o de util.MetodosUtil.verificarCaixa (o mesmo da
 * Venda e da Recolha) e volta a ler-se sempre que a janela fica activa.
 *
 * Substitui a dependência dos botões estáticos do RootVisao
 * (btn_abertura_dia_root), que nem sempre existe.
 */
public final class BarraCaixa extends JPanel
{

    private final int idUser;
    private final String area;
    private final boolean touch;
    private final JButton btAbrir = new JButton( "Abertura de caixa" );
    private final JButton btFechar = new JButton( "Fecho de caixa" );
    private final Estado estado;
    private final List<AbstractButton> cobrar = new ArrayList<AbstractButton>();
    private Consumer<Boolean> aoMudar;
    private Boolean aberto;

    /**
     * @param area   o nome que vai no talão do fecho ("POS", "Mesas", "Expresso"...)
     * @param escuro true sobre um cabeçalho escuro (texto claro)
     * @param cobrar botões que só funcionam com o caixa aberto (cobrar, finalizar...)
     */
    public BarraCaixa( int idUser, String area, boolean touch, boolean escuro, AbstractButton... cobrar )
    {
        super( new FlowLayout( FlowLayout.RIGHT, 8, 0 ) );
        setOpaque( false );
        this.idUser = idUser;
        this.area = area;
        this.touch = touch;
        this.estado = new Estado( escuro );
        if ( cobrar != null )
        {
            this.cobrar.addAll( Arrays.asList( cobrar ) );
        }
        ComponentesWeb.botao( btAbrir, ComponentesWeb.Variante.SUCESSO, null, "Abrir o caixa (fundo de maneio) para poder cobrar" );
        ComponentesWeb.botao( btFechar, ComponentesWeb.Variante.AVISO, null, "Contar o dinheiro e fechar o caixa" );
        btAbrir.addActionListener( e -> abrir() );
        btFechar.addActionListener( e -> fechar() );
        add( estado );
        add( btAbrir );
        add( btFechar );
    }

    /** Também avisa quem precisar (ex.: mostrar uma mensagem na venda). */
    public BarraCaixa aoMudar( Consumer<Boolean> c )
    {
        this.aoMudar = c;
        return this;
    }

    /** Mais botões a ligar / desligar com o caixa. */
    public void juntarCobrar( AbstractButton... b )
    {
        cobrar.addAll( Arrays.asList( b ) );
        if ( aberto != null )
        {
            aplicar( aberto );
        }
    }

    /** Lê o caixa sempre que a janela fica activa (ex.: depois de fechar outro ecrã). */
    public BarraCaixa seguirJanela( Window w )
    {
        w.addWindowListener( new WindowAdapter()
        {
            @Override
            public void windowActivated( WindowEvent e )
            {
                verificar();
            }

            @Override
            public void windowOpened( WindowEvent e )
            {
                verificar();
            }
        } );
        return this;
    }

    public boolean aberto()
    {
        return Boolean.TRUE.equals( aberto );
    }

    /** Lê o estado do caixa do utilizador e liga / desliga os botões. */
    public void verificar()
    {
        boolean a;
        try
        {
            comercial.controller.CaixasController cc = new comercial.controller.CaixasController( BDConexao.getInstancia() );
            util.MetodosUtil.verificarCaixa( cc, idUser, btAbrir, btFechar );
            a = btFechar.isEnabled();
        }
        catch ( Exception ex )
        {
            System.err.println( "[BarraCaixa] " + ex.getMessage() );
            return;
        }
        aplicar( a );
    }

    private void aplicar( boolean a )
    {
        boolean mudou = aberto == null || aberto != a;
        aberto = a;
        estado.setAberto( a );
        for ( AbstractButton b : cobrar )
        {
            if ( b != null )
            {
                b.setEnabled( a );
                if ( !a )
                {
                    b.setToolTipText( "Abra o caixa para poder cobrar" );
                }
            }
        }
        if ( mudou && aoMudar != null )
        {
            aoMudar.accept( a );
        }
    }

    private Window janela()
    {
        return SwingUtilities.getWindowAncestor( this );
    }

    private void abrir()
    {
        if ( AberturaCaixaWeb.abrir( janela(), idUser, touch ) )
        {
            verificar();
        }
    }

    private void fechar()
    {
        FechoCaixaWeb.mostrar( janela(), idUser, area, touch );
        verificar();
    }

    /**
     * Para os ecrãs de venda antigos (sem layout web): põe uma faixa branca no
     * topo da janela com a barra do caixa, à volta do conteúdo que já existe, e
     * passa a ler o caixa sempre que a janela fica activa.
     */
    public static BarraCaixa anexarNoTopo( javax.swing.JFrame janela, int idUser, String area, boolean touch, AbstractButton... cobrar )
    {
        BarraCaixa barra = new BarraCaixa( idUser, area, touch, false, cobrar );
        java.awt.Container antigo = janela.getContentPane();
        JPanel faixa = new JPanel( new java.awt.BorderLayout( 12, 0 ) );
        faixa.setBackground( Color.WHITE );
        faixa.setBorder( javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder( 0, 0, 1, 0, ComponentesWeb.LINHA ),
                javax.swing.BorderFactory.createEmptyBorder( 3, 14, 3, 10 ) ) );
        javax.swing.JLabel dica = new javax.swing.JLabel( "Caixa de " + area + ": abra o caixa antes de cobrar e feche-o no fim do turno." );
        dica.setFont( EstiloUI.FONTE.deriveFont( 12.5f ) );
        dica.setForeground( ComponentesWeb.TEXTO_SUAVE );
        faixa.add( dica, java.awt.BorderLayout.CENTER );
        faixa.add( barra, java.awt.BorderLayout.EAST );
        JPanel novo = new JPanel( new java.awt.BorderLayout() );
        novo.add( faixa, java.awt.BorderLayout.NORTH );
        // o conteúdo antigo desliza se a faixa o empurrar para fora do ecrã (1366x768)
        javax.swing.JScrollPane rolagem = EstiloUI.adaptavel( antigo );
        novo.add( rolagem, java.awt.BorderLayout.CENTER );
        janela.setContentPane( novo );
        barra.seguirJanela( janela );
        return barra;
    }

    /** "CAIXA  ● Aberto" em pílula verde / vermelha. */
    private static final class Estado extends JComponent
    {
        private final boolean escuro;
        private Boolean aberto;

        Estado( boolean escuro )
        {
            this.escuro = escuro;
            setPreferredSize( new Dimension( 150, 34 ) );
        }

        void setAberto( boolean a )
        {
            aberto = a;
            setToolTipText( a ? "O seu caixa está aberto: pode cobrar" : "Abra o caixa para poder cobrar" );
            repaint();
        }

        @Override
        protected void paintComponent( Graphics g )
        {
            Graphics2D g2 = ComponentesWeb.suave( g );
            int h = getHeight();
            g2.setFont( EstiloUI.FONTE_NEGRITO.deriveFont( 12f ) );
            FontMetrics f = g2.getFontMetrics();
            String rot = "CAIXA";
            int yTexto = ( h + f.getAscent() - f.getDescent() ) / 2;
            g2.setColor( escuro ? new Color( 214, 226, 243 ) : ComponentesWeb.TEXTO_SUAVE );
            g2.drawString( rot, 0, yTexto );
            int x = f.stringWidth( rot ) + 8;
            String t = aberto == null ? "a verificar…" : aberto ? "Aberto" : "Fechado";
            Color c = aberto == null ? ComponentesWeb.TEXTO_SUAVE : aberto ? ComponentesWeb.VERDE : ComponentesWeb.VERMELHO;
            int ph = 26, py = ( h - ph ) / 2, pw = f.stringWidth( t ) + 34;
            g2.setColor( ComponentesWeb.mistura( c, Color.WHITE, 0.86 ) );
            g2.fillRoundRect( x, py, pw, ph, ph, ph );
            g2.setColor( c );
            g2.fillOval( x + 11, ( h - 8 ) / 2, 8, 8 );
            if ( Boolean.TRUE.equals( aberto ) )
            {
                g2.setColor( ComponentesWeb.mistura( c, Color.WHITE, 0.55 ) );
                g2.setStroke( new BasicStroke( 1.4f ) );
                g2.drawOval( x + 8, ( h - 14 ) / 2, 14, 14 );
            }
            g2.setColor( c.darker() );
            g2.drawString( t, x + 25, yTexto );
            g2.dispose();
        }
    }
}
