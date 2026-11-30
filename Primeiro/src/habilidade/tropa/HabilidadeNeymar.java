package habilidade.tropa;

import habilidade.HabilidadeTropa;
import model.Carta;
import Fases.PainelTabuleiro;

public class HabilidadeNeymar extends HabilidadeTropa {

    @Override
    public void ativar(Carta carta, PainelTabuleiro tabuleiro, int indiceCasa) {
        if (!validarTropa(carta) || tabuleiro == null) {
            return;
        }

        System.out.println("Neymar ativou o Drible!");
        System.out.println(
            "Neymar pode se movimentar por até 2 hexágonos!"
        );
    }
}