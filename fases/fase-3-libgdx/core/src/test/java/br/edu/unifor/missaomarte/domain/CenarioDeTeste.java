package br.edu.unifor.missaomarte.domain;

import java.util.ArrayList;
import java.util.List;

/** Monta missões com posições fixas, para testes sem sorteio. */
public final class CenarioDeTeste {

    public static final EstrategiaMovimento PARADO = (atual, mapa) -> atual;

    private final Mapa mapa;
    private final List<Passageiro> passageiros = new ArrayList<>();
    private final List<Asteroide> asteroides = new ArrayList<>();
    private final List<Inimigo> inimigos = new ArrayList<>();
    private int capacidade = 5;

    private CenarioDeTeste(int raio) {
        this.mapa = new Mapa(raio);
    }

    public static CenarioDeTeste mapaDeRaio(int raio) {
        return new CenarioDeTeste(raio);
    }

    public CenarioDeTeste professorEm(int x, int y) {
        passageiros.add(new Professor("Prof. " + passageiros.size(), new Posicao(x, y)));
        return this;
    }

    public CenarioDeTeste engenheiroEm(int x, int y) {
        passageiros.add(new Engenheiro("Eng. " + passageiros.size(), new Posicao(x, y)));
        return this;
    }

    public CenarioDeTeste astronautaEm(int x, int y) {
        passageiros.add(new Astronauta("Ast. " + passageiros.size(), new Posicao(x, y)));
        return this;
    }

    public CenarioDeTeste asteroideEm(int x, int y) {
        asteroides.add(new Asteroide(new Posicao(x, y)));
        return this;
    }

    public CenarioDeTeste inimigoEm(int x, int y) {
        return inimigoEm(x, y, PARADO);
    }

    public CenarioDeTeste inimigoEm(int x, int y, EstrategiaMovimento estrategia) {
        inimigos.add(new Inimigo(new Posicao(x, y), estrategia));
        return this;
    }

    public CenarioDeTeste capacidade(int capacidade) {
        this.capacidade = capacidade;
        return this;
    }

    public Missao criar() {
        Nave nave = new Nave("T-1", capacidade, Posicao.ORIGEM);
        return new Missao(mapa, nave, passageiros, asteroides, inimigos);
    }
}
