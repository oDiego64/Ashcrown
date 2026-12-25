package Fases;

import java.awt.Dimension;

import java.util.HashSet;

import java.util.HashMap;

import java.util.Map;

import java.util.Locale;

import java.text.Normalizer;

import java.util.Set;

import java.awt.EventQueue;

import java.awt.Image;

import java.net.URL;

import java.util.ArrayList;

import java.util.Collections;

import java.util.List;

import java.util.Random;

import javax.swing.JOptionPane;

import java.awt.BasicStroke;

import java.awt.Font;

import java.awt.FontMetrics;

import java.awt.RenderingHints;

import java.awt.image.BufferedImage;

import java.awt.Graphics2D;

import javax.swing.ImageIcon;

import javax.swing.JButton;

import javax.swing.JFrame;

import javax.swing.JLabel;

import javax.swing.JPanel;

import java.awt.Color;

import java.awt.event.MouseAdapter;

import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;

import dao.CartaDAO;

import model.Carta;

import util.ImagensUtils;

public class Alagoas extends JFrame {

      private static final long serialVersionUID = 1L;

      private JPanel contentPane;

      private PainelTabuleiro painelTabuleiro;

      // 4 cartas na mão (2 de cada lado): tropas e curingas

      private JLabel lblCarta1;

      private JLabel lblCarta2;

      private JLabel lblCarta3;

      private JLabel lblCarta4;

      

      private boolean jogoEncerrado = false;

      // Cartas da mão

      private Carta[] maoJogador = new Carta[4];

      

      private Carta[] maoAdversario = new Carta[4];

      private Carta feiticoAdversario = null;

      private Carta cartaSelecionada = null;

      private int slotCartaSelecionada = -1;

      // Controle de turno

      private boolean turnoDoJogador = true;

      private boolean cartaJogadaNesteTurno = false;

      // Registra todas as tropas jogadas para repor a mesma quantidade.

      private final List<Carta> cartasJogadasNoTurno = new ArrayList<>();

      // Elixir independente do adversário.

      private int manaAdversario = 4;

      // Controle de reposição dos feitiços: após usar, espera um turno completo.

      private List<Carta> poolDeFeiticos = new ArrayList<>();

      private int turnoJogadorAtual = 1;

      private int turnoAdversarioAtual = 1;

      // Cada lado pode utilizar somente um feitiço durante o próprio turno.
      private boolean feiticoUsadoNesteTurnoJogador = false;
      private boolean feiticoUsadoNesteTurnoAdversario = false;

      // Uma única transformação por rodada do jogador.
      private boolean fusaoRealizadaNestaRodada = false;

      // Evoluções carregadas do banco; nunca entram na mão inicial.
      private final Map<String, Carta> cartasDeFusao = new HashMap<>();

      private int manaJogador = 4;

      private int rodadaAtual = 1;

      private static final int MANA_MAXIMA = 12;

      // Custo extra de elixir de uma carta fundida que fica na mão.
      private static final int CUSTO_EXTRA_FUSAO_NA_MAO = 2;

      private static final int GANHO_BASE = 2;

      private static final int GANHO_MAXIMO = 5;

      private int vidaJogador = 100;

      private int vidaMaximaJogador = 100;

      private int vidaAdversario = 100;

      private int vidaMaximaAdversario = 100;

      private JLabel lblVidaJogador;

      private JLabel lblVidaAdversario;

      private List<Carta> poolDeCartasJogaveis;

      private Carta ultimaCartaJogada;

      private JLabel lblAvisoCuringa;

      private javax.swing.Timer timerAvisoCuringa;

      private JLabel lblMana;

      public static void main(String[] args) {

          EventQueue.invokeLater(new Runnable() {

              public void run() {

                  try {

                      Alagoas frame = new Alagoas();

                      frame.setVisible(true);

                  } catch (Exception e) {

                      e.printStackTrace();

                  }

              }

          });

      }

      // Dados que mudam de uma fase para outra. Todo o resto (regras,
      // cartas e balanceamento) é compartilhado por todas as fases.
      private final String nomeFase;
      private final java.util.function.Supplier<JFrame> telaDaRegiao;

      public Alagoas() {
          this("Alagoas", "/imagens/cenario/Nordeste_Cenario.jpg",
                  NordesteBase.Nordeste::new);
      }

      /** Usado pelas outras fases, que herdam desta classe. */
      protected Alagoas(
              String nomeFase,
              String cenario,
              java.util.function.Supplier<JFrame> telaDaRegiao) {

          this.nomeFase = nomeFase;
          this.telaDaRegiao = telaDaRegiao;

          setTitle("AshCrowm - " + nomeFase);

          setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

          setResizable(false);

          contentPane = new JPanel();

          contentPane.setBorder(null);

          contentPane.setLayout(null);

          contentPane.setPreferredSize(new Dimension(1280, 720));

          setContentPane(contentPane);

          lblMana = new JLabel();

          lblMana.setBounds(365, 605, 60, 60);

          contentPane.add(lblMana);

          JButton btnPassarTurno = new JButton("Passar Turno");

          btnPassarTurno.setBounds(1145, 15, 120, 35);

          btnPassarTurno.addActionListener(e -> finalizarTurno());

          contentPane.add(btnPassarTurno);

          // Botão no canto oposto ao "Passar Turno": sai da fase sem vencer nem perder.
          JButton btnVoltarFases = new JButton("Voltar às Fases");

          btnVoltarFases.setBounds(15, 15, 140, 35);

          btnVoltarFases.addActionListener(e -> voltarParaFases());

          contentPane.add(btnVoltarFases);

          lblVidaJogador = new JLabel();

          lblVidaJogador.setBounds(490, 675, 300, 30);

          contentPane.add(lblVidaJogador);

          lblVidaAdversario = new JLabel();

          lblVidaAdversario.setBounds(490, 15, 300, 30);

          contentPane.add(lblVidaAdversario);

          lblAvisoCuringa = new JLabel(

                  "<html><div style='text-align:center;'>Feitiço selecionado.</div></html>"

          );

          lblAvisoCuringa.setBounds(340, 260, 600, 60);

          lblAvisoCuringa.setOpaque(true);

          lblAvisoCuringa.setBackground(new Color(0, 0, 0, 200));

          lblAvisoCuringa.setForeground(Color.YELLOW);

          lblAvisoCuringa.setHorizontalAlignment(JLabel.CENTER);

          lblAvisoCuringa.setBorder(

                  BorderFactory.createLineBorder(Color.YELLOW, 2)

          );

          lblAvisoCuringa.setVisible(false);

          contentPane.add(lblAvisoCuringa);

          // =========================

          // FUNDO / TABULEIRO

          // =========================

          JLabel lblFundo = null;

          try {

              ImageIcon fundoIcon = new ImageIcon(

                      getClass().getResource(cenario));

              Image fundoImg = fundoIcon

                      .getImage()

                      .getScaledInstance(

                              1280,

                              720,

                              Image.SCALE_SMOOTH

                      );

              lblFundo = new JLabel(new ImageIcon(fundoImg));

              lblFundo.setBounds(

                      0,

                      0,

                      1280,

                      720

              );

              contentPane.add(lblFundo);

          } catch (Exception e) {

              System.err.println(

                      "Imagem de fundo não encontrada."

              );

          }

          painelTabuleiro = new PainelTabuleiro();
          // Evoluções e efeitos de terreno ficam ativos somente em Alagoas.
          painelTabuleiro.setMecanicasEvolucaoAlagoas(true);

          painelTabuleiro.setAoClicarCasa(

                  this::colocarCartaNoTabuleiro

          );

          // Avisos do tabuleiro (ex.: tropa sem poder atacar/mover) aparecem na tela.

          painelTabuleiro.setAoAvisar(this::mostrarAviso);

          // NOVO: recebe o clique na tropa escolhida como alvo do feitiço

          painelTabuleiro.setAoSelecionarAlvoFeitico(

                  this::aplicarFeiticoSelecionado

          );

          painelTabuleiro.setAoAtacarMuroAdversario(dano -> {

              vidaAdversario = Math.max(0, vidaAdversario - dano);

              atualizarBarrasDeVida();

              System.out.println(

                      "Muro adversário tomou "

                      + dano

                      + " de dano! Vida: "

                      + vidaAdversario

                      + "/"

                      + vidaMaximaAdversario

              );

              if (vidaAdversario <= 0) {

                  encerrarJogo(true);

              }

          });

          painelTabuleiro.setAoAtacarMuroJogador(dano -> {

              vidaJogador = Math.max(0, vidaJogador - dano);

              atualizarBarrasDeVida();

              System.out.println(

                      "Seu muro tomou "

                      + dano

                      + " de dano! Vida: "

                      + vidaJogador

                      + "/"

                      + vidaMaximaJogador

              );

              if (vidaJogador <= 0) {

                  encerrarJogo(false);

              }

          });

          painelTabuleiro.setBounds(

                  0,

                  0,

                  1280,

                  720

          );

          contentPane.add(painelTabuleiro);

          // =========================

          // MÃO DO JOGADOR

          // =========================

          lblCarta1 = new JLabel();

          lblCarta1.setBounds(10, 525, 172, 180);

          contentPane.add(lblCarta1);

          lblCarta2 = new JLabel();

          lblCarta2.setBounds(190, 525, 172, 180);

          contentPane.add(lblCarta2);

          lblCarta3 = new JLabel();

          lblCarta3.setBounds(918, 525, 172, 180);

          contentPane.add(lblCarta3);

          lblCarta4 = new JLabel();

          lblCarta4.setBounds(1098, 525, 172, 180);

          contentPane.add(lblCarta4);

          

          // =========================

          // CARREGA AS CARTAS

          // =========================

          carregarMaosIniciais();

          configurarCliquesMao();

          contentPane.setComponentZOrder(lblCarta1, 0);

          contentPane.setComponentZOrder(lblCarta2, 1);

          contentPane.setComponentZOrder(lblCarta3, 2);

          contentPane.setComponentZOrder(lblCarta4, 3);

          contentPane.setComponentZOrder(btnPassarTurno, 4);

          contentPane.setComponentZOrder(lblMana, 5);

          contentPane.setComponentZOrder(lblVidaJogador, 6);

          contentPane.setComponentZOrder(lblVidaAdversario, 7);

          contentPane.setComponentZOrder(lblAvisoCuringa, 8);

          contentPane.setComponentZOrder(painelTabuleiro, 9);

          contentPane.setComponentZOrder(btnVoltarFases, 0);

          atualizarLabelMana();

          atualizarBarrasDeVida();

          if (lblFundo != null) {

              contentPane.setComponentZOrder(

                      lblFundo,

                      contentPane.getComponentCount() - 1

              );

          }

          pack();

          setLocationRelativeTo(null);

      }

      // =========================

      // CARREGAMENTO DAS MÃOS

      // =========================

      private void carregarMaosIniciais() {

          CartaDAO cartaDAO = new CartaDAO();

          List<Carta> todasAsCartas = cartaDAO.buscarTodasCartas();

          if (todasAsCartas == null || todasAsCartas.isEmpty()) {

              System.err.println("Nenhuma carta encontrada no banco.");

              return;

          }

          List<Carta> cartasDisponiveis = new ArrayList<>();
          cartasDeFusao.clear();

          for (Carta carta : todasAsCartas) {
              if (carta == null) continue;

              if ("Fusao".equalsIgnoreCase(carta.getTipoObtencao())) {
                  cartasDeFusao.put(normalizarNome(carta.getNome()), carta);
              } else {
                  cartasDisponiveis.add(carta);
              }
          }

          if (cartasDisponiveis.isEmpty()) {
              System.err.println("Nenhuma carta inicial encontrada.");
              return;
          }

          poolDeCartasJogaveis = new ArrayList<>(cartasDisponiveis);

          List<Carta> tropas = new ArrayList<>();

          List<Carta> feiticos = new ArrayList<>();

          for (Carta carta : cartasDisponiveis) {

              if (carta == null) {

                  continue;

              }

              if (ehFeitico(carta)) {

                  feiticos.add(carta);

              } else {

                  tropas.add(carta);

              }

          }

          poolDeFeiticos = new ArrayList<>(feiticos);

          Collections.shuffle(tropas);

          Collections.shuffle(feiticos);

          JLabel[] slots = {

                  lblCarta1,

                  lblCarta2,

                  lblCarta3,

                  lblCarta4

          };

          // Quatro tropas para o jogador

          // A mão tem 4 cartas (2 de cada lado). A curinga é uma carta como as outras:

          // começa no slot mais à esquerda e as tropas ocupam os demais.

          boolean temCuringa = !feiticos.isEmpty();

          int primeiroSlotTropa = temCuringa ? 1 : 0;

          if (temCuringa) {

              Carta curinga = feiticos.get(0);

              maoJogador[0] = curinga;

              colocarImagemNoSlot(slots[0], curinga.getImagemNormal());

              System.out.println("Jogador - Curinga: " + curinga.getNome());

          }

          int quantidadeTropas = Math.min(4 - primeiroSlotTropa, tropas.size());

          for (int i = 0; i < quantidadeTropas; i++) {

              int slot = primeiroSlotTropa + i;

              Carta carta = tropas.get(i);

              maoJogador[slot] = carta;

              colocarImagemNoSlot(

                      slots[slot],

                      carta.getImagemNormal()

              );

              System.out.println(

                      "Jogador - Tropa "

                      + (i + 1)

                      + ": "

                      + carta.getNome()

              );

          }

          // =========================

          // MÃO DO ADVERSÁRIO

          // =========================

          Collections.shuffle(tropas);

          Collections.shuffle(feiticos);

          int quantidadeTropasAdversario = Math.min(4, tropas.size());

          for (int i = 0; i < quantidadeTropasAdversario; i++) {

              maoAdversario[i] = tropas.get(i);

              System.out.println(

                      "Adversário - Tropa "

                      + (i + 1)

                      + ": "

                      + maoAdversario[i].getNome()

              );

          }

          if (!feiticos.isEmpty()) {

              feiticoAdversario = feiticos.get(0);

              System.out.println(

                      "Adversário - Feitiço: "

                      + feiticoAdversario.getNome()

              );

          }

      }

      private boolean ehFeitico(Carta carta) {

          return carta != null

                  && "Curinga".equalsIgnoreCase(carta.getTipo());

      }

      // =========================

      // IMAGENS DAS CARTAS

      // =========================

      private void colocarImagemNoSlot(
              JLabel label,
              String caminhoImagem) {
          URL recurso = null;
          if (caminhoImagem != null && !caminhoImagem.isBlank()) {
              String caminhoResource =
                      caminhoImagem.startsWith("/")
                      ? caminhoImagem
                      : "/" + caminhoImagem;
              recurso = ImagensUtils.buscarRecurso(getClass(), caminhoResource);
          }
          // Se o caminho do banco falhar, procura a imagem pelo nome da carta.
          Carta carta = cartaDoSlot(label);
          // Fusão: usa a arte própria da carta misturada (normal_mistura), achada pelo nome.
          if (carta != null && "Fusao".equalsIgnoreCase(carta.getTipoObtencao())) {
              URL propria = ImagensUtils.buscarArteDaFusao(getClass(), carta.getNome(), false);
              if (propria != null) recurso = propria;
          }
          if (recurso == null && carta != null) {
              String arquivo = carta.getNome().trim()
                      .replace(" de ", " ")
                      .replace(' ', '_');
              recurso = ImagensUtils.buscarRecurso(
                      getClass(), "/imagens/normal/" + arquivo + ".png");
          }
          // Fusão sem arte própria ainda: usa provisoriamente a da tropa base.
          if (recurso == null && carta != null) {
              recurso = ImagensUtils.buscarArteDaTropaBase(
                      getClass(), carta.getNome(), false);
          }
          if (recurso == null) {
              System.err.println(
                      "Imagem não encontrada: " + caminhoImagem
                      + (carta != null ? " (carta: " + carta.getNome() + ")" : "")
              );
              // A carta continua visível, mostrando o nome no lugar da imagem.
              label.setIcon(null);
              label.setText(carta != null ? carta.getNome() : "?");
              label.setForeground(Color.WHITE);
              label.setHorizontalAlignment(JLabel.CENTER);
              return;
          }
          ImageIcon iconOriginal = new ImageIcon(recurso);
          Image imagemRedimensionada =
                  ImagensUtils.escalarComTransparencia(
                          iconOriginal.getImage(),
                          label.getWidth(),
                          label.getHeight()
                  );
          if (carta != null) {
              imagemRedimensionada =
                      desenharAtributos(imagemRedimensionada, carta);
          }

          label.setIcon(
                  new ImageIcon(imagemRedimensionada)
          );
          label.setText("");
      }

      // =========================
      // NÚMEROS DAS CARTAS
      // =========================

      // Posição de cada símbolo na arte, como fração da largura e da altura.
      private static final double[] POSICAO_MANA = {0.298, 0.320};
      private static final double[] POSICAO_VIDA = {0.305, 0.915};
      private static final double[] POSICAO_ATAQUE = {0.730, 0.915};

      /**
       * Escreve o custo na gota, a vida no escudo e o ataque na espada,
       * usando os valores que vieram do BD. Curingas só têm a gota.
       */
      private Image desenharAtributos(Image imagemCarta, Carta carta) {
          int largura = imagemCarta.getWidth(null);
          int altura = imagemCarta.getHeight(null);
          BufferedImage resultado = new BufferedImage(
                  largura, altura, BufferedImage.TYPE_INT_ARGB);

          Graphics2D g2 = resultado.createGraphics();
          g2.drawImage(imagemCarta, 0, 0, null);
          g2.setRenderingHint(
                  RenderingHints.KEY_ANTIALIASING,
                  RenderingHints.VALUE_ANTIALIAS_ON);

          desenharNumero(g2, carta.getCusto(), POSICAO_MANA, largura, altura);
          if (!ehFeitico(carta)) {
              desenharNumero(g2, carta.getVida(), POSICAO_VIDA, largura, altura);
              desenharNumero(g2, carta.getAtaque(), POSICAO_ATAQUE, largura, altura);
          }
          g2.dispose();
          return resultado;
      }

      /** Número branco com contorno preto, centralizado na posição. */
      private void desenharNumero(
              Graphics2D g2, int valor, double[] posicao,
              int largura, int altura) {
          java.awt.Font fonte = new java.awt.Font(
                  "Arial", java.awt.Font.BOLD, Math.max(10, altura / 9));
          java.awt.Shape texto = fonte.createGlyphVector(
                  g2.getFontRenderContext(), String.valueOf(valor)).getOutline();
          java.awt.geom.Rectangle2D limites = texto.getBounds2D();
          java.awt.Shape centralizado = java.awt.geom.AffineTransform
                  .getTranslateInstance(
                          largura * posicao[0] - limites.getCenterX(),
                          altura * posicao[1] - limites.getCenterY())
                  .createTransformedShape(texto);

          g2.setStroke(new java.awt.BasicStroke(
                  3.5f, java.awt.BasicStroke.CAP_ROUND,
                  java.awt.BasicStroke.JOIN_ROUND));
          g2.setColor(Color.BLACK);
          g2.draw(centralizado);
          g2.setColor(Color.WHITE);
          g2.fill(centralizado);
      }

      private Carta cartaDoSlot(JLabel label) {
          JLabel[] slots = {lblCarta1, lblCarta2, lblCarta3, lblCarta4};
          for (int i = 0; i < slots.length; i++) {
              if (slots[i] == label) return maoJogador[i];
          }
          return null;
      }

      // =========================

      // CLIQUES NA MÃO

      // =========================

      private void configurarCliquesMao() {

          JLabel[] slots = {

                  lblCarta1,

                  lblCarta2,

                  lblCarta3,

                  lblCarta4

          };

          for (int i = 0; i < slots.length; i++) {

              final int indice = i;

              slots[i].addMouseListener(new MouseAdapter() {

                  @Override

                  public void mouseClicked(MouseEvent e) {

                      selecionarCartaDaMao(indice);

                  }

              });

          }

          
      }

      // =========================

      // SELEÇÃO DE TROPAS

      // =========================

      private void selecionarCartaDaMao(int indice) {

          if (!turnoDoJogador) {
              mostrarAviso("Aguarde o seu turno.");
              return;
          }

          if (indice < 0 || indice >= maoJogador.length || maoJogador[indice] == null) {
              return;
          }

          Carta clicada = maoJogador[indice];

          // Clicar de novo na mesma carta cancela a seleção
          if (slotCartaSelecionada == indice) {
              cancelarSelecaoCarta();
              return;
          }

          // Segunda carta clicada: tropa + curinga (em qualquer ordem) = fusão
          if (slotCartaSelecionada != -1 && cartaSelecionada != null
                  && ehFeitico(clicada) != ehFeitico(cartaSelecionada)) {
              tentarFusaoNaMao(slotCartaSelecionada, indice);
              return;
          }

          painelTabuleiro.cancelarSelecaoFeitico();

          painelTabuleiro.cancelarSelecaoFeiticoDeCampo();

          removerDestaqueDasCartas();

          painelTabuleiro.setMostrarCasasValidas(false);

          slotCartaSelecionada = indice;

          cartaSelecionada = clicada;

          JLabel[] slots = {lblCarta1, lblCarta2, lblCarta3, lblCarta4};
          slots[indice].setBorder(BorderFactory.createLineBorder(Color.YELLOW, 3));

          if (ehFeitico(clicada)) {

              iniciarUsoDaCuringa(clicada);

              return;

          }

          if (clicada.getCusto() > manaJogador) {
              mostrarAviso("Elixir insuficiente para jogar " + clicada.getNome()

                      + ". (Clique em uma curinga para fundir.)");
              return;
          }

          painelTabuleiro.setMostrarCasasValidas(true);
          System.out.println("Carta selecionada: " + clicada.getNome());
      }

      // =========================
      // FUSÃO NA MÃO (tropa + curinga)
      // =========================
      private void tentarFusaoNaMao(int slotA, int slotB) {

          int slotCuringa = ehFeitico(maoJogador[slotA]) ? slotA : slotB;
          int slotTropa = (slotCuringa == slotA) ? slotB : slotA;

          Carta curinga = maoJogador[slotCuringa];
          Carta tropa = maoJogador[slotTropa];

          cancelarSelecaoCarta();

          if (fusaoRealizadaNestaRodada) {
              mostrarAviso("Você já realizou uma fusão nesta rodada.");
              return;
          }

          Carta evolucao = localizarEvolucao(tropa, curinga);

          if (evolucao == null) {
              mostrarAviso("Essa fusão ainda não está disponível nesta versão.");
              return;
          }

          // A carta fundida fica na mão com o custo da tropa que foi fundida +2
          // (assim acompanha o custo atual da carta base no BD, mesmo que a
          // linha da fusão tenha um custo diferente). Cria uma cópia para não
          // alterar a carta de fusão compartilhada.
          int custoFundido = tropa.getCusto() + CUSTO_EXTRA_FUSAO_NA_MAO;
          evolucao = new Carta(
                  evolucao.getIdCarta(),
                  evolucao.getNome(),
                  evolucao.getTipo(),
                  evolucao.getDescricao(),
                  evolucao.getImagemNormal(),
                  evolucao.getImagemHexagonal(),
                  evolucao.getTipoObtencao(),
                  evolucao.getAtaque(),
                  evolucao.getVida(),
                  custoFundido
          );

          JLabel[] slots = {lblCarta1, lblCarta2, lblCarta3, lblCarta4};

          maoJogador[slotTropa] = evolucao;
          colocarImagemNoSlot(slots[slotTropa], evolucao.getImagemNormal());

          maoJogador[slotCuringa] = null;
          slots[slotCuringa].setIcon(null);
          slots[slotCuringa].setText("");

          fusaoRealizadaNestaRodada = true;

          // Mantém a mão com 4 cartas
          comprarCartaParaJogador(curinga);

          mostrarAviso("Fusão realizada: " + evolucao.getNome() + "!");
          System.out.println("Fusão na mão: " + tropa.getNome() + " + "
                  + curinga.getNome() + " = " + evolucao.getNome()
                  + " | custo: " + tropa.getCusto() + " -> " + evolucao.getCusto());
      }

      // =========================

// CURINGA: LANÇAR COMO FEITIÇO OU FUNDIR

// =========================

// A curinga fica na mão como qualquer carta. Ao clicar nela:

//  - clicar em um alvo no tabuleiro lança o feitiço (Fogo: dano em área;

//    Gelo: impede o inimigo de mover; Raio: impede o inimigo de atacar);

//  - clicar em uma tropa da mão funde as duas (versão mais forte).

private void iniciarUsoDaCuringa(Carta curinga) {

    String nome = curinga.getNome();

    if (feiticoUsadoNesteTurnoJogador) {

        mostrarAviso("Você já lançou um feitiço neste turno. Clique em uma tropa da mão para fundir com " + nome + ".");

        return;

    }

    if (curinga.getCusto() > manaJogador) {

        mostrarAviso("Elixir insuficiente para lançar " + nome + " (custa " + curinga.getCusto()

                + "). Clique em uma tropa da mão para fundir.");

        return;

    }

    painelTabuleiro.iniciarSelecaoFeiticoDeCampo(nome, "JOGADOR");

    String alvo = nome.toLowerCase(Locale.ROOT).contains("fogo")

            ? "um hexágono para lançar o feitiço"

            : "uma tropa inimiga";

    mostrarAviso("Clique em " + alvo + " no tabuleiro, ou em uma tropa da mão para fundir com " + nome + ".");

    System.out.println("Curinga selecionada: " + nome);

}

private void aplicarFeiticoSelecionado(int indiceCasa) {

    if (!turnoDoJogador) {

        return;

    }

    Carta feitico = cartaSelecionada;

    int slotFeitico = slotCartaSelecionada;

    if (!ehFeitico(feitico) || slotFeitico < 0) {

        painelTabuleiro.cancelarSelecaoFeiticoDeCampo();

        return;

    }

    if (feiticoUsadoNesteTurnoJogador) {

        cancelarSelecaoCarta();

        mostrarAviso("Você já lançou um feitiço neste turno.");

        return;

    }

    if (feitico.getCusto() > manaJogador) {

        cancelarSelecaoCarta();

        mostrarAviso("Elixir insuficiente!");

        return;

    }

    Carta alvo = painelTabuleiro.getCartaNaCasa(indiceCasa);

    String donoAlvo = painelTabuleiro.getDonoDaCasa(indiceCasa);

    // Clicar em uma tropa aliada no tabuleiro transforma a unidade em sua evolução.

    if (alvo != null && "JOGADOR".equals(donoAlvo)) {

        if (fusaoRealizadaNestaRodada) {

            cancelarSelecaoCarta();

            mostrarAviso("Você já realizou uma fusão nesta rodada.");

            return;

        }

        Carta evolucao = localizarEvolucao(alvo, feitico);

        if (evolucao == null) {

            mostrarAviso("Não existe evolução cadastrada para "

                    + alvo.getNome() + " com " + feitico.getNome() + ".");

            return;

        }

        if (!painelTabuleiro.fundirCarta(indiceCasa, evolucao, "JOGADOR")) {

            mostrarAviso("Não foi possível realizar essa fusão.");

            return;

        }

        fusaoRealizadaNestaRodada = true;

        consumirCuringaLancada(feitico, slotFeitico,

                "Fusão realizada: " + evolucao.getNome() + "!");

        System.out.println("Fusão realizada na rodada " + rodadaAtual

                + ": " + alvo.getNome() + " -> " + evolucao.getNome());

        return;

    }

    // Fogo em área (qualquer hexágono); Gelo e Raio apenas em tropa inimiga.

    boolean aplicado = painelTabuleiro.aplicarFeiticoDeCampo(indiceCasa, "JOGADOR");

    if (!aplicado) {

        String nome = feitico.getNome().toLowerCase(Locale.ROOT);

        if (nome.contains("fogo") || nome.contains("chama")) {

            mostrarAviso("Não foi possível lançar o feitiço nessa casa.");

        } else {

            mostrarAviso("Esse feitiço só pode atingir uma tropa inimiga.");

        }

        return;

    }

    consumirCuringaLancada(feitico, slotFeitico,

            "Feitiço lançado: " + feitico.getNome() + "!");

}

// Gasta o elixir e tira a curinga da mão; a reposição acontece ao passar o turno,

// igual às tropas jogadas.

private void consumirCuringaLancada(Carta curinga, int slot, String mensagem) {

    manaJogador -= curinga.getCusto();

    maoJogador[slot] = null;

    JLabel[] slots = {lblCarta1, lblCarta2, lblCarta3, lblCarta4};

    slots[slot].setIcon(null);

    slots[slot].setText("");

    slots[slot].setBorder(null);

    cartasJogadasNoTurno.add(curinga);

    feiticoUsadoNesteTurnoJogador = true;

    cancelarSelecaoCarta();

    atualizarLabelMana();

    mostrarAviso(mensagem);

    System.out.println(mensagem + " Elixir restante: " + manaJogador);

}

      private Carta localizarEvolucao(Carta base, Carta feitico) {
          if (base == null || feitico == null) return null;

          // Elemento da curinga -> sufixos aceitos no nome da fusão
          String elemento = normalizarNome(feitico.getNome());
          List<String> sufixos = new ArrayList<>();
          if (elemento.contains("fogo") || elemento.contains("chama")) {
              sufixos.add("fogo");
          } else if (elemento.contains("gelo")) {
              sufixos.add("gelo");
          } else if (elemento.contains("eletr") || elemento.contains("raio")) {
              sufixos.add("eletricidade");
              sufixos.add("raio");
          } else {
              return null;
          }

          // Prefixos aceitos no nome da fusão, do mais específico ao mais
          // genérico (ex.: "arqueiro mitico gelo" ou só "arqueiro gelo",
          // "carregar livros fogo" ou "carregador livros fogo").
          String nomeBase = normalizarNome(base.getNome());
          String[] palavras = nomeBase.split(" ");
          List<String> prefixos = new ArrayList<>();
          prefixos.add(nomeBase);
          if (palavras.length > 2) prefixos.add(palavras[0] + " " + palavras[1]);
          if (nomeBase.startsWith("carregar livros") || nomeBase.startsWith("carregador")) {
              prefixos.add("carregar livros");
              prefixos.add("carregador livros");
              prefixos.add("carregador de livros");
          }
          if (!prefixos.contains(palavras[0])) prefixos.add(palavras[0]);

          for (String prefixo : prefixos) {
              for (String sufixo : sufixos) {
                  for (Map.Entry<String, Carta> entrada : cartasDeFusao.entrySet()) {
                      String chave = entrada.getKey();
                      if (chave.startsWith(prefixo + " ") && chave.endsWith(" " + sufixo)) {
                          return entrada.getValue();
                      }
                  }
              }
          }
          return null;
      }

      private String normalizarNome(String nome) {
          if (nome == null) return "";
          return Normalizer.normalize(nome, Normalizer.Form.NFD)
                  .replaceAll("\\p{M}", "")
                  .replace('_', ' ')
                  .toLowerCase(Locale.ROOT)
                  .replaceAll("\\s+", " ")
                  .trim();
      }

     // =========================

      // CANCELAR SELEÇÃO

      // =========================

      private void cancelarSelecaoCarta() {

          removerDestaqueDasCartas();

          painelTabuleiro.cancelarSelecaoFeitico();

          painelTabuleiro.cancelarSelecaoFeiticoDeCampo();

          cartaSelecionada = null;

          slotCartaSelecionada = -1;

          painelTabuleiro.setMostrarCasasValidas(false);

          System.out.println(

                  "Seleção cancelada."

          );

      }

      private void removerDestaqueDasCartas() {

          lblCarta1.setBorder(null);

          lblCarta2.setBorder(null);

          lblCarta3.setBorder(null);

          lblCarta4.setBorder(null);

          

      }

      // =========================

      // COLOCAR CARTA NO TABULEIRO

      // =========================

      private void colocarCartaNoTabuleiro(int indiceCasa) {

          if (cartaSelecionada == null) return;
          if (ehFeitico(cartaSelecionada)) {
              mostrarAviso("Curinga não pode ser jogada sozinha: clique em uma tropa para fundir.");
              return;
          }

          if (painelTabuleiro.casaOcupada(indiceCasa)) {

              mostrarAviso("Essa casa já está ocupada.");

              return;

          }

          Carta cartaQueSeraColocada = cartaSelecionada;

          int slotUsado = slotCartaSelecionada;

          if (cartaQueSeraColocada.getCusto() > manaJogador) {

              mostrarAviso("Elixir insuficiente!");

              cancelarSelecaoCarta();

              return;

          }

          painelTabuleiro.colocarCarta(indiceCasa, cartaQueSeraColocada, "JOGADOR");

          maoJogador[slotUsado] = null;

          JLabel[] slots = {lblCarta1, lblCarta2, lblCarta3, lblCarta4};

          slots[slotUsado].setIcon(null);

          slots[slotUsado].setText("");

          slots[slotUsado].setBorder(null);

          cartaSelecionada = null;

          slotCartaSelecionada = -1;

          painelTabuleiro.setMostrarCasasValidas(false);

          manaJogador -= cartaQueSeraColocada.getCusto();

          atualizarLabelMana();

          cartaJogadaNesteTurno = true;

          cartasJogadasNoTurno.add(cartaQueSeraColocada);

          ultimaCartaJogada = cartaQueSeraColocada;

          System.out.println("Carta colocada: " + cartaQueSeraColocada.getNome()

                  + " | Casa: " + indiceCasa + " | Elixir restante: " + manaJogador);

      }

      // =========================

      // SISTEMA DE TURNO

      // =========================

      private void finalizarTurno() {

          if (!turnoDoJogador) return;

          cancelarSelecaoCarta();

          for (Carta cartaJogada : new ArrayList<>(cartasJogadasNoTurno)) {

              comprarCartaParaJogador(cartaJogada);

          }

          cartasJogadasNoTurno.clear();

          ultimaCartaJogada = null;

          // Resolve queimadura, gelo e raio nas cartas do jogador.
          painelTabuleiro.encerrarTurnoDe("JOGADOR");
          if (vidaJogador <= 0 || vidaAdversario <= 0) return;

          turnoDoJogador = false;

          painelTabuleiro.setEntradaHabilitada(false);

          System.out.println("Turno do jogador encerrado. Vez do adversário...");

          jogarTurnoAdversario();

      }

      // =========================

      // TURNO DO ADVERSÁRIO

      // =========================

      private void jogarTurnoAdversario() {

          // Novo feitiço aleatório para o turno do adversário.
          feiticoAdversario = sortearFeitico(feiticoAdversario);
          feiticoUsadoNesteTurnoAdversario = false;

          painelTabuleiro.setTurnoAtual("ADVERSARIO");

          List<Integer> indicesComCarta = new ArrayList<>();

          for (int i = 0; i < maoAdversario.length; i++) {

              if (maoAdversario[i] != null && !ehFeitico(maoAdversario[i])

                      && maoAdversario[i].getCusto() <= manaAdversario) {

                  indicesComCarta.add(i);

              }

          }

          Random random = new Random();

          boolean conseguiuJogar = true;

          while (!indicesComCarta.isEmpty() && conseguiuJogar) {

              int posicaoLista = random.nextInt(indicesComCarta.size());

              int slotEscolhido = indicesComCarta.remove(posicaoLista);

              Carta cartaEscolhida = maoAdversario[slotEscolhido];

              if (cartaEscolhida == null || cartaEscolhida.getCusto() > manaAdversario) continue;

              boolean colocou = painelTabuleiro.colocarCartaAdversarioAleatoria(cartaEscolhida);

              if (colocou) {

                  maoAdversario[slotEscolhido] = null;

                  manaAdversario -= cartaEscolhida.getCusto();

                  System.out.println("Adversário jogou: " + cartaEscolhida.getNome()

                          + " | Elixir restante: " + manaAdversario);

                  comprarCartaParaAdversario(cartaEscolhida);

                  indicesComCarta.clear();

                  for (int i = 0; i < maoAdversario.length; i++) {

                      if (maoAdversario[i] != null && !ehFeitico(maoAdversario[i])

                              && maoAdversario[i].getCusto() <= manaAdversario) {

                          indicesComCarta.add(i);

                      }

                  }

              }

          }

          painelTabuleiro.agirCartasAdversarioAleatoriamente();

          encerrarTurnoAdversario();

      }

      private void encerrarTurnoAdversario() {

          painelTabuleiro.passarTurno();

          painelTabuleiro.setTurnoAtual("JOGADOR");

          painelTabuleiro.setEntradaHabilitada(true);

          cartaJogadaNesteTurno = false;

          turnoDoJogador = true;

          rodadaAtual++;
          fusaoRealizadaNestaRodada = false;

          turnoJogadorAtual++;
          turnoAdversarioAtual++;

          // Cada novo turno do jogador recebe um feitiço sorteado.
          feiticoUsadoNesteTurnoJogador = false;
          // (feitiço separado removido: a curinga agora fica na mão)

          int ganho = calcularGanhoDeManaNestaRodada(rodadaAtual);

          manaJogador = Math.min(manaJogador + ganho, MANA_MAXIMA);

          manaAdversario = Math.min(manaAdversario + ganho, MANA_MAXIMA);

          atualizarLabelMana();

          System.out.println("Rodada " + rodadaAtual + " | Ganhou " + ganho

                  + " de elixir | Seu elixir: " + manaJogador

                  + " | Elixir adversário: " + manaAdversario);

          System.out.println("Turno do adversário encerrado. Sua vez!");

      }

      // =========================

      // MANA

      // =========================

      private void atualizarLabelMana() {

          lblMana.setIcon(

                  criarIconeMana(manaJogador)

          );

      }

      private ImageIcon criarIconeMana(int valor) {

          int tamanho = 60;

          BufferedImage imagem = new BufferedImage(

                  tamanho,

                  tamanho,

                  BufferedImage.TYPE_INT_ARGB

          );

          Graphics2D g2 = imagem.createGraphics();

          g2.setRenderingHint(

                  RenderingHints.KEY_ANTIALIASING,

                  RenderingHints.VALUE_ANTIALIAS_ON

          );

          URL recurso = getClass().getResource(

                  "/imagens/other/Mana.png"

          );

          if (recurso != null) {

              ImageIcon iconOriginal = new ImageIcon(recurso);

              Image manaEscalada =

                      ImagensUtils.escalarComTransparencia(

                              iconOriginal.getImage(),

                              tamanho,

                              tamanho

                      );

              g2.drawImage(manaEscalada, 0, 0, null);

          } else {

              System.err.println(

                      "Imagem de mana não encontrada: /imagens/other/Mana.png"

              );

          }

          // Número por cima

          String texto = String.valueOf(valor);

          g2.setFont(

                  new Font("Arial", Font.BOLD, 22)

          );

          FontMetrics fm = g2.getFontMetrics();

          int deslocamentoParaBaixo = 8;

          int textoX = (tamanho - fm.stringWidth(texto)) / 2;

          int textoY = (tamanho - fm.getHeight()) / 2

                  + fm.getAscent()

                  + deslocamentoParaBaixo;

          g2.setColor(Color.BLACK);

          g2.drawString(texto, textoX + 1, textoY + 1);

          g2.setColor(Color.WHITE);

          g2.drawString(texto, textoX, textoY);

          g2.dispose();

          return new ImageIcon(imagem);

      }

      private int calcularGanhoDeManaNestaRodada(int rodada) {

          int ganho = GANHO_BASE + ((rodada - 1) / 4);

          return Math.min(

                  ganho,

                  GANHO_MAXIMO

          );

      }

      // =========================

      // BARRAS DE VIDA

      // =========================

      private void atualizarBarrasDeVida() {

          lblVidaJogador.setIcon(

                  criarBarraDeVida(

                          vidaJogador,

                          vidaMaximaJogador,

                          300,

                          30

                  )

          );

          lblVidaAdversario.setIcon(

                  criarBarraDeVida(

                          vidaAdversario,

                          vidaMaximaAdversario,

                          300,

                          30

                  )

          );

      }

      private ImageIcon criarBarraDeVida(

              int atual,

              int maximo,

              int largura,

              int altura) {

          BufferedImage imagem = new BufferedImage(

                  largura,

                  altura,

                  BufferedImage.TYPE_INT_ARGB

          );

          Graphics2D g2 = imagem.createGraphics();

          g2.setRenderingHint(

                  RenderingHints.KEY_ANTIALIASING,

                  RenderingHints.VALUE_ANTIALIAS_ON

          );

          // Fundo

          g2.setColor(new Color(60, 0, 0));

          g2.fillRoundRect(

                  0,

                  0,

                  largura,

                  altura,

                  10,

                  10

          );

          // Preenchimento proporcional

          double proporcao = maximo > 0

                  ? (double) atual / maximo

                  : 0;

          proporcao = Math.max(

                  0,

                  Math.min(1, proporcao)

          );

          int larguraPreenchida = (int) (largura * proporcao);

          g2.setColor(new Color(40, 180, 40));

          g2.fillRoundRect(

                  0,

                  0,

                  larguraPreenchida,

                  altura,

                  10,

                  10

          );

          // Borda

          g2.setColor(Color.BLACK);

          g2.setStroke(new BasicStroke(2));

          g2.drawRoundRect(

                  1,

                  1,

                  largura - 2,

                  altura - 2,

                  10,

                  10

          );

          // Texto

          String texto = atual + "/" + maximo;

          g2.setFont(

                  new Font("Arial", Font.BOLD, 16)

          );

          FontMetrics fm = g2.getFontMetrics();

          int textoX = (largura - fm.stringWidth(texto)) / 2;

          int textoY = (altura - fm.getHeight()) / 2

                  + fm.getAscent();

          g2.setColor(Color.BLACK);

          g2.drawString(texto, textoX + 1, textoY + 1);

          g2.setColor(Color.WHITE);

          g2.drawString(texto, textoX, textoY);

          g2.dispose();

          return new ImageIcon(imagem);

      }

      // =========================

      // REPOSIÇÃO DOS FEITIÇOS

      // =========================

      private Carta sortearFeitico(Carta feiticoAtual) {

          if (poolDeFeiticos == null || poolDeFeiticos.isEmpty()) return null;

          List<Carta> candidatas = new ArrayList<>();

          for (Carta carta : poolDeFeiticos) {

              if (carta == null) continue;

              if (feiticoAtual != null
                      && carta.getIdCarta() == feiticoAtual.getIdCarta()) {
                  continue;
              }

              candidatas.add(carta);

          }

          if (candidatas.isEmpty()) return null;

          return candidatas.get(new Random().nextInt(candidatas.size()));

      }

      // =========================

      // COMPRAR CARTA DO JOGADOR

      // =========================

      private void comprarCartaParaJogador(Carta cartaJogadaAgora) {

          if (poolDeCartasJogaveis == null

                  || poolDeCartasJogaveis.isEmpty()) {

              return;

          }

          int slotVazio = -1;

          for (int i = 0; i < maoJogador.length; i++) {

              if (maoJogador[i] == null) {

                  slotVazio = i;

                  break;

              }

          }

          if (slotVazio == -1) {

              return;

          }

          Set<Integer> idsProibidos = new HashSet<>();

          for (Carta carta : maoJogador) {

              if (carta != null) {

                  idsProibidos.add(carta.getIdCarta());

              }

          }

          if (cartaJogadaAgora != null) {

              idsProibidos.add(

                      cartaJogadaAgora.getIdCarta()

              );

          }

          for (Carta jogada : cartasJogadasNoTurno) {

              if (jogada != null) idsProibidos.add(jogada.getIdCarta());

          }

          List<Carta> candidatas = new ArrayList<>();

          for (Carta carta : poolDeCartasJogaveis) {

              if (!idsProibidos.contains(carta.getIdCarta())) {

                  candidatas.add(carta);

              }

          }

          if (candidatas.isEmpty()) {

              System.out.println(

                      "Nenhuma carta nova disponível pra comprar agora."

              );

              return;

          }

          Carta cartaComprada = candidatas.get(

                  new Random().nextInt(candidatas.size())

          );

          maoJogador[slotVazio] = cartaComprada;

          JLabel[] slots = {

                  lblCarta1,

                  lblCarta2,

                  lblCarta3,

                  lblCarta4

          };

          colocarImagemNoSlot(

                  slots[slotVazio],

                  cartaComprada.getImagemNormal()

          );

          System.out.println(

                  "Você comprou: "

                  + cartaComprada.getNome()

          );

      }

      // =========================

      // AVISOS NA TELA

      // =========================

      private void mostrarAviso(String mensagem) {

          lblAvisoCuringa.setText(

                  "<html><div style='text-align:center;'>"

                  + mensagem

                  + "</div></html>"

          );

          lblAvisoCuringa.setVisible(true);

          if (timerAvisoCuringa != null) {

              timerAvisoCuringa.stop();

          }

          timerAvisoCuringa = new javax.swing.Timer(

                  3000,

                  e -> lblAvisoCuringa.setVisible(false)

          );

          timerAvisoCuringa.setRepeats(false);

          timerAvisoCuringa.start();

      }

      // =========================

      // COMPRAR CARTA DO ADVERSÁRIO

      // =========================

      private void comprarCartaParaAdversario(Carta cartaJogadaAgora) {

          if (poolDeCartasJogaveis == null

                  || poolDeCartasJogaveis.isEmpty()) {

              return;

          }

          int slotVazio = -1;

          for (int i = 0; i < maoAdversario.length; i++) {

              if (maoAdversario[i] == null) {

                  slotVazio = i;

                  break;

              }

          }

          if (slotVazio == -1) {

              return;

          }

          Set<Integer> idsProibidos = new HashSet<>();

          for (Carta carta : maoAdversario) {

              if (carta != null) {

                  idsProibidos.add(carta.getIdCarta());

              }

          }

          if (cartaJogadaAgora != null) {

              idsProibidos.add(

                      cartaJogadaAgora.getIdCarta()

              );

          }

          List<Carta> candidatas = new ArrayList<>();

          for (Carta carta : poolDeCartasJogaveis) {

              if (!ehFeitico(carta)

                      && !idsProibidos.contains(carta.getIdCarta())) {

                  candidatas.add(carta);

              }

          }

          if (candidatas.isEmpty()) {

              return;

          }

          Carta cartaComprada = candidatas.get(

                  new Random().nextInt(candidatas.size())

          );

          maoAdversario[slotVazio] = cartaComprada;

          System.out.println(

                  "Adversário comprou: "

                  + cartaComprada.getNome()

          );

      }

      // =========================

      // VOLTAR PARA A SELEÇÃO DE FASES

      // =========================

      // Sai da fase sem contar vitória nem derrota (não marca a fase como concluída).

      private void voltarParaFases() {

          if (jogoEncerrado) {

              return;

          }

          int opcao = JOptionPane.showConfirmDialog(

                  this,

                  "Voltar para a seleção de fases? O progresso desta partida será perdido.",

                  "Voltar às Fases",

                  JOptionPane.YES_NO_OPTION

          );

          if (opcao != JOptionPane.YES_OPTION) {

              return;

          }

          jogoEncerrado = true;

          painelTabuleiro.setEntradaHabilitada(false);

          if (timerAvisoCuringa != null) {

              timerAvisoCuringa.stop();

          }

          JFrame telaFases = telaDaRegiao.get();

          telaFases.setVisible(true);

          dispose();

      }

      // =========================

      // ENCERRAR JOGO

      // =========================

      private void encerrarJogo(boolean jogadorVenceu) {

          if (jogoEncerrado) {

              return;

          }

          jogoEncerrado = true;

          if (jogadorVenceu) {
              util.FasesConcluidas.marcar(nomeFase);
          }

          painelTabuleiro.setEntradaHabilitada(false);

          String mensagem = jogadorVenceu

                  ? "Parabéns, você venceu!"

                  : "Você perdeu!";

          JOptionPane.showMessageDialog(

                  this,

                  mensagem,

                  jogadorVenceu ? "Vitória" : "Derrota",

                  JOptionPane.INFORMATION_MESSAGE

          );

          JFrame telaFases = telaDaRegiao.get();

          telaFases.setVisible(true);

          dispose();

      }

}
