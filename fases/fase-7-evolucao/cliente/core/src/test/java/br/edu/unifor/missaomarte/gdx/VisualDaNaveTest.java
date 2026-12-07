package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.edu.unifor.missaomarte.domain.Direcao;
import br.edu.unifor.missaomarte.gdx.VisualDaNave.EstagioDano;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VisualDaNaveTest {

    @Test
    @DisplayName("cada vida perdida avança um estágio de dano")
    void estagioPorVidas() {
        assertEquals(EstagioDano.INTACTA, VisualDaNave.estagio(3));
        assertEquals(EstagioDano.ARRANHADA, VisualDaNave.estagio(2));
        assertEquals(EstagioDano.DANIFICADA, VisualDaNave.estagio(1));
        assertEquals(EstagioDano.DESTRUIDA, VisualDaNave.estagio(0));
    }

    @Test
    @DisplayName("valores fora da faixa ficam nas pontas")
    void foraDaFaixa() {
        assertEquals(EstagioDano.INTACTA, VisualDaNave.estagio(5));
        assertEquals(EstagioDano.DESTRUIDA, VisualDaNave.estagio(-1));
    }

    @Test
    @DisplayName("o sprite, que aponta para cima, gira no sentido anti-horário para cada direção")
    void rotacao() {
        assertEquals(0f, VisualDaNave.rotacao(Direcao.CIMA));
        assertEquals(90f, VisualDaNave.rotacao(Direcao.ESQUERDA));
        assertEquals(180f, VisualDaNave.rotacao(Direcao.BAIXO));
        assertEquals(270f, VisualDaNave.rotacao(Direcao.DIREITA));
    }
}
