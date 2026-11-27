package br.edu.unifor.missaomarte.domain;

/**
 * Identifica o que ocupa uma célula. O domínio informa o tipo; cada interface
 * (console, libGDX, Android) decide como desenhá-lo.
 */
public enum TipoElemento {
    NAVE("Nave"),
    PROFESSOR("Professor"),
    ENGENHEIRO("Engenheiro"),
    ASTRONAUTA("Astronauta"),
    ASTEROIDE("Asteroide"),
    INIMIGO("Inimigo"),
    PLATAFORMA("Plataforma de Pouso");

    private final String rotulo;

    TipoElemento(String rotulo) {
        this.rotulo = rotulo;
    }

    public String rotulo() {
        return rotulo;
    }
}
