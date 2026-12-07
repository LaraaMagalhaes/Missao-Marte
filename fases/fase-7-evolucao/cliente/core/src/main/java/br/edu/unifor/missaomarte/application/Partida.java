package br.edu.unifor.missaomarte.application;

import br.edu.unifor.missaomarte.domain.Dificuldade;
import br.edu.unifor.missaomarte.domain.Direcao;
import br.edu.unifor.missaomarte.domain.Missao;
import br.edu.unifor.missaomarte.domain.Nave;
import br.edu.unifor.missaomarte.domain.Passageiro;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Coordena uma partida turno a turno. Não lê teclado nem escreve na tela:
 * recebe um {@link Comando} e devolve o que aconteceu em um {@link ResultadoTurno}.
 *
 * <p>Ordem de um turno: ação do jogador, desembarque na plataforma, movimento dos inimigos,
 * colisão, pontuação zerada e, por fim, objetivo da missão. É a ordem da versão original com
 * o desembarque acrescentado logo depois da ação (ADR-006): quem chega à plataforma entrega
 * os passageiros antes de os inimigos se moverem.
 */
public class Partida {

    /** Pontos perdidos em cada colisão, além da vida (ADR-006; na Fase 0 a colisão só tirava a vida). */
    public static final int PENALIDADE_COLISAO = 5;

    private final String piloto;
    private final Dificuldade dificuldade;
    private final Missao missao;
    private final Clock relogio;
    private final Instant inicio;

    private int pontuacao;
    private int movimentos;
    private EstadoPartida estado = EstadoPartida.EM_ANDAMENTO;
    private Instant fim;

    public Partida(String piloto, Dificuldade dificuldade, Missao missao, Clock relogio) {
        this.piloto = Objects.requireNonNull(piloto, "piloto");
        this.dificuldade = Objects.requireNonNull(dificuldade, "dificuldade");
        this.missao = Objects.requireNonNull(missao, "missao");
        this.relogio = Objects.requireNonNull(relogio, "relogio");
        this.inicio = relogio.instant();
        this.pontuacao = dificuldade.pontuacaoInicial();
    }

    public ResultadoTurno executar(Comando comando) {
        Objects.requireNonNull(comando, "comando");
        if (estado.encerrada()) {
            throw new IllegalStateException("A partida já terminou: " + estado);
        }

        List<EventoPartida> eventos = new ArrayList<>();
        if (comando == Comando.ABORTAR) {
            eventos.add(EventoPartida.de(TipoEvento.MISSAO_ABORTADA));
            encerrar(EstadoPartida.ABORTADA);
            return new ResultadoTurno(eventos, estado);
        }

        Optional<Direcao> direcao = comando.direcao();
        if (direcao.isPresent()) {
            moverNave(direcao.get());
        } else {
            embarcar(eventos);
        }

        desembarcar(eventos);
        missao.moverInimigos();
        verificarColisao(eventos);
        verificarPontuacao(eventos);
        verificarObjetivo(eventos);
        return new ResultadoTurno(eventos, estado);
    }

    // Como na versão original, o movimento custa 1 ponto mesmo quando a borda bloqueia a nave.
    private void moverNave(Direcao direcao) {
        missao.nave().mover(direcao, missao.mapa());
        pontuacao--;
        movimentos++;
    }

    private void embarcar(List<EventoPartida> eventos) {
        Optional<Passageiro> passageiro = missao.passageiroSobANave();
        if (passageiro.isEmpty()) {
            eventos.add(EventoPartida.de(TipoEvento.SEM_PASSAGEIRO_NA_POSICAO));
            return;
        }
        if (!missao.embarcar(passageiro.get())) {
            eventos.add(EventoPartida.de(TipoEvento.NAVE_CHEIA));
            return;
        }
        pontuacao += passageiro.get().pontuacao();
        eventos.add(EventoPartida.embarque(passageiro.get()));
    }

    private void desembarcar(List<EventoPartida> eventos) {
        List<Passageiro> entregues = missao.desembarcarNaPlataforma();
        if (!entregues.isEmpty()) {
            eventos.add(EventoPartida.entrega(entregues.size()));
        }
    }

    private void verificarColisao(List<EventoPartida> eventos) {
        if (!missao.naveAtingidaPorPerigo()) {
            return;
        }
        Nave nave = missao.nave();
        nave.perderVida();
        pontuacao -= PENALIDADE_COLISAO;
        if (nave.foiDestruida()) {
            eventos.add(EventoPartida.de(TipoEvento.NAVE_DESTRUIDA));
            encerrar(EstadoPartida.DERROTA);
        } else {
            eventos.add(EventoPartida.colisao(nave.vidas()));
        }
    }

    private void verificarPontuacao(List<EventoPartida> eventos) {
        if (pontuacao <= 0) {
            eventos.add(EventoPartida.de(TipoEvento.PONTUACAO_ESGOTADA));
            encerrar(EstadoPartida.DERROTA);
        }
    }

    // Vitória: todos os passageiros entregues na plataforma. Se a superfície já está vazia mas
    // ainda há gente a bordo, lembra o jogador de voltar (mesmo aviso da versão original).
    private void verificarObjetivo(List<EventoPartida> eventos) {
        if (estado.encerrada()) {
            return;
        }
        if (missao.todosEntregues()) {
            eventos.add(EventoPartida.de(TipoEvento.MISSAO_CUMPRIDA));
            encerrar(EstadoPartida.VITORIA);
        } else if (missao.todosEmbarcados()) {
            eventos.add(EventoPartida.de(TipoEvento.RETORNE_A_PLATAFORMA));
        }
    }

    private void encerrar(EstadoPartida estadoFinal) {
        estado = estadoFinal;
        if (fim == null) {
            fim = relogio.instant();
        }
    }

    public ResumoPartida resumo() {
        return new ResumoPartida(piloto, dificuldade, pontuacao, movimentos,
                missao.passageirosEntregues().size(), duracaoSegundos(), estado);
    }

    public long duracaoSegundos() {
        Instant referencia = fim != null ? fim : relogio.instant();
        return Duration.between(inicio, referencia).getSeconds();
    }

    public String piloto() {
        return piloto;
    }

    public Dificuldade dificuldade() {
        return dificuldade;
    }

    public Missao missao() {
        return missao;
    }

    public int pontuacao() {
        return pontuacao;
    }

    public int movimentos() {
        return movimentos;
    }

    public EstadoPartida estado() {
        return estado;
    }
}
