package com.agrilink.expert.controller;

import java.security.Principal;
import java.util.Set;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.agrilink.expert.dto.ExpertProfileResponse;
import com.agrilink.expert.dto.SpecialiteResponse;
import com.agrilink.expert.dto.UpdateExpertProfileRequest;
import com.agrilink.expert.service.ExpertService;

@RestController
@RequestMapping("/api/expert")
@PreAuthorize("hasRole('EXPERT')")
public class ExpertController {

    private final ExpertService expertService;

    public ExpertController(ExpertService expertService) {
        this.expertService = expertService;
    }

    // PROFIL

    @GetMapping("/profile")
    public ExpertProfileResponse consulterMonProfil(
            Principal principal) {

        return expertService.consulterMonProfil(
                principal.getName());
    }

    @PutMapping("/profile")
    public ExpertProfileResponse modifierMonProfil(
            Principal principal,
            @RequestBody UpdateExpertProfileRequest request) {

        return expertService.modifierMonProfil(
                principal.getName(),
                request);
    }

    // SPECIALITES

    @GetMapping("/specialites")
    public Set<SpecialiteResponse> consulterMesSpecialites(
            Principal principal) {

        return expertService.consulterMesSpecialites(
                principal.getName());
    }

    @PostMapping("/specialites/{specialiteId}")
    public SpecialiteResponse ajouterSpecialite(
            Principal principal,
            @PathVariable Long specialiteId) {

        return expertService.ajouterSpecialite(
                principal.getName(),
                specialiteId);
    }

    @DeleteMapping("/specialites/{specialiteId}")
    public void retirerSpecialite(
            Principal principal,
            @PathVariable Long specialiteId) {

        expertService.retirerSpecialite(
                principal.getName(),
                specialiteId);
    }
}