package br.edu.unifor.missaomarte.gdx.rede;

import br.edu.unifor.missaomarte.application.servidor.FalhaServidor;
import br.edu.unifor.missaomarte.application.servidor.LinhaRankingGlobal;
import br.edu.unifor.missaomarte.application.servidor.PartidaDoHistorico;
import br.edu.unifor.missaomarte.application.servidor.PartidaParaEnvio;
import br.edu.unifor.missaomarte.application.servidor.Sessao;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.badlogic.gdx.utils.SerializationException;
import java.io.IOException;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Converte entre os tipos da aplicação e o JSON da API, com o {@link JsonWriter} e o
 * {@link JsonReader} do libGDX. Não usa rede nem OpenGL: é testada sem janela.
 *
 * <p>O JSON enviado é sempre montado pelo {@link JsonWriter}, nunca juntando texto: ele escapa
 * aspas e barras, então uma senha como {@code a"b\c} não quebra a estrutura.
 *
 * <p>Nas falhas, a mensagem para o jogador sai do ProblemDetail (primeiro campo inválido ou
 * {@code detail}) ou de um texto padrão pelo código HTTP. O corpo bruto da resposta nunca é
 * mostrado.
 */
public final class JsonDoServidor {

    private static final Map<String, String> CAMPOS = Map.of(
            "nome", "Nome",
            "senha", "Senha");
    private static final int MAXIMO_MENSAGEM = 120;

    private final JsonReader leitor = new JsonReader();

    // ------------------------------------------------------------------ envio

    public String credenciais(String nome, String senha) {
        return escrever(json -> json.object()
                .set("nome", nome)
                .set("senha", senha)
                .pop());
    }

    public String partida(PartidaParaEnvio partida) {
        return escrever(json -> json.object()
                .set("dificuldade", partida.dificuldade().name())
                .set("resultado", partida.vitoria() ? "VITORIA" : "DERROTA")
                .set("pontuacao", partida.pontuacao())
                .set("movimentos", partida.movimentos())
                .set("passageirosEntregues", partida.passageirosEntregues())
                .set("duracaoSegundos", partida.duracaoSegundos())
                .pop());
    }

    // ------------------------------------------------------------------ respostas de sucesso

    /** Resposta do login. Sem token, a resposta é inválida. */
    public Sessao lerSessao(String corpo) {
        JsonValue raiz = objeto(corpo);
        return new Sessao(texto(raiz, "nome"), texto(raiz, "token"));
    }

    /** Resposta do cadastro: o nome como o servidor gravou. */
    public String lerNomeCadastrado(String corpo) {
        return texto(objeto(corpo), "nome");
    }

    public List<PartidaDoHistorico> lerHistorico(String corpo) {
        List<PartidaDoHistorico> partidas = new ArrayList<>();
        for (JsonValue item : lista(corpo)) {
            partidas.add(new PartidaDoHistorico(
                    dificuldade(item),
                    "VITORIA".equals(texto(item, "resultado")),
                    item.getInt("pontuacao"),
                    item.getInt("movimentos"),
                    item.getInt("passageirosEntregues"),
                    item.getLong("duracaoSegundos"),
                    instante(item)));
        }
        return List.copyOf(partidas);
    }

    public List<LinhaRankingGlobal> lerRanking(String corpo) {
        List<LinhaRankingGlobal> linhas = new ArrayList<>();
        for (JsonValue item : lista(corpo)) {
            linhas.add(new LinhaRankingGlobal(
                    item.getInt("posicao"),
                    texto(item, "jogador"),
                    item.getInt("pontuacao"),
                    dificuldade(item),
                    item.getInt("passageirosEntregues"),
                    item.getLong("duracaoSegundos"),
                    instante(item)));
        }
        return List.copyOf(linhas);
    }

    // ------------------------------------------------------------------ respostas de erro

    /** Falha a partir do código HTTP e do corpo (ProblemDetail, se for JSON). */
    public FalhaServidor falha(int status, String corpo) {
        return new FalhaServidor(tipo(status), mensagem(status, corpo));
    }

    static FalhaServidor.Tipo tipo(int status) {
        return switch (status) {
            case 400 -> FalhaServidor.Tipo.DADOS_INVALIDOS;
            case 401 -> FalhaServidor.Tipo.NAO_AUTORIZADO;
            case 409 -> FalhaServidor.Tipo.CONFLITO;
            default -> FalhaServidor.Tipo.ERRO_SERVIDOR;
        };
    }

    private String mensagem(int status, String corpo) {
        try {
            JsonValue raiz = leitor.parse(corpo == null ? "" : corpo);
            if (raiz != null && raiz.isObject()) {
                JsonValue erros = raiz.get("erros");
                if (erros != null && erros.isArray() && erros.child != null) {
                    JsonValue primeiro = erros.child;
                    String campo = primeiro.getString("campo", "");
                    String texto = primeiro.getString("mensagem", "");
                    if (!texto.isBlank()) {
                        return curta(CAMPOS.getOrDefault(campo, campo) + " " + texto + ".");
                    }
                }
                String detalhe = raiz.getString("detail", "");
                if (!detalhe.isBlank()) {
                    return curta(detalhe);
                }
            }
        } catch (SerializationException | IllegalArgumentException e) {
            // corpo que não é JSON (página HTML de um proxy, por exemplo): usa o texto padrão
        }
        return padrao(status);
    }

    static String padrao(int status) {
        if (status == 400) {
            return "Dados inválidos.";
        }
        if (status == 401) {
            return "Não autorizado. Entre novamente.";
        }
        if (status == 409) {
            return "Este nome já está em uso.";
        }
        if (status >= 500) {
            return "O servidor teve um problema. Tente novamente mais tarde.";
        }
        return "Resposta inesperada do servidor (código " + status + ").";
    }

    // ------------------------------------------------------------------ auxiliares

    private interface Escrita {
        void em(JsonWriter json) throws IOException;
    }

    private static String escrever(Escrita escrita) {
        StringWriter texto = new StringWriter();
        JsonWriter json = new JsonWriter(texto);
        json.setOutputType(JsonWriter.OutputType.json);
        try {
            escrita.em(json);
            json.close();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return texto.toString();
    }

    private JsonValue objeto(String corpo) {
        JsonValue raiz = analisar(corpo);
        if (!raiz.isObject()) {
            throw new IllegalArgumentException("Resposta do servidor não é um objeto JSON.");
        }
        return raiz;
    }

    private JsonValue lista(String corpo) {
        JsonValue raiz = analisar(corpo);
        if (!raiz.isArray()) {
            throw new IllegalArgumentException("Resposta do servidor não é uma lista JSON.");
        }
        return raiz;
    }

    private JsonValue analisar(String corpo) {
        try {
            JsonValue raiz = leitor.parse(corpo == null ? "" : corpo);
            if (raiz == null) {
                throw new IllegalArgumentException("Resposta do servidor vazia.");
            }
            return raiz;
        } catch (SerializationException e) {
            throw new IllegalArgumentException("Resposta do servidor não é JSON.", e);
        }
    }

    private static String texto(JsonValue objeto, String campo) {
        String valor = objeto.getString(campo, null);
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Resposta do servidor sem o campo \"" + campo + "\".");
        }
        return valor;
    }

    private static Dificuldade dificuldade(JsonValue item) {
        try {
            return Dificuldade.valueOf(texto(item, "dificuldade"));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Dificuldade desconhecida na resposta do servidor.", e);
        }
    }

    private static Instant instante(JsonValue item) {
        try {
            return Instant.parse(texto(item, "registradaEm"));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data inválida na resposta do servidor.", e);
        }
    }

    private static String curta(String mensagem) {
        return mensagem.length() <= MAXIMO_MENSAGEM ? mensagem : mensagem.substring(0, MAXIMO_MENSAGEM - 3) + "...";
    }
}
