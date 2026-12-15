# Parte 1 — Modelagem, dados simulados e leitura

## Modelagem multicamada

- **Topologia física:** `Vertice` representa reservatórios, junções e pontos de consumo, incluindo as coordenadas do mapa. `Aresta` representa cada trecho direcionado entre dois vértices, com comprimento, material e histórico de vazamentos.
- **Sensores:** cada `Sensor` guarda seu identificador, o vértice monitorado e os valores esperados de vazão e pressão. A associação também fica disponível em `Vertice.getSensor()`.
- **Série histórica de vazão e pressão:** `Medicao` registra timestamp, sensor e valores medidos. Cada leitura carregada é inserida na lista `historicoMedicoes` do respectivo `Sensor`.
- **Histórico de vazamentos:** a quantidade de ocorrências anteriores de cada trecho é representada pelo campo `historicoVazamentos` de `Aresta`, carregado de `arestas.csv`. `ResultadoTrecho` reúne a aresta analisada, índice de risco, nível de alerta e justificativa para uso pelas etapas posteriores.

## Estruturas de dados utilizadas

- **Listas (`List`):** preservam os vértices, arestas, sensores e todas as medições na ordem dos arquivos. Cada sensor também mantém sua lista própria de medições para facilitar a análise temporal.
- **Tabelas hash (`HashMap`):** são usadas internamente pelo `LeitorCSV` para localizar vértices por ID ao associar sensores, sensores por ID ao associar medições e para detectar identificadores duplicados. Essa indexação permite vincular registros sem buscas repetidas por toda a lista.
- O leitor valida cabeçalhos, quantidade de campos, números, IDs duplicados e referências inexistentes, reportando o arquivo e a linha quando há dados inválidos.

## Cenário simulado

- A topologia contém o Ponto P, os Pavilhões 1, 2 e 3, o Pavilhão de Engenharia, o Hospital Veterinário, o RU, a Reitoria e a Junção Central. O ramo principal segue **P -> ENG -> PAV2 -> JC**, que se divide em **JC -> PAV1** e **JC -> PAV3 -> REIT**. O outro ramo é **JC -> HOSP -> RU**.
- As leituras das **10:00, 10:20 e 10:40** representam operação normal, com pequenas variações em torno dos valores esperados de cada sensor.
- Às **11:00**, a vazão medida no sensor do Ponto P aumenta de aproximadamente **18 L/s para 27 L/s**, um indício a montante. No sensor do Hospital Veterinário, a pressão cai de aproximadamente **34 mca para 17 mca** e a vazão cai de **8 L/s para 4 L/s**. A anomalia está associada ao trecho **T7 (JC -> HOSP)**, que chega ao ponto onde a queda foi medida; os dados são indicativos, não uma simulação hidráulica real.
- Os dados são determinísticos e simulados para demonstração; não representam medições reais da rede da UFRB.

## Arquivos e validação

- `data/` contém os quatro CSVs separados por ponto e vírgula e com cabeçalho.
- `src/model/` contém as cinco classes de domínio; `src/io/LeitorCSV.java` carrega os arquivos e realiza as associações automaticamente.
- `tests/TesteLeituraParte1.java` carrega o diretório `data/` e imprime as quantidades de registros encontrados.
