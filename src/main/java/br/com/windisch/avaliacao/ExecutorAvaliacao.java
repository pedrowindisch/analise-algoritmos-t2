package br.com.windisch.avaliacao;

import br.com.windisch.entrada.ConjuntoDados;
import br.com.windisch.ordenacao.AlgoritmoOrdenacao;
import br.com.windisch.ordenacao.AlgoritmoOrdenacaoInstrumentado;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public final class ExecutorAvaliacao {

    private final int execucoesAquecimento;
    private final int execucoesMedidas;
    private boolean verificarResultados = true;

    public ExecutorAvaliacao(int execucoesAquecimento, int execucoesMedidas) {
        if (execucoesAquecimento < 0) {
            throw new IllegalArgumentException("execucoesAquecimento deve ser >= 0");
        }
        if (execucoesMedidas < 1) {
            throw new IllegalArgumentException("execucoesMedidas deve ser >= 1");
        }
        this.execucoesAquecimento = execucoesAquecimento;
        this.execucoesMedidas = execucoesMedidas;
    }

    public static ExecutorAvaliacao padrao() {
        return new ExecutorAvaliacao(2, 5);
    }

    public ExecutorAvaliacao verificarResultados(boolean verificarResultados) {
        this.verificarResultados = verificarResultados;
        return this;
    }

    public ResultadoAvaliacao executar(AlgoritmoOrdenacao algoritmo, ConjuntoDados conjunto) {
        Objects.requireNonNull(algoritmo, "algoritmo");
        Objects.requireNonNull(conjunto, "conjunto");

        int[] referencia = conjunto.copiarValores();

        for (int i = 0; i < execucoesAquecimento; i++) {
            algoritmo.ordenar(conjunto.copiarValores());
        }

        List<MetricasExecucao> execucoes = new ArrayList<>(execucoesMedidas);
        for (int i = 0; i < execucoesMedidas; i++) {
            int[] trabalho = conjunto.copiarValores();
            if (algoritmo instanceof AlgoritmoOrdenacaoInstrumentado instrumentado) {
                instrumentado.reiniciarContadores();
            }

            long inicio = System.nanoTime();
            algoritmo.ordenar(trabalho);
            long fim = System.nanoTime();

            long comparacoes = -1;
            long trocas = -1;
            if (algoritmo instanceof AlgoritmoOrdenacaoInstrumentado instrumentado) {
                comparacoes = instrumentado.comparacoes();
                trocas = instrumentado.trocas();
            }

            boolean correto = !verificarResultados
                    || (estaOrdenado(trabalho) && temMesmosElementos(trabalho, referencia));

            execucoes.add(new MetricasExecucao(inicio, fim, correto, comparacoes, trocas));
        }

        return new ResultadoAvaliacao(algoritmo.nome(), conjunto.nome(), conjunto.tamanho(), execucoes);
    }

    public List<ResultadoAvaliacao> executarTodos(
            List<AlgoritmoOrdenacao> algoritmos,
            List<ConjuntoDados> conjuntos) {
        Objects.requireNonNull(algoritmos, "algoritmos");
        Objects.requireNonNull(conjuntos, "conjuntos");
        List<ResultadoAvaliacao> resultados = new ArrayList<>(algoritmos.size() * conjuntos.size());
        for (ConjuntoDados conjunto : conjuntos) {
            for (AlgoritmoOrdenacao algoritmo : algoritmos) {
                resultados.add(executar(algoritmo, conjunto));
            }
        }
        return resultados;
    }

    private static boolean estaOrdenado(int[] valores) {
        for (int i = 1; i < valores.length; i++) {
            if (valores[i - 1] > valores[i]) {
                return false;
            }
        }
        return true;
    }

    private static boolean temMesmosElementos(int[] atual, int[] esperado) {
        int[] atualOrdenado = atual.clone();
        int[] esperadoOrdenado = esperado.clone();
        Arrays.sort(atualOrdenado);
        Arrays.sort(esperadoOrdenado);
        return Arrays.equals(atualOrdenado, esperadoOrdenado);
    }
}
