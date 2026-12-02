package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.ResumoPartida;
import br.edu.unifor.missaomarte.application.ranking.RegistroRanking;
import java.util.Objects;
import java.util.Optional;

/**
 * O que a tela de ranking mostra depois de uma vitória: o resumo da partida, se ela entrou no
 * Top 5 e qual era o recorde antes dela (lido antes de gravar, como no console).
 *
 * @param recordeAnterior melhor registro antes desta partida; vazio se o ranking estava vazio
 */
public record ResultadoVitoria(ResumoPartida resumo, boolean entrouNoRanking, Optional<RegistroRanking> recordeAnterior) {

    public ResultadoVitoria {
        Objects.requireNonNull(resumo, "resumo");
        Objects.requireNonNull(recordeAnterior, "recordeAnterior");
    }

    /**
     * Mesma regra de mensagem do console: com recorde anterior, avisa se ele foi batido ou mostra
     * quem ainda está na frente; sem recorde anterior (primeira vitória), não diz nada.
     */
    public Optional<String> mensagemRecorde() {
        return recordeAnterior
                .filter(melhor -> melhor.pontuacao() > 0)
                .map(melhor -> resumo.pontuacao() > melhor.pontuacao()
                        ? "Novo recorde absoluto do sistema!"
                        : String.format("Recorde a ser batido: %d pontos (%s).", melhor.pontuacao(), melhor.piloto()));
    }
}
