package br.edu.unifor.missaomarte.gdx;

import com.badlogic.gdx.Input.Keys;

/**
 * Teclas de outras origens que valem como uma tecla que o jogo já entende (Fase 6). Assim as
 * telas não ganham casos novos: cada uma continua tratando só o teclado do desktop.
 *
 * <ul>
 *   <li><b>Voltar</b> do Android vale {@code Esc}: volta à tela anterior, abandona a partida e,
 *       no menu, sai do jogo;</li>
 *   <li>controle Bluetooth: o Android entrega os botões como teclas. O direcional já tem os
 *       mesmos códigos das setas ({@code DPAD_UP == UP}), então não precisa de tradução;
 *       o botão <b>A</b> vale {@code C} (embarcar) e o <b>B</b> vale {@code Esc} (abortar ou voltar).</li>
 * </ul>
 */
public final class TeclasEquivalentes {

    private TeclasEquivalentes() {
    }

    /** A tecla que o jogo deve enxergar no lugar desta; a própria tecla quando não há equivalência. */
    public static int traduzir(int tecla) {
        return switch (tecla) {
            case Keys.BACK, Keys.BUTTON_B -> Keys.ESCAPE;
            case Keys.BUTTON_A -> Keys.C;
            default -> tecla;
        };
    }
}
