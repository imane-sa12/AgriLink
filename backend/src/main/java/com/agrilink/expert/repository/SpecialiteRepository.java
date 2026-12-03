package com.agrilink.expert.repository;

import com.agrilink.expert.entity.Specialite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpecialiteRepository
        extends JpaRepository<Specialite, Long> {

    Optional<Specialite> findByLibelleIgnoreCase(
            String libelle
    );
}