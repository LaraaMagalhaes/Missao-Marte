package br.edu.unifor.missaomarte.gdx;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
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
 * <p>Dois jeitos de encaixar o mundo de 800 x 600 na tela (Fase 6):
 * <ul>
 *   <li><b>desktop</b>: {@link FitViewport}, como sempre. Mantém 4:3 e põe faixas pretas no que sobra;</li>
 *   <li><b>modo toque</b>: {@link ExtendViewport}. Mantém a proporção, mas em vez de faixas pretas
 *       <b>estende o mundo</b> na largura que sobra (num celular 20:9, cerca de 1333 x 600). A
 *       partida usa essa sobra, à direita, para os controles grandes; as outras telas ficam
 *       centralizadas, com o fundo estrelado nas laterais.</li>
 * </ul>
 *
 * <p>Só pode ser construído com o contexto OpenGL já pronto, ou seja, a partir do {@code create()}.
 */
public final class RecursosGraficos implements Disposable {

    /** Tamanho do conteúdo em unidades. Todas as telas desenham nestas coordenadas, qualquer que seja a janela. */
    public static final float LARGURA = 800f;
    public static final float ALTURA = 600f;

    /** Onde fica o conteúdo de 800 de largura quando o mundo é mais largo (modo toque). */
    public enum Alinhamento {
        /** Conteúdo no meio e sobra dividida entre os lados (menus e listas). */
        CENTRO,
        /** Conteúdo encostado à esquerda e toda a sobra à direita (partida, para os controles). */
        ESQUERDA
    }

    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport;
    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer formas = new ShapeRenderer();
    private final BitmapFont fonte = new BitmapFont();
    private final GlyphLayout medidor = new GlyphLayout();
    private Alinhamento alinhamento = Alinhamento.CENTRO;

    /** @param estenderMundo true no modo toque ({@link ExtendViewport}); false no desktop ({@link FitViewport}) */
    public RecursosGraficos(boolean estenderMundo) {
        viewport = estenderMundo ? new ExtendViewport(LARGURA, ALTURA, camera) : new FitViewport(LARGURA, ALTURA, camera);
        // A fonte padrão tem 15 px. Com filtro linear ela fica menos serrilhada quando ampliada em títulos.
        fonte.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
        fonte.setUseIntegerPositions(false);
    }

    /** Ajusta a área de desenho ao novo tamanho da janela e reposiciona a câmera conforme o alinhamento. */
    public void ajustar(int larguraJanela, int alturaJanela) {
        viewport.update(larguraJanela, alturaJanela, false);
        deslocarCamera(0f, 0f);
    }

    /** Cada tela diz como quer o conteúdo; só faz diferença quando o mundo é mais largo que 800. */
    public void alinhar(Alinhamento novo) {
        alinhamento = novo;
        deslocarCamera(0f, 0f);
    }

    /**
     * Prepara um quadro: ativa a área do viewport e passa a projeção da câmera ao batch e ao
     * ShapeRenderer. Sem isso os dois desenhariam em pixels da janela, e não no mundo.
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
        float centroX = alinhamento == Alinhamento.ESQUERDA ? larguraDoMundo() / 2f : LARGURA / 2f;
        camera.position.set(centroX + dx, ALTURA / 2f + dy, 0f);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        formas.setProjectionMatrix(camera.combined);
    }

    /** Largura visível do mundo: 800 no desktop; 800 ou mais no modo toque. */
    public float larguraDoMundo() {
        return Math.max(LARGURA, viewport.getWorldWidth());
    }

    /** Coordenada x da borda esquerda visível (negativa quando o conteúdo está centralizado num mundo largo). */
    public float xVisivel() {
        return alinhamento == Alinhamento.ESQUERDA ? 0f : (LARGURA - larguraDoMundo()) / 2f;
    }

    /**
     * Converte uma posição da janela (mouse ou toque, em pixels, com y para baixo) para as
     * unidades do mundo (y para cima), descontando escala, faixas e a posição da câmera.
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
