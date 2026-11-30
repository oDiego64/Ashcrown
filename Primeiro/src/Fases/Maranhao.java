package Fases;

import java.awt.EventQueue;

/** Fase Maranhão: usa as mesmas regras de Alagoas. */
public class Maranhao extends Alagoas {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new Maranhao().setVisible(true));
    }

    public Maranhao() {
        super("Maranhão", "/imagens/cenario/Nordeste_Cenario.jpg",
                NordesteBase.Nordeste::new);
    }
}
