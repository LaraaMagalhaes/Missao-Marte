package br.edu.unifor.missaomarte.servidor.partida;

import br.edu.unifor.missaomarte.servidor.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Resultado de uma partida enviado pelo jogo. O servidor não joga: guarda o que recebeu, dentro
 * de limites de valor, e não tem como provar que a pontuação é verdadeira.
 */
@Entity
@Table(name = "partida", indexes = @Index(name = "ix_partida_usuario", columnList = "usuario_id, registrada_em"))
public class Partida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Dificuldade dificuldade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Resultado resultado;

    @Column(nullable = false)
    private int pontuacao;

    @Column(nullable = false)
    private int movimentos;

    @Column(name = "passageiros_entregues", nullable = false)
    private int passageirosEntregues;

    @Column(name = "duracao_segundos", nullable = false)
    private long duracaoSegundos;

    /** Hora do servidor, e não do jogo: o relógio do cliente não é confiável. */
    @Column(name = "registrada_em", nullable = false)
    private Instant registradaEm;

    protected Partida() {
        // exigido pelo JPA
    }

    public Partida(Usuario usuario, Dificuldade dificuldade, Resultado resultado, int pontuacao, int movimentos,
            int passageirosEntregues, long duracaoSegundos, Instant registradaEm) {
        this.usuario = usuario;
        this.dificuldade = dificuldade;
        this.resultado = resultado;
        this.pontuacao = pontuacao;
        this.movimentos = movimentos;
        this.passageirosEntregues = passageirosEntregues;
        this.duracaoSegundos = duracaoSegundos;
        this.registradaEm = registradaEm;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Dificuldade getDificuldade() {
        return dificuldade;
    }

    public Resultado getResultado() {
        return resultado;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public int getMovimentos() {
        return movimentos;
    }

    public int getPassageirosEntregues() {
        return passageirosEntregues;
    }

    public long getDuracaoSegundos() {
        return duracaoSegundos;
    }

    public Instant getRegistradaEm() {
        return registradaEm;
    }
}
