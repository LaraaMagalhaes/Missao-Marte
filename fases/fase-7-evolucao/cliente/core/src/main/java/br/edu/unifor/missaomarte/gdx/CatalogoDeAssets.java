package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.gdx.FolhaDeSprites.Recorte;
import br.edu.unifor.missaomarte.gdx.VisualDaNave.EstagioDano;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Único lugar com o caminho e o formato de cada arquivo da pasta {@code assets/}.
 *
 * <p>Os nomes são os que a equipe deu aos arquivos. Se um arquivo for trocado ou renomeado,
 * muda só aqui; o {@code CatalogoDeAssetsTest} lê os PNGs do disco e falha se algum caminho não
 * existir ou se o tamanho da imagem não bater com a folha declarada.
 *
 * <p>Java puro: não carrega nada, só descreve. Quem carrega é o {@link AssetsDoJogo}.
 */
public final class CatalogoDeAssets {

    /** Um arquivo de imagem e como ele está dividido em quadros. */
    public record Imagem(String caminho, FolhaDeSprites folha) {
    }

    public static final Map<EstagioDano, Imagem> NAVE = naves();

    public static final Imagem PROFESSOR =
            new Imagem("sprites/PERSONAGENS/professorSpriteSheet.png", FolhaDeSprites.grade(192, 128, 3, 2));
    public static final Imagem ENGENHEIRO =
            new Imagem("sprites/PERSONAGENS/engenheiroSpriteSheet.png", FolhaDeSprites.grade(2528, 1686, 3, 2));
    public static final Imagem ASTRONAUTA =
            new Imagem("sprites/PERSONAGENS/astronautaSpriteSheet.png", FolhaDeSprites.grade(1666, 1686, 2, 2));
    public static final Imagem INIMIGO =
            new Imagem("sprites/PERSONAGENS/inimigo.png", FolhaDeSprites.unica(89, 96));
    public static final Imagem ASTEROIDE =
            new Imagem("sprites/asteroid.png", FolhaDeSprites.unica(96, 96));

    /** Camadas do fundo, da mais distante (opaca) para a mais próxima. */
    public static final List<Imagem> FUNDO = List.of(
            new Imagem("sprites/Background/Starry background  - Layer 01 - Void.png", FolhaDeSprites.unica(5760, 360)),
            new Imagem("sprites/Background/Starry background  - Layer 02 - Stars.png", FolhaDeSprites.unica(5760, 360)),
            new Imagem("sprites/Background/Starry background  - Layer 03 - Stars.png", FolhaDeSprites.unica(5760, 360)));

    /** Três quadros soltos: barra cheia (3 vidas), com 2 e com 1 vida. */
    public static final Imagem BARRA_DE_VIDA = new Imagem("ui/barraDeVida.png", FolhaDeSprites.recortes(161, 79,
            new Recorte(5, 0, 20, 70), new Recorte(69, 0, 20, 70), new Recorte(133, 0, 20, 70)));

    public static final String SOM_COLISAO = "sons/collision.ogg";
    public static final String SOM_VITORIA = "sons/win.ogg";
    public static final String SOM_DERROTA = "sons/defeat.ogg";
    public static final String SOM_CLIQUE = "sons/clique.ogg";
    public static final String MUSICA = "sons/backgroundMusic.ogg";

    private CatalogoDeAssets() {
    }

    /** Todas as imagens, para carregar e testar de uma vez. */
    public static List<Imagem> imagens() {
        List<Imagem> todas = new java.util.ArrayList<>(NAVE.values());
        todas.addAll(List.of(PROFESSOR, ENGENHEIRO, ASTRONAUTA, INIMIGO, ASTEROIDE, BARRA_DE_VIDA));
        todas.addAll(FUNDO);
        return List.copyOf(todas);
    }

    public static List<String> sons() {
        return List.of(SOM_COLISAO, SOM_VITORIA, SOM_DERROTA, SOM_CLIQUE, MUSICA);
    }

    private static Map<EstagioDano, Imagem> naves() {
        Map<EstagioDano, Imagem> naves = new EnumMap<>(EstagioDano.class);
        naves.put(EstagioDano.INTACTA, nave("Full health"));
        naves.put(EstagioDano.ARRANHADA, nave("Slight damage"));
        naves.put(EstagioDano.DANIFICADA, nave("Damaged"));
        naves.put(EstagioDano.DESTRUIDA, nave("Very damaged"));
        return Map.copyOf(naves);
    }

    private static Imagem nave(String estado) {
        return new Imagem("sprites/NAVE/Main Ship - Base - " + estado + ".png", FolhaDeSprites.unica(48, 48));
    }
}
