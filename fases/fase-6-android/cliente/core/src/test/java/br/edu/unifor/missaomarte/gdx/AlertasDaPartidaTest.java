package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.Comando;
import br.edu.unifor.missaomarte.application.EstadoPartida;
import br.edu.unifor.missaomarte.application.Partida;
import br.edu.unifor.missaomarte.application.RelogioAjustavel;
import br.edu.unifor.missaomarte.domain.CenarioDeTeste;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import br.edu.unifor.missaomarte.domain.Missao;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AlertasDaPartidaTest {

    @Test
    @DisplayName("derrota com vidas sobrando é explicada como combustível esgotado (caso relatado pela equipe)")
    void derrotaPorPontosComVidas() {
        // Médio começa com 20 pontos: 10 movimentos e 2 colisões zeram o combustível com 1 vida.
        Missao missao = CenarioDeTeste.mapaDeRaio(3).asteroideEm(1, 0).professorEm(3, 3).criar();
        Partida partida = new Partida("Ana", Dificuldade.MEDIO, missao, RelogioAjustavel.em("2026-12-02T10:00:00Z"));
        partida.executar(Comando.DIREITA);  // colisão: 20 - 1 - 5 = 14, 2 vidas
        partida.executar(Comando.EMBARCAR); // ainda no asteroide: 14 - 5 = 9, 1 vida
        partida.executar(Comando.CIMA);     // sai do asteroide: 8
        for (int i = 0; i < 8 && !partida.estado().encerrada(); i++) {
            partida.executar(i % 2 == 0 ? Comando.ESQUERDA : Comando.DIREITA); // linha livre, sem perigos
        }

        assertEquals(EstadoPartida.DERROTA, partida.estado());
        assertEquals(1, missao.nave().vidas());
        assertEquals(Optional.of("O combustível acabou: os pontos chegaram a zero."),
                AlertasDaPartida.motivoDoFim(partida.estado(), missao.nave().vidas(), partida.pontuacao()));
    }

    @Test
    @DisplayName("derrota sem vidas, vitória e missão abortada têm a sua frase; em andamento, nenhuma")
    void outrosMotivos() {
        assertEquals(Optional.of("A nave foi destruída: as vidas acabaram."),
                AlertasDaPartida.motivoDoFim(EstadoPartida.DERROTA, 0, 12));
        assertTrue(AlertasDaPartida.motivoDoFim(EstadoPartida.VITORIA, 3, 40).isPresent());
        assertTrue(AlertasDaPartida.motivoDoFim(EstadoPartida.ABORTADA, 3, 40).isPresent());
        assertTrue(AlertasDaPartida.motivoDoFim(EstadoPartida.EM_ANDAMENTO, 3, 40).isEmpty());
    }

    @Test
    @DisplayName("o alerta de combustível aparece de 10 pontos para baixo, só durante a partida")
    void combustivelBaixo() {
        assertFalse(AlertasDaPartida.combustivelBaixo(EstadoPartida.EM_ANDAMENTO, 11));
        assertTrue(AlertasDaPartida.combustivelBaixo(EstadoPartida.EM_ANDAMENTO, 10));
        assertTrue(AlertasDaPartida.combustivelBaixo(EstadoPartida.EM_ANDAMENTO, 1));
        assertFalse(AlertasDaPartida.combustivelBaixo(EstadoPartida.DERROTA, 5));
    }

    @Test
    @DisplayName("todas as frases podem ser desenhadas pela fonte padrão")
    void frasesDesenhaveis() {
        for (EstadoPartida estado : EstadoPartida.values()) {
            for (int vidas : new int[] {0, 2}) {
                AlertasDaPartida.motivoDoFim(estado, vidas, 0)
                        .ifPresent(frase -> assertEquals("", GlifosFontePadrao.ausentes(frase), frase));
            }
        }
    }
}
