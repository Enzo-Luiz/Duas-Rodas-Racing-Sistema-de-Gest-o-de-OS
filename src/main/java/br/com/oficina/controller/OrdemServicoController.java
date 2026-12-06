package br.com.oficina.controller;

import br.com.oficina.dao.OrdemServicoDAO;
import br.com.oficina.model.ItemOS;
import br.com.oficina.model.OrdemServico;
import br.com.oficina.util.RegraNegocioException;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class OrdemServicoController {

    private final OrdemServicoDAO ordemServicoDAO = new OrdemServicoDAO();

    // Regra 1: Uma moto nao pode ter duas OS abertas ao mesmo tempo
    public int abrirOS(OrdemServico os) throws RegraNegocioException, SQLException {
        if (os.getMoto() == null || os.getMoto().getId() == 0) {
            throw new RegraNegocioException("Selecione a moto para abrir a Ordem de Servico.");
        }
        if (os.getDescricaoProblema() == null || os.getDescricaoProblema().trim().isEmpty()) {
            throw new RegraNegocioException("Informe a descricao do problema apresentado pela moto.");
        }

        // Validacao da Regra 1
        boolean jaAberta = ordemServicoDAO.temOSAbertaParaMoto(os.getMoto().getId());
        if (jaAberta) {
            throw new RegraNegocioException("Bloqueio de Regra de Negocio: Esta moto (" + os.getMoto().getPlaca() + 
                                           ") ja possui uma Ordem de Servico ABERTA. Finalize a anterior antes de abrir uma nova.");
        }

        os.setStatus("ABERTA");
        os.setDataEntrada(LocalDateTime.now());
        os.setDataSaida(null);

        // Regra 2: total calculado (pecas + mao de obra)
        os.calcularTotal();

        return ordemServicoDAO.inserir(os);
    }

    // Regra 3: OS finalizada nao pode ser alterada
    public void atualizarOS(OrdemServico os) throws RegraNegocioException, SQLException {
        OrdemServico osExistente = ordemServicoDAO.buscarPorId(os.getId());
        if (osExistente == null) {
            throw new RegraNegocioException("Ordem de Servico nao encontrada.");
        }

        if ("FINALIZADA".equalsIgnoreCase(osExistente.getStatus()) || "CANCELADA".equalsIgnoreCase(osExistente.getStatus())) {
            throw new RegraNegocioException("Bloqueio de Regra de Negocio: Uma Ordem de Servico " + osExistente.getStatus() + " nao pode mais ser alterada.");
        }

        // Regra 2: recalcula total
        os.calcularTotal();

        ordemServicoDAO.alterar(os);
    }

    // Regra 3: Finalizacao da OS - calcula total final, registra saida, pagamento e muda status
    public void finalizarOS(int idOS, String formaPagamento) throws RegraNegocioException, SQLException {
        OrdemServico os = ordemServicoDAO.buscarPorId(idOS);
        if (os == null) {
            throw new RegraNegocioException("Ordem de Servico #" + idOS + " nao encontrada.");
        }

        if ("FINALIZADA".equalsIgnoreCase(os.getStatus()) || "CANCELADA".equalsIgnoreCase(os.getStatus())) {
            throw new RegraNegocioException("Esta Ordem de Servico ja se encontra " + os.getStatus() + ".");
        }

        if (formaPagamento == null || formaPagamento.trim().isEmpty()) {
            throw new RegraNegocioException("Selecione a forma de pagamento para finalizar a Ordem de Servico.");
        }

        LocalDateTime agora = LocalDateTime.now();
        double totalCalculado = os.calcularTotal();

        ordemServicoDAO.finalizar(idOS, agora, totalCalculado, formaPagamento.trim().toUpperCase());
    }

    // Cancela a OS preservando o registro na listagem e no historico da placa
    public void cancelarOS(int idOS) throws RegraNegocioException, SQLException {
        OrdemServico os = ordemServicoDAO.buscarPorId(idOS);
        if (os == null) {
            throw new RegraNegocioException("Ordem de Servico #" + idOS + " nao encontrada.");
        }
        if ("CANCELADA".equalsIgnoreCase(os.getStatus())) {
            throw new RegraNegocioException("Esta Ordem de Servico ja esta CANCELADA.");
        }
        ordemServicoDAO.cancelar(idOS, LocalDateTime.now());
    }

    // Adiciona peca ou servico/mao de obra diretamente na OS (sem controle de estoque)
    public void adicionarItem(OrdemServico os, String tipo, String descricao, int quantidade, double precoUnitario) throws RegraNegocioException {
        if ("FINALIZADA".equalsIgnoreCase(os.getStatus()) || "CANCELADA".equalsIgnoreCase(os.getStatus())) {
            throw new RegraNegocioException("Bloqueio: Nao e permitido adicionar itens a uma OS " + os.getStatus() + ".");
        }
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new RegraNegocioException("Informe a descricao da peca ou do servico.");
        }
        if (quantidade <= 0) {
            throw new RegraNegocioException("A quantidade deve ser maior que zero.");
        }
        if (precoUnitario < 0) {
            throw new RegraNegocioException("O valor unitario nao pode ser negativo.");
        }

        ItemOS item = new ItemOS(tipo, descricao.trim(), quantidade, precoUnitario);
        os.adicionarItem(item);
    }

    // Remove item da OS em aberto
    public void removerItem(OrdemServico os, int indiceItem) throws RegraNegocioException {
        if ("FINALIZADA".equalsIgnoreCase(os.getStatus()) || "CANCELADA".equalsIgnoreCase(os.getStatus())) {
            throw new RegraNegocioException("Bloqueio: Nao e permitido remover itens de uma OS " + os.getStatus() + ".");
        }
        os.removerItem(indiceItem);
    }

    public OrdemServico buscarPorId(int id) throws SQLException {
        return ordemServicoDAO.buscarPorId(id);
    }

    public List<OrdemServico> listarTodas() throws SQLException {
        return ordemServicoDAO.listarTodas();
    }

    // Regra 5: Consulta do historico de servicos pela placa
    public List<OrdemServico> buscarHistoricoPorPlaca(String placa) throws RegraNegocioException, SQLException {
        if (placa == null || placa.trim().isEmpty()) {
            throw new RegraNegocioException("Digite uma placa para consultar o historico.");
        }
        return ordemServicoDAO.buscarHistoricoPorPlaca(placa.trim().toUpperCase());
    }
}
