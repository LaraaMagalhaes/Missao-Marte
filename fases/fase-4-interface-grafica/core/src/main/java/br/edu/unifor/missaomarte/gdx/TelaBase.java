package br.edu.unifor.missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.function.Consumer;

/**
 * Base de todas as telas (Template Method).
 *
 * <p>{@link #render(float)} fixa a sequência de cada quadro (limpar, preparar a câmera, desenhar)
 * e deixa para a subclasse só o passo variável, {@link #desenhar(float)}. Da mesma forma,
 * {@link #show()} instala a entrada que a subclasse devolve em {@link #criarEntrada()} e
 * {@link #hide()} a remove, para que uma tela escondida nunca receba teclas.
 *
 * <p>Todos os métodos do ciclo de vida de {@link Screen} são registrados no log, uma vez aqui,
 * em vez de repetidos em cada tela.
 *
 * <p>Regras de desenho que os auxiliares abaixo garantem:
 * o batch e o ShapeRenderer nunca ficam abertos ao mesmo tempo, e todo texto é posicionado
 * pelo topo (é assim que o {@link BitmapFont#draw} interpreta o y).
 */
abstract class TelaBase implements Screen {

    static final String TAG = "MissaoMarte";

    protected static final Color FUNDO = new Color(0.04f, 0.03f, 0.09f, 1f);
    protected static final Color DESTAQUE = new Color(1f, 0.80f, 0.30f, 1f);
    protected static final Color TEXTO = Color.WHITE;
    protected static final Color TEXTO_SECUNDARIO = new Color(0.72f, 0.72f, 0.80f, 1f);
    protected static final Color ALERTA = new Color(1f, 0.45f, 0.40f, 1f);
    protected static final Color SUCESSO = new Color(0.45f, 0.90f, 0.55f, 1f);

    protected final RecursosGraficos recursos;

    protected TelaBase(RecursosGraficos recursos) {
        this.recursos = recursos;
    }

    /** Processador de teclas desta tela. Chamado a cada {@link #show()}. */
    protected abstract InputProcessor criarEntrada();

    /** Desenha um quadro. A câmera já está aplicada; batch e formas estão fechados. */
    protected abstract void desenhar(float delta);

    // ------------------------------------------------------------------ ciclo de vida

    @Override
    public void show() {
        registrar("show");
        Gdx.input.setInputProcessor(criarEntrada());
    }

    @Override
    public final void render(float delta) {
        ScreenUtils.clear(FUNDO);
        recursos.prepararQuadro();
        desenhar(delta);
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
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        // As telas não possuem recursos próprios de vídeo (são do RecursosGraficos); só registramos.
        registrar("dispose");
    }

    private void registrar(String metodo) {
        registrar(metodo, "");
    }

    private void registrar(String metodo, String argumentos) {
        Gdx.app.log(TAG, getClass().getSimpleName() + "." + metodo + "(" + argumentos + ")");
    }

    // ------------------------------------------------------------------ auxiliares de desenho

    /** Abre o ShapeRenderer no modo pedido, desenha e fecha. */
    protected void formas(ShapeType tipo, Consumer<ShapeRenderer> desenho) {
        ShapeRenderer formas = recursos.formas();
        formas.begin(tipo);
        desenho.accept(formas);
        formas.end();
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

    /** Texto centralizado horizontalmente em centroX, com o topo em {@code topo}. */
    protected void textoCentralizado(String texto, float centroX, float topo, float escala, Color cor) {
        BitmapFont fonte = preparar(escala, cor);
        GlyphLayout medida = recursos.medidor();
        medida.setText(fonte, texto);
        fonte.draw(recursos.batch(), medida, centroX - medida.width / 2f, topo);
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

    private BitmapFont preparar(float escala, Color cor) {
        BitmapFont fonte = recursos.fonte();
        fonte.getData().setScale(escala);
        fonte.setColor(cor);
        return fonte;
    }
}
