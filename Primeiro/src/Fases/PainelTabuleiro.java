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

  // Estados das tropas. Cada efeito dura até o fim do próximo turno do
  // dono da carta atingida (ver encerrarTurnoDe).
  private final boolean[] queimando = new boolean[TOTAL_LINHAS * COLUNAS];
  private final int[] turnosSemAtaque = new int[TOTAL_LINHAS * COLUNAS];
  private final int[] turnosSemMovimento = new int[TOTAL_LINHAS * COLUNAS];

  // Regras de fusão ativadas somente na fase Alagoas.
  private boolean mecanicasEvolucaoAlagoas = false;

  // Avisos para o jogador (a tela do jogo mostra na interface).
  private java.util.function.Consumer<String> aoAvisar;

  // Impede o Iron Nest de agir no turno seguinte ao movimento.
  private final int[] esperaIronNest = new int[TOTAL_LINHAS * COLUNAS];

  // =========================
  // BALANCEAMENTO (ajuste aqui)
  // Alcances em número de casas. Vida, ataque e custo ficam no BD.
  // =========================
  private static final int ALCANCE_PERTO = 1;     // Tungahur, Carregar Livros, Comandante
  private static final int ALCANCE_LANCEIRO = 2;
  private static final int ALCANCE_MAGO = 3;
  private static final int ALCANCE_ARQUEIRO = 3;
  private static final int ALCANCE_NEYMAR = 4;
  private static final int ALCANCE_IRON_NEST = 5;
  private static final int ALCANCE_SNIPER = 6;    // Kitik (Chocoleu)

  private static final int PASSOS_NORMAL = 1;
  private static final int PASSOS_COMANDANTE = 2;
  private static final int PASSOS_NEYMAR = 2;     // drible

  private static final int ALCANCE_BUFF_COMANDANTE = 1;
  private static final int BUFF_COMANDANTE = 2;
  private static final int DANO_QUEIMADURA = 1;

  // Fusão com Fogo: bônus fixo de dano, igual para todas as fusões de fogo.
  private static final int BONUS_DANO_FUSAO_FOGO = 2;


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

      vidaAtualNaCasa[indiceCasa] = carta.getVida();

      cartasMovidas[indiceCasa] = true;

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

  /** Ataque do BD + bônus do Mago + bônus do Comandante. */
  public int getAtaqueAtualNaCasa(int indice) {
      if (!indiceValido(indice) || cartasNasCasas[indice] == null) {
          return 0;
      }
      int ataque = cartasNasCasas[indice].getAtaque();

      // Mago: +1 para cada Carregar Livros aliado no tabuleiro.
      if (ehMago(cartasNasCasas[indice])) {
          ataque += contarCarregadoresAliados(donoCasa[indice]);
      }

      // Comandante: +2 para aliados próximos. Não acumula com dois
      // Comandantes e não passa o efeito da curinga dele.
      if (temComandanteAliadoPerto(indice)) {
          ataque += BUFF_COMANDANTE;
      }

      // Fusão com Fogo: +2 de dano fixo.
      if (ehFusaoDeFogo(cartasNasCasas[indice])) {
          ataque += BONUS_DANO_FUSAO_FOGO;
      }
      return ataque;
  }

  private boolean ehFusaoDeFogo(Carta carta) {
      return carta != null
              && "Fusao".equalsIgnoreCase(carta.getTipoObtencao())
              && chaveCarta(carta).endsWith(" fogo");
  }

  private boolean temComandanteAliadoPerto(int indice) {
      for (int i = 0; i < cartasNasCasas.length; i++) {
          if (i != indice
                  && ehComandante(cartasNasCasas[i])
                  && donoCasa[indice].equals(donoCasa[i])
                  && distanciaEntreCasas(indice, i) <= ALCANCE_BUFF_COMANDANTE) {
              return true;
          }
      }
      return false;
  }

  private int contarCarregadoresAliados(String dono) {
      int quantidade = 0;
      for (int i = 0; i < cartasNasCasas.length; i++) {
          if (ehCarregadorLivros(cartasNasCasas[i]) && dono.equals(donoCasa[i])) {
              quantidade++;
          }
      }
      return quantidade;
  }

  // =========================
  // TIPOS DE TROPA
  // =========================

  private boolean ehMago(Carta carta) {
      return chaveCarta(carta).startsWith("mago");
  }

  private boolean ehCarregadorLivros(Carta carta) {
      String nome = chaveCarta(carta);
      return nome.startsWith("carregar livros") || nome.startsWith("carregador");
  }

  private boolean ehLanceiro(Carta carta) {
      return chaveCarta(carta).startsWith("lanceiro");
  }

  private boolean ehComandante(Carta carta) {
      return chaveCarta(carta).startsWith("comandante");
  }

  private boolean ehArqueiro(Carta carta) {
      return chaveCarta(carta).startsWith("arqueiro");
  }

  private boolean ehSniper(Carta carta) {
      String nome = chaveCarta(carta);
      return nome.startsWith("chocoleu") || nome.startsWith("kitik");
  }

  private boolean ehNeymar(Carta carta) {
      return chaveCarta(carta).startsWith("neymar");
  }

  private boolean ehIronNest(Carta carta) {
      return chaveCarta(carta).startsWith("iron nest");
  }

  private int alcanceDeAtaque(Carta carta) {
      if (ehLanceiro(carta)) return ALCANCE_LANCEIRO;
      if (ehMago(carta)) return ALCANCE_MAGO;
      if (ehArqueiro(carta)) return ALCANCE_ARQUEIRO;
      if (ehNeymar(carta)) return ALCANCE_NEYMAR;
      if (ehIronNest(carta)) return ALCANCE_IRON_NEST;
      if (ehSniper(carta)) return ALCANCE_SNIPER;
      return ALCANCE_PERTO;
  }

  private int passosDeMovimento(Carta carta) {
      if (ehComandante(carta)) return PASSOS_COMANDANTE;
      if (ehNeymar(carta)) return PASSOS_NEYMAR;
      return PASSOS_NORMAL;
  }

  /** Casas para onde a tropa pode andar (vazio se estiver congelada). */
  private List<Integer> obterMovimentos(int origem) {
      List<Integer> resultado = new ArrayList<>();
      if (turnosSemMovimento[origem] > 0) return resultado;

      int passos = passosDeMovimento(cartasNasCasas[origem]);
      int[] distancias = new int[cartasNasCasas.length];
      java.util.Arrays.fill(distancias, -1);
      List<Integer> fila = new ArrayList<>();
      fila.add(origem);
      distancias[origem] = 0;

      // Só atravessa casas vazias: outras tropas bloqueiam o caminho.
      for (int pos = 0; pos < fila.size(); pos++) {
          int atual = fila.get(pos);
          if (distancias[atual] >= passos) continue;
          for (int vizinho : vizinhos(atual)) {
              if (distancias[vizinho] != -1 || cartasNasCasas[vizinho] != null) continue;
              distancias[vizinho] = distancias[atual] + 1;
              resultado.add(vizinho);
              fila.add(vizinho);
          }
      }
      return resultado;
  }

  /** Inimigos dentro do alcance (vazio se estiver atingida pelo raio). */
  private List<Integer> obterAlvos(int origem) {
      List<Integer> resultado = new ArrayList<>();
      if (turnosSemAtaque[origem] > 0) return resultado;

      int alcance = alcanceDeAtaque(cartasNasCasas[origem]);
      for (int destino = 0; destino < cartasNasCasas.length; destino++) {
          if (cartasNasCasas[destino] != null
                  && !donoCasa[destino].equals(donoCasa[origem])
                  && distanciaEntreCasas(origem, destino) <= alcance) {
              resultado.add(destino);
          }
      }
      return resultado;
  }


  // Usados pelas classes do pacote "habilidade". As regras são aplicadas
  // automaticamente no cálculo de ataque e no combate.
  public void aplicarHabilidadeMagoFogo(int indiceCasa) {
      repaint();
  }

  public void aplicarHabilidadeTungahur(int indiceCasa) {
      repaint();
  }

  public void aplicarHabilidadeComandante(int indiceCasa) {
      repaint();
  }

  public int contarMagosNoTabuleiro() {
      int quantidade = 0;
      for (Carta carta : cartasNasCasas) {
          if (ehMago(carta)) quantidade++;
      }
      return quantidade;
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

      if (cartasMovidas[indiceCasa] || esperaIronNest[indiceCasa] > 0) {
          System.out.println("Essa carta já agiu neste turno.");
          return;
      }

      String nomeTropa = cartasNasCasas[indiceCasa].getNome();
      if (turnosSemMovimento[indiceCasa] > 0
              && turnosSemAtaque[indiceCasa] > 0) {
          avisar(nomeTropa + " não pode se mover nem atacar nesta rodada!");
          return;
      }

      casaSelecionadaMovimento = indiceCasa;
      casasValidasMovimento.clear();
      casasValidasAtaque.clear();
      casasValidasMovimento.addAll(obterMovimentos(indiceCasa));
      casasValidasAtaque.addAll(obterAlvos(indiceCasa));

      // Gelo impede mover; Raio impede atacar.
      if (turnosSemMovimento[indiceCasa] > 0) {
          avisar(nomeTropa + " está congelada: não pode se mover nesta rodada.");
      }
      if (turnosSemAtaque[indiceCasa] > 0) {
          avisar(nomeTropa + " está atordoada pelo raio: não pode atacar nesta rodada.");
      }

      repaint();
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

      cartasNasCasas[destino] = carta;
      donoCasa[destino] = dono;
      vidaAtualNaCasa[destino] = vidaAtualNaCasa[origem];
      queimando[destino] = queimando[origem];
      turnosSemAtaque[destino] = turnosSemAtaque[origem];
      turnosSemMovimento[destino] = turnosSemMovimento[origem];

      removerCartaDaCasa(origem);
      cartasMovidas[destino] = true;

      if (ehIronNest(carta)) {
          esperaIronNest[destino] = 1;
          System.out.println("Iron Nest ficará sem agir no próximo turno após se movimentar.");
      }
      System.out.println("Carta movida (" + dono + "): " + carta.getNome()
              + " | " + origem + " -> " + destino);
      repaint();
  }

  // =========================
  // ADVERSÁRIO
  // =========================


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

      vidaAtualNaCasa[escolhida] = carta.getVida();

      cartasMovidas[escolhida] = true;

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

          List<Integer> opcoesMovimento = obterMovimentos(i);
          List<Integer> opcoesAtaque = obterAlvos(i);

          // Raio também impede atacar o muro.
          boolean podeAtacarMuro =
                  i / COLUNAS == TOTAL_LINHAS - 1 && turnosSemAtaque[i] == 0;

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

          // Ao lado do muro o computador sempre ataca o muro.
          String acaoEscolhida = podeAtacarMuro
                  ? "ATACAR_MURO"
                  : acoesDisponiveis.get(random.nextInt(acoesDisponiveis.size()));

          switch (acaoEscolhida) {

              case "ATACAR_MURO":

                  atacarMuroJogador(i);

                  break;

              case "ATACAR_CARTA":

                  int destinoAtaque = opcoesAtaque.get(

                          random.nextInt(opcoesAtaque.size())

                  );

                  atacarCarta(i, destinoAtaque);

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

  private String chaveCarta(Carta carta) {
      if (carta == null || carta.getNome() == null) return "";
      String nome = java.text.Normalizer.normalize(
              carta.getNome(), java.text.Normalizer.Form.NFD);
      return nome.replaceAll("\\p{M}", "")
              .replace('_', ' ')
              .toLowerCase(java.util.Locale.ROOT)
              .replaceAll("\\s+", " ").trim();
  }

  // =========================
  // SISTEMA DE EFEITOS
  // =========================

  /**
   * Só cartas de fusão passam o efeito do elemento ao atacar.
   * Fogo não aparece aqui: o bônus de dano já entra no ataque da carta
   * (ver getAtaqueAtualNaCasa).
   */
  private void aplicarEfeitoDeFusao(Carta atacante, int destino) {
      if (!"Fusao".equalsIgnoreCase(atacante.getTipoObtencao())
              || cartasNasCasas[destino] == null) {
          return;
      }
      String nome = chaveCarta(atacante);
      String alvo = cartasNasCasas[destino].getNome();

      if (nome.endsWith(" gelo")) {
          turnosSemMovimento[destino] = 1;
          System.out.println(alvo + " não poderá se mover na próxima rodada!");
      } else if (nome.endsWith(" raio") || nome.endsWith(" eletricidade")) {
          turnosSemAtaque[destino] = 1;
          System.out.println(alvo + " não poderá atacar na próxima rodada!");
      }
  }

  private void causarDano(int indiceCasa, int dano) {
      if (!indiceValido(indiceCasa) || cartasNasCasas[indiceCasa] == null) {
          return;
      }
      vidaAtualNaCasa[indiceCasa] -= dano;
      if (vidaAtualNaCasa[indiceCasa] <= 0) {
          System.out.println(cartasNasCasas[indiceCasa].getNome() + " foi destruída!");
          removerCartaDaCasa(indiceCasa);
      }
      repaint();
  }

  private void removerCartaDaCasa(int indice) {
      cartasNasCasas[indice] = null;
      donoCasa[indice] = null;
      vidaAtualNaCasa[indice] = 0;
      queimando[indice] = false;
      turnosSemAtaque[indice] = 0;
      turnosSemMovimento[indice] = 0;
      esperaIronNest[indice] = 0;
      cartasMovidas[indice] = false;
  }

  /**
   * Chamado no fim do turno de cada lado: as cartas desse lado sofrem a
   * queimadura e se livram do gelo e do raio.
   */
  public void encerrarTurnoDe(String dono) {
      for (int i = 0; i < cartasNasCasas.length; i++) {
          if (cartasNasCasas[i] == null || !dono.equals(donoCasa[i])) continue;

          if (turnosSemAtaque[i] > 0) turnosSemAtaque[i]--;
          if (turnosSemMovimento[i] > 0) turnosSemMovimento[i]--;
          if (queimando[i]) {
              queimando[i] = false;
              System.out.println(cartasNasCasas[i].getNome() + " sofreu dano de queimadura.");
              causarDano(i, DANO_QUEIMADURA);
          }
      }
      repaint();
  }

  // =========================
  // CONTROLE DE TURNO
  // =========================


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


      for (int i = 0; i < esperaIronNest.length; i++) {

          if (esperaIronNest[i] > 0) {

              cartasMovidas[i] = true;

              esperaIronNest[i]--;

          }

      }

      encerrarTurnoDe("ADVERSARIO");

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

          if (carta == null) continue;

          if ("ADVERSARIO".equals(donoCasa[i])) {

              g2.setColor(new Color(255, 0, 0, 45));

              g2.fillPolygon(casa);

          }

          desenharCartaNaCasa(g2, carta, casa);

          // Indicadores de efeitos
          if (queimando[i]) {
              g2.setColor(Color.ORANGE);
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

      boolean semCaminho = caminhoImagem == null

              || caminhoImagem.isBlank();

      String caminhoResource = semCaminho

              ? ""

              : (caminhoImagem.startsWith("/")

                      ? caminhoImagem

                      : "/" + caminhoImagem);

      URL recurso = semCaminho

              ? null

              : ImagensUtils.buscarRecurso(getClass(), caminhoResource);

      // Fusão: a arte própria é achada pelo NOME (Chocoleu_Gelo -> Chocoleu_Gelo_Hex),
      // mesmo que o caminho do banco esteja vazio ou aponte para a arte da base.
      if ("Fusao".equalsIgnoreCase(carta.getTipoObtencao())) {
          URL propria = ImagensUtils.buscarArteDaFusao(getClass(), carta.getNome(), true);
          if (propria != null) recurso = propria;
      }

      if (recurso == null) {

          // Fusão sem arte própria ainda: usa provisoriamente a da tropa base.

          recurso = ImagensUtils.buscarArteDaTropaBase(

                  getClass(), carta.getNome(), true);

      }

      if (recurso == null) {

          if (semCaminho) {

              return;

          }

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

  private void atacarCarta(int origem, int destino) {
      Carta atacante = cartasNasCasas[origem];
      Carta defensor = cartasNasCasas[destino];
      if (atacante == null || defensor == null) {
          return;
      }
      int dano = getAtaqueAtualNaCasa(origem);
      String donoAtacante = donoCasa[origem];

      System.out.println("Ataque (" + donoAtacante + "): " + atacante.getNome()
              + " causou " + dano + " de dano em " + defensor.getNome());
      causarDano(destino, dano);
      aplicarEfeitoDeFusao(atacante, destino);

      // Iron Nest: metade do dano nos inimigos ao redor do alvo.
      if (ehIronNest(atacante)) {
          int danoArea = Math.max(1, dano / 2);
          for (int casa : vizinhos(destino)) {
              if (cartasNasCasas[casa] != null
                      && !donoAtacante.equals(donoCasa[casa])) {
                  causarDano(casa, danoArea);
                  aplicarEfeitoDeFusao(atacante, casa);
              }
          }
      }

      cartasMovidas[origem] = true;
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
