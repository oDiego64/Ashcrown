package NordesteBase;

import java.awt.Color;
import Fases.Alagoas;
import Fases.Bahia;
import Fases.Ceara;
import Fases.Maranhao;
import Fases.Piaui;
import java.awt.Cursor;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Image;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import CentroOesteBase.CentroOeste;
import Introdução.Jogo;
import Introdução.Tela;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class Nordeste extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;

    // Fica true depois da vitória e vale enquanto o jogo estiver aberto.
    public static boolean alagoasConcluida = false;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                Nordeste frame = new Nordeste();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public Nordeste() {
        setTitle("Ashcrowm - Nordeste");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 720);
        setLocationRelativeTo(null);
        setResizable(false);

        contentPane = new JPanel();
        contentPane.setBackground(Color.BLACK);
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        int larguraJanela = 1280;
        int margem = 50;
        int espacamento = 50;
        int ladoBotao = 196;

        int y = 100;

        // ==================== BOTÕES DOS ESTADOS (como imagens) ====================

        JButton btnBA = criarBotaoImagem("BA.png", ladoBotao);
        btnBA.setBounds(margem + 4 * (ladoBotao + espacamento), y, ladoBotao, ladoBotao);
        contentPane.add(btnBA);

        JButton btnMA = criarBotaoImagem("MA.png", ladoBotao);
        btnMA.setBounds(margem + 3 * (ladoBotao + espacamento), y, ladoBotao, ladoBotao);
        contentPane.add(btnMA);

        JButton btnPI = criarBotaoImagem("PI.png", ladoBotao);
        btnPI.setBounds(margem + 2 * (ladoBotao + espacamento), y, ladoBotao, ladoBotao);
        contentPane.add(btnPI);

        JButton btnCE = criarBotaoImagem("CE.png", ladoBotao);
        btnCE.setBounds(margem + (ladoBotao + espacamento), y, ladoBotao, ladoBotao);
        contentPane.add(btnCE);

        JButton btnAL = criarBotaoImagem("AL.png", ladoBotao);
        btnAL.setBounds(margem, y, ladoBotao, ladoBotao);
        // Texto dourado sobre a fase concluída. É adicionado antes do botão
        // para ficar desenhado por cima dele.
        if (alagoasConcluida) {
            JLabel lblConcluida = new JLabel("Fase Concluída", SwingConstants.CENTER);
            lblConcluida.setFont(new Font("Arial", Font.BOLD, 22));
            lblConcluida.setForeground(new Color(255, 215, 0));
            lblConcluida.setOpaque(true);
            lblConcluida.setBackground(Color.BLACK);
            lblConcluida.setBounds(margem + 8, y + (ladoBotao - 36) / 2, ladoBotao - 16, 36);
            contentPane.add(lblConcluida);
        }
        contentPane.add(btnAL);

     // ==================== BOTÕES INFERIORES ====================

     
     JButton btnMenu = new JButton("Menu");
     btnMenu.addActionListener(new ActionListener() {
     	public void actionPerformed(ActionEvent e) {
     		new Tela().setVisible(true);
            dispose();
     	}
     });
     btnMenu.setBounds((larguraJanela - 220) / 2, 500, 220, 60);
      
     contentPane.add(btnMenu);

     
     JButton btnProximo = new JButton("Próximo");
     btnProximo.addActionListener(new ActionListener() {
     	public void actionPerformed(ActionEvent e) {
     	}
     });
     btnProximo.setBounds(980, 500, 220, 60);
     contentPane.add(btnProximo);

        // ==================== AÇÕES DOS BOTÕES ====================

        btnMenu.addActionListener(new ActionListener() {
         	public void actionPerformed(ActionEvent e) {
         		new Tela().setVisible(true);
                dispose();
         	}
         });
        btnProximo.addActionListener(new ActionListener() {
         	public void actionPerformed(ActionEvent e) {
         		new CentroOeste().setVisible(true);
                dispose();
         	}
         });

        
        btnBA.addActionListener(e -> {
            new Bahia().setVisible(true);
            dispose();
        });

        btnMA.addActionListener(e -> {
            new Maranhao().setVisible(true);
            dispose();
        });

        btnPI.addActionListener(e -> {
            new Piaui().setVisible(true);
            dispose();
        });

        btnCE.addActionListener(e -> {
            new Ceara().setVisible(true);
            dispose();
        });

        btnAL.addActionListener(e -> {
            new Alagoas().setVisible(true);
            dispose();
        });

        // ==================== IMAGEM DE FUNDO (POR ÚLTIMO) ====================
        try {
            ImageIcon fundoIcon = new ImageIcon(getClass().getResource("Nordeste.jpeg"));
            Image fundoImg = fundoIcon.getImage().getScaledInstance(1280, 720, Image.SCALE_SMOOTH);

            JLabel lblFundo = new JLabel(new ImageIcon(fundoImg));
            lblFundo.setBounds(0, 0, 1280, 720);
            contentPane.add(lblFundo);

            // Coloca o fundo atrás de tudo
            contentPane.setComponentZOrder(lblFundo, contentPane.getComponentCount() - 1);

        } catch (Exception e) {
            System.err.println("Imagem de fundo não encontrada: Nordeste.jpeg");
        }
    }

    // ==================== MÉTODO AUXILIAR PARA BOTÃO COM IMAGEM ====================
    private JButton criarBotaoImagem(String nomeImagem, int tamanho) {
        try {
            ImageIcon iconOriginal = new ImageIcon(getClass().getResource(nomeImagem));
            Image img = iconOriginal.getImage().getScaledInstance(tamanho, tamanho, Image.SCALE_SMOOTH);
            ImageIcon icon = new ImageIcon(img);

            JButton botao = new JButton(icon);

            botao.setBorder(BorderFactory.createEmptyBorder());
            botao.setContentAreaFilled(false);
            botao.setFocusPainted(false);
            botao.setCursor(new Cursor(Cursor.HAND_CURSOR));

            // Efeito hover
            botao.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    botao.setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 4));
                }

                public void mouseExited(java.awt.event.MouseEvent evt) {
                    botao.setBorder(BorderFactory.createEmptyBorder());
                }
            });

            return botao;

        } catch (Exception e) {
            System.err.println("Erro ao carregar imagem: " + nomeImagem);
            JButton fallback = new JButton(nomeImagem.replace(".png", ""));
            fallback.setBounds(0, 0, tamanho, tamanho);
            return fallback;
        }
    }
}