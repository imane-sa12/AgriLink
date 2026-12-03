package com.agrilink.notification.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.agrilink.notification.entity.Notification;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    // Toutes les notifications d'un utilisateur
    List<Notification>
    findByDestinataireIdUtilisateurOrderByDateEnvoiDescIdNotificationDesc(
            Long idDestinataire);

    // Notifications non lues
    List<Notification>
    findByDestinataireIdUtilisateurAndLueFalse(Long idDestinataire);

    // Nombre de notifications non lues
    long countByDestinataireIdUtilisateurAndLueFalse(Long idDestinataire);
}