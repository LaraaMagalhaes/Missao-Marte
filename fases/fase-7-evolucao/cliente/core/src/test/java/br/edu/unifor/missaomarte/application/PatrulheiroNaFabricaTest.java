package br.edu.unifor.missaomarte.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import br.edu.unifor.missaomarte.domain.Dificuldade;
import br.edu.unifor.missaomarte.domain.Inimigo;
import br.edu.unifor.missaomarte.domain.Mapa;
import br.edu.unifor.missaomarte.domain.Missao;
import br.edu.unifor.missaomarte.domain.Posicao;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Fase 7: onde o patrulheiro aparece e o que continua igual. */
class PatrulheiroNaFabricaTest {

    @Test
    @DisplayName("no Difícil, o 4º inimigo patrulha: muda uma casa na horizontal a cada turno, na mesma linha")
    void ultimoInimigoDoDificilPatrulha() {
        Mapa mapa = new Mapa(5);
        for (long semente = 0; semente < 30; semente++) {
            Missao missao = new MissaoFactory(new Random(semente)).criar(Dificuldade.DIFICIL, mapa);
            Inimigo patrulheiro = missao.inimigos().get(missao.inimigos().size() - 1);
            for (int turno = 0; turno < 25; turno++) {
                Posicao antes = patrulheiro.posicao();
                patrulheiro.mover(mapa);
                assertEquals(antes.y(), patrulheiro.posicao().y(), "semente " + semente);
                assertEquals(1, Math.abs(patrulheiro.posicao().x() - antes.x()), "semente " + semente);
            }
        }
    }

    @Test
    @DisplayName("Fácil e Médio continuam só com inimigos aleatórios (nenhum anda sempre na horizontal)")
    void facilEMedioSemPatrulheiro() {
        Mapa mapa = new Mapa(5);
        for (Dificuldade dificuldade : List.of(Dificuldade.FACIL, Dificuldade.MEDIO)) {
            Missao missao = new MissaoFactory(new Random(7)).criar(dificuldade, mapa);
            for (Inimigo inimigo : missao.inimigos()) {
                boolean sempreHorizontal = true;
                for (int turno = 0; turno < 25; turno++) {
                    Posicao antes = inimigo.posicao();
                    inimigo.mover(mapa);
                    sempreHorizontal &= antes.y() == inimigo.posicao().y()
                            && Math.abs(inimigo.posicao().x() - antes.x()) == 1;
                }
                assertFalse(sempreHorizontal, dificuldade.name());
            }
        }
    }

    /*
     * Regressão contra a Fase 6: valores capturados rodando a MissaoFactory da Fase 6 com a
     * semente 42 e o mapa de raio 5 (inimigos no início e depois de 5 turnos).
     */

    @Test
    @DisplayName("regressão: Fácil e Médio iguais à Fase 6, no início e depois de 5 turnos")
    void facilEMedioIguaisAFase6() {
        assertEquals(List.of(new Posicao(-5, 2)), inicio(Dificuldade.FACIL));
        assertEquals(List.of(new Posicao(-5, 3)), depoisDe5Turnos(Dificuldade.FACIL));
        assertEquals(List.of(new Posicao(-1, 4), new Posicao(-5, 4)), inicio(Dificuldade.MEDIO));
        assertEquals(List.of(new Posicao(-2, 4), new Posicao(-4, 2)), depoisDe5Turnos(Dificuldade.MEDIO));
    }

    @Test
    @DisplayName("Difícil: 4 inimigos, 3 aleatórios e 1 patrulheiro; os 3 primeiros começam onde começavam na Fase 6")
    void dificilComQuatroInimigos() {
        List<Posicao> inicio = inicio(Dificuldade.DIFICIL);
        assertEquals(4, inicio.size());
        assertEquals(List.of(new Posicao(-5, 4), new Posicao(5, -1), new Posicao(-2, 4)), inicio.subList(0, 3));
        Missao missao = new MissaoFactory(new Random(42)).criar(Dificuldade.DIFICIL, new Mapa(5));
        assertEquals(List.of(false, false, false, true),
                missao.inimigos().stream().map(Inimigo::previsivel).collect(Collectors.toList()));
        // O 4º começa em (-4,3) e patrulha a linha y = 3: -4 → -3 → -2 → -1 → 0 → 1.
        assertEquals(new Posicao(-4, 3), inicio.get(3));
        assertEquals(new Posicao(1, 3), depoisDe5Turnos(Dificuldade.DIFICIL).get(3));
    }

    private static List<Posicao> inicio(Dificuldade dificuldade) {
        return posicoes(new MissaoFactory(new Random(42)).criar(dificuldade, new Mapa(5)));
    }

    private static List<Posicao> depoisDe5Turnos(Dificuldade dificuldade) {
        Mapa mapa = new Mapa(5);
        Missao missao = new MissaoFactory(new Random(42)).criar(dificuldade, mapa);
        for (int turno = 0; turno < 5; turno++) {
            missao.inimigos().forEach(inimigo -> inimigo.mover(mapa));
        }
        return posicoes(missao);
    }

    private static List<Posicao> posicoes(Missao missao) {
        return missao.inimigos().stream().map(Inimigo::posicao).collect(Collectors.toList());
    }
}
