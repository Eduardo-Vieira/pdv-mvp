package br.com.pdv.swing;

import br.com.pdv.aplicacao.FinalizarVenda;
import br.com.pdv.infraestrutura.CadastroBandeirasJdbc;
import br.com.pdv.infraestrutura.CadastroProdutosJdbc;
import br.com.pdv.infraestrutura.ConexaoMySql;
import br.com.pdv.infraestrutura.DiagnosticoMySql;
import br.com.pdv.infraestrutura.HistoricoVendasJdbc;
import br.com.pdv.infraestrutura.PdvJdbc;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.CardLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public final class PdvSwing {
    private final JFrame janela = new JFrame("PDV");
    private final JLabel status = new JLabel("Pronto");
    private boolean ocupado;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ignored) {
                // Usa a aparência padrão do Swing quando a do sistema não está disponível.
            }
            new PdvSwing().abrir();
        });
    }

    private void abrir() {
        var fonte = ConexaoMySql.porAmbiente();
        var vendas = new PdvJdbc(fonte);
        var layout = new CardLayout();
        var telas = new JPanel(layout);
        var cadastro = new CadastroProdutosJdbc(fonte);
        var bandeiras = new CadastroBandeirasJdbc(fonte);
        var caixa = new CaixaPainel(this, vendas, cadastro, bandeiras, new FinalizarVenda(vendas));
        var cabecalho = new JPanel(new BorderLayout(18, 0));
        cabecalho.setBackground(Color.WHITE);
        cabecalho.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(215, 224, 229)),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)));
        var titulo = new JLabel();
        titulo.setForeground(new Color(22, 44, 59));
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 19f));
        Consumer<String> navegar = tela -> {
            titulo.setText(tela);
            cabecalho.setVisible(!"Menu".equals(tela));
            layout.show(telas, tela);
        };
        cabecalho.add(botao("Voltar ao menu", () -> navegar.accept("Menu")), BorderLayout.WEST);
        cabecalho.add(titulo, BorderLayout.CENTER);
        cabecalho.setVisible(false);
        var menu = new MenuPainel(
                botao("Abrir caixa", () -> {
                    navegar.accept("Caixa");
                    caixa.focarCodigo();
                }),
                botao("Cadastro de produtos", () -> navegar.accept("Produtos")),
                botao("Histórico de vendas", () -> navegar.accept("Vendas")),
                botao("Cadastro de bandeiras", () -> navegar.accept("Bandeiras")));
        telas.add(menu, "Menu");
        telas.add(caixa, "Caixa");
        telas.add(new ProdutosPainel(this, cadastro), "Produtos");
        telas.add(new VendasPainel(this, new HistoricoVendasJdbc(fonte)), "Vendas");
        telas.add(new BandeirasPainel(this, bandeiras), "Bandeiras");
        janela.add(cabecalho, BorderLayout.NORTH);
        janela.add(telas, BorderLayout.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(6, 12, 8, 12));
        var rodape = new JPanel(new BorderLayout(8, 0));
        rodape.add(status, BorderLayout.CENTER);
        var diagnostico = new DiagnosticoMySql(fonte);
        rodape.add(botao("Testar conexão", () -> testarConexao(diagnostico)), BorderLayout.EAST);
        janela.add(rodape, BorderLayout.SOUTH);
        janela.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        janela.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evento) {
                if (!ocupado) {
                    janela.dispose();
                }
            }
        });
        janela.setMinimumSize(new Dimension(820, 570));
        janela.setSize(1120, 710);
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }

    private void testarConexao(DiagnosticoMySql diagnostico) {
        consultar(diagnostico::verificar, resultado -> {
            informar(resultado.pronto() ? "MySQL conectado" : "Confira o resultado do teste de conexão");
            int tipo = resultado.pronto() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE;
            JOptionPane.showMessageDialog(janela, resultado.mensagem(), "Conexão com o MySQL", tipo);
        });
    }

    JButton botao(String rotulo, Runnable acao) {
        var botao = new JButton(rotulo);
        botao.addActionListener(evento -> acionar(acao));
        return botao;
    }

    void acionar(Runnable acao) {
        if (ocupado) {
            return;
        }
        try {
            acao.run();
        } catch (IllegalArgumentException e) {
            erro(e.getMessage());
        }
    }

    <T> void consultar(Supplier<T> operacao, Consumer<T> sucesso) {
        ocupado = true;
        status.setText("Aguarde…");
        janela.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() {
                return operacao.get();
            }

            @Override
            protected void done() {
                ocupado = false;
                janela.setCursor(Cursor.getDefaultCursor());
                status.setText("Pronto");
                try {
                    sucesso.accept(get());
                } catch (ExecutionException e) {
                    erro(e.getCause().getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    erro("Operação interrompida.");
                }
            }
        }.execute();
    }

    void informar(String mensagem) {
        status.setText(mensagem);
    }

    private void erro(String mensagem) {
        status.setText("Confira a operação e tente novamente quando apropriado.");
        JOptionPane.showMessageDialog(janela, mensagem, "PDV", JOptionPane.ERROR_MESSAGE);
    }

    static String moeda(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(valor);
    }

    static BigDecimal valor(String texto) {
        String numero = texto.strip();
        if (!numero.matches("[0-9]{1,28}([,.][0-9]{1,2})?")) {
            throw new IllegalArgumentException("Informe um valor em reais, como 19,90.");
        }
        return new BigDecimal(numero.replace(',', '.'));
    }

    static void ampliarTextoDosItens(JTable tabela) {
        tabela.setFont(tabela.getFont().deriveFont(17f));
        tabela.setRowHeight(Math.max(36, tabela.getFontMetrics(tabela.getFont()).getHeight() + 12));
        var cabecalho = tabela.getTableHeader();
        cabecalho.setFont(cabecalho.getFont().deriveFont(Font.BOLD, 14f));
    }

    static DefaultTableModel tabela(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }
}
