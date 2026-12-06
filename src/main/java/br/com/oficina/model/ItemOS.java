package br.com.oficina.model;

public class ItemOS {
    private int id;
    private int idOrdemServico;
    private String tipo; // "PECA" ou "MAO_DE_OBRA"
    private String descricao;
    private int quantidade;
    private double precoUnitario;

    public ItemOS() {
        this.tipo = "PECA";
        this.quantidade = 1;
    }

    public ItemOS(int id, int idOrdemServico, String tipo, String descricao, int quantidade, double precoUnitario) {
        this.id = id;
        this.idOrdemServico = idOrdemServico;
        this.tipo = tipo;
        this.descricao = descricao;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    public ItemOS(String tipo, String descricao, int quantidade, double precoUnitario) {
        this.tipo = tipo;
        this.descricao = descricao;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    public double getSubtotal() {
        return quantidade * precoUnitario;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdOrdemServico() {
        return idOrdemServico;
    }

    public void setIdOrdemServico(int idOrdemServico) {
        this.idOrdemServico = idOrdemServico;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(double precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    @Override
    public String toString() {
        String rotuloTipo = "MAO_DE_OBRA".equalsIgnoreCase(tipo) ? "[Serviço]" : "[Peça]";
        return rotuloTipo + " " + quantidade + "x " + descricao + " - R$ " + String.format("%.2f", precoUnitario) + " (R$ " + String.format("%.2f", getSubtotal()) + ")";
    }
}
