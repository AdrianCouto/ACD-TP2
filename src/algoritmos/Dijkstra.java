package algoritmos;
import tipoGrafo.Edge;
import tipoGrafo.IGraph;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

import tipoGrafo.AdjListGraph;
import tipoGrafo.AdjMatrixGraph;
import tipoGrafo.GraphType;

// algoritmo de caminho mínimo - Dijkstra
public class Dijkstra {
    private static class No {
        int id;
        double dist;

        No(int id, double dist) {
            this.id = id;
            this.dist = dist;
        }
    }

    public static double[] executar(IGraph grafo, int fonte) {
        int V = grafo.numVertices();
        double[] dist = new double[V];
        int[] pred = new int[V];
        boolean[] visitado = new boolean[V];

        // INICIALIZA-ORIGEM-ÚNICA
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(pred, -1);
        dist[fonte] = 0.0;

        // fila de prioridade mínima por dist
        PriorityQueue<No> fila = new PriorityQueue<>(Comparator.comparingDouble(n -> n.dist));
        fila.add(new No(fonte, 0.0));

        while (!fila.isEmpty()) {
            No atual = fila.poll();
            int u = atual.id;

            if(visitado[u] == true){
                continue;
            }

            visitado[u] = true;

            for (Edge e : grafo.adj(u)){
                int v = e.getV().getId();
                double w = e.getWeight();

                if(!visitado[v] && dist[u]+w<dist[v]){
                    dist[v] = dist[u]+w;
                    pred[v] = u;

                    fila.add(new No(v, dist[v]));
                }
            }
        }

        return dist;
    }

    public static void main(String[] args){
        IGraph grafoLA = new AdjListGraph(5, GraphType.DIRECTED);
        IGraph grafoMA = new AdjMatrixGraph(5, GraphType.DIRECTED);

        int[][] arestas = {
            {0, 1, 10}, {0, 2, 5},
            {1, 2, 2},  {1, 3, 1},
            {2, 1, 3},  {2, 3, 9}, {2, 4, 2},
            {3, 4, 4},
            {4, 0, 7},  {4, 3, 6}
        };

        for (int[] a : arestas) {
            grafoLA.addEdge(a[0], a[1], a[2]);
            grafoMA.addEdge(a[0], a[1], a[2]);
        }

        double[] distLA = Dijkstra.executar(grafoLA, 0);
        double[] distMA = Dijkstra.executar(grafoMA, 0);

        System.out.println("Esperado: [0.0, 8.0, 5.0, 9.0, 7.0]");
        System.out.println("LA:       " + Arrays.toString(distLA));
        System.out.println("MA:       " + Arrays.toString(distMA));
    }
}