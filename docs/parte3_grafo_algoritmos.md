# Parte 3 — Estrutura do Grafo e Algoritmos

Este documento descreve a implementacao em `src/graph/`, suas interfaces e as regras adotadas para integrar as Partes 1, 2 e 4.

## 1. Estrutura de diretorios

```text
src/
└── graph/
    ├── GrafoRedeAgua.java
    ├── AlgoritmosGrafo.java
    └── PropagadorSinais.java
```

A implementacao utiliza somente recursos padrao do Java (Java SE), sem bibliotecas externas.

## 2. GrafoRedeAgua

A rede e representada como um **grafo direcionado e ponderado**.

- Cada `Vertice` representa um ponto da rede.
- Cada `Aresta` representa uma tubulacao orientada de `origem` para `destino`.
- O peso de uma aresta e `Aresta.getComprimento()`, em metros.

### Estruturas internas

| Estrutura | Finalidade |
|---|---|
| `Map<String, Vertice> vertices` | Tabela hash que localiza vertices pelo ID. |
| `Map<String, List<Aresta>> adjacencias` | Lista de adjacencia: para cada origem, guarda as arestas que saem dela. |
| `List<Aresta> todasArestas` | Mantem todas as arestas na ordem de cadastro. |
| `Map<String, Aresta> arestasPorId` | Impede IDs de aresta duplicados. |

### Principais metodos

| Metodo | Retorno | Descricao |
|---|---|---|
| `adicionarVertice(Vertice v)` | `void` | Cadastra um vertice e inicializa sua lista de adjacencia. |
| `adicionarAresta(Aresta a)` | `void` | Cadastra a conexao direcionada `origem -> destino`. |
| `getAdjacentes(String id)` | `List<Aresta>` | Retorna as arestas que saem do vertice. |
| `getTodosVertices()` | `Map<String, Vertice>` | Retorna a tabela de vertices, somente para leitura. |
| `getTodasArestas()` | `List<Aresta>` | Retorna todas as arestas, somente para leitura. |
| `getVertice(String id)` | `Vertice` | Busca um vertice pelo ID. |
| `contemVertice(String id)` | `boolean` | Verifica se o ID esta cadastrado. |

O cadastro rejeita IDs duplicados, vertices inexistentes nas extremidades de uma aresta e comprimentos negativos ou nao finitos. Pesos nao negativos sao uma condicao necessaria para utilizar Dijkstra.

### Topologia atual do cenário UFRB

Os CSVs representam três ramos que partem do Ponto P: `P -> PAV2 -> ENG`, `P -> JC` que se divide para `REIT` e `PAV1 -> PAV3`, e `P -> HOSP -> RU`. O trecho de entrada do Hospital Veterinário é `T7 (P -> HOSP)`, onde está associado o vazamento simulado.

### Exemplo de montagem

```java
GrafoRedeAgua grafo = new GrafoRedeAgua();

for (Vertice vertice : dados.getVertices()) {
    grafo.adicionarVertice(vertice);
}

for (Aresta aresta : dados.getArestas()) {
    grafo.adicionarAresta(aresta);
}
```

## 3. AlgoritmosGrafo

### 3.1 BFS — Busca em Largura

Assinatura:

```java
Set<String> buscarRegiaoAfetadaBFS(
    GrafoRedeAgua grafo,
    String idOrigemAnomalia
);
```

A BFS usa uma `Queue<String>` implementada com `LinkedList`. Comeca na origem, visita primeiro os vizinhos diretamente conectados e depois os niveis seguintes. A direcao das arestas e respeitada: uma aresta `A -> B` permite seguir de A para B, mas nao de B para A.

O conjunto retornado inclui a origem e todos os vertices alcancaveis a jusante. O metodo usa `LinkedHashSet` para evitar repeticoes e preservar a ordem de descoberta.

**Complexidade:** `O(V + E)` no subgrafo alcancavel.

### 3.2 Dijkstra — Menor caminho

Assinatura:

```java
List<String> calcularMenorCaminhoDijkstra(
    GrafoRedeAgua grafo,
    String idOrigem,
    String idDestino
);
```

Dijkstra utiliza uma `PriorityQueue` ordenada pela menor distancia acumulada. Ao examinar uma aresta, soma o comprimento da tubulacao a distancia do caminho atual. Quando encontra uma distancia menor para um vizinho, atualiza a distancia e seu predecessor.

O resultado e uma lista com os IDs do caminho, incluindo origem e destino. Quando nao existe caminho direcionado, retorna uma lista vazia. Se origem e destino forem iguais, retorna uma lista contendo somente esse vertice.

**Complexidade:** `O((V + E) log V)` com lista de adjacencia e fila de prioridade.

## 4. PropagadorSinais

Assinatura:

```java
Map<String, Double> propagarScores(
    GrafoRedeAgua grafo,
    Map<String, Double> scoresIniciais
);
```

O mapa de entrada e produzido pela Parte 2 e associa o ID do vertice ao score direto de anomalia, na escala de 0 a 10.

### Regras de propagacao

1. Somente vertices com score direto **maior que 3,0** iniciam propagacao.
2. O sinal segue a direcao das arestas, respeitando o sentido origem -> destino.
3. No primeiro salto, o destino recebe `50%` do score da origem.
4. No segundo salto, o destino recebe `25%` do score da origem.
5. A propagacao termina depois de dois saltos.
6. Cada origem contribui uma vez por destino, usando o menor numero de saltos. Caminhos alternativos da mesma origem nao duplicam a contribuicao.
7. Contribuicoes de origens diferentes sao somadas, com limite de 10,0.
8. **Regra para evitar dupla contagem:** se um vertice intermediario tambem possui score direto maior que 3,0, ele recebe a contribuicao que chega ate ele, mas a propagacao daquela origem nao atravessa esse vertice. O vertice com anomalia direta passa a propagar seu proprio sinal separadamente.
9. O proprio vertice de origem nao recebe sua propria contribuicao.

O resultado contem todos os vertices, inclusive os que receberam `0.0`.

**Importante para a Parte 4:** o mapa retornado possui somente a parcela propagada. Ele nao soma os scores diretos. Assim, a Parte 4 pode usar `scoresDiretos` e `scoresPropagados` como parcelas distintas na formula de risco.

### Exemplo com o cenario simulado das 11:00

A Parte 2 identifica scores diretos aproximados de `5,2381` em P e `10,0` em HOSP. Com a topologia atual, a propagacao resulta em:

| Vertice | Score propagado | Origem da contribuicao |
|---|---:|---|
| PAV2 | 2,6190 | 50% de P |
| JC, HOSP | 2,6190 | 50% de P |
| ENG, REIT, PAV1 | 1,3095 | 25% de P |
| RU | 5,0000 | 50% de HOSP |
| P, PAV3 | 0,0000 | Nenhuma contribuicao recebida |

P propaga o score para os destinos a um e dois saltos dos seus ramos; HOSP recebe a contribuição de P, mas ela não atravessa esse vértice, pois ele também tem anomalia direta. HOSP propaga seu proprio score ao RU. A BFS iniciada em HOSP alcanca `HOSP` e `RU`; Dijkstra encontra o caminho `P -> JC -> REIT`.

Na Parte 4, o risco de uma aresta usa o score direto e o score propagado no vertice de destino, alem do historico do trecho. Essa orientacao atribui a anomalia observada em HOSP ao trecho que chega a ele (`T7`), em vez de transferir o score direto do sensor de HOSP ao trecho de saida (`T8`).

## 5. Testes

Foram adicionados os seguintes testes em `tests/`:

| Teste | O que verifica |
|---|---|
| `TesteGrafoRedeAgua` | Cadastro de vertices e arestas, direcao, IDs duplicados e pesos invalidos. |
| `TesteAlgoritmosGrafo` | BFS, menor caminho ponderado, ausencia de caminho e origem igual ao destino. |
| `TestePropagadorSinais` | Limiar, primeiro/segundo salto, acumulacao, ciclo, bloqueio em anomalia intermediaria e validacao de scores. |
| `TesteIntegracaoParte3` | Integracao com CSVs da Parte 1 e scores da Parte 2, alem dos resultados esperados de BFS, Dijkstra e propagacao. |

Para compilar e executar a partir da raiz do projeto:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src tests -name "*.java")

java -cp out TesteGrafoRedeAgua
java -cp out TesteAlgoritmosGrafo
java -cp out TestePropagadorSinais
java -cp out TesteIntegracaoParte3
```

Os testes originais das Partes 1 e 2 tambem devem continuar passando:

```bash
java -cp out TesteLeituraParte1
java -cp out TesteAnalisadorSensores
java -cp out TesteIntegracaoSensores
```
