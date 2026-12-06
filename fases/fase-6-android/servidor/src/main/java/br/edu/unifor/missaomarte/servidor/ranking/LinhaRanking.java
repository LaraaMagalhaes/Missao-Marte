package br.edu.unifor.missaomarte.servidor.ranking;

import br.edu.unifor.missaomarte.servidor.partida.Dificuldade;
import java.time.Instant;

/** Uma linha do ranking global: só o nome público do jogador, sem id de conta nem dados sensíveis. */
public record LinhaRanking(
        int posicao,
        String jogador,
        int pontuacao,
        Dificuldade dificuldade,
        int passageirosEntregues,
        long duracaoSegundos,
        Instant registradaEm) {
}
