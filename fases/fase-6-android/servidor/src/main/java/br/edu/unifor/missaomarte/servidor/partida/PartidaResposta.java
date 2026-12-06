package br.edu.unifor.missaomarte.servidor.partida;

import java.time.Instant;

/** Uma partida como a API mostra: sem dados do usuário além do que já se sabe pelo token. */
public record PartidaResposta(
        Long id,
        Dificuldade dificuldade,
        Resultado resultado,
        int pontuacao,
        int movimentos,
        int passageirosEntregues,
        long duracaoSegundos,
        Instant registradaEm) {

    static PartidaResposta de(Partida partida) {
        return new PartidaResposta(partida.getId(), partida.getDificuldade(), partida.getResultado(),
                partida.getPontuacao(), partida.getMovimentos(), partida.getPassageirosEntregues(),
                partida.getDuracaoSegundos(), partida.getRegistradaEm());
    }
}
