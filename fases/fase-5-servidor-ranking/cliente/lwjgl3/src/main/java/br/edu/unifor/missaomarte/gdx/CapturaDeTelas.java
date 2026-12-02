package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.MissaoFactory;
import br.edu.unifor.missaomarte.application.ranking.ServicoRanking;
import br.edu.unifor.missaomarte.application.servidor.ContaDoJogador;
import br.edu.unifor.missaomarte.gdx.rede.ServidorHttp;
import br.edu.unifor.missaomarte.infrastructure.ranking.RepositorioRankingJson;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.utils.BufferUtils;
import com.badlogic.gdx.utils.ScreenUtils;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Ferramenta de evidências (não faz parte do jogo): abre a janela, percorre as telas apertando
 * teclas sozinha e salva uma captura PNG de cada momento importante.
 *
 * <p>Usa sempre a semente 1, o nível fácil e o mapa 7 x 7, a mesma partida vencida dos roteiros
 * das fases anteriores, um ranking temporário em {@code build/} e o som desligado, então não
 * altera o ranking nem as preferências do jogador. As teclas passam pelo mesmo processador de
 * entrada das telas, como se alguém estivesse jogando.
 *
 * <p>Fica no módulo lwjgl3, mas no pacote {@code gdx}, para poder trocar de tela. Executar com
 * {@code gradlew :lwjgl3:capturarTelas}; as imagens vão para {@code docs/evidencias/}.
 */
public final class CapturaDeTelas extends MissaoMarteJogo {

    /** Partida vencida sem colisões com a semente 1, fácil, mapa 7 x 7 (mesma dos roteiros anteriores). */
    private static final String COMANDOS_DA_VITORIA = "dscddsscaawaaawwwwwcascdddss";
    private static final int QUADROS_ENTRE_TECLAS = 12;

    /** Uma ação do roteiro e quantos quadros esperar depois dela, antes da próxima. */
    private record Passo(int esperarDepois, Runnable acao) {
    }

    private final Path pasta;
    private final List<Passo> roteiro = new ArrayList<>();
    private int quadrosAteOProximo = 45;
    private int indice;

    private CapturaDeTelas(Path pasta, Path arquivoRanking) {
        super(new MissaoFactory(new Random(1)),
                new ServicoRanking(new RepositorioRankingJson(arquivoRanking), Clock.systemDefaultZone()),
                Clock.systemDefaultZone(),
                new ContaDoJogador(new ServidorHttp(System.getProperty("missaomarte.servidor", "http://localhost:8080"))));
        this.pasta = pasta;
        montarRoteiro();
    }

    public static void main(String[] args) throws Exception {
        Path pasta = Path.of(args.length > 0 ? args[0] : "docs/evidencias");
        Files.createDirectories(pasta);
        Path ranking = Files.createTempFile("ranking-capturas", ".json");
        Files.deleteIfExists(ranking);

        Lwjgl3ApplicationConfiguration configuracao = new Lwjgl3ApplicationConfiguration();
        configuracao.setTitle("Missão Marte - capturas de tela");
        configuracao.setWindowedMode(800, 600);
        configuracao.setResizable(false);
        configuracao.useVsync(true);
        configuracao.setForegroundFPS(60);
        new Lwjgl3Application(new CapturaDeTelas(pasta, ranking), configuracao);
    }

    @Override
    protected boolean somInicial() {
        return false;
    }

    private void montarRoteiro() {
        capturar("01-menu");
        tecla(Keys.DOWN, 8);
        capturar("02-menu-selecao");
        tecla(Keys.NUM_2, 30);
        capturar("03-como-jogar");
        tecla(Keys.ESCAPE, 20);
        tecla(Keys.NUM_1, 20);
        for (char letra : "Lara".toCharArray()) {
            passo(3, () -> entrada().keyTyped(letra));
        }
        tecla(Keys.LEFT, 6);
        tecla(Keys.DOWN, 6);
        tecla(Keys.DOWN, 20);
        capturar("04-nova-missao");
        tecla(Keys.ENTER, 40);
        capturar("05-partida-inicio");
        for (int i = 0; i < COMANDOS_DA_VITORIA.length(); i++) {
            tecla(teclaDoComando(COMANDOS_DA_VITORIA.charAt(i)), QUADROS_ENTRE_TECLAS);
            if (i == 2) {
                capturar("06-partida-embarque", 4);
            }
            if (i == 9) {
                tecla(TelaPartida.TECLA_PAUSA, 20);
                capturar("07-pausa");
                tecla(TelaPartida.TECLA_PAUSA, 10);
            }
            if (i == 18) {
                capturar("08-partida-tres-a-bordo", 20);
            }
        }
        capturar("09-vitoria", 45);
        tecla(Keys.ENTER, 40);
        capturar("10-ranking");

        // Derrota por combustível: médio (20 pontos), mapa padrão, indo e voltando até zerar.
        tecla(Keys.ENTER, 20);
        tecla(Keys.NUM_1, 20);
        tecla(Keys.ENTER, 30);
        for (int i = 0; i < 12; i++) {
            tecla(i % 2 == 0 ? Keys.W : Keys.S, 8);
        }
        capturar("11-combustivel-baixo", 10);
        for (int i = 0; i < 12; i++) {
            tecla(i % 2 == 0 ? Keys.W : Keys.S, 8);
        }
        capturar("12-fim-sem-combustivel", 40);
        passo(10, () -> Gdx.app.exit());
    }

    private static int teclaDoComando(char comando) {
        return switch (comando) {
            case 'w' -> Keys.W;
            case 'a' -> Keys.A;
            case 's' -> Keys.S;
            case 'd' -> Keys.D;
            default -> Keys.C;
        };
    }

    private void tecla(int tecla, int esperarDepois) {
        passo(esperarDepois, () -> {
            entrada().keyDown(tecla);
            entrada().keyUp(tecla);
        });
    }

    private void capturar(String nome) {
        capturar(nome, 1);
    }

    /** Espera mais {@code esperarAntes} quadros (deixar animações chegarem) e captura. */
    private void capturar(String nome, int esperarAntes) {
        passo(esperarAntes, () -> { });
        passo(1, () -> salvar(nome));
    }

    private void passo(int quadros, Runnable acao) {
        roteiro.add(new Passo(Math.max(1, quadros), acao));
    }

    private InputProcessor entrada() {
        return Gdx.input.getInputProcessor();
    }

    @Override
    public void render() {
        super.render();
        if (indice >= roteiro.size() || --quadrosAteOProximo > 0) {
            return;
        }
        Passo passo = roteiro.get(indice++);
        passo.acao().run();
        quadrosAteOProximo = passo.esperarDepois();
    }

    /** Lê o que acabou de ser desenhado e grava em PNG, opaco e na orientação certa. */
    private void salvar(String nome) {
        int largura = Gdx.graphics.getBackBufferWidth();
        int altura = Gdx.graphics.getBackBufferHeight();
        byte[] pixels = ScreenUtils.getFrameBufferPixels(0, 0, largura, altura, true);
        for (int i = 3; i < pixels.length; i += 4) {
            pixels[i] = (byte) 255;
        }
        Pixmap imagem = new Pixmap(largura, altura, Pixmap.Format.RGBA8888);
        BufferUtils.copy(pixels, 0, imagem.getPixels(), pixels.length);
        PixmapIO.writePNG(Gdx.files.absolute(pasta.resolve(nome + ".png").toAbsolutePath().toString()), imagem);
        imagem.dispose();
        Gdx.app.log(TelaBase.TAG, "captura salva: " + nome + ".png");
    }
}
