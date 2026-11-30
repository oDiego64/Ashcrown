package connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoBD implements AutoCloseable {
	private String Servidor = "bru8p2f5jvsffanugf3l-mysql.services.clever-cloud.com";
	private String Porta = "3306";
	private String Usuario = "u53uxppblqifj6o1";
	private String Senha = "pvp3qxAdChpyXf612H7v";
	private String Database = "bru8p2f5jvsffanugf3l";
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
