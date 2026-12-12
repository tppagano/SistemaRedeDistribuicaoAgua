package graph;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.TreeMap;

import model.Aresta;
import model.Vertice;

/**
 * Propaga scores de anomalia ao longo do sentido do fluxo da rede.
 *
 * O mapa retornado contem somente contribuicoes propagadas (nao inclui os
 * scores diretos). Uma origem com score > 3.0 envia 50% do seu score aos
 * vertices a um salto e 25% aos vertices a dois saltos.
 */
public class PropagadorSinais {

    public static final double LIMIAR_ANOMALIA = 3.0;
    public static final double FATOR_PRIMEIRO_SALTO = 0.50;
    public static final double FATOR_SEGUNDO_SALTO = 0.25;
    public static final double SCORE_MAXIMO = 10.0;
    private static final int ALCANCE_MAXIMO = 2;

    /**
     * Calcula as contribuicoes propagadas para todos os vertices do grafo.
     *
     * Regras adotadas:
     * - somente scores diretos estritamente maiores que 3.0 geram propagacao;
     * - a propagacao segue as arestas no sentido origem -> destino;
     * - cada fonte contribui uma vez por destino, usando o menor numero de
     *   saltos (1 ou 2), mesmo que existam caminhos alternativos;
     * - um vertice que tambem possui anomalia direta recebe a contribuicao,
     *   mas interrompe a propagacao daquela fonte; ele propaga seu proprio
     *   sinal separadamente, evitando duplicar a mesma cadeia de influencia;
     * - fontes diferentes podem contribuir para o mesmo destino;
     * - a soma acumulada e limitada a 10.0;
     * - o proprio vertice de origem nao recebe sua propria contribuicao.
     *
     * Complexidade: no pior caso O(A * (V + E)), sendo A a quantidade de
     * vertices que ultrapassam o limiar. Como a busca para em dois saltos,
     * na pratica cada origem visita apenas sua vizinhanca de primeiro e
     * segundo nivel.
     */
    public Map<String, Double> propagarScores(
            GrafoRedeAgua grafo, Map<String, Double> scoresIniciais) {

        Objects.requireNonNull(grafo, "O grafo nao pode ser nulo.");
        Objects.requireNonNull(scoresIniciais, "O mapa de scores iniciais nao pode ser nulo.");

        validarScores(grafo, scoresIniciais);

        // Inicializa todos os vertices com zero. Assim, quem consome o mapa
        // pode consultar qualquer vertice sem depender de null.
        Map<String, Double> scoresPropagados = new LinkedHashMap<String, Double>();
        Map<String, Vertice> verticesOrdenados =
                new TreeMap<String, Vertice>(grafo.getTodosVertices());
        for (String idVertice : verticesOrdenados.keySet()) {
            scoresPropagados.put(idVertice, 0.0);
        }

        // TreeMap torna a ordem de processamento reproduzivel, independente
        // da implementacao de Map usada pelo chamador.
        Map<String, Double> scoresOrdenados = new TreeMap<String, Double>(scoresIniciais);

        for (Map.Entry<String, Double> entrada : scoresOrdenados.entrySet()) {
            String idOrigem = entrada.getKey();
            double scoreOrigem = entrada.getValue();

            if (scoreOrigem > LIMIAR_ANOMALIA) {
                propagarUmaOrigem(
                        grafo, idOrigem, scoreOrigem,
                        scoresIniciais, scoresPropagados);
            }
        }

        return scoresPropagados;
    }

    private void propagarUmaOrigem(
            GrafoRedeAgua grafo,
            String idOrigem,
            double scoreOrigem,
            Map<String, Double> scoresDiretos,
            Map<String, Double> scoresPropagados) {

        Queue<Passo> fila = new ArrayDeque<Passo>();
        Map<String, Integer> menorSalto = new HashMap<String, Integer>();

        menorSalto.put(idOrigem, 0);
        fila.add(new Passo(idOrigem, 0));

        while (!fila.isEmpty()) {
            Passo atual = fila.poll();

            if (atual.salto >= ALCANCE_MAXIMO) {
                continue;
            }

            for (Aresta aresta : grafo.getAdjacentes(atual.idVertice)) {
                String idDestino = aresta.getDestino();
                int novoSalto = atual.salto + 1;

                // O BFS garante que o primeiro acesso seja pelo menor salto.
                // Isso evita contar duas vezes a mesma fonte em caminhos alternativos.
                if (menorSalto.containsKey(idDestino)) {
                    continue;
                }

                menorSalto.put(idDestino, novoSalto);

                double fator = novoSalto == 1
                        ? FATOR_PRIMEIRO_SALTO
                        : FATOR_SEGUNDO_SALTO;
                double contribuicao = scoreOrigem * fator;

                double acumulado = scoresPropagados.get(idDestino) + contribuicao;
                scoresPropagados.put(idDestino, Math.min(acumulado, SCORE_MAXIMO));

                // Se o destino ja possui anomalia direta, ele recebeu a
                // contribuicao desta fonte, mas sua propria anomalia deve ser
                // tratada como uma nova origem. Nao atravessamos esse ponto.
                Double scoreDiretoDestino = scoresDiretos.get(idDestino);
                boolean destinoTambemAnomalo = scoreDiretoDestino != null
                        && scoreDiretoDestino > LIMIAR_ANOMALIA;

                if (novoSalto < ALCANCE_MAXIMO && !destinoTambemAnomalo) {
                    fila.add(new Passo(idDestino, novoSalto));
                }
            }
        }
    }

    private void validarScores(
            GrafoRedeAgua grafo, Map<String, Double> scoresIniciais) {
        for (Map.Entry<String, Double> entrada : scoresIniciais.entrySet()) {
            String idVertice = entrada.getKey();
            Double score = entrada.getValue();

            if (idVertice == null || !grafo.contemVertice(idVertice)) {
                throw new IllegalArgumentException(
                        "O mapa de scores referencia um vertice inexistente: " + idVertice);
            }
            if (score == null || !Double.isFinite(score)
                    || score < 0.0 || score > SCORE_MAXIMO) {
                throw new IllegalArgumentException(
                        "Score invalido para o vertice " + idVertice
                                + ": deve estar entre 0.0 e 10.0.");
            }
        }
    }

    private static class Passo {
        private final String idVertice;
        private final int salto;

        private Passo(String idVertice, int salto) {
            this.idVertice = idVertice;
            this.salto = salto;
        }
    }
}
