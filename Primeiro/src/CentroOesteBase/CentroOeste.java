package CentroOesteBase;

import java.awt.Color;
import Fases.Goias;
import Fases.MatoGrosso;
import Fases.MatoGrossoSul;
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

import Introdução.Jogo;
import Introdução.Tela;
import NordesteBase.Nordeste;
import NorteBase.Norte;

import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class CentroOeste extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                CentroOeste frame = new CentroOeste();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public CentroOeste() {
        setTitle("Ashcrowm - Centro-Oeste");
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

        // ==================== BOTÕES DOS ESTADOS ====================

        JButton btnGO = criarBotaoImagem("GO.png", ladoBotao, "GO");
        btnGO.setBounds(margem + 2 *(ladoBotao + espacamento), y, ladoBotao, ladoBotao);
        contentPane.add(btnGO);
        util.FasesConcluidas.mostrarSeConcluida(contentPane, btnGO, "Goiás");

        JButton btnMT = criarBotaoImagem("MT.png", ladoBotao, "MT");
        btnMT.setBounds(margem + (ladoBotao + espacamento), y, ladoBotao, ladoBotao);
        contentPane.add(btnMT);
        util.FasesConcluidas.mostrarSeConcluida(contentPane, btnMT, "Mato Grosso");

        JButton btnMS = criarBotaoImagem("MS.png", ladoBotao, "MS");
        btnMS.setBounds(margem, y, ladoBotao, ladoBotao);
        contentPane.add(btnMS);
        util.FasesConcluidas.mostrarSeConcluida(contentPane, btnMS, "Mato Grosso do Sul");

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
        		
        		new Norte().setVisible(true);
                dispose();
        	}
        });
        btnProximo.setBounds(980, 500, 220, 60);
        contentPane.add(btnProximo);
        
           JButton btnVoltar = new JButton("Voltar");
           btnVoltar.setBounds(60, 500, 220, 60);  
           btnVoltar.addActionListener(e -> {
               new Nordeste().setVisible(true);
               dispose();
           });
           contentPane.add(btnVoltar);

        // ==================== AÇÕES DOS BOTÕES ====================
        
           btnGO.addActionListener(e -> {
        	    new Goias().setVisible(true);
        	    dispose();
        	});

        	btnMT.addActionListener(e -> {
        	    new MatoGrosso().setVisible(true);
        	    dispose();
        	});

        	btnMS.addActionListener(e -> {
        	    new MatoGrossoSul().setVisible(true);
        	    dispose();
        	});

        // ==================== IMAGEM DE FUNDO (POR ÚLTIMO) ====================
        try {
            ImageIcon fundoIcon = new ImageIcon(getClass().getResource("Centro Oeste.jpeg"));
            Image fundoImg = fundoIcon.getImage().getScaledInstance(1280, 720, Image.SCALE_SMOOTH);

            JLabel lblFundo = new JLabel(new ImageIcon(fundoImg));
            lblFundo.setBounds(0, 0, 1280, 720);
            contentPane.add(lblFundo);

            contentPane.setComponentZOrder(lblFundo, contentPane.getComponentCount() - 1);

        } catch (Exception e) {
            System.err.println("Imagem de fundo não encontrada: CentroOeste.jpeg");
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

            // Tooltip com a sigla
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