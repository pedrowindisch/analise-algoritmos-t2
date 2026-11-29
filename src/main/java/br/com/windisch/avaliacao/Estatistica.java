package br.com.windisch.avaliacao;

/**
 * Funções estatísticas usadas na análise experimental.
 *
 * <p>Inclui o quantil da distribuição t de Student (calculado numericamente a partir
 * da função beta incompleta regularizada), para que o intervalo de confiança e o
 * tamanho de amostra usem o valor crítico correto para qualquer número de execuções.
 */
public final class Estatistica {

    private Estatistica() {
    }

    public static double media(double[] valores) {
        exigirValores(valores, 1);
        double soma = 0;
        for (double valor : valores) {
            soma += valor;
        }
        return soma / valores.length;
    }

    /** Desvio padrão amostral (divisor n - 1). */
    public static double desvioPadrao(double[] valores) {
        exigirValores(valores, 2);
        double media = media(valores);
        double somaQuadrados = 0;
        for (double valor : valores) {
            double diferenca = valor - media;
            somaQuadrados += diferenca * diferenca;
        }
        return Math.sqrt(somaQuadrados / (valores.length - 1));
    }

    /**
     * Valor crítico bicaudal da distribuição t: t tal que P(-t &lt; T &lt; t) = confianca.
     * Ex.: tCritico(0.95, 4) = 2,776.
     */
    public static double tCritico(double confianca, int grausLiberdade) {
        if (confianca <= 0 || confianca >= 1) {
            throw new IllegalArgumentException("confianca deve estar entre 0 e 1");
        }
        if (grausLiberdade < 1) {
            throw new IllegalArgumentException("grausLiberdade deve ser >= 1");
        }
        double alvo = 1 - (1 - confianca) / 2; // ex.: 0,975
        double inferior = 0;
        double superior = 1_000;
        for (int i = 0; i < 200; i++) {
            double meio = (inferior + superior) / 2;
            if (cdfT(meio, grausLiberdade) < alvo) {
                inferior = meio;
            } else {
                superior = meio;
            }
        }
        return (inferior + superior) / 2;
    }

    /**
     * Número de execuções necessário para obter erro relativo {@code erroRelativo}
     * com o nível de confiança dado: n = (t * s / (erro * média))^2.
     */
    public static int tamanhoAmostra(double[] amostraPiloto, double confianca, double erroRelativo) {
        exigirValores(amostraPiloto, 2);
        double media = media(amostraPiloto);
        double desvio = desvioPadrao(amostraPiloto);
        if (media <= 0) {
            return amostraPiloto.length;
        }
        double t = tCritico(confianca, amostraPiloto.length - 1);
        return (int) Math.ceil(Math.pow((t * desvio) / (erroRelativo * media), 2));
    }

    /** Função de distribuição acumulada da t de Student. */
    static double cdfT(double t, int grausLiberdade) {
        double x = grausLiberdade / (grausLiberdade + t * t);
        double cauda = 0.5 * betaIncompletaRegularizada(x, grausLiberdade / 2.0, 0.5);
        return t >= 0 ? 1 - cauda : cauda;
    }

    static double betaIncompletaRegularizada(double x, double a, double b) {
        if (x <= 0) {
            return 0;
        }
        if (x >= 1) {
            return 1;
        }
        double ln = lnGama(a + b) - lnGama(a) - lnGama(b) + a * Math.log(x) + b * Math.log(1 - x);
        double fator = Math.exp(ln);
        if (x < (a + 1) / (a + b + 2)) {
            return fator * fracaoContinuaBeta(x, a, b) / a;
        }
        return 1 - fator * fracaoContinuaBeta(1 - x, b, a) / b;
    }

    /** Fração contínua da beta incompleta (método de Lentz modificado). */
    private static double fracaoContinuaBeta(double x, double a, double b) {
        final double minimo = 1e-300;
        final double precisao = 1e-15;
        double qab = a + b;
        double qap = a + 1;
        double qam = a - 1;
        double c = 1;
        double d = 1 - qab * x / qap;
        if (Math.abs(d) < minimo) {
            d = minimo;
        }
        d = 1 / d;
        double h = d;
        for (int m = 1; m <= 500; m++) {
            int m2 = 2 * m;
            double aa = m * (b - m) * x / ((qam + m2) * (a + m2));
            d = 1 + aa * d;
            if (Math.abs(d) < minimo) {
                d = minimo;
            }
            c = 1 + aa / c;
            if (Math.abs(c) < minimo) {
                c = minimo;
            }
            d = 1 / d;
            h *= d * c;
            aa = -(a + m) * (qab + m) * x / ((a + m2) * (qap + m2));
            d = 1 + aa * d;
            if (Math.abs(d) < minimo) {
                d = minimo;
            }
            c = 1 + aa / c;
            if (Math.abs(c) < minimo) {
                c = minimo;
            }
            d = 1 / d;
            double delta = d * c;
            h *= delta;
            if (Math.abs(delta - 1) < precisao) {
                break;
            }
        }
        return h;
    }

    /** Logaritmo da função gama (aproximação de Lanczos). */
    private static double lnGama(double x) {
        double[] coeficientes = {
                76.18009172947146, -86.50532032941677, 24.01409824083091,
                -1.231739572450155, 0.1208650973866179e-2, -0.5395239384953e-5
        };
        double y = x;
        double tmp = x + 5.5;
        tmp -= (x + 0.5) * Math.log(tmp);
        double serie = 1.000000000190015;
        for (double coeficiente : coeficientes) {
            serie += coeficiente / ++y;
        }
        return -tmp + Math.log(2.5066282746310005 * serie / x);
    }

    private static void exigirValores(double[] valores, int minimo) {
        if (valores == null || valores.length < minimo) {
            throw new IllegalArgumentException("são necessários pelo menos " + minimo + " valores");
        }
    }
}
