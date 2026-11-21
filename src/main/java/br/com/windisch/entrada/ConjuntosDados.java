package br.com.windisch.entrada;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

public final class ConjuntosDados {

    private ConjuntosDados() {
    }

    public static ConjuntoDados de(String nome, int... valores) {
        return new ConjuntoDados(nome, valores);
    }

    public static ConjuntoDados aleatorio(String nome, int tamanho) {
        exigirTamanho(tamanho);
        SplittableRandom aleatorio = new SplittableRandom(42);
        int[] valores = new int[tamanho];
        for (int i = 0; i < tamanho; i++) {
            valores[i] = aleatorio.nextInt();
        }
        return new ConjuntoDados(nome, valores);
    }

    public static ConjuntoDados ordenado(String nome, int tamanho) {
        exigirTamanho(tamanho);
        return new ConjuntoDados(nome, valoresCrescentes(tamanho));
    }

    public static ConjuntoDados invertido(String nome, int tamanho) {
        exigirTamanho(tamanho);
        int[] valores = valoresCrescentes(tamanho);
        for (int esquerda = 0, direita = valores.length - 1; esquerda < direita; esquerda++, direita--) {
            int temporario = valores[esquerda];
            valores[esquerda] = valores[direita];
            valores[direita] = temporario;
        }
        return new ConjuntoDados(nome, valores);
    }

    public static ConjuntoDados quaseOrdenado(String nome, int tamanho, double proporcaoTrocas) {
        exigirTamanho(tamanho);
        if (proporcaoTrocas < 0 || proporcaoTrocas > 1) {
            throw new IllegalArgumentException("proporcaoTrocas deve estar entre 0 e 1");
        }
        int[] valores = valoresCrescentes(tamanho);
        SplittableRandom aleatorio = new SplittableRandom(42);
        int trocas = (int) Math.round(tamanho * proporcaoTrocas);
        for (int i = 0; i < trocas; i++) {
            int a = aleatorio.nextInt(tamanho);
            int b = aleatorio.nextInt(tamanho);
            int temporario = valores[a];
            valores[a] = valores[b];
            valores[b] = temporario;
        }
        return new ConjuntoDados(nome, valores);
    }

    public static ConjuntoDados comDuplicados(String nome, int tamanho, int valoresDistintos) {
        exigirTamanho(tamanho);
        if (valoresDistintos < 1) {
            throw new IllegalArgumentException("valoresDistintos deve ser >= 1");
        }
        SplittableRandom aleatorio = new SplittableRandom(42);
        int[] valores = new int[tamanho];
        for (int i = 0; i < tamanho; i++) {
            valores[i] = aleatorio.nextInt(valoresDistintos);
        }
        return new ConjuntoDados(nome, valores);
    }

    public static List<ConjuntoDados> serie(int[] tamanhos) {
        if (tamanhos == null || tamanhos.length == 0) {
            throw new IllegalArgumentException("tamanhos não podem ser vazios");
        }
        List<ConjuntoDados> conjuntos = new ArrayList<>(tamanhos.length * 4);
        for (int tamanho : tamanhos) {
            exigirTamanho(tamanho);
            conjuntos.add(aleatorio("aleatorio/" + tamanho, tamanho));
            conjuntos.add(ordenado("ordenado/" + tamanho, tamanho));
            conjuntos.add(invertido("invertido/" + tamanho, tamanho));
            conjuntos.add(quaseOrdenado("quaseOrdenado/" + tamanho, tamanho, 0.05));
        }
        return conjuntos;
    }

    private static int[] valoresCrescentes(int tamanho) {
        int[] valores = new int[tamanho];
        for (int i = 0; i < tamanho; i++) {
            valores[i] = i;
        }
        return valores;
    }

    private static void exigirTamanho(int tamanho) {
        if (tamanho < 0) {
            throw new IllegalArgumentException("tamanho deve ser >= 0");
        }
    }
}
