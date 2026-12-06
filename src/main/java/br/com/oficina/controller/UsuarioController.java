package br.com.oficina.controller;

import br.com.oficina.dao.UsuarioDAO;
import br.com.oficina.model.Usuario;
import br.com.oficina.util.RegraNegocioException;

import java.sql.SQLException;

public class UsuarioController {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public Usuario autenticar(String login, String senha) throws RegraNegocioException, SQLException {
        if (login == null || login.trim().isEmpty()) {
            throw new RegraNegocioException("O campo login e obrigatorio.");
        }
        if (senha == null || senha.trim().isEmpty()) {
            throw new RegraNegocioException("O campo senha e obrigatorio.");
        }

        Usuario usuario = usuarioDAO.autenticar(login.trim(), senha.trim());
        if (usuario == null) {
            throw new RegraNegocioException("Usuario ou senha incorretos.");
        }
        return usuario;
    }
}

