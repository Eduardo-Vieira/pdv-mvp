package br.com.pdv.infraestrutura;

import br.com.pdv.aplicacao.CadastroProdutos.Saldo;
import br.com.pdv.aplicacao.EstoqueInsuficiente;
import br.com.pdv.aplicacao.FinalizarVenda;
import br.com.pdv.dominio.DadosCartao;
import br.com.pdv.dominio.FormaPagamento;
import br.com.pdv.dominio.ItemVenda;
import br.com.pdv.dominio.Produto;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "PDV_TESTE_MYSQL", matches = "1")
class CadastroProdutosJdbcTest {
    private final javax.sql.DataSource fonte = ConexaoMySql.porAmbiente();
    private final CadastroProdutosJdbc cadastro = new CadastroProdutosJdbc(fonte);
    private final PdvJdbc vendas = new PdvJdbc(fonte);
    private final HistoricoVendasJdbc historico = new HistoricoVendasJdbc(fonte);

    @ParameterizedTest
    @EnumSource(FormaPagamento.class)
    void historicoPreservaPagamentoEItensOriginais(FormaPagamento forma) throws SQLException {
        String codigo = UUID.randomUUID().toString().replace("-", "");
        var original = new Produto(codigo, "Café de teste", new BigDecimal("8.50"));
        long vendaId = 0;
        try {
            cadastro.cadastrar(original, 3);
            assertThrows(IllegalArgumentException.class, () -> cadastro.cadastrar(original, 20));
            cadastro.ajustarEstoque(codigo, 2);
            assertThrows(EstoqueInsuficiente.class, () -> cadastro.ajustarEstoque(codigo, -6));

            var paraVenda = vendas.buscar(codigo).orElseThrow();
            var recebido = new BigDecimal(forma == FormaPagamento.DINHEIRO ? "20.00" : "17.00");
            var cartao = forma == FormaPagamento.CARTAO ? new DadosCartao("  Alelo  ", true) : null;
            vendaId = new FinalizarVenda(vendas).executar(
                    List.of(new ItemVenda(paraVenda, 2)), forma, recebido, cartao).id();
            var editado = new Produto(codigo, "Café especial", new BigDecimal("9.90"));
            cadastro.atualizar(editado);
            cadastro.ajustarEstoque(codigo, -1);

            assertEquals(new Saldo(editado, 2), cadastro.listarProdutos().stream()
                    .filter(saldo -> saldo.produto().codigo().equals(codigo)).findFirst().orElseThrow());
            var resumo = historico.listarRecentes().getFirst();
            assertEquals(vendaId, resumo.id());
            assertEquals(new BigDecimal("17.00"), resumo.total());
            assertEquals(forma, resumo.formaPagamento());
            assertEquals(cartao == null ? null : "Alelo", resumo.bandeiraCartao());
            assertEquals(cartao == null ? null : Boolean.TRUE, resumo.cartaoBeneficio());
            assertEquals(recebido, resumo.recebido());
            assertEquals(recebido.subtract(resumo.total()), resumo.troco());
            var item = historico.listarItens(vendaId).getFirst();
            assertEquals(original.nome(), item.nome());
            assertEquals(original.preco(), item.precoUnitario());
        } finally {
            limpar(codigo, vendaId);
        }
    }

    private void limpar(String codigo, long vendaId) throws SQLException {
        try (var conexao = fonte.getConnection();
             var itens = conexao.prepareStatement("DELETE FROM item_venda WHERE venda_id = ?");
             var venda = conexao.prepareStatement("DELETE FROM venda WHERE id = ?");
             var produto = conexao.prepareStatement("DELETE FROM produto WHERE codigo = ?")) {
            itens.setLong(1, vendaId);
            itens.executeUpdate();
            venda.setLong(1, vendaId);
            venda.executeUpdate();
            produto.setString(1, codigo);
            produto.executeUpdate();
        }
    }
}
