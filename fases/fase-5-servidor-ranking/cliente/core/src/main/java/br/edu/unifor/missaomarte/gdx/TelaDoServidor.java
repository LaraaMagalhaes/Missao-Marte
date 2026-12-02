package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.servidor.RespostaServidor;
import br.edu.unifor.missaomarte.gdx.Botao.Estilo;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;

/**
 * Base das telas que mostram dados do servidor (ranking global e histórico), no mesmo estilo do
 * ranking local. Pede os dados ao abrir e desenha um dos três estados da {@link ChamadaAoServidor}:
 * carregando, falha (com "Tentar de novo" quando faz sentido) ou o conteúdo.
 *
 * <p>Teclado: {@code Enter} ou {@code Esc} voltam ao menu; {@code R} tenta de novo após uma falha.
 */
abstract class TelaDoServidor<T> extends TelaBase {

    protected final ChamadaAoServidor<T> chamada = new ChamadaAoServidor<>();
    private final Botao tentarDeNovo;

    protected TelaDoServidor(MissaoMarteJogo jogo) {
        super(jogo);
        botoes.adicionar(new Botao("Menu", 230f, 22f, 160f, 44f, Estilo.SECUNDARIO, this::voltar));
        botoes.adicionar(new Botao("Nova missão", 410f, 22f, 160f, 44f, Estilo.PRINCIPAL,
                () -> jogo.irPara(new TelaNovaPartida(jogo))));
        tentarDeNovo = botoes.adicionar(new Botao("Tentar de novo", 320f, 236f, 160f, 44f, Estilo.PRINCIPAL,
                this::carregar));
        tentarDeNovo.habilitado(false);
    }

    /** Faz a chamada à porta do servidor, entregando a resposta recebida. */
    protected abstract void buscar(RespostaServidor<T> resposta);

    protected abstract String titulo();

    protected abstract String textoCarregando();

    /** Desenha os dados já recebidos (lista pronta e ordenada pelo servidor). */
    protected abstract void desenharConteudo(T dados);

    @Override
    public void show() {
        super.show();
        if (chamada.estado() == ChamadaAoServidor.Estado.OCIOSA) {
            carregar();
        }
    }

    private void carregar() {
        buscar(chamada.iniciar(this::atualizarBotoes));
        atualizarBotoes();
    }

    private void atualizarBotoes() {
        tentarDeNovo.habilitado(chamada.podeTentarDeNovo());
    }

    private void voltar() {
        jogo.irPara(new TelaMenu(jogo));
    }

    @Override
    protected InputProcessor criarEntrada() {
        return new InputAdapter() {
            @Override
            public boolean keyDown(int tecla) {
                if (tecla == Keys.R && chamada.podeTentarDeNovo()) {
                    carregar();
                    return true;
                }
                if (tecla == Keys.ENTER || tecla == Keys.NUMPAD_ENTER || tecla == Keys.ESCAPE || tecla == Keys.SPACE) {
                    voltar();
                    return true;
                }
                return false;
            }
        };
    }

    @Override
    protected final void desenhar(float delta) {
        textos(() -> tituloCentralizado(titulo(), RecursosGraficos.LARGURA / 2f, 580f, 2.2f, DESTAQUE));
        switch (chamada.estado()) {
            case PRONTA -> desenharConteudo(chamada.valor().orElseThrow());
            case FALHOU -> desenharMensagem(chamada.falha().orElseThrow().mensagem(), true);
            default -> {
                int pontos = 1 + ((int) (tempo * 3f)) % 3;
                desenharMensagem(textoCarregando() + ".".repeat(pontos), false);
            }
        }
    }

    private void desenharMensagem(String mensagem, boolean erro) {
        painel(150f, 220f, 500f, 170f);
        textos(() -> {
            textoCentralizado(mensagem, 400f, 344f, 1.1f, erro ? ALERTA : CIANO);
            if (erro) {
                textoCentralizado(chamada.podeTentarDeNovo()
                                ? "Confira se o servidor está ligado e tente de novo (R)."
                                : "Volte ao menu e entre na conta de novo.",
                        400f, 310f, 0.9f, TEXTO_SECUNDARIO);
            }
        });
    }
}
