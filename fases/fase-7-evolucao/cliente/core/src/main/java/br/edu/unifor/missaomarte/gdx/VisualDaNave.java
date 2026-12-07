package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.domain.Direcao;
import br.edu.unifor.missaomarte.domain.Nave;

/**
 * Decide como a nave aparece: qual dos quatro sprites de dano usar e para onde ela aponta.
 * Java puro: só traduz dados do domínio (vidas, direção) em escolhas visuais.
 */
public final class VisualDaNave {

    /** Os quatro sprites da nave, do intacto ao mais avariado. */
    public enum EstagioDano {
        INTACTA, ARRANHADA, DANIFICADA, DESTRUIDA
    }

    private VisualDaNave() {
    }

    /**
     * 3 vidas: intacta; 2: arranhada; 1: danificada; 0: destruída. Com mais vidas do que o
     * padrão (não acontece hoje), continua intacta.
     */
    public static EstagioDano estagio(int vidas) {
        int perdidas = Math.max(0, Nave.VIDAS_INICIAIS - vidas);
        EstagioDano[] estagios = EstagioDano.values();
        return estagios[Math.min(perdidas, estagios.length - 1)];
    }

    /**
     * Rotação em graus, no sentido anti-horário (o do libGDX), para o sprite, que nasce apontando
     * para cima, apontar na direção do movimento. Como o y do jogo cresce para baixo, BAIXO no
     * jogo é para baixo na tela.
     */
    public static float rotacao(Direcao direcao) {
        return switch (direcao) {
            case CIMA -> 0f;
            case ESQUERDA -> 90f;
            case BAIXO -> 180f;
            case DIREITA -> 270f;
        };
    }
}
