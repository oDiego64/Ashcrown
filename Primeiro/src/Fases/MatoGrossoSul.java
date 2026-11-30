package Fases;

import java.awt.EventQueue;

/** Fase Mato Grosso do Sul: usa as mesmas regras de Alagoas. */
public class MatoGrossoSul extends Alagoas {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new MatoGrossoSul().setVisible(true));
    }

    public MatoGrossoSul() {
        super("Mato Grosso do Sul", "/imagens/cenario/CentroOeste_Cenario.jpg",
                CentroOesteBase.CentroOeste::new);
    }
}
