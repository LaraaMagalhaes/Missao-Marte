package br.edu.unifor.missaomarte.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Fase 7: regra do inimigo patrulheiro, sem janela nem libGDX. */
class MovimentoPatrulhaTest {

    private final Mapa mapa = new Mapa(2); // de -2 a 2

    @Test
    @DisplayName("anda uma casa por turno no sentido atual, sem mudar de linha")
    void andaEmLinhaReta() {
        MovimentoPatrulha patrulha = new MovimentoPatrulha(Direcao.DIREITA);
        assertEquals(new Posicao(1, 0), patrulha.proximaPosicao(new Posicao(0, 0), mapa));
        assertEquals(new Posicao(-1, 1), new MovimentoPatrulha(Direcao.ESQUERDA).proximaPosicao(new Posicao(0, 1), mapa));
    }

    @Test
    @DisplayName("na borda, inverte o sentido e volta uma casa")
    void inverteNaBorda() {
        MovimentoPatrulha patrulha = new MovimentoPatrulha(Direcao.DIREITA);
        assertEquals(new Posicao(1, 0), patrulha.proximaPosicao(new Posicao(2, 0), mapa));
        assertEquals(Direcao.ESQUERDA, patrulha.sentido());
        assertEquals(new Posicao(-1, 0), patrulha.proximaPosicao(new Posicao(-2, 0), mapa));
        assertEquals(Direcao.DIREITA, patrulha.sentido());
    }

    @Test
    @DisplayName("vai e volta pela linha inteira sem nunca sair do mapa, dentro do Inimigo de sempre")
    void nuncaSaiDoMapa() {
        Inimigo inimigo = new Inimigo(new Posicao(0, -1), new MovimentoPatrulha(Direcao.DIREITA));
        int[] esperadoX = {1, 2, 1, 0, -1, -2, -1, 0, 1, 2};
        for (int x : esperadoX) {
            inimigo.mover(mapa);
            assertEquals(new Posicao(x, -1), inimigo.posicao());
            assertTrue(mapa.contem(inimigo.posicao()));
        }
    }

    @Test
    @DisplayName("patrulheiro é previsível; inimigo aleatório não (a tela destaca só o patrulheiro)")
    void previsivel() {
        assertTrue(new Inimigo(new Posicao(0, 0), new MovimentoPatrulha(Direcao.DIREITA)).previsivel());
        assertFalse(new Inimigo(new Posicao(0, 0), new MovimentoAleatorio(new java.util.Random(1))).previsivel());
    }

    @Test
    @DisplayName("sentido inicial é obrigatório")
    void sentidoObrigatorio() {
        assertThrows(NullPointerException.class, () -> new MovimentoPatrulha(null));
    }
}
