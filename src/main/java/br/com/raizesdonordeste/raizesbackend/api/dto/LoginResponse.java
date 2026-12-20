package br.com.raizesdonordeste.raizesbackend.api.dto;

public record LoginResponse(
        String token,
        String tipo,
        String nome,
        String email,
        String perfil
) {
}
