package habilidade.tropa;

import habilidade.HabilidadeTropa;
import model.Carta;
import Fases.PainelTabuleiro;

public class HabilidadeCarregadorLivros extends HabilidadeTropa {

    @Override
    public void ativar(Carta carta, PainelTabuleiro tabuleiro, int indiceCasa) {
        if (!validarTropa(carta) || tabuleiro == null) {
            return;
        }

        System.out.println(
            "Habilidade do Carregador de Livros ativada!"
        );

        System.out.println(
            "Bônus de ataque: +"
            + calcularBonusDano(tabuleiro)
        );
    }

    public int calcularBonusDano(PainelTabuleiro tabuleiro) {
        if (tabuleiro == null) {
            return 0;
        }

        return tabuleiro.contarMagosNoTabuleiro();
    }

    public int reduzirDanoMago() {
        return 1;
    }
}