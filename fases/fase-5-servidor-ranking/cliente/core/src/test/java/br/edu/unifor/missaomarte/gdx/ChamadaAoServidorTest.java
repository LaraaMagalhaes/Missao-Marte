package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.servidor.FalhaServidor;
import br.edu.unifor.missaomarte.application.servidor.RespostaServidor;
import br.edu.unifor.missaomarte.gdx.ChamadaAoServidor.Estado;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChamadaAoServidorTest {

    private final ChamadaAoServidor<String> chamada = new ChamadaAoServidor<>();

    @Test
    @DisplayName("ociosa, carregando e pronta com o valor; o aviso de término roda uma vez")
    void caminhoDeSucesso() {
        int[] avisos = {0};
        assertEquals(Estado.OCIOSA, chamada.estado());

        RespostaServidor<String> resposta = chamada.iniciar(() -> avisos[0]++);
        assertTrue(chamada.ocupada());

        resposta.sucesso("ok");
        resposta.sucesso("de novo");
        assertTrue(chamada.pronta());
        assertEquals(Optional.of("ok"), chamada.valor());
        assertEquals(1, avisos[0]);
    }

    @Test
    @DisplayName("falha de conexão permite tentar de novo; credencial errada não")
    void falhas() {
        chamada.iniciar().falha(FalhaServidor.semConexao());
        assertTrue(chamada.falhou());
        assertTrue(chamada.podeTentarDeNovo());

        chamada.iniciar().falha(new FalhaServidor(FalhaServidor.Tipo.NAO_AUTORIZADO, "Usuário ou senha inválidos."));
        assertFalse(chamada.podeTentarDeNovo());
        assertEquals("Usuário ou senha inválidos.", chamada.falha().orElseThrow().mensagem());
    }

    @Test
    @DisplayName("resposta atrasada de uma tentativa antiga é ignorada")
    void respostaAntigaIgnorada() {
        RespostaServidor<String> primeira = chamada.iniciar();
        RespostaServidor<String> segunda = chamada.iniciar();

        primeira.falha(FalhaServidor.semConexao());
        assertTrue(chamada.ocupada(), "a primeira tentativa não conta mais");

        segunda.sucesso("ok");
        assertEquals(Optional.of("ok"), chamada.valor());
        assertEquals(Optional.empty(), chamada.falha());

        RespostaServidor<String> terceira = chamada.iniciar();
        chamada.limpar();
        terceira.sucesso("tarde demais");
        assertEquals(Estado.OCIOSA, chamada.estado());
        assertEquals(Optional.empty(), chamada.valor());
    }
}
