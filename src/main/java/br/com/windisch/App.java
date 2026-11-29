package br.com.windisch;

import br.com.windisch.avaliacao.ExperimentoEstatistico;
import br.com.windisch.avaliacao.ExportadorCsv;
import br.com.windisch.avaliacao.RelatorioAvaliacao;
import br.com.windisch.avaliacao.ResultadoExperimento;
import br.com.windisch.entrada.ConjuntosDados;
import br.com.windisch.ordenacao.AlgoritmoOrdenacao;
import br.com.windisch.ordenacao.impl.MergeSort;
import br.com.windisch.ordenacao.impl.QuickSortIterativo;
import br.com.windisch.ordenacao.impl.QuickSortRecursivo;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Uso: java -cp target/classes br.com.windisch.App [diretorio-saida]
 * (padrão: "resultados").
 */
public class App {

    public static void main(String[] args) throws IOException {
        Path saida = Path.of(args.length > 0 ? args[0] : "resultados");

        List<AlgoritmoOrdenacao> algoritmos = List.of(
                new QuickSortRecursivo(),
                new QuickSortIterativo(),
                new MergeSort()
        );

        ExperimentoEstatistico experimento = ExperimentoEstatistico.padrao();

        System.out.printf("Java %s | %s %s | %d processadores%n",
                System.getProperty("java.version"), System.getProperty("os.name"),
                System.getProperty("os.arch"), Runtime.getRuntime().availableProcessors());
        System.out.printf("Aquecimento por configuracao: %d | piloto: %d | limite: %d execucoes%n",
                experimento.execucoesAquecimento(), experimento.execucoesPiloto(), experimento.limiteExecucoes());

        System.out.println("Aquecendo a JVM...");
        ExperimentoEstatistico.aquecerJvm(algoritmos, 10_000, 300);

        System.out.println("Executando experimentos...");
        List<ResultadoExperimento> resultados = experimento.executarTodos(
                algoritmos, ConjuntosDados.serie(new int[] { 10, 100, 1_000, 10_000, 100_000 }));

        System.out.println();
        RelatorioAvaliacao.imprimirExperimentos(resultados);

        ExportadorCsv.exportar(saida, resultados);
        System.out.println();
        System.out.println("CSVs gravados em " + saida.toAbsolutePath());
    }
}
