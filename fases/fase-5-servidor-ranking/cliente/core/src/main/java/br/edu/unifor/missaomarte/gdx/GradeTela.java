package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.domain.Mapa;
import br.edu.unifor.missaomarte.domain.Posicao;
import java.util.Objects;
import java.util.Optional;

/**
 * Converte células do mapa em coordenadas de tela, e vice-versa.
 *
 * <p>No jogo o eixo y cresce para baixo (o comando CIMA faz {@code y - 1}, como no console);
 * no libGDX o y da tela cresce para cima. A inversão acontece só aqui, em {@link #cantoY(int)}.
 *
 * <p>A grade é quadrada e ocupa o maior tamanho que cabe na área recebida, centralizada.
 * Assim o mesmo código serve para qualquer raio de mapa que o jogador escolher.
 *
 * <p>Não usa nenhuma classe do libGDX: é testada como Java puro (GRASP: Pure Fabrication).
 */
public final class GradeTela {

    private final Mapa mapa;
    private final float celula;
    private final float origemX;
    private final float origemY;

    /**
     * @param mapa        mapa a desenhar (define quantas células há em cada lado)
     * @param areaX       borda esquerda da área disponível, em unidades do mundo
     * @param areaY       borda de baixo da área disponível
     * @param areaLargura largura da área disponível
     * @param areaAltura  altura da área disponível
     */
    public GradeTela(Mapa mapa, float areaX, float areaY, float areaLargura, float areaAltura) {
        this.mapa = Objects.requireNonNull(mapa, "mapa");
        if (areaLargura <= 0 || areaAltura <= 0) {
            throw new IllegalArgumentException("A área da grade precisa ter tamanho positivo.");
        }
        this.celula = Math.min(areaLargura, areaAltura) / mapa.lado();
        float lado = celula * mapa.lado();
        this.origemX = areaX + (areaLargura - lado) / 2f;
        this.origemY = areaY + (areaAltura - lado) / 2f;
    }

    /** x da borda esquerda da célula na tela. */
    public float cantoX(int x) {
        return origemX + (x - mapa.minimo()) * celula;
    }

    /** y da borda de baixo da célula na tela. Quanto menor o y do jogo, mais alto na tela. */
    public float cantoY(int y) {
        return origemY + (mapa.maximo() - y) * celula;
    }

    public float centroX(int x) {
        return cantoX(x) + celula / 2f;
    }

    public float centroY(int y) {
        return cantoY(y) + celula / 2f;
    }

    /** Célula sob um ponto da tela, ou vazio se o ponto cair fora da grade. */
    public Optional<Posicao> posicaoEm(float telaX, float telaY) {
        if (telaX < origemX || telaY < origemY || telaX >= origemX + lado() || telaY >= origemY + lado()) {
            return Optional.empty();
        }
        int coluna = (int) ((telaX - origemX) / celula);
        int linhaDeBaixoParaCima = (int) ((telaY - origemY) / celula);
        return Optional.of(new Posicao(mapa.minimo() + coluna, mapa.maximo() - linhaDeBaixoParaCima));
    }

    public float celula() {
        return celula;
    }

    /** Largura (e altura) da grade inteira. */
    public float lado() {
        return celula * mapa.lado();
    }

    public float origemX() {
        return origemX;
    }

    public float origemY() {
        return origemY;
    }

    public Mapa mapa() {
        return mapa;
    }
}
