package br.com.pdv.terminal;

import br.com.pdv.aplicacao.Catalogo;
import br.com.pdv.aplicacao.EstoqueInsuficiente;
import br.com.pdv.aplicacao.FalhaPersistencia;
import br.com.pdv.aplicacao.FinalizarVenda;
import br.com.pdv.dominio.ItemVenda;
import br.com.pdv.dominio.Venda;
import br.com.pdv.infraestrutura.ConexaoMySql;
import br.com.pdv.infraestrutura.PdvJdbc;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;

public final class PdvTerminal {
    private final Catalogo catalogo;
    private final FinalizarVenda finalizarVenda;
    private final Scanner entrada;
    private final List<ItemVenda> itens = new ArrayList<>();
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    private PdvTerminal(Catalogo catalogo, FinalizarVenda finalizarVenda, Scanner entrada) {
        this.catalogo = catalogo;
        this.finalizarVenda = finalizarVenda;
        this.entrada = entrada;
    }

    public static void main(String[] args) {
        var repositorio = new PdvJdbc(ConexaoMySql.porAmbiente());
        try (var entrada = new Scanner(System.in)) {
            new PdvTerminal(repositorio, new FinalizarVenda(repositorio), entrada).executar();
        }
    }

    private void executar() {
        System.out.println("PDV • Caixa");
        while (true) {
            Optional<String> opcao = ler("1 Adicionar | 2 Ver carrinho | 3 Pagar em dinheiro | 4 Cancelar | 0 Sair");
            if (opcao.isEmpty() || opcao.get().equals("0")) {
                return;
            }
            try {
                switch (opcao.get()) {
                    case "1" -> adicionar();
                    case "2" -> mostrarCarrinho();
                    case "3" -> pagar();
                    case "4" -> {
                        itens.clear();
                        System.out.println("Carrinho cancelado.");
                    }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Informe um número válido.");
            } catch (IllegalArgumentException | EstoqueInsuficiente | FalhaPersistencia e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private Optional<String> ler(String mensagem) {
        System.out.println(mensagem);
        return entrada.hasNextLine() ? Optional.of(entrada.nextLine().strip()) : Optional.empty();
    }

    private void adicionar() {
        ler("Código do produto").ifPresent(codigo -> {
            var produto = catalogo.buscar(codigo)
                    .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));
            ler("Quantidade de " + produto.nome()).ifPresent(valor -> {
                itens.add(new ItemVenda(produto, Integer.parseInt(valor)));
                mostrarCarrinho();
            });
        });
    }

    private void mostrarCarrinho() {
        for (var item : itens) {
            System.out.printf("%d x %s  %s%n", item.quantidade(), item.produto().nome(),
                    moeda.format(item.subtotal()));
        }
        System.out.println("Total " + moeda.format(Venda.totalizar(itens)));
    }

    private void pagar() {
        if (itens.isEmpty()) {
            System.out.println("O carrinho está vazio.");
            return;
        }
        mostrarCarrinho();
        ler("Valor recebido (ex.: 50,00)").ifPresent(valor -> {
            if (!valor.matches("[0-9]{1,28}([,.][0-9]{1,2})?")) {
                throw new IllegalArgumentException("Informe um valor em reais sem separador de milhar.");
            }
            var resultado = finalizarVenda.executar(itens, new BigDecimal(valor.replace(',', '.')));
            itens.clear();
            System.out.printf("Venda #%d registrada. Troco %s%n",
                    resultado.id(), moeda.format(resultado.venda().troco()));
        });
    }
}
