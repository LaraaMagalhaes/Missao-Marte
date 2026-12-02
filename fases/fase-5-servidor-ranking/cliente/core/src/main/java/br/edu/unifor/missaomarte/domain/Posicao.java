package br.edu.unifor.missaomarte.domain;

/** Coordenada imutável de uma célula do mapa. */
public record Posicao(int x, int y) {

    public static final Posicao ORIGEM = new Posicao(0, 0);

    public Posicao deslocar(Direcao direcao) {
        return new Posicao(x + direcao.dx(), y + direcao.dy());
    }

    @Override
    public String toString() {
        return "(" + x + "," + y + ")";
    }
}
