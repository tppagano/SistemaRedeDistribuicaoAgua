package ui;

import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import graph.AlgoritmosGrafo;
import graph.GrafoRedeAgua;
import graph.PropagadorSinais;
import io.LeitorCSV;
import model.Aresta;
import model.Medicao;
import model.ResultadoTrecho;
import model.Vertice;
import service.AnalisadorSensores;
import service.AnalisadorTrechos;

/**
 * Ponto de entrada da aplicacao. Orquestra as Partes 1 a 4 e abre a
 * visualizacao Swing da Parte 5. Em ambientes sem interface grafica, como
 * alguns terminais e pipelines de integracao continua, imprime um relatorio
 * no console.
 */
public class Main {

    private static final String HORARIO_PADRAO = "11:00";
    private static final String VERTICE_RESERVATORIO = "P";
    private static final double LIMIAR_ANOMALIA = 3.0;

    private Main() {
        // Classe utilitaria: nao deve ser instanciada.
    }

    public static void main(String[] args) {
        try {
            Opcoes opcoes = interpretarArgumentos(args);
            ResultadoPipeline resultado = analisar(opcoes.diretorioDados, opcoes.timestamp);

            imprimirRelatorioConsole(resultado);

            if (GraphicsEnvironment.isHeadless()) {
                System.out.println("\nInterface Swing nao disponivel neste ambiente.\n"
                        + "O relatorio acima confirma a execucao do pipeline.");
                return;
            }

            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    JFrame janela = new JFrame(
                            "Sistema de Deteccao e Localizacao de Vazamentos");
                    janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    janela.setContentPane(new PainelMapaRede(
                            resultado.getGrafo(),
                            resultado.getRanking(),
                            resultado.getRegiaoAfetada(),
                            resultado.getRotaInspecao(),
                            resultado.getTimestamp(),
                            resultado.getVerticeAnomalia(),
                            resultado.getScoresDiretos()));
                    janela.setSize(1480, 900);
                    janela.setMinimumSize(new java.awt.Dimension(1050, 680));
                    janela.setLocationRelativeTo(null);
                    janela.setVisible(true);
                }
            });
        } catch (Exception excecao) {
            System.err.println("Nao foi possivel executar o sistema: "
                    + excecao.getMessage());
            System.err.println("Uso: java -cp out ui.Main [--timestamp HH:mm] [--data diretorio]");
            excecao.printStackTrace(System.err);
        }
    }

    /**
     * Executa todo o pipeline para um horario presente em
     * data/leituras_simuladas.csv. Este metodo tambem e usado pelo teste de
     * integracao da Parte 5.
     */
    public static ResultadoPipeline analisar(Path diretorioDados, String timestamp)
            throws IOException {
        if (diretorioDados == null) {
            throw new IllegalArgumentException("O diretorio de dados nao pode ser nulo.");
        }
        if (timestamp == null || timestamp.trim().isEmpty()) {
            throw new IllegalArgumentException("O horario da analise nao pode ser vazio.");
        }

        // Parte 1: leitura dos quatro CSVs e associacao de sensores/medicoes.
        LeitorCSV.DadosCarregados dados =
                new LeitorCSV().carregarDados(diretorioDados);
        validarHorarioDisponivel(dados.getMedicoes(), timestamp);

        // Parte 3: construcao do grafo direcionado e ponderado.
        GrafoRedeAgua grafo = new GrafoRedeAgua();
        for (Vertice vertice : dados.getVertices()) {
            grafo.adicionarVertice(vertice);
        }
        for (Aresta aresta : dados.getArestas()) {
            grafo.adicionarAresta(aresta);
        }

        // Parte 2: scores diretos de anomalia para o horario escolhido.
        Map<String, Double> scoresDiretos =
                new AnalisadorSensores().calcularScoresPorVertice(
                        dados.getVertices(), timestamp);

        // Parte 3: propagacao dos sinais e algoritmos de busca/caminho.
        Map<String, Double> scoresPropagados =
                new PropagadorSinais().propagarScores(grafo, scoresDiretos);

        String verticeAnomalia = encontrarAnomaliaMaisForte(scoresDiretos);
        Set<String> regiaoAfetada = new LinkedHashSet<String>();
        List<String> rotaInspecao = new ArrayList<String>();

        if (verticeAnomalia != null) {
            AlgoritmosGrafo algoritmos = new AlgoritmosGrafo();
            regiaoAfetada = algoritmos.buscarRegiaoAfetadaBFS(
                    grafo, verticeAnomalia);

            // A rota comeca no reservatorio P e termina no sensor mais
            // anomalo. Se P for o proprio ponto, Dijkstra retorna [P].
            if (grafo.contemVertice(VERTICE_RESERVATORIO)) {
                rotaInspecao = algoritmos.calcularMenorCaminhoDijkstra(
                        grafo, VERTICE_RESERVATORIO, verticeAnomalia);
            }
        }

        // Parte 4: calculo, classificacao e ordenacao dos trechos.
        Map<String, Vertice> verticesPorId =
                new LinkedHashMap<String, Vertice>(grafo.getTodosVertices());
        List<ResultadoTrecho> ranking =
                new AnalisadorTrechos().analisarTrechos(
                        dados.getArestas(), scoresDiretos, scoresPropagados,
                        verticesPorId);

        return new ResultadoPipeline(
                timestamp,
                grafo,
                scoresDiretos,
                scoresPropagados,
                ranking,
                regiaoAfetada,
                rotaInspecao,
                verticeAnomalia,
                dados.getSensores().size(),
                dados.getMedicoes().size());
    }

    private static void validarHorarioDisponivel(
            List<Medicao> medicoes, String timestamp) {
        for (Medicao medicao : medicoes) {
            if (timestamp.equals(medicao.getTimestamp())) {
                return;
            }
        }

        Set<String> horarios = new LinkedHashSet<String>();
        for (Medicao medicao : medicoes) {
            horarios.add(medicao.getTimestamp());
        }
        throw new IllegalArgumentException("Horario '" + timestamp
                + "' nao encontrado nos dados. Horarios disponiveis: " + horarios);
    }

    /** Retorna o vertice com maior score direto acima do limiar de anomalia. */
    private static String encontrarAnomaliaMaisForte(Map<String, Double> scores) {
        String melhorVertice = null;
        double maiorScore = LIMIAR_ANOMALIA;

        List<String> idsOrdenados = new ArrayList<String>(scores.keySet());
        Collections.sort(idsOrdenados);
        for (String id : idsOrdenados) {
            Double score = scores.get(id);
            if (score != null && score > maiorScore) {
                maiorScore = score;
                melhorVertice = id;
            }
        }
        return melhorVertice;
    }

    private static void imprimirRelatorioConsole(ResultadoPipeline resultado) {
        System.out.println("============================================================");
        System.out.println(" SISTEMA DE DETECCAO E LOCALIZACAO DE VAZAMENTOS");
        System.out.println("============================================================");
        System.out.println("Horario analisado: " + resultado.getTimestamp());
        System.out.println("Vertices: " + resultado.getGrafo().getQuantidadeVertices()
                + " | Tubulacoes: " + resultado.getGrafo().getQuantidadeArestas()
                + " | Sensores: " + resultado.getQuantidadeSensores()
                + " | Medicoes carregadas: " + resultado.getQuantidadeMedicoes());

        if (resultado.getVerticeAnomalia() == null) {
            System.out.println("Anomalias: nenhuma acima do limiar "
                    + String.format(Locale.forLanguageTag("pt-BR"), "%.1f", LIMIAR_ANOMALIA));
            System.out.println("Regiao afetada (BFS): nenhuma.");
            System.out.println("Rota de inspecao (Dijkstra): nao necessaria.");
        } else {
            Vertice anomalo = resultado.getGrafo().getVertice(
                    resultado.getVerticeAnomalia());
            double score = resultado.getScoresDiretos().get(
                    resultado.getVerticeAnomalia());
            System.out.printf(Locale.forLanguageTag("pt-BR"),
                    "Anomalia principal: %s (%s), score %.2f/10%n",
                    resultado.getVerticeAnomalia(), anomalo.getNome(), score);
            System.out.println("Regiao afetada (BFS): "
                    + formatarCaminhoOuConjunto(resultado.getRegiaoAfetada()));
            System.out.println("Rota de inspecao (Dijkstra): "
                    + formatarRota(resultado.getGrafo(), resultado.getRotaInspecao()));
        }

        new AnalisadorTrechos().exibirRanking(resultado.getRanking());
    }

    private static String formatarCaminhoOuConjunto(Set<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return "nenhum vertice alcancavel";
        }
        return ids.toString();
    }

    private static String formatarRota(GrafoRedeAgua grafo, List<String> rota) {
        if (rota == null || rota.isEmpty()) {
            return "nenhum caminho direcionado encontrado";
        }

        List<String> nomes = new ArrayList<String>();
        double distancia = 0.0;
        for (String id : rota) {
            Vertice vertice = grafo.getVertice(id);
            nomes.add(vertice == null ? id : vertice.getNome());
        }
        for (int indice = 0; indice < rota.size() - 1; indice++) {
            String origem = rota.get(indice);
            String destino = rota.get(indice + 1);
            for (Aresta aresta : grafo.getAdjacentes(origem)) {
                if (destino.equals(aresta.getDestino())) {
                    distancia += aresta.getComprimento();
                    break;
                }
            }
        }
        return String.join(" -> ", nomes)
                + String.format(Locale.forLanguageTag("pt-BR"),
                        " (%.1f m)", distancia);
    }

    private static Opcoes interpretarArgumentos(String[] args) {
        String timestamp = HORARIO_PADRAO;
        Path diretorioDados = Paths.get("data");

        for (int indice = 0; indice < args.length; indice++) {
            String argumento = args[indice];
            if ("--timestamp".equals(argumento)) {
                if (indice + 1 >= args.length) {
                    throw new IllegalArgumentException("Informe um valor apos --timestamp.");
                }
                timestamp = args[++indice];
            } else if ("--data".equals(argumento)) {
                if (indice + 1 >= args.length) {
                    throw new IllegalArgumentException("Informe um diretorio apos --data.");
                }
                diretorioDados = Paths.get(args[++indice]);
            } else {
                throw new IllegalArgumentException("Argumento desconhecido: " + argumento);
            }
        }
        return new Opcoes(timestamp, diretorioDados);
    }

    private static final class Opcoes {
        private final String timestamp;
        private final Path diretorioDados;

        private Opcoes(String timestamp, Path diretorioDados) {
            this.timestamp = timestamp;
            this.diretorioDados = diretorioDados;
        }
    }

    /** Resultado completo de uma execucao do pipeline. */
    public static final class ResultadoPipeline {
        private final String timestamp;
        private final GrafoRedeAgua grafo;
        private final Map<String, Double> scoresDiretos;
        private final Map<String, Double> scoresPropagados;
        private final List<ResultadoTrecho> ranking;
        private final Set<String> regiaoAfetada;
        private final List<String> rotaInspecao;
        private final String verticeAnomalia;
        private final int quantidadeSensores;
        private final int quantidadeMedicoes;

        private ResultadoPipeline(
                String timestamp,
                GrafoRedeAgua grafo,
                Map<String, Double> scoresDiretos,
                Map<String, Double> scoresPropagados,
                List<ResultadoTrecho> ranking,
                Set<String> regiaoAfetada,
                List<String> rotaInspecao,
                String verticeAnomalia,
                int quantidadeSensores,
                int quantidadeMedicoes) {
            this.timestamp = timestamp;
            this.grafo = grafo;
            this.scoresDiretos = Collections.unmodifiableMap(
                    new LinkedHashMap<String, Double>(scoresDiretos));
            this.scoresPropagados = Collections.unmodifiableMap(
                    new LinkedHashMap<String, Double>(scoresPropagados));
            this.ranking = Collections.unmodifiableList(
                    new ArrayList<ResultadoTrecho>(ranking));
            this.regiaoAfetada = Collections.unmodifiableSet(
                    new LinkedHashSet<String>(regiaoAfetada));
            this.rotaInspecao = Collections.unmodifiableList(
                    new ArrayList<String>(rotaInspecao));
            this.verticeAnomalia = verticeAnomalia;
            this.quantidadeSensores = quantidadeSensores;
            this.quantidadeMedicoes = quantidadeMedicoes;
        }

        public String getTimestamp() {
            return timestamp;
        }

        public GrafoRedeAgua getGrafo() {
            return grafo;
        }

        public Map<String, Double> getScoresDiretos() {
            return scoresDiretos;
        }

        public Map<String, Double> getScoresPropagados() {
            return scoresPropagados;
        }

        public List<ResultadoTrecho> getRanking() {
            return ranking;
        }

        public Set<String> getRegiaoAfetada() {
            return regiaoAfetada;
        }

        public List<String> getRotaInspecao() {
            return rotaInspecao;
        }

        public String getVerticeAnomalia() {
            return verticeAnomalia;
        }

        public int getQuantidadeSensores() {
            return quantidadeSensores;
        }

        public int getQuantidadeMedicoes() {
            return quantidadeMedicoes;
        }
    }
}
