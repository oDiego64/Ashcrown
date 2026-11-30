
package habilidade.feiticos;

import habilidade.HabilidadeFeitico;
import model.Carta;
import Fases.PainelTabuleiro;

public class HabilidadeGelo extends HabilidadeFeitico {

    @Override
    public void ativar(Carta carta, PainelTabuleiro tabuleiro, int indiceCasa) {

        if (!validarFeitico(carta) || tabuleiro == null) {
            return;
        }

        System.out.println("Feitiço de Gelo ativado!");
        System.out.println("Prisão Congelante!");

        System.out.println("A tropa inimiga escolhida receberá 2 pontos de dano.");
        System.out.println("A tropa ficará congelada por 2 turnos.");
        System.out.println("Enquanto estiver congelada, não poderá atacar ou se movimentar.");
    }
}
