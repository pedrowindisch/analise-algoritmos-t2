package br.com.windisch.avaliacao;

/** Intervalo de confiança para a média: media ± semiAmplitude. */
public record IntervaloConfianca(double media, double semiAmplitude, double confianca) {

    public double inferior() {
        return media - semiAmplitude;
    }

    public double superior() {
        return media + semiAmplitude;
    }

    /** Erro relativo obtido (semiamplitude / média). */
    public double erroRelativo() {
        return media == 0 ? 0 : semiAmplitude / media;
    }

    public boolean sobrepoe(IntervaloConfianca outro) {
        return inferior() <= outro.superior() && outro.inferior() <= superior();
    }
}
