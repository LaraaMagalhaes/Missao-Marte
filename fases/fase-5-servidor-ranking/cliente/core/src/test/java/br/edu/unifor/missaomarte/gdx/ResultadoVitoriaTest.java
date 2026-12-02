package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.EstadoPartida;
import br.edu.unifor.missaomarte.application.ResumoPartida;
import br.edu.unifor.missaomarte.application.ranking.RegistroRanking;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ResultadoVitoriaTest {

    @Test
    @DisplayName("primeira vitória, com ranking vazio, não fala de recorde")
    void semRecordeAnterior() {
        ResultadoVitoria resultado = new ResultadoVitoria(vitoria(40), true, Optional.empty());

        assertTrue(resultado.mensagemRecorde().isEmpty());
    }

    @Test
    @DisplayName("pontuação acima do recorde anterior anuncia novo recorde")
    void novoRecorde() {
        ResultadoVitoria resultado = new ResultadoVitoria(vitoria(56), true, Optional.of(registro("Bia", 50)));

        assertEquals(Optional.of("Novo recorde absoluto do sistema!"), resultado.mensagemRecorde());
    }

    @Test
    @DisplayName("empate ou pontuação menor mostra quem ainda está na frente")
    void recordeASerBatido() {
        ResultadoVitoria empate = new ResultadoVitoria(vitoria(50), true, Optional.of(registro("Bia", 50)));

        assertEquals(Optional.of("Recorde a ser batido: 50 pontos (Bia)."), empate.mensagemRecorde());
    }

    private static ResumoPartida vitoria(int pontos) {
        return new ResumoPartida("Lara", Dificuldade.FACIL, pontos, 20, 4, 35, EstadoPartida.VITORIA);
    }

    private static RegistroRanking registro(String piloto, int pontos) {
        return new RegistroRanking(piloto, pontos, Dificuldade.MEDIO, 5, LocalDateTime.of(2026, 11, 30, 10, 0), 60);
    }
}
