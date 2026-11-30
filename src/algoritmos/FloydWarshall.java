package algoritmos;
import java.util.Arrays;

import tipoGrafo.Edge;
import tipoGrafo.IGraph;

public class FloydWarshall {
    
    public static double[][] executar(IGraph grafo){
        int V = grafo.numVertices();
        double[][] dist = new double[V][V];

        for(int i=0; i<V; i++){
            Arrays.fill(dist[i], Double.POSITIVE_INFINITY);
            dist[i][i] = 0;

            for(Edge a : grafo.adj(i)){
                int j = a.getV().getId();
                dist[i][j] = a.getWeight();
            }
        }

        for(int i=0; i<V; i++){
            for(int j=0; j<V; j++){
                if(dist[j][i]==Double.POSITIVE_INFINITY){
                    continue;
                }
                for(int k=0; k<V; k++){
                    if(dist[i][k]!=Double.POSITIVE_INFINITY && dist[j][i]+dist[i][k]<dist[j][k]){
                        dist[j][k] = dist[j][i]+dist[i][k];
                    }
                }
            }
        }

        for(int i=0; i<V; i++){
            if(dist[i][i]<0){
                return null;
            }
        }

        return dist;
    }
}
