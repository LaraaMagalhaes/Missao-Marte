package br.edu.unifor.missaomarte.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.domain.Dificuldade;
import br.edu.unifor.missaomarte.domain.ElementoMapa;
import br.edu.unifor.missaomarte.domain.Mapa;
import br.edu.unifor.missaomarte.domain.Missao;
import br.edu.unifor.missaomarte.domain.Nave;
import br.edu.unifor.missaomarte.domain.Passageiro;
import br.edu.unifor.missaomarte.domain.Posicao;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MissaoFactoryTest {

    @Test
    @DisplayName("cria a quantidade de elementos de cada dificuldade")
    void quantidadesPorDificuldade() {
        MissaoFactory fabrica = new MissaoFactory(new Random(1));

        for (Dificuldade dificuldade : Dificuldade.values()) {
            Missao missao = fabrica.criar(dificuldade, new Mapa(5));

            assertEquals(dificuldade.quantidadePassageiros(), missao.passageirosNaSuperficie().size(), dificuldade.name());
            assertEquals(dificuldade.quantidadeAsteroides(), missao.asteroides().size(), dificuldade.name());
            assertEquals(dificuldade.quantidadeInimigos(), missao.inimigos().size(), dificuldade.name());
        }
    }

    @Test
    @DisplayName("nenhum elemento começa sobre outro ou sobre a plataforma, mesmo no menor mapa possível")
    void semSobreposicao() {
        for (long semente = 0; semente < 200; semente++) {
            MissaoFactory fabrica = new MissaoFactory(new Random(semente));
            for (Dificuldade dificuldade : Dificuldade.values()) {
                Missao missao = fabrica.criar(dificuldade, new Mapa(MissaoFactory.raioMinimo(dificuldade)));
                List<Posicao> posicoes = elementos(missao).map(ElementoMapa::posicao).collect(Collectors.toList());

                assertEquals(posicoes.size(), new HashSet<>(posicoes).size());
                assertFalse(posicoes.contains(Posicao.ORIGEM));
            }
        }
    }

    @Test
    @DisplayName("a nave é a A-1 da versão original, com 3 vidas, na plataforma")
    void naveInicial() {
        Nave nave = new MissaoFactory(new Random(3)).criar(Dificuldade.MEDIO, new Mapa(5)).nave();

        assertEquals(MissaoFactory.ID_NAVE, nave.id());
        assertEquals(3, nave.vidas());
        assertEquals(Posicao.ORIGEM, nave.posicao());
    }

    @Test
    @DisplayName("a capacidade da nave vem da dificuldade (ADR-006)")
    void capacidadePorDificuldade() {
        MissaoFactory fabrica = new MissaoFactory(new Random(3));

        assertEquals(4, fabrica.criar(Dificuldade.FACIL, new Mapa(5)).nave().capacidade());
        assertEquals(3, fabrica.criar(Dificuldade.MEDIO, new Mapa(5)).nave().capacidade());
        assertEquals(2, fabrica.criar(Dificuldade.DIFICIL, new Mapa(5)).nave().capacidade());
    }

    @Test
    @DisplayName("a tripulação segue a ordem da versão original")
    void tripulacaoOriginal() {
        Missao missao = new MissaoFactory(new Random(9)).criar(Dificuldade.DIFICIL, new Mapa(5));

        List<String> nomes = missao.passageirosNaSuperficie().stream().map(Passageiro::nome).collect(Collectors.toList());

        assertEquals(List.of("Dr. Silva", "Eng. Rosa", "Dr. Lima", "Eng. Carlos", "Ast. Maria"), nomes);
    }

    @Test
    @DisplayName("a mesma semente gera o mesmo cenário")
    void sementeReproduzivel() {
        Missao primeira = new MissaoFactory(new Random(2026)).criar(Dificuldade.DIFICIL, new Mapa(4));
        Missao segunda = new MissaoFactory(new Random(2026)).criar(Dificuldade.DIFICIL, new Mapa(4));

        assertEquals(descrever(primeira), descrever(segunda));
    }

    @Test
    @DisplayName("recusa um mapa sem espaço para todos os elementos")
    void mapaPequenoDemais() {
        MissaoFactory fabrica = new MissaoFactory(new Random(0));

        assertEquals(1, MissaoFactory.raioMinimo(Dificuldade.FACIL));
        assertEquals(2, MissaoFactory.raioMinimo(Dificuldade.MEDIO));
        assertEquals(2, MissaoFactory.raioMinimo(Dificuldade.DIFICIL));
        assertTrue(MissaoFactory.comporta(Dificuldade.FACIL, new Mapa(1)));
        assertThrows(IllegalArgumentException.class, () -> fabrica.criar(Dificuldade.DIFICIL, new Mapa(1)));
    }

    private static Stream<ElementoMapa> elementos(Missao missao) {
        return Stream.of(missao.passageirosNaSuperficie(), missao.asteroides(), missao.inimigos())
                .flatMap(List::stream);
    }

    private static Set<String> descrever(Missao missao) {
        return elementos(missao).map(e -> e.tipo() + "@" + e.posicao()).collect(Collectors.toSet());
    }
}
