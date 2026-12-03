package com.agrilink.auth.repository;

import com.agrilink.auth.entity.ExpertAgricole;
import com.agrilink.auth.enums.StatutValidation;
import com.agrilink.expert.entity.Specialite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpertAgricoleRepository
        extends JpaRepository<ExpertAgricole, Long> {

    List<ExpertAgricole> findByStatutValidation(
            StatutValidation statutValidation
    );

    List<ExpertAgricole>
    findBySpecialitesContainingAndDisponibleTrue(
            Specialite specialite
    );
}