package br.com.windisch.ordenacao.impl;

import br.com.windisch.ordenacao.AlgoritmoOrdenacao;

import java.util.Arrays;

public class QuickSortIterativo implements AlgoritmoOrdenacao {

    @Override
    public String nome() {
        return "Quick sort iterativo";
    }

    @Override
    public void ordenar(int[] valores) {
        if (valores.length < 2) {
            return;
        }

        int[] pilha = new int[64];
        int topo = 0;
        pilha[topo++] = 0;
        pilha[topo++] = valores.length - 1;

        while (topo > 0) {
            int fim = pilha[--topo];
            int inicio = pilha[--topo];

            if (inicio >= fim) {
                continue;
            }

            int pivo = particionar(valores, inicio, fim);

            if (pivo + 1 < fim) {
                pilha = garantirCapacidade(pilha, topo + 2);
                pilha[topo++] = pivo + 1;
                pilha[topo++] = fim;
            }

            if (inicio < pivo) {
                pilha = garantirCapacidade(pilha, topo + 2);
                pilha[topo++] = inicio;
                pilha[topo++] = pivo;
            }
        }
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

    private int[] garantirCapacidade(int[] pilha, int necessario) {
        if (necessario <= pilha.length) {
            return pilha;
        }

        int novoTamanho = pilha.length;
        while (novoTamanho < necessario) {
            novoTamanho *= 2;
        }
        return Arrays.copyOf(pilha, novoTamanho);
    }
}
