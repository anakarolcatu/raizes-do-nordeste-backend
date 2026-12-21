package br.com.raizesdonordeste.raizesbackend.api.dto;

import br.com.raizesdonordeste.raizesbackend.domain.StatusPedido;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusPedidoRequest(
        @NotNull(message = "Novo status é obrigatório")
        StatusPedido status
) {
}
