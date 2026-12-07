package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.servidor.LinhaRankingGlobal;
import br.edu.unifor.missaomarte.application.servidor.PartidaDoHistorico;
import br.edu.unifor.missaomarte.application.servidor.PartidaParaEnvio;
import br.edu.unifor.missaomarte.application.servidor.RespostaServidor;
import br.edu.unifor.missaomarte.application.servidor.ServidorRanking;
import br.edu.unifor.missaomarte.application.servidor.Sessao;
import br.edu.unifor.missaomarte.gdx.rede.ServidorHttp;
import java.util.List;

/**
 * Só para a ferramenta de capturas: repassa as chamadas ao servidor de verdade ou, quando
 * "desligado", a um endereço onde nada escuta (porta 1 da própria máquina). A falha mostrada
 * nas capturas é a falha real de conexão do {@code Gdx.net}, sem simulação.
 */
final class ServidorAlternavel implements ServidorRanking {

    /** Porta 1 de localhost: ninguém escuta, a conexão é recusada na hora. */
    private static final String ENDERECO_SEM_SERVIDOR = "http://127.0.0.1:1";

    private final ServidorRanking ligado;
    private final ServidorRanking desligado = new ServidorHttp(ENDERECO_SEM_SERVIDOR);
    private boolean disponivel = true;

    ServidorAlternavel(ServidorRanking ligado) {
        this.ligado = ligado;
    }

    void disponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    private ServidorRanking atual() {
        return disponivel ? ligado : desligado;
    }

    @Override
    public void cadastrar(String nome, String senha, RespostaServidor<String> resposta) {
        atual().cadastrar(nome, senha, resposta);
    }

    @Override
    public void entrar(String nome, String senha, RespostaServidor<Sessao> resposta) {
        atual().entrar(nome, senha, resposta);
    }

    @Override
    public void sair(Sessao sessao, RespostaServidor<Void> resposta) {
        atual().sair(sessao, resposta);
    }

    @Override
    public void enviarPartida(Sessao sessao, PartidaParaEnvio partida, RespostaServidor<Void> resposta) {
        atual().enviarPartida(sessao, partida, resposta);
    }

    @Override
    public void buscarHistorico(Sessao sessao, RespostaServidor<List<PartidaDoHistorico>> resposta) {
        atual().buscarHistorico(sessao, resposta);
    }

    @Override
    public void buscarRanking(Sessao sessao, RespostaServidor<List<LinhaRankingGlobal>> resposta) {
        atual().buscarRanking(sessao, resposta);
    }
}
