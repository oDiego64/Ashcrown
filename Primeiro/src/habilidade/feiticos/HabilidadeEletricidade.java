
package habilidade.feiticos;

import habilidade.HabilidadeFeitico;
import model.Carta;
import Fases.PainelTabuleiro;

public class HabilidadeEletricidade extends HabilidadeFeitico {

    @Override
    public void ativar(Carta carta, PainelTabuleiro tabuleiro, int indiceCasa) {

        if (!validarFeitico(carta) || tabuleiro == null) {
            return;
        }

        System.out.println("Feitiço de Eletricidade ativado!");
        System.out.println("Tempestade Elétrica!");

        System.out.println("A tropa inimiga escolhida receberá 4 pontos de dano.");
        System.out.println("Se houver tropas inimigas nos hexágonos adjacentes,");
        System.out.println("cada uma receberá 2 pontos de dano.");
        System.out.println("Se não houver tropas próximas, o efeito não se espalhará.");
    }
}
