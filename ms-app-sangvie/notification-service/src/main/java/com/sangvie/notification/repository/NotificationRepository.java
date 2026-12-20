package com.sangvie.notification.repository;

import com.sangvie.notification.entities.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Accès aux alertes enregistrées. */
public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    List<Notification> findByDestinataireOrderByDateEnvoiDesc(String destinataire);
}
