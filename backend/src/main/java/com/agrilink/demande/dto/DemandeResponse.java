package com.agrilink.demande.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.agrilink.demande.entity.DemandeConsultation;
import com.agrilink.demande.enums.StatutDemande;

public record DemandeResponse(Long idDemande, LocalDateTime dateCreation, String typeProbleme, String culture,
		String description, LocalDate dateApparition, LocalDate dateAggravation, String localisation,
		StatutDemande statut, Long idDemandePrecedente) {

	public static DemandeResponse from(DemandeConsultation demande) {

		return new DemandeResponse(demande.getIdDemande(), demande.getDateCreation(), demande.getTypeProbleme(),
				demande.getCulture(), demande.getDescription(), demande.getDateApparition(),
				demande.getDateAggravation(), demande.getLocalisation(), demande.getStatut(),
				demande.getDemandePrecedente() == null ? null : demande.getDemandePrecedente().getIdDemande());
	}
}