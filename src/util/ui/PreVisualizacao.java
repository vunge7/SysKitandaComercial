package util.ui;

import java.awt.Frame;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.ref.WeakReference;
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
 * não tapar o ecrã de venda;</li>
 * <li>documento sem impressão directa (S_A6, A4, proforma, recibo...): a
 * pré-visualização aparece normalmente, porque é por ela que se imprime.</li>
 * </ul>
 * Os relatórios abertos de propósito não usam isto.
 */
public final class PreVisualizacao
{

    /** A última pré-visualização criada neste fio de execução (a do documento que se vai imprimir). */
    private static final ThreadLocal<WeakReference<Frame>> ULTIMA = new ThreadLocal<>();

    private PreVisualizacao()
    {
    }

    /** Chamar logo depois de criar o visualizador do ponto de venda. */
    public static void pontoDeVenda( final Frame visualizador )
    {
        ULTIMA.set( visualizador == null ? null : new WeakReference<>( visualizador ) );
    }

    /**
     * Imprime directamente (em vez de JasperPrintManager.printReport) e mostra a
     * pré-visualização desse documento minimizada.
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
        }
        return impresso;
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
