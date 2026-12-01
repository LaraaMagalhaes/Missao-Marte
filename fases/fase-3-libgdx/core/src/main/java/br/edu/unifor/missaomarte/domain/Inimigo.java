package br.edu.unifor.missaomarte.domain;

import java.util.Objects;

/** Perigo móvel. A forma de se mover é delegada a uma {@link EstrategiaMovimento}. */
public final class Inimigo implements Perigo {

    private final EstrategiaMovimento estrategia;
    private Posicao posicao;

    public Inimigo(Posicao inicial, EstrategiaMovimento estrategia) {
        this.posicao = Objects.requireNonNull(inicial, "inicial");
        this.estrategia = Objects.requireNonNull(estrategia, "estrategia");
    }

    public void mover(Mapa mapa) {
        Posicao proxima = estrategia.proximaPosicao(posicao, mapa);
        if (proxima == null || !mapa.contem(proxima)) {
            throw new IllegalStateException("A estratégia de movimento levou o inimigo para fora do mapa: " + proxima);
        }
        posicao = proxima;
    }

    @Override
    public Posicao posicao() {
        return posicao;
    }

    @Override
    public TipoElemento tipo() {
        return TipoElemento.INIMIGO;
    }
}
