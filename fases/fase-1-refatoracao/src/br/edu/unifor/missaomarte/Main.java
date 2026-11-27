package br.edu.unifor.missaomarte;

import br.edu.unifor.missaomarte.application.MissaoFactory;
import br.edu.unifor.missaomarte.application.ranking.RepositorioRanking;
import br.edu.unifor.missaomarte.application.ranking.ServicoRanking;
import br.edu.unifor.missaomarte.console.JogoConsole;
import br.edu.unifor.missaomarte.console.Terminal;
import br.edu.unifor.missaomarte.infrastructure.ranking.RepositorioRankingJson;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Random;
import java.util.Scanner;

/**
 * Ponto de entrada: escolhe as implementações concretas e liga as partes.
 * Nenhuma regra do jogo fica aqui.
 *
 * <p>Propriedades opcionais: {@code -Dmissaomarte.semente=42} repete o mesmo cenário
 * e {@code -Dmissaomarte.ranking=caminho/ranking.json} muda o arquivo do ranking.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Clock relogio = Clock.systemDefaultZone();
        Long semente = Long.getLong("missaomarte.semente");
        Random random = semente == null ? new Random() : new Random(semente);
        Path arquivoRanking = Path.of(System.getProperty("missaomarte.ranking", "ranking.json"));

        RepositorioRanking repositorio = new RepositorioRankingJson(arquivoRanking);
        ServicoRanking ranking = new ServicoRanking(repositorio, relogio);
        MissaoFactory fabrica = new MissaoFactory(random);
        Terminal terminal = new Terminal(new Scanner(System.in), System.out);

        new JogoConsole(terminal, fabrica, ranking, relogio).executar();
    }
}
