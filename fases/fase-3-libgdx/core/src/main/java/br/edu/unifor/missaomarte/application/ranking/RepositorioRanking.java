package br.edu.unifor.missaomarte.application.ranking;

import java.util.List;

/**
 * Porta de persistência do ranking local. A aplicação depende só deste contrato;
 * a implementação concreta (arquivo JSON hoje) é escolhida no {@code Main}.
 */
public interface RepositorioRanking {

    /** Devolve os registros gravados, ou lista vazia se ainda não houver nenhum. */
    List<RegistroRanking> carregar();

    /** Substitui o conteúdo gravado pelos registros informados. */
    void salvar(List<RegistroRanking> registros);

    void limpar();
}
