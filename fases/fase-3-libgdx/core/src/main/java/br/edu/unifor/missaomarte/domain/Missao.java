package br.edu.unifor.missaomarte.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Cenário de uma partida: mapa, nave, plataforma, passageiros na superfície e perigos.
 * Garante na criação que todos os elementos estão dentro do mapa e em células distintas.
 */
public class Missao {

    private final Mapa mapa;
    private final Nave nave;
    private final PlataformaPouso plataforma;
    private final List<Passageiro> naSuperficie;
    private final List<Asteroide> asteroides;
    private final List<Inimigo> inimigos;
    private final int totalPassageiros;

    public Missao(Mapa mapa, Nave nave, List<Passageiro> passageiros,
                  List<Asteroide> asteroides, List<Inimigo> inimigos) {
        this.mapa = Objects.requireNonNull(mapa, "mapa");
        this.nave = Objects.requireNonNull(nave, "nave");
        this.plataforma = new PlataformaPouso(Posicao.ORIGEM);
        this.naSuperficie = new ArrayList<>(passageiros);
        this.asteroides = List.copyOf(asteroides);
        this.inimigos = List.copyOf(inimigos);
        this.totalPassageiros = passageiros.size();
        validarCenario();
    }

    private void validarCenario() {
        if (!nave.posicao().equals(plataforma.posicao())) {
            throw new IllegalArgumentException("A nave deve começar na plataforma de pouso " + plataforma.posicao());
        }
        Set<Posicao> ocupadas = new HashSet<>();
        ocupadas.add(plataforma.posicao());
        Stream.of(naSuperficie, asteroides, inimigos)
                .flatMap(List::stream)
                .forEach(elemento -> {
                    if (!mapa.contem(elemento.posicao())) {
                        throw new IllegalArgumentException("Elemento fora do mapa: " + elemento.posicao());
                    }
                    if (!ocupadas.add(elemento.posicao())) {
                        throw new IllegalArgumentException("Célula ocupada por mais de um elemento: " + elemento.posicao());
                    }
                });
    }

    public Optional<Passageiro> passageiroSobANave() {
        return naSuperficie.stream()
                .filter(passageiro -> passageiro.posicao().equals(nave.posicao()))
                .findFirst();
    }

    /** Embarca o passageiro que está sob a nave. Devolve false se a nave estiver cheia. */
    public boolean embarcar(Passageiro passageiro) {
        if (!naSuperficie.contains(passageiro) || !passageiro.posicao().equals(nave.posicao())) {
            throw new IllegalArgumentException("Só é possível embarcar o passageiro que está sob a nave.");
        }
        if (!nave.embarcar(passageiro)) {
            return false;
        }
        naSuperficie.remove(passageiro);
        return true;
    }

    public void moverInimigos() {
        inimigos.forEach(inimigo -> inimigo.mover(mapa));
    }

    public boolean naveAtingidaPorPerigo() {
        return perigos().anyMatch(perigo -> perigo.atinge(nave.posicao()));
    }

    public boolean todosEmbarcados() {
        return naSuperficie.isEmpty();
    }

    public boolean naveNaPlataforma() {
        return nave.posicao().equals(plataforma.posicao());
    }

    private Stream<Perigo> perigos() {
        return Stream.concat(asteroides.stream(), inimigos.stream());
    }

    public Mapa mapa() {
        return mapa;
    }

    public Nave nave() {
        return nave;
    }

    public PlataformaPouso plataforma() {
        return plataforma;
    }

    public List<Passageiro> passageirosNaSuperficie() {
        return Collections.unmodifiableList(naSuperficie);
    }

    public List<Asteroide> asteroides() {
        return asteroides;
    }

    public List<Inimigo> inimigos() {
        return inimigos;
    }

    public int totalPassageiros() {
        return totalPassageiros;
    }
}
