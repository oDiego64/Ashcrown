package SudesteBase;

import java.awt.Color;
import Fases.EspiritoSanto;
import Fases.MinasGerais;
import Fases.RioDeJaneiro;
import Fases.SaoPaulo;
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
import NorteBase.Norte;
import SulBase.Sul;

public class Sudeste extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                Sudeste frame = new Sudeste();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public Sudeste() {
        setTitle("Ashcrowm - Sudeste");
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
        int espacamento = 70;
        int y = 100;

        // ==================== BOTÕES DOS ESTADOS ====================

        // Minas Gerais
        JButton btnMG = criarBotaoImagem("MG.png", ladoBotao, "MG");
        btnMG.setBounds(120, y, ladoBotao, ladoBotao);
        contentPane.add(btnMG);
        util.FasesConcluidas.mostrarSeConcluida(contentPane, btnMG, "Minas Gerais");

        // Espírito Santo
        JButton btnES = criarBotaoImagem("ES.png", ladoBotao, "ES");
        btnES.setBounds(120 + (ladoBotao + espacamento), y, ladoBotao, ladoBotao);
        contentPane.add(btnES);
        util.FasesConcluidas.mostrarSeConcluida(contentPane, btnES, "Espírito Santo");

        // Rio de Janeiro
        JButton btnRJ = criarBotaoImagem("RJ.png", ladoBotao, "RJ");
        btnRJ.setBounds(120 + 2 * (ladoBotao + espacamento), y, ladoBotao, ladoBotao);
        contentPane.add(btnRJ);
        util.FasesConcluidas.mostrarSeConcluida(contentPane, btnRJ, "Rio de Janeiro");

        // São Paulo
        JButton btnSP = criarBotaoImagem("SP.png", ladoBotao, "SP");
        btnSP.setBounds(120 + 3 * (ladoBotao + espacamento), y, ladoBotao, ladoBotao);
        contentPane.add(btnSP);
        util.FasesConcluidas.mostrarSeConcluida(contentPane, btnSP, "São Paulo");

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
        		
        		new Sul().setVisible(true);
                dispose();
        	}
        });
        btnProximo.setBounds(980, 500, 220, 60);
        contentPane.add(btnProximo);
        
           JButton btnVoltar = new JButton("Voltar");
           btnVoltar.setBounds(60, 500, 220, 60);  
           btnVoltar.addActionListener(e -> {
               new Norte().setVisible(true);
               dispose();
           });
           contentPane.add(btnVoltar);

        // ==================== AÇÕES DOS BOTÕES ====================

            btnMG.addActionListener(e -> {
        	    new MinasGerais().setVisible(true);
        	    dispose();
        	});

        	btnES.addActionListener(e -> {
        	    new EspiritoSanto().setVisible(true);
        	    dispose();
        	});

        	btnRJ.addActionListener(e -> {
        	    new RioDeJaneiro().setVisible(true);
        	    dispose();
        	});

        	btnSP.addActionListener(e -> {
        	    new SaoPaulo().setVisible(true);
        	    dispose();
        	});

        // ==================== IMAGEM DE FUNDO (POR ÚLTIMO) ====================
        try {
            ImageIcon fundoIcon = new ImageIcon(getClass().getResource("Sudeste.jpeg"));
            Image fundoImg = fundoIcon.getImage().getScaledInstance(1280, 720, Image.SCALE_SMOOTH);

            JLabel lblFundo = new JLabel(new ImageIcon(fundoImg));
            lblFundo.setBounds(0, 0, 1280, 720);
            contentPane.add(lblFundo);

            contentPane.setComponentZOrder(lblFundo, contentPane.getComponentCount() - 1);

        } catch (Exception e) {
            System.err.println("Imagem de fundo não encontrada: Sudeste.jpeg");
        }
    }

    // ==================== MÉTODO AUXILIAR PARA BOTÃO COM IMAGEM ====================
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