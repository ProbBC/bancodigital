package com.bancodigital.notificacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record NotificacaoTransferencia(
        Long transferenciaId,
        Long contaOrigemId,
        Long contaDestinoId,
        BigDecimal valor,
        LocalDateTime dataHora) {
}
