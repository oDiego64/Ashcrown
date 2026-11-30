package Fases;

import java.awt.EventQueue;

/** Fase Amazonas: usa as mesmas regras de Alagoas. */
public class Amazonas extends Alagoas {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new Amazonas().setVisible(true));
    }

    public Amazonas() {
        super("Amazonas", "/imagens/cenario/Norte_Cenario.jpg",
                NorteBase.Norte::new);
    }
}
