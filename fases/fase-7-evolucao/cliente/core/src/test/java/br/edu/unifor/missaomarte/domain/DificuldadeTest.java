package br.edu.unifor.missaomarte.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DificuldadeTest {

    @Test
    @DisplayName("parâmetros da versão original; na Fase 7, o Difícil tem 4 inimigos (3 da original e o patrulheiro)")
    void parametrosDaFaseZero() {
        assertParametros(Dificuldade.FACIL, 30, 4, 1, 1);
        assertParametros(Dificuldade.MEDIO, 20, 5, 2, 2);
        assertParametros(Dificuldade.DIFICIL, 45, 5, 3, 4);
    }

    @Test
    @DisplayName("capacidade da nave por dificuldade e viagens mínimas até a plataforma (ADR-006)")
    void capacidadeEViagens() {
        assertEquals(4, Dificuldade.FACIL.capacidadeNave());
        assertEquals(3, Dificuldade.MEDIO.capacidadeNave());
        assertEquals(2, Dificuldade.DIFICIL.capacidadeNave());

        assertEquals(1, Dificuldade.FACIL.viagensNecessarias());
        assertEquals(2, Dificuldade.MEDIO.viagensNecessarias());
        assertEquals(3, Dificuldade.DIFICIL.viagensNecessarias());
    }

    @Test
    @DisplayName("interpreta o texto digitado, com ou sem acento, e usa médio como padrão")
    void interpretaTexto() {
        assertEquals(Dificuldade.FACIL, Dificuldade.deTexto("facil"));
        assertEquals(Dificuldade.FACIL, Dificuldade.deTexto(" FÁCIL "));
        assertEquals(Dificuldade.DIFICIL, Dificuldade.deTexto("Difícil"));
        assertEquals(Dificuldade.DIFICIL, Dificuldade.deTexto("DIFICIL"));
        assertEquals(Dificuldade.MEDIO, Dificuldade.deTexto("medio"));
        assertEquals(Dificuldade.MEDIO, Dificuldade.deTexto("qualquer coisa"));
        assertEquals(Dificuldade.MEDIO, Dificuldade.deTexto(null));
    }

    @Test
    @DisplayName("exibe o nome com acento")
    void rotulo() {
        assertEquals("Fácil", Dificuldade.FACIL.toString());
        assertEquals("Médio", Dificuldade.MEDIO.toString());
        assertEquals("Difícil", Dificuldade.DIFICIL.toString());
    }

    private static void assertParametros(Dificuldade dificuldade, int pontuacao, int passageiros,
                                         int asteroides, int inimigos) {
        assertEquals(pontuacao, dificuldade.pontuacaoInicial(), dificuldade + ": pontuação inicial");
        assertEquals(passageiros, dificuldade.quantidadePassageiros(), dificuldade + ": passageiros");
        assertEquals(asteroides, dificuldade.quantidadeAsteroides(), dificuldade + ": asteroides");
        assertEquals(inimigos, dificuldade.quantidadeInimigos(), dificuldade + ": inimigos");
    }
}
