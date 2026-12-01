import algoritmos.BFS;
import algoritmos.BellmanFord;
import algoritmos.DFS;
import algoritmos.Dijkstra;
import algoritmos.FloydWarshall;
import algoritmos.FordFulkerson;
import algoritmos.Kruskal;
import algoritmos.Prim;
import algoritmos.Topologico;
import tipoGrafo.AdjListGraph;
import tipoGrafo.AdjMatrixGraph;
import tipoGrafo.Edge;
import tipoGrafo.GraphType;
import tipoGrafo.IGraph;

import java.util.List;
import java.util.Scanner;

public class Main {

    private static final int ORIGEM = 0;
    private static final int SORVEDOURO = 5;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean usarLista = true;

        while (true) {
            exibirMenu(usarLista);
            String entrada = scanner.nextLine().trim();

            int opcao;
            try {
                opcao = Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Opção inválida. Digite um número de 0 a 10.");
                continue;
            }

            if (opcao == 0) {
                System.out.println("Encerrando...");
                break;
            }
            if (opcao == 10) {
                usarLista = !usarLista;
                continue;
            }

            executarOpcao(opcao, usarLista);
        }

        scanner.close();
    }

    private static void exibirMenu(boolean usarLista) {
        String rep = usarLista ? "Lista de Adjacência" : "Matriz de Adjacência";
        System.out.println("\n==========================================");
        System.out.println("MENU DE ALGORITMOS (" + rep + ")");
        System.out.println("==========================================");
        System.out.println("1  - BFS (Busca em Largura)");
        System.out.println("2  - DFS (Busca em Profundidade)");
        System.out.println("3  - Dijkstra");
        System.out.println("4  - Bellman-Ford");
        System.out.println("5  - Floyd-Warshall");
        System.out.println("6  - Kruskal");
        System.out.println("7  - Prim");
        System.out.println("8  - Ford-Fulkerson");
        System.out.println("9  - Ordenação Topológica");
        System.out.println("10 - Alternar representação (LA / MA)");
        System.out.println("0  - Sair");
        System.out.print("Escolha uma opção: ");
    }

    private static void executarOpcao(int opcao, boolean usarLista) {
        IGraph grafo = (opcao == 6 || opcao == 7)
                ? criarGrafoNaoDirigido(usarLista)
                : criarGrafoDirigido(usarLista);

        switch (opcao) {
            case 1 -> executarBfs(grafo);
            case 2 -> executarDfs(grafo);
            case 3 -> executarDijkstra(grafo);
            case 4 -> executarBellmanFord(grafo);
            case 5 -> executarFloydWarshall(grafo);
            case 6 -> executarKruskal(grafo);
            case 7 -> executarPrim(grafo);
            case 8 -> executarFordFulkerson(grafo);
            case 9 -> executarTopologico(grafo);
            default -> System.out.println("Opção inválida. Digite um número de 0 a 10.");
        }
    }

    private static void imprimirCabecalho(String nomeAlgoritmo, IGraph grafo) {
        System.out.println("\n==========================================");
        System.out.println("ALGORITMO EM EXECUÇÃO: " + nomeAlgoritmo);
        System.out.println("==========================================");
        System.out.println("--- Grafo de Entrada ---");
        System.out.println(grafo);
    }

    private static void imprimirTempo(String nomeAlgoritmo, long inicioNs, long fimNs) {
        long duracaoNs = fimNs - inicioNs;
        System.out.printf("%nTempo de execução (%s): %.4f ms (%d ns)%n",
                nomeAlgoritmo, duracaoNs / 1_000_000.0, duracaoNs);
    }

    private static void executarBfs(IGraph grafo) {
        imprimirCabecalho("Busca em Largura (BFS) | Origem: " + ORIGEM, grafo);
        long inicio = System.nanoTime();
        BFS.Resultado res = BFS.run(grafo, ORIGEM);
        long fim = System.nanoTime();

        System.out.println("--- Resultado da BFS ---");
        System.out.println("Ordem de visitação: " + res.ordemVisita);
        System.out.println("\nVértice | Nível | Predecessor");
        for (int v = 0; v < grafo.numVertices(); v++) {
            System.out.printf("   %d    |   %2d  |     %2d%n", v, res.nivel[v], res.predecessor[v]);
        }
        imprimirTempo("BFS", inicio, fim);
    }

    private static void executarDfs(IGraph grafo) {
        imprimirCabecalho("Busca em Profundidade (DFS) | Origem: " + ORIGEM, grafo);
        long inicio = System.nanoTime();
        DFS.Resultado res = DFS.executar(grafo, ORIGEM);
        long fim = System.nanoTime();

        System.out.println("--- Resultado da DFS ---");
        System.out.println("Ordem de descoberta: " + res.ordemDescoberta);
        System.out.println("\nVértice | Descoberta | Finalização | Predecessor");
        for (int v = 0; v < grafo.numVertices(); v++) {
            System.out.printf("   %d    |     %2d     |     %2d      |     %2d%n",
                    v, res.tempoDescoberta[v], res.tempoFinalizacao[v], res.predecessor[v]);
        }
        imprimirTempo("DFS", inicio, fim);
    }

    private static void executarDijkstra(IGraph grafo) {
        imprimirCabecalho("Dijkstra | Origem: " + ORIGEM, grafo);
        long inicio = System.nanoTime();
        double[] dist = Dijkstra.executar(grafo, ORIGEM);
        long fim = System.nanoTime();

        imprimirDistancias("Dijkstra", dist);
        imprimirTempo("Dijkstra", inicio, fim);
    }

    private static void executarBellmanFord(IGraph grafo) {
        imprimirCabecalho("Bellman-Ford | Origem: " + ORIGEM, grafo);
        long inicio = System.nanoTime();
        double[] dist = BellmanFord.executar(grafo, ORIGEM);
        long fim = System.nanoTime();

        if (dist == null) {
            System.out.println("Ciclo negativo detectado.");
        } else {
            imprimirDistancias("Bellman-Ford", dist);
        }
        imprimirTempo("Bellman-Ford", inicio, fim);
    }

    private static void executarFloydWarshall(IGraph grafo) {
        imprimirCabecalho("Floyd-Warshall", grafo);
        long inicio = System.nanoTime();
        double[][] dist = FloydWarshall.executar(grafo);
        long fim = System.nanoTime();

        System.out.println("--- Matriz de Distâncias ---");
        if (dist == null) {
            System.out.println("Ciclo negativo detectado.");
        } else {
            for (double[] linha : dist) {
                for (double valor : linha) {
                    System.out.print(Double.isInfinite(valor) ? "  INF  " : String.format("%6.1f ", valor));
                }
                System.out.println();
            }
        }
        imprimirTempo("Floyd-Warshall", inicio, fim);
    }

    private static void executarKruskal(IGraph grafo) {
        imprimirCabecalho("Kruskal (AGM)", grafo);
        long inicio = System.nanoTime();
        Kruskal.Resultado res = Kruskal.gerarAgm(grafo);
        long fim = System.nanoTime();

        imprimirAgm("Kruskal", res.arestasAgm, res.custoTotal);
        imprimirTempo("Kruskal", inicio, fim);
    }

    private static void executarPrim(IGraph grafo) {
        imprimirCabecalho("Prim (AGM) | Origem: " + ORIGEM, grafo);
        long inicio = System.nanoTime();
        Prim.Resultado res = Prim.gerarAgm(grafo, ORIGEM);
        long fim = System.nanoTime();

        imprimirAgm("Prim", res.arestasAgm, res.custoTotal);
        imprimirTempo("Prim", inicio, fim);
    }

    private static void executarFordFulkerson(IGraph grafo) {
        imprimirCabecalho("Ford-Fulkerson | Fonte: " + ORIGEM + " | Sorvedouro: " + SORVEDOURO, grafo);
        long inicio = System.nanoTime();
        FordFulkerson.Resultado res = FordFulkerson.calcularFluxoMaximo(grafo, ORIGEM, SORVEDOURO);
        long fim = System.nanoTime();

        System.out.println("--- Resultado do Fluxo Máximo ---");
        System.out.printf("Fluxo máximo: %.2f%n", res.fluxoMaximo);
        System.out.println("Arestas com fluxo:");
        for (int u = 0; u < res.matrizFluxo.length; u++) {
            for (int v = 0; v < res.matrizFluxo[u].length; v++) {
                if (res.matrizFluxo[u][v] > 0) {
                    System.out.printf("  %d -> %d : %.2f%n", u, v, res.matrizFluxo[u][v]);
                }
            }
        }
        imprimirTempo("Ford-Fulkerson", inicio, fim);
    }

    private static void executarTopologico(IGraph grafo) {
        imprimirCabecalho("Ordenação Topológica", grafo);
        long inicio = System.nanoTime();
        List<Integer> ordem = Topologico.ordenar(grafo);
        long fim = System.nanoTime();

        System.out.println("--- Resultado da Ordenação Topológica ---");
        System.out.println("Ordem: " + ordem);
        imprimirTempo("Ordenação Topológica", inicio, fim);
    }

    private static void imprimirDistancias(String titulo, double[] dist) {
        System.out.println("--- Resultado (" + titulo + ") ---");
        System.out.println("Vértice | Distância mínima");
        for (int v = 0; v < dist.length; v++) {
            String valor = Double.isInfinite(dist[v]) ? "INF" : String.format("%.2f", dist[v]);
            System.out.printf("   %d    | %s%n", v, valor);
        }
    }

    private static void imprimirAgm(String titulo, List<Edge> arestas, double custoTotal) {
        System.out.println("--- Resultado (" + titulo + ") ---");
        System.out.printf("Custo total da AGM: %.2f%n", custoTotal);
        System.out.println("Arestas selecionadas:");
        for (Edge e : arestas) {
            System.out.println("  " + e);
        }
    }

    private static IGraph novoGrafo(int numVertices, GraphType tipo, boolean usarLista) {
        return usarLista
                ? new AdjListGraph(numVertices, tipo)
                : new AdjMatrixGraph(numVertices, tipo);
    }

    private static IGraph criarGrafoDirigido(boolean usarLista) {
        IGraph g = novoGrafo(6, GraphType.DIRECTED, usarLista);
        g.addEdge(0, 1, 2.0);
        g.addEdge(0, 2, 5.0);
        g.addEdge(1, 3, 1.0);
        g.addEdge(1, 4, 4.0);
        g.addEdge(2, 4, 1.0);
        g.addEdge(3, 5, 3.0);
        g.addEdge(4, 5, 2.0);
        return g;
    }

    private static IGraph criarGrafoNaoDirigido(boolean usarLista) {
        IGraph g = novoGrafo(6, GraphType.UNDIRECTED, usarLista);
        g.addEdge(0, 1, 4.0);
        g.addEdge(0, 2, 2.0);
        g.addEdge(1, 2, 1.0);
        g.addEdge(1, 3, 5.0);
        g.addEdge(2, 3, 8.0);
        g.addEdge(2, 4, 10.0);
        g.addEdge(3, 4, 2.0);
        g.addEdge(3, 5, 6.0);
        g.addEdge(4, 5, 3.0);
        return g;
    }
}
