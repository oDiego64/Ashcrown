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

    private static final java.util.Map<String, java.util.Optional<java.net.URL>> CACHE_FUSAO =
            new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * Arte PROPRIA de uma carta de fusao, procurada pelo NOME da carta
     * (nao pelo caminho do banco). Ex.: "Chocoleu Gelo" ->
     * /imagens/hexagonal/Chocoleu_Gelo_Hex.png  (hexagonal) ou
     * /imagens/normal_mistura/Chocoleu_Gelo.png (carta na mao).
     * Aceita variacoes de nome ("Arqueiro Gelo", "Carregador Livros Fogo",
     * "Raio" no lugar de "Eletricidade"). Devolve null se nao existir
     * arte propria (ai o jogo usa a arte da tropa base).
     */
    public static java.net.URL buscarArteDaFusao(
            Class<?> ref, String nomeCarta, boolean hexagonal) {
        if (nomeCarta == null || nomeCarta.isBlank()) return null;
        String chave = (hexagonal ? "H|" : "N|") + nomeCarta;
        java.util.Optional<java.net.URL> guardado = CACHE_FUSAO.get(chave);
        if (guardado != null) return guardado.orElse(null);

        java.util.LinkedHashSet<String> nomes = new java.util.LinkedHashSet<>();
        String base = nomeCarta.trim().replace(' ', '_');
        nomes.add(base);
        java.util.List<String> variacoes = new java.util.ArrayList<>();
        for (String n : nomes) {
            if (n.endsWith("_Raio")) {
                variacoes.add(n.substring(0, n.length() - 5) + "_Eletricidade");
            }
        }
        nomes.addAll(variacoes);
        variacoes.clear();
        for (String n : nomes) {
            String baixo = n.toLowerCase(java.util.Locale.ROOT);
            if (baixo.startsWith("arqueiro_") && !baixo.startsWith("arqueiro_mitico")
                    && !baixo.startsWith("arqueiro_m\u00edtico")) {
                variacoes.add("Arqueiro_M\u00edtico" + n.substring("Arqueiro".length()));
            }
            if (baixo.startsWith("carregador_de_livros")) {
                variacoes.add("Carregar_Livros" + n.substring("Carregador_de_Livros".length()));
            } else if (baixo.startsWith("carregador_livros")) {
                variacoes.add("Carregar_Livros" + n.substring("Carregador_Livros".length()));
            }
        }
        nomes.addAll(variacoes);

        java.net.URL achada = null;
        for (String n : nomes) {
            String caminho = hexagonal
                    ? "/imagens/hexagonal/" + n + "_Hex.png"
                    : "/imagens/normal_mistura/" + n + ".png";
            achada = buscarRecurso(ref, caminho);
            if (achada != null) break;
        }
        CACHE_FUSAO.put(chave, java.util.Optional.ofNullable(achada));
        return achada;
    }

    /**
     * Arte provisoria de uma carta de fusao que ainda nao tem imagem:
     * usa a arte da tropa base (ex.: "Lanceiro_Gelo" usa "Lanceiro").
     * Assim que a imagem propria da fusao for adicionada na pasta, ela
     * passa a ser usada no lugar, sem mudar nada no codigo.
     * Devolve null se o nome nao for de uma fusao ou a base nao existir.
     */
    public static java.net.URL buscarArteDaTropaBase(
            Class<?> ref, String nomeCarta, boolean hexagonal) {
        if (nomeCarta == null) return null;
        String nome = nomeCarta.trim().replace(' ', '_');
        int ultimo = nome.lastIndexOf('_');
        if (ultimo <= 0) return null;
        String elemento = nome.substring(ultimo + 1).toLowerCase(java.util.Locale.ROOT);
        if (!elemento.equals("fogo") && !elemento.equals("gelo")
                && !elemento.equals("raio") && !elemento.equals("eletricidade")) {
            return null;
        }
        String base = nome.substring(0, ultimo);
        String caminho = hexagonal
                ? "/imagens/hexagonal/" + base + "_Hex.png"
                : "/imagens/normal/" + base + ".png";
        return buscarRecurso(ref, caminho);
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
