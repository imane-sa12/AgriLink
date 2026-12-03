package com.agrilink.expert.dto;

public class UpdateExpertProfileRequest {

    private String bio;
    private Boolean disponible;

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }
    public Boolean getDisponible() {
    	return disponible;
    }
    public void setDisponible(Boolean disponible) {
    	this.disponible = disponible;
    }
}