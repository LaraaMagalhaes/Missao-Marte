package br.edu.unifor.missaomarte.application;

import java.util.List;
import java.util.Objects;

public record ResultadoTurno(List<EventoPartida> eventos, EstadoPartida estado) {

    public ResultadoTurno {
        eventos = List.copyOf(eventos);
        Objects.requireNonNull(estado, "estado");
    }

    public boolean contem(TipoEvento tipo) {
        return eventos.stream().anyMatch(evento -> evento.tipo() == tipo);
    }
}
