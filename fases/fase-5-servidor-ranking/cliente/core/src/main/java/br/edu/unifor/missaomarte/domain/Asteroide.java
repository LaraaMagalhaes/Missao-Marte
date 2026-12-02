package br.edu.unifor.missaomarte.domain;

import java.util.Objects;

/** Perigo fixo. Continua no lugar depois de uma colisão, como na versão original. */
public record Asteroide(Posicao posicao) implements Perigo {

    public Asteroide {
        Objects.requireNonNull(posicao, "posicao");
    }

    @Override
    public TipoElemento tipo() {
        return TipoElemento.ASTEROIDE;
    }
}
