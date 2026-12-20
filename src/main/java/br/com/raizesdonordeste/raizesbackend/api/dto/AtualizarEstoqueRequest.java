package br.com.raizesdonordeste.raizesbackend.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AtualizarEstoqueRequest(
        @NotNull(message = "Quantidade disponível é obrigatória")
        @Min(value = 0, message = "Quantidade disponível não pode ser negativa")
        Integer quantidadeDisponivel
) {
}
