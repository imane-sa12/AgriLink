package com.agrilink.demande.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.agrilink.demande.entity.DemandeConsultation;
import com.agrilink.demande.enums.StatutDemande;

public interface DemandeConsultationRepository extends JpaRepository<DemandeConsultation, Long> {

	// Liste des demandes d'un agriculteur.
	List<DemandeConsultation> findByAgriculteurIdUtilisateurOrderByDateCreationDesc(Long idAgriculteur);

	// Vérifier qu'une demande appartient à un agriculteur.
	Optional<DemandeConsultation> findByIdDemandeAndAgriculteurIdUtilisateur(Long idDemande, Long idAgriculteur);

	// Rechercher les demandes par statut.
	List<DemandeConsultation> findByStatutOrderByDateCreationDesc(StatutDemande statut);

	// Liste générale.
	List<DemandeConsultation> findAllByOrderByDateCreationDesc();

	boolean existsBySpecialiteIdSpecialite(Long idSpecialite);

	// Verrouillage lors d'un changement de statut.
	@Query(value = "SELECT * FROM demande_consultation WHERE id_demande = :id FOR UPDATE", nativeQuery = true)
	Optional<DemandeConsultation> findByIdForUpdate(@Param("id") Long id);

	Optional<DemandeConsultation> findByIdDemandeAndAgriculteurEmail(Long idDemande, String email);
}