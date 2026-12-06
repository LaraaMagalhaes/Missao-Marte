package br.edu.unifor.missaomarte.gdx.toque;

import br.edu.unifor.missaomarte.application.Comando;
import java.util.Optional;

/**
 * Os botões grandes da partida no modo toque. Cada um vira o mesmo {@link Comando} das teclas, e
 * a partida não sabe de onde o comando veio. Pausar e Som não são comandos da partida: a tela os
 * trata como trata as teclas {@code P} e {@code M}.
 */
public enum ControleDeToque {
    CIMA("CIMA", Comando.CIMA),
    BAIXO("BAIXO", Comando.BAIXO),
    ESQUERDA("ESQUERDA", Comando.ESQUERDA),
    DIREITA("DIREITA", Comando.DIREITA),
    EMBARCAR("Embarcar", Comando.EMBARCAR),
    PAUSAR("Pausar", null),
    ABORTAR("Abortar", Comando.ABORTAR),
    SOM("Som", null);

    private final String rotulo;
    private final Comando comando;

    ControleDeToque(String rotulo, Comando comando) {
        this.rotulo = rotulo;
        this.comando = comando;
    }

    public String rotulo() {
        return rotulo;
    }

    /** O comando da partida, ou vazio para Pausar e Som. */
    public Optional<Comando> comando() {
        return Optional.ofNullable(comando);
    }

    /** Só as setas repetem com o dedo apoiado, como uma tecla segurada. */
    public boolean repete() {
        return this == CIMA || this == BAIXO || this == ESQUERDA || this == DIREITA;
    }
}
