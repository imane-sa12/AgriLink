package com.agrilink.demande.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.agrilink.demande.dto.DemandeRequest;
import com.agrilink.demande.dto.DemandeResponse;
import com.agrilink.demande.dto.HistoriqueResponse;
import com.agrilink.demande.service.DemandeService;

@RestController
@RequestMapping("/api/demandes")
@Validated
@PreAuthorize("hasRole('AGRICULTEUR')")
public class DemandeController {

	private final DemandeService demandeService;

	public DemandeController(DemandeService demandeService) {
		this.demandeService = demandeService;
	}

	// POST /api/demandes
	// Créer une demande.
	@PostMapping
	public ResponseEntity<DemandeResponse> creer(@Valid @RequestBody DemandeRequest request, Principal principal) {

		DemandeResponse response = demandeService.creer(request, principal.getName());

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	// GET /api/demandes
	// Lister les demandes de l'agriculteur connecté.
	@GetMapping
	public ResponseEntity<List<DemandeResponse>> lister(Principal principal) {

		return ResponseEntity.ok(demandeService.lister(principal.getName()));
	}

	// GET /api/demandes/{id}
	// Consulter le détail d'une demande.
	@GetMapping("/{id}")
	public ResponseEntity<DemandeResponse> detail(@PathVariable Long id, Principal principal) {

		return ResponseEntity.ok(demandeService.detail(id, principal.getName()));
	}

	// GET /api/demandes/{id}/historique
	// Consulter l'historique des statuts.
	@GetMapping("/{id}/historique")
	public ResponseEntity<List<HistoriqueResponse>> historique(@PathVariable Long id, Principal principal) {

		return ResponseEntity.ok(demandeService.historique(id, principal.getName()));
	}

	// PATCH /api/demandes/{id}/annuler
	// Annuler une demande.
	@PatchMapping("/{id}/annuler")
	public ResponseEntity<Void> annuler(@PathVariable Long id, Principal principal) {

		demandeService.annuler(id, principal.getName());

		return ResponseEntity.noContent().build();
	}
}