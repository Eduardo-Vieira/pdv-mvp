package br.com.pdv.infraestrutura;

import br.com.pdv.aplicacao.Catalogo;
import br.com.pdv.aplicacao.EstoqueInsuficiente;
import br.com.pdv.aplicacao.FalhaPersistencia;
import br.com.pdv.aplicacao.RegistroVendas;
import br.com.pdv.dominio.Produto;
import br.com.pdv.dominio.Venda;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;
import java.util.TreeMap;
import javax.sql.DataSource;

public final class PdvJdbc implements Catalogo, RegistroVendas {
    private final DataSource fonte;

    public PdvJdbc(DataSource fonte) {
        this.fonte = fonte;
    }

    @Override
    public Optional<Produto> buscar(String codigo) {
        String sql = "SELECT codigo, nome, preco FROM produto WHERE codigo = ?";
        try (var conexao = fonte.getConnection();
             var consulta = conexao.prepareStatement(sql)) {
            consulta.setString(1, codigo);
            try (var linhas = consulta.executeQuery()) {
                if (linhas.next()) {
                    return Optional.of(new Produto(linhas.getString("codigo"),
                            linhas.getString("nome"), linhas.getBigDecimal("preco")));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new FalhaPersistencia("Não foi possível consultar o catálogo.", e);
        }
    }

    @Override
    public long registrar(Venda venda) {
        try (var conexao = fonte.getConnection()) {
            conexao.setAutoCommit(false);
            try {
                baixarEstoque(conexao, venda);
                long id = inserirVenda(conexao, venda);
                inserirItens(conexao, id, venda);
                conexao.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                try {
                    conexao.rollback();
                } catch (SQLException falhaRollback) {
                    e.addSuppressed(falhaRollback);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new FalhaPersistencia(
                    "Não foi possível confirmar o registro. Confira o banco antes de repetir a venda.", e);
        }
    }

    private void baixarEstoque(Connection conexao, Venda venda) throws SQLException {
        // Bloqueia os produtos na mesma ordem entre caixas concorrentes.
        var quantidades = new TreeMap<String, Long>();
        for (var item : venda.itens()) {
            quantidades.merge(item.produto().codigo(), (long) item.quantidade(), Long::sum);
        }
        String sql = "UPDATE produto SET estoque = estoque - ? WHERE codigo = ? AND estoque >= ?";
        try (var atualizacao = conexao.prepareStatement(sql)) {
            for (var produto : quantidades.entrySet()) {
                atualizacao.setLong(1, produto.getValue());
                atualizacao.setString(2, produto.getKey());
                atualizacao.setLong(3, produto.getValue());
                if (atualizacao.executeUpdate() != 1) {
                    throw new EstoqueInsuficiente(produto.getKey());
                }
            }
        }
    }

    private long inserirVenda(Connection conexao, Venda venda) throws SQLException {
        String sql = """
                INSERT INTO venda (total, recebido, troco, forma_pagamento, bandeira_cartao, cartao_beneficio)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (var insercao = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            insercao.setBigDecimal(1, venda.total());
            insercao.setBigDecimal(2, venda.recebido());
            insercao.setBigDecimal(3, venda.troco());
            insercao.setString(4, venda.formaPagamento().name());
            var cartao = venda.dadosCartao();
            insercao.setString(5, cartao == null ? null : cartao.bandeira());
            if (cartao == null) {
                insercao.setNull(6, java.sql.Types.BOOLEAN);
            } else {
                insercao.setBoolean(6, cartao.beneficio());
            }
            insercao.executeUpdate();
            try (var chaves = insercao.getGeneratedKeys()) {
                if (chaves.next()) {
                    return chaves.getLong(1);
                }
                throw new SQLException("O MySQL não retornou o ID da venda.");
            }
        }
    }

    private void inserirItens(Connection conexao, long id, Venda venda) throws SQLException {
        String sql = """
                INSERT INTO item_venda
                    (venda_id, numero, produto_codigo, nome_produto, quantidade, preco_unitario)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (var insercao = conexao.prepareStatement(sql)) {
            int numero = 1;
            for (var item : venda.itens()) {
                insercao.setLong(1, id);
                insercao.setInt(2, numero++);
                insercao.setString(3, item.produto().codigo());
                insercao.setString(4, item.produto().nome());
                insercao.setInt(5, item.quantidade());
                insercao.setBigDecimal(6, item.produto().preco());
                insercao.addBatch();
            }
            insercao.executeBatch();
        }
    }
}
