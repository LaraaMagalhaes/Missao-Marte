package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.Comando;
import br.edu.unifor.missaomarte.application.Partida;
import br.edu.unifor.missaomarte.application.RelogioAjustavel;
import br.edu.unifor.missaomarte.domain.CenarioDeTeste;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RelogioPausavelTest {

    private final RelogioAjustavel base = RelogioAjustavel.em("2026-12-02T10:00:00Z");
    private final RelogioPausavel relogio = new RelogioPausavel(base);

    @Test
    @DisplayName("sem pausa, acompanha o relógio de base")
    void semPausa() {
        base.avancar(Duration.ofSeconds(30));

        assertEquals(Instant.parse("2026-12-02T10:00:30Z"), relogio.instant());
        assertFalse(relogio.pausado());
    }

    @Test
    @DisplayName("pausado, fica parado; ao retomar, desconta o tempo de pausa")
    void pausaERetomada() {
        base.avancar(Duration.ofSeconds(10));
        relogio.pausar();
        base.avancar(Duration.ofMinutes(5));

        assertTrue(relogio.pausado());
        assertEquals(Instant.parse("2026-12-02T10:00:10Z"), relogio.instant());

        relogio.retomar();
        base.avancar(Duration.ofSeconds(7));

        assertEquals(Instant.parse("2026-12-02T10:00:17Z"), relogio.instant());
    }

    @Test
    @DisplayName("pausar duas vezes ou retomar sem pausa não muda nada")
    void chamadasRepetidas() {
        relogio.retomar();
        relogio.pausar();
        base.avancar(Duration.ofSeconds(20));
        relogio.pausar();
        base.avancar(Duration.ofSeconds(20));
        relogio.retomar();
        relogio.retomar();

        assertEquals(Instant.parse("2026-12-02T10:00:00Z"), relogio.instant());
    }

    @Test
    @DisplayName("a duração da partida não conta o tempo em que o jogo ficou pausado")
    void partidaIgnoraPausa() {
        Partida partida = new Partida("Ana", Dificuldade.MEDIO,
                CenarioDeTeste.mapaDeRaio(2).professorEm(2, 2).criar(), relogio);

        base.avancar(Duration.ofSeconds(12));
        relogio.pausar();
        base.avancar(Duration.ofMinutes(10));
        relogio.retomar();
        base.avancar(Duration.ofSeconds(3));
        partida.executar(Comando.ABORTAR);

        assertEquals(15, partida.duracaoSegundos());
    }
}
