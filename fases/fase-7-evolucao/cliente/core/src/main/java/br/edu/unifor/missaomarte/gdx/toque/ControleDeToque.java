package br.edu.unifor.missaomarte.gdx.toque;

import br.edu.unifor.missaomarte.application.Comando;
import java.util.Optional;

/**
 * Os controles da partida no modo toque, no jeito dos controles de celular: um direcional em cruz
 * à esquerda e botões redondos de ação à direita. Cada um vira o mesmo {@link Comando} das teclas,
 * e a partida não sabe de onde o comando veio. Pausar não é comando da partida: a tela o trata
 * como a tecla {@code P}. O som fica no botão do canto da tela, como em todas as telas.
 */
public enum ControleDeToque {
    CIMA("CIMA", Comando.CIMA),
    BAIXO("BAIXO", Comando.BAIXO),
    ESQUERDA("ESQUERDA", Comando.ESQUERDA),
    DIREITA("DIREITA", Comando.DIREITA),
    EMBARCAR("Embarcar", Comando.EMBARCAR),
    ABORTAR("Abortar", Comando.ABORTAR),
    PAUSAR("Pausar", null);

    private final String rotulo;
    private final Comando comando;

    ControleDeToque(String rotulo, Comando comando) {
        this.rotulo = rotulo;
        this.comando = comando;
    }

    public String rotulo() {
        return rotulo;
    }

    /** O comando da partida, ou vazio para Pausar. */
    public Optional<Comando> comando() {
        return Optional.ofNullable(comando);
    }

    /** Só as setas repetem com o dedo apoiado, como uma tecla segurada. */
    public boolean repete() {
        return this == CIMA || this == BAIXO || this == ESQUERDA || this == DIREITA;
    }

    /** Setas formam a cruz do direcional; as ações são botões redondos. */
    public boolean redondo() {
        return !repete();
    }
}
