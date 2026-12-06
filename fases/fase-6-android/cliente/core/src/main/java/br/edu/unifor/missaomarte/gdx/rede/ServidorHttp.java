package br.edu.unifor.missaomarte.gdx.rede;

import br.edu.unifor.missaomarte.application.servidor.EnderecoServidor;
import br.edu.unifor.missaomarte.application.servidor.FalhaServidor;
import br.edu.unifor.missaomarte.application.servidor.LinhaRankingGlobal;
import br.edu.unifor.missaomarte.application.servidor.PartidaDoHistorico;
import br.edu.unifor.missaomarte.application.servidor.PartidaParaEnvio;
import br.edu.unifor.missaomarte.application.servidor.RespostaServidor;
import br.edu.unifor.missaomarte.application.servidor.ServidorRanking;
import br.edu.unifor.missaomarte.application.servidor.Sessao;
import br.edu.unifor.missaomarte.application.servidor.VerificadorDeServidor;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net.HttpMethods;
import com.badlogic.gdx.Net.HttpRequest;
import com.badlogic.gdx.Net.HttpResponse;
import com.badlogic.gdx.Net.HttpResponseListener;
import com.badlogic.gdx.net.HttpRequestBuilder;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Adaptador HTTP da porta {@link ServidorRanking}, com o {@code Gdx.net} do libGDX (funciona no
 * desktop e no Android da Fase 6).
 *
 * <p>{@code Gdx.net.sendHttpRequest} não bloqueia: retorna na hora e chama o listener depois, em
 * <b>outra thread</b>. Por isso todo resultado, de sucesso ou de falha, é repassado com
 * {@code Gdx.app.postRunnable}, que o executa na thread de desenho antes do próximo quadro. A tela
 * nunca é alterada pela thread de rede.
 *
 * <p>O log registra só método, rota e código HTTP; nunca corpo, senha ou token.
 */
public final class ServidorHttp implements ServidorRanking, VerificadorDeServidor {

    /** Tempo máximo para conectar e para ler a resposta; depois disso vira "sem conexão". */
    static final int TEMPO_LIMITE_MS = 5_000;
    private static final String TAG = "Servidor";
    private static final int TAMANHO_HISTORICO = 10;

    /** Consultado a cada chamada: trocar de servidor no jogo vale na hora, sem recriar o adaptador. */
    private final Supplier<String> endereco;
    private final JsonDoServidor json = new JsonDoServidor();

    /** Endereço fixo, por exemplo {@code http://localhost:8080}. */
    public ServidorHttp(String endereco) {
        String limpo = Objects.requireNonNull(endereco, "endereco").strip();
        String semBarra = limpo.endsWith("/") ? limpo.substring(0, limpo.length() - 1) : limpo;
        this.endereco = () -> semBarra;
    }

    /** Endereço que pode mudar enquanto o jogo roda (Fase 6: a tela "Servidor" troca o endereço). */
    public ServidorHttp(Supplier<EnderecoServidor> endereco) {
        Objects.requireNonNull(endereco, "endereco");
        this.endereco = () -> endereco.get().url();
    }

    public String endereco() {
        return endereco.get();
    }

    /** "Testar conexão": {@code GET /api/saude} num endereço que ainda não foi salvo. */
    @Override
    public void verificar(EnderecoServidor alvo, RespostaServidor<Void> resposta) {
        enviar(alvo.url(), HttpMethods.GET, "/api/saude", null, null, resposta, corpo -> null);
    }

    @Override
    public void cadastrar(String nome, String senha, RespostaServidor<String> resposta) {
        enviar(endereco.get(), HttpMethods.POST, "/api/usuarios", null, json.credenciais(nome, senha), resposta, json::lerNomeCadastrado);
    }

    @Override
    public void entrar(String nome, String senha, RespostaServidor<Sessao> resposta) {
        enviar(endereco.get(), HttpMethods.POST, "/api/auth/login", null, json.credenciais(nome, senha), resposta, json::lerSessao);
    }

    @Override
    public void sair(Sessao sessao, RespostaServidor<Void> resposta) {
        enviar(endereco.get(), HttpMethods.POST, "/api/auth/logout", sessao, "", resposta, corpo -> null);
    }

    @Override
    public void enviarPartida(Sessao sessao, PartidaParaEnvio partida, RespostaServidor<Void> resposta) {
        enviar(endereco.get(), HttpMethods.POST, "/api/partidas", sessao, json.partida(partida), resposta, corpo -> null);
    }

    @Override
    public void buscarHistorico(Sessao sessao, RespostaServidor<List<PartidaDoHistorico>> resposta) {
        enviar(endereco.get(), HttpMethods.GET, "/api/partidas/minhas?pagina=0&tamanho=" + TAMANHO_HISTORICO, sessao, null, resposta,
                json::lerHistorico);
    }

    @Override
    public void buscarRanking(Sessao sessao, RespostaServidor<List<LinhaRankingGlobal>> resposta) {
        enviar(endereco.get(), HttpMethods.GET, "/api/ranking", sessao, null, resposta, json::lerRanking);
    }

    /** Transforma o corpo de uma resposta 2xx no valor esperado; lança IllegalArgumentException se não der. */
    private interface Leitura<T> {
        T ler(String corpo);
    }

    private <T> void enviar(String base, String metodo, String rota, Sessao sessao, String corpo, RespostaServidor<T> resposta,
            Leitura<T> leitura) {
        HttpRequest pedido = new HttpRequestBuilder().newRequest()
                .method(metodo)
                .url(base + rota)
                .timeout(TEMPO_LIMITE_MS)
                .header("Accept", "application/json")
                .build();
        if (corpo != null) {
            pedido.setHeader("Content-Type", "application/json; charset=utf-8");
            pedido.setContent(corpo);
        }
        if (sessao != null) {
            pedido.setHeader("Authorization", "Bearer " + sessao.token());
        }

        Gdx.net.sendHttpRequest(pedido, new HttpResponseListener() {
            @Override
            public void handleHttpResponse(HttpResponse http) {
                // Ainda na thread de rede: só lê o que chegou. O corpo precisa ser lido aqui,
                // antes de a conexão ser fechada.
                int status = http.getStatus().getStatusCode();
                String texto = http.getResultAsString();
                Gdx.app.log(TAG, metodo + " " + rotaSemConsulta(rota) + " -> " + status);
                Gdx.app.postRunnable(() -> entregar(status, texto, resposta, leitura));
            }

            @Override
            public void failed(Throwable causa) {
                Gdx.app.log(TAG, metodo + " " + rotaSemConsulta(rota) + " -> sem conexão (" + causa.getClass().getSimpleName() + ")");
                Gdx.app.postRunnable(() -> resposta.falha(FalhaServidor.semConexao()));
            }

            @Override
            public void cancelled() {
                Gdx.app.postRunnable(() -> resposta.falha(FalhaServidor.semConexao()));
            }
        });
    }

    /** Já na thread de desenho: decide entre sucesso e falha e chama o callback uma vez. */
    private <T> void entregar(int status, String texto, RespostaServidor<T> resposta, Leitura<T> leitura) {
        if (status < 200 || status > 299) {
            resposta.falha(json.falha(status, texto));
            return;
        }
        T valor;
        try {
            valor = leitura.ler(texto);
        } catch (IllegalArgumentException e) {
            resposta.falha(new FalhaServidor(FalhaServidor.Tipo.ERRO_SERVIDOR, "Resposta inválida do servidor."));
            return;
        }
        resposta.sucesso(valor);
    }

    private static String rotaSemConsulta(String rota) {
        int consulta = rota.indexOf('?');
        return consulta < 0 ? rota : rota.substring(0, consulta);
    }
}
