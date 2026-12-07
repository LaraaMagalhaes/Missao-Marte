package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.edu.unifor.missaomarte.application.Comando;
import br.edu.unifor.missaomarte.domain.Posicao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CliqueNaGradeTest {

    private static final Posicao NAVE = new Posicao(1, 1);

    @Test
    @DisplayName("clicar na própria nave embarca")
    void naPropriaNave() {
        assertEquals(Comando.EMBARCAR, CliqueNaGrade.comandoPara(NAVE, new Posicao(1, 1)));
    }

    @Test
    @DisplayName("clicar numa célula vizinha move para ela (y do jogo cresce para baixo)")
    void vizinhas() {
        assertEquals(Comando.DIREITA, CliqueNaGrade.comandoPara(NAVE, new Posicao(2, 1)));
        assertEquals(Comando.ESQUERDA, CliqueNaGrade.comandoPara(NAVE, new Posicao(0, 1)));
        assertEquals(Comando.CIMA, CliqueNaGrade.comandoPara(NAVE, new Posicao(1, 0)));
        assertEquals(Comando.BAIXO, CliqueNaGrade.comandoPara(NAVE, new Posicao(1, 2)));
    }

    @Test
    @DisplayName("célula distante: um passo pelo eixo mais longo; no empate, na horizontal")
    void distante() {
        assertEquals(Comando.BAIXO, CliqueNaGrade.comandoPara(NAVE, new Posicao(2, 5)));
        assertEquals(Comando.ESQUERDA, CliqueNaGrade.comandoPara(NAVE, new Posicao(-4, 3)));
        assertEquals(Comando.DIREITA, CliqueNaGrade.comandoPara(NAVE, new Posicao(4, 4)));
        assertEquals(Comando.ESQUERDA, CliqueNaGrade.comandoPara(NAVE, new Posicao(-1, -1)));
    }

    @Test
    @DisplayName("clicar repetidamente leva a nave até a célula clicada")
    void cliquesRepetidosChegam() {
        Posicao alvo = new Posicao(-2, 3);
        Posicao atual = NAVE;
        for (int passo = 0; passo < 20 && !atual.equals(alvo); passo++) {
            atual = atual.deslocar(CliqueNaGrade.comandoPara(atual, alvo).direcao().orElseThrow());
        }
        assertEquals(alvo, atual);
    }
}
