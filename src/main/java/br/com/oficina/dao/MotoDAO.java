package br.com.oficina.dao;

import br.com.oficina.model.Cliente;
import br.com.oficina.model.Moto;
import br.com.oficina.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MotoDAO {

    public void inserir(Moto moto) throws SQLException {
        String sql = "INSERT INTO moto (id_cliente, placa, marca, modelo, ano) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = ConnectionFactory.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, moto.getCliente().getId());
            stmt.setString(2, moto.getPlaca());
            stmt.setString(3, moto.getMarca());
            stmt.setString(4, moto.getModelo());
            stmt.setInt(5, moto.getAno());
            stmt.executeUpdate();

            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                moto.setId(rs.getInt(1));
            }
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt, rs);
        }
    }

    public void alterar(Moto moto) throws SQLException {
        String sql = "UPDATE moto SET id_cliente = ?, placa = ?, marca = ?, modelo = ?, ano = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = ConnectionFactory.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, moto.getCliente().getId());
            stmt.setString(2, moto.getPlaca());
            stmt.setString(3, moto.getMarca());
            stmt.setString(4, moto.getModelo());
            stmt.setInt(5, moto.getAno());
            stmt.setInt(6, moto.getId());
            stmt.executeUpdate();
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt);
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM moto WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = ConnectionFactory.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt);
        }
    }

    public Moto buscarPorId(int id) throws SQLException {
        String sql = "SELECT m.id, m.id_cliente, m.placa, m.marca, m.modelo, m.ano, " +
                     "c.nome AS cliente_nome, c.cpf AS cliente_cpf, c.telefone AS cliente_telefone " +
                     "FROM moto m " +
                     "INNER JOIN cliente c ON m.id_cliente = c.id " +
                     "WHERE m.id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = ConnectionFactory.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                Cliente c = new Cliente(
                    rs.getInt("id_cliente"),
                    rs.getString("cliente_nome"),
                    rs.getString("cliente_cpf"),
                    rs.getString("cliente_telefone")
                );
                return new Moto(
                    rs.getInt("id"),
                    c,
                    rs.getString("placa"),
                    rs.getString("marca"),
                    rs.getString("modelo"),
                    rs.getInt("ano")
                );
            }
            return null;
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt, rs);
        }
    }

    public Moto buscarPorPlaca(String placa) throws SQLException {
        String sql = "SELECT m.id, m.id_cliente, m.placa, m.marca, m.modelo, m.ano, " +
                     "c.nome AS cliente_nome, c.cpf AS cliente_cpf, c.telefone AS cliente_telefone " +
                     "FROM moto m " +
                     "INNER JOIN cliente c ON m.id_cliente = c.id " +
                     "WHERE m.placa = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = ConnectionFactory.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, placa);
            rs = stmt.executeQuery();

            if (rs.next()) {
                Cliente c = new Cliente(
                    rs.getInt("id_cliente"),
                    rs.getString("cliente_nome"),
                    rs.getString("cliente_cpf"),
                    rs.getString("cliente_telefone")
                );
                return new Moto(
                    rs.getInt("id"),
                    c,
                    rs.getString("placa"),
                    rs.getString("marca"),
                    rs.getString("modelo"),
                    rs.getInt("ano")
                );
            }
            return null;
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt, rs);
        }
    }

    public List<Moto> listarTodas() throws SQLException {
        String sql = "SELECT m.id, m.id_cliente, m.placa, m.marca, m.modelo, m.ano, " +
                     "c.nome AS cliente_nome, c.cpf AS cliente_cpf, c.telefone AS cliente_telefone " +
                     "FROM moto m " +
                     "INNER JOIN cliente c ON m.id_cliente = c.id " +
                     "ORDER BY m.id";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Moto> lista = new ArrayList<>();

        try {
            conn = ConnectionFactory.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                Cliente c = new Cliente(
                    rs.getInt("id_cliente"),
                    rs.getString("cliente_nome"),
                    rs.getString("cliente_cpf"),
                    rs.getString("cliente_telefone")
                );
                Moto m = new Moto(
                    rs.getInt("id"),
                    c,
                    rs.getString("placa"),
                    rs.getString("marca"),
                    rs.getString("modelo"),
                    rs.getInt("ano")
                );
                lista.add(m);
            }
            return lista;
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt, rs);
        }
    }

    public int obterProximoCodigo() throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = ConnectionFactory.getConnection();
            stmt = conn.prepareStatement("SHOW TABLE STATUS LIKE 'moto'");
            rs = stmt.executeQuery();
            if (rs.next()) {
                int autoInc = rs.getInt("Auto_increment");
                if (autoInc > 0) {
                    return autoInc;
                }
            }
            ConnectionFactory.fecharConexao(null, stmt, rs);
            stmt = conn.prepareStatement("SELECT COALESCE(MAX(id), 0) + 1 FROM moto");
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 1;
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt, rs);
        }
    }
}

