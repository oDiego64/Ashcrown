package Fases;

import java.awt.EventQueue;

/** Fase Bahia: usa as mesmas regras de Alagoas. */
public class Bahia extends Alagoas {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new Bahia().setVisible(true));
    }

    public Bahia() {
        super("Bahia", "/imagens/cenario/Nordeste_Cenario.jpg",
                NordesteBase.Nordeste::new);
    }
}
