package habilidade.tropa;

import habilidade.HabilidadeTropa;
import model.Carta;
import Fases.PainelTabuleiro;

public class HabilidadeTungahur extends HabilidadeTropa {

    @Override
    public void ativar(Carta carta, PainelTabuleiro tabuleiro, int indiceCasa) {
        if (!validarTropa(carta) || tabuleiro == null) {
            return;
        }

        tabuleiro.aplicarHabilidadeTungahur(indiceCasa);

        System.out.println(
            "Habilidade do Tungahur ativada: magia de fogo!"
        );
    }
}