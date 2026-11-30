package habilidade;

import model.Carta;
import Fases.PainelTabuleiro;

public abstract class HabilidadeFeitico implements HabilidadeCarta {

    protected boolean validarFeitico(Carta carta) {

        if (carta == null) {
            return false;
        }

        return "Curinga".equalsIgnoreCase(carta.getTipo());

    }

    @Override
    public abstract void ativar(
        Carta carta,
        PainelTabuleiro tabuleiro,
        int indiceCasa
    );

}