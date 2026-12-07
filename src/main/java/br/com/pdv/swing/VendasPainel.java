package br.com.pdv.swing;

import br.com.pdv.aplicacao.HistoricoVendas;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;

final class VendasPainel extends JPanel {
    private final PdvSwing janela;
    private final HistoricoVendas historico;
    private final javax.swing.table.DefaultTableModel modelo =
            PdvSwing.tabela("Venda", "Data e hora", "Pagamento", "Bandeira", "Total", "Recebido", "Troco");
    private final JTable tabela = new JTable(modelo);
    private List<HistoricoVendas.Resumo> vendas = List.of();

    VendasPainel(PdvSwing janela, HistoricoVendas historico) {
        super(new BorderLayout(12, 12));
        this.janela = janela;
        this.historico = historico;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        var acoes = new JPanel(new FlowLayout(FlowLayout.LEADING));
        acoes.add(new JLabel("Últimas 100 vendas"));
        acoes.add(janela.botao("Atualizar lista", this::carregar));
        acoes.add(janela.botao("Ver itens", this::verItens));
        add(acoes, BorderLayout.NORTH);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFillsViewportHeight(true);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                janela.acionar(this::carregar);
            }
        });
    }

    private void carregar() {
        janela.consultar(historico::listarRecentes, linhas -> {
            vendas = linhas;
            modelo.setRowCount(0);
            var formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            for (var venda : vendas) {
                modelo.addRow(new Object[]{venda.id(), formato.format(venda.data()), venda.formaPagamento(),
                        venda.bandeiraCartao() == null ? "—" : venda.bandeiraCartao(),
                        PdvSwing.moeda(venda.total()),
                        PdvSwing.moeda(venda.recebido()), PdvSwing.moeda(venda.troco())});
            }
        });
    }

    private void verItens() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            throw new IllegalArgumentException("Selecione uma venda na lista.");
        }
        long id = vendas.get(tabela.convertRowIndexToModel(linha)).id();
        janela.consultar(() -> historico.listarItens(id), itens -> {
            var modeloItens = PdvSwing.tabela("Código", "Produto", "Quantidade", "Preço unitário");
            for (var item : itens) {
                modeloItens.addRow(new Object[]{item.codigo(), item.nome(), item.quantidade(),
                        PdvSwing.moeda(item.precoUnitario())});
            }
            var tabelaItens = new JTable(modeloItens);
            PdvSwing.ampliarTextoDosItens(tabelaItens);
            tabelaItens.getColumnModel().getColumn(1).setPreferredWidth(285);
            tabelaItens.setPreferredScrollableViewportSize(new java.awt.Dimension(630, 240));
            JOptionPane.showMessageDialog(this, new JScrollPane(tabelaItens), "Itens da venda #" + id,
                    JOptionPane.PLAIN_MESSAGE);
        });
    }
}
