package connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoBD implements AutoCloseable {
	private static final java.util.Properties CFG = carregarConfig();

	private String Servidor = CFG.getProperty("db.host");
	private String Porta = CFG.getProperty("db.port");
	private String Usuario = CFG.getProperty("db.user");
	private String Senha = CFG.getProperty("db.password");
	private String Database = CFG.getProperty("db.name");

	private static java.util.Properties carregarConfig() {
	    java.util.Properties p = new java.util.Properties();
	    try (java.io.FileInputStream in = new java.io.FileInputStream("db.properties")) {
	        p.load(in);
	    } catch (java.io.IOException e) {
	        System.err.println("db.properties nao encontrado na pasta do projeto.");
	    }
	    return p;
	}
	private Statement Comando = null;
	private Connection Conexao = null;
	
	public boolean ConectaBD(){

		//Instanciar Driver do MySQL
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
			System.out.println("Não há MySQL Instalado!");
			return false;
		}

		String URL = "jdbc:mysql://" + Servidor + 
					":" + Porta + "/" + Database + 
					"?useSSL=true&serverTimezone=UTC";
				
		// Criar uma conexao com BD MySQL
		Connection conexao = null;
		try {
			conexao = DriverManager.getConnection(
									URL,
									Usuario,
									Senha);
		} catch (SQLException e) {
			e.printStackTrace();
			System.out.println("Erro ao conectar com BD!");
			return false;
		}
	
		// Cria um statement, classe utilizada para
		// enviar comandos para o BD.
		try {
			Conexao = conexao;
			Comando = conexao.createStatement();
		} catch (SQLException e) {
			e.printStackTrace();
			System.out.println("Erro ao utilizar BD!");
			close();
			return false;
		}
		
		return true;
	}
	
	public boolean ExecutaSQL(String SQL){
		try {
			Comando.execute(SQL);
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
		return true;
	}
	
	public ResultSet ExecutaConsulta(String SQL){
		ResultSet resultado = null;
		try {
			resultado = Comando.executeQuery(SQL);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return resultado;
	}

	/**
	 * Fecha o Statement e a conexão, liberando uma das vagas do BD.
	 * É chamado automaticamente pelo try-with-resources.
	 */
	@Override
	public void close() {
		try {
			if (Comando != null) {
				Comando.close();
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		try {
			if (Conexao != null) {
				Conexao.close();
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		Comando = null;
		Conexao = null;
	}
}
