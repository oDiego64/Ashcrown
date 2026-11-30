package Fases;

import java.awt.EventQueue;

/** Fase Pará: usa as mesmas regras de Alagoas. */
public class Para extends Alagoas {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new Para().setVisible(true));
    }

    public Para() {
        super("Pará", "/imagens/cenario/Norte_Cenario.jpg",
                NorteBase.Norte::new);
    }
}
