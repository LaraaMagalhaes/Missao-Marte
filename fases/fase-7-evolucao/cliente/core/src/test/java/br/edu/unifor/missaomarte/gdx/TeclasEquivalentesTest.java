package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.edu.unifor.missaomarte.application.Comando;
import com.badlogic.gdx.Input.Keys;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TeclasEquivalentesTest {

    private final MapeadorTeclas mapeador = new MapeadorTeclas();

    @Test
    @DisplayName("Voltar do Android vale Esc; teclas comuns passam sem mudança")
    void voltar() {
        assertEquals(Keys.ESCAPE, TeclasEquivalentes.traduzir(Keys.BACK));
        assertEquals(Keys.W, TeclasEquivalentes.traduzir(Keys.W));
        assertEquals(Keys.ENTER, TeclasEquivalentes.traduzir(Keys.ENTER));
    }

    @Test
    @DisplayName("controle: A embarca, B aborta, e o direcional já é o das setas")
    void controleBluetooth() {
        assertEquals(Optional.of(Comando.EMBARCAR), mapeador.comandoPara(TeclasEquivalentes.traduzir(Keys.BUTTON_A)));
        assertEquals(Optional.of(Comando.ABORTAR), mapeador.comandoPara(TeclasEquivalentes.traduzir(Keys.BUTTON_B)));
        assertEquals(Keys.UP, Keys.DPAD_UP, "mesmo código no libGDX");
        assertEquals(Optional.of(Comando.CIMA), mapeador.comandoPara(TeclasEquivalentes.traduzir(Keys.DPAD_UP)));
        assertEquals(Optional.of(Comando.DIREITA), mapeador.comandoPara(TeclasEquivalentes.traduzir(Keys.DPAD_RIGHT)));
    }
}
