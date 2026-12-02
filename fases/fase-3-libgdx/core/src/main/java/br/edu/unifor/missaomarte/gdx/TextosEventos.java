package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.EventoPartida;
import br.edu.unifor.missaomarte.application.Partida;

/**
 * Texto mostrado no painel da tela para cada evento de turno.
 * Faz na janela o papel que o {@code NarradorEventos} faz no console (Fase 2): a regra
 * só registra o fato, e cada interface decide como contá-lo.
 *
 * <p>As frases seguem as do console, sem os emojis: a fonte padrão do libGDX
 * ({@code lsans-15}) tem os acentos do português, mas não tem 🚀, 🏆 nem ✨.
 *
 * <p>O switch não tem default de propósito: um novo {@code TipoEvento} só compila
 * depois de ganhar um texto aqui.
 */
public final class TextosEventos {

    public String texto(EventoPartida evento) {
        return switch (evento.tipo()) {
            case PASSAGEIRO_EMBARCADO -> String.format("%s embarcou! +%d pontos.", evento.passageiro(), evento.valor());
            case SEM_PASSAGEIRO_NA_POSICAO -> "Nenhum passageiro nesta posição.";
            case NAVE_CHEIA -> "Nave cheia! Leve os passageiros à plataforma L para liberar espaço.";
            case PASSAGEIROS_ENTREGUES -> String.format("Plataforma alcançada! %d passageiro(s) entregue(s).",
                    evento.valor());
            case COLISAO -> String.format("Colisão! -%d pontos. Vidas restantes: %d.",
                    Partida.PENALIDADE_COLISAO, evento.valor());
            case NAVE_DESTRUIDA -> "GAME OVER! A nave foi destruída.";
            case PONTUACAO_ESGOTADA -> "Combustível/pontuação zerada! Missão perdida.";
            case RETORNE_A_PLATAFORMA -> "Ninguém mais na superfície! Leve todos à plataforma L em (0,0).";
            case MISSAO_CUMPRIDA -> "Decolagem autorizada! Missão cumprida!";
            case MISSAO_ABORTADA -> "Missão abortada pelo piloto.";
        };
    }
}
