
package com.agrilink.diagnostic.entity;

import java.time.LocalDateTime;

import com.agrilink.demande.entity.DemandeConsultation;

import jakarta.persistence.*;

@Entity
@Table(name = "DOSSIER_DIAGNOSTIC")
public class DossierDiagnostic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_dossier")
    private Long idDossier;

    @Column(name = "date_ouverture", nullable = false)
    private LocalDateTime dateOuverture;

    @Column(name = "synthese", columnDefinition = "TEXT")
    private String synthese;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_demande", nullable = false, unique = true)
    private DemandeConsultation demande;

    public DossierDiagnostic() {
    }

    @PrePersist
    public void prePersist() {
        if (dateOuverture == null) {
            dateOuverture = LocalDateTime.now();
        }
    }

    public Long getIdDossier() {
        return idDossier;
    }

    public void setIdDossier(Long idDossier) {
        this.idDossier = idDossier;
    }

    public LocalDateTime getDateOuverture() {
        return dateOuverture;
    }

    public void setDateOuverture(LocalDateTime dateOuverture) {
        this.dateOuverture = dateOuverture;
    }

    public String getSynthese() {
        return synthese;
    }

    public void setSynthese(String synthese) {
        this.synthese = synthese;
    }

    public DemandeConsultation getDemande() {
        return demande;
    }

    public void setDemande(DemandeConsultation demande) {
        this.demande = demande;
    }
}
