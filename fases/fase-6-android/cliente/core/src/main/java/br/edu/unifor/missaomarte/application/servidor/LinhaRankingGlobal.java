package br.edu.unifor.missaomarte.application.servidor;

import br.edu.unifor.missaomarte.domain.Dificuldade;
import java.time.Instant;
import java.util.Objects;

/** Uma linha do Top 10 global: a melhor vitória de um jogador. */
public record LinhaRankingGlobal(
        int posicao,
        String jogador,
        int pontuacao,
        Dificuldade dificuldade,
        int passageirosEntregues,
        long duracaoSegundos,
        Instant registradaEm) {

    public LinhaRankingGlobal {
        Objects.requireNonNull(jogador, "jogador");
        Objects.requireNonNull(dificuldade, "dificuldade");
        Objects.requireNonNull(registradaEm, "registradaEm");
    }

    /** A linha é deste jogador? Nomes de conta não diferenciam maiúsculas, como no servidor. */
    public boolean doJogador(String nome) {
        return jogador.equalsIgnoreCase(nome);
    }
}
