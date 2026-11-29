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
    private long tempoMinimoLoteNanos = 0;

    /** Limite de repetições por lote, para não alocar memória demais. */
    static final int MAX_REPETICOES_LOTE = 1 << 20;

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

    /**
     * Faz cada execução medida cronometrar um lote de ordenações com duração total de pelo
     * menos {@code tempoMinimoLoteNanos}. Necessário quando uma ordenação é mais rápida que a
     * resolução do relógio (no Windows, System.nanoTime() avança de 100 em 100 ns).
     * Com 0 (padrão), cada execução cronometra uma única ordenação.
     */
    public ExecutorAvaliacao tempoMinimoLote(long tempoMinimoLoteNanos) {
        if (tempoMinimoLoteNanos < 0) {
            throw new IllegalArgumentException("tempoMinimoLoteNanos deve ser >= 0");
        }
        this.tempoMinimoLoteNanos = tempoMinimoLoteNanos;
        return this;
    }

    /** Dobra o tamanho do lote até que ele leve pelo menos tempoMinimoLoteNanos. */
    int calibrarRepeticoes(AlgoritmoOrdenacao algoritmo, ConjuntoDados conjunto) {
        if (tempoMinimoLoteNanos <= 0) {
            return 1;
        }
        int repeticoes = 1;
        while (repeticoes < MAX_REPETICOES_LOTE) {
            int[][] lote = copias(conjunto, repeticoes);
            long inicio = System.nanoTime();
            for (int[] vetor : lote) {
                algoritmo.ordenar(vetor);
            }
            long duracao = System.nanoTime() - inicio;
            if (duracao >= tempoMinimoLoteNanos) {
                break;
            }
            repeticoes *= 2;
        }
        return repeticoes;
    }

    private static int[][] copias(ConjuntoDados conjunto, int quantidade) {
        int[][] lote = new int[quantidade][];
        for (int i = 0; i < quantidade; i++) {
            lote[i] = conjunto.copiarValores();
        }
        return lote;
    }

    public ResultadoAvaliacao executar(AlgoritmoOrdenacao algoritmo, ConjuntoDados conjunto) {
        Objects.requireNonNull(algoritmo, "algoritmo");
        Objects.requireNonNull(conjunto, "conjunto");

        int[] referencia = conjunto.copiarValores();

        for (int i = 0; i < execucoesAquecimento; i++) {
            algoritmo.ordenar(conjunto.copiarValores());
        }

        int repeticoes = calibrarRepeticoes(algoritmo, conjunto);

        List<MetricasExecucao> execucoes = new ArrayList<>(execucoesMedidas);
        for (int i = 0; i < execucoesMedidas; i++) {
            // As cópias são feitas antes de cronometrar, para não medir o custo da cópia.
            int[][] lote = copias(conjunto, repeticoes);
            if (algoritmo instanceof AlgoritmoOrdenacaoInstrumentado instrumentado) {
                instrumentado.reiniciarContadores();
            }

            long inicio = System.nanoTime();
            for (int[] vetor : lote) {
                algoritmo.ordenar(vetor);
            }
            long fim = System.nanoTime();

            long comparacoes = -1;
            long trocas = -1;
            if (algoritmo instanceof AlgoritmoOrdenacaoInstrumentado instrumentado) {
                comparacoes = instrumentado.comparacoes();
                trocas = instrumentado.trocas();
            }

            boolean correto = true;
            if (verificarResultados) {
                for (int[] vetor : lote) {
                    correto &= estaOrdenado(vetor) && temMesmosElementos(vetor, referencia);
                }
            }

            execucoes.add(new MetricasExecucao(inicio, fim, repeticoes, correto, comparacoes, trocas));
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
