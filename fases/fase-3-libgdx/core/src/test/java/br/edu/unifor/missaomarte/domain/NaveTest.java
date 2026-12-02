package br.edu.unifor.missaomarte.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NaveTest {

    private final Mapa mapa = new Mapa(1);

    @Test
    @DisplayName("começa na posição inicial, vazia e com 3 vidas")
    void estadoInicial() {
        Nave nave = new Nave("A-1", 5, Posicao.ORIGEM);

        assertEquals(Posicao.ORIGEM, nave.posicao());
        assertEquals(Nave.VIDAS_INICIAIS, nave.vidas());
        assertEquals(0, nave.quantidadeABordo());
        assertFalse(nave.foiDestruida());
    }

    @Test
    @DisplayName("move uma célula dentro do mapa")
    void moveDentroDoMapa() {
        Nave nave = new Nave("A-1", 5, Posicao.ORIGEM);

        assertTrue(nave.mover(Direcao.DIREITA, mapa));
        assertEquals(new Posicao(1, 0), nave.posicao());
    }

    @Test
    @DisplayName("não atravessa a borda do mapa")
    void bordaBloqueiaMovimento() {
        Nave nave = new Nave("A-1", 5, new Posicao(1, 0));

        assertFalse(nave.mover(Direcao.DIREITA, mapa));
        assertEquals(new Posicao(1, 0), nave.posicao());
    }

    @Test
    @DisplayName("recusa passageiros além da capacidade")
    void respeitaCapacidade() {
        Nave nave = new Nave("A-1", 1, Posicao.ORIGEM);

        assertTrue(nave.embarcar(new Professor("Dr. A", new Posicao(1, 0))));
        assertTrue(nave.estaCheia());
        assertFalse(nave.embarcar(new Professor("Dr. B", new Posicao(0, 1))));
        assertEquals(1, nave.quantidadeABordo());
    }

    @Test
    @DisplayName("desembarcar esvazia a nave, devolve os passageiros na ordem e libera a capacidade")
    void desembarcarTodos() {
        Nave nave = new Nave("T-1", 2, Posicao.ORIGEM);
        Passageiro primeiro = new Professor("Dr. Silva", new Posicao(1, 1));
        Passageiro segundo = new Astronauta("Ast. Maria", new Posicao(2, 2));
        nave.embarcar(primeiro);
        nave.embarcar(segundo);
        assertTrue(nave.estaCheia());

        List<Passageiro> desembarcados = nave.desembarcarTodos();

        assertEquals(List.of(primeiro, segundo), desembarcados);
        assertEquals(0, nave.quantidadeABordo());
        assertFalse(nave.estaCheia());
        assertTrue(nave.desembarcarTodos().isEmpty());
    }

    @Test
    @DisplayName("vidas não ficam negativas e a nave é destruída ao chegar a zero")
    void perdaDeVidas() {
        Nave nave = new Nave("A-1", 5, Posicao.ORIGEM);

        for (int i = 0; i < 5; i++) {
            nave.perderVida();
        }

        assertEquals(0, nave.vidas());
        assertTrue(nave.foiDestruida());
    }

    @Test
    @DisplayName("a lista de passageiros a bordo não pode ser alterada por fora")
    void listaABordoSomenteLeitura() {
        Nave nave = new Nave("A-1", 5, Posicao.ORIGEM);

        assertThrows(UnsupportedOperationException.class,
                () -> nave.passageirosABordo().add(new Professor("Intruso", Posicao.ORIGEM)));
    }
}
