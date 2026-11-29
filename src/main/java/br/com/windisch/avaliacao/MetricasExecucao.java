package br.com.windisch.avaliacao;

/**
 * Uma execução medida. Quando a ordenação é mais rápida que a resolução do relógio
 * (100 ns no Windows), uma execução cronometra um lote de {@code repeticoes} ordenações
 * de cópias idênticas da entrada, e a duração é a média por ordenação.
 */
public record MetricasExecucao(
        long inicioNanos,
        long fimNanos,
        int repeticoes,
        boolean correto,
        long comparacoes,
        long trocas) {

    public MetricasExecucao {
        if (fimNanos < inicioNanos) {
            throw new IllegalArgumentException("fimNanos deve ser maior ou igual a inicioNanos");
        }
        if (repeticoes < 1) {
            throw new IllegalArgumentException("repeticoes deve ser >= 1");
        }
    }

    public MetricasExecucao(long inicioNanos, long fimNanos, boolean correto, long comparacoes, long trocas) {
        this(inicioNanos, fimNanos, 1, correto, comparacoes, trocas);
    }

    /** Duração total do lote cronometrado. */
    public long duracaoLoteNanos() {
        return fimNanos - inicioNanos;
    }

    /** Duração média de uma ordenação. */
    public double duracaoNanos() {
        return (double) duracaoLoteNanos() / repeticoes;
    }

    public double duracaoMillis() {
        return duracaoNanos() / 1_000_000.0;
    }

    public boolean temContadores() {
        return comparacoes >= 0 && trocas >= 0;
    }
}
