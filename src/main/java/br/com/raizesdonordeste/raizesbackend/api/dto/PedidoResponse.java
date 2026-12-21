package br.com.raizesdonordeste.raizesbackend.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        Long unidadeId,
        String unidadeNome,
        String clienteEmail,
        String canalPedido,
        String status,
        BigDecimal valorTotal,
        String statusPagamento,
        LocalDateTime criadoEm,
        List<ItemPedidoResponse> itens
) {
}
