package br.com.windisch;

import br.com.windisch.avaliacao.ExecutorAvaliacao;
import br.com.windisch.avaliacao.RelatorioAvaliacao;
import br.com.windisch.avaliacao.ResultadoAvaliacao;
import br.com.windisch.entrada.ConjuntosDados;
import br.com.windisch.ordenacao.AlgoritmoOrdenacao;
import br.com.windisch.ordenacao.impl.MergeSort;
import br.com.windisch.ordenacao.impl.QuickSortIterativo;
import br.com.windisch.ordenacao.impl.QuickSortRecursivo;

import java.util.List;

public class App {

    public static void main(String[] args) {
        List<AlgoritmoOrdenacao> algoritmos = List.of(
                new QuickSortRecursivo(),
                new QuickSortIterativo(),
                new MergeSort()
        );

        List<ResultadoAvaliacao> resultados = ExecutorAvaliacao.padrao()
                .executarTodos(algoritmos, ConjuntosDados.serie(new int[] { 10, 100, 1_000, 10_000, 100_000 }));

        RelatorioAvaliacao.imprimir(resultados);
    }
}
