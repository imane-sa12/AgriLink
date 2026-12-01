
package com.agrilink.piecejointe.controller;

import java.security.Principal;
import java.nio.file.Path;
import java.util.List;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.agrilink.piecejointe.dto.PieceJointeResponse;
import com.agrilink.piecejointe.entity.PieceJointe;
import com.agrilink.piecejointe.service.PieceJointeService;

@RestController
@RequestMapping("/api/demandes/{idDemande}/pieces-jointes")
@PreAuthorize("hasRole('AGRICULTEUR')")
public class PieceJointeController {

	private final PieceJointeService pieceJointeService;

	public PieceJointeController(PieceJointeService pieceJointeService) {
		this.pieceJointeService = pieceJointeService;
	}

	// POST /api/demandes/{idDemande}/pieces-jointes
	// Ajouter une image à une demande.
	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<PieceJointeResponse> ajouter(
	        @PathVariable Long idDemande,
	        @RequestParam("fichier") MultipartFile fichier,
	        Principal principal) {

	    PieceJointeResponse response =
	            pieceJointeService.ajouter(
	                    idDemande,
	                    fichier,
	                    principal.getName()
	            );

	    return ResponseEntity.status(201).body(response);
	}

	// GET /api/demandes/{idDemande}/pieces-jointes
	// Lister les images d'une demande.
	@GetMapping
	public ResponseEntity<List<PieceJointeResponse>> lister(@PathVariable Long idDemande, Principal principal) {

		return ResponseEntity.ok(pieceJointeService.lister(idDemande, principal.getName()));
	}

	// GET /api/demandes/{idDemande}/pieces-jointes/{idPieceJointe}
	// Télécharger une image.
	@GetMapping("/{idPieceJointe}")
	public ResponseEntity<Resource> telecharger(@PathVariable Long idDemande, @PathVariable Long idPieceJointe,
			Principal principal) {

		PieceJointe piece = pieceJointeService.obtenir(idDemande, idPieceJointe, principal.getName());

		Path chemin = pieceJointeService.obtenirChemin(piece);
		Resource resource = new FileSystemResource(chemin);

		if (!resource.exists() || !resource.isReadable()) {
			return ResponseEntity.notFound().build();
		}

		ContentDisposition disposition = ContentDisposition.attachment().filename(piece.getNomOriginal()).build();

		return ResponseEntity.ok().contentType(MediaType.parseMediaType(piece.getTypeMime()))
				.header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString()).body(resource);
	}
}
