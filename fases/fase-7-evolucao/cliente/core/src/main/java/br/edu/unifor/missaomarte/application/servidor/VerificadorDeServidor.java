package br.edu.unifor.missaomarte.application.servidor;

/**
 * Porta do "Testar conexão": pergunta a um endereço, ainda não salvo, se há um servidor do
 * Missão Marte no ar ({@code GET /api/saude}). Assíncrona, como as demais chamadas.
 */
public interface VerificadorDeServidor {

    void verificar(EnderecoServidor endereco, RespostaServidor<Void> resposta);
}
