## 1. Estrutura dos slides

**Slide 1 — A rede e suas camadas**
- Diagrama simples com os 9 vértices e os trechos direcionados: **P → ENG → PAV2 → JC**, ramificando para **PAV1** e **PAV3 → REIT**, além de **JC → HOSP → RU**.
- Texto curto: “9 vértices · 8 trechos · 9 sensores”.
- Quatro rótulos: **Topologia**, **Sensores**, **Medições**, **Histórico de vazamentos**.

**Slide 2 — Como os dados são vinculados**
- Um trecho pequeno de código:
  ```java
  Sensor sensor = sensoresPorId.get(medicao.getIdSensor());
  sensor.getHistoricoMedicoes().add(medicao);
  ```
- Texto curto: `HashMap`: localizar por ID · `List`: manter a ordem de leitura.

**Slide 3 — Simulação de vazamento em T7**
- Comparação visual em duas colunas:
  - **Normal:** P ≈ 18 L/s · Hospital ≈ 34 mca
  - **11:00:** P = 27 L/s · Hospital = 17 mca e 4 L/s
  - Diagrama: **JC → T7 → HOSP**, com aumento de vazão como indício a montante e queda de pressão no Hospital.

## 2. Roteiro de fala

**Slide 1 — A rede e suas camadas**  
“Na Parte 1, preparamos os dados para representar uma rede de abastecimento inspirada no campus da UFRB. O cenário tem nove vértices: o Ponto P, os Pavilhões 1, 2 e 3, Engenharia, o Hospital Veterinário, a Junção Central, o RU e a Reitoria. As oito arestas representam trechos direcionados de tubulação. O ramo principal segue do Ponto P para Engenharia, depois para o Pavilhão 2 e a Junção Central. A partir dela, há um caminho para o Pavilhão 1 e outro pelo Pavilhão 3 até a Reitoria. O segundo ramo sai da Junção Central para o Hospital Veterinário e segue até o RU.

Organizamos a modelagem em quatro camadas. A topologia física está nas classes `Vertice` e `Aresta`: os vértices têm tipo e coordenadas, e as arestas guardam origem, destino, comprimento e material. A camada de sensores registra os valores esperados de vazão e pressão. A série histórica fica em `Medicao`, com timestamp e valores medidos, e cada sensor mantém seu histórico. Por fim, o número de vazamentos anteriores é armazenado em cada aresta. A classe `ResultadoTrecho` reúne informações de risco para etapas posteriores.”

**Slide 2 — Como os dados são vinculados**  
“Os dados vêm de quatro arquivos CSV separados por ponto e vírgula. No `LeitorCSV`, usamos `BufferedReader` para ler linha por linha e `split(";")` para separar os campos.

Usamos `HashMap` para indexar vértices e sensores pelos seus IDs. Assim, ao carregar um sensor ou uma medição, podemos encontrar rapidamente a entidade correspondente. Essa busca é O(1) em média, embora possa chegar a O(n) no pior caso, como em qualquer tabela hash. Usamos `List` para armazenar os registros e os históricos dos sensores. Ela preserva a ordem em que as linhas são lidas; neste conjunto, as medições já estão organizadas por horário. O leitor também valida referências e dados inválidos.”

**Slide 3 — Simulação de vazamento em T7**

“Os horários 10:00, 10:20 e 10:40 representam condições normais, com pequenas variações. Às 11:00, simulamos uma anomalia associada ao trecho T7, entre a Junção Central e o Hospital Veterinário. O sensor em P registra aumento de vazão de aproximadamente 18 para 27 litros por segundo, um indício a montante, mas essa leitura sozinha não localiza o problema. No sensor do Hospital, a pressão cai de cerca de 34 para 17 metros de coluna d’água e a vazão cai de 8 para 4 litros por segundo. Como o trecho T7 chega ao Hospital, essa leitura ajuda a associar a anomalia a esse segmento. Ainda assim, os valores são ilustrativos e não representam uma validação hidráulica real nem medições reais do campus.”

## 3. Possíveis perguntas do professor

**1. Qual é a complexidade da busca no `HashMap`?**  
“Em média, buscar um vértice ou sensor pelo ID é O(1). No pior caso, pode ser O(n), por colisões. Como cada registro é processado uma vez e as associações usam índices hash, o carregamento é aproximadamente O(V + E + S + M), considerando as quantidades de vértices, arestas, sensores e medições.”

**2. Por que usar `HashMap` e `List` em vez de uma única estrutura?**  
“O `HashMap` facilita localizar objetos pela chave, que é o ID, sem percorrer toda a coleção. A `List` mantém os registros e históricos em sequência e na ordem em que foram carregados. Assim, cada estrutura atende a uma necessidade diferente.”

**3. A simulação representa exatamente a física de um vazamento real?**  
“Não. Ela representa qualitativamente um padrão plausível — aumento de vazão a montante e redução de pressão e vazão a jusante — para demonstrar a modelagem. Uma análise hidráulica precisa exigiria dados reais e considerar fatores como pressão da rede, diâmetro, material e consumo.”