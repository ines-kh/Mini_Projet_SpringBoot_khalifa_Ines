package com.sangvie.notification.services;

import com.sangvie.notification.entities.Notification;
import com.sangvie.notification.event.AlerteStockEvent;

import java.util.List;

/** Opérations métier sur les alertes. */
public interface IServiceNotification {
    void alerter(AlerteStockEvent alerte);
    List<Notification> mesNotifications(String email);
}
