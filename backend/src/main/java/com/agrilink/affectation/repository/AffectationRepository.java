package com.agrilink.affectation.repository;

import com.agrilink.affectation.entity.Affectation;
import com.agrilink.auth.entity.ExpertAgricole;
import com.agrilink.demande.entity.DemandeConsultation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AffectationRepository
        extends JpaRepository<Affectation, Long> {

    Optional<Affectation> findByDemande(
            DemandeConsultation demande
    );

    List<Affectation> findByExpert(
            ExpertAgricole expert
    );
}