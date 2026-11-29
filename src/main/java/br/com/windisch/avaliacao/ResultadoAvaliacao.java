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

    /** Junta as execuções deste resultado com as de outro (mesmo algoritmo e conjunto). */
    public ResultadoAvaliacao combinar(ResultadoAvaliacao outro) {
        if (!algoritmo.equals(outro.algoritmo) || !conjunto.equals(outro.conjunto)) {
            throw new IllegalArgumentException("só é possível combinar resultados do mesmo experimento");
        }
        List<MetricasExecucao> todas = new java.util.ArrayList<>(execucoes);
        todas.addAll(outro.execucoes);
        return new ResultadoAvaliacao(algoritmo, conjunto, tamanho, todas);
    }

    /** Nome do cenário sem o sufixo de tamanho (ex.: "aleatorio/1000" -&gt; "aleatorio"). */
    public String cenario() {
        int barra = conjunto.indexOf('/');
        return barra < 0 ? conjunto : conjunto.substring(0, barra);
    }

    public double duracaoMinimaNanos() {
        return execucoes.stream().mapToDouble(MetricasExecucao::duracaoNanos).min().orElseThrow();
    }

    public double duracaoMaximaNanos() {
        return execucoes.stream().mapToDouble(MetricasExecucao::duracaoNanos).max().orElseThrow();
    }

    public double duracaoMediaNanos() {
        return execucoes.stream().mapToDouble(MetricasExecucao::duracaoNanos).average().orElseThrow();
    }

    public double duracaoMedianaNanos() {
        double[] duracoes = execucoes.stream()
                .mapToDouble(MetricasExecucao::duracaoNanos)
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

    public double duracaoMaximaMillis() {
        return duracaoMaximaNanos() / 1_000_000.0;
    }

    /** Repetições por lote (k) da primeira execução; as complementares podem ter k recalibrado. */
    public int repeticoesPorExecucao() {
        return execucoes.get(0).repeticoes();
    }

    public int quantidadeExecucoes() {
        return execucoes.size();
    }

    public double desvioPadraoMillis() {
        double[] tempos = temposMillis();
        return tempos.length < 2 ? 0 : Estatistica.desvioPadrao(tempos);
    }

    /** Intervalo de confiança da média do tempo (ms), usando a distribuição t com n - 1 g.l. */
    public IntervaloConfianca intervaloConfianca(double confianca) {
        double[] tempos = temposMillis();
        double media = Estatistica.media(tempos);
        if (tempos.length < 2) {
            return new IntervaloConfianca(media, 0, confianca);
        }
        double t = Estatistica.tCritico(confianca, tempos.length - 1);
        double semiAmplitude = t * Estatistica.desvioPadrao(tempos) / Math.sqrt(tempos.length);
        return new IntervaloConfianca(media, semiAmplitude, confianca);
    }

    /** Execuções necessárias para erro de 5% com 95% de confiança, estimadas a partir destas execuções. */
    public int tamanhoAmostraNecessario() {
        return tamanhoAmostraNecessario(0.95, 0.05);
    }

    public int tamanhoAmostraNecessario(double confianca, double erroRelativo) {
        double[] tempos = temposMillis();
        if (tempos.length < 2) {
            return tempos.length;
        }
        return Estatistica.tamanhoAmostra(tempos, confianca, erroRelativo);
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
