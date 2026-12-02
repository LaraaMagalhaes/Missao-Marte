package br.edu.unifor.missaomarte.servidor;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/**
 * Base dos testes de API: sobe o servidor inteiro com o banco em memória e chama as rotas pelo
 * MockMvc, sem rede. {@code @Transactional} desfaz o que cada teste gravou.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public abstract class TesteDeApi {

    protected static final String SENHA = "senha-secreta-1";

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected ObjectMapper json;

    /** POST com corpo JSON montado pelo Jackson (aspas e barras escapadas corretamente). */
    protected ResultActions postar(String rota, Object corpo) throws Exception {
        return mvc.perform(post(rota)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(corpo)));
    }

    protected ResultActions cadastrar(String nome, String senha) throws Exception {
        return postar("/api/usuarios", Map.of("nome", nome, "senha", senha));
    }

    protected ResultActions entrar(String nome, String senha) throws Exception {
        return postar("/api/auth/login", Map.of("nome", nome, "senha", senha));
    }

    /** Cria a conta, entra e devolve o token. */
    protected String contaComToken(String nome) throws Exception {
        cadastrar(nome, SENHA);
        String corpo = entrar(nome, SENHA).andReturn().getResponse().getContentAsString();
        return json.readTree(corpo).get("token").asText();
    }

    protected static String bearer(String token) {
        return "Bearer " + token;
    }

    /** POST /api/partidas com uma partida válida, variando só resultado, pontos e duração. */
    protected ResultActions enviarPartida(String token, String resultado, int pontos, long duracao) throws Exception {
        Map<String, Object> corpo = Map.of(
                "dificuldade", "MEDIO",
                "resultado", resultado,
                "pontuacao", pontos,
                "movimentos", 25,
                "passageirosEntregues", 5,
                "duracaoSegundos", duracao);
        return enviarCorpo(token, corpo);
    }

    protected ResultActions enviarCorpo(String token, Object corpo) throws Exception {
        return mvc.perform(post("/api/partidas")
                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(corpo)));
    }
}
