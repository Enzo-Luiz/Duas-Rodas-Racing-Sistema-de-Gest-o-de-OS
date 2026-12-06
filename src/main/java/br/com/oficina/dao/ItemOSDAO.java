package br.com.oficina.dao;

import br.com.oficina.model.ItemOS;
import br.com.oficina.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ItemOSDAO {

    public void inserir(ItemOS item) throws SQLException {
        String sql = "INSERT INTO item_os (id_ordem_servico, tipo, descricao, quantidade, preco_unitario) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = ConnectionFactory.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, item.getIdOrdemServico());
            stmt.setString(2, item.getTipo());
            stmt.setString(3, item.getDescricao());
            stmt.setInt(4, item.getQuantidade());
            stmt.setDouble(5, item.getPrecoUnitario());
            stmt.executeUpdate();

            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                item.setId(rs.getInt(1));
            }
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt, rs);
        }
    }

    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM item_os WHERE id = ?";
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

    public List<ItemOS> listarPorOrdemServico(int idOrdemServico) throws SQLException {
        String sql = "SELECT id, id_ordem_servico, tipo, descricao, quantidade, preco_unitario " +
                     "FROM item_os WHERE id_ordem_servico = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<ItemOS> lista = new ArrayList<>();

        try {
            conn = ConnectionFactory.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idOrdemServico);
            rs = stmt.executeQuery();

            while (rs.next()) {
                ItemOS item = new ItemOS(
                    rs.getInt("id"),
                    rs.getInt("id_ordem_servico"),
                    rs.getString("tipo"),
                    rs.getString("descricao"),
                    rs.getInt("quantidade"),
                    rs.getDouble("preco_unitario")
                );
                lista.add(item);
            }
            return lista;
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt, rs);
        }
    }

    public void excluirPorOrdemServico(int idOrdemServico) throws SQLException {
        String sql = "DELETE FROM item_os WHERE id_ordem_servico = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = ConnectionFactory.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idOrdemServico);
            stmt.executeUpdate();
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt);
        }
    }
}
