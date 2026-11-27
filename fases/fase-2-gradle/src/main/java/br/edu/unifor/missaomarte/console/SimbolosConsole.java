package br.edu.unifor.missaomarte.console;

import br.edu.unifor.missaomarte.domain.TipoElemento;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Aparência de cada tipo de elemento no console. O switch não tem default de propósito:
 * se um novo {@link TipoElemento} for criado, o compilador obriga a definir o símbolo aqui.
 */
public final class SimbolosConsole {

    public static final char VAZIO = '.';

    private SimbolosConsole() {
    }

    public static char de(TipoElemento tipo) {
        return switch (tipo) {
            case NAVE -> '@';
            case PROFESSOR -> 'P';
            case ENGENHEIRO -> 'E';
            case ASTRONAUTA -> 'T';
            case ASTEROIDE -> '#';
            case INIMIGO -> 'X';
            case PLATAFORMA -> 'L';
        };
    }

    public static String legenda() {
        String elementos = Arrays.stream(TipoElemento.values())
                .map(tipo -> de(tipo) + "=" + tipo.rotulo())
                .collect(Collectors.joining(", "));
        return "Legenda: " + elementos + ", " + VAZIO + "=Vazio";
    }
}
