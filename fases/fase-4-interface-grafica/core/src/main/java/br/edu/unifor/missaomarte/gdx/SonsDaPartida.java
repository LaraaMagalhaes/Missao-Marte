package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.ResultadoTurno;
import br.edu.unifor.missaomarte.application.TipoEvento;
import java.util.Optional;

/**
 * Qual som tocar para o resultado de um turno. Os eventos já vêm da regra ({@link ResultadoTurno});
 * aqui só se decide a resposta sonora, como o {@code TextosEventos} decide a escrita.
 *
 * <p>Um turno pode ter vários eventos (colisão e pontuação zerada, por exemplo), mas toca um som
 * só, o mais importante: vitória, depois derrota, depois colisão. Embarque e entrega não têm som
 * (não há arquivo para eles) e ficam só com efeito visual. Java puro, testado sem áudio.
 */
public final class SonsDaPartida {

    /** Sons que o jogo conhece; o {@link AssetsDoJogo} liga cada um a um arquivo. */
    public enum Som {
        CLIQUE, COLISAO, VITORIA, DERROTA
    }

    private SonsDaPartida() {
    }

    public static Optional<Som> paraTurno(ResultadoTurno resultado) {
        if (resultado.contem(TipoEvento.MISSAO_CUMPRIDA)) {
            return Optional.of(Som.VITORIA);
        }
        if (resultado.contem(TipoEvento.NAVE_DESTRUIDA) || resultado.contem(TipoEvento.PONTUACAO_ESGOTADA)) {
            return Optional.of(Som.DERROTA);
        }
        if (resultado.contem(TipoEvento.COLISAO)) {
            return Optional.of(Som.COLISAO);
        }
        return Optional.empty();
    }
}
