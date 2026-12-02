package comercial.lavandaria;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import javax.print.Doc;
import javax.print.DocFlavor;
import javax.print.DocPrintJob;
import javax.print.PrintService;
import javax.print.SimpleDoc;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.JobName;

/**
 * Etiquetas das peças em TEXTO da própria impressora (ESC/POS), todas num só
 * trabalho, com o corte entre peças feito no sítio certo.
 *
 * Porquê: na impressora de talões a lâmina fica ACIMA da cabeça de impressão
 * (na Epson TM-U220 uns 2,5–3 cm). Um trabalho por peça (corte no fim de cada
 * um) deixa esse pedaço em branco no topo de TODAS as etiquetas — e o papel
 * das etiquetas (resiste à máquina de lavar) é caro.
 *
 * Aqui as etiquetas seguem coladas, separadas por {@link #LINHAS_ENTRE}
 * linhas em branco, e a ordem de corte (GS V 1, sem avançar papel) é enviada
 * no meio da etiqueta SEGUINTE: no momento em que o espaço entre as duas
 * chega à lâmina, ou seja, {@code linhasLamina} linhas depois. O branco da
 * lâmina aparece só uma vez por recolha (no topo da primeira etiqueta).
 *
 * A distância lâmina–cabeça (em linhas) varia com o modelo: afina-se com o
 * {@link #testeCorte(PrintService) teste de corte} (Lavandaria → Etiquetas das
 * peças) e fica em "etiquetas.properties" na pasta do programa.
 */
public final class EtiquetasTexto
{

    static final String FICHEIRO = "etiquetas.properties";

    /** Linhas em branco entre etiquetas: o corte cai entre a 1.ª e a 2.ª. */
    static final int LINHAS_ENTRE = 2;

    /** Linhas numeradas do teste de corte. */
    static final int LINHAS_TESTE = 20;

    private static final byte ESC = 0x1B, GS = 0x1D, LF = 0x0A;

    // ESC ! n
    private static final int NORMAL = 0, NEGRITO = 0x08, LARGO = 0x20;

    private EtiquetasTexto()
    {
    }

    // =====================================================================
    // CONFIGURAÇÃO
    // =====================================================================
    public static final class Config
    {
        /** "texto" (ESC/POS, um só trabalho) ou "jasper" (um trabalho por peça, como antes). */
        public String modo = "texto";
        /** Caracteres por linha (TM-U220 em papel de 76 mm: 33 a 40; térmica de 80 mm: 42 a 48). */
        public int colunas = 33;
        /** Distância da lâmina à cabeça de impressão, em linhas (ver testeCorte). */
        public int linhasLamina = 7;

        public boolean texto()
        {
            return !"jasper".equalsIgnoreCase( modo );
        }
    }

    public static Config ler()
    {
        Config c = new Config();
        File f = new File( FICHEIRO );
        if ( !f.exists() )
        {
            return c;
        }
        Properties p = new Properties();
        try ( InputStream in = new FileInputStream( f ) )
        {
            p.load( in );
            c.modo = p.getProperty( "modo", c.modo ).trim();
            c.colunas = inteiro( p.getProperty( "colunas" ), c.colunas, 20, 64 );
            c.linhasLamina = inteiro( p.getProperty( "linhas_lamina" ), c.linhasLamina, 0, 40 );
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
        return c;
    }

    public static void gravar( Config c ) throws Exception
    {
        Properties p = new Properties();
        p.setProperty( "modo", c.texto() ? "texto" : "jasper" );
        p.setProperty( "colunas", String.valueOf( c.colunas ) );
        p.setProperty( "linhas_lamina", String.valueOf( c.linhasLamina ) );
        try ( OutputStream out = new FileOutputStream( FICHEIRO ) )
        {
            p.store( out, "Etiquetas das pecas da lavandaria (Lavandaria > Etiquetas das pecas)" );
        }
    }

    private static int inteiro( String s, int omissao, int min, int max )
    {
        try
        {
            return Math.max( min, Math.min( max, Integer.parseInt( s.trim() ) ) );
        }
        catch ( Exception e )
        {
            return omissao;
        }
    }

    // =====================================================================
    // IMPRESSÃO
    // =====================================================================
    /** A impressora aceita bytes em bruto (é o caso dos drivers de talões no Windows)? */
    static boolean aceitaTexto( PrintService s )
    {
        return s != null && s.isDocFlavorSupported( DocFlavor.BYTE_ARRAY.AUTOSENSE );
    }

    /** Todas as etiquetas num só trabalho, com os cortes entre peças. */
    static void imprimir( List<Map<String, ?>> pecas, PrintService servico, Config c, String trabalho ) throws Exception
    {
        enviarBytes( servico, montar( pecas, c ), trabalho );
    }

    public static void testeCorte( PrintService servico ) throws Exception
    {
        enviarBytes( servico, montarTeste( ler() ), "Teste de corte das etiquetas" );
    }

    static void enviarBytes( PrintService servico, byte[] dados, String trabalho ) throws Exception
    {
        DocPrintJob job = servico.createPrintJob();
        PrintRequestAttributeSet pedido = new HashPrintRequestAttributeSet();
        pedido.add( new JobName( trabalho, null ) );
        Doc doc = new SimpleDoc( dados, DocFlavor.BYTE_ARRAY.AUTOSENSE, null );
        job.print( doc, pedido );
    }

    // =====================================================================
    // COMPOSIÇÃO (ESC/POS)
    // =====================================================================
    /** Uma linha impressa: estilo ESC ! e texto. */
    static final class Linha
    {
        final int estilo;
        final String texto;

        Linha( int estilo, String texto )
        {
            this.estilo = estilo;
            this.texto = texto;
        }
    }

    /** O conteúdo de uma etiqueta, linha a linha (sem as linhas em branco à volta). */
    static List<Linha> etiqueta( Map<String, ?> p, int totalPecas, int colunas )
    {
        List<Linha> l = new ArrayList<Linha>();

        String doc = texto( p.get( "cod_fact" ) );
        String peca = "Peça " + texto( p.get( "posicao" ) ) + "/" + totalPecas;
        Object entrega = p.get( "data_entrega" );
        String data = entrega instanceof java.util.Date ? "Entrega " + new SimpleDateFormat( "dd/MM" ).format( ( java.util.Date ) entrega ) : "";
        String esq = doc + "  " + peca;
        if ( esq.length() + 1 + data.length() <= colunas )
        {
            l.add( new Linha( NEGRITO, lados( esq, data, colunas ) ) );
        }
        else
        {
            l.add( new Linha( NEGRITO, corta( doc, colunas ) ) );
            l.add( new Linha( NEGRITO, lados( peca, data, colunas ) ) );
        }

        // a peça, em letra larga (metade das colunas), até 2 linhas
        for ( String s : partir( texto( p.get( "designacao" ) ), colunas / 2, 2 ) )
        {
            l.add( new Linha( NEGRITO | LARGO, s ) );
        }
        String pai = texto( p.get( "designacao_pai" ) );
        if ( !pai.isEmpty() )
        {
            l.add( new Linha( NORMAL, corta( "de: " + pai, colunas ) ) );
        }
        for ( String s : partir( texto( p.get( "obs" ) ), colunas, 2 ) )
        {
            l.add( new Linha( NORMAL, s ) );
        }

        String cliente = texto( p.get( "nome_cliente" ) );
        String tel = texto( p.get( "telefone_cliente" ) );
        String linhaCliente = tel.isEmpty() ? cliente : cliente + " - " + tel;
        if ( linhaCliente.length() > colunas && !tel.isEmpty() )
        {
            linhaCliente = corta( cliente, colunas - tel.length() - 3 ) + " - " + tel;
        }
        l.add( new Linha( NEGRITO, corta( linhaCliente, colunas ) ) );
        String usuario = texto( p.get( "usuario" ) );
        if ( !usuario.isEmpty() )
        {
            l.add( new Linha( NORMAL, corta( "Recebido por " + usuario, colunas ) ) );
        }
        return l;
    }

    /**
     * O trabalho inteiro: etiquetas seguidas e, para cada fronteira entre
     * duas, a ordem de corte {@code linhasLamina} linhas depois dela.
     */
    static byte[] montar( List<Map<String, ?>> pecas, Config c ) throws Exception
    {
        List<Linha> fluxo = new ArrayList<Linha>();
        List<Integer> cortes = new ArrayList<Integer>();   // após quantas linhas impressas se corta
        for ( int i = 0; i < pecas.size(); i++ )
        {
            fluxo.addAll( etiqueta( pecas.get( i ), pecas.size(), c.colunas ) );
            // fronteira: a meio das linhas em branco (depois da última, só uma)
            fluxo.add( new Linha( NORMAL, "" ) );
            cortes.add( fluxo.size() + c.linhasLamina );
            if ( i < pecas.size() - 1 )
            {
                for ( int b = 1; b < LINHAS_ENTRE; b++ )
                {
                    fluxo.add( new Linha( NORMAL, "" ) );
                }
            }
        }
        return codificar( fluxo, cortes );
    }

    /**
     * Teste de corte: linhas numeradas e um corte logo a seguir à última, sem
     * avançar. O último número que fica INTEIRO no papel cortado diz a
     * distância: linhas da lâmina = {@value #LINHAS_TESTE} − esse número.
     */
    static byte[] montarTeste( Config c ) throws Exception
    {
        List<Linha> fluxo = new ArrayList<Linha>();
        fluxo.add( new Linha( NEGRITO, corta( "TESTE DE CORTE - ETIQUETAS", c.colunas ) ) );
        fluxo.add( new Linha( NORMAL, corta( "Veja o ultimo numero inteiro", c.colunas ) ) );
        fluxo.add( new Linha( NORMAL, corta( "deste papel e escreva-o no", c.colunas ) ) );
        fluxo.add( new Linha( NORMAL, corta( "programa.", c.colunas ) ) );
        for ( int n = 1; n <= LINHAS_TESTE; n++ )
        {
            String num = ( n < 10 ? "0" : "" ) + n;
            fluxo.add( new Linha( NEGRITO, lados( num + " " + repetir( '-', 8 ), num, c.colunas ) ) );
        }
        List<Integer> cortes = new ArrayList<Integer>();
        cortes.add( fluxo.size() );               // corta já (o resto fica na máquina)
        cortes.add( fluxo.size() + 30 );          // e solta o resto mais abaixo
        return codificar( fluxo, cortes );
    }

    /** Linhas → bytes; acrescenta linhas em branco até ao último corte. */
    private static byte[] codificar( List<Linha> fluxo, List<Integer> cortes ) throws Exception
    {
        Charset pc860 = Charset.isSupported( "IBM860" ) ? Charset.forName( "IBM860" ) : null;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write( new byte[]
        {
            ESC, '@',            // inicializar
            ESC, 't', 3,         // tabela PC860 (português)
            ESC, '2'             // espaçamento de linha normal (1/6")
        } );
        int ultimo = 0;
        for ( int corte : cortes )
        {
            ultimo = Math.max( ultimo, corte );
        }
        int estiloActual = -1;
        int impressas = 0;
        int proximo = 0;
        // cortes com 0 linhas (lâmina = 0) logo no início
        while ( proximo < cortes.size() && cortes.get( proximo ) <= 0 )
        {
            cortar( out );
            proximo++;
        }
        for ( int i = 0; i < Math.max( fluxo.size(), ultimo ); i++ )
        {
            Linha l = i < fluxo.size() ? fluxo.get( i ) : new Linha( NORMAL, "" );
            if ( l.estilo != estiloActual )
            {
                out.write( new byte[]
                {
                    ESC, '!', ( byte ) l.estilo
                } );
                estiloActual = l.estilo;
            }
            out.write( bytes( l.texto, pc860 ) );
            out.write( LF );
            impressas++;
            while ( proximo < cortes.size() && cortes.get( proximo ) <= impressas )
            {
                cortar( out );
                proximo++;
            }
        }
        out.write( new byte[]
        {
            ESC, '!', 0
        } );
        return out.toByteArray();
    }

    /** GS V 1: corte parcial SEM avançar o papel. */
    private static void cortar( ByteArrayOutputStream out )
    {
        out.write( GS );
        out.write( 'V' );
        out.write( 1 );
    }

    private static byte[] bytes( String s, Charset pc860 )
    {
        if ( pc860 != null && pc860.newEncoder().canEncode( s ) )
        {
            return s.getBytes( pc860 );
        }
        // sem PC860 (ou caracteres fora dela): sem acentos
        String simples = Normalizer.normalize( s, Normalizer.Form.NFD ).replaceAll( "\\p{M}", "" );
        StringBuilder b = new StringBuilder();
        for ( char ch : simples.toCharArray() )
        {
            b.append( ch < 128 ? ch : '?' );
        }
        return b.toString().getBytes( Charset.forName( "US-ASCII" ) );
    }

    // =====================================================================
    // TEXTO
    // =====================================================================
    private static String texto( Object o )
    {
        if ( o == null )
        {
            return "";
        }
        // "·" e afins não existem na PC860
        return o.toString().replace( '·', '-' ).replaceAll( "[\\r\\n\\t]+", " " ).trim();
    }

    static String corta( String s, int max )
    {
        if ( max <= 0 )
        {
            return "";
        }
        return s.length() <= max ? s : s.substring( 0, max );
    }

    static String lados( String esq, String dir, int colunas )
    {
        int espacos = colunas - esq.length() - dir.length();
        if ( espacos < 1 )
        {
            return corta( esq, colunas - dir.length() - 1 ) + " " + dir;
        }
        return esq + repetir( ' ', espacos ) + dir;
    }

    private static String repetir( char c, int n )
    {
        StringBuilder b = new StringBuilder();
        for ( int i = 0; i < n; i++ )
        {
            b.append( c );
        }
        return b.toString();
    }

    /** Parte por palavras em linhas de no máximo {@code largura}; no máximo {@code maxLinhas}. */
    static List<String> partir( String s, int largura, int maxLinhas )
    {
        List<String> linhas = new ArrayList<String>();
        if ( s.isEmpty() )
        {
            return linhas;
        }
        StringBuilder actual = new StringBuilder();
        for ( String palavra : s.split( " +" ) )
        {
            while ( palavra.length() > largura )
            {
                if ( actual.length() > 0 )
                {
                    linhas.add( actual.toString() );
                    actual.setLength( 0 );
                }
                linhas.add( palavra.substring( 0, largura ) );
                palavra = palavra.substring( largura );
            }
            if ( actual.length() == 0 )
            {
                actual.append( palavra );
            }
            else if ( actual.length() + 1 + palavra.length() <= largura )
            {
                actual.append( ' ' ).append( palavra );
            }
            else
            {
                linhas.add( actual.toString() );
                actual.setLength( 0 );
                actual.append( palavra );
            }
        }
        if ( actual.length() > 0 )
        {
            linhas.add( actual.toString() );
        }
        while ( linhas.size() > maxLinhas )
        {
            linhas.remove( linhas.size() - 1 );
        }
        return linhas;
    }
}
