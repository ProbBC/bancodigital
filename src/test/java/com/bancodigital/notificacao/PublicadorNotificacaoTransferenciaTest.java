package com.bancodigital.notificacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import com.bancodigital.config.RabbitMqConfig;
import com.bancodigital.event.TransferenciaConcluida;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

@ExtendWith(MockitoExtension.class)
class PublicadorNotificacaoTransferenciaTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private PublicadorNotificacaoTransferencia publicador;

    private TransferenciaConcluida evento() {
        return new TransferenciaConcluida(1L, 10L, 20L,
                new BigDecimal("150.00"), LocalDateTime.now());
    }

    @Test
    void devePublicarNotificacaoNoExchangeComRoutingKeyCorretos() {
        publicador.aoConcluirTransferencia(evento());

        ArgumentCaptor<NotificacaoTransferencia> captor =
                ArgumentCaptor.forClass(NotificacaoTransferencia.class);
        verify(rabbitTemplate).convertAndSend(
                eq(RabbitMqConfig.EXCHANGE),
                eq(RabbitMqConfig.ROUTING_KEY_TRANSFERENCIA_CONCLUIDA),
                captor.capture());

        NotificacaoTransferencia msg = captor.getValue();
        assertThat(msg.transferenciaId()).isEqualTo(1L);
        assertThat(msg.contaOrigemId()).isEqualTo(10L);
        assertThat(msg.contaDestinoId()).isEqualTo(20L);
        assertThat(msg.valor()).isEqualByComparingTo("150.00");
    }

    @Test
    void naoDevePropagarFalhaDoBroker() {
        doThrow(new AmqpException("broker indisponível"))
                .when(rabbitTemplate).convertAndSend(
                        eq(RabbitMqConfig.EXCHANGE),
                        eq(RabbitMqConfig.ROUTING_KEY_TRANSFERENCIA_CONCLUIDA),
                        org.mockito.ArgumentMatchers.any(NotificacaoTransferencia.class));

        publicador.aoConcluirTransferencia(evento());
    }
}
