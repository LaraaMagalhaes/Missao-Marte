package br.edu.unifor.missaomarte.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.domain.CenarioDeTeste;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import br.edu.unifor.missaomarte.domain.Direcao;
import br.edu.unifor.missaomarte.domain.EstrategiaMovimento;
import br.edu.unifor.missaomarte.domain.Missao;
import br.edu.unifor.missaomarte.domain.Posicao;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PartidaTest {

    private final RelogioAjustavel relogio = RelogioAjustavel.em("2026-11-19T12:00:00Z");

    private Partida partida(Dificuldade dificuldade, Missao missao) {
        return new Partida("Ana", dificuldade, missao, relogio);
    }

    @Test
    @DisplayName("a pontuação inicial vem da dificuldade")
    void pontuacaoInicial() {
        Missao missao = CenarioDeTeste.mapaDeRaio(2).professorEm(2, 2).criar();

        assertEquals(45, partida(Dificuldade.DIFICIL, missao).pontuacao());
    }

    @Test
    @DisplayName("cada movimento custa 1 ponto, inclusive quando a borda bloqueia a nave")
    void movimentoCustaUmPonto() {
        Missao missao = CenarioDeTeste.mapaDeRaio(1).professorEm(1, 1).criar();
        Partida partida = partida(Dificuldade.FACIL, missao);

        partida.executar(Comando.CIMA);
        partida.executar(Comando.CIMA);

        assertEquals(new Posicao(0, -1), missao.nave().posicao());
        assertEquals(28, partida.pontuacao());
        assertEquals(2, partida.movimentos());
    }

    @Test
    @DisplayName("embarcar soma os pontos do passageiro e não conta como movimento")
    void embarqueSomaPontos() {
        Missao missao = CenarioDeTeste.mapaDeRaio(2).astronautaEm(1, 0).professorEm(2, 2).criar();
        Partida partida = partida(Dificuldade.MEDIO, missao);

        partida.executar(Comando.DIREITA);
        ResultadoTurno resultado = partida.executar(Comando.EMBARCAR);

        assertTrue(resultado.contem(TipoEvento.PASSAGEIRO_EMBARCADO));
        assertEquals(20, resultado.eventos().get(0).valor());
        assertEquals(20 - 1 + 20, partida.pontuacao());
        assertEquals(1, partida.movimentos());
    }

    @Test
    @DisplayName("embarcar onde não há passageiro apenas avisa")
    void embarqueSemPassageiro() {
        Missao missao = CenarioDeTeste.mapaDeRaio(2).professorEm(2, 2).criar();
        Partida partida = partida(Dificuldade.MEDIO, missao);

        ResultadoTurno resultado = partida.executar(Comando.EMBARCAR);

        assertTrue(resultado.contem(TipoEvento.SEM_PASSAGEIRO_NA_POSICAO));
        assertEquals(20, partida.pontuacao());
    }

    @Test
    @DisplayName("com a nave cheia o passageiro continua na superfície")
    void naveCheia() {
        Missao missao = CenarioDeTeste.mapaDeRaio(2).capacidade(1).professorEm(1, 0).professorEm(2, 0).criar();
        Partida partida = partida(Dificuldade.MEDIO, missao);

        partida.executar(Comando.DIREITA);
        partida.executar(Comando.EMBARCAR);
        partida.executar(Comando.DIREITA);
        ResultadoTurno resultado = partida.executar(Comando.EMBARCAR);

        assertTrue(resultado.contem(TipoEvento.NAVE_CHEIA));
        assertEquals(1, missao.passageirosNaSuperficie().size());
    }

    @Test
    @DisplayName("cada colisão tira uma vida e 5 pontos, e o asteroide continua no lugar")
    void colisaoComAsteroide() {
        Missao missao = CenarioDeTeste.mapaDeRaio(2).asteroideEm(1, 0).professorEm(2, 2).criar();
        Partida partida = partida(Dificuldade.MEDIO, missao);

        ResultadoTurno primeira = partida.executar(Comando.DIREITA);
        ResultadoTurno segunda = partida.executar(Comando.EMBARCAR);

        assertTrue(primeira.contem(TipoEvento.COLISAO));
        assertEquals(2, primeira.eventos().get(0).valor());
        assertTrue(segunda.contem(TipoEvento.COLISAO));
        assertEquals(1, missao.nave().vidas());
        assertEquals(20 - 1 - 2 * Partida.PENALIDADE_COLISAO, partida.pontuacao());
    }

    @Test
    @DisplayName("colisão que zera a pontuação também encerra em derrota")
    void colisaoZeraPontuacao() {
        Missao missao = CenarioDeTeste.mapaDeRaio(2).asteroideEm(1, 0).professorEm(2, 2).criar();
        Partida partida = partida(Dificuldade.MEDIO, missao);
        for (int i = 0; i < 14; i++) {
            partida.executar(i % 2 == 0 ? Comando.CIMA : Comando.BAIXO);
        }
        assertEquals(6, partida.pontuacao());

        partida.executar(Comando.DIREITA); // vai para o asteroide: -1 do movimento, -5 da colisão

        assertEquals(0, partida.pontuacao());
        assertEquals(EstadoPartida.DERROTA, partida.estado());
    }

    @Test
    @DisplayName("perder a última vida encerra a partida em derrota")
    void derrotaPorVidas() {
        Missao missao = CenarioDeTeste.mapaDeRaio(2).asteroideEm(1, 0).professorEm(2, 2).criar();
        Partida partida = partida(Dificuldade.MEDIO, missao);

        partida.executar(Comando.DIREITA);
        partida.executar(Comando.EMBARCAR);
        ResultadoTurno ultima = partida.executar(Comando.EMBARCAR);

        assertTrue(ultima.contem(TipoEvento.NAVE_DESTRUIDA));
        assertEquals(EstadoPartida.DERROTA, partida.estado());
    }

    @Test
    @DisplayName("pontuação zerada encerra a partida em derrota")
    void derrotaPorPontuacao() {
        Missao missao = CenarioDeTeste.mapaDeRaio(1).professorEm(1, 1).criar();
        Partida partida = partida(Dificuldade.MEDIO, missao);

        ResultadoTurno ultimo = null;
        for (int i = 0; i < Dificuldade.MEDIO.pontuacaoInicial(); i++) {
            ultimo = partida.executar(Comando.CIMA);
        }

        assertEquals(0, partida.pontuacao());
        assertTrue(ultimo.contem(TipoEvento.PONTUACAO_ESGOTADA));
        assertEquals(EstadoPartida.DERROTA, partida.estado());
    }

    @Test
    @DisplayName("com todos a bordo, a vitória só vem ao entregá-los na plataforma")
    void vitoriaExigeEntregaNaPlataforma() {
        Missao missao = CenarioDeTeste.mapaDeRaio(2).engenheiroEm(1, 0).criar();
        Partida partida = partida(Dificuldade.FACIL, missao);

        partida.executar(Comando.DIREITA);
        ResultadoTurno embarque = partida.executar(Comando.EMBARCAR);
        assertTrue(embarque.contem(TipoEvento.RETORNE_A_PLATAFORMA));
        assertEquals(EstadoPartida.EM_ANDAMENTO, partida.estado());

        ResultadoTurno retorno = partida.executar(Comando.ESQUERDA);

        assertTrue(retorno.contem(TipoEvento.PASSAGEIROS_ENTREGUES));
        assertEquals(1, retorno.eventos().get(0).valor());
        assertTrue(retorno.contem(TipoEvento.MISSAO_CUMPRIDA));
        assertEquals(EstadoPartida.VITORIA, partida.estado());
        assertEquals(30 - 2 + 15, partida.pontuacao());
    }

    @Test
    @DisplayName("entregar parte dos passageiros libera a nave, mas não vence a partida")
    void entregaParcialLiberaCapacidade() {
        Missao missao = CenarioDeTeste.mapaDeRaio(2).capacidade(1).professorEm(1, 0).engenheiroEm(2, 0).criar();
        Partida partida = partida(Dificuldade.MEDIO, missao);

        partida.executar(Comando.DIREITA);
        partida.executar(Comando.EMBARCAR);
        partida.executar(Comando.DIREITA);
        assertTrue(partida.executar(Comando.EMBARCAR).contem(TipoEvento.NAVE_CHEIA));

        partida.executar(Comando.ESQUERDA);                        // (1,0)
        ResultadoTurno entrega = partida.executar(Comando.ESQUERDA); // (0,0): plataforma
        assertTrue(entrega.contem(TipoEvento.PASSAGEIROS_ENTREGUES));
        assertFalse(entrega.contem(TipoEvento.MISSAO_CUMPRIDA));
        assertEquals(EstadoPartida.EM_ANDAMENTO, partida.estado());
        assertEquals(0, missao.nave().quantidadeABordo());

        partida.executar(Comando.DIREITA);
        partida.executar(Comando.DIREITA);
        assertTrue(partida.executar(Comando.EMBARCAR).contem(TipoEvento.PASSAGEIRO_EMBARCADO));
        partida.executar(Comando.ESQUERDA);
        ResultadoTurno fim = partida.executar(Comando.ESQUERDA);

        assertTrue(fim.contem(TipoEvento.MISSAO_CUMPRIDA));
        assertEquals(2, partida.resumo().passageirosResgatados());
    }

    @Test
    @DisplayName("a plataforma vazia não gera evento de entrega")
    void plataformaSemPassageiros() {
        Missao missao = CenarioDeTeste.mapaDeRaio(2).professorEm(2, 2).criar();
        Partida partida = partida(Dificuldade.MEDIO, missao);

        partida.executar(Comando.DIREITA);
        ResultadoTurno resultado = partida.executar(Comando.ESQUERDA);

        assertFalse(resultado.contem(TipoEvento.PASSAGEIROS_ENTREGUES));
    }

    @Test
    @DisplayName("os inimigos se movem depois da ação do jogador, no mesmo turno")
    void inimigosMovemDepoisDoJogador() {
        EstrategiaMovimento paraEsquerda = (atual, mapa) -> atual.deslocar(Direcao.ESQUERDA);
        Missao missao = CenarioDeTeste.mapaDeRaio(2).inimigoEm(2, 0, paraEsquerda).professorEm(2, 2).criar();
        Partida partida = partida(Dificuldade.MEDIO, missao);

        ResultadoTurno resultado = partida.executar(Comando.DIREITA);

        assertTrue(resultado.contem(TipoEvento.COLISAO));
        assertEquals(new Posicao(1, 0), missao.inimigos().get(0).posicao());
    }

    @Test
    @DisplayName("abortar encerra a partida sem mover os inimigos")
    void abortar() {
        AtomicInteger chamadas = new AtomicInteger();
        EstrategiaMovimento contador = (atual, mapa) -> {
            chamadas.incrementAndGet();
            return atual;
        };
        Missao missao = CenarioDeTeste.mapaDeRaio(2).inimigoEm(2, 2, contador).professorEm(1, 1).criar();
        Partida partida = partida(Dificuldade.MEDIO, missao);

        ResultadoTurno resultado = partida.executar(Comando.ABORTAR);

        assertTrue(resultado.contem(TipoEvento.MISSAO_ABORTADA));
        assertEquals(EstadoPartida.ABORTADA, partida.estado());
        assertEquals(0, chamadas.get());
    }

    @Test
    @DisplayName("não aceita comandos depois do fim da partida")
    void partidaEncerradaNaoAceitaComandos() {
        Missao missao = CenarioDeTeste.mapaDeRaio(2).professorEm(1, 1).criar();
        Partida partida = partida(Dificuldade.MEDIO, missao);
        partida.executar(Comando.ABORTAR);

        assertThrows(IllegalStateException.class, () -> partida.executar(Comando.CIMA));
    }

    @Test
    @DisplayName("o resumo traz as estatísticas e a duração para no fim da partida")
    void resumo() {
        Missao missao = CenarioDeTeste.mapaDeRaio(2).astronautaEm(0, 1).criar();
        Partida partida = partida(Dificuldade.FACIL, missao);

        partida.executar(Comando.BAIXO);
        partida.executar(Comando.EMBARCAR);
        relogio.avancar(Duration.ofSeconds(42));
        partida.executar(Comando.CIMA);
        relogio.avancar(Duration.ofMinutes(5));

        ResumoPartida resumo = partida.resumo();
        assertTrue(resumo.vitoria());
        assertEquals("Ana", resumo.piloto());
        assertEquals(30 - 2 + 20, resumo.pontuacao());
        assertEquals(2, resumo.movimentos());
        assertEquals(1, resumo.passageirosResgatados());
        assertEquals(42, resumo.duracaoSegundos());
        assertFalse(partida.estado() == EstadoPartida.EM_ANDAMENTO);
    }
}
