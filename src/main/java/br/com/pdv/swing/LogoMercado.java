package br.com.pdv.swing;

import java.awt.Dimension;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.util.prefs.Preferences;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

final class LogoMercado {
    private static final String PREFERENCIA = "arquivoLogoMercado";
    private static final int LARGURA_LOGO = 132;
    private static final int ALTURA_LOGO = 42;

    private final Preferences preferencias = Preferences.userNodeForPackage(LogoMercado.class);
    private final PdvSwing janela;
    private final JButton botao;

    LogoMercado(PdvSwing janela) {
        this.janela = janela;
        botao = janela.botao("Escolher logo", this::escolher);
        botao.setPreferredSize(new Dimension(166, 72));
        botao.setVerticalTextPosition(SwingConstants.BOTTOM);
        botao.setHorizontalTextPosition(SwingConstants.CENTER);
        botao.setToolTipText("Selecionar a imagem da logo do mercado");

        String caminho = preferencias.get(PREFERENCIA, "");
        if (!caminho.isBlank()) {
            try {
                mostrarLogo(carregar(new File(caminho)));
            } catch (IllegalArgumentException e) {
                botao.setToolTipText("Imagem anterior indisponível. Escolha a logo novamente.");
            }
        }
    }

    JButton componente() {
        return botao;
    }

    private void escolher() {
        var seletor = new JFileChooser();
        seletor.setDialogTitle("Escolher logo do mercado");
        seletor.setAcceptAllFileFilterUsed(false);
        seletor.setFileFilter(new FileNameExtensionFilter("Imagens PNG e JPG", "png", "jpg", "jpeg"));
        if (seletor.showOpenDialog(botao) == JFileChooser.APPROVE_OPTION) {
            File arquivo = seletor.getSelectedFile();
            janela.consultar(() -> carregar(arquivo), logo -> {
                preferencias.put(PREFERENCIA, arquivo.getAbsolutePath());
                mostrarLogo(logo);
                janela.informar("Logo do mercado atualizada.");
            });
        }
    }

    private void mostrarLogo(ImageIcon logo) {
        botao.setIcon(logo);
        botao.setText("Alterar logo");
        botao.setToolTipText("Alterar a logo do mercado");
    }

    private ImageIcon carregar(File arquivo) {
        try {
            var imagem = ImageIO.read(arquivo);
            if (imagem == null) {
                throw new IllegalArgumentException("Escolha uma imagem PNG ou JPG válida.");
            }
            double escala = Math.min(1.0, Math.min((double) LARGURA_LOGO / imagem.getWidth(),
                    (double) ALTURA_LOGO / imagem.getHeight()));
            int largura = Math.max(1, (int) Math.round(imagem.getWidth() * escala));
            int altura = Math.max(1, (int) Math.round(imagem.getHeight() * escala));
            return new ImageIcon(imagem.getScaledInstance(largura, altura, Image.SCALE_SMOOTH), "Logo do mercado");
        } catch (IOException e) {
            throw new IllegalArgumentException("Não foi possível abrir a imagem da logo.", e);
        }
    }
}
