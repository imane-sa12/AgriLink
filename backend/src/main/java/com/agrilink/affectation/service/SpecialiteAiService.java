package com.agrilink.affectation.service;

import com.agrilink.affectation.dto.AiSpecialiteResponse;
import com.agrilink.demande.entity.DemandeConsultation;

public interface SpecialiteAiService {

    AiSpecialiteResponse determinerSpecialite(
            DemandeConsultation demande
    );
}