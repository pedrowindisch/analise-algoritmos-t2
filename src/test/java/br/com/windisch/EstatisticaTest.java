package br.com.windisch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.windisch.avaliacao.Estatistica;
import br.com.windisch.avaliacao.IntervaloConfianca;

import org.junit.jupiter.api.Test;

public class EstatisticaTest {

    @Test
    public void valoresCriticosDaDistribuicaoTConferemComATabela() {
        assertEquals(12.706, Estatistica.tCritico(0.95, 1), 1e-3);
        assertEquals(2.776, Estatistica.tCritico(0.95, 4), 1e-3);
        assertEquals(2.262, Estatistica.tCritico(0.95, 9), 1e-3);
        assertEquals(2.045, Estatistica.tCritico(0.95, 29), 1e-3);
        assertEquals(1.962, Estatistica.tCritico(0.95, 1000), 1e-3);
    }

    @Test
    public void calculaMediaEDesvioPadraoAmostral() {
        double[] valores = {2, 4, 4, 4, 5, 5, 7, 9};
        assertEquals(5.0, Estatistica.media(valores), 1e-12);
        assertEquals(2.138, Estatistica.desvioPadrao(valores), 1e-3);
    }

    @Test
    public void tamanhoDeAmostraSegueAFormula() {
        double[] piloto = {10, 12, 9, 11, 13};
        double t = Estatistica.tCritico(0.95, 4);
        double esperado = Math.ceil(Math.pow(t * Estatistica.desvioPadrao(piloto) / (0.05 * 11), 2));
        assertEquals((int) esperado, Estatistica.tamanhoAmostra(piloto, 0.95, 0.05));
    }

    @Test
    public void detectaSobreposicaoDeIntervalos() {
        IntervaloConfianca a = new IntervaloConfianca(10, 1, 0.95);
        IntervaloConfianca b = new IntervaloConfianca(10.5, 1, 0.95);
        IntervaloConfianca c = new IntervaloConfianca(20, 1, 0.95);
        assertTrue(a.sobrepoe(b));
        assertFalse(a.sobrepoe(c));
        assertEquals(0.1, a.erroRelativo(), 1e-12);
    }
}
