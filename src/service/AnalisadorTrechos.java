
package service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;

import model.Aresta;
import model.ResultadoTrecho;
import model.Vertice;

public class AnalisadorTrechos {

    private static final double PESO_SENSORES = 0.4;
    private static final double PESO_PROPAGACAO = 0.3;
    private static final double PESO_HISTORICO = 0.3;

    private static final double LIMITE_ATENCAO = 4.0;
    private static final double LIMITE_CRITICO = 7.0;
    private static final double SCORE_MAXIMO = 10.0;

    public List<ResultadoTrecho> analisarTrechos(
            List<Aresta> arestas,
            Map<String, Double> scoresDiretos,
            Map<String, Double> scoresPropagados,
            Map<String, Vertice> vertices) {

        if (arestas == null || scoresDiretos == null
                || scoresPropagados == null || vertices == null) {
            throw new IllegalArgumentException(
                    "Os dados da analise nao podem ser nulos.");
        }

        validarScores(scoresDiretos, vertices, "direto");
        validarScores(scoresPropagados, vertices, "propagado");

        PriorityQueue<ResultadoTrecho> fila =
                new PriorityQueue<>(
                        Comparator.comparingDouble(
                                ResultadoTrecho::getIndiceRisco)
                                .reversed()
                                .thenComparing(
                                        r -> r.getAresta().getId())
                );

        for (Aresta aresta : arestas) {

            validarAresta(aresta, vertices);

            String origem = aresta.getOrigem();
            String destino = aresta.getDestino();

            double scoreOrigem =
                    scoresDiretos.getOrDefault(origem, 0.0);

            double scoreDestino =
                    scoresDiretos.getOrDefault(destino, 0.0);

            double scorePropagado =
                    scoresPropagados.getOrDefault(destino, 0.0);

            int historico = aresta.getHistoricoVazamentos();

            double scoreHistorico =
                    Math.min(historico * 2.5, SCORE_MAXIMO);

            double indiceRisco = calcularIndiceRisco(
                    scoreOrigem,
                    scoreDestino,
                    scorePropagado,
                    scoreHistorico
            );

            String nivelAlerta =
                    classificarRisco(indiceRisco);

            String justificativa = gerarJustificativa(
                    aresta,
                    indiceRisco,
                    nivelAlerta,
                    scoreOrigem,
                    scoreDestino,
                    scorePropagado,
                    scoreHistorico,
                    vertices
            );

            ResultadoTrecho resultado =
                    new ResultadoTrecho(
                            aresta,
                            indiceRisco,
                            nivelAlerta,
                            justificativa
                    );

            fila.offer(resultado);
        }

        List<ResultadoTrecho> ranking = new ArrayList<>();

        while (!fila.isEmpty()) {
            ranking.add(fila.poll());
        }

        return ranking;
    }

    private double calcularIndiceRisco(
            double scoreOrigem,
            double scoreDestino,
            double scorePropagado,
            double scoreHistorico) {

        return PESO_SENSORES
                * Math.max(scoreOrigem, scoreDestino)
                + PESO_PROPAGACAO * scorePropagado
                + PESO_HISTORICO * scoreHistorico;
    }

    private void validarAresta(
            Aresta aresta,
            Map<String, Vertice> vertices) {

        if (aresta == null) {
            throw new IllegalArgumentException(
                    "A lista contem uma aresta nula.");
        }

        if (aresta.getId() == null
                || aresta.getId().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "A aresta possui identificador vazio.");
        }

        if (aresta.getOrigem() == null
                || aresta.getDestino() == null) {
            throw new IllegalArgumentException(
                    "A aresta possui origem ou destino nulo.");
        }

        if (!vertices.containsKey(aresta.getOrigem())
                || !vertices.containsKey(aresta.getDestino())) {
            throw new IllegalArgumentException(
                    "A aresta " + aresta.getId()
                    + " referencia vertice inexistente.");
        }

        if (aresta.getHistoricoVazamentos() < 0) {
            throw new IllegalArgumentException(
                    "Historico de vazamentos negativo na aresta "
                    + aresta.getId());
        }
    }

    private void validarScores(
            Map<String, Double> scores,
            Map<String, Vertice> vertices,
            String tipoScore) {

        for (Map.Entry<String, Double> entrada : scores.entrySet()) {

            String idVertice = entrada.getKey();
            Double score = entrada.getValue();

            if (idVertice == null
                    || !vertices.containsKey(idVertice)) {
                throw new IllegalArgumentException(
                        "Score " + tipoScore
                        + " referencia vertice inexistente: "
                        + idVertice);
            }

            if (score == null
                    || !Double.isFinite(score)
                    || score < 0.0
                    || score > SCORE_MAXIMO) {
                throw new IllegalArgumentException(
                        "Score " + tipoScore
                        + " invalido para " + idVertice
                        + ": deve estar entre 0 e 10.");
            }
        }
    }

    private String classificarRisco(double indiceRisco) {

        if (indiceRisco >= LIMITE_CRITICO) {
            return "CRITICO";
        }

        if (indiceRisco >= LIMITE_ATENCAO) {
            return "ATENCAO";
        }

        return "NORMAL";
    }

    private String gerarJustificativa(
            Aresta aresta,
            double indiceRisco,
            String nivelAlerta,
            double scoreOrigem,
            double scoreDestino,
            double scorePropagado,
            double scoreHistorico,
            Map<String, Vertice> vertices) {

        Vertice verticeOrigem =
                vertices.get(aresta.getOrigem());

        Vertice verticeDestino =
                vertices.get(aresta.getDestino());

        String nomeOrigem =
                nomeOuId(verticeOrigem, aresta.getOrigem());

        String nomeDestino =
                nomeOuId(verticeDestino, aresta.getDestino());

        double contribuicaoSensores =
                PESO_SENSORES
                * Math.max(scoreOrigem, scoreDestino);

        double contribuicaoPropagacao =
                PESO_PROPAGACAO * scorePropagado;

        double contribuicaoHistorico =
                PESO_HISTORICO * scoreHistorico;

        StringBuilder texto = new StringBuilder();

        texto.append("Trecho ")
                .append(aresta.getId())
                .append(" (")
                .append(nomeOrigem)
                .append(" -> ")
                .append(nomeDestino)
                .append(") | Risco: ")
                .append(String.format(
                        Locale.forLanguageTag("pt-BR"),
                        "%.2f", indiceRisco))
                .append(" [")
                .append(nivelAlerta)
                .append("] - ");

        texto.append("Sensores: ")
                .append(String.format(
                        Locale.forLanguageTag("pt-BR"),
                        "%.2f", contribuicaoSensores));

        texto.append("; propagacao: ")
                .append(String.format(
                        Locale.forLanguageTag("pt-BR"),
                        "%.2f", contribuicaoPropagacao));

        texto.append("; historico: ")
                .append(String.format(
                        Locale.forLanguageTag("pt-BR"),
                        "%.2f", contribuicaoHistorico));

        texto.append(" (")
                .append(aresta.getHistoricoVazamentos())
                .append(" vazamento(s) anterior(es)). ");

        if (nivelAlerta.equals("CRITICO")) {
            texto.append(
                    "Priorizar a inspecao tecnica deste trecho.");

        } else if (nivelAlerta.equals("ATENCAO")) {
            texto.append(
                    "Recomenda-se monitoramento e avaliacao tecnica.");

        } else {
            texto.append(
                    "Sem indicios suficientes para priorizar "
                    + "a inspecao neste momento.");
        }

        return texto.toString();
    }

    private String nomeOuId(Vertice vertice, String id) {

        if (vertice == null
                || vertice.getNome() == null
                || vertice.getNome().trim().isEmpty()) {
            return id;
        }

        return vertice.getNome();
    }

    public void exibirRanking(List<ResultadoTrecho> ranking) {

        if (ranking == null) {
            throw new IllegalArgumentException(
                    "O ranking nao pode ser nulo.");
        }

        System.out.println("\n===== RANKING DE INSPECAO =====");

        int posicao = 1;

        for (ResultadoTrecho resultado : ranking) {

            System.out.println("\n" + posicao + "º lugar");

            System.out.println(
                    "Trecho: " + resultado.getAresta().getId());

            System.out.printf(
                    Locale.forLanguageTag("pt-BR"),
                    "Indice de risco: %.2f/10%n",
                    resultado.getIndiceRisco());

            System.out.println(
                    "Classificacao: " + resultado.getNivelAlerta());

            System.out.println(
                    "Justificativa: " + resultado.getJustificativa());

            posicao++;
        }
    }
}
