package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.EstadoPartida;
import br.edu.unifor.missaomarte.application.EventoPartida;
import br.edu.unifor.missaomarte.application.ResultadoTurno;
import br.edu.unifor.missaomarte.application.TipoEvento;
import br.edu.unifor.missaomarte.gdx.SonsDaPartida.Som;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SonsDaPartidaTest {

    @Test
    @DisplayName("colisão toca o som de colisão")
    void colisao() {
        assertEquals(Optional.of(Som.COLISAO), SonsDaPartida.paraTurno(turno(EventoPartida.colisao(2))));
    }

    @Test
    @DisplayName("vitória e derrota têm prioridade sobre a colisão do mesmo turno")
    void prioridade() {
        ResultadoTurno derrota = turno(EventoPartida.colisao(1), EventoPartida.de(TipoEvento.PONTUACAO_ESGOTADA));
        ResultadoTurno destruida = turno(EventoPartida.de(TipoEvento.NAVE_DESTRUIDA));
        ResultadoTurno vitoria = turno(EventoPartida.entrega(2), EventoPartida.de(TipoEvento.MISSAO_CUMPRIDA));

        assertEquals(Optional.of(Som.DERROTA), SonsDaPartida.paraTurno(derrota));
        assertEquals(Optional.of(Som.DERROTA), SonsDaPartida.paraTurno(destruida));
        assertEquals(Optional.of(Som.VITORIA), SonsDaPartida.paraTurno(vitoria));
    }

    @Test
    @DisplayName("embarque, entrega e avisos não têm som")
    void eventosSemSom() {
        assertTrue(SonsDaPartida.paraTurno(turno(EventoPartida.entrega(1))).isEmpty());
        assertTrue(SonsDaPartida.paraTurno(turno(EventoPartida.de(TipoEvento.NAVE_CHEIA))).isEmpty());
        assertTrue(SonsDaPartida.paraTurno(turno()).isEmpty());
    }

    private static ResultadoTurno turno(EventoPartida... eventos) {
        return new ResultadoTurno(List.of(eventos), EstadoPartida.EM_ANDAMENTO);
    }
}
