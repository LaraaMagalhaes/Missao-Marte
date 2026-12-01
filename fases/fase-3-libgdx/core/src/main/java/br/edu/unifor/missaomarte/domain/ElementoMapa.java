package br.edu.unifor.missaomarte.domain;

/** Qualquer coisa que ocupa uma célula do mapa. */
public interface ElementoMapa {

    Posicao posicao();

    TipoElemento tipo();
}
