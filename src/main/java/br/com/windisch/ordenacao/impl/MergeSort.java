package br.com.windisch.ordenacao.impl;

import br.com.windisch.ordenacao.AlgoritmoOrdenacao;

public class MergeSort implements AlgoritmoOrdenacao {

    @Override
    public String nome() {
        return "Merge sort";
    }

    @Override
    public void ordenar(int[] valores) {
        mergeSort(valores);
    }
    
    private void mergeSort(int[] valores) {
        if (valores.length <= 1) {
            return;
        }

        int meio = valores.length / 2;
        int[] esquerda = new int[meio];
        int[] direita = new int[valores.length - meio];

        copiar(valores, esquerda, 0, meio);
        copiar(valores, direita, meio, valores.length);

        mergeSort(esquerda);
        mergeSort(direita);

        merge(valores, esquerda, direita);
    }

    private void merge(int[] valores, int[] esquerda, int[] direita) {
        int i = 0, j = 0, k = 0;

        while (i < esquerda.length && j < direita.length) {
            if (esquerda[i] <= direita[j]) {
                valores[k++] = esquerda[i++];
            } else {
                valores[k++] = direita[j++];
            }
        }

        while (i < esquerda.length) {
            valores[k++] = esquerda[i++];
        }

        while (j < direita.length) {
            valores[k++] = direita[j++];
        }
    }

    private void copiar(int[] origem, int[] destino, int inicio, int fim) {
        for (int i = inicio; i < fim; i++) {
            destino[i - inicio] = origem[i];
        }
    }


    
}