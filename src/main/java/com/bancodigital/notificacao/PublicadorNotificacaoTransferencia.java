package com.bancodigital.notificacao;

import com.bancodigital.config.RabbitMqConfig;
import com.bancodigital.event.TransferenciaConcluida;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@Profile("!test")
public class PublicadorNotificacaoTransferencia {

    private static final Logger log = LoggerFactory.getLogger(PublicadorNotificacaoTransferencia.class);

    private final RabbitTemplate rabbitTemplate;

    public PublicadorNotificacaoTransferencia(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void aoConcluirTransferencia(TransferenciaConcluida evento) {
        NotificacaoTransferencia mensagem = new NotificacaoTransferencia(
                evento.transferenciaId(),
                evento.contaOrigemId(),
                evento.contaDestinoId(),
                evento.valor(),
                evento.dataHora());
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMqConfig.EXCHANGE,
                    RabbitMqConfig.ROUTING_KEY_TRANSFERENCIA_CONCLUIDA,
                    mensagem);
            log.info("Notificacao publicada para a transferencia {}", evento.transferenciaId());
        } catch (RuntimeException ex) {
            log.warn("Falha ao publicar notificação da transferencia {}: {}",
                    evento.transferenciaId(), ex.getMessage());
        }
    }
}
