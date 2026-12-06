package br.com.oficina.controller;

import br.com.oficina.dao.ClienteDAO;
import br.com.oficina.model.Cliente;
import br.com.oficina.util.RegraNegocioException;

import java.sql.SQLException;
import java.util.List;

public class ClienteController {

    private final ClienteDAO clienteDAO = new ClienteDAO();

    public void salvar(Cliente cliente) throws RegraNegocioException, SQLException {
        if (cliente.getNome() == null || cliente.getNome().trim().isEmpty()) {
            throw new RegraNegocioException("O nome do cliente e obrigatorio.");
        }
        if (cliente.getCpf() == null || cliente.getCpf().trim().isEmpty()) {
            throw new RegraNegocioException("O CPF do cliente e obrigatorio.");
        }
        if (cliente.getTelefone() == null || cliente.getTelefone().trim().isEmpty()) {
            throw new RegraNegocioException("O telefone do cliente e obrigatorio.");
        }

        try {
            if (cliente.getId() == 0) {
                clienteDAO.inserir(cliente);
            } else {
                clienteDAO.alterar(cliente);
            }
        } catch (SQLException e) {
            // Regra 4: Tratamento amigavel para CPF duplicado (Codigo MySQL 1062 = ER_DUP_ENTRY)
            if (e.getErrorCode() == 1062) {
                throw new RegraNegocioException("Ja existe um cliente cadastrado com este CPF (" + cliente.getCpf() + ").");
            }
            throw e;
        }
    }

    public void excluir(int id) throws RegraNegocioException, SQLException {
        try {
            clienteDAO.excluir(id);
        } catch (SQLException e) {
            // Se o cliente tem motos cadastradas (FK RESTRICT)
            if (e.getErrorCode() == 1451) {
                throw new RegraNegocioException("Nao e possivel excluir este cliente pois ele possui moto(s) cadastrada(s).");
            }
            throw e;
        }
    }

    public Cliente buscarPorId(int id) throws SQLException {
        return clienteDAO.buscarPorId(id);
    }

    public List<Cliente> listarTodos() throws SQLException {
        return clienteDAO.listarTodos();
    }

    public int obterProximoCodigo() throws SQLException {
        return clienteDAO.obterProximoCodigo();
    }
}

