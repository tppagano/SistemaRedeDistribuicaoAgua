package model;

import java.util.ArrayList;
import java.util.List;

public class Sensor {
    private String idSensor;
    private String idVertice;
    private double vazaoEsperada;
    private double pressaoEsperada;
    private List<Medicao> historicoMedicoes;

    public Sensor() {
        this.historicoMedicoes = new ArrayList<Medicao>();
    }

    public Sensor(String idSensor, String idVertice, double vazaoEsperada,
                  double pressaoEsperada) {
        this.idSensor = idSensor;
        this.idVertice = idVertice;
        this.vazaoEsperada = vazaoEsperada;
        this.pressaoEsperada = pressaoEsperada;
        this.historicoMedicoes = new ArrayList<Medicao>();
    }

    public String getIdSensor() {
        return idSensor;
    }

    public void setIdSensor(String idSensor) {
        this.idSensor = idSensor;
    }

    public String getIdVertice() {
        return idVertice;
    }

    public void setIdVertice(String idVertice) {
        this.idVertice = idVertice;
    }

    public double getVazaoEsperada() {
        return vazaoEsperada;
    }

    public void setVazaoEsperada(double vazaoEsperada) {
        this.vazaoEsperada = vazaoEsperada;
    }

    public double getPressaoEsperada() {
        return pressaoEsperada;
    }

    public void setPressaoEsperada(double pressaoEsperada) {
        this.pressaoEsperada = pressaoEsperada;
    }

    public List<Medicao> getHistoricoMedicoes() {
        return historicoMedicoes;
    }

    public void setHistoricoMedicoes(List<Medicao> historicoMedicoes) {
        this.historicoMedicoes = historicoMedicoes;
    }
}
