package br.edu.unifor.missaomarte.servidor.usuario;

/** O nome pedido já pertence a outra conta (sem diferenciar maiúsculas). Vira 409. */
public class NomeEmUsoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NomeEmUsoException() {
        super("Este nome já está em uso. Escolha outro.");
    }
}
