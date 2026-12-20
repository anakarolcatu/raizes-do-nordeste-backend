package br.com.raizesdonordeste.raizesbackend.api.dto;

public record UnidadeResponse(
        Long id,
        String nome,
        String cidade,
        String estado,
        Boolean ativo
) {
}
