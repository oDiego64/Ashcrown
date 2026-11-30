package Introdução;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

import Biblioteca.Biblioteca;

public class Creditos extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    private List<JLabel> estrelas = new ArrayList<>();

    public Creditos() {

        setTitle("Ashcrowm - Créditos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 720);
        setLocationRelativeTo(null);
        setResizable(false);

        contentPane = new JPanel();
        contentPane.setBackground(Color.BLACK);
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        // ==================== LOGO ====================

        JLabel lblLogo = new JLabel();
        lblLogo.setBounds(340, 40, 600, 180);

        try {
            URL recurso = getClass().getResource("AshCrowmFundo.png");

            if (recurso != null) {
                ImageIcon logoIcon = new ImageIcon(recurso);

                Image logoImg = logoIcon.getImage()
                        .getScaledInstance(600, 180, Image.SCALE_SMOOTH);

                lblLogo.setIcon(new ImageIcon(logoImg));
            } else {
                lblLogo.setText("ASHCROWM");
                lblLogo.setForeground(Color.WHITE);
                lblLogo.setHorizontalAlignment(SwingConstants.CENTER);
                lblLogo.setFont(new Font("Serif", Font.BOLD, 42));
            }

        } catch (Exception e) {
            lblLogo.setText("ASHCROWM");
            lblLogo.setForeground(Color.WHITE);
            lblLogo.setHorizontalAlignment(SwingConstants.CENTER);
            lblLogo.setFont(new Font("Serif", Font.BOLD, 42));
        }

        contentPane.add(lblLogo);

        // ==================== ESTRELAS ====================

        adicionarEstrelas(50);

        // ==================== TÍTULO ====================

        JLabel lblTitulo = new JLabel("CRÉDITOS");
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Serif", Font.BOLD, 36));
        lblTitulo.setForeground(new Color(255, 215, 0));
        lblTitulo.setBounds(0, 190, 1280, 50);

        contentPane.add(lblTitulo);

        // ==================== TEXTO DOS CRÉDITOS ====================

        JTextArea txtCreditos = new JTextArea();

        txtCreditos.setText(
                " Arthur Adão\n"
                + "Anthony\n Diego\n"
                + "Mateus\n Paulo Inácio\n"
                + "Guilherme Augusto"

        );

        txtCreditos.setEditable(false);
        txtCreditos.setForeground(Color.WHITE);
        txtCreditos.setBackground(Color.BLACK);
        txtCreditos.setOpaque(false);
        txtCreditos.setFont(new Font("Serif", Font.PLAIN, 22));
        txtCreditos.setBounds(180, 260, 450, 250);

        contentPane.add(txtCreditos);

        // ==================== ÁREA DAS CARTAS ====================

        JLabel lblCartas = new JLabel();

        lblCartas.setBounds(700, 250, 380, 280);
        lblCartas.setBorder(
                BorderFactory.createLineBorder(Color.WHITE, 2)
        );
        lblCartas.setOpaque(true);
        lblCartas.setBackground(new Color(20, 20, 20));

        contentPane.add(lblCartas);

        carregarCartasNaArea(lblCartas);

        // ==================== BOTÃO BIBLIOTECA ====================

        JButton btnBiblioteca =
                new JButton("BIBLIOTECA DE CARTAS");

        btnBiblioteca.setBounds(770, 540, 240, 45);
        btnBiblioteca.setForeground(Color.WHITE);
        btnBiblioteca.setBackground(new Color(30, 30, 40));
        btnBiblioteca.setFont(new Font("Serif", Font.BOLD, 16));
        btnBiblioteca.setFocusPainted(false);
        btnBiblioteca.setBorder(
                BorderFactory.createLineBorder(
                        new Color(255, 215, 0), 2
                )
        );

        contentPane.add(btnBiblioteca);

        btnBiblioteca.addActionListener(e -> {
            new Biblioteca().setVisible(true);
        });

        // ==================== BOTÃO VOLTAR ====================

        JButton btnVoltar = new JButton("Voltar");

        btnVoltar.setBounds(540, 590, 200, 50);
        contentPane.add(btnVoltar);

        btnVoltar.addActionListener(e -> {
            new Tela().setVisible(true);
            dispose();
        });

        // ==================== ANIMAÇÃO ====================

        iniciarTwinkleEstrelas();
    }

    // =========================================================
    // CARTAS DA TELA DE CRÉDITOS
    // =========================================================

    private void carregarCartasNaArea(JLabel areaPrincipal) {

        final int LARGURA = 85;
        final int ALTURA = 105;

        // ==================== PRIMEIRA LINHA ====================

        adicionarCarta(areaPrincipal, "Cavaleiro.png",
                15, 20, LARGURA, ALTURA);

        adicionarCarta(areaPrincipal, "Fogo.png",
                105, 20, LARGURA, ALTURA);

        adicionarCarta(areaPrincipal, "Carregar_Livros.png",
                195, 20, LARGURA, ALTURA);

        adicionarCarta(areaPrincipal, "Mago_Fogo.png",
                285, 20, LARGURA, ALTURA);

        // ==================== SEGUNDA LINHA ====================

        adicionarCarta(areaPrincipal, "Lanceiro.png",
                15, 150, LARGURA, ALTURA);

        adicionarCarta(areaPrincipal, "Chocoleu.png",
                105, 150, LARGURA, ALTURA);

        adicionarCarta(areaPrincipal, "Sahur.png",
                195, 150, LARGURA, ALTURA);

        adicionarCarta(areaPrincipal, "Neymar.png",
                285, 150, LARGURA, ALTURA);

        areaPrincipal.repaint();
    }

    private JLabel adicionarCarta(
            JLabel areaPrincipal,
            String nomeArquivo,
            int x,
            int y,
            int largura,
            int altura) {

        try {
            URL recurso = getClass().getResource(nomeArquivo);

            if (recurso == null) {
                System.err.println(
                        "Imagem não encontrada: " + nomeArquivo
                );
                return null;
            }

            ImageIcon iconOriginal = new ImageIcon(recurso);

            JLabel label = criarCarta(
                    iconOriginal, largura, altura
            );

            label.setBounds(x, y, largura, altura);
            areaPrincipal.add(label);

            return label;

        } catch (Exception e) {
            System.err.println(
                    "Erro ao carregar imagem: " + nomeArquivo
            );
            return null;
        }
    }

    private JLabel criarCarta(
            ImageIcon iconOriginal,
            int largura,
            int altura) {

        Image imgRedimensionada = iconOriginal.getImage()
                .getScaledInstance(
                        largura,
                        altura,
                        Image.SCALE_SMOOTH
                );

        return new JLabel(new ImageIcon(imgRedimensionada));
    }

    // =========================================================
    // ESTRELAS
    // =========================================================

    private void adicionarEstrelas(int quantidade) {

        for (int i = 0; i < quantidade; i++) {

            JLabel estrela = new JLabel();

            int tamanho = (int) (Math.random() * 16) + 7;

            estrela.setBounds(
                    (int) (Math.random() * 1240),
                    (int) (Math.random() * 680),
                    tamanho,
                    tamanho
            );

            try {
                URL recurso =
                        getClass().getResource("EstrelassBrancas.png");

                if (recurso != null) {
                    ImageIcon icon = new ImageIcon(recurso);

                    Image img = icon.getImage().getScaledInstance(
                            tamanho,
                            tamanho,
                            Image.SCALE_SMOOTH
                    );

                    estrela.setIcon(new ImageIcon(img));

                } else {
                    estrela.setText("✦");
                    estrela.setForeground(Color.WHITE);
                }

            } catch (Exception e) {
                estrela.setText("✦");
                estrela.setForeground(Color.WHITE);
            }

            contentPane.add(estrela);
            estrelas.add(estrela);
        }
    }

    private void iniciarTwinkleEstrelas() {

        Timer twinkleTimer = new Timer(150, e -> {

            for (JLabel estrela : estrelas) {

                if (Math.random() < 0.22) {

                    int novoTamanho = (int) (
                            estrela.getWidth()
                            * (0.75 + Math.random() * 0.85)
                    );

                    estrela.setBounds(
                            estrela.getX(),
                            estrela.getY(),
                            novoTamanho,
                            novoTamanho
                    );
                }
            }
        });

        twinkleTimer.start();
    }

}