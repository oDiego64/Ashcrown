package Introdução; 

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.EventQueue;
import java.awt.event.ActionEvent;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

public class Opcoes extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private List<JLabel> estrelas = new ArrayList<>();

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            new Tela().setVisible(true); // Mantido conforme seu código original
        });
    }

    public Opcoes() {
        setTitle("Ashcrowm - Opções");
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
            ImageIcon logoIcon = new ImageIcon(getClass().getResource("AshCrowmFundo.png"));
            Image logoImg = logoIcon.getImage().getScaledInstance(600, 180, Image.SCALE_SMOOTH);
            lblLogo.setIcon(new ImageIcon(logoImg));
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
        JLabel lblTitulo = new JLabel("OPÇÕES");
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Serif", Font.BOLD, 36));
        lblTitulo.setForeground(new Color(255, 215, 0));
        lblTitulo.setBounds(0, 190, 1280, 50);
        contentPane.add(lblTitulo);

        // ==================== CONFIGURAÇÕES ====================
        int y = 280;

        // Música
        JLabel lblMusica = new JLabel("Música:");
        lblMusica.setFont(new Font("Serif", Font.PLAIN, 20));
        lblMusica.setForeground(Color.WHITE);
        lblMusica.setBounds(380, y, 150, 30);
        contentPane.add(lblMusica);

        JSlider sliderMusica = new JSlider(0, 100, 70);
        sliderMusica.setBounds(520, y, 300, 30);
        sliderMusica.setForeground(Color.WHITE);
        contentPane.add(sliderMusica);

        y += 55;

        // Efeitos Sonoros
        JLabel lblEfeitos = new JLabel("Efeitos Sonoros:");
        lblEfeitos.setFont(new Font("Serif", Font.PLAIN, 20));
        lblEfeitos.setForeground(Color.WHITE);
        lblEfeitos.setBounds(380, y, 180, 30);
        contentPane.add(lblEfeitos);

        JSlider sliderEfeitos = new JSlider(0, 100, 80);
        sliderEfeitos.setBounds(520, y, 300, 30);
        contentPane.add(sliderEfeitos);

        y += 55;

        // Qualidade Gráfica
        JLabel lblGraficos = new JLabel("Qualidade Gráfica:");
        lblGraficos.setFont(new Font("Serif", Font.PLAIN, 20));
        lblGraficos.setForeground(Color.WHITE);
        lblGraficos.setBounds(380, y, 200, 30);
        contentPane.add(lblGraficos);

        JRadioButton rbBaixo = new JRadioButton("Baixo");
        JRadioButton rbMedio = new JRadioButton("Médio");
        JRadioButton rbAlto = new JRadioButton("Alto");

        rbBaixo.setBounds(540, y, 80, 30);
        rbMedio.setBounds(650, y, 80, 30);
        rbAlto.setBounds(760, y, 80, 30);

        rbBaixo.setForeground(Color.WHITE);
        rbMedio.setForeground(Color.WHITE);
        rbAlto.setForeground(Color.WHITE);
        rbBaixo.setBackground(Color.BLACK);
        rbMedio.setBackground(Color.BLACK);
        rbAlto.setBackground(Color.BLACK);

        ButtonGroup groupGraficos = new ButtonGroup();
        groupGraficos.add(rbBaixo);
        groupGraficos.add(rbMedio);
        groupGraficos.add(rbAlto);
        rbMedio.setSelected(true);

        contentPane.add(rbBaixo);
        contentPane.add(rbMedio);
        contentPane.add(rbAlto);

        y += 55;

        // Idioma
        JLabel lblIdioma = new JLabel("Idioma:");
        lblIdioma.setFont(new Font("Serif", Font.PLAIN, 20));
        lblIdioma.setForeground(Color.WHITE);
        lblIdioma.setBounds(380, y, 150, 30);
        contentPane.add(lblIdioma);

        String[] idiomas = {"Português", "English", "Español"};
        JComboBox<String> comboIdioma = new JComboBox<>(idiomas);
        comboIdioma.setBounds(520, y, 250, 35);
        contentPane.add(comboIdioma);

        // ==================== CARREGAR CONFIGURAÇÕES ====================
        Properties props = carregarConfiguracoes();

        sliderMusica.setValue(Integer.parseInt(props.getProperty("musica", "70")));
        sliderEfeitos.setValue(Integer.parseInt(props.getProperty("efeitos", "80")));
        comboIdioma.setSelectedItem(props.getProperty("idioma", "Português"));

        String qualidadeSalva = props.getProperty("qualidade", "Médio");
        switch (qualidadeSalva) {
            case "Baixo" -> rbBaixo.setSelected(true);
            case "Alto" -> rbAlto.setSelected(true);
            default -> rbMedio.setSelected(true);
        }

        // ==================== BOTÕES ====================
        JButton btnSalvar = new JButton("Salvar");
        btnSalvar.setBounds(470, 600, 160, 50);
        contentPane.add(btnSalvar);

        JButton btnVoltar = new JButton("Voltar");
        btnVoltar.setBounds(650, 600, 160, 50);
        contentPane.add(btnVoltar);

        btnSalvar.addActionListener(e -> {
            String qualidade = rbBaixo.isSelected() ? "Baixo" :
                             rbAlto.isSelected() ? "Alto" : "Médio";

            salvarConfiguracoes(
                    sliderMusica.getValue(),
                    sliderEfeitos.getValue(),
                    qualidade,
                    comboIdioma.getSelectedItem().toString()
            );

            JOptionPane.showMessageDialog(this, 
                "Configurações salvas com sucesso!", 
                "Sucesso", 
                JOptionPane.INFORMATION_MESSAGE);
        });

        btnVoltar.addActionListener(e -> {
            new Tela().setVisible(true);
            dispose();
        });

        // Animação das estrelas
        iniciarTwinkleEstrelas();
    }

    // ==================== MÉTODOS AUXILIARES ====================

    private void adicionarEstrelas(int quantidade) {
        for (int i = 0; i < quantidade; i++) {
            JLabel estrela = new JLabel();
            int tamanho = (int) (Math.random() * 16) + 7;

            estrela.setBounds((int)(Math.random() * 1240), 
                            (int)(Math.random() * 680), 
                            tamanho, tamanho);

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

    private void salvarConfiguracoes(int musica, int efeitos, String qualidade, String idioma) {
        try (FileOutputStream out = new FileOutputStream("config.properties")) {
            Properties props = new Properties();
            props.setProperty("musica", String.valueOf(musica));
            props.setProperty("efeitos", String.valueOf(efeitos));
            props.setProperty("qualidade", qualidade);
            props.setProperty("idioma", idioma);

            props.store(out, "Configurações do Ashcrowm");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erro ao salvar configurações!", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Properties carregarConfiguracoes() {
        Properties props = new Properties();

        try (FileInputStream in = new FileInputStream("config.properties")) {
            props.load(in);
        } catch (Exception e) {
            // Arquivo não existe ou erro → valores padrão
            props.setProperty("musica", "70");
            props.setProperty("efeitos", "80");
            props.setProperty("qualidade", "Médio");
            props.setProperty("idioma", "Português");
        }
        return props;
    }
}