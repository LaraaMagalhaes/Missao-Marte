package br.edu.unifor.missaomarte.application.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ServidorEscolhidoTest {

    private static final EnderecoServidor DO_LANCADOR = EnderecoServidor.deUrl("http://10.0.2.2:8080");
    private static final EnderecoServidor DO_JOGADOR = EnderecoServidor.deUrl("http://192.168.0.5:9090");

    private final PreferenciasEmMemoria preferencias = new PreferenciasEmMemoria();

    @Test
    @DisplayName("precedência: salvo pelo jogador, depois o padrão do lançador, depois localhost:8080")
    void precedencia() {
        assertEquals(ServidorEscolhido.PADRAO_FIXO, novo(Optional.empty()).atual());
        assertEquals("http://localhost:8080", ServidorEscolhido.PADRAO_FIXO.url());
        assertEquals(DO_LANCADOR, novo(Optional.of(DO_LANCADOR)).atual());

        novo(Optional.of(DO_LANCADOR)).salvar(DO_JOGADOR);
        assertEquals(DO_JOGADOR, novo(Optional.of(DO_LANCADOR)).atual(), "outra execução lê o salvo");
    }

    @Test
    @DisplayName("as preferências só são abertas no primeiro uso, e lidas uma vez")
    void leituraPreguicosa() {
        int[] aberturas = {0};
        ServidorEscolhido escolhido = new ServidorEscolhido(() -> {
            aberturas[0]++;
            return preferencias;
        }, Optional.of(DO_LANCADOR));
        assertEquals(0, aberturas[0], "o construtor não toca nas preferências");

        escolhido.atual();
        int leituras = preferencias.leituras;
        escolhido.atual();

        assertEquals(1, aberturas[0]);
        assertEquals(leituras, preferencias.leituras, "o endereço fica guardado depois da primeira leitura");
    }

    @Test
    @DisplayName("salvar troca na hora e grava só máquina, porta e HTTPS; restaurar volta ao padrão")
    void salvarERestaurar() {
        ServidorEscolhido escolhido = novo(Optional.of(DO_LANCADOR));

        escolhido.salvar(DO_JOGADOR);
        assertEquals(DO_JOGADOR, escolhido.atual());
        assertTrue(escolhido.personalizado());
        assertEquals(Set.of("servidor.maquina", "servidor.porta", "servidor.https"), preferencias.valores.keySet());
        assertFalse(preferencias.valores.keySet().stream().anyMatch(chave -> chave.contains("senha") || chave.contains("token")));

        escolhido.restaurarPadrao();
        assertEquals(DO_LANCADOR, escolhido.atual());
        assertFalse(escolhido.personalizado());
        assertTrue(preferencias.valores.isEmpty());
    }

    @Test
    @DisplayName("valor salvo inválido ou incompleto é ignorado")
    void salvoInvalidoIgnorado() {
        preferencias.gravar("servidor.maquina", "meu servidor");
        preferencias.gravar("servidor.porta", "8080");
        preferencias.gravar("servidor.https", "false");
        assertEquals(DO_LANCADOR, novo(Optional.of(DO_LANCADOR)).atual());

        preferencias.gravar("servidor.maquina", "192.168.0.5");
        preferencias.gravar("servidor.porta", "abc");
        assertEquals(DO_LANCADOR, novo(Optional.of(DO_LANCADOR)).atual());

        preferencias.gravar("servidor.porta", "9090");
        preferencias.gravar("servidor.https", "talvez");
        assertEquals(DO_LANCADOR, novo(Optional.of(DO_LANCADOR)).atual());

        preferencias.apagar("servidor.https");
        assertEquals(DO_LANCADOR, novo(Optional.of(DO_LANCADOR)).atual());
    }

    private ServidorEscolhido novo(Optional<EnderecoServidor> padrao) {
        return new ServidorEscolhido(() -> preferencias, padrao);
    }
}
