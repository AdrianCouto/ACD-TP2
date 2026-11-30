import algoritmos.Dijkstra;
import algoritmos.BellmanFord;
import tipoGrafo.IGraph;

import java.util.Locale;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;

public class Benchmark {
    private static final int REPETICOES = 10;
    private static final int VERTICE_ORIGEM = 0;
    private static final String DIR_GRAFOS = "arquivosGrafos";
    private static final String DIR_BRUTO = "logs/bruto";
    private static final String DIR_MEDIAS = "logs/medias";
    private static final String ARQ_MEDIAS = "logs/medias/medias.csv";
    private static final String[] ALGORITMOS = {"Dijkstra", "BellmanFord"};
    private static final boolean[] USA_MATRIZ = {false, true};
    public static volatile double[] sink; // (?)

    public static void main(String[] args) {
        new File(DIR_BRUTO).mkdirs();
        new File(DIR_MEDIAS).mkdirs();

        File pastaGrafos = new File(DIR_GRAFOS);
        File[] arquivosGr = pastaGrafos.listFiles((dir, name) -> name.endsWith(".gr"));

        if(arquivosGr==null || arquivosGr.length==0){
            System.err.println("Nenhum arquivo .gr encontrado na pasta: " + DIR_GRAFOS);
            return;
        }

        Arrays.sort(arquivosGr); // ordena alfabeticament
        System.out.println("Iniciando benchmark com  " + arquivosGr.length + " grafos.\n");

        try(PrintWriter writerMedias = new PrintWriter(new FileWriter(ARQ_MEDIAS))){
            writerMedias.println("Grafo,Vertices,Arestas,Densidade,Algoritmo,Representacao,Media(ns)");
            for(File arq : arquivosGr){
                String nomeGrafo = arq.getName().replace(".gr", "");
                
                for(boolean usaMatriz : USA_MATRIZ){
                    String tipoRep;

                    if(usaMatriz==true){
                        tipoRep = "MA";
                    }
                    else{
                        tipoRep = "LA";
                    }
                    IGraph grafo;

                    try{
                        grafo = Parser.carregaArq(arq.getPath(), usaMatriz);
                    }
                    catch (IOException e){
                        System.err.println("[ ERRO ] Falha ao carregar " + arq.getName() + " (" + tipoRep + ")" + e.getMessage());
                        continue;
                    }

                    for(String algoritmo : ALGORITMOS){
                        exeConfig(algoritmo, tipoRep, nomeGrafo, grafo, writerMedias);
                    }
                }
            }
        }
        catch (IOException e){
            System.err.println("Erro ao criar arquivo de médias: " + e.getMessage());
        }
    }

    private static void exeConfig(String algoritmo, String tipoRep, String nomeGrafo, IGraph grafo, PrintWriter writerMedias){
        File fileBruto = new File(String.format("%s/log_%s_%s_%s.csv", DIR_BRUTO, algoritmo, tipoRep, nomeGrafo));
        aquecer(algoritmo, grafo);
        
        try(PrintWriter writer = new PrintWriter(new FileWriter(fileBruto))){
            writer.println("Grafo,Vertices,Arestas,Densidade,Algoritmo,Representacao,Repeticao,Tempo(ns)");
            long tempoMedia = 0;
            int V = grafo.numVertices();
            int A = grafo.numEdges();
            double densidade = (double) A/(V*(V-1)); 

            for(int i=0; i<REPETICOES; i++){
                System.out.printf("\rExecutando: %-11s | Representação: %s | %-20s | Repetição: %d/%d ", algoritmo, tipoRep, nomeGrafo, i+1, REPETICOES);

                long inicio = System.nanoTime();
                sink = executarAlgoritmo(algoritmo, grafo);
                long fim = System.nanoTime();

                long tempoExec = fim-inicio;
                tempoMedia += tempoExec;

                writer.printf(Locale.US, "%s,%d,%d,%.2f,%s,%s,%d,%d%n", nomeGrafo, V, A, densidade, algoritmo, tipoRep, i+1, tempoExec);
                writer.flush();
            }

            long mediaNS = tempoMedia/REPETICOES;

            writerMedias.printf(Locale.US, "%s,%d,%d,%.2f,%s,%s,%d%n", nomeGrafo, V, A, densidade, algoritmo, tipoRep, mediaNS);
            writerMedias.flush();
            
            System.out.printf("[ OK ] %s (%s) em %s -> Média: %.2f ms%n", algoritmo, tipoRep, nomeGrafo, (tempoMedia/REPETICOES)/1_000_000.0);
        }
        catch (IOException e) {
            System.err.println("\nErro ao gravar log: " + e.getMessage());
        }
    }

    private static void aquecer(String algoritmo, IGraph grafo){
        for(int i=0; i<3; i++){
            sink = executarAlgoritmo(algoritmo, grafo);
        }
    }
    
    private static double[] executarAlgoritmo(String algoritmo, IGraph grafo){
        if(algoritmo.equals("Dijkstra")){
            return Dijkstra.executar(grafo, VERTICE_ORIGEM);
        }
        else if(algoritmo.equals("BellmanFord")){
            return BellmanFord.executar(grafo, VERTICE_ORIGEM);
        }
        throw new IllegalArgumentException("Algoritmo não suportado: " + algoritmo);
    }

}