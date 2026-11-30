package dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import connection.ConexaoBD;
import model.Carta;

public class CartaDAO {

    public List<Carta> buscarTodasCartas() {
        return consultarCartas(false);
    }

    /**
     * Retorna somente cartas distribuíveis no jogo.
     * Cartas de evolução/fusão nunca entram nas mãos ou compras normais.
     */
    public List<Carta> buscarCartasIniciais() {
        return consultarCartas(true);
    }

    private List<Carta> consultarCartas(boolean somenteIniciais) {
        List<Carta> cartas = new ArrayList<>();
        // O try-with-resources chama banco.close() ao sair do bloco,
        // inclusive quando há return antecipado ou erro.
        try (ConexaoBD banco = new ConexaoBD()) {

            if (!banco.ConectaBD()) {
                System.err.println("Não foi possível conectar ao banco.");
                return cartas;
            }

            String sql =
                    "SELECT c.idCarta, c.nome, c.tipo, c.descricao, " +
                    "c.imagemNormal, c.imagemHexagonal, c.tipoObtencao, " +
                    "a.ataque, a.vida, a.custo " +
                    "FROM Carta c " +
                    "LEFT JOIN AtributoCarta a " +
                    "ON c.AtributoCarta_idAtributoCarta = a.idAtributoCarta " +
                    (somenteIniciais
                        ? "WHERE COALESCE(c.tipoObtencao, 'Inicial') <> 'Fusao' "
                        : "") +
                    "ORDER BY c.idCarta";

            ResultSet resultado = banco.ExecutaConsulta(sql);

            if (resultado == null) {
                System.err.println("A consulta não retornou resultados.");
                return cartas;
            }

            try {
                while (resultado.next()) {
                    cartas.add(new Carta(
                            resultado.getInt("idCarta"),
                            resultado.getString("nome"),
                            resultado.getString("tipo"),
                            resultado.getString("descricao"),
                            resultado.getString("imagemNormal"),
                            resultado.getString("imagemHexagonal"),
                            resultado.getString("tipoObtencao"),
                            resultado.getInt("ataque"),
                            resultado.getInt("vida"),
                            resultado.getInt("custo")
                    ));
                }
            } catch (SQLException e) {
                System.err.println("Erro ao buscar cartas: " + e.getMessage());
            }
        }

        return cartas;
    }
}
