package br.edu.unifor.missaomarte.servidor.usuario;

/** O que a API mostra de uma conta: sem senha e sem hash. */
public record UsuarioResposta(Long id, String nome) {

    static UsuarioResposta de(Usuario usuario) {
        return new UsuarioResposta(usuario.getId(), usuario.getNome());
    }
}
