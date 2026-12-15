import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import graph.AlgoritmosGrafo;
import graph.GrafoRedeAgua;
import graph.PropagadorSinais;
import io.LeitorCSV;
import model.Aresta;
import model.Vertice;
import service.AnalisadorSensores;

/** Integra Parte 1, Parte 2 e Parte 3 utilizando os CSVs reais do projeto. */
public class TesteIntegracaoParte3 {

    public static void main(String[] args) throws Exception {
        Path diretorioDados = args.length == 0 ? Paths.get("data") : Paths.get(args[0]);
        LeitorCSV.DadosCarregados dados = new LeitorCSV().carregarDados(diretorioDados);

        GrafoRedeAgua grafo = new GrafoRedeAgua();
        for (Vertice vertice : dados.getVertices()) {
            grafo.adicionarVertice(vertice);
        }
        for (Aresta aresta : dados.getArestas()) {
            grafo.adicionarAresta(aresta);
        }

        exigir(grafo.getQuantidadeVertices() == 9,
                "O grafo real deveria conter nove vertices.");
        exigir(grafo.getQuantidadeArestas() == 8,
                "O grafo real deveria conter oito arestas.");

        // Cenario normal: nao deve haver contribuicoes propagadas.
        AnalisadorSensores analisadorSensores = new AnalisadorSensores();
        Map<String, Double> scoresNormais = analisadorSensores.calcularScoresPorVertice(
                dados.getVertices(), "10:00");
        Map<String, Double> propagadosNormais =
                new PropagadorSinais().propagarScores(grafo, scoresNormais);
        for (Double score : propagadosNormais.values()) {
            exigir(Math.abs(score) < 0.000001,
                    "As leituras normais nao deveriam gerar propagacao.");
        }

        // Scores diretos fornecidos pelo AnalisadorSensores (Parte 2).
        Map<String, Double> scoresDiretos =
                analisadorSensores.calcularScoresPorVertice(dados.getVertices(), "11:00");

        // Scores propagados pela Parte 3, sem somar os scores diretos.
        Map<String, Double> scoresPropagados =
                new PropagadorSinais().propagarScores(grafo, scoresDiretos);

        conferir(scoresDiretos, "P", 10.0 * (9.0 / 18.0 + 1.0 / 42.0));
        conferir(scoresDiretos, "HOSP", 10.0);
        conferir(scoresPropagados, "P", 0.0);
        conferir(scoresPropagados, "PAV2",
                10.0 * (9.0 / 18.0 + 1.0 / 42.0) * 0.50);
        conferir(scoresPropagados, "JC",
                10.0 * (9.0 / 18.0 + 1.0 / 42.0) * 0.50);
        conferir(scoresPropagados, "ENG",
                10.0 * (9.0 / 18.0 + 1.0 / 42.0) * 0.25);
        conferir(scoresPropagados, "REIT",
                10.0 * (9.0 / 18.0 + 1.0 / 42.0) * 0.25);
        conferir(scoresPropagados, "PAV1",
                10.0 * (9.0 / 18.0 + 1.0 / 42.0) * 0.25);
        conferir(scoresPropagados, "HOSP",
                10.0 * (9.0 / 18.0 + 1.0 / 42.0) * 0.50);
        conferir(scoresPropagados, "RU", 5.0);
        conferir(scoresPropagados, "PAV3", 0.0);

        AlgoritmosGrafo algoritmos = new AlgoritmosGrafo();

        Set<String> regiaoHosp = algoritmos.buscarRegiaoAfetadaBFS(grafo, "HOSP");
        Set<String> regiaoEsperada = new LinkedHashSet<String>(
                Arrays.asList("HOSP", "RU"));
        exigir(regiaoHosp.equals(regiaoEsperada),
                "BFS de HOSP deveria alcancar HOSP e RU.");

        List<String> rotaReitoria =
                algoritmos.calcularMenorCaminhoDijkstra(grafo, "P", "REIT");
        List<String> rotaEsperada = Arrays.asList("P", "JC", "REIT");
        exigir(rotaReitoria.equals(rotaEsperada),
                "A rota mais curta de P ate REIT esta incorreta: " + rotaReitoria);

        double comprimentoRota = somarComprimento(grafo, rotaReitoria);
        exigir(Math.abs(comprimentoRota - 290.0) < 0.000001,
                "A rota P -> REIT deveria ter 290 metros.");

        // A anomalia no destino HOSP deve priorizar o trecho de entrada T7,
        // sem atribuir seu score direto ao trecho seguinte T8.
        double riscoT7 = 0.4 * scoresDiretos.get("HOSP")
                + 0.3 * scoresPropagados.get("HOSP") + 0.3 * 2.5;
        double riscoT8 = 0.4 * scoresDiretos.get("RU")
                + 0.3 * scoresPropagados.get("RU");
        exigir(riscoT7 > riscoT8,
                "A anomalia em HOSP deve priorizar T7 sobre o trecho seguinte T8.");

        System.out.println("TesteIntegracaoParte3 aprovado!");
        System.out.println("Vertices: " + grafo.getQuantidadeVertices());
        System.out.println("Arestas: " + grafo.getQuantidadeArestas());
        System.out.println("Scores propagados: " + scoresPropagados);
        System.out.println("Regiao a jusante de HOSP: " + regiaoHosp);
        System.out.println("Menor caminho P -> REIT: " + rotaReitoria
                + " (" + comprimentoRota + " m)");
        System.out.printf("Risco ilustrativo T7: %.4f | T8: %.4f%n", riscoT7, riscoT8);
    }

    private static double somarComprimento(GrafoRedeAgua grafo, List<String> caminho) {
        double total = 0.0;
        for (int i = 0; i < caminho.size() - 1; i++) {
            String origem = caminho.get(i);
            String destino = caminho.get(i + 1);
            boolean encontrou = false;
            for (Aresta aresta : grafo.getAdjacentes(origem)) {
                if (destino.equals(aresta.getDestino())) {
                    total += aresta.getComprimento();
                    encontrou = true;
                    break;
                }
            }
            exigir(encontrou, "Rota contem uma conexao inexistente: "
                    + origem + " -> " + destino);
        }
        return total;
    }

    private static void conferir(Map<String, Double> mapa, String id, double esperado) {
        Double atual = mapa.get(id);
        if (atual == null || Math.abs(atual - esperado) > 0.000001) {
            throw new AssertionError("Valor de " + id + " esperado: " + esperado
                    + "; encontrado: " + atual);
        }
    }

    private static void exigir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
