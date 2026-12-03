package com.agrilink.affectation.service;

import com.agrilink.auth.entity.ExpertAgricole;
import com.agrilink.auth.repository.ExpertAgricoleRepository;
import com.agrilink.expert.entity.Specialite;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class ExpertSelectionService {

    private final ExpertAgricoleRepository expertRepository;

    public ExpertSelectionService(
            ExpertAgricoleRepository expertRepository
    ) {
        this.expertRepository = expertRepository;
    }

    public Optional<ExpertAgricole> selectionnerExpert(
            Specialite specialite
    ) {

        List<ExpertAgricole> experts =
                expertRepository
                        .findBySpecialitesContainingAndDisponibleTrue(
                                specialite
                        );

        return experts.stream()
                .min(
                        Comparator.comparingInt(
                                ExpertAgricole::getChargeActuelle
                        )
                );
    }
}