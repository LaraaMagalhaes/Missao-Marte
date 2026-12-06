package br.edu.unifor.missaomarte.servidor.ranking;

import br.edu.unifor.missaomarte.servidor.partida.Partida;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

/**
 * Consulta do ranking global, separada do repositório de partidas porque responde outra pergunta.
 *
 * <p>Uma partida {@code p} entra se for vitória com pontos e se <b>não existir</b> outra vitória
 * do mesmo jogador que fique na frente dela pela ordem do ranking (mais pontos; com os mesmos
 * pontos, mais antiga; no mesmo instante, menor id). Como essa ordem não tem empates, sobra
 * exatamente uma partida por jogador: a melhor. A ordem final é a mesma, entre jogadores.
 */
public interface RankingRepository extends Repository<Partida, Long> {

    @Query("""
            select p from Partida p join fetch p.usuario
            where p.resultado = br.edu.unifor.missaomarte.servidor.partida.Resultado.VITORIA
              and p.pontuacao > 0
              and not exists (
                select 1 from Partida melhor
                where melhor.usuario = p.usuario
                  and melhor.resultado = br.edu.unifor.missaomarte.servidor.partida.Resultado.VITORIA
                  and (melhor.pontuacao > p.pontuacao
                    or (melhor.pontuacao = p.pontuacao and melhor.registradaEm < p.registradaEm)
                    or (melhor.pontuacao = p.pontuacao and melhor.registradaEm = p.registradaEm
                        and melhor.id < p.id)))
            order by p.pontuacao desc, p.registradaEm asc, p.id asc
            """)
    List<Partida> melhoresVitoriasPorJogador(Pageable limite);
}
