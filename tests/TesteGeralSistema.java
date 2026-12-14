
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

public class TesteGeralSistema {

    public static void main(String[] args) {

        System.out.println("================================================");
        System.out.println("          TESTE GERAL DO SISTEMA");
        System.out.println("================================================");

        try {
            // 1. Carregamento dos dados
            Path diretorioDados = args.length == 0
                    ? Paths.get("data")
                    : Paths.get(args[0]);

            LeitorCSV leitor = new LeitorCSV();

            LeitorCSV.DadosCarregados dados =
                    leitor.carregarDados(diretorioDados);

            List<Vertice> vertices = dados.getVertices();
            List<Aresta> arestas = dados.getArestas();

            verificar(!vertices.isEmpty(),
                    "Nenhum vertice foi carregado.");

            verificar(!arestas.isEmpty(),
                    "Nenhuma aresta foi carregada.");

            System.out.println("\n[1] CARREGAMENTO DOS DADOS");
            System.out.println("Vertices: " + vertices.size());
            System.out.println("Arestas: " + arestas.size());
            System.out.println("Sensores: " + dados.getSensores().size());
            System.out.println("Medicoes: " + dados.getMedicoes().size());

            System.out.println("Resultado: OK");

            // 2. Construção do grafo
            GrafoRedeAgua grafo = new GrafoRedeAgua();

            for (Vertice vertice : vertices) {
                grafo.adicionarVertice(vertice);
            }

            for (Aresta aresta : arestas) {
                grafo.adicionarAresta(aresta);
            }

            Map<String, Vertice> mapaVertices =
                    grafo.getTodosVertices();

            List<Aresta> arestasGrafo =
                    grafo.getTodasArestas();

            verificar(
                    grafo.getQuantidadeVertices() == vertices.size(),
                    "Quantidade de vertices inconsistente no grafo."
            );

            verificar(
                    grafo.getQuantidadeArestas() == arestas.size(),
                    "Quantidade de arestas inconsistente no grafo."
            );

            for (Aresta aresta : arestasGrafo) {
                verificar(
                        mapaVertices.containsKey(aresta.getOrigem())
                        && mapaVertices.containsKey(aresta.getDestino()),
                        "Aresta " + aresta.getId()
                        + " possui conexao com vertice inexistente."
                );
            }

            System.out.println("\n[2] CONSTRUCAO DO GRAFO");
            System.out.println("Vertices no grafo: "
                    + grafo.getQuantidadeVertices());
            System.out.println("Arestas no grafo: "
                    + grafo.getQuantidadeArestas());
            System.out.println("Conexoes verificadas: OK");

            // 3. Análise dos sensores
            AnalisadorSensores analisadorSensores =
                    new AnalisadorSensores();

            String horarioAnalise = "11:00";

            Map<String, Double> scoresDiretos =
                    analisadorSensores.calcularScoresPorVertice(
                            vertices,
                            horarioAnalise
                    );

            verificar(scoresDiretos != null,
                    "A analise dos sensores retornou null.");

            verificar(!scoresDiretos.isEmpty(),
                    "Nenhum score direto foi calculado.");

            validarScores(scoresDiretos, mapaVertices, "direto");

            System.out.println("\n[3] ANALISE DOS SENSORES");
            System.out.println("Horario: " + horarioAnalise);

            for (Map.Entry<String, Double> entrada
                    : scoresDiretos.entrySet()) {

                System.out.printf(
                        Locale.forLanguageTag("pt-BR"),
                        "Vertice: %-8s | Score: %.4f%n",
                        entrada.getKey(),
                        entrada.getValue()
                );
            }

            System.out.println("Resultado: OK");

            // 4. Propagação dos sinais
            PropagadorSinais propagador =
                    new PropagadorSinais();

            Map<String, Double> scoresPropagados =
                    propagador.propagarScores(
                            grafo,
                            scoresDiretos
                    );

            verificar(scoresPropagados != null,
                    "A propagacao retornou null.");

            verificar(!scoresPropagados.isEmpty(),
                    "Nenhum score foi propagado.");

            validarScores(
                    scoresPropagados,
                    mapaVertices,
                    "propagado"
            );

            System.out.println("\n[4] PROPAGACAO DOS SINAIS");

            for (Map.Entry<String, Double> entrada
                    : scoresPropagados.entrySet()) {

                System.out.printf(
                        Locale.forLanguageTag("pt-BR"),
                        "Vertice: %-8s | Score propagado: %.4f%n",
                        entrada.getKey(),
                        entrada.getValue()
                );
            }

            System.out.println("Resultado: OK");

            // 5. Análise dos trechos
            AnalisadorTrechos analisadorTrechos =
                    new AnalisadorTrechos();

            List<ResultadoTrecho> ranking =
                    analisadorTrechos.analisarTrechos(
                            arestasGrafo,
                            scoresDiretos,
                            scoresPropagados,
                            mapaVertices
                    );

            verificar(ranking != null,
                    "O analisador de trechos retornou null.");

            verificar(
                    ranking.size() == arestasGrafo.size(),
                    "Nem todos os trechos foram analisados."
            );

            System.out.println("\n[5] ANALISE DOS TRECHOS");
            System.out.println("Trechos analisados: "
                    + ranking.size());

            // 6. Exibição do ranking
            System.out.println("\n[6] RANKING DE INSPECAO");

            analisadorTrechos.exibirRanking(ranking);

            // 7. Validação dos resultados
            int normais = 0;
            int atencao = 0;
            int criticos = 0;

            for (ResultadoTrecho resultado : ranking) {

                verificar(resultado != null,
                        "Resultado de trecho nulo.");

                verificar(resultado.getAresta() != null,
                        "Resultado sem aresta associada.");

                double risco = resultado.getIndiceRisco();

                verificar(
                        Double.isFinite(risco)
                        && risco >= 0.0
                        && risco <= 10.0,
                        "Indice de risco invalido."
                );

                String classificacao =
                        resultado.getNivelAlerta();

                verificar(
                        classificacao != null
                        && !classificacao.trim().isEmpty(),
                        "Classificacao vazia."
                );

                verificar(
                        resultado.getJustificativa() != null
                        && !resultado.getJustificativa().trim().isEmpty(),
                        "Justificativa ausente."
                );

                String classificacaoEsperada;

                if (risco >= 7.0) {
                    classificacaoEsperada = "CRITICO";
                } else if (risco >= 4.0) {
                    classificacaoEsperada = "ATENCAO";
                } else {
                    classificacaoEsperada = "NORMAL";
                }

                verificar(
                        classificacao.equals(classificacaoEsperada),
                        "Classificacao incorreta no trecho "
                        + resultado.getAresta().getId()
                );

                switch (classificacao) {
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
                                + classificacao
                        );
                }
            }

            // 8. Verificação da ordenação
            for (int i = 1; i < ranking.size(); i++) {

                ResultadoTrecho anterior = ranking.get(i - 1);
                ResultadoTrecho atual = ranking.get(i);

                verificar(
                        anterior.getIndiceRisco()
                        >= atual.getIndiceRisco(),
                        "Ranking ordenado incorretamente."
                );

                if (Double.compare(
                        anterior.getIndiceRisco(),
                        atual.getIndiceRisco()) == 0) {

                    verificar(
                            anterior.getAresta().getId().compareTo(
                                    atual.getAresta().getId()) <= 0,
                            "Desempate por ID incorreto."
                    );
                }
            }

            // 9. Relatório final
            System.out.println("\n================================================");
            System.out.println("              RESULTADO GERAL");
            System.out.println("================================================");

            System.out.println("Trechos normais: " + normais);
            System.out.println("Trechos em atencao: " + atencao);
            System.out.println("Trechos criticos: " + criticos);

            System.out.println("Total de trechos: " + ranking.size());

            System.out.println("\nValidacoes realizadas:");
            System.out.println("- Carregamento dos arquivos: OK");
            System.out.println("- Construcao do grafo: OK");
            System.out.println("- Integridade das conexoes: OK");
            System.out.println("- Calculo dos scores: OK");
            System.out.println("- Propagacao dos sinais: OK");
            System.out.println("- Analise dos trechos: OK");
            System.out.println("- Classificacao dos riscos: OK");
            System.out.println("- Justificativas: OK");
            System.out.println("- Ordenacao do ranking: OK");

            System.out.println("\n================================================");
            System.out.println("       TESTE GERAL CONCLUIDO COM SUCESSO!");
            System.out.println("================================================");

        } catch (Exception e) {

            System.out.println("\n================================================");
            System.out.println("              FALHA NO SISTEMA");
            System.out.println("================================================");

            System.out.println("Erro: " + e.getMessage());

            e.printStackTrace();
        }
    }

    private static void validarScores(
            Map<String, Double> scores,
            Map<String, Vertice> vertices,
            String tipo) {

        for (Map.Entry<String, Double> entrada
                : scores.entrySet()) {

            verificar(
                    vertices.containsKey(entrada.getKey()),
                    "Score " + tipo
                    + " associado a vertice inexistente."
            );

            Double valor = entrada.getValue();

            verificar(
                    valor != null
                    && Double.isFinite(valor)
                    && valor >= 0.0
                    && valor <= 10.0,
                    "Score " + tipo + " invalido."
            );
        }
    }

    private static void verificar(
            boolean condicao,
            String mensagem) {

        if (!condicao) {
            throw new IllegalStateException(mensagem);
        }
    }
}
