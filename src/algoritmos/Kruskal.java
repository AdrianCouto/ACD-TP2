package algoritmos;

import tipoGrafo.Edge;
import tipoGrafo.GraphType;
import tipoGrafo.IGraph;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Kruskal {

    public static class Resultado {
        public final List<Edge> arestasAgm;
        public final double custoTotal;

        public Resultado(List<Edge> arestasAgm, double custoTotal) {
            this.arestasAgm = arestasAgm;
            this.custoTotal = custoTotal;
        }
    }

    private static class ConjuntosDisjuntos {
        private final int[] pai;
        private final int[] posto;

        ConjuntosDisjuntos(int numVertices) {
            pai = new int[numVertices];
            posto = new int[numVertices];
            for (int vertice = 0; vertice < numVertices; vertice++) {
                pai[vertice] = vertice;
            }
        }

        int buscar(int elemento) {
            if (pai[elemento] != elemento) {
                pai[elemento] = buscar(pai[elemento]);
            }
            return pai[elemento];
        }

        boolean unir(int elementoA, int elementoB) {
            int raizA = buscar(elementoA);
            int raizB = buscar(elementoB);
            if (raizA == raizB) {
                return false;
            }

            if (posto[raizA] < posto[raizB]) {
                pai[raizA] = raizB;
            } else if (posto[raizA] > posto[raizB]) {
                pai[raizB] = raizA;
            } else {
                pai[raizB] = raizA;
                posto[raizA]++;
            }
            return true;
        }
    }

    public static Resultado gerarAgm(IGraph grafo) {
        if (grafo.type() != GraphType.UNDIRECTED) {
            throw new IllegalArgumentException("Kruskal exige um grafo não dirigido (UNDIRECTED).");
        }

        List<Edge> arestasOrdenadas = new ArrayList<>(grafo.edges());
        arestasOrdenadas.sort(Comparator.comparingDouble(Edge::getWeight));

        ConjuntosDisjuntos estruturaUniao = new ConjuntosDisjuntos(grafo.numVertices());
        List<Edge> arestasAgm = new ArrayList<>();
        double custoTotal = 0.0;

        for (Edge aresta : arestasOrdenadas) {
            int origem = aresta.getU().getId();
            int destino = aresta.getV().getId();
            if (estruturaUniao.unir(origem, destino)) {
                arestasAgm.add(aresta);
                custoTotal += aresta.getWeight();
            }
        }

        return new Resultado(arestasAgm, custoTotal);
    }
}