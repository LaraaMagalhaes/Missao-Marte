package br.edu.unifor.missaomarte.servidor.partida;

/**
 * Cópia própria dos nomes das dificuldades do jogo. O servidor não depende do código do cliente:
 * só precisa aceitar os mesmos nomes no JSON. Pontuação, capacidade e demais regras ficam no jogo.
 */
public enum Dificuldade {
    FACIL,
    MEDIO,
    DIFICIL
}
