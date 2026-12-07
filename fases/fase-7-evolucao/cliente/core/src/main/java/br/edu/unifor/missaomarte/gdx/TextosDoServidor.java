package br.edu.unifor.missaomarte.gdx;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Formatação dos dados que vêm do servidor para as telas de histórico e ranking global.
 * O servidor manda a hora em UTC; aqui ela vira a hora local do computador do jogador.
 */
public final class TextosDoServidor {

    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private TextosDoServidor() {
    }

    public static String dataHora(Instant instante, ZoneId fuso) {
        return DATA_HORA.format(instante.atZone(fuso));
    }

    public static String resultado(boolean vitoria) {
        return vitoria ? "Vitória" : "Derrota";
    }

    public static String duracao(long segundos) {
        return segundos + " s";
    }
}
