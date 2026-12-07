package br.com.pdv.infraestrutura;

import br.com.pdv.aplicacao.EstoqueInsuficiente;
import br.com.pdv.aplicacao.FalhaPersistencia;
import br.com.pdv.aplicacao.FinalizarVenda;
import br.com.pdv.dominio.ItemVenda;
import br.com.pdv.dominio.Produto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "PDV_TESTE_MYSQL", matches = "1")
class PdvJdbcTest {
    private final DataSource fonte = ConexaoMySql.porAmbiente();
    private final PdvJdbc repositorio = new PdvJdbc(fonte);
    private final FinalizarVenda finalizar = new FinalizarVenda(repositorio);

    @Test
    void registraVendaEBaixaEstoque() throws SQLException {
        var produto = repositorio.buscar("1001").orElseThrow();
        int saldo = estoque("1001");

        long id = finalizar.executar(List.of(new ItemVenda(produto, 2)), new BigDecimal("40.00")).id();

        assertEquals(saldo - 2, estoque("1001"));
        try (var conexao = fonte.getConnection();
             var consulta = conexao.prepareStatement("""
                     SELECT v.total, v.troco, i.quantidade, i.preco_unitario
                     FROM venda v JOIN item_venda i ON i.venda_id = v.id WHERE v.id = ?
                     """)) {
            consulta.setLong(1, id);
            try (var linhas = consulta.executeQuery()) {
                assertTrue(linhas.next());
                assertEquals(new BigDecimal("37.80"), linhas.getBigDecimal("total"));
                assertEquals(new BigDecimal("2.20"), linhas.getBigDecimal("troco"));
                assertEquals(2, linhas.getInt("quantidade"));
                assertEquals(produto.preco(), linhas.getBigDecimal("preco_unitario"));
                assertFalse(linhas.next());
            }
        }
    }

    @Test
    void reverteBaixaAnteriorQuandoOutroProdutoNaoTemEstoque() throws SQLException {
        var cafe = repositorio.buscar("1001").orElseThrow();
        var leite = repositorio.buscar("1002").orElseThrow();
        int saldoCafe = estoque("1001");
        int saldoLeite = estoque("1002");
        long vendas = contarVendas();

        assertThrows(EstoqueInsuficiente.class, () -> finalizar.executar(
                List.of(new ItemVenda(cafe, 1), new ItemVenda(leite, saldoLeite + 1)),
                new BigDecimal("10000.00")));
        assertEquals(saldoCafe, estoque("1001"));
        assertEquals(saldoLeite, estoque("1002"));
        assertEquals(vendas, contarVendas());
    }

    @Test
    void reverteVendaEBaixaQuandoInsercaoDoItemFalha() throws SQLException {
        var cafe = repositorio.buscar("1001").orElseThrow();

        int saldo = estoque("1001");
        long vendas = contarVendas();

        try (var conexao = fonte.getConnection(); var comando = conexao.createStatement()) {
            comando.execute("""
                    ALTER TABLE item_venda ADD CONSTRAINT pdv_teste_rejeitar_item
                    CHECK (nome_produto <> 'PDV teste de reversão')
                    """);
            try {
                var produto = new Produto(cafe.codigo(), "PDV teste de reversão", cafe.preco());
                var falha = assertThrows(FalhaPersistencia.class, () -> finalizar.executar(
                        List.of(new ItemVenda(produto, 1)), new BigDecimal("20.00")));
                assertEquals(3819, ((SQLException) falha.getCause()).getErrorCode());
            } finally {
                comando.execute("ALTER TABLE item_venda DROP CHECK pdv_teste_rejeitar_item");
            }
        }
        assertEquals(saldo, estoque("1001"));
        assertEquals(vendas, contarVendas());
    }

    private int estoque(String codigo) throws SQLException {
        try (var conexao = fonte.getConnection();
             var consulta = conexao.prepareStatement("SELECT estoque FROM produto WHERE codigo = ?")) {
            consulta.setString(1, codigo);
            try (var linhas = consulta.executeQuery()) {
                assertTrue(linhas.next());
                return linhas.getInt(1);
            }
        }
    }

    private long contarVendas() throws SQLException {
        try (var conexao = fonte.getConnection();
             var consulta = conexao.createStatement();
             var linhas = consulta.executeQuery("SELECT COUNT(*) FROM venda")) {
            assertTrue(linhas.next());
            return linhas.getLong(1);
        }
    }
}
