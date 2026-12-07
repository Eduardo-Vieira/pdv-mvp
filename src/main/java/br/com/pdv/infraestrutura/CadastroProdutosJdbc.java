package br.com.pdv.infraestrutura;

import br.com.pdv.aplicacao.CadastroProdutos;
import br.com.pdv.aplicacao.EstoqueInsuficiente;
import br.com.pdv.aplicacao.FalhaPersistencia;
import br.com.pdv.dominio.Produto;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

public final class CadastroProdutosJdbc implements CadastroProdutos {
    private final DataSource fonte;

    public CadastroProdutosJdbc(DataSource fonte) {
        this.fonte = fonte;
    }

    @Override
    public List<Saldo> listarProdutos() {
        String sql = "SELECT codigo, nome, preco, estoque FROM produto ORDER BY nome, codigo";
        try (var conexao = fonte.getConnection();
             var consulta = conexao.prepareStatement(sql);
             var linhas = consulta.executeQuery()) {
            var produtos = new ArrayList<Saldo>();
            while (linhas.next()) {
                var produto = new Produto(linhas.getString(1), linhas.getString(2), linhas.getBigDecimal(3));
                produtos.add(new Saldo(produto, linhas.getInt(4)));
            }
            return produtos;
        } catch (SQLException e) {
            throw new FalhaPersistencia("Não foi possível listar os produtos.", e);
        }
    }

    @Override
    public void cadastrar(Produto produto, int estoqueInicial) {
        if (estoqueInicial < 0) {
            throw new IllegalArgumentException("O estoque inicial deve ser zero ou maior.");
        }
        String sql = "INSERT INTO produto (codigo, nome, preco, estoque) VALUES (?, ?, ?, ?)";
        try (var conexao = fonte.getConnection();
             var insercao = conexao.prepareStatement(sql)) {
            insercao.setString(1, produto.codigo());
            insercao.setString(2, produto.nome());
            insercao.setBigDecimal(3, produto.preco());
            insercao.setInt(4, estoqueInicial);
            insercao.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Já existe um produto com esse código.", e);
            }
            throw new FalhaPersistencia("Não foi possível cadastrar o produto.", e);
        }
    }

    @Override
    public void atualizar(Produto produto) {
        String sql = "UPDATE produto SET nome = ?, preco = ? WHERE codigo = ?";
        try (var conexao = fonte.getConnection();
             var atualizacao = conexao.prepareStatement(sql)) {
            atualizacao.setString(1, produto.nome());
            atualizacao.setBigDecimal(2, produto.preco());
            atualizacao.setString(3, produto.codigo());
            atualizacao.executeUpdate();
        } catch (SQLException e) {
            throw new FalhaPersistencia("Não foi possível atualizar o produto.", e);
        }
    }

    @Override
    public void ajustarEstoque(String codigo, int variacao) {
        if (variacao == 0) {
            throw new IllegalArgumentException("Informe uma quantidade diferente de zero.");
        }
        String sql = """
                UPDATE produto SET estoque = estoque + ?
                WHERE codigo = ? AND estoque + ? BETWEEN 0 AND 2147483647
                """;
        try (var conexao = fonte.getConnection();
             var atualizacao = conexao.prepareStatement(sql)) {
            atualizacao.setInt(1, variacao);
            atualizacao.setString(2, codigo);
            atualizacao.setInt(3, variacao);
            if (atualizacao.executeUpdate() == 0) {
                if (variacao < 0) {
                    throw new EstoqueInsuficiente(codigo);
                }
                throw new IllegalArgumentException("O ajuste ultrapassa o limite de estoque ou o produto não existe.");
            }
        } catch (SQLException e) {
            throw new FalhaPersistencia("Não foi possível ajustar o estoque.", e);
        }
    }
}
