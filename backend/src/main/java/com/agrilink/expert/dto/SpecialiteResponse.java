package com.agrilink.expert.dto;

import com.agrilink.expert.entity.Specialite;

public class SpecialiteResponse {

    private Long idSpecialite;
    private String libelle;
    private String description;

    public SpecialiteResponse() {
    }

    public SpecialiteResponse(Specialite specialite) {
        this.idSpecialite = specialite.getIdSpecialite();
        this.libelle = specialite.getLibelle();
        this.description = specialite.getDescription();
    }

    public Long getIdSpecialite() {
        return idSpecialite;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getDescription() {
        return description;
    }
}