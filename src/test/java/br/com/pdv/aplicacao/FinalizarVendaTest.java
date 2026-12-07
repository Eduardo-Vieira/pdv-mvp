package br.com.pdv.aplicacao;

import br.com.pdv.dominio.DadosCartao;
import br.com.pdv.dominio.FormaPagamento;
import br.com.pdv.dominio.ItemVenda;
import br.com.pdv.dominio.Produto;
import br.com.pdv.dominio.Venda;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FinalizarVendaTest {
    private final Produto cafe = new Produto("1001", "Café", new BigDecimal("18.90"));
    private final Produto leite = new Produto("1002", "Leite", new BigDecimal("6.50"));

    @Test
    void exigeBandeiraEmPagamentosComCartao() {
        var finalizar = new FinalizarVenda(venda -> fail("O repositório não deve ser chamado."));
        var itens = List.of(new ItemVenda(cafe, 1));

        assertThrows(IllegalArgumentException.class,
                () -> finalizar.executar(itens, FormaPagamento.CARTAO, new BigDecimal("18.90")));
        assertThrows(IllegalArgumentException.class, () -> new DadosCartao("  ", false));
    }

    @Test
    void rejeitaTrocoEmPagamentosComCartaoOuPix() {
        var finalizar = new FinalizarVenda(venda -> fail("O repositório não deve ser chamado."));
        var itens = List.of(new ItemVenda(cafe, 1));

        assertThrows(IllegalArgumentException.class,
                () -> finalizar.executar(itens, FormaPagamento.CARTAO, new BigDecimal("20.00")));
        assertThrows(IllegalArgumentException.class,
                () -> finalizar.executar(itens, FormaPagamento.PIX, new BigDecimal("20.00")));
    }

    @Test
    void registraVendaComTotalETrocoExatos() {
        var registradas = new ArrayList<Venda>();
        var finalizar = new FinalizarVenda(venda -> {
            registradas.add(venda);
            return 42L;
        });
        var itens = new ArrayList<>(List.of(new ItemVenda(cafe, 2), new ItemVenda(leite, 1)));

        var resultado = finalizar.executar(itens, new BigDecimal("50"));
        itens.clear();

        assertEquals(42L, resultado.id());
        assertEquals(2, resultado.venda().itens().size());
        assertEquals(new BigDecimal("44.30"), resultado.venda().total());
        assertEquals(new BigDecimal("5.70"), resultado.venda().troco());
        assertEquals(List.of(resultado.venda()), registradas);
    }

    @Test
    void rejeitaPagamentoInsuficienteAntesDeChamarRepositorio() {
        var finalizar = new FinalizarVenda(venda -> fail("O repositório não deve ser chamado."));
        assertThrows(IllegalArgumentException.class,
                () -> finalizar.executar(List.of(new ItemVenda(cafe, 1)), new BigDecimal("18.89")));
    }

    @Test
    void rejeitaCarrinhoVazio() {
        var finalizar = new FinalizarVenda(venda -> fail("O repositório não deve ser chamado."));
        assertThrows(IllegalArgumentException.class,
                () -> finalizar.executar(List.of(), new BigDecimal("20.00")));
    }

    @Test
    void rejeitaQuantidadeInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new ItemVenda(cafe, 0));
        assertThrows(IllegalArgumentException.class, () -> new ItemVenda(cafe, -1));
    }

    @Test
    void rejeitaFracaoDeCentavo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Venda(List.of(new ItemVenda(cafe, 1)), new BigDecimal("20.001")));
    }

    @Test
    void propagaFaltaDeEstoqueAoCaixa() {
        var finalizar = new FinalizarVenda(venda -> {
            throw new EstoqueInsuficiente(cafe.codigo());
        });
        assertThrows(EstoqueInsuficiente.class,
                () -> finalizar.executar(List.of(new ItemVenda(cafe, 1)), new BigDecimal("20.00")));
    }
}
