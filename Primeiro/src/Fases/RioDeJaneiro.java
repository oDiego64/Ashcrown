package Fases;

import java.awt.EventQueue;

/** Fase Rio de Janeiro: usa as mesmas regras de Alagoas. */
public class RioDeJaneiro extends Alagoas {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new RioDeJaneiro().setVisible(true));
    }

    public RioDeJaneiro() {
        super("Rio de Janeiro", "/imagens/cenario/Sudeste_Cenario.jpg",
                SudesteBase.Sudeste::new);
    }
}
