package br.com.pdv.swing;

import br.com.pdv.aplicacao.CadastroProdutos.Saldo;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;

final class ConsultaProduto {
    private ConsultaProduto() {}

    static Optional<String> escolher(Component origem, List<Saldo> produtos) {
        var dialogo = new JDialog(SwingUtilities.getWindowAncestor(origem),
                "Consultar produto", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        var modelo = PdvSwing.tabela("Código", "Produto", "Preço", "Estoque");
        for (var saldo : produtos) {
            var produto = saldo.produto();
            modelo.addRow(new Object[]{produto.codigo(), produto.nome(), PdvSwing.moeda(produto.preco()), saldo.estoque()});
        }
        var tabela = new JTable(modelo);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFillsViewportHeight(true);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(270);
        var filtro = new TableRowSorter<>(modelo);
        filtro.setSortable(2, false);
        filtro.setSortable(3, false);
        tabela.setRowSorter(filtro);

        var busca = new JTextField(24);
        var rotulo = new JLabel("Buscar por código ou nome");
        rotulo.setLabelFor(busca);
        var selecionar = new JButton("Usar código");
        var fechar = new JButton("Voltar");
        class Selecao extends AbstractAction {
            private String codigo;

            @Override
            public void actionPerformed(ActionEvent evento) {
                int linha = tabela.getSelectedRow();
                if (linha >= 0) {
                    int indice = tabela.convertRowIndexToModel(linha);
                    codigo = produtos.get(indice).produto().codigo();
                    dialogo.dispose();
                }
            }
        }
        var selecao = new Selecao();
        selecionar.addActionListener(selecao);
        busca.addActionListener(selecao);
        selecionar.setEnabled(false);
        fechar.addActionListener(e -> dialogo.dispose());
        tabela.getSelectionModel().addListSelectionListener(e ->
                selecionar.setEnabled(tabela.getSelectedRow() >= 0));
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                int linha = tabela.rowAtPoint(evento.getPoint());
                if (SwingUtilities.isLeftMouseButton(evento) && evento.getClickCount() == 2 && linha >= 0) {
                    tabela.setRowSelectionInterval(linha, linha);
                    selecao.actionPerformed(null);
                }
            }
        });
        busca.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filtrar(); }
            @Override public void removeUpdate(DocumentEvent e) { filtrar(); }
            @Override public void changedUpdate(DocumentEvent e) { filtrar(); }

            private void filtrar() {
                tabela.clearSelection();
                filtro.setRowFilter(RowFilter.regexFilter("(?iu)" + Pattern.quote(busca.getText().strip()), 0, 1));
                if (tabela.getRowCount() > 0) {
                    tabela.setRowSelectionInterval(0, 0);
                }
            }
        });
        tabela.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "escolherProduto");
        tabela.getActionMap().put("escolherProduto", selecao);

        var painel = new JPanel(new BorderLayout(0, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        var pesquisa = new JPanel(new BorderLayout(0, 5));
        pesquisa.add(rotulo, BorderLayout.NORTH);
        pesquisa.add(busca, BorderLayout.CENTER);
        painel.add(pesquisa, BorderLayout.NORTH);
        var lista = new JScrollPane(tabela);
        lista.setPreferredSize(new Dimension(580, 270));
        painel.add(lista, BorderLayout.CENTER);
        var acoes = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        acoes.add(fechar);
        acoes.add(selecionar);
        painel.add(acoes, BorderLayout.SOUTH);
        dialogo.setContentPane(painel);
        var raiz = dialogo.getRootPane();
        raiz.setDefaultButton(selecionar);
        raiz.registerKeyboardAction(e -> dialogo.dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialogo.pack();
        dialogo.setLocationRelativeTo(origem);
        SwingUtilities.invokeLater(busca::requestFocusInWindow);
        dialogo.setVisible(true);
        return Optional.ofNullable(selecao.codigo);
    }
}
