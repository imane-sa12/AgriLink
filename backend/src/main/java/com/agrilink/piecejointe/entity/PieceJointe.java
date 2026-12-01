
package com.agrilink.piecejointe.entity;

import java.time.LocalDateTime;

import com.agrilink.demande.entity.DemandeConsultation;

import jakarta.persistence.*;

@Entity
@Table(name = "PIECE_JOINTE")
public class PieceJointe {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_piece_jointe")
	private Long idPieceJointe;

	@Column(name = "nom_original", nullable = false, length = 255)
	private String nomOriginal;

	@Column(name = "nom_stockage", nullable = false, length = 255)
	private String nomStockage;

	@Column(name = "chemin_fichier", nullable = false, length = 500)
	private String cheminFichier;

	@Column(name = "type_mime", nullable = false, length = 100)
	private String typeMime;

	@Column(name = "taille", nullable = false)
	private Long taille;

	@Column(name = "date_ajout", nullable = false, updatable = false)
	private LocalDateTime dateAjout = LocalDateTime.now();

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "id_demande", nullable = false)
	private DemandeConsultation demande;

	public PieceJointe() {
	}

	public Long getIdPieceJointe() {
		return idPieceJointe;
	}

	public void setIdPieceJointe(Long idPieceJointe) {
		this.idPieceJointe = idPieceJointe;
	}

	public String getNomOriginal() {
		return nomOriginal;
	}

	public void setNomOriginal(String nomOriginal) {
		this.nomOriginal = nomOriginal;
	}

	public String getNomStockage() {
		return nomStockage;
	}

	public void setNomStockage(String nomStockage) {
		this.nomStockage = nomStockage;
	}

	public String getCheminFichier() {
		return cheminFichier;
	}

	public void setCheminFichier(String cheminFichier) {
		this.cheminFichier = cheminFichier;
	}

	public String getTypeMime() {
		return typeMime;
	}

	public void setTypeMime(String typeMime) {
		this.typeMime = typeMime;
	}

	public Long getTaille() {
		return taille;
	}

	public void setTaille(Long taille) {
		this.taille = taille;
	}

	public LocalDateTime getDateAjout() {
		return dateAjout;
	}

	public void setDateAjout(LocalDateTime dateAjout) {
		this.dateAjout = dateAjout;
	}

	public DemandeConsultation getDemande() {
		return demande;
	}

	public void setDemande(DemandeConsultation demande) {
		this.demande = demande;
	}
}
