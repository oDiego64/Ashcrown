package Introdução;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

import NordesteBase.Nordeste;

public class Tela extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;

    private JLabel lblCacador, lblFogo, lblLivro, lblMago;
    private List<JLabel> estrelas = new ArrayList<>();

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                Tela frame = new Tela();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public Tela() {
        setTitle("Ashcrowm");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	    setSize(1280, 720);
	    setLocationRelativeTo(null);
        setResizable(false);

        contentPane = new JPanel();
        contentPane.setBackground(new Color(0, 0, 0));
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        // ==================== LOGO ====================
        JLabel lblLogo = new JLabel();
        lblLogo.setBounds(340, 40, 600, 180);

        try {
            ImageIcon logoIcon = new ImageIcon(getClass().getResource("AshCrowmFundo.png"));
            Image logoImg = logoIcon.getImage().getScaledInstance(600, 180, Image.SCALE_SMOOTH);
            lblLogo.setIcon(new ImageIcon(logoImg));
        } catch (Exception e) {
            lblLogo.setText("ASHCROWM");
            lblLogo.setForeground(Color.WHITE);
            lblLogo.setHorizontalAlignment(JLabel.CENTER);
        }
        contentPane.add(lblLogo);

        // ==================== ESTRELAS ====================
        adicionarEstrelas(50);

        // ==================== CARTAS FLUTUANTES ====================
        lblCacador = criarImagemFlutuante("Cacador.jpeg", 80, 220, 180, 220);
        lblFogo    = criarImagemFlutuante("Fogo.jpeg", 1010, 210, 180, 220);
        lblLivro   = criarImagemFlutuante("Livro.jpeg", 180, 430, 170, 200);
        lblMago    = criarImagemFlutuante("Mago.jpeg", 920, 430, 170, 200);

        // ==================== BOTÕES ====================
        JButton btnJogar = new JButton("Jogar");
        btnJogar.setBounds(540, 260, 200, 50);
        contentPane.add(btnJogar);

        JButton btnOptions = new JButton("Opções");
        btnOptions.setBounds(540, 325, 200, 50);
        contentPane.add(btnOptions);

        JButton btnCreditos = new JButton("Créditos");
        btnCreditos.setBounds(540, 390, 200, 50);
        contentPane.add(btnCreditos);

        JButton btnSair = new JButton("Sair");
        btnSair.setBounds(540, 455, 200, 50);
        contentPane.add(btnSair);
        // ==================== ANIMAÇÃO ====================
        iniciarTwinkleEstrelas();
        iniciarAnimacaoFlutuante();

        // ==================== AÇÕES DOS BOTÕES ====================
        btnSair.addActionListener(e -> System.exit(0));

        // Abre a tela de Opções
        btnOptions.addActionListener(e -> {
            new Opcoes().setVisible(true);
            dispose(); // fecha a tela atual
        });

        btnCreditos.addActionListener(e -> {
            new Creditos().setVisible(true);
            dispose(); // fecha a tela atual
        });

        btnJogar.addActionListener(e -> {
            new Nordeste().setVisible(true);
            dispose(); // fecha a tela atual
        });
    }

    // ==================== MÉTODOS AUXILIARES ====================
    private void adicionarEstrelas(int quantidade) {
        for (int i = 0; i < quantidade; i++) {
            JLabel estrela = new JLabel();
            int tamanho = (int) (Math.random() * 18) + 8;

            estrela.setBounds((int)(Math.random() * 1240), (int)(Math.random() * 680), tamanho, tamanho);

            try {
                ImageIcon icon = new ImageIcon(getClass().getResource("EstrelassBrancas.png"));
                Image img = icon.getImage().getScaledInstance(tamanho, tamanho, Image.SCALE_SMOOTH);
                estrela.setIcon(new ImageIcon(img));
            } catch (Exception e) {
                estrela.setText("✦");
                estrela.setForeground(Color.WHITE);
            }

            contentPane.add(estrela);
            estrelas.add(estrela);
        }
    }

    private JLabel criarImagemFlutuante(String nomeArquivo, int x, int y, int largura, int altura) {
        JLabel label = new JLabel();
        label.setBounds(x, y, largura, altura);

        try {
            ImageIcon icon = new ImageIcon(getClass().getResource(nomeArquivo));
            Image img = icon.getImage().getScaledInstance(largura, altura, Image.SCALE_SMOOTH);
            label.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            label.setText("?");
            label.setForeground(Color.YELLOW);
        }

        contentPane.add(label);
        return label;
    }
    private double tempo = 0;
    private void iniciarAnimacaoFlutuante() {

        final int yCacador = 220;
        final int yFogo    = 210;
        final int yLivro   = 430;
        final int yMago    = 430;

        Timer timer = new Timer(40, e -> {

            tempo += 0.03;

            lblCacador.setLocation(
                lblCacador.getX(),
                yCacador + (int)(15 * Math.sin(tempo))
            );

            lblFogo.setLocation(
                lblFogo.getX(),
                yFogo + (int)(18 * Math.sin(tempo + 1))
            );

            lblLivro.setLocation(
                lblLivro.getX(),
                yLivro + (int)(12 * Math.sin(tempo + 2))
            );

            lblMago.setLocation(
                lblMago.getX(),
                yMago + (int)(16 * Math.sin(tempo + 3))
            );
        });

        timer.start();
    }

    private void iniciarTwinkleEstrelas() {
        Timer twinkleTimer = new Timer(150, e -> {
            for (JLabel estrela : estrelas) {
                if (Math.random() < 0.22) {
                    int novoTamanho = (int) (estrela.getWidth() * (0.75 + Math.random() * 0.85));
                    estrela.setBounds(estrela.getX(), estrela.getY(), novoTamanho, novoTamanho);
                }
            }
        });
        twinkleTimer.start();
    }
}