/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package visao;

import java.awt.Cursor;
import java.awt.FlowLayout;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import util.RestauroBackup;
import util.acerto.AcertoBD;

/**
 *
 * @author marti
 */
public class BackupRestoreJDBC extends javax.swing.JFrame
{

    private JTextField txtLocalBackup, txtArquivoRestore;
    private JButton btnEscolherBackup, btnFazerBackup, btnEscolherRestore, btnFazerRestore, btnSairBackup, btnSairRestore;
    private JComboBox<String> cmbDestino;
    private JPanel painelBackup;
private JPanel painelRestore;


    // outros atributos...
    private String ultimoBackup;  // <<--- declara aqui

    /** Onde se procura o backup quando não se escolhe nenhum. */
    private static final File PASTA_BACKUPS = new File( "C:\\Kitanda\\Backups" );

    /**
     * Creates new form BackupRestoreJDBC
     */
    public BackupRestoreJDBC()
    {

//        initComponents();
        setTitle( "Backup e Restore de Registros - JDBC" );
        setSize( 600, 250 );
//        setDefaultCloseOperation( JFrame.EXIT_ON_CLOSE );
            setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

    // ❗ Adiciona listener para mostrar aviso ao usuário
    addWindowListener(new java.awt.event.WindowAdapter() {
        @Override
        public void windowClosing(java.awt.event.WindowEvent e) {
            util.ui.Mensagem.showMessageDialog(null, "Use o botão 'Sair' para fechar o formulário.");
        }
    });
        setLocationRelativeTo( null );

        JTabbedPane abas = new JTabbedPane();
        painelBackup = new JPanel(new FlowLayout());
painelRestore = new JPanel(new FlowLayout());

        // Aba Backup
        JPanel painelBackup = new JPanel( new FlowLayout() );
        txtLocalBackup = new JTextField( 25 );
        btnEscolherBackup = new JButton( "Selecionar Diretório" );
        btnFazerBackup = new JButton( "Fazer Backup" );

        painelBackup.add( new JLabel( "Diretório:" ) );
        painelBackup.add( txtLocalBackup );
        painelBackup.add( btnEscolherBackup );
        painelBackup.add( btnFazerBackup );
        
        btnSairBackup = new JButton("Sair");
btnSairBackup.addActionListener(e -> this.dispose()); // fecha a janela atual
painelBackup.add(btnSairBackup);




        btnEscolherBackup.addActionListener( e -> escolherLocalBackup() );

        btnFazerBackup.addActionListener( e ->
        {
            String nomeBanco = "kitanda_db"; // define aqui o nome do banco
            String caminhoArquivo = txtLocalBackup.getText().trim(); // diretório escolhido pelo usuário

            if ( caminhoArquivo.isEmpty() )
            {
                util.ui.Mensagem.showMessageDialog( this, "Escolha o diretório para salvar o backup." );
                return;
            }

            // acrescenta o nome do arquivo ao diretório
            String arquivoCompleto = caminhoArquivo + File.separator + "backup.sql";

            fazerBackup( nomeBanco, arquivoCompleto );

        } );

        abas.addTab( "Backup", painelBackup );

        // Aba Restore
        JPanel painelRestore = new JPanel( new FlowLayout() );
        txtArquivoRestore = new JTextField( 25 );
        btnEscolherRestore = new JButton( "Selecionar Arquivo" );
        btnFazerRestore = new JButton( "Fazer Restore" );

        painelRestore.add( new JLabel( "Arquivo:" ) );
        painelRestore.add( txtArquivoRestore );
        painelRestore.add( btnEscolherRestore );
        cmbDestino = new JComboBox<>();
        cmbDestino.setEditable( true );
        carregarBases();
        painelRestore.add( new JLabel( "Base de dados de destino:" ) );
        painelRestore.add( cmbDestino );
        painelRestore.add( btnFazerRestore );
        btnSairRestore = new JButton("Sair");
btnSairRestore.addActionListener(e -> this.dispose()); // fecha a janela atual
painelRestore.add(btnSairRestore);
        btnEscolherRestore.addActionListener( e -> escolherArquivoRestore() );
        btnFazerRestore.addActionListener( e -> fazerRestore() );

        abas.addTab( "Restore", painelRestore );

        add( abas );
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings( "unchecked" )
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main( String args[] )
    {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try
        {
            for ( javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels() )
            {
                if ( "Nimbus".equals( info.getName() ) )
                {
                    javax.swing.UIManager.setLookAndFeel( info.getClassName() );
                    break;
                }
            }
        }
        catch ( ClassNotFoundException ex )
        {
            java.util.logging.Logger.getLogger( BackupRestoreJDBC.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( InstantiationException ex )
        {
            java.util.logging.Logger.getLogger( BackupRestoreJDBC.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( IllegalAccessException ex )
        {
            java.util.logging.Logger.getLogger( BackupRestoreJDBC.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        catch ( javax.swing.UnsupportedLookAndFeelException ex )
        {
            java.util.logging.Logger.getLogger( BackupRestoreJDBC.class.getName() ).log( java.util.logging.Level.SEVERE, null, ex );
        }
        //</editor-fold>

        /* Create and display the form */
        SwingUtilities.invokeLater( () -> new BackupRestoreJDBC().setVisible( true ) );

    }

    private void escolherLocalBackup()
    {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode( JFileChooser.DIRECTORIES_ONLY );
        if ( chooser.showSaveDialog( this ) == JFileChooser.APPROVE_OPTION )
        {
            txtLocalBackup.setText( chooser.getSelectedFile().getAbsolutePath() );
        }
    }

    public void fazerBackup( String nomeBanco, String caminhoArquivo )
    {
        try ( Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/" + nomeBanco + "?zeroDateTimeBehavior=convertToNull",
                "root", "DoV90x?#" ) )
        {

            Statement stmt = conn.createStatement();
            DatabaseMetaData meta = conn.getMetaData();

            // Pega todas as tabelas existentes no schema
            ResultSet tabelas = meta.getTables( nomeBanco, null, "%", new String[]
            {
                "TABLE"
            } );

            try ( BufferedWriter bw = new BufferedWriter( new FileWriter( caminhoArquivo ) ) )
            {
                while ( tabelas.next() )
                {
                    String tabela = tabelas.getString( "TABLE_NAME" );

                    ResultSet rs = stmt.executeQuery( "SELECT * FROM `" + tabela + "`" );
                    ResultSetMetaData rsmd = rs.getMetaData();
                    int colunas = rsmd.getColumnCount();

                    while ( rs.next() )
                    {
                        StringBuilder linha = new StringBuilder( "INSERT INTO `" + tabela + "` VALUES(" );
                        for ( int i = 1; i <= colunas; i++ )
                        {
                            Object valor = rs.getObject( i );

                            if ( valor == null )
                            {
                                linha.append( "NULL" );
                            }
                            else if ( valor instanceof Number )
                            {
                                // números não precisam de aspas
                                linha.append( valor.toString() );
                            }
                            else if ( valor instanceof Boolean )
                            {
                                // true/false para 1/0
                                linha.append( (Boolean) valor ? 1 : 0 );
                            }
                            else if ( valor instanceof java.sql.Timestamp || valor instanceof java.sql.Date )
                            {
                                linha.append( "'" ).append( valor.toString() ).append( "'" );
                            }
                            else
                            {
                                // strings: escapa aspas simples
                                String str = valor.toString().replace( "'", "''" );
                                linha.append( "'" ).append( str ).append( "'" );
                            }

                            if ( i < colunas )
                            {
                                linha.append( ", " );
                            }
                        }
                        linha.append( ");" );
                        bw.write( linha.toString() );
                        bw.newLine();
                    }
                    rs.close(); // fecha o ResultSet de cada tabela
                }
            }

            // Atualiza variável do último backup
            ultimoBackup = caminhoArquivo;

            util.ui.Mensagem.showMessageDialog( null, "✅ Backup concluído com sucesso!" );
        }
        catch ( Exception e )
        {
            e.printStackTrace();
            util.ui.Mensagem.showMessageDialog( null, "❌ Erro no backup: " + e.getMessage() );
        }
    }

    private void escolherArquivoRestore()
    {
        JFileChooser chooser = new JFileChooser( PASTA_BACKUPS.isDirectory() ? PASTA_BACKUPS : null );
        chooser.setFileFilter( new FileNameExtensionFilter( "Backups (*.enc, *.sql)", "enc", "sql" ) );
        if ( chooser.showOpenDialog( this ) == JFileChooser.APPROVE_OPTION )
        {
            txtArquivoRestore.setText( chooser.getSelectedFile().getAbsolutePath() );
        }
    }

    private void carregarBases()
    {
        try
        {
            for ( String bd : RestauroBackup.bases() )
            {
                cmbDestino.addItem( bd );
            }
        }
        catch ( Exception e )
        {
            e.printStackTrace(); // continua a poder escrever-se o nome
        }
        cmbDestino.setSelectedItem( "kitanda_db" );
    }

    /** O ficheiro escolhido; sem escolha, o backup mais recente de C:\\Kitanda\\Backups. */
    private File ficheiroDoRestore()
    {
        String escolhido = txtArquivoRestore.getText().trim();
        if ( !escolhido.isEmpty() )
        {
            File f = new File( escolhido );
            if ( !f.isFile() )
            {
                util.ui.Mensagem.erro( this, "O ficheiro não existe: " + escolhido );
                return null;
            }
            return f;
        }
        File[] arquivos = PASTA_BACKUPS.listFiles( ( dir, name )
                -> name.toLowerCase().endsWith( ".sql" ) || name.toLowerCase().endsWith( ".enc" ) );
        if ( arquivos == null || arquivos.length == 0 )
        {
            util.ui.Mensagem.aviso( this, "Seleccione o ficheiro do backup. Não há nenhum em " + PASTA_BACKUPS + "." );
            return null;
        }
        Arrays.sort( arquivos, Comparator.comparingLong( File::lastModified ).reversed() );
        txtArquivoRestore.setText( arquivos[ 0 ].getAbsolutePath() );
        return arquivos[ 0 ];
    }

    private void fazerRestore()
    {
        File arquivo = ficheiroDoRestore();
        if ( arquivo == null )
        {
            return;
        }
        String destino = String.valueOf( cmbDestino.getEditor().getItem() ).trim();
        if ( !RestauroBackup.nomeValido( destino ) )
        {
            util.ui.Mensagem.aviso( this, "Indique a base de dados de destino (só letras, números e _)." );
            return;
        }

        boolean existe;
        try
        {
            existe = RestauroBackup.bases().stream().anyMatch( destino::equalsIgnoreCase );
        }
        catch ( Exception e )
        {
            e.printStackTrace();
            util.ui.Mensagem.erro( this, "Sem ligação ao servidor MySQL: " + e.getMessage() );
            return;
        }
        String pergunta = "Ficheiro: " + arquivo.getName() + "\nData: "
                + new SimpleDateFormat( "dd/MM/yyyy HH:mm" ).format( new Date( arquivo.lastModified() ) ) + "\n\n"
                + ( existe
                        ? "A base de dados " + destino + " já existe e os dados actuais serão SUBSTITUÍDOS pelos do backup.\n"
                        + "Antes disso é feita uma cópia de segurança. Ninguém deve usar o sistema durante o restauro."
                        : "Será criada a base de dados " + destino + "." );
        if ( !util.ui.Mensagem.confirmar( this, pergunta ) )
        {
            return;
        }
        restaurarEmSegundoPlano( arquivo, destino, existe, null );
    }

    private void restaurarEmSegundoPlano( File arquivo, String destino, boolean existe, String senhaBackup )
    {
        ocupado( true );
        new SwingWorker<String, Void>()
        {
            private File copia;

            @Override
            protected String doInBackground() throws Exception
            {
                File sql = arquivo;
                try
                {
                    if ( RestauroBackup.encriptado( arquivo ) )
                    {
                        sql = RestauroBackup.desencriptar( arquivo, senhaBackup );
                    }
                    boolean completo = RestauroBackup.temEstrutura( sql );
                    if ( completo && !RestauroBackup.completo( sql ) )
                    {
                        throw new IOException( "O backup está incompleto (falta o fim do ficheiro). Nada foi alterado." );
                    }
                    if ( !completo && !existe )
                    {
                        throw new IOException( "Este backup só tem registos, sem a estrutura das tabelas: "
                                + "escolha uma base de dados que já exista." );
                    }
                    if ( existe )
                    {
                        copia = AcertoBD.copiaDeSeguranca( destino );
                    }
                    return completo
                            ? RestauroBackup.restaurar( sql, destino ) + " tabelas restauradas em " + destino + "."
                            : restaurarRegistos( sql, destino );
                }
                finally
                {
                    if ( sql != arquivo )
                    {
                        sql.delete(); // dados dos clientes: não ficam desencriptados no disco
                    }
                }
            }

            @Override
            protected void done()
            {
                ocupado( false );
                String onde = copia == null ? "" : "\n\nOs dados anteriores estão em:\n" + copia.getAbsolutePath();
                try
                {
                    util.ui.Mensagem.sucesso( BackupRestoreJDBC.this, "Restore concluído! " + get()
                            + onde + "\n\nReinicie o sistema antes de continuar." );
                }
                catch ( Exception ex )
                {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    if ( causa instanceof RestauroBackup.SenhaErrada )
                    {
                        String nova = pedirSenha( senhaBackup != null );
                        if ( nova != null )
                        {
                            restaurarEmSegundoPlano( arquivo, destino, existe, nova );
                        }
                        return;
                    }
                    causa.printStackTrace();
                    util.ui.Mensagem.erro( BackupRestoreJDBC.this, "Erro no restore: " + causa.getMessage() + onde );
                }
            }
        }.execute();
    }

    private String pedirSenha( boolean repetida )
    {
        JPasswordField campo = new JPasswordField( 20 );
        Object[] conteudo =
        {
            repetida ? "Senha errada, ou ficheiro danificado. Tente de novo:"
            : "Este backup não abre com a senha do sistema. Senha do backup:", campo
        };
        int r = JOptionPane.showConfirmDialog( this, conteudo, "Senha do backup", JOptionPane.OK_CANCEL_OPTION );
        return r == JOptionPane.OK_OPTION && campo.getPassword().length > 0 ? new String( campo.getPassword() ) : null;
    }

    private void ocupado( boolean sim )
    {
        btnFazerRestore.setEnabled( !sim );
        btnEscolherRestore.setEnabled( !sim );
        btnFazerBackup.setEnabled( !sim );
        btnSairRestore.setEnabled( !sim );
        btnSairBackup.setEnabled( !sim );
        btnFazerRestore.setText( sim ? "A restaurar..." : "Fazer Restore" );
        setCursor( Cursor.getPredefinedCursor( sim ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR ) );
    }

    /** Ficheiros do separador Backup: só INSERT, um por linha, sobre tabelas que já existem. */
    private static String restaurarRegistos( File sql, String destino ) throws Exception
    {
        int count = 0;
        int falhas = 0;
        String primeiraFalha = null;
        Set<String> tabelas = new HashSet<>();
        try ( Connection conn = RestauroBackup.ligar( destino ); Statement st = conn.createStatement();
                BufferedReader reader = new BufferedReader( new FileReader( sql ) ) )
        {
            st.execute( "SET FOREIGN_KEY_CHECKS=0" );
            String linha;
            while ( ( linha = reader.readLine() ) != null )
            {
                linha = linha.trim();
                if ( !linha.startsWith( "INSERT INTO `" ) )
                {
                    continue;
                }
                try
                {
                    String nomeTabela = linha.split( "`" )[ 1 ];
                    if ( tabelas.add( nomeTabela ) )
                    {
                        st.execute( "TRUNCATE TABLE `" + nomeTabela + "`" );
                    }
                    st.executeUpdate( linha );
                    count++;
                }
                catch ( SQLException e )
                {
                    falhas++;
                    if ( primeiraFalha == null )
                    {
                        primeiraFalha = e.getMessage();
                    }
                }
            }
            st.execute( "SET FOREIGN_KEY_CHECKS=1" );
        }
        if ( count == 0 && falhas == 0 )
        {
            throw new IOException( "O ficheiro não tem registos para restaurar. Nada foi alterado." );
        }
        if ( falhas > 0 )
        {
            throw new IOException( count + " registos restaurados, mas " + falhas + " falharam. Primeiro erro: " + primeiraFalha );
        }
        return count + " registos restaurados em " + destino + ".";
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
