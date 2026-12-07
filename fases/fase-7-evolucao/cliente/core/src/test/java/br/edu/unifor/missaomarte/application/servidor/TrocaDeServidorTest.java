package br.edu.unifor.missaomarte.application.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TrocaDeServidorTest {

    private static final EnderecoServidor PADRAO = EnderecoServidor.deUrl("http://10.0.2.2:8080");
    private static final EnderecoServidor OUTRO = EnderecoServidor.deUrl("http://192.168.0.5:8080");

    private final ServidorFalso servidor = new ServidorFalso();
    private final ContaDoJogador conta = new ContaDoJogador(servidor);
    private final ServidorEscolhido escolhido = new ServidorEscolhido(PreferenciasEmMemoria::new, Optional.of(PADRAO));
    private final TrocaDeServidor troca = new TrocaDeServidor(escolhido, conta);

    @Test
    @DisplayName("trocar de servidor estando conectado encerra a sessão e revoga o token no servidor antigo")
    void trocarEncerraASessao() {
        RespostaGravada<Sessao> entrada = new RespostaGravada<>();
        conta.criarConta("Lara", "senha-secreta-1", entrada);

        assertTrue(troca.trocarPara(OUTRO));
        assertFalse(conta.conectado());
        assertTrue(servidor.revogados().contains(entrada.valor().token()));
        assertEquals(OUTRO, escolhido.atual());
    }

    @Test
    @DisplayName("salvar o mesmo endereço não desconecta; sem sessão, troca sem avisar")
    void mesmoEnderecoNaoDesconecta() {
        conta.criarConta("Lara", "senha-secreta-1", new RespostaGravada<>());

        assertFalse(troca.trocarPara(PADRAO));
        assertTrue(conta.conectado());

        conta.sair();
        assertFalse(troca.trocarPara(OUTRO));
        assertEquals(OUTRO, escolhido.atual());
    }

    @Test
    @DisplayName("restaurar o padrão também encerra a sessão quando o endereço muda")
    void restaurarPadrao() {
        escolhido.salvar(OUTRO);
        conta.criarConta("Lara", "senha-secreta-1", new RespostaGravada<>());

        assertTrue(troca.restaurarPadrao());
        assertFalse(conta.conectado());
        assertEquals(PADRAO, escolhido.atual());
    }
}
