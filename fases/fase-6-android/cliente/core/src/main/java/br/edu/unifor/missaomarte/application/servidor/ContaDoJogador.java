package br.edu.unifor.missaomarte.application.servidor;

import br.edu.unifor.missaomarte.application.EstadoPartida;
import br.edu.unifor.missaomarte.application.ResumoPartida;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Modo do jogador (convidado ou conectado) e as regras que dependem dele. É a única classe que
 * guarda a {@link Sessao}; as telas perguntam aqui e nunca decidem sozinhas.
 *
 * <p>Regras:
 * <ul>
 *   <li>Sem sessão o jogador é convidado e o jogo funciona como na Fase 4 (Top 5 local).</li>
 *   <li>Criar conta já entra nela.</li>
 *   <li>Conectado, vitória e derrota vão para o servidor e não para o ranking local.</li>
 *   <li>Resposta "não autorizado" numa chamada protegida descarta a sessão (token vencido ou
 *       revogado): o jogador volta a ser convidado.</li>
 *   <li>Sair da conta descarta a sessão na hora, mesmo sem resposta do servidor.</li>
 * </ul>
 *
 * <p>Não é segura para várias threads: o adaptador entrega os callbacks na thread de desenho,
 * a mesma que chama estes métodos.
 */
public final class ContaDoJogador {

    /** Para onde vai o resultado de uma partida encerrada. */
    public enum Destino {
        /** Partida abortada, ou derrota de convidado: não é gravada. */
        NENHUM,
        /** Vitória de convidado: Top 5 local, como na Fase 4. */
        RANKING_LOCAL,
        /** Vitória ou derrota de quem está conectado. */
        SERVIDOR
    }

    public static final String SESSAO_EXPIRADA = "Sua sessão expirou. Entre novamente.";

    private final ServidorRanking servidor;
    private Sessao sessao;

    public ContaDoJogador(ServidorRanking servidor) {
        this.servidor = Objects.requireNonNull(servidor, "servidor");
    }

    public boolean conectado() {
        return sessao != null;
    }

    public Optional<Sessao> sessao() {
        return Optional.ofNullable(sessao);
    }

    /** Nome da conta, se houver alguém conectado. */
    public Optional<String> nome() {
        return sessao().map(Sessao::nome);
    }

    public Destino destino(ResumoPartida resumo) {
        Objects.requireNonNull(resumo, "resumo");
        EstadoPartida estado = resumo.estado();
        if (estado != EstadoPartida.VITORIA && estado != EstadoPartida.DERROTA) {
            return Destino.NENHUM;
        }
        if (conectado()) {
            return Destino.SERVIDOR;
        }
        return resumo.vitoria() ? Destino.RANKING_LOCAL : Destino.NENHUM;
    }

    public void entrar(String nome, String senha, RespostaServidor<Sessao> resposta) {
        servidor.entrar(nome, senha, new RespostaServidor<>() {
            @Override
            public void sucesso(Sessao nova) {
                sessao = nova;
                resposta.sucesso(nova);
            }

            @Override
            public void falha(FalhaServidor falha) {
                resposta.falha(falha);
            }
        });
    }

    /** Cadastra e, dando certo, entra com as mesmas credenciais. */
    public void criarConta(String nome, String senha, RespostaServidor<Sessao> resposta) {
        servidor.cadastrar(nome, senha, new RespostaServidor<>() {
            @Override
            public void sucesso(String nomeGravado) {
                entrar(nomeGravado, senha, resposta);
            }

            @Override
            public void falha(FalhaServidor falha) {
                resposta.falha(falha);
            }
        });
    }

    /** Volta a ser convidado. O aviso ao servidor é feito em segundo plano e o resultado é ignorado. */
    public void sair() {
        Sessao atual = sessao;
        sessao = null;
        if (atual != null) {
            servidor.sair(atual, new RespostaServidor<>() {
                @Override
                public void sucesso(Void nada) {
                }

                @Override
                public void falha(FalhaServidor falha) {
                    // O token continuaria valendo até expirar; o jogo já o esqueceu.
                }
            });
        }
    }

    public void enviarPartida(ResumoPartida resumo, RespostaServidor<Void> resposta) {
        PartidaParaEnvio partida = PartidaParaEnvio.de(resumo);
        comSessao(resposta, atual -> servidor.enviarPartida(atual, partida, protegida(resposta)));
    }

    public void buscarHistorico(RespostaServidor<List<PartidaDoHistorico>> resposta) {
        comSessao(resposta, atual -> servidor.buscarHistorico(atual, protegida(resposta)));
    }

    public void buscarRanking(RespostaServidor<List<LinhaRankingGlobal>> resposta) {
        comSessao(resposta, atual -> servidor.buscarRanking(atual, protegida(resposta)));
    }

    private interface Chamada {
        void com(Sessao sessao);
    }

    private <T> void comSessao(RespostaServidor<T> resposta, Chamada chamada) {
        if (sessao == null) {
            resposta.falha(new FalhaServidor(FalhaServidor.Tipo.NAO_AUTORIZADO, SESSAO_EXPIRADA));
            return;
        }
        chamada.com(sessao);
    }

    /** Repassa a resposta; num 401, descarta a sessão que fez a chamada e troca a mensagem. */
    private <T> RespostaServidor<T> protegida(RespostaServidor<T> resposta) {
        Sessao usada = sessao;
        return new RespostaServidor<>() {
            @Override
            public void sucesso(T valor) {
                resposta.sucesso(valor);
            }

            @Override
            public void falha(FalhaServidor falha) {
                if (falha.tipo() == FalhaServidor.Tipo.NAO_AUTORIZADO) {
                    if (sessao == usada) {
                        sessao = null;
                    }
                    resposta.falha(new FalhaServidor(FalhaServidor.Tipo.NAO_AUTORIZADO, SESSAO_EXPIRADA));
                    return;
                }
                resposta.falha(falha);
            }
        };
    }
}
