package br.edu.unifor.missaomarte.console;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.Comando;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class InterpretadorComandosTest {

    private final InterpretadorComandos interpretador = new InterpretadorComandos();

    @Test
    @DisplayName("traduz as teclas da versão original")
    void teclasOriginais() {
        assertEquals(Optional.of(Comando.CIMA), interpretador.interpretar("w"));
        assertEquals(Optional.of(Comando.BAIXO), interpretador.interpretar("s"));
        assertEquals(Optional.of(Comando.ESQUERDA), interpretador.interpretar("a"));
        assertEquals(Optional.of(Comando.DIREITA), interpretador.interpretar("d"));
        assertEquals(Optional.of(Comando.EMBARCAR), interpretador.interpretar("c"));
        assertEquals(Optional.of(Comando.ABORTAR), interpretador.interpretar("q"));
    }

    @Test
    @DisplayName("ignora maiúsculas e considera só a primeira letra")
    void primeiraLetra() {
        assertEquals(Optional.of(Comando.DIREITA), interpretador.interpretar("D"));
        assertEquals(Optional.of(Comando.CIMA), interpretador.interpretar("  wasd"));
    }

    @Test
    @DisplayName("entrada vazia ou desconhecida não vira comando")
    void entradaInvalida() {
        assertTrue(interpretador.interpretar("").isEmpty());
        assertTrue(interpretador.interpretar("   ").isEmpty());
        assertTrue(interpretador.interpretar("x").isEmpty());
        assertTrue(interpretador.interpretar(null).isEmpty());
    }
}
