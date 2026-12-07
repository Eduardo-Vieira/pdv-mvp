package br.com.pdv.aplicacao;

import br.com.pdv.dominio.Venda;

public interface RegistroVendas {
    // A venda e todas as baixas de estoque devem ser confirmadas na mesma transação.
    long registrar(Venda venda);
}
