package br.edu.unifor.missaomarte.servidor.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.unifor.missaomarte.servidor.TesteDeApi;
import br.edu.unifor.missaomarte.servidor.usuario.UsuarioRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;

class AutenticacaoApiTest extends TesteDeApi {

    private static final String LOGOUT = "/api/auth/logout";

    @Autowired
    private TokenAcessoRepository tokens;

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private GeradorDeToken gerador;

    @Test
    @DisplayName("login certo devolve token Bearer com expiração de 2 h; o banco guarda só o hash do token")
    void loginCerto() throws Exception {
        cadastrar("Lara", SENHA);
        String corpo = entrar("lara", SENHA)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.nome").value("Lara"))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andReturn().getResponse().getContentAsString();

        String token = json.readTree(corpo).get("token").asText();
        Instant expiraEm = Instant.parse(json.readTree(corpo).get("expiraEm").asText());
        assertThat(token).hasSizeGreaterThanOrEqualTo(43);
        assertThat(expiraEm).isCloseTo(Instant.now().plus(2, ChronoUnit.HOURS), within(1, ChronoUnit.MINUTES));
        assertThat(tokens.findAll()).singleElement()
                .satisfies(salvo -> assertThat(salvo.getHashToken()).isEqualTo(gerador.hash(token)).isNotEqualTo(token));
    }

    @Test
    @DisplayName("senha errada e usuário inexistente recebem a mesma resposta 401")
    void loginErradoNaoRevelaACausa() throws Exception {
        cadastrar("Lara", SENHA);

        String senhaErrada = entrar("Lara", "senha-errada-9")
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();
        String semConta = entrar("Ninguem", SENHA)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Usuário ou senha inválidos."))
                .andReturn().getResponse().getContentAsString();

        assertThat(senhaErrada).isEqualTo(semConta);
    }

    @Test
    @DisplayName("rota protegida sem token devolve 401")
    void semToken() throws Exception {
        mvc.perform(post(LOGOUT))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(jsonPath("$.detail").value("Sessão inválida ou expirada. Entre novamente."));
    }

    @Test
    @DisplayName("token inventado ou sem o prefixo Bearer devolve 401")
    void tokenInvalido() throws Exception {
        String token = contaComToken("Lara");
        mvc.perform(post(LOGOUT).header(HttpHeaders.AUTHORIZATION, bearer("token-inventado")))
                .andExpect(status().isUnauthorized());
        mvc.perform(post(LOGOUT).header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("token vencido devolve 401")
    void tokenExpirado() throws Exception {
        cadastrar("Lara", SENHA);
        String token = gerador.novo();
        Instant agora = Instant.now();
        tokens.save(new TokenAcesso(gerador.hash(token), usuarios.findByNomeNormalizado("lara").orElseThrow(),
                agora.minus(3, ChronoUnit.HOURS), agora.minus(1, ChronoUnit.HOURS)));

        mvc.perform(post(LOGOUT).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("sair da conta revoga o token na hora")
    void logoutRevoga() throws Exception {
        String token = contaComToken("Lara");

        mvc.perform(post(LOGOUT).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNoContent());
        mvc.perform(post(LOGOUT).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isUnauthorized());
    }
}
