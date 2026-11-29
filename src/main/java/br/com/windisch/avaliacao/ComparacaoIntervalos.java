package br.com.windisch.avaliacao;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Compara, dois a dois, os intervalos de confiança dos algoritmos para o mesmo cenário e tamanho.
 * Se os intervalos não se sobrepõem, a diferença é considerada estatisticamente significativa
 * (95%); se se sobrepõem, a comparação é inconclusiva e deve ser complementada (ANOVA + Tukey).
 */
public final class ComparacaoIntervalos {

    public record Par(
            String cenario,
            int tamanho,
            String algoritmoA,
            IntervaloConfianca icA,
            String algoritmoB,
            IntervaloConfianca icB) {

        public boolean sobrepoe() {
            return icA.sobrepoe(icB);
        }

        public String conclusao() {
            if (sobrepoe()) {
                return "inconclusivo (ICs se sobrepoem)";
            }
            return (icA.media() < icB.media() ? algoritmoA : algoritmoB) + " mais rapido";
        }
    }

    private ComparacaoIntervalos() {
    }

    public static List<Par> comparar(List<ResultadoExperimento> resultados) {
        Map<String, List<ResultadoExperimento>> grupos = new LinkedHashMap<>();
        for (ResultadoExperimento resultado : resultados) {
            ResultadoAvaliacao r = resultado.resultadoFinal();
            grupos.computeIfAbsent(r.cenario() + "/" + r.tamanho(), chave -> new ArrayList<>()).add(resultado);
        }

        List<Par> pares = new ArrayList<>();
        for (List<ResultadoExperimento> grupo : grupos.values()) {
            for (int i = 0; i < grupo.size(); i++) {
                for (int j = i + 1; j < grupo.size(); j++) {
                    ResultadoAvaliacao a = grupo.get(i).resultadoFinal();
                    ResultadoAvaliacao b = grupo.get(j).resultadoFinal();
                    pares.add(new Par(a.cenario(), a.tamanho(),
                            a.algoritmo(), grupo.get(i).ic95(),
                            b.algoritmo(), grupo.get(j).ic95()));
                }
            }
        }
        return pares;
    }
}
