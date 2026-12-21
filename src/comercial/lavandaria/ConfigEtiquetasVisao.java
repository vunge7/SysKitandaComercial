package comercial.lavandaria;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.print.PrintService;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import util.BDConexao;
import util.ui.ComponentesWeb;
import util.ui.FormularioWeb;
import util.ui.Mensagem;

/**
 * Lavandaria → Etiquetas das peças: modo de impressão, colunas e a distância
 * lâmina–cabeça, afinada com o teste de corte (ver {@link EtiquetasTexto}).
 */
public class ConfigEtiquetasVisao extends JDialog
{

    private final String impressora;
    private final JComboBox<String> cbModo = new JComboBox<String>( new String[]
    {
        "Texto da impressora, corte entre peças (recomendado)",
        "Relatório (um trabalho por peça, como antes)"
    } );
    private final JComboBox<String> cbEspaco = new JComboBox<String>( new String[]
    {
        "Compacto (~3,3 mm por linha, poupa papel)",
        "Normal (4,2 mm por linha, como antes)"
    } );
    private final JSpinner spColunas = new JSpinner( new SpinnerNumberModel( 33, 20, 64, 1 ) );
    private final JSpinner spLamina = new JSpinner( new SpinnerNumberModel( 7, 0, 40, 1 ) );
    private final JSpinner spUltimo = new JSpinner( new SpinnerNumberModel( 13, 1, EtiquetasTexto.LINHAS_TESTE, 1 ) );

    public static void abrir( Component pai )
    {
        new ConfigEtiquetasVisao( pai ).setVisible( true );
    }

    private ConfigEtiquetasVisao( Component pai )
    {
        super( javax.swing.SwingUtilities.getWindowAncestor( pai ), "Etiquetas das peças", ModalityType.APPLICATION_MODAL );
        impressora = lerImpressora();

        EtiquetasTexto.Config c = EtiquetasTexto.ler();
        cbModo.setSelectedIndex( c.texto() ? 0 : 1 );
        spColunas.setValue( c.colunas );
        spLamina.setValue( c.linhasLamina );
        cbEspaco.setSelectedIndex( c.compacto() ? 0 : 1 );
        FormularioWeb.combo( cbModo );
        FormularioWeb.combo( cbEspaco );
        FormularioWeb.spinner( spColunas );
        FormularioWeb.spinner( spLamina );
        FormularioWeb.spinner( spUltimo );

        JButton btTeste = new JButton( "Imprimir teste de corte" );
        ComponentesWeb.botao( btTeste, ComponentesWeb.Variante.PRIMARIO, null, "Linhas numeradas e um corte sem avançar o papel" );
        btTeste.addActionListener( e -> testeCorte() );
        JButton btAplicar = new JButton( "Aplicar" );
        ComponentesWeb.botao( btAplicar, ComponentesWeb.Variante.SECUNDARIO, null, "Calcula a distância da lâmina" );
        btAplicar.addActionListener( e ->
        {
            spLamina.setValue( EtiquetasTexto.LINHAS_TESTE - ( Integer ) spUltimo.getValue() );
            Mensagem.sucesso( this, "Distância da lâmina: " + spLamina.getValue() + " linhas.\nImprima as etiquetas de exemplo para confirmar e grave." );
        } );
        JButton btExemplo = new JButton( "Imprimir 3 etiquetas de exemplo" );
        ComponentesWeb.botao( btExemplo, ComponentesWeb.Variante.SECUNDARIO, null, "Com os valores deste ecrã (mesmo antes de gravar)" );
        btExemplo.addActionListener( e -> exemplo() );

        JPanel geral = grelha(
                FormularioWeb.dica( "Impressora das etiquetas: " + ( impressora.isEmpty() ? "(não configurada)" : impressora ) ),
                ComponentesWeb.campo( "Modo de impressão", cbModo ),
                ComponentesWeb.campo( "Espaço entre linhas (a distância da lâmina continua em linhas normais)", cbEspaco ),
                ComponentesWeb.campo( "Caracteres por linha (Epson TM-U220: 33 a 40; térmica 80 mm: 42 a 48)", spColunas ),
                ComponentesWeb.campo( "Distância da lâmina à cabeça (linhas)", spLamina ) );

        JPanel ultimo = ComponentesWeb.transparente( new BorderLayout( 8, 0 ) );
        ultimo.add( spUltimo, BorderLayout.CENTER );
        ultimo.add( btAplicar, BorderLayout.EAST );
        JPanel teste = grelha(
                FormularioWeb.dica( "<html>1. Imprima o teste: saem linhas numeradas 01 a " + EtiquetasTexto.LINHAS_TESTE
                        + " e a impressora corta sem avançar.<br>2. No papel que saiu cortado, veja o ÚLTIMO número que ficou inteiro.<br>"
                        + "3. Escreva-o aqui e carregue em Aplicar. Depois imprima as etiquetas de exemplo: o corte deve cair<br>"
                        + "logo por baixo de cada etiqueta. Se cortar texto da etiqueta de cima, aumente 1; da de baixo, diminua 1.</html>" ),
                btTeste,
                ComponentesWeb.campo( "Último número inteiro no papel cortado", ultimo ),
                btExemplo );

        JButton btGravar = new JButton( "Gravar" );
        FormularioWeb.botaoSalvar( btGravar, "Guardar nesta máquina" );
        btGravar.addActionListener( e -> gravar() );
        JButton btFechar = new JButton( "Fechar" );
        FormularioWeb.botaoSair( btFechar, "Fechar sem gravar" );
        btFechar.addActionListener( e -> dispose() );

        FormularioWeb.montar( this,
                FormularioWeb.cabecalho( "Etiquetas das peças", "Sem papel em branco entre etiquetas", null ),
                FormularioWeb.pilha( 12,
                        FormularioWeb.cartao( "Impressão", ComponentesWeb.CIANO, geral ),
                        FormularioWeb.cartao( "Afinar o corte", ComponentesWeb.LARANJA, teste ) ),
                FormularioWeb.barraAccoes( FormularioWeb.dica( "Fica gravado em " + EtiquetasTexto.FICHEIRO + " na pasta do programa." ),
                        btGravar, btFechar ),
                "Etiquetas das peças" );
        FormularioWeb.ajustar( this, 820, 760, 620, 480 );
    }

    private static JPanel grelha( JComponent... c )
    {
        JPanel p = ComponentesWeb.transparente( new GridLayout( 0, 1, 0, 10 ) );
        p.setBorder( BorderFactory.createEmptyBorder( 4, 4, 4, 4 ) );
        for ( JComponent x : c )
        {
            p.add( x );
        }
        return p;
    }

    private EtiquetasTexto.Config doEcra()
    {
        EtiquetasTexto.Config c = new EtiquetasTexto.Config();
        c.modo = cbModo.getSelectedIndex() == 0 ? "texto" : "jasper";
        c.colunas = ( Integer ) spColunas.getValue();
        c.linhasLamina = ( Integer ) spLamina.getValue();
        c.espacamento = cbEspaco.getSelectedIndex() == 0 ? "compacto" : "normal";
        c.unidade = EtiquetasTexto.ler().unidade;
        c.impressora = impressora;
        return c;
    }

    private PrintService servico()
    {
        PrintService s = TicketsPecas.procurarImpressora( impressora );
        if ( s == null )
        {
            Mensagem.erro( this, "A impressora das etiquetas \"" + impressora + "\" não foi encontrada neste computador.\n"
                    + "Escolha-a em Configurações (impressora da cozinha/talões)." );
            return null;
        }
        if ( !EtiquetasTexto.aceitaTexto( s ) )
        {
            Mensagem.erro( this, "A impressora \"" + impressora + "\" não aceita texto directo (ESC/POS)." );
            return null;
        }
        return s;
    }

    private void testeCorte()
    {
        PrintService s = servico();
        if ( s == null )
        {
            return;
        }
        try
        {
            EtiquetasTexto.Config c = doEcra();
            EtiquetasTexto.enviarBytes( s, EtiquetasTexto.montarTeste( c ), "Teste de corte das etiquetas" );
        }
        catch ( Exception ex )
        {
            ex.printStackTrace();
            Mensagem.erro( this, "Não foi possível imprimir o teste:\n" + ex.getMessage() );
        }
    }

    private void exemplo()
    {
        List<Map<String, ?>> pecas = new ArrayList<Map<String, ?>>();
        String[][] dados =
        {
            { "Lavar Fato de Linho H", "Botão solto na manga" },
            { "Engomar Camisa Social", "" },
            { "Lavar Edredão Casal", "" }
        };
        for ( int i = 0; i < dados.length; i++ )
        {
            Map<String, Object> m = new HashMap<String, Object>();
            m.put( "cod_fact", "EXEMPLO" );
            m.put( "posicao", i + 1 );
            m.put( "designacao", dados[ i ][ 0 ] );
            m.put( "designacao_pai", "" );
            m.put( "obs", dados[ i ][ 1 ] );
            m.put( "nome_cliente", "Cliente de exemplo" );
            m.put( "telefone_cliente", "923000000" );
            m.put( "usuario", "teste" );
            m.put( "data_entrega", new java.util.Date() );
            pecas.add( m );
        }
        // mostra no ecrã, no mesmo instante, as etiquetas tal como saem (pedido de 2026-12-14)
        EtiquetasTexto.Config c = doEcra();
        PreVisualizacaoEtiquetas.mostrar( pecas, c, "Etiquetas de exemplo", null );
        PrintService s = servico();
        if ( s == null )
        {
            return;
        }
        try
        {
            EtiquetasTexto.imprimir( pecas, s, c, "Etiquetas de exemplo" );
        }
        catch ( Exception ex )
        {
            ex.printStackTrace();
            Mensagem.erro( this, "Não foi possível imprimir:\n" + ex.getMessage() );
        }
    }

    private void gravar()
    {
        try
        {
            EtiquetasTexto.gravar( doEcra() );
            Mensagem.sucesso( this, "Configuração das etiquetas gravada." );
            dispose();
        }
        catch ( Exception ex )
        {
            ex.printStackTrace();
            Mensagem.erro( this, "Não foi possível gravar:\n" + ex.getMessage() );
        }
    }

    private static String lerImpressora()
    {
        try
        {
            Connection cn = BDConexao.getConexao();
            try ( PreparedStatement ps = cn.prepareStatement( "SELECT impressora_cozinha FROM tb_dados_instituicao LIMIT 1" );
                    ResultSet rs = ps.executeQuery() )
            {
                if ( rs.next() && rs.getString( 1 ) != null )
                {
                    return rs.getString( 1 ).trim();
                }
            }
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
        return "";
    }
}
