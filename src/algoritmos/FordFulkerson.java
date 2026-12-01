package algoritmos;

import tipoGrafo.Edge;
import tipoGrafo.GraphType;
import tipoGrafo.IGraph;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;

public class FordFulkerson {

    public static class Resultado {
        public final double fluxoMaximo;
        public final double[][] matrizFluxo;

        public Resultado(double fluxoMaximo, double[][] matrizFluxo) {
            this.fluxoMaximo = fluxoMaximo;
            this.matrizFluxo = matrizFluxo;
        }
    }

    public static Resultado calcularFluxoMaximo(IGraph grafo, int fonte, int sorvedouro) {
        if (grafo.type() != GraphType.DIRECTED) {
            throw new IllegalArgumentException("Ford-Fulkerson exige uma rede dirigida (DIRECTED).");
        }

        int numVertices = grafo.numVertices();
        if (fonte < 0 || fonte >= numVertices || sorvedouro < 0 || sorvedouro >= numVertices) {
            throw new IndexOutOfBoundsException("Vértice de fonte ou sorvedouro inválido.");
        }
        if (fonte == sorvedouro) {
            throw new IllegalArgumentException("Fonte e sorvedouro devem ser vértices distintos.");
        }

        double[][] capacidade = new double[numVertices][numVertices];
        double[][] residual = new double[numVertices][numVertices];

        for (Edge aresta : grafo.edges()) {
            int origem = aresta.getU().getId();
            int destino = aresta.getV().getId();
            double cap = aresta.getWeight();
            if (cap < 0) {
                throw new IllegalArgumentException("Capacidades não podem ser negativas.");
            }
            capacidade[origem][destino] += cap;
            residual[origem][destino] += cap;
        }

        int[] predecessor = new int[numVertices];
        double fluxoTotal = 0.0;

        while (buscarCaminhoAumentanteBfs(residual, fonte, sorvedouro, predecessor)) {
            double gargaloCaminho = Double.POSITIVE_INFINITY;
            for (int atual = sorvedouro; atual != fonte; atual = predecessor[atual]) {
                int anterior = predecessor[atual];
                gargaloCaminho = Math.min(gargaloCaminho, residual[anterior][atual]);
            }

            for (int atual = sorvedouro; atual != fonte; atual = predecessor[atual]) {
                int anterior = predecessor[atual];
                residual[anterior][atual] -= gargaloCaminho;
                residual[atual][anterior] += gargaloCaminho;
            }

            fluxoTotal += gargaloCaminho;
        }

        double[][] fluxoUtilizado = new double[numVertices][numVertices];
        for (int origem = 0; origem < numVertices; origem++) {
            for (int destino = 0; destino < numVertices; destino++) {
                if (capacidade[origem][destino] > 0) {
                    fluxoUtilizado[origem][destino] = capacidade[origem][destino] - residual[origem][destino];
                }
            }
        }

        return new Resultado(fluxoTotal, fluxoUtilizado);
    }

    private static boolean buscarCaminhoAumentanteBfs(
            double[][] residual,
            int fonte,
            int sorvedouro,
            int[] predecessor
    ) {
        int numVertices = residual.length;
        boolean[] visitado = new boolean[numVertices];
        Arrays.fill(predecessor, -1);

        Queue<Integer> fila = new ArrayDeque<>();
        fila.add(fonte);
        visitado[fonte] = true;

        while (!fila.isEmpty()) {
            int atual = fila.poll();
            for (int proximo = 0; proximo < numVertices; proximo++) {
                if (!visitado[proximo] && residual[atual][proximo] > 1e-9) {
                    visitado[proximo] = true;
                    predecessor[proximo] = atual;
                    if (proximo == sorvedouro) {
                        return true;
                    }
                    fila.add(proximo);
                }
            }
        }
        return false;
    }
}