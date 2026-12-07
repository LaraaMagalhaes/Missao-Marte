package br.edu.unifor.missaomarte.infrastructure.ranking;

import br.edu.unifor.missaomarte.application.ranking.RankingIndisponivelException;
import br.edu.unifor.missaomarte.application.ranking.RegistroRanking;
import br.edu.unifor.missaomarte.application.ranking.RepositorioRanking;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;

/** Guarda o ranking local em um arquivo JSON. */
public class RepositorioRankingJson implements RepositorioRanking {

    private final Path arquivo;

    public RepositorioRankingJson(Path arquivo) {
        this.arquivo = Objects.requireNonNull(arquivo, "arquivo").toAbsolutePath();
    }

    @Override
    public List<RegistroRanking> carregar() {
        if (!Files.exists(arquivo)) {
            return List.of();
        }
        try {
            // readAllBytes + new String, e não Files.readString: o readString (Java 11) não existe
            // no Android, nem nas versões mais novas (Fase 6, ADR-008).
            return JsonRanking.ler(new String(Files.readAllBytes(arquivo), StandardCharsets.UTF_8));
        } catch (IOException | IllegalArgumentException e) {
            throw new RankingIndisponivelException("não foi possível ler " + arquivo.getFileName(), e);
        }
    }

    // Grava em um arquivo temporário e depois substitui o original, para não deixar
    // um ranking pela metade se o jogo for fechado durante a escrita.
    @Override
    public void salvar(List<RegistroRanking> registros) {
        Path temporario = null;
        try {
            Path pasta = arquivo.getParent();
            Files.createDirectories(pasta);
            temporario = Files.createTempFile(pasta, "ranking", ".tmp");
            // Files.write com bytes, e não Files.writeString, pelo mesmo motivo de carregar().
            Files.write(temporario, JsonRanking.escrever(registros).getBytes(StandardCharsets.UTF_8));
            substituir(temporario);
        } catch (IOException e) {
            throw new RankingIndisponivelException("não foi possível gravar " + arquivo.getFileName(), e);
        } finally {
            apagarSilenciosamente(temporario);
        }
    }

    @Override
    public void limpar() {
        try {
            Files.deleteIfExists(arquivo);
        } catch (IOException e) {
            throw new RankingIndisponivelException("não foi possível apagar " + arquivo.getFileName(), e);
        }
    }

    public Path arquivo() {
        return arquivo;
    }

    private void substituir(Path temporario) throws IOException {
        try {
            Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void apagarSilenciosamente(Path temporario) {
        if (temporario == null) {
            return;
        }
        try {
            Files.deleteIfExists(temporario);
        } catch (IOException ignorada) {
            // O arquivo temporário é descartável; a falha principal já foi informada.
        }
    }
}
