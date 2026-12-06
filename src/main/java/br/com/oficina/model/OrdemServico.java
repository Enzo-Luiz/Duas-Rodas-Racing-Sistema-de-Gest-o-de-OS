package br.com.oficina.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class OrdemServico {
    private int id;
    private Moto moto;
    private LocalDateTime dataEntrada;
    private LocalDateTime dataSaida;
    private String descricaoProblema;
    private String status; // "ABERTA" ou "FINALIZADA"
    private String formaPagamento; // "PIX", "DINHEIRO", "CARTAO_CREDITO", "CARTAO_DEBITO"
    private double valorMaoObra;
    private double valorTotal;

    // Relacionamento de composicao com ItemOS
    private List<ItemOS> itens;

    private static final DateTimeFormatter FORMATADOR = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public OrdemServico() {
        this.itens = new ArrayList<>();
        this.status = "ABERTA";
        this.dataEntrada = LocalDateTime.now();
    }

    public OrdemServico(int id, Moto moto, LocalDateTime dataEntrada, LocalDateTime dataSaida,
                        String descricaoProblema, String status, double valorMaoObra, double valorTotal) {
        this.id = id;
        this.moto = moto;
        this.dataEntrada = dataEntrada;
        this.dataSaida = dataSaida;
        this.descricaoProblema = descricaoProblema;
        this.status = status;
        this.valorMaoObra = valorMaoObra;
        this.valorTotal = valorTotal;
        this.itens = new ArrayList<>();
    }

    public void adicionarItem(ItemOS item) {
        this.itens.add(item);
        calcularTotal();
    }

    public void removerItem(int index) {
        if (index >= 0 && index < itens.size()) {
            this.itens.remove(index);
            calcularTotal();
        }
    }

    // Regra 2: total = soma de (quantidade x preco unitario) + mao de obra
    public double calcularTotal() {
        double somaPecas = 0.0;
        double somaMaoObraLancada = 0.0;

        for (ItemOS item : itens) {
            if ("MAO_DE_OBRA".equalsIgnoreCase(item.getTipo())) {
                somaMaoObraLancada += item.getSubtotal();
            } else {
                somaPecas += item.getSubtotal();
            }
        }

        // Se a mao de obra foi lancada na lista de itens, atualiza o campo valorMaoObra
        if (somaMaoObraLancada > 0) {
            this.valorMaoObra = somaMaoObraLancada;
        }

        // Total = soma das pecas + mao de obra
        this.valorTotal = somaPecas + this.valorMaoObra;
        return this.valorTotal;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Moto getMoto() {
        return moto;
    }

    public void setMoto(Moto moto) {
        this.moto = moto;
    }

    public LocalDateTime getDataEntrada() {
        return dataEntrada;
    }

    public void setDataEntrada(LocalDateTime dataEntrada) {
        this.dataEntrada = dataEntrada;
    }

    public String getDataEntradaFormatada() {
        return dataEntrada != null ? dataEntrada.format(FORMATADOR) : "";
    }

    public LocalDateTime getDataSaida() {
        return dataSaida;
    }

    public void setDataSaida(LocalDateTime dataSaida) {
        this.dataSaida = dataSaida;
    }

    public String getDataSaidaFormatada() {
        return dataSaida != null ? dataSaida.format(FORMATADOR) : "-";
    }

    public String getDescricaoProblema() {
        return descricaoProblema;
    }

    public void setDescricaoProblema(String descricaoProblema) {
        this.descricaoProblema = descricaoProblema;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(String formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public String getFormaPagamentoFormatada() {
        if (formaPagamento == null || formaPagamento.trim().isEmpty()) {
            return "-";
        }
        switch (formaPagamento.toUpperCase()) {
            case "PIX":
                return "PIX";
            case "DINHEIRO":
                return "Dinheiro";
            case "CARTAO_CREDITO":
                return "Cartão de Crédito";
            case "CARTAO_DEBITO":
                return "Cartão de Débito";
            default:
                return formaPagamento;
        }
    }

    public double getValorMaoObra() {
        return valorMaoObra;
    }

    public void setValorMaoObra(double valorMaoObra) {
        this.valorMaoObra = valorMaoObra;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public List<ItemOS> getItens() {
        return itens;
    }

    public void setItens(List<ItemOS> itens) {
        this.itens = itens;
        calcularTotal();
    }

    @Override
    public String toString() {
        String placa = (moto != null) ? moto.getPlaca() : "Sem moto";
        return "OS #" + id + " - " + placa + " (" + status + ")";
    }
}
