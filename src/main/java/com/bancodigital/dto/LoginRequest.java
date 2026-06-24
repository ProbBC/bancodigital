package com.bancodigital.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciais para autenticação")
public record LoginRequest(

        @Schema(description = "E-mail do usuário", example = "maria@email.com")
        @NotBlank(message = "O e-mail é obrigatório")
        String email,

        @Schema(description = "Senha do usuário", example = "senhaSegura123")
        @NotBlank(message = "A senha é obrigatória")
        String senha
) {
}
