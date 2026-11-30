package algoritmos;
import tipoGrafo.Edge;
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
}
