package br.edu.unifor.missaomarte.gdx;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import java.util.List;

/**
 * Tela "Como jogar": objetivo, pontuação, símbolos, dificuldades, controles e ranking.
 * Só desenha; o conteúdo vem pronto do {@link GuiaDoJogo}, montado a partir das regras.
 */
public class TelaComoJogar extends TelaBase {

    private static final float COLUNA_ESQUERDA = 40f;
    private static final float COLUNA_DIREITA = 420f;
    private static final float LARGURA_COLUNA = 345f;
    private static final float TOPO = 520f;

    private final MissaoMarteJogo jogo;
    private final GuiaDoJogo guia = new GuiaDoJogo(new MapeadorTeclas());

    public TelaComoJogar(MissaoMarteJogo jogo) {
        super(jogo.recursos());
        this.jogo = jogo;
    }

    @Override
    protected InputProcessor criarEntrada() {
        return new InputAdapter() {
            @Override
            public boolean keyDown(int tecla) {
                if (tecla == Keys.ENTER || tecla == Keys.NUMPAD_ENTER || tecla == Keys.ESCAPE
                        || tecla == Keys.SPACE || tecla == Keys.BACKSPACE) {
                    voltar();
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchDown(int telaX, int telaY, int ponteiro, int botao) {
                voltar();
                return true;
            }
        };
    }

    private void voltar() {
        jogo.irPara(new TelaMenu(jogo));
    }

    @Override
    protected void desenhar(float delta) {
        textos(() -> {
            textoCentralizado("COMO JOGAR", RecursosGraficos.LARGURA / 2f, 575f, 2.2f, DESTAQUE);
            coluna(COLUNA_ESQUERDA, List.of(guia.objetivo(), guia.pontuacao(), guia.simbolos()));
            coluna(COLUNA_DIREITA, List.of(guia.dificuldades(), guia.controles(), guia.ranking()));
            textoCentralizado("Enter, Esc ou clique: voltar ao menu", RecursosGraficos.LARGURA / 2f, 36f, 1f,
                    TEXTO_SECUNDARIO);
        });
    }

    private void coluna(float x, List<GuiaDoJogo.Secao> secoes) {
        float y = TOPO;
        for (GuiaDoJogo.Secao secao : secoes) {
            texto(secao.titulo(), x, y, 1.2f, DESTAQUE);
            y -= 26f;
            y -= textoQuebrado(secao.texto(), x, y, LARGURA_COLUNA, 0.95f, TEXTO) + 22f;
        }
    }
}
