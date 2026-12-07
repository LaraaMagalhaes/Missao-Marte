package br.edu.unifor.missaomarte.servidor.partida;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Corpo de POST /api/partidas. Não tem campo de usuário: o dono vem do token (um campo
 * "usuario" no JSON é simplesmente ignorado).
 *
 * <p>Os números são {@code Integer}/{@code Long}, e não {@code int}: com tipo primitivo, um campo
 * ausente viraria 0 sem erro. Os limites só barram valores absurdos; não provam que a partida
 * aconteceu.
 */
public record PartidaRequisicao(
        @NotNull(message = "é obrigatória") Dificuldade dificuldade,
        @NotNull(message = "é obrigatório") Resultado resultado,
        @NotNull(message = "é obrigatória") @Min(-100_000) @Max(100_000) Integer pontuacao,
        @NotNull(message = "é obrigatório") @Min(0) @Max(100_000) Integer movimentos,
        @NotNull(message = "é obrigatório") @Min(0) @Max(100) Integer passageirosEntregues,
        @NotNull(message = "é obrigatória") @Min(0) @Max(86_400) Long duracaoSegundos) {
}
