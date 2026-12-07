package br.com.pdv.aplicacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface HistoricoVendas {
    record Resumo(long id, LocalDateTime data, BigDecimal total, BigDecimal recebido, BigDecimal troco) {}
    record Item(String codigo, String nome, int quantidade, BigDecimal precoUnitario) {}

    List<Resumo> listarRecentes();

    List<Item> listarItens(long vendaId);
}
