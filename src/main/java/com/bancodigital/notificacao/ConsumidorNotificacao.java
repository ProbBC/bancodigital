package com.bancodigital.notificacao;

import com.bancodigital.config.RabbitMqConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Em um sistema real, aqui entraria o envio de e-mail, push, SMS, etc.
 */
@Component
@Profile("!test")
public class ConsumidorNotificacao {

    private static final Logger log = LoggerFactory.getLogger(ConsumidorNotificacao.class);

    @RabbitListener(queues = RabbitMqConfig.FILA_NOTIFICACAO_TRANSFERENCIA)
    public void receber(NotificacaoTransferencia notificacao) {
        log.info("[NOTIFICACAO] Transferencia {} concluida: R$ {} da conta {} para a conta {} em {}",
                notificacao.transferenciaId(),
                notificacao.valor(),
                notificacao.contaOrigemId(),
                notificacao.contaDestinoId(),
                notificacao.dataHora());
    }
}
