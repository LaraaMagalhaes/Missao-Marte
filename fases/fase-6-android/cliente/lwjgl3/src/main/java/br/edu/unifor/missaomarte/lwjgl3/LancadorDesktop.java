package br.edu.unifor.missaomarte.lwjgl3;

import br.edu.unifor.missaomarte.application.MissaoFactory;
import br.edu.unifor.missaomarte.application.ranking.ServicoRanking;
import br.edu.unifor.missaomarte.application.servidor.ContaDoJogador;
import br.edu.unifor.missaomarte.application.servidor.EnderecoServidor;
import br.edu.unifor.missaomarte.application.servidor.ServidorEscolhido;
import br.edu.unifor.missaomarte.gdx.MissaoMarteJogo;
import br.edu.unifor.missaomarte.gdx.ModoDeEntrada;
import br.edu.unifor.missaomarte.gdx.TamanhoDaJanela;
import br.edu.unifor.missaomarte.gdx.plataforma.PreferenciasLibgdx;
import br.edu.unifor.missaomarte.gdx.rede.ServidorHttp;
import br.edu.unifor.missaomarte.infrastructure.ranking.RepositorioRankingJson;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Optional;
import java.util.Random;

/**
 * Ponto de entrada do desktop (composition root), no lugar do {@code Main} do console.
 *
 * <p>É o único lugar que escolhe implementações concretas: ranking local em arquivo JSON (modo
 * convidado), servidor HTTP (modo conectado), relógio do sistema e sorteio com ou sem semente.
 * O jogo recebe tudo pronto e não sabe de onde veio.
 *
 * <p>Propriedades opcionais: {@code -Dmissaomarte.semente=42} repete o cenário,
 * {@code -Dmissaomarte.ranking=caminho/ranking.json} muda o arquivo do ranking local,
 * {@code -Dmissaomarte.servidor=http://host:porta} muda o endereço <b>padrão</b> do servidor (o
 * salvo na tela "Servidor" vale mais) e {@code -Dmissaomarte.toque=true} liga o modo toque, com o
 * mouse no papel do dedo, numa janela com a proporção de um celular. {@code -Dmissaomarte.janela=1800x810}
 * muda o tamanho inicial da janela (por exemplo, para transmitir o jogo a um tablet).
 */
public final class LancadorDesktop {

    private LancadorDesktop() {
    }

    public static void main(String[] args) {
        Clock relogio = Clock.systemDefaultZone();
        Long semente = Long.getLong("missaomarte.semente");
        Random random = semente == null ? new Random() : new Random(semente);
        Path arquivoRanking = Path.of(System.getProperty("missaomarte.ranking", "ranking.json"));
        ModoDeEntrada modo = Boolean.getBoolean("missaomarte.toque") ? ModoDeEntrada.toqueNoDesktop() : ModoDeEntrada.desktop();

        ServidorEscolhido servidor = new ServidorEscolhido(PreferenciasLibgdx.doJogo(), padraoDaLinhaDeComando());
        ServidorHttp http = new ServidorHttp(servidor::atual);

        MissaoMarteJogo jogo = new MissaoMarteJogo(
                new MissaoFactory(random),
                new ServicoRanking(new RepositorioRankingJson(arquivoRanking), relogio),
                relogio,
                new ContaDoJogador(http),
                servidor,
                http,
                modo);

        new Lwjgl3Application(jogo, configuracao(modo));
    }

    /** {@code -Dmissaomarte.servidor}, se for um endereço válido. Inválido: avisa e usa o padrão fixo. */
    private static Optional<EnderecoServidor> padraoDaLinhaDeComando() {
        String informado = System.getProperty("missaomarte.servidor");
        if (informado == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(EnderecoServidor.deUrl(informado));
        } catch (IllegalArgumentException e) {
            System.err.println("missaomarte.servidor ignorado (" + e.getMessage() + "): usando "
                    + ServidorEscolhido.PADRAO_FIXO.url());
            return Optional.empty();
        }
    }

    /** {@code -Dmissaomarte.janela=LxA}, se for válido. Inválido: avisa e usa o tamanho padrão do modo. */
    private static TamanhoDaJanela tamanhoDaJanela(ModoDeEntrada modo) {
        TamanhoDaJanela padrao = modo.toque() ? TamanhoDaJanela.toque() : TamanhoDaJanela.desktop();
        String informado = System.getProperty("missaomarte.janela");
        if (informado == null) {
            return padrao;
        }
        return TamanhoDaJanela.deTexto(informado).orElseGet(() -> {
            System.err.println("missaomarte.janela ignorado (use LxA, de " + TamanhoDaJanela.MINIMO_LARGURA + "x"
                    + TamanhoDaJanela.MINIMO_ALTURA + " a " + TamanhoDaJanela.MAXIMO + "x" + TamanhoDaJanela.MAXIMO
                    + "): usando " + padrao.largura() + "x" + padrao.altura());
            return padrao;
        });
    }

    private static Lwjgl3ApplicationConfiguration configuracao(ModoDeEntrada modo) {
        Lwjgl3ApplicationConfiguration configuracao = new Lwjgl3ApplicationConfiguration();
        configuracao.setTitle(modo.toque() ? "Missão Marte Unifor (modo toque)" : "Missão Marte Unifor");
        // Modo toque: 1200 x 540, a proporção 20:9 de um celular deitado, para ver os controles grandes.
        TamanhoDaJanela janela = tamanhoDaJanela(modo);
        configuracao.setWindowedMode(janela.largura(), janela.altura());
        // Abaixo disso o texto do painel fica ilegível; acima, o viewport amplia mantendo a proporção.
        configuracao.setWindowSizeLimits(400, 300, -1, -1);
        configuracao.useVsync(true);
        // Limite de quadros com a janela em foco; o vsync já limita à taxa do monitor quando suportado.
        configuracao.setForegroundFPS(60);
        return configuracao;
    }
}
