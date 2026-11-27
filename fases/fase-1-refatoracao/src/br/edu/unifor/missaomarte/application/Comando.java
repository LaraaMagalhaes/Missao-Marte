package br.edu.unifor.missaomarte.application;

import br.edu.unifor.missaomarte.domain.Direcao;
import java.util.Optional;

/** Ações que o jogador pode pedir em um turno, independentes da tecla ou do toque que as gerou. */
public enum Comando {
    CIMA(Direcao.CIMA),
    BAIXO(Direcao.BAIXO),
    ESQUERDA(Direcao.ESQUERDA),
    DIREITA(Direcao.DIREITA),
    EMBARCAR(null),
    ABORTAR(null);

    private final Direcao direcao;

    Comando(Direcao direcao) {
        this.direcao = direcao;
    }

    public Optional<Direcao> direcao() {
        return Optional.ofNullable(direcao);
    }
}
