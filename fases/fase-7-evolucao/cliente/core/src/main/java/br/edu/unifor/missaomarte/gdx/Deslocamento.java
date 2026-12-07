package br.edu.unifor.missaomarte.gdx;

/**
 * Movimento suave entre dois pontos da tela, usado para a nave e os inimigos deslizarem de uma
 * célula para outra em vez de pularem.
 *
 * <p>É só aparência: a regra já mudou a posição no turno; esta classe apenas leva o desenho até
 * lá em alguns décimos de segundo, desacelerando no fim (ease-out cúbico). Se um novo movimento
 * começar antes do fim, ele parte de onde o desenho está, sem saltos. Java puro, testado.
 */
public final class Deslocamento {

    private float origemX;
    private float origemY;
    private float destinoX;
    private float destinoY;
    private float duracao;
    private float tempo;

    private Deslocamento(float x, float y) {
        origemX = destinoX = x;
        origemY = destinoY = y;
    }

    public static Deslocamento parado(float x, float y) {
        return new Deslocamento(x, y);
    }

    /** Começa a ir da posição desenhada agora até (x, y), em {@code duracao} segundos. */
    public void irPara(float x, float y, float duracao) {
        origemX = x();
        origemY = y();
        destinoX = x;
        destinoY = y;
        this.duracao = Math.max(0f, duracao);
        tempo = 0f;
    }

    /** Coloca o desenho direto no ponto, sem animação (ex.: ao redimensionar a grade). */
    public void posicionar(float x, float y) {
        origemX = destinoX = x;
        origemY = destinoY = y;
        duracao = 0f;
        tempo = 0f;
    }

    public void avancar(float delta) {
        tempo = Math.min(duracao, tempo + Math.max(0f, delta));
    }

    /** De 0 (saindo) a 1 (chegou), sem a suavização. */
    public float progresso() {
        return duracao <= 0f ? 1f : tempo / duracao;
    }

    public boolean concluido() {
        return progresso() >= 1f;
    }

    public float x() {
        return origemX + (destinoX - origemX) * suavizar(progresso());
    }

    public float y() {
        return origemY + (destinoY - origemY) * suavizar(progresso());
    }

    /** Rápido no começo, devagar no fim. */
    static float suavizar(float t) {
        float falta = 1f - t;
        return 1f - falta * falta * falta;
    }
}
