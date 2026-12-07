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
import com.badlogic.gdx.Graphics.DisplayMode;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Optional;
import java.util.Random;
import org.lwjgl.glfw.GLFW;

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
 * muda o tamanho inicial da janela, e {@code -Dmissaomarte.janela=max} usa a maior janela da
 * proporção do modo que cabe no monitor (por exemplo, para transmitir o jogo a um tablet). Qualquer
 * tamanho maior que o monitor é encolhido na mesma proporção.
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

    /** Espaço da barra de título e das bordas, que ficam fora da área de desenho da janela. */
    private static final int MOLDURA_LARGURA = 16;
    private static final int MOLDURA_ALTURA = 48;

    /**
     * {@code -Dmissaomarte.janela}: {@code LxA} ou {@code max}. Inválido: avisa e usa o tamanho padrão
     * do modo. O resultado sempre cabe no monitor principal, onde a janela abre.
     */
    private static TamanhoDaJanela tamanhoDaJanela(ModoDeEntrada modo) {
        TamanhoDaJanela padrao = modo.toque() ? TamanhoDaJanela.toque() : TamanhoDaJanela.desktop();
        int[] livre = areaLivreDoMonitor();
        String informado = System.getProperty("missaomarte.janela");
        if (informado != null && informado.strip().equalsIgnoreCase("max")) {
            return padrao.maiorEm(livre[0], livre[1]);
        }
        TamanhoDaJanela pedido = informado == null ? padrao : TamanhoDaJanela.deTexto(informado).orElseGet(() -> {
            System.err.println("missaomarte.janela ignorado (use max ou LxA, de " + TamanhoDaJanela.MINIMO_LARGURA + "x"
                    + TamanhoDaJanela.MINIMO_ALTURA + " a " + TamanhoDaJanela.MAXIMO + "x" + TamanhoDaJanela.MAXIMO
                    + "): usando " + padrao.largura() + "x" + padrao.altura());
            return padrao;
        });
        TamanhoDaJanela cabendo = pedido.cabendoEm(livre[0], livre[1]);
        if (!cabendo.equals(pedido)) {
            System.err.println("missaomarte.janela: " + pedido.largura() + "x" + pedido.altura()
                    + " não cabe no monitor; usando " + cabendo.largura() + "x" + cabendo.altura());
        }
        return cabendo;
    }

    /**
     * Largura e altura que sobram para a área de desenho no monitor principal: a área de trabalho
     * (sem a barra de tarefas) menos a moldura da janela. Sem essa informação, a tela inteira.
     */
    private static int[] areaLivreDoMonitor() {
        DisplayMode tela = Lwjgl3ApplicationConfiguration.getDisplayMode(); // também inicializa o GLFW
        int[] x = new int[1];
        int[] y = new int[1];
        int[] largura = {tela.width};
        int[] altura = {tela.height};
        long monitor = GLFW.glfwGetPrimaryMonitor();
        if (monitor != 0L) {
            GLFW.glfwGetMonitorWorkarea(monitor, x, y, largura, altura);
        }
        if (largura[0] <= 0 || altura[0] <= 0) {
            largura[0] = tela.width;
            altura[0] = tela.height;
        }
        return new int[] {largura[0] - MOLDURA_LARGURA, altura[0] - MOLDURA_ALTURA};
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
