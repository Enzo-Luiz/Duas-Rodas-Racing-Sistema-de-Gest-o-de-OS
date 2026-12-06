package br.com.oficina.dao;

import br.com.oficina.model.Usuario;
import br.com.oficina.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UsuarioDAO {

    private static boolean estruturaVerificada = false;

    // Garante que bancos ja existentes recebam a coluna perfil e a conta de funcionario
    private synchronized void garantirEstruturaUsuarios(Connection conn) {
        if (estruturaVerificada) {
            return;
        }
        try {
            DatabaseMetaData meta = conn.getMetaData();
            try (ResultSet rs = meta.getColumns(null, null, "usuario", "perfil")) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate("ALTER TABLE usuario ADD COLUMN perfil VARCHAR(20) NOT NULL DEFAULT 'ADMIN'");
                    }
                }
            }

            // Garante conta do Administrador com perfil ADMIN e conta de Funcionario com perfil FUNCIONARIO
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("UPDATE usuario SET perfil = 'ADMIN' WHERE login = 'admin'");
                st.executeUpdate("UPDATE usuario SET perfil = 'FUNCIONARIO' WHERE login IN ('atendente', 'funcionario')");
                st.executeUpdate("INSERT IGNORE INTO usuario (login, senha, nome, perfil) VALUES ('funcionario', 'func123', 'Funcionário', 'FUNCIONARIO')");
            }
            estruturaVerificada = true;
        } catch (SQLException ignored) {
        }
    }

    public Usuario autenticar(String login, String senha) throws SQLException {
        String sql = "SELECT id, login, senha, nome, perfil FROM usuario WHERE login = ? AND senha = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = ConnectionFactory.getConnection();
            garantirEstruturaUsuarios(conn);
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, login);
            stmt.setString(2, senha);
            rs = stmt.executeQuery();

            if (rs.next()) {
                Usuario u = new Usuario();
                u.setId(rs.getInt("id"));
                u.setLogin(rs.getString("login"));
                u.setSenha(rs.getString("senha"));
                u.setNome(rs.getString("nome"));
                u.setPerfil(rs.getString("perfil"));
                return u;
            }
            return null;
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt, rs);
        }
    }
}
