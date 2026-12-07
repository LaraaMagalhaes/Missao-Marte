package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.EstadoPartida;
import br.edu.unifor.missaomarte.application.MissaoFactory;
import br.edu.unifor.missaomarte.application.ResumoPartida;
import br.edu.unifor.missaomarte.application.ranking.ServicoRanking;
import br.edu.unifor.missaomarte.application.servidor.ContaDoJogador;
import br.edu.unifor.missaomarte.application.servidor.EnderecoServidor;
import br.edu.unifor.missaomarte.application.servidor.FalhaServidor;
import br.edu.unifor.missaomarte.application.servidor.RespostaServidor;
import br.edu.unifor.missaomarte.application.servidor.ServidorEscolhido;
import br.edu.unifor.missaomarte.application.servidor.Sessao;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import br.edu.unifor.missaomarte.gdx.rede.ServidorHttp;
import br.edu.unifor.missaomarte.gdx.toque.AreaDeToque;
import br.edu.unifor.missaomarte.gdx.toque.ControleDeToque;
import br.edu.unifor.missaomarte.gdx.toque.LayoutDeToque;
import br.edu.unifor.missaomarte.infrastructure.ranking.RepositorioRankingJson;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.BufferUtils;
import com.badlogic.gdx.utils.ScreenUtils;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Ferramenta de evidências (não faz parte do jogo): abre a janela, percorre as telas apertando
 * teclas sozinha e salva uma captura PNG de cada momento importante.
 *
 * <p>Primeiro o modo convidado, como na Fase 4: semente 1, fácil, mapa 7 x 7 (a mesma partida
 * vencida das fases anteriores), ranking local temporário e som desligado. Depois o modo
 * conectado, contra o <b>servidor de verdade</b> ({@code -Dmissaomarte.servidor}, padrão
 * {@code http://localhost:8080}), que precisa estar no ar com um banco vazio: cria a conta "Lara",
 * vence e perde partidas, abre o ranking global e o histórico, e mostra as falhas com o servidor
 * fora do ar (um endereço onde nada escuta) e com a senha errada.
 *
 * <p>Para o ranking global não ter uma linha só, outros três jogadores de demonstração (Bia, Caio
 * e Davi) são cadastrados pela mesma API no começo. Todas as senhas são geradas na hora, nunca
 * aparecem na tela (só asteriscos) e não são gravadas em lugar nenhum.
 *
 * <p>Fica no módulo lwjgl3, mas no pacote {@code gdx}, para poder trocar de tela. Executar com
 * {@code gradlew :lwjgl3:capturarTelas}; as imagens vão para {@code docs/evidencias/} da fase.
 */
public final class CapturaDeTelas extends MissaoMarteJogo {

    /** Partida vencida sem colisões com a semente 1, fácil, mapa 7 x 7 (mesma dos roteiros anteriores). */
    private static final String COMANDOS_DA_VITORIA = "dscddsscaawaaawwwwwcascdddss";
    private static final int QUADROS_ENTRE_TECLAS = 12;
    /** Quadros de espera depois de uma chamada ao servidor (a 60 por segundo, 1,5 s). */
    private static final int ESPERA_REDE = 90;

    /** Uma ação do roteiro e quantos quadros esperar depois dela, antes da próxima. */
    private record Passo(int esperarDepois, Runnable acao) {
    }

    private final Path pasta;
    private final Random sorteio;
    private final String endereco;
    private final ServidorAlternavel servidor;
    private final String senhaDaLara = senhaAleatoria();
    private final List<Passo> roteiro = new ArrayList<>();
    private int quadrosAteOProximo = 45;
    private int indice;

    private CapturaDeTelas(Path pasta, Path arquivoRanking, Random sorteio, String endereco, ServidorAlternavel servidor) {
        super(new MissaoFactory(sorteio),
                new ServicoRanking(new RepositorioRankingJson(arquivoRanking), Clock.systemDefaultZone()),
                Clock.systemDefaultZone(),
                new ContaDoJogador(servidor),
                new ServidorEscolhido(PreferenciasTemporarias::new, Optional.of(EnderecoServidor.deUrl(endereco))),
                new ServidorHttp(endereco),
                Boolean.getBoolean("missaomarte.toque") ? ModoDeEntrada.toqueNoDesktop() : ModoDeEntrada.desktop());
        this.pasta = pasta;
        this.sorteio = sorteio;
        this.endereco = endereco;
        this.servidor = servidor;
        montarRoteiro();
    }

    public static void main(String[] args) throws Exception {
        Path pasta = Path.of(args.length > 0 ? args[0] : "docs/evidencias");
        Files.createDirectories(pasta);
        Path ranking = Files.createTempFile("ranking-capturas", ".json");
        Files.deleteIfExists(ranking);
        String endereco = System.getProperty("missaomarte.servidor", "http://localhost:8080");

        Lwjgl3ApplicationConfiguration configuracao = new Lwjgl3ApplicationConfiguration();
        configuracao.setTitle("Missão Marte - capturas de tela");
        // Modo toque: 1200 x 540, a proporção de um celular deitado (mundo estendido, controles à direita).
        boolean toque = Boolean.getBoolean("missaomarte.toque");
        configuracao.setWindowedMode(toque ? 1200 : 800, toque ? 540 : 600);
        configuracao.setResizable(false);
        configuracao.useVsync(true);
        configuracao.setForegroundFPS(60);
        ServidorAlternavel servidor = new ServidorAlternavel(new ServidorHttp(endereco));
        new Lwjgl3Application(new CapturaDeTelas(pasta, ranking, new Random(1), endereco, servidor), configuracao);
    }

    @Override
    protected boolean somInicial() {
        return false;
    }

    private void montarRoteiro() {
        if (Boolean.getBoolean("missaomarte.toque")) {
            roteiroToque();
        } else {
            roteiroConvidado();
            roteiroConectado();
        }
        passo(10, () -> Gdx.app.exit());
    }

    /**
     * Fase 6, modo toque (janela 1200 x 540, a proporção de um celular): a tela "Servidor" com
     * aviso de HTTP e testes de conexão, e uma partida vencida <b>só com toques</b> nos botões
     * (menu, dificuldade, mapa, decolar e os controles grandes), pelo mesmo caminho do dedo.
     */
    private void roteiroToque() {
        capturar("t01-menu-toque", 30);
        tocar(630f + 116f / 2f, 558f + 32f / 2f, 30); // botão "Servidor" do canto do menu
        capturar("t02-servidor");
        for (int i = 0; i < 12; i++) {
            tecla(Keys.BACKSPACE, 1);
        }
        digitar("jogo.exemplo.com");
        capturar("t03-servidor-aviso-http", 10);
        // Nome que não responde: o teste só falha depois do tempo limite do adaptador (5 s).
        tecla(Keys.F5, 400);
        capturar("t04-servidor-teste-falhou");
        tecla(Keys.F6, 20);
        tecla(Keys.F5, ESPERA_REDE);
        capturar("t05-servidor-teste-ok");
        tecla(Keys.ESCAPE, 30);

        MenuPrincipal menu = MenuPrincipal.convidado();
        float meioDaOpcao = menu.baseDaFaixa(MenuPrincipal.Opcao.NOVA_MISSAO) + MenuPrincipal.ALTURA_LINHA / 2f;
        tocar(MenuPrincipal.X + MenuPrincipal.LARGURA / 2f, meioDaOpcao, 30);
        tocar(400f, 439f, 20); // campo do nome: fica destacado, com cursor
        capturar("t06-nome-em-edicao");
        digitar("Lara");
        tocar(130f + 173f / 2f, 354f, 10); // "Fácil"
        tocar(152f, 220f, 8); // "-": mapa 9 x 9
        tocar(152f, 220f, 20); // "-": mapa 7 x 7
        capturar("t07-nova-missao-toque");
        passo(1, () -> sorteio.setSeed(1));
        tocar(585f, 121f, 40); // "Decolar!"
        capturar("t08-partida-toque");
        for (int i = 0; i < COMANDOS_DA_VITORIA.length(); i++) {
            tocarControle(controleDoComando(COMANDOS_DA_VITORIA.charAt(i)), QUADROS_ENTRE_TECLAS);
            if (i == 18) {
                capturar("t09-partida-tres-a-bordo-toque", 20);
            }
        }
        capturar("t10-vitoria-toque", 45);
        tocar(365f, 210f, 40); // "Ver ranking"
        capturar("t11-ranking-toque");
    }

    private static ControleDeToque controleDoComando(char comando) {
        return switch (comando) {
            case 'w' -> ControleDeToque.CIMA;
            case 'a' -> ControleDeToque.ESQUERDA;
            case 's' -> ControleDeToque.BAIXO;
            case 'd' -> ControleDeToque.DIREITA;
            default -> ControleDeToque.EMBARCAR;
        };
    }

    /** Toca no centro de um controle grande, calculado pelo mesmo layout que a partida usa. */
    private void tocarControle(ControleDeToque controle, int esperarDepois) {
        passo(esperarDepois, () -> {
            AreaDeToque area = LayoutDeToque.para(recursos().larguraDoMundo())
                    .orElseThrow(() -> new IllegalStateException("janela sem área para os controles de toque"))
                    .area(controle);
            tocarAgora(area.centroX(), area.centroY());
        });
    }

    /** Toque (dedo = botão esquerdo do mouse) num ponto do mundo, convertido para a janela pela câmera atual. */
    private void tocar(float mundoX, float mundoY, int esperarDepois) {
        passo(esperarDepois, () -> tocarAgora(mundoX, mundoY));
    }

    private void tocarAgora(float mundoX, float mundoY) {
        Vector3 tela = recursos().viewport().project(new Vector3(mundoX, mundoY, 0f));
        int x = Math.round(tela.x);
        int y = Gdx.graphics.getHeight() - Math.round(tela.y);
        entrada().touchDown(x, y, 0, Buttons.LEFT);
        entrada().touchUp(x, y, 0, Buttons.LEFT);
    }

    /** Modo convidado, como na Fase 4 (menu agora com 6 opções). */
    private void roteiroConvidado() {
        capturar("01-menu");
        tecla(Keys.DOWN, 8);
        capturar("02-menu-selecao");
        tecla(Keys.NUM_2, 30);
        capturar("03-como-jogar");
        tecla(Keys.ESCAPE, 20);
        tecla(Keys.NUM_1, 20);
        digitar("Lara");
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
        perderPorCombustivel("11-combustivel-baixo");
        capturar("12-fim-sem-combustivel", 40);
        tecla(Keys.ENTER, 30);
    }

    /** Modo conectado, contra o servidor real. */
    private void roteiroConectado() {
        passo(ESPERA_REDE * 2, this::cadastrarJogadoresDeDemonstracao);

        // Entrar com o servidor fora do ar: mensagem e "Tentar de novo", sem travar.
        passo(1, () -> servidor.disponivel(false));
        tecla(Keys.NUM_4, 20);
        digitar("Lara");
        tecla(Keys.TAB, 4);
        digitar(senhaDaLara);
        tecla(Keys.ENTER, ESPERA_REDE);
        capturar("13-entrar-sem-servidor");

        // Servidor de volta: criar a conta (F2) já entra nela.
        passo(1, () -> servidor.disponivel(true));
        tecla(Keys.F2, 20);
        capturar("14-criar-conta");
        tecla(Keys.ENTER, ESPERA_REDE);
        capturar("15-menu-conectado");

        // Vitória conectada: a mesma partida da semente 1, enviada ao servidor.
        tecla(Keys.NUM_1, 20);
        tecla(Keys.LEFT, 6);
        tecla(Keys.DOWN, 6);
        tecla(Keys.DOWN, 20);
        capturar("16-nova-missao-conectado");
        passo(1, () -> sorteio.setSeed(1));
        tecla(Keys.ENTER, 40);
        for (int i = 0; i < COMANDOS_DA_VITORIA.length(); i++) {
            tecla(teclaDoComando(COMANDOS_DA_VITORIA.charAt(i)), QUADROS_ENTRE_TECLAS);
        }
        capturar("17-vitoria-enviada", ESPERA_REDE);
        tecla(Keys.ENTER, ESPERA_REDE);
        capturar("18-ranking-global");

        // Derrota conectada: também vai para o histórico, mas não para o ranking.
        tecla(Keys.ESCAPE, 20);
        tecla(Keys.NUM_1, 20);
        tecla(Keys.ENTER, 30);
        perderPorCombustivel(null);
        capturar("19-derrota-enviada", ESPERA_REDE);
        tecla(Keys.ENTER, 30);
        tecla(Keys.NUM_4, ESPERA_REDE);
        capturar("20-historico");

        // Fim de partida com o servidor fora do ar: falha e "Tentar de novo" (T).
        tecla(Keys.ESCAPE, 20);
        tecla(Keys.NUM_1, 20);
        tecla(Keys.ENTER, 30);
        passo(1, () -> servidor.disponivel(false));
        perderPorCombustivel(null);
        capturar("21-envio-sem-servidor", ESPERA_REDE);
        passo(1, () -> servidor.disponivel(true));
        tecla(Keys.T, ESPERA_REDE);
        capturar("22-envio-reenviado");

        // Sair da conta e tentar entrar com a senha errada.
        tecla(Keys.ENTER, 30);
        tecla(Keys.NUM_5, 30);
        capturar("23-menu-convidado-de-novo");
        tecla(Keys.NUM_4, 20);
        digitar("Lara");
        tecla(Keys.TAB, 4);
        digitar("senha-errada");
        tecla(Keys.ENTER, ESPERA_REDE);
        capturar("24-senha-errada");
    }

    /** Médio, mapa padrão: vai e volta até a pontuação acabar; captura no meio, se pedido. */
    private void perderPorCombustivel(String capturaNoMeio) {
        for (int i = 0; i < 12; i++) {
            tecla(i % 2 == 0 ? Keys.W : Keys.S, 8);
        }
        if (capturaNoMeio != null) {
            capturar(capturaNoMeio, 10);
        }
        for (int i = 0; i < 12; i++) {
            tecla(i % 2 == 0 ? Keys.W : Keys.S, 8);
        }
    }

    /**
     * Três jogadores com vitórias, cadastrados pela API real antes das capturas do ranking global.
     * Cada um tem a sua {@link ContaDoJogador}: cria a conta (que já entra) e envia as vitórias.
     */
    private void cadastrarJogadoresDeDemonstracao() {
        semear("Bia", Dificuldade.MEDIO, 34, 41);
        semear("Caio", Dificuldade.DIFICIL, 52, 58);
        semear("Davi", Dificuldade.FACIL, 12, 25);
    }

    private void semear(String nome, Dificuldade dificuldade, int... pontuacoes) {
        ContaDoJogador conta = new ContaDoJogador(new ServidorHttp(endereco));
        conta.criarConta(nome, senhaAleatoria(), new RespostaServidor<>() {
            @Override
            public void sucesso(Sessao sessao) {
                for (int pontos : pontuacoes) {
                    ResumoPartida vitoria = new ResumoPartida(nome, dificuldade, pontos, 30,
                            dificuldade.quantidadePassageiros(), 90, EstadoPartida.VITORIA);
                    conta.enviarPartida(vitoria, ignorar());
                }
            }

            @Override
            public void falha(FalhaServidor falha) {
                Gdx.app.log(TelaBase.TAG, "jogador de demonstração " + nome + " não criado: " + falha.mensagem());
            }
        });
    }

    private static <T> RespostaServidor<T> ignorar() {
        return new RespostaServidor<>() {
            @Override
            public void sucesso(T valor) {
            }

            @Override
            public void falha(FalhaServidor falha) {
                Gdx.app.log(TelaBase.TAG, "envio de demonstração falhou: " + falha.mensagem());
            }
        };
    }

    private static String senhaAleatoria() {
        byte[] bytes = new byte[9];
        new SecureRandom().nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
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

    private void digitar(String texto) {
        for (char letra : texto.toCharArray()) {
            passo(3, () -> entrada().keyTyped(letra));
        }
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
