package Fases;

import java.awt.EventQueue;

import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JLabel;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class MatoGrossoSul extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					MatoGrossoSul frame = new MatoGrossoSul();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public MatoGrossoSul() {
		
		
		setTitle("AshCrowm - Mato Grosso do Sul");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(1280, 720);
		setResizable(false);
		setLocationRelativeTo(null);;
		contentPane = new JPanel();
		contentPane.setBorder(null);
		setContentPane(contentPane);

		
		try {
		    ImageIcon fundoIcon = new ImageIcon(getClass().getResource("/imagens/cenario/CentroOeste_Cenario.jpg"));
		    Image fundoImg = fundoIcon.getImage().getScaledInstance(1280, 720, Image.SCALE_SMOOTH);

		    JLabel lblFundo = new JLabel(new ImageIcon(fundoImg));
		    lblFundo.setBounds(0, 0, 1280, 720);
		    contentPane.add(lblFundo);

		    // Deixa o fundo atrás de todos os componentes
		    contentPane.setComponentZOrder(lblFundo, contentPane.getComponentCount() - 1);

		} catch (Exception e) {
		    System.err.println("Imagem de fundo não encontrada.");
		}
		
		
		pack();

	}

}
