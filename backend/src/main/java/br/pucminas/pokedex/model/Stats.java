package br.pucminas.pokedex.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// Atributos do Pokémon, guardados dentro do próprio documento
public record Stats(
        @NotNull(message = "Informe o HP") @Min(1) @Max(255) Integer hp,
        @NotNull(message = "Informe o ataque") @Min(1) @Max(255) Integer attack,
        @NotNull(message = "Informe a defesa") @Min(1) @Max(255) Integer defense,
        @NotNull(message = "Informe o ataque especial") @Min(1) @Max(255) Integer specialAttack,
        @NotNull(message = "Informe a defesa especial") @Min(1) @Max(255) Integer specialDefense,
        @NotNull(message = "Informe a velocidade") @Min(1) @Max(255) Integer speed
) {
}
