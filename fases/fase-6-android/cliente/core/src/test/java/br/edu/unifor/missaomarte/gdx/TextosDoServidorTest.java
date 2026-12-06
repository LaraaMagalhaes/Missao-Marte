package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TextosDoServidorTest {

    @Test
    @DisplayName("a hora UTC do servidor aparece na hora local do jogador")
    void dataHoraLocal() {
        Instant instante = Instant.parse("2026-12-02T18:27:01.934747Z");

        assertEquals("02/12/2026 15:27", TextosDoServidor.dataHora(instante, ZoneId.of("America/Fortaleza")));
        assertEquals("02/12/2026 18:27", TextosDoServidor.dataHora(instante, ZoneId.of("UTC")));
        assertEquals("03/12/2026 03:27", TextosDoServidor.dataHora(instante, ZoneId.of("Asia/Tokyo")));
    }

    @Test
    @DisplayName("resultado e duração em texto")
    void resultadoEDuracao() {
        assertEquals("Vitória", TextosDoServidor.resultado(true));
        assertEquals("Derrota", TextosDoServidor.resultado(false));
        assertEquals("75 s", TextosDoServidor.duracao(75));
    }
}
