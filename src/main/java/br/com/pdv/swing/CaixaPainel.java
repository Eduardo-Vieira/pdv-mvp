package br.com.pdv.swing;

import br.com.pdv.aplicacao.CadastroBandeiras;
import br.com.pdv.aplicacao.CadastroProdutos;
import br.com.pdv.aplicacao.Catalogo;
import br.com.pdv.aplicacao.FinalizarVenda;
import br.com.pdv.dominio.DadosCartao;
import br.com.pdv.dominio.FormaPagamento;
import br.com.pdv.dominio.ItemVenda;
import br.com.pdv.dominio.Venda;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.HierarchyEvent;
import java.math.BigDecimal;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultFormatter;
import javax.swing.text.DefaultFormatterFactory;
import javax.swing.text.DocumentFilter;

final class CaixaPainel extends JPanel {
    private static final Color FUNDO_CATALOGO = new Color(237, 243, 247);
    private static final Color FUNDO_PAGAMENTO = new Color(20, 61, 67);
    private static final Color DESTAQUE = new Color(184, 252, 218);

    private static final Pattern DIGITOS = Pattern.compile("[0-9]*");
    private static final DocumentFilter FILTRO_NUMERICO = new DocumentFilter() {
        @Override
        public void insertString(FilterBypass atalho, int posicao, String texto, AttributeSet atributos)
                throws BadLocationException {
            replace(atalho, posicao, 0, texto, atributos);
        }

        @Override
        public void replace(FilterBypass atalho, int posicao, int tamanho, String texto, AttributeSet atributos)
                throws BadLocationException {
            if (texto == null || DIGITOS.matcher(texto).matches()) {
                atalho.replace(posicao, tamanho, texto, atributos);
            }
        }
    };

    private final PdvSwing janela;
    private final Catalogo catalogo;
    private final CadastroProdutos cadastro;
    private final CadastroBandeiras cadastroBandeiras;
    private final FinalizarVenda finalizar;
    private final List<ItemVenda> carrinho = new ArrayList<>();
    private final JTextField codigo = new JTextField(14);
    private final JSpinner quantidade = new JSpinner(new SpinnerNumberModel(1, 1, Integer.MAX_VALUE, 1));
    private final JTextField recebido = new JTextField(10);
    private final JLabel total = new JLabel();
    private final JLabel rotuloTroco = new JLabel("Troco");
    private final JLabel troco = new JLabel();
    private final JLabel itens = new JLabel();
    private final JLabel ultimoProduto = new JLabel("Aguardando produto");
    private final JLabel precoUnitario = new JLabel();
    private final JLabel precoItem = new JLabel();
    private final JLabel subtotal = new JLabel();
    private final JLabel situacao = new JLabel();
    private final JLabel horario = new JLabel();
    private final DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm:ss");
    private final Timer relogio = new Timer(1000, e -> atualizarHorario());
    private BigDecimal totalAtual = BigDecimal.ZERO;
    private final javax.swing.table.DefaultTableModel modelo =
            PdvSwing.tabela("Item", "Código", "Produto", "Qtd.", "Preço unit.", "Total");
    private final JTable tabela = new JTable(modelo);

    CaixaPainel(PdvSwing janela, Catalogo catalogo, CadastroProdutos cadastro,
                CadastroBandeiras cadastroBandeiras, FinalizarVenda finalizar) {
        super(new BorderLayout(12, 12));
        this.janela = janela;
        this.catalogo = catalogo;
        this.cadastro = cadastro;
        this.cadastroBandeiras = cadastroBandeiras;
        this.finalizar = finalizar;
        setBackground(FUNDO_CATALOGO);
        setBorder(BorderFactory.createEmptyBorder(14, 20, 16, 20));
        add(montarCabecalho(), BorderLayout.NORTH);
        var operacao = new JPanel(new GridBagLayout());
        operacao.setOpaque(false);
        var logo = new LogoMercado(janela);
        var coluna = new GridBagConstraints();
        coluna.gridy = 0;
        coluna.weighty = 1;
        coluna.fill = GridBagConstraints.BOTH;
        coluna.insets = new Insets(0, 0, 0, 12);

        coluna.gridx = 0;
        coluna.weightx = 0.30;
        operacao.add(logo, coluna);
        coluna.gridx = 1;
        coluna.weightx = 0;
        operacao.add(montarEntrada(), coluna);
        coluna.gridx = 2;
        coluna.weightx = 0.70;
        coluna.insets = new Insets(0, 0, 0, 0);
        operacao.add(montarItens(), coluna);
        add(operacao, BorderLayout.CENTER);
        add(montarRodape(), BorderLayout.SOUTH);

        configurarCamposNumericos();
        codigo.addActionListener(e -> janela.acionar(this::adicionar));
        recebido.addActionListener(evento -> {
            var confirmar = recebido.getRootPane().getDefaultButton();
            if (confirmar != null) {
                confirmar.doClick();
            }
        });
        recebido.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent evento) { atualizarTroco(); }
            @Override public void removeUpdate(DocumentEvent evento) { atualizarTroco(); }
            @Override public void changedUpdate(DocumentEvent evento) { atualizarTroco(); }
        });
        atalho("F2", this::focarCodigo);
        atalho("Q", this::focarQuantidade);
        atalho("F3", this::consultarProduto);
        atalho("F4", this::pagar);
        atalho("F5", this::remover);
        atalho("F7", this::cancelar);
        atalho("F10", logo::escolher);
        addHierarchyListener(evento -> {
            if ((evento.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (isShowing()) {
                    atualizarHorario();
                    relogio.start();
                } else {
                    relogio.stop();
                }
            }
        });
        atualizarTabela();
    }

    private void configurarCamposNumericos() {
        ((AbstractDocument) codigo.getDocument()).setDocumentFilter(FILTRO_NUMERICO);
        var editor = (JSpinner.DefaultEditor) quantidade.getEditor();
        var campo = editor.getTextField();
        campo.setColumns(10);
        campo.setHorizontalAlignment(SwingConstants.RIGHT);

        var formato = new DefaultFormatter() {
            @Override
            protected DocumentFilter getDocumentFilter() {
                return FILTRO_NUMERICO;
            }

            @Override
            public Object stringToValue(String texto) throws ParseException {
                try {
                    int unidades = Integer.parseInt(texto);
                    if (unidades > 0) {
                        return unidades;
                    }
                } catch (NumberFormatException e) {
                    var erro = new ParseException("Quantidade inteira inválida.", 0);
                    erro.initCause(e);
                    throw erro;
                }
                throw new ParseException("A quantidade deve ser maior que zero.", 0);
            }
        };
        campo.setFormatterFactory(new DefaultFormatterFactory(formato));
    }

    void focarCodigo() {
        codigo.requestFocusInWindow();
    }

    private void focarQuantidade() {
        var editor = (JSpinner.DefaultEditor) quantidade.getEditor();
        var campo = editor.getTextField();
        if (campo.isFocusOwner()) {
            campo.selectAll();
            return;
        }
        var selecionar = new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent evento) {
                campo.removeFocusListener(this);
                SwingUtilities.invokeLater(campo::selectAll);
            }
        };
        campo.addFocusListener(selecionar);
        if (!campo.requestFocusInWindow()) {
            campo.removeFocusListener(selecionar);
        }
    }

    private JPanel montarCabecalho() {
        var painel = new JPanel(new BorderLayout(0, 8));
        painel.setOpaque(false);
        painel.add(horario, BorderLayout.NORTH);
        horario.setHorizontalAlignment(SwingConstants.RIGHT);
        ultimoProduto.setFont(ultimoProduto.getFont().deriveFont(Font.BOLD, 28f));
        ultimoProduto.setForeground(Color.WHITE);
        ultimoProduto.setOpaque(true);
        ultimoProduto.setBackground(FUNDO_PAGAMENTO);
        ultimoProduto.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        painel.add(ultimoProduto, BorderLayout.CENTER);
        return painel;
    }

    private void atualizarHorario() {
        horario.setText(formatoHora.format(LocalDateTime.now()));
    }

    private JPanel montarEntrada() {
        var painel = new JPanel(new BorderLayout());
        painel.setPreferredSize(new Dimension(235, 0));
        painel.setMinimumSize(new Dimension(235, 0));
        painel.setBackground(Color.WHITE);
        painel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        var campos = new JPanel();
        campos.setOpaque(false);
        campos.setLayout(new BoxLayout(campos, BoxLayout.Y_AXIS));
        codigo.setFont(codigo.getFont().deriveFont(18f));
        campos.add(campo(new JLabel("Código (F2)"), codigo));
        campos.add(Box.createVerticalStrut(8));
        campos.add(campo(new JLabel("Quantidade (Q)"), quantidade));
        campos.add(Box.createVerticalStrut(8));
        campos.add(campo(new JLabel("Preço unitário do último item"), precoUnitario));
        campos.add(Box.createVerticalStrut(8));
        campos.add(campo(new JLabel("Total do último item"), precoItem));
        campos.add(Box.createVerticalStrut(12));
        var adicionar = janela.botao("Adicionar (Enter)", this::adicionar);
        adicionar.setAlignmentX(LEFT_ALIGNMENT);
        campos.add(adicionar);
        painel.add(campos, BorderLayout.NORTH);
        return painel;
    }

    private JPanel montarItens() {
        var painel = new JPanel(new BorderLayout(0, 6));
        painel.setPreferredSize(new Dimension(300, 240));
        painel.setMinimumSize(new Dimension(300, 0));
        painel.setOpaque(false);
        var titulo = new JLabel("Itens da venda");
        titulo.setLabelFor(tabela);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 16f));
        painel.add(titulo, BorderLayout.NORTH);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFillsViewportHeight(true);
        PdvSwing.ampliarTextoDosItens(tabela);
        tabela.setShowVerticalLines(false);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(34);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(75);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(220);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(50);
        var numero = new DefaultTableCellRenderer();
        numero.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int coluna : new int[]{0, 3, 4, 5}) {
            tabela.getColumnModel().getColumn(coluna).setCellRenderer(numero);
        }
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return painel;
    }

    private JPanel montarRodape() {
        var rodape = new JPanel(new BorderLayout(0, 8));
        rodape.setOpaque(false);
        var resumo = new JPanel(new GridLayout(1, 2, 10, 0));
        resumo.setOpaque(false);
        resumo.add(cartaoResumo("Situação", situacao, Color.WHITE));
        subtotal.setHorizontalAlignment(SwingConstants.RIGHT);
        resumo.add(cartaoResumo("Subtotal", subtotal, DESTAQUE));
        rodape.add(resumo, BorderLayout.CENTER);

        var acoes = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        acoes.setOpaque(false);
        acoes.add(itens);
        acoes.add(janela.botao("Remover item (F5)", this::remover));
        acoes.add(janela.botao("Cancelar venda (F7)", this::cancelar));
        var receber = janela.botao("Receber (F4)", this::pagar);
        receber.setFont(receber.getFont().deriveFont(Font.BOLD));
        acoes.add(receber);
        var comandos = new JPanel(new BorderLayout(12, 0));
        comandos.setOpaque(false);
        var atalhos = new JPanel(new GridLayout(0, 1, 0, 2));
        atalhos.setOpaque(false);
        atalhos.add(new JLabel("Consultar produto (F3)"));
        atalhos.add(new JLabel("Esc · Voltar ao menu"));
        comandos.add(atalhos, BorderLayout.WEST);
        comandos.add(acoes, BorderLayout.CENTER);
        rodape.add(comandos, BorderLayout.SOUTH);
        return rodape;
    }

    private JPanel cartaoResumo(String texto, JLabel valor, Color cor) {
        var painel = new JPanel(new BorderLayout(0, 4));
        painel.setBackground(FUNDO_PAGAMENTO);
        painel.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        var rotulo = new JLabel(texto, valor.getHorizontalAlignment());
        rotulo.setForeground(Color.WHITE);
        valor.setFont(valor.getFont().deriveFont(Font.BOLD, 25f));
        valor.setForeground(cor);
        painel.add(rotulo, BorderLayout.NORTH);
        painel.add(valor, BorderLayout.CENTER);
        return painel;
    }

    private JPanel montarPagamento(JComboBox<FormaPagamento> formas, JComboBox<String> bandeira) {
        var painel = new JPanel(new GridLayout(0, 1, 0, 10));
        total.setFont(total.getFont().deriveFont(Font.BOLD, 24f));
        total.setText(PdvSwing.moeda(totalAtual));
        recebido.setFont(recebido.getFont().deriveFont(20f));
        troco.setFont(troco.getFont().deriveFont(Font.BOLD, 20f));
        painel.add(campo(new JLabel("Total a pagar"), total));
        var escolha = campo(new JLabel("Forma de pagamento"), formas);
        escolha.add(new JLabel("F1 Dinheiro   •   F2 Cartão   •   F3 Pix"), BorderLayout.SOUTH);
        painel.add(escolha);

        var layout = new CardLayout();
        var detalhes = new JPanel(layout);
        var dinheiro = new JPanel(new GridLayout(0, 1, 0, 10));
        dinheiro.add(campo(new JLabel("Recebido em dinheiro"), recebido));
        dinheiro.add(campo(rotuloTroco, troco));
        var cartao = new JPanel(new GridLayout(0, 1, 0, 6));
        cartao.add(campo(new JLabel("Bandeira do cartão"), bandeira));
        if (bandeira.getItemCount() == 0) {
            cartao.add(new JLabel("Cadastre uma bandeira no menu principal."));
        }
        cartao.add(new JLabel("Confirme o pagamento na maquininha."));
        detalhes.add(dinheiro, FormaPagamento.DINHEIRO.name());
        detalhes.add(cartao, FormaPagamento.CARTAO.name());
        detalhes.add(new JLabel("Confirme o recebimento do Pix."), FormaPagamento.PIX.name());
        formas.addActionListener(evento -> {
            var forma = (FormaPagamento) formas.getSelectedItem();
            layout.show(detalhes, forma.name());
        });
        painel.add(detalhes);
        formas.addHierarchyListener(evento -> {
            if ((evento.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && formas.isShowing()) {
                SwingUtilities.invokeLater(formas::requestFocusInWindow);
            }
        });
        atalhoPagamento(painel, formas, "F1", FormaPagamento.DINHEIRO, recebido);
        atalhoPagamento(painel, formas, "F2", FormaPagamento.CARTAO, bandeira);
        atalhoPagamento(painel, formas, "F3", FormaPagamento.PIX, null);
        atualizarTroco();
        return painel;
    }

    private void atalhoPagamento(JPanel painel, JComboBox<FormaPagamento> formas, String tecla,
                                 FormaPagamento forma, JComponent entrada) {
        painel.registerKeyboardAction(evento -> {
            formas.setPopupVisible(false);
            formas.setSelectedItem(forma);
            if (entrada != null) {
                entrada.requestFocusInWindow();
                if (entrada instanceof JTextField campo) {
                    campo.selectAll();
                }
            } else {
                var confirmar = painel.getRootPane().getDefaultButton();
                if (confirmar != null) {
                    confirmar.requestFocusInWindow();
                }
            }
        }, KeyStroke.getKeyStroke(tecla), WHEN_IN_FOCUSED_WINDOW);
    }

    void atalho(String tecla, Runnable acao) {
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(tecla), tecla);
        getActionMap().put(tecla, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent evento) {
                janela.acionar(acao);
            }
        });
    }

    private void consultarProduto() {
        janela.consultar(cadastro::listarProdutos, produtos -> {
            ConsultaProduto.escolher(this, produtos).ifPresent(selecionado -> janela.acionar(() -> {
                if (!DIGITOS.matcher(selecionado).matches()) {
                    throw new IllegalArgumentException("O caixa aceita apenas códigos numéricos.");
                }
                codigo.setText(selecionado);
            }));
            focarCodigo();
        });
    }

    private void adicionar() {
        String busca = codigo.getText().strip();
        if (busca.isEmpty()) {
            throw new IllegalArgumentException("Informe o código do produto.");
        }
        try {
            quantidade.commitEdit();
        } catch (ParseException e) {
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
            tabela.scrollRectToVisible(tabela.getCellRect(tabela.getRowCount() - 1, 0, true));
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
        janela.consultar(cadastroBandeiras::listarBandeiras, this::mostrarPagamento);
    }

    private void mostrarPagamento(List<String> bandeiras) {
        var formas = new JComboBox<>(FormaPagamento.values());
        var bandeira = new JComboBox<>(bandeiras.toArray(String[]::new));
        bandeira.setSelectedIndex(-1);
        bandeira.setEnabled(!bandeiras.isEmpty());
        var painel = montarPagamento(formas, bandeira);
        String[] opcoes = {"Confirmar recebimento", "Voltar"};
        while (JOptionPane.showOptionDialog(this, painel, "Receber pagamento",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[0]) == 0) {
            try {
                var forma = (FormaPagamento) formas.getSelectedItem();
                var valor = forma == FormaPagamento.DINHEIRO
                        ? PdvSwing.valor(recebido.getText()) : totalAtual;
                if (valor.compareTo(totalAtual) < 0) {
                    throw new IllegalArgumentException("Pagamento insuficiente.");
                }
                var cartao = forma == FormaPagamento.CARTAO
                        ? new DadosCartao((String) bandeira.getSelectedItem()) : null;
                registrarPagamento(forma, valor, cartao);
                return;
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Pagamento", JOptionPane.WARNING_MESSAGE);
            }
        }
        focarCodigo();
    }

    private void registrarPagamento(FormaPagamento forma, BigDecimal valor, DadosCartao cartao) {
        var itens = List.copyOf(carrinho);
        janela.consultar(() -> finalizar.executar(itens, forma, valor, cartao), resultado -> {
            limpar();
            String mensagem = "Venda #" + resultado.id() + " registrada. Pagamento: " + forma + ".";
            if (forma == FormaPagamento.DINHEIRO) {
                mensagem += " Troco " + PdvSwing.moeda(resultado.venda().troco()) + ".";
            }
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
        int numero = 1;
        for (var item : carrinho) {
            modelo.addRow(new Object[]{numero++, item.produto().codigo(), item.produto().nome(), item.quantidade(),
                    PdvSwing.moeda(item.produto().preco()), PdvSwing.moeda(item.subtotal())});
        }
        totalAtual = Venda.totalizar(carrinho);
        subtotal.setText(PdvSwing.moeda(totalAtual));
        if (carrinho.isEmpty()) {
            situacao.setText("Caixa disponível");
            ultimoProduto.setText("Aguardando produto");
            ultimoProduto.setToolTipText(null);
            precoUnitario.setText("—");
            precoItem.setText("—");
        } else {
            var ultimo = carrinho.getLast();
            situacao.setText("Venda em andamento");
            ultimoProduto.setText(ultimo.produto().nome());
            ultimoProduto.setToolTipText(ultimo.produto().nome());
            precoUnitario.setText(PdvSwing.moeda(ultimo.produto().preco()));
            precoItem.setText(PdvSwing.moeda(ultimo.subtotal()));
        }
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
