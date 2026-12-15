
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Locale;

import graph.GrafoRedeAgua;
import graph.PropagadorSinais;
import io.LeitorCSV;
import model.Aresta;
import model.ResultadoTrecho;
import model.Vertice;
import service.AnalisadorSensores;
import service.AnalisadorTrechos;

public class TesteAnalisadorTrechos {

    public static void main(String[] args) throws Exception {

        System.out.println("==========================================");
        System.out.println("     TESTE DO ANALISADOR DE TRECHOS");
        System.out.println("==========================================");

        // 1. Carregamento dos dados
        Path diretorioDados = args.length == 0
                ? Paths.get("data")
                : Paths.get(args[0]);

        LeitorCSV leitor = new LeitorCSV();

        LeitorCSV.DadosCarregados dados =
                leitor.carregarDados(diretorioDados);

        List<Vertice> vertices = dados.getVertices();
        List<Aresta> arestas = dados.getArestas();

        System.out.println("\n[ETAPA 1] CARREGAMENTO DOS DADOS");

        System.out.println("Vertices carregados: " + vertices.size());
        System.out.println("Arestas carregadas: " + arestas.size());
        System.out.println("Sensores carregados: " + dados.getSensores().size());
        System.out.println("Medicoes carregadas: " + dados.getMedicoes().size());

        // 2. Construção do grafo
        GrafoRedeAgua grafo = new GrafoRedeAgua();

        for (Vertice vertice : vertices) {
            grafo.adicionarVertice(vertice);
        }

        for (Aresta aresta : arestas) {
            grafo.adicionarAresta(aresta);
        }

        System.out.println("\n[ETAPA 2] CONSTRUCAO DO GRAFO");

        System.out.println("Vertices no grafo: "
                + grafo.getQuantidadeVertices());

        System.out.println("Arestas no grafo: "
                + grafo.getQuantidadeArestas());

        // 3. Análise dos sensores
        AnalisadorSensores analisadorSensores =
                new AnalisadorSensores();

        String horarioAnalise = "11:00";

        Map<String, Double> scoresDiretos =
                analisadorSensores.calcularScoresPorVertice(
                        vertices,
                        horarioAnalise
                );

        System.out.println("\n[ETAPA 3] SCORES DIRETOS DOS SENSORES");

        System.out.println("Horario analisado: " + horarioAnalise);

        for (Map.Entry<String, Double> entrada : scoresDiretos.entrySet()) {

            System.out.printf(
                    Locale.forLanguageTag("pt-BR"),
                    "Vertice: %-6s | Score: %.4f%n",
                    entrada.getKey(),
                    entrada.getValue()
            );
        }

        // 4. Propagação dos sinais
        PropagadorSinais propagador = new PropagadorSinais();

        Map<String, Double> scoresPropagados =
                propagador.propagarScores(
                        grafo,
                        scoresDiretos
                );

        System.out.println("\n[ETAPA 4] SCORES PROPAGADOS");

        for (Map.Entry<String, Double> entrada : scoresPropagados.entrySet()) {

            System.out.printf(
                    Locale.forLanguageTag("pt-BR"),
                    "Vertice: %-6s | Score propagado: %.4f%n",
                    entrada.getKey(),
                    entrada.getValue()
            );
        }

        // 5. Análise dos trechos
        AnalisadorTrechos analisadorTrechos =
                new AnalisadorTrechos();

        List<ResultadoTrecho> ranking =
                analisadorTrechos.analisarTrechos(
                        grafo.getTodasArestas(),
                        scoresDiretos,
                        scoresPropagados,
                        grafo.getTodosVertices()
                );

        System.out.println("\n[ETAPA 5] ANALISE DOS TRECHOS");

        System.out.println("Quantidade de trechos analisados: "
                + ranking.size());

        // 6. Exibição do ranking
        analisadorTrechos.exibirRanking(ranking);

        // 7. Resumo das classificações
        int normais = 0;
        int atencao = 0;
        int criticos = 0;

        for (ResultadoTrecho resultado : ranking) {

            switch (resultado.getNivelAlerta()) {

                case "NORMAL":
                    normais++;
                    break;

                case "ATENCAO":
                    atencao++;
                    break;

                case "CRITICO":
                    criticos++;
                    break;

                default:
                    throw new IllegalStateException(
                            "Classificacao desconhecida: "
                            + resultado.getNivelAlerta()
                    );
            }
        }

        System.out.println("\n==========================================");
        System.out.println("       RESUMO DA ANALISE");
        System.out.println("==========================================");

        System.out.println("Trechos normais: " + normais);
        System.out.println("Trechos em atencao: " + atencao);
        System.out.println("Trechos criticos: " + criticos);
        System.out.println("Total analisado: " + ranking.size());

        // 8. Validação do resultado
        if (ranking.size() != arestas.size()) {
            throw new AssertionError(
                    "Nem todos os trechos foram analisados."
            );
        }

        for (int i = 1; i < ranking.size(); i++) {

            if (ranking.get(i - 1).getIndiceRisco()
                    < ranking.get(i).getIndiceRisco()) {

                throw new AssertionError(
                        "O ranking nao esta ordenado corretamente."
                );
            }
        }

        if (ranking.isEmpty()
                || !ranking.get(0).getAresta().getId().equals("T7")) {

            throw new AssertionError(
                    "O trecho T7 deveria ocupar a primeira posicao "
                    + "com os dados simulados das 11:00."
            );
        }

        System.out.println("\n==========================================");
        System.out.println("     TESTE APROVADO COM SUCESSO!");
        System.out.println("==========================================");
    }
}
