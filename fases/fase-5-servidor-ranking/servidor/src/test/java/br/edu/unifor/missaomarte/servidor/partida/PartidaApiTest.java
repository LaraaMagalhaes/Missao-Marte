package br.edu.unifor.missaomarte.servidor.partida;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.unifor.missaomarte.servidor.TesteDeApi;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.ResultActions;

class PartidaApiTest extends TesteDeApi {

    @Test
    @DisplayName("registra a partida em nome do dono do token, ignorando um usuário no corpo")
    void registraParaODonoDoToken() throws Exception {
        String lara = contaComToken("Lara");
        String bia = contaComToken("Bia");
        Map<String, Object> corpo = new HashMap<>(Map.of(
                "dificuldade", "DIFICIL", "resultado", "VITORIA", "pontuacao", 71,
                "movimentos", 40, "passageirosEntregues", 5, "duracaoSegundos", 93));
        corpo.put("usuario", "Bia");

        enviarCorpo(lara, corpo)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.dificuldade").value("DIFICIL"))
                .andExpect(jsonPath("$.pontuacao").value(71))
                .andExpect(jsonPath("$.passageirosEntregues").value(5))
                .andExpect(jsonPath("$.registradaEm").isString());

        historico(lara).andExpect(jsonPath("$", hasSize(1)));
        historico(bia).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("campo ausente, enum desconhecido e valor fora da faixa devolvem 400")
    void validaOCorpo() throws Exception {
        String token = contaComToken("Lara");

        enviarCorpo(token, Map.of("dificuldade", "MEDIO", "resultado", "VITORIA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[*].campo",
                        containsInAnyOrder("duracaoSegundos", "movimentos", "passageirosEntregues", "pontuacao")));
        enviarCorpo(token, Map.of("dificuldade", "IMPOSSIVEL", "resultado", "VITORIA", "pontuacao", 10,
                "movimentos", 1, "passageirosEntregues", 1, "duracaoSegundos", 1))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"));
        enviarPartida(token, "VITORIA", 999_999, 10)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("pontuacao"));
    }

    @Test
    @DisplayName("histórico traz só as partidas do próprio jogador, da mais recente para a mais antiga")
    void historicoIsoladoEOrdenado() throws Exception {
        String lara = contaComToken("Lara");
        String bia = contaComToken("Bia");
        enviarPartida(lara, "VITORIA", 30, 60);
        enviarPartida(bia, "VITORIA", 99, 60);
        enviarPartida(lara, "DERROTA", 0, 45);
        enviarPartida(lara, "VITORIA", 42, 50);

        historico(lara)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].pontuacao").value(42))
                .andExpect(jsonPath("$[1].resultado").value("DERROTA"))
                .andExpect(jsonPath("$[2].pontuacao").value(30));
        historico(bia).andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].pontuacao").value(99));
    }

    @Test
    @DisplayName("histórico paginado aceita no máximo 50 por página")
    void historicoPaginado() throws Exception {
        String lara = contaComToken("Lara");
        for (int i = 1; i <= 3; i++) {
            enviarPartida(lara, "VITORIA", i, 10);
        }

        mvc.perform(get("/api/partidas/minhas?pagina=1&tamanho=2").header(HttpHeaders.AUTHORIZATION, bearer(lara)))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].pontuacao").value(1));
        mvc.perform(get("/api/partidas/minhas?tamanho=51").header(HttpHeaders.AUTHORIZATION, bearer(lara)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("tamanho"));
    }

    private ResultActions historico(String token) throws Exception {
        return mvc.perform(get("/api/partidas/minhas").header(HttpHeaders.AUTHORIZATION, bearer(token)));
    }
}
