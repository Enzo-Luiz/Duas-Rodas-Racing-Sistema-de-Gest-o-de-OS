package br.com.oficina.controller;

import br.com.oficina.dao.MotoDAO;
import br.com.oficina.model.Moto;
import br.com.oficina.util.RegraNegocioException;

import java.sql.SQLException;
import java.util.List;

public class MotoController {

    private final MotoDAO motoDAO = new MotoDAO();

    public void salvar(Moto moto) throws RegraNegocioException, SQLException {
        if (moto.getCliente() == null || moto.getCliente().getId() == 0) {
            throw new RegraNegocioException("Selecione um cliente proprietario para a moto.");
        }
        if (moto.getPlaca() == null || moto.getPlaca().trim().isEmpty()) {
            throw new RegraNegocioException("A placa da moto e obrigatoria.");
        }
        if (moto.getMarca() == null || moto.getMarca().trim().isEmpty()) {
            throw new RegraNegocioException("A marca da moto e obrigatoria.");
        }
        if (moto.getModelo() == null || moto.getModelo().trim().isEmpty()) {
            throw new RegraNegocioException("O modelo da moto e obrigatorio.");
        }
        if (moto.getAno() <= 1900) {
            throw new RegraNegocioException("Ano de fabricacao invalido.");
        }

        // Padroniza a placa em maiusculo e sem espacos
        moto.setPlaca(moto.getPlaca().trim().toUpperCase());

        try {
            if (moto.getId() == 0) {
                motoDAO.inserir(moto);
            } else {
                motoDAO.alterar(moto);
            }
        } catch (SQLException e) {
            // Regra 4: Mensagem amigavel para Placa duplicada (Codigo 1062 no MySQL)
            if (e.getErrorCode() == 1062) {
                throw new RegraNegocioException("Ja existe uma moto cadastrada com esta placa (" + moto.getPlaca() + ").");
            }
            throw e;
        }
    }

    public void excluir(int id) throws RegraNegocioException, SQLException {
        try {
            motoDAO.excluir(id);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new RegraNegocioException("Nao e possivel excluir esta moto pois ela possui Ordem de Servico vinculada.");
            }
            throw e;
        }
    }

    public Moto buscarPorId(int id) throws SQLException {
        return motoDAO.buscarPorId(id);
    }

    public Moto buscarPorPlaca(String placa) throws SQLException {
        if (placa == null || placa.trim().isEmpty()) {
            return null;
        }
        return motoDAO.buscarPorPlaca(placa.trim().toUpperCase());
    }

    public List<Moto> listarTodas() throws SQLException {
        return motoDAO.listarTodas();
    }

    public int obterProximoCodigo() throws SQLException {
        return motoDAO.obterProximoCodigo();
    }
}

