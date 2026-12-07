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
    @DisplayName("maior que a área livre: encolhe na mesma proporção; se cabe, fica igual")
    void cabendoNoMonitor() {
        // Notebook 1366 x 768 com barra de tarefas: sobram cerca de 1350 x 680 para a janela.
        assertEquals(new TamanhoDaJanela(1350, 607), new TamanhoDaJanela(1800, 810).cabendoEm(1350, 680));
        assertEquals(TamanhoDaJanela.toque(), TamanhoDaJanela.toque().cabendoEm(1350, 680));
        assertEquals(new TamanhoDaJanela(400, 300), TamanhoDaJanela.desktop().cabendoEm(100, 100), "nunca abaixo do mínimo");
    }

    @Test
    @DisplayName("maior janela com a proporção do modo toque (20:9) que cabe na área livre")
    void maiorNoMonitor() {
        assertEquals(new TamanhoDaJanela(1350, 607), TamanhoDaJanela.toque().maiorEm(1350, 680));
        assertEquals(new TamanhoDaJanela(1904, 856), TamanhoDaJanela.toque().maiorEm(1904, 992));
        assertEquals(new TamanhoDaJanela(906, 680), TamanhoDaJanela.desktop().maiorEm(1350, 680));
    }

    @Test
    @DisplayName("padrões do desktop (4:3) e do modo toque (20:9) e construtor validado")
    void padroes() {
        assertEquals(new TamanhoDaJanela(800, 600), TamanhoDaJanela.desktop());
        assertEquals(new TamanhoDaJanela(1200, 540), TamanhoDaJanela.toque());
        assertThrows(IllegalArgumentException.class, () -> new TamanhoDaJanela(100, 100));
    }
}
