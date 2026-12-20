package com.sangvie.demande.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Côté producteur : exchange et format des messages. */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "sangvie.exchange";
    public static final String ROUTING_KEY_ALERTE = "alerte.stock";

    /** Exchange qui route les alertes selon la clé. */
    @Bean
    TopicExchange sangvieExchange() {
        return new TopicExchange(EXCHANGE);
    }

    /** Les messages voyagent au format JSON. */
    @Bean
    MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
