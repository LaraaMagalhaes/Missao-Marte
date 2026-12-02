package br.edu.unifor.missaomarte.servidor.auth;

import java.time.Instant;

/**
 * Resposta do login: o token, o tipo ("Bearer", como vai no cabeçalho), quando ele expira e o
 * nome da conta como foi cadastrado (é o que o jogo mostra).
 */
public record TokenResposta(String token, String tipo, Instant expiraEm, String nome) {

    /** O token não aparece em log nem em mensagem de erro. */
    @Override
    public String toString() {
        return "TokenResposta[token=***, tipo=" + tipo + ", expiraEm=" + expiraEm + ", nome=" + nome + "]";
    }
}
