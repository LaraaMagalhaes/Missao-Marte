package br.edu.unifor.missaomarte.console;

import br.edu.unifor.missaomarte.application.Comando;
import java.util.Optional;

/** Traduz o texto digitado em um {@link Comando}. Como no original, vale a primeira letra. */
public class InterpretadorComandos {

    public Optional<Comando> interpretar(String entrada) {
        if (entrada == null || entrada.isBlank()) {
            return Optional.empty();
        }
        return switch (Character.toLowerCase(entrada.trim().charAt(0))) {
            case 'w' -> Optional.of(Comando.CIMA);
            case 's' -> Optional.of(Comando.BAIXO);
            case 'a' -> Optional.of(Comando.ESQUERDA);
            case 'd' -> Optional.of(Comando.DIREITA);
            case 'c' -> Optional.of(Comando.EMBARCAR);
            case 'q' -> Optional.of(Comando.ABORTAR);
            default -> Optional.empty();
        };
    }
}
