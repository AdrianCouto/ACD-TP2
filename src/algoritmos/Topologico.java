package algoritmos;

import tipoGrafo.Edge;
import tipoGrafo.GraphType;
import tipoGrafo.IGraph;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class Topologico {

    public static List<Integer> ordenar(IGraph grafo) {
        if (grafo.type() != GraphType.DIRECTED) {
            throw new IllegalArgumentException("Ordenação topológica exige um grafo dirigido (DIRECTED).");
        }

        int numVertices = grafo.numVertices();
        int[] grauEntrada = new int[numVertices];

        for (int origem = 0; origem < numVertices; origem++) {
            for (Edge aresta : grafo.adj(origem)) {
                grauEntrada[aresta.getV().getId()]++;
            }
        }

        Queue<Integer> filaDisponiveis = new ArrayDeque<>();
        for (int vertice = 0; vertice < numVertices; vertice++) {
            if (grauEntrada[vertice] == 0) {
                filaDisponiveis.add(vertice);
            }
        }

        List<Integer> ordemTopologica = new ArrayList<>(numVertices);
        while (!filaDisponiveis.isEmpty()) {
            int atual = filaDisponiveis.poll();
            ordemTopologica.add(atual);

            for (Edge aresta : grafo.adj(atual)) {
                int dependente = aresta.getV().getId();
                grauEntrada[dependente]--;
                if (grauEntrada[dependente] == 0) {
                    filaDisponiveis.add(dependente);
                }
            }
        }

        if (ordemTopologica.size() != numVertices) {
            throw new IllegalStateException("O grafo contém ciclo; ordenação topológica impossível.");
        }

        return ordemTopologica;
    }
}