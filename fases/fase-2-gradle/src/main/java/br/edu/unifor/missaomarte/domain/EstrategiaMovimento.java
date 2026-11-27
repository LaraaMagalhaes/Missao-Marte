package br.edu.unifor.missaomarte.domain;

/**
 * Decide para onde um inimigo vai a cada turno. Novos comportamentos de inimigo
 * entram como novas implementações, sem alterar {@link Inimigo} nem {@link Missao}.
 */
@FunctionalInterface
public interface EstrategiaMovimento {

    /** Deve devolver uma posição dentro do mapa (pode ser a própria posição atual). */
    Posicao proximaPosicao(Posicao atual, Mapa mapa);
}
