package com.bancodigital.dto;

import com.bancodigital.model.Conta;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Representação de uma conta")
public record ContaResponse(

        @Schema(description = "Identificador da conta", example = "1")
        Long id,

        @Schema(description = "Nome do titular", example = "Maria Silva")
        String nome,

        @Schema(description = "Saldo atual", example = "1000.00")
        BigDecimal saldo,

        @Schema(description = "Data de criação da conta")
        LocalDateTime dataCriacao
) {

    public static ContaResponse de(Conta conta) {
        return new ContaResponse(
                conta.getId(),
                conta.getNome(),
                conta.getSaldo(),
                conta.getDataCriacao());
    }
}
