package br.com.pdv.aplicacao;

import br.com.pdv.dominio.FormaPagamento;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface HistoricoVendas {
    record Resumo(long id, LocalDateTime data, BigDecimal total, BigDecimal recebido, BigDecimal troco,
                  FormaPagamento formaPagamento, String bandeiraCartao, Boolean cartaoBeneficio) {}
    record Item(String codigo, String nome, int quantidade, BigDecimal precoUnitario) {}

    List<Resumo> listarRecentes();

    List<Item> listarItens(long vendaId);
}
