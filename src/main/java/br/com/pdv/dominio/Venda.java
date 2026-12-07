package br.com.pdv.dominio;

import java.math.BigDecimal;
import java.util.List;

public final class Venda {
    private final List<ItemVenda> itens;
    private final BigDecimal total;
    private final BigDecimal recebido;

    public Venda(List<ItemVenda> itens, BigDecimal recebido) {
        this.itens = List.copyOf(itens);
        if (this.itens.isEmpty()) {
            throw new IllegalArgumentException("Adicione pelo menos um item à venda.");
        }
        total = totalizar(this.itens);
        this.recebido = Produto.normalizarValor(recebido);
        if (this.recebido.precision() > 30) {
            throw new IllegalArgumentException("Valor recebido fora do intervalo aceito.");
        }
        if (this.recebido.compareTo(total) < 0) {
            throw new IllegalArgumentException("Pagamento insuficiente.");
        }
    }

    public static BigDecimal totalizar(List<ItemVenda> itens) {
        return itens.stream().map(ItemVenda::subtotal)
                .reduce(new BigDecimal("0.00"), BigDecimal::add);
    }

    public List<ItemVenda> itens() {
        return itens;
    }

    public BigDecimal total() {
        return total;
    }

    public BigDecimal recebido() {
        return recebido;
    }

    public BigDecimal troco() {
        return recebido.subtract(total);
    }
}
