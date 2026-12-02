package br.edu.unifor.missaomarte.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PosicaoTest {

    @Test
    @DisplayName("deslocar devolve uma nova posição e não altera a original")
    void deslocarEhImutavel() {
        Posicao origem = new Posicao(0, 0);

        assertEquals(new Posicao(0, -1), origem.deslocar(Direcao.CIMA));
        assertEquals(new Posicao(0, 1), origem.deslocar(Direcao.BAIXO));
        assertEquals(new Posicao(-1, 0), origem.deslocar(Direcao.ESQUERDA));
        assertEquals(new Posicao(1, 0), origem.deslocar(Direcao.DIREITA));
        assertEquals(Posicao.ORIGEM, origem);
    }

    @Test
    @DisplayName("posições são iguais quando têm as mesmas coordenadas")
    void igualdadePorCoordenadas() {
        assertEquals(new Posicao(2, -3), new Posicao(2, -3));
        assertEquals(new Posicao(2, -3).hashCode(), new Posicao(2, -3).hashCode());
        assertNotEquals(new Posicao(2, -3), new Posicao(-3, 2));
    }
}
