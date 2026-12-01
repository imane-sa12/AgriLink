package com.agrilink.demande.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DemandeRequest {

	@NotBlank(message = "Le type de problème est obligatoire.")
	@Size(max = 150)
	private String typeProbleme;

	@NotBlank(message = "La culture est obligatoire.")
	@Size(max = 100)
	private String culture;

	@NotBlank(message = "La description est obligatoire.")
	private String description;

	@NotNull(message = "La date d'apparition est obligatoire.")
	private LocalDate dateApparition;

	private LocalDate dateAggravation;

	@NotBlank(message = "La localisation est obligatoire.")
	@Size(max = 255)
	private String localisation;

	// Facultatif : référence à une ancienne demande clôturée.
	private Long idDemandePrecedente;

	public DemandeRequest() {
	}

	public String getTypeProbleme() {
		return typeProbleme;
	}

	public void setTypeProbleme(String typeProbleme) {
		this.typeProbleme = typeProbleme;
	}

	public String getCulture() {
		return culture;
	}

	public void setCulture(String culture) {
		this.culture = culture;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public LocalDate getDateApparition() {
		return dateApparition;
	}

	public void setDateApparition(LocalDate dateApparition) {
		this.dateApparition = dateApparition;
	}

	public LocalDate getDateAggravation() {
		return dateAggravation;
	}

	public void setDateAggravation(LocalDate dateAggravation) {
		this.dateAggravation = dateAggravation;
	}

	public String getLocalisation() {
		return localisation;
	}

	public void setLocalisation(String localisation) {
		this.localisation = localisation;
	}

	public Long getIdDemandePrecedente() {
		return idDemandePrecedente;
	}

	public void setIdDemandePrecedente(Long idDemandePrecedente) {
		this.idDemandePrecedente = idDemandePrecedente;
	}
}