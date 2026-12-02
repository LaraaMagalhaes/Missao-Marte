package br.edu.unifor.missaomarte.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MapaTest {

    @Test
    @DisplayName("os limites -raio e +raio fazem parte do mapa")
    void limitesInclusivos() {
        Mapa mapa = new Mapa(5);

        assertTrue(mapa.contem(new Posicao(-5, -5)));
        assertTrue(mapa.contem(new Posicao(5, 5)));
        assertFalse(mapa.contem(new Posicao(6, 0)));
        assertFalse(mapa.contem(new Posicao(0, -6)));
        assertEquals(121, mapa.totalCelulas());
    }

    @Test
    @DisplayName("rejeita raio fora do intervalo permitido")
    void rejeitaRaioInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Mapa(0));
        assertThrows(IllegalArgumentException.class, () -> new Mapa(Mapa.RAIO_MAXIMO + 1));
    }

    @Test
    @DisplayName("o sorteio nunca sai do mapa")
    void sorteioDentroDoMapa() {
        Mapa mapa = new Mapa(2);
        Random random = new Random(42);

        for (int i = 0; i < 1_000; i++) {
            assertTrue(mapa.contem(mapa.sortearPosicao(random)));
        }
    }
}
