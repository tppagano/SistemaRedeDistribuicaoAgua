
import java.nio.file.Paths;
import java.util.Map;

import io.LeitorCSV;
import service.AnalisadorSensores;

public class TesteIntegracaoSensores {

    public static void main(String[] args) throws Exception {

        LeitorCSV leitor = new LeitorCSV();

        LeitorCSV.DadosCarregados dados = leitor.carregarDados(
            Paths.get("data")
        );

        AnalisadorSensores analisador = new AnalisadorSensores();

        Map<String, Double> scores = analisador.calcularScoresPorVertice(
            dados.getVertices(),
            "11:00"
        );

        double scoreEsperadoP = 10.0 * (9.0 / 18.0 + 1.0 / 42.0);

        if (scores.size() != 9
                || !scores.containsKey("P")
                || !scores.containsKey("HOSP")
                || !scores.containsKey("PAV1")) {
            throw new AssertionError("Os sensores nao foram carregados corretamente");
        }

        if (Math.abs(scores.get("P") - scoreEsperadoP) > 0.000001
                || Math.abs(scores.get("HOSP") - 10.0) > 0.000001
                || Math.abs(scores.get("PAV1")) > 0.000001) {
            throw new AssertionError("Os scores da integracao estao incorretos");
        }

        System.out.println("Quantidade de scores: " + scores.size());
        System.out.println("Score P: " + scores.get("P"));
        System.out.println("Score HOSP: " + scores.get("HOSP"));
        System.out.println("Score PAV1: " + scores.get("PAV1"));
        System.out.println("Teste de integracao aprovado!");
    }
}
