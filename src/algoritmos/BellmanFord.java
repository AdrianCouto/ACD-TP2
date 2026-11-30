package algoritmos;
import tipoGrafo.AdjListGraph;
import tipoGrafo.AdjMatrixGraph;
import tipoGrafo.Edge;
import tipoGrafo.GraphType;
import tipoGrafo.IGraph;

import java.util.Arrays;

public class BellmanFord {
    public static double[] executar(IGraph grafo, int origem){
        int V = grafo.numVertices();
        double[] dist = new double[V];
        int[] pred = new int[V];

        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(pred, -1);
        dist[origem] = 0;

        for(int i=0; i<V-1; i++){
            for(int u=0; u<V; u++){
                if(dist[u]==Double.POSITIVE_INFINITY){
                    continue;
                }

                for(Edge a : grafo.adj(u)){
                    int v = a.getV().getId();
                    double w = a.getWeight();

                    if(dist[u]+w<dist[v]){
                        dist[v] = dist[u]+w;
                        pred[v] = u;
                    }
                }                
            }
        }

        for(int u=0; u<V; u++){
            if(dist[u]==Double.POSITIVE_INFINITY){
                continue;
            }

            for(Edge a : grafo.adj(u)){
                int v = a.getV().getId();
                double w = a.getWeight();

                if(dist[u]+w<dist[v]){
                    return null;
                }
            }
        }
        
        return dist;
    }

    public static void main(String[] args) {
    // Teste 1: Grafo com aresta negativa, mas sem ciclo negativo
    IGraph grafoLA = new AdjListGraph(5, GraphType.DIRECTED);
    IGraph grafoMA = new AdjMatrixGraph(5, GraphType.DIRECTED);

    int[][] arestas = {
        {0, 1, 5}, {0, 2, 2},
        {1, 3, 1},
        {2, 1, 1}, {2, 4, 6},
        {3, 4, -3},
        {4, 2, 4}
    };

    for (int[] a : arestas) {
        grafoLA.addEdge(a[0], a[1], a[2]);
        grafoMA.addEdge(a[0], a[1], a[2]);
    }

    System.out.println("=== TESTE 1 (Sem ciclo negativo) ===");
    System.out.println("Esperado: [0.0, 3.0, 2.0, 4.0, 1.0]");
    System.out.println("LA:       " + Arrays.toString(BellmanFord.executar(grafoLA, 0)));
    System.out.println("MA:       " + Arrays.toString(BellmanFord.executar(grafoMA, 0)));

    // Teste 2: Alterando a aresta 4 -> 2 para peso -1 (cria ciclo negativo de soma -2)
    IGraph grafoCiclo = new AdjListGraph(5, GraphType.DIRECTED);
    int[][] arestasCiclo = {
        {0, 1, 5}, {0, 2, 2},
        {1, 3, 1},
        {2, 1, 1}, {2, 4, 6},
        {3, 4, -3},
        {4, 2, -1}
    };

    for (int[] a : arestasCiclo) {
        grafoCiclo.addEdge(a[0], a[1], a[2]);
    }

        System.out.println("\n=== TESTE 2 (Com ciclo negativo) ===");
        System.out.println("Esperado: null");
        System.out.println("Obtido:   " + Arrays.toString(BellmanFord.executar(grafoCiclo, 0)));
    }
}
