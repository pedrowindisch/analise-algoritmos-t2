package br.com.windisch.avaliacao;

import java.util.List;
import java.util.Locale;

public final class RelatorioAvaliacao {

    private RelatorioAvaliacao() {
    }

    public static void imprimir(List<ResultadoAvaliacao> resultados) {
        System.out.print(formatar(resultados));
    }

    public static String formatar(List<ResultadoAvaliacao> resultados) {
        StringBuilder saida = new StringBuilder();
        saida.append(String.format(Locale.ROOT,
                "%-26s %-20s %8s %12s %12s %12s %14s %6s%n",
                "Algoritmo", "Conjunto", "Tamanho", "Min (ms)", "Media (ms)", "Mediana (ms)",
                "N_Necessario", "OK"));
        saida.append("-".repeat(117)).append(System.lineSeparator());

        for (ResultadoAvaliacao resultado : resultados) {
            saida.append(String.format(Locale.ROOT,
                    "%-26s %-20s %8d %12.4f %12.4f %12.4f %14d %6s%n",
                    resultado.algoritmo(),
                    resultado.conjunto(),
                    resultado.tamanho(),
                    resultado.duracaoMinimaMillis(),
                    resultado.duracaoMediaMillis(),
                    resultado.duracaoMedianaMillis(),
                    resultado.tamanhoAmostraNecessario(),
                    resultado.todosCorretos() ? "sim" : "NAO"));
        }
        return saida.toString();
    }

    public static void imprimirExperimentos(List<ResultadoExperimento> resultados) {
        System.out.print(formatarExperimentos(resultados));
    }

    public static String formatarExperimentos(List<ResultadoExperimento> resultados) {
        StringBuilder saida = new StringBuilder();
        saida.append(String.format(Locale.ROOT,
                "%-22s %-14s %8s %7s %6s %7s %11s %11s %11s %11s %27s %7s %4s%n",
                "Algoritmo", "Cenario", "N", "k", "n_nec", "n_final", "Min (us)", "Max (us)", "Mediana",
                "Media (us)", "IC 95% (us)", "Erro", "OK"));
        saida.append("-".repeat(154)).append(System.lineSeparator());

        for (ResultadoExperimento resultado : resultados) {
            ResultadoAvaliacao r = resultado.resultadoFinal();
            IntervaloConfianca ic = resultado.ic95();
            saida.append(String.format(Locale.ROOT,
                    "%-22s %-14s %8d %7d %6d %7d %11.3f %11.3f %11.3f %11.3f %27s %6.1f%% %4s%n",
                    r.algoritmo(), r.cenario(), r.tamanho(), r.repeticoesPorExecucao(),
                    resultado.nNecessario(), r.quantidadeExecucoes(),
                    r.duracaoMinimaMillis() * 1000, r.duracaoMaximaMillis() * 1000,
                    r.duracaoMedianaMillis() * 1000, r.duracaoMediaMillis() * 1000,
                    String.format(Locale.ROOT, "[%.3f; %.3f]", ic.inferior() * 1000, ic.superior() * 1000),
                    ic.erroRelativo() * 100,
                    resultado.piloto().todosCorretos() && r.todosCorretos() ? "sim" : "NAO"));
        }

        saida.append(System.lineSeparator()).append("Comparacao dos intervalos de confianca (95%)")
                .append(System.lineSeparator());
        for (ComparacaoIntervalos.Par par : ComparacaoIntervalos.comparar(resultados)) {
            saida.append(String.format(Locale.ROOT, "  %-14s %8d  %-22s x %-22s -> %s%n",
                    par.cenario(), par.tamanho(), par.algoritmoA(), par.algoritmoB(), par.conclusao()));
        }
        return saida.toString();
    }
}
