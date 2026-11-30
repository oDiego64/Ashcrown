package habilidade.tropa;

import habilidade.HabilidadeTropa;
import model.Carta;
import Fases.PainelTabuleiro;

public class HabilidadeComandante extends HabilidadeTropa {

    @Override
    public void ativar(Carta carta, PainelTabuleiro tabuleiro, int indiceCasa) {
        if (!validarTropa(carta) || tabuleiro == null) {
            return;
        }

        if (tabuleiro.getCartaNaCasa(indiceCasa) == null) {
            return;
        }

        tabuleiro.aplicarHabilidadeComandante(indiceCasa);

        System.out.println(
            "Habilidade do Comandante ativada!"
        );
    }
}