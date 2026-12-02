package br.edu.unifor.missaomarte.gdx;

import java.util.Objects;
import java.util.Optional;

/**
 * Estado e geometria do menu principal: qual opção está selecionada, como as setas a mudam,
 * qual número escolhe cada opção e qual opção está sob um ponto da tela (mouse ou toque).
 *
 * <p>Java puro, em unidades do mundo (800 x 600): a tela converte a posição do mouse com o
 * viewport e pergunta aqui. Assim a navegação é testada sem janela, e o toque do Android
 * (Fase 6) usa a mesma conta.
 */
public final class MenuPrincipal {

    /** Opções na ordem em que aparecem; o número de atalho é a posição (1 a 5). */
    public enum Opcao {
        NOVA_MISSAO("Iniciar Nova Missão"),
        COMO_JOGAR("Como Jogar"),
        RANKING("Visualizar Ranking Top 5"),
        RESETAR_RANKING("Resetar Histórico de Ranking"),
        SAIR("Sair do Jogo");

        private final String rotulo;

        Opcao(String rotulo) {
            this.rotulo = rotulo;
        }

        public String rotulo() {
            return rotulo;
        }

        public int numero() {
            return ordinal() + 1;
        }
    }

    // Geometria das linhas, em unidades do mundo.
    public static final float X = 230f;
    public static final float LARGURA = 360f;
    public static final float TOPO_PRIMEIRA = 395f;
    public static final float ALTURA_LINHA = 44f;
    /** Quanto a faixa clicável sobe acima do topo do texto (o texto tem cerca de 21 de altura). */
    private static final float FOLGA_SUPERIOR = 11f;

    private static final Opcao[] OPCOES = Opcao.values();

    private Opcao selecionada = Opcao.NOVA_MISSAO;

    public Opcao selecionada() {
        return selecionada;
    }

    public void selecionar(Opcao opcao) {
        selecionada = Objects.requireNonNull(opcao, "opcao");
    }

    /** Seta para baixo: próxima opção, voltando à primeira depois da última. */
    public void descer() {
        selecionada = OPCOES[(selecionada.ordinal() + 1) % OPCOES.length];
    }

    /** Seta para cima: opção anterior, indo para a última antes da primeira. */
    public void subir() {
        selecionada = OPCOES[(selecionada.ordinal() + OPCOES.length - 1) % OPCOES.length];
    }

    /** Atalho numérico: 1 a 5. Fora disso, vazio. */
    public Optional<Opcao> porNumero(int numero) {
        if (numero < 1 || numero > OPCOES.length) {
            return Optional.empty();
        }
        return Optional.of(OPCOES[numero - 1]);
    }

    /** Topo do texto da opção (o BitmapFont posiciona o texto pelo topo). */
    public float topoDoTexto(Opcao opcao) {
        return TOPO_PRIMEIRA - opcao.ordinal() * ALTURA_LINHA;
    }

    /** Borda de baixo da faixa destacada/clicável da opção. */
    public float baseDaFaixa(Opcao opcao) {
        return topoDoTexto(opcao) + FOLGA_SUPERIOR - ALTURA_LINHA;
    }

    /** Opção cuja faixa contém o ponto, em unidades do mundo; vazio fora de todas. */
    public Optional<Opcao> opcaoEm(float x, float y) {
        if (x < X || x > X + LARGURA) {
            return Optional.empty();
        }
        for (Opcao opcao : OPCOES) {
            float base = baseDaFaixa(opcao);
            if (y >= base && y < base + ALTURA_LINHA) {
                return Optional.of(opcao);
            }
        }
        return Optional.empty();
    }
}
