package com.agrilink.meteo.service;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.agrilink.demande.event.DemandeCreeeEvent;

@Component
public class MeteoEventListener {

    private final MeteoService meteoService;

    public MeteoEventListener(MeteoService meteoService) {
        this.meteoService = meteoService;
    }

    // REQUIRES_NEW : la transaction de création est déjà validée (AFTER_COMMIT),
    // il faut donc ouvrir une nouvelle transaction pour que les données
    // météo soient réellement enregistrées.
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void traiterDemandeCreee(DemandeCreeeEvent event) {

        meteoService.recupererPourDemande(event.idDemande());
    }
}
