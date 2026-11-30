package Biblioteca;

import dao.CartaDAO;

import model.Carta;

import Introdução.Tela;

import javax.swing.BorderFactory;

import javax.swing.Box;

import javax.swing.BoxLayout;

import javax.swing.ImageIcon;

import javax.swing.JButton;

import javax.swing.JFrame;

import javax.swing.JLabel;

import javax.swing.JPanel;

import javax.swing.JScrollPane;

import javax.swing.JSplitPane;

import javax.swing.SwingConstants;

import java.awt.BorderLayout;

import java.awt.Color;

import java.awt.Dimension;

import java.awt.EventQueue;

import java.awt.FlowLayout;

import java.awt.Font;

import java.awt.Graphics2D;

import java.awt.GridLayout;

import java.awt.Image;

import java.awt.RenderingHints;

import java.awt.image.BufferedImage;

import java.io.File;

import java.net.URL;

import java.text.Normalizer;

import java.util.ArrayList;

import java.util.Comparator;

import java.util.HashMap;

import java.util.HashSet;

import java.util.List;

import java.util.Locale;

import java.util.Map;

import java.util.Set;

public class Biblioteca extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final Color FUNDO = new Color(12, 12, 18);

    private static final Color PAINEL = new Color(24, 24, 34);

    private static final Color PAINEL_2 = new Color(31, 31, 44);

    private static final Color DOURADO = new Color(224, 180, 72);

    private static final Color TEXTO = new Color(235, 235, 240);

    private static final Color TEXTO_SECUNDARIO =

            new Color(175, 175, 190);

    private final JLabel imagemGrande;

    private final JLabel nomeCarta;

    private final JLabel tipoCarta;

    private final JLabel atributosCarta;

    private final JLabel descricaoCarta;

    private final JPanel painelFusoes;

    private final JButton botaoVirar;

    private boolean mostrandoVerso = false;

    private Carta cartaSelecionada;

    private String imagemSelecionada;

    private final List<Carta> cartasBanco = new ArrayList<>();

    private final List<String> imagensCartas = new ArrayList<>();

    private final Map<String, Carta> cartasPorImagem = new HashMap<>();

    public static void main(String[] args) {

        EventQueue.invokeLater(() -> {

            new Tela().setVisible(true);

        });

    }

    public Biblioteca() {

        setTitle("Ashcrowm - Biblioteca de Cartas");

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setSize(1280, 720);

        setLocationRelativeTo(null);

        setResizable(false);

        carregarDados();

        JPanel principal = new JPanel(new BorderLayout(12, 12));

        principal.setBackground(FUNDO);

        principal.setBorder(

                BorderFactory.createEmptyBorder(12, 12, 12, 12)

        );

        setContentPane(principal);

        // ==================== CABEÇALHO ====================

        JPanel cabecalho = new JPanel(new BorderLayout());

        cabecalho.setOpaque(false);

        cabecalho.setPreferredSize(new Dimension(0, 55));

        JLabel titulo = new JLabel("BIBLIOTECA DE CARTAS");

        titulo.setForeground(DOURADO);

        titulo.setFont(new Font("Serif", Font.BOLD, 32));

        JButton voltar = new JButton("Voltar");

        estilizarBotao(voltar);

        voltar.addActionListener(e -> dispose());

        cabecalho.add(titulo, BorderLayout.WEST);

        cabecalho.add(voltar, BorderLayout.EAST);

        principal.add(cabecalho, BorderLayout.NORTH);

        // ==================== LISTA DE CARTAS ====================

        JPanel painelLista = criarPainelLista();

        // ==================== PAINEL DE DETALHES ====================

        JPanel painelDetalhes = new JPanel(

                new BorderLayout(10, 10)

        );

        painelDetalhes.setBackground(PAINEL);

        painelDetalhes.setBorder(

                BorderFactory.createEmptyBorder(12, 12, 12, 12)

        );

        JPanel topoDetalhes = new JPanel(new BorderLayout());

        topoDetalhes.setOpaque(false);

        JLabel tituloDetalhes = new JLabel("DETALHES");

        tituloDetalhes.setForeground(DOURADO);

        tituloDetalhes.setFont(

                new Font("Serif", Font.BOLD, 24)

        );

        botaoVirar = new JButton("Mostrar verso");

        estilizarBotao(botaoVirar);

        botaoVirar.addActionListener(e -> alternarFrenteVerso());

        topoDetalhes.add(tituloDetalhes, BorderLayout.WEST);

        topoDetalhes.add(botaoVirar, BorderLayout.EAST);

        painelDetalhes.add(topoDetalhes, BorderLayout.NORTH);

        // ==================== IMAGEM E INFORMAÇÕES ====================

        JPanel centroDetalhes = new JPanel(

                new BorderLayout(18, 10)

        );

        centroDetalhes.setOpaque(false);

        JPanel areaImagem = new JPanel(new BorderLayout());

        areaImagem.setOpaque(false);

        areaImagem.setPreferredSize(new Dimension(285, 405));

        imagemGrande = new JLabel();

        imagemGrande.setHorizontalAlignment(SwingConstants.CENTER);

        imagemGrande.setVerticalAlignment(SwingConstants.CENTER);

        areaImagem.add(imagemGrande, BorderLayout.CENTER);

        JPanel informacoes = new JPanel();

        informacoes.setOpaque(false);

        informacoes.setLayout(

                new BoxLayout(informacoes, BoxLayout.Y_AXIS)

        );

        nomeCarta = criarLabel("Selecione uma carta", 28, DOURADO);

        tipoCarta = criarLabel("", 18, TEXTO_SECUNDARIO);

        atributosCarta = criarLabel("", 17, TEXTO);

        descricaoCarta = new JLabel();

        descricaoCarta.setForeground(TEXTO);

        descricaoCarta.setFont(

                new Font("SansSerif", Font.PLAIN, 16)

        );

        descricaoCarta.setVerticalAlignment(SwingConstants.TOP);

        informacoes.add(nomeCarta);

        informacoes.add(Box.createVerticalStrut(5));

        informacoes.add(tipoCarta);

        informacoes.add(Box.createVerticalStrut(18));

        informacoes.add(atributosCarta);

        informacoes.add(Box.createVerticalStrut(18));

        informacoes.add(criarLabel("DESCRIÇÃO", 17, DOURADO));

        informacoes.add(Box.createVerticalStrut(7));

        informacoes.add(descricaoCarta);

        informacoes.add(Box.createVerticalGlue());

        centroDetalhes.add(areaImagem, BorderLayout.WEST);

        centroDetalhes.add(informacoes, BorderLayout.CENTER);

        painelDetalhes.add(centroDetalhes, BorderLayout.CENTER);

        // ==================== FUSÕES ====================

        JPanel caixaFusoes = new JPanel(new BorderLayout());

        caixaFusoes.setBackground(PAINEL_2);

        caixaFusoes.setBorder(

                BorderFactory.createCompoundBorder(

                        BorderFactory.createLineBorder(

                                new Color(70, 70, 85)

                        ),

                        BorderFactory.createEmptyBorder(

                                8, 10, 8, 10

                        )

                )

        );

        caixaFusoes.setPreferredSize(new Dimension(0, 180));

        JLabel tituloFusoes = new JLabel(

                "FUSÕES COM ESTA CARTA"

        );

        tituloFusoes.setForeground(DOURADO);

        tituloFusoes.setFont(

                new Font("Serif", Font.BOLD, 18)

        );

        caixaFusoes.add(tituloFusoes, BorderLayout.NORTH);

        painelFusoes = new JPanel(

                new FlowLayout(FlowLayout.LEFT, 14, 8)

        );

        painelFusoes.setOpaque(false);

        JScrollPane scrollFusoes = new JScrollPane(painelFusoes);

        scrollFusoes.setBorder(null);

        scrollFusoes.setOpaque(false);

        scrollFusoes.getViewport().setOpaque(false);

        caixaFusoes.add(scrollFusoes, BorderLayout.CENTER);

        painelDetalhes.add(caixaFusoes, BorderLayout.SOUTH);

        // ==================== DIVISÃO DA TELA ====================

        JSplitPane divisao = new JSplitPane(

                JSplitPane.HORIZONTAL_SPLIT,

                painelLista,

                painelDetalhes

        );

        divisao.setDividerLocation(440);

        divisao.setResizeWeight(0.35);

        divisao.setBorder(null);

        divisao.setOpaque(false);

        principal.add(divisao, BorderLayout.CENTER);

        mostrarCarta(null, null);

    }

    // Monta a lista somente com cartas cadastradas no banco.

    private JPanel criarPainelLista() {

        JPanel painel = new JPanel(new BorderLayout(8, 8));

        painel.setBackground(PAINEL);

        painel.setBorder(

                BorderFactory.createEmptyBorder(10, 10, 10, 10)

        );

        JLabel titulo = new JLabel("CARTAS");

        titulo.setForeground(DOURADO);

        titulo.setFont(new Font("Serif", Font.BOLD, 22));

        painel.add(titulo, BorderLayout.NORTH);

        JPanel grade = new JPanel(

                new GridLayout(0, 3, 10, 10)

        );

        grade.setBackground(PAINEL);

        for (String caminho : imagensCartas) {

            Carta carta = cartasPorImagem.get(caminho);

            if (carta != null) {

                grade.add(criarMiniatura(carta, caminho));

            }

        }

        if (imagensCartas.isEmpty()) {

            JLabel aviso = criarLabel(

                    "Nenhuma carta encontrada no banco.",

                    14,

                    TEXTO

            );

            grade.add(aviso);

        }

        JScrollPane scroll = new JScrollPane(grade);

        scroll.setBorder(null);

        scroll.getViewport().setBackground(PAINEL);

        painel.add(scroll, BorderLayout.CENTER);

        return painel;

    }

    // Cada miniatura pertence a uma carta específica do banco.

    private JButton criarMiniatura(Carta carta, String caminho) {

        JButton botao = new JButton();

        botao.setBackground(PAINEL_2);

        botao.setBorder(

                BorderFactory.createLineBorder(

                        new Color(65, 65, 80), 1

                )

        );

        botao.setFocusPainted(false);

        botao.setPreferredSize(new Dimension(120, 135));

        ImageIcon imagem = carregarImagem(caminho);

        if (imagem != null) {

            botao.setIcon(new ImageIcon(

                    redimensionar(

                            imagem.getImage(), 108, 108

                    )

            ));

        } else {

            botao.setText("Imagem indisponível");

            botao.setForeground(TEXTO);

        }

        botao.setToolTipText(carta.getNome());

        botao.addActionListener(

                e -> selecionarCarta(carta, caminho)

        );

        return botao;

    }

    private void selecionarCarta(Carta carta, String caminho) {

        mostrandoVerso = false;

        cartaSelecionada = carta;

        imagemSelecionada = caminho;

        botaoVirar.setText("Mostrar verso");

        mostrarCarta(cartaSelecionada, imagemSelecionada);

    }

    // ==================== DETALHES DA CARTA ====================

    private void mostrarCarta(Carta carta, String caminho) {

        if (caminho == null) {

            ImageIcon verso = carregarImagem(

                    "/Introdução/FundoCarta.png"

            );

            if (verso != null) {

                imagemGrande.setIcon(new ImageIcon(

                        redimensionar(

                                verso.getImage(), 260, 370

                        )

                ));

            } else {

                imagemGrande.setIcon(null);

            }

            nomeCarta.setText("Selecione uma carta");

            tipoCarta.setText(

                    "Clique em uma carta para ver seus detalhes"

            );

            atributosCarta.setText("");

            descricaoCarta.setText(

                    "<html><div style='width:360px'>"

                    + "Aqui serão mostrados a descrição, os atributos "

                    + "e as fusões da carta escolhida."

                    + "</div></html>"

            );

            painelFusoes.removeAll();

            painelFusoes.revalidate();

            painelFusoes.repaint();

            return;

        }

        ImageIcon imagem = carregarImagem(

                mostrandoVerso

                        ? "/Introdução/FundoCarta.png"

                        : caminho

        );

        if (imagem != null) {

            imagemGrande.setIcon(new ImageIcon(

                    redimensionar(

                            imagem.getImage(), 260, 370

                    )

            ));

        } else {

            imagemGrande.setIcon(null);

        }

        if (carta != null) {

            nomeCarta.setText(carta.getNome());

            tipoCarta.setText(

                    textoSeguro(carta.getTipo())

                    + " • "

                    + textoSeguro(carta.getTipoObtencao())

            );

            atributosCarta.setText(

                    "⚔ Ataque: " + carta.getAtaque()

                    + "     ♥ Vida: " + carta.getVida()

                    + "     ◆ Custo: " + carta.getCusto()

            );

            String descricao = carta.getDescricao();

            if (descricao == null || descricao.trim().isEmpty()) {

                descricao = "Nenhuma descrição cadastrada.";

            }

            descricaoCarta.setText(

                    "<html><div style='width:390px'>"

                    + escaparHtml(descricao)

                    + "</div></html>"

            );

            carregarFusoes(carta.getNome());

        } else {

            nomeCarta.setText(nomeBonito(caminho));

            tipoCarta.setText("Carta não localizada no banco");

            atributosCarta.setText("");

            descricaoCarta.setText(

                    "<html><div style='width:390px'>"

                    + "Não foi possível encontrar os dados desta carta "

                    + "no banco de dados."

                    + "</div></html>"

            );

            painelFusoes.removeAll();

            painelFusoes.revalidate();

            painelFusoes.repaint();

        }

    }

    private void alternarFrenteVerso() {

        if (imagemSelecionada == null) {

            return;

        }

        mostrandoVerso = !mostrandoVerso;

        botaoVirar.setText(

                mostrandoVerso

                        ? "Mostrar frente"

                        : "Mostrar verso"

        );

        mostrarCarta(cartaSelecionada, imagemSelecionada);

    }

    // ==================== FUSÕES ====================

    private void carregarFusoes(String nomeCartaSelecionada) {
        painelFusoes.removeAll();

        List<Carta> fusoes = encontrarFusoes(nomeCartaSelecionada);

        if (fusoes.isEmpty()) {
            JLabel vazio = new JLabel("Nenhuma fusão encontrada.");
            vazio.setForeground(TEXTO_SECUNDARIO);
            vazio.setFont(new Font("SansSerif", Font.PLAIN, 14));
            painelFusoes.add(vazio);
        } else {
            for (Carta fusao : fusoes) {
                String caminho = resolverImagemCarta(fusao, listarArquivosNormal());
                painelFusoes.add(criarMiniaturaFusao(fusao, caminho));
            }
        }

        painelFusoes.revalidate();
        painelFusoes.repaint();
    }

    private JButton criarMiniaturaFusao(Carta carta, String caminho) {
        JButton botao = new JButton();
        botao.setPreferredSize(new Dimension(120, 130));
        botao.setBackground(PAINEL);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createLineBorder(DOURADO, 1));

        ImageIcon imagem = carregarImagem(caminho);
        if (imagem != null) {
            botao.setIcon(new ImageIcon(
                    redimensionar(imagem.getImage(), 90, 90)
            ));
        } else {
            botao.setText(carta.getNome());
            botao.setForeground(TEXTO);
        }

        botao.setToolTipText("Fusão: " + carta.getNome());
        botao.addActionListener(e -> mostrarFusao(carta, caminho));
        return botao;
    }

    private void mostrarFusao(Carta carta, String caminho) {
        mostrandoVerso = false;
        imagemSelecionada = caminho;
        cartaSelecionada = carta;
        botaoVirar.setText("Mostrar verso");

        ImageIcon imagem = carregarImagem(caminho);
        if (imagem != null) {
            imagemGrande.setIcon(new ImageIcon(
                    redimensionar(imagem.getImage(), 260, 370)
            ));
        } else {
            imagemGrande.setIcon(null);
        }

        nomeCarta.setText(carta.getNome());
        tipoCarta.setText(textoSeguro(carta.getTipo()) + " • Fusão");
        atributosCarta.setText(
                "⚔ Ataque: " + carta.getAtaque()
                + "     ♥ Vida: " + carta.getVida()
                + "     ◆ Custo: " + carta.getCusto()
        );

        String descricao = carta.getDescricao();
        if (descricao == null || descricao.trim().isEmpty()) {
            descricao = "Nenhuma descrição cadastrada.";
        }

        descricaoCarta.setText(
                "<html><div style='width:390px'>"
                + escaparHtml(descricao)
                + "</div></html>"
        );

        painelFusoes.removeAll();
        painelFusoes.revalidate();
        painelFusoes.repaint();
    }

    private List<Carta> encontrarFusoes(String nomeCarta) {
        List<Carta> resultado = new ArrayList<>();
        String base = chaveNome(nomeCarta);

        // Alguns nomes de exibição diferem do prefixo usado no nome da evolução.
        List<String> prefixos = new ArrayList<>();
        prefixos.add(base);

        if (base.equals("mago de fogo") || base.equals("mago")) {
            prefixos.add("mago");
        }
        if (base.equals("carregar livros")
                || base.equals("carregador de livros")
                || base.equals("carregador livros")) {
            prefixos.add("carregador livros");
            prefixos.add("carregar livros");
        }
        if (base.equals("arqueiro mitico") || base.equals("arqueiro mistico")) {
            prefixos.add("arqueiro");
        }

        for (Carta carta : cartasBanco) {
            if (!"fusao".equals(chaveNome(carta.getTipoObtencao()))) {
                continue;
            }

            String nomeEvolucao = chaveNome(carta.getNome());
            for (String prefixo : prefixos) {
                if (nomeEvolucao.startsWith(prefixo + " ")) {
                    resultado.add(carta);
                    break;
                }
            }
        }

        resultado.sort(Comparator.comparing(c -> chaveNome(c.getNome())));
        return resultado;
    }

    // ==================== CARREGAMENTO DO BANCO ====================

    private void carregarDados() {

        cartasBanco.clear();

        imagensCartas.clear();

        cartasPorImagem.clear();

        try {

            cartasBanco.addAll(

                    new CartaDAO().buscarTodasCartas()

            );

        } catch (Exception e) {

            System.err.println(

                    "Erro ao carregar cartas: " + e.getMessage()

            );

            e.printStackTrace();

        }

        System.out.println(

                "Cartas carregadas do banco: " + cartasBanco.size()

        );

        List<String> arquivosDisponiveis = listarArquivosNormal();

        Set<String> caminhosAdicionados = new HashSet<>();

        // Cada carta cadastrada no banco é processada uma única vez.

        for (Carta carta : cartasBanco) {

            // Evoluções aparecem somente dentro dos detalhes da carta-base.
            if ("fusao".equals(chaveNome(carta.getTipoObtencao()))) {
                continue;
            }

            String caminho = resolverImagemCarta(

                    carta,

                    arquivosDisponiveis

            );

            if (caminho == null) {

                System.err.println(

                        "Imagem não encontrada para: "

                        + carta.getNome()

                        + " - "

                        + carta.getImagemNormal()

                );

                continue;

            }

            String chaveCaminho = caminhoParaComparacao(caminho);

            // Evita que o mesmo arquivo represente duas miniaturas.

            if (caminhosAdicionados.add(chaveCaminho)) {

                imagensCartas.add(caminho);

                cartasPorImagem.put(caminho, carta);

            }

            System.out.println(

                    carta.getIdCarta() + " - "

                    + carta.getNome() + " - "

                    + caminho

            );

        }

        imagensCartas.sort(

                Comparator.comparing(caminho -> {

                    Carta carta = cartasPorImagem.get(caminho);

                    return carta == null

                            ? ""

                            : chaveNome(carta.getNome());

                })

        );

        System.out.println(

                "Cartas exibidas na biblioteca: "

                + imagensCartas.size()

        );

    }

    // Procura primeiro o caminho do banco e depois nomes alternativos.

    private String resolverImagemCarta(

            Carta carta,

            List<String> arquivosDisponiveis) {

        String caminhoBanco = carta.getImagemNormal();

        if (caminhoBanco != null && !caminhoBanco.trim().isEmpty()) {

            String caminho = caminhoBanco.replace('\\', '/').trim();

            File direta = new File(caminho);

            if (direta.isFile()) {

                return direta.getPath();

            }

            File dentroSrc = new File("src/" + caminho);

            if (dentroSrc.isFile()) {

                return dentroSrc.getPath();

            }

            URL recurso = getClass().getResource(

                    "/" + caminho.replaceFirst("^/", "")

            );

            if (recurso != null) {

                return "/" + caminho.replaceFirst("^/", "");

            }

            String nomeArquivoBanco = chaveNome(

                    new File(caminho).getName()

            );

            for (String arquivo : arquivosDisponiveis) {

                if (chaveNome(new File(arquivo).getName())

                        .equals(nomeArquivoBanco)) {

                    return arquivo;

                }

            }

        }

        // Compatibilidade com nomes diferentes entre banco e imagens.

        String nomeCarta = chaveNome(carta.getNome());

        for (String arquivo : arquivosDisponiveis) {

            String nomeImagem = chaveNome(nomeBonito(arquivo));

            if (nomeImagem.equals(nomeCarta)) {

                return arquivo;

            }

            if (nomeCarta.equals("eletricidade")

                    && nomeImagem.equals("raio")) {

                return arquivo;

            }

            if (nomeCarta.equals("mago de fogo")

                    && nomeImagem.equals("mago fogo")) {

                return arquivo;

            }

            if (nomeCarta.equals("gelo")

                    && nomeImagem.equals("coringa gelo")) {

                return arquivo;

            }

            if (nomeCarta.equals("fogo")

                    && nomeImagem.equals("coringa fogo")) {

                return arquivo;

            }

            if (nomeCarta.equals("sahur")

                    && nomeImagem.equals("sahur")) {

                return arquivo;

            }

        }

        // As imagens das cartas de fusão ficam em normal_mistura.
        String nomeArquivo = carta.getNome().replace(' ', '_');
        String[] extensoes = {".png", ".jpg", ".jpeg"};
        String[] pastasFusao = {
            "src/imagens/normal_mistura/",
            "imagens/normal_mistura/",
            "Primeiro/src/imagens/normal_mistura/"
        };

        for (String pasta : pastasFusao) {
            for (String extensao : extensoes) {
                File arquivoFusao = new File(pasta + nomeArquivo + extensao);
                if (arquivoFusao.isFile()) {
                    return arquivoFusao.getPath();
                }
            }
        }

        for (String extensao : extensoes) {
            String recurso = "/imagens/normal_mistura/" + nomeArquivo + extensao;
            if (getClass().getResource(recurso) != null) {
                return recurso;
            }
        }

        return null;
    }

    private String caminhoParaComparacao(String caminho) {

        try {

            return new File(caminho)

                    .getCanonicalPath()

                    .toLowerCase(Locale.ROOT);

        } catch (Exception e) {

            return new File(caminho)

                    .getAbsolutePath()

                    .toLowerCase(Locale.ROOT);

        }

    }

    // Lista arquivos disponíveis apenas para localizar as imagens das cartas.

    // Essa lista não determina quais cartas aparecem na biblioteca.

    private List<String> listarArquivosNormal() {

        List<String> arquivos = new ArrayList<>();

        String[] pastas = {

            "src/imagens/normal",

            "imagens/normal",

            "Primeiro/src/imagens/normal"

        };

        Set<String> caminhosAdicionados = new HashSet<>();

        for (String caminhoPasta : pastas) {

            File pasta = new File(caminhoPasta);

            if (!pasta.exists() || !pasta.isDirectory()) {

                continue;

            }

            File[] encontrados = pasta.listFiles((dir, nome) -> {

                String nomeMinusculo =

                        nome.toLowerCase(Locale.ROOT);

                return nomeMinusculo.endsWith(".png")

                        || nomeMinusculo.endsWith(".jpg")

                        || nomeMinusculo.endsWith(".jpeg");

            });

            if (encontrados == null) {

                continue;

            }

            for (File arquivo : encontrados) {

                if (!arquivo.isFile()) {

                    continue;

                }

                String chave = caminhoParaComparacao(

                        arquivo.getPath()

                );

                if (caminhosAdicionados.add(chave)) {

                    arquivos.add(arquivo.getPath());

                }

            }

        }

        // Recursos empacotados no classpath.

        if (arquivos.isEmpty()) {

            String[] nomes = {

                "Arqueiro mitico.jpeg",

                "Arqueiro_Mitico.png",

                "Carregar_Livros.png",

                "Cavaleiro.png",

                "Chocoleu.jpeg",

                "Chocoleu.png",

                "Comandante.png",

                "Coringa_Eletricidade.png",

                "Coringa_Fogo.png",

                "Coringa_Gelo.png",

                "Fogo.png",

                "Gelo.jpeg",

                "Gelo.png",

                "Iron_nest.jpeg",

                "Iron_Nest.png",

                "Lanceiro.png",

                "Lancer.png",

                "Mago_Fogo.png",

                "Mago_de_Fogo.png",

                "Neymar.jpeg",

                "Neymar.png",

                "Raio.jpeg",

                "Sahur.png",

                "Tungahur.png"

            };

            for (String nome : nomes) {

                String recurso = "/imagens/normal/" + nome;

                if (getClass().getResource(recurso) != null) {

                    arquivos.add(recurso);

                }

            }

        }

        return arquivos;

    }

    // ==================== IMAGENS ====================

    private ImageIcon carregarImagem(String caminho) {

        if (caminho == null || caminho.trim().isEmpty()) {

            return null;

        }

        try {

            if (caminho.startsWith("/")) {

                URL recurso = getClass().getResource(caminho);

                if (recurso != null) {

                    return new ImageIcon(recurso);

                }

            }

            File arquivo = new File(caminho);

            if (arquivo.isFile()) {

                return new ImageIcon(arquivo.getAbsolutePath());

            }

            URL recurso = getClass().getResource(

                    caminho.startsWith("/")

                            ? caminho

                            : "/" + caminho

            );

            if (recurso != null) {

                return new ImageIcon(recurso);

            }

        } catch (Exception e) {

            System.err.println(

                    "Erro ao carregar imagem "

                    + caminho + ": " + e.getMessage()

            );

        }

        return null;

    }

    private Image redimensionar(

            Image imagem,

            int largura,

            int altura) {

        int larguraOriginal = imagem.getWidth(null);

        int alturaOriginal = imagem.getHeight(null);

        if (larguraOriginal <= 0 || alturaOriginal <= 0) {

            return imagem.getScaledInstance(

                    largura,

                    altura,

                    Image.SCALE_SMOOTH

            );

        }

        double escala = Math.min(

                (double) largura / larguraOriginal,

                (double) altura / alturaOriginal

        );

        int novaLargura = Math.max(

                1, (int) (larguraOriginal * escala)

        );

        int novaAltura = Math.max(

                1, (int) (alturaOriginal * escala)

        );

        BufferedImage resultado = new BufferedImage(

                largura,

                altura,

                BufferedImage.TYPE_INT_ARGB

        );

        Graphics2D g = resultado.createGraphics();

        g.setRenderingHint(

                RenderingHints.KEY_INTERPOLATION,

                RenderingHints.VALUE_INTERPOLATION_BILINEAR

        );

        g.setRenderingHint(

                RenderingHints.KEY_RENDERING,

                RenderingHints.VALUE_RENDER_QUALITY

        );

        g.setRenderingHint(

                RenderingHints.KEY_ANTIALIASING,

                RenderingHints.VALUE_ANTIALIAS_ON

        );

        int x = (largura - novaLargura) / 2;

        int y = (altura - novaAltura) / 2;

        g.drawImage(

                imagem,

                x,

                y,

                novaLargura,

                novaAltura,

                null

        );

        g.dispose();

        return resultado;

    }

    // ==================== UTILITÁRIOS ====================

    private String nomeBonito(String caminho) {

        String nome = new File(caminho).getName();

        int ponto = nome.lastIndexOf('.');

        if (ponto > 0) {

            nome = nome.substring(0, ponto);

        }

        return nome.replace('_', ' ').trim();

    }

    private String chaveNome(String nome) {

        if (nome == null) {

            return "";

        }

        String normalizado = Normalizer.normalize(

                nome,

                Normalizer.Form.NFD

        );

        normalizado = normalizado

                .replaceAll("\\p{M}", "")

                .replace('_', ' ')

                .trim()

                .toLowerCase(Locale.ROOT)

                .replaceAll("\\s+", " ");

        if (normalizado.startsWith("coringa ")) {

            normalizado = normalizado.substring(

                    "coringa ".length()

            );

        }

        return normalizado;

    }

    private JLabel criarLabel(

            String texto,

            int tamanho,

            Color cor) {

        JLabel label = new JLabel(texto);

        label.setForeground(cor);

        label.setFont(

                new Font("SansSerif", Font.BOLD, tamanho)

        );

        return label;

    }

    private void estilizarBotao(JButton botao) {

        botao.setForeground(TEXTO);

        botao.setBackground(PAINEL_2);

        botao.setFont(

                new Font("SansSerif", Font.BOLD, 14)

        );

        botao.setFocusPainted(false);

        botao.setBorder(

                BorderFactory.createCompoundBorder(

                        BorderFactory.createLineBorder(DOURADO, 1),

                        BorderFactory.createEmptyBorder(

                                7, 14, 7, 14

                        )

                )

        );

    }

    private String textoSeguro(String texto) {

        return texto == null ? "" : texto;

    }

    private String escaparHtml(String texto) {

        return texto.replace("&", "&")

                .replace("<", "<")

                .replace(">", ">")

                .replace("\n", "<br>");

    }

}
