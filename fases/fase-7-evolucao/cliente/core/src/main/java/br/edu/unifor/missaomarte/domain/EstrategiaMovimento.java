package br.edu.unifor.missaomarte.domain;

/**
 * Decide para onde um inimigo vai a cada turno. Novos comportamentos de inimigo
 * entram como novas implementações, sem alterar {@link Inimigo} nem {@link Missao}.
 */
@FunctionalInterface
public interface EstrategiaMovimento {

    /** Deve devolver uma posição dentro do mapa (pode ser a própria posição atual). */
    Posicao proximaPosicao(Posicao atual, Mapa mapa);

    /**
     * Fase 7: o jogador consegue prever o próximo passo? A tela usa isso para destacar o inimigo.
     * Método com implementação padrão, então as estratégias que já existiam não mudam.
     */
    default boolean previsivel() {
        return false;
    }
}
