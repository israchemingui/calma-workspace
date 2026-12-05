package com.calma.workspace.controller;

import com.calma.workspace.dto.OccupationResponse;
import com.calma.workspace.dto.PlanningJourResponse;
import com.calma.workspace.service.OccupationService;
import com.calma.workspace.service.PlanningService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Suivi et gestion du centre (voir SecurityConfig) :
 * planning du jour pour l'agent de suivi et le gérant (US5.1), occupation des salles pour le gérant (US5.2).
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SuiviController {

    private final PlanningService planningService;
    private final OccupationService occupationService;

    /** US5.1 : planning quotidien (aujourd'hui par défaut), filtrable par salle. */
    @GetMapping("/planning")
    public PlanningJourResponse planning(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long salleId,
            @RequestParam(defaultValue = "false") boolean inclureAnnulees) {
        return planningService.planning(date, salleId, inclureAnnulees);
    }

    /** US5.2 : occupation des salles entre deux dates incluses (7 derniers jours par défaut). */
    @GetMapping("/occupation")
    public OccupationResponse occupation(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return occupationService.occupation(debut, fin);
    }
}
