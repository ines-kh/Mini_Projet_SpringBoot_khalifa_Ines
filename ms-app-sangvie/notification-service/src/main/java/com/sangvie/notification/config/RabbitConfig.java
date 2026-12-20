package com.sangvie.notification.config;

import com.sangvie.notification.event.AlerteStockEvent;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/** Côté consommateur : file, réessai et liaison avec l'exchange. */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "sangvie.exchange";
    public static final String QUEUE = "sangvie.alerte.notification.queue";
    /** File d'attente des messages à réessayer. */
    public static final String QUEUE_REESSAI = QUEUE + ".reessai";
    public static final String ROUTING_KEY_ALERTE = "alerte.stock";
    private static final int DELAI_REESSAI_MS = 30_000;

    @Bean
    TopicExchange sangvieExchange() {
        return new TopicExchange(EXCHANGE);
    }

    /**
     * File durable. Si le traitement échoue (ex. donneur-service arrêté), le message rejeté
     * n'est pas perdu : il passe dans la file de réessai.
     */
    @Bean
    Queue alerteQueue() {
        return QueueBuilder.durable(QUEUE)
                .deadLetterExchange("")
                .deadLetterRoutingKey(QUEUE_REESSAI)
                .build();
    }

    /** Le message attend 30 secondes puis revient dans la file principale. */
    @Bean
    Queue reessaiQueue() {
        return QueueBuilder.durable(QUEUE_REESSAI)
                .ttl(DELAI_REESSAI_MS)
                .deadLetterExchange("")
                .deadLetterRoutingKey(QUEUE)
                .build();
    }

    /** Relie la file à l'exchange avec la clé des alertes. */
    @Bean
    Binding alerteBinding(Queue alerteQueue, TopicExchange sangvieExchange) {
        return BindingBuilder.bind(alerteQueue).to(sangvieExchange).with(ROUTING_KEY_ALERTE);
    }

    /** Convertit le message JSON en objet Java. */
    @Bean
    MessageConverter jsonMessageConverter() {
        var converter = new JacksonJsonMessageConverter();
        var classMapper = new DefaultClassMapper();
        classMapper.setTrustedPackages("com.sangvie.demande.event");
        // Associe la classe du producteur à la classe locale
        classMapper.setIdClassMapping(Map.of("com.sangvie.demande.event.AlerteStockEvent", AlerteStockEvent.class));
        converter.setClassMapper(classMapper);
        return converter;
    }
}
