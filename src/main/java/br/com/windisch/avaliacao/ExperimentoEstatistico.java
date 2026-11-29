package br.com.windisch.avaliacao;

import br.com.windisch.entrada.ConjuntoDados;
import br.com.windisch.entrada.ConjuntosDados;
import br.com.windisch.ordenacao.AlgoritmoOrdenacao;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Conduz o experimento em duas fases, como pede o enunciado:
 * <ol>
 *   <li>Amostragem inicial (piloto) com {@code execucoesPiloto} execuções;</li>
 *   <li>Cálculo de n = (t * s / (e * média))^2 para erro relativo e = 5% e 95% de confiança;</li>
 *   <li>Nova rodada com n execuções (no mínimo {@code execucoesPiloto} e no máximo {@code limiteExecucoes}).</li>
 * </ol>
 * Cada execução medida cronometra um lote de k ordenações de cópias da entrada (k calibrado
 * para o lote levar pelo menos 100 µs) e registra o tempo médio por ordenação.
 * Antes de tudo, faz um aquecimento global da JVM para que o JIT já tenha compilado os
 * algoritmos quando as medições começarem.
 */
public final class ExperimentoEstatistico {

    public static final double CONFIANCA = 0.95;
    public static final double ERRO_RELATIVO = 0.05;
    private static final int MAX_RODADAS_EXTRAS = 10;
    private static final int MINIMO_EXTRAS = 10;
    /** Cada execução medida cronometra ordenações por pelo menos 100 µs (1000x a resolução do relógio no Windows). */
    public static final long TEMPO_MINIMO_LOTE_NANOS = 100_000;

    private final int execucoesAquecimento;
    private final int execucoesPiloto;
    private final int limiteExecucoes;

    public ExperimentoEstatistico(int execucoesAquecimento, int execucoesPiloto, int limiteExecucoes) {
        if (execucoesPiloto < 2) {
            throw new IllegalArgumentException("execucoesPiloto deve ser >= 2");
        }
        if (limiteExecucoes < execucoesPiloto) {
            throw new IllegalArgumentException("limiteExecucoes deve ser >= execucoesPiloto");
        }
        this.execucoesAquecimento = execucoesAquecimento;
        this.execucoesPiloto = execucoesPiloto;
        this.limiteExecucoes = limiteExecucoes;
    }

    public static ExperimentoEstatistico padrao() {
        return new ExperimentoEstatistico(20, 10, 5_000);
    }

    public int execucoesAquecimento() {
        return execucoesAquecimento;
    }

    public int execucoesPiloto() {
        return execucoesPiloto;
    }

    public int limiteExecucoes() {
        return limiteExecucoes;
    }

    /** Executa cada algoritmo repetidamente sobre uma entrada aleatória para estabilizar o JIT. */
    public static void aquecerJvm(List<AlgoritmoOrdenacao> algoritmos, int tamanho, int repeticoes) {
        ConjuntoDados conjunto = ConjuntosDados.aleatorio("aquecimento", tamanho);
        for (AlgoritmoOrdenacao algoritmo : algoritmos) {
            for (int i = 0; i < repeticoes; i++) {
                algoritmo.ordenar(conjunto.copiarValores());
            }
        }
    }

    public ResultadoExperimento executar(AlgoritmoOrdenacao algoritmo, ConjuntoDados conjunto) {
        ResultadoAvaliacao piloto = new ExecutorAvaliacao(execucoesAquecimento, execucoesPiloto)
                .tempoMinimoLote(TEMPO_MINIMO_LOTE_NANOS)
                .executar(algoritmo, conjunto);

        int necessario = piloto.tamanhoAmostraNecessario(CONFIANCA, ERRO_RELATIVO);
        int nFinal = Math.max(execucoesPiloto, Math.min(necessario, limiteExecucoes));

        ResultadoAvaliacao resultadoFinal = new ExecutorAvaliacao(execucoesAquecimento, nFinal)
                .tempoMinimoLote(TEMPO_MINIMO_LOTE_NANOS)
                .executar(algoritmo, conjunto);

        // O piloto pode subestimar a variância (ex.: pausas do GC). Enquanto o erro obtido
        // passar de 5%, recalcula n com a amostra acumulada e completa as execuções.
        for (int rodada = 0; rodada < MAX_RODADAS_EXTRAS; rodada++) {
            int atual = resultadoFinal.quantidadeExecucoes();
            if (resultadoFinal.intervaloConfianca(CONFIANCA).erroRelativo() <= ERRO_RELATIVO
                    || atual >= limiteExecucoes) {
                break;
            }
            int recalculado = resultadoFinal.tamanhoAmostraNecessario(CONFIANCA, ERRO_RELATIVO);
            int extras = Math.min(Math.max(recalculado - atual, MINIMO_EXTRAS), limiteExecucoes - atual);
            ResultadoAvaliacao complemento = new ExecutorAvaliacao(0, extras)
                    .tempoMinimoLote(TEMPO_MINIMO_LOTE_NANOS)
                    .executar(algoritmo, conjunto);
            resultadoFinal = resultadoFinal.combinar(complemento);
        }

        boolean limiteAtingido = necessario > limiteExecucoes
                || resultadoFinal.intervaloConfianca(CONFIANCA).erroRelativo() > ERRO_RELATIVO;
        return new ResultadoExperimento(piloto, necessario, limiteAtingido, resultadoFinal);
    }

    public List<ResultadoExperimento> executarTodos(
            List<AlgoritmoOrdenacao> algoritmos,
            List<ConjuntoDados> conjuntos) {
        Objects.requireNonNull(algoritmos, "algoritmos");
        Objects.requireNonNull(conjuntos, "conjuntos");
        List<ResultadoExperimento> resultados = new ArrayList<>(algoritmos.size() * conjuntos.size());
        for (ConjuntoDados conjunto : conjuntos) {
            for (AlgoritmoOrdenacao algoritmo : algoritmos) {
                ResultadoExperimento resultado = executar(algoritmo, conjunto);
                resultados.add(resultado);
                System.out.printf("  %-22s %-20s k=%d n_piloto=%d n_necessario=%d n_final=%d%n",
                        algoritmo.nome(), conjunto.nome(), resultado.resultadoFinal().repeticoesPorExecucao(),
                        execucoesPiloto, resultado.nNecessario(), resultado.resultadoFinal().quantidadeExecucoes());
            }
        }
        return resultados;
    }
}
