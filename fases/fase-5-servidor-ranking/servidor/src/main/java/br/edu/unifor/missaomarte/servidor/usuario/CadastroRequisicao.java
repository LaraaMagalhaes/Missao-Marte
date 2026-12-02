package br.edu.unifor.missaomarte.servidor.usuario;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Corpo de POST /api/usuarios. */
public record CadastroRequisicao(
        @NotNull(message = "é obrigatório")
        @Pattern(regexp = NomesDeUsuario.PADRAO,
                message = "deve ter de 3 a 16 caracteres: letras, números, _ ou -")
        String nome,

        @NotNull(message = "é obrigatória")
        @Size(min = 8, message = "deve ter pelo menos 8 caracteres")
        @LimiteBcrypt
        String senha) {

    /** Nunca imprime a senha, nem por engano num log. */
    @Override
    public String toString() {
        return "CadastroRequisicao[nome=" + nome + ", senha=***]";
    }
}
