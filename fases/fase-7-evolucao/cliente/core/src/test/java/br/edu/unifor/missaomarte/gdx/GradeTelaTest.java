package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.domain.Direcao;
import br.edu.unifor.missaomarte.domain.Mapa;
import br.edu.unifor.missaomarte.domain.Posicao;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GradeTelaTest {

    private static final float DELTA = 0.0001f;

    // Mapa de raio 5 (11 x 11) numa área quadrada de 440: cada célula tem 40 unidades.
    private final GradeTela grade = new GradeTela(new Mapa(5), 0f, 0f, 440f, 440f);

    @Test
    @DisplayName("x cresce para a direita, a partir da borda esquerda da área")
    void eixoX() {
        assertEquals(40f, grade.celula(), DELTA);
        assertEquals(0f, grade.cantoX(-5), DELTA);
        assertEquals(200f, grade.cantoX(0), DELTA);
        assertEquals(400f, grade.cantoX(5), DELTA);
    }

    @Test
    @DisplayName("y do jogo é invertido: a linha -5 fica no alto da tela e a linha 5 embaixo")
    void eixoYInvertido() {
        assertEquals(400f, grade.cantoY(-5), DELTA);
        assertEquals(200f, grade.cantoY(0), DELTA);
        assertEquals(0f, grade.cantoY(5), DELTA);
    }

    @Test
    @DisplayName("o comando CIMA (y - 1) leva a nave para cima na tela")
    void cimaSobeNaTela() {
        Posicao origem = Posicao.ORIGEM;
        Posicao acima = origem.deslocar(Direcao.CIMA);

        assertTrue(grade.centroY(acima.y()) > grade.centroY(origem.y()));
        assertEquals(grade.centroX(origem.x()), grade.centroX(acima.x()), DELTA);
    }

    @Test
    @DisplayName("o centro fica a meia célula do canto")
    void centroDaCelula() {
        assertEquals(220f, grade.centroX(0), DELTA);
        assertEquals(220f, grade.centroY(0), DELTA);
    }

    @Test
    @DisplayName("em área retangular a grade é quadrada e fica centralizada")
    void centralizaNaAreaRetangular() {
        GradeTela larga = new GradeTela(new Mapa(2), 100f, 50f, 600f, 300f);

        assertEquals(60f, larga.celula(), DELTA);          // 300 / 5 colunas
        assertEquals(300f, larga.lado(), DELTA);
        assertEquals(100f + 150f, larga.origemX(), DELTA); // sobra 300 na largura, metade de cada lado
        assertEquals(50f, larga.origemY(), DELTA);
    }

    @Test
    @DisplayName("um ponto da tela volta para a célula que o contém")
    void pontoParaCelula() {
        for (int y = -5; y <= 5; y++) {
            for (int x = -5; x <= 5; x++) {
                Optional<Posicao> encontrada = grade.posicaoEm(grade.centroX(x), grade.centroY(y));
                assertEquals(Optional.of(new Posicao(x, y)), encontrada);
            }
        }
        assertEquals(Optional.of(new Posicao(-5, 5)), grade.posicaoEm(0f, 0f));
    }

    @Test
    @DisplayName("ponto fora da grade não corresponde a nenhuma célula")
    void pontoFora() {
        assertTrue(grade.posicaoEm(-1f, 10f).isEmpty());
        assertTrue(grade.posicaoEm(10f, 440f).isEmpty());
        assertTrue(grade.posicaoEm(440f, 10f).isEmpty());
    }

    @Test
    @DisplayName("área sem tamanho é recusada")
    void areaInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new GradeTela(new Mapa(3), 0f, 0f, 0f, 100f));
    }
}
