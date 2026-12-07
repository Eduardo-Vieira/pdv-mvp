package br.com.pdv.dominio;

import java.math.BigDecimal;
import java.util.Objects;

public record ItemVenda(Produto produto, int quantidade) {
    public ItemVenda {
        Objects.requireNonNull(produto);
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
    }

    public BigDecimal subtotal() {
        return produto.preco().multiply(BigDecimal.valueOf(quantidade));
    }
}
