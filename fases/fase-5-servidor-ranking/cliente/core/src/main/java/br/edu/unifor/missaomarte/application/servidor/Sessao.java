package br.edu.unifor.missaomarte.application.servidor;

/**
 * Jogador conectado: o nome da conta e o token devolvido pelo login. Fica só na memória do jogo,
 * nunca em arquivo; ao fechar o jogo, o jogador volta a ser convidado.
 */
public record Sessao(String nome, String token) {

    public Sessao {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("A sessão precisa do nome da conta.");
        }
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("A sessão precisa do token.");
        }
    }

    /** O token não aparece em log nem em mensagem de erro. */
    @Override
    public String toString() {
        return "Sessao[nome=" + nome + ", token=***]";
    }
}
