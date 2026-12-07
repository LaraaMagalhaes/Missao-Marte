package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.gdx.SonsDaPartida.Som;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Input.OnscreenKeyboardType;
import com.badlogic.gdx.Input.TextInputListener;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Cursor.SystemCursor;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Base de todas as telas (Template Method).
 *
 * <p>{@link #render(float)} fixa a sequência de cada quadro: limpar, preparar a câmera, desenhar o
 * fundo estrelado, deixar a subclasse desenhar ({@link #desenhar(float)}) e, por cima de tudo,
 * os botões. {@link #show()} instala ao mesmo tempo a entrada comum (botões, som) e a entrada
 * própria da tela ({@link #criarEntrada()}), com um {@link InputMultiplexer}; {@link #hide()} remove.
 *
 * <p>Toda tela ganha, sem repetir código: botões clicáveis com destaque sob o mouse e cursor de
 * mão ({@link #botoes}), som de clique, botão de som no canto (ou tecla {@code M}), painéis
 * arredondados translúcidos e texto com sombra. Todo o ciclo de vida da {@link Screen} é
 * registrado no log.
 */
abstract class TelaBase implements Screen {

    static final String TAG = "MissaoMarte";

    protected static final Color FUNDO = new Color(0.02f, 0.01f, 0.05f, 1f);
    protected static final Color DESTAQUE = new Color(1f, 0.80f, 0.30f, 1f);
    protected static final Color TEXTO = Color.WHITE;
    protected static final Color TEXTO_SECUNDARIO = new Color(0.76f, 0.76f, 0.86f, 1f);
    protected static final Color ALERTA = new Color(1f, 0.45f, 0.42f, 1f);
    protected static final Color SUCESSO = new Color(0.45f, 0.92f, 0.60f, 1f);
    protected static final Color CIANO = new Color(0.40f, 0.85f, 1f, 1f);

    protected static final Color PAINEL = new Color(0.05f, 0.04f, 0.13f, 0.80f);
    protected static final Color BORDA_PAINEL = new Color(0.45f, 0.70f, 1f, 0.45f);
    private static final Color SOMBRA = new Color(0f, 0f, 0f, 0.65f);

    private static final Color BOTAO_PRINCIPAL = new Color(0.93f, 0.52f, 0.16f, 0.95f);
    private static final Color BOTAO_SECUNDARIO = new Color(0.16f, 0.17f, 0.38f, 0.92f);
    private static final Color BOTAO_PERIGO = new Color(0.72f, 0.18f, 0.24f, 0.95f);
    private static final Color BOTAO_ICONE = new Color(0.12f, 0.13f, 0.30f, 0.88f);
    private static final float CLAREAR_NO_FOCO = 0.12f;

    protected final MissaoMarteJogo jogo;
    protected final RecursosGraficos recursos;
    protected final AssetsDoJogo assets;
    /** Botões desta tela. Botão desabilitado fica oculto e não recebe clique. */
    protected final PainelDeBotoes botoes = new PainelDeBotoes();
    /** Segundos desde que a tela foi criada; base das animações. */
    protected float tempo;

    private final Botao botaoSom;
    /** Entrada própria da tela, guardada para receber as teclas equivalentes (Voltar, controle). */
    private InputProcessor entradaPropria = new InputAdapter();
    private boolean cursorDeMao;

    protected TelaBase(MissaoMarteJogo jogo) {
        this.jogo = jogo;
        this.recursos = jogo.recursos();
        this.assets = jogo.assets();
        this.botaoSom = botoes.adicionar(new Botao("", 754f, 558f, 36f, 32f, Botao.Estilo.ICONE, jogo::alternarSom));
    }

    /** Processador de teclas e mouse próprio da tela. Recebe só o que os botões não usaram. */
    protected abstract InputProcessor criarEntrada();

    /** Desenha um quadro, depois do fundo e antes dos botões. Batch e formas estão fechados. */
    protected abstract void desenhar(float delta);

    /** Ícone sobre um botão do estilo {@code ICONE}. As telas sobrescrevem para os seus ícones. */
    protected void desenharIcone(Botao botao, ShapeRenderer formas) {
    }

    /**
     * A tecla {@code M} liga e desliga o som? Telas com campo de texto (entrar na conta) devolvem
     * false, porque ali o M é uma letra do nome ou da senha.
     */
    protected boolean atalhoDeSom() {
        return true;
    }

    /**
     * Celular (Fase 6): abre a caixa de digitação do sistema para um campo de texto. No desktop
     * não faz nada, porque o teclado físico já digita no campo.
     *
     * <p>A caixa responde em outra thread (a do Android); o texto volta à thread do jogo com
     * {@code postRunnable} antes de mexer no formulário. Para senha, a caixa usa o teclado de
     * senha (mascarado) e começa vazia: o valor atual nunca é mostrado.
     */
    protected void pedirTexto(String titulo, String atual, boolean senha, Consumer<String> aoConfirmar) {
        if (!jogo.modo().tecladoNativo()) {
            return;
        }
        Gdx.input.getTextInput(new TextInputListener() {
            @Override
            public void input(String texto) {
                Gdx.app.postRunnable(() -> aoConfirmar.accept(texto));
            }

            @Override
            public void canceled() {
                // nada muda
            }
        }, titulo, senha ? "" : atual, "", senha ? OnscreenKeyboardType.Password : OnscreenKeyboardType.Default);
    }

    // ------------------------------------------------------------------ ciclo de vida

    @Override
    public void show() {
        registrar("show");
        recursos.alinhar(alinhamento());
        entradaPropria = criarEntrada();
        Gdx.input.setInputProcessor(new InputMultiplexer(entradaComum(), entradaPropria));
    }

    /**
     * Onde fica o conteúdo de 800 de largura num mundo mais largo (modo toque). Centralizado por
     * padrão; a partida põe o conteúdo à esquerda para os controles grandes ocuparem a direita.
     */
    protected RecursosGraficos.Alinhamento alinhamento() {
        return RecursosGraficos.Alinhamento.CENTRO;
    }

    @Override
    public final void render(float delta) {
        tempo += delta;
        assets.fundo().avancar(delta);
        ScreenUtils.clear(FUNDO);
        recursos.prepararQuadro();
        recursos.batch().begin();
        assets.fundo().desenhar(recursos.batch(), recursos.xVisivel(), recursos.larguraDoMundo(), RecursosGraficos.ALTURA);
        recursos.batch().end();
        desenhar(delta);
        desenharBotoes();
    }

    @Override
    public void resize(int largura, int altura) {
        registrar("resize", largura + ", " + altura);
        recursos.ajustar(largura, altura);
    }

    @Override
    public void pause() {
        registrar("pause");
    }

    @Override
    public void resume() {
        registrar("resume");
    }

    @Override
    public void hide() {
        registrar("hide");
        mudarCursor(false);
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        // As telas não possuem recursos de vídeo nem de som (são do jogo); só registramos.
        registrar("dispose");
    }

    private void registrar(String metodo) {
        registrar(metodo, "");
    }

    private void registrar(String metodo, String argumentos) {
        Gdx.app.log(TAG, getClass().getSimpleName() + "." + metodo + "(" + argumentos + ")");
    }

    // ------------------------------------------------------------------ entrada comum

    private InputProcessor entradaComum() {
        return new InputAdapter() {
            @Override
            public boolean mouseMoved(int telaX, int telaY) {
                Vector2 mundo = recursos.paraMundo(telaX, telaY);
                boolean sobreBotao = botoes.apontar(mundo.x, mundo.y);
                mudarCursor(sobreBotao);
                return sobreBotao;
            }

            @Override
            public boolean touchDown(int telaX, int telaY, int ponteiro, int botao) {
                if (botao != Buttons.LEFT) {
                    return false;
                }
                Vector2 mundo = recursos.paraMundo(telaX, telaY);
                Optional<Botao> clicado = botoes.sob(mundo.x, mundo.y);
                if (clicado.isEmpty()) {
                    return false;
                }
                assets.tocar(Som.CLIQUE);
                botoes.clicar(mundo.x, mundo.y);
                return true;
            }

            @Override
            public boolean keyDown(int tecla) {
                // Voltar do Android e botões do controle chegam à tela como as teclas que ela já trata.
                int equivalente = TeclasEquivalentes.traduzir(tecla);
                if (equivalente != tecla) {
                    entradaPropria.keyDown(equivalente);
                    return true;
                }
                if (tecla == Keys.M && atalhoDeSom()) {
                    jogo.alternarSom();
                    return true;
                }
                return false;
            }
        };
    }

    /** Cursor de mão sobre algo clicável. As telas com áreas clicáveis próprias também usam. */
    protected void mudarCursor(boolean deMao) {
        if (deMao != cursorDeMao) {
            cursorDeMao = deMao;
            Gdx.graphics.setSystemCursor(deMao ? SystemCursor.Hand : SystemCursor.Arrow);
        }
    }

    /** Posição do mouse agora, em unidades do mundo. */
    protected Vector2 mouseNoMundo() {
        return recursos.paraMundo(Gdx.input.getX(), Gdx.input.getY());
    }

    // ------------------------------------------------------------------ botões

    private void desenharBotoes() {
        Optional<Botao> foco = botoes.emFoco();
        formas(ShapeType.Filled, formas -> {
            for (Botao botao : botoes.botoes()) {
                if (!botao.habilitado()) {
                    continue;
                }
                Color cor = new Color(corDoEstilo(botao.estilo()));
                if (foco.isPresent() && foco.get() == botao) {
                    cor.add(CLAREAR_NO_FOCO, CLAREAR_NO_FOCO, CLAREAR_NO_FOCO, 0f);
                }
                formas.setColor(0f, 0f, 0f, 0.35f);
                Pincel.arredondado(formas, botao.x() + 2f, botao.y() - 3f, botao.largura(), botao.altura(), 9f);
                formas.setColor(cor);
                Pincel.arredondado(formas, botao.x(), botao.y(), botao.largura(), botao.altura(), 9f);
            }
            formas.setColor(TEXTO);
            for (Botao botao : botoes.botoes()) {
                if (botao.habilitado() && botao.estilo() == Botao.Estilo.ICONE) {
                    if (botao == botaoSom) {
                        Pincel.altoFalante(formas, botao.centroX() - 3f, botao.centroY(), 18f, !assets.somLigado());
                    } else {
                        desenharIcone(botao, formas);
                    }
                }
            }
        });
        formas(ShapeType.Line, formas -> {
            for (Botao botao : botoes.botoes()) {
                if (botao.habilitado()) {
                    boolean emFoco = foco.isPresent() && foco.get() == botao;
                    formas.setColor(emFoco ? DESTAQUE : BORDA_PAINEL);
                    Pincel.contornoArredondado(formas, botao.x(), botao.y(), botao.largura(), botao.altura(), 9f);
                }
            }
        });
        textos(() -> {
            for (Botao botao : botoes.botoes()) {
                // Em botões de ícone o rótulo só identifica o desenho (ex.: "CIMA"); não é escrito.
                if (botao.habilitado() && botao.estilo() != Botao.Estilo.ICONE && !botao.rotulo().isEmpty()) {
                    float escala = botao.altura() >= 40f ? 1.15f : 1f;
                    float topo = botao.centroY() + alturaLinha(escala) * 0.38f;
                    textoCentralizado(botao.rotulo(), botao.centroX(), topo, escala, TEXTO);
                }
            }
        });
    }

    /** Cor de fundo de cada estilo de botão (também usada nos controles grandes do modo toque). */
    protected static Color corDoEstilo(Botao.Estilo estilo) {
        return switch (estilo) {
            case PRINCIPAL -> BOTAO_PRINCIPAL;
            case SECUNDARIO -> BOTAO_SECUNDARIO;
            case PERIGO -> BOTAO_PERIGO;
            case ICONE -> BOTAO_ICONE;
        };
    }

    // ------------------------------------------------------------------ auxiliares de desenho

    /**
     * Abre o ShapeRenderer no modo pedido, com transparência ligada, desenha e fecha. O
     * SpriteBatch desliga a transparência ao terminar; por isso ela é religada aqui toda vez.
     */
    protected void formas(ShapeType tipo, Consumer<ShapeRenderer> desenho) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        ShapeRenderer formas = recursos.formas();
        formas.begin(tipo);
        desenho.accept(formas);
        formas.end();
    }

    /** Painel translúcido de cantos arredondados, com borda clara. */
    protected void painel(float x, float y, float largura, float altura) {
        painel(x, y, largura, altura, PAINEL, BORDA_PAINEL);
    }

    protected void painel(float x, float y, float largura, float altura, Color fundo, Color borda) {
        formas(ShapeType.Filled, formas -> {
            formas.setColor(fundo);
            Pincel.arredondado(formas, x, y, largura, altura, 12f);
        });
        formas(ShapeType.Line, formas -> {
            formas.setColor(borda);
            Pincel.contornoArredondado(formas, x, y, largura, altura, 12f);
        });
    }

    /** Abre o batch, desenha os textos e fecha, devolvendo a fonte ao tamanho e à cor normais. */
    protected void textos(Runnable desenho) {
        recursos.batch().begin();
        try {
            desenho.run();
        } finally {
            recursos.batch().end();
            recursos.fonte().getData().setScale(1f);
            recursos.fonte().setColor(TEXTO);
        }
    }

    /** Texto com o canto superior esquerdo em (x, topo). Usar dentro de {@link #textos}. */
    protected void texto(String texto, float x, float topo, float escala, Color cor) {
        preparar(escala, cor).draw(recursos.batch(), texto, x, topo);
    }

    /** Texto com uma sombra deslocada, para títulos e números em destaque sobre o fundo. */
    protected void textoComSombra(String texto, float x, float topo, float escala, Color cor) {
        float d = Math.max(1.5f, escala * 1.2f);
        preparar(escala, SOMBRA).draw(recursos.batch(), texto, x + d, topo - d);
        preparar(escala, cor).draw(recursos.batch(), texto, x, topo);
    }

    /** Texto centralizado horizontalmente em centroX, com o topo em {@code topo}. */
    protected void textoCentralizado(String texto, float centroX, float topo, float escala, Color cor) {
        BitmapFont fonte = preparar(escala, cor);
        GlyphLayout medida = recursos.medidor();
        medida.setText(fonte, texto);
        fonte.draw(recursos.batch(), medida, centroX - medida.width / 2f, topo);
    }

    /** Como {@link #textoCentralizado}, com sombra. */
    protected void tituloCentralizado(String texto, float centroX, float topo, float escala, Color cor) {
        float d = Math.max(1.5f, escala * 1.2f);
        textoCentralizado(texto, centroX + d, topo - d, escala, SOMBRA);
        textoCentralizado(texto, centroX, topo, escala, cor);
    }

    /** Texto quebrado em linhas para caber na largura. Devolve a altura ocupada. */
    protected float textoQuebrado(String texto, float x, float topo, float largura, float escala, Color cor) {
        BitmapFont fonte = preparar(escala, cor);
        GlyphLayout medida = recursos.medidor();
        medida.setText(fonte, texto, cor, largura, Align.left, true);
        fonte.draw(recursos.batch(), medida, x, topo);
        return medida.height;
    }

    /** Altura de uma linha de texto na escala pedida (para empilhar linhas). */
    protected float alturaLinha(float escala) {
        return recursos.fonte().getLineHeight() / recursos.fonte().getData().scaleY * escala;
    }

    /** Largura que o texto ocupa na escala pedida. */
    protected float larguraTexto(String texto, float escala) {
        BitmapFont fonte = recursos.fonte();
        float anterior = fonte.getData().scaleX;
        fonte.getData().setScale(escala);
        GlyphLayout medida = recursos.medidor();
        medida.setText(fonte, texto);
        fonte.getData().setScale(anterior);
        return medida.width;
    }

    private BitmapFont preparar(float escala, Color cor) {
        BitmapFont fonte = recursos.fonte();
        fonte.getData().setScale(escala);
        fonte.setColor(cor);
        return fonte;
    }
}
