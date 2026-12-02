package br.edu.unifor.missaomarte.console;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.MissaoFactory;
import br.edu.unifor.missaomarte.application.RelogioAjustavel;
import br.edu.unifor.missaomarte.application.ranking.RegistroRanking;
import br.edu.unifor.missaomarte.application.ranking.RepositorioRankingEmMemoria;
import br.edu.unifor.missaomarte.application.ranking.ServicoRanking;
import br.edu.unifor.missaomarte.domain.CenarioDeTeste;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import br.edu.unifor.missaomarte.domain.Mapa;
import br.edu.unifor.missaomarte.domain.Missao;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.function.Supplier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Sessões completas pelo console, com entrada roteirizada e cenário fixo. */
class JogoConsoleTest {

    private final RelogioAjustavel relogio = RelogioAjustavel.em("2026-11-19T12:00:00Z");
    private final RepositorioRankingEmMemoria repositorio = new RepositorioRankingEmMemoria();

    // Professor a uma casa à direita da plataforma: "d", "c", "a" vence a partida.
    private final Supplier<Missao> cenarioCurto = () -> CenarioDeTeste.mapaDeRaio(2).professorEm(1, 0).criar();

    @Test
    @DisplayName("menu: ranking vazio, opção inválida e saída")
    void menu() {
        String saida = jogar(new MissaoFactory(new Random(1)), "2", "9", "4");

        assertTrue(saida.contains("Nenhum registro encontrado. Seja o primeiro a jogar!"));
        assertTrue(saida.contains("Opção inválida. Tente novamente."));
        assertTrue(saida.endsWith("Obrigado por jogar a Missão Marte Unifor!" + System.lineSeparator()));
    }

    @Test
    @DisplayName("fim da entrada no menu encerra o jogo com aviso")
    void fimDaEntradaNoMenu() {
        String saida = jogar(new MissaoFactory(new Random(1)));

        assertTrue(saida.contains("Entrada encerrada. Obrigado por jogar!"));
    }

    @Test
    @DisplayName("vitória mostra estatísticas, entra no ranking e aparece na consulta")
    void vitoriaCompleta() {
        String saida = jogar(new FabricaFixa(cenarioCurto),
                "1", "Ana", "facil", "3", "", "d", "c", "a", "2", "4");

        assertTrue(saida.contains("Passageiro Prof. 0 embarcado com sucesso! +10 pontos!"));
        assertTrue(saida.contains("A bordo: 1/5 | Entregues: 0/1 | Restantes: 0"));
        assertTrue(saida.contains("Plataforma alcançada! 1 passageiro(s) desembarcado(s) em segurança."));
        assertTrue(saida.contains("🚀 DECOLAGEM AUTORIZADA! Nave acoplada à plataforma em (0,0)."));
        assertTrue(saida.contains(" - Pontuação Final: 38 pontos"));
        assertTrue(saida.contains(" - Movimentos Efetuados: 2"));
        assertTrue(saida.contains("Parabéns! Você entrou para o Top 5 de pilotos!"));
        assertTrue(saida.contains("1. Ana - 38 pts | Dificuldade: Fácil | Coletados: 1 | Tempo: 0s | 2026-11-19 12:00:00"));
        assertEquals(1, repositorio.carregar().size());
    }

    @Test
    @DisplayName("vitória abaixo do recorde informa quem ainda está na frente")
    void recordeAtual() {
        repositorio.salvar(List.of(new RegistroRanking("Bia", 50, Dificuldade.DIFICIL, 5,
                LocalDateTime.of(2026, 11, 18, 9, 0), 120)));

        String saida = jogar(new FabricaFixa(cenarioCurto), "1", "Ana", "facil", "3", "", "d", "c", "a", "4");

        assertTrue(saida.contains(" - Recorde atual a ser batido: 50 pontos (Piloto: Bia)"));
    }

    @Test
    @DisplayName("comando inválido não gasta turno e 'q' aborta a partida")
    void comandoInvalidoEAbortar() {
        String saida = jogar(new FabricaFixa(cenarioCurto), "1", "", "", "", "", "x", "q");

        assertTrue(saida.contains("Entrada inválida, usando tamanho padrão (5)."));
        assertTrue(saida.contains("Iniciando missão na dificuldade Médio..."));
        assertTrue(saida.contains("Piloto: Piloto Anônimo"));
        assertTrue(saida.contains("Comando inválido."));
        assertTrue(saida.contains("Missão abortada pelo piloto."));
        assertTrue(repositorio.carregar().isEmpty());
    }

    @Test
    @DisplayName("fim da entrada durante a partida aborta a missão")
    void fimDaEntradaNaPartida() {
        String saida = jogar(new FabricaFixa(cenarioCurto), "1", "Ana", "facil", "3", "", "d");

        assertTrue(saida.contains("Entrada encerrada. Missão abortada."));
    }

    @Test
    @DisplayName("mapa pequeno demais é ampliado em vez de travar o jogo")
    void mapaPequenoDemais() {
        String saida = jogar(new MissaoFactory(new Random(5)), "1", "Ana", "dificil", "1", "", "q", "4");

        assertTrue(saida.contains("Mapa pequeno demais para a dificuldade Difícil; usando tamanho 2."));
        assertTrue(saida.contains("Missão abortada pelo piloto."));
    }

    @Test
    @DisplayName("resetar o ranking pede confirmação")
    void resetarRanking() {
        repositorio.salvar(List.of(new RegistroRanking("Bia", 50, Dificuldade.DIFICIL, 5,
                LocalDateTime.of(2026, 11, 18, 9, 0), 120)));

        String saida = jogar(new MissaoFactory(new Random(1)), "3", "n", "3", "sim", "4");

        assertTrue(saida.contains("Operação cancelada."));
        assertTrue(saida.contains("Ranking resetado com sucesso!"));
        assertTrue(repositorio.carregar().isEmpty());
    }

    private String jogar(MissaoFactory fabrica, String... linhas) {
        String entrada = linhas.length == 0 ? "" : String.join("\n", linhas) + "\n";
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream saida = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        Terminal terminal = new Terminal(
                new Scanner(new ByteArrayInputStream(entrada.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8),
                saida);

        new JogoConsole(terminal, fabrica, new ServicoRanking(repositorio, relogio), relogio).executar();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private static final class FabricaFixa extends MissaoFactory {

        private final Supplier<Missao> cenario;

        FabricaFixa(Supplier<Missao> cenario) {
            super(new Random(0));
            this.cenario = cenario;
        }

        @Override
        public Missao criar(Dificuldade dificuldade, Mapa mapa) {
            return cenario.get();
        }
    }
}
