package br.com.windisch.avaliacao;

import java.util.Objects;

/**
 * Resultado das duas fases de um experimento (algoritmo x conjunto de dados).
 *
 * @param piloto           amostragem inicial
 * @param nNecessario      execuções necessárias calculadas a partir do piloto (erro 5%, confiança 95%)
 * @param limiteAtingido   true se o limite de execuções impediu atingir erro &lt;= 5%
 * @param resultadoFinal   execuções da fase final: n = max(nPiloto, nNecessario), complementadas
 *                         até o erro obtido ficar &lt;= 5% (ou até o limite)
 */
public record ResultadoExperimento(
        ResultadoAvaliacao piloto,
        int nNecessario,
        boolean limiteAtingido,
        ResultadoAvaliacao resultadoFinal) {

    public ResultadoExperimento {
        Objects.requireNonNull(piloto, "piloto");
        Objects.requireNonNull(resultadoFinal, "resultadoFinal");
    }

    public IntervaloConfianca ic95() {
        return resultadoFinal.intervaloConfianca(0.95);
    }
}
