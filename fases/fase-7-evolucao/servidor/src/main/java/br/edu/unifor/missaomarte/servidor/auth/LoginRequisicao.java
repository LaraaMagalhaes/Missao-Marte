package br.edu.unifor.missaomarte.servidor.auth;

import jakarta.validation.constraints.NotBlank;

/**
 * Corpo de POST /api/auth/login. Não repete as regras do cadastro: qualquer nome ou senha que
 * não confira responde 401, sem dizer o motivo.
 */
public record LoginRequisicao(
        @NotBlank(message = "é obrigatório") String nome,
        @NotBlank(message = "é obrigatória") String senha) {

    @Override
    public String toString() {
        return "LoginRequisicao[nome=" + nome + ", senha=***]";
    }
}
