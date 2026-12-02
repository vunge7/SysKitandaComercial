package comercial.usuario;

import comercial.usuario.UtilizadoresDados.Linha;
import comercial.usuario.UtilizadoresDados.Opcao;
import comercial.usuario.UtilizadoresDados.Utilizador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import javax.swing.BorderFactory;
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
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import util.ui.ComponentesWeb;
import util.ui.FormularioWeb;
import util.ui.Mensagem;

/**
 * Utilizadores do sistema: lista à esquerda (os desactivados só com "Mostrar
 * desactivados"), dados e conta de acesso à direita, interruptor
 * Activo / Desactivado e o relatório de utilizadores (nome, sexo, categoria).
 *
 * Substitui o antigo visao.UsuarioVisao (o "Alterar" gravava só o estado num
 * utilizador vazio e o "Eliminar" apagava a conta com o seu histórico).
 */
public class UtilizadoresVisao extends JFrame
{

    private static UtilizadoresVisao aberta;

    private final JTextField txtPesquisa = new JTextField();
    private final JCheckBox chkDesactivados = new JCheckBox( "Mostrar desactivados" );
    private final DefaultTableModel modelo = new DefaultTableModel( new Object[]
    {
        "Nome", "Categoria", "Estado"
    }, 0 )
    {
        @Override
        public boolean isCellEditable( int r, int c )
        {
            return false;
        }
    };
    private final JTable tabela = new JTable( modelo );
    private List<Linha> linhas;

    private final JTextField txtNome = new JTextField();
    private final JComboBox<Opcao> cmbSexo = new JComboBox<Opcao>();
    private final com.toedter.calendar.JDateChooser dtNascimento = new com.toedter.calendar.JDateChooser();
    private final JTextField txtTelefone = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtEndereco = new JTextField();
    private final JComboBox<Opcao> cmbCategoria = new JComboBox<Opcao>();
    private final JTextField txtUserName = new JTextField();
    private final JLabel lbUltimoAcesso = new JLabel( "—" );
    private final Interruptor interruptor = new Interruptor();
    private final JLabel lbEstado = new JLabel();
    private final JLabel lbTituloFicha = new JLabel( "Novo utilizador" );

    /** Utilizador aberto (0 = novo). */
    private int codigo = 0;
    /** O nome de utilizador foi escrito à mão (deixa de seguir o nome). */
    private boolean userNameManual = false;

    public static void abrir()
    {
        if ( aberta != null && aberta.isDisplayable() )
        {
            aberta.toFront();
            return;
        }
        aberta = new UtilizadoresVisao();
        aberta.setVisible( true );
    }

    public UtilizadoresVisao()
    {
        setTitle( "Utilizadores" );
        setDefaultCloseOperation( DISPOSE_ON_CLOSE );

        for ( Opcao o : UtilizadoresDados.sexos() )
        {
            cmbSexo.addItem( o );
        }
        for ( Opcao o : UtilizadoresDados.categorias() )
        {
            cmbCategoria.addItem( o );
        }
        FormularioWeb.campoTexto( txtPesquisa, txtNome, txtTelefone, txtEmail, txtEndereco, txtUserName );
        FormularioWeb.combo( cmbSexo, cmbCategoria );
        FormularioWeb.data( dtNascimento );
        dtNascimento.setDateFormatString( "dd/MM/yyyy" );

        // ---------------------------------------------------------------- lista
        tabela.setRowHeight( 30 );
        tabela.setSelectionMode( ListSelectionModel.SINGLE_SELECTION );
        util.ui.EstiloUI.estilizarTabela( tabela, true );
        tabela.getColumnModel().getColumn( 0 ).setPreferredWidth( 210 );
        tabela.getColumnModel().getColumn( 1 ).setPreferredWidth( 110 );
        tabela.getColumnModel().getColumn( 2 ).setPreferredWidth( 104 );
        tabela.getColumnModel().getColumn( 2 ).setMaxWidth( 110 );
        DefaultTableCellRenderer cinza = new DefaultTableCellRenderer()
        {
            @Override
            public Component getTableCellRendererComponent( JTable t, Object v, boolean sel, boolean foco, int r, int c )
            {
                Component k = super.getTableCellRendererComponent( t, v, sel, foco, r, c );
                boolean activo = linhas != null && r < linhas.size() && linhas.get( t.convertRowIndexToModel( r ) ).activo;
                if ( !sel )
                {
                    k.setForeground( activo ? ComponentesWeb.TEXTO : ComponentesWeb.CINZA );
                }
                k.setFont( k.getFont().deriveFont( activo ? Font.PLAIN : Font.ITALIC ) );
                return k;
            }
        };
        for ( int c = 0; c < 2; c++ )
        {
            tabela.getColumnModel().getColumn( c ).setCellRenderer( cinza );
        }
        tabela.getColumnModel().getColumn( 2 ).setCellRenderer( new RendererEstado() );
        tabela.getSelectionModel().addListSelectionListener( e ->
        {
            if ( !e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0 )
            {
                abrirUtilizador( linhas.get( tabela.convertRowIndexToModel( tabela.getSelectedRow() ) ).codigo );
            }
        } );
        JScrollPane rolagem = new JScrollPane( tabela );
        rolagem.setPreferredSize( new Dimension( 380, 380 ) );
        rolagem.getViewport().setBackground( Color.WHITE );

        txtPesquisa.getDocument().addDocumentListener( new Mudanca( this::recarregar ) );
        chkDesactivados.setOpaque( false );
        chkDesactivados.setFont( ComponentesWeb.fonte( Font.PLAIN, 12.5f ) );
        chkDesactivados.addActionListener( e -> recarregar() );

        JPanel topoLista = ComponentesWeb.transparente( new BorderLayout( 0, 6 ) );
        topoLista.add( ComponentesWeb.campo( "Pesquisar por nome ou utilizador", txtPesquisa ), BorderLayout.NORTH );
        topoLista.add( chkDesactivados, BorderLayout.SOUTH );
        JPanel corpoLista = ComponentesWeb.transparente( new BorderLayout( 0, 8 ) );
        corpoLista.add( topoLista, BorderLayout.NORTH );
        corpoLista.add( rolagem, BorderLayout.CENTER );
        JComponent cartaoLista = FormularioWeb.cartao( "Utilizadores", ComponentesWeb.AZUL_VIVO, corpoLista );

        // ---------------------------------------------------------------- ficha
        txtNome.getDocument().addDocumentListener( new Mudanca( this::sugerirUserName ) );
        txtUserName.addKeyListener( new java.awt.event.KeyAdapter()
        {
            @Override
            public void keyTyped( java.awt.event.KeyEvent e )
            {
                userNameManual = true;
            }
        } );

        JPanel pessoais = grelha2(
                largo( ComponentesWeb.campo( "Nome completo *", comTeclado( txtNome ) ) ),
                ComponentesWeb.campo( "Sexo", cmbSexo ),
                ComponentesWeb.campo( "Data de nascimento", dtNascimento ),
                ComponentesWeb.campo( "Telefone *", txtTelefone ),
                ComponentesWeb.campo( "E-mail", txtEmail ),
                largo( ComponentesWeb.campo( "Endereço", txtEndereco ) ) );

        lbUltimoAcesso.setFont( ComponentesWeb.fonte( Font.PLAIN, 13f ) );
        lbUltimoAcesso.setForeground( ComponentesWeb.TEXTO_SUAVE );
        JPanel conta = grelha2(
                ComponentesWeb.campo( "Categoria *", cmbCategoria ),
                ComponentesWeb.campo( "Nome de utilizador (para entrar) *", txtUserName ),
                largo( ComponentesWeb.campo( "Último acesso", lbUltimoAcesso ) ) );

        // estado: interruptor grande + explicação
        lbEstado.setFont( ComponentesWeb.fonte( Font.PLAIN, 12.5f ) );
        lbEstado.setForeground( ComponentesWeb.TEXTO_SUAVE );
        interruptor.setAccao( this::alternarEstado );
        JPanel estado = ComponentesWeb.transparente( new BorderLayout( 14, 0 ) );
        estado.add( interruptor, BorderLayout.WEST );
        estado.add( lbEstado, BorderLayout.CENTER );

        lbTituloFicha.setFont( ComponentesWeb.fonte( Font.BOLD, 17f ) );
        lbTituloFicha.setForeground( ComponentesWeb.TEXTO );
        JPanel ficha = FormularioWeb.pilha( 12,
                lbTituloFicha,
                FormularioWeb.cartao( "Estado da conta", ComponentesWeb.VERDE, estado ),
                FormularioWeb.cartao( "Dados pessoais", ComponentesWeb.CIANO, pessoais ),
                FormularioWeb.cartao( "Conta de acesso", ComponentesWeb.ROXO, conta ),
                FormularioWeb.dica( "<html>A senha inicial é <b>primeiro.último</b> nome (ex.: maria.silva); no 1.º acesso o sistema pede uma nova.<br>"
                        + "Um utilizador desactivado não entra no sistema e não aparece nas listas (permissões, escolhas).</html>" ) );

        // ---------------------------------------------------------------- acções
        JButton btNovo = new JButton( "Novo" );
        ComponentesWeb.botao( btNovo, ComponentesWeb.Variante.SECUNDARIO, null, "Limpar para um utilizador novo" );
        btNovo.addActionListener( e -> novo() );
        JButton btGravar = new JButton( "Gravar" );
        FormularioWeb.botaoSalvar( btGravar, "Gravar o utilizador" );
        btGravar.addActionListener( e -> gravar() );
        JButton btRelatorio = new JButton( "Relatório de utilizadores" );
        ComponentesWeb.botao( btRelatorio, ComponentesWeb.Variante.PRIMARIO, null, "Nome completo, sexo e categoria" );
        btRelatorio.addActionListener( e -> relatorio() );
        JButton btFechar = new JButton( "Fechar" );
        FormularioWeb.botaoSair( btFechar, "Fechar" );
        btFechar.addActionListener( e -> dispose() );

        FormularioWeb.montar( this,
                FormularioWeb.cabecalho( "Utilizadores", "Contas de acesso ao sistema, categorias e estado", null ),
                FormularioWeb.listaEFormulario( cartaoLista, ficha ),
                FormularioWeb.barraAccoes( FormularioWeb.dica( "* campos obrigatórios" ), btNovo, btGravar, btRelatorio, btFechar ),
                "Utilizadores" );
        FormularioWeb.ajustar( this, 1180, 760, 760, 520 );

        recarregar();
        novo();
    }

    // =====================================================================
    // LISTA
    // =====================================================================
    private void recarregar()
    {
        int seleccionado = codigo;
        linhas = UtilizadoresDados.listar( chkDesactivados.isSelected(), txtPesquisa.getText() );
        modelo.setRowCount( 0 );
        for ( Linha l : linhas )
        {
            modelo.addRow( new Object[]
            {
                l.nome + "  ·  " + l.userName, l.categoria, l.activo ? "Activo" : "Desactivado"
            } );
        }
        for ( int i = 0; i < linhas.size(); i++ )
        {
            if ( linhas.get( i ).codigo == seleccionado && seleccionado > 0 )
            {
                tabela.getSelectionModel().setValueIsAdjusting( true );
                tabela.setRowSelectionInterval( i, i );
                tabela.getSelectionModel().setValueIsAdjusting( false );
                tabela.scrollRectToVisible( tabela.getCellRect( i, 0, true ) );
                break;
            }
        }
    }

    // =====================================================================
    // FICHA
    // =====================================================================
    private void novo()
    {
        codigo = 0;
        userNameManual = false;
        tabela.clearSelection();
        lbTituloFicha.setText( "Novo utilizador" );
        txtNome.setText( "" );
        txtTelefone.setText( "" );
        txtEmail.setText( "" );
        txtEndereco.setText( "" );
        txtUserName.setText( "" );
        dtNascimento.setDate( null );
        if ( cmbSexo.getItemCount() > 0 )
        {
            cmbSexo.setSelectedIndex( 0 );
        }
        seleccionar( cmbCategoria, 2 );
        lbUltimoAcesso.setText( "—" );
        interruptor.setActivo( true );
        interruptor.setEnabled( false );
        lbEstado.setText( "<html>Um utilizador novo fica <b>activo</b>. Grave primeiro para poder desactivá-lo.</html>" );
        txtNome.requestFocusInWindow();
    }

    private void abrirUtilizador( int cod )
    {
        Utilizador u = UtilizadoresDados.ler( cod );
        if ( u == null )
        {
            return;
        }
        codigo = u.codigo;
        userNameManual = true;   // o nome de utilizador existente não muda sozinho
        lbTituloFicha.setText( u.nome );
        txtNome.setText( u.nome );
        txtTelefone.setText( u.telefone );
        txtEmail.setText( u.email );
        txtEndereco.setText( u.endereco );
        txtUserName.setText( u.userName );
        dtNascimento.setDate( u.dataNascimento );
        seleccionar( cmbSexo, u.codigoSexo );
        seleccionar( cmbCategoria, u.idTipoUsuario );
        lbUltimoAcesso.setText( u.ultimoAcesso == null ? "Ainda não entrou (no 1.º acesso muda a senha)"
                : new SimpleDateFormat( "dd/MM/yyyy 'às' HH:mm" ).format( u.ultimoAcesso ) );
        mostrarEstado( u.activo );
    }

    private void mostrarEstado( boolean activo )
    {
        interruptor.setEnabled( codigo > 0 );
        interruptor.setActivo( activo );
        lbEstado.setText( activo
                ? "<html><b style='color:#15803d'>Activo</b> — pode entrar no sistema e aparece nas listas.<br>Clique no interruptor para desactivar.</html>"
                : "<html><b style='color:#b91c1c'>Desactivado</b> — não entra no sistema e não aparece nas listas.<br>Clique no interruptor para voltar a activar.</html>" );
    }

    private void alternarEstado()
    {
        if ( codigo <= 0 )
        {
            return;
        }
        Utilizador u = UtilizadoresDados.ler( codigo );
        if ( u == null )
        {
            return;
        }
        boolean activar = !u.activo;
        if ( !activar )
        {
            Integer sessao = util.SessaoUtil.getCodUsuario();
            if ( sessao != null && sessao == codigo )
            {
                Mensagem.aviso( this, "Não pode desactivar o utilizador com que está a trabalhar agora." );
                return;
            }
            if ( u.idTipoUsuario == 1 && UtilizadoresDados.outrosAdministradoresActivos( codigo ) == 0 )
            {
                Mensagem.aviso( this, "«" + u.nome + "» é o único administrador activo.\nActive ou crie outro administrador antes de o desactivar." );
                return;
            }
            if ( !Mensagem.confirmar( this, Mensagem.Tipo.AVISO, "Desactivar utilizador",
                    "Desactivar «" + u.nome + "»?\n\nDeixa de poder entrar no sistema e sai das listas de utilizadores.\n"
                    + "Os dados e o histórico (vendas, caixas) ficam guardados; pode voltar a activá-lo aqui.",
                    "Desactivar", "Cancelar" ) )
            {
                return;
            }
        }
        try
        {
            UtilizadoresDados.definirActivo( codigo, activar, u.userName + " (" + u.nome + ")" );
            mostrarEstado( activar );
            if ( !activar && !chkDesactivados.isSelected() )
            {
                chkDesactivados.setSelected( true );   // para continuar a vê-lo na lista
            }
            recarregar();
        }
        catch ( Exception ex )
        {
            ex.printStackTrace();
            Mensagem.erro( this, "Não foi possível mudar o estado:\n" + ex.getMessage() );
        }
    }

    private void sugerirUserName()
    {
        if ( userNameManual || codigo > 0 )
        {
            return;
        }
        txtUserName.setText( userNameDe( txtNome.getText() ) );
    }

    /** "Maria da Silva" → maria.silva (sem acentos nem espaços). */
    static String userNameDe( String nome )
    {
        String[] p = palavras( nome );
        if ( p.length == 0 )
        {
            return "";
        }
        return ( p[ 0 ] + "." + ( p.length > 1 ? p[ p.length - 1 ] : "user" ) ).toLowerCase();
    }

    private static String[] palavras( String nome )
    {
        String n = java.text.Normalizer.normalize( nome == null ? "" : nome, java.text.Normalizer.Form.NFD )
                .replaceAll( "\\p{M}", "" ).replaceAll( "[^A-Za-z0-9 ]", " " ).trim();
        return n.isEmpty() ? new String[ 0 ] : n.split( "\\s+" );
    }

    private void gravar()
    {
        String nome = txtNome.getText().trim().replaceAll( "\\s+", " " );
        String userName = txtUserName.getText().trim().toLowerCase();
        if ( nome.isEmpty() )
        {
            Mensagem.aviso( this, "Escreva o nome completo." );
            txtNome.requestFocusInWindow();
            return;
        }
        if ( txtTelefone.getText().trim().isEmpty() )
        {
            Mensagem.aviso( this, "Escreva o telefone." );
            txtTelefone.requestFocusInWindow();
            return;
        }
        if ( userName.isEmpty() || userName.contains( " " ) )
        {
            Mensagem.aviso( this, "Escreva o nome de utilizador, sem espaços (ex.: maria.silva)." );
            txtUserName.requestFocusInWindow();
            return;
        }
        if ( UtilizadoresDados.userNameEmUso( userName, codigo ) )
        {
            Mensagem.aviso( this, "O nome de utilizador «" + userName + "» já é usado por outra pessoa.\nEscolha outro (ex.: acrescente o 2.º nome)." );
            txtUserName.requestFocusInWindow();
            return;
        }
        if ( nome.length() > 45 )
        {
            Mensagem.aviso( this, "O nome completo tem no máximo 45 letras." );
            return;
        }
        Utilizador u = new Utilizador();
        u.codigo = codigo;
        u.nome = nome;
        u.userName = userName;
        u.telefone = txtTelefone.getText().trim();
        u.email = txtEmail.getText().trim();
        u.endereco = txtEndereco.getText().trim();
        u.dataNascimento = dtNascimento.getDate();
        u.codigoSexo = cmbSexo.getSelectedItem() == null ? 1 : ( ( Opcao ) cmbSexo.getSelectedItem() ).codigo;
        u.idTipoUsuario = cmbCategoria.getSelectedItem() == null ? 2 : ( ( Opcao ) cmbCategoria.getSelectedItem() ).codigo;
        try
        {
            if ( codigo == 0 )
            {
                String senha = userNameDe( nome );   // primeiro.último, muda no 1.º acesso
                int novo = UtilizadoresDados.criar( u, senha );
                codigo = novo;
                Mensagem.sucesso( this, "Utilizador criado.\n\nEntra com:  " + userName + "\nSenha inicial:  " + senha
                        + "\n\nNo primeiro acesso o sistema pede uma senha nova." );
                credenciais( novo, senha );
            }
            else
            {
                UtilizadoresDados.actualizar( u );
                Mensagem.sucesso( this, "Dados do utilizador gravados." );
            }
            recarregar();
            abrirUtilizador( codigo );
        }
        catch ( Exception ex )
        {
            ex.printStackTrace();
            Mensagem.erro( this, "Não foi possível gravar:\n" + ex.getMessage() );
        }
    }

    /** O talão de credenciais de sempre (relatorios/credenciais.jasper). */
    private void credenciais( int codigoUtilizador, String senha )
    {
        HashMap<String, Object> p = new HashMap<String, Object>();
        p.put( "_UTILIZADOR", codigoUtilizador );
        p.put( "_SENHA_DESINCRIPTADA", senha );
        mostrar( "relatorios/credenciais.jasper", p, "Credenciais" );
    }

    private void relatorio()
    {
        HashMap<String, Object> p = new HashMap<String, Object>();
        p.put( "INCLUIR_DESACTIVADOS", chkDesactivados.isSelected() ? 1 : 0 );
        mostrar( "relatorios/relatorio_utilizadores.jasper", p, "Relatório de utilizadores" );
    }

    private void mostrar( String jasper, HashMap<String, Object> p, String titulo )
    {
        try
        {
            net.sf.jasperreports.engine.JasperPrint jp = net.sf.jasperreports.engine.JasperFillManager.fillReport(
                    new java.io.File( jasper ).getAbsolutePath(), p, util.BDConexao.getConexao() );
            net.sf.jasperreports.view.JasperViewer v = new net.sf.jasperreports.view.JasperViewer( jp, false );
            v.setTitle( titulo );
            v.setVisible( true );
        }
        catch ( Exception ex )
        {
            ex.printStackTrace();
            Mensagem.erro( this, "Não foi possível abrir «" + titulo + "»:\n" + ex.getMessage() );
        }
    }

    // =====================================================================
    // AUXILIARES
    // =====================================================================
    private static void seleccionar( JComboBox<Opcao> cb, int codigo )
    {
        for ( int i = 0; i < cb.getItemCount(); i++ )
        {
            if ( cb.getItemAt( i ).codigo == codigo )
            {
                cb.setSelectedIndex( i );
                return;
            }
        }
        if ( cb.getItemCount() > 0 )
        {
            cb.setSelectedIndex( 0 );
        }
    }

    /** Duas colunas; os campos "largos" ocupam a linha toda. */
    private static JPanel grelha2( JComponent... campos )
    {
        JPanel p = ComponentesWeb.transparente( new java.awt.GridBagLayout() );
        java.awt.GridBagConstraints g = new java.awt.GridBagConstraints();
        g.fill = java.awt.GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.insets = new java.awt.Insets( 4, 4, 6, 4 );
        int col = 0, lin = 0;
        for ( JComponent c : campos )
        {
            boolean largo = Boolean.TRUE.equals( c.getClientProperty( "largo" ) );
            if ( largo && col == 1 )
            {
                col = 0;
                lin++;
            }
            g.gridx = col;
            g.gridy = lin;
            g.gridwidth = largo ? 2 : 1;
            p.add( c, g );
            if ( largo || col == 1 )
            {
                col = 0;
                lin++;
            }
            else
            {
                col = 1;
            }
        }
        return p;
    }

    private static JComponent largo( JComponent c )
    {
        c.putClientProperty( "largo", Boolean.TRUE );
        return c;
    }

    private static JComponent comTeclado( JTextField campo )
    {
        JPanel p = ComponentesWeb.transparente( new BorderLayout( 6, 0 ) );
        p.add( campo, BorderLayout.CENTER );
        p.add( util.ui.TecladoVirtual.botao( campo ), BorderLayout.EAST );
        return p;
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

    /** Pílula verde "Activo" / cinzenta "Desactivado" na coluna Estado. */
    private static final class RendererEstado extends DefaultTableCellRenderer
    {
        private boolean activo;

        @Override
        public Component getTableCellRendererComponent( JTable t, Object v, boolean sel, boolean foco, int r, int c )
        {
            super.getTableCellRendererComponent( t, "", sel, false, r, c );
            activo = "Activo".equals( v );
            setToolTipText( String.valueOf( v ) );
            return this;
        }

        @Override
        protected void paintComponent( Graphics g )
        {
            super.paintComponent( g );
            Graphics2D g2 = ( Graphics2D ) g.create();
            g2.setRenderingHint( RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON );
            g2.setRenderingHint( RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON );
            String s = activo ? "Activo" : "Desactivado";
            g2.setFont( ComponentesWeb.fonte( Font.BOLD, 11f ) );
            int w = g2.getFontMetrics().stringWidth( s ) + 16, h = 20;
            int x = 6, y = ( getHeight() - h ) / 2;
            g2.setColor( activo ? new Color( 220, 252, 231 ) : new Color( 241, 245, 249 ) );
            g2.fillRoundRect( x, y, w, h, h, h );
            g2.setColor( activo ? new Color( 21, 128, 61 ) : new Color( 100, 116, 139 ) );
            g2.drawString( s, x + 8, y + ( h + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent() ) / 2 );
            g2.dispose();
        }
    }

    /** Interruptor grande (verde = activo, cinzento = desactivado); um clique chama a acção. */
    static final class Interruptor extends JComponent
    {
        private boolean activo = true;
        private Runnable accao;

        Interruptor()
        {
            setPreferredSize( new Dimension( 150, 40 ) );
            setCursor( Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) );
            setToolTipText( "Activar / desactivar o utilizador" );
            addMouseListener( new MouseAdapter()
            {
                @Override
                public void mouseClicked( MouseEvent e )
                {
                    if ( isEnabled() && accao != null )
                    {
                        accao.run();
                    }
                }
            } );
        }

        void setAccao( Runnable r )
        {
            accao = r;
        }

        void setActivo( boolean a )
        {
            activo = a;
            repaint();
        }

        @Override
        protected void paintComponent( Graphics g )
        {
            Graphics2D g2 = ( Graphics2D ) g.create();
            g2.setRenderingHint( RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON );
            g2.setRenderingHint( RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON );
            int h = 34, w = getWidth() - 2, y = ( getHeight() - h ) / 2;
            Color trilho = !isEnabled() ? new Color( 203, 213, 225 ) : activo ? new Color( 22, 163, 74 ) : new Color( 148, 163, 184 );
            g2.setColor( trilho );
            g2.fillRoundRect( 1, y, w, h, h, h );
            int d = h - 6;
            int xBola = activo ? 1 + w - d - 3 : 4;
            g2.setColor( new Color( 0, 0, 0, 40 ) );
            g2.fillOval( xBola + 1, y + 4, d, d );
            g2.setColor( Color.WHITE );
            g2.fillOval( xBola, y + 3, d, d );
            g2.setFont( ComponentesWeb.fonte( Font.BOLD, 13f ) );
            String s = activo ? "ACTIVO" : "DESACTIVADO";
            int tw = g2.getFontMetrics().stringWidth( s );
            int tx = activo ? 1 + ( w - d - 6 - tw ) / 2 : 4 + d + ( w - d - 6 - tw ) / 2;
            g2.drawString( s, tx, y + ( h + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent() ) / 2 );
            g2.dispose();
        }
    }
}
