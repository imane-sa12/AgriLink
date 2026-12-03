package com.agrilink.affectation.service;

import com.agrilink.affectation.entity.Affectation;
import com.agrilink.affectation.entity.ModeAffectation;
import com.agrilink.affectation.repository.AffectationRepository;
import com.agrilink.auth.entity.ExpertAgricole;
import com.agrilink.demande.entity.DemandeConsultation;
import com.agrilink.expert.entity.Specialite;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AffectationService {

    private final AffectationRepository affectationRepository;
    private final ExpertSelectionService expertSelectionService;

    public AffectationService(
            AffectationRepository affectationRepository,
            ExpertSelectionService expertSelectionService
    ) {
        this.affectationRepository = affectationRepository;
        this.expertSelectionService = expertSelectionService;
    }

    @Transactional
    public Optional<Affectation> affecterAutomatiquement(
            DemandeConsultation demande,
            Specialite specialite
    ) {

        // Évite une double affectation
        Optional<Affectation> existante =
                affectationRepository.findByDemande(demande);

        if (existante.isPresent()) {
            return existante;
        }

        // Recherche de l'expert approprié
        Optional<ExpertAgricole> expertOptional =
                expertSelectionService.selectionnerExpert(
                        specialite
                );

        // Aucun expert disponible
        if (expertOptional.isEmpty()) {
            return Optional.empty();
        }

        ExpertAgricole expert = expertOptional.get();

        // Création de l'affectation
        Affectation affectation = new Affectation(
                demande,
                expert,
                LocalDateTime.now(),
                ModeAffectation.AUTOMATIQUE
        );

        // Mise à jour de la charge
        expert.setChargeActuelle(
                expert.getChargeActuelle() + 1
        );

        affectationRepository.save(affectation);

        return Optional.of(affectation);
    }
}