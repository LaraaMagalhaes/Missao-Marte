package br.edu.unifor.missaomarte.gdx.toque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.Comando;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LayoutDeToqueTest {

    @Test
    @DisplayName("área contém o ponto, inclusive nas bordas; encostar não é sobrepor")
    void contemEBordas() {
        AreaDeToque area = new AreaDeToque(10f, 20f, 100f, 50f);

        assertTrue(area.contem(10f, 20f));
        assertTrue(area.contem(110f, 70f));
        assertTrue(area.contem(60f, 45f));
        assertFalse(area.contem(9.9f, 45f));
        assertFalse(area.contem(60f, 70.1f));
        assertFalse(area.sobrepoe(new AreaDeToque(110f, 20f, 50f, 50f)), "só encosta");
        assertTrue(area.sobrepoe(new AreaDeToque(109f, 20f, 50f, 50f)));
    }

    @ParameterizedTest(name = "mundo com {0} de largura")
    @ValueSource(floats = {1040f, 1067f, 1200f, 1333f, 1600f})
    void botoesDentroDaAreaESemSobreposicao(float larguraDoMundo) {
        LayoutDeToque layout = LayoutDeToque.para(larguraDoMundo).orElseThrow();
        Map<ControleDeToque, AreaDeToque> areas = layout.areas();

        assertEquals(ControleDeToque.values().length, areas.size(), "todos os controles têm lugar");
        List<AreaDeToque> lista = new ArrayList<>(areas.values());
        for (AreaDeToque area : lista) {
            assertTrue(area.x() >= LayoutDeToque.INICIO, "à direita da partida: " + area);
            assertTrue(area.x() + area.largura() <= larguraDoMundo, "dentro da tela: " + area);
            assertTrue(area.y() >= 0f && area.y() + area.altura() <= LayoutDeToque.ALTURA, "dentro da altura: " + area);
            assertTrue(Math.min(area.largura(), area.altura()) >= 60f, "grande o bastante para o dedo: " + area);
        }
        for (int i = 0; i < lista.size(); i++) {
            for (int j = i + 1; j < lista.size(); j++) {
                assertFalse(lista.get(i).sobrepoe(lista.get(j)), lista.get(i) + " x " + lista.get(j));
            }
        }
    }

    @Test
    @DisplayName("sem sobra à direita (4:3 e 16:10), não há layout: ficam os botões do painel")
    void semSobraSemLayout() {
        assertEquals(Optional.empty(), LayoutDeToque.para(800f));
        assertEquals(Optional.empty(), LayoutDeToque.para(960f));
        assertTrue(LayoutDeToque.para(800f + LayoutDeToque.SOBRA_MINIMA).isPresent());
    }

    @Test
    @DisplayName("o ponto no centro de cada botão devolve aquele controle; fora de todos, vazio")
    void controleEm() {
        LayoutDeToque layout = LayoutDeToque.para(1333f).orElseThrow();
        for (ControleDeToque controle : ControleDeToque.values()) {
            AreaDeToque area = layout.area(controle);
            assertEquals(Optional.of(controle), layout.controleEm(area.centroX(), area.centroY()), controle.name());
        }
        assertEquals(Optional.empty(), layout.controleEm(400f, 300f));
        AreaDeToque cima = layout.area(ControleDeToque.CIMA);
        assertEquals(Optional.empty(), layout.controleEm(cima.x() - 1f, cima.centroY()), "canto vazio da cruz");
    }

    @Test
    @DisplayName("cada botão vira o mesmo comando das teclas; Pausar e Som não são comandos; só setas repetem")
    void botaoEmComando() {
        assertEquals(Optional.of(Comando.CIMA), ControleDeToque.CIMA.comando());
        assertEquals(Optional.of(Comando.ESQUERDA), ControleDeToque.ESQUERDA.comando());
        assertEquals(Optional.of(Comando.EMBARCAR), ControleDeToque.EMBARCAR.comando());
        assertEquals(Optional.of(Comando.ABORTAR), ControleDeToque.ABORTAR.comando());
        assertEquals(Optional.empty(), ControleDeToque.PAUSAR.comando());
        assertEquals(Optional.empty(), ControleDeToque.SOM.comando());

        for (ControleDeToque controle : ControleDeToque.values()) {
            boolean seta = controle.comando().flatMap(Comando::direcao).isPresent();
            assertEquals(seta, controle.repete(), controle.name());
        }
    }
}
