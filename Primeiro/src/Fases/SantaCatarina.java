package Fases;

import java.awt.EventQueue;

/** Fase Santa Catarina: usa as mesmas regras de Alagoas. */
public class SantaCatarina extends Alagoas {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new SantaCatarina().setVisible(true));
    }

    public SantaCatarina() {
        super("Santa Catarina", "/imagens/cenario/Sul_Cenario.jpg",
                SulBase.Sul::new);
    }
}
