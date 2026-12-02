package br.edu.unifor.missaomarte.application.servidor;

import java.util.Objects;

/**
 * Por que uma chamada ao servidor não deu certo, já com a frase que o jogador vai ler.
 * O tipo permite à tela decidir o que oferecer (tentar de novo, entrar de novo, corrigir campos).
 */
public record FalhaServidor(Tipo tipo, String mensagem) {

    public enum Tipo {
        /** Servidor desligado, endereço errado ou sem resposta dentro do tempo limite. */
        SEM_CONEXAO,
        /** Credenciais erradas, ou token ausente, inválido ou vencido (HTTP 401). */
        NAO_AUTORIZADO,
        /** O servidor recusou os dados enviados (HTTP 400). */
        DADOS_INVALIDOS,
        /** Nome de conta já usado (HTTP 409). */
        CONFLITO,
        /** Qualquer outro erro do lado do servidor. */
        ERRO_SERVIDOR
    }

    public static final String SEM_CONEXAO_MENSAGEM = "Não foi possível conectar ao servidor.";

    public FalhaServidor {
        Objects.requireNonNull(tipo, "tipo");
        Objects.requireNonNull(mensagem, "mensagem");
    }

    public static FalhaServidor semConexao() {
        return new FalhaServidor(Tipo.SEM_CONEXAO, SEM_CONEXAO_MENSAGEM);
    }

    /** Vale a pena oferecer "Tentar de novo" sem mudar nada? Só quando o problema foi de conexão ou do servidor. */
    public boolean podeTentarDeNovo() {
        return tipo == Tipo.SEM_CONEXAO || tipo == Tipo.ERRO_SERVIDOR;
    }
}
