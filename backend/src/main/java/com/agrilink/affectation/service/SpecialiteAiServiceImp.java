package com.agrilink.affectation.service;

import com.agrilink.affectation.dto.AiSpecialiteResponse;
import com.agrilink.demande.entity.DemandeConsultation;
import com.agrilink.expert.entity.Specialite;
import com.agrilink.expert.repository.SpecialiteRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class SpecialiteAiServiceImp
        implements SpecialiteAiService {

    private final RestClient restClient;
    private final SpecialiteRepository specialiteRepository;

    public SpecialiteAiServiceImp(
            RestClient.Builder restClientBuilder,
            SpecialiteRepository specialiteRepository,
            @Value("${huggingface.api.url}") String apiUrl,
            @Value("${huggingface.api.token}") String apiToken
    ) {

        this.restClient = restClientBuilder
                .baseUrl(apiUrl)
                .defaultHeader(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + apiToken
                )
                .defaultHeader(
                        HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON_VALUE
                )
                .build();

        this.specialiteRepository = specialiteRepository;
    }

    @Override
    public AiSpecialiteResponse determinerSpecialite(
            DemandeConsultation demande
    ) {

        String texte = construireTexte(demande);

        List<String> specialites =
                specialiteRepository.findAll()
                        .stream()
                        .map(Specialite::getLibelle)
                        .toList();

        if (specialites.isEmpty()) {
            return null;
        }

        Map<String, Object> body = Map.of(
                "inputs", texte,
                "parameters",
                Map.of(
                        "candidate_labels",
                        specialites
                )
        );

        List<Map<String, Object>> resultat =
                restClient.post()
                        .body(body)
                        .retrieve()
                        .body(
                                new ParameterizedTypeReference<
                                        List<Map<String, Object>>
                                        >() {
                                }
                        );

        if (resultat == null || resultat.isEmpty()) {
            return null;
        }

        Map<String, Object> meilleurResultat =
                resultat.get(0);

        String label =
                (String) meilleurResultat.get("label");

        double score =
                ((Number) meilleurResultat.get("score"))
                        .doubleValue();

        return new AiSpecialiteResponse(
                label,
                score
        );
    }

    private String construireTexte(
            DemandeConsultation demande
    ) {

        return """
                Culture : %s
                Type de problème : %s
                Description : %s
                """.formatted(
                demande.getCulture(),
                demande.getTypeProbleme(),
                demande.getDescription()
        );
    }
}