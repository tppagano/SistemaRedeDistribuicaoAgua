package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

import model.Aresta;

/** Implementa algoritmos de busca e caminho minimo sobre a rede direcionada. */
public class AlgoritmosGrafo {

    /**
     * Busca em largura (BFS) a regiao alcancavel a jusante de uma anomalia.
     * A busca respeita a direcao das arestas e inclui a origem no conjunto.
     *
     * Complexidade: O(V + E) no subgrafo alcancavel a partir da origem.
     */
    public Set<String> buscarRegiaoAfetadaBFS(
            GrafoRedeAgua grafo, String idOrigemAnomalia) {

        validarOrigem(grafo, idOrigemAnomalia);

        Set<String> visitados = new LinkedHashSet<String>();
        Queue<String> fila = new LinkedList<String>();

        visitados.add(idOrigemAnomalia);
        fila.add(idOrigemAnomalia);

        while (!fila.isEmpty()) {
            String atual = fila.poll();

            for (Aresta aresta : grafo.getAdjacentes(atual)) {
                String proximo = aresta.getDestino();
                if (visitados.add(proximo)) {
                    fila.add(proximo);
                }
            }
        }

        return visitados;
    }

    /**
     * Calcula o caminho de menor comprimento entre dois vertices usando
     * Dijkstra e uma PriorityQueue.
     *
     * Retorna os IDs em ordem, incluindo origem e destino. Retorna uma lista
     * vazia quando nao existe caminho direcionado entre os dois vertices.
     *
     * Complexidade: O((V + E) log V), usando lista de adjacencia e fila de
     * prioridade binaria.
     */
    public List<String> calcularMenorCaminhoDijkstra(
            GrafoRedeAgua grafo, String idOrigem, String idDestino) {

        Objects.requireNonNull(grafo, "O grafo nao pode ser nulo.");
        validarVerticeExistente(grafo, idOrigem, "origem");
        validarVerticeExistente(grafo, idDestino, "destino");

        if (idOrigem.equals(idDestino)) {
            return Collections.singletonList(idOrigem);
        }

        Map<String, Double> distancias = new HashMap<String, Double>();
        Map<String, String> predecessores = new HashMap<String, String>();

        Comparator<NoCaminho> comparador = new Comparator<NoCaminho>() {
            @Override
            public int compare(NoCaminho primeiro, NoCaminho segundo) {
                int comparacaoDistancia = Double.compare(
                        primeiro.distancia, segundo.distancia);
                if (comparacaoDistancia != 0) {
                    return comparacaoDistancia;
                }
                return primeiro.idVertice.compareTo(segundo.idVertice);
            }
        };

        PriorityQueue<NoCaminho> fila = new PriorityQueue<NoCaminho>(comparador);

        for (String id : grafo.getTodosVertices().keySet()) {
            distancias.put(id, Double.POSITIVE_INFINITY);
        }
        distancias.put(idOrigem, 0.0);
        fila.add(new NoCaminho(idOrigem, 0.0));

        while (!fila.isEmpty()) {
            NoCaminho atual = fila.poll();
            double melhorDistanciaConhecida = distancias.get(atual.idVertice);

            // Descarta entradas antigas que ficaram na fila apos uma melhora.
            if (Double.compare(atual.distancia, melhorDistanciaConhecida) > 0) {
                continue;
            }

            if (atual.idVertice.equals(idDestino)) {
                break;
            }

            for (Aresta aresta : grafo.getAdjacentes(atual.idVertice)) {
                String vizinho = aresta.getDestino();
                double novaDistancia = atual.distancia + aresta.getComprimento();

                if (Double.compare(novaDistancia, distancias.get(vizinho)) < 0) {
                    distancias.put(vizinho, novaDistancia);
                    predecessores.put(vizinho, atual.idVertice);
                    fila.add(new NoCaminho(vizinho, novaDistancia));
                }
            }
        }

        if (Double.isInfinite(distancias.get(idDestino))) {
            return Collections.emptyList();
        }

        return reconstruirCaminho(predecessores, idOrigem, idDestino);
    }

    private List<String> reconstruirCaminho(
            Map<String, String> predecessores, String origem, String destino) {

        LinkedList<String> caminho = new LinkedList<String>();
        String atual = destino;
        caminho.addFirst(atual);

        while (!atual.equals(origem)) {
            atual = predecessores.get(atual);
            if (atual == null) {
                // Salvaguarda: um caminho incompleto nao deve ser apresentado.
                return Collections.emptyList();
            }
            caminho.addFirst(atual);
        }

        return new ArrayList<String>(caminho);
    }

    private void validarOrigem(GrafoRedeAgua grafo, String idOrigem) {
        validarVerticeExistente(grafo, idOrigem, "origem da busca");
    }

    private void validarVerticeExistente(
            GrafoRedeAgua grafo, String idVertice, String descricao) {
        Objects.requireNonNull(grafo, "O grafo nao pode ser nulo.");
        if (idVertice == null || idVertice.trim().isEmpty()) {
            throw new IllegalArgumentException("O ID da " + descricao + " nao pode ser vazio.");
        }
        if (!grafo.contemVertice(idVertice)) {
            throw new IllegalArgumentException(
                    "O vertice " + idVertice + " (" + descricao + ") nao existe no grafo.");
        }
    }

    private static class NoCaminho {
        private final String idVertice;
        private final double distancia;

        private NoCaminho(String idVertice, double distancia) {
            this.idVertice = idVertice;
            this.distancia = distancia;
        }
    }
}
