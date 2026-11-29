package br.com.windisch.avaliacao;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Grava os dados dos experimentos em CSV (separador vírgula, decimal com ponto):
 * <ul>
 *   <li>{@code execucoes.csv}: uma linha por execução medida (piloto e final), tempo bruto em ns;</li>
 *   <li>{@code resumo.csv}: estatísticas da fase final por algoritmo/cenário/tamanho, com IC 95%;</li>
 *   <li>{@code comparacao_ic.csv}: comparação dois a dois dos intervalos de confiança.</li>
 * </ul>
 */
public final class ExportadorCsv {

    private ExportadorCsv() {
    }

    public static void exportar(Path diretorio, List<ResultadoExperimento> resultados) throws IOException {
        Files.createDirectories(diretorio);
        exportarExecucoes(diretorio.resolve("execucoes.csv"), resultados);
        exportarResumo(diretorio.resolve("resumo.csv"), resultados);
        exportarComparacao(diretorio.resolve("comparacao_ic.csv"), ComparacaoIntervalos.comparar(resultados));
    }

    static void exportarExecucoes(Path arquivo, List<ResultadoExperimento> resultados) throws IOException {
        try (PrintWriter saida = abrir(arquivo)) {
            saida.println("fase,algoritmo,cenario,tamanho,execucao,repeticoes_lote,tempo_lote_ns,tempo_ns,tempo_ms,correto");
            for (ResultadoExperimento resultado : resultados) {
                escreverExecucoes(saida, "piloto", resultado.piloto());
                escreverExecucoes(saida, "final", resultado.resultadoFinal());
            }
        }
    }

    private static void escreverExecucoes(PrintWriter saida, String fase, ResultadoAvaliacao resultado) {
        List<MetricasExecucao> execucoes = resultado.execucoes();
        for (int i = 0; i < execucoes.size(); i++) {
            MetricasExecucao execucao = execucoes.get(i);
            saida.printf(Locale.ROOT, "%s,%s,%s,%d,%d,%d,%d,%.3f,%.9f,%s%n",
                    fase, resultado.algoritmo(), resultado.cenario(), resultado.tamanho(), i + 1,
                    execucao.repeticoes(), execucao.duracaoLoteNanos(),
                    execucao.duracaoNanos(), execucao.duracaoMillis(), execucao.correto());
        }
    }

    static void exportarResumo(Path arquivo, List<ResultadoExperimento> resultados) throws IOException {
        try (PrintWriter saida = abrir(arquivo)) {
            saida.println("algoritmo,cenario,tamanho,repeticoes_lote,n_piloto,media_piloto_ms,desvio_piloto_ms,n_necessario,"
                    + "limite_atingido,n_final,min_ms,max_ms,mediana_ms,media_ms,desvio_ms,"
                    + "ic95_inferior_ms,ic95_superior_ms,erro_relativo,todos_corretos");
            for (ResultadoExperimento resultado : resultados) {
                ResultadoAvaliacao piloto = resultado.piloto();
                ResultadoAvaliacao r = resultado.resultadoFinal();
                IntervaloConfianca ic = resultado.ic95();
                saida.printf(Locale.ROOT,
                        "%s,%s,%d,%d,%d,%.9f,%.9f,%d,%s,%d,%.9f,%.9f,%.9f,%.9f,%.9f,%.9f,%.9f,%.4f,%s%n",
                        r.algoritmo(), r.cenario(), r.tamanho(), r.repeticoesPorExecucao(),
                        piloto.quantidadeExecucoes(), piloto.duracaoMediaMillis(), piloto.desvioPadraoMillis(),
                        resultado.nNecessario(), resultado.limiteAtingido(), r.quantidadeExecucoes(),
                        r.duracaoMinimaMillis(), r.duracaoMaximaMillis(), r.duracaoMedianaMillis(),
                        r.duracaoMediaMillis(), r.desvioPadraoMillis(),
                        ic.inferior(), ic.superior(), ic.erroRelativo(),
                        piloto.todosCorretos() && r.todosCorretos());
            }
        }
    }

    static void exportarComparacao(Path arquivo, List<ComparacaoIntervalos.Par> pares) throws IOException {
        try (PrintWriter saida = abrir(arquivo)) {
            saida.println("cenario,tamanho,algoritmo_a,ic_a_inferior_ms,ic_a_superior_ms,"
                    + "algoritmo_b,ic_b_inferior_ms,ic_b_superior_ms,sobrepoem,conclusao");
            for (ComparacaoIntervalos.Par par : pares) {
                saida.printf(Locale.ROOT, "%s,%d,%s,%.9f,%.9f,%s,%.9f,%.9f,%s,%s%n",
                        par.cenario(), par.tamanho(),
                        par.algoritmoA(), par.icA().inferior(), par.icA().superior(),
                        par.algoritmoB(), par.icB().inferior(), par.icB().superior(),
                        par.sobrepoe(), par.conclusao());
            }
        }
    }

    private static PrintWriter abrir(Path arquivo) throws IOException {
        return new PrintWriter(Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8));
    }
}
