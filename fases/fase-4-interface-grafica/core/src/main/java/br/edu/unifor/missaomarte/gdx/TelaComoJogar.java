package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.domain.TipoElemento;
import br.edu.unifor.missaomarte.gdx.Botao.Estilo;
import br.edu.unifor.missaomarte.gdx.VisualDaNave.EstagioDano;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import java.util.List;

/**
 * Tela "Como jogar": objetivo, pontuação, elementos do mapa (com os sprites), dificuldades,
 * controles e ranking. O texto vem pronto do {@link GuiaDoJogo}, montado a partir das regras; a
 * tela só desenha. A seção de símbolos da Fase 3 (letras) virou "Elementos", com as imagens.
 */
public class TelaComoJogar extends TelaBase {

    private static final float COLUNA_ESQUERDA = 32f;
    private static final float COLUNA_DIREITA = 412f;
    private static final float LARGURA_COLUNA = 356f;
    private static final float TOPO_PAINEIS = 528f;
    private static final float BASE_PAINEIS = 76f;
    private static final float ESCALA_TEXTO = 0.88f;

    private final GuiaDoJogo guia = new GuiaDoJogo(new MapeadorTeclas());

    public TelaComoJogar(MissaoMarteJogo jogo) {
        super(jogo);
        botoes.adicionar(new Botao("Voltar ao menu", 300f, 18f, 200f, 44f, Estilo.PRINCIPAL, this::voltar));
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
        };
    }

    private void voltar() {
        jogo.irPara(new TelaMenu(jogo));
    }

    @Override
    protected void desenhar(float delta) {
        float altura = TOPO_PAINEIS - BASE_PAINEIS;
        painel(COLUNA_ESQUERDA - 12f, BASE_PAINEIS, LARGURA_COLUNA + 24f, altura);
        painel(COLUNA_DIREITA - 12f, BASE_PAINEIS, LARGURA_COLUNA + 24f, altura);

        float[] fimDaEsquerda = new float[1];
        textos(() -> {
            tituloCentralizado("COMO JOGAR", RecursosGraficos.LARGURA / 2f, 580f, 2.4f, DESTAQUE);
            fimDaEsquerda[0] = coluna(COLUNA_ESQUERDA, List.of(guia.objetivo(), guia.pontuacao()));
            texto("Elementos", COLUNA_ESQUERDA, fimDaEsquerda[0], 1.15f, DESTAQUE);
            coluna(COLUNA_DIREITA, List.of(guia.dificuldades(), guia.controles(), guia.ranking()));
        });
        desenharElementos(fimDaEsquerda[0] - 30f);
    }

    /** Escreve as seções de cima para baixo e devolve o y onde a próxima começaria. */
    private float coluna(float x, List<GuiaDoJogo.Secao> secoes) {
        float y = TOPO_PAINEIS - 14f;
        for (GuiaDoJogo.Secao secao : secoes) {
            texto(secao.titulo(), x, y, 1.15f, DESTAQUE);
            y -= 24f;
            y -= textoQuebrado(secao.texto(), x, y, LARGURA_COLUNA, ESCALA_TEXTO, TEXTO) + 16f;
        }
        return y;
    }

    /** Ícone e nome de cada elemento do mapa, em duas colunas. A plataforma é desenhada por código. */
    private void desenharElementos(float topo) {
        record Item(TextureRegion imagem, String nome) {
        }
        List<Item> itens = List.of(
                new Item(assets.nave(EstagioDano.INTACTA), "Sua nave"),
                new Item(assets.passageiro(TipoElemento.PROFESSOR, tempo), "Professor"),
                new Item(assets.passageiro(TipoElemento.ENGENHEIRO, tempo), "Engenheiro"),
                new Item(assets.passageiro(TipoElemento.ASTRONAUTA, tempo), "Astronauta"),
                new Item(assets.asteroide(), "Asteroide"),
                new Item(assets.inimigo(), "Inimigo"),
                new Item(null, "Plataforma (0,0)"));
        float tamanho = 30f;
        float passo = 36f;

        SpriteBatch batch = recursos.batch();
        batch.begin();
        for (int i = 0; i < itens.size(); i++) {
            Item item = itens.get(i);
            if (item.imagem() != null) {
                float x = COLUNA_ESQUERDA + (i % 2) * 180f;
                float y = topo - (i / 2) * passo - tamanho;
                float proporcao = (float) item.imagem().getRegionWidth() / item.imagem().getRegionHeight();
                float largura = proporcao >= 1f ? tamanho : tamanho * proporcao;
                float alturaIcone = proporcao >= 1f ? tamanho / proporcao : tamanho;
                batch.draw(item.imagem(), x + (tamanho - largura) / 2f, y + (tamanho - alturaIcone) / 2f, largura, alturaIcone);
            }
        }
        batch.end();

        int indicePlataforma = itens.size() - 1;
        float px = COLUNA_ESQUERDA + (indicePlataforma % 2) * 180f + tamanho / 2f;
        float py = topo - (indicePlataforma / 2) * passo - tamanho / 2f;
        formas(ShapeType.Filled, formas -> {
            formas.setColor(0.30f, 0.32f, 0.42f, 1f);
            formas.circle(px, py, 13f, 24);
            formas.setColor(0.13f, 0.14f, 0.22f, 1f);
            formas.circle(px, py, 10f, 24);
            formas.setColor(DESTAQUE);
            formas.rect(px - 5f, py - 6f, 2.5f, 12f);
            formas.rect(px + 2.5f, py - 6f, 2.5f, 12f);
            formas.rect(px - 5f, py - 1.2f, 10f, 2.4f);
        });

        textos(() -> {
            for (int i = 0; i < itens.size(); i++) {
                float x = COLUNA_ESQUERDA + (i % 2) * 180f + tamanho + 10f;
                float y = topo - (i / 2) * passo - 8f;
                texto(itens.get(i).nome(), x, y, ESCALA_TEXTO, TEXTO);
            }
        });
    }
}
