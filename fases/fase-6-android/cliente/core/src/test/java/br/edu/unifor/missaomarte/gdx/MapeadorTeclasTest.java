package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.Comando;
import com.badlogic.gdx.Input.Keys;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

// Input.Keys são só constantes inteiras: o teste roda sem janela e sem OpenGL.
class MapeadorTeclasTest {

    private final MapeadorTeclas mapeador = new MapeadorTeclas();

    @Test
    @DisplayName("as letras da versão de console continuam valendo (w/a/s/d/c/q)")
    void letrasDoConsole() {
        assertEquals(Optional.of(Comando.CIMA), mapeador.comandoPara(Keys.W));
        assertEquals(Optional.of(Comando.ESQUERDA), mapeador.comandoPara(Keys.A));
        assertEquals(Optional.of(Comando.BAIXO), mapeador.comandoPara(Keys.S));
        assertEquals(Optional.of(Comando.DIREITA), mapeador.comandoPara(Keys.D));
        assertEquals(Optional.of(Comando.EMBARCAR), mapeador.comandoPara(Keys.C));
        assertEquals(Optional.of(Comando.ABORTAR), mapeador.comandoPara(Keys.Q));
    }

    @Test
    @DisplayName("setas movem na mesma direção das letras")
    void setas() {
        assertEquals(Optional.of(Comando.CIMA), mapeador.comandoPara(Keys.UP));
        assertEquals(Optional.of(Comando.BAIXO), mapeador.comandoPara(Keys.DOWN));
        assertEquals(Optional.of(Comando.ESQUERDA), mapeador.comandoPara(Keys.LEFT));
        assertEquals(Optional.of(Comando.DIREITA), mapeador.comandoPara(Keys.RIGHT));
    }

    @Test
    @DisplayName("espaço embarca e Esc aborta")
    void atalhos() {
        assertEquals(Optional.of(Comando.EMBARCAR), mapeador.comandoPara(Keys.SPACE));
        assertEquals(Optional.of(Comando.ABORTAR), mapeador.comandoPara(Keys.ESCAPE));
    }

    @ParameterizedTest(name = "tecla {0} não vira comando")
    @ValueSource(ints = {Keys.E, Keys.X, Keys.P, Keys.ENTER, Keys.NUM_1, Keys.SHIFT_LEFT, Keys.UNKNOWN})
    @DisplayName("tecla sem comando não gera turno")
    void teclaSemComando(int tecla) {
        assertTrue(mapeador.comandoPara(tecla).isEmpty());
    }

    @Test
    @DisplayName("a ajuda da tela cita a pausa e a fonte padrão desenha todas as letras")
    void ajuda() {
        String ajuda = mapeador.ajuda();

        assertTrue(ajuda.contains("P: pausar"));
        assertEquals("", GlifosFontePadrao.ausentes(ajuda));
    }

    @Test
    @DisplayName("todo comando da partida tem ao menos uma tecla")
    void todosOsComandosAlcancaveis() {
        for (Comando comando : Comando.values()) {
            boolean alcancavel = false;
            for (int tecla = 0; tecla <= Keys.MAX_KEYCODE; tecla++) {
                alcancavel |= mapeador.comandoPara(tecla).equals(Optional.of(comando));
            }
            assertTrue(alcancavel, "Nenhuma tecla gera " + comando);
        }
    }
}
