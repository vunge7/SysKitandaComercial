package comercial.usuario;

import dao.UsuarioDao;
import entity.TbUsuario;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import util.BDConexao;
import util.LogActividadeUtil;
import util.ui.ComponentesWeb;
import util.ui.EstiloUI;
import util.ui.FormularioWeb;
import util.ui.Mensagem;

/**
 * Alterar a senha de acesso: cartão branco ao centro sobre o fundo azul do
 * início de sessão, olho para mostrar / esconder cada senha, medidor de força
 * e as regras a ficarem verdes à medida que se escreve.
 *
 * A senha actual só se confirma na base de dados ao carregar em "Guardar"
 * (o antigo UsuarioAlterarSenhaVissao consultava-a a cada tecla e escondia o
 * botão até estar tudo certo, sem dizer o que faltava). No fim, como antes,
 * fecham-se as janelas e volta-se ao início de sessão com a senha nova.
 */
public class AlterarSenhaVisao extends JFrame
{

    private static final Color VERDE = new Color( 22, 163, 74 );
    private static final Color CINZA = new Color( 148, 163, 184 );
    private static final int MINIMO = 4;

    private final TbUsuario usuario;
    private final boolean primeiroAcesso;
    private final UsuarioDao usuarioDao = new UsuarioDao();

    private final JPasswordField pwActual = new JPasswordField();
    private final JPasswordField pwNova = new JPasswordField();
    private final JPasswordField pwConfirmar = new JPasswordField();
    private final Medidor medidor = new Medidor();
    private final JLabel lbForca = new JLabel( " " );
    private final Regra rTamanho = new Regra( "Pelo menos " + MINIMO + " caracteres" );
    private final Regra rDiferente = new Regra( "Diferente da senha actual" );
    private final Regra rIguais = new Regra( "As duas senhas novas são iguais" );
    private final Regra rMistura = new Regra( "Letras e números (recomendado)" );
    private final JButton btGuardar = new JButton( "Guardar nova senha" );

    /**
     * @param primeiroAcesso true quando vem do início de sessão (senha
     *                       inicial): mostra o aviso de primeiro acesso
     */
    public static void abrir( TbUsuario usuario, boolean primeiroAcesso )
    {
        if ( usuario == null )
        {
            Mensagem.erro( null, "Utilizador não encontrado." );
            return;
        }
        new AlterarSenhaVisao( usuario, primeiroAcesso ).setVisible( true );
    }

    private AlterarSenhaVisao( TbUsuario usuario, boolean primeiroAcesso )
    {
        this.usuario = usuario;
        this.primeiroAcesso = primeiroAcesso;
        setTitle( "Alterar senha" );
        setIconImages( util.ui.MenuWeb.iconesAplicacao() );
        setDefaultCloseOperation( DISPOSE_ON_CLOSE );

        // ---------------------------------------------------------------- cartão
        JLabel cadeado = new JLabel( new IconeCadeado( 54 ) );
        JLabel titulo = new JLabel( "Alterar senha" );
        titulo.setFont( new Font( "Georgia", Font.BOLD, 26 ) );
        titulo.setForeground( util.ui.MenuWeb.AZUL_NOITE );
        JLabel quem = new JLabel( "<html>Utilizador: <b>" + html( usuario.getUserName() ) + "</b>"
                + ( usuario.getNome() == null ? "" : "  ·  " + html( usuario.getNome() ) ) + "</html>" );
        quem.setFont( ComponentesWeb.fonte( Font.PLAIN, 13.5f ) );
        quem.setForeground( ComponentesWeb.TEXTO_SUAVE );
        JPanel textos = ComponentesWeb.transparente( new GridLayout( 2, 1, 0, 2 ) );
        textos.add( titulo );
        textos.add( quem );
        JPanel topo = ComponentesWeb.transparente( new BorderLayout( 14, 0 ) );
        topo.add( cadeado, BorderLayout.WEST );
        topo.add( textos, BorderLayout.CENTER );

        JComponent aviso = null;
        if ( primeiroAcesso )
        {
            JLabel a = new JLabel( "<html><b>Primeiro acesso.</b> A senha que recebeu é provisória: escolha agora uma senha só sua.</html>" );
            a.setFont( ComponentesWeb.fonte( Font.PLAIN, 13f ) );
            a.setForeground( new Color( 146, 64, 14 ) );
            a.setOpaque( true );
            a.setBackground( new Color( 255, 247, 237 ) );
            a.setBorder( BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder( 0, 4, 0, 0, new Color( 245, 158, 11 ) ),
                    BorderFactory.createEmptyBorder( 8, 10, 8, 10 ) ) );
            aviso = a;
        }

        FormularioWeb.campoTexto( pwActual, pwNova, pwConfirmar );
        lbForca.setFont( ComponentesWeb.fonte( Font.BOLD, 12f ) );
        JPanel forca = ComponentesWeb.transparente( new BorderLayout( 10, 0 ) );
        forca.add( medidor, BorderLayout.CENTER );
        forca.add( lbForca, BorderLayout.EAST );

        JPanel regras = ComponentesWeb.transparente( new GridLayout( 2, 2, 10, 4 ) );
        regras.add( rTamanho );
        regras.add( rIguais );
        regras.add( rDiferente );
        regras.add( rMistura );

        ComponentesWeb.botao( btGuardar, ComponentesWeb.Variante.SUCESSO, "/imagens/salvar_16x16.png", "Guardar a nova senha" );
        btGuardar.setPreferredSize( new Dimension( 210, 40 ) );
        btGuardar.addActionListener( e -> guardar() );
        JButton btCancelar = new JButton( "Cancelar" );
        ComponentesWeb.botao( btCancelar, ComponentesWeb.Variante.SECUNDARIO, null, "Fechar sem alterar" );
        btCancelar.setPreferredSize( new Dimension( 120, 40 ) );
        btCancelar.addActionListener( e -> cancelar() );
        JPanel botoes = ComponentesWeb.transparente( new java.awt.FlowLayout( java.awt.FlowLayout.RIGHT, 10, 0 ) );
        botoes.add( btCancelar );
        botoes.add( btGuardar );

        java.util.List<java.awt.Component> partes = new java.util.ArrayList<java.awt.Component>();
        partes.add( topo );
        if ( aviso != null )
        {
            partes.add( aviso );
        }
        partes.add( ComponentesWeb.campo( "Senha actual", comOlho( pwActual, true ) ) );
        partes.add( ComponentesWeb.campo( "Nova senha", comOlho( pwNova, false ) ) );
        partes.add( forca );
        partes.add( ComponentesWeb.campo( "Confirmar a nova senha", comOlho( pwConfirmar, false ) ) );
        partes.add( regras );
        partes.add( botoes );
        JPanel corpo = FormularioWeb.pilha( 14, partes.toArray( new java.awt.Component[ 0 ] ) );

        JPanel cartao = new JPanel( new BorderLayout() )
        {
            @Override
            protected void paintComponent( Graphics g )
            {
                Graphics2D g2 = ( Graphics2D ) g.create();
                g2.setRenderingHint( RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON );
                g2.setColor( new Color( 0, 0, 0, 45 ) );
                g2.fillRoundRect( 4, 6, getWidth() - 8, getHeight() - 8, 22, 22 );
                g2.setColor( Color.WHITE );
                g2.fillRoundRect( 0, 0, getWidth() - 6, getHeight() - 8, 22, 22 );
                g2.dispose();
            }
        };
        cartao.setOpaque( false );
        cartao.setBorder( BorderFactory.createEmptyBorder( 28, 32, 40, 38 ) );
        cartao.add( corpo, BorderLayout.CENTER );
        cartao.setPreferredSize( new Dimension( 560, cartao.getPreferredSize().height ) );

        JPanel fundo = new ComponentesWeb.PainelGradiente( new GridBagLayout(), EstiloUI.AZUL_ESCURO, util.ui.Tema.gradienteFim() );
        fundo.setBorder( BorderFactory.createEmptyBorder( 24, 24, 24, 24 ) );
        fundo.add( cartao );
        setContentPane( fundo );

        // ---------------------------------------------------------------- comportamento
        DocumentListener mudou = new DocumentListener()
        {
            @Override
            public void insertUpdate( DocumentEvent e )
            {
                actualizar();
            }

            @Override
            public void removeUpdate( DocumentEvent e )
            {
                actualizar();
            }

            @Override
            public void changedUpdate( DocumentEvent e )
            {
            }
        };
        pwActual.getDocument().addDocumentListener( mudou );
        pwNova.getDocument().addDocumentListener( mudou );
        pwConfirmar.getDocument().addDocumentListener( mudou );
        pwActual.addActionListener( e -> pwNova.requestFocusInWindow() );
        pwNova.addActionListener( e -> pwConfirmar.requestFocusInWindow() );
        pwConfirmar.addActionListener( e -> guardar() );
        getRootPane().setDefaultButton( btGuardar );
        getRootPane().registerKeyboardAction( e -> cancelar(), javax.swing.KeyStroke.getKeyStroke( "ESCAPE" ),
                JComponent.WHEN_IN_FOCUSED_WINDOW );

        actualizar();
        setMinimumSize( new Dimension( 640, 640 ) );
        setSize( 760, primeiroAcesso ? 760 : 700 );
        setLocationRelativeTo( null );
        SwingUtilities.invokeLater( pwActual::requestFocusInWindow );
    }

    // =====================================================================
    // REGRAS E FORÇA
    // =====================================================================
    private void actualizar()
    {
        String actual = new String( pwActual.getPassword() );
        String nova = new String( pwNova.getPassword() );
        String conf = new String( pwConfirmar.getPassword() );

        rTamanho.setOk( nova.length() >= MINIMO );
        rDiferente.setOk( !nova.isEmpty() && !nova.equals( actual ) );
        rIguais.setOk( !nova.isEmpty() && nova.equals( conf ) );
        rMistura.setOk( nova.matches( ".*[A-Za-z].*" ) && nova.matches( ".*[0-9].*" ) );

        int f = forca( nova );
        medidor.setNivel( f );
        String[] nomes = { " ", "Fraca", "Razoável", "Boa", "Forte" };
        Color[] cores = { CINZA, new Color( 220, 38, 38 ), new Color( 245, 158, 11 ), new Color( 37, 99, 235 ), VERDE };
        lbForca.setText( nomes[ f ] );
        lbForca.setForeground( cores[ f ] );

        btGuardar.setEnabled( !actual.isEmpty() && rTamanho.ok && rDiferente.ok && rIguais.ok );
    }

    /** 0 (vazia) a 4 (forte): tamanho e variedade de caracteres. */
    static int forca( String s )
    {
        if ( s == null || s.isEmpty() )
        {
            return 0;
        }
        int pontos = 0;
        if ( s.length() >= 6 )
        {
            pontos++;
        }
        if ( s.length() >= 10 )
        {
            pontos++;
        }
        int tipos = ( s.matches( ".*[a-z].*" ) ? 1 : 0 ) + ( s.matches( ".*[A-Z].*" ) ? 1 : 0 )
                + ( s.matches( ".*[0-9].*" ) ? 1 : 0 ) + ( s.matches( ".*[^A-Za-z0-9].*" ) ? 1 : 0 );
        pontos += Math.max( 0, tipos - 1 );
        return Math.max( 1, Math.min( 4, pontos ) );
    }

    // =====================================================================
    // GUARDAR
    // =====================================================================
    private void guardar()
    {
        actualizar();
        if ( !btGuardar.isEnabled() )
        {
            Mensagem.aviso( this, "Preencha a senha actual e uma senha nova que cumpra as regras (a verde)." );
            return;
        }
        String actual = new String( pwActual.getPassword() );
        String nova = new String( pwNova.getPassword() );
        try
        {
            String guardada = usuario.getSenha() == null ? "" : usuario.getSenha();
            if ( !guardada.equals( usuarioDao.encriptPass( actual ) ) )
            {
                Mensagem.aviso( this, "A senha actual não está correcta." );
                pwActual.selectAll();
                pwActual.requestFocusInWindow();
                return;
            }
            usuario.setSenha( usuarioDao.encriptPass( nova ) );
            usuario.setDataUltimoAcesso( new Date() );
            usuarioDao.edit( usuario );
            LogActividadeUtil.registar( usuario.getCodigo(), usuario.getUserName(), LogActividadeUtil.MODULO_SISTEMA,
                    LogActividadeUtil.ALTERAR, "tb_usuario", usuario.getCodigo(), "Alterou a própria senha", null, null );
            Mensagem.sucesso( this, "Senha alterada.\n\nEntre de novo com a nova senha." );
            voltarAoInicio();
        }
        catch ( Exception ex )
        {
            ex.printStackTrace();
            Mensagem.erro( this, "Não foi possível guardar a senha:\n" + ex.getMessage() );
        }
    }

    private void cancelar()
    {
        dispose();
        if ( primeiroAcesso )
        {
            // veio do início de sessão (que se fechou): volta a ele
            voltarAoInicio();
        }
    }

    /** Como antes: fecham-se as janelas e abre-se o início de sessão. */
    private void voltarAoInicio()
    {
        dispose();
        util.MetodosUtil.fechar_todas_janelas();
        new visao.LoginVisao( BDConexao.getInstancia() ).setVisible( true );
    }

    // =====================================================================
    // COMPONENTES
    // =====================================================================
    private static JPanel comOlho( JPasswordField campo, boolean focoInicial )
    {
        char eco = campo.getEchoChar();
        JToggleButton olho = new JToggleButton( new IconeOlho( false ) );
        olho.setSelectedIcon( new IconeOlho( true ) );
        olho.setToolTipText( "Mostrar / esconder" );
        olho.setFocusable( false );
        olho.setContentAreaFilled( false );
        olho.setBorderPainted( false );
        olho.setCursor( Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) );
        olho.setPreferredSize( new Dimension( 40, 30 ) );
        olho.addActionListener( e -> campo.setEchoChar( olho.isSelected() ? ( char ) 0 : eco ) );
        JPanel p = ComponentesWeb.transparente( new BorderLayout( 4, 0 ) );
        p.add( campo, BorderLayout.CENTER );
        JPanel direita = ComponentesWeb.transparente( new BorderLayout( 4, 0 ) );
        direita.add( olho, BorderLayout.WEST );
        direita.add( util.ui.TecladoVirtual.botao( campo ), BorderLayout.EAST );
        p.add( direita, BorderLayout.EAST );
        return p;
    }

    private static String html( String s )
    {
        return s == null ? "" : s.replace( "&", "&amp;" ).replace( "<", "&lt;" ).replace( ">", "&gt;" );
    }

    /** Uma regra com visto verde quando cumprida. */
    private static final class Regra extends JLabel
    {
        boolean ok;

        Regra( String texto )
        {
            super( texto );
            setFont( ComponentesWeb.fonte( Font.PLAIN, 12.5f ) );
            setOk( false );
        }

        void setOk( boolean ok )
        {
            this.ok = ok;
            setIcon( new IconeVisto( ok ) );
            setForeground( ok ? new Color( 21, 128, 61 ) : ComponentesWeb.TEXTO_SUAVE );
        }
    }

    /** Barra de força em 4 segmentos. */
    private static final class Medidor extends JComponent
    {
        private int nivel;

        Medidor()
        {
            setPreferredSize( new Dimension( 200, 8 ) );
        }

        void setNivel( int n )
        {
            nivel = n;
            repaint();
        }

        @Override
        protected void paintComponent( Graphics g )
        {
            Graphics2D g2 = ( Graphics2D ) g.create();
            g2.setRenderingHint( RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON );
            Color[] cores = { CINZA, new Color( 220, 38, 38 ), new Color( 245, 158, 11 ), new Color( 37, 99, 235 ), VERDE };
            int esp = 6, w = ( getWidth() - 3 * esp ) / 4, h = 6, y = ( getHeight() - h ) / 2;
            for ( int i = 0; i < 4; i++ )
            {
                g2.setColor( i < nivel ? cores[ nivel ] : new Color( 226, 232, 240 ) );
                g2.fillRoundRect( i * ( w + esp ), y, w, h, h, h );
            }
            g2.dispose();
        }
    }

    /** Círculo verde com visto, ou círculo cinzento vazio. */
    private static final class IconeVisto implements javax.swing.Icon
    {
        private final boolean ok;

        IconeVisto( boolean ok )
        {
            this.ok = ok;
        }

        @Override
        public void paintIcon( java.awt.Component c, Graphics g, int x, int y )
        {
            Graphics2D g2 = ( Graphics2D ) g.create();
            g2.setRenderingHint( RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON );
            if ( ok )
            {
                g2.setColor( VERDE );
                g2.fillOval( x, y, 15, 15 );
                g2.setColor( Color.WHITE );
                g2.setStroke( new BasicStroke( 2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND ) );
                g2.drawPolyline( new int[] { x + 4, x + 7, x + 11 }, new int[] { y + 8, y + 11, y + 5 }, 3 );
            }
            else
            {
                g2.setColor( new Color( 203, 213, 225 ) );
                g2.setStroke( new BasicStroke( 1.6f ) );
                g2.drawOval( x + 1, y + 1, 13, 13 );
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth()
        {
            return 18;
        }

        @Override
        public int getIconHeight()
        {
            return 16;
        }
    }

    /** Olho aberto / riscado. */
    private static final class IconeOlho implements javax.swing.Icon
    {
        private final boolean aberto;

        IconeOlho( boolean aberto )
        {
            this.aberto = aberto;
        }

        @Override
        public void paintIcon( java.awt.Component c, Graphics g, int x, int y )
        {
            Graphics2D g2 = ( Graphics2D ) g.create();
            g2.setRenderingHint( RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON );
            g2.setColor( aberto ? new Color( 37, 99, 235 ) : new Color( 100, 116, 139 ) );
            g2.setStroke( new BasicStroke( 1.8f ) );
            java.awt.geom.Path2D olho = new java.awt.geom.Path2D.Double();
            olho.moveTo( x + 1, y + 8 );
            olho.quadTo( x + 11, y - 2, x + 21, y + 8 );
            olho.quadTo( x + 11, y + 18, x + 1, y + 8 );
            g2.draw( olho );
            g2.fillOval( x + 8, y + 5, 6, 6 );
            if ( !aberto )
            {
                g2.drawLine( x + 3, y + 15, x + 19, y + 1 );
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth()
        {
            return 22;
        }

        @Override
        public int getIconHeight()
        {
            return 16;
        }
    }

    /** Cadeado num círculo azul. */
    private static final class IconeCadeado implements javax.swing.Icon
    {
        private final int d;

        IconeCadeado( int d )
        {
            this.d = d;
        }

        @Override
        public void paintIcon( java.awt.Component c, Graphics g, int x, int y )
        {
            Graphics2D g2 = ( Graphics2D ) g.create();
            g2.setRenderingHint( RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON );
            g2.setColor( new Color( 219, 234, 254 ) );
            g2.fillOval( x, y, d, d );
            g2.setColor( new Color( 30, 64, 175 ) );
            int cw = d * 2 / 5, ch = d / 3, cx = x + ( d - cw ) / 2, cy = y + d / 2 - 2;
            g2.setStroke( new BasicStroke( d / 14f ) );
            g2.drawArc( cx + cw / 6, cy - ch * 3 / 4, cw * 2 / 3, ch * 5 / 4, 0, 180 );
            g2.fillRoundRect( cx, cy, cw, ch, 6, 6 );
            g2.setColor( new Color( 219, 234, 254 ) );
            g2.fillOval( x + d / 2 - 3, cy + ch / 2 - 4, 6, 6 );
            g2.dispose();
        }

        @Override
        public int getIconWidth()
        {
            return d;
        }

        @Override
        public int getIconHeight()
        {
            return d;
        }
    }
}
