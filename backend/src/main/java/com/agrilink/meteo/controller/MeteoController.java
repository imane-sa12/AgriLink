package com.agrilink.meteo.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.agrilink.meteo.dto.DonneesMeteoResponse;
import com.agrilink.meteo.service.MeteoService;

@RestController
@RequestMapping("/api/demandes")
@PreAuthorize("hasRole('AGRICULTEUR')")
public class MeteoController {

    private final MeteoService meteoService;

    public MeteoController(MeteoService meteoService) {
        this.meteoService = meteoService;
    }

    @GetMapping("/{id}/meteo")
    public ResponseEntity<List<DonneesMeteoResponse>> consulterMeteo(
        @PathVariable Long id,
        Principal principal
    ) {

        return ResponseEntity.ok(
            meteoService.listerPourAgriculteur(
                id,
                principal.getName()
            )
        );
    }
}