package br.edu.unifor.missaomarte.application.servidor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Implementação falsa da porta, em memória e síncrona (responde na hora), para testar as regras
 * do cliente sem rede. Imita só o que o servidor de verdade faz de visível: nome único sem
 * diferenciar maiúsculas, 401 para credenciais ou token inválidos, e partidas por dono.
 */
public class ServidorFalso implements ServidorRanking {

    private final Map<String, String> senhas = new HashMap<>();
    private final Map<String, String> nomes = new HashMap<>();
    private final Map<String, String> donoDoToken = new HashMap<>();
    private final Set<String> revogados = new HashSet<>();
    private final Map<String, List<PartidaParaEnvio>> partidas = new HashMap<>();
    private boolean desligado;
    private int tokens;

    public void desligar() {
        desligado = true;
    }

    public void ligar() {
        desligado = false;
    }

    /** Simula o vencimento de todos os tokens emitidos até agora. */
    public void vencerTokens() {
        revogados.addAll(donoDoToken.keySet());
    }

    public Set<String> revogados() {
        return revogados;
    }

    public List<PartidaParaEnvio> partidasDe(String nome) {
        return partidas.getOrDefault(chave(nome), List.of());
    }

    @Override
    public void cadastrar(String nome, String senha, RespostaServidor<String> resposta) {
        if (desligado) {
            resposta.falha(FalhaServidor.semConexao());
        } else if (senhas.containsKey(chave(nome))) {
            resposta.falha(new FalhaServidor(FalhaServidor.Tipo.CONFLITO, "Este nome já está em uso. Escolha outro."));
        } else {
            senhas.put(chave(nome), senha);
            nomes.put(chave(nome), nome);
            resposta.sucesso(nome);
        }
    }

    @Override
    public void entrar(String nome, String senha, RespostaServidor<Sessao> resposta) {
        if (desligado) {
            resposta.falha(FalhaServidor.semConexao());
        } else if (!senha.equals(senhas.get(chave(nome)))) {
            resposta.falha(new FalhaServidor(FalhaServidor.Tipo.NAO_AUTORIZADO, "Usuário ou senha inválidos."));
        } else {
            String token = "token-" + (++tokens);
            donoDoToken.put(token, chave(nome));
            resposta.sucesso(new Sessao(nomes.get(chave(nome)), token));
        }
    }

    @Override
    public void sair(Sessao sessao, RespostaServidor<Void> resposta) {
        if (desligado) {
            resposta.falha(FalhaServidor.semConexao());
            return;
        }
        revogados.add(sessao.token());
        resposta.sucesso(null);
    }

    @Override
    public void enviarPartida(Sessao sessao, PartidaParaEnvio partida, RespostaServidor<Void> resposta) {
        protegido(sessao, resposta, dono -> {
            partidas.computeIfAbsent(dono, chave -> new ArrayList<>()).add(partida);
            resposta.sucesso(null);
        });
    }

    @Override
    public void buscarHistorico(Sessao sessao, RespostaServidor<List<PartidaDoHistorico>> resposta) {
        protegido(sessao, resposta, dono -> {
            List<PartidaDoHistorico> historico = new ArrayList<>();
            for (PartidaParaEnvio p : partidas.getOrDefault(dono, List.of())) {
                historico.add(0, new PartidaDoHistorico(p.dificuldade(), p.vitoria(), p.pontuacao(), p.movimentos(),
                        p.passageirosEntregues(), p.duracaoSegundos(), Instant.EPOCH));
            }
            resposta.sucesso(historico);
        });
    }

    @Override
    public void buscarRanking(Sessao sessao, RespostaServidor<List<LinhaRankingGlobal>> resposta) {
        protegido(sessao, resposta, dono -> resposta.sucesso(List.of()));
    }

    private interface Acao {
        void executar(String dono);
    }

    private <T> void protegido(Sessao sessao, RespostaServidor<T> resposta, Acao acao) {
        if (desligado) {
            resposta.falha(FalhaServidor.semConexao());
            return;
        }
        String dono = donoDoToken.get(sessao.token());
        if (dono == null || revogados.contains(sessao.token())) {
            resposta.falha(new FalhaServidor(FalhaServidor.Tipo.NAO_AUTORIZADO, "Sessão inválida ou expirada."));
            return;
        }
        acao.executar(dono);
    }

    private static String chave(String nome) {
        return nome.toLowerCase(Locale.ROOT);
    }
}
