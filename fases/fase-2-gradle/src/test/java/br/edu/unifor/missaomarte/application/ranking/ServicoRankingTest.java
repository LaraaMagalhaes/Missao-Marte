package br.edu.unifor.missaomarte.application.ranking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.EstadoPartida;
import br.edu.unifor.missaomarte.application.RelogioAjustavel;
import br.edu.unifor.missaomarte.application.ResumoPartida;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ServicoRankingTest {

    private final RepositorioRankingEmMemoria repositorio = new RepositorioRankingEmMemoria();
    private final RelogioAjustavel relogio = RelogioAjustavel.em("2026-11-19T15:30:45.700Z");
    private final ServicoRanking servico = new ServicoRanking(repositorio, relogio);

    @Test
    @DisplayName("derrota e partida abortada não entram no ranking")
    void somenteVitorias() {
        assertFalse(servico.registrar(resumo("Ana", 50, EstadoPartida.DERROTA)));
        assertFalse(servico.registrar(resumo("Ana", 50, EstadoPartida.ABORTADA)));
        assertTrue(servico.listar().isEmpty());
    }

    @Test
    @DisplayName("uma vitória é gravada com a data do relógio, sem frações de segundo")
    void registraVitoria() {
        assertTrue(servico.registrar(resumo("Ana", 42, EstadoPartida.VITORIA)));

        RegistroRanking registro = servico.listar().get(0);
        assertEquals("Ana", registro.piloto());
        assertEquals(42, registro.pontuacao());
        assertEquals(LocalDateTime.of(2026, 11, 19, 15, 30, 45), registro.dataHora());
    }

    @Test
    @DisplayName("mantém só os 5 melhores, em ordem decrescente")
    void topCinco() {
        for (int pontos : new int[] {10, 60, 30, 50, 20, 40}) {
            servico.registrar(resumo("P" + pontos, pontos, EstadoPartida.VITORIA));
        }

        assertEquals(List.of(60, 50, 40, 30, 20), pontuacoes());
        assertEquals(5, repositorio.carregar().size());
    }

    @Test
    @DisplayName("com o ranking cheio, só entra quem supera o 5º colocado")
    void precisaSuperarOQuinto() {
        for (int pontos : new int[] {50, 40, 30, 20, 10}) {
            servico.registrar(resumo("P" + pontos, pontos, EstadoPartida.VITORIA));
        }

        assertFalse(servico.qualifica(10));
        assertFalse(servico.registrar(resumo("Empate", 10, EstadoPartida.VITORIA)));
        assertTrue(servico.registrar(resumo("Novo", 11, EstadoPartida.VITORIA)));
        assertEquals(List.of(50, 40, 30, 20, 11), pontuacoes());
    }

    @Test
    @DisplayName("no empate, quem entrou primeiro fica à frente")
    void empateMantemOrdemDeChegada() {
        servico.registrar(resumo("Primeira", 30, EstadoPartida.VITORIA));
        servico.registrar(resumo("Segunda", 30, EstadoPartida.VITORIA));

        List<String> pilotos = servico.listar().stream().map(RegistroRanking::piloto).collect(Collectors.toList());

        assertEquals(List.of("Primeira", "Segunda"), pilotos);
    }

    @Test
    @DisplayName("recorde é a maior pontuação; limpar esvazia o ranking")
    void recordeELimpeza() {
        assertTrue(servico.recorde().isEmpty());
        servico.registrar(resumo("Ana", 30, EstadoPartida.VITORIA));
        servico.registrar(resumo("Bia", 45, EstadoPartida.VITORIA));

        assertEquals("Bia", servico.recorde().orElseThrow().piloto());

        servico.limpar();
        assertTrue(servico.listar().isEmpty());
    }

    private List<Integer> pontuacoes() {
        return servico.listar().stream().map(RegistroRanking::pontuacao).collect(Collectors.toList());
    }

    private static ResumoPartida resumo(String piloto, int pontuacao, EstadoPartida estado) {
        return new ResumoPartida(piloto, Dificuldade.MEDIO, pontuacao, 10, 5, 60, estado);
    }
}
