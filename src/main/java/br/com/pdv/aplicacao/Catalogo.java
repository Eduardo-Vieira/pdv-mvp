package br.com.pdv.aplicacao;

import br.com.pdv.dominio.Produto;
import java.util.Optional;

public interface Catalogo {
    Optional<Produto> buscar(String codigo);
}
