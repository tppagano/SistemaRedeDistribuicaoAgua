import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

import io.LeitorCSV;
import io.LeitorCSV.DadosCarregados;

public class TesteLeituraParte1 {
    public static void main(String[] args) throws IOException {
        Path diretorioDados = args.length == 0 ? Paths.get("data") : Paths.get(args[0]);
        DadosCarregados dados = new LeitorCSV().carregarDados(diretorioDados);

        System.out.println("Vertices lidos: " + dados.getVertices().size());
        System.out.println("Arestas lidas: " + dados.getArestas().size());
        System.out.println("Sensores lidos: " + dados.getSensores().size());
        System.out.println("Medicoes lidas: " + dados.getMedicoes().size());
    }
}
