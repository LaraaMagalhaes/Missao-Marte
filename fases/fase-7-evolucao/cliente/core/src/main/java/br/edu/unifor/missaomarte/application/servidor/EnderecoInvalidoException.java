package br.edu.unifor.missaomarte.application.servidor;

/** O texto informado não é um endereço de servidor aceito. A mensagem é para o jogador. */
public class EnderecoInvalidoException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public EnderecoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
