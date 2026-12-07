package br.com.pdv.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.prefs.Preferences;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JFileChooser;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

final class LogoMercado extends JPanel {
    private static final String PREFERENCIA = "arquivoLogoMercado";
    private static final int LARGURA_LOGO = 184;
    private static final int ALTURA_LOGO = 150;

    private final Preferences preferencias = Preferences.userNodeForPackage(LogoMercado.class);
    private final PdvSwing janela;
    private final JLabel imagem = new JLabel("Logo do mercado", SwingConstants.CENTER);
    private final JLabel atalho = new JLabel("F10 · Escolher logo", SwingConstants.CENTER);
    private BufferedImage original;

    LogoMercado(PdvSwing janela) {
        super(new BorderLayout(0, 8));
        this.janela = janela;
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(211, 222, 231)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        imagem.setPreferredSize(new Dimension(LARGURA_LOGO, ALTURA_LOGO));
        imagem.setMinimumSize(new Dimension(LARGURA_LOGO, 0));
        imagem.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent evento) {
                ajustarImagem();
            }
        });
        imagem.getAccessibleContext().setAccessibleName("Logo do mercado");
        atalho.setForeground(new Color(69, 88, 101));
        add(imagem, BorderLayout.CENTER);
        add(atalho, BorderLayout.SOUTH);

        String caminho = preferencias.get(PREFERENCIA, "");
        if (!caminho.isBlank()) {
            try {
                mostrarLogo(carregar(new File(caminho)));
            } catch (IllegalArgumentException e) {
                imagem.setToolTipText("Imagem anterior indisponível. Pressione F10 para escolher novamente.");
            }
        }
    }

    void escolher() {
        var seletor = new JFileChooser();
        seletor.setDialogTitle("Escolher logo do mercado");
        seletor.setAcceptAllFileFilterUsed(false);
        seletor.setFileFilter(new FileNameExtensionFilter("Imagens PNG e JPG", "png", "jpg", "jpeg"));
        if (seletor.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File arquivo = seletor.getSelectedFile();
            janela.consultar(() -> carregar(arquivo), logo -> {
                preferencias.put(PREFERENCIA, arquivo.getAbsolutePath());
                mostrarLogo(logo);
                janela.informar("Logo do mercado atualizada.");
            });
        }
    }

    private void mostrarLogo(BufferedImage logo) {
        original = logo;
        imagem.setIcon(null);
        imagem.setText(null);
        imagem.setToolTipText(null);
        atalho.setText("F10 · Alterar logo");
        ajustarImagem();
    }

    private void ajustarImagem() {
        if (original == null || imagem.getWidth() <= 0 || imagem.getHeight() <= 0) {
            return;
        }
        double escala = Math.min((double) imagem.getWidth() / original.getWidth(),
                (double) imagem.getHeight() / original.getHeight());
        int largura = Math.max(1, (int) Math.round(original.getWidth() * escala));
        int altura = Math.max(1, (int) Math.round(original.getHeight() * escala));
        var atual = imagem.getIcon();
        if (atual == null || atual.getIconWidth() != largura || atual.getIconHeight() != altura) {
            var redimensionada = original.getScaledInstance(largura, altura, Image.SCALE_SMOOTH);
            imagem.setIcon(new ImageIcon(redimensionada, "Logo do mercado"));
        }
    }

    private BufferedImage carregar(File arquivo) {
        try {
            var imagem = ImageIO.read(arquivo);
            if (imagem == null) {
                throw new IllegalArgumentException("Escolha uma imagem PNG ou JPG válida.");
            }
            return imagem;
        } catch (IOException e) {
            throw new IllegalArgumentException("Não foi possível abrir a imagem da logo.", e);
        }
    }
}
