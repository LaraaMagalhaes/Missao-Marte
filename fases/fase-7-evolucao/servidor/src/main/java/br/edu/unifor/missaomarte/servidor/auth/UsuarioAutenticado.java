package br.edu.unifor.missaomarte.servidor.auth;

/**
 * Quem fez a requisição, descoberto pelo token. Os controllers recebem este valor do
 * interceptor; o dono de uma partida nunca vem do corpo da requisição.
 */
public record UsuarioAutenticado(Long id, String nome) {
}
