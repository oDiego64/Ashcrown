package Fases;

import java.awt.EventQueue;

/** Fase Goiás: usa as mesmas regras de Alagoas. */
public class Goias extends Alagoas {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new Goias().setVisible(true));
    }

    public Goias() {
        super("Goiás", "/imagens/cenario/CentroOeste_Cenario.jpg",
                CentroOesteBase.CentroOeste::new);
    }
}
