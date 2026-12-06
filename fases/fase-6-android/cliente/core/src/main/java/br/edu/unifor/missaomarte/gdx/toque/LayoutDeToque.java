package br.edu.unifor.missaomarte.gdx.toque;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Onde ficam os botões grandes da partida no modo toque. Java puro, testado sem janela.
 *
 * <p>A partida ocupa os 800 primeiros do mundo; o que sobra à direita (num celular 20:9, uns 530)
 * recebe os controles: o direcional embaixo, em cruz, e acima dele uma grade 2 x 2 com Embarcar,
 * Pausar, Abortar e Som. Tudo acompanha a largura da sobra, com um teto de tamanho para não
 * ficar enorme em telas muito largas.
 *
 * <p>Sem sobra suficiente (tela 4:3 ou quase), não há layout: a partida continua com os botões
 * pequenos do painel lateral, os mesmos do desktop.
 */
public final class LayoutDeToque {

    /** Largura onde começa a área livre: o fim do conteúdo da partida. */
    public static final float INICIO = 800f;
    /** Menor sobra que comporta os controles com um tamanho que ainda dá para tocar. */
    public static final float SOBRA_MINIMA = 240f;
    static final float ALTURA = 600f;
    static final float MARGEM = 14f;
    static final float ESPACO = 10f;
    static final float SETA_MAXIMA = 110f;
    static final float ACAO_ALTURA_MAXIMA = 70f;

    private final Map<ControleDeToque, AreaDeToque> areas;

    private LayoutDeToque(Map<ControleDeToque, AreaDeToque> areas) {
        this.areas = Collections.unmodifiableMap(areas);
    }

    /** Layout para um mundo desta largura; vazio se não sobra espaço à direita da partida. */
    public static Optional<LayoutDeToque> para(float larguraDoMundo) {
        float sobra = larguraDoMundo - INICIO;
        if (sobra < SOBRA_MINIMA) {
            return Optional.empty();
        }
        float util = sobra - 2 * MARGEM;
        float x0 = INICIO + MARGEM;

        // Direcional: 3 x 3 células, só as do meio de cada lado são botões.
        float seta = Math.min(SETA_MAXIMA, (util - 2 * ESPACO) / 3f);
        float cruz = 3 * seta + 2 * ESPACO;
        float cruzX = x0 + (util - cruz) / 2f;
        float cruzY = MARGEM;

        Map<ControleDeToque, AreaDeToque> areas = new EnumMap<>(ControleDeToque.class);
        areas.put(ControleDeToque.CIMA, new AreaDeToque(cruzX + seta + ESPACO, cruzY + 2 * (seta + ESPACO), seta, seta));
        areas.put(ControleDeToque.ESQUERDA, new AreaDeToque(cruzX, cruzY + seta + ESPACO, seta, seta));
        areas.put(ControleDeToque.DIREITA, new AreaDeToque(cruzX + 2 * (seta + ESPACO), cruzY + seta + ESPACO, seta, seta));
        areas.put(ControleDeToque.BAIXO, new AreaDeToque(cruzX + seta + ESPACO, cruzY, seta, seta));

        // Ações: grade 2 x 2 acima do direcional.
        float acaoLargura = (util - ESPACO) / 2f;
        float acaoAltura = Math.min(ACAO_ALTURA_MAXIMA, acaoLargura * 0.6f);
        float linhaDeBaixo = cruzY + cruz + 3 * ESPACO;
        float linhaDeCima = linhaDeBaixo + acaoAltura + ESPACO;
        areas.put(ControleDeToque.EMBARCAR, new AreaDeToque(x0, linhaDeCima, acaoLargura, acaoAltura));
        areas.put(ControleDeToque.PAUSAR, new AreaDeToque(x0 + acaoLargura + ESPACO, linhaDeCima, acaoLargura, acaoAltura));
        areas.put(ControleDeToque.ABORTAR, new AreaDeToque(x0, linhaDeBaixo, acaoLargura, acaoAltura));
        areas.put(ControleDeToque.SOM, new AreaDeToque(x0 + acaoLargura + ESPACO, linhaDeBaixo, acaoLargura, acaoAltura));
        return Optional.of(new LayoutDeToque(areas));
    }

    public Map<ControleDeToque, AreaDeToque> areas() {
        return areas;
    }

    public AreaDeToque area(ControleDeToque controle) {
        return areas.get(controle);
    }

    /** Controle sob o ponto (em unidades do mundo), ou vazio. */
    public Optional<ControleDeToque> controleEm(float x, float y) {
        return areas.entrySet().stream()
                .filter(par -> par.getValue().contem(x, y))
                .map(Map.Entry::getKey)
                .findFirst();
    }
}
