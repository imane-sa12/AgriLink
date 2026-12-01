package com.agrilink.auth.entity;

import java.util.HashSet;
import java.util.Set;

import com.agrilink.auth.enums.StatutValidation;
import com.agrilink.expert.entity.Specialite;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "expert_agricole")
@PrimaryKeyJoinColumn(name = "id_utilisateur")
public class ExpertAgricole extends Personne {

    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_validation", nullable = false, length = 30)
    private StatutValidation statutValidation;

    @Column(name = "disponible", nullable = false)
    private boolean disponible = true;

    @Column(name = "charge_actuelle", nullable = false)
    private Integer chargeActuelle = 0;

    /*
     * Relation bidirectionnelle plusieurs-à-plusieurs
     * entre ExpertAgricole et Specialite.
     *
     * ExpertAgricole est le côté propriétaire de la relation.
     *
     * La table intermédiaire EXPERT_SPECIALITE contient :
     * - id_utilisateur : FK vers ExpertAgricole
     * - id_specialite  : FK vers Specialite
     */
    @ManyToMany
    @JoinTable(
        name = "EXPERT_SPECIALITE",
        joinColumns = @JoinColumn(name = "id_utilisateur"),
        inverseJoinColumns = @JoinColumn(name = "id_specialite")
    )
    private Set<Specialite> specialites = new HashSet<>();

    public ExpertAgricole() {
    }

    // Getters et setters

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public StatutValidation getStatutValidation() {
        return statutValidation;
    }

    public void setStatutValidation(StatutValidation statutValidation) {
        this.statutValidation = statutValidation;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public Integer getChargeActuelle() {
        return chargeActuelle;
    }

    public void setChargeActuelle(Integer chargeActuelle) {
        this.chargeActuelle = chargeActuelle;
    }

    public Set<Specialite> getSpecialites() {
        return specialites;
    }

    public void setSpecialites(Set<Specialite> specialites) {
        this.specialites = specialites;
    }
}