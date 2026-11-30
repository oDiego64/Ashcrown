package Fases;

import java.awt.EventQueue;

/** Fase Rondônia: usa as mesmas regras de Alagoas. */
public class Rondonia extends Alagoas {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new Rondonia().setVisible(true));
    }

    public Rondonia() {
        super("Rondônia", "/imagens/cenario/Norte_Cenario.jpg",
                NorteBase.Norte::new);
    }
}
