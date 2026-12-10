package model;

public class Medicao {
    private String timestamp;
    private String idSensor;
    private double vazaoMedida;
    private double pressaoMedida;

    public Medicao() {
    }

    public Medicao(String timestamp, String idSensor, double vazaoMedida,
                   double pressaoMedida) {
        this.timestamp = timestamp;
        this.idSensor = idSensor;
        this.vazaoMedida = vazaoMedida;
        this.pressaoMedida = pressaoMedida;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getIdSensor() {
        return idSensor;
    }

    public void setIdSensor(String idSensor) {
        this.idSensor = idSensor;
    }

    public double getVazaoMedida() {
        return vazaoMedida;
    }

    public void setVazaoMedida(double vazaoMedida) {
        this.vazaoMedida = vazaoMedida;
    }

    public double getPressaoMedida() {
        return pressaoMedida;
    }

    public void setPressaoMedida(double pressaoMedida) {
        this.pressaoMedida = pressaoMedida;
    }
}
