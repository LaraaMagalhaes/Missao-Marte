package br.edu.unifor.missaomarte.domain;

import java.util.Objects;

/** Ponto de partida e de retorno da nave. */
public record PlataformaPouso(Posicao posicao) implements ElementoMapa {

    public PlataformaPouso {
        Objects.requireNonNull(posicao, "posicao");
    }

    @Override
    public TipoElemento tipo() {
        return TipoElemento.PLATAFORMA;
    }
}
