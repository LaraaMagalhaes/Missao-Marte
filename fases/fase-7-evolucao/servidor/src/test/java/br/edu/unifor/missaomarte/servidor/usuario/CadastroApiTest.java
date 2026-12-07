package br.edu.unifor.missaomarte.servidor.usuario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.unifor.missaomarte.servidor.TesteDeApi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

class CadastroApiTest extends TesteDeApi {

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private PasswordEncoder codificador;

    @Test
    @DisplayName("cadastro devolve 201 com id e nome, sem senha, e guarda só o hash BCrypt")
    void cadastraGuardandoSoOHash() throws Exception {
        cadastrar("Lara", SENHA)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Lara"))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.hashSenha").doesNotExist());

        Usuario salvo = usuarios.findByNomeNormalizado("lara").orElseThrow();
        assertThat(salvo.getHashSenha()).isNotEqualTo(SENHA).startsWith("$2a$").hasSize(60);
        assertThat(codificador.matches(SENHA, salvo.getHashSenha())).isTrue();
    }

    @Test
    @DisplayName("duas contas com a mesma senha têm hashes diferentes (sal aleatório)")
    void mesmaSenhaHashesDiferentes() throws Exception {
        cadastrar("Lara", SENHA).andExpect(status().isCreated());
        cadastrar("Bia", SENHA).andExpect(status().isCreated());

        String hashLara = usuarios.findByNomeNormalizado("lara").orElseThrow().getHashSenha();
        String hashBia = usuarios.findByNomeNormalizado("bia").orElseThrow().getHashSenha();
        assertThat(hashLara).isNotEqualTo(hashBia);
    }

    @Test
    @DisplayName("nome já usado, mesmo com outra caixa, devolve 409 em ProblemDetail")
    void nomeDuplicado() throws Exception {
        cadastrar("Lara", SENHA).andExpect(status().isCreated());

        cadastrar("LARA", "outra-senha-2")
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Este nome já está em uso. Escolha outro."));
    }

    @Test
    @DisplayName("senha curta devolve 400 apontando o campo senha")
    void senhaCurta() throws Exception {
        cadastrar("Lara", "1234567")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[*].campo").value(hasItem("senha")))
                .andExpect(jsonPath("$.erros[0].mensagem").value("deve ter pelo menos 8 caracteres"));
    }

    @Test
    @DisplayName("senha acima de 72 bytes devolve 400 (o BCrypt cortaria o resto)")
    void senhaAlemDoLimiteDoBcrypt() throws Exception {
        // 37 letras com acento = 74 bytes em UTF-8, mesmo tendo só 37 caracteres.
        cadastrar("Lara", "é".repeat(37))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].mensagem").value("deve ter no máximo 72 bytes"));
        cadastrar("Lara", "a".repeat(72)).andExpect(status().isCreated());
    }

    @ParameterizedTest(name = "nome \"{0}\" é recusado")
    @ValueSource(strings = {"ab", "nome com espaço", "dezessete-letras!", "abcdefghijklmnopq", "Lara;drop"})
    void nomesInvalidos(String nome) throws Exception {
        cadastrar(nome, SENHA)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("nome"));
    }
}
