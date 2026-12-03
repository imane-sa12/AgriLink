
package com.agrilink.piecejointe.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.agrilink.demande.entity.DemandeConsultation;
import com.agrilink.demande.repository.DemandeConsultationRepository;
import com.agrilink.piecejointe.dto.PieceJointeResponse;
import com.agrilink.piecejointe.entity.PieceJointe;
import com.agrilink.piecejointe.repository.PieceJointeRepository;

@Service
public class PieceJointeService {

    private static final long TAILLE_MAX = 5 * 1024 * 1024;

    private final PieceJointeRepository pieceJointeRepository;
    private final DemandeConsultationRepository demandeRepository;
    private final Path dossierUpload;

    public PieceJointeService(
            PieceJointeRepository pieceJointeRepository,
            DemandeConsultationRepository demandeRepository,
            @Value("${app.upload.dir:uploads}") String uploadDir) {

        this.pieceJointeRepository = pieceJointeRepository;
        this.demandeRepository = demandeRepository;

        this.dossierUpload = Path.of(uploadDir)
                .toAbsolutePath()
                .normalize();
    }

    // Vérifier que la demande appartient à l'agriculteur connecté.
    private DemandeConsultation verifierProprietaire(
            Long idDemande, String email) {

        return demandeRepository
                .findByIdDemandeAndAgriculteurEmail(idDemande, email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Demande introuvable."
                ));
    }

    // Vérifier la taille et le contenu réel de l'image.
    private String verifierImage(MultipartFile fichier) {

        if (fichier == null || fichier.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Veuillez sélectionner une image."
            );
        }

        if (fichier.getSize() > TAILLE_MAX) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La taille maximale autorisée est de 5 MB."
            );
        }

        try (InputStream input = fichier.getInputStream()) {

            byte[] header = input.readNBytes(12);

            // Vérifier la signature JPEG.
            if (header.length >= 3
                    && (header[0] & 0xFF) == 0xFF
                    && (header[1] & 0xFF) == 0xD8
                    && (header[2] & 0xFF) == 0xFF) {

                return "image/jpeg";
            }

            // Vérifier la signature PNG.
            if (header.length >= 8
                    && (header[0] & 0xFF) == 0x89
                    && header[1] == 0x50
                    && header[2] == 0x4E
                    && header[3] == 0x47
                    && header[4] == 0x0D
                    && header[5] == 0x0A
                    && header[6] == 0x1A
                    && header[7] == 0x0A) {

                return "image/png";
            }

            // Vérifier la signature WEBP.
            if (header.length >= 12
                    && header[0] == 0x52
                    && header[1] == 0x49
                    && header[2] == 0x46
                    && header[3] == 0x46
                    && header[8] == 0x57
                    && header[9] == 0x45
                    && header[10] == 0x42
                    && header[11] == 0x50) {

                return "image/webp";
            }

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le fichier envoyé n'est pas une image JPEG, PNG ou WEBP valide."
            );

        } catch (IOException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Impossible de lire le fichier envoyé."
            );
        }
    }

    // Ajouter une image à une demande.
    @Transactional
    public PieceJointeResponse ajouter(
            Long idDemande,
            MultipartFile fichier,
            String email) {

        // Vérifier que la demande appartient à l'agriculteur.
        DemandeConsultation demande =
                verifierProprietaire(idDemande, email);

        // Vérifier le fichier et détecter son vrai format.
        String typeMime = verifierImage(fichier);

        // Récupérer le nom original du fichier.
        String nomOriginal = StringUtils.cleanPath(
                fichier.getOriginalFilename() == null
                        ? "image"
                        : fichier.getOriginalFilename()
        );

        // Déterminer l'extension selon le format détecté.
        String extension = switch (typeMime) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Format d'image non autorisé."
            );
        };

        // Générer un nom unique pour le stockage.
        String nomStockage = UUID.randomUUID() + extension;

        // Créer le dossier associé à la demande.
        Path dossierDemande = dossierUpload
                .resolve(String.valueOf(idDemande))
                .normalize();

        Path fichierDestination = dossierDemande
                .resolve(nomStockage)
                .normalize();

        // Vérifier la sécurité du chemin.
        if (!fichierDestination.startsWith(dossierUpload)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Chemin de fichier invalide."
            );
        }

        // Enregistrer le fichier sur le disque.
        try {
            Files.createDirectories(dossierDemande);
            fichier.transferTo(fichierDestination);

        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Erreur lors du stockage de l'image."
            );
        }

        // Créer l'entité PieceJointe.
        PieceJointe piece = new PieceJointe();

        piece.setNomOriginal(nomOriginal);
        piece.setNomStockage(nomStockage);
        piece.setCheminFichier(idDemande + "/" + nomStockage);
        piece.setTypeMime(typeMime);
        piece.setTaille(fichier.getSize());
        piece.setDemande(demande);

        // Enregistrer les informations dans la base de données.
        try {

            PieceJointe enregistree =
                    pieceJointeRepository.save(piece);

            return PieceJointeResponse.from(enregistree);

        } catch (RuntimeException exception) {

            // Supprimer le fichier si l'enregistrement échoue.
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
    public List<PieceJointeResponse> lister(
            Long idDemande,
            String email) {

        verifierProprietaire(idDemande, email);

        return pieceJointeRepository
                .findByDemande_IdDemandeOrderByDateAjoutDesc(idDemande)
                .stream()
                .map(PieceJointeResponse::from)
                .toList();
    }

    // Récupérer une image pour son téléchargement.
    @Transactional(readOnly = true)
    public PieceJointe obtenir(
            Long idDemande,
            Long idPieceJointe,
            String email) {

        verifierProprietaire(idDemande, email);

        return pieceJointeRepository
                .findByIdPieceJointeAndDemande_IdDemande(
                        idPieceJointe,
                        idDemande
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pièce jointe introuvable."
                ));
    }

    // Construire le chemin local de manière sécurisée.
    public Path obtenirChemin(PieceJointe piece) {

        Path chemin = dossierUpload
                .resolve(piece.getCheminFichier())
                .normalize();

        if (!chemin.startsWith(dossierUpload)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Chemin de fichier invalide."
            );
        }

        return chemin;
    }
}
