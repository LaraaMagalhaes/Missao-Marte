package br.edu.unifor.missaomarte.application.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EnderecoServidorTest {

    @Test
    @DisplayName("monta a URL, sem a porta quando ela é a padrão do protocolo")
    void urlMontada() {
        assertEquals("http://10.0.2.2:8080", new EnderecoServidor("10.0.2.2", 8080, false).url());
        assertEquals("https://jogo.exemplo.com", new EnderecoServidor("jogo.exemplo.com", 443, true).url());
        assertEquals("http://servidor", new EnderecoServidor("servidor", 80, false).url());
        assertEquals("https://jogo.exemplo.com:8443", new EnderecoServidor("jogo.exemplo.com", 8443, true).url());
    }

    @Test
    @DisplayName("normaliza espaços nas pontas e maiúsculas; endereços iguais depois disso são iguais")
    void normalizacaoEIgualdade() {
        EnderecoServidor digitado = new EnderecoServidor("  Jogo.Exemplo.COM ", 8080, false);

        assertEquals("jogo.exemplo.com", digitado.maquina());
        assertEquals(new EnderecoServidor("jogo.exemplo.com", 8080, false), digitado);
        assertFalse(digitado.equals(new EnderecoServidor("jogo.exemplo.com", 8080, true)));
    }

    @ParameterizedTest(name = "\"{0}\" é recusado")
    @ValueSource(strings = {"", "  ", "256.1.1.1", "1.2.3", "1.2.3.4.5", "meu servidor", "x/a@b", "a@b",
        "-inicio.com", "fim-.com", "dois..pontos", "http://x", "exemplo.com:8080", "ção.com"})
    void maquinasInvalidas(String maquina) {
        assertThrows(EnderecoInvalidoException.class, () -> new EnderecoServidor(maquina, 8080, false));
    }

    @Test
    @DisplayName("porta fora de 1 a 65535 é recusada, com mensagem para o jogador")
    void portaForaDaFaixa() {
        EnderecoInvalidoException erro = assertThrows(EnderecoInvalidoException.class,
                () -> new EnderecoServidor("localhost", 0, false));

        assertEquals("A porta deve ser um número de 1 a 65535.", erro.getMessage());
        assertThrows(EnderecoInvalidoException.class, () -> new EnderecoServidor("localhost", 65_536, false));
        assertEquals(65_535, new EnderecoServidor("localhost", 65_535, false).porta());
    }

    @Test
    @DisplayName("deUrl lê http e https, com e sem porta, e recusa caminho, usuário e outros protocolos")
    void deUrl() {
        assertEquals(new EnderecoServidor("10.0.2.2", 8080, false), EnderecoServidor.deUrl("http://10.0.2.2:8080"));
        assertEquals(new EnderecoServidor("jogo.exemplo.com", 443, true), EnderecoServidor.deUrl("https://jogo.exemplo.com/"));
        assertEquals(80, EnderecoServidor.deUrl("http://localhost").porta());

        assertThrows(EnderecoInvalidoException.class, () -> EnderecoServidor.deUrl("http://x/a@b"));
        assertThrows(EnderecoInvalidoException.class, () -> EnderecoServidor.deUrl("http://usuario@exemplo.com"));
        assertThrows(EnderecoInvalidoException.class, () -> EnderecoServidor.deUrl("ftp://exemplo.com"));
        assertThrows(EnderecoInvalidoException.class, () -> EnderecoServidor.deUrl("http://exemplo.com:99999"));
        assertThrows(EnderecoInvalidoException.class, () -> EnderecoServidor.deUrl(null));
    }

    @Test
    @DisplayName("reconhece a própria máquina e as redes privadas; o resto é público")
    void redesPrivadas() {
        for (String local : new String[] {"localhost", "127.0.0.1", "10.0.2.2", "172.16.0.1", "172.31.255.1",
            "192.168.0.5", "169.254.1.1"}) {
            assertTrue(new EnderecoServidor(local, 8080, false).redeLocal(), local);
        }
        for (String publico : new String[] {"8.8.8.8", "172.32.0.1", "172.15.0.1", "192.169.0.1", "jogo.exemplo.com"}) {
            assertFalse(new EnderecoServidor(publico, 8080, false).redeLocal(), publico);
        }
    }

    @Test
    @DisplayName("aviso de HTTP só para HTTP fora da rede local")
    void avisoDeHttp() {
        assertTrue(new EnderecoServidor("jogo.exemplo.com", 8080, false).precisaDeAvisoDeHttp());
        assertFalse(new EnderecoServidor("jogo.exemplo.com", 443, true).precisaDeAvisoDeHttp());
        assertFalse(new EnderecoServidor("192.168.0.5", 8080, false).precisaDeAvisoDeHttp());
    }
}
