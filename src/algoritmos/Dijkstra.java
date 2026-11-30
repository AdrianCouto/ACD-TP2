package algoritmos;
import tipoGrafo.Edge;
import tipoGrafo.IGraph;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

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

    public static double[] executar(IGraph grafo, int origem) {
        int V = grafo.numVertices();
        double[] dist = new double[V];
        int[] pred = new int[V];
        boolean[] visitado = new boolean[V];

        // INICIALIZA-ORIGEM-ÚNICA
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(pred, -1);
        dist[origem] = 0.0;

        // fila de prioridade mínima por dist
        PriorityQueue<No> fila = new PriorityQueue<>(Comparator.comparingDouble(n -> n.dist));
        fila.add(new No(origem, 0.0));

        while (!fila.isEmpty()) {
            No atual = fila.poll();
            int u = atual.id;

            if(visitado[u] == true){
                continue;
            }

            visitado[u] = true;

            for (Edge a : grafo.adj(u)){
                int v = a.getV().getId();
                double w = a.getWeight();

                if(!visitado[v] && dist[u]+w<dist[v]){
                    dist[v] = dist[u]+w;
                    pred[v] = u;

                    fila.add(new No(v, dist[v]));
                }
            }
        }

        return dist;
    }
}