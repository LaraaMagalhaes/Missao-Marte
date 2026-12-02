package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.ResumoPartida;
import br.edu.unifor.missaomarte.application.ranking.RankingIndisponivelException;
import br.edu.unifor.missaomarte.application.ranking.RegistroRanking;
import br.edu.unifor.missaomarte.application.ranking.ServicoRanking;
import br.edu.unifor.missaomarte.gdx.Botao.Estilo;
import br.edu.unifor.missaomarte.gdx.VisualDaNave.EstagioDano;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.MathUtils;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Top 5 do ranking local e, logo depois de uma vitória, o resumo da partida.
 * A lista vem pronta e ordenada do {@link ServicoRanking}: a tela só formata, com medalhas
 * desenhadas para os três primeiros, e oferece "Nova missão" e "Menu".
 */
public class TelaRanking extends TelaBase {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final float TABELA_X = 70f;
    private static final float TABELA_LARGURA = 660f;
    private static final float ALTURA_LINHA = 34f;
    private static final float[] COLUNAS = {82f, 130f, 300f, 372f, 470f, 556f, 612f};
    private static final String[] TITULOS = {"", "Piloto", "Pontos", "Dificuldade", "Entregues", "Tempo", "Data"};
    private static final Color[] MEDALHAS = {
        new Color(1f, 0.80f, 0.25f, 1f), new Color(0.78f, 0.80f, 0.86f, 1f), new Color(0.80f, 0.50f, 0.28f, 1f)
    };

    private final Optional<ResultadoVitoria> vitoria;
    private List<RegistroRanking> registros = List.of();
    private String erro = "";

    public TelaRanking(MissaoMarteJogo jogo) {
        this(jogo, Optional.empty());
    }

    public TelaRanking(MissaoMarteJogo jogo, ResultadoVitoria vitoria) {
        this(jogo, Optional.of(vitoria));
    }

    private TelaRanking(MissaoMarteJogo jogo, Optional<ResultadoVitoria> vitoria) {
        super(jogo);
        this.vitoria = vitoria;
        // Lido uma vez ao abrir a tela, e não a cada quadro: render() roda 60 vezes por segundo.
        try {
            registros = jogo.ranking().listar();
        } catch (RankingIndisponivelException e) {
            erro = "Não foi possível ler o ranking: " + e.getMessage();
        }
        botoes.adicionar(new Botao("Menu", 230f, 22f, 160f, 44f, Estilo.SECUNDARIO, this::voltar));
        botoes.adicionar(new Botao("Nova missão", 410f, 22f, 160f, 44f, Estilo.PRINCIPAL,
                () -> jogo.irPara(new TelaNovaPartida(jogo))));
    }

    @Override
    protected InputProcessor criarEntrada() {
        return new InputAdapter() {
            @Override
            public boolean keyDown(int tecla) {
                if (tecla == Keys.ENTER || tecla == Keys.NUMPAD_ENTER || tecla == Keys.ESCAPE || tecla == Keys.SPACE) {
                    voltar();
                    return true;
                }
                return false;
            }
        };
    }

    private void voltar() {
        jogo.irPara(new TelaMenu(jogo));
    }

    @Override
    protected void desenhar(float delta) {
        float topoTabela = vitoria.isPresent() ? 362f : 470f;
        vitoria.ifPresent(this::desenharVitoria);

        float alturaTabela = ALTURA_LINHA * (ServicoRanking.LIMITE + 1) + 24f;
        painel(TABELA_X - 10f, topoTabela - alturaTabela + 14f, TABELA_LARGURA + 20f, alturaTabela);
        formas(ShapeType.Filled, formas -> {
            for (int i = 0; i < registros.size(); i++) {
                float y = topoTabela - ALTURA_LINHA * (i + 1) - 26f;
                if (i % 2 == 0) {
                    formas.setColor(1f, 1f, 1f, 0.05f);
                    formas.rect(TABELA_X, y, TABELA_LARGURA, ALTURA_LINHA);
                }
                if (i < MEDALHAS.length) {
                    formas.setColor(MEDALHAS[i]);
                    formas.circle(COLUNAS[0] + 12f, y + ALTURA_LINHA / 2f, 12f, 20);
                }
            }
        });

        textos(() -> {
            tituloCentralizado("RANKING TOP " + ServicoRanking.LIMITE + " PILOTOS", RecursosGraficos.LARGURA / 2f,
                    580f, 2.2f, DESTAQUE);
            desenharTabela(topoTabela);
        });
    }

    private void desenharTabela(float topo) {
        if (!erro.isEmpty()) {
            textoCentralizado(erro, RecursosGraficos.LARGURA / 2f, topo - 30f, 1f, ALERTA);
            return;
        }
        for (int i = 0; i < TITULOS.length; i++) {
            texto(TITULOS[i], COLUNAS[i], topo - 4f, 0.9f, TEXTO_SECUNDARIO);
        }
        if (registros.isEmpty()) {
            textoCentralizado("Nenhum registro encontrado. Seja o primeiro a jogar!",
                    RecursosGraficos.LARGURA / 2f, topo - 60f, 1.1f, TEXTO_SECUNDARIO);
            return;
        }
        for (int i = 0; i < registros.size(); i++) {
            RegistroRanking registro = registros.get(i);
            float baseLinha = topo - ALTURA_LINHA * (i + 1) - 26f;
            float topoTexto = baseLinha + ALTURA_LINHA / 2f + 8f;
            Color cor = i == 0 ? DESTAQUE : TEXTO;
            textoCentralizado(String.valueOf(i + 1), COLUNAS[0] + 12f, topoTexto, 1f, i < 3 ? Color.BLACK : TEXTO);
            texto(registro.piloto(), COLUNAS[1], topoTexto, 1.05f, cor);
            texto(String.valueOf(registro.pontuacao()), COLUNAS[2], topoTexto, 1.05f, cor);
            texto(registro.dificuldade().rotulo(), COLUNAS[3], topoTexto, 1f, TEXTO_SECUNDARIO);
            texto(String.valueOf(registro.passageirosResgatados()), COLUNAS[4] + 20f, topoTexto, 1f, TEXTO_SECUNDARIO);
            texto(registro.duracaoSegundos() + " s", COLUNAS[5], topoTexto, 1f, TEXTO_SECUNDARIO);
            texto(DATA.format(registro.dataHora()), COLUNAS[6], topoTexto, 0.9f, TEXTO_SECUNDARIO);
        }
    }

    private void desenharVitoria(ResultadoVitoria resultado) {
        painel(TABELA_X - 10f, 392f, TABELA_LARGURA + 20f, 150f, new Color(0.04f, 0.14f, 0.10f, 0.85f), SUCESSO);

        SpriteBatch batch = recursos.batch();
        batch.begin();
        float flutuar = MathUtils.sin(tempo * 2f) * 5f;
        batch.draw(assets.nave(EstagioDano.INTACTA), 92f, 432f + flutuar, 24f, 24f, 48f, 48f, 1.7f, 1.7f, 0f);
        batch.end();

        ResumoPartida resumo = resultado.resumo();
        float x = 170f;
        textos(() -> {
            textoComSombra("Missão cumprida, " + resumo.piloto() + "!", x, 528f, 1.5f, SUCESSO);
            texto(String.format("Pontuação final: %d   |   Movimentos: %d   |   Tempo: %d s   |   Entregues: %d",
                    resumo.pontuacao(), resumo.movimentos(), resumo.duracaoSegundos(), resumo.passageirosResgatados()),
                    x, 490f, 0.95f, TEXTO);
            texto(resultado.entrouNoRanking()
                    ? "Parabéns! Você entrou para o Top " + ServicoRanking.LIMITE + " de pilotos!"
                    : "Desta vez a pontuação não alcançou o Top " + ServicoRanking.LIMITE + ".",
                    x, 462f, 1f, resultado.entrouNoRanking() ? DESTAQUE : TEXTO_SECUNDARIO);
            resultado.mensagemRecorde().ifPresent(mensagem -> texto(mensagem, x, 436f, 1f, DESTAQUE));
        });
    }
}
