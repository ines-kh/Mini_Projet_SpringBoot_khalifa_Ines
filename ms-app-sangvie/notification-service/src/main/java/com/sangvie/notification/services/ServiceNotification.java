package com.sangvie.notification.services;

import com.sangvie.notification.clients.DonneurRestClient;
import com.sangvie.notification.entities.Notification;
import com.sangvie.notification.event.AlerteStockEvent;
import com.sangvie.notification.model.Contact;
import com.sangvie.notification.repository.NotificationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/** Crée les alertes et envoie les emails. */
@Slf4j
@Service
public class ServiceNotification implements IServiceNotification {

    private final NotificationRepository notifications;
    private final DonneurRestClient donneurs;
    private final JavaMailSender mail;
    private final String expediteur;

    public ServiceNotification(NotificationRepository notifications, DonneurRestClient donneurs,
                               JavaMailSender mail, @Value("${sangvie.mail.expediteur}") String expediteur) {
        this.notifications = notifications;
        this.donneurs = donneurs;
        this.mail = mail;
        this.expediteur = expediteur;
    }

    /** Envoie un email à chaque donneur compatible et éligible, et garde une trace. */
    public void alerter(AlerteStockEvent a) {
        String groupe = a.getGroupe().name().replace("_POS", "+").replace("_NEG", "-");
        String sujet = (a.isUrgente() ? "URGENT : " : "") + "Besoin de sang " + groupe;
        for (Contact c : donneurs.compatibles(a.getGroupe())) {
            String texte = "Bonjour " + c.prenom() + ",\n\n" + a.getHopital() + " (" + a.getVille() + ") a besoin de "
                    + a.getQuantite() + " poche(s) de sang " + groupe + ".\nVotre groupe est compatible : "
                    + "merci de vous présenter dans un centre de collecte.\n\nSangVie";
            boolean envoyee = envoyer(c.email(), sujet, texte);
            notifications.save(new Notification(null, c.email(), a.getDemandeId(), sujet, texte,
                    LocalDateTime.now(), envoyee));
        }
    }

    /** Les plus récentes d'abord. */
    public List<Notification> mesNotifications(String email) {
        return notifications.findByDestinataireOrderByDateEnvoiDesc(email);
    }

    /** Retourne false si le serveur mail ne répond pas ; l'alerte reste enregistrée. */
    private boolean envoyer(String destinataire, String sujet, String texte) {
        try {
            var message = new SimpleMailMessage();
            message.setFrom(expediteur);
            message.setTo(destinataire);
            message.setSubject(sujet);
            message.setText(texte);
            mail.send(message);
            return true;
        } catch (MailException e) {
            log.warn("Email non envoyé : {}", e.getMessage());
            return false;
        }
    }
}
