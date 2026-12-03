package com.agrilink.affectation.entity;

import com.agrilink.auth.entity.ExpertAgricole;
import com.agrilink.demande.entity.DemandeConsultation;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "affectations")
public class Affectation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAffectation;

    @OneToOne
    @JoinColumn(
            name = "demande_id",
            nullable = false,
            unique = true
    )
    private DemandeConsultation demande;

    @ManyToOne
    @JoinColumn(
            name = "expert_id",
            nullable = false
    )
    private ExpertAgricole expert;

    @Column(nullable = false)
    private LocalDateTime dateAffectation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ModeAffectation mode;

    public Affectation() {
    }

    public Affectation(
            DemandeConsultation demande,
            ExpertAgricole expert,
            LocalDateTime dateAffectation,
            ModeAffectation mode
    ) {
        this.demande = demande;
        this.expert = expert;
        this.dateAffectation = dateAffectation;
        this.mode = mode;
    }

    public Long getIdAffectation() {
        return idAffectation;
    }

    public void setIdAffectation(Long idAffectation) {
        this.idAffectation = idAffectation;
    }

    public DemandeConsultation getDemande() {
        return demande;
    }

    public void setDemande(DemandeConsultation demande) {
        this.demande = demande;
    }

    public ExpertAgricole getExpert() {
        return expert;
    }

    public void setExpert(ExpertAgricole expert) {
        this.expert = expert;
    }

    public LocalDateTime getDateAffectation() {
        return dateAffectation;
    }

    public void setDateAffectation(LocalDateTime dateAffectation) {
        this.dateAffectation = dateAffectation;
    }

    public ModeAffectation getMode() {
        return mode;
    }

    public void setMode(ModeAffectation mode) {
        this.mode = mode;
    }
}