
package com.agrilink.meteo.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.agrilink.demande.entity.DemandeConsultation;
import com.agrilink.demande.enums.StatutDemande;
import com.agrilink.demande.repository.DemandeConsultationRepository;

import com.agrilink.diagnostic.entity.DossierDiagnostic;
import com.agrilink.diagnostic.repository.DossierDiagnosticRepository;

import com.agrilink.meteo.dto.DonneesMeteoResponse;
import com.agrilink.meteo.entity.DonneesMeteo;
import com.agrilink.meteo.repository.DonneesMeteoRepository;

@Service
public class MeteoService {

    private static final Logger log =
        LoggerFactory.getLogger(MeteoService.class);

    private final DonneesMeteoRepository meteoRepository;
    private final DemandeConsultationRepository demandeRepository;
    private final DossierDiagnosticRepository dossierRepository;
    private final ObjectMapper objectMapper;

    private final String urlBase;
    private final int fenetreJours;

    private final HttpClient client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5))
        .build();

    public MeteoService(
        DonneesMeteoRepository meteoRepository,
        DemandeConsultationRepository demandeRepository,
        DossierDiagnosticRepository dossierRepository,
        ObjectMapper objectMapper,

        @Value("${app.meteo.base-url:https://archive-api.open-meteo.com/v1/archive}")
        String urlBase,

        @Value("${app.meteo.fenetre-jours:7}")
        int fenetreJours
    ) {
        this.meteoRepository = meteoRepository;
        this.demandeRepository = demandeRepository;
        this.dossierRepository = dossierRepository;
        this.objectMapper = objectMapper;
        this.urlBase = urlBase;
        this.fenetreJours = fenetreJours;
    }

    // =====================================================
    // 1. RECUPERATION METEO POUR UNE DEMANDE
    // =====================================================

    @Transactional
    public void recupererPourDemande(Long idDemande) {

        DemandeConsultation demande = demandeRepository
            .findById(idDemande)
            .orElse(null);

        if (demande == null) {
            log.warn(
                "Demande {} introuvable pour récupération météo.",
                idDemande
            );
            return;
        }

        // Eviter de récupérer les mêmes données plusieurs fois
        if (meteoRepository.existsByDemandeIdDemande(idDemande)) {
            log.info(
                "Les données météo existent déjà pour la demande {}.",
                idDemande
            );
            return;
        }

        recuperer(demande);
    }

    // =====================================================
    // 2. RECUPERATION DES DONNEES DEPUIS OPEN-METEO
    // =====================================================

    private void recuperer(DemandeConsultation demande) {

        var agriculteur = demande.getAgriculteur();

        // Vérifier les coordonnées GPS
        if (agriculteur == null
                || agriculteur.getLatitude() == null
                || agriculteur.getLongitude() == null) {

            log.info(
                "Demande {} : coordonnées GPS indisponibles.",
                demande.getIdDemande()
            );

            return;
        }

        // Vérifier la date d'apparition du problème
        LocalDate dateApparition = demande.getDateApparition();

        if (dateApparition == null) {

            log.info(
                "Demande {} : date d'apparition indisponible.",
                demande.getIdDemande()
            );

            return;
        }

        // Déterminer la période météo
        LocalDate debut = dateApparition.minusDays(fenetreJours);

        LocalDate fin = dateApparition.plusDays(fenetreJours);

        LocalDate aujourdHui = LocalDate.now();

        if (fin.isAfter(aujourdHui)) {
            fin = aujourdHui;
        }

        if (fin.isBefore(debut)) {
            return;
        }

        // Construire l'URL Open-Meteo
        String url = urlBase
            + "?latitude=" + agriculteur.getLatitude().toPlainString()
            + "&longitude=" + agriculteur.getLongitude().toPlainString()
            + "&start_date=" + debut
            + "&end_date=" + fin
            + "&daily=temperature_2m_mean,precipitation_sum,wind_speed_10m_max"
            + "&hourly=relative_humidity_2m"
            + "&timezone=auto";

        // Appeler le fournisseur météo
        String corps = appelerFournisseur(url);

        if (corps == null) {
            return;
        }

        try {

            // Récupérer le dossier associé à la demande
            // ou le créer s'il n'existe pas encore
            DossierDiagnostic dossier = dossierRepository
                .findByDemandeIdDemande(demande.getIdDemande())
                .orElseGet(() -> {

                    DossierDiagnostic nouveau = new DossierDiagnostic();

                    nouveau.setDemande(demande);

                    return dossierRepository.save(nouveau);
                });

            // Analyser les données météo
            List<DonneesMeteo> donnees = analyser(corps, dossier);

            if (!donnees.isEmpty()) {

                meteoRepository.saveAll(donnees);

                log.info(
                    "{} données météo enregistrées pour la demande {}.",
                    donnees.size(),
                    demande.getIdDemande()
                );

            } else {

                log.warn(
                    "Aucune donnée météo exploitable pour la demande {}.",
                    demande.getIdDemande()
                );
            }

        } catch (Exception e) {

            log.warn(
                "Erreur lors de l'analyse météo de la demande {} : {}",
                demande.getIdDemande(),
                e.getMessage(),
                e
            );
        }
    }

    // =====================================================
    // 3. APPEL DU FOURNISSEUR OPEN-METEO
    // =====================================================

    private String appelerFournisseur(String url) {

        try {

            HttpRequest requete = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .GET()
                .build();

            HttpResponse<String> response = client.send(
                requete,
                HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {

                log.warn(
                    "Open-Meteo indisponible. HTTP {}",
                    response.statusCode()
                );

                return null;
            }

            return response.body();

        } catch (IOException e) {

            log.warn(
                "Impossible de contacter Open-Meteo : {}",
                e.getMessage()
            );

            return null;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            log.warn("Appel météo interrompu.");

            return null;
        }
    }

    // =====================================================
    // 4. ANALYSE ET ENREGISTREMENT DES DONNEES METEO
    // =====================================================

    private List<DonneesMeteo> analyser(
        String corps,
        DossierDiagnostic dossier
    ) throws IOException {

        JsonNode racine = objectMapper.readTree(corps);

        JsonNode daily = racine.path("daily");

        if (daily.isMissingNode() || daily.isNull()) {
            return List.of();
        }

        JsonNode dates = daily.path("time");

        JsonNode temperatures =
            daily.path("temperature_2m_mean");

        JsonNode precipitations =
            daily.path("precipitation_sum");

        JsonNode vents =
            daily.path("wind_speed_10m_max");

        // Calculer l'humidité moyenne par jour
        Map<String, BigDecimal> humidites =
            calculerHumiditeMoyenne(racine.path("hourly"));

        List<DonneesMeteo> resultat = new ArrayList<>();

        for (int i = 0; i < dates.size(); i++) {

            String date = dates.get(i).asText();

            DonneesMeteo meteo = new DonneesMeteo();

            // Relation avec le dossier de diagnostic
            meteo.setDossier(dossier);

            // La colonne SQL est DATETIME
            meteo.setDate(
                LocalDate.parse(date).atStartOfDay()
            );

            meteo.setTemperature(
                decimal(temperatures.path(i))
            );

            meteo.setPrecipitations(
                decimal(precipitations.path(i))
            );

            meteo.setVent(
                decimal(vents.path(i))
            );

            meteo.setHumidite(
                humidites.get(date)
            );

            // Ajouter uniquement les enregistrements exploitables
            if (meteo.getTemperature() != null
                    || meteo.getPrecipitations() != null
                    || meteo.getVent() != null
                    || meteo.getHumidite() != null) {

                resultat.add(meteo);
            }
        }

        return resultat;
    }

    // =====================================================
    // 5. CALCUL DE L'HUMIDITE MOYENNE
    // =====================================================

    private Map<String, BigDecimal> calculerHumiditeMoyenne(
        JsonNode hourly
    ) {

        Map<String, BigDecimal> resultat = new HashMap<>();

        JsonNode dates = hourly.path("time");

        JsonNode humidites =
            hourly.path("relative_humidity_2m");

        Map<String, double[]> cumul = new HashMap<>();

        for (int i = 0;
             i < dates.size() && i < humidites.size();
             i++) {

            JsonNode valeur = humidites.get(i);

            if (!valeur.isNumber()) {
                continue;
            }

            String date = dates.get(i).asText().substring(0, 10);

            double[] valeurs = cumul.computeIfAbsent(
                date,
                k -> new double[2]
            );

            valeurs[0] += valeur.asDouble();

            valeurs[1]++;
        }

        cumul.forEach((date, valeurs) -> {

            if (valeurs[1] > 0) {

                resultat.put(
                    date,
                    BigDecimal.valueOf(valeurs[0] / valeurs[1])
                        .setScale(2, RoundingMode.HALF_UP)
                );
            }
        });

        return resultat;
    }

    // =====================================================
    // 6. CONVERSION EN BIGDECIMAL
    // =====================================================

    private BigDecimal decimal(JsonNode valeur) {

        if (valeur == null || !valeur.isNumber()) {
            return null;
        }

        return BigDecimal.valueOf(valeur.asDouble())
            .setScale(2, RoundingMode.HALF_UP);
    }

    // =====================================================
    // 7. CONSULTER LA METEO PAR UN AGRICULTEUR
    // =====================================================

    @Transactional(readOnly = true)
    public List<DonneesMeteoResponse> listerPourAgriculteur(
        Long idDemande,
        String email
    ) {

        DemandeConsultation demande = demandeRepository
            .findByIdDemandeAndAgriculteurEmail(idDemande, email)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Demande introuvable."
            ));

        return meteoRepository
            .findByDemandeIdDemandeOrderByDateAsc(
                demande.getIdDemande()
            )
            .stream()
            .map(DonneesMeteoResponse::from)
            .toList();
    }

    // =====================================================
    // 8. RELANCE AUTOMATIQUE DES DEMANDES SANS METEO
    // =====================================================

    @Scheduled(
        fixedDelayString = "${app.meteo.relance-ms:1800000}",
        initialDelayString = "${app.meteo.relance-initial-ms:120000}"
    )
    @Transactional
    public void relancerDemandesSansMeteo() {

        List<DemandeConsultation> demandes =
            meteoRepository.findDemandesSansMeteo(
                List.of(
                    StatutDemande.CLOSED,
                    StatutDemande.CANCELLED
                ),
                PageRequest.of(0, 20)
            );

        for (DemandeConsultation demande : demandes) {

            try {

                recuperer(demande);

            } catch (Exception e) {

                log.warn(
                    "Relance météo échouée pour la demande {} : {}",
                    demande.getIdDemande(),
                    e.getMessage(),
                    e
                );
            }
        }
    }
}
