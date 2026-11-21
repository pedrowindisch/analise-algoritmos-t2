package br.com.windisch.ordenacao;

public interface AlgoritmoOrdenacaoInstrumentado extends AlgoritmoOrdenacao {

    long comparacoes();

    long trocas();

    void reiniciarContadores();
}
