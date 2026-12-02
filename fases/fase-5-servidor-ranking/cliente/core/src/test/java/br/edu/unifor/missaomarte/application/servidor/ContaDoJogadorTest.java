package br.edu.unifor.missaomarte.application.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.EstadoPartida;
import br.edu.unifor.missaomarte.application.ResumoPartida;
import br.edu.unifor.missaomarte.application.servidor.ContaDoJogador.Destino;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ContaDoJogadorTest {

    private static final String SENHA = "senha-secreta-1";

    private final ServidorFalso servidor = new ServidorFalso();
    private final ContaDoJogador conta = new ContaDoJogador(servidor);

    @Test
    @DisplayName("convidado: só a vitória vai para o ranking local, como na Fase 4")
    void convidadoUsaORankingLocal() {
        assertFalse(conta.conectado());
        assertEquals(Optional.empty(), conta.nome());
        assertEquals(Destino.RANKING_LOCAL, conta.destino(resumo(EstadoPartida.VITORIA)));
        assertEquals(Destino.NENHUM, conta.destino(resumo(EstadoPartida.DERROTA)));
        assertEquals(Destino.NENHUM, conta.destino(resumo(EstadoPartida.ABORTADA)));
    }

    @Test
    @DisplayName("criar conta já entra; conectado, vitória e derrota vão para o servidor e abortada não")
    void criarContaEntraSozinho() {
        RespostaGravada<Sessao> resposta = new RespostaGravada<>();
        conta.criarConta("Lara", SENHA, resposta);

        assertEquals("Lara", resposta.valor().nome());
        assertTrue(conta.conectado());
        assertEquals(Optional.of("Lara"), conta.nome());
        assertEquals(Destino.SERVIDOR, conta.destino(resumo(EstadoPartida.VITORIA)));
        assertEquals(Destino.SERVIDOR, conta.destino(resumo(EstadoPartida.DERROTA)));
        assertEquals(Destino.NENHUM, conta.destino(resumo(EstadoPartida.ABORTADA)));
    }

    @Test
    @DisplayName("nome em uso e senha errada: continua convidado e recebe a mensagem do servidor")
    void falhasDeEntradaMantemConvidado() {
        conta.criarConta("Lara", SENHA, new RespostaGravada<>());
        conta.sair();

        RespostaGravada<Sessao> repetido = new RespostaGravada<>();
        conta.criarConta("LARA", SENHA, repetido);
        RespostaGravada<Sessao> senhaErrada = new RespostaGravada<>();
        conta.entrar("Lara", "outra-senha", senhaErrada);

        assertEquals(FalhaServidor.Tipo.CONFLITO, repetido.falha().tipo());
        assertEquals("Usuário ou senha inválidos.", senhaErrada.falha().mensagem());
        assertFalse(senhaErrada.falha().podeTentarDeNovo());
        assertFalse(conta.conectado());
    }

    @Test
    @DisplayName("servidor desligado: falha de conexão que permite tentar de novo, e o jogo segue como convidado")
    void servidorDesligado() {
        servidor.desligar();
        RespostaGravada<Sessao> resposta = new RespostaGravada<>();
        conta.entrar("Lara", SENHA, resposta);

        assertEquals(FalhaServidor.Tipo.SEM_CONEXAO, resposta.falha().tipo());
        assertEquals("Não foi possível conectar ao servidor.", resposta.falha().mensagem());
        assertTrue(resposta.falha().podeTentarDeNovo());
        assertFalse(conta.conectado());
        assertEquals(Destino.RANKING_LOCAL, conta.destino(resumo(EstadoPartida.VITORIA)));
    }

    @Test
    @DisplayName("partida enviada chega ao servidor e aparece no histórico do próprio jogador")
    void enviaEConsultaHistorico() {
        conta.criarConta("Lara", SENHA, new RespostaGravada<>());
        RespostaGravada<Void> envio = new RespostaGravada<>();
        conta.enviarPartida(resumo(EstadoPartida.VITORIA), envio);
        conta.enviarPartida(resumo(EstadoPartida.DERROTA), new RespostaGravada<>());

        assertEquals(1, envio.chamadas());
        assertEquals(2, servidor.partidasDe("Lara").size());
        RespostaGravada<List<PartidaDoHistorico>> historico = new RespostaGravada<>();
        conta.buscarHistorico(historico);
        assertFalse(historico.valor().get(0).vitoria(), "mais recente primeiro");
        assertTrue(historico.valor().get(1).vitoria());
    }

    @Test
    @DisplayName("token vencido: a chamada falha com 'sessão expirou' e o jogador volta a ser convidado")
    void tokenVencidoDescartaASessao() {
        conta.criarConta("Lara", SENHA, new RespostaGravada<>());
        servidor.vencerTokens();

        RespostaGravada<List<LinhaRankingGlobal>> ranking = new RespostaGravada<>();
        conta.buscarRanking(ranking);

        assertEquals(FalhaServidor.Tipo.NAO_AUTORIZADO, ranking.falha().tipo());
        assertEquals(ContaDoJogador.SESSAO_EXPIRADA, ranking.falha().mensagem());
        assertFalse(conta.conectado());
    }

    @Test
    @DisplayName("sair revoga o token no servidor e, mesmo com o servidor fora, o jogo esquece a sessão")
    void sairDaConta() {
        RespostaGravada<Sessao> entrada = new RespostaGravada<>();
        conta.criarConta("Lara", SENHA, entrada);
        conta.sair();
        assertFalse(conta.conectado());
        assertTrue(servidor.revogados().contains(entrada.valor().token()));

        conta.entrar("Lara", SENHA, new RespostaGravada<>());
        servidor.desligar();
        conta.sair();
        assertFalse(conta.conectado());
    }

    @Test
    @DisplayName("chamada protegida sem ninguém conectado falha na hora, sem ir ao servidor")
    void semSessaoNaoChamaOServidor() {
        RespostaGravada<List<PartidaDoHistorico>> historico = new RespostaGravada<>();
        conta.buscarHistorico(historico);

        assertEquals(FalhaServidor.Tipo.NAO_AUTORIZADO, historico.falha().tipo());
        assertEquals(1, historico.chamadas());
    }

    static ResumoPartida resumo(EstadoPartida estado) {
        boolean venceu = estado == EstadoPartida.VITORIA;
        return new ResumoPartida("Lara", Dificuldade.MEDIO, venceu ? 42 : 0, 28, venceu ? 5 : 2, 75, estado);
    }
}
