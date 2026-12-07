package br.com.pdv.infraestrutura;

import br.com.pdv.aplicacao.CadastroBandeiras;
import br.com.pdv.aplicacao.FalhaPersistencia;
import br.com.pdv.dominio.DadosCartao;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

public final class CadastroBandeirasJdbc implements CadastroBandeiras {
    private final DataSource fonte;

    public CadastroBandeirasJdbc(DataSource fonte) {
        this.fonte = fonte;
    }

    @Override
    public List<String> listarBandeiras() {
        String sql = "SELECT nome FROM bandeira_cartao ORDER BY nome";
        try (var conexao = fonte.getConnection();
             var consulta = conexao.prepareStatement(sql);
             var linhas = consulta.executeQuery()) {
            var bandeiras = new ArrayList<String>();
            while (linhas.next()) {
                bandeiras.add(linhas.getString(1));
            }
            return bandeiras;
        } catch (SQLException e) {
            throw new FalhaPersistencia("Não foi possível carregar as bandeiras de cartão.", e);
        }
    }

    @Override
    public void cadastrar(DadosCartao bandeira) {
        gravar("INSERT INTO bandeira_cartao (nome) VALUES (?)", bandeira.bandeira(), null);
    }

    @Override
    public void renomear(String nomeAtual, DadosCartao bandeira) {
        gravar("UPDATE bandeira_cartao SET nome = ? WHERE nome = ?", bandeira.bandeira(), nomeAtual);
    }

    private void gravar(String sql, String nome, String nomeAtual) {
        try (var conexao = fonte.getConnection(); var comando = conexao.prepareStatement(sql)) {
            comando.setString(1, nome);
            if (nomeAtual != null) {
                comando.setString(2, nomeAtual);
            }
            if (comando.executeUpdate() == 0) {
                throw new IllegalArgumentException("Bandeira não encontrada. Atualize a lista.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Essa bandeira já está cadastrada.", e);
            }
            throw new FalhaPersistencia("Não foi possível salvar a bandeira.", e);
        }
    }
}
