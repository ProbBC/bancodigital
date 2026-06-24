package com.bancodigital.dto;

import com.bancodigital.model.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Representação de um usuário")
public record UsuarioResponse(

        @Schema(description = "Identificador do usuário", example = "1")
        Long id,

        @Schema(description = "Nome do usuário", example = "Maria Silva")
        String nome,

        @Schema(description = "E-mail do usuário", example = "maria@email.com")
        String email,

        @Schema(description = "Data de criação do usuário")
        LocalDateTime dataCriacao
) {

    public static UsuarioResponse de(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getDataCriacao());
    }
}
