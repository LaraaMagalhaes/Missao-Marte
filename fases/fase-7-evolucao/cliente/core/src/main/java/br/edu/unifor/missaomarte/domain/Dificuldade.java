package br.edu.unifor.missaomarte.domain;

/**
 * Níveis da missão e os parâmetros de cada um, reunidos aqui em vez de espalhados em vários switch.
 *
 * <p>Pontos iniciais e quantidades são os da versão original (Fase 0). A capacidade da nave
 * por dificuldade entrou na Fase 1 (ADR-006): na Fase 0 ela era sempre 5, maior que qualquer
 * quantidade de passageiros, e o desembarque na plataforma nunca fazia diferença.
 *
 * <p>Fase 7: o Difícil passou de 3 para 4 inimigos (3 aleatórios, como antes, e 1 patrulheiro).
 */
public enum Dificuldade {
    //       rótulo     pontos  passageiros  asteroides  inimigos  capacidade da nave
    FACIL("Fácil",     30,     4,           1,          1,        4),
    MEDIO("Médio",     20,     5,           2,          2,        3),
    DIFICIL("Difícil", 45,     5,           3,          4,        2);

    private final String rotulo;
    private final int pontuacaoInicial;
    private final int quantidadePassageiros;
    private final int quantidadeAsteroides;
    private final int quantidadeInimigos;
    private final int capacidadeNave;

    Dificuldade(String rotulo, int pontuacaoInicial, int quantidadePassageiros,
                int quantidadeAsteroides, int quantidadeInimigos, int capacidadeNave) {
        this.rotulo = rotulo;
        this.pontuacaoInicial = pontuacaoInicial;
        this.quantidadePassageiros = quantidadePassageiros;
        this.quantidadeAsteroides = quantidadeAsteroides;
        this.quantidadeInimigos = quantidadeInimigos;
        this.capacidadeNave = capacidadeNave;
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

    /** Quantos passageiros cabem na nave ao mesmo tempo. Abaixo do total, a missão exige mais de uma viagem. */
    public int capacidadeNave() {
        return capacidadeNave;
    }

    /** Menor número de viagens até a plataforma para entregar todos os passageiros. */
    public int viagensNecessarias() {
        return (quantidadePassageiros + capacidadeNave - 1) / capacidadeNave;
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
