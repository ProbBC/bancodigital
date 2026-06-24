package com.bancodigital.dto;

import com.bancodigital.model.Transferencia;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Representação de uma transferência concluída")
public record TransferenciaResponse(

        @Schema(description = "Identificador da transferência", example = "1")
        Long id,

        @Schema(description = "Id da conta de origem", example = "1")
        Long contaOrigemId,

        @Schema(description = "Id da conta de destino", example = "2")
        Long contaDestinoId,

        @Schema(description = "Valor transferido", example = "100.00")
        BigDecimal valor,

        @Schema(description = "Data e hora da transferência")
        LocalDateTime dataHora,

        @Schema(description = "Chave de idempotência da operação")
        String chaveIdempotencia
) {

    public static TransferenciaResponse de(Transferencia transferencia) {
        return new TransferenciaResponse(
                transferencia.getId(),
                transferencia.getContaOrigemId(),
                transferencia.getContaDestinoId(),
                transferencia.getValor(),
                transferencia.getDataHora(),
                transferencia.getChaveIdempotencia());
    }
}
