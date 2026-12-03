
package com.agrilink.notification.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.agrilink.auth.entity.Personne;
import com.agrilink.auth.repository.PersonneRepository;
import com.agrilink.notification.dto.NotificationResponse;
import com.agrilink.notification.entity.Notification;
import com.agrilink.notification.enums.TypeNotification;
import com.agrilink.notification.repository.NotificationRepository;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final PersonneRepository personneRepository;

    public NotificationServiceImpl(
            NotificationRepository notificationRepository,
            PersonneRepository personneRepository) {

        this.notificationRepository = notificationRepository;
        this.personneRepository = personneRepository;
    }

    @Override
    @Transactional
    public void notifier(Long userId, String type, String message) {

        Personne destinataire = personneRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable : " + userId));

        TypeNotification typeNotification;

        try {
            typeNotification = TypeNotification.valueOf(
                    type.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Type de notification invalide : " + type);
        }

        Notification notification = new Notification();
        notification.setDestinataire(destinataire);
        notification.setTypeNotification(typeNotification);

        notification.setMessage(
                message.length() > 500
                        ? message.substring(0, 497) + "..."
                        : message
        );

        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> lister(Long userId) {

        return notificationRepository
                .findByDestinataireIdUtilisateurOrderByDateEnvoiDescIdNotificationDesc(
                        userId)
                .stream()
                .map(NotificationResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public long compterNonLues(Long userId) {

        return notificationRepository
                .countByDestinataireIdUtilisateurAndLueFalse(userId);
    }

    @Transactional
    public NotificationResponse marquerLue(
            Long idNotification, Long userId) {

        Notification notification = notificationRepository
                .findById(idNotification)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification introuvable"));

        if (!notification.getDestinataire()
                .getIdUtilisateur().equals(userId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Cette notification ne vous appartient pas.");
        }

        notification.setLue(true);

        return NotificationResponse.from(notification);
    }

    @Transactional
    public int marquerToutesLues(Long userId) {

        List<Notification> notifications =
                notificationRepository
                        .findByDestinataireIdUtilisateurAndLueFalse(userId);

        notifications.forEach(n -> n.setLue(true));

        return notifications.size();
    }
}
