package util;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

public class ImagensUtils {

    /**
     * Escala uma imagem preservando o canal alpha (transparência).
     *
     * Diferente de Image.getScaledInstance(), que em várias
     * implementações de JVM perde a transparência de PNGs e
     * pinta o fundo de preto, este método desenha a imagem
     * original dentro de um BufferedImage do tipo TYPE_INT_ARGB,
     * garantindo que o alpha seja respeitado.
     */
    public static Image escalarComTransparencia(
            Image imagemOriginal,
            int largura,
            int altura) {

        if (imagemOriginal == null
                || largura <= 0
                || altura <= 0) {

            return imagemOriginal;
        }

        BufferedImage imagemEscalada = new BufferedImage(
                largura,
                altura,
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2 = imagemEscalada.createGraphics();

        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        g2.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY
        );

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.drawImage(
                imagemOriginal,
                0,
                0,
                largura,
                altura,
                null
        );

        g2.dispose();

        return imagemEscalada;
    }

    /**
     * Procura o recurso no caminho informado; se nao existir, tenta
     * as outras extensoes de imagem (png/jpg/jpeg) com o mesmo nome.
     */
    public static java.net.URL buscarRecurso(Class<?> ref, String caminho) {
        java.net.URL r = ref.getResource(caminho);
        if (r != null) return r;
        int ponto = caminho.lastIndexOf('.');
        if (ponto < 0) return null;
        String base = caminho.substring(0, ponto);
        for (String ext : new String[] {".png", ".jpg", ".jpeg", ".PNG", ".JPG", ".JPEG"}) {
            r = ref.getResource(base + ext);
            if (r != null) return r;
        }
        return null;
    }
}
