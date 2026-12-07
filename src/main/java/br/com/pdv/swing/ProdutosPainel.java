package br.com.pdv.swing;

import br.com.pdv.aplicacao.CadastroProdutos;
import br.com.pdv.dominio.Produto;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;

final class ProdutosPainel extends JPanel {
    private final PdvSwing janela;
    private final CadastroProdutos cadastro;
    private final JTextField busca = new JTextField(22);
    private final javax.swing.table.DefaultTableModel modelo = PdvSwing.tabela("Código", "Produto", "Preço", "Estoque");
    private final JTable tabela = new JTable(modelo);
    private final TableRowSorter<javax.swing.table.DefaultTableModel> filtro = new TableRowSorter<>(modelo);
    private List<CadastroProdutos.Saldo> produtos = List.of();

    ProdutosPainel(PdvSwing janela, CadastroProdutos cadastro) {
        super(new BorderLayout(12, 12));
        this.janela = janela;
        this.cadastro = cadastro;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        var barra = new JPanel(new BorderLayout());
        var pesquisa = new JPanel(new FlowLayout(FlowLayout.LEADING));
        var rotulo = new JLabel("Buscar");
        rotulo.setLabelFor(busca);
        pesquisa.add(rotulo);
        pesquisa.add(busca);
        pesquisa.add(janela.botao("Atualizar lista", this::carregar));
        barra.add(pesquisa, BorderLayout.NORTH);

        var acoes = new JPanel(new FlowLayout(FlowLayout.LEADING));
        acoes.add(janela.botao("Novo produto", () -> editar(null)));
        acoes.add(janela.botao("Editar", () -> editar(selecionado())));
        acoes.add(janela.botao("Ajustar estoque", this::ajustarEstoque));
        barra.add(acoes, BorderLayout.SOUTH);
        add(barra, BorderLayout.NORTH);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        filtro.setSortable(2, false);
        filtro.setSortable(3, false);
        tabela.setRowSorter(filtro);
        tabela.setFillsViewportHeight(true);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        busca.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filtrar(); }
            @Override public void removeUpdate(DocumentEvent e) { filtrar(); }
            @Override public void changedUpdate(DocumentEvent e) { filtrar(); }
        });
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                janela.acionar(this::carregar);
            }
        });
    }

    private void carregar() {
        janela.consultar(cadastro::listarProdutos, this::mostrar);
    }

    private void mostrar(List<CadastroProdutos.Saldo> linhas) {
        produtos = linhas;
        modelo.setRowCount(0);
        for (var saldo : produtos) {
            var produto = saldo.produto();
            modelo.addRow(new Object[]{produto.codigo(), produto.nome(), PdvSwing.moeda(produto.preco()), saldo.estoque()});
        }
    }

    private void filtrar() {
        filtro.setRowFilter(RowFilter.regexFilter("(?iu)" + Pattern.quote(busca.getText().strip()), 0, 1));
    }

    private CadastroProdutos.Saldo selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            throw new IllegalArgumentException("Selecione um produto na lista.");
        }
        return produtos.get(tabela.convertRowIndexToModel(linha));
    }

    private void editar(CadastroProdutos.Saldo saldo) {
        boolean novo = saldo == null;
        var codigo = new JTextField(novo ? "" : saldo.produto().codigo(), 24);
        var nome = new JTextField(novo ? "" : saldo.produto().nome(), 24);
        var preco = new JTextField(novo ? "" : saldo.produto().preco().toPlainString().replace('.', ','), 12);
        var estoque = new JTextField("0", 12);
        codigo.setEditable(novo);

        var campos = new JPanel(new GridLayout(0, 2, 8, 8));
        campo(campos, "Código", codigo);
        campo(campos, "Nome", nome);
        campo(campos, "Preço (R$)", preco);
        if (novo) {
            campo(campos, "Estoque inicial", estoque);
        }

        String titulo = novo ? "Novo produto" : "Editar produto";
        while (JOptionPane.showConfirmDialog(this, campos, titulo, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                var produto = new Produto(codigo.getText().strip(), nome.getText().strip(), PdvSwing.valor(preco.getText()));
                int inicial = novo ? inteiro(estoque.getText()) : 0;
                if (inicial < 0) {
                    throw new IllegalArgumentException("O estoque inicial deve ser zero ou maior.");
                }
                salvar(produto, inicial, novo);
                return;
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), titulo, JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void salvar(Produto produto, int inicial, boolean novo) {
        janela.consultar(() -> {
            if (novo) {
                cadastro.cadastrar(produto, inicial);
            } else {
                cadastro.atualizar(produto);
            }
            return produto.codigo();
        }, codigo -> atualizarAposGravacao("Produto " + codigo + " salvo."));
    }

    private void ajustarEstoque() {
        var saldo = selecionado();
        String valor = JOptionPane.showInputDialog(this,
                "Informe a variação para " + saldo.produto().nome() + " (ex.: 10 ou -3).",
                "Ajustar estoque", JOptionPane.PLAIN_MESSAGE);
        if (valor != null) {
            int variacao = inteiro(valor);
            janela.consultar(() -> {
                cadastro.ajustarEstoque(saldo.produto().codigo(), variacao);
                return saldo.produto().codigo();
            }, codigo -> atualizarAposGravacao("Estoque do produto " + codigo + " ajustado."));
        }
    }

    private void atualizarAposGravacao(String mensagem) {
        janela.consultar(cadastro::listarProdutos, linhas -> {
            mostrar(linhas);
            janela.informar(mensagem);
        });
    }

    private int inteiro(String valor) {
        try {
            return Integer.parseInt(valor.strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe uma quantidade inteira válida.", e);
        }
    }

    private void campo(JPanel painel, String texto, JTextField campo) {
        var rotulo = new JLabel(texto);
        rotulo.setLabelFor(campo);
        painel.add(rotulo);
        painel.add(campo);
    }
}
