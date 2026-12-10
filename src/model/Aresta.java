package model;

public class Aresta {
    private String id;
    private String origem;
    private String destino;
    private double comprimento;
    private String material;
    private int historicoVazamentos;

    public Aresta() {
    }

    public Aresta(String id, String origem, String destino, double comprimento,
                  String material, int historicoVazamentos) {
        this.id = id;
        this.origem = origem;
        this.destino = destino;
        this.comprimento = comprimento;
        this.material = material;
        this.historicoVazamentos = historicoVazamentos;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOrigem() {
        return origem;
    }

    public void setOrigem(String origem) {
        this.origem = origem;
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        this.destino = destino;
    }

    public double getComprimento() {
        return comprimento;
    }

    public void setComprimento(double comprimento) {
        this.comprimento = comprimento;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public int getHistoricoVazamentos() {
        return historicoVazamentos;
    }

    public void setHistoricoVazamentos(int historicoVazamentos) {
        this.historicoVazamentos = historicoVazamentos;
    }
}
