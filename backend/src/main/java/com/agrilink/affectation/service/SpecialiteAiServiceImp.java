package com.agrilink.affectation.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.agrilink.affectation.dto.AiSpecialiteResponse;
import com.agrilink.demande.entity.DemandeConsultation;
import com.agrilink.expert.entity.Specialite;
import com.agrilink.expert.repository.SpecialiteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

@Service
public class SpecialiteAiServiceImp implements SpecialiteAiService {

    private static final Logger log =
            LoggerFactory.getLogger(SpecialiteAiServiceImp.class);

    private final RestClient restClient;
    private final SpecialiteRepository specialiteRepository;
    private final ObjectMapper objectMapper;
    private final String apiKey;

    public SpecialiteAiServiceImp(
            SpecialiteRepository specialiteRepository,
            ObjectMapper objectMapper,
            @Value("${gemini.api.url}") String apiUrl,
            @Value("${gemini.api.key:}") String apiKey
    ) {
        this.restClient = RestClient.builder()
                .baseUrl(apiUrl)
                .defaultHeader("x-goog-api-key", apiKey)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();

        this.specialiteRepository = specialiteRepository;
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
    }

    @Override
    public AiSpecialiteResponse determinerSpecialite(DemandeConsultation demande) {

        if (apiKey == null || apiKey.isBlank()) {
            log.warn("Clé Gemini absente : affectation automatique par IA ignorée.");
            return null;
        }

        List<String> specialites = specialiteRepository.findAll()
                .stream()
                .map(Specialite::getLibelle)
                .filter(libelle -> libelle != null && !libelle.isBlank())
                .distinct()
                .toList();

        if (specialites.isEmpty()) {
            log.warn("Aucune spécialité n'est enregistrée en base.");
            return null;
        }

        String prompt = construirePrompt(demande, specialites);

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", prompt)
                                )
                        )
                ),
                "generationConfig", Map.of(
                        "temperature", 0.1,
                        "responseMimeType", "application/json"
                )
        );

        try {
            Map<String, Object> response = restClient.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            String responseText = extraireTexte(response);
            if (responseText == null || responseText.isBlank()) {
                log.warn("Gemini a retourné une réponse vide.");
                return null;
            }

            AiSpecialiteResponse resultat = objectMapper.readValue(
                    responseText,
                    AiSpecialiteResponse.class
            );

            if (resultat.specialitePrincipale() == null
                    || resultat.specialitePrincipale().isBlank()
                    || !Double.isFinite(resultat.confiance())
                    || resultat.confiance() < 0
                    || resultat.confiance() > 1) {
                log.warn("Réponse Gemini invalide : {}", responseText);
                return null;
            }

            // La spécialité sera également vérifiée par le listener
            // avant toute affectation.
            return resultat;

        } catch (RestClientException e) {
            log.error("Erreur lors de l'appel à Gemini API : {}", e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("Impossible de lire la réponse de Gemini : {}", e.getMessage());
            return null;
        }
    }

    private String construirePrompt(
            DemandeConsultation demande,
            List<String> specialites
    ) {
        String texteDemande = """
                Culture : %s
                Type de problème : %s
                Description : %s
                """.formatted(
                demande.getCulture(),
                demande.getTypeProbleme(),
                demande.getDescription()
        );

        return """
                Tu es un assistant de classification pour une plateforme de conseil agricole.
                Ta tâche est uniquement d'orienter une demande vers la spécialité agricole
                la plus pertinente parmi la liste autorisée ci-dessous.

                Règles :
                - Choisis obligatoirement une spécialité exactement telle qu'elle apparaît dans la liste.
                - N'invente aucune spécialité et ne reformule pas son libellé.
                - Si les informations sont insuffisantes ou ambiguës, choisis la spécialité la plus probable
                  mais indique une confiance faible.
                - La confiance est une estimation entre 0 et 1, pas une certitude.
                - Retourne uniquement un objet JSON conforme à ce format :
                  {"specialitePrincipale":"libellé exact","confiance":0.0}

                Spécialités autorisées :
                %s

                Demande agricole :
                %s
                """.formatted(
                specialites,
                texteDemande
        );
    }

    @SuppressWarnings("unchecked")
    private String extraireTexte(Map<String, Object> response) {
        if (response == null) {
            return null;
        }

        Object candidatesObject = response.get("candidates");
        if (!(candidatesObject instanceof List<?> candidates)
                || candidates.isEmpty()) {
            return null;
        }

        Object firstCandidate = candidates.get(0);
        if (!(firstCandidate instanceof Map<?, ?> candidate)) {
            return null;
        }

        Object contentObject = candidate.get("content");
        if (!(contentObject instanceof Map<?, ?> content)) {
            return null;
        }

        Object partsObject = content.get("parts");
        if (!(partsObject instanceof List<?> parts) || parts.isEmpty()) {
            return null;
        }

        Object firstPart = parts.get(0);
        if (!(firstPart instanceof Map<?, ?> part)) {
            return null;
        }

        Object text = part.get("text");
        return text instanceof String value ? value : null;
    }
}
