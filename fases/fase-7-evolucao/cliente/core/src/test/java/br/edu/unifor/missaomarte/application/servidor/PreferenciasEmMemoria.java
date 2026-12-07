package br.edu.unifor.missaomarte.application.servidor;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Preferências falsas, num mapa, para os testes. */
class PreferenciasEmMemoria implements PreferenciasDeTexto {

    final Map<String, String> valores = new HashMap<>();
    int leituras;

    @Override
    public Optional<String> ler(String chave) {
        leituras++;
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
