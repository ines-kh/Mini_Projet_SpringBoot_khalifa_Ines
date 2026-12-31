package com.sangvie.notification.listener;

import com.sangvie.notification.config.RabbitConfig;
import com.sangvie.notification.event.AlerteStockEvent;
import com.sangvie.notification.services.IServiceNotification;
import lombok.AllArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Consommateur RabbitMQ. */
@Component
@AllArgsConstructor
public class AlerteStockListener {

    private final IServiceNotification service;

    /** Appelé automatiquement à chaque message arrivé dans la file. */
    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void recevoir(AlerteStockEvent alerte) {
        // Affichage dans la console, pour suivre le message reçu
        System.out.println("Nouvelle alerte de sang reçue !");
        System.out.println("Demande : " + alerte.getDemandeId());
        System.out.println("Hôpital : " + alerte.getHopital() + " (" + alerte.getVille() + ")");
        System.out.println("Groupe : " + alerte.getGroupe());
        System.out.println("Quantité : " + alerte.getQuantite());
        System.out.println("Urgente : " + (alerte.isUrgente() ? "oui" : "non"));
        service.alerter(alerte);
    }
}
