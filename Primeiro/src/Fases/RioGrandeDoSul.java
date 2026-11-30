package Fases;

import java.awt.EventQueue;

/** Fase Rio Grande do Sul: usa as mesmas regras de Alagoas. */
public class RioGrandeDoSul extends Alagoas {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new RioGrandeDoSul().setVisible(true));
    }

    public RioGrandeDoSul() {
        super("Rio Grande do Sul", "/imagens/cenario/Sul_Cenario.jpg",
                SulBase.Sul::new);
    }
}
