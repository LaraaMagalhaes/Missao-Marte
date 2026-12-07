package br.edu.unifor.missaomarte.domain;

import java.util.Objects;

/** Pessoa à espera de resgate. Cada subtipo define o próprio valor em pontos. */
public abstract class Passageiro implements ElementoMapa {

    private final String nome;
    private final Posicao posicao;

    protected Passageiro(String nome, Posicao posicao) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O passageiro precisa de um nome.");
        }
        this.nome = nome;
        this.posicao = Objects.requireNonNull(posicao, "posicao");
    }

    public String nome() {
        return nome;
    }

    @Override
    public Posicao posicao() {
        return posicao;
    }

    /** Pontos somados à partida quando o passageiro embarca. */
    public abstract int pontuacao();

    @Override
    public String toString() {
        return nome + " (" + tipo().rotulo() + ") em " + posicao;
    }
}
