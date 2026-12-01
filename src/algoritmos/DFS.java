package algoritmos;

import tipoGrafo.Edge;
import tipoGrafo.IGraph;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DFS{

    public static class Resultado{
        public final List<Integer> ordemDescoberta;
        public final int[] predecessor;
        public final int[] tempoDescoberta;
        public final int[] tempoFinalizacao;

        public Resultado(List<Integer> ordemDescoberta, int[] predecessor, int[] tempoDescoberta, int[] tempoFinalizacao){
            this.ordemDescoberta = ordemDescoberta;
            this.predecessor = predecessor;
            this.tempoDescoberta = tempoDescoberta;
            this.tempoFinalizacao = tempoFinalizacao;
        }
    }

    private static int relogio;

    public static Resultado executar(IGraph grafo, int origem){
        int numVertices = grafo.numVertices();
        if (origem < 0 || origem >= numVertices) {
            throw new IndexOutOfBoundsException("Vértice de origem inválido: " + origem);
        }

        boolean[] visitado = new boolean[numVertices];
        int[] predecessor = new int[numVertices];
        int[] tempoDescoberta = new int[numVertices];
        int[] tempoFinalizacao = new int[numVertices];
        Arrays.fill(predecessor, -1);

        List<Integer> ordemDescoberta = new ArrayList<>();
        relogio = 0;

        visitarProfundidade(
                grafo,
                origem,
                visitado,
                predecessor,
                tempoDescoberta,
                tempoFinalizacao,
                ordemDescoberta
        );

        for (int vertice = 0; vertice < numVertices; vertice++){
            if (!visitado[vertice]) {
                visitarProfundidade(
                        grafo,
                        vertice,
                        visitado,
                        predecessor,
                        tempoDescoberta,
                        tempoFinalizacao,
                        ordemDescoberta
                );
            }
        }

        return new Resultado(ordemDescoberta, predecessor, tempoDescoberta, tempoFinalizacao);
    }

    private static void visitarProfundidade(IGraph grafo, int atual, boolean[] visitado, int[] predecessor, int[] tempoDescoberta, int[] tempoFinalizacao, List<Integer> ordemDescoberta){
        visitado[atual] = true;
        tempoDescoberta[atual] = ++relogio;
        ordemDescoberta.add(atual);

        for (Edge aresta : grafo.adj(atual)) {
            int vizinho = aresta.getV().getId();
            if (!visitado[vizinho]) {
                predecessor[vizinho] = atual;
                visitarProfundidade(
                        grafo,
                        vizinho,
                        visitado,
                        predecessor,
                        tempoDescoberta,
                        tempoFinalizacao,
                        ordemDescoberta
                );
            }
        }

        tempoFinalizacao[atual] = ++relogio;
    }
}