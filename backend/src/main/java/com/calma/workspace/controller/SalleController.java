package com.calma.workspace.controller;

import com.calma.workspace.dto.ModificationStatutRequest;
import com.calma.workspace.dto.PlanningSalleResponse;
import com.calma.workspace.dto.SalleRequest;
import com.calma.workspace.dto.SalleResponse;
import com.calma.workspace.entity.enums.NatureReservation;
import com.calma.workspace.entity.enums.Role;
import com.calma.workspace.entity.enums.TypeSalle;
import com.calma.workspace.service.DisponibiliteService;
import com.calma.workspace.service.SalleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * GET : tout utilisateur connecté (US2.1, US3.1).
 * POST / PUT / PATCH / DELETE : gérant uniquement (US2.2, US2.3, voir SecurityConfig).
 */
@RestController
@RequestMapping("/api/salles")
@RequiredArgsConstructor
public class SalleController {

    private final SalleService salleService;
    private final DisponibiliteService disponibiliteService;

    /** US2.1 : consulter les salles, avec filtres facultatifs. */
    @GetMapping
    public List<SalleResponse> lister(@RequestParam(required = false) TypeSalle type,
                                      @RequestParam(required = false) Integer capaciteMin,
                                      @RequestParam(required = false) Long equipementId,
                                      @RequestParam(defaultValue = "false") boolean inclureInactives,
                                      @AuthenticationPrincipal Jwt jwt) {
        return salleService.lister(inclureInactives && estGerant(jwt), type, capaciteMin, equipementId);
    }

    /** US3.1 : salles libres pour une date, un créneau (facultatif) et un nombre de personnes. */
    @GetMapping("/disponibles")
    public List<SalleResponse> disponibles(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime heureDebut,
            @RequestParam(required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime heureFin,
            @RequestParam(required = false) Integer nombrePersonnes,
            @RequestParam(required = false) NatureReservation nature) {
        return disponibiliteService.sallesDisponibles(date, heureDebut, heureFin, nombrePersonnes, nature);
    }

    @GetMapping("/{id}")
    public SalleResponse detail(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return salleService.trouver(id, estGerant(jwt));
    }

    /** US3.1 : créneaux occupés et libres d'une salle pour une date. */
    @GetMapping("/{id}/planning")
    public PlanningSalleResponse planning(@PathVariable Long id,
                                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                          @AuthenticationPrincipal Jwt jwt) {
        return disponibiliteService.planning(id, date, estGerant(jwt));
    }

    /** US2.2 / US2.3 : ajouter une salle avec sa capacité et ses équipements. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SalleResponse creer(@Valid @RequestBody SalleRequest req) {
        return salleService.creer(req);
    }

    /** US2.2 / US2.3 : modifier une salle. */
    @PutMapping("/{id}")
    public SalleResponse modifier(@PathVariable Long id, @Valid @RequestBody SalleRequest req) {
        return salleService.modifier(id, req);
    }

    /** US2.2 : activer / désactiver une salle. */
    @PatchMapping("/{id}/statut")
    public SalleResponse modifierStatut(@PathVariable Long id, @Valid @RequestBody ModificationStatutRequest req) {
        return salleService.modifierStatut(id, req.actif());
    }

    /** US2.2 : supprimer une salle jamais réservée. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        salleService.supprimer(id);
    }

    private static boolean estGerant(Jwt jwt) {
        return jwt != null && Role.GERANT.name().equals(jwt.getClaimAsString("role"));
    }
}
