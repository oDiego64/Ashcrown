package habilidade.tropa;

import habilidade.HabilidadeTropa;
import model.Carta;
import Fases.PainelTabuleiro;

public class HabilidadeArqueiro_Mítico extends HabilidadeTropa {

    @Override
    public void ativar(Carta carta, PainelTabuleiro tabuleiro, int indiceCasa) {
        if (!validarTropa(carta) || tabuleiro == null) {
            return;
        }

        System.out.println(
            "Habilidade do Arqueiro Mítico ativada!"
        );

        System.out.println(
            "O Arqueiro Mítico recebe benefícios especiais das cartas coringas!"
        );
    }
}