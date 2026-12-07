package br.com.pdv.aplicacao;

import br.com.pdv.dominio.FormaPagamento;
import br.com.pdv.dominio.ItemVenda;
import br.com.pdv.dominio.Venda;
import java.math.BigDecimal;
import java.util.List;

public final class FinalizarVenda {
    public record Resultado(long id, Venda venda) {}

    private final RegistroVendas registro;

    public FinalizarVenda(RegistroVendas registro) {
        this.registro = registro;
    }

    public Resultado executar(List<ItemVenda> itens, BigDecimal recebido) {
        return executar(itens, FormaPagamento.DINHEIRO, recebido);
    }

    public Resultado executar(List<ItemVenda> itens, FormaPagamento forma, BigDecimal recebido) {
        var venda = new Venda(itens, forma, recebido);
        return new Resultado(registro.registrar(venda), venda);
    }
}
