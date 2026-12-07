package br.edu.unifor.missaomarte.servidor.ranking;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.unifor.missaomarte.servidor.TesteDeApi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.ResultActions;

class RankingApiTest extends TesteDeApi {

    @Test
    @DisplayName("ranking exige token")
    void exigeToken() throws Exception {
        mvc.perform(get("/api/ranking")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("uma linha por jogador com a melhor vitória; derrotas e pontos <= 0 ficam fora")
    void melhorVitoriaDeCadaJogador() throws Exception {
        String lara = contaComToken("Lara");
        String bia = contaComToken("Bia");
        String caio = contaComToken("Caio");
        enviarPartida(lara, "VITORIA", 30, 60);
        enviarPartida(lara, "VITORIA", 55, 90);
        enviarPartida(lara, "DERROTA", 80, 20);
        enviarPartida(bia, "VITORIA", 40, 70);
        enviarPartida(caio, "VITORIA", 0, 70);
        enviarPartida(caio, "DERROTA", 90, 70);

        ranking(lara)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].jogador", contains("Lara", "Bia")))
                .andExpect(jsonPath("$[*].pontuacao", contains(55, 40)))
                .andExpect(jsonPath("$[0].posicao").value(1))
                .andExpect(jsonPath("$[0].id").doesNotExist())
                .andExpect(jsonPath("$[0].usuario").doesNotExist());
    }

    @Test
    @DisplayName("no empate de pontos, quem fez primeiro fica à frente, também dentro do mesmo jogador")
    void empateQuemFezPrimeiro() throws Exception {
        String lara = contaComToken("Lara");
        String bia = contaComToken("Bia");
        enviarPartida(bia, "VITORIA", 50, 120);
        enviarPartida(lara, "VITORIA", 50, 30);
        enviarPartida(bia, "VITORIA", 50, 10);

        ranking(lara)
                .andExpect(jsonPath("$[*].jogador", contains("Bia", "Lara")))
                .andExpect(jsonPath("$[0].duracaoSegundos").value(120));
    }

    @Test
    @DisplayName("mostra no máximo 10 jogadores")
    void limiteDeDez() throws Exception {
        String ultimo = null;
        for (int i = 1; i <= 12; i++) {
            ultimo = contaComToken("Piloto" + i);
            enviarPartida(ultimo, "VITORIA", i * 10, 60);
        }

        ranking(ultimo)
                .andExpect(jsonPath("$", hasSize(10)))
                .andExpect(jsonPath("$[0].jogador").value("Piloto12"))
                .andExpect(jsonPath("$[9].jogador").value("Piloto3"));
    }

    private ResultActions ranking(String token) throws Exception {
        return mvc.perform(get("/api/ranking").header(HttpHeaders.AUTHORIZATION, bearer(token)));
    }
}
