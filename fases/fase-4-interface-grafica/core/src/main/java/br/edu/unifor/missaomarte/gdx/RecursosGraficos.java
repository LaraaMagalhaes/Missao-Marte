package br.edu.unifor.missaomarte.gdx;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * Objetos de desenho que todas as telas compartilham.
 *
 * <p>{@link SpriteBatch}, {@link ShapeRenderer} e {@link BitmapFont} reservam memória de vídeo
 * (texturas, buffers e shaders) que o coletor de lixo do Java não libera. Por isso são criados
 * uma vez, aqui, e liberados uma vez em {@link #dispose()}, chamado pelo jogo ao fechar.
 * Nenhuma tela cria nem libera esses objetos.
 *
 * <p>Só pode ser construído com o contexto OpenGL já pronto, ou seja, a partir do {@code create()}.
 */
public final class RecursosGraficos implements Disposable {

    /** Tamanho do mundo em unidades. Todas as telas desenham nestas coordenadas, qualquer que seja a janela. */
    public static final float LARGURA = 800f;
    public static final float ALTURA = 600f;

    private final OrthographicCamera camera = new OrthographicCamera();
    // FitViewport mantém a proporção 4:3: ao redimensionar, sobra faixa preta em vez de esticar o mapa.
    private final Viewport viewport = new FitViewport(LARGURA, ALTURA, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer formas = new ShapeRenderer();
    private final BitmapFont fonte = new BitmapFont();
    private final GlyphLayout medidor = new GlyphLayout();

    public RecursosGraficos() {
        // A fonte padrão tem 15 px. Com filtro linear ela fica menos serrilhada quando ampliada em títulos.
        fonte.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
        fonte.setUseIntegerPositions(false);
    }

    /** Ajusta a área de desenho ao novo tamanho da janela. O {@code true} centraliza a câmera no mundo. */
    public void ajustar(int larguraJanela, int alturaJanela) {
        viewport.update(larguraJanela, alturaJanela, true);
    }

    /**
     * Prepara um quadro: ativa a área do viewport e passa a projeção da câmera ao batch e ao
     * ShapeRenderer. Sem isso os dois desenhariam em pixels da janela, e não no mundo de 800 x 600.
     */
    public void prepararQuadro() {
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        formas.setProjectionMatrix(camera.combined);
    }

    /**
     * Desloca a câmera (tremor da tela num impacto) e reaplica a projeção ao batch e às formas.
     * Chamar com (0, 0) para voltar ao normal.
     */
    public void deslocarCamera(float dx, float dy) {
        camera.position.set(LARGURA / 2f + dx, ALTURA / 2f + dy, 0f);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        formas.setProjectionMatrix(camera.combined);
    }

    /**
     * Converte uma posição da janela (mouse ou toque, em pixels, com y para baixo) para as
     * unidades do mundo (800 x 600, y para cima), descontando a escala e as faixas do FitViewport.
     */
    public Vector2 paraMundo(int telaX, int telaY) {
        return viewport.unproject(new Vector2(telaX, telaY));
    }

    public SpriteBatch batch() {
        return batch;
    }

    public ShapeRenderer formas() {
        return formas;
    }

    public BitmapFont fonte() {
        return fonte;
    }

    public GlyphLayout medidor() {
        return medidor;
    }

    public Viewport viewport() {
        return viewport;
    }

    @Override
    public void dispose() {
        fonte.dispose();
        formas.dispose();
        batch.dispose();
    }
}
