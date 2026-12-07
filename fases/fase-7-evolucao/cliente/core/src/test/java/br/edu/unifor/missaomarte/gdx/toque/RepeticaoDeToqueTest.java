package br.edu.unifor.missaomarte.gdx.toque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RepeticaoDeToqueTest {

    private final RepeticaoDeToque repeticao = new RepeticaoDeToque();

    @Test
    @DisplayName("toque rápido não repete; apoiado, repete depois do atraso e a cada intervalo")
    void atrasoEIntervalo() {
        repeticao.pressionar(0, ControleDeToque.DIREITA);
        assertEquals(List.of(), repeticao.avancar(RepeticaoDeToque.ATRASO - 0.01f));

        assertEquals(List.of(ControleDeToque.DIREITA), repeticao.avancar(0.02f));
        assertEquals(List.of(), repeticao.avancar(RepeticaoDeToque.INTERVALO - 0.02f));
        assertEquals(List.of(ControleDeToque.DIREITA), repeticao.avancar(0.03f));
    }

    @Test
    @DisplayName("soltar o dedo para a repetição daquele dedo só")
    void soltarPorPonteiro() {
        repeticao.pressionar(0, ControleDeToque.CIMA);
        repeticao.pressionar(1, ControleDeToque.ESQUERDA);
        repeticao.soltar(0);

        assertFalse(repeticao.pressionado(ControleDeToque.CIMA));
        assertTrue(repeticao.pressionadoPor(1, ControleDeToque.ESQUERDA));
        assertFalse(repeticao.pressionadoPor(0, ControleDeToque.ESQUERDA));
        assertEquals(List.of(ControleDeToque.ESQUERDA), repeticao.avancar(1f));

        repeticao.soltarTodos();
        assertEquals(List.of(), repeticao.avancar(1f));
    }

    @Test
    @DisplayName("continuar (toque longo do Moonlight): segue no intervalo, sem passo nem atraso inicial")
    void continuarSegurando() {
        repeticao.pressionar(0, ControleDeToque.CIMA);
        assertEquals(1, repeticao.avancar(0.40f).size());
        repeticao.soltar(0);                               // Moonlight solta o esquerdo aos 0,65 s...
        repeticao.continuar(0, ControleDeToque.CIMA);      // ...e aperta o direito no mesmo lugar

        assertEquals(List.of(), repeticao.avancar(RepeticaoDeToque.INTERVALO - 0.01f));
        assertEquals(List.of(ControleDeToque.CIMA), repeticao.avancar(0.02f));
        repeticao.continuar(1, ControleDeToque.EMBARCAR);
        assertFalse(repeticao.pressionado(ControleDeToque.EMBARCAR), "ação não entra na repetição");
    }

    @Test
    @DisplayName("botões de ação não repetem")
    void acoesNaoRepetem() {
        for (ControleDeToque acao : List.of(ControleDeToque.EMBARCAR, ControleDeToque.ABORTAR,
                ControleDeToque.PAUSAR)) {
            repeticao.pressionar(0, acao);
            assertEquals(List.of(), repeticao.avancar(5f), acao.name());
        }
    }

    @Test
    @DisplayName("um quadro muito lento dá um passo só, e o dedo pode trocar de seta")
    void umPassoPorQuadro() {
        repeticao.pressionar(0, ControleDeToque.BAIXO);
        assertEquals(1, repeticao.avancar(3f).size());

        repeticao.pressionar(0, ControleDeToque.CIMA);
        assertTrue(repeticao.pressionado(ControleDeToque.CIMA));
        assertFalse(repeticao.pressionado(ControleDeToque.BAIXO));
    }
}
