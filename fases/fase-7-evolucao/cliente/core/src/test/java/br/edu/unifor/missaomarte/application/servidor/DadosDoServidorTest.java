package br.edu.unifor.missaomarte.application.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.EstadoPartida;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DadosDoServidorTest {

    @Test
    @DisplayName("partida para envio sai do resumo, sem o nome do piloto; abortada ou em andamento é recusada")
    void partidaParaEnvio() {
        PartidaParaEnvio vitoria = PartidaParaEnvio.de(ContaDoJogadorTest.resumo(EstadoPartida.VITORIA));

        assertEquals(new PartidaParaEnvio(Dificuldade.MEDIO, true, 42, 28, 5, 75), vitoria);
        assertFalse(PartidaParaEnvio.de(ContaDoJogadorTest.resumo(EstadoPartida.DERROTA)).vitoria());
        assertThrows(IllegalArgumentException.class,
                () -> PartidaParaEnvio.de(ContaDoJogadorTest.resumo(EstadoPartida.ABORTADA)));
        assertThrows(IllegalArgumentException.class,
                () -> PartidaParaEnvio.de(ContaDoJogadorTest.resumo(EstadoPartida.EM_ANDAMENTO)));
    }

    @Test
    @DisplayName("a sessão não mostra o token no toString e exige nome e token")
    void sessaoSemTokenNoTexto() {
        Sessao sessao = new Sessao("Lara", "abc123segredo");

        assertEquals("Sessao[nome=Lara, token=***]", sessao.toString());
        assertThrows(IllegalArgumentException.class, () -> new Sessao("Lara", " "));
        assertThrows(IllegalArgumentException.class, () -> new Sessao("", "abc"));
    }

    @Test
    @DisplayName("só falhas de conexão ou do servidor oferecem 'tentar de novo'; linha do ranking compara nome sem caixa")
    void falhasELinhas() {
        assertTrue(FalhaServidor.semConexao().podeTentarDeNovo());
        assertTrue(new FalhaServidor(FalhaServidor.Tipo.ERRO_SERVIDOR, "x").podeTentarDeNovo());
        assertFalse(new FalhaServidor(FalhaServidor.Tipo.DADOS_INVALIDOS, "x").podeTentarDeNovo());
        assertFalse(new FalhaServidor(FalhaServidor.Tipo.NAO_AUTORIZADO, "x").podeTentarDeNovo());

        LinhaRankingGlobal linha = new LinhaRankingGlobal(1, "Lara", 42, Dificuldade.FACIL, 4, 30, Instant.EPOCH);
        assertTrue(linha.doJogador("lara"));
        assertFalse(linha.doJogador("Bia"));
    }
}
