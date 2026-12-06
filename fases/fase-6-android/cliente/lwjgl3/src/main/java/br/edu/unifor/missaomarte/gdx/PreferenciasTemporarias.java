package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.servidor.PreferenciasDeTexto;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Só para a ferramenta de capturas: preferências em memória, para o roteiro poder salvar e
 * restaurar endereços de servidor sem mexer nas preferências reais de quem roda a ferramenta.
 */
final class PreferenciasTemporarias implements PreferenciasDeTexto {

    private final Map<String, String> valores = new HashMap<>();

    @Override
    public Optional<String> ler(String chave) {
        return Optional.ofNullable(valores.get(chave));
    }

    @Override
    public void gravar(String chave, String valor) {
        valores.put(chave, valor);
    }

    @Override
    public void apagar(String chave) {
        valores.remove(chave);
    }
}
