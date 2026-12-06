package br.edu.unifor.missaomarte.gdx;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Objects;

/**
 * Relógio que para de andar enquanto o jogo está pausado.
 *
 * <p>A {@code Partida} mede a duração com o {@link Clock} que recebe no construtor. Entregando a
 * ela este relógio, o tempo de pausa simplesmente não existe para a regra: a duração e o ranking
 * contam só o tempo jogado, e nenhuma classe de {@code application} precisou mudar.
 *
 * <p>Java puro (sem libGDX), testado com um relógio de teste por baixo.
 */
public final class RelogioPausavel extends Clock {

    private final Clock base;
    private Duration tempoPausado = Duration.ZERO;
    private Instant inicioDaPausa;

    public RelogioPausavel(Clock base) {
        this.base = Objects.requireNonNull(base, "base");
    }

    /** Congela o relógio. Pausar o que já está pausado não faz nada. */
    public void pausar() {
        if (inicioDaPausa == null) {
            inicioDaPausa = base.instant();
        }
    }

    /** Volta a andar a partir de onde parou. Retomar sem estar pausado não faz nada. */
    public void retomar() {
        if (inicioDaPausa != null) {
            tempoPausado = tempoPausado.plus(Duration.between(inicioDaPausa, base.instant()));
            inicioDaPausa = null;
        }
    }

    public boolean pausado() {
        return inicioDaPausa != null;
    }

    @Override
    public Instant instant() {
        Instant agora = pausado() ? inicioDaPausa : base.instant();
        return agora.minus(tempoPausado);
    }

    @Override
    public ZoneId getZone() {
        return base.getZone();
    }

    /** Não usado pelo jogo; devolve um relógio novo, não pausado, na zona pedida. */
    @Override
    public Clock withZone(ZoneId zona) {
        return new RelogioPausavel(base.withZone(zona));
    }
}
