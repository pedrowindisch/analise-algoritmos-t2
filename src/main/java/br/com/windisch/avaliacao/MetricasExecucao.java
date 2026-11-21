package br.com.windisch.avaliacao;

public record MetricasExecucao(
        long inicioNanos,
        long fimNanos,
        boolean correto,
        long comparacoes,
        long trocas) {

    public MetricasExecucao {
        if (fimNanos < inicioNanos) {
            throw new IllegalArgumentException("fimNanos deve ser maior ou igual a inicioNanos");
        }
    }

    public long duracaoNanos() {
        return fimNanos - inicioNanos;
    }

    public double duracaoMillis() {
        return duracaoNanos() / 1_000_000.0;
    }

    public boolean temContadores() {
        return comparacoes >= 0 && trocas >= 0;
    }
}
