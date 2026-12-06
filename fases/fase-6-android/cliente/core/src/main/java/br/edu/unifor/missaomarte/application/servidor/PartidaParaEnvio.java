package br.edu.unifor.missaomarte.application.servidor;

import br.edu.unifor.missaomarte.application.EstadoPartida;
import br.edu.unifor.missaomarte.application.ResumoPartida;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import java.util.Objects;

/**
 * O que vai para o servidor quando uma partida termina. Não leva o nome do piloto: o servidor
 * descobre o dono pelo token.
 */
public record PartidaParaEnvio(
        Dificuldade dificuldade,
        boolean vitoria,
        int pontuacao,
        int movimentos,
        int passageirosEntregues,
        long duracaoSegundos) {

    public PartidaParaEnvio {
        Objects.requireNonNull(dificuldade, "dificuldade");
    }

    /** Só vitória e derrota são enviadas; partida abortada ou em andamento não tem resultado. */
    public static PartidaParaEnvio de(ResumoPartida resumo) {
        Objects.requireNonNull(resumo, "resumo");
        if (resumo.estado() != EstadoPartida.VITORIA && resumo.estado() != EstadoPartida.DERROTA) {
            throw new IllegalArgumentException("Só partidas vencidas ou perdidas são enviadas: " + resumo.estado());
        }
        return new PartidaParaEnvio(resumo.dificuldade(), resumo.vitoria(), resumo.pontuacao(), resumo.movimentos(),
                resumo.passageirosResgatados(), resumo.duracaoSegundos());
    }
}
