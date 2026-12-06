package br.com.oficina.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ConnectionFactory {
    
    // Configuracoes de conexao com o MySQL 8
    private static final String URL = "jdbc:mysql://localhost:3306/oficina_motos?useTimezone=true&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USUARIO = "root";
    private static final String SENHA = ""; // Altere aqui se o seu MySQL tiver senha (ex: "root" ou "1234")

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USUARIO, SENHA);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver JDBC do MySQL nao encontrado no projeto.", e);
        }
    }

    public static void fecharConexao(Connection conn, Statement stmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.err.println("Erro ao fechar recursos do banco: " + e.getMessage());
        }
    }

    public static void fecharConexao(Connection conn, Statement stmt) {
        fecharConexao(conn, stmt, null);
    }
}

