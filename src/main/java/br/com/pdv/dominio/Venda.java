package br.com.pdv.dominio;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public final class Venda {
    private final List<ItemVenda> itens;
    private final BigDecimal total;
    private final BigDecimal recebido;
    private final FormaPagamento formaPagamento;
    private final DadosCartao dadosCartao;

    public Venda(List<ItemVenda> itens, BigDecimal recebido) {
        this(itens, FormaPagamento.DINHEIRO, recebido);
    }

    public Venda(List<ItemVenda> itens, FormaPagamento formaPagamento, BigDecimal recebido) {
        this(itens, formaPagamento, recebido, null);
    }

    public Venda(List<ItemVenda> itens, FormaPagamento formaPagamento, BigDecimal recebido, DadosCartao dadosCartao) {
        this.formaPagamento = Objects.requireNonNull(formaPagamento);
        this.itens = List.copyOf(itens);
        if (this.itens.isEmpty()) {
            throw new IllegalArgumentException("Adicione pelo menos um item à venda.");
        }
        total = totalizar(this.itens);
        this.recebido = Produto.normalizarValor(recebido);
        if (this.recebido.precision() > 30) {
            throw new IllegalArgumentException("Valor recebido fora do intervalo aceito.");
        }
        int comparacao = this.recebido.compareTo(total);
        if (comparacao < 0) {
            throw new IllegalArgumentException("Pagamento insuficiente.");
        }
        if (formaPagamento != FormaPagamento.DINHEIRO && comparacao != 0) {
            throw new IllegalArgumentException("O valor em cartão ou Pix deve ser igual ao total da venda.");
        }
        if (formaPagamento == FormaPagamento.CARTAO && dadosCartao == null) {
            throw new IllegalArgumentException("Informe os dados do cartão.");
        }
        if (formaPagamento != FormaPagamento.CARTAO && dadosCartao != null) {
            throw new IllegalArgumentException("Dados de cartão só se aplicam a pagamentos com cartão.");
        }
        this.dadosCartao = dadosCartao;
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

    public FormaPagamento formaPagamento() {
        return formaPagamento;
    }

    public DadosCartao dadosCartao() {
        return dadosCartao;
    }

    public BigDecimal troco() {
        return recebido.subtract(total);
    }
}
