package br.edu.unifor.missaomarte.application.ranking;

import br.edu.unifor.missaomarte.application.ResumoPartida;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Regras do ranking local: só vitórias entram, mantém o Top 5 em ordem decrescente
 * e, no empate, quem chegou primeiro fica à frente.
 */
public class ServicoRanking {

    public static final int LIMITE = 5;

    private static final Comparator<RegistroRanking> MAIOR_PONTUACAO_PRIMEIRO =
            Comparator.comparingInt(RegistroRanking::pontuacao).reversed();

    private final RepositorioRanking repositorio;
    private final Clock relogio;

    public ServicoRanking(RepositorioRanking repositorio, Clock relogio) {
        this.repositorio = Objects.requireNonNull(repositorio, "repositorio");
        this.relogio = Objects.requireNonNull(relogio, "relogio");
    }

    public List<RegistroRanking> listar() {
        List<RegistroRanking> registros = new ArrayList<>(repositorio.carregar());
        registros.sort(MAIOR_PONTUACAO_PRIMEIRO);
        return List.copyOf(registros.subList(0, Math.min(LIMITE, registros.size())));
    }

    public Optional<RegistroRanking> recorde() {
        return listar().stream().findFirst();
    }

    public boolean qualifica(int pontuacao) {
        return qualifica(pontuacao, listar());
    }

    /** Grava a partida se ela for uma vitória com pontuação suficiente. Devolve true se entrou no Top 5. */
    public boolean registrar(ResumoPartida resumo) {
        Objects.requireNonNull(resumo, "resumo");
        List<RegistroRanking> atuais = listar();
        if (!resumo.vitoria() || !qualifica(resumo.pontuacao(), atuais)) {
            return false;
        }

        List<RegistroRanking> registros = new ArrayList<>(atuais);
        registros.add(new RegistroRanking(
                resumo.piloto(),
                resumo.pontuacao(),
                resumo.dificuldade(),
                resumo.passageirosResgatados(),
                LocalDateTime.now(relogio).truncatedTo(ChronoUnit.SECONDS),
                resumo.duracaoSegundos()));
        registros.sort(MAIOR_PONTUACAO_PRIMEIRO);
        repositorio.salvar(List.copyOf(registros.subList(0, Math.min(LIMITE, registros.size()))));
        return true;
    }

    public void limpar() {
        repositorio.limpar();
    }

    private static boolean qualifica(int pontuacao, List<RegistroRanking> atuais) {
        if (pontuacao <= 0) {
            return false;
        }
        return atuais.size() < LIMITE || pontuacao > atuais.get(atuais.size() - 1).pontuacao();
    }
}
