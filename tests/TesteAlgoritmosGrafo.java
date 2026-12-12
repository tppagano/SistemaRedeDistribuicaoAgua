import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import graph.AlgoritmosGrafo;
import graph.GrafoRedeAgua;
import model.Aresta;
import model.Vertice;

/** Testes de BFS e Dijkstra, incluindo respeito a direcao e pesos. */
public class TesteAlgoritmosGrafo {

    public static void main(String[] args) {
        GrafoRedeAgua grafo = montarGrafoDeTeste();
        AlgoritmosGrafo algoritmos = new AlgoritmosGrafo();

        Set<String> regiao = algoritmos.buscarRegiaoAfetadaBFS(grafo, "A");
        Set<String> regiaoEsperada = new LinkedHashSet<String>(
                Arrays.asList("A", "B", "C", "D"));
        exigir(regiao.equals(regiaoEsperada),
                "BFS deveria visitar A, B, C e D, respeitando as direcoes.");

        Set<String> regiaoB = algoritmos.buscarRegiaoAfetadaBFS(grafo, "B");
        exigir(regiaoB.equals(new LinkedHashSet<String>(Arrays.asList("B", "D"))),
                "A busca a partir de B nao deve retornar A nem C.");

        List<String> caminho = algoritmos.calcularMenorCaminhoDijkstra(grafo, "A", "D");
        List<String> caminhoEsperado = Arrays.asList("A", "C", "B", "D");
        exigir(caminho.equals(caminhoEsperado),
                "Dijkstra deveria escolher A -> C -> B -> D.");

        // A -> C (2) + C -> B (1) + B -> D (2) = 5.
        double distancia = calcularDistancia(grafo, caminho);
        exigir(Math.abs(distancia - 5.0) < 0.000001,
                "O menor caminho deveria ter comprimento total 5.0.");

        List<String> semCaminho = algoritmos.calcularMenorCaminhoDijkstra(grafo, "A", "E");
        exigir(semCaminho.isEmpty(), "Deveria retornar lista vazia quando nao ha caminho.");

        List<String> mesmaOrigemDestino =
                algoritmos.calcularMenorCaminhoDijkstra(grafo, "A", "A");
        exigir(mesmaOrigemDestino.equals(Arrays.asList("A")),
                "Origem igual ao destino deve retornar apenas esse vertice.");

        System.out.println("TesteAlgoritmosGrafo aprovado!");
    }

    private static GrafoRedeAgua montarGrafoDeTeste() {
        GrafoRedeAgua grafo = new GrafoRedeAgua();
        String[] ids = {"A", "B", "C", "D", "E"};
        for (String id : ids) {
            grafo.adicionarVertice(new Vertice(id, id, "JUNCAO", 0, 0));
        }

        grafo.adicionarAresta(new Aresta("AB", "A", "B", 10.0, "PVC", 0));
        grafo.adicionarAresta(new Aresta("AC", "A", "C", 2.0, "PVC", 0));
        grafo.adicionarAresta(new Aresta("CB", "C", "B", 1.0, "PVC", 0));
        grafo.adicionarAresta(new Aresta("BD", "B", "D", 2.0, "PVC", 0));
        grafo.adicionarAresta(new Aresta("CD", "C", "D", 20.0, "PVC", 0));
        return grafo;
    }

    private static double calcularDistancia(GrafoRedeAgua grafo, List<String> caminho) {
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
            exigir(encontrou, "O caminho retornado usa uma aresta inexistente.");
        }
        return total;
    }

    private static void exigir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
