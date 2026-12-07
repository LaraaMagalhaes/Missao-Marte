package br.edu.unifor.missaomarte.servidor.saude;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.unifor.missaomarte.servidor.TesteDeApi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.json.JsonCompareMode;

class SaudeApiTest extends TesteDeApi {

    @Test
    @DisplayName("/api/saude responde 200 sem token, e a API continua protegida")
    void saudePublicaSemAbrirAApi() throws Exception {
        mvc.perform(get("/api/saude"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"status\":\"ok\"}", JsonCompareMode.STRICT));

        mvc.perform(get("/api/ranking")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/partidas/minhas")).andExpect(status().isUnauthorized());
    }
}
