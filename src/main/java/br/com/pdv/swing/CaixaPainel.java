package br.com.pdv.swing;

import br.com.pdv.aplicacao.Catalogo;
import br.com.pdv.aplicacao.FinalizarVenda;
import br.com.pdv.dominio.ItemVenda;
import br.com.pdv.dominio.Venda;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

final class CaixaPainel extends JPanel {
    private final PdvSwing janela;
    private final Catalogo catalogo;
    private final FinalizarVenda finalizar;
    private final List<ItemVenda> carrinho = new ArrayList<>();
    private final JTextField codigo = new JTextField(14);
    private final JSpinner quantidade = new JSpinner(new SpinnerNumberModel(1, 1, Integer.MAX_VALUE, 1));
    private final JTextField recebido = new JTextField(10);
    private final JLabel total = new JLabel();
    private final javax.swing.table.DefaultTableModel modelo =
            PdvSwing.tabela("Código", "Produto", "Quantidade", "Preço unitário", "Subtotal");
    private final JTable tabela = new JTable(modelo);

    CaixaPainel(PdvSwing janela, Catalogo catalogo, FinalizarVenda finalizar) {
        super(new BorderLayout(12, 12));
        this.janela = janela;
        this.catalogo = catalogo;
        this.finalizar = finalizar;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        var entrada = new JPanel(new FlowLayout(FlowLayout.LEADING));
        campo(entrada, "Código do produto", codigo);
        campo(entrada, "Quantidade", quantidade);
        entrada.add(janela.botao("Adicionar", this::adicionar));
        entrada.add(janela.botao("Remover item", this::remover));
        add(entrada, BorderLayout.NORTH);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFillsViewportHeight(true);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        var pagamento = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        pagamento.add(janela.botao("Cancelar carrinho", this::cancelar));
        campo(pagamento, "Recebido em dinheiro", recebido);
        total.setFont(total.getFont().deriveFont(Font.BOLD, 19f));
        pagamento.add(total);
        pagamento.add(janela.botao("Finalizar venda", this::pagar));
        add(pagamento, BorderLayout.SOUTH);
        codigo.addActionListener(e -> janela.acionar(this::adicionar));
        recebido.addActionListener(e -> janela.acionar(this::pagar));
        atualizarTabela();
    }

    private void adicionar() {
        String busca = codigo.getText().strip();
        if (busca.isEmpty()) {
            throw new IllegalArgumentException("Informe o código do produto.");
        }
        try {
            quantidade.commitEdit();
        } catch (java.text.ParseException e) {
            throw new IllegalArgumentException("Informe uma quantidade inteira maior que zero.", e);
        }
        int unidades = (Integer) quantidade.getValue();
        janela.consultar(() -> {
            var produto = catalogo.buscar(busca)
                    .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));
            return new ItemVenda(produto, unidades);
        }, item -> {
            carrinho.add(item);
            atualizarTabela();
            codigo.setText("");
            quantidade.setValue(1);
            codigo.requestFocusInWindow();
        });
    }

    private void remover() {
        int linha = tabela.getSelectedRow();
        if (linha >= 0) {
            carrinho.remove(tabela.convertRowIndexToModel(linha));
            atualizarTabela();
        }
    }

    private void cancelar() {
        if (!carrinho.isEmpty() && JOptionPane.showConfirmDialog(this,
                "Cancelar os itens desta venda?", "Cancelar carrinho",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            limpar();
        }
    }

    private void pagar() {
        if (carrinho.isEmpty()) {
            throw new IllegalArgumentException("Adicione pelo menos um produto.");
        }
        var valor = PdvSwing.valor(recebido.getText());
        var itens = List.copyOf(carrinho);
        janela.consultar(() -> finalizar.executar(itens, valor), resultado -> {
            limpar();
            String mensagem = "Venda #" + resultado.id() + " registrada. Troco "
                    + PdvSwing.moeda(resultado.venda().troco());
            janela.informar(mensagem);
            JOptionPane.showMessageDialog(this, mensagem, "Venda concluída", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void limpar() {
        carrinho.clear();
        recebido.setText("");
        atualizarTabela();
        codigo.requestFocusInWindow();
    }

    private void atualizarTabela() {
        modelo.setRowCount(0);
        for (var item : carrinho) {
            modelo.addRow(new Object[]{item.produto().codigo(), item.produto().nome(), item.quantidade(),
                    PdvSwing.moeda(item.produto().preco()), PdvSwing.moeda(item.subtotal())});
        }
        total.setText("Total " + PdvSwing.moeda(Venda.totalizar(carrinho)));
    }

    private void campo(JPanel painel, String texto, JComponent campo) {
        var rotulo = new JLabel(texto);
        rotulo.setLabelFor(campo);
        painel.add(rotulo);
        painel.add(campo);
    }
}
