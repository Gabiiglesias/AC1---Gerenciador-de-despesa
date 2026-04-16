package com.example.gerenciadordedespesas;

public class Despesa {
    private int id;
    private String descricao;
    private String categoria;
    private double valor;
    private String data;
    private String formaPagamento;
    private boolean paga;

    public Despesa() {}

    public Despesa(int id, String descricao, String categoria, double valor, String data, String formaPagamento, boolean paga) {
        this.id = id;
        this.descricao = descricao;
        this.categoria = categoria;
        this.valor = valor;
        this.data = data;
        this.formaPagamento = formaPagamento;
        this.paga = paga;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }

    public String getData() { return data; }
    public void setData(String data) { this.data = data; }

    public String getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(String formaPagamento) { this.formaPagamento = formaPagamento; }

    public boolean isPaga() { return paga; }
    public void setPaga(boolean paga) { this.paga = paga; }
}