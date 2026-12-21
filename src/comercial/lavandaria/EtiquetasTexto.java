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

    /** Linhas em branco entre etiquetas (por cima da seguinte; o corte cai antes delas). */
    static final int LINHAS_ENTRE = 1;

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
        /** Distância da lâmina à cabeça de impressão, em linhas NORMAIS de 1/6" (ver testeCorte). */
        public int linhasLamina = 7;
        /**
         * "compacto" (por omissão desde 2026-12-14: linhas de ~3,3 mm em vez de
         * 4,2 mm, o papel é caro) ou "normal" (1/6", como antes).
         */
        public String espacamento = "compacto";
        /** Unidade vertical da impressora em pontos por polegada (144 matricial TM-U, 180 térmica); 0 = pelo modelo. */
        public int unidade = 0;
        /** Nome da impressora (para escolher a unidade); preenchido ao imprimir. */
        public String impressora = "";

        public boolean compacto()
        {
            return !"normal".equalsIgnoreCase( espacamento );
        }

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
            c.espacamento = p.getProperty( "espacamento", c.espacamento ).trim();
            c.unidade = inteiro( p.getProperty( "unidade_vertical" ), 0, 0, 720 );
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
        p.setProperty( "espacamento", c.compacto() ? "compacto" : "normal" );
        if ( c.unidade > 0 )
        {
            p.setProperty( "unidade_vertical", String.valueOf( c.unidade ) );
        }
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
        c.impressora = servico.getName();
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

    /**
     * O conteúdo de uma etiqueta, linha a linha (sem as linhas em branco à volta).
     *
     * Compacta (2026-12-14: o papel é caro, o cliente pediu metade da altura):
     * 3 linhas — documento/peça/entrega, a peça e o cliente com o telefone — e
     * uma 4.ª só quando há "de: serviço" ou observação. Saiu o "Recebido por"
     * (está no talão da recolha).
     */
    static List<Linha> etiqueta( Map<String, ?> p, int totalPecas, int colunas )
    {
        List<Linha> l = new ArrayList<Linha>();

        // 1) documento, peça e entrega numa só linha (encurta antes de partir)
        String doc = texto( p.get( "cod_fact" ) );
        String peca = "P" + texto( p.get( "posicao" ) ) + "/" + totalPecas;
        Object entrega = p.get( "data_entrega" );
        String dia = entrega instanceof java.util.Date ? new SimpleDateFormat( "dd/MM" ).format( ( java.util.Date ) entrega ) : "";
        String linha1 = null;
        for ( String data : new String[]
        {
            dia.isEmpty() ? "" : "Entrega " + dia, dia.isEmpty() ? "" : "Ent." + dia, dia
        } )
        {
            String esq = doc + " " + peca;
            if ( esq.length() + 1 + data.length() <= colunas )
            {
                linha1 = lados( esq, data, colunas );
                break;
            }
        }
        if ( linha1 == null )
        {
            linha1 = lados( corta( doc, colunas - peca.length() - dia.length() - 2 ) + " " + peca, dia, colunas );
        }
        l.add( new Linha( NEGRITO, linha1 ) );

        // 2) a peça e 3) "de: serviço"/observação: numa só linha quando cabem juntas
        String designacao = texto( p.get( "designacao" ) );
        String pai = texto( p.get( "designacao_pai" ) );
        String obs = texto( p.get( "obs" ) );
        String detalhe = ( pai.isEmpty() ? "" : "de: " + pai ) + ( !pai.isEmpty() && !obs.isEmpty() ? "; " : "" ) + obs;
        if ( !detalhe.isEmpty() && designacao.length() + 3 + detalhe.length() <= colunas )
        {
            l.add( new Linha( NEGRITO, designacao + " - " + detalhe ) );
        }
        else
        {
            if ( designacao.length() <= colunas / 2 )
            {
                l.add( new Linha( NEGRITO | LARGO, designacao ) );   // letra larga se couber numa linha
            }
            else
            {
                l.add( new Linha( NEGRITO, corta( designacao, colunas ) ) );
            }
            if ( !detalhe.isEmpty() )
            {
                l.add( new Linha( NEGRITO, corta( detalhe, colunas ) ) );   // tudo a negrito: a etiqueta vai à máquina de lavar
            }
        }

        // 4) cliente e telefone
        String cliente = texto( p.get( "nome_cliente" ) );
        String tel = texto( p.get( "telefone_cliente" ) );
        String linhaCliente = tel.isEmpty() ? cliente : cliente + " " + tel;
        if ( linhaCliente.length() > colunas && !tel.isEmpty() )
        {
            linhaCliente = corta( cliente, colunas - tel.length() - 1 ) + " " + tel;
        }
        l.add( new Linha( NEGRITO, corta( linhaCliente, colunas ) ) );
        return l;
    }

    /**
     * O trabalho inteiro: etiquetas seguidas, UMA linha em branco entre elas
     * (antes duas) e o corte de cada uma {@code linhasLamina} linhas depois do
     * seu fim — logo a seguir à última linha de texto, antes do branco: um
     * desvio do corte para baixo cai no branco, não no texto. Cada etiqueta,
     * incluindo a última, tem o seu corte.
     */
    static byte[] montar( List<Map<String, ?>> pecas, Config c ) throws Exception
    {
        List<Linha> fluxo = new ArrayList<Linha>();
        List<Integer> cortes = new ArrayList<Integer>();   // após quantas linhas impressas se corta
        for ( int i = 0; i < pecas.size(); i++ )
        {
            if ( i > 0 )
            {
                for ( int b = 0; b < LINHAS_ENTRE; b++ )
                {
                    fluxo.add( new Linha( NORMAL, "" ) );
                }
            }
            fluxo.addAll( etiqueta( pecas.get( i ), pecas.size(), c.colunas ) );
            cortes.add( fluxo.size() + c.linhasLamina );
        }
        if ( c.compacto() )
        {
            List<Integer> fronteiras = new ArrayList<Integer>();
            for ( int corte : cortes )
            {
                fronteiras.add( corte - c.linhasLamina );
            }
            return codificarCompacto( fluxo, fronteiras, c );
        }
        return codificar( fluxo, cortes );
    }

    /** Altura da linha compacta, em mm (a letra da TM-U220 tem ~3,1 mm). */
    static final double LINHA_COMPACTA_MM = 3.3;

    /** Pontos por polegada do avanço vertical (ESC J): 144 nas matriciais TM-U, 180 nas térmicas. */
    static int unidade( Config c )
    {
        if ( c.unidade > 0 )
        {
            return c.unidade;
        }
        String n = c.impressora == null ? "" : c.impressora.toUpperCase( java.util.Locale.ROOT );
        return n.contains( "TM-U" ) || n.contains( "U220" ) || n.contains( "U230" ) || n.contains( "U295" ) ? 144 : 180;
    }

    /** Avanço de uma linha compacta, em unidades da impressora. */
    static int passoCompacto( Config c )
    {
        return ( int ) Math.round( LINHA_COMPACTA_MM / 25.4 * unidade( c ) );
    }

    /**
     * Linhas compactas: cada linha avança só {@link #passoCompacto} unidades
     * (ESC J), e o corte é dado ao ponto exacto em que o MEIO do branco entre
     * duas etiquetas chega à lâmina — a distância afinada em linhas normais (1/6") convertida em
     * unidades. Assim a afinação feita com o teste de corte continua a valer.
     */
    static byte[] codificarCompacto( List<Linha> fluxo, List<Integer> fronteiras, Config c ) throws Exception
    {
        Charset pc860 = Charset.isSupported( "IBM860" ) ? Charset.forName( "IBM860" ) : null;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write( new byte[]
        {
            ESC, '@',            // inicializar
            ESC, 't', 3          // tabela PC860 (português)
        } );
        letraForte( out );
        int u = unidade( c ), passo = passoCompacto( c );
        int lamina = ( int ) Math.round( c.linhasLamina * u / 6.0 );
        List<Integer> alvos = new ArrayList<Integer>();   // posição (unidades avançadas) de cada corte
        for ( int f : fronteiras )
        {
            alvos.add( f * passo + lamina + passo / 2 );   // a meio do branco: ~1,7 mm de folga para cada lado
        }
        int pos = 0, proximo = 0, estiloActual = -1;
        for ( Linha l : fluxo )
        {
            if ( l.estilo != estiloActual )
            {
                out.write( new byte[]
                {
                    ESC, '!', ( byte ) l.estilo
                } );
                estiloActual = l.estilo;
            }
            out.write( bytes( l.texto, pc860 ) );
            int falta = passo;
            // um corte que cai durante o avanço desta linha: avança até ele, corta, e continua
            while ( proximo < alvos.size() && alvos.get( proximo ) <= pos + falta )
            {
                int a = alvos.get( proximo ) - pos;
                avancar( out, a );
                pos += a;
                falta -= a;
                cortar( out );
                proximo++;
            }
            avancar( out, falta );
            pos += falta;
        }
        // os cortes depois do texto (a última etiqueta ainda tem de chegar à lâmina)
        while ( proximo < alvos.size() )
        {
            int a = Math.max( 0, alvos.get( proximo ) - pos );
            avancar( out, a );
            pos += a;
            cortar( out );
            proximo++;
        }
        out.write( new byte[]
        {
            ESC, '!', 0, ESC, 'G', 0, ESC, '2'
        } );
        return out.toByteArray();
    }

    /** ESC J n: imprime o que está na memória e avança n unidades (em partes de 255). */
    private static void avancar( ByteArrayOutputStream out, int n )
    {
        do
        {
            int p = Math.min( 255, n );
            out.write( ESC );
            out.write( 'J' );
            out.write( p );
            n -= p;
        }
        while ( n > 0 );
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
        letraForte( out );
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
            ESC, '!', 0, ESC, 'G', 0
        } );
        return out.toByteArray();
    }

    /**
     * Letra mais visível (2026-12-15: as etiquetas vão à máquina de lavar e
     * saíam fuscas): ESC M 0 = fonte A, a maior e mais cheia (não a B,
     * estreita), e ESC G 1 = impressão dupla — na matricial cada ponto é
     * batido duas vezes na fita, fica bem mais escuro; na térmica equivale a
     * negrito. Junta-se ao negrito (ESC ! 8) de cada linha. O ESC ! não
     * desliga a impressão dupla; no fim do trabalho volta-se a ESC G 0.
     */
    private static void letraForte( ByteArrayOutputStream out )
    {
        out.write( new byte[]
        {
            ESC, 'M', 0,
            ESC, 'G', 1
        }, 0, 6 );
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
