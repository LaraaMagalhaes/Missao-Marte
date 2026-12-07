package br.edu.unifor.missaomarte.gdx.toque;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repetição das setas enquanto o dedo fica apoiado, como uma tecla segurada. Cada dedo é um
 * ponteiro (o libGDX numera os dedos), então dois dedos em setas diferentes repetem cada um a
 * sua, e soltar um não para o outro.
 *
 * <p>O primeiro passo acontece no toque, fora desta classe. Depois, um passo a cada
 * {@link #INTERVALO} segundos, a partir de {@link #ATRASO}. Cada passo é um turno e gasta 1
 * ponto, como uma tecla; no máximo um passo por quadro, para um quadro lento não disparar vários.
 */
public final class RepeticaoDeToque {

    /** Tempo apoiado antes de começar a repetir: um toque rápido dá um passo só. */
    public static final float ATRASO = 0.35f;
    /** Tempo entre um passo e outro durante a repetição (perto da animação da nave, 0,16 s). */
    public static final float INTERVALO = 0.20f;

    private static final class Dedo {
        final ControleDeToque controle;
        float faltando;

        Dedo(ControleDeToque controle) {
            this.controle = controle;
            this.faltando = ATRASO;
        }
    }

    private final Map<Integer, Dedo> dedos = new HashMap<>();

    /** Dedo apoiado num controle. Só as setas entram na repetição. */
    public void pressionar(int ponteiro, ControleDeToque controle) {
        if (controle.repete()) {
            dedos.put(ponteiro, new Dedo(controle));
        } else {
            dedos.remove(ponteiro);
        }
    }

    /**
     * O mesmo dedo continua apoiado na seta, mas a entrada chegou como um novo apertar, sem passo
     * imediato nem o atraso inicial: a repetição segue no ritmo de quem já estava segurando.
     *
     * <p>Caso real: no Moonlight (streaming para iPad), o modo Touchscreen solta o botão esquerdo e
     * aperta o direito quando o dedo fica parado por 0,65 s (o "clique direito" do toque longo).
     * Para o jogo, isso é o mesmo dedo segurando a seta.
     */
    public void continuar(int ponteiro, ControleDeToque controle) {
        if (controle.repete()) {
            Dedo dedo = new Dedo(controle);
            dedo.faltando = INTERVALO;
            dedos.put(ponteiro, dedo);
        }
    }

    /** Dedo levantado (ou arrastado para fora do botão). */
    public void soltar(int ponteiro) {
        dedos.remove(ponteiro);
    }

    /** Pausa, fim da partida ou troca de tela: ninguém continua repetindo. */
    public void soltarTodos() {
        dedos.clear();
    }

    public boolean pressionado(ControleDeToque controle) {
        return dedos.values().stream().anyMatch(dedo -> dedo.controle == controle);
    }

    /** Este dedo está repetindo este controle? (Para saber se ele escorregou para fora.) */
    public boolean pressionadoPor(int ponteiro, ControleDeToque controle) {
        Dedo dedo = dedos.get(ponteiro);
        return dedo != null && dedo.controle == controle;
    }

    /** Passa o tempo de um quadro e devolve os controles que devem dar um passo agora. */
    public List<ControleDeToque> avancar(float delta) {
        List<ControleDeToque> passos = new ArrayList<>();
        for (Dedo dedo : dedos.values()) {
            dedo.faltando -= delta;
            if (dedo.faltando <= 0f) {
                passos.add(dedo.controle);
                dedo.faltando = Math.max(dedo.faltando + INTERVALO, INTERVALO / 2f);
            }
        }
        return passos;
    }
}
