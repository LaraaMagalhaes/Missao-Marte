package br.edu.unifor.missaomarte.application.servidor;

import java.util.List;

/**
 * Porta do servidor de ranking (Ports and Adapters). A aplicação conhece só este contrato; o
 * adaptador HTTP fica no pacote {@code gdx} e é escolhido pelo lançador de cada plataforma.
 * Os testes usam uma implementação falsa, sem rede.
 *
 * <p>Todas as operações são assíncronas: retornam na hora e entregam o resultado depois, por
 * {@link RespostaServidor}. As protegidas recebem a {@link Sessao} com o token.
 */
public interface ServidorRanking {

    /** Cria a conta. Sucesso traz o nome como o servidor gravou. */
    void cadastrar(String nome, String senha, RespostaServidor<String> resposta);

    void entrar(String nome, String senha, RespostaServidor<Sessao> resposta);

    /** Pede ao servidor que revogue o token. */
    void sair(Sessao sessao, RespostaServidor<Void> resposta);

    void enviarPartida(Sessao sessao, PartidaParaEnvio partida, RespostaServidor<Void> resposta);

    /** Últimas partidas do jogador, da mais recente para a mais antiga. */
    void buscarHistorico(Sessao sessao, RespostaServidor<List<PartidaDoHistorico>> resposta);

    void buscarRanking(Sessao sessao, RespostaServidor<List<LinhaRankingGlobal>> resposta);
}
