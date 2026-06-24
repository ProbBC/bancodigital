package com.bancodigital.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Schema(description = "Dados para realizar uma transferência entre contas")
public record TransferenciaRequest(

        @Schema(description = "Id da conta de origem (debitada)", example = "1")
        @NotNull(message = "A conta de origem é obrigatória")
        Long contaOrigemId,

        @Schema(description = "Id da conta de destino (creditada)", example = "2")
        @NotNull(message = "A conta de destino é obrigatória")
        Long contaDestinoId,

        @Schema(description = "Valor a transferir", example = "100.00")
        @NotNull(message = "O valor é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
        BigDecimal valor
) {
}
