package com.agrilink.demande.service;

import java.util.List;


import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.agrilink.auth.entity.Agriculteur;
import com.agrilink.auth.entity.Personne;
import com.agrilink.auth.repository.PersonneRepository;

import com.agrilink.demande.dto.DemandeRequest;
import com.agrilink.demande.dto.DemandeResponse;
import com.agrilink.demande.dto.HistoriqueResponse;
import com.agrilink.demande.entity.DemandeConsultation;
import com.agrilink.demande.enums.StatutDemande;
import com.agrilink.demande.repository.DemandeConsultationRepository;
import org.springframework.context.ApplicationEventPublisher;
import com.agrilink.demande.event.DemandeCreeeEvent;

@Service
public class DemandeService {

	private final DemandeConsultationRepository demandeRepository;
	private final PersonneRepository personneRepository;
	private final DemandeStatutService statutService;
	private final ApplicationEventPublisher eventPublisher;

	public DemandeService(DemandeConsultationRepository demandeRepository, PersonneRepository personneRepository,
			DemandeStatutService statutService , ApplicationEventPublisher eventPublisher ) {

		this.demandeRepository = demandeRepository;
		this.personneRepository = personneRepository;
		this.statutService = statutService;
		this.eventPublisher = eventPublisher;
	}

	/*
	 * Récupérer l'agriculteur connecté à partir de son email JWT.
	 */
	private Agriculteur getAgriculteurConnecte(String email) {

		Personne personne = personneRepository.findByEmail(email)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable."));

		if (!(personne instanceof Agriculteur agriculteur)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
					"Seul un agriculteur peut effectuer cette opération.");
		}

		return agriculteur;
	}

	/*
	 * Créer une nouvelle demande de consultation.
	 */
	@Transactional
	public DemandeResponse creer(DemandeRequest request, String email) {

		Agriculteur agriculteur = getAgriculteurConnecte(email);

		// Vérifier la cohérence des dates.
		if (request.getDateAggravation() != null
				&& request.getDateAggravation().isBefore(request.getDateApparition())) {

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"La date d'aggravation doit être égale ou postérieure à la date d'apparition.");
		}

		// Créer l'entité.
		DemandeConsultation demande = new DemandeConsultation();

		demande.setTypeProbleme(request.getTypeProbleme().trim());
		demande.setCulture(request.getCulture().trim());
		demande.setDescription(request.getDescription().trim());
		demande.setDateApparition(request.getDateApparition());
		demande.setDateAggravation(request.getDateAggravation());
		demande.setLocalisation(request.getLocalisation().trim());

		demande.setAgriculteur(agriculteur);
		demande.setStatut(StatutDemande.SUBMITTED);

		// Vérifier l'éventuelle demande précédente.
		if (request.getIdDemandePrecedente() != null) {

			DemandeConsultation precedente = demandeRepository
					.findByIdDemandeAndAgriculteurIdUtilisateur(request.getIdDemandePrecedente(),
							agriculteur.getIdUtilisateur())
					.orElseThrow(
							() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande précédente introuvable."));

			if (precedente.getStatut() != StatutDemande.CLOSED) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La demande précédente doit être clôturée.");
			}

			demande.setDemandePrecedente(precedente);
		}

		// Enregistrer la demande.
		DemandeConsultation demandeEnregistree = demandeRepository.save(demande);

		// Enregistrer le statut initial SUBMITTED.
		statutService.enregistrerCreation(demandeEnregistree, agriculteur.getIdUtilisateur());
		
		eventPublisher.publishEvent(
			    new DemandeCreeeEvent(demandeEnregistree.getIdDemande())
			);

		return DemandeResponse.from(demandeEnregistree);
	}

	/*
	 * Afficher toutes les demandes de l'agriculteur connecté.
	 */
	@Transactional(readOnly = true)
	public List<DemandeResponse> lister(String email) {

		Agriculteur agriculteur = getAgriculteurConnecte(email);

		return demandeRepository.findByAgriculteurIdUtilisateurOrderByDateCreationDesc(agriculteur.getIdUtilisateur())
				.stream().map(DemandeResponse::from).toList();
	}

	/*
	 * Afficher le détail d'une demande appartenant à l'agriculteur.
	 */
	@Transactional(readOnly = true)
	public DemandeResponse detail(Long demandeId, String email) {

		Agriculteur agriculteur = getAgriculteurConnecte(email);

		DemandeConsultation demande = demandeRepository
				.findByIdDemandeAndAgriculteurIdUtilisateur(demandeId, agriculteur.getIdUtilisateur())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable."));

		return DemandeResponse.from(demande);
	}

	/*
	 * Consulter l'historique d'une demande appartenant à l'agriculteur.
	 */
	@Transactional(readOnly = true)
	public List<HistoriqueResponse> historique(Long demandeId, String email) {

		Agriculteur agriculteur = getAgriculteurConnecte(email);

		demandeRepository.findByIdDemandeAndAgriculteurIdUtilisateur(demandeId, agriculteur.getIdUtilisateur())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable."));

		return statutService.historique(demandeId);
	}

	/*
	 * Annuler une demande appartenant à l'agriculteur.
	 */
	@Transactional
	public void annuler(Long demandeId, String email) {

		Agriculteur agriculteur = getAgriculteurConnecte(email);

		demandeRepository.findByIdDemandeAndAgriculteurIdUtilisateur(demandeId, agriculteur.getIdUtilisateur())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable."));

		try {
			statutService.changer(demandeId, StatutDemande.CANCELLED, agriculteur.getIdUtilisateur());
		} catch (IllegalStateException exception) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
		}
	}
}