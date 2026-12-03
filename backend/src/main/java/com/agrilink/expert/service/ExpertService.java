package com.agrilink.expert.service;

import java.util.LinkedHashSet;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import com.agrilink.auth.entity.ExpertAgricole;
import com.agrilink.auth.entity.Personne;
import com.agrilink.auth.service.PersonneService;
import com.agrilink.expert.dto.ExpertProfileResponse;
import com.agrilink.expert.dto.SpecialiteResponse;
import com.agrilink.expert.dto.UpdateExpertProfileRequest;
import com.agrilink.expert.entity.Specialite;
import com.agrilink.auth.repository.ExpertAgricoleRepository;
import com.agrilink.expert.repository.SpecialiteRepository;

@Service
public class ExpertService {

    private final PersonneService personneService;
    private final ExpertAgricoleRepository expertAgricoleRepository;
    private final SpecialiteRepository specialiteRepository;

    public ExpertService(
            PersonneService personneService,
            ExpertAgricoleRepository expertAgricoleRepository,
            SpecialiteRepository specialiteRepository) {

        this.personneService = personneService;
        this.expertAgricoleRepository = expertAgricoleRepository;
        this.specialiteRepository = specialiteRepository;
    }

    // PROFIL

    public ExpertProfileResponse consulterMonProfil(String email) {

        ExpertAgricole expert = trouverExpertConnecte(email);

        return new ExpertProfileResponse(expert);
    }

    @Transactional
    public ExpertProfileResponse modifierMonProfil(
            String email,
            UpdateExpertProfileRequest request) {

        ExpertAgricole expert = trouverExpertConnecte(email);

        if (request.getBio() != null) {
            expert.setBio(request.getBio());
        }

        if (request.getDisponible() != null) {
            expert.setDisponible(request.getDisponible());
        }

        expertAgricoleRepository.save(expert);

        return new ExpertProfileResponse(expert);
    }


    // SPECIALITES

    /**
     * Retourne la liste des spécialités disponibles
     * dans le catalogue.
     */
    @Transactional 
    public List<SpecialiteResponse> consulterSpecialitesDisponibles() {

        return specialiteRepository.findAll()
                .stream()
                .map(SpecialiteResponse::new)
                .collect(Collectors.toList());
    }

    /**
     * Retourne les spécialités possédées
     * par l'expert connecté.
     */
    @Transactional(readOnly = true)
    public Set<SpecialiteResponse> consulterMesSpecialites(String email) {

        ExpertAgricole expert = trouverExpertConnecte(email);

        return expert.getSpecialites()
                .stream()
                .map(SpecialiteResponse::new)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /**
     * Ajoute une spécialité existante
     * à l'expert connecté.
     */
    @Transactional
    public SpecialiteResponse ajouterSpecialite(
            String email,
            Long specialiteId) {

        ExpertAgricole expert = trouverExpertConnecte(email);

        Specialite specialite = specialiteRepository
                .findById(specialiteId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Spécialité introuvable"));

        boolean dejaAssociee = expert.getSpecialites()
                .stream()
                .anyMatch(s ->
                        s.getIdSpecialite().equals(specialiteId));

        if (dejaAssociee) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cette spécialité est déjà associée à l'expert");
        }

        expert.getSpecialites().add(specialite);

        expertAgricoleRepository.save(expert);

        return new SpecialiteResponse(specialite);
    }

    /**
     * Retire uniquement l'association
     * entre l'expert connecté et la spécialité.
     *
     * La spécialité elle-même n'est pas supprimée.
     */
    @Transactional
    public void retirerSpecialite(
            String email,
            Long specialiteId) {

        ExpertAgricole expert = trouverExpertConnecte(email);

        boolean trouvee = expert.getSpecialites()
                .removeIf(s ->
                        s.getIdSpecialite().equals(specialiteId));

        if (!trouvee) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Cette spécialité n'est pas associée à votre profil");
        }

        expertAgricoleRepository.save(expert);
    }

    // ==========================================================
    // RECHERCHE DE L'EXPERT CONNECTE
    // ==========================================================

    private ExpertAgricole trouverExpertConnecte(String email) {

        Personne personne = personneService
                .rechercherParEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Utilisateur introuvable"));

        if (!(personne instanceof ExpertAgricole)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "L'utilisateur connecté n'est pas un expert");
        }

        return (ExpertAgricole) personne;
    }
}