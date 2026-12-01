package br.edu.unifor.missaomarte.domain;

/** Elemento que tira uma vida da nave quando os dois ocupam a mesma célula. */
public interface Perigo extends ElementoMapa {

    default boolean atinge(Posicao alvo) {
        return posicao().equals(alvo);
    }
}
