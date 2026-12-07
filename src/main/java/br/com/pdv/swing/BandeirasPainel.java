package br.com.pdv.swing;

import br.com.pdv.aplicacao.CadastroBandeiras;
import br.com.pdv.dominio.DadosCartao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.HierarchyEvent;
import javax.swing.*;

final class BandeirasPainel extends JPanel {
    private final PdvSwing janela;
    private final CadastroBandeiras cadastro;
    private final DefaultListModel<String> modelo = new DefaultListModel<>();
    private final JList<String> lista = new JList<>(modelo);

    BandeirasPainel(PdvSwing janela, CadastroBandeiras cadastro) {
        super(new BorderLayout(12, 12));
        this.janela = janela;
        this.cadastro = cadastro;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        var acoes = new JPanel(new FlowLayout(FlowLayout.LEADING));
        acoes.add(new JLabel("Bandeiras cadastradas"));
        acoes.add(janela.botao("Nova bandeira", () -> editar(null)));
        acoes.add(janela.botao("Renomear bandeira", this::renomear));
        acoes.add(janela.botao("Atualizar lista", this::carregar));
        add(acoes, BorderLayout.NORTH);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.getAccessibleContext().setAccessibleName("Bandeiras cadastradas");
        add(new JScrollPane(lista), BorderLayout.CENTER);
        addHierarchyListener(evento -> {
            if ((evento.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                janela.acionar(this::carregar);
            }
        });
    }

    private void carregar() {
        janela.consultar(cadastro::listarBandeiras, bandeiras -> {
            modelo.clear();
            modelo.addAll(bandeiras);
        });
    }

    private void renomear() {
        String selecionada = lista.getSelectedValue();
        if (selecionada == null) {
            throw new IllegalArgumentException("Selecione uma bandeira na lista.");
        }
        editar(selecionada);
    }

    private void editar(String nomeAtual) {
        String nome = (String) JOptionPane.showInputDialog(this, "Nome da bandeira", "Cadastro de bandeiras",
                JOptionPane.PLAIN_MESSAGE, null, null, nomeAtual == null ? "" : nomeAtual);
        if (nome == null) {
            return;
        }
        var bandeira = new DadosCartao(nome);
        if (bandeira.bandeira().equals(nomeAtual)) {
            return;
        }
        janela.consultar(() -> {
            if (nomeAtual == null) {
                cadastro.cadastrar(bandeira);
            } else {
                cadastro.renomear(nomeAtual, bandeira);
            }
            return bandeira;
        }, salvo -> carregar());
    }
}
