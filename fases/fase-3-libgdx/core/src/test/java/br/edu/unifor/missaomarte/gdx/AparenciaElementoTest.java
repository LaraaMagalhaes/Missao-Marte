package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.domain.TipoElemento;
import com.badlogic.gdx.graphics.Color;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AparenciaElementoTest {

    @Test
    @DisplayName("as letras são as mesmas do mapa do console")
    void mesmasLetrasDoConsole() {
        String letras = Arrays.stream(TipoElemento.values())
                .map(tipo -> String.valueOf(AparenciaElemento.simbolo(tipo)))
                .collect(Collectors.joining());

        assertEquals("@PET#XL", letras);
    }

    @Test
    @DisplayName("cada tipo tem uma cor diferente, para ser reconhecido sem ler a letra")
    void coresDistintas() {
        Set<Color> cores = Arrays.stream(TipoElemento.values())
                .map(AparenciaElemento::cor)
                .collect(Collectors.toSet());

        assertEquals(TipoElemento.values().length, cores.size());
    }

    @Test
    @DisplayName("a cor devolvida é uma cópia: alterá-la não muda a próxima consulta")
    void corEhCopia() {
        Color cor = AparenciaElemento.cor(TipoElemento.NAVE);
        Color original = new Color(cor);

        cor.a = 0.1f;

        assertEquals(original, AparenciaElemento.cor(TipoElemento.NAVE));
        assertNotEquals(original, cor);
    }

    @Test
    @DisplayName("a legenda tem uma linha por tipo, gerada dos próprios tipos, e a fonte desenha todas")
    void legenda() {
        String legenda = AparenciaElemento.legenda();

        assertEquals(TipoElemento.values().length, legenda.lines().count());
        for (TipoElemento tipo : TipoElemento.values()) {
            assertTrue(legenda.contains(AparenciaElemento.simbolo(tipo) + " = " + tipo.rotulo()));
        }
        assertEquals("", GlifosFontePadrao.ausentes(legenda));
    }
}
