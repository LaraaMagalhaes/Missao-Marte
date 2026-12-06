package br.edu.unifor.missaomarte.gdx;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Estado e geometria do menu principal: quais opções aparecem, qual está selecionada, como as
 * setas a mudam, qual número escolhe cada opção e qual opção está sob um ponto da tela.
 *
 * <p>Na Fase 5 as opções dependem do modo: o convidado vê o ranking local e "Entrar ou criar
 * conta"; quem está conectado vê o ranking global, o histórico e "Sair da conta". O número de
 * atalho é a posição na lista (1 a 6).
 *
 * <p>Java puro, em unidades do mundo (800 x 600): a tela converte a posição do mouse com o
 * viewport e pergunta aqui. Assim a navegação é testada sem janela.
 */
public final class MenuPrincipal {

    /** Todas as opções possíveis; cada modo mostra só algumas. */
    public enum Opcao {
        NOVA_MISSAO("Iniciar Nova Missão"),
        COMO_JOGAR("Como Jogar"),
        RANKING_LOCAL("Ranking Local Top 5"),
        RANKING_GLOBAL("Ranking Global Top 10"),
        MEU_HISTORICO("Meu Histórico"),
        ENTRAR("Entrar ou Criar Conta"),
        SAIR_DA_CONTA("Sair da Conta"),
        RESETAR_RANKING("Resetar Ranking Local"),
        SAIR("Sair do Jogo");

        private final String rotulo;

        Opcao(String rotulo) {
            this.rotulo = rotulo;
        }

        public String rotulo() {
            return rotulo;
        }
    }

    private static final List<Opcao> CONVIDADO = List.of(
            Opcao.NOVA_MISSAO, Opcao.COMO_JOGAR, Opcao.RANKING_LOCAL, Opcao.ENTRAR, Opcao.RESETAR_RANKING, Opcao.SAIR);
    private static final List<Opcao> CONECTADO = List.of(
            Opcao.NOVA_MISSAO, Opcao.COMO_JOGAR, Opcao.RANKING_GLOBAL, Opcao.MEU_HISTORICO, Opcao.SAIR_DA_CONTA, Opcao.SAIR);

    // Geometria das linhas, em unidades do mundo.
    public static final float X = 230f;
    public static final float LARGURA = 360f;
    public static final float TOPO_PRIMEIRA = 402f;
    public static final float ALTURA_LINHA = 40f;
    /** Quanto a faixa clicável sobe acima do topo do texto (o texto tem cerca de 21 de altura). */
    private static final float FOLGA_SUPERIOR = 10f;

    private final List<Opcao> opcoes;
    private Opcao selecionada;

    private MenuPrincipal(List<Opcao> opcoes) {
        this.opcoes = opcoes;
        this.selecionada = opcoes.get(0);
    }

    /** Menu de quem não entrou numa conta. */
    public static MenuPrincipal convidado() {
        return new MenuPrincipal(CONVIDADO);
    }

    /** Menu de quem está conectado ao servidor. */
    public static MenuPrincipal conectado() {
        return new MenuPrincipal(CONECTADO);
    }

    public List<Opcao> opcoes() {
        return opcoes;
    }

    public Opcao selecionada() {
        return selecionada;
    }

    /** Seleciona a opção, se ela estiver neste menu. */
    public void selecionar(Opcao opcao) {
        Objects.requireNonNull(opcao, "opcao");
        if (opcoes.contains(opcao)) {
            selecionada = opcao;
        }
    }

    /** Número de atalho: a posição da opção na tela, a partir de 1. */
    public int numero(Opcao opcao) {
        int indice = opcoes.indexOf(opcao);
        if (indice < 0) {
            throw new IllegalArgumentException("Opção fora deste menu: " + opcao);
        }
        return indice + 1;
    }

    /** Seta para baixo: próxima opção, voltando à primeira depois da última. */
    public void descer() {
        selecionada = opcoes.get((opcoes.indexOf(selecionada) + 1) % opcoes.size());
    }

    /** Seta para cima: opção anterior, indo para a última antes da primeira. */
    public void subir() {
        selecionada = opcoes.get((opcoes.indexOf(selecionada) + opcoes.size() - 1) % opcoes.size());
    }

    /** Atalho numérico: 1 até a quantidade de opções. Fora disso, vazio. */
    public Optional<Opcao> porNumero(int numero) {
        if (numero < 1 || numero > opcoes.size()) {
            return Optional.empty();
        }
        return Optional.of(opcoes.get(numero - 1));
    }

    /** Topo do texto da opção (o BitmapFont posiciona o texto pelo topo). */
    public float topoDoTexto(Opcao opcao) {
        return TOPO_PRIMEIRA - (numero(opcao) - 1) * ALTURA_LINHA;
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
        for (Opcao opcao : opcoes) {
            float base = baseDaFaixa(opcao);
            if (y >= base && y < base + ALTURA_LINHA) {
                return Optional.of(opcao);
            }
        }
        return Optional.empty();
    }
}
