package br.edu.unifor.missaomarte.servidor.usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

/**
 * Conta de um jogador. Entidade JPA: nunca sai pela API (os controllers devolvem DTOs).
 *
 * <p>{@code nomeNormalizado} (minúsculas) tem índice único no banco: "Lara" e "lara" são a mesma
 * conta, mesmo que dois cadastros cheguem ao mesmo tempo. O nome como foi digitado é o que aparece
 * no ranking.
 */
@Entity
@Table(name = "usuario",
        uniqueConstraints = @UniqueConstraint(name = "uk_usuario_nome", columnNames = "nome_normalizado"))
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 16)
    private String nome;

    @Column(name = "nome_normalizado", nullable = false, length = 16)
    private String nomeNormalizado;

    /** Hash BCrypt (60 caracteres). A senha em si nunca é guardada. */
    @Column(name = "hash_senha", nullable = false, length = 60)
    private String hashSenha;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected Usuario() {
        // exigido pelo JPA
    }

    public Usuario(String nome, String nomeNormalizado, String hashSenha, Instant criadoEm) {
        this.nome = nome;
        this.nomeNormalizado = nomeNormalizado;
        this.hashSenha = hashSenha;
        this.criadoEm = criadoEm;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getNomeNormalizado() {
        return nomeNormalizado;
    }

    public String getHashSenha() {
        return hashSenha;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
