package br.com.pdv.swing;

import br.com.pdv.aplicacao.Catalogo;
import br.com.pdv.aplicacao.FinalizarVenda;
import br.com.pdv.dominio.ItemVenda;
import br.com.pdv.dominio.Venda;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;

final class CaixaPainel extends JPanel {
    private static final Color FUNDO_CATALOGO = new Color(237, 243, 247);
    private static final Color FUNDO_PAGAMENTO = new Color(17, 42, 55);
    private static final Color DESTAQUE = new Color(157, 245, 203);

    private final PdvSwing janela;
    private final Catalogo catalogo;
    private final FinalizarVenda finalizar;
    private final List<ItemVenda> carrinho = new ArrayList<>();
    private final JTextField codigo = new JTextField(14);
    private final JSpinner quantidade = new JSpinner(new SpinnerNumberModel(1, 1, Integer.MAX_VALUE, 1));
    private final JTextField recebido = new JTextField(10);
    private final JLabel total = new JLabel();
    private final JLabel rotuloTroco = new JLabel("Troco");
    private final JLabel troco = new JLabel();
    private final JLabel itens = new JLabel();
    private BigDecimal totalAtual = BigDecimal.ZERO;
    private final javax.swing.table.DefaultTableModel modelo =
            PdvSwing.tabela("Código", "Produto", "Quantidade", "Preço unitário", "Subtotal");
    private final JTable tabela = new JTable(modelo);

    CaixaPainel(PdvSwing janela, Catalogo catalogo, FinalizarVenda finalizar) {
        super(new BorderLayout(12, 12));
        this.janela = janela;
        this.catalogo = catalogo;
        this.finalizar = finalizar;
        setBackground(FUNDO_CATALOGO);
        setBorder(BorderFactory.createEmptyBorder(14, 20, 16, 20));
        add(montarItens(), BorderLayout.CENTER);
        add(montarPagamento(), BorderLayout.EAST);

        codigo.addActionListener(e -> janela.acionar(this::adicionar));
        recebido.addActionListener(e -> janela.acionar(this::pagar));
        recebido.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent evento) { atualizarTroco(); }
            @Override public void removeUpdate(DocumentEvent evento) { atualizarTroco(); }
            @Override public void changedUpdate(DocumentEvent evento) { atualizarTroco(); }
        });
        atalho("F2", this::focarCodigo);
        atalho("F4", recebido::requestFocusInWindow);
        atualizarTabela();
    }

    void focarCodigo() {
        codigo.requestFocusInWindow();
    }

    private JPanel montarItens() {
        var painel = new JPanel(new BorderLayout(0, 12));
        painel.setOpaque(false);
        var entrada = new JPanel(new GridBagLayout());
        entrada.setOpaque(false);
        var restricoes = new GridBagConstraints();
        restricoes.gridy = 0;
        restricoes.fill = GridBagConstraints.HORIZONTAL;
        restricoes.insets = new Insets(0, 0, 0, 8);
        codigo.setFont(codigo.getFont().deriveFont(18f));
        restricoes.weightx = 1;
        entrada.add(campo(new JLabel("Código de barras ou produto (F2)"), codigo), restricoes);
        restricoes.gridx = 1;
        restricoes.weightx = 0;
        entrada.add(campo(new JLabel("Quantidade"), quantidade), restricoes);
        restricoes.gridx = 2;
        restricoes.anchor = GridBagConstraints.SOUTH;
        restricoes.fill = GridBagConstraints.NONE;
        restricoes.insets = new Insets(0, 0, 0, 0);
        entrada.add(janela.botao("Adicionar", this::adicionar), restricoes);
        painel.add(entrada, BorderLayout.NORTH);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFillsViewportHeight(true);
        tabela.setRowHeight(32);
        tabela.setShowVerticalLines(false);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(78);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(240);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(58);
        var numero = new DefaultTableCellRenderer();
        numero.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int coluna = 2; coluna <= 4; coluna++) {
            tabela.getColumnModel().getColumn(coluna).setCellRenderer(numero);
        }
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);

        var rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.add(itens, BorderLayout.WEST);
        var acoes = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        acoes.setOpaque(false);
        acoes.add(janela.botao("Remover selecionado", this::remover));
        acoes.add(janela.botao("Cancelar venda", this::cancelar));
        rodape.add(acoes, BorderLayout.EAST);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel montarPagamento() {
        var painel = new JPanel(new BorderLayout(0, 18));
        painel.setPreferredSize(new Dimension(270, 0));
        painel.setBackground(FUNDO_PAGAMENTO);
        painel.setBorder(BorderFactory.createEmptyBorder(22, 18, 22, 18));

        var valores = new JPanel();
        valores.setOpaque(false);
        valores.setLayout(new BoxLayout(valores, BoxLayout.Y_AXIS));
        var rotuloTotal = new JLabel("Total a pagar");
        rotuloTotal.setForeground(Color.WHITE);
        total.setForeground(DESTAQUE);
        total.setFont(total.getFont().deriveFont(Font.BOLD, 36f));
        valores.add(rotuloTotal);
        valores.add(Box.createVerticalStrut(6));
        valores.add(total);
        valores.add(Box.createVerticalStrut(26));

        recebido.setFont(recebido.getFont().deriveFont(20f));
        var rotuloRecebido = new JLabel("Recebido em dinheiro (F4)");
        rotuloRecebido.setForeground(Color.WHITE);
        var campoRecebido = campo(rotuloRecebido, recebido);
        campoRecebido.setAlignmentX(LEFT_ALIGNMENT);
        valores.add(campoRecebido);
        valores.add(Box.createVerticalStrut(24));
        rotuloTroco.setForeground(Color.WHITE);
        troco.setForeground(DESTAQUE);
        troco.setFont(troco.getFont().deriveFont(Font.BOLD, 26f));
        valores.add(rotuloTroco);
        valores.add(Box.createVerticalStrut(6));
        valores.add(troco);
        painel.add(valores, BorderLayout.NORTH);

        var pagar = janela.botao("Finalizar venda", this::pagar);
        pagar.setFont(pagar.getFont().deriveFont(Font.BOLD, 16f));
        pagar.setPreferredSize(new Dimension(0, 50));
        painel.add(pagar, BorderLayout.SOUTH);
        return painel;
    }

    private void atalho(String tecla, Runnable acao) {
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(tecla), tecla);
        getActionMap().put(tecla, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent evento) {
                janela.acionar(acao);
            }
        });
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
        totalAtual = Venda.totalizar(carrinho);
        total.setText(PdvSwing.moeda(totalAtual));
        long unidades = carrinho.stream().mapToLong(ItemVenda::quantidade).sum();
        itens.setText(unidades + (unidades == 1 ? " unidade" : " unidades"));
        atualizarTroco();
    }

    private void atualizarTroco() {
        rotuloTroco.setText("Troco");
        troco.setText("—");
        if (carrinho.isEmpty() || recebido.getText().isBlank()) {
            return;
        }
        BigDecimal diferenca;
        try {
            diferenca = PdvSwing.valor(recebido.getText()).subtract(totalAtual);
        } catch (IllegalArgumentException e) {
            return;
        }
        if (diferenca.signum() < 0) {
            rotuloTroco.setText("Valor faltante");
        }
        troco.setText(PdvSwing.moeda(diferenca.abs()));
    }

    private JPanel campo(JLabel rotulo, JComponent campo) {
        var painel = new JPanel(new BorderLayout(0, 5));
        painel.setOpaque(false);
        rotulo.setLabelFor(campo);
        painel.add(rotulo, BorderLayout.NORTH);
        painel.add(campo, BorderLayout.CENTER);
        return painel;
    }
}
