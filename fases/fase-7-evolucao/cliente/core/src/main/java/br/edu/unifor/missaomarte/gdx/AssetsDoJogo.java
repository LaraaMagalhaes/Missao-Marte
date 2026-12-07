package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.domain.TipoElemento;
import br.edu.unifor.missaomarte.gdx.CatalogoDeAssets.Imagem;
import br.edu.unifor.missaomarte.gdx.FolhaDeSprites.Recorte;
import br.edu.unifor.missaomarte.gdx.SonsDaPartida.Som;
import br.edu.unifor.missaomarte.gdx.VisualDaNave.EstagioDano;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Imagens, animações e sons do jogo, carregados uma única vez no {@code create()} e liberados
 * uma única vez no {@link #dispose()}. Nenhuma tela cria nem libera textura ou som.
 *
 * <p>Os caminhos e os quadros vêm do {@link CatalogoDeAssets}. Duas adaptações aos arquivos da
 * equipe são feitas aqui, na carga:
 * <ul>
 *   <li>As folhas do engenheiro e do astronauta têm quadros de cerca de 840 px, mas são desenhadas
 *       em células de 25 a 100 px. Reduzi-las a cada quadro deixaria o desenho serrilhado; por isso
 *       elas são reduzidas pela metade, em etapas, até o quadro ter no máximo
 *       {@value #ALTURA_MAXIMA_DO_QUADRO} px. É o que um mipmap faria, mas funciona igual em
 *       qualquer placa de vídeo e gasta bem menos memória.</li>
 *   <li>O fundo é fatiado pelo {@link FundoEstrelado}.</li>
 * </ul>
 */
public final class AssetsDoJogo implements Disposable {

    static final int ALTURA_MAXIMA_DO_QUADRO = 220;
    private static final float SEGUNDOS_POR_QUADRO = 0.16f;
    private static final float VOLUME_EFEITOS = 0.7f;
    private static final float VOLUME_MUSICA = 0.35f;

    private final List<Texture> texturas = new ArrayList<>();
    private final Map<EstagioDano, TextureRegion> naves = new EnumMap<>(EstagioDano.class);
    private final Map<TipoElemento, Animation<TextureRegion>> passageiros = new EnumMap<>(TipoElemento.class);
    private final TextureRegion inimigo;
    private final TextureRegion asteroide;
    private final TextureRegion[] barraDeVida;
    private final FundoEstrelado fundo;
    private final Map<Som, Sound> sons = new EnumMap<>(Som.class);
    private final Music musica;
    private boolean somLigado;

    public AssetsDoJogo(boolean somLigado) {
        for (Map.Entry<EstagioDano, Imagem> nave : CatalogoDeAssets.NAVE.entrySet()) {
            naves.put(nave.getKey(), quadros(nave.getValue())[0]);
        }
        passageiros.put(TipoElemento.PROFESSOR, animacao(CatalogoDeAssets.PROFESSOR));
        passageiros.put(TipoElemento.ENGENHEIRO, animacao(CatalogoDeAssets.ENGENHEIRO));
        passageiros.put(TipoElemento.ASTRONAUTA, animacao(CatalogoDeAssets.ASTRONAUTA));
        inimigo = quadros(CatalogoDeAssets.INIMIGO)[0];
        asteroide = quadros(CatalogoDeAssets.ASTEROIDE)[0];
        barraDeVida = quadros(CatalogoDeAssets.BARRA_DE_VIDA);
        fundo = new FundoEstrelado(CatalogoDeAssets.FUNDO);

        sons.put(Som.CLIQUE, Gdx.audio.newSound(Gdx.files.internal(CatalogoDeAssets.SOM_CLIQUE)));
        sons.put(Som.COLISAO, Gdx.audio.newSound(Gdx.files.internal(CatalogoDeAssets.SOM_COLISAO)));
        sons.put(Som.VITORIA, Gdx.audio.newSound(Gdx.files.internal(CatalogoDeAssets.SOM_VITORIA)));
        sons.put(Som.DERROTA, Gdx.audio.newSound(Gdx.files.internal(CatalogoDeAssets.SOM_DERROTA)));
        musica = Gdx.audio.newMusic(Gdx.files.internal(CatalogoDeAssets.MUSICA));
        musica.setLooping(true);
        musica.setVolume(VOLUME_MUSICA);
        this.somLigado = somLigado;
        if (somLigado) {
            musica.play();
        }
    }

    // ------------------------------------------------------------------ carga

    /** Carrega a imagem (reduzindo se for grande demais) e devolve um recorte por quadro da folha. */
    private TextureRegion[] quadros(Imagem imagem) {
        FolhaDeSprites folha = imagem.folha();
        Pixmap original = new Pixmap(Gdx.files.internal(imagem.caminho()));
        int alturaDoQuadro = folha.quadro(0).altura();
        Pixmap reduzida = original;
        // Altura do quadro na imagem atual; cada passada corta pela metade (843 -> 421 -> 210).
        while (alturaDoQuadro * reduzida.getHeight() / folha.altura() > ALTURA_MAXIMA_DO_QUADRO) {
            Pixmap metade = metade(reduzida);
            if (reduzida != original) {
                reduzida.dispose();
            }
            reduzida = metade;
        }
        boolean foiReduzida = reduzida != original;
        Texture textura = new Texture(reduzida);
        // Pixel art pequena: nítida ao ampliar (Nearest), suave ao reduzir (Linear).
        textura.setFilter(TextureFilter.Linear, foiReduzida ? TextureFilter.Linear : TextureFilter.Nearest);
        texturas.add(textura);

        float escala = (float) reduzida.getWidth() / folha.largura();
        TextureRegion[] regioes = new TextureRegion[folha.quantidade()];
        for (int i = 0; i < regioes.length; i++) {
            Recorte r = folha.quadro(i);
            regioes[i] = new TextureRegion(textura, Math.round(r.x() * escala), Math.round(r.y() * escala),
                    Math.max(1, Math.round(r.largura() * escala)), Math.max(1, Math.round(r.altura() * escala)));
        }
        if (foiReduzida) {
            reduzida.dispose();
        }
        original.dispose();
        return regioes;
    }

    /** Reduz à metade com filtro bilinear: cada pixel novo é a média de quatro. */
    private static Pixmap metade(Pixmap origem) {
        Pixmap destino = new Pixmap(Math.max(1, origem.getWidth() / 2), Math.max(1, origem.getHeight() / 2),
                Pixmap.Format.RGBA8888);
        destino.setBlending(Pixmap.Blending.None);
        destino.setFilter(Pixmap.Filter.BiLinear);
        destino.drawPixmap(origem, 0, 0, origem.getWidth(), origem.getHeight(),
                0, 0, destino.getWidth(), destino.getHeight());
        return destino;
    }

    private Animation<TextureRegion> animacao(Imagem imagem) {
        return new Animation<>(SEGUNDOS_POR_QUADRO, new Array<>(quadros(imagem)), Animation.PlayMode.LOOP);
    }

    // ------------------------------------------------------------------ consulta

    public TextureRegion nave(EstagioDano estagio) {
        return naves.get(estagio);
    }

    /** Quadro atual da animação "parado" do passageiro; {@code tempo} em segundos. */
    public TextureRegion passageiro(TipoElemento tipo, float tempo) {
        Animation<TextureRegion> animacao = passageiros.get(tipo);
        if (animacao == null) {
            throw new IllegalArgumentException("Tipo sem sprite de passageiro: " + tipo);
        }
        return animacao.getKeyFrame(tempo);
    }

    public TextureRegion inimigo() {
        return inimigo;
    }

    public TextureRegion asteroide() {
        return asteroide;
    }

    /** Quadro da barra de vida para 3, 2 ou 1 vida; com 0 vidas, mostra o de 1. */
    public TextureRegion barraDeVida(int vidas) {
        int indice = Math.max(0, Math.min(barraDeVida.length - 1, barraDeVida.length - vidas));
        return barraDeVida[indice];
    }

    FundoEstrelado fundo() {
        return fundo;
    }

    // ------------------------------------------------------------------ som

    public void tocar(Som som) {
        if (somLigado) {
            sons.get(som).play(VOLUME_EFEITOS);
        }
    }

    public boolean somLigado() {
        return somLigado;
    }

    /** Liga ou desliga música e efeitos de uma vez. */
    public void somLigado(boolean ligado) {
        somLigado = ligado;
        if (ligado) {
            musica.play();
        } else {
            musica.pause();
        }
    }

    @Override
    public void dispose() {
        musica.stop();
        musica.dispose();
        sons.values().forEach(Sound::dispose);
        fundo.dispose();
        texturas.forEach(Texture::dispose);
        texturas.clear();
    }
}
