package com.agrilink.expert.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.agrilink.expert.dto.SpecialiteResponse;
import com.agrilink.expert.service.ExpertService;

@RestController
@RequestMapping("/api/specialites")
public class SpecialiteController {

    private final ExpertService expertService;

    public SpecialiteController(ExpertService expertService) {
        this.expertService = expertService;
    }

    @GetMapping
    public List<SpecialiteResponse> consulterSpecialites() {

        return expertService.consulterSpecialitesDisponibles();
    }
}