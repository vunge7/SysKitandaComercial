package comercial.lavandaria;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import util.ui.ComponentesWeb;
import util.ui.EstiloUI;

/**
 * Mostra no ecrã, no mesmo instante em que vão para a impressora, as
 * etiquetas das peças tal como saem, em Lavandaria → Etiquetas das peças
 * ("Imprimir 3 etiquetas de exemplo"; na Recolha não, pedido de 2026-12-14): desenha à escala
 * os MESMOS bytes ESC/POS que o programa envia — letra larga/negrito, avanço
 * de cada linha (LF = 1/6", ESC J = linhas compactas) e os cortes (GS V).
 * Janela não modal: o operador continua a trabalhar.
 */
public final class PreVisualizacaoEtiquetas
{

    /** Píxeis por milímetro no ecrã. */
    private static final double PX = 4.2;
    private static final double LARGURA_MM = 76;
    private static final double ALTURA_LETRA_MM = 3.1;

    private static JDialog aberta;

    private PreVisualizacaoEtiquetas()
    {
    }

    /** Uma linha impressa: posição (mm desde o início do trabalho), estilo ESC !, texto. */
    private static final class Impressa
    {
        final double y;
        final int estilo;
        final String texto;

        Impressa( double y, int estilo, String texto )
        {
            this.y = y;
            this.estilo = estilo;
            this.texto = texto;
        }
    }

    /**
     * Mostra as etiquetas destas peças com a configuração indicada. Nunca lança
     * excepções: a pré-visualização não pode atrapalhar a impressão.
     *
     * @param aviso texto opcional no topo (ex.: impressora não encontrada)
     */
    public static void mostrar( List<Map<String, ?>> pecas, EtiquetasTexto.Config c, String titulo, String aviso )
    {
        try
        {
            final byte[] dados = EtiquetasTexto.montar( pecas, c );
            final int unidade = EtiquetasTexto.unidade( c );
            final int colunas = c.colunas;
            final double lamina = c.linhasLamina * 25.4 / 6;
            SwingUtilities.invokeLater( () -> abrir( dados, unidade, colunas, lamina, pecas.size(), titulo, aviso ) );
        }
        catch ( Throwable e )
        {
            e.printStackTrace();
        }
    }

    private static void abrir( byte[] dados, int unidade, int colunas, double lamina, int n, String titulo, String aviso )
    {
        // ---- interpretar os bytes (como a impressora)
        List<Impressa> linhas = new ArrayList<Impressa>();
        List<Double> cortes = new ArrayList<Double>();
        Charset pc860 = Charset.isSupported( "IBM860" ) ? Charset.forName( "IBM860" ) : Charset.forName( "ISO-8859-1" );
        StringBuilder cur = new StringBuilder();
        int estilo = 0, estiloLinha = 0;
        double y = 0;
        for ( int i = 0; i < dados.length; i++ )
        {
            int x = dados[ i ] & 0xff;
            if ( x == 0x1B && i + 1 < dados.length )
            {
                int cmd = dados[ i + 1 ];
                if ( cmd == '!' )
                {
                    estilo = dados[ i + 2 ];
                    if ( cur.length() == 0 )
                    {
                        estiloLinha = estilo;
                    }
                    i += 2;
                }
                else if ( cmd == 'J' )
                {
                    if ( cur.length() > 0 )
                    {
                        linhas.add( new Impressa( y, estiloLinha, cur.toString() ) );
                        cur.setLength( 0 );
                        estiloLinha = estilo;
                    }
                    y += ( dados[ i + 2 ] & 0xff ) * 25.4 / unidade;
                    i += 2;
                }
                else if ( cmd == 't' || cmd == 'M' || cmd == 'G' || cmd == 'E' )
                {
                    i += 2;   // comandos com 1 parâmetro: tabela, fonte, impressão dupla, negrito
                }
                else
                {
                    i += 1;   // ESC @, ESC 2
                }
            }
            else if ( x == 0x1D && i + 1 < dados.length && dados[ i + 1 ] == 'V' )
            {
                cortes.add( y );
                i += 2;
            }
            else if ( x == 0x0A )
            {
                if ( cur.length() > 0 )
                {
                    linhas.add( new Impressa( y, estiloLinha, cur.toString() ) );
                }
                cur.setLength( 0 );
                estiloLinha = estilo;
                y += 25.4 / 6;
            }
            else
            {
                cur.append( new String( new byte[]
                {
                    ( byte ) x
                }, pc860 ) );
            }
        }

        // ---- desenho: a tira começa com o espaço da lâmina; cada corte separa uma etiqueta
        final List<double[]> pedacos = new ArrayList<double[]>();
        double ini = 0, total = 0;
        for ( double corte : cortes )
        {
            pedacos.add( new double[]
            {
                ini, corte
            } );
            total += corte - ini;
            ini = corte;
        }
        final double totalMm = total;
        final int gap = 14, margem = 70, larg = ( int ) ( LARGURA_MM * PX );
        int alt = 16;
        for ( double[] p : pedacos )
        {
            alt += ( int ) ( ( p[ 1 ] - p[ 0 ] ) * PX ) + gap;
        }
        final int alturaTotal = alt;
        JComponent papel = new JComponent()
        {
            @Override
            protected void paintComponent( Graphics g0 )
            {
                Graphics2D g = ( Graphics2D ) g0.create();
                g.setRenderingHint( RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON );
                g.setColor( new Color( 226, 232, 240 ) );
                g.fillRect( 0, 0, getWidth(), getHeight() );
                double cw = larg * 0.94 / colunas;
                double topo = 16;
                int k = 0;
                for ( double[] p : pedacos )
                {
                    k++;
                    int h = ( int ) ( ( p[ 1 ] - p[ 0 ] ) * PX );
                    g.setColor( Color.WHITE );
                    g.fillRect( margem, ( int ) topo, larg, h );
                    if ( k == 1 && lamina > 0 )
                    {
                        g.setColor( new Color( 241, 241, 241 ) );
                        g.fillRect( margem, ( int ) topo, larg, ( int ) Math.min( h, lamina * PX ) );
                        g.setColor( Color.GRAY );
                        g.setFont( EstiloUI.FONTE.deriveFont( Font.ITALIC, 11f ) );
                        g.drawString( "espaço da lâmina", margem + 8, ( int ) topo + 14 );
                    }
                    g.setColor( new Color( 180, 186, 196 ) );
                    g.setStroke( new BasicStroke( 1f ) );
                    g.drawRect( margem, ( int ) topo, larg, h );
                    for ( Impressa l : linhas )
                    {
                        double py = lamina + l.y;   // linha impressa na cabeça = lâmina abaixo do último corte
                        if ( py < p[ 0 ] || py >= p[ 1 ] )
                        {
                            continue;
                        }
                        boolean negrito = ( l.estilo & 0x08 ) != 0, largo = ( l.estilo & 0x20 ) != 0;
                        Font f = new Font( Font.MONOSPACED, negrito ? Font.BOLD : Font.PLAIN, ( int ) Math.round( ALTURA_LETRA_MM * PX * 0.95 ) );
                        FontMetrics fm = g.getFontMetrics( f );
                        double esc = ( largo ? 2 * cw : cw ) / Math.max( 1, fm.charWidth( 'M' ) );
                        Graphics2D g2 = ( Graphics2D ) g.create();
                        g2.translate( margem + larg * 0.03, topo + ( py - p[ 0 ] + ALTURA_LETRA_MM * 0.95 ) * PX );
                        g2.scale( esc, 1 );
                        g2.setFont( f );
                        g2.setColor( Color.BLACK );
                        g2.drawString( l.texto, 0, 0 );
                        g2.dispose();
                    }
                    g.setColor( new Color( 30, 41, 59 ) );
                    g.setFont( EstiloUI.FONTE_NEGRITO.deriveFont( 12f ) );
                    g.drawString( String.format( "%.0f mm", p[ 1 ] - p[ 0 ] ), 12, ( int ) ( topo + h / 2 + 4 ) );
                    g.setColor( new Color( 220, 38, 38 ) );
                    g.setStroke( new BasicStroke( 1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]
                    {
                        6, 4
                    }, 0 ) );
                    g.drawLine( margem - 10, ( int ) topo + h, margem + larg + 10, ( int ) topo + h );
                    g.setFont( EstiloUI.FONTE.deriveFont( 11f ) );
                    g.drawString( "corte " + k, margem + larg + 14, ( int ) topo + h + 4 );
                    topo += h + gap;
                }
                g.dispose();
            }
        };
        papel.setPreferredSize( new Dimension( margem + larg + 80, alturaTotal ) );

        if ( aberta != null )
        {
            aberta.dispose();   // só uma de cada vez: a da última impressão
        }
        JDialog d = new JDialog( ( java.awt.Frame ) null, "Etiquetas impressas", false );
        aberta = d;
        d.setModalExclusionType( java.awt.Dialog.ModalExclusionType.APPLICATION_EXCLUDE );   // usável com o formulário (modal) aberto
        JPanel raiz = new JPanel( new BorderLayout( 0, 8 ) );
        raiz.setBorder( BorderFactory.createEmptyBorder( 10, 12, 10, 12 ) );
        String html = "<html><b>" + titulo + "</b> · " + n + " etiqueta(s) · papel: " + String.format( "%.0f", totalMm )
                + " mm (" + String.format( "%.0f", Math.max( 0, totalMm - lamina ) ) + " mm sem a lâmina)"
                + ( aviso == null ? "" : "<br><font color='#b45309'>" + aviso + "</font>" ) + "</html>";
        JLabel cab = new JLabel( html );
        cab.setFont( EstiloUI.FONTE.deriveFont( 13f ) );
        raiz.add( cab, BorderLayout.NORTH );
        JScrollPane sp = new JScrollPane( papel );
        sp.getVerticalScrollBar().setUnitIncrement( 24 );
        sp.setBorder( BorderFactory.createLineBorder( new Color( 203, 213, 225 ) ) );
        raiz.add( sp, BorderLayout.CENTER );
        JButton fechar = new JButton( "Fechar" );
        ComponentesWeb.botao( fechar, ComponentesWeb.Variante.SECUNDARIO, null, "Fechar a pré-visualização" );
        fechar.addActionListener( e -> d.dispose() );
        JPanel rod = new JPanel( new BorderLayout() );
        rod.setOpaque( false );
        rod.add( fechar, BorderLayout.EAST );
        raiz.add( rod, BorderLayout.SOUTH );
        d.setContentPane( raiz );
        java.awt.Rectangle ecra = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        d.setSize( papel.getPreferredSize().width + 60, Math.min( ecra.height - 40, alturaTotal + 130 ) );
        // canto direito do ecrã, para não tapar a recolha
        d.setLocation( ecra.x + ecra.width - d.getWidth() - 10, ecra.y + 20 );
        d.setVisible( true );
    }
}
