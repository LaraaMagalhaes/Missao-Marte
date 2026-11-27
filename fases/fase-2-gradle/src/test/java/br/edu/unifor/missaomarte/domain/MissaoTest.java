package br.edu.unifor.missaomarte.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MissaoTest {

    @Test
    @DisplayName("rejeita dois elementos na mesma célula")
    void rejeitaSobreposicao() {
        CenarioDeTeste cenario = CenarioDeTeste.mapaDeRaio(2).professorEm(1, 1).asteroideEm(1, 1);

        assertThrows(IllegalArgumentException.class, cenario::criar);
    }

    @Test
    @DisplayName("rejeita elemento sobre a plataforma de pouso")
    void rejeitaElementoNaPlataforma() {
        CenarioDeTeste cenario = CenarioDeTeste.mapaDeRaio(2).inimigoEm(0, 0);

        assertThrows(IllegalArgumentException.class, cenario::criar);
    }

    @Test
    @DisplayName("rejeita elemento fora do mapa")
    void rejeitaElementoForaDoMapa() {
        CenarioDeTeste cenario = CenarioDeTeste.mapaDeRaio(2).asteroideEm(3, 0);

        assertThrows(IllegalArgumentException.class, cenario::criar);
    }

    @Test
    @DisplayName("embarcar tira o passageiro da superfície e o coloca na nave")
    void embarcarPassageiroSobANave() {
        Missao missao = CenarioDeTeste.mapaDeRaio(2).engenheiroEm(1, 0).criar();
        missao.nave().mover(Direcao.DIREITA, missao.mapa());

        Passageiro passageiro = missao.passageiroSobANave().orElseThrow();

        assertTrue(missao.embarcar(passageiro));
        assertTrue(missao.todosEmbarcados());
        assertEquals(1, missao.nave().quantidadeABordo());
        assertEquals(1, missao.totalPassageiros());
    }

    @Test
    @DisplayName("não embarca passageiro que não está sob a nave")
    void naoEmbarcaPassageiroDistante() {
        Missao missao = CenarioDeTeste.mapaDeRaio(2).professorEm(2, 2).criar();
        Passageiro distante = missao.passageirosNaSuperficie().get(0);

        assertTrue(missao.passageiroSobANave().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> missao.embarcar(distante));
    }

    @Test
    @DisplayName("detecta a nave na mesma célula de um asteroide ou de um inimigo")
    void detectaPerigos() {
        Missao comAsteroide = CenarioDeTeste.mapaDeRaio(2).asteroideEm(1, 0).criar();
        comAsteroide.nave().mover(Direcao.DIREITA, comAsteroide.mapa());
        assertTrue(comAsteroide.naveAtingidaPorPerigo());

        Missao comInimigo = CenarioDeTeste.mapaDeRaio(2).inimigoEm(0, 1).criar();
        assertFalse(comInimigo.naveAtingidaPorPerigo());
        comInimigo.nave().mover(Direcao.BAIXO, comInimigo.mapa());
        assertTrue(comInimigo.naveAtingidaPorPerigo());
    }

    @Test
    @DisplayName("inimigos se movem conforme a própria estratégia")
    void moverInimigos() {
        EstrategiaMovimento paraEsquerda = (atual, mapa) -> atual.deslocar(Direcao.ESQUERDA);
        Missao missao = CenarioDeTeste.mapaDeRaio(2).inimigoEm(2, 0, paraEsquerda).criar();

        missao.moverInimigos();

        assertEquals(new Posicao(1, 0), missao.inimigos().get(0).posicao());
    }

    @Test
    @DisplayName("uma estratégia que leva o inimigo para fora do mapa é recusada")
    void estrategiaForaDoMapa() {
        EstrategiaMovimento paraFora = (atual, mapa) -> new Posicao(99, 99);
        Missao missao = CenarioDeTeste.mapaDeRaio(2).inimigoEm(2, 0, paraFora).criar();

        assertThrows(IllegalStateException.class, missao::moverInimigos);
    }
}
