package br.edu.unifor.missaomarte.servidor.ranking;

import br.edu.unifor.missaomarte.servidor.partida.Partida;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Regras do ranking global: uma linha por jogador com a melhor vitória (pontos maiores que zero),
 * no máximo 10 linhas, maior pontuação primeiro e, no empate, quem fez primeiro fica à frente,
 * a mesma regra de desempate do Top 5 local do jogo.
 */
@Service
public class ServicoRanking {

    public static final int LIMITE = 10;

    private final RankingRepository ranking;

    public ServicoRanking(RankingRepository ranking) {
        this.ranking = ranking;
    }

    @Transactional(readOnly = true)
    public List<LinhaRanking> top10() {
        List<Partida> melhores = ranking.melhoresVitoriasPorJogador(PageRequest.of(0, LIMITE));
        List<LinhaRanking> linhas = new ArrayList<>(melhores.size());
        for (int i = 0; i < melhores.size(); i++) {
            Partida partida = melhores.get(i);
            linhas.add(new LinhaRanking(i + 1, partida.getUsuario().getNome(), partida.getPontuacao(),
                    partida.getDificuldade(), partida.getPassageirosEntregues(), partida.getDuracaoSegundos(),
                    partida.getRegistradaEm()));
        }
        return List.copyOf(linhas);
    }
}
