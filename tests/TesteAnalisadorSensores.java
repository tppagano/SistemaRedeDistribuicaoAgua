import service.AnalisadorSensores;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import model.Vertice;
import model.Medicao;
import model.Sensor;

public class TesteAnalisadorSensores {

    public static void main(String[] args) {
        List<Medicao> medicoes = new ArrayList<>();

        medicoes.add(new Medicao("10:00", "S01", 10.0, 30.0));
        medicoes.add(new Medicao("10:05", "S01", 12.0, 30.0));
        medicoes.add(new Medicao("10:10", "S01", 14.0, 30.0));

        AnalisadorSensores analisador = new AnalisadorSensores();

        double media = analisador.calcularMediaVazao(medicoes);

        System.out.println("Media calculada: " + media);

        if (Math.abs(media - 12.0) > 0.000001) {
            throw new AssertionError("A media deveria ser 12.0");
        }

        System.out.println("Teste aprovado!");
        
        double mediaPressao = analisador.calcularMediaPressao(medicoes);

        System.out.println("Media de pressao calculada: " + mediaPressao);

        if (Math.abs(mediaPressao - 30.0) > 0.000001) {
            throw new AssertionError("A media de pressao deveria ser 30.0");
        }

        System.out.println("Teste de pressao aprovado!");

        double medianaImpar = analisador.calcularMedianaVazao(medicoes);

        System.out.println("Mediana impar: " + medianaImpar);

        if (Math.abs(medianaImpar - 12.0) > 0.000001) {
            throw new AssertionError("A mediana impar deveria ser 12.0");
        }

        List<Medicao> medicoesPares = new ArrayList<>(medicoes);

        medicoesPares.add(new Medicao("10:15", "S01", 20.0, 30.0));

        double medianaPar = analisador.calcularMedianaVazao(medicoesPares);

        System.out.println("Mediana par: " + medianaPar);
       if (Math.abs(medianaPar - 13.0) > 0.000001) {
            throw new AssertionError("A mediana par deveria ser 13.0");
        }

        System.out.println("Testes de mediana aprovados!");

        double desvioPadrao = analisador.calcularDesvioPadraoVazao(medicoes);

        double desvioEsperado = Math.sqrt(8.0 / 3.0);

        System.out.println("Desvio padrao calculado: " + desvioPadrao);

        if (Math.abs(desvioPadrao - desvioEsperado) > 0.000001) {
            throw new AssertionError("O desvio padrao calculado esta incorreto");
        }

        System.out.println("Teste de desvio padrao aprovado!");


        Sensor sensorP = new Sensor("S_P", "P", 18.0, 42.0);
        sensorP.getHistoricoMedicoes().add(
            new Medicao("11:00", "S_P", 27.0, 41.0)
        );

        Sensor sensorHosp = new Sensor("S_HOSP", "HOSP", 8.0, 34.0);
        sensorHosp.getHistoricoMedicoes().add(
            new Medicao("11:00", "S_HOSP", 4.0, 17.0)
        );

        Sensor sensorPav1 = new Sensor("S_PAV1", "PAV1", 7.0, 35.0);
        sensorPav1.getHistoricoMedicoes().add(
            new Medicao("11:00", "S_PAV1", 7.0, 35.0)
        );

        Vertice verticeP = new Vertice();
        verticeP.setId("P");
        verticeP.setSensor(sensorP);

        Vertice verticeHosp = new Vertice();
        verticeHosp.setId("HOSP");
        verticeHosp.setSensor(sensorHosp);

        Vertice verticePav1 = new Vertice();
        verticePav1.setId("PAV1");
        verticePav1.setSensor(sensorPav1);

        List<Vertice> vertices = Arrays.asList(
            verticeP, verticeHosp, verticePav1
        );

        Map<String, Double> scores = analisador.calcularScoresPorVertice(
            vertices, "11:00"
        );

        double scoreEsperadoP = 10.0 * (9.0 / 18.0 + 1.0 / 42.0);

        if (scores.size() != 3
                || !scores.containsKey("P")
                || !scores.containsKey("HOSP")
                || !scores.containsKey("PAV1")) {
            throw new AssertionError("O mapa de scores esta incompleto");
        }

        if (Math.abs(scores.get("P") - scoreEsperadoP) > 0.000001
                || Math.abs(scores.get("HOSP") - 10.0) > 0.000001
                || Math.abs(scores.get("PAV1")) > 0.000001) {
            throw new AssertionError("Os scores calculados estao incorretos");
        }

        System.out.println("Score P: " + scores.get("P"));
        System.out.println("Score HOSP: " + scores.get("HOSP"));
        System.out.println("Score PAV1: " + scores.get("PAV1"));
        System.out.println("Teste de scores aprovado!");

        Sensor sensorInvalido = new Sensor("S_INVALIDO", "INVALIDO", 0.0, 30.0);

        sensorInvalido.getHistoricoMedicoes().add(
            new Medicao("11:00", "S_INVALIDO", 5.0, 25.0)
        );

        Vertice verticeInvalido = new Vertice();
        verticeInvalido.setId("INVALIDO");
        verticeInvalido.setSensor(sensorInvalido);

        boolean excecaoCapturada = false;

        try {
            analisador.calcularScoresPorVertice(
                Arrays.asList(verticeInvalido), "11:00"
            );
        } catch (IllegalArgumentException e) {
            excecaoCapturada = true;
            System.out.println("Erro identificado: " + e.getMessage());
        }

        if (!excecaoCapturada) {
            throw new AssertionError(
                "O analisador deveria rejeitar valores esperados invalidos"
            );
        }

        System.out.println("Teste de valores invalidos aprovado!");

    }
}

