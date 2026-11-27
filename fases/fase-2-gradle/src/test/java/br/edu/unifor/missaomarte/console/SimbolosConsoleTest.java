package br.edu.unifor.missaomarte.console;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.edu.unifor.missaomarte.domain.TipoElemento;
import java.util.Arrays;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SimbolosConsoleTest {

    @Test
    @DisplayName("a legenda montada a partir dos tipos é igual à da versão original")
    void legendaOriginal() {
        assertEquals("Legenda: @=Nave, P=Professor, E=Engenheiro, T=Astronauta, #=Asteroide, "
                + "X=Inimigo, L=Plataforma de Pouso, .=Vazio", SimbolosConsole.legenda());
    }

    @Test
    @DisplayName("cada tipo tem um símbolo próprio, diferente do vazio")
    void simbolosDistintos() {
        long distintos = Arrays.stream(TipoElemento.values()).map(SimbolosConsole::de).distinct().count();

        assertEquals(TipoElemento.values().length, distintos);
        assertEquals(0, Arrays.stream(TipoElemento.values())
                .filter(tipo -> SimbolosConsole.de(tipo) == SimbolosConsole.VAZIO).count());
    }
}
