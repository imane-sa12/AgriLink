
package com.agrilink.notification.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.agrilink.auth.repository.PersonneRepository;
import com.agrilink.notification.dto.NotificationResponse;
import com.agrilink.notification.service.NotificationServiceImpl;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationServiceImpl notificationService;
    private final PersonneRepository personneRepository;

    public NotificationController(
            NotificationServiceImpl notificationService,
            PersonneRepository personneRepository) {

        this.notificationService = notificationService;
        this.personneRepository = personneRepository;
    }

    private Long utilisateurConnecte(Authentication authentication) {

        String email = authentication.getName();

        return personneRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Utilisateur introuvable"))
                .getIdUtilisateur();
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> lister(
            Authentication authentication) {

        Long userId = utilisateurConnecte(authentication);

        return ResponseEntity.ok(
                notificationService.lister(userId));
    }

    @GetMapping("/non-lues/nombre")
    public ResponseEntity<Map<String, Long>> compterNonLues(
            Authentication authentication) {

        Long userId = utilisateurConnecte(authentication);

        return ResponseEntity.ok(
                Map.of("nonLues",
                        notificationService.compterNonLues(userId)));
    }

    @PutMapping("/{id}/lue")
    public ResponseEntity<NotificationResponse> marquerLue(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = utilisateurConnecte(authentication);

        return ResponseEntity.ok(
                notificationService.marquerLue(id, userId));
    }

    @PutMapping("/lire-tout")
    public ResponseEntity<Map<String, Integer>> marquerToutesLues(
            Authentication authentication) {

        Long userId = utilisateurConnecte(authentication);

        return ResponseEntity.ok(
                Map.of("marquees",
                        notificationService.marquerToutesLues(userId)));
    }
}
