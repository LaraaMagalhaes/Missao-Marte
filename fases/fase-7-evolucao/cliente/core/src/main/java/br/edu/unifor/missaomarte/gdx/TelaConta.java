package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.servidor.FalhaServidor;
import br.edu.unifor.missaomarte.application.servidor.Sessao;
import br.edu.unifor.missaomarte.gdx.Botao.Estilo;
import br.edu.unifor.missaomarte.gdx.FormularioConta.Campo;
import br.edu.unifor.missaomarte.gdx.FormularioConta.Modo;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector2;
import java.util.Optional;

/**
 * Entrar numa conta ou criar uma. O estado do formulário fica em {@link FormularioConta} e a
 * decisão (entrar, cadastrar e já entrar) na {@code ContaDoJogador}; a tela só traduz entrada,
 * mostra o estado da chamada e desenha.
 *
 * <p>Teclado: digitar, {@code Tab} ou setas trocam o campo, {@code F2} alterna entre entrar e
 * criar conta, {@code Enter} confirma, {@code Esc} volta. Aqui o {@code M} é letra, não o atalho de som.
 * Enquanto espera o servidor, a tela ignora digitação e novos envios.
 */
public class TelaConta extends TelaBase {

    private static final float CAMPO_X = 200f;
    private static final float CAMPO_LARGURA = 400f;
    private static final float CAMPO_ALTURA = 42f;
    private static final float Y_NOME = 386f;
    private static final float Y_SENHA = 306f;

    private final FormularioConta formulario = new FormularioConta();
    private final ChamadaAoServidor<Sessao> chamada = new ChamadaAoServidor<>();
    private final Botao abaEntrar;
    private final Botao abaCriar;
    private final Botao confirmar;
    private String aviso = "";

    public TelaConta(MissaoMarteJogo jogo) {
        super(jogo);
        abaEntrar = botoes.adicionar(new Botao("Entrar", 230f, 462f, 165f, 38f, Estilo.PRINCIPAL,
                () -> trocarModo(Modo.ENTRAR)));
        abaCriar = botoes.adicionar(new Botao("Criar conta", 405f, 462f, 165f, 38f, Estilo.SECUNDARIO,
                () -> trocarModo(Modo.CRIAR_CONTA)));
        botoes.adicionar(new Botao("Voltar", CAMPO_X, 178f, 160f, 46f, Estilo.SECUNDARIO, this::voltar));
        confirmar = botoes.adicionar(new Botao("Entrar", CAMPO_X + CAMPO_LARGURA - 180f, 178f, 180f, 46f,
                Estilo.PRINCIPAL, this::enviar));
        // Fase 6: escolher o servidor antes de entrar (ou F3).
        botoes.adicionar(new Botao("Servidor", 630f, 558f, 116f, 32f, Estilo.SECUNDARIO, this::abrirServidor));
    }

    private void abrirServidor() {
        if (!chamada.ocupada()) {
            jogo.irPara(new TelaServidor(jogo, () -> jogo.irPara(new TelaConta(jogo))));
        }
    }

    @Override
    protected boolean atalhoDeSom() {
        return false;
    }

    // ------------------------------------------------------------------ entrada

    @Override
    protected InputProcessor criarEntrada() {
        return new InputAdapter() {
            @Override
            public boolean keyTyped(char caractere) {
                if (chamada.ocupada()) {
                    return false;
                }
                boolean aceito = formulario.digitar(caractere);
                if (aceito) {
                    aviso = "";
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
                        return true;
                    case Keys.F2:
                        trocarModo(formulario.modo() == Modo.ENTRAR ? Modo.CRIAR_CONTA : Modo.ENTRAR);
                        return true;
                    case Keys.ENTER:
                    case Keys.NUMPAD_ENTER:
                        enviar();
                        return true;
                    case Keys.F3:
                        abrirServidor();
                        return true;
                    case Keys.ESCAPE:
                        voltar();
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
                campo.ifPresent(TelaConta.this::editar);
                return campo.isPresent();
            }
        };
    }

    private Optional<Campo> campoEm(int telaX, int telaY) {
        Vector2 mundo = recursos.paraMundo(telaX, telaY);
        if (mundo.x < CAMPO_X || mundo.x > CAMPO_X + CAMPO_LARGURA) {
            return Optional.empty();
        }
        if (mundo.y >= Y_NOME && mundo.y <= Y_NOME + CAMPO_ALTURA) {
            return Optional.of(Campo.NOME);
        }
        if (mundo.y >= Y_SENHA && mundo.y <= Y_SENHA + CAMPO_ALTURA) {
            return Optional.of(Campo.SENHA);
        }
        return Optional.empty();
    }

    /**
     * Toque num campo: foca nele e, no celular, abre a caixa de texto do sistema. Na senha a caixa
     * usa o teclado de senha e começa vazia: a senha digitada antes nunca é mostrada.
     */
    private void editar(Campo campo) {
        formulario.focar(campo);
        if (chamada.ocupada()) {
            return;
        }
        boolean senha = campo == Campo.SENHA;
        pedirTexto(senha ? "Senha" : "Nome da conta", senha ? "" : formulario.nome(), senha, texto -> {
            formulario.definirTexto(campo, texto);
            aviso = "";
        });
    }

    private void trocarModo(Modo modo) {
        if (chamada.ocupada()) {
            return;
        }
        formulario.modo(modo);
        chamada.limpar();
        aviso = "";
    }

    private void voltar() {
        jogo.irPara(new TelaMenu(jogo));
    }

    private void enviar() {
        if (chamada.ocupada()) {
            return; // Enter repetido enquanto o servidor ainda não respondeu
        }
        Optional<String> problema = formulario.problema();
        if (problema.isPresent()) {
            aviso = problema.get();
            return;
        }
        aviso = "";
        if (formulario.modo() == Modo.ENTRAR) {
            jogo.conta().entrar(formulario.nome(), formulario.senha(), chamada.iniciar(this::aoResponder));
        } else {
            jogo.conta().criarConta(formulario.nome(), formulario.senha(), chamada.iniciar(this::aoResponder));
        }
    }

    /** Já na thread de desenho (o adaptador usa postRunnable). */
    private void aoResponder() {
        chamada.valor().ifPresent(sessao -> {
            formulario.esquecerSenha();
            jogo.irPara(new TelaMenu(jogo, "Bem-vindo(a), " + sessao.nome()
                    + "! Seus resultados vão para o ranking global.", SUCESSO));
        });
    }

    // ------------------------------------------------------------------ desenho

    @Override
    protected void desenhar(float delta) {
        boolean entrando = formulario.modo() == Modo.ENTRAR;
        abaEntrar.estilo(entrando ? Estilo.PRINCIPAL : Estilo.SECUNDARIO);
        abaCriar.estilo(entrando ? Estilo.SECUNDARIO : Estilo.PRINCIPAL);
        confirmar.rotulo(chamada.podeTentarDeNovo() ? "Tentar de novo" : formulario.modo().rotulo());
        boolean cursorVisivel = ((int) (tempo * 2f)) % 2 == 0;

        painel(CAMPO_X - 40f, 150f, CAMPO_LARGURA + 80f, 360f);
        formas(ShapeType.Filled, formas -> {
            formas.setColor(0.02f, 0.02f, 0.08f, 0.9f);
            Pincel.arredondado(formas, CAMPO_X, Y_NOME, CAMPO_LARGURA, CAMPO_ALTURA, 8f);
            Pincel.arredondado(formas, CAMPO_X, Y_SENHA, CAMPO_LARGURA, CAMPO_ALTURA, 8f);
        });
        formas(ShapeType.Line, formas -> {
            formas.setColor(formulario.campo() == Campo.NOME ? DESTAQUE : BORDA_PAINEL);
            Pincel.contornoArredondado(formas, CAMPO_X, Y_NOME, CAMPO_LARGURA, CAMPO_ALTURA, 8f);
            formas.setColor(formulario.campo() == Campo.SENHA ? DESTAQUE : BORDA_PAINEL);
            Pincel.contornoArredondado(formas, CAMPO_X, Y_SENHA, CAMPO_LARGURA, CAMPO_ALTURA, 8f);
        });

        textos(() -> {
            tituloCentralizado(entrando ? "ENTRAR NA CONTA" : "CRIAR CONTA", 400f, 572f, 2.4f, DESTAQUE);
            textoCentralizado("Conectado, seus resultados vão para o ranking global do servidor.",
                    400f, 528f, 0.95f, TEXTO_SECUNDARIO);

            texto("NOME", CAMPO_X, Y_NOME + CAMPO_ALTURA + 22f, 0.9f, TEXTO_SECUNDARIO);
            String cursorNome = formulario.campo() == Campo.NOME && cursorVisivel ? "_" : "";
            texto(formulario.nome() + cursorNome, CAMPO_X + 14f, Y_NOME + 31f, 1.4f, TEXTO);

            texto("SENHA", CAMPO_X, Y_SENHA + CAMPO_ALTURA + 22f, 0.9f, TEXTO_SECUNDARIO);
            String cursorSenha = formulario.campo() == Campo.SENHA && cursorVisivel ? "_" : "";
            texto(formulario.senhaMascarada() + cursorSenha, CAMPO_X + 14f, Y_SENHA + 31f, 1.4f, TEXTO);
            if (!entrando) {
                texto("Nome: 3 a 16 letras, números, _ ou -.   Senha: 8 caracteres ou mais.",
                        CAMPO_X, Y_SENHA - 10f, 0.8f, TEXTO_SECUNDARIO);
            }

            desenharSituacao();

            textoCentralizado("Tab troca o campo   |   F2 alterna entrar e criar conta   |   Enter confirma   |   Esc volta",
                    400f, 66f, 0.85f, TEXTO_SECUNDARIO);
            textoCentralizado("Sem conta você continua jogando como convidado, com o ranking local.",
                    400f, 120f, 0.85f, TEXTO_SECUNDARIO);
        });
    }

    private void desenharSituacao() {
        String texto = aviso;
        Color cor = ALERTA;
        if (chamada.ocupada()) {
            int pontos = 1 + ((int) (tempo * 3f)) % 3;
            texto = "Conectando ao servidor" + ".".repeat(pontos);
            cor = CIANO;
        } else if (texto.isEmpty() && chamada.falhou()) {
            FalhaServidor falha = chamada.falha().orElseThrow();
            texto = falha.mensagem();
        }
        if (!texto.isEmpty()) {
            textoCentralizado(texto, 400f, 262f, 1f, cor);
        }
    }
}
