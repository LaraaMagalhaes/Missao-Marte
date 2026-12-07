package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.EstadoPartida;
import java.util.Optional;

/**
 * Avisos que explicam a partida ao jogador: por que ela terminou e quando o combustível está
 * acabando. Os pontos funcionam como combustível (regra da Fase 0): cada movimento gasta 1 e
 * cada colisão, 5; zerar perde a missão mesmo com vidas sobrando. Sem estes avisos, um "GAME OVER"
 * com vidas na tela parece um erro. Java puro, testado.
 */
public final class AlertasDaPartida {

    /** Com esta pontuação ou menos, o HUD avisa que o combustível está no fim. */
    public static final int COMBUSTIVEL_BAIXO = 10;

    private AlertasDaPartida() {
    }

    /** Frase que explica o fim da partida; vazio enquanto ela está em andamento. */
    public static Optional<String> motivoDoFim(EstadoPartida estado, int vidas, int pontos) {
        return switch (estado) {
            case EM_ANDAMENTO -> Optional.empty();
            case VITORIA -> Optional.of("Todos os passageiros foram entregues.");
            case ABORTADA -> Optional.of("Missão abortada pelo piloto.");
            case DERROTA -> Optional.of(vidas <= 0
                    ? "A nave foi destruída: as vidas acabaram."
                    : "O combustível acabou: os pontos chegaram a zero.");
        };
    }

    /** O HUD deve alertar? Só durante a partida e com pontos acima de zero. */
    public static boolean combustivelBaixo(EstadoPartida estado, int pontos) {
        return !estado.encerrada() && pontos > 0 && pontos <= COMBUSTIVEL_BAIXO;
    }
}
