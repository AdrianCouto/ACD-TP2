# TP2 - Implementação e Análise de Algoritmos em Grafos

Este repositório contém a implementação em Java de estruturas de representação de grafos e algoritmos clássicos estudados no segundo trabalho prático da disciplina **Algoritmos e Classificação de Dados** (UNIPAMPA). O projeto também inclui um experimento automatizado para avaliar e comparar o desempenho de **Lista de Adjacência (LA)** e **Matriz de Adjacência (MA)** nos algoritmos de caminho mínimo de fonte única (**Dijkstra** e **Bellman-Ford**).

## Autores

- *Adrian do Couto Martins* - [GitHub](https://github.com/AdrianCouto)
- *Gabriel Torres Machado* - [GitHub](https://github.com/gabrieltm-sudo)

## Representações de Grafos
- **Lista de Adjacência (`AdjListGraph`)**
- **Matriz de Adjacência (`AdjMatrixGraph`)**

Ambas implementam a interface `IGraph`, suportando grafos dirigidos e não dirigidos, ponderados ou não ponderados.

## Algoritmos Implementados
- **Busca em Largura (BFS)**
- **Busca em Profundidade (DFS)**
- **Ordenação Topológica** (Algoritmo de Kahn)
- **Kruskal** (Árvore Geradora Mínima)
- **Prim** (Árvore Geradora Mínima)
- **Dijkstra** (Caminho Mínimo de Fonte Única)
- **Bellman-Ford** (Caminho Mínimo de Fonte Única)
- **Floyd-Warshall** (Caminho Mínimo entre Todos os Pares)
- **Ford-Fulkerson** (Fluxo Máximo)

## Estrutura do Projeto
```text
.
├─ src/
│   ├─ tipoGrafo/                        # Estruturas de grafo (IGraph, LA, MA, Vertex, Edge)
│   ├─ algoritmos/                       # Implementações dos 9 algoritmos
│   │   ├─ BFS.java
│   │   ├─ DFS.java
│   │   ├─ Dijkstra.java
│   │   ├─ BellmanFord.java
│   │   ├─ FloydWarshall.java
│   │   ├─ Kruskal.java
│   │   ├─ Prim.java
│   │   ├─ FordFulkerson.java
│   │   └─ Topologico.java
│   ├─ Main.java                         # Menu interativo para demonstração e testes
│   ├─ Parser.java                       # Leitura dos arquivos .gr
│   ├─ Benchmark.java                    # Execução automatizada do experimento
│   └─ GeraBoxplot.py                    # Geração dos gráficos boxplot
├─ arquivosGrafos/                       # 15 grafos gerados pelo GTgraph-random (.gr)
├─ logs/
│   ├─ bruto/                            # Tempos individuais das 10 repetições (CSV)
│   └─ medias/                           # Médias por configuração (medias.csv)
├─ graficos_boxplot_agrupados/           # Boxplots gerados para Dijkstra e Bellman-Ford
└─ Makefile                              # Comandos de compilação e execução
```

## Metodologia do Experimento
1. **Grafos de entrada:** 15 grafos direcionados e ponderados gerados pelo *GTgraph-random*, combinando 100, 200 e 500 vértices com densidades de 0,2 a 1,0 (esparsos a densos).
2. **Benchmark:** Para cada grafo, representação (LA e MA) e algoritmo (Dijkstra e Bellman-Ford), são feitas 3 execuções de aquecimento da JVM (JIT) seguidas de 10 repetições oficiais medidas em nanossegundos com `System.nanoTime()`.
3. **Análise:** Os dados brutos são utilizados para gerar gráficos *boxplot* em escala logarítmica e médias de execução, avaliando o impacto da representação ($H_0'$) e da densidade do grafo ($H_0''$).

## Execução

Na raiz do repositório:

```bash
# Compilar o projeto
make compile

# Executar o menu interativo de demonstração dos algoritmos
java -cp bin Main

# Executar o benchmark completo (gera os logs em logs/bruto/ e logs/medias/)
make run

# Remover arquivos compilados (.class)
make clean
```

### Geração dos gráficos (Python)
```bash
pip install pandas matplotlib seaborn
python3 src/GeraBoxplot.py
```
