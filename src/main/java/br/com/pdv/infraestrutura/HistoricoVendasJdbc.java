package br.com.pdv.infraestrutura;

import br.com.pdv.aplicacao.FalhaPersistencia;
import br.com.pdv.aplicacao.HistoricoVendas;
import br.com.pdv.dominio.FormaPagamento;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

public final class HistoricoVendasJdbc implements HistoricoVendas {
    private final DataSource fonte;

    public HistoricoVendasJdbc(DataSource fonte) {
        this.fonte = fonte;
    }

    @Override
    public List<Resumo> listarRecentes() {
        String sql = """
                SELECT id, criada_em, total, recebido, troco, forma_pagamento, bandeira_cartao, cartao_beneficio
                FROM venda
                ORDER BY id DESC LIMIT 100
                """;
        try (var conexao = fonte.getConnection();
             var consulta = conexao.prepareStatement(sql);
             var linhas = consulta.executeQuery()) {
            var vendas = new ArrayList<Resumo>();
            while (linhas.next()) {
                vendas.add(new Resumo(linhas.getLong(1), linhas.getObject(2, LocalDateTime.class),
                        linhas.getBigDecimal(3), linhas.getBigDecimal(4), linhas.getBigDecimal(5),
                        FormaPagamento.valueOf(linhas.getString(6)), linhas.getString(7),
                        linhas.getObject(8, Boolean.class)));
            }
            return vendas;
        } catch (SQLException e) {
            throw new FalhaPersistencia("Não foi possível consultar as vendas.", e);
        }
    }

    @Override
    public List<Item> listarItens(long vendaId) {
        String sql = """
                SELECT produto_codigo, nome_produto, quantidade, preco_unitario
                FROM item_venda WHERE venda_id = ? ORDER BY numero
                """;
        try (var conexao = fonte.getConnection();
             var consulta = conexao.prepareStatement(sql)) {
            consulta.setLong(1, vendaId);
            try (var linhas = consulta.executeQuery()) {
                var itens = new ArrayList<Item>();
                while (linhas.next()) {
                    itens.add(new Item(linhas.getString(1), linhas.getString(2),
                            linhas.getInt(3), linhas.getBigDecimal(4)));
                }
                return itens;
            }
        } catch (SQLException e) {
            throw new FalhaPersistencia("Não foi possível consultar os itens da venda.", e);
        }
    }
}
