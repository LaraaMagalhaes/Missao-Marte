package br.edu.unifor.missaomarte.servidor.usuario;

import java.time.Clock;
import java.time.Instant;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Regras de cadastro. O controller só recebe e responde; a decisão fica aqui. */
@Service
public class ServicoUsuario {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder codificador;
    private final Clock relogio;

    public ServicoUsuario(UsuarioRepository usuarios, PasswordEncoder codificador, Clock relogio) {
        this.usuarios = usuarios;
        this.codificador = codificador;
        this.relogio = relogio;
    }

    /**
     * Cria a conta guardando só o hash da senha. A consulta antes de gravar dá a resposta comum;
     * o índice único do banco cobre dois cadastros iguais chegando ao mesmo tempo.
     */
    @Transactional
    public UsuarioResposta cadastrar(CadastroRequisicao pedido) {
        String nome = pedido.nome().strip();
        String normalizado = NomesDeUsuario.normalizar(nome);
        if (usuarios.existsByNomeNormalizado(normalizado)) {
            throw new NomeEmUsoException();
        }
        Usuario novo = new Usuario(nome, normalizado, codificador.encode(pedido.senha()), Instant.now(relogio));
        try {
            return UsuarioResposta.de(usuarios.saveAndFlush(novo));
        } catch (DataIntegrityViolationException e) {
            throw new NomeEmUsoException();
        }
    }
}
