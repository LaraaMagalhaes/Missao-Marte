package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.servidor.EnderecoInvalidoException;
import br.edu.unifor.missaomarte.application.servidor.EnderecoServidor;
import br.edu.unifor.missaomarte.gdx.FormularioServidor.Campo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FormularioServidorTest {

    private final FormularioServidor formulario = new FormularioServidor(EnderecoServidor.deUrl("http://10.0.2.2:8080"));

    @Test
    @DisplayName("começa com o endereço em uso")
    void comecaComOAtual() {
        assertEquals("10.0.2.2", formulario.maquina());
        assertEquals("8080", formulario.porta());
        assertFalse(formulario.https());
        assertEquals(Campo.MAQUINA, formulario.campo());
    }

    @Test
    @DisplayName("máquina aceita letras, números, ponto e hífen; porta só dígitos, até 5")
    void caracteresELimites() {
        formulario.definirTexto(Campo.MAQUINA, "");
        assertTrue(formulario.digitar('a'));
        assertTrue(formulario.digitar('-'));
        assertTrue(formulario.digitar('.'));
        assertFalse(formulario.digitar(' '));
        assertFalse(formulario.digitar('/'));
        assertFalse(formulario.digitar('@'));
        assertFalse(formulario.digitar(':'));
        assertFalse(formulario.digitar('ç'));

        formulario.proximoCampo();
        formulario.definirTexto(Campo.PORTA, "");
        for (char c : "1234567".toCharArray()) {
            formulario.digitar(c);
        }
        assertFalse(formulario.digitar('x'));
        assertEquals("12345", formulario.porta());
    }

    @Test
    @DisplayName("definir texto aplica as mesmas regras e descarta o que seria recusado")
    void definirTexto() {
        formulario.definirTexto(Campo.MAQUINA, "http://x/a@b");
        formulario.definirTexto(Campo.PORTA, "80a80 ");

        assertEquals("httpxab", formulario.maquina());
        assertEquals("8080", formulario.porta());
        assertEquals(Campo.MAQUINA, formulario.campo(), "o foco não muda");
    }

    @Test
    @DisplayName("montar valida: campos vazios, IP inválido e porta fora da faixa trazem a mensagem")
    void montarComValidacao() {
        formulario.definirTexto(Campo.MAQUINA, "jogo.exemplo.com");
        formulario.definirTexto(Campo.PORTA, "443");
        formulario.alternarHttps();
        assertEquals(EnderecoServidor.deUrl("https://jogo.exemplo.com"), formulario.montar());

        formulario.definirTexto(Campo.MAQUINA, "");
        assertEquals("Informe o endereço do servidor.",
                assertThrows(EnderecoInvalidoException.class, formulario::montar).getMessage());
        formulario.definirTexto(Campo.MAQUINA, "300.1.1.1");
        assertThrows(EnderecoInvalidoException.class, formulario::montar);
        formulario.definirTexto(Campo.MAQUINA, "10.0.2.2");
        formulario.definirTexto(Campo.PORTA, "99999");
        assertThrows(EnderecoInvalidoException.class, formulario::montar);
        formulario.definirTexto(Campo.PORTA, "");
        assertEquals("Informe a porta.", assertThrows(EnderecoInvalidoException.class, formulario::montar).getMessage());
    }

    @Test
    @DisplayName("apagar age só no campo em foco; focar e carregar trocam o estado")
    void apagarFocarCarregar() {
        formulario.focar(Campo.PORTA);
        formulario.apagar();
        assertEquals("808", formulario.porta());
        assertEquals("10.0.2.2", formulario.maquina());

        formulario.carregar(EnderecoServidor.deUrl("https://exemplo.com:8443"));
        assertEquals("exemplo.com", formulario.maquina());
        assertEquals("8443", formulario.porta());
        assertTrue(formulario.https());
    }
}
