package br.edu.unifor.missaomarte.gdx.toque;

/** Retângulo de um botão de toque, em unidades do mundo (x e y no canto de baixo à esquerda). */
public record AreaDeToque(float x, float y, float largura, float altura) {

    /** O ponto está dentro, contando as bordas: um toque bem na beira ainda vale. */
    public boolean contem(float px, float py) {
        return px >= x && px <= x + largura && py >= y && py <= y + altura;
    }

    /** As duas áreas dividem algum pedaço (encostar na borda não conta). */
    public boolean sobrepoe(AreaDeToque outra) {
        return x < outra.x + outra.largura && outra.x < x + largura
                && y < outra.y + outra.altura && outra.y < y + altura;
    }

    public float centroX() {
        return x + largura / 2f;
    }

    public float centroY() {
        return y + altura / 2f;
    }
}
