package br.com.oficina.dao;

import br.com.oficina.model.Cliente;
import br.com.oficina.model.ItemOS;
import br.com.oficina.model.Moto;
import br.com.oficina.model.OrdemServico;
import br.com.oficina.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrdemServicoDAO {

    private final ItemOSDAO itemOSDAO = new ItemOSDAO();
    private static boolean colunaPagamentoVerificada = false;

    // Garante que bancos ja existentes recebam a coluna forma_pagamento sem erro
    private synchronized void garantirColunaFormaPagamento(Connection conn) {
        if (colunaPagamentoVerificada) {
            return;
        }
        try {
            DatabaseMetaData meta = conn.getMetaData();
            try (ResultSet rs = meta.getColumns(null, null, "ordem_servico", "forma_pagamento")) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate("ALTER TABLE ordem_servico ADD COLUMN forma_pagamento VARCHAR(30) NULL");
                    }
                }
            }
            colunaPagamentoVerificada = true;
        } catch (SQLException ignored) {
            // Se falhar (ex: permissao), mantem para proxima tentativa
        }
    }

    // Regra 1 (consulta de apoio): Verifica se a moto ja tem OS ABERTA
    public boolean temOSAbertaParaMoto(int idMoto) throws SQLException {
        String sql = "SELECT id FROM ordem_servico WHERE id_moto = ? AND status = 'ABERTA'";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = ConnectionFactory.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, idMoto);
            rs = stmt.executeQuery();
            return rs.next();
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt, rs);
        }
    }

    public int inserir(OrdemServico os) throws SQLException {
        String sql = "INSERT INTO ordem_servico (id_moto, data_entrada, data_saida, descricao_problema, status, forma_pagamento, valor_mao_obra, valor_total) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = ConnectionFactory.getConnection();
            garantirColunaFormaPagamento(conn);
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, os.getMoto().getId());
            stmt.setTimestamp(2, Timestamp.valueOf(os.getDataEntrada() != null ? os.getDataEntrada() : LocalDateTime.now()));
            if (os.getDataSaida() != null) {
                stmt.setTimestamp(3, Timestamp.valueOf(os.getDataSaida()));
            } else {
                stmt.setNull(3, java.sql.Types.TIMESTAMP);
            }
            stmt.setString(4, os.getDescricaoProblema());
            stmt.setString(5, os.getStatus());
            stmt.setString(6, os.getFormaPagamento());
            stmt.setDouble(7, os.getValorMaoObra());
            stmt.setDouble(8, os.calcularTotal());
            stmt.executeUpdate();

            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int idGerado = rs.getInt(1);
                os.setId(idGerado);

                // Grava os itens da composicao
                for (ItemOS item : os.getItens()) {
                    item.setIdOrdemServico(idGerado);
                    itemOSDAO.inserir(item);
                }
                return idGerado;
            }
            return 0;
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt, rs);
        }
    }

    public void alterar(OrdemServico os) throws SQLException {
        String sql = "UPDATE ordem_servico SET descricao_problema = ?, valor_mao_obra = ?, valor_total = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = ConnectionFactory.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, os.getDescricaoProblema());
            stmt.setDouble(2, os.getValorMaoObra());
            stmt.setDouble(3, os.calcularTotal());
            stmt.setInt(4, os.getId());
            stmt.executeUpdate();

            // Atualiza os itens da composicao: remove antigos e regrava
            itemOSDAO.excluirPorOrdemServico(os.getId());
            for (ItemOS item : os.getItens()) {
                item.setIdOrdemServico(os.getId());
                itemOSDAO.inserir(item);
            }
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt);
        }
    }

    // Regra 3 (fechamento): Finaliza a OS gravando data de saida, forma de pagamento e total final
    public void finalizar(int idOS, LocalDateTime dataSaida, double valorTotal, String formaPagamento) throws SQLException {
        String sql = "UPDATE ordem_servico SET status = 'FINALIZADA', data_saida = ?, valor_total = ?, forma_pagamento = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = ConnectionFactory.getConnection();
            garantirColunaFormaPagamento(conn);
            stmt = conn.prepareStatement(sql);
            stmt.setTimestamp(1, Timestamp.valueOf(dataSaida));
            stmt.setDouble(2, valorTotal);
            stmt.setString(3, formaPagamento);
            stmt.setInt(4, idOS);
            stmt.executeUpdate();
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt);
        }
    }

    // Cancela a OS mantendo o registro no historico e na listagem, sem faturamento
    public void cancelar(int idOS, LocalDateTime dataCancelamento) throws SQLException {
        String sql = "UPDATE ordem_servico SET status = 'CANCELADA', data_saida = ?, forma_pagamento = NULL WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = ConnectionFactory.getConnection();
            garantirColunaFormaPagamento(conn);
            stmt = conn.prepareStatement(sql);
            stmt.setTimestamp(1, Timestamp.valueOf(dataCancelamento));
            stmt.setInt(2, idOS);
            stmt.executeUpdate();
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt);
        }
    }

    public OrdemServico buscarPorId(int id) throws SQLException {
        String sql = "SELECT os.id, os.id_moto, os.data_entrada, os.data_saida, os.descricao_problema, " +
                     "os.status, os.forma_pagamento, os.valor_mao_obra, os.valor_total, " +
                     "m.placa, m.marca, m.modelo, m.ano, m.id_cliente, " +
                     "c.nome AS cliente_nome, c.cpf AS cliente_cpf, c.telefone AS cliente_telefone " +
                     "FROM ordem_servico os " +
                     "INNER JOIN moto m ON os.id_moto = m.id " +
                     "INNER JOIN cliente c ON m.id_cliente = c.id " +
                     "WHERE os.id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = ConnectionFactory.getConnection();
            garantirColunaFormaPagamento(conn);
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                OrdemServico os = montarOrdemServico(rs);
                os.setItens(itemOSDAO.listarPorOrdemServico(os.getId()));
                return os;
            }
            return null;
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt, rs);
        }
    }

    public List<OrdemServico> listarTodas() throws SQLException {
        String sql = "SELECT os.id, os.id_moto, os.data_entrada, os.data_saida, os.descricao_problema, " +
                     "os.status, os.forma_pagamento, os.valor_mao_obra, os.valor_total, " +
                     "m.placa, m.marca, m.modelo, m.ano, m.id_cliente, " +
                     "c.nome AS cliente_nome, c.cpf AS cliente_cpf, c.telefone AS cliente_telefone " +
                     "FROM ordem_servico os " +
                     "INNER JOIN moto m ON os.id_moto = m.id " +
                     "INNER JOIN cliente c ON m.id_cliente = c.id " +
                     "ORDER BY os.id DESC";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<OrdemServico> lista = new ArrayList<>();

        try {
            conn = ConnectionFactory.getConnection();
            garantirColunaFormaPagamento(conn);
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                OrdemServico os = montarOrdemServico(rs);
                os.setItens(itemOSDAO.listarPorOrdemServico(os.getId()));
                lista.add(os);
            }
            return lista;
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt, rs);
        }
    }

    // Regra 5: Historico de servicos pela placa da moto
    public List<OrdemServico> buscarHistoricoPorPlaca(String placa) throws SQLException {
        String sql = "SELECT os.id, os.id_moto, os.data_entrada, os.data_saida, os.descricao_problema, " +
                     "os.status, os.forma_pagamento, os.valor_mao_obra, os.valor_total, " +
                     "m.placa, m.marca, m.modelo, m.ano, m.id_cliente, " +
                     "c.nome AS cliente_nome, c.cpf AS cliente_cpf, c.telefone AS cliente_telefone " +
                     "FROM ordem_servico os " +
                     "INNER JOIN moto m ON os.id_moto = m.id " +
                     "INNER JOIN cliente c ON m.id_cliente = c.id " +
                     "WHERE m.placa = ? " +
                     "ORDER BY os.data_entrada DESC";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<OrdemServico> lista = new ArrayList<>();

        try {
            conn = ConnectionFactory.getConnection();
            garantirColunaFormaPagamento(conn);
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, placa);
            rs = stmt.executeQuery();

            while (rs.next()) {
                OrdemServico os = montarOrdemServico(rs);
                os.setItens(itemOSDAO.listarPorOrdemServico(os.getId()));
                lista.add(os);
            }
            return lista;
        } finally {
            ConnectionFactory.fecharConexao(conn, stmt, rs);
        }
    }

    private OrdemServico montarOrdemServico(ResultSet rs) throws SQLException {
        Cliente c = new Cliente(
            rs.getInt("id_cliente"),
            rs.getString("cliente_nome"),
            rs.getString("cliente_cpf"),
            rs.getString("cliente_telefone")
        );
        Moto m = new Moto(
            rs.getInt("id_moto"),
            c,
            rs.getString("placa"),
            rs.getString("marca"),
            rs.getString("modelo"),
            rs.getInt("ano")
        );
        Timestamp tsEntrada = rs.getTimestamp("data_entrada");
        Timestamp tsSaida = rs.getTimestamp("data_saida");

        OrdemServico os = new OrdemServico(
            rs.getInt("id"),
            m,
            tsEntrada != null ? tsEntrada.toLocalDateTime() : null,
            tsSaida != null ? tsSaida.toLocalDateTime() : null,
            rs.getString("descricao_problema"),
            rs.getString("status"),
            rs.getDouble("valor_mao_obra"),
            rs.getDouble("valor_total")
        );
        os.setFormaPagamento(rs.getString("forma_pagamento"));
        return os;
    }
}
