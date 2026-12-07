package br.edu.unifor.missaomarte.application.servidor;

/**
 * Callback de uma chamada ao servidor: exatamente um dos dois métodos é chamado, uma vez.
 *
 * <p>A chamada não bloqueia: o método da porta retorna antes da resposta chegar. O adaptador do
 * libGDX garante que o callback roda na thread de desenho, então quem recebe pode mexer na tela.
 */
public interface RespostaServidor<T> {

    void sucesso(T valor);

    void falha(FalhaServidor falha);
}
