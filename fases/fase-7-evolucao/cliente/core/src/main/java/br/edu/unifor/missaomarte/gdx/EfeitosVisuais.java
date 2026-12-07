package br.edu.unifor.missaomarte.gdx;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Efeitos passageiros da tela da partida: textos que sobem e somem ("+10", "-5"), ondas,
 * faíscas, o tremor da tela e a nave piscando depois de uma colisão.
 *
 * <p>Guarda só o tempo de vida de cada efeito; quem desenha é a tela. Assim o "quanto falta"
 * de cada animação é Java puro e testado, e a pausa congela tudo simplesmente deixando de
 * chamar {@link #atualizar(float)}. Nada aqui influencia a regra do jogo.
 */
public final class EfeitosVisuais {

    public enum Tipo {
        /** Texto que sobe e desaparece. */
        TEXTO_SUBINDO,
        /** Anel que cresce e desaparece. */
        ONDA,
        /** Pontos que se espalham a partir do centro. */
        FAISCAS
    }

    /** Sentido do efeito, que a tela traduz em cor. */
    public enum Tom {
        POSITIVO, NEGATIVO, NEUTRO
    }

    public static final float DURACAO_TEXTO = 1.1f;
    public static final float DURACAO_ONDA = 0.7f;
    public static final float DURACAO_FAISCAS = 0.55f;
    public static final float DURACAO_TREMOR = 0.35f;
    public static final float DURACAO_PISCAR = 0.9f;

    /** Um efeito em andamento, numa posição da tela. */
    public record Efeito(Tipo tipo, float x, float y, String texto, Tom tom, float duracao, float idade) {

        public Efeito {
            Objects.requireNonNull(tipo, "tipo");
            Objects.requireNonNull(tom, "tom");
            texto = texto == null ? "" : texto;
        }

        /** De 0 (acabou de surgir) a 1 (vai sumir). */
        public float progresso() {
            return Math.min(1f, idade / duracao);
        }

        /** Some aos poucos: 1 no começo, 0 no fim. */
        public float opacidade() {
            return 1f - progresso();
        }

        Efeito envelhecer(float delta) {
            return new Efeito(tipo, x, y, texto, tom, duracao, idade + delta);
        }
    }

    private final List<Efeito> ativos = new ArrayList<>();
    private float tremorRestante;
    private float piscarRestante;

    public void texto(float x, float y, String texto, Tom tom) {
        ativos.add(new Efeito(Tipo.TEXTO_SUBINDO, x, y, texto, tom, DURACAO_TEXTO, 0f));
    }

    public void onda(float x, float y, Tom tom) {
        ativos.add(new Efeito(Tipo.ONDA, x, y, "", tom, DURACAO_ONDA, 0f));
    }

    public void faiscas(float x, float y, Tom tom) {
        ativos.add(new Efeito(Tipo.FAISCAS, x, y, "", tom, DURACAO_FAISCAS, 0f));
    }

    /** Impacto: a tela treme e a nave pisca. */
    public void impacto() {
        tremorRestante = DURACAO_TREMOR;
        piscarRestante = DURACAO_PISCAR;
    }

    /** Avança o relógio de todos os efeitos e descarta os que terminaram. */
    public void atualizar(float delta) {
        float passo = Math.max(0f, delta);
        for (int i = ativos.size() - 1; i >= 0; i--) {
            Efeito envelhecido = ativos.get(i).envelhecer(passo);
            if (envelhecido.idade() >= envelhecido.duracao()) {
                ativos.remove(i);
            } else {
                ativos.set(i, envelhecido);
            }
        }
        tremorRestante = Math.max(0f, tremorRestante - passo);
        piscarRestante = Math.max(0f, piscarRestante - passo);
    }

    public List<Efeito> ativos() {
        return Collections.unmodifiableList(ativos);
    }

    /** De 1 (logo após o impacto) a 0 (parado). A tela multiplica pelo deslocamento máximo. */
    public float intensidadeTremor() {
        return tremorRestante / DURACAO_TREMOR;
    }

    /** A nave alterna entre visível e invisível cerca de 12 vezes por segundo enquanto pisca. */
    public boolean naveVisivel() {
        return piscarRestante <= 0f || ((int) (piscarRestante * 12f)) % 2 == 0;
    }

    public void limpar() {
        ativos.clear();
        tremorRestante = 0f;
        piscarRestante = 0f;
    }
}
