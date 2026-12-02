package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.edu.unifor.missaomarte.gdx.FolhaDeSprites.Recorte;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FolhaDeSpritesTest {

    @Test
    @DisplayName("grade exata: o professor tem 6 quadros de 64 x 64, lidos linha a linha")
    void gradeExata() {
        FolhaDeSprites professor = FolhaDeSprites.grade(192, 128, 3, 2);

        assertEquals(6, professor.quantidade());
        assertEquals(new Recorte(0, 0, 64, 64), professor.quadro(0));
        assertEquals(new Recorte(128, 0, 64, 64), professor.quadro(2));
        assertEquals(new Recorte(0, 64, 64, 64), professor.quadro(3));
    }

    @Test
    @DisplayName("grade que não divide exatamente cobre a imagem inteira, sem sobrepor quadros")
    void gradeInexata() {
        FolhaDeSprites engenheiro = FolhaDeSprites.grade(2528, 1686, 3, 2);

        int larguraTotal = 0;
        for (int i = 0; i < 3; i++) {
            Recorte quadro = engenheiro.quadro(i);
            assertEquals(larguraTotal, quadro.x(), "quadro " + i + " começa onde o anterior termina");
            larguraTotal += quadro.largura();
        }
        assertEquals(2528, larguraTotal);
        assertEquals(1686, engenheiro.quadro(0).altura() + engenheiro.quadro(3).altura());
    }

    @Test
    @DisplayName("imagem única é uma grade 1 x 1 do tamanho da imagem")
    void unica() {
        assertEquals(new Recorte(0, 0, 89, 96), FolhaDeSprites.unica(89, 96).quadro(0));
    }

    @Test
    @DisplayName("recortes livres mantêm a ordem e não podem sair da imagem")
    void recortesLivres() {
        FolhaDeSprites barra = FolhaDeSprites.recortes(161, 79,
                new Recorte(4, 0, 22, 70), new Recorte(68, 0, 22, 70), new Recorte(132, 0, 22, 70));

        assertEquals(3, barra.quantidade());
        assertEquals(68, barra.quadro(1).x());
        assertThrows(IllegalArgumentException.class,
                () -> FolhaDeSprites.recortes(161, 79, new Recorte(150, 0, 22, 70)));
    }

    @Test
    @DisplayName("grade sem colunas ou recorte vazio são recusados")
    void entradasInvalidas() {
        assertThrows(IllegalArgumentException.class, () -> FolhaDeSprites.grade(100, 100, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Recorte(0, 0, 0, 10));
    }
}
