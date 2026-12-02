package br.edu.unifor.missaomarte.application.servidor;

import br.edu.unifor.missaomarte.domain.Dificuldade;
import java.time.Instant;
import java.util.Objects;

/** Uma partida do histórico do jogador, como o servidor devolve. */
public record PartidaDoHistorico(
        Dificuldade dificuldade,
        boolean vitoria,
        int pontuacao,
        int movimentos,
        int passageirosEntregues,
        long duracaoSegundos,
        Instant registradaEm) {

    public PartidaDoHistorico {
        Objects.requireNonNull(dificuldade, "dificuldade");
        Objects.requireNonNull(registradaEm, "registradaEm");
    }
}
