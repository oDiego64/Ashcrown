package Fases;

import java.awt.EventQueue;

/** Fase Mato Grosso: usa as mesmas regras de Alagoas. */
public class MatoGrosso extends Alagoas {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new MatoGrosso().setVisible(true));
    }

    public MatoGrosso() {
        super("Mato Grosso", "/imagens/cenario/CentroOeste_Cenario.jpg",
                CentroOesteBase.CentroOeste::new);
    }
}
