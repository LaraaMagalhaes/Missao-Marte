package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.ResumoPartida;
import br.edu.unifor.missaomarte.application.ranking.RankingIndisponivelException;
import br.edu.unifor.missaomarte.application.ranking.RegistroRanking;
import br.edu.unifor.missaomarte.application.ranking.ServicoRanking;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Top 5 do ranking local e, logo depois de uma vitória, o resumo da partida.
 * A lista vem pronta e ordenada do {@link ServicoRanking}: a tela só formata.
 */
public class TelaRanking extends TelaBase {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final float[] COLUNAS = {50f, 85f, 275f, 350f, 455f, 550f, 615f};
    private static final String[] TITULOS = {"#", "Piloto", "Pontos", "Dificuldade", "Resgatados", "Tempo", "Data"};

    private final MissaoMarteJogo jogo;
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
        super(jogo.recursos());
        this.jogo = jogo;
        this.vitoria = vitoria;
        // Lido uma vez ao abrir a tela, e não a cada quadro: render() roda 60 vezes por segundo.
        try {
            registros = jogo.ranking().listar();
        } catch (RankingIndisponivelException e) {
            erro = "Não foi possível ler o ranking: " + e.getMessage();
        }
    }

    @Override
    protected InputProcessor criarEntrada() {
        return new InputAdapter() {
            @Override
            public boolean keyDown(int tecla) {
                if (tecla == Keys.ENTER || tecla == Keys.NUMPAD_ENTER || tecla == Keys.ESCAPE || tecla == Keys.SPACE) {
                    jogo.irPara(new TelaMenu(jogo));
                    return true;
                }
                return false;
            }
        };
    }

    @Override
    protected void desenhar(float delta) {
        float topoTabela = vitoria.isPresent() ? 370f : 470f;
        if (vitoria.isPresent()) {
            desenharCaixaDaVitoria();
        }

        textos(() -> {
            textoCentralizado("RANKING TOP " + ServicoRanking.LIMITE + " PILOTOS",
                    RecursosGraficos.LARGURA / 2f, 570f, 2f, DESTAQUE);
            vitoria.ifPresent(this::desenharResumo);
            desenharTabela(topoTabela);
            textoCentralizado("Enter ou Esc: voltar ao menu", RecursosGraficos.LARGURA / 2f, 40f, 1f, TEXTO_SECUNDARIO);
        });
    }

    private void desenharCaixaDaVitoria() {
        formas(ShapeType.Filled, formas -> {
            formas.setColor(0.08f, 0.16f, 0.12f, 1f);
            formas.rect(60f, 395f, 680f, 130f);
        });
        formas(ShapeType.Line, formas -> {
            formas.setColor(SUCESSO);
            formas.rect(60f, 395f, 680f, 130f);
        });
    }

    private void desenharResumo(ResultadoVitoria resultado) {
        ResumoPartida resumo = resultado.resumo();
        float x = 80f;
        texto("Missão cumprida, " + resumo.piloto() + "!", x, 515f, 1.4f, SUCESSO);
        texto(String.format("Pontuação final: %d   Movimentos: %d   Tempo: %d s   Passageiros resgatados: %d",
                resumo.pontuacao(), resumo.movimentos(), resumo.duracaoSegundos(), resumo.passageirosResgatados()),
                x, 482f, 1f, TEXTO);
        float y = 458f;
        if (resultado.entrouNoRanking()) {
            texto("Parabéns! Você entrou para o Top " + ServicoRanking.LIMITE + " de pilotos!", x, y, 1f, DESTAQUE);
        } else {
            texto("Desta vez a pontuação não alcançou o Top " + ServicoRanking.LIMITE + ".", x, y, 1f, TEXTO_SECUNDARIO);
        }
        resultado.mensagemRecorde().ifPresent(mensagem -> texto(mensagem, x, 434f, 1f, DESTAQUE));
    }

    private void desenharTabela(float topo) {
        if (!erro.isEmpty()) {
            textoCentralizado(erro, RecursosGraficos.LARGURA / 2f, topo, 1f, ALERTA);
            return;
        }
        if (registros.isEmpty()) {
            textoCentralizado("Nenhum registro encontrado. Seja o primeiro a jogar!",
                    RecursosGraficos.LARGURA / 2f, topo, 1.1f, TEXTO_SECUNDARIO);
            return;
        }
        linha(TITULOS, topo, TEXTO_SECUNDARIO);
        float y = topo - 34f;
        for (int i = 0; i < registros.size(); i++) {
            RegistroRanking registro = registros.get(i);
            String[] celulas = {
                String.valueOf(i + 1),
                registro.piloto(),
                String.valueOf(registro.pontuacao()),
                registro.dificuldade().rotulo(),
                String.valueOf(registro.passageirosResgatados()),
                registro.duracaoSegundos() + " s",
                DATA.format(registro.dataHora())
            };
            linha(celulas, y, i == 0 ? DESTAQUE : TEXTO);
            y -= 30f;
        }
    }

    private void linha(String[] celulas, float topo, Color cor) {
        for (int i = 0; i < celulas.length; i++) {
            texto(celulas[i], COLUNAS[i], topo, 1.1f, cor);
        }
    }
}
