package br.edu.unifor.missaomarte.application.ranking;

import br.edu.unifor.missaomarte.domain.Dificuldade;
import java.time.LocalDateTime;
import java.util.Objects;

public record RegistroRanking(
        String piloto,
        int pontuacao,
        Dificuldade dificuldade,
        int passageirosResgatados,
        LocalDateTime dataHora,
        long duracaoSegundos) {

    public RegistroRanking {
        if (piloto == null || piloto.isBlank()) {
            throw new IllegalArgumentException("O registro de ranking precisa do nome do piloto.");
        }
        Objects.requireNonNull(dificuldade, "dificuldade");
        Objects.requireNonNull(dataHora, "dataHora");
    }
}
