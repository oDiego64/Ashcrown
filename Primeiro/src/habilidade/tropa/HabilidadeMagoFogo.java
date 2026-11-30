package habilidade.tropa;

import habilidade.HabilidadeTropa;
import model.Carta;
import Fases.PainelTabuleiro;

public class HabilidadeMagoFogo extends HabilidadeTropa {

    @Override
    public void ativar(Carta carta, PainelTabuleiro tabuleiro, int indiceCasa) {
        if (!validarTropa(carta) || tabuleiro == null) {
            return;
        }

        tabuleiro.aplicarHabilidadeMagoFogo(indiceCasa);

        System.out.println(
            "Habilidade do Mago de Fogo ativada!"
        );
    }
}