package br.edu.unifor.missaomarte.application;

import br.edu.unifor.missaomarte.domain.Passageiro;
import java.util.Objects;

/**
 * Fato ocorrido em um turno. A regra só registra o que aconteceu; cada interface
 * decide como mostrar (texto no console, som e animação na versão gráfica).
 *
 * @param passageiro nome do passageiro envolvido, quando houver
 * @param valor      pontos ganhos no embarque, vidas restantes após uma colisão
 *                   ou quantidade de passageiros entregues na plataforma
 */
public record EventoPartida(TipoEvento tipo, String passageiro, int valor) {

    public EventoPartida {
        Objects.requireNonNull(tipo, "tipo");
    }

    public static EventoPartida de(TipoEvento tipo) {
        return new EventoPartida(tipo, null, 0);
    }

    public static EventoPartida embarque(Passageiro passageiro) {
        return new EventoPartida(TipoEvento.PASSAGEIRO_EMBARCADO, passageiro.nome(), passageiro.pontuacao());
    }

    public static EventoPartida entrega(int quantidade) {
        return new EventoPartida(TipoEvento.PASSAGEIROS_ENTREGUES, null, quantidade);
    }

    public static EventoPartida colisao(int vidasRestantes) {
        return new EventoPartida(TipoEvento.COLISAO, null, vidasRestantes);
    }
}
