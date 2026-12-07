package br.edu.unifor.missaomarte.gdx.toque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.Comando;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LayoutDeToqueTest {

    private static final List<ControleDeToque> SETAS = List.of(
            ControleDeToque.CIMA, ControleDeToque.BAIXO, ControleDeToque.ESQUERDA, ControleDeToque.DIREITA);
    private static final List<ControleDeToque> ACOES = List.of(
            ControleDeToque.EMBARCAR, ControleDeToque.ABORTAR, ControleDeToque.PAUSAR);

    @Test
    @DisplayName("área contém o ponto, inclusive nas bordas; encostar não é sobrepor")
    void contemEBordas() {
        AreaDeToque area = new AreaDeToque(10f, 20f, 100f, 50f);

        assertTrue(area.contem(10f, 20f));
        assertTrue(area.contem(110f, 70f));
        assertFalse(area.contem(9.9f, 45f));
        assertFalse(area.sobrepoe(new AreaDeToque(110f, 20f, 50f, 50f)), "só encosta");
        assertTrue(area.sobrepoe(new AreaDeToque(109f, 20f, 50f, 50f)));
    }

    @ParameterizedTest(name = "mundo com {0} de largura")
    @ValueSource(floats = {1200f, 1260f, 1333f, 1500f})
    void direcionalAEsquerdaAcoesADireitaSemSobreposicao(float larguraDoMundo) {
        LayoutDeToque layout = LayoutDeToque.para(larguraDoMundo).orElseThrow();
        float lado = (larguraDoMundo - LayoutDeToque.CONTEUDO) / 2f;

        assertEquals(ControleDeToque.values().length, layout.areas().size(), "todos os controles têm lugar");
        for (ControleDeToque seta : SETAS) {
            AreaDeToque area = layout.area(seta);
            assertTrue(area.x() >= -lado && area.x() + area.largura() <= 0f, "seta na sobra da esquerda: " + area);
        }
        for (ControleDeToque acao : ACOES) {
            AreaDeToque area = layout.area(acao);
            assertTrue(area.x() >= LayoutDeToque.CONTEUDO && area.x() + area.largura() <= LayoutDeToque.CONTEUDO + lado,
                    "ação na sobra da direita: " + area);
        }
        for (AreaDeToque area : layout.areas().values()) {
            assertTrue(area.y() >= 0f && area.y() + area.altura() <= LayoutDeToque.ALTURA, "dentro da altura: " + area);
            assertTrue(area.largura() >= 40f, "grande o bastante para o dedo: " + area);
        }
        List<ControleDeToque> todos = List.of(ControleDeToque.values());
        for (int i = 0; i < todos.size(); i++) {
            for (int j = i + 1; j < todos.size(); j++) {
                assertFalse(sobrepoem(layout, todos.get(i), todos.get(j)), todos.get(i) + " x " + todos.get(j));
            }
        }
    }

    @Test
    @DisplayName("estilo controle de celular: Embarcar é o maior e o mais baixo; Abortar na diagonal; Pausar acima")
    void formatoDeControle() {
        LayoutDeToque layout = LayoutDeToque.para(1333f).orElseThrow();
        AreaDeToque embarcar = layout.area(ControleDeToque.EMBARCAR);
        AreaDeToque abortar = layout.area(ControleDeToque.ABORTAR);
        AreaDeToque pausar = layout.area(ControleDeToque.PAUSAR);

        assertTrue(embarcar.largura() > abortar.largura() && abortar.largura() > pausar.largura());
        assertTrue(abortar.centroX() < embarcar.centroX() && abortar.centroY() > embarcar.centroY(), "diagonal");
        assertTrue(pausar.centroY() > abortar.centroY(), "Pausar longe do polegar");
        assertTrue(layout.area(ControleDeToque.CIMA).y() > layout.area(ControleDeToque.BAIXO).y());
        assertEquals(layout.area(ControleDeToque.CIMA).centroX(), layout.area(ControleDeToque.BAIXO).centroX(), 0.001f);
    }

    @Test
    @DisplayName("telas menos largas (16:9, 4:3) não têm layout: ficam os botões do painel")
    void semSobraSemLayout() {
        assertEquals(Optional.empty(), LayoutDeToque.para(800f));
        assertEquals(Optional.empty(), LayoutDeToque.para(1067f));
        assertTrue(LayoutDeToque.para(LayoutDeToque.CONTEUDO + 2 * LayoutDeToque.LADO_MINIMO).isPresent());
    }

    @Test
    @DisplayName("o centro de cada botão devolve o controle; nos redondos, o canto do quadrado não conta")
    void controleEm() {
        LayoutDeToque layout = LayoutDeToque.para(1333f).orElseThrow();
        for (ControleDeToque controle : ControleDeToque.values()) {
            AreaDeToque area = layout.area(controle);
            assertEquals(Optional.of(controle), layout.controleEm(area.centroX(), area.centroY()), controle.name());
        }
        AreaDeToque embarcar = layout.area(ControleDeToque.EMBARCAR);
        assertEquals(Optional.empty(), layout.controleEm(embarcar.x() + 1f, embarcar.y() + 1f), "canto fora do círculo");
        assertEquals(Optional.empty(), layout.controleEm(layout.centroDoDirecionalX(), layout.centroDoDirecionalY()),
                "miolo da cruz não é botão");
        assertEquals(Optional.empty(), layout.controleEm(400f, 300f), "o mapa não é controle");
    }

    @Test
    @DisplayName("cada botão vira o mesmo comando das teclas; Pausar não é comando; só setas repetem; não há botão de som")
    void botaoEmComando() {
        assertEquals(Optional.of(Comando.CIMA), ControleDeToque.CIMA.comando());
        assertEquals(Optional.of(Comando.EMBARCAR), ControleDeToque.EMBARCAR.comando());
        assertEquals(Optional.of(Comando.ABORTAR), ControleDeToque.ABORTAR.comando());
        assertEquals(Optional.empty(), ControleDeToque.PAUSAR.comando());
        assertEquals(7, ControleDeToque.values().length);

        for (ControleDeToque controle : ControleDeToque.values()) {
            boolean seta = controle.comando().flatMap(Comando::direcao).isPresent();
            assertEquals(seta, controle.repete(), controle.name());
            assertEquals(!seta, controle.redondo(), controle.name());
        }
    }

    /** Botões redondos se comparam como círculos; os demais, como retângulos. */
    private static boolean sobrepoem(LayoutDeToque layout, ControleDeToque a, ControleDeToque b) {
        AreaDeToque x = layout.area(a);
        AreaDeToque y = layout.area(b);
        if (a.redondo() && b.redondo()) {
            double distancia = Math.hypot(x.centroX() - y.centroX(), x.centroY() - y.centroY());
            return distancia < (x.largura() + y.largura()) / 2f;
        }
        return x.sobrepoe(y);
    }
}
