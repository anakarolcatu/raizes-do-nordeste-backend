package br.com.raizesdonordeste.raizesbackend.api.dto;

import java.time.LocalDateTime;

public record EstoqueResponse(
        Long id,
        Long unidadeId,
        String unidadeNome,
        Long produtoId,
        String produtoSku,
        String produtoNome,
        Integer quantidadeDisponivel,
        LocalDateTime atualizadoEm
) {
}
