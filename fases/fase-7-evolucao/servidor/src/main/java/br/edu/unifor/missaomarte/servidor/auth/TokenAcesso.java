package br.edu.unifor.missaomarte.servidor.auth;

import br.edu.unifor.missaomarte.servidor.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

/**
 * Um login válido. O banco guarda o <b>hash SHA-256</b> do token, e não o token: quem copiar o
 * banco não consegue usar os tokens. O próprio token só existe na resposta do login e na memória
 * do jogo. Sair da conta apaga a linha, e o token deixa de valer na hora (revogação).
 */
@Entity
@Table(name = "token_acesso",
        uniqueConstraints = @UniqueConstraint(name = "uk_token_hash", columnNames = "hash_token"))
public class TokenAcesso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** SHA-256 do token em hexadecimal (64 caracteres). */
    @Column(name = "hash_token", nullable = false, length = 64)
    private String hashToken;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    @Column(name = "expira_em", nullable = false)
    private Instant expiraEm;

    protected TokenAcesso() {
        // exigido pelo JPA
    }

    public TokenAcesso(String hashToken, Usuario usuario, Instant criadoEm, Instant expiraEm) {
        this.hashToken = hashToken;
        this.usuario = usuario;
        this.criadoEm = criadoEm;
        this.expiraEm = expiraEm;
    }

    public String getHashToken() {
        return hashToken;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Instant getExpiraEm() {
        return expiraEm;
    }

    public boolean validoEm(Instant instante) {
        return expiraEm.isAfter(instante);
    }
}
