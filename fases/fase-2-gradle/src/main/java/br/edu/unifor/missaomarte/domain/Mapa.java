package br.edu.unifor.missaomarte.domain;

import java.util.Random;

/** Área quadrada que vai de -raio a +raio nos dois eixos. */
public record Mapa(int raio) {

    public static final int RAIO_MINIMO = 1;
    public static final int RAIO_MAXIMO = 50;

    public Mapa {
        if (raio < RAIO_MINIMO || raio > RAIO_MAXIMO) {
            throw new IllegalArgumentException(
                    "O raio do mapa deve estar entre " + RAIO_MINIMO + " e " + RAIO_MAXIMO + ": " + raio);
        }
    }

    public int minimo() {
        return -raio;
    }

    public int maximo() {
        return raio;
    }

    public int lado() {
        return 2 * raio + 1;
    }

    public int totalCelulas() {
        return lado() * lado();
    }

    public boolean contem(Posicao posicao) {
        return posicao.x() >= minimo() && posicao.x() <= maximo()
                && posicao.y() >= minimo() && posicao.y() <= maximo();
    }

    /** Sorteia x e depois y, na mesma ordem da versão original, para manter a reprodutibilidade por semente. */
    public Posicao sortearPosicao(Random random) {
        int x = random.nextInt(lado()) + minimo();
        int y = random.nextInt(lado()) + minimo();
        return new Posicao(x, y);
    }
}
