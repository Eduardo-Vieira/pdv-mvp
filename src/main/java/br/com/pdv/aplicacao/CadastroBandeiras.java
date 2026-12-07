package br.com.pdv.aplicacao;

import br.com.pdv.dominio.DadosCartao;
import java.util.List;

public interface CadastroBandeiras {
    List<String> listarBandeiras();

    void cadastrar(DadosCartao bandeira);

    void renomear(String nomeAtual, DadosCartao bandeira);
}
