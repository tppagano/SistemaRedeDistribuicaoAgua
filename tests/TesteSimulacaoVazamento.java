import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

import model.ResultadoTrecho;
import ui.Main;

/** Teste de integracao da Parte 5: cenario normal e cenario com vazamento. */
public class TesteSimulacaoVazamento {

    public static void main(String[] args) throws Exception {
        Path diretorioDados = args.length == 0
                ? Paths.get("data")
                : Paths.get(args[0]);

        testarCenarioNormal(diretorioDados);
        testarCenarioComVazamento(diretorioDados);

        System.out.println("\n===============================================");
        System.out.println(" TESTE DE SIMULACAO DE VAZAMENTO: APROVADO");
        System.out.println("===============================================");
    }

    private static void testarCenarioNormal(Path diretorioDados) throws Exception {
        Main.ResultadoPipeline resultado =
                Main.analisar(diretorioDados, "10:00");

        exigir(!resultado.getRanking().isEmpty(),
                "O ranking do horario normal nao pode estar vazio.");

        for (ResultadoTrecho trecho : resultado.getRanking()) {
            exigir("NORMAL".equals(trecho.getNivelAlerta()),
                    "O trecho " + trecho.getAresta().getId()
                    + " deveria estar NORMAL as 10:00, mas ficou "
                    + trecho.getNivelAlerta() + " (risco "
                    + trecho.getIndiceRisco() + ").");
        }

        exigir(resultado.getRanking().size()
                        == resultado.getGrafo().getQuantidadeArestas(),
                "Todos os trechos precisam aparecer no ranking normal.");

        System.out.println("[OK] 10:00: todos os " + resultado.getRanking().size()
                + " trechos classificados como NORMAL.");
    }

    private static void testarCenarioComVazamento(Path diretorioDados) throws Exception {
        Main.ResultadoPipeline resultado =
                Main.analisar(diretorioDados, "11:00");

        exigir(!resultado.getRanking().isEmpty(),
                "O ranking do horario de falha nao pode estar vazio.");

        ResultadoTrecho primeiro = resultado.getRanking().get(0);
        exigir("T7".equals(primeiro.getAresta().getId()),
                "O trecho T7 deveria ocupar o primeiro lugar as 11:00, mas foi encontrado: "
                + primeiro.getAresta().getId() + ".");
        exigir("HOSP".equals(resultado.getVerticeAnomalia()),
                "O sensor do Hospital Veterinario deveria ser a anomalia principal.");
        exigir(resultado.getRegiaoAfetada().containsAll(
                        Arrays.asList("HOSP", "RU"))
                        && resultado.getRegiaoAfetada().size() == 2,
                "A BFS iniciada em HOSP deveria alcancar HOSP e RU.");
        exigir(resultado.getRotaInspecao().equals(
                        Arrays.asList("P", "PAV2", "ENG", "JC", "HOSP")),
                "A rota de inspecao entre P e HOSP deveria seguir a nova topologia.");

        System.out.printf("[OK] 11:00: %s em 1o lugar (risco %.4f/10).%n",
                primeiro.getAresta().getId(), primeiro.getIndiceRisco());
        System.out.println("[OK] BFS: " + resultado.getRegiaoAfetada());
        System.out.println("[OK] Dijkstra: " + resultado.getRotaInspecao());
    }

    private static void exigir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
