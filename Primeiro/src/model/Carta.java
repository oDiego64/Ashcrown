package model;

public class Carta {

    private final int idCarta;
    private final String nome;
    private final String tipo;
    private final String descricao;

    private final String imagemNormal;
    private final String imagemHexagonal;

    private final String tipoObtencao;

    private final int ataque;
    private final int vida;
    private final int custo;

    public Carta(
            int idCarta,
            String nome,
            String tipo,
            String descricao,
            String imagemNormal,
            String imagemHexagonal,
            String tipoObtencao,
            int ataque,
            int vida,
            int custo) {

        this.idCarta = idCarta;
        this.nome = nome;
        this.tipo = tipo;
        this.descricao = descricao;
        this.imagemNormal = imagemNormal;
        this.imagemHexagonal = imagemHexagonal;
        this.tipoObtencao = tipoObtencao;
        this.ataque = ataque;
        this.vida = vida;
        this.custo = custo;
    }

    public int getIdCarta() {
        return idCarta;
    }

    public String getNome() {
        return nome;
    }

    public String getTipo() {
        return tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getImagemNormal() {
        return imagemNormal;
    }

    public String getImagemHexagonal() {
        return imagemHexagonal;
    }

    public String getTipoObtencao() {
        return tipoObtencao;
    }

    public int getAtaque() {
        return ataque;
    }

    public int getVida() {
        return vida;
    }

    public int getCusto() {
        return custo;
    }

    @Override
    public String toString() {
        return nome;
    }
}