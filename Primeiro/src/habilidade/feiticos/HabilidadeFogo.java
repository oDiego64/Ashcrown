
package habilidade.feiticos;

import habilidade.HabilidadeFeitico;
import model.Carta;
import Fases.PainelTabuleiro;

public class HabilidadeFogo extends HabilidadeFeitico {

    @Override
    public void ativar(Carta carta, PainelTabuleiro tabuleiro, int indiceCasa) {

        if (!validarFeitico(carta) || tabuleiro == null) {
            return;
        }

        System.out.println("Feitiço de Fogo ativado!");
        System.out.println("Chamas Ardentes!");

        System.out.println("O hexágono escolhido e os adjacentes serão atingidos.");
        System.out.println("Dano inicial: 2 pontos.");
        System.out.println("Queimadura: 1 ponto de dano por rodada durante 2 rodadas.");
    }
}
