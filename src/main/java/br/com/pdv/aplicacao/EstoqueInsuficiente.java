package br.com.pdv.aplicacao;

public final class EstoqueInsuficiente extends RuntimeException {
    public EstoqueInsuficiente(String codigo) {
        super("Estoque insuficiente para o produto " + codigo + ".");
    }
}
