package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.ranking.RankingIndisponivelException;
import br.edu.unifor.missaomarte.application.ranking.RegistroRanking;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import java.util.Optional;

/**
 * Menu principal, com as mesmas quatro opções do console. Limpar o ranking pede confirmação,
 * como no console ("s" para sim).
 */
public class TelaMenu extends TelaBase {

    private static final String[] OPCOES = {
        "1  Iniciar Nova Missão",
        "2  Visualizar Ranking Top 5",
        "3  Resetar Histórico de Ranking",
        "4  Sair do Jogo"
    };

    private final MissaoMarteJogo jogo;
    private boolean confirmandoLimpeza;
    private String aviso = "";
    private Color corAviso = TEXTO_SECUNDARIO;
    private Optional<RegistroRanking> recorde = Optional.empty();

    public TelaMenu(MissaoMarteJogo jogo) {
        super(jogo.recursos());
        this.jogo = jogo;
        carregarRecorde();
    }

    @Override
    protected InputProcessor criarEntrada() {
        return new InputAdapter() {
            @Override
            public boolean keyDown(int tecla) {
                return confirmandoLimpeza ? confirmarLimpeza(tecla) : escolherOpcao(tecla);
            }
        };
    }

    private boolean escolherOpcao(int tecla) {
        switch (tecla) {
            case Keys.NUM_1:
            case Keys.NUMPAD_1:
                jogo.irPara(new TelaNovaPartida(jogo));
                return true;
            case Keys.NUM_2:
            case Keys.NUMPAD_2:
                jogo.irPara(new TelaRanking(jogo));
                return true;
            case Keys.NUM_3:
            case Keys.NUMPAD_3:
                confirmandoLimpeza = true;
                avisar("Você realmente deseja limpar o histórico de ranking? (S/N)", DESTAQUE);
                return true;
            case Keys.NUM_4:
            case Keys.NUMPAD_4:
            case Keys.ESCAPE:
                jogo.sair();
                return true;
            default:
                avisar("Opção inválida. Tente novamente.", ALERTA);
                return false;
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

    @Override
    protected void desenhar(float delta) {
        float centro = RecursosGraficos.LARGURA / 2f;
        textos(() -> {
            textoCentralizado("MISSÃO MARTE UNIFOR", centro, 520f, 2.6f, DESTAQUE);
            textoCentralizado("Pilote sua nave, salve os passageiros e desvie dos perigos!", centro, 450f, 1.1f,
                    TEXTO_SECUNDARIO);

            float y = 380f;
            for (String opcao : OPCOES) {
                texto(opcao, 250f, y, 1.4f, TEXTO);
                y -= 42f;
            }

            recorde.ifPresent(melhor -> textoCentralizado(
                    String.format("Recorde: %s, %d pontos", melhor.piloto(), melhor.pontuacao()),
                    centro, 170f, 1f, TEXTO_SECUNDARIO));
            textoCentralizado(aviso, centro, 125f, 1.1f, corAviso);
            textoCentralizado("Tecle o número da opção", centro, 40f, 1f, TEXTO_SECUNDARIO);
        });
    }
}
