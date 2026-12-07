package br.edu.unifor.missaomarte.gdx;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tamanho inicial da janela do desktop, em pixels. Vem de {@code -Dmissaomarte.janela=LxA}, útil
 * para transmitir o jogo (Sunshine + Moonlight) com uma janela maior, na proporção do aparelho.
 *
 * @param largura de {@link #MINIMO_LARGURA} a {@link #MAXIMO}
 * @param altura de {@link #MINIMO_ALTURA} a {@link #MAXIMO}
 */
public record TamanhoDaJanela(int largura, int altura) {

    /** Mesmo limite que o lançador impõe ao redimensionar: abaixo disso o painel fica ilegível. */
    public static final int MINIMO_LARGURA = 400;
    public static final int MINIMO_ALTURA = 300;
    /** Acima de um monitor 8K, o valor é engano de digitação. */
    public static final int MAXIMO = 7680;

    private static final Pattern FORMATO = Pattern.compile("(\\d{3,4})[xX](\\d{3,4})");

    public TamanhoDaJanela {
        if (largura < MINIMO_LARGURA || altura < MINIMO_ALTURA || largura > MAXIMO || altura > MAXIMO) {
            throw new IllegalArgumentException("tamanho fora de " + MINIMO_LARGURA + "x" + MINIMO_ALTURA
                    + " a " + MAXIMO + "x" + MAXIMO);
        }
    }

    /** Desktop comum, como na Fase 5. */
    public static TamanhoDaJanela desktop() {
        return new TamanhoDaJanela(800, 600);
    }

    /** Modo toque: 20:9, a proporção de um celular deitado. */
    public static TamanhoDaJanela toque() {
        return new TamanhoDaJanela(1200, 540);
    }

    /**
     * Este tamanho, encolhido na mesma proporção se não couber na área livre do monitor. Uma
     * janela maior que a tela é cortada pelo sistema: o conteúdo centralizado sai do lugar e os
     * controles de um dos lados somem. Nunca fica abaixo do mínimo.
     */
    public TamanhoDaJanela cabendoEm(int larguraLivre, int alturaLivre) {
        if (largura <= larguraLivre && altura <= alturaLivre) {
            return this;
        }
        return maiorEm(larguraLivre, alturaLivre);
    }

    /** O maior tamanho com esta proporção que cabe na área livre (amplia ou encolhe). */
    public TamanhoDaJanela maiorEm(int larguraLivre, int alturaLivre) {
        // Conta inteira (sem ponto flutuante): o lado que limita fica exato, o outro arredonda para baixo.
        boolean limitadaPelaLargura = (long) larguraLivre * altura <= (long) alturaLivre * largura;
        long novaLargura = limitadaPelaLargura ? larguraLivre : (long) largura * alturaLivre / altura;
        long novaAltura = limitadaPelaLargura ? (long) altura * larguraLivre / largura : alturaLivre;
        return new TamanhoDaJanela((int) Math.min(MAXIMO, Math.max(MINIMO_LARGURA, novaLargura)),
                (int) Math.min(MAXIMO, Math.max(MINIMO_ALTURA, novaAltura)));
    }

    /** Lê "1800x810". Vazio se o texto não estiver nesse formato ou fora dos limites. */
    public static Optional<TamanhoDaJanela> deTexto(String texto) {
        if (texto == null) {
            return Optional.empty();
        }
        Matcher partes = FORMATO.matcher(texto.strip());
        if (!partes.matches()) {
            return Optional.empty();
        }
        try {
            return Optional.of(new TamanhoDaJanela(Integer.parseInt(partes.group(1)), Integer.parseInt(partes.group(2))));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
