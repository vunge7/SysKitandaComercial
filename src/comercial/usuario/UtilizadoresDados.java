package comercial.usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import util.BDConexao;
import util.LogActividadeUtil;

/**
 * Utilizadores do sistema (tb_usuario): lista, leitura, gravação e o estado
 * activo / desactivado.
 *
 * Desactivado = status 'Desactivo' e idStatus 2 (tb_status "Desactivo"): não
 * entra no sistema (LoginVisao) e não aparece nas listas de utilizadores
 * (permissões, escolhas). Os dados e o histórico ficam; volta-se a activar
 * aqui. Os utilizadores nunca se apagam (têm vendas, caixas, registos).
 */
public final class UtilizadoresDados
{

    public static final String ACTIVO = "Activo";
    public static final String DESACTIVO = "Desactivo";
    public static final int ID_STATUS_NORMAL = 1;
    public static final int ID_STATUS_DESACTIVO = 2;

    /** Condição SQL para "utilizador activo" (alias opcional, ex.: "u."). */
    public static String condicaoActivo( String alias )
    {
        String a = alias == null ? "" : alias;
        return "(COALESCE(" + a + "status, '') <> 'Desactivo' AND COALESCE(" + a + "idStatus, 1) <> 2)";
    }

    private UtilizadoresDados()
    {
    }

    /** Uma linha da lista. */
    public static final class Linha
    {
        public int codigo;
        public String nome, userName, categoria, sexo;
        public boolean activo;
        public java.util.Date ultimoAcesso;
    }

    /** O utilizador completo, para o formulário. */
    public static final class Utilizador
    {
        public int codigo;
        public String nome = "", userName = "", telefone = "", email = "", endereco = "";
        public java.util.Date dataNascimento;
        public int codigoSexo = 1, idTipoUsuario = 2;
        public boolean activo = true;
        public java.util.Date ultimoAcesso;
    }

    /** Opção de uma lista (sexo, categoria). */
    public static final class Opcao
    {
        public final int codigo;
        public final String texto;

        public Opcao( int codigo, String texto )
        {
            this.codigo = codigo;
            this.texto = texto;
        }

        @Override
        public String toString()
        {
            return texto;
        }
    }

    private static Connection cn() throws SQLException
    {
        return BDConexao.getConexao();
    }

    public static List<Linha> listar( boolean incluirDesactivados, String filtro )
    {
        List<Linha> l = new ArrayList<Linha>();
        String f = filtro == null ? "" : filtro.trim();
        String sql = "SELECT u.codigo, u.nome, u.userName, t.descricao, s.designacao,"
                + " " + condicaoActivo( "u." ) + " AS activo, u.dataUltimoAcesso"
                + " FROM tb_usuario u"
                + " LEFT JOIN tb_tipo_usuario t ON t.idTipoUsuario = u.idTipoUsuario"
                + " LEFT JOIN tb_sexo s ON s.codigo = u.codigo_sexo"
                + " WHERE 1 = 1"
                + ( incluirDesactivados ? "" : " AND " + condicaoActivo( "u." ) )
                + ( f.isEmpty() ? "" : " AND (u.nome LIKE ? OR u.userName LIKE ?)" )
                + " ORDER BY " + condicaoActivo( "u." ) + " DESC, u.nome";
        try ( PreparedStatement ps = cn().prepareStatement( sql ) )
        {
            if ( !f.isEmpty() )
            {
                ps.setString( 1, "%" + f + "%" );
                ps.setString( 2, "%" + f + "%" );
            }
            try ( ResultSet rs = ps.executeQuery() )
            {
                while ( rs.next() )
                {
                    Linha x = new Linha();
                    x.codigo = rs.getInt( 1 );
                    x.nome = texto( rs.getString( 2 ) );
                    x.userName = texto( rs.getString( 3 ) );
                    x.categoria = texto( rs.getString( 4 ) );
                    x.sexo = texto( rs.getString( 5 ) );
                    x.activo = rs.getInt( 6 ) == 1;
                    x.ultimoAcesso = rs.getTimestamp( 7 );
                    l.add( x );
                }
            }
        }
        catch ( SQLException e )
        {
            e.printStackTrace();
        }
        return l;
    }

    public static Utilizador ler( int codigo )
    {
        String sql = "SELECT codigo, nome, userName, telefone, email, endereco, dataNascimento, codigo_sexo, idTipoUsuario,"
                + " " + condicaoActivo( "" ) + ", dataUltimoAcesso FROM tb_usuario WHERE codigo = ?";
        try ( PreparedStatement ps = cn().prepareStatement( sql ) )
        {
            ps.setInt( 1, codigo );
            try ( ResultSet rs = ps.executeQuery() )
            {
                if ( rs.next() )
                {
                    Utilizador u = new Utilizador();
                    u.codigo = rs.getInt( 1 );
                    u.nome = texto( rs.getString( 2 ) );
                    u.userName = texto( rs.getString( 3 ) );
                    u.telefone = texto( rs.getString( 4 ) );
                    u.email = texto( rs.getString( 5 ) );
                    u.endereco = texto( rs.getString( 6 ) );
                    u.dataNascimento = rs.getDate( 7 );
                    u.codigoSexo = rs.getInt( 8 );
                    u.idTipoUsuario = rs.getInt( 9 );
                    u.activo = rs.getInt( 10 ) == 1;
                    u.ultimoAcesso = rs.getTimestamp( 11 );
                    return u;
                }
            }
        }
        catch ( SQLException e )
        {
            e.printStackTrace();
        }
        return null;
    }

    public static List<Opcao> sexos()
    {
        return opcoes( "SELECT codigo, designacao FROM tb_sexo ORDER BY codigo" );
    }

    public static List<Opcao> categorias()
    {
        return opcoes( "SELECT idTipoUsuario, descricao FROM tb_tipo_usuario ORDER BY idTipoUsuario" );
    }

    private static List<Opcao> opcoes( String sql )
    {
        List<Opcao> l = new ArrayList<Opcao>();
        try ( Statement st = cn().createStatement(); ResultSet rs = st.executeQuery( sql ) )
        {
            while ( rs.next() )
            {
                l.add( new Opcao( rs.getInt( 1 ), texto( rs.getString( 2 ) ).replace( "Femenino", "Feminino" ) ) );
            }
        }
        catch ( SQLException e )
        {
            e.printStackTrace();
        }
        return l;
    }

    /** Outro utilizador (que não {@code excepto}) já usa este nome de acesso? */
    public static boolean userNameEmUso( String userName, int excepto )
    {
        try ( PreparedStatement ps = cn().prepareStatement(
                "SELECT COUNT(*) FROM tb_usuario WHERE LOWER(TRIM(userName)) = LOWER(TRIM(?)) AND codigo <> ?" ) )
        {
            ps.setString( 1, userName );
            ps.setInt( 2, excepto );
            try ( ResultSet rs = ps.executeQuery() )
            {
                return rs.next() && rs.getInt( 1 ) > 0;
            }
        }
        catch ( SQLException e )
        {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Novo utilizador com a senha inicial (no 1.º acesso o sistema pede para a
     * mudar: dataUltimoAcesso fica a NULL). Devolve o código.
     */
    public static int criar( Utilizador u, String senhaInicial ) throws SQLException
    {
        String sql = "INSERT INTO tb_usuario (nome, senha, status, dataNascimento, telefone, email, endereco, codigo_sexo,"
                + " userName, idTipoUsuario, idStatus) VALUES (?, encript_pass(?), ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try ( PreparedStatement ps = cn().prepareStatement( sql, Statement.RETURN_GENERATED_KEYS ) )
        {
            ps.setString( 1, u.nome );
            ps.setString( 2, senhaInicial );
            ps.setString( 3, ACTIVO );
            ps.setDate( 4, u.dataNascimento == null ? null : new java.sql.Date( u.dataNascimento.getTime() ) );
            ps.setString( 5, u.telefone );
            ps.setString( 6, u.email );
            ps.setString( 7, u.endereco == null ? "" : u.endereco );
            ps.setInt( 8, u.codigoSexo );
            ps.setString( 9, u.userName );
            ps.setInt( 10, u.idTipoUsuario );
            ps.setInt( 11, ID_STATUS_NORMAL );
            ps.executeUpdate();
            int codigo = 0;
            try ( ResultSet k = ps.getGeneratedKeys() )
            {
                if ( k.next() )
                {
                    codigo = k.getInt( 1 );
                }
            }
            LogActividadeUtil.registar( LogActividadeUtil.MODULO_SISTEMA, LogActividadeUtil.CRIAR, "tb_usuario", codigo,
                    "Criou o utilizador: " + u.userName + " (" + u.nome + ") | Senha inicial definida" );
            return codigo;
        }
    }

    /** Altera os dados (não mexe na senha nem no estado). */
    public static void actualizar( Utilizador u ) throws SQLException
    {
        String sql = "UPDATE tb_usuario SET nome = ?, dataNascimento = ?, telefone = ?, email = ?, endereco = ?,"
                + " codigo_sexo = ?, userName = ?, idTipoUsuario = ? WHERE codigo = ?";
        try ( PreparedStatement ps = cn().prepareStatement( sql ) )
        {
            ps.setString( 1, u.nome );
            ps.setDate( 2, u.dataNascimento == null ? null : new java.sql.Date( u.dataNascimento.getTime() ) );
            ps.setString( 3, u.telefone );
            ps.setString( 4, u.email );
            ps.setString( 5, u.endereco == null ? "" : u.endereco );
            ps.setInt( 6, u.codigoSexo );
            ps.setString( 7, u.userName );
            ps.setInt( 8, u.idTipoUsuario );
            ps.setInt( 9, u.codigo );
            ps.executeUpdate();
        }
        LogActividadeUtil.registar( LogActividadeUtil.MODULO_SISTEMA, LogActividadeUtil.ALTERAR, "tb_usuario", u.codigo,
                "Alterou o utilizador: " + u.userName + " (" + u.nome + ")" );
    }

    /** Activa ou desactiva (desactivado: não entra e não aparece nas listas). */
    public static void definirActivo( int codigo, boolean activo, String nome ) throws SQLException
    {
        try ( PreparedStatement ps = cn().prepareStatement( "UPDATE tb_usuario SET status = ?, idStatus = ? WHERE codigo = ?" ) )
        {
            ps.setString( 1, activo ? ACTIVO : DESACTIVO );
            ps.setInt( 2, activo ? ID_STATUS_NORMAL : ID_STATUS_DESACTIVO );
            ps.setInt( 3, codigo );
            ps.executeUpdate();
        }
        LogActividadeUtil.registar( LogActividadeUtil.MODULO_SISTEMA, LogActividadeUtil.ALTERAR, "tb_usuario", codigo,
                ( activo ? "Activou" : "Desactivou" ) + " o utilizador: " + nome );
    }

    /** Administradores activos além deste (não se desactiva o último). */
    public static int outrosAdministradoresActivos( int codigo )
    {
        try ( PreparedStatement ps = cn().prepareStatement( "SELECT COUNT(*) FROM tb_usuario WHERE idTipoUsuario = 1 AND codigo <> ? AND "
                + condicaoActivo( "" ) ) )
        {
            ps.setInt( 1, codigo );
            try ( ResultSet rs = ps.executeQuery() )
            {
                return rs.next() ? rs.getInt( 1 ) : 0;
            }
        }
        catch ( SQLException e )
        {
            e.printStackTrace();
            return 1;
        }
    }

    private static String texto( String s )
    {
        return s == null ? "" : s.trim();
    }
}
