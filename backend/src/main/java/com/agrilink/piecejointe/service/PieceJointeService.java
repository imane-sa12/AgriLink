
package com.agrilink.piecejointe.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.util.StringUtils;

import com.agrilink.demande.entity.DemandeConsultation;
import com.agrilink.demande.repository.DemandeConsultationRepository;
import com.agrilink.piecejointe.dto.PieceJointeResponse;
import com.agrilink.piecejointe.entity.PieceJointe;
import com.agrilink.piecejointe.repository.PieceJointeRepository;

@Service
public class PieceJointeService {

	private static final long TAILLE_MAX = 5 * 1024 * 1024;

	private static final Set<String> TYPES_AUTORISES = Set.of("image/jpeg", "image/png", "image/webp");

	private final PieceJointeRepository pieceJointeRepository;
	private final DemandeConsultationRepository demandeRepository;
	private final Path dossierUpload;

	public PieceJointeService(PieceJointeRepository pieceJointeRepository,
			DemandeConsultationRepository demandeRepository, @Value("${app.upload.dir:uploads}") String uploadDir) {

		this.pieceJointeRepository = pieceJointeRepository;
		this.demandeRepository = demandeRepository;
		this.dossierUpload = Path.of(uploadDir).toAbsolutePath().normalize();
	}

	// Vérifier que la demande appartient à l'agriculteur connecté.
	private DemandeConsultation verifierProprietaire(Long idDemande, String email) {

		return demandeRepository.findByIdDemandeAndAgriculteurEmail(idDemande, email)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable."));
	}

	// Vérifier le type et la taille de l'image.
	private String verifierImage(MultipartFile fichier) {

		if (fichier == null || fichier.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Veuillez sélectionner une image.");
		}

		if (fichier.getSize() > TAILLE_MAX) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La taille maximale autorisée est de 5 MB.");
		}

		String typeMime = fichier.getContentType();

		if (typeMime == null || !TYPES_AUTORISES.contains(typeMime)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formats autorisés : JPG, JPEG, PNG et WEBP.");
		}

		return typeMime;
	}

	// Ajouter une image à une demande.
	@Transactional
	public PieceJointeResponse ajouter(Long idDemande, MultipartFile fichier, String email) {

		DemandeConsultation demande = verifierProprietaire(idDemande, email);

		String typeMime = verifierImage(fichier);

		String nomOriginal = StringUtils
				.cleanPath(fichier.getOriginalFilename() == null ? "image" : fichier.getOriginalFilename());

		String extension = switch (typeMime) {
		case "image/jpeg" -> ".jpg";
		case "image/png" -> ".png";
		case "image/webp" -> ".webp";
		default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Format d'image non autorisé.");
		};

		String nomStockage = UUID.randomUUID() + extension;

		Path dossierDemande = dossierUpload.resolve(String.valueOf(idDemande)).normalize();

		Path fichierDestination = dossierDemande.resolve(nomStockage).normalize();

		if (!fichierDestination.startsWith(dossierUpload)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chemin de fichier invalide.");
		}

		try {
			Files.createDirectories(dossierDemande);
			fichier.transferTo(fichierDestination);

		} catch (IOException exception) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur lors du stockage de l'image.");
		}

		PieceJointe piece = new PieceJointe();

		piece.setNomOriginal(nomOriginal);
		piece.setNomStockage(nomStockage);
		piece.setCheminFichier(idDemande + "/" + nomStockage);
		piece.setTypeMime(typeMime);
		piece.setTaille(fichier.getSize());
		piece.setDemande(demande);

		try {
			PieceJointe enregistree = pieceJointeRepository.save(piece);

			return PieceJointeResponse.from(enregistree);

		} catch (RuntimeException exception) {
			try {
				Files.deleteIfExists(fichierDestination);
			} catch (IOException ignored) {
				// Ne pas masquer l'erreur initiale.
			}
			throw exception;
		}
	}

	// Lister les images d'une demande.
	@Transactional(readOnly = true)
	public List<PieceJointeResponse> lister(Long idDemande, String email) {

		verifierProprietaire(idDemande, email);

		return pieceJointeRepository.findByDemande_IdDemandeOrderByDateAjoutDesc(idDemande).stream()
				.map(PieceJointeResponse::from).toList();
	}

	// Récupérer une image pour son téléchargement.
	@Transactional(readOnly = true)
	public PieceJointe obtenir(Long idDemande, Long idPieceJointe, String email) {

		verifierProprietaire(idDemande, email);

		return pieceJointeRepository.findByIdPieceJointeAndDemande_IdDemande(idPieceJointe, idDemande)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pièce jointe introuvable."));
	}

	// Construire le chemin local de manière sécurisée.
	public Path obtenirChemin(PieceJointe piece) {

		Path chemin = dossierUpload.resolve(piece.getCheminFichier()).normalize();

		if (!chemin.startsWith(dossierUpload)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chemin de fichier invalide.");
		}

		return chemin;
	}
}
