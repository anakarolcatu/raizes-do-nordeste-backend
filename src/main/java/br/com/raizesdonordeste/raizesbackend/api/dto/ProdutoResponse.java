package br.com.raizesdonordeste.raizesbackend.api.dto;

import java.math.BigDecimal;

public record ProdutoResponse(
        Long id,
        String sku,
        String nome,
        String descricao,
        BigDecimal precoUnitario,
        Boolean ativo
) {
}
