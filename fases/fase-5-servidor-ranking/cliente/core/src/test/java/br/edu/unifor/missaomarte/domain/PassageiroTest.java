package br.edu.unifor.missaomarte.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PassageiroTest {

    private final Posicao posicao = new Posicao(1, 1);

    @Test
    @DisplayName("cada tipo de passageiro vale os pontos da versão original")
    void pontuacaoPorTipo() {
        assertEquals(10, new Professor("Dr. Silva", posicao).pontuacao());
        assertEquals(15, new Engenheiro("Eng. Rosa", posicao).pontuacao());
        assertEquals(20, new Astronauta("Ast. Maria", posicao).pontuacao());
    }

    @Test
    @DisplayName("subtipos são usados pelo contrato de Passageiro, sem verificar a classe")
    void substituicaoPorPassageiro() {
        List<Passageiro> passageiros = List.of(
                new Professor("Dr. Silva", posicao),
                new Engenheiro("Eng. Rosa", posicao),
                new Astronauta("Ast. Maria", posicao));

        int total = passageiros.stream().mapToInt(Passageiro::pontuacao).sum();

        assertEquals(45, total);
        assertEquals(TipoElemento.ASTRONAUTA, passageiros.get(2).tipo());
    }

    @Test
    @DisplayName("nome é obrigatório")
    void nomeObrigatorio() {
        assertThrows(IllegalArgumentException.class, () -> new Professor(" ", posicao));
    }
}
