package br.edu.unifor.missaomarte.gdx.plataforma;

import br.edu.unifor.missaomarte.application.servidor.PreferenciasDeTexto;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Adaptador da porta {@link PreferenciasDeTexto} sobre as {@code Preferences} do libGDX: no
 * desktop, um arquivo na pasta do usuário; no Android, as SharedPreferences privadas do app.
 * Cada gravação é confirmada na hora ({@code flush}), para não se perder se o jogo for fechado.
 */
public final class PreferenciasLibgdx implements PreferenciasDeTexto {

    /** O mesmo arquivo de preferências em que o jogo guarda a escolha do som. */
    public static final String ARQUIVO = "missao-marte";

    private final Preferences preferencias;

    public PreferenciasLibgdx(Preferences preferencias) {
        this.preferencias = Objects.requireNonNull(preferencias, "preferencias");
    }

    /**
     * Fornecedor para o {@code ServidorEscolhido}. As Preferences só existem depois que o jogo
     * começa ({@code create()}), por isso são abertas no primeiro uso, e não no lançador.
     */
    public static Supplier<PreferenciasDeTexto> doJogo() {
        return () -> new PreferenciasLibgdx(Gdx.app.getPreferences(ARQUIVO));
    }

    @Override
    public Optional<String> ler(String chave) {
        return preferencias.contains(chave) ? Optional.of(preferencias.getString(chave)) : Optional.empty();
    }

    @Override
    public void gravar(String chave, String valor) {
        preferencias.putString(chave, valor);
        preferencias.flush();
    }

    @Override
    public void apagar(String chave) {
        preferencias.remove(chave);
        preferencias.flush();
    }
}
