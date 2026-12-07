package br.edu.unifor.missaomarte.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MovimentoAleatorioTest {

    private final Mapa mapa = new Mapa(1);

    @Test
    @DisplayName("cada valor sorteado corresponde à direção da versão original")
    void mapeamentoDoSorteio() {
        EstrategiaMovimento movimento = new MovimentoAleatorio(sorteioFixo(0, 1, 2, 3));

        assertEquals(new Posicao(1, 0), movimento.proximaPosicao(Posicao.ORIGEM, mapa));
        assertEquals(new Posicao(-1, 0), movimento.proximaPosicao(Posicao.ORIGEM, mapa));
        assertEquals(new Posicao(0, 1), movimento.proximaPosicao(Posicao.ORIGEM, mapa));
        assertEquals(new Posicao(0, -1), movimento.proximaPosicao(Posicao.ORIGEM, mapa));
    }

    @Test
    @DisplayName("fica parado quando a direção sorteada sai do mapa")
    void paradoNaBorda() {
        EstrategiaMovimento movimento = new MovimentoAleatorio(sorteioFixo(0));
        Posicao borda = new Posicao(1, 0);

        assertEquals(borda, movimento.proximaPosicao(borda, mapa));
    }

    private static Random sorteioFixo(int... valores) {
        Deque<Integer> fila = new ArrayDeque<>();
        for (int valor : valores) {
            fila.add(valor);
        }
        return new Random() {
            @Override
            public int nextInt(int limite) {
                return fila.removeFirst();
            }
        };
    }
}
