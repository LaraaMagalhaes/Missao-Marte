package br.edu.unifor.missaomarte.infrastructure.ranking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.ranking.RankingIndisponivelException;
import br.edu.unifor.missaomarte.application.ranking.RegistroRanking;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RepositorioRankingJsonTest {

    @TempDir
    Path pasta;

    @Test
    @DisplayName("sem arquivo, o ranking começa vazio")
    void arquivoInexistente() {
        RepositorioRankingJson repositorio = new RepositorioRankingJson(pasta.resolve("ranking.json"));

        assertTrue(repositorio.carregar().isEmpty());
    }

    @Test
    @DisplayName("grava e lê de volta, inclusive nomes com aspas, vírgulas e acentos")
    void idaEVolta() {
        RepositorioRankingJson repositorio = new RepositorioRankingJson(pasta.resolve("ranking.json"));
        List<RegistroRanking> registros = List.of(
                registro("João \"Foguete\", o 1º", 48, Dificuldade.DIFICIL),
                registro("Ana\\Bia {teste}", 30, Dificuldade.FACIL));

        repositorio.salvar(registros);

        assertEquals(registros, repositorio.carregar());
    }

    @Test
    @DisplayName("lê o ranking.json no formato gravado pela versão original")
    void compativelComAFaseZero() throws IOException {
        Path arquivo = pasta.resolve("ranking.json");
        Files.writeString(arquivo, "[{\"name\":\"Lara\",\"score\":37,\"dificuldade\":\"DIFICIL\","
                + "\"passageirosColetados\":5,\"dataHora\":\"2026-11-10 20:15:03\",\"tempoJogo\":95}]",
                StandardCharsets.UTF_8);

        RegistroRanking registro = new RepositorioRankingJson(arquivo).carregar().get(0);

        assertEquals("Lara", registro.piloto());
        assertEquals(37, registro.pontuacao());
        assertEquals(Dificuldade.DIFICIL, registro.dificuldade());
        assertEquals(5, registro.passageirosResgatados());
        assertEquals(LocalDateTime.of(2026, 11, 10, 20, 15, 3), registro.dataHora());
        assertEquals(95, registro.duracaoSegundos());
    }

    @Test
    @DisplayName("ignora registros sem nome ou sem pontuação")
    void ignoraRegistrosIncompletos() throws IOException {
        Path arquivo = pasta.resolve("ranking.json");
        Files.writeString(arquivo, "[{\"score\":10,\"dataHora\":\"2026-11-10 20:15:03\"},"
                + "{\"name\":\"Sem pontos\",\"dataHora\":\"2026-11-10 20:15:03\"},"
                + "{\"name\":\"Ok\",\"score\":5,\"dataHora\":\"2026-11-10 20:15:03\"}]", StandardCharsets.UTF_8);

        List<RegistroRanking> registros = new RepositorioRankingJson(arquivo).carregar();

        assertEquals(1, registros.size());
        assertEquals("Ok", registros.get(0).piloto());
    }

    @Test
    @DisplayName("arquivo corrompido gera RankingIndisponivelException")
    void arquivoCorrompido() throws IOException {
        Path arquivo = pasta.resolve("ranking.json");
        Files.writeString(arquivo, "[{\"name\":\"Ana\", ", StandardCharsets.UTF_8);

        assertThrows(RankingIndisponivelException.class, () -> new RepositorioRankingJson(arquivo).carregar());
    }

    @Test
    @DisplayName("limpar apaga o arquivo e não deixa temporários para trás")
    void limpar() throws IOException {
        Path arquivo = pasta.resolve("dados").resolve("ranking.json");
        RepositorioRankingJson repositorio = new RepositorioRankingJson(arquivo);
        repositorio.salvar(List.of(registro("Ana", 10, Dificuldade.MEDIO)));
        assertTrue(Files.exists(arquivo));

        repositorio.limpar();

        assertFalse(Files.exists(arquivo));
        try (Stream<Path> restantes = Files.list(arquivo.getParent())) {
            assertEquals(0, restantes.count());
        }
    }

    private static RegistroRanking registro(String piloto, int pontuacao, Dificuldade dificuldade) {
        return new RegistroRanking(piloto, pontuacao, dificuldade, 4, LocalDateTime.of(2026, 11, 19, 10, 0, 0), 77);
    }
}
