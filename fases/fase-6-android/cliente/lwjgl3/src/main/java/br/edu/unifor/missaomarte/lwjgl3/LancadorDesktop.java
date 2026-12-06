package br.edu.unifor.missaomarte.lwjgl3;

import br.edu.unifor.missaomarte.application.MissaoFactory;
import br.edu.unifor.missaomarte.application.ranking.ServicoRanking;
import br.edu.unifor.missaomarte.application.servidor.ContaDoJogador;
import br.edu.unifor.missaomarte.gdx.MissaoMarteJogo;
import br.edu.unifor.missaomarte.gdx.rede.ServidorHttp;
import br.edu.unifor.missaomarte.infrastructure.ranking.RepositorioRankingJson;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Random;

/**
 * Ponto de entrada do desktop (composition root), no lugar do {@code Main} do console.
 *
 * <p>É o único lugar que escolhe implementações concretas: ranking local em arquivo JSON (modo
 * convidado), servidor HTTP (modo conectado), relógio do sistema e sorteio com ou sem semente.
 * O jogo recebe tudo pronto e não sabe de onde veio.
 *
 * <p>Propriedades opcionais: {@code -Dmissaomarte.semente=42} repete o cenário,
 * {@code -Dmissaomarte.ranking=caminho/ranking.json} muda o arquivo do ranking local e
 * {@code -Dmissaomarte.servidor=http://host:porta} muda o endereço do servidor.
 */
public final class LancadorDesktop {

    /** Servidor padrão: o da própria máquina, na porta do Spring Boot. */
    public static final String SERVIDOR_PADRAO = "http://localhost:8080";

    private LancadorDesktop() {
    }

    public static void main(String[] args) {
        Clock relogio = Clock.systemDefaultZone();
        Long semente = Long.getLong("missaomarte.semente");
        Random random = semente == null ? new Random() : new Random(semente);
        Path arquivoRanking = Path.of(System.getProperty("missaomarte.ranking", "ranking.json"));
        String servidor = System.getProperty("missaomarte.servidor", SERVIDOR_PADRAO);

        MissaoMarteJogo jogo = new MissaoMarteJogo(
                new MissaoFactory(random),
                new ServicoRanking(new RepositorioRankingJson(arquivoRanking), relogio),
                relogio,
                new ContaDoJogador(new ServidorHttp(servidor)));

        new Lwjgl3Application(jogo, configuracao());
    }

    private static Lwjgl3ApplicationConfiguration configuracao() {
        Lwjgl3ApplicationConfiguration configuracao = new Lwjgl3ApplicationConfiguration();
        configuracao.setTitle("Missão Marte Unifor");
        configuracao.setWindowedMode(800, 600);
        // Abaixo disso o texto do painel fica ilegível; acima, o FitViewport amplia mantendo 4:3.
        configuracao.setWindowSizeLimits(400, 300, -1, -1);
        configuracao.useVsync(true);
        // Limite de quadros com a janela em foco; o vsync já limita à taxa do monitor quando suportado.
        configuracao.setForegroundFPS(60);
        return configuracao;
    }
}
