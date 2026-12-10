package io;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.Aresta;
import model.Medicao;
import model.Sensor;
import model.Vertice;

public class LeitorCSV {
    public DadosCarregados carregarDados(Path diretorio) throws IOException {
        List<Vertice> vertices = lerVertices(diretorio.resolve("vertices.csv"));
        List<Aresta> arestas = lerArestas(diretorio.resolve("arestas.csv"));
        List<Sensor> sensores = lerSensores(diretorio.resolve("sensores.csv"), vertices);
        List<Medicao> medicoes = lerMedicoes(
                diretorio.resolve("leituras_simuladas.csv"), sensores);

        validarExtremidadesArestas(arestas, vertices);
        return new DadosCarregados(vertices, arestas, sensores, medicoes);
    }

    public List<Vertice> lerVertices(Path arquivo) throws IOException {
        List<Vertice> vertices = new ArrayList<Vertice>();
        Map<String, Vertice> verticesPorId = new HashMap<String, Vertice>();

        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            int numeroLinha = 0;
            while ((linha = leitor.readLine()) != null) {
                numeroLinha++;
                if (ignorarLinha(linha, numeroLinha)) {
                    continue;
                }
                String[] campos = separarCampos(linha, 5, arquivo, numeroLinha);
                Vertice vertice = new Vertice(
                        campos[0], campos[1], campos[2],
                        lerInteiro(campos[3], arquivo, numeroLinha),
                        lerInteiro(campos[4], arquivo, numeroLinha));
                exigirUnico(verticesPorId, vertice.getId(), arquivo, numeroLinha);
                verticesPorId.put(vertice.getId(), vertice);
                vertices.add(vertice);
            }
        }
        return vertices;
    }

    public List<Aresta> lerArestas(Path arquivo) throws IOException {
        List<Aresta> arestas = new ArrayList<Aresta>();
        Map<String, Aresta> arestasPorId = new HashMap<String, Aresta>();

        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            int numeroLinha = 0;
            while ((linha = leitor.readLine()) != null) {
                numeroLinha++;
                if (ignorarLinha(linha, numeroLinha)) {
                    continue;
                }
                String[] campos = separarCampos(linha, 6, arquivo, numeroLinha);
                Aresta aresta = new Aresta(
                        campos[0], campos[1], campos[2],
                        lerDecimal(campos[3], arquivo, numeroLinha), campos[4],
                        lerInteiro(campos[5], arquivo, numeroLinha));
                exigirUnico(arestasPorId, aresta.getId(), arquivo, numeroLinha);
                arestasPorId.put(aresta.getId(), aresta);
                arestas.add(aresta);
            }
        }
        return arestas;
    }

    public List<Sensor> lerSensores(Path arquivo, List<Vertice> vertices)
            throws IOException {
        List<Sensor> sensores = new ArrayList<Sensor>();
        Map<String, Sensor> sensoresPorId = new HashMap<String, Sensor>();
        Map<String, Vertice> verticesPorId = indexarVertices(vertices);

        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            int numeroLinha = 0;
            while ((linha = leitor.readLine()) != null) {
                numeroLinha++;
                if (ignorarLinha(linha, numeroLinha)) {
                    continue;
                }
                String[] campos = separarCampos(linha, 4, arquivo, numeroLinha);
                Sensor sensor = new Sensor(
                        campos[0], campos[1],
                        lerDecimal(campos[2], arquivo, numeroLinha),
                        lerDecimal(campos[3], arquivo, numeroLinha));
                exigirUnico(sensoresPorId, sensor.getIdSensor(), arquivo, numeroLinha);
                Vertice vertice = verticesPorId.get(sensor.getIdVertice());
                if (vertice == null) {
                    throw erroDados(arquivo, numeroLinha,
                            "vértice inexistente: " + sensor.getIdVertice());
                }
                if (vertice.getSensor() != null) {
                    throw erroDados(arquivo, numeroLinha,
                            "mais de um sensor associado ao vértice " + sensor.getIdVertice());
                }
                vertice.setSensor(sensor);
                sensoresPorId.put(sensor.getIdSensor(), sensor);
                sensores.add(sensor);
            }
        }
        return sensores;
    }

    public List<Medicao> lerMedicoes(Path arquivo, List<Sensor> sensores)
            throws IOException {
        List<Medicao> medicoes = new ArrayList<Medicao>();
        Map<String, Sensor> sensoresPorId = indexarSensores(sensores);

        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            int numeroLinha = 0;
            while ((linha = leitor.readLine()) != null) {
                numeroLinha++;
                if (ignorarLinha(linha, numeroLinha)) {
                    continue;
                }
                String[] campos = separarCampos(linha, 4, arquivo, numeroLinha);
                Medicao medicao = new Medicao(
                        campos[0], campos[1],
                        lerDecimal(campos[2], arquivo, numeroLinha),
                        lerDecimal(campos[3], arquivo, numeroLinha));
                Sensor sensor = sensoresPorId.get(medicao.getIdSensor());
                if (sensor == null) {
                    throw erroDados(arquivo, numeroLinha,
                            "sensor inexistente: " + medicao.getIdSensor());
                }
                sensor.getHistoricoMedicoes().add(medicao);
                medicoes.add(medicao);
            }
        }
        return medicoes;
    }

    private void validarExtremidadesArestas(List<Aresta> arestas, List<Vertice> vertices)
            throws IOException {
        Map<String, Vertice> verticesPorId = indexarVertices(vertices);
        for (Aresta aresta : arestas) {
            if (!verticesPorId.containsKey(aresta.getOrigem())) {
                throw new IOException("Aresta " + aresta.getId()
                        + " referencia origem inexistente: " + aresta.getOrigem());
            }
            if (!verticesPorId.containsKey(aresta.getDestino())) {
                throw new IOException("Aresta " + aresta.getId()
                        + " referencia destino inexistente: " + aresta.getDestino());
            }
        }
    }

    private Map<String, Vertice> indexarVertices(List<Vertice> vertices) {
        Map<String, Vertice> verticesPorId = new HashMap<String, Vertice>();
        for (Vertice vertice : vertices) {
            verticesPorId.put(vertice.getId(), vertice);
        }
        return verticesPorId;
    }

    private Map<String, Sensor> indexarSensores(List<Sensor> sensores) {
        Map<String, Sensor> sensoresPorId = new HashMap<String, Sensor>();
        for (Sensor sensor : sensores) {
            sensoresPorId.put(sensor.getIdSensor(), sensor);
        }
        return sensoresPorId;
    }

    private String[] separarCampos(String linha, int quantidadeEsperada, Path arquivo,
                                   int numeroLinha) throws IOException {
        String[] campos = linha.split(";");
        if (campos.length != quantidadeEsperada) {
            throw erroDados(arquivo, numeroLinha, "esperados " + quantidadeEsperada
                    + " campos, encontrados " + campos.length);
        }
        for (int indice = 0; indice < campos.length; indice++) {
            campos[indice] = campos[indice].trim();
        }
        return campos;
    }

    private boolean ignorarLinha(String linha, int numeroLinha) {
        return linha.trim().isEmpty() || numeroLinha == 1;
    }

    private int lerInteiro(String valor, Path arquivo, int numeroLinha) throws IOException {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException excecao) {
            throw erroDados(arquivo, numeroLinha, "inteiro inválido: " + valor, excecao);
        }
    }

    private double lerDecimal(String valor, Path arquivo, int numeroLinha) throws IOException {
        try {
            return Double.parseDouble(valor);
        } catch (NumberFormatException excecao) {
            throw erroDados(arquivo, numeroLinha, "número inválido: " + valor, excecao);
        }
    }

    private <T> void exigirUnico(Map<String, T> indice, String id, Path arquivo,
                                 int numeroLinha) throws IOException {
        if (indice.containsKey(id)) {
            throw erroDados(arquivo, numeroLinha, "identificador duplicado: " + id);
        }
    }

    private IOException erroDados(Path arquivo, int numeroLinha, String mensagem) {
        return new IOException(arquivo + ":" + numeroLinha + ": " + mensagem);
    }

    private IOException erroDados(Path arquivo, int numeroLinha, String mensagem,
                                  Exception causa) {
        return new IOException(arquivo + ":" + numeroLinha + ": " + mensagem, causa);
    }

    public static class DadosCarregados {
        private final List<Vertice> vertices;
        private final List<Aresta> arestas;
        private final List<Sensor> sensores;
        private final List<Medicao> medicoes;

        private DadosCarregados(List<Vertice> vertices, List<Aresta> arestas,
                                List<Sensor> sensores, List<Medicao> medicoes) {
            this.vertices = vertices;
            this.arestas = arestas;
            this.sensores = sensores;
            this.medicoes = medicoes;
        }

        public List<Vertice> getVertices() {
            return vertices;
        }

        public List<Aresta> getArestas() {
            return arestas;
        }

        public List<Sensor> getSensores() {
            return sensores;
        }

        public List<Medicao> getMedicoes() {
            return medicoes;
        }
    }
}
