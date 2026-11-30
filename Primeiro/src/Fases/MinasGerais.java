package Fases;

import java.awt.EventQueue;

/** Fase Minas Gerais: usa as mesmas regras de Alagoas. */
public class MinasGerais extends Alagoas {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new MinasGerais().setVisible(true));
    }

    public MinasGerais() {
        super("Minas Gerais", "/imagens/cenario/Sudeste_Cenario.jpg",
                SudesteBase.Sudeste::new);
    }
}
