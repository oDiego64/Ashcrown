package NorteBase;

import java.awt.Color;
import Fases.Amazonas;
import Fases.Para;
import Fases.Rondonia;
import java.awt.Cursor;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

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
import NordesteBase.Nordeste;
import SudesteBase.Sudeste;

public class Norte extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                Norte frame = new Norte();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public Norte() {
        setTitle("Ashcrowm - Norte");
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
        int ladoBotao = 196;
        int espacamento = 80;
        int y = 100;

        // ==================== BOTÕES DOS ESTADOS ====================

        // Amazonas
        JButton btnAM = criarBotaoImagem("AM.png", ladoBotao, "AM");
        btnAM.setBounds(280 + (ladoBotao + espacamento), y, ladoBotao, ladoBotao);
        contentPane.add(btnAM);
        util.FasesConcluidas.mostrarSeConcluida(contentPane, btnAM, "Amazonas");

        // Pará
        JButton btnPA = criarBotaoImagem("PA.png", ladoBotao, "PA");
        btnPA.setBounds(280, y, ladoBotao, ladoBotao);
        contentPane.add(btnPA);
        util.FasesConcluidas.mostrarSeConcluida(contentPane, btnPA, "Pará");

        // Rondônia
        JButton btnRO = criarBotaoImagem("RO.png", ladoBotao, "RO");
        btnRO.setBounds(280 + 2 * (ladoBotao + espacamento), y, ladoBotao, ladoBotao);
        contentPane.add(btnRO);
        util.FasesConcluidas.mostrarSeConcluida(contentPane, btnRO, "Rondônia");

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
        		
        		new Sudeste().setVisible(true);
                dispose();
        	}
        });
        btnProximo.setBounds(980, 500, 220, 60);
        contentPane.add(btnProximo);
        
           JButton btnVoltar = new JButton("Voltar");
           btnVoltar.setBounds(60, 500, 220, 60);  
           btnVoltar.addActionListener(e -> {
               new CentroOeste().setVisible(true);
               dispose();
           });
           contentPane.add(btnVoltar);

        // ==================== AÇÕES DOS BOTÕES ====================

           btnAM.addActionListener(e -> {
        	    new Amazonas().setVisible(true);
        	    dispose();
        	});

        	btnPA.addActionListener(e -> {
        	    new Para().setVisible(true);
        	    dispose();
        	});

        	btnRO.addActionListener(e -> {
        	    new Rondonia().setVisible(true);
        	    dispose();
        	});

        // ==================== IMAGEM DE FUNDO (POR ÚLTIMO) ====================
        try {
            ImageIcon fundoIcon = new ImageIcon(getClass().getResource("Norte.jpeg"));
            Image fundoImg = fundoIcon.getImage().getScaledInstance(1280, 720, Image.SCALE_SMOOTH);

            JLabel lblFundo = new JLabel(new ImageIcon(fundoImg));
            lblFundo.setBounds(0, 0, 1280, 720);
            contentPane.add(lblFundo);

            contentPane.setComponentZOrder(lblFundo, contentPane.getComponentCount() - 1);

        } catch (Exception e) {
            System.err.println("Imagem de fundo não encontrada: Norte.jpeg");
        }
    }

    // ==================== MÉTODO AUXILIAR ====================
    private JButton criarBotaoImagem(String nomeImagem, int tamanho, String sigla) {
        try {
            ImageIcon iconOriginal = new ImageIcon(getClass().getResource(nomeImagem));
            Image img = iconOriginal.getImage().getScaledInstance(tamanho, tamanho, Image.SCALE_SMOOTH);
            ImageIcon icon = new ImageIcon(img);

            JButton botao = new JButton(icon);

            botao.setBorder(BorderFactory.createEmptyBorder());
            botao.setContentAreaFilled(false);
            botao.setFocusPainted(false);
            botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
            botao.setToolTipText(sigla);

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
            JButton fallback = new JButton(sigla);
            fallback.setBounds(0, 0, tamanho, tamanho);
            fallback.setToolTipText(sigla);
            return fallback;
        }
    }
}