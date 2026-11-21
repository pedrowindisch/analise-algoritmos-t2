package br.com.windisch.ordenacao.impl;

import br.com.windisch.ordenacao.AlgoritmoOrdenacao;

public class QuickSortRecursivo implements AlgoritmoOrdenacao {

    @Override
    public String nome() {
        return "Quick sort recursivo";
    }

    @Override
    public void ordenar(int[] valores) {
        quickSort(valores, 0, valores.length - 1);
    }

    private void quickSort(int[] valores, int inicio, int fim) {
        if (inicio >= fim) {
            return;
        }

        int pivo = particionar(valores, inicio, fim);
        quickSort(valores, inicio, pivo);
        quickSort(valores, pivo + 1, fim);
    }

    private int particionar(int[] valores, int inicio, int fim) {
        int pivo = valores[(inicio + fim) >>> 1];
        int i = inicio - 1;
        int j = fim + 1;

        while (true) {
            do {
                i++;
            } while (valores[i] < pivo);

            do {
                j--;
            } while (valores[j] > pivo);

            if (i >= j) {
                return j;
            }

            trocar(valores, i, j);
        }
    }

    private void trocar(int[] valores, int i, int j) {
        int temporario = valores[i];
        valores[i] = valores[j];
        valores[j] = temporario;
    }
}
