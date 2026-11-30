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
        caminho = caminho.replace('\\', '/');
        java.net.URL r = ref.getResource(caminho);
        if (r != null) return r;
        int ponto = caminho.lastIndexOf('.');
        if (ponto < 0) return null;
        String base = caminho.substring(0, ponto);
        for (String ext : new String[] {".png", ".jpg", ".jpeg", ".PNG", ".JPG", ".JPEG"}) {
            r = ref.getResource(base + ext);
            if (r != null) return r;
        }
        return buscarNomeParecido(ref, caminho);
    }

    /**
     * Ultima tentativa: procura na mesma pasta um arquivo cujo nome
     * so difira em acentos, maiusculas/minusculas, hifens,
     * sublinhados, espacos ou extensao.
     * Ex.: "Arqueiro_Mitico_Gelo_Hex.png" encontra
     * "Arqueiro_Mítico_Gelo_Hex.jpeg".
     */
    private static java.net.URL buscarNomeParecido(Class<?> ref, String caminho) {
        int barra = caminho.lastIndexOf('/');
        if (barra < 0) return null;
        String pasta = caminho.substring(0, barra + 1);
        String procurado = simplificarNome(caminho.substring(barra + 1));

        try {
            java.io.File raiz = new java.io.File(
                    ref.getProtectionDomain().getCodeSource().getLocation().toURI());
            String relativa = pasta.startsWith("/") ? pasta.substring(1) : pasta;

            if (raiz.isDirectory()) {
                // Rodando pelo Eclipse (classes na pasta bin)
                String[] nomes = new java.io.File(raiz, relativa).list();
                if (nomes == null) return null;
                for (String nome : nomes) {
                    if (simplificarNome(nome).equals(procurado)) {
                        return ref.getResource("/" + relativa + nome);
                    }
                }
            } else {
                // Rodando por um arquivo .jar
                try (java.util.jar.JarFile jar = new java.util.jar.JarFile(raiz)) {
                    for (java.util.jar.JarEntry item : java.util.Collections.list(jar.entries())) {
                        String nome = item.getName();
                        if (nome.startsWith(relativa)
                                && simplificarNome(nome.substring(relativa.length()))
                                        .equals(procurado)) {
                            return ref.getResource("/" + nome);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao procurar imagem " + caminho + ": " + e.getMessage());
        }
        return null;
    }

    /** Nome do arquivo sem extensao, acentos e separadores. */
    private static String simplificarNome(String arquivo) {
        if (arquivo.indexOf('/') >= 0
                || !arquivo.toLowerCase(java.util.Locale.ROOT).matches(".*\\.(png|jpe?g)")) {
            return "";
        }
        String base = arquivo.substring(0, arquivo.lastIndexOf('.'));
        return java.text.Normalizer.normalize(base, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[_\\- ]", "")
                .toLowerCase(java.util.Locale.ROOT);
    }
}
