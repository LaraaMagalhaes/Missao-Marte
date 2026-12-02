package br.edu.unifor.missaomarte.console;

import br.edu.unifor.missaomarte.application.EventoPartida;
import br.edu.unifor.missaomarte.application.Partida;

/** Texto exibido no console para cada evento de turno (mensagens da versão original). */
public class NarradorEventos {

    private static final String SEPARADOR = "================================================================";

    public String mensagem(EventoPartida evento) {
        return switch (evento.tipo()) {
            case PASSAGEIRO_EMBARCADO -> String.format("Passageiro %s embarcado com sucesso! +%d pontos!",
                    evento.passageiro(), evento.valor());
            case SEM_PASSAGEIRO_NA_POSICAO -> "Nenhum passageiro nesta posição.";
            case NAVE_CHEIA -> "Nave cheia! Leve os passageiros à plataforma 'L' em (0,0) para liberar espaço.";
            case PASSAGEIROS_ENTREGUES -> String.format(
                    "Plataforma alcançada! %d passageiro(s) desembarcado(s) em segurança.", evento.valor());
            case COLISAO -> String.format("Alerta! Colisão detectada! -%d pontos. Vidas restantes: %d",
                    Partida.PENALIDADE_COLISAO, evento.valor());
            case NAVE_DESTRUIDA -> "GAME OVER! A nave foi destruída.";
            case PONTUACAO_ESGOTADA -> "Combustível/Pontuação zerada! Missão perdida.";
            case RETORNE_A_PLATAFORMA -> "✨ ALERTA: Todos os passageiros resgatados! "
                    + "Retorne para a Plataforma de Pouso 'L' em (0,0) para completar a missão.";
            case MISSAO_CUMPRIDA -> String.join(System.lineSeparator(),
                    "",
                    SEPARADOR,
                    "🚀 DECOLAGEM AUTORIZADA! Nave acoplada à plataforma em (0,0).",
                    "Retornando à órbita marciana com todos os passageiros. Missão cumprida!",
                    SEPARADOR);
            case MISSAO_ABORTADA -> "Missão abortada pelo piloto.";
        };
    }
}
