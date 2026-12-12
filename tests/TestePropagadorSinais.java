import java.util.HashMap;
import java.util.Map;

import graph.GrafoRedeAgua;
import graph.PropagadorSinais;
import model.Aresta;
import model.Vertice;

/** Testes de limiar, alcance, acumulacao e separacao dos scores diretos. */
public class TestePropagadorSinais {

    public static void main(String[] args) {
        GrafoRedeAgua grafo = new GrafoRedeAgua();
        String[] ids = {"A", "B", "C", "D", "X"};
        for (String id : ids) {
            grafo.adicionarVertice(new Vertice(id, id, "JUNCAO", 0, 0));
        }

        // Estrutura com dois caminhos para D e um ciclo de retorno para A.
        grafo.adicionarAresta(new Aresta("AB", "A", "B", 1, "PVC", 0));
        grafo.adicionarAresta(new Aresta("AX", "A", "X", 1, "PVC", 0));
        grafo.adicionarAresta(new Aresta("BC", "B", "C", 1, "PVC", 0));
        grafo.adicionarAresta(new Aresta("CD", "C", "D", 1, "PVC", 0));
        grafo.adicionarAresta(new Aresta("XD", "X", "D", 1, "PVC", 0));
        grafo.adicionarAresta(new Aresta("DA", "D", "A", 1, "PVC", 0));

        Map<String, Double> scoresDiretos = new HashMap<String, Double>();
        scoresDiretos.put("A", 8.0);
        scoresDiretos.put("B", 6.0);
        scoresDiretos.put("C", 3.0); // Igual ao limiar: nao propaga.
        scoresDiretos.put("D", 0.0);
        scoresDiretos.put("X", 0.0);

        Map<String, Double> propagados =
                new PropagadorSinais().propagarScores(grafo, scoresDiretos);

        exigir(propagados.size() == 5, "O resultado deve conter todos os vertices.");
        conferir(propagados, "A", 0.0); // A origem nao recebe sua propria contribuicao.
        conferir(propagados, "B", 4.0); // 50% de A.
        conferir(propagados, "X", 4.0); // 50% de A.
        conferir(propagados, "C", 3.0); // A para em B porque B tambem e anomalo.
        conferir(propagados, "D", 3.5); // 25% de B + 25% de A, sem duplicar A.

        // O metodo devolve apenas propagacao, nunca soma o score direto.
        exigir(propagados.get("B") != scoresDiretos.get("B"),
                "O mapa propagado nao deve conter os scores diretos.");

        esperarErro(new Acao() {
            @Override
            public void executar() {
                Map<String, Double> invalidos = new HashMap<String, Double>();
                invalidos.put("NAO_EXISTE", 8.0);
                new PropagadorSinais().propagarScores(grafo, invalidos);
            }
        }, "Deveria rejeitar um ID de vertice inexistente.");

        esperarErro(new Acao() {
            @Override
            public void executar() {
                Map<String, Double> invalidos = new HashMap<String, Double>();
                invalidos.put("A", 11.0);
                new PropagadorSinais().propagarScores(grafo, invalidos);
            }
        }, "Deveria rejeitar scores acima de 10.");

        System.out.println("TestePropagadorSinais aprovado!");
    }

    private static void conferir(Map<String, Double> mapa, String id, double esperado) {
        Double atual = mapa.get(id);
        if (atual == null || Math.abs(atual - esperado) > 0.000001) {
            throw new AssertionError("Score propagado de " + id + " deveria ser "
                    + esperado + ", mas foi " + atual + ".");
        }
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
