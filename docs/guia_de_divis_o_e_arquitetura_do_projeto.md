# 💧 Guia de Divisão de Tarefas e Arquitetura — Projeto Estrutura de Dados (2026.2)

**Projeto:** Sistema de Detecção e Localização de Vazamentos em Redes de Distribuição de Água (Cenário UFRB)  
**Linguagem:** Java (Puro / Standard Edition, sem dependências externas)  
**Arquitetura:** Arquitetura em Camadas (Layered Architecture) com Pipeline de Processamento de Dados  
**Estrutura do Repositório:**
```text
Projeto-Estrutura-de-Dados-2026.2/
├── data/               # Arquivos CSV com a rede e leituras simuladas
├── src/
│   ├── model/          # Classes de domínio (Entidades)
│   ├── io/             # Leitura de arquivos CSV
│   ├── graph/          # Estrutura do grafo, BFS, Dijkstra e propagação
│   ├── service/        # Análise estatística dos sensores e ranking de trechos
│   └── ui/             # Interface visual (Swing/CLI) e execução principal
└── tests/              # Testes de simulação (Normal vs. Vazamento)
```

---

## 🧩 Divisão em 5 Partes Independentes

Cada integrante assume uma parte abaixo. As interfaces e assinaturas de métodos foram padronizadas para que todos possam programar ao mesmo tempo sem precisar esperar o código do colega ficar pronto.

---

### Parte 1: Modelagem, Dados Simulados e Leitura
**Responsável:** *(Arthur da Costa)*  
**Arquivos:** `data/*.csv`, `src/model/*.java`, `src/io/LeitorCSV.java`

#### O que você tem na mão:
* O mapa conceitual da UFRB desenhado pelo grupo (Ponto de entrada `P`, Pavilhões 1, 2 e 3, Pavilhão de Engenharia, Hospital Veterinário, RU, Reitoria e Junção).
* A necessidade de alimentar o sistema com dados consistentes sem depender de bibliotecas externas (como Gson ou Jackson).

#### O que você precisa fazer exatamente:
1. **Criar os 4 arquivos CSV na pasta `data/`** (separados por ponto e vírgula `;`):
   * `vertices.csv`: `id;nome;tipo;pos_x;pos_y` (coordenadas fictícias de `0` a `600` para desenho na tela).
   * `arestas.csv`: `id;origem;destino;comprimento_m;material;historico_vazamentos`.
   * `sensores.csv`: `id_sensor;id_vertice;vazao_esperada_ls;pressao_esperada_mca`.
   * `leituras_simuladas.csv`: `timestamp;id_sensor;vazao_medida;pressao_medida` (incluir pelo menos 3 horários normais e 1 horário crítico com aumento brusco de vazão antes de um trecho e queda de pressão depois dele).
2. **Criar as 5 classes de domínio em `src/model/`** (com atributos privados, construtores, getters e setters):
   * `Vertice`: `id`, `nome`, `tipo` (RESERVATORIO, JUNCAO, CONSUMO), `posX`, `posY`, `sensor` (opcional).
   * `Aresta`: `id`, `origem` (idVertice), `destino` (idVertice), `comprimento`, `material`, `historicoVazamentos`.
   * `Sensor`: `idSensor`, `idVertice`, `vazaoEsperada`, `pressaoEsperada`, `List<Medicao> historico`.
   * `Medicao`: `timestamp`, `idSensor`, `vazaoMedida`, `pressaoMedida`.
   * `ResultadoTrecho`: `Aresta aresta`, `double indiceRisco`, `String nivelAlerta` (NORMAL, ATENCAO, CRITICO), `String justificativa`.
3. **Implementar `LeitorCSV.java` em `src/io/`:**
   * Usar `BufferedReader` e `String.split(";")` para ler os 4 arquivos e retornar listas/mapas prontos para popular o grafo.

#### Entregável:
Pasta `data/` preenchida + pacote `model/` + `LeitorCSV.java` compilando e carregando os dados em memória.

---

### Parte 2: Detecção de Anomalias nos Sensores
**Responsável:** *(João Vitor)*  
**Arquivos:** `src/service/AnalisadorSensores.java`

#### O que você tem na mão:
* Os objetos `Sensor` e sua lista `List<Medicao>` contendo o histórico de leituras de vazão (`L/s`) e pressão (`mca`), além dos valores esperados (`vazaoEsperada` e `pressaoEsperada`).

#### O que você precisa fazer exatamente:
1. **Implementar métodos estatísticos básicos** sobre a lista de medições de um sensor:
   * `double calcularMediaVazao(List<Medicao> medicoes)` e `double calcularMediaPressao(List<Medicao> medicoes)`.
   * `double calcularMedianaVazao(List<Medicao> medicoes)` (ordenar uma cópia da lista e pegar o elemento central).
   * `double calcularDesvioPadraoVazao(List<Medicao> medicoes)`.
2. **Implementar o cálculo do Score de Anomalia por sensor (`0.0` a `10.0`):**
   * Comparar a medição do `timestamp` atual com o valor esperado (ou média histórica) do sensor.
   * Calcular o desvio percentual de vazão e de pressão. Exemplo de regra:
     $$\text{DesvioVazao} = \frac{|\text{VazaoAtual} - \text{VazaoEsperada}|}{\text{VazaoEsperada}}$$
     $$\text{DesvioPressao} = \frac{|\text{PressaoAtual} - \text{PressaoEsperada}|}{\text{PressaoEsperada}}$$
   * Combinar os desvios e normalizar o resultado para uma escala de `0.0` (totalmente normal) até `10.0` (anomalia extrema).
3. **Expor o método principal de contrato:**
   * `Map<String, Double> calcularScoresPorVertice(List<Vertice> vertices, String timestampAtual)`: retorna um mapa ligando o `idVertice` ao seu score de anomalia.

#### Entregável:
Classe `AnalisadorSensores.java` testada com valores normais (retornando score próximo de `0`) e valores alterados (retornando score alto).

---

### Parte 3: Estrutura do Grafo e Algoritmos
**Responsável:** *(Definir integrante)*  
**Arquivos:** `src/graph/GrafoRedeAgua.java`, `src/graph/AlgoritmosGrafo.java`, `src/graph/PropagadorSinais.java`

#### O que você tem na mão:
* As classes `Vertice` e `Aresta` definidas na Parte 1 e o mapa de scores (`Map<String, Double>`) gerado na Parte 2.
* Este é o núcleo de **Estrutura de Dados** do trabalho.

#### O que você precisa fazer exatamente:
1. **Implementar `GrafoRedeAgua.java` (Grafo Direcionado Ponderado):**
   * Armazenar os vértices em uma Tabela Hash: `Map<String, Vertice> vertices = new HashMap<>()`.
   * Armazenar as conexões via **Lista de Adjacência**: `Map<String, List<Aresta>> adjacencias = new HashMap<>()`.
   * Criar métodos: `adicionarVertice(Vertice v)`, `adicionarAresta(Aresta a)`, `getAdjacentes(String idVertice)`, `getTodosVertices()`, `getTodasArestas()`.
2. **Implementar `AlgoritmosGrafo.java`:**
   * **BFS (Busca em Largura):** `Set<String> buscarRegiaoAfetadaBFS(GrafoRedeAgua grafo, String idOrigemAnomalia)`. Usa `Queue<String>` (`LinkedList`) para percorrer todos os vértices alcançáveis a jusante (no sentido do fluxo) de um ponto com anomalia.
   * **Dijkstra (Caminho Mínimo):** `List<String> calcularMenorCaminhoDijkstra(GrafoRedeAgua grafo, String idOrigem, String idDestino)`. Usa `PriorityQueue` e o atributo `comprimento` da `Aresta` como peso para encontrar o trajeto mais curto de tubulação entre o reservatório `P` e um prédio afetado.
3. **Implementar `PropagadorSinais.java`:**
   * `Map<String, Double> propagarScores(GrafoRedeAgua grafo, Map<String, Double> scoresIniciais)`: para cada vértice com score alto (ex.: $> 3.0$), propagar uma fração (ex.: `50%` no primeiro salto, `25%` no segundo salto) para os vértices vizinhos conectados pelas arestas.

#### Entregável:
Pacote `src/graph/` completo com Lista de Adjacência, BFS, Dijkstra e propagação funcionando sobre um grafo montado em memória.

---

### Parte 4: Análise dos Trechos e Ranking de Inspeção
**Responsável:** *(Walisson)*  
**Arquivos:** `src/service/AnalisadorTrechos.java`

#### O que você tem na mão:
* A lista de todas as tubulações (`Aresta`) do grafo.
* Os scores diretos dos sensores (`Map<String, Double>` da Parte 2) e os scores propagados (`Map<String, Double>` da Parte 3).

#### O que você precisa fazer exatamente:
1. **Calcular o Índice de Risco de cada tubulação (`Aresta`):**
   * Para cada aresta $u \rightarrow v$, obter o score direto no destino ($S_v$), o valor propagado recebido pelo destino ($P_v$) e o número de vazamentos anteriores ($H_{uv}$).
   * Aplicar uma fórmula ponderada (escala `0.0` a `10.0`), por exemplo:
     $$\text{Risco}(u, v) = 0.4 \cdot S_v + 0.3 \cdot P_v + 0.3 \cdot \min(H_{uv} \times 2.5, 10.0)$$
   * O score direto do destino e o score propagado recebido pelo destino priorizam a tubulação que chega ao ponto anômalo.
2. **Classificar e Ordenar usando `PriorityQueue`:**
   * Inserir todos os objetos `ResultadoTrecho` em uma `PriorityQueue<ResultadoTrecho>` configurada com `Comparator` decrescente pelo `indiceRisco`.
   * Definir o `nivelAlerta`: `CRITICO` ($\ge 7.0$), `ATENCAO` ($\ge 4.0$ e $< 7.0$), `NORMAL` ($< 4.0$).
3. **Gerar Justificativa Textual Automática:**
   * Montar uma frase explicativa clara para cada trecho. Exemplo:
     > *"Trecho T7 (Junção Central -> Hospital Veterinário) | Risco: 4.8 [ATENÇÃO] — Anomalia detectada no sensor do destino e histórico de 1 vazamento anterior."*

#### Entregável:
Classe `AnalisadorTrechos.java` devolvendo o ranking ordenado dos trechos prioritários para inspeção técnica.

---

### Parte 5: Interface Visual, Integração e Testes
**Responsável:** *(Definir integrante)*  
**Arquivos:** `src/ui/Main.java`, `src/ui/PainelMapaRede.java`, `tests/TesteSimulacaoVazamento.java`

#### O que você tem na mão:
* Todas as peças prontas das Partes 1 a 4.
* As coordenadas `(posX, posY)` de cada prédio da UFRB definidas no `vertices.csv`.

#### O que você precisa fazer exatamente:
1. **Orquestrar o Pipeline no `Main.java`:**
   * Chamar o `LeitorCSV` (Parte 1) $\rightarrow$ montar o `GrafoRedeAgua` (Parte 3) $\rightarrow$ rodar `AnalisadorSensores` (Parte 2) $\rightarrow$ rodar `AlgoritmosGrafo` e `PropagadorSinais` (Parte 3) $\rightarrow$ obter o ranking no `AnalisadorTrechos` (Parte 4).
2. **Criar a Visualização Gráfica em Java Swing (`PainelMapaRede.java`):**
   * Criar uma janela (`JFrame`) com um painel de desenho (`JPanel` sobrescrevendo `paintComponent(Graphics g)`).
   * Desenhar cada `Aresta` como uma linha entre `(origem.posX, origem.posY)` e `(destino.posX, destino.posY)` pintada de acordo com o risco (**Verde** = Normal, **Laranja/Amarelo** = Atenção, **Vermelho** = Crítico).
   * Desenhar cada `Vertice` como um círculo com seu nome ao lado.
   * Exibir ao lado ou abaixo do mapa a lista com o **Ranking de Inspeção**, a **Região Afetada (BFS)** e a **Rota de Inspeção (Dijkstra)**.
   * *(Plano B rápido: caso o tempo aperte, construir primeiro um menu interativo limpo no console imprimindo essas informações e deixar o Swing como camada visual).*
3. **Criar `TesteSimulacaoVazamento.java` em `tests/`:**
   * Criar um teste automatizado que executa o sistema no horário normal (`10:00`) verificando se todos os trechos dão `NORMAL`, e depois executa no horário de falha (`11:00`) verificando se o trecho com vazamento simulado aparece em **1º lugar no ranking**.

#### Entregável:
Sistema completo compilando, rodando sem erros e pronto para demonstração ao vivo no dia **16/12/2026**.
