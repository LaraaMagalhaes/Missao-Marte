package br.edu.unifor.missaomarte.domain;

/**
 * Níveis da missão e os parâmetros de cada um. Os valores são os da versão original
 * (Fase 0) e ficam reunidos aqui, em vez de espalhados em vários switch.
 */
public enum Dificuldade {
    FACIL("Fácil", 30, 4, 1, 1),
    MEDIO("Médio", 20, 5, 2, 2),
    DIFICIL("Difícil", 45, 5, 3, 3);

    private final String rotulo;
    private final int pontuacaoInicial;
    private final int quantidadePassageiros;
    private final int quantidadeAsteroides;
    private final int quantidadeInimigos;

    Dificuldade(String rotulo, int pontuacaoInicial, int quantidadePassageiros,
                int quantidadeAsteroides, int quantidadeInimigos) {
        this.rotulo = rotulo;
        this.pontuacaoInicial = pontuacaoInicial;
        this.quantidadePassageiros = quantidadePassageiros;
        this.quantidadeAsteroides = quantidadeAsteroides;
        this.quantidadeInimigos = quantidadeInimigos;
    }

    /** Aceita "facil", "fácil", "dificil", "difícil" e "medio" em qualquer caixa; o resto vira MEDIO. */
    public static Dificuldade deTexto(String texto) {
        if (texto == null) {
            return MEDIO;
        }
        switch (texto.trim().toLowerCase()) {
            case "facil":
            case "fácil":
                return FACIL;
            case "dificil":
            case "difícil":
                return DIFICIL;
            default:
                return MEDIO;
        }
    }

    public int pontuacaoInicial() {
        return pontuacaoInicial;
    }

    public int quantidadePassageiros() {
        return quantidadePassageiros;
    }

    public int quantidadeAsteroides() {
        return quantidadeAsteroides;
    }

    public int quantidadeInimigos() {
        return quantidadeInimigos;
    }

    public int quantidadeElementos() {
        return quantidadePassageiros + quantidadeAsteroides + quantidadeInimigos;
    }

    public String rotulo() {
        return rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
