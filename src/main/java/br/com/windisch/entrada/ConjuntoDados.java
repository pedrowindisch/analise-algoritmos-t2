package br.com.windisch.entrada;

public final class ConjuntoDados {

    private final String nome;
    private final int[] valores;

    public ConjuntoDados(String nome, int[] valores) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("nome não pode ser vazio");
        }
        if (valores == null) {
            throw new IllegalArgumentException("valores não podem ser nulos");
        }
        this.nome = nome;
        this.valores = valores.clone();
    }

    public String nome() {
        return nome;
    }

    public int tamanho() {
        return valores.length;
    }

    public int[] copiarValores() {
        return valores.clone();
    }

    @Override
    public String toString() {
        return "ConjuntoDados[nome=" + nome + ", tamanho=" + valores.length + "]";
    }
}
