package com.agrilink.expert.dto;

import com.agrilink.auth.entity.ExpertAgricole;

public class ExpertProfileResponse {

    private Long idUtilisateur;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;

    private String bio;
    private String statutValidation;
    private boolean disponible;
    private int chargeActuelle;

    public ExpertProfileResponse(ExpertAgricole expert) {
        this.idUtilisateur = expert.getIdUtilisateur();
        this.nom = expert.getNom();
        this.prenom = expert.getPrenom();
        this.email = expert.getEmail();
        this.telephone = expert.getTelephone();

        this.bio = expert.getBio();
        this.statutValidation = expert.getStatutValidation().name();
        this.disponible = expert.isDisponible();
        this.chargeActuelle = expert.getChargeActuelle();
    }

    public Long getIdUtilisateur() {
        return idUtilisateur;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getEmail() {
        return email;
    }

    public String getTelephone() {
        return telephone;
    }

    public String getBio() {
        return bio;
    }

    public String getStatutValidation() {
        return statutValidation;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public int getChargeActuelle() {
        return chargeActuelle;
    }
}