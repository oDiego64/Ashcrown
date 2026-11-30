package Fases;

import java.awt.Color;

import java.awt.Rectangle;

import java.awt.BasicStroke;

import java.awt.Font;

import java.awt.FontMetrics;

import java.awt.Graphics;

import java.awt.Graphics2D;

import java.awt.Polygon;

import java.awt.RenderingHints;

import java.util.ArrayList;

import java.util.List;

import java.util.Random;

import java.awt.event.MouseAdapter;

import java.awt.event.MouseEvent;

import java.awt.Image;

import java.net.URL;

import javax.swing.ImageIcon;

import javax.swing.JPanel;

import model.Carta;

import util.ImagensUtils;

public class PainelTabuleiro extends JPanel {

  private static final long serialVersionUID = 1L;

  private final List<Polygon> casasJogador = new ArrayList<>();

  private boolean mostrarCasasValidas = false;

  private java.util.function.IntConsumer aoClicarCasa;

  private static final int ESPACO_X = 70;

  private static final int RAIO_X = 34;

  private static final int RAIO_Y = 38;

  private static final int TOTAL_LINHAS = 9;

  private static final int COLUNAS = 6;

  private static final int PRIMEIRA_LINHA_JOGADOR = 6;

  private static final int ULTIMA_LINHA_ADVERSARIO = 3;

  private final Carta[] cartasNasCasas =

          new Carta[TOTAL_LINHAS * COLUNAS];

  private final String[] donoCasa =

          new String[TOTAL_LINHAS * COLUNAS];

  private final int[] vidaAtualNaCasa =

          new int[TOTAL_LINHAS * COLUNAS];

  private final boolean[] cartasMovidas =

          new boolean[TOTAL_LINHAS * COLUNAS];

  // Quantidade de ataques realizados por cada tropa no turno atual.
  private final int[] ataquesRealizadosNaCasa =
          new int[TOTAL_LINHAS * COLUNAS];

  // Efeitos das cartas

  private final String[] efeitoNaCasa =

          new String[TOTAL_LINHAS * COLUNAS];

  private final int[] turnosQueimadura =

          new int[TOTAL_LINHAS * COLUNAS];

  // Dano causado por rodada enquanto a carta estiver queimada.

  private final int[] danoQueimadura =

          new int[TOTAL_LINHAS * COLUNAS];

  private final int[] turnosEletricidade = new int[TOTAL_LINHAS * COLUNAS];
  private final int[] danoEletricidade = new int[TOTAL_LINHAS * COLUNAS];
  private final int[] turnosFogoTerreno = new int[TOTAL_LINHAS * COLUNAS];
  private final int[] danoFogoTerreno = new int[TOTAL_LINHAS * COLUNAS];
  private final String[] donoFogoTerreno = new String[TOTAL_LINHAS * COLUNAS];

  // Regras novas ativadas somente na fase Alagoas.
  private boolean mecanicasEvolucaoAlagoas = false;

  private final int[] turnosCongelamento =
          new int[TOTAL_LINHAS * COLUNAS];
  // Efeitos dos feitiços (curingas): Raio impede de atacar e Gelo impede de mover.
  // Valor 1 = vale durante a próxima rodada do alvo.
  private final int[] turnosSemAtaque = new int[TOTAL_LINHAS * COLUNAS];
  private final int[] turnosSemMovimento = new int[TOTAL_LINHAS * COLUNAS];
  // Avisos para o jogador (a tela do jogo mostra na interface).
  private java.util.function.Consumer<String> aoAvisar;

  private final int[] bonusAtaque =

          new int[TOTAL_LINHAS * COLUNAS];

  // Impede o Iron Nest de agir no turno seguinte ao movimento.

  private final int[] esperaIronNest = new int[TOTAL_LINHAS * COLUNAS];

  private int casaComMouseEmCima = -1;

  private int casaSelecionadaMovimento = -1;

  private final List<Integer> casasValidasMovimento =

          new ArrayList<>();

  private final List<Integer> casasValidasAtaque =

          new ArrayList<>();

  private static final Rectangle MURO_ADVERSARIO =

          new Rectangle(285, 0, 705, 70);

  private static final Rectangle MURO_JOGADOR =

          new Rectangle(285, 650, 705, 70);

  private java.util.function.IntConsumer aoAtacarMuroAdversario;

  private java.util.function.IntConsumer aoAtacarMuroJogador;

  private String turnoAtual = "JOGADOR";

  private boolean entradaJogadorHabilitada = true;

  // Seleção de alvo de feitiço

  private boolean modoAplicarFeitico = false;

  private String feiticoSelecionado;

  private java.util.function.IntConsumer aoSelecionarAlvoFeitico;

  // Seleção dos feitiços de campo (Fogo, Gelo e Eletricidade).

  private boolean modoFeiticoDeCampo = false;

  private String donoFeiticoDeCampo;

  public PainelTabuleiro() {

      setOpaque(false);

      criarCasasJogador();

      MouseAdapter mouseAdapter = new MouseAdapter() {

          @Override

          public void mouseClicked(MouseEvent e) {

              if (!entradaJogadorHabilitada

                      || !"JOGADOR".equals(turnoAtual)) {

                  return;

              }

              if (casaSelecionadaMovimento != -1) {

                  int linhaOrigem =

                          casaSelecionadaMovimento / COLUNAS;

                  if (linhaOrigem == 0
                          && turnosSemAtaque[casaSelecionadaMovimento] == 0
                          && MURO_ADVERSARIO.contains(
                                  e.getX(), e.getY())) {

                      atacarMuroAdversario(

                              casaSelecionadaMovimento

                      );

                      cancelarMovimento();

                      return;

                  }

              }

              int indiceCasa = encontrarCasa(

                      e.getX(),

                      e.getY()

              );

              if (indiceCasa == -1) {

                  return;

              }

              // Feitiços de campo: podem selecionar casas vazias (Fogo)

              // ou tropas inimigas (Gelo e Eletricidade).

              if (modoFeiticoDeCampo) {

                  if (aoSelecionarAlvoFeitico != null) {
                      aoSelecionarAlvoFeitico.accept(indiceCasa);
                  } else {
                      aplicarFeiticoDeCampo(indiceCasa, donoFeiticoDeCampo);
                  }

                  return;

              }

              // Aplicação de coringas nas tropas aliadas.

              if (modoAplicarFeitico) {

                  if (aoSelecionarAlvoFeitico != null) {

                      aoSelecionarAlvoFeitico.accept(indiceCasa);

                  }

                  return;

              }

              // Colocação de carta

              if (mostrarCasasValidas) {

                  if (aoClicarCasa != null) {

                      aoClicarCasa.accept(indiceCasa);

                  }

                  return;

              }

              // Movimento ou ataque

              if (casaSelecionadaMovimento != -1) {

                  if (casasValidasMovimento.contains(indiceCasa)) {

                      moverCarta(

                              casaSelecionadaMovimento,

                              indiceCasa

                      );

                  } else if (

                          casasValidasAtaque.contains(indiceCasa)) {

                      atacarCarta(

                              casaSelecionadaMovimento,

                              indiceCasa

                      );

                  }

                  cancelarMovimento();

                  return;

              }

              selecionarCartaParaMover(indiceCasa);

          }

          @Override

          public void mouseMoved(MouseEvent e) {

              int indice = encontrarCasa(

                      e.getX(),

                      e.getY()

              );

              if (indice != casaComMouseEmCima) {

                  casaComMouseEmCima = indice;

                  repaint();

              }

          }

          @Override

          public void mouseExited(MouseEvent e) {

              if (casaComMouseEmCima != -1) {

                  casaComMouseEmCima = -1;

                  repaint();

              }

          }

      };

      addMouseListener(mouseAdapter);

      addMouseMotionListener(mouseAdapter);

  }

  private void criarCasasJogador() {

      casasJogador.clear();

      int[] posicoesY = {

              129, 189, 248, 308, 368,

              427, 486, 546, 605

      };

      int[] posicoesX = {

              443, 477, 443, 477, 513,

              477, 443, 477, 443

      };

      for (int linha = 0; linha < TOTAL_LINHAS; linha++) {

          criarLinha(posicoesX[linha], posicoesY[linha]);

      }

  }

  private void criarLinha(int primeiroX, int y) {

      for (int coluna = 0; coluna < COLUNAS; coluna++) {

          int centroX = primeiroX + coluna * ESPACO_X;

          Polygon hexagono = criarHexagono(centroX, y);

          casasJogador.add(hexagono);

      }

  }

  private int encontrarCasa(int x, int y) {

      for (int i = 0; i < casasJogador.size(); i++) {

          if (casasJogador.get(i).contains(x, y)) {

              return i;

          }

      }

      return -1;

  }

  private Polygon criarHexagono(int x, int y) {

      int[] pontosX = {

              x,

              x + RAIO_X,

              x + RAIO_X,

              x,

              x - RAIO_X,

              x - RAIO_X

      };

      int[] pontosY = {

              y - RAIO_Y,

              y - RAIO_Y / 2,

              y + RAIO_Y / 2,

              y + RAIO_Y,

              y + RAIO_Y / 2,

              y - RAIO_Y / 2

      };

      return new Polygon(pontosX, pontosY, 6);

  }

  public void setMostrarCasasValidas(boolean mostrar) {

      this.mostrarCasasValidas = mostrar;

      repaint();

  }

  public boolean casaOcupada(int indiceCasa) {

      if (!indiceValido(indiceCasa)) {

          return false;

      }

      return cartasNasCasas[indiceCasa] != null;

  }

  public void setAoClicarCasa(

          java.util.function.IntConsumer acao) {

      this.aoClicarCasa = acao;

  }

  public void setAoAtacarMuroAdversario(

          java.util.function.IntConsumer callback) {

      this.aoAtacarMuroAdversario = callback;

  }

  public void setAoAtacarMuroJogador(

          java.util.function.IntConsumer callback) {

      this.aoAtacarMuroJogador = callback;

  }

  public void setMecanicasEvolucaoAlagoas(boolean habilitar) {
      mecanicasEvolucaoAlagoas = habilitar;
  }
  public void setAoAvisar(java.util.function.Consumer<String> callback) {
      this.aoAvisar = callback;
  }
  private void avisar(String mensagem) {
      if (aoAvisar != null) {
          aoAvisar.accept(mensagem);
      }
  }

  // =========================

  // FEITIÇOS

  // =========================

  public void setAoSelecionarAlvoFeitico(

          java.util.function.IntConsumer callback) {

      this.aoSelecionarAlvoFeitico = callback;

  }

  public void iniciarSelecaoFeitico(String nomeFeitico) {

      if (nomeFeitico == null) {

          return;

      }

      modoAplicarFeitico = true;

      feiticoSelecionado = nomeFeitico;

      cancelarMovimento();

      setMostrarCasasValidas(false);

      repaint();

  }

  public void cancelarSelecaoFeitico() {

      modoAplicarFeitico = false;

      feiticoSelecionado = null;

      repaint();

  }

  public boolean aplicarFeiticoNaCasa(

          int indiceCasa,

          String dono) {

      if (!indiceValido(indiceCasa)) {

          return false;

      }

      if (cartasNasCasas[indiceCasa] == null) {

          return false;

      }

      if (!dono.equals(donoCasa[indiceCasa])) {

          return false;

      }

      if (feiticoSelecionado == null) {

          return false;

      }

      String nome = feiticoSelecionado.toLowerCase();

      if (nome.contains("fogo")) {

          efeitoNaCasa[indiceCasa] = "FOGO";

      } else if (nome.contains("gelo")) {

          efeitoNaCasa[indiceCasa] = "GELO";

      } else if (

              nome.contains("eletricidade")

              || nome.contains("raio")

              || nome.contains("elétr")) {

          efeitoNaCasa[indiceCasa] = "ELETRICIDADE";

      } else {

          return false;

      }

      cancelarSelecaoFeitico();

      System.out.println(

              "Feitiço aplicado em "

              + cartasNasCasas[indiceCasa].getNome()

      );

      repaint();

      return true;

  }

  /**

   * Inicia a seleção de um feitiço de campo. O dono deve ser "JOGADOR"

   * ou "ADVERSARIO". Diferente dos coringas, estes feitiços atingem

   * tropas inimigas e não são aplicados diretamente em aliados.

   */

  public void iniciarSelecaoFeiticoDeCampo(String nomeFeitico, String dono) {

      if (nomeFeitico == null || dono == null) {

          return;

      }

      modoFeiticoDeCampo = true;

      feiticoSelecionado = nomeFeitico;

      donoFeiticoDeCampo = dono;

      cancelarMovimento();

      setMostrarCasasValidas(false);

      repaint();

  }

  public void cancelarSelecaoFeiticoDeCampo() {

      modoFeiticoDeCampo = false;

      donoFeiticoDeCampo = null;

      feiticoSelecionado = null;

      repaint();

  }

  /**

   * Resolve o feitiço escolhido no tabuleiro. Retorna true quando o alvo

   * é válido e o feitiço é consumido pelo fluxo externo do jogo.

   */

  public boolean aplicarFeiticoDeCampo(int indiceCasa, String dono) {

      if (!modoFeiticoDeCampo || !indiceValido(indiceCasa)

              || dono == null || !dono.equals(donoFeiticoDeCampo)

              || feiticoSelecionado == null) {

          return false;

      }

      String nome = feiticoSelecionado.toLowerCase();

      if (nome.contains("fogo")) {

          // Fogo: dano no hexágono escolhido + hexágonos adjacentes.

          List<Integer> area = new ArrayList<>();

          area.add(indiceCasa);

          area.addAll(vizinhos(indiceCasa));

          for (int casa : area) {

              if (cartasNasCasas[casa] == null

                      || dono.equals(donoCasa[casa])) {

                  continue;

              }

              causarDano(casa, 2);

          }

      } else if (nome.contains("gelo")) {

          // Gelo: alvo único, obrigatoriamente inimigo.

          if (cartasNasCasas[indiceCasa] == null

                  || dono.equals(donoCasa[indiceCasa])) {

              return false;

          }

          // Gelo: sem dano, apenas impede a tropa de se mover na próxima rodada.
          turnosSemMovimento[indiceCasa] = 1;
          System.out.println(cartasNasCasas[indiceCasa].getNome()
                  + " não poderá se mover na próxima rodada!");

      } else if (nome.contains("eletricidade") || nome.contains("raio")

              || nome.contains("elétr")) {

          // Raio (Eletricidade): alvo único, obrigatoriamente inimigo.

          if (cartasNasCasas[indiceCasa] == null

                  || dono.equals(donoCasa[indiceCasa])) {

              return false;

          }

          // Raio: sem dano, apenas impede a tropa de atacar na próxima rodada.
          turnosSemAtaque[indiceCasa] = 1;
          System.out.println(cartasNasCasas[indiceCasa].getNome()
                  + " não poderá atacar na próxima rodada!");

      } else {

          return false;

      }

      modoFeiticoDeCampo = false;

      donoFeiticoDeCampo = null;

      feiticoSelecionado = null;

      repaint();

      return true;

  }

  // =========================

  // COLOCAÇÃO DE CARTAS

  // =========================

  public void colocarCarta(

          int indiceCasa,

          Carta carta,

          String dono) {

      if (!indiceValido(indiceCasa)

              || carta == null

              || dono == null) {

          return;

      }

      if ("JOGADOR".equals(dono)

              && !isLinhaDeColocacaoJogador(indiceCasa)) {

          System.out.println(

                  "Só é possível jogar cartas nas 3 linhas do jogador."

          );

          return;

      }

      if (cartasNasCasas[indiceCasa] != null) {

          return;

      }

      cartasNasCasas[indiceCasa] = carta;

      donoCasa[indiceCasa] = dono;

      vidaAtualNaCasa[indiceCasa] = ehIronNest(carta) ? Math.max(9, carta.getVida())

              : ehChocoleu(carta) ? Math.max(8, carta.getVida()) : carta.getVida();

      cartasMovidas[indiceCasa] = true;
      aplicarDanoAoEntrarNoTerreno(indiceCasa);

      repaint();

  }

  private boolean isLinhaDeColocacaoJogador(int indiceCasa) {

      int linha = indiceCasa / COLUNAS;

      return linha >= PRIMEIRA_LINHA_JOGADOR;

  }

  private boolean isLinhaDeColocacaoAdversario(int indiceCasa) {

      int linha = indiceCasa / COLUNAS;

      return linha < ULTIMA_LINHA_ADVERSARIO;

  }

  // =========================

  // CONSULTAS DO TABULEIRO

  // =========================

  private boolean indiceValido(int indice) {

      return indice >= 0

              && indice < cartasNasCasas.length;

  }

  public Carta getCartaNaCasa(int indice) {

      if (!indiceValido(indice)) {

          return null;

      }

      return cartasNasCasas[indice];

  }

  public String getDonoDaCasa(int indice) {

      if (!indiceValido(indice)) {

          return null;

      }

      return donoCasa[indice];

  }

  /**
   * Transforma uma tropa aliada em uma carta de evolução.
   * Só é habilitado nas regras específicas da fase Alagoas.
   * O dano já recebido é preservado; se a evolução tiver mais vida máxima,
   * a diferença positiva também é refletida na vida atual.
   */
  public boolean fundirCarta(int indiceCasa, Carta evolucao, String dono) {
      if (!mecanicasEvolucaoAlagoas || !indiceValido(indiceCasa)
              || evolucao == null || dono == null
              || cartasNasCasas[indiceCasa] == null
              || !dono.equals(donoCasa[indiceCasa])
              || "Curinga".equalsIgnoreCase(evolucao.getTipo())
              || !"Fusao".equalsIgnoreCase(evolucao.getTipoObtencao())) {
          return false;
      }

      Carta cartaAtual = cartasNasCasas[indiceCasa];
      if ("Curinga".equalsIgnoreCase(cartaAtual.getTipo())
              || "Fusao".equalsIgnoreCase(cartaAtual.getTipoObtencao())) {
          return false;
      }

      int vidaMaximaAnterior = Math.max(1, cartaAtual.getVida());
      int danoRecebido = Math.max(0, vidaMaximaAnterior - vidaAtualNaCasa[indiceCasa]);
      cartasNasCasas[indiceCasa] = evolucao;
      vidaAtualNaCasa[indiceCasa] = Math.max(1,
              Math.min(evolucao.getVida(), evolucao.getVida() - danoRecebido));

      // A unidade mantém sua posição, dono, efeitos ativos e estado de ação.
      cancelarSelecaoFeiticoDeCampo();
      repaint();
      System.out.println("Fusão: " + cartaAtual.getNome() + " -> "
              + evolucao.getNome() + " | Vida: " + vidaAtualNaCasa[indiceCasa]
              + "/" + evolucao.getVida());
      return true;
  }

  public int getVidaAtualNaCasa(int indice) {

      if (!indiceValido(indice)) {

          return 0;

      }

      return vidaAtualNaCasa[indice];

  }

  public int getAtaqueAtualNaCasa(int indice) {

      if (!indiceValido(indice)

              || cartasNasCasas[indice] == null) {

          return 0;

      }

      int ataque = cartasNasCasas[indice].getAtaque()

              + bonusAtaque[indice];

      if (ehChocoleu(cartasNasCasas[indice]) || ehIronNest(cartasNasCasas[indice])) {

          ataque += 2;

      }

      if (ehArqueiroMitico(cartasNasCasas[indice])

              && obterEfeitoParaAtaque(indice) != null) {

          ataque += 2;

      }

      // Comandante: concede +1 de ataque aos aliados adjacentes.

      for (int vizinho : vizinhos(indice)) {

          if (cartasNasCasas[vizinho] != null

                  && ehComandante(cartasNasCasas[vizinho])

                  && donoCasa[indice] != null

                  && donoCasa[indice].equals(donoCasa[vizinho])) {

              ataque += 1;

          }

      }

      return ataque;

  }

  // =========================

  // HABILIDADE DO CARREGADOR DE LIVROS

  // =========================

  private boolean ehMago(Carta carta) {

      if (carta == null || carta.getNome() == null) {

          return false;

      }

      String nome = carta.getNome().toLowerCase();

      return nome.contains("mago") || nome.contains("tungahur");

  }

  private boolean ehTungahur(Carta carta) {

      return carta != null

              && carta.getNome() != null

              && carta.getNome().toLowerCase().contains("tungahur");

  }

  /**

   * Ativa a habilidade do Tungahur.

   * A queimadura é aplicada quando ele acerta um inimigo.

   */

  public void aplicarHabilidadeMagoFogo(int indiceCasa) {

        if (!indiceValido(indiceCasa)

                || cartasNasCasas[indiceCasa] == null) {

            return;

        }

        Carta mago = cartasNasCasas[indiceCasa];

        if (mago.getNome() == null

                || !mago.getNome().toLowerCase().contains("tungahur")

                && !mago.getNome().toLowerCase().contains("mago")) {

            return;

        }

        System.out.println(

            "Tungahur está preparado para utilizar magia de fogo!"

        );

        repaint();

    }

  public void aplicarHabilidadeTungahur(int indiceCasa) {

      if (!indiceValido(indiceCasa)

              || !ehTungahur(cartasNasCasas[indiceCasa])) {

          return;

      }

      System.out.println(

              "Tungahur preparado: seus ataques aplicam queimadura!"

      );

      repaint();

  }

  private boolean ehCarregadorLivros(Carta carta) {

      if (carta == null || carta.getNome() == null) {

          return false;

      }

      String nome = carta.getNome().toLowerCase();

      return nome.contains("carregador de livros")

              || nome.contains("carregar livros");

  }

  public int contarMagosNoTabuleiro() {

      int quantidade = 0;

      for (Carta carta : cartasNasCasas) {

          if (ehMago(carta)) {

              quantidade++;

          }

      }

      return quantidade;

  }

  private boolean existeCarregadorLivrosNoTabuleiro() {

      for (Carta carta : cartasNasCasas) {

          if (ehCarregadorLivros(carta)) {

              return true;

          }

      }

      return false;

  }

  public String getEfeitoNaCasa(int indice) {

      if (!indiceValido(indice)) {

          return null;

      }

      return efeitoNaCasa[indice];

  }

  public List<Integer> getCasasVizinhas(int indice) {

      if (!indiceValido(indice)) {

          return new ArrayList<>();

      }

      return vizinhos(indice);

  }

  // =========================

  // VIZINHOS

  // =========================

  private List<Integer> vizinhos(int indice) {

      List<Integer> resultado = new ArrayList<>();

      Polygon casaAtual = casasJogador.get(indice);

      Rectangle limitesAtual = casaAtual.getBounds();

      double centroXAtual = limitesAtual.getCenterX();

      double centroYAtual = limitesAtual.getCenterY();

      double distanciaMaximaVizinho = ESPACO_X * 1.05;

      for (int i = 0; i < casasJogador.size(); i++) {

          if (i == indice) {

              continue;

          }

          Rectangle limites = casasJogador.get(i).getBounds();

          double dx = limites.getCenterX() - centroXAtual;

          double dy = limites.getCenterY() - centroYAtual;

          double distancia = Math.sqrt(dx * dx + dy * dy);

          if (distancia <= distanciaMaximaVizinho) {

              resultado.add(i);

          }

      }

      return resultado;

  }

  // =========================

  // HABILIDADE DO LANCEIRO

  // =========================

  private boolean ehLanceiro(Carta carta) {

      return carta != null

              && carta.getNome() != null

              && (carta.getNome().toLowerCase().contains("lanceiro")

                      || carta.getNome().toLowerCase().contains("lancer"));

  }

  private boolean ehComandante(Carta carta) {

      return carta != null

              && carta.getNome() != null

              && carta.getNome().toLowerCase().contains("comandante");

  }

  private boolean ehArqueiroMitico(Carta carta) {

      if (carta == null || carta.getNome() == null) {

          return false;

      }

      // Normaliza acentos: "Mítico" e "Mitico" passam a ser reconhecidos.

      String nomeNormalizado = java.text.Normalizer.normalize(

              carta.getNome().toLowerCase().replace("_", " "),

              java.text.Normalizer.Form.NFD

      ).replaceAll("\\p{M}", "");

      return nomeNormalizado.contains("arqueiro")

              && nomeNormalizado.contains("mitic");

  }

  private boolean ehChocoleu(Carta carta) {

      return carta != null && carta.getNome() != null

              && carta.getNome().toLowerCase().contains("chocoleu");

  }

  private boolean ehNeymar(Carta carta) {

      return carta != null && carta.getNome() != null

              && carta.getNome().toLowerCase().contains("neymar");

  }

  private boolean ehIronNest(Carta carta) {

      return carta != null && carta.getNome() != null

              && carta.getNome().toLowerCase().replace("_", " ")

                      .contains("iron nest");

  }

  /**

   * Ativa a habilidade do Comandante.

   * O bônus é calculado dinamicamente em getAtaqueAtualNaCasa(),

   * evitando que o ataque dos aliados aumente indefinidamente.

   */

  public void aplicarHabilidadeComandante(int indiceCasa) {

      if (!indiceValido(indiceCasa)

              || !ehComandante(cartasNasCasas[indiceCasa])) {

          return;

      }

      int aliadosAfetados = 0;

      for (int vizinho : vizinhos(indiceCasa)) {

          if (cartasNasCasas[vizinho] != null

                  && donoCasa[indiceCasa] != null

                  && donoCasa[indiceCasa].equals(donoCasa[vizinho])) {

              aliadosAfetados++;

          }

      }

      System.out.println(

              "Comandante ativado: " + aliadosAfetados

              + " aliados adjacentes recebem +1 de ataque."

      );

      repaint();

  }

  /**

   * Retorna o efeito próprio da tropa ou, se ela não tiver um,

   * o efeito mais fraco transmitido por um Comandante aliado adjacente.

   */

  private String obterEfeitoParaAtaque(int indiceCasa) {

      if (!indiceValido(indiceCasa)

              || cartasNasCasas[indiceCasa] == null) {

          return null;

      }

      if (efeitoNaCasa[indiceCasa] != null) {

          return efeitoNaCasa[indiceCasa];

      }

      for (int vizinho : vizinhos(indiceCasa)) {

          if (cartasNasCasas[vizinho] != null

                  && ehComandante(cartasNasCasas[vizinho])

                  && donoCasa[indiceCasa] != null

                  && donoCasa[indiceCasa].equals(donoCasa[vizinho])

                  && efeitoNaCasa[vizinho] != null) {

              return efeitoNaCasa[vizinho];

          }

      }

      return null;

  }

  private boolean efeitoFoiTransmitido(int indiceCasa) {

      if (!indiceValido(indiceCasa)

              || efeitoNaCasa[indiceCasa] != null) {

          return false;

      }

      return obterEfeitoParaAtaque(indiceCasa) != null;

  }

  private int distanciaEntreCasas(int origem, int destino) {

      if (!indiceValido(origem) || !indiceValido(destino)) {

          return Integer.MAX_VALUE;

      }

      if (origem == destino) {

          return 0;

      }

      int[] distancias = new int[cartasNasCasas.length];

      java.util.Arrays.fill(distancias, -1);

      List<Integer> fila = new ArrayList<>();

      fila.add(origem);

      distancias[origem] = 0;

      for (int posicao = 0; posicao < fila.size(); posicao++) {

          int atual = fila.get(posicao);

          for (int vizinho : vizinhos(atual)) {

              if (distancias[vizinho] != -1) {

                  continue;

              }

              distancias[vizinho] = distancias[atual] + 1;

              if (vizinho == destino) {

                  return distancias[vizinho];

              }

              fila.add(vizinho);

          }

      }

      return Integer.MAX_VALUE;

  }

  // =========================

  // MOVIMENTO

  // =========================

  private void selecionarCartaParaMover(int indiceCasa) {

      if (!"JOGADOR".equals(turnoAtual)) {

          return;

      }

      if (cartasNasCasas[indiceCasa] == null) {

          return;

      }

      if (!"JOGADOR".equals(donoCasa[indiceCasa])) {

          System.out.println("Essa carta não é sua.");

          return;

      }

      boolean arqueiroPodeAtacarNovamente =

              ehArqueiroMitico(cartasNasCasas[indiceCasa])

              && ataquesRealizadosNaCasa[indiceCasa] == 1

              && !cartasMovidas[indiceCasa];

      if ((cartasMovidas[indiceCasa] && !arqueiroPodeAtacarNovamente)

              || esperaIronNest[indiceCasa] > 0) {

          System.out.println(

                  "Essa carta já agiu neste turno."

          );

          return;

      }

      if (turnosCongelamento[indiceCasa] > 0) {
          System.out.println(
                  cartasNasCasas[indiceCasa].getNome()
                  + " está congelada!"
          );
          avisar(cartasNasCasas[indiceCasa].getNome() + " está congelada!");
          return;
      }
      if (turnosSemMovimento[indiceCasa] > 0
              && turnosSemAtaque[indiceCasa] > 0) {
          avisar(cartasNasCasas[indiceCasa].getNome()
                  + " não pode se mover nem atacar nesta rodada!");
          return;
      }

      casaSelecionadaMovimento = indiceCasa;

      casasValidasMovimento.clear();

      casasValidasAtaque.clear();

      boolean lanceiro = ehLanceiro(cartasNasCasas[indiceCasa]);

      boolean arqueiroMitico = ehArqueiroMitico(cartasNasCasas[indiceCasa]);

      if (arqueiroPodeAtacarNovamente) {

          // Após o primeiro ataque, o Arqueiro Mítico só pode atacar novamente.

      } else if (ehNeymar(cartasNasCasas[indiceCasa])) {

          casasValidasMovimento.addAll(obterMovimentosNeymar(indiceCasa));

      } else {

          for (int vizinho : vizinhos(indiceCasa)) {

              if (cartasNasCasas[vizinho] == null) {

                  casasValidasMovimento.add(vizinho);

              }

          }

      }

      // Apenas o Lanceiro possui alcance de ataque de duas casas.

      int alcanceAtaque = lanceiro ? 2 : 1;

      for (int destino = 0; destino < cartasNasCasas.length; destino++) {

          if (cartasNasCasas[destino] == null) {

              continue;

          }

          if (donoCasa[destino].equals(donoCasa[indiceCasa])) {

              continue;

          }

          int distancia = distanciaEntreCasas(indiceCasa, destino);

          if (distancia >= 1 && distancia <= alcanceAtaque) {
              casasValidasAtaque.add(destino);
          }
      }
      // Gelo impede mover; Raio impede atacar.
      if (turnosSemMovimento[indiceCasa] > 0) {
          casasValidasMovimento.clear();
          avisar(cartasNasCasas[indiceCasa].getNome()
                  + " está congelada: não pode se mover nesta rodada.");
      }
      if (turnosSemAtaque[indiceCasa] > 0) {
          casasValidasAtaque.clear();
          avisar(cartasNasCasas[indiceCasa].getNome()
                  + " está atordoada pelo raio: não pode atacar nesta rodada.");
      }
      repaint();
  }

  /**

   * Drible: Neymar alcança casas vazias a até 2 hexágonos.

   * A busca só atravessa casas vazias; unidades bloqueiam o caminho.

   */

  private List<Integer> obterMovimentosNeymar(int origem) {

      List<Integer> resultado = new ArrayList<>();

      int[] distancias = new int[cartasNasCasas.length];

      java.util.Arrays.fill(distancias, -1);

      List<Integer> fila = new ArrayList<>();

      fila.add(origem);

      distancias[origem] = 0;

      for (int pos = 0; pos < fila.size(); pos++) {

          int atual = fila.get(pos);

          if (distancias[atual] >= 2) {

              continue;

          }

          for (int vizinho : vizinhos(atual)) {

              if (distancias[vizinho] != -1 || cartasNasCasas[vizinho] != null) {

                  continue;

              }

              distancias[vizinho] = distancias[atual] + 1;

              resultado.add(vizinho);

              fila.add(vizinho);

          }

      }

      return resultado;

  }

  private void cancelarMovimento() {

      casaSelecionadaMovimento = -1;

      casasValidasMovimento.clear();

      casasValidasAtaque.clear();

      repaint();

  }

  private void moverCarta(int origem, int destino) {

      Carta carta = cartasNasCasas[origem];

      String dono = donoCasa[origem];

      int vida = vidaAtualNaCasa[origem];

      cartasNasCasas[destino] = carta;

      ataquesRealizadosNaCasa[destino] = 0;

      donoCasa[destino] = dono;

      vidaAtualNaCasa[destino] = vida;

      efeitoNaCasa[destino] = efeitoNaCasa[origem];

      turnosQueimadura[destino] = turnosQueimadura[origem];

      danoQueimadura[destino] = danoQueimadura[origem];

      turnosCongelamento[destino] =

              turnosCongelamento[origem];
      turnosEletricidade[destino] = turnosEletricidade[origem];
      danoEletricidade[destino] = danoEletricidade[origem];
      turnosSemAtaque[destino] = turnosSemAtaque[origem];
      turnosSemMovimento[destino] = turnosSemMovimento[origem];
      bonusAtaque[destino] = bonusAtaque[origem];

      esperaIronNest[destino] = esperaIronNest[origem];

      cartasNasCasas[origem] = null;

      ataquesRealizadosNaCasa[origem] = 0;

      donoCasa[origem] = null;

      vidaAtualNaCasa[origem] = 0;

      efeitoNaCasa[origem] = null;

      turnosQueimadura[origem] = 0;

      danoQueimadura[origem] = 0;

      turnosCongelamento[origem] = 0;
      turnosEletricidade[origem] = 0;
      danoEletricidade[origem] = 0;
      turnosSemAtaque[origem] = 0;
      turnosSemMovimento[origem] = 0;
      bonusAtaque[origem] = 0;

      esperaIronNest[origem] = 0;

      cartasMovidas[destino] = true;
      aplicarDanoAoEntrarNoTerreno(destino);

      if (ehIronNest(carta)) {

          esperaIronNest[destino] = 1;

          System.out.println("Iron Nest ficará sem agir no próximo turno após se movimentar.");

      }

      System.out.println(

              "Carta movida (" + dono + "): "

              + carta.getNome()

              + " | " + origem + " -> " + destino

      );

      repaint();

  }

  // =========================

  // ADVERSÁRIO

  // =========================

  public boolean colocarCartaAdversarioAleatoria(Carta carta) {

      List<Integer> vazias = new ArrayList<>();

      for (int i = 0; i < cartasNasCasas.length; i++) {

          if (isLinhaDeColocacaoAdversario(i)

                  && cartasNasCasas[i] == null) {

              vazias.add(i);

          }

      }

      if (vazias.isEmpty()) {

          return false;

      }

      int escolhida = vazias.get(

              new Random().nextInt(vazias.size())

      );

      cartasNasCasas[escolhida] = carta;

      donoCasa[escolhida] = "ADVERSARIO";

      vidaAtualNaCasa[escolhida] = ehIronNest(carta) ? Math.max(9, carta.getVida())

              : ehChocoleu(carta) ? Math.max(8, carta.getVida()) : carta.getVida();

      cartasMovidas[escolhida] = true;
      aplicarDanoAoEntrarNoTerreno(escolhida);

      repaint();

      return true;

  }

  public void agirCartasAdversarioAleatoriamente() {

      Random random = new Random();

      for (int i = 0; i < cartasNasCasas.length; i++) {

          if (cartasNasCasas[i] == null) {

              continue;

          }

          if (!"ADVERSARIO".equals(donoCasa[i])) {

              continue;

          }

          if (cartasMovidas[i] || esperaIronNest[i] > 0) {

              continue;

          }

          if (turnosCongelamento[i] > 0) {

              continue;

          }

          List<Integer> opcoesMovimento = new ArrayList<>();

          List<Integer> opcoesAtaque = new ArrayList<>();

          boolean lanceiro = ehLanceiro(cartasNasCasas[i]);

          boolean arqueiroMitico = ehArqueiroMitico(cartasNasCasas[i]);

          // Neymar também usa o Drible quando controlado pela IA.

          if (ehNeymar(cartasNasCasas[i])) {

              opcoesMovimento.addAll(obterMovimentosNeymar(i));

          } else {

              for (int vizinho : vizinhos(i)) {

                  if (cartasNasCasas[vizinho] == null) {

                      opcoesMovimento.add(vizinho);

                  }

              }

          }

          // Apenas o Lanceiro possui alcance de ataque de duas casas.

          int alcanceAtaque = lanceiro ? 2 : 1;

          for (int destino = 0; destino < cartasNasCasas.length; destino++) {

              if (cartasNasCasas[destino] == null) {

                  continue;

              }

              if (donoCasa[destino].equals(donoCasa[i])) {

                  continue;

              }

              int distancia = distanciaEntreCasas(i, destino);

              if (distancia >= 1 && distancia <= alcanceAtaque) {

                  opcoesAtaque.add(destino);

              }

          }

          boolean podeAtacarMuro =
                  i / COLUNAS == TOTAL_LINHAS - 1;
          // Gelo impede mover; Raio impede atacar (inclusive o muro).
          if (turnosSemMovimento[i] > 0) {
              opcoesMovimento.clear();
          }
          if (turnosSemAtaque[i] > 0) {
              opcoesAtaque.clear();
              podeAtacarMuro = false;
          }

          List<String> acoesDisponiveis = new ArrayList<>();

          if (!opcoesMovimento.isEmpty()) {

              acoesDisponiveis.add("MOVER");

          }

          if (!opcoesAtaque.isEmpty()) {

              acoesDisponiveis.add("ATACAR_CARTA");

          }

          if (podeAtacarMuro) {

              acoesDisponiveis.add("ATACAR_MURO");

          }

          if (acoesDisponiveis.isEmpty()) {

              continue;

          }

          String acaoEscolhida = acoesDisponiveis.get(

                  random.nextInt(acoesDisponiveis.size())

          );

          switch (acaoEscolhida) {

              case "ATACAR_MURO":

                  atacarMuroJogador(i);

                  break;

              case "ATACAR_CARTA":

                  int destinoAtaque = opcoesAtaque.get(

                          random.nextInt(opcoesAtaque.size())

                  );

                  atacarCarta(i, destinoAtaque);

                  // A IA também utiliza o segundo ataque do Arqueiro Mítico.

                  if (ehArqueiroMitico(cartasNasCasas[i])

                          && ataquesRealizadosNaCasa[i] == 1

                          && cartasNasCasas[i] != null) {

                      List<Integer> segundosAlvos = new ArrayList<>();

                      for (int alvo = 0; alvo < cartasNasCasas.length; alvo++) {

                          if (cartasNasCasas[alvo] != null

                                  && !donoCasa[alvo].equals(donoCasa[i])

                                  && distanciaEntreCasas(i, alvo) == 1) {

                              segundosAlvos.add(alvo);

                          }

                      }

                      if (!segundosAlvos.isEmpty()) {

                          int segundoAlvo = segundosAlvos.get(

                                  random.nextInt(segundosAlvos.size()));

                          atacarCarta(i, segundoAlvo);

                      }

                  }

                  break;

              case "MOVER":

                  int destinoMovimento = opcoesMovimento.get(

                          random.nextInt(opcoesMovimento.size())

                  );

                  moverCarta(i, destinoMovimento);

                  break;

          }

      }

  }

  // =========================

  // SISTEMA DE EFEITOS

  // =========================

  private String chaveCarta(Carta carta) {
      if (carta == null || carta.getNome() == null) return "";
      String nome = java.text.Normalizer.normalize(
              carta.getNome(), java.text.Normalizer.Form.NFD);
      return nome.replaceAll("\\p{M}", "")
              .replace('_', ' ')
              .toLowerCase(java.util.Locale.ROOT)
              .replaceAll("\\s+", " ").trim();
  }

  private void aplicarQueimadura(int casa, int rodadas, int dano) {
      if (!indiceValido(casa) || cartasNasCasas[casa] == null) return;
      turnosQueimadura[casa] = Math.max(turnosQueimadura[casa], rodadas);
      danoQueimadura[casa] = Math.max(danoQueimadura[casa], dano);
  }

  private void aplicarCongelamento(int casa, int rodadas) {
      if (!indiceValido(casa) || cartasNasCasas[casa] == null) return;
      turnosCongelamento[casa] = Math.max(turnosCongelamento[casa], rodadas);
  }

  private void aplicarEletricidade(int casa, int rodadas, int dano) {
      if (!indiceValido(casa) || cartasNasCasas[casa] == null) return;
      turnosEletricidade[casa] = Math.max(turnosEletricidade[casa], rodadas);
      danoEletricidade[casa] = Math.max(danoEletricidade[casa], dano);
  }

  private void marcarHexagonoEmChamas(int casa, int rodadas, int dano, String donoAtaque) {
      if (!indiceValido(casa) || donoAtaque == null) return;
      turnosFogoTerreno[casa] = Math.max(turnosFogoTerreno[casa], rodadas);
      danoFogoTerreno[casa] = Math.max(danoFogoTerreno[casa], dano);
      donoFogoTerreno[casa] = donoAtaque;
      if (cartasNasCasas[casa] != null
              && !donoAtaque.equals(donoCasa[casa])) {
          aplicarQueimadura(casa, turnosFogoTerreno[casa], danoFogoTerreno[casa]);
      }
  }

  private void aplicarDanoAoEntrarNoTerreno(int casa) {
      if (!mecanicasEvolucaoAlagoas || !indiceValido(casa)
              || cartasNasCasas[casa] == null) return;
      if (turnosFogoTerreno[casa] > 0 && donoFogoTerreno[casa] != null
              && !donoFogoTerreno[casa].equals(donoCasa[casa])) {
          aplicarQueimadura(casa, turnosFogoTerreno[casa],
                  Math.max(1, danoFogoTerreno[casa]));
      }
  }

  private void aplicarEfeitoDeAtaque(

          int origem,

          int destino) {

      String efeito = obterEfeitoParaAtaque(origem);

      boolean transmitido = efeitoFoiTransmitido(origem);

      if (cartasNasCasas[origem] == null

              || cartasNasCasas[destino] == null) {

          return;

      }

      if (mecanicasEvolucaoAlagoas) {
          String nome = chaveCarta(cartasNasCasas[origem]);

          // Tungahur: suas variantes mantêm a magia elemental própria.
          if (nome.startsWith("tungahur")) {
              if (nome.contains("gelo")) {
                  aplicarCongelamento(destino, 2);
                  return;
              } else if (nome.contains("fogo")) {
                  aplicarQueimadura(destino, 2, 2);
                  return;
              } else if (nome.contains("raio") || nome.contains("eletricidade")) {
                  for (int vizinho : vizinhos(destino)) {
                      if (cartasNasCasas[vizinho] != null
                              && donoCasa[vizinho] != null
                              && !donoCasa[vizinho].equals(donoCasa[origem])) {
                          causarDano(vizinho, 2);
                      }
                  }
                  return;
              }
          }

          // Mago: a carta-base é fogo; as fusões substituem o elemento.
          if (nome.startsWith("mago")) {
              if (nome.contains("gelo")) {
                  aplicarCongelamento(destino, 2);
              } else if (nome.contains("raio") || nome.contains("eletricidade")) {
                  aplicarEletricidade(destino, 2, 2);
              } else if (nome.contains("fogo")) {
                  aplicarQueimadura(destino, 2, 1);
              }
              return;
          }

          // Lanceiro e Comandante de fogo ganham queimadura no acerto.
          if ((nome.startsWith("lanceiro") || nome.startsWith("comandante"))
                  && nome.contains("fogo")) {
              aplicarQueimadura(destino, 2, 1);
              return;
          }

          if (nome.startsWith("carregar livros") || nome.startsWith("carregador")) {
              if (nome.contains("fogo")) aplicarQueimadura(destino, 2, 1);
              else if (nome.contains("gelo")) aplicarCongelamento(destino, 1);
              else if (nome.contains("raio") || nome.contains("eletricidade"))
                  aplicarEletricidade(destino, 2, 2);
              if (nome.contains("fogo") || nome.contains("gelo")
                      || nome.contains("raio") || nome.contains("eletricidade")) return;
          }

          if (nome.startsWith("arqueiro")) {
              if (nome.contains("fogo")) aplicarQueimadura(destino, 2, 2);
              else if (nome.contains("gelo")) aplicarCongelamento(destino, 3);
              else if (nome.contains("raio") || nome.contains("eletricidade"))
                  aplicarEletricidade(destino, 3, 2);
              if (nome.contains("fogo") || nome.contains("gelo")
                      || nome.contains("raio") || nome.contains("eletricidade")) return;
          }
      }

      boolean tungahur = ehTungahur(cartasNasCasas[origem]);

      // Tungahur possui fogo naturalmente, mesmo sem coringa.

      if (efeito == null && tungahur) {

          turnosQueimadura[destino] = 2;

          danoQueimadura[destino] = 1;

          System.out.println(

                  cartasNasCasas[destino].getNome()

                  + " recebeu queimadura do Tungahur!"

          );

          return;

      }

      if (efeito == null) {

          return;

      }

      boolean arqueiroMitico = ehArqueiroMitico(cartasNasCasas[origem]);

      if ("FOGO".equals(efeito)) {

          // A especialidade do Tungahur fortalece sua coringa de Fogo.

          if (tungahur && !transmitido) {

              turnosQueimadura[destino] = 3;

              danoQueimadura[destino] = 2;

              System.out.println(

                      cartasNasCasas[destino].getNome()

                      + " recebeu queimadura intensificada do Tungahur!"

              );

          } else if (arqueiroMitico && !transmitido) {

              turnosQueimadura[destino] = 2;

              danoQueimadura[destino] = 2;

              System.out.println(cartasNasCasas[destino].getNome()

                      + " recebeu fogo fortalecido do Arqueiro Mítico!");

          } else {

              // Fogo normal: 1 de dano por 2 rodadas.

              // Fogo transmitido pelo Comandante: 1 de dano por 1 rodada.

              turnosQueimadura[destino] = transmitido ? 1 : 2;

              danoQueimadura[destino] = 1;

              System.out.println(

                      cartasNasCasas[destino].getNome()

                      + " recebeu queimadura!"

              );

          }

      } else if ("GELO".equals(efeito)) {

          turnosCongelamento[destino] = arqueiroMitico && !transmitido ? 2 : 1;

          System.out.println(

                  cartasNasCasas[destino].getNome()

                  + " foi congelada!"

          );

      } else if ("ELETRICIDADE".equals(efeito)) {

          List<Integer> vizinhosAlvo = vizinhos(destino);

          for (int casa : vizinhosAlvo) {

              if (cartasNasCasas[casa] == null) {

                  continue;

              }

              if (donoCasa[casa].equals(donoCasa[destino])) {

                  continue;

              }

              // Eletricidade transmitida pelo Comandante causa menos dano.

              causarDano(casa, arqueiroMitico && !transmitido ? 3 : transmitido ? 1 : 2);

              System.out.println(

                      "Eletricidade atingiu "

                      + (cartasNasCasas[casa] == null

                              ? "uma unidade"

                              : cartasNasCasas[casa].getNome())

              );

          }

      }

  }

  private void causarDano(int indiceCasa, int dano) {

      if (!indiceValido(indiceCasa)

              || cartasNasCasas[indiceCasa] == null) {

          return;

      }

      vidaAtualNaCasa[indiceCasa] -= dano;

      if (vidaAtualNaCasa[indiceCasa] <= 0) {

          System.out.println(

                  cartasNasCasas[indiceCasa].getNome()

                  + " foi destruída!"

          );

          removerCartaDaCasa(indiceCasa);

      }

      repaint();

  }

  private void removerCartaDaCasa(int indice) {

      cartasNasCasas[indice] = null;

      donoCasa[indice] = null;

      vidaAtualNaCasa[indice] = 0;

      efeitoNaCasa[indice] = null;

      turnosQueimadura[indice] = 0;

      danoQueimadura[indice] = 0;

      turnosCongelamento[indice] = 0;
      turnosEletricidade[indice] = 0;
      danoEletricidade[indice] = 0;
      turnosSemAtaque[indice] = 0;
      turnosSemMovimento[indice] = 0;
      bonusAtaque[indice] = 0;

      esperaIronNest[indice] = 0;

      cartasMovidas[indice] = false;

  }

  public void adicionarBonusAtaque(int indiceCasa, int bonus) {

      if (!indiceValido(indiceCasa)

              || cartasNasCasas[indiceCasa] == null) {

          return;

      }

      bonusAtaque[indiceCasa] += bonus;

      repaint();

  }

  public void removerBonusAtaque(int indiceCasa, int bonus) {

      if (!indiceValido(indiceCasa)) {

          return;

      }

      bonusAtaque[indiceCasa] = Math.max(

              0,

              bonusAtaque[indiceCasa] - bonus

      );

      repaint();

  }

  public void processarEfeitosDoTurno() {

      for (int i = 0; i < cartasNasCasas.length; i++) {

          if (mecanicasEvolucaoAlagoas && turnosFogoTerreno[i] > 0) {
              if (cartasNasCasas[i] != null && donoFogoTerreno[i] != null
                      && !donoFogoTerreno[i].equals(donoCasa[i])) {
                  aplicarQueimadura(i, turnosFogoTerreno[i],
                          Math.max(1, danoFogoTerreno[i]));
              }
              turnosFogoTerreno[i]--;
              if (turnosFogoTerreno[i] == 0) {
                  danoFogoTerreno[i] = 0;
                  donoFogoTerreno[i] = null;
              }
          }

          if (cartasNasCasas[i] == null) continue;

          if (mecanicasEvolucaoAlagoas && turnosEletricidade[i] > 0) {
              causarDano(i, Math.max(1, danoEletricidade[i]));
              if (cartasNasCasas[i] != null) {
                  turnosEletricidade[i]--;
                  if (turnosEletricidade[i] == 0) danoEletricidade[i] = 0;
              }
              if (cartasNasCasas[i] == null) continue;
          }

          // Queimadura

          if (turnosQueimadura[i] > 0) {

              causarDano(i, Math.max(1, danoQueimadura[i]));

              if (cartasNasCasas[i] != null) {

                  turnosQueimadura[i]--;

                  if (turnosQueimadura[i] == 0) {

                      danoQueimadura[i] = 0;

                      System.out.println(

                              cartasNasCasas[i].getNome()

                              + " não está mais queimando."

                      );

                  }

              }

          }

          // Congelamento
          if (cartasNasCasas[i] != null
                  && turnosCongelamento[i] > 0) {
              turnosCongelamento[i]--;
              if (turnosCongelamento[i] == 0) {
                  System.out.println(
                          cartasNasCasas[i].getNome()
                          + " descongelou."
                  );
              }
          }
          // Feitiços de Raio (sem atacar) e Gelo (sem mover)
          if (cartasNasCasas[i] != null) {
              if (turnosSemAtaque[i] > 0) {
                  turnosSemAtaque[i]--;
              }
              if (turnosSemMovimento[i] > 0) {
                  turnosSemMovimento[i]--;
              }
          }

      }

      repaint();

  }

  // =========================

  // CONTROLE DE TURNO

  // =========================

  public void setTurnoAtual(String turno) {

      this.turnoAtual = turno;

  }

  public void setEntradaHabilitada(boolean habilitada) {

      this.entradaJogadorHabilitada = habilitada;

  }

  public void passarTurno() {

      java.util.Arrays.fill(cartasMovidas, false);

      java.util.Arrays.fill(ataquesRealizadosNaCasa, 0);

      for (int i = 0; i < esperaIronNest.length; i++) {

          if (esperaIronNest[i] > 0) {

              cartasMovidas[i] = true;

              esperaIronNest[i]--;

          }

      }

      processarEfeitosDoTurno();

      cancelarMovimento();

  }

  // =========================

  // DESENHO DO TABULEIRO

  // =========================

  @Override

  protected void paintComponent(Graphics g) {

      super.paintComponent(g);

      Graphics2D g2 = (Graphics2D) g.create();

      g2.setRenderingHint(

              RenderingHints.KEY_ANTIALIASING,

              RenderingHints.VALUE_ANTIALIAS_ON

      );

      // Cartas colocadas

      for (int i = 0; i < cartasNasCasas.length; i++) {

          Carta carta = cartasNasCasas[i];
          Polygon casa = casasJogador.get(i);

          if (mecanicasEvolucaoAlagoas && turnosFogoTerreno[i] > 0) {
              g2.setColor(new Color(255, 80, 0, 75));
              g2.fillPolygon(casa);
              g2.setColor(new Color(255, 150, 20, 210));
              g2.setStroke(new BasicStroke(2));
              g2.drawPolygon(casa);
          }

          if (carta == null) continue;

          if ("ADVERSARIO".equals(donoCasa[i])) {

              g2.setColor(new Color(255, 0, 0, 45));

              g2.fillPolygon(casa);

          }

          desenharCartaNaCasa(g2, carta, casa);

          // Indicadores de efeitos

          if (turnosQueimadura[i] > 0) {

              g2.setColor(Color.ORANGE);

              g2.setStroke(new BasicStroke(3));

              g2.drawPolygon(casa);

          }

          if (turnosCongelamento[i] > 0) {
              g2.setColor(Color.CYAN);
              g2.setStroke(new BasicStroke(3));
              g2.drawPolygon(casa);
          }
          if (turnosSemMovimento[i] > 0) {
              // Gelo: contorno azul claro
              g2.setColor(new Color(120, 210, 255));
              g2.setStroke(new BasicStroke(4));
              g2.drawPolygon(casa);
          }
          if (turnosSemAtaque[i] > 0) {
              // Raio: contorno amarelo tracejado
              g2.setColor(new Color(255, 235, 60));
              g2.setStroke(new BasicStroke(4, BasicStroke.CAP_BUTT,
                      BasicStroke.JOIN_MITER, 10f, new float[] {9f, 6f}, 0f));
              g2.drawPolygon(casa);
          }

          if (turnosEletricidade[i] > 0) {
              g2.setColor(Color.YELLOW);
              g2.setStroke(new BasicStroke(3));
              g2.drawPolygon(casa);
          }

          if (bonusAtaque[i] > 0) {

              g2.setColor(Color.YELLOW);

              g2.drawString(

                      "+" + bonusAtaque[i],

                      casa.getBounds().x + 20,

                      casa.getBounds().y + 15

              );

          }

      }

      // Barra de vida ao passar o mouse

      if (casaComMouseEmCima != -1

              && cartasNasCasas[casaComMouseEmCima] != null) {

          Polygon casaHover =

                  casasJogador.get(casaComMouseEmCima);

          Rectangle limites = casaHover.getBounds();

          int larguraBarra = 60;

          int alturaBarra = 14;

          int x = limites.x

                  + (limites.width - larguraBarra) / 2;

          int y = limites.y - alturaBarra - 4;

          Carta cartaHover =

                  cartasNasCasas[casaComMouseEmCima];

          desenharBarraDeVidaFlutuante(

                  g2,

                  vidaAtualNaCasa[casaComMouseEmCima],

                  cartaHover.getVida(),

                  x,

                  y,

                  larguraBarra,

                  alturaBarra

          );

      }

      // Casas válidas para colocar cartas

      if (mostrarCasasValidas) {

          for (int i = 0; i < casasJogador.size(); i++) {

              if (!isLinhaDeColocacaoJogador(i)) {

                  continue;

              }

              if (cartasNasCasas[i] != null) {

                  continue;

              }

              Polygon casa = casasJogador.get(i);

              g2.setColor(new Color(255, 255, 0, 70));

              g2.fillPolygon(casa);

              g2.setColor(Color.YELLOW);

              g2.drawPolygon(casa);

          }

      }

      // Seleção de alvo de feitiço

      if (modoAplicarFeitico) {

          for (int i = 0; i < cartasNasCasas.length; i++) {

              if (cartasNasCasas[i] == null) {

                  continue;

              }

              if (!"JOGADOR".equals(donoCasa[i])) {

                  continue;

              }

              Polygon casa = casasJogador.get(i);

              g2.setColor(new Color(180, 0, 255, 90));

              g2.fillPolygon(casa);

              g2.setColor(Color.MAGENTA);

              g2.drawPolygon(casa);

          }

      }

      // Destaque de alvos dos feitiços de campo.

      if (modoFeiticoDeCampo) {
          boolean fogo = feiticoSelecionado != null
                  && feiticoSelecionado.toLowerCase().contains("fogo");

          for (int i = 0; i < cartasNasCasas.length; i++) {
              boolean aliado = cartasNasCasas[i] != null
                      && donoFeiticoDeCampo != null
                      && donoFeiticoDeCampo.equals(donoCasa[i]);
              boolean alvoDeCampo = fogo || (cartasNasCasas[i] != null
                      && donoFeiticoDeCampo != null
                      && !donoFeiticoDeCampo.equals(donoCasa[i]));

              if (!aliado && !alvoDeCampo) continue;

              Polygon casa = casasJogador.get(i);
              if (aliado) {
                  // Roxo indica que a tropa pode receber uma fusão.
                  g2.setColor(new Color(180, 0, 255, 90));
                  g2.fillPolygon(casa);
                  g2.setColor(Color.MAGENTA);
              } else {
                  g2.setColor(new Color(255, 90, 30, 75));
                  g2.fillPolygon(casa);
                  g2.setColor(new Color(255, 130, 40));
              }
              g2.drawPolygon(casa);
          }
      }

      // Destaque de movimento e ataque

      if (casaSelecionadaMovimento != -1) {

          int linhaOrigem =

                  casaSelecionadaMovimento / COLUNAS;

          if (linhaOrigem == 0) {

              g2.setColor(new Color(220, 30, 30, 90));

              g2.fillRect(

                      MURO_ADVERSARIO.x,

                      MURO_ADVERSARIO.y,

                      MURO_ADVERSARIO.width,

                      MURO_ADVERSARIO.height

              );

              g2.setColor(new Color(220, 30, 30));

              g2.setStroke(new BasicStroke(2));

              g2.drawRect(

                      MURO_ADVERSARIO.x,

                      MURO_ADVERSARIO.y,

                      MURO_ADVERSARIO.width,

                      MURO_ADVERSARIO.height

              );

          }

          for (int destino : casasValidasMovimento) {

              Polygon casa = casasJogador.get(destino);

              g2.setColor(new Color(0, 200, 255, 70));

              g2.fillPolygon(casa);

              g2.setColor(Color.CYAN);

              g2.drawPolygon(casa);

          }

          for (int destino : casasValidasAtaque) {

              Polygon casa = casasJogador.get(destino);

              g2.setColor(new Color(220, 30, 30, 90));

              g2.fillPolygon(casa);

              g2.setColor(Color.RED);

              g2.drawPolygon(casa);

          }

          Polygon origemPoly =

                  casasJogador.get(casaSelecionadaMovimento);

          g2.setColor(Color.CYAN);

          g2.setStroke(new BasicStroke(3));

          g2.drawPolygon(origemPoly);

      }

      g2.dispose();

  }

  private void desenharCartaNaCasa(

          Graphics2D g2,

          Carta carta,

          Polygon casa) {

      String caminhoImagem = carta.getImagemHexagonal();

      if (caminhoImagem == null

              || caminhoImagem.isBlank()) {

          return;

      }

      String caminhoResource =

              caminhoImagem.startsWith("/")

              ? caminhoImagem

              : "/" + caminhoImagem;

      URL recurso = ImagensUtils.buscarRecurso(getClass(), caminhoResource);

      if (recurso == null) {

          System.err.println(

                  "Imagem hexagonal não encontrada: "

                  + caminhoResource

          );

          return;

      }

      ImageIcon icon = new ImageIcon(recurso);

      Rectangle limites = casa.getBounds();

      Image imagem = ImagensUtils.escalarComTransparencia(

              icon.getImage(),

              limites.width,

              limites.height

      );

      g2.drawImage(

              imagem,

              limites.x,

              limites.y,

              limites.width,

              limites.height,

              null

      );

  }

  private void desenharBarraDeVidaFlutuante(

          Graphics2D g2,

          int atual,

          int maximo,

          int x,

          int y,

          int largura,

          int altura) {

      g2.setColor(new Color(60, 0, 0));

      g2.fillRoundRect(

              x, y, largura, altura, 6, 6

      );

      double proporcao = maximo > 0

              ? (double) atual / maximo

              : 0;

      proporcao = Math.max(

              0,

              Math.min(1, proporcao)

      );

      int larguraPreenchida =

              (int) (largura * proporcao);

      g2.setColor(new Color(40, 180, 40));

      g2.fillRoundRect(

              x,

              y,

              larguraPreenchida,

              altura,

              6,

              6

      );

      g2.setColor(Color.BLACK);

      g2.setStroke(new BasicStroke(1.5f));

      g2.drawRoundRect(

              x, y, largura, altura, 6, 6

      );

      String texto = atual + "/" + maximo;

      g2.setFont(new Font("Arial", Font.BOLD, 10));

      FontMetrics fm = g2.getFontMetrics();

      int textoX =

              x + (largura - fm.stringWidth(texto)) / 2;

      int textoY =

              y + (altura - fm.getHeight()) / 2

              + fm.getAscent();

      g2.setColor(Color.WHITE);

      g2.drawString(texto, textoX, textoY);

  }

  // =========================

  // COMBATE

  // =========================

  private void atacarCarta(int origem, int destino) {

      Carta atacante = cartasNasCasas[origem];

      Carta defensor = cartasNasCasas[destino];

      if (atacante == null || defensor == null) {

          return;

      }

      int dano = getAtaqueAtualNaCasa(origem);

      // Carregador de Livros: recebe +1 de dano por mago no tabuleiro.

      if (ehCarregadorLivros(atacante)) {

          dano += contarMagosNoTabuleiro();

      }

      // A presença do Carregador de Livros reduz o dano dos magos em 1.

      if (ehMago(atacante) && existeCarregadorLivrosNoTabuleiro()) {

          dano = Math.max(0, dano - 1);

      }

      String efeitoAtaque = obterEfeitoParaAtaque(origem);

      if (ehChocoleu(defensor)

              && (efeitoAtaque != null || ehMago(atacante))) {

          dano += 1;

      }

      // Bônus adicional de eletricidade.

      if ("ELETRICIDADE".equals(efeitoAtaque)) {

          dano += efeitoFoiTransmitido(origem) ? 1 : 2;

      }

      // Lanceiro: ataque adjacente causa 1 de dano a menos.

      // Ataque a duas casas causa o dano normal.

      if (ehLanceiro(atacante)

              && distanciaEntreCasas(origem, destino) == 1) {

          dano = Math.max(0, dano - 1);

      }

      causarDano(destino, dano);

      System.out.println(

              "Ataque (" + donoCasa[origem] + "): "

              + atacante.getNome()

              + " causou " + dano

              + " de dano em " + defensor.getNome()

      );

      // Aplica o efeito especial da tropa

      if (cartasNasCasas[destino] != null) {

          aplicarEfeitoDeAtaque(origem, destino);

      }

      if (ehIronNest(atacante)) {
          List<Integer> areaAtingida = new ArrayList<>();
          areaAtingida.add(destino);
          areaAtingida.addAll(vizinhos(destino));

          for (int casa : areaAtingida) {
              boolean inimigo = cartasNasCasas[casa] != null
                      && donoCasa[casa] != null
                      && !donoCasa[casa].equals(donoCasa[origem]);

              if (casa != destino && inimigo) causarDano(casa, 2);

              if (mecanicasEvolucaoAlagoas) {
                  String nomeIron = chaveCarta(cartasNasCasas[origem]);
                  if (nomeIron.startsWith("iron nest") && nomeIron.contains("fogo")) {
                      marcarHexagonoEmChamas(casa, 3, 1, donoCasa[origem]);
                  } else if (nomeIron.startsWith("iron nest")
                          && (nomeIron.contains("raio")
                              || nomeIron.contains("eletricidade")) && inimigo) {
                      aplicarEletricidade(casa, 2, 2);
                  }
              }
          }
      }

      ataquesRealizadosNaCasa[origem]++;

      cartasMovidas[origem] = !ehArqueiroMitico(atacante)

              || ataquesRealizadosNaCasa[origem] >= 2;

      repaint();

  }

  private void atacarMuroAdversario(int origem) {

      Carta atacante = cartasNasCasas[origem];

      if (atacante == null) {

          return;

      }

      int dano = getAtaqueAtualNaCasa(origem);

      if (aoAtacarMuroAdversario != null) {

          aoAtacarMuroAdversario.accept(dano);

      }

      cartasMovidas[origem] = true;

      repaint();

  }

  private void atacarMuroJogador(int origem) {

      Carta atacante = cartasNasCasas[origem];

      if (atacante == null) {

          return;

      }

      int dano = getAtaqueAtualNaCasa(origem);

      if (aoAtacarMuroJogador != null) {

          aoAtacarMuroJogador.accept(dano);

      }

      cartasMovidas[origem] = true;

      repaint();

  }

}
