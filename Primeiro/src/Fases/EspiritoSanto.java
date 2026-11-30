package Fases;

import java.awt.EventQueue;

/** Fase Espírito Santo: usa as mesmas regras de Alagoas. */
public class EspiritoSanto extends Alagoas {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new EspiritoSanto().setVisible(true));
    }

    public EspiritoSanto() {
        super("Espírito Santo", "/imagens/cenario/Sudeste_Cenario.jpg",
                SudesteBase.Sudeste::new);
    }
}
