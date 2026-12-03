
package com.agrilink.diagnostic.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.agrilink.diagnostic.entity.DossierDiagnostic;

public interface DossierDiagnosticRepository
        extends JpaRepository<DossierDiagnostic, Long> {

    Optional<DossierDiagnostic> findByDemandeIdDemande(Long idDemande);
}
