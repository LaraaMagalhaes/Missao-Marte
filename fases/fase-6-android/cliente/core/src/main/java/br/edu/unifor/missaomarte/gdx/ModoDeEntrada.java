package br.edu.unifor.missaomarte.gdx;

/**
 * Como o jogador interage nesta plataforma. Quem decide é o lançador; as telas só perguntam.
 *
 * @param toque controles grandes na área extra da tela e mundo estendido ({@code ExtendViewport})
 * @param tecladoNativo tocar num campo de texto abre a caixa de digitação do sistema (celular sem teclado)
 */
public record ModoDeEntrada(boolean toque, boolean tecladoNativo) {

    /** Desktop comum: teclado e mouse, exatamente como na Fase 5. */
    public static ModoDeEntrada desktop() {
        return new ModoDeEntrada(false, false);
    }

    /** Desktop com {@code -Dmissaomarte.toque=true}: o mouse faz o papel do dedo, e o teclado físico continua valendo. */
    public static ModoDeEntrada toqueNoDesktop() {
        return new ModoDeEntrada(true, false);
    }

    /** Celular: toque e caixa de texto do sistema. */
    public static ModoDeEntrada celular() {
        return new ModoDeEntrada(true, true);
    }
}
