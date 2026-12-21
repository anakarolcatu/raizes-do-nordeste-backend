package br.com.raizesdonordeste.raizesbackend.api.dto;

import br.com.raizesdonordeste.raizesbackend.domain.CanalPedido;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CriarPedidoRequest(
        @NotNull(message = "ID da unidade é obrigatório")
        Long unidadeId,

        @NotNull(message = "Canal do pedido é obrigatório")
        CanalPedido canalPedido,

        @NotBlank(message = "Forma de pagamento é obrigatória")
        String formaPagamento,

        @NotEmpty(message = "O pedido deve conter pelo menos um item")
        @Valid
        List<ItemPedidoRequest> itens
) {
}
