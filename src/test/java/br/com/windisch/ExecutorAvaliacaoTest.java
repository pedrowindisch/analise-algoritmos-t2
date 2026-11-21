package br.com.windisch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.windisch.avaliacao.ExecutorAvaliacao;
import br.com.windisch.avaliacao.MetricasExecucao;
import br.com.windisch.avaliacao.ResultadoAvaliacao;
import br.com.windisch.entrada.ConjuntoDados;
import br.com.windisch.ordenacao.AlgoritmoOrdenacao;
import br.com.windisch.ordenacao.AlgoritmoOrdenacaoInstrumentado;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

public class ExecutorAvaliacaoTest {

    @Test
    public void registraMetricasDeTempoEValidaResultados() {
        ConjuntoDados conjunto = new ConjuntoDados("pequeno", new int[] {5, 1, 3, 2, 4});

        ResultadoAvaliacao resultado = new ExecutorAvaliacao(1, 3).executar(new OrdenacaoArrays(), conjunto);

        assertEquals("arrays-sort", resultado.algoritmo());
        assertEquals("pequeno", resultado.conjunto());
        assertEquals(5, resultado.tamanho());
        assertEquals(3, resultado.execucoes().size());
        assertTrue(resultado.todosCorretos());
        assertTrue(resultado.duracaoMediaNanos() >= 0);
        assertTrue(resultado.execucoes().stream()
                .allMatch(execucao -> execucao.fimNanos() >= execucao.inicioNanos()));
    }

    @Test
    public void sinalizaAlgoritmosQueNaoOrdenam() {
        ConjuntoDados conjunto = new ConjuntoDados("desordenado", new int[] {2, 1});

        ResultadoAvaliacao resultado = new ExecutorAvaliacao(0, 1).executar(new OrdenacaoNula(), conjunto);

        assertFalse(resultado.todosCorretos());
    }

    @Test
    public void capturaContadoresOpcionaisDeComparacoesETrocas() {
        ConjuntoDados conjunto = new ConjuntoDados("contado", new int[] {2, 1});

        ResultadoAvaliacao resultado = new ExecutorAvaliacao(0, 1).executar(new OrdenacaoContada(), conjunto);

        MetricasExecucao execucao = resultado.execucoes().get(0);
        assertTrue(execucao.temContadores());
        assertTrue(execucao.comparacoes() > 0);
        assertTrue(execucao.trocas() > 0);
        assertEquals(execucao.comparacoes(), resultado.totalComparacoes());
        assertEquals(execucao.trocas(), resultado.totalTrocas());
    }

    private static final class OrdenacaoNula implements AlgoritmoOrdenacao {

        @Override
        public String nome() {
            return "nula";
        }

        @Override
        public void ordenar(int[] valores) {
        }
    }

    private static final class OrdenacaoArrays implements AlgoritmoOrdenacao {

        @Override
        public String nome() {
            return "arrays-sort";
        }

        @Override
        public void ordenar(int[] valores) {
            Arrays.sort(valores);
        }
    }

    private static final class OrdenacaoContada implements AlgoritmoOrdenacaoInstrumentado {

        private long comparacoes;
        private long trocas;

        @Override
        public String nome() {
            return "contada";
        }

        @Override
        public void ordenar(int[] valores) {
            if (valores.length < 2) {
                return;
            }
            comparacoes++;
            if (valores[0] > valores[1]) {
                trocas++;
                int temporario = valores[0];
                valores[0] = valores[1];
                valores[1] = temporario;
            }
        }

        @Override
        public long comparacoes() {
            return comparacoes;
        }

        @Override
        public long trocas() {
            return trocas;
        }

        @Override
        public void reiniciarContadores() {
            comparacoes = 0;
            trocas = 0;
        }
    }
}
