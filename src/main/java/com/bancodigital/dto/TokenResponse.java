package com.bancodigital.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token JWT emitido no login")
public record TokenResponse(

        @Schema(description = "Token JWT de acesso")
        String token,

        @Schema(description = "Tipo do token", example = "Bearer")
        String tipo,

        @Schema(description = "Tempo de expiração em segundos", example = "3600")
        long expiraEmSegundos
) {

    public static TokenResponse bearer(String token, long expiraEmSegundos) {
        return new TokenResponse(token, "Bearer", expiraEmSegundos);
    }
}
