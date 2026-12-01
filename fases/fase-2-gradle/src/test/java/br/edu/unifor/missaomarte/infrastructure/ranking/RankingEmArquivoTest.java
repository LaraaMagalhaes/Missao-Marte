package br.edu.unifor.missaomarte.infrastructure.ranking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.EstadoPartida;
import br.edu.unifor.missaomarte.application.RelogioAjustavel;
import br.edu.unifor.missaomarte.application.ResumoPartida;
import br.edu.unifor.missaomarte.application.ranking.RegistroRanking;
import br.edu.unifor.missaomarte.application.ranking.ServicoRanking;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Regra do ranking e gravação em arquivo funcionando juntas, como no jogo:
 * o serviço decide quem entra e o repositório JSON guarda em disco.
 */
class RankingEmArquivoTest {

    @TempDir
    Path pasta;

    private final RelogioAjustavel relogio = RelogioAjustavel.em("2026-11-21T10:00:00Z");

    @Test
    @DisplayName("o arquivo guarda só o Top 5, em ordem decrescente, e sobrevive a uma nova sessão")
    void topCincoPersistido() {
        Path arquivo = pasta.resolve("ranking.json");
        ServicoRanking primeiraSessao = servico(arquivo);

        for (int pontos : new int[] {12, 47, 30, 8, 25, 39}) {
            primeiraSessao.registrar(vitoria("P" + pontos, pontos));
        }

        assertTrue(Files.exists(arquivo));
        // Outra instância lendo o mesmo arquivo simula fechar e abrir o jogo.
        ServicoRanking novaSessao = servico(arquivo);
        assertEquals(List.of(47, 39, 30, 25, 12), pontuacoes(novaSessao));
        assertEquals(5, new RepositorioRankingJson(arquivo).carregar().size());
    }

    @Test
    @DisplayName("derrota não cria o arquivo de ranking")
    void derrotaNaoGrava() {
        Path arquivo = pasta.resolve("ranking.json");

        boolean entrou = servico(arquivo).registrar(new ResumoPartida(
                "Ana", Dificuldade.FACIL, 15, 9, 2, 40, EstadoPartida.DERROTA));

        assertFalse(entrou);
        assertFalse(Files.exists(arquivo));
    }

    private ServicoRanking servico(Path arquivo) {
        return new ServicoRanking(new RepositorioRankingJson(arquivo), relogio);
    }

    private static ResumoPartida vitoria(String piloto, int pontos) {
        return new ResumoPartida(piloto, Dificuldade.DIFICIL, pontos, 20, 5, 90, EstadoPartida.VITORIA);
    }

    private static List<Integer> pontuacoes(ServicoRanking servico) {
        return servico.listar().stream().map(RegistroRanking::pontuacao).collect(Collectors.toList());
    }
}
