package Fases;

import java.awt.EventQueue;

/** Fase Piauí: usa as mesmas regras de Alagoas. */
public class Piaui extends Alagoas {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new Piaui().setVisible(true));
    }

    public Piaui() {
        super("Piauí", "/imagens/cenario/Nordeste_Cenario.jpg",
                NordesteBase.Nordeste::new);
    }
}
