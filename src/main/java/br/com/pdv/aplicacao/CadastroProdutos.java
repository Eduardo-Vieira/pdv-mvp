package br.com.pdv.aplicacao;

import br.com.pdv.dominio.Produto;
import java.util.List;

public interface CadastroProdutos {
    record Saldo(Produto produto, int estoque) {}

    List<Saldo> listarProdutos();

    void cadastrar(Produto produto, int estoqueInicial);

    void atualizar(Produto produto);

    void ajustarEstoque(String codigo, int variacao);
}
