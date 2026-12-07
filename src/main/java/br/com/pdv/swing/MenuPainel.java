package br.com.pdv.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

final class MenuPainel extends JPanel {
    MenuPainel(JButton caixa, JButton produtos, JButton vendas, JButton bandeiras) {
        super(new BorderLayout(0, 26));
        setBackground(new Color(238, 243, 247));
        setBorder(BorderFactory.createEmptyBorder(42, 30, 36, 30));

        var titulo = new JLabel("Menu principal");
        titulo.setForeground(new Color(22, 44, 59));
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 32f));
        add(titulo, BorderLayout.NORTH);

        var modulos = new JPanel(new GridLayout(2, 2, 16, 16));
        modulos.setOpaque(false);
        modulos.add(modulo("Caixa", "Registre uma venda.", caixa));
        modulos.add(modulo("Produtos", "Gerencie preços e estoque.", produtos));
        modulos.add(modulo("Vendas", "Consulte vendas e seus itens.", vendas));
        modulos.add(modulo("Bandeiras", "Cadastre as bandeiras aceitas.", bandeiras));
        var area = new JPanel(new BorderLayout());
        area.setOpaque(false);
        area.add(modulos, BorderLayout.NORTH);
        add(area, BorderLayout.CENTER);
    }

    private JPanel modulo(String nome, String descricao, JButton botao) {
        var painel = new JPanel(new BorderLayout(0, 18));
        painel.setBackground(Color.WHITE);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(211, 222, 231)),
                BorderFactory.createEmptyBorder(20, 18, 15, 18)));

        var texto = new JPanel(new GridLayout(2, 1, 0, 8));
        texto.setOpaque(false);
        var titulo = new JLabel(nome);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 21f));
        titulo.setForeground(new Color(22, 44, 59));
        texto.add(titulo);
        var detalhe = new JLabel(descricao);
        detalhe.setForeground(new Color(69, 88, 101));
        texto.add(detalhe);
        painel.add(texto, BorderLayout.CENTER);
        var acao = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        acao.setOpaque(false);
        acao.add(botao);
        painel.add(acao, BorderLayout.SOUTH);
        return painel;
    }
}
