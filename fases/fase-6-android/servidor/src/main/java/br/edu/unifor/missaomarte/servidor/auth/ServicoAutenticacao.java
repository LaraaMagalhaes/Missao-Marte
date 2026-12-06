package br.edu.unifor.missaomarte.servidor.auth;

import br.edu.unifor.missaomarte.servidor.erro.ErroDeAutenticacao;
import br.edu.unifor.missaomarte.servidor.usuario.NomesDeUsuario;
import br.edu.unifor.missaomarte.servidor.usuario.Usuario;
import br.edu.unifor.missaomarte.servidor.usuario.UsuarioRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Login, validação e revogação de tokens. Toda a regra de autenticação fica aqui; o controller e o
 * interceptor só leem e escrevem HTTP.
 */
@Service
public class ServicoAutenticacao {

    static final String CREDENCIAIS_INVALIDAS = "Usuário ou senha inválidos.";
    static final String SESSAO_INVALIDA = "Sessão inválida ou expirada. Entre novamente.";

    private final UsuarioRepository usuarios;
    private final TokenAcessoRepository tokens;
    private final GeradorDeToken gerador;
    private final PasswordEncoder codificador;
    private final Clock relogio;
    private final Duration validade;
    /**
     * Hash de uma senha qualquer, usado quando o nome não existe: o BCrypt roda do mesmo jeito,
     * e a resposta demora o mesmo que uma senha errada. Assim o tempo não revela quais nomes existem.
     */
    private final String hashFicticio;

    public ServicoAutenticacao(UsuarioRepository usuarios, TokenAcessoRepository tokens, GeradorDeToken gerador,
            PasswordEncoder codificador, Clock relogio, @Value("${missaomarte.token.validade:PT2H}") Duration validade) {
        this.usuarios = usuarios;
        this.tokens = tokens;
        this.gerador = gerador;
        this.codificador = codificador;
        this.relogio = relogio;
        this.validade = validade;
        this.hashFicticio = codificador.encode(UUID.randomUUID().toString());
    }

    /** Confere nome e senha e emite um token novo. Mesma resposta para nome inexistente e senha errada. */
    @Transactional
    public TokenResposta entrar(LoginRequisicao pedido) {
        Optional<Usuario> encontrado = usuarios.findByNomeNormalizado(NomesDeUsuario.normalizar(pedido.nome()));
        String hash = encontrado.map(Usuario::getHashSenha).orElse(hashFicticio);
        boolean senhaConfere = codificador.matches(pedido.senha(), hash);
        if (encontrado.isEmpty() || !senhaConfere) {
            throw new ErroDeAutenticacao(CREDENCIAIS_INVALIDAS);
        }

        Usuario usuario = encontrado.get();
        Instant agora = Instant.now(relogio).truncatedTo(ChronoUnit.SECONDS);
        tokens.apagarVencidos(usuario, agora);
        String token = gerador.novo();
        Instant expiraEm = agora.plus(validade);
        tokens.save(new TokenAcesso(gerador.hash(token), usuario, agora, expiraEm));
        return new TokenResposta(token, "Bearer", expiraEm, usuario.getNome());
    }

    /** Dono do token, se ele existir e ainda não tiver vencido. */
    @Transactional(readOnly = true)
    public Optional<UsuarioAutenticado> validar(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        Instant agora = Instant.now(relogio);
        return tokens.buscarPorHash(gerador.hash(token))
                .filter(acesso -> acesso.validoEm(agora))
                .map(acesso -> new UsuarioAutenticado(acesso.getUsuario().getId(), acesso.getUsuario().getNome()));
    }

    /** Sair da conta: o token é apagado e deixa de valer imediatamente. */
    @Transactional
    public void sair(String token) {
        tokens.apagarPorHash(gerador.hash(token));
    }
}
