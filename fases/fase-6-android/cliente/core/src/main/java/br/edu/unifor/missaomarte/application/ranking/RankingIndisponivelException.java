package br.edu.unifor.missaomarte.application.ranking;

/** Falha ao ler, gravar ou limpar o ranking. A interface decide como avisar o jogador. */
public class RankingIndisponivelException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RankingIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
