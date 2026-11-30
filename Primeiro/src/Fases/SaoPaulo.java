package Fases;

import java.awt.EventQueue;

/** Fase São Paulo: usa as mesmas regras de Alagoas. */
public class SaoPaulo extends Alagoas {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new SaoPaulo().setVisible(true));
    }

    public SaoPaulo() {
        super("São Paulo", "/imagens/cenario/Sudeste_Cenario.jpg",
                SudesteBase.Sudeste::new);
    }
}
