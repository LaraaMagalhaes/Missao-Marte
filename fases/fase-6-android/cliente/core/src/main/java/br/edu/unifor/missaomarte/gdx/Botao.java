package br.edu.unifor.missaomarte.gdx;

import java.util.Objects;

/**
 * Área clicável retangular, em unidades do mundo (800 x 600), com um rótulo e uma ação.
 * Java puro: a tela desenha conforme o {@link Estilo} e o {@link PainelDeBotoes} decide quem
 * foi clicado. O rótulo pode mudar (ex.: "Som: ligado" / "Som: desligado").
 */
public final class Botao {

    /** Aparência do botão; cada tela escolhe o que comunica a ação. */
    public enum Estilo {
        /** Ação principal da tela (decolar, continuar). */
        PRINCIPAL,
        /** Ações comuns (voltar, ver ranking). */
        SECUNDARIO,
        /** Ações que perdem algo (abandonar, apagar ranking). */
        PERIGO,
        /** Botão pequeno com símbolo (setas do direcional, som). */
        ICONE
    }

    private final float x;
    private final float y;
    private final float largura;
    private final float altura;
    private Estilo estilo;
    private final Runnable acao;
    private String rotulo;
    private boolean habilitado = true;

    public Botao(String rotulo, float x, float y, float largura, float altura, Estilo estilo, Runnable acao) {
        if (largura <= 0 || altura <= 0) {
            throw new IllegalArgumentException("Botão sem tamanho: " + largura + " x " + altura);
        }
        this.rotulo = Objects.requireNonNull(rotulo, "rotulo");
        this.x = x;
        this.y = y;
        this.largura = largura;
        this.altura = altura;
        this.estilo = Objects.requireNonNull(estilo, "estilo");
        this.acao = Objects.requireNonNull(acao, "acao");
    }

    /** Borda esquerda e de baixo incluídas, direita e de cima excluídas: botões vizinhos não disputam um ponto. */
    public boolean contem(float px, float py) {
        return px >= x && px < x + largura && py >= y && py < y + altura;
    }

    void acionar() {
        acao.run();
    }

    public String rotulo() {
        return rotulo;
    }

    public void rotulo(String novo) {
        rotulo = Objects.requireNonNull(novo, "rotulo");
    }

    public boolean habilitado() {
        return habilitado;
    }

    public void habilitado(boolean valor) {
        habilitado = valor;
    }

    public float x() {
        return x;
    }

    public float y() {
        return y;
    }

    public float largura() {
        return largura;
    }

    public float altura() {
        return altura;
    }

    public float centroX() {
        return x + largura / 2f;
    }

    public float centroY() {
        return y + altura / 2f;
    }

    public Estilo estilo() {
        return estilo;
    }

    /** Troca a aparência (ex.: destacar a opção escolhida num grupo de botões). */
    public void estilo(Estilo novo) {
        estilo = Objects.requireNonNull(novo, "estilo");
    }
}
