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
}
