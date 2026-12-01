package algoritmos;

import tipoGrafo.Edge;
import tipoGrafo.GraphType;
import tipoGrafo.IGraph;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class Prim {

    public static class Resultado {
        public final List<Edge> arestasAgm;
        public final double custoTotal;

        public Resultado(List<Edge> arestasAgm, double custoTotal) {
            this.arestasAgm = arestasAgm;
            this.custoTotal = custoTotal;
        }
    }

    public static Resultado gerarAgm(IGraph grafo, int verticeInicial) {
        if (grafo.type() != GraphType.UNDIRECTED) {
            throw new IllegalArgumentException("Prim exige um grafo não dirigido (UNDIRECTED).");
        }

        int numVertices = grafo.numVertices();
        if (verticeInicial < 0 || verticeInicial >= numVertices) {
            throw new IndexOutOfBoundsException("Vértice inicial inválido: " + verticeInicial);
        }

        boolean[] naAgm = new boolean[numVertices];
        PriorityQueue<Edge> filaPrioridade = new PriorityQueue<>(Comparator.comparingDouble(Edge::getWeight));
        List<Edge> arestasAgm = new ArrayList<>();
        double custoTotal = 0.0;

        naAgm[verticeInicial] = true;
        filaPrioridade.addAll(grafo.adj(verticeInicial));

        while (!filaPrioridade.isEmpty() && arestasAgm.size() < numVertices - 1) {
            Edge arestaCandidata = filaPrioridade.poll();
            int origem = arestaCandidata.getU().getId();
            int destino = arestaCandidata.getV().getId();

            int proximoVertice = -1;
            if (naAgm[origem] && !naAgm[destino]) {
                proximoVertice = destino;
            } else if (naAgm[destino] && !naAgm[origem]) {
                proximoVertice = origem;
            }

            if (proximoVertice == -1) {
                continue;
            }

            naAgm[proximoVertice] = true;
            arestasAgm.add(arestaCandidata);
            custoTotal += arestaCandidata.getWeight();

            for (Edge arestaAdjacente : grafo.adj(proximoVertice)) {
                int vizinho = arestaAdjacente.getV().getId();
                if (!naAgm[vizinho]) {
                    filaPrioridade.add(arestaAdjacente);
                }
            }
        }

        return new Resultado(arestasAgm, custoTotal);
    }
}