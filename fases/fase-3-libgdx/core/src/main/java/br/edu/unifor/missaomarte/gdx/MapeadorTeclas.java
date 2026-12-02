package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.Comando;
import com.badlogic.gdx.Input.Keys;
import java.util.Optional;

/**
 * Traduz o código de uma tecla do libGDX em um {@link Comando} da partida.
 * É o equivalente gráfico do {@code InterpretadorComandos} do console: mantém as letras
 * da versão original (w/a/s/d/c/q) e acrescenta as setas, o espaço e o Esc.
 *
 * <p>Tecla sem comando devolve vazio, e a tela não executa turno nenhum:
 * assim uma tecla errada não custa ponto nem move os inimigos. A pausa ({@code P}) é tratada
 * pela própria tela, porque não é uma ação da partida.
 *
 * <p>Fica fora das telas para poder ser testada sem janela e para que outra forma de
 * entrada (toque na Fase 6, por exemplo) gere os mesmos comandos sem mexer em {@code Partida}.
 */
public final class MapeadorTeclas {

    public Optional<Comando> comandoPara(int tecla) {
        switch (tecla) {
            case Keys.W:
            case Keys.UP:
                return Optional.of(Comando.CIMA);
            case Keys.S:
            case Keys.DOWN:
                return Optional.of(Comando.BAIXO);
            case Keys.A:
            case Keys.LEFT:
                return Optional.of(Comando.ESQUERDA);
            case Keys.D:
            case Keys.RIGHT:
                return Optional.of(Comando.DIREITA);
            case Keys.C:
            case Keys.SPACE:
                return Optional.of(Comando.EMBARCAR);
            case Keys.Q:
            case Keys.ESCAPE:
                return Optional.of(Comando.ABORTAR);
            default:
                return Optional.empty();
        }
    }

    /** Texto de ajuda exibido na tela da partida, coerente com o mapeamento acima. */
    public String ajuda() {
        return "W A S D ou setas: mover   C ou Espaço: embarcar   P: pausar   Q ou Esc: abortar";
    }
}
