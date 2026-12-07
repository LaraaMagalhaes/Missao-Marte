package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TamanhoDaJanelaTest {

    @Test
    @DisplayName("lê LxA, com x maiúsculo ou minúsculo e espaços nas pontas")
    void leFormatoValido() {
        assertEquals(Optional.of(new TamanhoDaJanela(1800, 810)), TamanhoDaJanela.deTexto("1800x810"));
        assertEquals(Optional.of(new TamanhoDaJanela(400, 300)), TamanhoDaJanela.deTexto(" 400X300 "));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1800", "1800x", "x810", "1800*810", "1800 x 810", "-800x600",
            "399x600", "800x299", "9999x600", "18000x810", "1800x810x2", "abc"})
    @DisplayName("formato errado ou fora dos limites: vazio, o lançador usa o padrão")
    void recusaInvalidos(String texto) {
        assertEquals(Optional.empty(), TamanhoDaJanela.deTexto(texto));
    }

    @Test
    @DisplayName("sem a opção: vazio")
    void semOpcao() {
        assertEquals(Optional.empty(), TamanhoDaJanela.deTexto(null));
    }

    @Test
    @DisplayName("padrões do desktop (4:3) e do modo toque (20:9) e construtor validado")
    void padroes() {
        assertEquals(new TamanhoDaJanela(800, 600), TamanhoDaJanela.desktop());
        assertEquals(new TamanhoDaJanela(1200, 540), TamanhoDaJanela.toque());
        assertThrows(IllegalArgumentException.class, () -> new TamanhoDaJanela(100, 100));
    }
}
