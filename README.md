# Projeto-Estrutura-de-Dados-2026.2
Sistema de detecção e localização de vazamentos em redes de distribuição de água
*Problema real*

Empresas de abastecimento de água enfrentam dificuldades para identificar vazamentos em redes de distribuição. Em muitos casos, a identificação ocorre somente depois de reclamações, redução de pressão ou aparecimento de água na superfície.

Uma rede de abastecimento pode ser representada por um grafo, no qual os vértices representam junções, reservatórios e pontos de monitoramento, enquanto as arestas representam tubulações.

A localização de um vazamento exige analisar como alterações de pressão e vazão se propagam pela rede.

*Proposta de pesquisa*
Desenvolver um sistema de monitoramento e diagnóstico de redes de abastecimento de água, utilizando estruturas de dados baseadas em grafos para identificar regiões com possíveis vazamentos e indicar os trechos de tubulação que devem ser inspecionados.

*Aplicação prática*

Empresas de abastecimento de água.

Serviços municipais de saneamento.

Sistemas de monitoramento de infraestrutura.

Projetos de redução de perdas hídricas.

*Investigação em estruturas de dados*

A pesquisa poderá explorar:

Grafos rotulado para representação das tubulações.

Grafos multicamadas para representar infraestrutura, sensores e medições.

Coordenadas para localização geográfica.

Grafos dinâmicos para atualização das condições da rede.

Algoritmos e técnicas:

BFS e Dijkstra para análise de conectividade e distâncias.

Centralidade para identificar pontos críticos.

Algoritmos de detecção de anomalias.

Propagação de informações entre vértices.

Particionamento de grafos para delimitação de regiões de investigação.

Questão de pesquisa

Como a representação topológica de redes de distribuição de água, associada a estruturas de dados eficientes para processamento de informações de sensores, pode melhorar a identificação e localização de vazamentos?

Diferencial científico

Investigar uma estrutura de dados multicamada que integre:

Topologia física da rede.

Localização dos sensores.

Histórico de pressão e vazão.

Eventos de manutenção.

Registros de vazamentos.

Essa é uma linha de pesquisa com aplicações demonstradas na literatura científica, inclusive com trabalhos que utilizam redes multicamadas para localizar vazamentos.

Produto tecnológico esperado

Um sistema java que permita:

Cadastrar ou importar a topologia da rede.

Visualizar tubulações e pontos de monitoramento em mapa.

Registrar dados de pressão e vazão.

Identificar comportamentos anormais.

Apresentar regiões suspeitas de vazamento.

Priorizar trechos para inspeção técnica.
