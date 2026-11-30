package habilidade.tropa;

import habilidade.HabilidadeTropa;
import model.Carta;
import Fases.PainelTabuleiro;

public class HabilidadeIron_Nest extends HabilidadeTropa {

    @Override
    public void ativar(Carta carta, PainelTabuleiro tabuleiro, int indiceCasa) {
        if (!validarTropa(carta) || tabuleiro == null) {
            return;
        }

        System.out.println("Habilidade do Iron Nest ativada!");

        System.out.println(
            "Ataque em área e movimentação com custo de dois turnos!"
        );
    }
}