package model;

public class ResultadoTrecho {
    private Aresta aresta;
    private double indiceRisco;
    private String nivelAlerta;
    private String justificativa;

    public ResultadoTrecho() {
    }

    public ResultadoTrecho(Aresta aresta, double indiceRisco, String nivelAlerta,
                           String justificativa) {
        this.aresta = aresta;
        this.indiceRisco = indiceRisco;
        this.nivelAlerta = nivelAlerta;
        this.justificativa = justificativa;
    }

    public Aresta getAresta() {
        return aresta;
    }

    public void setAresta(Aresta aresta) {
        this.aresta = aresta;
    }

    public double getIndiceRisco() {
        return indiceRisco;
    }

    public void setIndiceRisco(double indiceRisco) {
        this.indiceRisco = indiceRisco;
    }

    public String getNivelAlerta() {
        return nivelAlerta;
    }

    public void setNivelAlerta(String nivelAlerta) {
        this.nivelAlerta = nivelAlerta;
    }

    public String getJustificativa() {
        return justificativa;
    }

    public void setJustificativa(String justificativa) {
        this.justificativa = justificativa;
    }
}
