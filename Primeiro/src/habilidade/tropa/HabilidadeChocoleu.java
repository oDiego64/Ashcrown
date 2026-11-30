package habilidade.tropa;

import habilidade.HabilidadeTropa;
import model.Carta;
import Fases.PainelTabuleiro;

public class HabilidadeChocoleu extends HabilidadeTropa {

    @Override
    public void ativar(Carta carta, PainelTabuleiro tabuleiro, int indiceCasa) {
        if (!validarTropa(carta) || tabuleiro == null) {
            return;
        }

        System.out.println(
            "Habilidade do Chocoleu ativada!"
        );

        System.out.println(
            "Sua resistência absorve os ataques físicos, "
            + "mas sua estrutura é vulnerável à magia!"
        );
    }
}