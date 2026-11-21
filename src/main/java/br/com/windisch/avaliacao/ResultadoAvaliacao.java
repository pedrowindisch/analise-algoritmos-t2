package br.com.windisch.avaliacao;

import java.util.List;
import java.util.Objects;

public record ResultadoAvaliacao(
        String algoritmo,
        String conjunto,
        int tamanho,
        List<MetricasExecucao> execucoes) {

    public ResultadoAvaliacao {
        Objects.requireNonNull(algoritmo, "algoritmo");
        Objects.requireNonNull(conjunto, "conjunto");
        execucoes = List.copyOf(execucoes);
        if (execucoes.isEmpty()) {
            throw new IllegalArgumentException("execucoes não podem ser vazias");
        }
    }

    public long duracaoMinimaNanos() {
        return execucoes.stream().mapToLong(MetricasExecucao::duracaoNanos).min().orElseThrow();
    }

    public long duracaoMaximaNanos() {
        return execucoes.stream().mapToLong(MetricasExecucao::duracaoNanos).max().orElseThrow();
    }

    public double duracaoMediaNanos() {
        return execucoes.stream().mapToLong(MetricasExecucao::duracaoNanos).average().orElseThrow();
    }

    public double duracaoMedianaNanos() {
        long[] duracoes = execucoes.stream()
                .mapToLong(MetricasExecucao::duracaoNanos)
                .sorted()
                .toArray();
        int meio = duracoes.length / 2;
        if (duracoes.length % 2 == 1) {
            return duracoes[meio];
        }
        return (duracoes[meio - 1] + duracoes[meio]) / 2.0;
    }

    public double duracaoMinimaMillis() {
        return duracaoMinimaNanos() / 1_000_000.0;
    }

    public double duracaoMediaMillis() {
        return duracaoMediaNanos() / 1_000_000.0;
    }

    public double duracaoMedianaMillis() {
        return duracaoMedianaNanos() / 1_000_000.0;
    }

    public double[] temposMillis() {
        return execucoes.stream().mapToDouble(MetricasExecucao::duracaoMillis).toArray();
    }

    public int tamanhoAmostraNecessario() {
        double[] tempos = temposMillis();
        if (tempos.length < 2) {
            return tempos.length;
        }

        double soma = 0;
        for (double tempo : tempos) {
            soma += tempo;
        }
        double media = soma / tempos.length;

        double somaQuadrados = 0;
        for (double tempo : tempos) {
            double diferenca = tempo - media;
            somaQuadrados += diferenca * diferenca;
        }
        double desvioPadrao = Math.sqrt(somaQuadrados / (tempos.length - 1));
        double n = Math.ceil(Math.pow((2.776 * desvioPadrao) / (0.05 * media), 2));
        return (int) n;
    }

    public boolean todosCorretos() {
        return execucoes.stream().allMatch(MetricasExecucao::correto);
    }

    public boolean temContadores() {
        return execucoes.stream().allMatch(MetricasExecucao::temContadores);
    }

    public long totalComparacoes() {
        return execucoes.stream().mapToLong(MetricasExecucao::comparacoes).sum();
    }

    public long totalTrocas() {
        return execucoes.stream().mapToLong(MetricasExecucao::trocas).sum();
    }

    public long primeiroInicioNanos() {
        return execucoes.stream().mapToLong(MetricasExecucao::inicioNanos).min().orElseThrow();
    }

    public long ultimoFimNanos() {
        return execucoes.stream().mapToLong(MetricasExecucao::fimNanos).max().orElseThrow();
    }
}
