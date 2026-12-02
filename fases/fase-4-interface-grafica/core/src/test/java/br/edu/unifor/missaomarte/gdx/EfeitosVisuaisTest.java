package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.gdx.EfeitosVisuais.Efeito;
import br.edu.unifor.missaomarte.gdx.EfeitosVisuais.Tipo;
import br.edu.unifor.missaomarte.gdx.EfeitosVisuais.Tom;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EfeitosVisuaisTest {

    private static final float DELTA = 0.0001f;

    private final EfeitosVisuais efeitos = new EfeitosVisuais();

    @Test
    @DisplayName("um texto nasce opaco, some aos poucos e é descartado ao fim da duração")
    void textoSomeAosPoucos() {
        efeitos.texto(10f, 20f, "+10", Tom.POSITIVO);
        Efeito novo = efeitos.ativos().get(0);
        assertEquals(Tipo.TEXTO_SUBINDO, novo.tipo());
        assertEquals(1f, novo.opacidade(), DELTA);

        efeitos.atualizar(EfeitosVisuais.DURACAO_TEXTO / 2f);
        assertEquals(0.5f, efeitos.ativos().get(0).opacidade(), DELTA);

        efeitos.atualizar(EfeitosVisuais.DURACAO_TEXTO);
        assertTrue(efeitos.ativos().isEmpty());
    }

    @Test
    @DisplayName("efeitos de durações diferentes expiram cada um no seu tempo")
    void duracoesIndependentes() {
        efeitos.faiscas(0f, 0f, Tom.NEGATIVO);
        efeitos.onda(0f, 0f, Tom.POSITIVO);

        efeitos.atualizar(EfeitosVisuais.DURACAO_FAISCAS + 0.01f);

        assertEquals(1, efeitos.ativos().size());
        assertEquals(Tipo.ONDA, efeitos.ativos().get(0).tipo());
    }

    @Test
    @DisplayName("o impacto faz a tela tremer e a nave piscar, e os dois param sozinhos")
    void impacto() {
        assertEquals(0f, efeitos.intensidadeTremor(), DELTA);
        assertTrue(efeitos.naveVisivel());

        efeitos.impacto();
        assertEquals(1f, efeitos.intensidadeTremor(), DELTA);

        boolean sumiuAlgumaVez = false;
        for (int i = 0; i < 20; i++) {
            efeitos.atualizar(0.02f);
            sumiuAlgumaVez |= !efeitos.naveVisivel();
        }
        assertTrue(sumiuAlgumaVez, "a nave pisca durante o efeito");

        efeitos.atualizar(5f);
        assertEquals(0f, efeitos.intensidadeTremor(), DELTA);
        assertTrue(efeitos.naveVisivel());
    }

    @Test
    @DisplayName("sem atualizar (pausa), nada envelhece; limpar remove tudo")
    void pausaELimpeza() {
        efeitos.texto(0f, 0f, "-5", Tom.NEGATIVO);
        efeitos.impacto();
        efeitos.atualizar(0f);
        assertEquals(0f, efeitos.ativos().get(0).progresso(), DELTA);

        efeitos.limpar();

        assertTrue(efeitos.ativos().isEmpty());
        assertFalse(efeitos.intensidadeTremor() > 0f);
    }
}
