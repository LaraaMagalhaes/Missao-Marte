package br.edu.unifor.missaomarte.application.servidor;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Guarda o que o callback recebeu, para o teste conferir depois. */
class RespostaGravada<T> implements RespostaServidor<T> {

    private T valor;
    private FalhaServidor falha;
    private int chamadas;

    @Override
    public void sucesso(T valor) {
        this.valor = valor;
        chamadas++;
    }

    @Override
    public void falha(FalhaServidor falha) {
        this.falha = falha;
        chamadas++;
    }

    T valor() {
        assertNull(falha, () -> "Esperava sucesso, veio falha: " + falha);
        return valor;
    }

    FalhaServidor falha() {
        assertNotNull(falha, "Esperava falha, veio sucesso");
        return falha;
    }

    int chamadas() {
        return chamadas;
    }
}
