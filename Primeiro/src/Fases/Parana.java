package Fases;

import java.awt.EventQueue;

/** Fase Paraná: usa as mesmas regras de Alagoas. */
public class Parana extends Alagoas {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new Parana().setVisible(true));
    }

    public Parana() {
        super("Paraná", "/imagens/cenario/Sul_Cenario.jpg",
                SulBase.Sul::new);
    }
}
