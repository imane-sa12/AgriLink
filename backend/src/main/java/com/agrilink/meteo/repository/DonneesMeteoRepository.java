
package com.agrilink.meteo.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.agrilink.demande.entity.DemandeConsultation;
import com.agrilink.demande.enums.StatutDemande;
import com.agrilink.meteo.entity.DonneesMeteo;

public interface DonneesMeteoRepository
        extends JpaRepository<DonneesMeteo, Long> {

    @Query("""
        SELECT m
        FROM DonneesMeteo m
        WHERE m.dossier.demande.idDemande = :idDemande
        ORDER BY m.date ASC
        """)
    List<DonneesMeteo> findByDemandeIdDemandeOrderByDateAsc(
        @Param("idDemande") Long idDemande
    );

    @Query("""
        SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END
        FROM DonneesMeteo m
        WHERE m.dossier.demande.idDemande = :idDemande
        """)
    boolean existsByDemandeIdDemande(
        @Param("idDemande") Long idDemande
    );

    @Query("""
        SELECT d
        FROM DemandeConsultation d
        JOIN FETCH d.agriculteur a
        WHERE a.latitude IS NOT NULL
          AND a.longitude IS NOT NULL
          AND d.dateApparition IS NOT NULL
          AND d.statut NOT IN :statutsExclus
          AND NOT EXISTS (
              SELECT m.idMeteo
              FROM DonneesMeteo m
              WHERE m.dossier.demande = d
          )
        ORDER BY d.dateCreation ASC
        """)
    List<DemandeConsultation> findDemandesSansMeteo(
        @Param("statutsExclus") List<StatutDemande> statutsExclus,
        Pageable pageable
    );
}
