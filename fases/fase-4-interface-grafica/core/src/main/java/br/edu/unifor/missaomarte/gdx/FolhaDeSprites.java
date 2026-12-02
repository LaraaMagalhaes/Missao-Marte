package br.edu.unifor.missaomarte.gdx;

import java.util.ArrayList;
import java.util.List;

/**
 * Onde fica cada quadro dentro de uma imagem (spritesheet), em pixels da imagem.
 *
 * <p>As folhas da equipe têm formatos diferentes: o professor é uma grade 3 x 2 de 64 x 64, o
 * engenheiro uma grade 3 x 2 cuja largura (2528) não divide por 3, e a barra de vida tem três
 * quadros soltos. Esta classe descreve os dois casos e é Java puro: os recortes são calculados
 * e testados sem carregar nenhuma textura.
 */
public final class FolhaDeSprites {

    /** Retângulo de um quadro, com origem no canto superior esquerdo da imagem (como no libGDX). */
    public record Recorte(int x, int y, int largura, int altura) {

        public Recorte {
            if (largura <= 0 || altura <= 0) {
                throw new IllegalArgumentException("Recorte vazio: " + largura + " x " + altura);
            }
        }
    }

    private final int largura;
    private final int altura;
    private final List<Recorte> quadros;

    private FolhaDeSprites(int largura, int altura, List<Recorte> quadros) {
        this.largura = largura;
        this.altura = altura;
        for (Recorte quadro : quadros) {
            if (quadro.x() < 0 || quadro.y() < 0
                    || quadro.x() + quadro.largura() > largura || quadro.y() + quadro.altura() > altura) {
                throw new IllegalArgumentException("Quadro fora da imagem " + largura + " x " + altura + ": " + quadro);
            }
        }
        this.quadros = List.copyOf(quadros);
    }

    /** Imagem de um quadro só. */
    public static FolhaDeSprites unica(int largura, int altura) {
        return grade(largura, altura, 1, 1);
    }

    /**
     * Grade regular, lida linha a linha (da esquerda para a direita, de cima para baixo).
     * Quando o tamanho não divide exatamente, as bordas são arredondadas para baixo, de modo que
     * os quadros nunca se sobrepõem e juntos cobrem a imagem inteira.
     */
    public static FolhaDeSprites grade(int largura, int altura, int colunas, int linhas) {
        if (colunas <= 0 || linhas <= 0) {
            throw new IllegalArgumentException("A grade precisa de ao menos uma coluna e uma linha.");
        }
        List<Recorte> quadros = new ArrayList<>();
        for (int linha = 0; linha < linhas; linha++) {
            int y0 = linha * altura / linhas;
            int y1 = (linha + 1) * altura / linhas;
            for (int coluna = 0; coluna < colunas; coluna++) {
                int x0 = coluna * largura / colunas;
                int x1 = (coluna + 1) * largura / colunas;
                quadros.add(new Recorte(x0, y0, x1 - x0, y1 - y0));
            }
        }
        return new FolhaDeSprites(largura, altura, quadros);
    }

    /** Quadros em posições livres, na ordem em que são passados. */
    public static FolhaDeSprites recortes(int largura, int altura, Recorte... quadros) {
        if (quadros.length == 0) {
            throw new IllegalArgumentException("Informe ao menos um quadro.");
        }
        return new FolhaDeSprites(largura, altura, List.of(quadros));
    }

    public Recorte quadro(int indice) {
        return quadros.get(indice);
    }

    public int quantidade() {
        return quadros.size();
    }

    public List<Recorte> quadros() {
        return quadros;
    }

    public int largura() {
        return largura;
    }

    public int altura() {
        return altura;
    }
}
