package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.domain.TipoElemento;
import com.badlogic.gdx.graphics.Color;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Como cada tipo de elemento aparece na janela: a letra (a mesma do console) e a cor do quadrado.
 *
 * <p>Segue o ADR-003: o domínio informa só o {@link TipoElemento}; a aparência é decisão
 * de cada interface. Na Fase 4 a cor dá lugar a um sprite, e só esta classe muda.
 *
 * <p>{@link Color} é um objeto simples (quatro floats), sem OpenGL; por isso esta classe
 * também é testada sem janela. Os switches não têm default: tipo novo exige aparência nova.
 */
public final class AparenciaElemento {

    private static final Color NAVE = new Color(0.30f, 0.85f, 0.95f, 1f);
    private static final Color PROFESSOR = new Color(0.98f, 0.82f, 0.25f, 1f);
    private static final Color ENGENHEIRO = new Color(0.98f, 0.60f, 0.20f, 1f);
    private static final Color ASTRONAUTA = new Color(0.80f, 0.55f, 0.95f, 1f);
    private static final Color ASTEROIDE = new Color(0.60f, 0.58f, 0.55f, 1f);
    private static final Color INIMIGO = new Color(0.92f, 0.25f, 0.25f, 1f);
    private static final Color PLATAFORMA = new Color(0.25f, 0.75f, 0.45f, 1f);

    private AparenciaElemento() {
    }

    public static char simbolo(TipoElemento tipo) {
        return switch (tipo) {
            case NAVE -> '@';
            case PROFESSOR -> 'P';
            case ENGENHEIRO -> 'E';
            case ASTRONAUTA -> 'T';
            case ASTEROIDE -> '#';
            case INIMIGO -> 'X';
            case PLATAFORMA -> 'L';
        };
    }

    /** Devolve uma cópia: quem desenha pode alterar a cor (transparência, por exemplo) sem afetar as outras telas. */
    public static Color cor(TipoElemento tipo) {
        Color cor = switch (tipo) {
            case NAVE -> NAVE;
            case PROFESSOR -> PROFESSOR;
            case ENGENHEIRO -> ENGENHEIRO;
            case ASTRONAUTA -> ASTRONAUTA;
            case ASTEROIDE -> ASTEROIDE;
            case INIMIGO -> INIMIGO;
            case PLATAFORMA -> PLATAFORMA;
        };
        return new Color(cor);
    }

    /** Uma linha por tipo, por exemplo "@ = Nave", montada a partir dos próprios tipos do domínio. */
    public static String legenda() {
        return Arrays.stream(TipoElemento.values())
                .map(tipo -> simbolo(tipo) + " = " + tipo.rotulo())
                .collect(Collectors.joining("\n"));
    }
}
