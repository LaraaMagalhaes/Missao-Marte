package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DeslocamentoTest {

    private static final float DELTA = 0.0001f;

    @Test
    @DisplayName("parado, fica no ponto e já está concluído")
    void parado() {
        Deslocamento deslocamento = Deslocamento.parado(10f, 20f);

        assertEquals(10f, deslocamento.x(), DELTA);
        assertEquals(20f, deslocamento.y(), DELTA);
        assertTrue(deslocamento.concluido());
    }

    @Test
    @DisplayName("vai do ponto atual ao destino no tempo pedido, sem passar dele")
    void chegaNoTempo() {
        Deslocamento deslocamento = Deslocamento.parado(0f, 0f);
        deslocamento.irPara(100f, -40f, 0.2f);

        deslocamento.avancar(0.1f);
        assertFalse(deslocamento.concluido());
        assertTrue(deslocamento.x() > 50f, "desacelera no fim: na metade do tempo já passou da metade");

        deslocamento.avancar(5f);
        assertTrue(deslocamento.concluido());
        assertEquals(100f, deslocamento.x(), DELTA);
        assertEquals(-40f, deslocamento.y(), DELTA);
    }

    @Test
    @DisplayName("um novo movimento no meio do caminho parte de onde o desenho está")
    void semSaltos() {
        Deslocamento deslocamento = Deslocamento.parado(0f, 0f);
        deslocamento.irPara(100f, 0f, 1f);
        deslocamento.avancar(0.5f);
        float meio = deslocamento.x();

        deslocamento.irPara(100f, 100f, 1f);

        assertEquals(meio, deslocamento.x(), DELTA);
        assertEquals(0f, deslocamento.y(), DELTA);
    }

    @Test
    @DisplayName("posicionar move direto, sem animação; tempo negativo é ignorado")
    void posicionarSemAnimacao() {
        Deslocamento deslocamento = Deslocamento.parado(0f, 0f);
        deslocamento.irPara(50f, 50f, 1f);
        deslocamento.avancar(-3f);
        assertEquals(0f, deslocamento.x(), DELTA);

        deslocamento.posicionar(7f, 8f);

        assertTrue(deslocamento.concluido());
        assertEquals(7f, deslocamento.x(), DELTA);
    }

    @Test
    @DisplayName("a suavização começa em 0, termina em 1 e nunca volta atrás")
    void suavizacaoMonotona() {
        assertEquals(0f, Deslocamento.suavizar(0f), DELTA);
        assertEquals(1f, Deslocamento.suavizar(1f), DELTA);
        float anterior = 0f;
        for (int i = 1; i <= 20; i++) {
            float valor = Deslocamento.suavizar(i / 20f);
            assertTrue(valor >= anterior);
            anterior = valor;
        }
    }
}
