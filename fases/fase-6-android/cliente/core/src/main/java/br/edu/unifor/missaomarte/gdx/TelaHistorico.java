package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.servidor.PartidaDoHistorico;
import br.edu.unifor.missaomarte.application.servidor.RespostaServidor;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import java.time.ZoneId;
import java.util.List;

/**
 * Últimas 10 partidas do jogador conectado, da mais recente para a mais antiga, como o servidor
 * devolve: data e hora, resultado, dificuldade, pontos, entregues, movimentos e tempo.
 */
public class TelaHistorico extends TelaDoServidor<List<PartidaDoHistorico>> {

    private static final float TABELA_X = 60f;
    private static final float TABELA_LARGURA = 680f;
    private static final float ALTURA_LINHA = 30f;
    private static final int LINHAS = 10;
    private static final float TOPO = 508f;
    private static final float[] COLUNAS = {72f, 230f, 330f, 440f, 520f, 610f, 690f};
    private static final String[] TITULOS = {"Data e hora", "Resultado", "Dificuldade", "Pontos", "Entregues",
        "Movimentos", "Tempo"};

    public TelaHistorico(MissaoMarteJogo jogo) {
        super(jogo);
    }

    @Override
    protected void buscar(RespostaServidor<List<PartidaDoHistorico>> resposta) {
        jogo.conta().buscarHistorico(resposta);
    }

    @Override
    protected String titulo() {
        return "MEU HISTÓRICO";
    }

    @Override
    protected String textoCarregando() {
        return "Carregando o seu histórico";
    }

    @Override
    protected void desenharConteudo(List<PartidaDoHistorico> partidas) {
        float alturaTabela = ALTURA_LINHA * LINHAS + 40f;
        painel(TABELA_X - 10f, TOPO - alturaTabela + 6f, TABELA_LARGURA + 20f, alturaTabela);
        formas(ShapeType.Filled, formas -> {
            for (int i = 0; i < partidas.size(); i += 2) {
                formas.setColor(1f, 1f, 1f, 0.05f);
                formas.rect(TABELA_X, baseDaLinha(i), TABELA_LARGURA, ALTURA_LINHA);
            }
        });

        ZoneId fuso = ZoneId.systemDefault();
        textos(() -> {
            jogo.conta().nome().ifPresent(nome -> textoCentralizado("Piloto: " + nome + "   |   últimas "
                    + LINHAS + " partidas, da mais recente para a mais antiga", RecursosGraficos.LARGURA / 2f,
                    536f, 0.95f, TEXTO_SECUNDARIO));
            for (int i = 0; i < TITULOS.length; i++) {
                texto(TITULOS[i], COLUNAS[i], TOPO - 4f, 0.85f, TEXTO_SECUNDARIO);
            }
            if (partidas.isEmpty()) {
                textoCentralizado("Nenhuma partida enviada ainda. Jogue uma missão conectado!",
                        RecursosGraficos.LARGURA / 2f, TOPO - 60f, 1.05f, TEXTO_SECUNDARIO);
            }
            for (int i = 0; i < Math.min(LINHAS, partidas.size()); i++) {
                PartidaDoHistorico partida = partidas.get(i);
                float topoTexto = baseDaLinha(i) + ALTURA_LINHA / 2f + 8f;
                texto(TextosDoServidor.dataHora(partida.registradaEm(), fuso), COLUNAS[0], topoTexto, 0.9f, TEXTO);
                texto(TextosDoServidor.resultado(partida.vitoria()), COLUNAS[1], topoTexto, 0.95f,
                        partida.vitoria() ? SUCESSO : ALERTA);
                texto(partida.dificuldade().rotulo(), COLUNAS[2], topoTexto, 0.95f, TEXTO_SECUNDARIO);
                texto(String.valueOf(partida.pontuacao()), COLUNAS[3], topoTexto, 1f, DESTAQUE);
                texto(String.valueOf(partida.passageirosEntregues()), COLUNAS[4] + 20f, topoTexto, 0.95f, TEXTO_SECUNDARIO);
                texto(String.valueOf(partida.movimentos()), COLUNAS[5] + 20f, topoTexto, 0.95f, TEXTO_SECUNDARIO);
                texto(TextosDoServidor.duracao(partida.duracaoSegundos()), COLUNAS[6], topoTexto, 0.95f,
                        TEXTO_SECUNDARIO);
            }
        });
    }

    private static float baseDaLinha(int indice) {
        return TOPO - ALTURA_LINHA * (indice + 1) - 22f;
    }
}
