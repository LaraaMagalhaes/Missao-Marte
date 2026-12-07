package br.edu.unifor.missaomarte.application;

import br.edu.unifor.missaomarte.domain.Asteroide;
import br.edu.unifor.missaomarte.domain.Astronauta;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import br.edu.unifor.missaomarte.domain.Direcao;
import br.edu.unifor.missaomarte.domain.Engenheiro;
import br.edu.unifor.missaomarte.domain.Inimigo;
import br.edu.unifor.missaomarte.domain.Mapa;
import br.edu.unifor.missaomarte.domain.Missao;
import br.edu.unifor.missaomarte.domain.MovimentoAleatorio;
import br.edu.unifor.missaomarte.domain.MovimentoPatrulha;
import br.edu.unifor.missaomarte.domain.Nave;
import br.edu.unifor.missaomarte.domain.Passageiro;
import br.edu.unifor.missaomarte.domain.Posicao;
import br.edu.unifor.missaomarte.domain.Professor;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;

/**
 * Monta o cenário de uma partida. Recebe o {@link Random} de fora: com a mesma
 * semente, gera o mesmo cenário (útil em testes e demonstrações).
 */
public class MissaoFactory {

    public static final String ID_NAVE = "A-1";

    // Tripulação da versão original, usada em ciclo conforme a quantidade da dificuldade.
    private static final List<Function<Posicao, Passageiro>> TRIPULACAO = List.of(
            posicao -> new Professor("Dr. Silva", posicao),
            posicao -> new Engenheiro("Eng. Rosa", posicao),
            posicao -> new Professor("Dr. Lima", posicao),
            posicao -> new Engenheiro("Eng. Carlos", posicao),
            posicao -> new Astronauta("Ast. Maria", posicao));

    /** Fase 7 (melhoria básica): só o Difícil tem patrulheiro, e só um: o 4º inimigo, somado aos 3 aleatórios de antes. */
    public static final int PATRULHEIROS_NO_DIFICIL = 1;

    private final Random random;

    public MissaoFactory(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    public Missao criar(Dificuldade dificuldade, Mapa mapa) {
        if (!comporta(dificuldade, mapa)) {
            throw new IllegalArgumentException("O mapa de raio " + mapa.raio()
                    + " é pequeno demais para a dificuldade " + dificuldade);
        }

        Set<Posicao> ocupadas = new HashSet<>();
        ocupadas.add(Posicao.ORIGEM);

        // Ordem de sorteio da versão original: passageiros, asteroides e inimigos.
        List<Passageiro> passageiros = new ArrayList<>();
        for (int i = 0; i < dificuldade.quantidadePassageiros(); i++) {
            passageiros.add(TRIPULACAO.get(i % TRIPULACAO.size()).apply(sortearLivre(mapa, ocupadas)));
        }

        List<Asteroide> asteroides = new ArrayList<>();
        for (int i = 0; i < dificuldade.quantidadeAsteroides(); i++) {
            asteroides.add(new Asteroide(sortearLivre(mapa, ocupadas)));
        }

        MovimentoAleatorio movimento = new MovimentoAleatorio(random);
        List<Inimigo> inimigos = new ArrayList<>();
        int patrulheiros = dificuldade == Dificuldade.DIFICIL ? PATRULHEIROS_NO_DIFICIL : 0;
        for (int i = 0; i < dificuldade.quantidadeInimigos(); i++) {
            // As posições são sorteadas como antes; só muda a forma de andar do último no Difícil.
            boolean patrulheiro = i >= dificuldade.quantidadeInimigos() - patrulheiros;
            inimigos.add(new Inimigo(sortearLivre(mapa, ocupadas),
                    patrulheiro ? new MovimentoPatrulha(Direcao.DIREITA) : movimento));
        }

        // A capacidade vem da dificuldade (ADR-006); na Fase 0 era sempre 5.
        Nave nave = new Nave(ID_NAVE, dificuldade.capacidadeNave(), Posicao.ORIGEM);
        return new Missao(mapa, nave, passageiros, asteroides, inimigos);
    }

    /** Há células livres suficientes, descontando a plataforma? */
    public static boolean comporta(Dificuldade dificuldade, Mapa mapa) {
        return mapa.totalCelulas() - 1 >= dificuldade.quantidadeElementos();
    }

    /** Menor raio de mapa que comporta todos os elementos da dificuldade. */
    public static int raioMinimo(Dificuldade dificuldade) {
        int raio = Mapa.RAIO_MINIMO;
        while (!comporta(dificuldade, new Mapa(raio))) {
            raio++;
        }
        return raio;
    }

    private Posicao sortearLivre(Mapa mapa, Set<Posicao> ocupadas) {
        Posicao posicao;
        do {
            posicao = mapa.sortearPosicao(random);
        } while (!ocupadas.add(posicao));
        return posicao;
    }
}
