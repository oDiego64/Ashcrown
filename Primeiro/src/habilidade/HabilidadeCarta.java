package habilidade;

import model.Carta;
import Fases.PainelTabuleiro;

public interface HabilidadeCarta {

    void ativar(
        Carta carta,
        PainelTabuleiro tabuleiro,
        int indiceCasa
    );
}