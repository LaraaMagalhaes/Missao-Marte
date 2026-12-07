package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.servidor.EnderecoInvalidoException;
import br.edu.unifor.missaomarte.application.servidor.EnderecoServidor;
import br.edu.unifor.missaomarte.application.servidor.ServidorEscolhido;
import br.edu.unifor.missaomarte.gdx.Botao.Estilo;
import br.edu.unifor.missaomarte.gdx.FormularioServidor.Campo;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector2;
import java.util.Optional;

/**
 * Configuração do servidor de ranking (Fase 6), aberta pelo botão "Servidor" do menu e da tela
 * de conta. O formulário fica em {@link FormularioServidor}; guardar o endereço e encerrar a
 * sessão ao trocar de servidor são regras da {@code TrocaDeServidor}. A tela só traduz entrada,
 * mostra o estado e desenha.
 *
 * <p>"Testar conexão" chama {@code GET /api/saude} no endereço digitado, <b>antes</b> de salvar.
 * Teclado: digitar, {@code Tab} troca o campo, {@code F2} HTTPS, {@code F5} testa,
 * {@code Enter} salva, {@code F6} restaura o padrão, {@code Esc} volta.
 */
public class TelaServidor extends TelaBase {

    private static final float CAMPO_X = 200f;
    private static final float MAQUINA_LARGURA = 400f;
    private static final float PORTA_LARGURA = 170f;
    private static final float CAMPO_ALTURA = 42f;
    private static final float Y_MAQUINA = 400f;
    private static final float Y_PORTA = 318f;

    private final Runnable voltar;
    private final FormularioServidor formulario;
    private final ChamadaAoServidor<Void> teste = new ChamadaAoServidor<>();
    private final Botao botaoHttps;
    private String mensagem = "";
    private Color corMensagem = TEXTO_SECUNDARIO;

    /** @param voltar para onde o botão "Voltar" (e o {@code Esc}) leva: o menu ou a tela de conta */
    public TelaServidor(MissaoMarteJogo jogo, Runnable voltar) {
        super(jogo);
        this.voltar = voltar;
        this.formulario = new FormularioServidor(jogo.servidorEscolhido().atual());
        botaoHttps = botoes.adicionar(new Botao("", CAMPO_X + PORTA_LARGURA + 20f, Y_PORTA, MAQUINA_LARGURA - PORTA_LARGURA - 20f,
                CAMPO_ALTURA, Estilo.SECUNDARIO, this::alternarHttps));
        botoes.adicionar(new Botao("Testar conexão", CAMPO_X, 196f, 170f, 46f, Estilo.SECUNDARIO, this::testar));
        botoes.adicionar(new Botao("Salvar", CAMPO_X + 180f, 196f, 100f, 46f, Estilo.PRINCIPAL, this::salvar));
        botoes.adicionar(new Botao("Padrão", CAMPO_X + 290f, 196f, 110f, 46f, Estilo.PERIGO, this::restaurarPadrao));
        botoes.adicionar(new Botao("Voltar", CAMPO_X, 140f, 160f, 44f, Estilo.SECUNDARIO, voltar));
        avisarSobreHttp();
    }

    @Override
    protected boolean atalhoDeSom() {
        return false; // o M pode fazer parte do endereço
    }

    // ------------------------------------------------------------------ ações

    private void alternarHttps() {
        formulario.alternarHttps();
        aoEditar();
    }

    private void aoEditar() {
        teste.limpar();
        avisarSobreHttp();
    }

    /** Valida e chama /api/saude no endereço digitado, sem salvar nada. */
    private void testar() {
        if (teste.ocupada()) {
            return;
        }
        montar().ifPresent(endereco -> {
            avisar("Testando " + endereco.url() + "...", CIANO);
            jogo.verificador().verificar(endereco, teste.iniciar(() -> aoTerminarTeste(endereco)));
        });
    }

    private void aoTerminarTeste(EnderecoServidor endereco) {
        if (teste.pronta()) {
            avisar("Servidor respondeu em " + endereco.url() + ". Pode salvar.", SUCESSO);
        } else {
            teste.falha().ifPresent(falha -> avisar("Sem resposta: " + falha.mensagem(), ALERTA));
        }
    }

    private void salvar() {
        montar().ifPresent(endereco -> {
            boolean saiu = jogo.trocaDeServidor().trocarPara(endereco);
            avisar(saiu ? "Salvo. Você saiu da conta: o login só vale no servidor que o emitiu."
                    : "Salvo. O jogo agora usa " + endereco.url() + ".", SUCESSO);
        });
    }

    private void restaurarPadrao() {
        boolean saiu = jogo.trocaDeServidor().restaurarPadrao();
        formulario.carregar(jogo.servidorEscolhido().atual());
        teste.limpar();
        avisar(saiu ? "Padrão restaurado. Você saiu da conta." : "Padrão restaurado: "
                + jogo.servidorEscolhido().atual().url() + ".", SUCESSO);
    }

    private Optional<EnderecoServidor> montar() {
        try {
            return Optional.of(formulario.montar());
        } catch (EnderecoInvalidoException e) {
            avisar(e.getMessage(), ALERTA);
            return Optional.empty();
        }
    }

    /** Sem teste em andamento, mostra o aviso de HTTP se o endereço digitado precisar dele. */
    private void avisarSobreHttp() {
        try {
            EnderecoServidor endereco = formulario.montar();
            if (endereco.precisaDeAvisoDeHttp()) {
                avisar("Atenção: HTTP fora da rede local. Senha e token iriam sem criptografia.", DESTAQUE);
                return;
            }
        } catch (EnderecoInvalidoException e) {
            // ainda digitando: a mensagem de validação aparece ao testar ou salvar
        }
        avisar("", TEXTO_SECUNDARIO);
    }

    private void avisar(String texto, Color cor) {
        mensagem = texto;
        corMensagem = cor;
    }

    private void editar(Campo campo) {
        formulario.focar(campo);
        boolean maquina = campo == Campo.MAQUINA;
        pedirTexto(maquina ? "Endereço do servidor" : "Porta", maquina ? formulario.maquina() : formulario.porta(),
                false, texto -> {
                    formulario.definirTexto(campo, texto);
                    aoEditar();
                });
    }

    // ------------------------------------------------------------------ entrada

    @Override
    protected InputProcessor criarEntrada() {
        return new InputAdapter() {
            @Override
            public boolean keyTyped(char caractere) {
                boolean aceito = formulario.digitar(caractere);
                if (aceito) {
                    aoEditar();
                }
                return aceito;
            }

            @Override
            public boolean keyDown(int tecla) {
                switch (tecla) {
                    case Keys.TAB:
                    case Keys.UP:
                    case Keys.DOWN:
                        formulario.proximoCampo();
                        return true;
                    case Keys.BACKSPACE:
                        formulario.apagar();
                        aoEditar();
                        return true;
                    case Keys.F2:
                        alternarHttps();
                        return true;
                    case Keys.F5:
                        testar();
                        return true;
                    case Keys.F6:
                        restaurarPadrao();
                        return true;
                    case Keys.ENTER:
                    case Keys.NUMPAD_ENTER:
                        salvar();
                        return true;
                    case Keys.ESCAPE:
                        voltar.run();
                        return true;
                    default:
                        return false;
                }
            }

            @Override
            public boolean mouseMoved(int telaX, int telaY) {
                boolean sobreCampo = campoEm(telaX, telaY).isPresent();
                mudarCursor(sobreCampo);
                return sobreCampo;
            }

            @Override
            public boolean touchDown(int telaX, int telaY, int ponteiro, int botao) {
                Optional<Campo> campo = botao == Buttons.LEFT ? campoEm(telaX, telaY) : Optional.empty();
                campo.ifPresent(TelaServidor.this::editar);
                return campo.isPresent();
            }
        };
    }

    private Optional<Campo> campoEm(int telaX, int telaY) {
        Vector2 mundo = recursos.paraMundo(telaX, telaY);
        if (mundo.x >= CAMPO_X && mundo.x <= CAMPO_X + MAQUINA_LARGURA
                && mundo.y >= Y_MAQUINA && mundo.y <= Y_MAQUINA + CAMPO_ALTURA) {
            return Optional.of(Campo.MAQUINA);
        }
        if (mundo.x >= CAMPO_X && mundo.x <= CAMPO_X + PORTA_LARGURA
                && mundo.y >= Y_PORTA && mundo.y <= Y_PORTA + CAMPO_ALTURA) {
            return Optional.of(Campo.PORTA);
        }
        return Optional.empty();
    }

    // ------------------------------------------------------------------ desenho

    @Override
    protected void desenhar(float delta) {
        botaoHttps.rotulo(formulario.https() ? "HTTPS: sim" : "HTTPS: não");
        botaoHttps.estilo(formulario.https() ? Estilo.PRINCIPAL : Estilo.SECUNDARIO);
        boolean cursorVisivel = ((int) (tempo * 2f)) % 2 == 0;
        ServidorEscolhido escolhido = jogo.servidorEscolhido();

        painel(CAMPO_X - 40f, 120f, MAQUINA_LARGURA + 80f, 400f);
        formas(ShapeType.Filled, formas -> {
            formas.setColor(0.02f, 0.02f, 0.08f, 0.9f);
            Pincel.arredondado(formas, CAMPO_X, Y_MAQUINA, MAQUINA_LARGURA, CAMPO_ALTURA, 8f);
            Pincel.arredondado(formas, CAMPO_X, Y_PORTA, PORTA_LARGURA, CAMPO_ALTURA, 8f);
        });
        formas(ShapeType.Line, formas -> {
            formas.setColor(formulario.campo() == Campo.MAQUINA ? DESTAQUE : BORDA_PAINEL);
            Pincel.contornoArredondado(formas, CAMPO_X, Y_MAQUINA, MAQUINA_LARGURA, CAMPO_ALTURA, 8f);
            formas.setColor(formulario.campo() == Campo.PORTA ? DESTAQUE : BORDA_PAINEL);
            Pincel.contornoArredondado(formas, CAMPO_X, Y_PORTA, PORTA_LARGURA, CAMPO_ALTURA, 8f);
        });

        textos(() -> {
            tituloCentralizado("SERVIDOR", 400f, 572f, 2.4f, DESTAQUE);
            textoCentralizado("Em uso: " + escolhido.atual().url()
                    + (escolhido.personalizado() ? "   (salvo neste aparelho)" : "   (padrão)"), 400f, 500f, 0.95f, CIANO);

            texto("ENDEREÇO (IP ou nome)", CAMPO_X, Y_MAQUINA + CAMPO_ALTURA + 22f, 0.9f, TEXTO_SECUNDARIO);
            texto(formulario.maquina() + cursor(Campo.MAQUINA, cursorVisivel), CAMPO_X + 14f, Y_MAQUINA + 31f, 1.3f, TEXTO);
            texto("PORTA", CAMPO_X, Y_PORTA + CAMPO_ALTURA + 22f, 0.9f, TEXTO_SECUNDARIO);
            texto(formulario.porta() + cursor(Campo.PORTA, cursorVisivel), CAMPO_X + 14f, Y_PORTA + 31f, 1.3f, TEXTO);

            if (!mensagem.isEmpty()) {
                textoQuebrado(mensagem, CAMPO_X, 290f, MAQUINA_LARGURA, 0.95f, corMensagem);
            }
            texto("Padrão: " + escolhido.padrao().url(), CAMPO_X + 175f, 168f, 0.85f, TEXTO_SECUNDARIO);

            textoCentralizado("Emulador: 10.0.2.2   |   Celular no Wi-Fi: IP do computador   |   Nuvem: HTTPS",
                    400f, 96f, 0.85f, TEXTO_SECUNDARIO);
            textoCentralizado("Tab troca o campo  |  F2 HTTPS  |  F5 testa  |  Enter salva  |  F6 padrão  |  Esc volta",
                    400f, 66f, 0.85f, TEXTO_SECUNDARIO);
        });
    }

    private String cursor(Campo campo, boolean visivel) {
        return formulario.campo() == campo && visivel ? "_" : "";
    }
}
