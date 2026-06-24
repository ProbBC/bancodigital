package com.bancodigital.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferenciaConcluida(
        Long transferenciaId,
        Long contaOrigemId,
        Long contaDestinoId,
        BigDecimal valor,
        LocalDateTime dataHora) {
}
