package br.edu.unifor.missaomarte.application.ranking;

import java.util.ArrayList;
import java.util.List;

/** Repositório falso para testar regras de ranking sem tocar em arquivos. */
public class RepositorioRankingEmMemoria implements RepositorioRanking {

    private final List<RegistroRanking> registros = new ArrayList<>();

    @Override
    public List<RegistroRanking> carregar() {
        return List.copyOf(registros);
    }

    @Override
    public void salvar(List<RegistroRanking> novos) {
        registros.clear();
        registros.addAll(novos);
    }

    @Override
    public void limpar() {
        registros.clear();
    }
}
