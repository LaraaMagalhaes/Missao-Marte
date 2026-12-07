package br.edu.unifor.missaomarte.gdx.toque;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Onde ficam os controles da partida no modo toque, no jeito dos controles de celular. Java puro,
 * testado sem janela.
 *
 * <p>A partida (mapa e painel, 800 de largura) fica no meio do mundo estendido, e a sobra se divide
 * entre os dois lados, onde ficam os polegares:
 * <ul>
 *   <li><b>esquerda</b>: direcional em cruz, como o de um controle de videogame;</li>
 *   <li><b>direita</b>: Embarcar (o botão redondo maior, embaixo, como o "A"), Abortar (menor, na
 *       diagonal acima, como o "B") e Pausar (pequeno, mais acima, longe do polegar).</li>
 * </ul>
 * Coordenadas no mundo com o conteúdo de 0 a 800: o lado esquerdo tem x negativo.
 *
 * <p>Os tamanhos são os de referência para um celular 20:9 (sobra de cerca de 266 de cada lado) e
 * diminuem um pouco em telas menos largas. Sem sobra suficiente (16:9, 4:3), não há layout: a
 * partida usa os botões pequenos do painel, os mesmos do desktop.
 */
public final class LayoutDeToque {

    /** Largura do conteúdo da partida, que fica no meio. */
    public static final float CONTEUDO = 800f;
    /** Menor sobra de cada lado que ainda comporta os controles num tamanho que dá para tocar. */
    public static final float LADO_MINIMO = 200f;
    /** Sobra de cada lado num celular 20:9, para a qual os tamanhos de referência foram pensados. */
    static final float LADO_REFERENCIA = 266f;
    static final float ALTURA = 600f;

    /** Tamanhos de referência, em unidades do mundo. */
    static final float CELULA_DIRECIONAL = 64f;
    static final float DIAMETRO_EMBARCAR = 96f;
    static final float DIAMETRO_ABORTAR = 72f;
    static final float DIAMETRO_PAUSAR = 56f;
    private static final float MARGEM_INFERIOR = 40f;

    private final float lado;
    private final Map<ControleDeToque, AreaDeToque> areas;

    private LayoutDeToque(float lado, Map<ControleDeToque, AreaDeToque> areas) {
        this.lado = lado;
        this.areas = Collections.unmodifiableMap(areas);
    }

    /** Layout para um mundo desta largura; vazio se a sobra de cada lado não comporta os controles. */
    public static Optional<LayoutDeToque> para(float larguraDoMundo) {
        float lado = (larguraDoMundo - CONTEUDO) / 2f;
        if (lado < LADO_MINIMO) {
            return Optional.empty();
        }
        float escala = Math.min(1f, lado / LADO_REFERENCIA);
        Map<ControleDeToque, AreaDeToque> areas = new EnumMap<>(ControleDeToque.class);

        // Direcional: cruz de 3 x 3 células no centro da sobra da esquerda; só os braços são botões.
        float celula = CELULA_DIRECIONAL * escala;
        float cruzX = -lado / 2f;
        float cruzY = MARGEM_INFERIOR + 1.5f * celula + 14f * escala;
        areas.put(ControleDeToque.CIMA, quadrado(cruzX, cruzY + celula, celula));
        areas.put(ControleDeToque.BAIXO, quadrado(cruzX, cruzY - celula, celula));
        areas.put(ControleDeToque.ESQUERDA, quadrado(cruzX - celula, cruzY, celula));
        areas.put(ControleDeToque.DIREITA, quadrado(cruzX + celula, cruzY, celula));

        // Ações: Embarcar embaixo, Abortar na diagonal acima e à esquerda, Pausar mais acima.
        float embarcar = DIAMETRO_EMBARCAR * escala;
        float abortar = DIAMETRO_ABORTAR * escala;
        float pausar = DIAMETRO_PAUSAR * escala;
        float embarcarX = CONTEUDO + lado / 2f + 20f * escala;
        float embarcarY = MARGEM_INFERIOR + embarcar / 2f + 20f * escala;
        float distancia = (embarcar + abortar) / 2f + 14f * escala;
        float diagonal = distancia * 0.7071f;
        areas.put(ControleDeToque.EMBARCAR, quadrado(embarcarX, embarcarY, embarcar));
        areas.put(ControleDeToque.ABORTAR, quadrado(embarcarX - diagonal, embarcarY + diagonal, abortar));
        areas.put(ControleDeToque.PAUSAR, quadrado(CONTEUDO + lado / 2f, embarcarY + 2.6f * embarcar, pausar));
        return Optional.of(new LayoutDeToque(lado, areas));
    }

    /** Área quadrada com centro em (x, y); nos botões redondos é o quadrado em volta do círculo. */
    private static AreaDeToque quadrado(float centroX, float centroY, float lado) {
        return new AreaDeToque(centroX - lado / 2f, centroY - lado / 2f, lado, lado);
    }

    /** Sobra do mundo de cada lado da partida. */
    public float lado() {
        return lado;
    }

    public Map<ControleDeToque, AreaDeToque> areas() {
        return areas;
    }

    public AreaDeToque area(ControleDeToque controle) {
        return areas.get(controle);
    }

    /** Centro da cruz do direcional (para desenhar a base e o miolo). */
    public float centroDoDirecionalX() {
        return area(ControleDeToque.CIMA).centroX();
    }

    public float centroDoDirecionalY() {
        return area(ControleDeToque.ESQUERDA).centroY();
    }

    /** Controle sob o ponto (em unidades do mundo), ou vazio. Botões redondos respondem dentro do círculo. */
    public Optional<ControleDeToque> controleEm(float x, float y) {
        return areas.entrySet().stream()
                .filter(par -> par.getKey().redondo() ? dentroDoCirculo(par.getValue(), x, y) : par.getValue().contem(x, y))
                .map(Map.Entry::getKey)
                .findFirst();
    }

    private static boolean dentroDoCirculo(AreaDeToque area, float x, float y) {
        float dx = x - area.centroX();
        float dy = y - area.centroY();
        float raio = area.largura() / 2f;
        return dx * dx + dy * dy <= raio * raio;
    }
}
