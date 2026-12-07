package br.com.pdv.dominio;

public record DadosCartao(String bandeira, boolean beneficio) {
    public DadosCartao {
        if (bandeira == null || bandeira.isBlank()) {
            throw new IllegalArgumentException("Informe a bandeira do cartão.");
        }
        bandeira = bandeira.strip();
        if (bandeira.codePointCount(0, bandeira.length()) > 40) {
            throw new IllegalArgumentException("Informe a bandeira com até 40 caracteres.");
        }
    }
}
