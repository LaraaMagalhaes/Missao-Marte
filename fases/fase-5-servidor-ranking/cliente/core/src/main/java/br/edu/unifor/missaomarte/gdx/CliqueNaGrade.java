package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.Comando;
import br.edu.unifor.missaomarte.domain.Posicao;

/**
 * Traduz um clique (ou toque) numa célula do mapa em um {@link Comando}, sem nenhuma regra nova.
 *
 * <ul>
 *   <li>Clicar na própria nave: embarcar.</li>
 *   <li>Clicar em outra célula: um passo na direção dela, pelo eixo em que ela está mais longe
 *       (no empate, primeiro na horizontal). Clicar várias vezes leva a nave até lá.</li>
 * </ul>
 *
 * <p>Cada clique é um turno, exatamente como uma tecla: a {@code Partida} não sabe a diferença.
 * É a classe pura que o plano da Fase 6 pede para o toque no Android.
 */
public final class CliqueNaGrade {

    private CliqueNaGrade() {
    }

    public static Comando comandoPara(Posicao nave, Posicao clicada) {
        int dx = clicada.x() - nave.x();
        int dy = clicada.y() - nave.y();
        if (dx == 0 && dy == 0) {
            return Comando.EMBARCAR;
        }
        if (Math.abs(dx) >= Math.abs(dy)) {
            return dx > 0 ? Comando.DIREITA : Comando.ESQUERDA;
        }
        // No jogo o y cresce para baixo: célula com y maior está abaixo.
        return dy > 0 ? Comando.BAIXO : Comando.CIMA;
    }
}
