package br.com.pdv.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Produto(String codigo, String nome, BigDecimal preco) {
    public Produto {
        if (codigo == null || codigo.isBlank() || nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe o código e o nome do produto.");
        }
        if (codigo.codePointCount(0, codigo.length()) > 32
                || nome.codePointCount(0, nome.length()) > 100) {
            throw new IllegalArgumentException("Use até 32 caracteres no código e 100 no nome.");
        }
        preco = normalizarValor(preco);
        if (preco.signum() <= 0 || preco.precision() > 18) {
            throw new IllegalArgumentException("Preço do produto fora do intervalo aceito.");
        }
    }

    static BigDecimal normalizarValor(BigDecimal valor) {
        if (valor == null) {
            throw new IllegalArgumentException("Informe um valor monetário.");
        }
        try {
            return valor.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Informe um valor com até duas casas decimais.", e);
        }
    }
}
