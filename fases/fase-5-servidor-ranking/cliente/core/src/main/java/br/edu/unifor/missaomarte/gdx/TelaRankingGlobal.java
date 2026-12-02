package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.ResumoPartida;
import br.edu.unifor.missaomarte.application.servidor.LinhaRankingGlobal;
import br.edu.unifor.missaomarte.application.servidor.RespostaServidor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

/**
 * Top 10 global, vindo do servidor: a melhor vitória de cada jogador. A ordem e o limite são do
 * servidor; a tela só formata, com medalhas para os três primeiros e a linha do jogador destacada.
 * Logo depois de uma vitória enviada, diz se ela colocou o jogador no Top 10.
 */
public class TelaRankingGlobal extends TelaDoServidor<List<LinhaRankingGlobal>> {

    private static final float TABELA_X = 60f;
    private static final float TABELA_LARGURA = 680f;
    private static final float ALTURA_LINHA = 30f;
    private static final int LINHAS = 10;
    private static final float[] COLUNAS = {72f, 116f, 290f, 362f, 462f, 552f, 612f};
    private static final String[] TITULOS = {"", "Jogador", "Pontos", "Dificuldade", "Entregues", "Tempo", "Data"};
    private static final Color[] MEDALHAS = {
        new Color(1f, 0.80f, 0.25f, 1f), new Color(0.78f, 0.80f, 0.86f, 1f), new Color(0.80f, 0.50f, 0.28f, 1f)
    };
    private static final Color LINHA_DO_JOGADOR = new Color(0.40f, 0.85f, 1f, 0.16f);

    private final Optional<ResumoPartida> vitoriaEnviada;

    public TelaRankingGlobal(MissaoMarteJogo jogo) {
        this(jogo, Optional.empty());
    }

    /** Aberta pelo fim de uma partida vencida e enviada ao servidor. */
    public TelaRankingGlobal(MissaoMarteJogo jogo, ResumoPartida vitoriaEnviada) {
        this(jogo, Optional.of(vitoriaEnviada));
    }

    private TelaRankingGlobal(MissaoMarteJogo jogo, Optional<ResumoPartida> vitoriaEnviada) {
        super(jogo);
        this.vitoriaEnviada = vitoriaEnviada;
    }

    @Override
    protected void buscar(RespostaServidor<List<LinhaRankingGlobal>> resposta) {
        jogo.conta().buscarRanking(resposta);
    }

    @Override
    protected String titulo() {
        return "RANKING GLOBAL TOP " + LINHAS;
    }

    @Override
    protected String textoCarregando() {
        return "Carregando o ranking do servidor";
    }

    @Override
    protected void desenharConteudo(List<LinhaRankingGlobal> linhas) {
        String nome = jogo.conta().nome().orElse("");
        float topo = vitoriaEnviada.isPresent() ? 492f : 520f;
        vitoriaEnviada.ifPresent(resumo -> desenharVitoria(resumo, linhas.stream().anyMatch(l -> l.doJogador(nome))));

        float alturaTabela = ALTURA_LINHA * LINHAS + 40f;
        painel(TABELA_X - 10f, topo - alturaTabela + 6f, TABELA_LARGURA + 20f, alturaTabela);
        formas(ShapeType.Filled, formas -> {
            for (int i = 0; i < linhas.size(); i++) {
                float y = baseDaLinha(topo, i);
                if (linhas.get(i).doJogador(nome)) {
                    formas.setColor(LINHA_DO_JOGADOR);
                    formas.rect(TABELA_X, y, TABELA_LARGURA, ALTURA_LINHA);
                } else if (i % 2 == 0) {
                    formas.setColor(1f, 1f, 1f, 0.05f);
                    formas.rect(TABELA_X, y, TABELA_LARGURA, ALTURA_LINHA);
                }
                if (i < MEDALHAS.length) {
                    formas.setColor(MEDALHAS[i]);
                    formas.circle(COLUNAS[0] + 11f, y + ALTURA_LINHA / 2f, 11f, 20);
                }
            }
        });

        ZoneId fuso = ZoneId.systemDefault();
        textos(() -> {
            for (int i = 0; i < TITULOS.length; i++) {
                texto(TITULOS[i], COLUNAS[i], topo - 4f, 0.9f, TEXTO_SECUNDARIO);
            }
            if (linhas.isEmpty()) {
                textoCentralizado("Nenhuma vitória registrada ainda. Seja o primeiro!",
                        RecursosGraficos.LARGURA / 2f, topo - 60f, 1.1f, TEXTO_SECUNDARIO);
            }
            for (int i = 0; i < linhas.size(); i++) {
                LinhaRankingGlobal linha = linhas.get(i);
                float topoTexto = baseDaLinha(topo, i) + ALTURA_LINHA / 2f + 8f;
                Color cor = linha.doJogador(nome) ? CIANO : i == 0 ? DESTAQUE : TEXTO;
                textoCentralizado(String.valueOf(linha.posicao()), COLUNAS[0] + 11f, topoTexto, 0.95f,
                        i < MEDALHAS.length ? Color.BLACK : TEXTO);
                texto(linha.jogador(), COLUNAS[1], topoTexto, 1f, cor);
                texto(String.valueOf(linha.pontuacao()), COLUNAS[2], topoTexto, 1f, cor);
                texto(linha.dificuldade().rotulo(), COLUNAS[3], topoTexto, 0.95f, TEXTO_SECUNDARIO);
                texto(String.valueOf(linha.passageirosEntregues()), COLUNAS[4] + 20f, topoTexto, 0.95f, TEXTO_SECUNDARIO);
                texto(TextosDoServidor.duracao(linha.duracaoSegundos()), COLUNAS[5], topoTexto, 0.95f, TEXTO_SECUNDARIO);
                texto(TextosDoServidor.dataHora(linha.registradaEm(), fuso), COLUNAS[6], topoTexto, 0.85f,
                        TEXTO_SECUNDARIO);
            }
        });
    }

    private static float baseDaLinha(float topo, int indice) {
        return topo - ALTURA_LINHA * (indice + 1) - 22f;
    }

    private void desenharVitoria(ResumoPartida resumo, boolean noTop) {
        textos(() -> {
            textoCentralizado(String.format("Vitória enviada: %d pontos em %d s.", resumo.pontuacao(),
                    resumo.duracaoSegundos()), RecursosGraficos.LARGURA / 2f, 540f, 1.05f, SUCESSO);
            textoCentralizado(noTop
                            ? "Você está no Top " + LINHAS + " global!"
                            : "Desta vez a sua melhor vitória não alcançou o Top " + LINHAS + ".",
                    RecursosGraficos.LARGURA / 2f, 516f, 1f, noTop ? DESTAQUE : TEXTO_SECUNDARIO);
        });
    }
}
