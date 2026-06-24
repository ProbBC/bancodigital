package com.bancodigital.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!test")
public class RabbitMqConfig {

    public static final String EXCHANGE = "banco.eventos";
    public static final String FILA_NOTIFICACAO_TRANSFERENCIA = "notificacoes.transferencia";
    public static final String ROUTING_KEY_TRANSFERENCIA_CONCLUIDA = "transferencia.concluida";

    @Bean
    public TopicExchange bancoEventosExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue filaNotificacaoTransferencia() {
        return QueueBuilder.durable(FILA_NOTIFICACAO_TRANSFERENCIA).build();
    }

    @Bean
    public Binding bindingNotificacaoTransferencia(Queue filaNotificacaoTransferencia,
                                                   TopicExchange bancoEventosExchange) {
        return BindingBuilder.bind(filaNotificacaoTransferencia)
                .to(bancoEventosExchange)
                .with(ROUTING_KEY_TRANSFERENCIA_CONCLUIDA);
    }

    @Bean
    public MessageConverter jacksonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
