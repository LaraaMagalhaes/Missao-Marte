package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.Partida;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import br.edu.unifor.missaomarte.domain.TipoElemento;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GuiaDoJogoTest {

    private final GuiaDoJogo guia = new GuiaDoJogo(new MapeadorTeclas());

    @Test
    @DisplayName("cada dificuldade aparece com os números da tabela Dificuldade")
    void dificuldades() {
        List<String> linhas = guia.dificuldades().linhas();

        assertEquals(Dificuldade.values().length + 1, linhas.size()); // + a linha do patrulheiro (Fase 7)
        assertEquals("Fácil: 30 pontos, 4 passageiros, nave para 4, 1 asteroide(s), 1 inimigo(s).", linhas.get(0));
        assertEquals("Difícil: 45 pontos, 5 passageiros, nave para 2, 3 asteroide(s), 4 inimigo(s).", linhas.get(2));
        assertEquals("No Difícil, 1 inimigo é patrulheiro (alaranjado): só anda na horizontal.", linhas.get(3));
    }

    @Test
    @DisplayName("pontuação usa os valores reais dos passageiros e a penalidade da Partida")
    void pontuacao() {
        String texto = guia.pontuacao().texto();

        assertTrue(texto.contains("Professor +10, Engenheiro +15, Astronauta +20"));
        assertTrue(texto.contains("-" + Partida.PENALIDADE_COLISAO + " pontos"));
    }

    @Test
    @DisplayName("os controles são os do MapeadorTeclas e os símbolos cobrem todos os tipos")
    void controlesESimbolos() {
        assertTrue(guia.controles().texto().contains("P: pausar"));
        String simbolos = guia.simbolos().texto();
        for (TipoElemento tipo : TipoElemento.values()) {
            assertTrue(simbolos.contains(AparenciaElemento.simbolo(tipo) + " " + tipo.rotulo()));
        }
    }

    @Test
    @DisplayName("todo o texto do guia pode ser desenhado pela fonte padrão")
    void textoDesenhavel() {
        for (GuiaDoJogo.Secao secao : List.of(guia.objetivo(), guia.pontuacao(), guia.dificuldades(),
                guia.simbolos(), guia.controles(), guia.ranking())) {
            assertEquals("", GlifosFontePadrao.ausentes(secao.titulo() + secao.texto()), secao.titulo());
        }
    }
}
