package br.edu.unifor.missaomarte.gdx;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

/**
 * Formas que o {@link ShapeRenderer} não tem prontas: retângulo de cantos arredondados (cheio e
 * contorno), setas e pequenos ícones. Usado por todas as telas para painéis e botões.
 *
 * <p>O retângulo arredondado cheio é montado com três retângulos e quatro quartos de círculo que
 * não se sobrepõem: com cor translúcida, nenhuma parte fica mais escura que as outras.
 * Os métodos supõem o {@code ShapeRenderer} já aberto no modo certo (cheio ou linha).
 */
final class Pincel {

    private static final int SEGMENTOS_DO_CANTO = 8;

    private Pincel() {
    }

    /** Retângulo cheio de cantos arredondados. Modo {@code Filled}. */
    static void arredondado(ShapeRenderer formas, float x, float y, float largura, float altura, float raio) {
        float r = Math.min(raio, Math.min(largura, altura) / 2f);
        formas.rect(x + r, y, largura - 2 * r, altura);
        formas.rect(x, y + r, r, altura - 2 * r);
        formas.rect(x + largura - r, y + r, r, altura - 2 * r);
        formas.arc(x + r, y + r, r, 180f, 90f, SEGMENTOS_DO_CANTO);
        formas.arc(x + largura - r, y + r, r, 270f, 90f, SEGMENTOS_DO_CANTO);
        formas.arc(x + largura - r, y + altura - r, r, 0f, 90f, SEGMENTOS_DO_CANTO);
        formas.arc(x + r, y + altura - r, r, 90f, 90f, SEGMENTOS_DO_CANTO);
    }

    /** Contorno de cantos arredondados. Modo {@code Line}. */
    static void contornoArredondado(ShapeRenderer formas, float x, float y, float largura, float altura, float raio) {
        float r = Math.min(raio, Math.min(largura, altura) / 2f);
        formas.line(x + r, y, x + largura - r, y);
        formas.line(x + r, y + altura, x + largura - r, y + altura);
        formas.line(x, y + r, x, y + altura - r);
        formas.line(x + largura, y + r, x + largura, y + altura - r);
        arcoDeLinha(formas, x + r, y + r, r, 180f);
        arcoDeLinha(formas, x + largura - r, y + r, r, 270f);
        arcoDeLinha(formas, x + largura - r, y + altura - r, r, 0f);
        arcoDeLinha(formas, x + r, y + altura - r, r, 90f);
    }

    // O arc() do ShapeRenderer em modo linha desenha também os dois raios; aqui só a curva.
    private static void arcoDeLinha(ShapeRenderer formas, float cx, float cy, float r, float inicio) {
        float passo = 90f / SEGMENTOS_DO_CANTO;
        for (int i = 0; i < SEGMENTOS_DO_CANTO; i++) {
            float a1 = (inicio + i * passo) * MathUtils.degreesToRadians;
            float a2 = (inicio + (i + 1) * passo) * MathUtils.degreesToRadians;
            formas.line(cx + r * MathUtils.cos(a1), cy + r * MathUtils.sin(a1),
                    cx + r * MathUtils.cos(a2), cy + r * MathUtils.sin(a2));
        }
    }

    /**
     * Seta triangular centrada em (cx, cy), apontando no ângulo pedido (0 = direita, 90 = cima,
     * 180 = esquerda, 270 = baixo). Modo {@code Filled}.
     */
    static void seta(ShapeRenderer formas, float cx, float cy, float tamanho, float angulo) {
        float a = angulo * MathUtils.degreesToRadians;
        float ponta = tamanho * 0.55f;
        float base = tamanho * 0.45f;
        float px = cx + MathUtils.cos(a) * ponta;
        float py = cy + MathUtils.sin(a) * ponta;
        float bx = cx - MathUtils.cos(a) * base * 0.6f;
        float by = cy - MathUtils.sin(a) * base * 0.6f;
        float nx = -MathUtils.sin(a) * base;
        float ny = MathUtils.cos(a) * base;
        formas.triangle(px, py, bx + nx, by + ny, bx - nx, by - ny);
    }

    /** Alto-falante; com {@code mudo}, um X ao lado no lugar das ondas. Modo {@code Filled}. */
    static void altoFalante(ShapeRenderer formas, float cx, float cy, float tamanho, boolean mudo) {
        float s = tamanho / 2f;
        formas.rect(cx - s, cy - s * 0.35f, s * 0.5f, s * 0.7f);
        formas.triangle(cx - s * 0.5f, cy - s * 0.35f, cx - s * 0.5f, cy + s * 0.35f, cx + s * 0.1f, cy + s * 0.8f);
        formas.triangle(cx - s * 0.5f, cy - s * 0.35f, cx + s * 0.1f, cy + s * 0.8f, cx + s * 0.1f, cy - s * 0.8f);
        if (mudo) {
            formas.rectLine(cx + s * 0.35f, cy - s * 0.4f, cx + s * 0.95f, cy + s * 0.4f, s * 0.18f);
            formas.rectLine(cx + s * 0.35f, cy + s * 0.4f, cx + s * 0.95f, cy - s * 0.4f, s * 0.18f);
        } else {
            formas.rectLine(cx + s * 0.35f, cy - s * 0.3f, cx + s * 0.35f, cy + s * 0.3f, s * 0.14f);
            formas.rectLine(cx + s * 0.65f, cy - s * 0.55f, cx + s * 0.65f, cy + s * 0.55f, s * 0.14f);
        }
    }

    /** Duas barras verticais (pausa). Modo {@code Filled}. */
    static void pausa(ShapeRenderer formas, float cx, float cy, float tamanho) {
        float h = tamanho * 0.7f;
        float w = tamanho * 0.22f;
        formas.rect(cx - w * 1.4f, cy - h / 2f, w, h);
        formas.rect(cx + w * 0.4f, cy - h / 2f, w, h);
    }
}
