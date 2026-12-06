package br.edu.unifor.missaomarte.application.servidor;

import java.util.Optional;

/**
 * Porta para guardar pequenos textos no aparelho, entre uma execução e outra. No jogo, o
 * adaptador usa as {@code Preferences} do libGDX; nos testes, um mapa em memória.
 */
public interface PreferenciasDeTexto {

    Optional<String> ler(String chave);

    void gravar(String chave, String valor);

    void apagar(String chave);
}
