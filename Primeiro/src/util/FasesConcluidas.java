package util;

import java.awt.Color;
import java.awt.Container;
import java.awt.Font;
import java.util.HashSet;
import java.util.Set;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

/**
 * Guarda as fases vencidas (enquanto o jogo estiver aberto) e coloca o
 * texto "Fase Concluída" sobre o botão delas.
 */
public class FasesConcluidas {

    private static final Set<String> concluidas = new HashSet<>();

    public static void marcar(String fase) {
        concluidas.add(fase);
    }

    /** Chamar depois que o botão já tiver posição e estiver na tela. */
    public static void mostrarSeConcluida(Container tela, JButton botao, String fase) {
        if (!concluidas.contains(fase)) {
            return;
        }
        JLabel texto = new JLabel("Fase Concluída", SwingConstants.CENTER);
        texto.setFont(new Font("Arial", Font.BOLD, 22));
        texto.setForeground(new Color(255, 215, 0));
        texto.setOpaque(true);
        texto.setBackground(Color.BLACK);
        texto.setBounds(
                botao.getX() + 8,
                botao.getY() + (botao.getHeight() - 36) / 2,
                botao.getWidth() - 16,
                36);
        // Mesma posição do botão na pilha: o texto fica desenhado por cima.
        tela.add(texto, tela.getComponentZOrder(botao));
    }
}
