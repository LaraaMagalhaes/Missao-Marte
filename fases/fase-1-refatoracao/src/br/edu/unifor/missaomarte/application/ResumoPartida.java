package br.edu.unifor.missaomarte.application;

import br.edu.unifor.missaomarte.domain.Dificuldade;

/** Dados finais de uma partida, usados nas estatísticas e no ranking. */
public record ResumoPartida(
        String piloto,
        Dificuldade dificuldade,
        int pontuacao,
        int movimentos,
        int passageirosResgatados,
        long duracaoSegundos,
        EstadoPartida estado) {

    public boolean vitoria() {
        return estado == EstadoPartida.VITORIA;
    }
}
