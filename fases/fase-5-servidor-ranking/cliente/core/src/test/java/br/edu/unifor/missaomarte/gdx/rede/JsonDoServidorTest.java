package br.edu.unifor.missaomarte.gdx.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.servidor.FalhaServidor;
import br.edu.unifor.missaomarte.application.servidor.LinhaRankingGlobal;
import br.edu.unifor.missaomarte.application.servidor.PartidaDoHistorico;
import br.edu.unifor.missaomarte.application.servidor.PartidaParaEnvio;
import br.edu.unifor.missaomarte.application.servidor.Sessao;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Conversão de JSON sem rede, janela nem OpenGL. */
class JsonDoServidorTest {

    private final JsonDoServidor json = new JsonDoServidor();
    private final JsonReader leitor = new JsonReader();

    @Test
    @DisplayName("credenciais viram JSON válido mesmo com aspas, barra e acento na senha")
    void credenciaisEscapadas() {
        String senha = "a\"b\\c}ção";
        JsonValue lido = leitor.parse(json.credenciais("Lara", senha));

        assertEquals("Lara", lido.getString("nome"));
        assertEquals(senha, lido.getString("senha"));
        assertEquals(2, lido.size);
    }

    @Test
    @DisplayName("partida vira JSON com números sem aspas, inclusive negativos, e os nomes da API")
    void partidaParaJson() {
        String texto = json.partida(new PartidaParaEnvio(Dificuldade.DIFICIL, false, -5, 40, 2, 61));
        JsonValue lido = leitor.parse(texto);

        assertTrue(texto.contains("\"pontuacao\":-5"), texto);
        assertEquals("DIFICIL", lido.getString("dificuldade"));
        assertEquals("DERROTA", lido.getString("resultado"));
        assertEquals(40, lido.getInt("movimentos"));
        assertEquals(2, lido.getInt("passageirosEntregues"));
        assertEquals(61, lido.getLong("duracaoSegundos"));
        assertFalse(texto.contains("piloto"), "o dono vem do token, não do corpo");
    }

    @Test
    @DisplayName("lê a sessão do login e recusa resposta sem token")
    void leSessao() {
        Sessao sessao = json.lerSessao(
                "{\"token\":\"abc-123\",\"tipo\":\"Bearer\",\"expiraEm\":\"2026-12-02T20:00:00Z\",\"nome\":\"Lara\"}");

        assertEquals(new Sessao("Lara", "abc-123"), sessao);
        assertEquals("Lara", json.lerNomeCadastrado("{\"id\":1,\"nome\":\"Lara\"}"));
        assertThrows(IllegalArgumentException.class, () -> json.lerSessao("{\"nome\":\"Lara\"}"));
        assertThrows(IllegalArgumentException.class, () -> json.lerSessao("<html>erro</html>"));
    }

    @Test
    @DisplayName("lê histórico e ranking, inclusive listas vazias")
    void leListas() {
        List<PartidaDoHistorico> historico = json.lerHistorico("[{\"id\":2,\"dificuldade\":\"MEDIO\","
                + "\"resultado\":\"DERROTA\",\"pontuacao\":0,\"movimentos\":45,\"passageirosEntregues\":2,"
                + "\"duracaoSegundos\":60,\"registradaEm\":\"2026-12-02T18:27:01.934747Z\"}]");
        List<LinhaRankingGlobal> ranking = json.lerRanking("[{\"posicao\":1,\"jogador\":\"Lara\",\"pontuacao\":42,"
                + "\"dificuldade\":\"FACIL\",\"passageirosEntregues\":4,\"duracaoSegundos\":75,"
                + "\"registradaEm\":\"2026-12-02T18:27:01Z\"}]");

        assertEquals(new PartidaDoHistorico(Dificuldade.MEDIO, false, 0, 45, 2, 60,
                Instant.parse("2026-12-02T18:27:01.934747Z")), historico.get(0));
        assertEquals(new LinhaRankingGlobal(1, "Lara", 42, Dificuldade.FACIL, 4, 75,
                Instant.parse("2026-12-02T18:27:01Z")), ranking.get(0));
        assertEquals(List.of(), json.lerHistorico("[]"));
        assertEquals(List.of(), json.lerRanking("[]"));
    }

    @Test
    @DisplayName("mensagem de erro sai do primeiro campo inválido ou do detail do ProblemDetail")
    void mensagemDoProblemDetail() {
        FalhaServidor campo = json.falha(400, "{\"status\":400,\"detail\":\"Um ou mais campos são inválidos.\","
                + "\"erros\":[{\"campo\":\"senha\",\"mensagem\":\"deve ter pelo menos 8 caracteres\"}]}");
        FalhaServidor detalhe = json.falha(409, "{\"status\":409,\"detail\":\"Este nome já está em uso. Escolha outro.\"}");

        assertEquals(new FalhaServidor(FalhaServidor.Tipo.DADOS_INVALIDOS, "Senha deve ter pelo menos 8 caracteres."), campo);
        assertEquals(new FalhaServidor(FalhaServidor.Tipo.CONFLITO, "Este nome já está em uso. Escolha outro."), detalhe);
    }

    @Test
    @DisplayName("sem ProblemDetail, usa o texto padrão do código e nunca mostra o corpo bruto")
    void textosPadrao() {
        FalhaServidor html = json.falha(502, "<html><body>Bad Gateway segredo-interno</body></html>");

        assertEquals(new FalhaServidor(FalhaServidor.Tipo.ERRO_SERVIDOR,
                "O servidor teve um problema. Tente novamente mais tarde."), html);
        assertEquals(FalhaServidor.Tipo.NAO_AUTORIZADO, json.falha(401, "").tipo());
        assertEquals("Não autorizado. Entre novamente.", json.falha(401, null).mensagem());
        assertEquals("Resposta inesperada do servidor (código 404).", json.falha(404, "nada").mensagem());
    }
}
