package br.edu.unifor.missaomarte.servidor.erro;

/**
 * Pedido sem identidade válida: credenciais erradas no login ou token ausente, inválido ou
 * expirado numa rota protegida. Sempre vira 401, com uma mensagem que não revela a causa exata.
 */
public class ErroDeAutenticacao extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ErroDeAutenticacao(String mensagem) {
        super(mensagem);
    }
}
