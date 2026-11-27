package br.edu.unifor.missaomarte.domain;

import java.util.Objects;
import java.util.Random;

/** Sorteia uma das quatro direções; se ela sair do mapa, o inimigo fica parado. */
public final class MovimentoAleatorio implements EstrategiaMovimento {

    // A ordem reproduz o sorteio da versão original: 0 = direita, 1 = esquerda, 2 = baixo, 3 = cima.
    private static final Direcao[] DIRECOES = {Direcao.DIREITA, Direcao.ESQUERDA, Direcao.BAIXO, Direcao.CIMA};

    private final Random random;

    public MovimentoAleatorio(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public Posicao proximaPosicao(Posicao atual, Mapa mapa) {
        Posicao destino = atual.deslocar(DIRECOES[random.nextInt(DIRECOES.length)]);
        return mapa.contem(destino) ? destino : atual;
    }
}
