package comercial.lavandaria;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import util.BDConexao;
import util.ui.ComponentesWeb;
import util.ui.FormularioWeb;
import util.ui.Mensagem;

/**
 * Produtos → "Peças do serviço" (lavandaria): as peças que um serviço leva,
 * com quantidade. Cada peça dá uma etiqueta na recolha; a factura mostra o
 * serviço e, por baixo, "Inclui: …". Ver {@link PecasServico}.
 */
public class PecasServicoVisao extends JDialog
{

    private static final String[] SUGESTOES =
    {
        "Casaco", "Calça", "Colete", "Camisa", "Saia", "Blusa", "Vestido", "Gravata", "Lençol", "Fronha", "Edredão", "Cortina"
    };

    private final int codProduto;
    private final DefaultTableModel modelo = new DefaultTableModel( new Object[]
    {
        "Peça", "Qtd"
    }, 0 )
    {
        @Override
        public Class<?> getColumnClass( int c )
        {
            return c == 1 ? Integer.class : String.class;
        }
    };
    private final JTable tabela = new JTable( modelo );

    public static void abrir( Component pai, int codProduto )
    {
        if ( codProduto <= 0 )
        {
            Mensagem.aviso( pai, "Escolha (ou grave) primeiro o serviço." );
            return;
        }
        new PecasServicoVisao( pai, codProduto ).setVisible( true );
    }

    private PecasServicoVisao( Component pai, int codProduto )
    {
        super( javax.swing.SwingUtilities.getWindowAncestor( pai ), "Peças do serviço", ModalityType.APPLICATION_MODAL );
        this.codProduto = codProduto;
        String servico = designacao( codProduto );

        tabela.setRowHeight( 30 );
        tabela.setSelectionMode( ListSelectionModel.SINGLE_SELECTION );
        tabela.putClientProperty( "terminateEditOnFocusLost", Boolean.TRUE );
        tabela.getColumnModel().getColumn( 0 ).setPreferredWidth( 380 );
        tabela.getColumnModel().getColumn( 1 ).setPreferredWidth( 70 );
        tabela.getColumnModel().getColumn( 1 ).setMaxWidth( 90 );
        for ( PecasServico.Peca p : PecasServico.listar( codProduto ) )
        {
            modelo.addRow( new Object[]
            {
                p.designacao, p.quantidade
            } );
        }
        JScrollPane rolagem = new JScrollPane( tabela );
        rolagem.setPreferredSize( new java.awt.Dimension( 300, 170 ) );

        // peças mais comuns: um clique acrescenta (ou soma 1 se já estiver)
        JPanel sugestoes = ComponentesWeb.transparente( new java.awt.GridLayout( 0, 6, 6, 6 ) );   // 2 filas: não alarga a janela
        for ( String s : SUGESTOES )
        {
            JButton b = new JButton( "+ " + s );
            ComponentesWeb.botao( b, ComponentesWeb.Variante.SECUNDARIO, null, "Acrescentar " + s );
            b.addActionListener( e -> acrescentar( s ) );
            sugestoes.add( b );
        }

        JButton btNova = new JButton( "Outra peça" );
        ComponentesWeb.botao( btNova, ComponentesWeb.Variante.PRIMARIO, null, "Linha nova: escreva o nome da peça" );
        btNova.addActionListener( e ->
        {
            modelo.addRow( new Object[]
            {
                "", 1
            } );
            int r = modelo.getRowCount() - 1;
            tabela.setRowSelectionInterval( r, r );
            tabela.editCellAt( r, 0 );
            Component ed = tabela.getEditorComponent();
            if ( ed != null )
            {
                ed.requestFocusInWindow();
            }
        } );
        JButton btRemover = new JButton( "Remover peça" );
        ComponentesWeb.botao( btRemover, ComponentesWeb.Variante.AVISO, null, "Tira a peça seleccionada" );
        btRemover.addActionListener( e ->
        {
            parar();
            int r = tabela.getSelectedRow();
            if ( r >= 0 )
            {
                modelo.removeRow( r );
            }
        } );
        JPanel botoesTabela = ComponentesWeb.transparente( new FlowLayout( FlowLayout.LEFT, 8, 0 ) );
        botoesTabela.add( btNova );
        botoesTabela.add( btRemover );

        JPanel lista = ComponentesWeb.transparente( new BorderLayout( 0, 8 ) );
        lista.add( rolagem, BorderLayout.CENTER );
        lista.add( botoesTabela, BorderLayout.SOUTH );

        JLabel explica = FormularioWeb.dica( "<html><body style='width:440px'>Cada peça sai numa etiqueta própria na recolha (\"de: " + servico + "\").<br>"
                + "A factura continua a mostrar só <b>" + servico + "</b> e o seu preço, com \"Inclui: …\" por baixo.<br>"
                + "Sem peças, o próprio serviço é uma etiqueta. Fato de 2 peças? Crie um serviço \"Fato 2 peças\" com Casaco e Calça.</html>" );

        JButton btGravar = new JButton( "Gravar" );
        FormularioWeb.botaoSalvar( btGravar, "Guardar as peças deste serviço" );
        btGravar.addActionListener( e -> gravar() );
        JButton btFechar = new JButton( "Fechar" );
        FormularioWeb.botaoSair( btFechar, "Fechar sem gravar" );
        btFechar.addActionListener( e -> dispose() );

        FormularioWeb.montar( this,
                FormularioWeb.cabecalho( "Peças do serviço", servico, null ),
                FormularioWeb.pilha( 12,
                        FormularioWeb.cartao( "Peças (uma etiqueta por unidade)", ComponentesWeb.CIANO, lista ),
                        FormularioWeb.cartao( "Peças comuns", ComponentesWeb.LARANJA, sugestoes ),
                        explica ),
                FormularioWeb.barraAccoes( FormularioWeb.dica( "Ex.: Fato completo = Casaco 1, Calça 1, Colete 1" ), btGravar, btFechar ),
                "Peças do serviço" );
        FormularioWeb.ajustar( this, 760, 720, 600, 480 );
    }

    private void parar()
    {
        if ( tabela.isEditing() )
        {
            tabela.getCellEditor().stopCellEditing();
        }
    }

    private void acrescentar( String peca )
    {
        parar();
        for ( int r = 0; r < modelo.getRowCount(); r++ )
        {
            if ( peca.equalsIgnoreCase( String.valueOf( modelo.getValueAt( r, 0 ) ).trim() ) )
            {
                modelo.setValueAt( quantidade( modelo.getValueAt( r, 1 ) ) + 1, r, 1 );
                return;
            }
        }
        modelo.addRow( new Object[]
        {
            peca, 1
        } );
    }

    private static int quantidade( Object o )
    {
        try
        {
            return Math.max( 1, Integer.parseInt( String.valueOf( o ).trim() ) );
        }
        catch ( Exception e )
        {
            return 1;
        }
    }

    private void gravar()
    {
        parar();
        List<PecasServico.Peca> pecas = new ArrayList<PecasServico.Peca>();
        for ( int r = 0; r < modelo.getRowCount(); r++ )
        {
            Object nome = modelo.getValueAt( r, 0 );
            if ( nome != null && !nome.toString().trim().isEmpty() )
            {
                pecas.add( new PecasServico.Peca( nome.toString().trim(), quantidade( modelo.getValueAt( r, 1 ) ) ) );
            }
        }
        try
        {
            PecasServico.gravar( codProduto, pecas );
            int total = 0;
            for ( PecasServico.Peca p : pecas )
            {
                total += p.quantidade;
            }
            Mensagem.sucesso( this, pecas.isEmpty()
                    ? "Serviço sem peças: sai uma etiqueta com o nome do serviço."
                    : "Gravado: " + total + " etiqueta(s) por cada unidade deste serviço." );
            dispose();
        }
        catch ( Exception ex )
        {
            ex.printStackTrace();
            Mensagem.erro( this, "Não foi possível gravar as peças:\n" + ex.getMessage() );
        }
    }

    private static String designacao( int codigo )
    {
        try
        {
            Connection c = BDConexao.getConexao();
            try ( PreparedStatement ps = c.prepareStatement( "SELECT designacao FROM tb_produto WHERE codigo = ?" ) )
            {
                ps.setInt( 1, codigo );
                try ( ResultSet rs = ps.executeQuery() )
                {
                    if ( rs.next() )
                    {
                        return rs.getString( 1 );
                    }
                }
            }
        }
        catch ( Exception e )
        {
            e.printStackTrace();
        }
        return "Serviço " + codigo;
    }
}
