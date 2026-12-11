package service;

import java.util.Collections;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Medicao;
import model.Vertice;
import model.Sensor;

public class AnalisadorSensores {

    public double calcularMediaVazao(List<Medicao> medicoes) {
        if (medicoes == null || medicoes.isEmpty()) {
            return 0.0;
        }

        double somaVazoes = 0.0;

        for (Medicao medicao : medicoes) {
            somaVazoes += medicao.getVazaoMedida();
        }

        return somaVazoes / medicoes.size();
    }
    public double calcularMediaPressao(List<Medicao> medicoes) {
        if (medicoes == null || medicoes.isEmpty()) {
            return 0.0;
        }

        double somaPressoes = 0.0;

        for (Medicao medicao : medicoes) {
            somaPressoes += medicao.getPressaoMedida();
        }

        return somaPressoes / medicoes.size();
    }

    public double calcularMedianaVazao(List<Medicao> medicoes) {
        if (medicoes == null || medicoes.isEmpty()) {
            return 0.0;
        }

        List<Double> vazoes = new ArrayList<>();

        for (Medicao medicao : medicoes) {
            vazoes.add(medicao.getVazaoMedida());
        }

        Collections.sort(vazoes);

        int quantidade = vazoes.size();
        int meio = quantidade / 2;

        if (quantidade % 2 != 0) {
            return vazoes.get(meio);
        }

        return (vazoes.get(meio - 1) + vazoes.get(meio)) / 2.0;
    }

    public double calcularDesvioPadraoVazao(List<Medicao> medicoes) {
        if (medicoes == null || medicoes.isEmpty()) {
            return 0.0;
        }

        double media = calcularMediaVazao(medicoes);
        double somaQuadrados = 0.0;

        for (Medicao medicao : medicoes) {
            double diferenca = medicao.getVazaoMedida() - media;
            somaQuadrados += diferenca * diferenca;
        }

        double variancia = somaQuadrados / medicoes.size();

        return Math.sqrt(variancia);
    }

    
    private double calcularDesvioRelativo(double valorMedido, double valorEsperado) {
        if (!Double.isFinite(valorEsperado) || valorEsperado <= 0.0) {
            throw new IllegalArgumentException(
                "O valor esperado deve ser maior que zero e finito."
            );
        }

        if (!Double.isFinite(valorMedido)) {
            throw new IllegalArgumentException(
                "O valor medido deve ser finito."
            );
        }

        return Math.abs(valorMedido - valorEsperado) / valorEsperado;
    }

    private double calcularScoreAnomalia(Sensor sensor, Medicao medicao) {
        double desvioVazao = calcularDesvioRelativo(
            medicao.getVazaoMedida(),
            sensor.getVazaoEsperada()
        );

        double desvioPressao = calcularDesvioRelativo(
            medicao.getPressaoMedida(),
            sensor.getPressaoEsperada()
        );

        double score = 10.0 * (desvioVazao + desvioPressao);

        return Math.min(10.0, score);
    }

    public Map<String, Double> calcularScoresPorVertice(
            List<Vertice> vertices,
            String timestampAtual) {

        Map<String, Double> scores = new HashMap<>();

        if (vertices == null || timestampAtual == null) {
            return scores;
        }

        for (Vertice vertice : vertices) {
            if (vertice == null || vertice.getSensor() == null) {
                continue;
            }

            
            Sensor sensor = vertice.getSensor();

            List<Medicao> historico = sensor.getHistoricoMedicoes();

            if (historico == null || historico.isEmpty()) {
                continue;
            }

            for (Medicao medicao : historico) {
                if (timestampAtual.equals(medicao.getTimestamp())) {
                    double score = calcularScoreAnomalia(sensor, medicao);

                    scores.put(vertice.getId(), score);
                    break;
                }
            }
        }
        return scores;
    }

}