package com.agrilink.notification.service;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.agrilink.demande.event.DemandeCreeeEvent;
import com.agrilink.demande.repository.DemandeConsultationRepository;

@Component
public class NotificationEventListener {

    private final NotificationService notificationService;
    private final DemandeConsultationRepository demandeRepository;

    public NotificationEventListener(
            NotificationService notificationService,
            DemandeConsultationRepository demandeRepository) {

        this.notificationService = notificationService;
        this.demandeRepository = demandeRepository;
    }

    // REQUIRES_NEW : la transaction de création est déjà validée (AFTER_COMMIT),
    // il faut donc ouvrir une nouvelle transaction pour que la notification
    // soit réellement enregistrée.
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void notifierCreationDemande(DemandeCreeeEvent event) {

        var demande = demandeRepository.findById(event.idDemande())
                .orElseThrow();

        Long idAgriculteur = demande.getAgriculteur().getIdUtilisateur();

        notificationService.notifier(
                idAgriculteur,
                "VALIDATION",
                "Votre demande de consultation a été créée avec succès."
        );
    }
}
