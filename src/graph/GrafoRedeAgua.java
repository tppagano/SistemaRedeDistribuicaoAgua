package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import model.Aresta;
import model.Vertice;

/**
 * Representa a rede de distribuicao de agua como um grafo direcionado e
 * ponderado, implementado com tabela hash e listas de adjacencia.
 *
 * A direcao de cada conexao segue a origem e o destino informados na Aresta.
 * O peso utilizado pelos algoritmos de caminho minimo e o comprimento da
 * tubulacao, em metros.
 */
public class GrafoRedeAgua {

    // Tabela hash: ID do vertice -> objeto Vertice.
    private final Map<String, Vertice> vertices;

    // Lista de adjacencia: ID de origem -> arestas que saem desse vertice.
    private final Map<String, List<Aresta>> adjacencias;

    // Lista geral para permitir percorrer todas as arestas do grafo.
    private final List<Aresta> todasArestas;

    // Indice auxiliar para impedir IDs de aresta duplicados.
    private final Map<String, Aresta> arestasPorId;

    public GrafoRedeAgua() {
        this.vertices = new HashMap<String, Vertice>();
        this.adjacencias = new HashMap<String, List<Aresta>>();
        this.todasArestas = new ArrayList<Aresta>();
        this.arestasPorId = new HashMap<String, Aresta>();
    }

    /** Adiciona um vertice e inicializa sua lista de adjacencia. */
    public void adicionarVertice(Vertice vertice) {
        Objects.requireNonNull(vertice, "O vertice nao pode ser nulo.");
        validarIdentificador(vertice.getId(), "vertice");

        if (vertices.containsKey(vertice.getId())) {
            throw new IllegalArgumentException(
                    "Ja existe um vertice com o ID " + vertice.getId() + ".");
        }

        vertices.put(vertice.getId(), vertice);
        adjacencias.put(vertice.getId(), new ArrayList<Aresta>());
    }

    /**
     * Adiciona uma aresta direcionada origem -> destino.
     * Os dois vertices precisam ter sido cadastrados previamente.
     */
    public void adicionarAresta(Aresta aresta) {
        Objects.requireNonNull(aresta, "A aresta nao pode ser nula.");
        validarIdentificador(aresta.getId(), "aresta");
        validarIdentificador(aresta.getOrigem(), "origem da aresta");
        validarIdentificador(aresta.getDestino(), "destino da aresta");

        if (arestasPorId.containsKey(aresta.getId())) {
            throw new IllegalArgumentException(
                    "Ja existe uma aresta com o ID " + aresta.getId() + ".");
        }
        if (!vertices.containsKey(aresta.getOrigem())) {
            throw new IllegalArgumentException(
                    "A origem " + aresta.getOrigem() + " nao existe no grafo.");
        }
        if (!vertices.containsKey(aresta.getDestino())) {
            throw new IllegalArgumentException(
                    "O destino " + aresta.getDestino() + " nao existe no grafo.");
        }
        if (!Double.isFinite(aresta.getComprimento()) || aresta.getComprimento() < 0.0) {
            throw new IllegalArgumentException(
                    "O comprimento da aresta " + aresta.getId()
                            + " deve ser um numero finito e nao negativo.");
        }

        adjacencias.get(aresta.getOrigem()).add(aresta);
        todasArestas.add(aresta);
        arestasPorId.put(aresta.getId(), aresta);
    }

    /**
     * Retorna as arestas que partem do vertice informado.
     * A lista retornada e somente para leitura.
     */
    public List<Aresta> getAdjacentes(String idVertice) {
        validarIdentificador(idVertice, "vertice");
        List<Aresta> lista = adjacencias.get(idVertice);
        if (lista == null) {
            throw new IllegalArgumentException(
                    "O vertice " + idVertice + " nao existe no grafo.");
        }
        return Collections.unmodifiableList(lista);
    }

    /** Retorna a tabela de vertices somente para leitura. */
    public Map<String, Vertice> getTodosVertices() {
        return Collections.unmodifiableMap(vertices);
    }

    /** Retorna todas as arestas, na ordem em que foram adicionadas. */
    public List<Aresta> getTodasArestas() {
        return Collections.unmodifiableList(todasArestas);
    }

    /** Busca um vertice pelo ID. Retorna null se ele nao existir. */
    public Vertice getVertice(String idVertice) {
        validarIdentificador(idVertice, "vertice");
        return vertices.get(idVertice);
    }

    /** Informa se o grafo contem o vertice indicado. */
    public boolean contemVertice(String idVertice) {
        return idVertice != null && vertices.containsKey(idVertice);
    }

    /** Quantidade de vertices cadastrados. */
    public int getQuantidadeVertices() {
        return vertices.size();
    }

    /** Quantidade de arestas cadastradas. */
    public int getQuantidadeArestas() {
        return todasArestas.size();
    }

    private void validarIdentificador(String id, String tipo) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "O identificador de " + tipo + " nao pode ser vazio.");
        }
    }
}
