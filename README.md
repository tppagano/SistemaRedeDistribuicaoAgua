# Projeto-Estrutura-de-Dados-2026.2
# 💧 Sistema de Detecção e Localização de Vazamentos em Redes de Distribuição de Água

<div align="center">

![Java](https://img.shields.io/badge/Java-Linguagem-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Estrutura de Dados](https://img.shields.io/badge/Estrutura_de_Dados-Projeto_Acadêmico-007ACC?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Em_Desenvolvimento-yellow?style=for-the-badge)
![GitHub](https://img.shields.io/badge/GitHub-Versionamento-181717?style=for-the-badge&logo=github)

**Projeto acadêmico desenvolvido para a disciplina de Estrutura de Dados — 2026.2.**

*Aplicação de grafos e algoritmos computacionais para o monitoramento, identificação e localização de possíveis vazamentos em redes de abastecimento de água.*

</div>

---

## 📖 Sobre o Projeto

O **Sistema de Detecção e Localização de Vazamentos em Redes de Distribuição de Água** tem como proposta desenvolver uma solução computacional capaz de analisar informações de redes de abastecimento, identificar comportamentos anormais e auxiliar na localização de possíveis vazamentos.

A identificação de vazamentos representa um desafio para empresas de abastecimento de água, pois muitas ocorrências são detectadas somente após reclamações de consumidores, quedas de pressão ou surgimento de água na superfície.

Para abordar esse problema, o projeto propõe a utilização de **estruturas de dados baseadas em grafos**, permitindo representar a infraestrutura de distribuição e investigar como alterações de pressão e vazão se relacionam com diferentes pontos da rede.

O sistema busca integrar conceitos de Estrutura de Dados, algoritmos de grafos e análise de informações para apoiar a identificação de regiões suspeitas e a priorização de inspeções técnicas.

---

## 🎯 Objetivos

### Objetivo Geral

Desenvolver um sistema em Java que utilize estruturas de dados e algoritmos baseados em grafos para representar redes de distribuição de água, analisar informações de sensores e identificar possíveis regiões de vazamento.

### Objetivos Específicos

- Representar redes de abastecimento utilizando grafos.
- Cadastrar ou importar informações da topologia da rede.
- Organizar dados de pressão e vazão provenientes de sensores.
- Identificar comportamentos anormais nas medições.
- Investigar a propagação de alterações ao longo da rede.
- Identificar regiões e tubulações com possíveis vazamentos.
- Priorizar trechos para inspeção técnica.
- Explorar algoritmos de grafos aplicados a problemas reais.

---

## 🧠 Estruturas de Dados e Algoritmos

O projeto tem como foco investigar a utilização de estruturas de dados para representar e analisar redes de distribuição de água.

### 🔗 Grafos

A infraestrutura de abastecimento pode ser representada por um grafo, no qual:

- **Vértices:** representam junções, reservatórios e pontos de monitoramento.
- **Arestas:** representam tubulações que conectam os diferentes pontos da rede.
- **Atributos:** podem armazenar informações como localização, pressão, vazão e características das tubulações.

### 📊 Técnicas em Investigação

| Técnica | Aplicação proposta |
|---|---|
| Grafos rotulados | Representação das tubulações e seus atributos |
| Grafos multicamadas | Integração de infraestrutura, sensores e medições |
| Grafos dinâmicos | Atualização das condições da rede |
| BFS | Análise de conectividade |
| Dijkstra | Análise de caminhos e distâncias |
| Centralidade | Identificação de pontos críticos |
| Detecção de anomalias | Identificação de comportamentos incomuns |
| Propagação de informações | Análise de alterações entre vértices |
| Particionamento de grafos | Delimitação de regiões de investigação |

> **Observação:** As estruturas e técnicas apresentadas fazem parte da proposta de investigação. Sua utilização efetiva dependerá das decisões de implementação da equipe.

---

## 🏗️ Arquitetura Proposta

A arquitetura inicial considera três etapas principais de processamento.

### 1. 📡 Detecção de Anomalias

Responsável por analisar as medições dos sensores e identificar possíveis desvios em relação ao comportamento esperado.

**Entradas:**
- Leituras de pressão e vazão.
- Histórico de medições.
- Contexto temporal.

**Processamento proposto:**
- Análise de médias e medianas.
- Comparação com valores esperados.
- Identificação de desvios.

**Saída esperada:**
- Indicadores de anomalia associados às medições.

### 2. 🕸️ Análise Topológica com Grafos

Responsável por relacionar as informações dos sensores com a estrutura física da rede.

**Entradas:**
- Topologia da rede.
- Localização dos sensores.
- Indicadores de anomalia.

**Processamento proposto:**
- Análise das conexões entre vértices.
- Investigação da propagação de alterações.
- Identificação de regiões potencialmente afetadas.

**Saída esperada:**
- Representação das regiões suspeitas de vazamento.

### 3. 🔍 Análise e Priorização de Trechos

Responsável por reunir os resultados das análises anteriores para auxiliar na identificação de tubulações que merecem inspeção.

**Entradas:**
- Histórico de vazamentos.
- Indicadores de anomalia.
- Informações topológicas.
- Resultados da análise de propagação.

**Processamento proposto:**
- Análise dos trechos da rede.
- Avaliação de indicadores de suspeita.
- Priorização de regiões para investigação.

**Saída esperada:**
- Relação de trechos prioritários para inspeção técnica.

> ⚠️ **Arquitetura preliminar:** Esta organização representa uma interpretação da proposta inicial da equipe e poderá ser modificada durante o desenvolvimento.

---

## 🗂️ Organização do Repositório

A estrutura de diretórios planejada é:

```text
Projeto-Estrutura-de-Dados-2026.2/
│
├── docs/             # Documentação e arquitetura
├── data/             # Dados de entrada e exemplos
├── src/              # Código-fonte Java
├── tests/            # Testes do sistema
├── presentation/     # Materiais da apresentação
│
├── README.md         # Documentação principal
└── .gitignore        # Arquivos ignorados pelo Git
```

A estrutura poderá ser ajustada conforme a arquitetura e as necessidades do projeto forem definidas.

---

## 🛠️ Tecnologias

| Tecnologia | Finalidade |
|---|---|
| Java | Desenvolvimento do sistema |
| Git | Controle de versão |
| GitHub | Hospedagem e colaboração no código |
| Markdown | Documentação técnica |

Outras ferramentas e bibliotecas poderão ser incorporadas conforme as necessidades do desenvolvimento.

---

## 🌎 Aplicações Práticas

A solução proposta pode contribuir para estudos e aplicações relacionados a:

- Empresas de abastecimento de água.
- Serviços municipais de saneamento.
- Monitoramento de infraestrutura.
- Identificação de falhas em redes de distribuição.
- Redução de perdas hídricas.
- Planejamento de manutenção preventiva.

---

## 👥 Equipe de Desenvolvimento

Projeto desenvolvido em equipe por estudantes da disciplina de Estrutura de Dados.

| Integrante |
|---|
| Marcos Gabriel |
| Arthur da Costa |
| João Vitor dos Santos |
| Pedro Santana |
| Walisson |

As responsabilidades individuais serão definidas conforme a organização da equipe.

---

## 📅 Planejamento

**Período acadêmico:** 2026.2

**Data prevista de entrega e apresentação:** 16 de dezembro de 2026.

**Situação atual:** Em desenvolvimento.

---

## 📚 Referência do Projeto

A proposta tem como base o documento acadêmico:

**Sistema de detecção e localização de vazamentos em redes de distribuição de água**

O documento apresenta o problema real, a proposta de pesquisa, as estruturas de dados a serem investigadas e o produto tecnológico esperado.

---

<div align="center">

### 💧 Tecnologia e Estrutura de Dados aplicadas à preservação dos recursos hídricos

*Projeto acadêmico — Estrutura de Dados | 2026.2*

</div>
