package Introdução;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import CentroOesteBase.CentroOeste;
import NordesteBase.Nordeste;
import NorteBase.Norte;
import SudesteBase.Sudeste;
import SulBase.Sul;

import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class Jogo extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
	    EventQueue.invokeLater(() -> {
	        new Tela().setVisible(true);
	    });
	}

	/**
	 * Create the frame.
	 */
	public Jogo() {
	    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	    setSize(1280, 720);
	    setLocationRelativeTo(null);

	    contentPane = new JPanel();
	    contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
	    setContentPane(contentPane);
	    contentPane.setLayout(null);

	    int larguraJanela = 621;

	    int margem = 20;      // distância das bordas
	    int espacamento = 10; // distância entre botões

	    int quantidadeBotoes = 5;

	    // Calcula automaticamente a largura dos botões
	    int larguraBotao =
	        (larguraJanela - 2 * margem - (quantidadeBotoes - 1) * espacamento)
	        / quantidadeBotoes;

	    int alturaBotao = 70;
	    int y = 70;

	    JButton btnNordeste = new JButton("Nordeste");
	    btnNordeste.setBounds(
	        margem,
	        y,
	        larguraBotao,
	        alturaBotao
	    );
	    contentPane.add(btnNordeste);
	    
	    btnNordeste.addActionListener(e -> {
            new Nordeste().setVisible(true);
            dispose();
        });

	    JButton btnSudeste = new JButton("Sudeste");
	    btnSudeste.addActionListener(new ActionListener() {
	    	public void actionPerformed(ActionEvent e) {
	    		new Sudeste().setVisible(true);
	            dispose();
	        
	    	}
	    });
	    btnSudeste.setBounds(
	        margem + (larguraBotao + espacamento),
	        y,
	        larguraBotao,
	        alturaBotao
	    );
	    contentPane.add(btnSudeste);

	    JButton btnSul = new JButton("Sul");
	    btnSul.addActionListener(new ActionListener() {
	    	public void actionPerformed(ActionEvent e) {
	    		new Sul().setVisible(true);
	            dispose();
	        
	    	}
	    });
	    btnSul.setBounds(
	        margem + 2 * (larguraBotao + espacamento),
	        y,
	        larguraBotao,
	        alturaBotao
	    );
	    contentPane.add(btnSul);

	    JButton btnNorte = new JButton("Norte");
	    btnNorte.addActionListener(new ActionListener() {
	    	public void actionPerformed(ActionEvent e) {
	    		new Norte().setVisible(true);
	            dispose();
	       
	    	}
	    });
	    btnNorte.setBounds(
	        margem + 3 * (larguraBotao + espacamento),
	        y,
	        larguraBotao,
	        alturaBotao
	    );
	    contentPane.add(btnNorte);

	    JButton btnCentroOeste = new JButton("Centro Oeste");
	    btnCentroOeste.addActionListener(new ActionListener() {
	    	public void actionPerformed(ActionEvent e) {
	            new CentroOeste().setVisible(true);
	            dispose();
	    	}
	    });
	    btnCentroOeste.setBounds(
	        margem + 4 * (larguraBotao + espacamento),
	        y,
	        larguraBotao,
	        alturaBotao
	    );
	    
	    contentPane.add(btnCentroOeste);

	    JButton btnVoltar = new JButton("Voltar");
	    btnVoltar.setBounds(
	        (larguraJanela - larguraBotao) / 2,
	        320,
	        larguraBotao,
	        50
	    );
	    contentPane.add(btnVoltar);
        btnVoltar.addActionListener(e -> {
            new Tela().setVisible(true);
            dispose(); // fecha a tela atual
        });
	}}
	