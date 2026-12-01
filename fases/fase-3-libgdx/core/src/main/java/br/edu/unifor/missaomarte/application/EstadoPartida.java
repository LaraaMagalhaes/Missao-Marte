package br.edu.unifor.missaomarte.application;

public enum EstadoPartida {
    EM_ANDAMENTO,
    VITORIA,
    DERROTA,
    ABORTADA;

    public boolean encerrada() {
        return this != EM_ANDAMENTO;
    }
}
