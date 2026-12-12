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
        conferir(scoresPropagados, "PAV1", 10.0 * (9.0 / 18.0 + 1.0 / 42.0) * 0.50);
        conferir(scoresPropagados, "HOSP", 10.0 * (9.0 / 18.0 + 1.0 / 42.0) * 0.50);
        conferir(scoresPropagados, "PAV2",
                10.0 * (9.0 / 18.0 + 1.0 / 42.0) * 0.25);
        conferir(scoresPropagados, "JC", 5.0);
        conferir(scoresPropagados, "RU", 2.5);
        conferir(scoresPropagados, "REIT", 2.5);

        AlgoritmosGrafo algoritmos = new AlgoritmosGrafo();

        Set<String> regiaoHosp = algoritmos.buscarRegiaoAfetadaBFS(grafo, "HOSP");
        Set<String> regiaoEsperada = new LinkedHashSet<String>(
                Arrays.asList("HOSP", "JC", "RU", "REIT"));
        exigir(regiaoHosp.equals(regiaoEsperada),
                "BFS de HOSP deveria alcançar HOSP, JC, RU e REIT.");

        List<String> rotaReitoria =
                algoritmos.calcularMenorCaminhoDijkstra(grafo, "P", "REIT");
        List<String> rotaEsperada = Arrays.asList("P", "HOSP", "JC", "REIT");
        exigir(rotaReitoria.equals(rotaEsperada),
                "A rota mais curta de P ate REIT esta incorreta: " + rotaReitoria);

        double comprimentoRota = somarComprimento(grafo, rotaReitoria);
        exigir(Math.abs(comprimentoRota - 480.0) < 0.000001,
                "A rota P -> REIT deveria ter 480 metros.");

        // Confere que a semantica de propagacao preserva o ranking esperado
        // pela formula documentada na Parte 4: T3 fica ligeiramente acima de T6.
        double riscoT3 = 0.4 * Math.max(scoresDiretos.get("P"), scoresDiretos.get("HOSP"))
                + 0.3 * scoresPropagados.get("HOSP") + 0.3 * 2.5;
        double riscoT6 = 0.4 * Math.max(scoresDiretos.get("HOSP"), scoresDiretos.get("JC"))
                + 0.3 * scoresPropagados.get("JC");
        exigir(riscoT3 > riscoT6,
                "Com os dados simulados, T3 deve superar T6 no indice de risco.");

        System.out.println("TesteIntegracaoParte3 aprovado!");
        System.out.println("Vertices: " + grafo.getQuantidadeVertices());
        System.out.println("Arestas: " + grafo.getQuantidadeArestas());
        System.out.println("Scores propagados: " + scoresPropagados);
        System.out.println("Regiao a jusante de HOSP: " + regiaoHosp);
        System.out.println("Menor caminho P -> REIT: " + rotaReitoria
                + " (" + comprimentoRota + " m)");
        System.out.printf("Risco ilustrativo T3: %.4f | T6: %.4f%n", riscoT3, riscoT6);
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
