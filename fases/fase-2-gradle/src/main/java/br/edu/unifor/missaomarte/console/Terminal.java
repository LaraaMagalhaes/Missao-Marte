package br.edu.unifor.missaomarte.console;

import java.io.PrintStream;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;

/** Entrada e saída de texto. Recebe os fluxos de fora para que o console possa ser testado. */
public class Terminal {

    private final Scanner entrada;
    private final PrintStream saida;

    public Terminal(Scanner entrada, PrintStream saida) {
        this.entrada = Objects.requireNonNull(entrada, "entrada");
        this.saida = Objects.requireNonNull(saida, "saida");
    }

    public void escrever(String texto) {
        saida.println(texto);
    }

    public void escrever(String formato, Object... argumentos) {
        saida.println(String.format(formato, argumentos));
    }

    /** Mostra o prompt e lê uma linha sem espaços nas pontas. Vazio quando a entrada termina. */
    public Optional<String> ler(String prompt) {
        saida.print(prompt);
        saida.flush();
        if (!entrada.hasNextLine()) {
            return Optional.empty();
        }
        return Optional.of(entrada.nextLine().trim());
    }
}
