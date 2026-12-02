package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.ranking.RankingIndisponivelException;
import br.edu.unifor.missaomarte.application.ranking.RegistroRanking;
import br.edu.unifor.missaomarte.gdx.MenuPrincipal.Opcao;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector2;
import java.util.Optional;

/**
 * Menu principal. Escolha por número (1 a 5), por setas + Enter ou com o mouse
 * (passar por cima destaca, clicar confirma). A navegação e a geometria ficam em
 * {@link MenuPrincipal}; esta tela só converte a entrada e desenha.
 *
 * <p>Limpar o ranking pede confirmação, como no console ("S" para sim).
 */
public class TelaMenu extends TelaBase {

    private static final Color FAIXA = new Color(0.16f, 0.12f, 0.28f, 1f);

    private final MissaoMarteJogo jogo;
    private final MenuPrincipal menu = new MenuPrincipal();
    private boolean confirmandoLimpeza;
    private String aviso = "";
    private Color corAviso = TEXTO_SECUNDARIO;
    private Optional<RegistroRanking> recorde = Optional.empty();

    public TelaMenu(MissaoMarteJogo jogo) {
        super(jogo.recursos());
        this.jogo = jogo;
        carregarRecorde();
    }

    // ------------------------------------------------------------------ entrada

    @Override
    protected InputProcessor criarEntrada() {
        return new InputAdapter() {
            @Override
            public boolean keyDown(int tecla) {
                return confirmandoLimpeza ? confirmarLimpeza(tecla) : navegar(tecla);
            }

            @Override
            public boolean mouseMoved(int telaX, int telaY) {
                if (confirmandoLimpeza) {
                    return false;
                }
                opcaoSob(telaX, telaY).ifPresent(menu::selecionar);
                return true;
            }

            @Override
            public boolean touchDown(int telaX, int telaY, int ponteiro, int botao) {
                if (confirmandoLimpeza || botao != Buttons.LEFT) {
                    return false;
                }
                Optional<Opcao> clicada = opcaoSob(telaX, telaY);
                clicada.ifPresent(opcao -> {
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
                executar(menu.selecionada());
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
            case RANKING -> jogo.irPara(new TelaRanking(jogo));
            case RESETAR_RANKING -> {
                confirmandoLimpeza = true;
                avisar("Você realmente deseja limpar o histórico de ranking? (S/N)", DESTAQUE);
            }
            case SAIR -> jogo.sair();
        }
    }

    private boolean confirmarLimpeza(int tecla) {
        if (tecla == Keys.S || tecla == Keys.Y) {
            confirmandoLimpeza = false;
            try {
                jogo.ranking().limpar();
                recorde = Optional.empty();
                avisar("Ranking resetado com sucesso!", SUCESSO);
            } catch (RankingIndisponivelException e) {
                avisar("Erro ao resetar ranking: " + e.getMessage(), ALERTA);
            }
            return true;
        }
        if (tecla == Keys.N || tecla == Keys.ESCAPE) {
            confirmandoLimpeza = false;
            avisar("Operação cancelada.", TEXTO_SECUNDARIO);
            return true;
        }
        return false;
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
        Opcao selecionada = menu.selecionada();
        float faixaX = MenuPrincipal.X - 16f;
        float faixaLargura = MenuPrincipal.LARGURA + 32f;
        float faixaY = menu.baseDaFaixa(selecionada);

        formas(ShapeType.Filled, formas -> {
            formas.setColor(FAIXA);
            formas.rect(faixaX, faixaY, faixaLargura, MenuPrincipal.ALTURA_LINHA);
        });
        formas(ShapeType.Line, formas -> {
            formas.setColor(DESTAQUE);
            formas.rect(faixaX, faixaY, faixaLargura, MenuPrincipal.ALTURA_LINHA);
        });

        float centro = RecursosGraficos.LARGURA / 2f;
        textos(() -> {
            textoCentralizado("MISSÃO MARTE UNIFOR", centro, 530f, 2.6f, DESTAQUE);
            textoCentralizado("Pilote sua nave, salve os passageiros e desvie dos perigos!", centro, 462f, 1.1f,
                    TEXTO_SECUNDARIO);

            for (Opcao opcao : Opcao.values()) {
                boolean marcada = opcao == selecionada;
                texto((marcada ? "> " : "   ") + opcao.numero() + "  " + opcao.rotulo(),
                        MenuPrincipal.X, menu.topoDoTexto(opcao), 1.4f, marcada ? DESTAQUE : TEXTO);
            }

            recorde.ifPresent(melhor -> textoCentralizado(
                    String.format("Recorde: %s, %d pontos", melhor.piloto(), melhor.pontuacao()),
                    centro, 150f, 1f, TEXTO_SECUNDARIO));
            textoCentralizado(aviso, centro, 118f, 1.1f, corAviso);
            textoCentralizado("Setas ou mouse: escolher   |   Enter ou clique: confirmar   |   1 a 5: atalho",
                    centro, 40f, 1f, TEXTO_SECUNDARIO);
        });
    }
}
