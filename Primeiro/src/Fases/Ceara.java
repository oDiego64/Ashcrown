package Fases;

import java.awt.EventQueue;

/** Fase Ceará: usa as mesmas regras de Alagoas. */
public class Ceara extends Alagoas {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new Ceara().setVisible(true));
    }

    public Ceara() {
        super("Ceará", "/imagens/cenario/Nordeste_Cenario.jpg",
                NordesteBase.Nordeste::new);
    }
}
