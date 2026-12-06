package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.ranking.RankingIndisponivelException;
import br.edu.unifor.missaomarte.application.ranking.RegistroRanking;
import br.edu.unifor.missaomarte.domain.TipoElemento;
import br.edu.unifor.missaomarte.gdx.Botao.Estilo;
import br.edu.unifor.missaomarte.gdx.MenuPrincipal.Opcao;
import br.edu.unifor.missaomarte.gdx.SonsDaPartida.Som;
import br.edu.unifor.missaomarte.gdx.VisualDaNave.EstagioDano;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import java.util.List;
import java.util.Optional;

/**
 * Menu principal. Escolha por número (1 a 6), por setas + Enter ou com o mouse (passar por cima
 * destaca, clicar confirma). A navegação e a geometria ficam em {@link MenuPrincipal}; esta tela
 * converte a entrada, desenha as opções como botões e anima a nave e os personagens ao redor.
 *
 * <p>As opções dependem do modo (Fase 5): o convidado vê o ranking local e "Entrar ou criar
 * conta"; quem está conectado vê o ranking global, o histórico e "Sair da conta".
 *
 * <p>Resetar o ranking local abre uma confirmação com botões "Sim, apagar" e "Cancelar" (ou S/N).
 */
public class TelaMenu extends TelaBase {

    private static final Color OPCAO = new Color(0.14f, 0.14f, 0.34f, 0.9f);
    private static final Color OPCAO_MARCADA = new Color(0.93f, 0.52f, 0.16f, 0.95f);

    private final MenuPrincipal menu;
    private final Botao confirmar;
    private final Botao cancelar;
    private String aviso = "";
    private Color corAviso = TEXTO_SECUNDARIO;
    private Optional<RegistroRanking> recorde = Optional.empty();

    public TelaMenu(MissaoMarteJogo jogo) {
        super(jogo);
        menu = jogo.conta().conectado() ? MenuPrincipal.conectado() : MenuPrincipal.convidado();
        confirmar = botoes.adicionar(new Botao("Sim, apagar", 250f, 252f, 140f, 42f, Estilo.PERIGO, this::limparRanking));
        cancelar = botoes.adicionar(new Botao("Cancelar", 410f, 252f, 140f, 42f, Estilo.SECUNDARIO, this::cancelarLimpeza));
        // Fase 6: configuração do servidor, no canto, ao lado do botão de som (ou F3).
        botoes.adicionar(new Botao("Servidor", 630f, 558f, 116f, 32f, Estilo.SECUNDARIO, this::abrirServidor));
        mostrarConfirmacao(false);
        if (!jogo.conta().conectado()) {
            carregarRecorde();
        }
    }

    /** Menu com um aviso já escrito (ex.: boas-vindas depois de entrar, ou sessão expirada). */
    public TelaMenu(MissaoMarteJogo jogo, String aviso, Color cor) {
        this(jogo);
        avisar(aviso, cor);
    }

    private boolean confirmando() {
        return confirmar.habilitado();
    }

    private void mostrarConfirmacao(boolean mostrar) {
        confirmar.habilitado(mostrar);
        cancelar.habilitado(mostrar);
    }

    // ------------------------------------------------------------------ entrada

    @Override
    protected InputProcessor criarEntrada() {
        return new InputAdapter() {
            @Override
            public boolean keyDown(int tecla) {
                return confirmando() ? confirmarPorTecla(tecla) : navegar(tecla);
            }

            @Override
            public boolean mouseMoved(int telaX, int telaY) {
                Optional<Opcao> sob = confirmando() ? Optional.empty() : opcaoSob(telaX, telaY);
                sob.ifPresent(menu::selecionar);
                mudarCursor(sob.isPresent());
                return sob.isPresent();
            }

            @Override
            public boolean touchDown(int telaX, int telaY, int ponteiro, int botao) {
                if (confirmando() || botao != Buttons.LEFT) {
                    return false;
                }
                Optional<Opcao> clicada = opcaoSob(telaX, telaY);
                clicada.ifPresent(opcao -> {
                    assets.tocar(Som.CLIQUE);
                    menu.selecionar(opcao);
                    executar(opcao);
                });
                return clicada.isPresent();
            }
        };
    }

    private Optional<Opcao> opcaoSob(int telaX, int telaY) {
        Vector2 mundo = recursos.paraMundo(telaX, telaY);
        return menu.opcaoEm(mundo.x, mundo.y);
    }

    private boolean navegar(int tecla) {
        switch (tecla) {
            case Keys.UP:
            case Keys.W:
                menu.subir();
                return true;
            case Keys.DOWN:
            case Keys.S:
                menu.descer();
                return true;
            case Keys.ENTER:
            case Keys.NUMPAD_ENTER:
            case Keys.SPACE:
                assets.tocar(Som.CLIQUE);
                executar(menu.selecionada());
                return true;
            case Keys.F3:
                abrirServidor();
                return true;
            case Keys.ESCAPE:
                jogo.sair();
                return true;
            default:
                Optional<Opcao> atalho = menu.porNumero(numeroDaTecla(tecla));
                if (atalho.isEmpty()) {
                    avisar("Opção inválida. Tente novamente.", ALERTA);
                    return false;
                }
                assets.tocar(Som.CLIQUE);
                menu.selecionar(atalho.get());
                executar(atalho.get());
                return true;
        }
    }

    // As teclas 0-9 da linha de cima e do teclado numérico têm códigos consecutivos no libGDX.
    private static int numeroDaTecla(int tecla) {
        if (tecla >= Keys.NUM_0 && tecla <= Keys.NUM_9) {
            return tecla - Keys.NUM_0;
        }
        if (tecla >= Keys.NUMPAD_0 && tecla <= Keys.NUMPAD_9) {
            return tecla - Keys.NUMPAD_0;
        }
        return -1;
    }

    private void executar(Opcao opcao) {
        switch (opcao) {
            case NOVA_MISSAO -> jogo.irPara(new TelaNovaPartida(jogo));
            case COMO_JOGAR -> jogo.irPara(new TelaComoJogar(jogo));
            case RANKING_LOCAL -> jogo.irPara(new TelaRanking(jogo));
            case RANKING_GLOBAL -> jogo.irPara(new TelaRankingGlobal(jogo));
            case MEU_HISTORICO -> jogo.irPara(new TelaHistorico(jogo));
            case ENTRAR -> jogo.irPara(new TelaConta(jogo));
            case SAIR_DA_CONTA -> {
                String nome = jogo.conta().nome().orElse("");
                jogo.conta().sair();
                jogo.irPara(new TelaMenu(jogo, "Até logo, " + nome + ". Você está jogando como convidado.",
                        TEXTO_SECUNDARIO));
            }
            case RESETAR_RANKING -> {
                mostrarConfirmacao(true);
                mudarCursor(false);
                avisar("", TEXTO_SECUNDARIO);
            }
            case SAIR -> jogo.sair();
        }
    }

    private void abrirServidor() {
        jogo.irPara(new TelaServidor(jogo, () -> jogo.irPara(new TelaMenu(jogo))));
    }

    private boolean confirmarPorTecla(int tecla) {
        if (tecla == Keys.S || tecla == Keys.Y) {
            limparRanking();
            return true;
        }
        if (tecla == Keys.N || tecla == Keys.ESCAPE) {
            cancelarLimpeza();
            return true;
        }
        return false;
    }

    private void limparRanking() {
        mostrarConfirmacao(false);
        try {
            jogo.ranking().limpar();
            recorde = Optional.empty();
            avisar("Ranking resetado com sucesso!", SUCESSO);
        } catch (RankingIndisponivelException e) {
            avisar("Erro ao resetar ranking: " + e.getMessage(), ALERTA);
        }
    }

    private void cancelarLimpeza() {
        mostrarConfirmacao(false);
        avisar("Operação cancelada.", TEXTO_SECUNDARIO);
    }

    private void carregarRecorde() {
        try {
            recorde = jogo.ranking().recorde();
        } catch (RankingIndisponivelException e) {
            avisar("Não foi possível ler o ranking: " + e.getMessage(), ALERTA);
        }
    }

    private void avisar(String texto, Color cor) {
        aviso = texto;
        corAviso = cor;
    }

    // ------------------------------------------------------------------ desenho

    @Override
    protected void desenhar(float delta) {
        desenharPersonagens();

        Opcao selecionada = menu.selecionada();
        formas(ShapeType.Filled, formas -> {
            for (Opcao opcao : menu.opcoes()) {
                float y = menu.baseDaFaixa(opcao) + 3f;
                formas.setColor(0f, 0f, 0f, 0.35f);
                Pincel.arredondado(formas, MenuPrincipal.X + 2f, y - 3f, MenuPrincipal.LARGURA, MenuPrincipal.ALTURA_LINHA - 6f, 10f);
                formas.setColor(opcao == selecionada ? OPCAO_MARCADA : OPCAO);
                Pincel.arredondado(formas, MenuPrincipal.X, y, MenuPrincipal.LARGURA, MenuPrincipal.ALTURA_LINHA - 6f, 10f);
            }
        });
        formas(ShapeType.Line, formas -> {
            for (Opcao opcao : menu.opcoes()) {
                formas.setColor(opcao == selecionada ? DESTAQUE : BORDA_PAINEL);
                Pincel.contornoArredondado(formas, MenuPrincipal.X, menu.baseDaFaixa(opcao) + 3f,
                        MenuPrincipal.LARGURA, MenuPrincipal.ALTURA_LINHA - 6f, 10f);
            }
        });

        float centro = RecursosGraficos.LARGURA / 2f;
        textos(() -> {
            tituloCentralizado("MISSÃO MARTE", centro, 545f, 3.4f, DESTAQUE);
            tituloCentralizado("UNIFOR", centro, 486f, 1.4f, CIANO);
            textoCentralizado("Pilote sua nave, resgate a tripulação e desvie dos perigos!", centro, 452f, 1f,
                    TEXTO_SECUNDARIO);
            for (Opcao opcao : menu.opcoes()) {
                Color cor = opcao == selecionada ? TEXTO : TEXTO_SECUNDARIO;
                texto(menu.numero(opcao) + "", MenuPrincipal.X + 18f, menu.topoDoTexto(opcao), 1.4f, DESTAQUE);
                texto(opcao.rotulo(), MenuPrincipal.X + 50f, menu.topoDoTexto(opcao), 1.4f, cor);
            }
            Optional<String> conectado = jogo.conta().nome();
            if (conectado.isPresent()) {
                textoCentralizado("Conectado como " + conectado.get() + "   |   ranking global ativo",
                        centro, 158f, 1f, CIANO);
            } else {
                textoCentralizado(recorde
                                .map(melhor -> String.format("Recorde local: %s, %d pontos   |   modo convidado",
                                        melhor.piloto(), melhor.pontuacao()))
                                .orElse("Modo convidado: ranking local neste computador"),
                        centro, 158f, 1f, recorde.isPresent() ? DESTAQUE : TEXTO_SECUNDARIO);
            }
            textoCentralizado(aviso, centro, 130f, 1.05f, corAviso);
            textoCentralizado("Setas ou mouse escolhem   |   Enter ou clique confirma   |   1 a 6: atalho   |   M: som",
                    centro, 30f, 0.85f, TEXTO_SECUNDARIO);
        });

        if (confirmando()) {
            formas(ShapeType.Filled, formas -> {
                formas.setColor(0f, 0f, 0f, 0.6f);
                formas.rect(recursos.xVisivel(), 0f, recursos.larguraDoMundo(), RecursosGraficos.ALTURA);
            });
            painel(220f, 236f, 360f, 130f);
            textos(() -> {
                tituloCentralizado("Apagar o ranking local?", centro, 350f, 1.5f, DESTAQUE);
                textoCentralizado("Todos os registros serão perdidos.  (S / N)", centro, 318f, 0.95f, TEXTO_SECUNDARIO);
            });
        }
    }

    /** Nave e personagens animados nas laterais do menu, só de enfeite. */
    private void desenharPersonagens() {
        SpriteBatch batch = recursos.batch();
        batch.begin();
        float flutuar = MathUtils.sin(tempo * 1.8f) * 6f;
        batch.draw(assets.nave(EstagioDano.INTACTA), 96f, 470f + flutuar, 24f, 24f, 48f, 48f, 1.6f, 1.6f,
                -20f + MathUtils.sin(tempo) * 6f);
        float ufoX = 640f + MathUtils.sin(tempo * 0.7f) * 40f;
        TextureRegion ufo = assets.inimigo();
        batch.draw(ufo, ufoX, 460f + MathUtils.sin(tempo * 2.4f) * 8f, 50f, 54f);
        List<TipoElemento> tipos = List.of(TipoElemento.ASTRONAUTA, TipoElemento.PROFESSOR, TipoElemento.ENGENHEIRO);
        float[][] lugares = {{90f, 170f}, {690f, 230f}, {168f, 300f}};
        for (int i = 0; i < tipos.size(); i++) {
            TextureRegion quadro = assets.passageiro(tipos.get(i), tempo + i * 0.5f);
            float altura = 110f;
            float largura = altura * quadro.getRegionWidth() / quadro.getRegionHeight();
            float bob = MathUtils.sin(tempo * 1.5f + i * 2f) * 4f;
            batch.draw(quadro, lugares[i][0] - largura / 2f, lugares[i][1] + bob, largura, altura);
        }
        batch.end();
    }
}
