package br.edu.unifor.missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;
import java.util.ArrayList;
import java.util.List;

/**
 * Fundo de estrelas em camadas que deslizam em velocidades diferentes (parallax): a camada mais
 * distante anda devagar e a mais próxima, mais rápido, o que dá sensação de profundidade.
 *
 * <p>Cada camada da equipe tem 5760 px de largura, mais do que o tamanho máximo de textura
 * garantido em celulares (2048). Por isso a imagem é lida como {@link Pixmap} (memória comum,
 * sem limite de OpenGL) e fatiada em pedaços de 1920 px, cada um uma textura. Quando o último
 * pedaço passa, o primeiro volta a aparecer, e a faixa não tem fim.
 */
final class FundoEstrelado implements Disposable {

    private static final int LARGURA_DO_PEDACO = 1920;
    /** Velocidade de cada camada, em pixels do mundo por segundo, da mais distante para a mais próxima. */
    private static final float[] VELOCIDADES = {3f, 9f, 20f};

    private record Camada(List<Texture> pedacos, int larguraTotal, int altura, float velocidade) {
    }

    private final List<Camada> camadas = new ArrayList<>();
    private float tempo;

    FundoEstrelado(List<CatalogoDeAssets.Imagem> imagens) {
        for (int i = 0; i < imagens.size(); i++) {
            camadas.add(carregar(imagens.get(i).caminho(), VELOCIDADES[Math.min(i, VELOCIDADES.length - 1)]));
        }
    }

    private static Camada carregar(String caminho, float velocidade) {
        Pixmap inteira = new Pixmap(Gdx.files.internal(caminho));
        List<Texture> pedacos = new ArrayList<>();
        for (int x = 0; x < inteira.getWidth(); x += LARGURA_DO_PEDACO) {
            int largura = Math.min(LARGURA_DO_PEDACO, inteira.getWidth() - x);
            Pixmap pedaco = new Pixmap(largura, inteira.getHeight(), Pixmap.Format.RGBA8888);
            pedaco.setBlending(Pixmap.Blending.None);
            pedaco.drawPixmap(inteira, x, 0, largura, inteira.getHeight(), 0, 0, largura, inteira.getHeight());
            Texture textura = new Texture(pedaco);
            textura.setFilter(TextureFilter.Linear, TextureFilter.Linear);
            pedacos.add(textura);
            pedaco.dispose();
        }
        Camada camada = new Camada(pedacos, inteira.getWidth(), inteira.getHeight(), velocidade);
        inteira.dispose();
        return camada;
    }

    /** Faz as camadas andarem. O tempo é do fundo, não da tela: trocar de tela não causa salto. */
    void avancar(float delta) {
        tempo += delta;
    }

    /**
     * Desenha o fundo cobrindo a faixa visível do mundo, de {@code x0} até {@code x0 + largura}
     * (no modo toque o mundo pode ser mais largo que 800). Chamar entre {@code batch.begin()} e {@code batch.end()}.
     */
    void desenhar(SpriteBatch batch, float x0, float largura, float altura) {
        for (Camada camada : camadas) {
            float escala = altura / camada.altura();
            float larguraDaFaixa = camada.larguraTotal() * escala;
            float deslocamento = (tempo * camada.velocidade()) % larguraDaFaixa;
            // Desenha a faixa duas vezes, lado a lado, para cobrir a emenda enquanto ela passa.
            for (float inicio = x0 - deslocamento; inicio < x0 + largura; inicio += larguraDaFaixa) {
                float x = inicio;
                for (Texture pedaco : camada.pedacos()) {
                    float larguraDoPedaco = pedaco.getWidth() * escala;
                    if (x + larguraDoPedaco > x0 && x < x0 + largura) {
                        batch.draw(pedaco, x, 0f, larguraDoPedaco, altura);
                    }
                    x += larguraDoPedaco;
                }
            }
        }
    }

    @Override
    public void dispose() {
        for (Camada camada : camadas) {
            camada.pedacos().forEach(Texture::dispose);
        }
        camadas.clear();
    }
}
