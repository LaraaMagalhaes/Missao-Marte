package br.edu.unifor.missaomarte.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Nave implements ElementoMapa {

    public static final int VIDAS_INICIAIS = 3;

    private final String id;
    private final int capacidade;
    private final List<Passageiro> aBordo = new ArrayList<>();
    private Posicao posicao;
    private int vidas = VIDAS_INICIAIS;

    public Nave(String id, int capacidade, Posicao inicial) {
        if (capacidade <= 0) {
            throw new IllegalArgumentException("A capacidade da nave deve ser positiva: " + capacidade);
        }
        this.id = Objects.requireNonNull(id, "id");
        this.capacidade = capacidade;
        this.posicao = Objects.requireNonNull(inicial, "inicial");
    }

    /** Move uma célula na direção pedida. Devolve false quando a borda do mapa impede o movimento. */
    public boolean mover(Direcao direcao, Mapa mapa) {
        Posicao destino = posicao.deslocar(direcao);
        if (!mapa.contem(destino)) {
            return false;
        }
        posicao = destino;
        return true;
    }

    public boolean embarcar(Passageiro passageiro) {
        Objects.requireNonNull(passageiro, "passageiro");
        if (estaCheia()) {
            return false;
        }
        aBordo.add(passageiro);
        return true;
    }

    /** Esvazia a nave e devolve quem estava a bordo, na ordem em que embarcou. */
    public List<Passageiro> desembarcarTodos() {
        List<Passageiro> desembarcados = List.copyOf(aBordo);
        aBordo.clear();
        return desembarcados;
    }

    public void perderVida() {
        if (vidas > 0) {
            vidas--;
        }
    }

    public boolean foiDestruida() {
        return vidas == 0;
    }

    public boolean estaCheia() {
        return aBordo.size() >= capacidade;
    }

    public List<Passageiro> passageirosABordo() {
        return Collections.unmodifiableList(aBordo);
    }

    public int quantidadeABordo() {
        return aBordo.size();
    }

    public String id() {
        return id;
    }

    public int capacidade() {
        return capacidade;
    }

    public int vidas() {
        return vidas;
    }

    @Override
    public Posicao posicao() {
        return posicao;
    }

    @Override
    public TipoElemento tipo() {
        return TipoElemento.NAVE;
    }
}
