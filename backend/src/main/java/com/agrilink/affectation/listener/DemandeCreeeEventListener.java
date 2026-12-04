package com.agrilink.affectation.listener;

import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.agrilink.affectation.dto.AiSpecialiteResponse;
import com.agrilink.affectation.entity.Affectation;
import com.agrilink.affectation.service.AffectationService;
import com.agrilink.affectation.service.SpecialiteAiService;
import com.agrilink.demande.entity.DemandeConsultation;
import com.agrilink.demande.enums.StatutDemande;
import com.agrilink.demande.event.DemandeCreeeEvent;
import com.agrilink.demande.repository.DemandeConsultationRepository;
import com.agrilink.demande.service.DemandeStatutService;
import com.agrilink.expert.entity.Specialite;
import com.agrilink.expert.repository.SpecialiteRepository;

@Component
public class DemandeCreeeEventListener {

    private final DemandeConsultationRepository demandeRepository;
    private final SpecialiteAiService specialiteAiService;
    private final SpecialiteRepository specialiteRepository;
    private final AffectationService affectationService;
    private final DemandeStatutService demandeStatutService;

    public DemandeCreeeEventListener(
            DemandeConsultationRepository demandeRepository,
            SpecialiteAiService specialiteAiService,
            SpecialiteRepository specialiteRepository,
            AffectationService affectationService,
            DemandeStatutService demandeStatutService
    ) {
        this.demandeRepository = demandeRepository;
        this.specialiteAiService = specialiteAiService;
        this.specialiteRepository = specialiteRepository;
        this.affectationService = affectationService;
        this.demandeStatutService = demandeStatutService;
    }

    // REQUIRES_NEW : la transaction de création est déjà validée quand ce
    // listener s'exécute (AFTER_COMMIT). Sans nouvelle transaction, les
    // écritures (statut, affectation, historique) ne seraient jamais enregistrées.
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void traiterDemande(DemandeCreeeEvent event) {

        DemandeConsultation demande =
                demandeRepository
                        .findById(event.idDemande())
                        .orElse(null);

        if (demande == null) {
            return;
        }

        // 1. Détermination de la spécialité par l'IA
        AiSpecialiteResponse resultat =
                specialiteAiService.determinerSpecialite(demande);

        // 2. Vérification du résultat IA
        if (resultat == null
                || resultat.specialitePrincipale() == null
                || resultat.confiance() < 0.70) {

            demandeStatutService.changer(
                    demande.getIdDemande(),
                    StatutDemande.EN_ATTENTE_D_ATTRIBUTION,
                    null
            );

            return;
        }

        // 3. Correspondance avec une spécialité officielle
        Optional<Specialite> specialiteOptional =
                specialiteRepository.findByLibelleIgnoreCase(
                        resultat.specialitePrincipale()
                );

        if (specialiteOptional.isEmpty()) {

            demandeStatutService.changer(
                    demande.getIdDemande(),
                    StatutDemande.EN_ATTENTE_D_ATTRIBUTION,
                    null
            );

            return;
        }

        Specialite specialite = specialiteOptional.get();

        // 4. Sélection et affectation automatique
        Optional<Affectation> affectation =
                affectationService.affecterAutomatiquement(
                        demande,
                        specialite
                );

        // 5. Aucun expert disponible
        if (affectation.isEmpty()) {

            demandeStatutService.changer(
                    demande.getIdDemande(),
                    StatutDemande.EN_ATTENTE_D_ATTRIBUTION,
                    null
            );

            return;
        }

        // 6. Expert trouvé : attente de sa confirmation
        demandeStatutService.changer(
                demande.getIdDemande(),
                StatutDemande.EN_ATTENTE_CONFIRMATION,
                null
        );
    }
}
