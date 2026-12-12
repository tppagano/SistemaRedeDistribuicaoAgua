import graph.GrafoRedeAgua;
import model.Aresta;
import model.Vertice;

/** Testes basicos da estrutura de dados GrafoRedeAgua. */
public class TesteGrafoRedeAgua {

    public static void main(String[] args) {
        GrafoRedeAgua grafo = new GrafoRedeAgua();
        grafo.adicionarVertice(new Vertice("A", "Vertice A", "RESERVATORIO", 0, 0));
        grafo.adicionarVertice(new Vertice("B", "Vertice B", "CONSUMO", 10, 0));
        grafo.adicionarVertice(new Vertice("C", "Vertice C", "CONSUMO", 20, 0));

        grafo.adicionarAresta(new Aresta("T1", "A", "B", 12.5, "PVC", 0));
        grafo.adicionarAresta(new Aresta("T2", "B", "C", 8.0, "PEAD", 1));

        exigir(grafo.getQuantidadeVertices() == 3, "Deveria haver tres vertices.");
        exigir(grafo.getQuantidadeArestas() == 2, "Deveria haver duas arestas.");
        exigir(grafo.getTodosVertices().containsKey("B"), "Vertice B nao foi armazenado.");
        exigir(grafo.getAdjacentes("A").size() == 1, "A deveria ter uma saida.");
        exigir("B".equals(grafo.getAdjacentes("A").get(0).getDestino()),
                "A aresta de A deveria apontar para B.");
        exigir(grafo.getAdjacentes("C").isEmpty(), "C nao possui arestas de saida.");

        // Arestas sao direcionadas: nao deve existir conexao de volta automatica.
        exigir(grafo.getAdjacentes("B").size() == 1, "B deve possuir somente sua aresta de saida.");

        esperarErro(new Acao() {
            @Override
            public void executar() {
                grafo.adicionarVertice(new Vertice("A", "Duplicado", "JUNCAO", 0, 0));
            }
        }, "O grafo deveria rejeitar vertices duplicados.");

        esperarErro(new Acao() {
            @Override
            public void executar() {
                grafo.adicionarAresta(new Aresta("T3", "A", "INEXISTENTE", 1, "PVC", 0));
            }
        }, "O grafo deveria rejeitar arestas com destino inexistente.");

        esperarErro(new Acao() {
            @Override
            public void executar() {
                grafo.adicionarAresta(new Aresta("T4", "A", "C", -1, "PVC", 0));
            }
        }, "O grafo deveria rejeitar pesos negativos.");

        System.out.println("TesteGrafoRedeAgua aprovado!");
    }

    private static void exigir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    private static void esperarErro(Acao acao, String mensagem) {
        try {
            acao.executar();
            throw new AssertionError(mensagem);
        } catch (IllegalArgumentException esperado) {
            // Comportamento esperado.
        }
    }

    private interface Acao {
        void executar();
    }
}
