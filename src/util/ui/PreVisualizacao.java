package util.ui;

import java.awt.Frame;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;

/**
 * Pré-visualização dos documentos emitidos nos pontos de venda (factura,
 * factura-recibo, recibo, notas, pedidos, recolhas, mesas), pedido de
 * 2026-12-14:
 * <ul>
 * <li>documento impresso directamente (A6, A6 com vírgula, SA7...): sai na
 * impressora e a pré-visualização fica MINIMIZADA, na barra de tarefas, para
 * não tapar o ecrã de venda; passados SEGUNDOS_ATE_FECHAR fecha-se sempre
 * sozinha, para não acumular janelas (2026-12-24);</li>
 * <li>documento sem impressão directa (S_A6, A4, proforma, recibo...): a
 * pré-visualização aparece normalmente, porque é por ela que se imprime; fecha-se
 * quando se processa o documento seguinte.</li>
 * </ul>
 * Os relatórios abertos de propósito não usam isto.
 */
public final class PreVisualizacao
{

    /** A última pré-visualização criada neste fio de execução (a do documento que se vai imprimir). */
    private static final ThreadLocal<WeakReference<Frame>> ULTIMA = new ThreadLocal<>();

    /** Tempo que a pré-visualização de um documento já impresso fica aberta. */
    private static final int SEGUNDOS_ATE_FECHAR = 5;

    /** Documentos emitidos com menos deste intervalo são da mesma operação. */
    private static final long MESMA_OPERACAO_MS = 5000;

    /** Pré-visualizações por fechar e o momento (ms) em que foram criadas. */
    private static final Map<Frame, Long> ABERTAS = new WeakHashMap<>();

    private PreVisualizacao()
    {
    }

    /** Chamar logo depois de criar o visualizador do ponto de venda. */
    public static void pontoDeVenda( final Frame visualizador )
    {
        ULTIMA.set( visualizador == null ? null : new WeakReference<>( visualizador ) );
        if ( visualizador != null )
        {
            fecharAnteriores( visualizador );
        }
    }

    /**
     * Imprime directamente (em vez de JasperPrintManager.printReport) e mostra a
     * pré-visualização desse documento minimizada, que depois se fecha sozinha.
     * Se a impressão foi cancelada, só se fecha com o documento seguinte.
     */
    public static boolean imprimir( JasperPrint documento, boolean comDialogo ) throws JRException
    {
        boolean impresso = JasperPrintManager.printReport( documento, comDialogo );
        WeakReference<Frame> r = ULTIMA.get();
        Frame visualizador = r == null ? null : r.get();
        if ( visualizador != null )
        {
            minimizada( visualizador );
            visualizador.setVisible( true );
            if ( impresso )
            {
                fecharDepois( visualizador, SEGUNDOS_ATE_FECHAR * 1000 );
            }
        }
        return impresso;
    }

    /** Fecha a janela passado esse tempo, esteja ou não minimizada. */
    static void fecharDepois( final Frame visualizador, int milissegundos )
    {
        Timer fechar = new Timer( milissegundos, e -> visualizador.dispose() );
        fechar.setRepeats( false );
        fechar.start();
    }

    /**
     * Fecha as pré-visualizações dos documentos anteriores. As criadas há menos de
     * MESMA_OPERACAO_MS ficam: uma só operação pode emitir mais de um documento.
     */
    private static void fecharAnteriores( Frame nova )
    {
        final List<Frame> aFechar = new ArrayList<>();
        long agora = System.nanoTime() / 1000000L;
        synchronized ( ABERTAS )
        {
            for ( Iterator<Map.Entry<Frame, Long>> it = ABERTAS.entrySet().iterator(); it.hasNext(); )
            {
                Map.Entry<Frame, Long> aberta = it.next();
                if ( agora - aberta.getValue() >= MESMA_OPERACAO_MS )
                {
                    aFechar.add( aberta.getKey() );
                    it.remove();
                }
            }
            ABERTAS.put( nova, agora );
        }
        SwingUtilities.invokeLater( () -> aFechar.forEach( Frame::dispose ) );
    }

    /** Abre o visualizador já minimizado (chamar antes do setVisible(true)). */
    public static void minimizada( final Frame visualizador )
    {
        if ( visualizador == null )
        {
            return;
        }
        visualizador.setExtendedState( Frame.ICONIFIED );
        visualizador.addWindowListener( new WindowAdapter()
        {
            @Override
            public void windowOpened( WindowEvent e )
            {
                // há sistemas que ignoram o estado pedido antes de a janela aparecer
                visualizador.setExtendedState( Frame.ICONIFIED );
                visualizador.removeWindowListener( this );
            }
        } );
    }
}
