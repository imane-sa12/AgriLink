
package com.agrilink.meteo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.agrilink.diagnostic.entity.DossierDiagnostic;

import jakarta.persistence.*;

@Entity
@Table(name = "DONNEES_METEO")
public class DonneesMeteo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_meteo")
    private Long idMeteo;

    @Column(name = "date", nullable = false)
    private LocalDateTime date;

    @Column(name = "temperature", precision = 5, scale = 2)
    private BigDecimal temperature;

    @Column(name = "precipitations", precision = 7, scale = 2)
    private BigDecimal precipitations;

    @Column(name = "humidite", precision = 5, scale = 2)
    private BigDecimal humidite;

    @Column(name = "vent", precision = 5, scale = 2)
    private BigDecimal vent;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_dossier", nullable = false)
    private DossierDiagnostic dossier;

    public DonneesMeteo() {
    }

    public Long getIdMeteo() {
        return idMeteo;
    }

    public void setIdMeteo(Long idMeteo) {
        this.idMeteo = idMeteo;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public BigDecimal getTemperature() {
        return temperature;
    }

    public void setTemperature(BigDecimal temperature) {
        this.temperature = temperature;
    }

    public BigDecimal getPrecipitations() {
        return precipitations;
    }

    public void setPrecipitations(BigDecimal precipitations) {
        this.precipitations = precipitations;
    }

    public BigDecimal getHumidite() {
        return humidite;
    }

    public void setHumidite(BigDecimal humidite) {
        this.humidite = humidite;
    }

    public BigDecimal getVent() {
        return vent;
    }

    public void setVent(BigDecimal vent) {
        this.vent = vent;
    }

    public DossierDiagnostic getDossier() {
        return dossier;
    }

    public void setDossier(DossierDiagnostic dossier) {
        this.dossier = dossier;
    }
}
