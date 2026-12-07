package br.edu.unifor.missaomarte.domain;

import java.util.Objects;

/**
 * Fase 7 (melhoria básica): o inimigo "patrulheiro" anda sempre na mesma linha, uma casa por
 * turno, e inverte o sentido quando a próxima casa sairia do mapa. Não sorteia nada: o jogador
 * consegue prever onde ele estará.
 *
 * <p>Entrou como uma nova {@link EstrategiaMovimento}, o ponto de extensão criado na Fase 1:
 * {@link Inimigo}, {@link Missao} e as telas não mudaram. Cada patrulheiro precisa da sua própria
 * instância, porque o sentido atual é guardado aqui.
 */
public final class MovimentoPatrulha implements EstrategiaMovimento {

    private Direcao sentido;

    /** @param sentidoInicial {@link Direcao#DIREITA} ou {@link Direcao#ESQUERDA} (patrulha horizontal) */
    public MovimentoPatrulha(Direcao sentidoInicial) {
        this.sentido = Objects.requireNonNull(sentidoInicial, "sentidoInicial");
    }

    @Override
    public Posicao proximaPosicao(Posicao atual, Mapa mapa) {
        Posicao destino = atual.deslocar(sentido);
        if (mapa.contem(destino)) {
            return destino;
        }
        sentido = oposto(sentido);
        Posicao volta = atual.deslocar(sentido);
        return mapa.contem(volta) ? volta : atual;
    }

    /** Patrulha não sorteia nada: a tela destaca este inimigo. */
    @Override
    public boolean previsivel() {
        return true;
    }

    public Direcao sentido() {
        return sentido;
    }

    private static Direcao oposto(Direcao direcao) {
        switch (direcao) {
            case DIREITA:
                return Direcao.ESQUERDA;
            case ESQUERDA:
                return Direcao.DIREITA;
            case CIMA:
                return Direcao.BAIXO;
            default:
                return Direcao.CIMA;
        }
    }
}
