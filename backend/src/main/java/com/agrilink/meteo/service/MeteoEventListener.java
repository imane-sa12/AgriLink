package com.agrilink.meteo.service;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.agrilink.demande.event.DemandeCreeeEvent;

@Component
public class MeteoEventListener {

    private final MeteoService meteoService;

    public MeteoEventListener(MeteoService meteoService) {
        this.meteoService = meteoService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void traiterDemandeCreee(DemandeCreeeEvent event) {

        meteoService.recupererPourDemande(event.idDemande());
    }
}